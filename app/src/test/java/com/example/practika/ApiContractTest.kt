package com.example.practika

import com.example.practika.data.model.*
import com.example.practika.data.api.PractikaApi
import com.example.practika.core.network.BearerInterceptor
import com.example.practika.core.network.resolveMediaUrl
import com.google.gson.JsonParser
import kotlinx.coroutines.runBlocking
import okhttp3.*
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import okhttp3.RequestBody.Companion.toRequestBody
import okio.Buffer
import org.junit.Assert.*
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ApiContractTest {
    private val origin="http://127.0.0.1:8080/".toHttpUrl()
    private fun response(request: Request, body: String, code: Int=200) = Response.Builder().request(request)
        .protocol(Protocol.HTTP_1_1).code(code).message("Test").body(body.toResponseBody("application/json".toMediaType())).build()

    @Test fun educationalMediaAlwaysComesFromANetworkSource() {
        assertEquals("http://127.0.0.1:8080/api/v1/content/recursos/raton.svg",resolveMediaUrl(origin,"/api/v1/content/recursos/raton.svg",true))
        listOf("demo-assets/raton.svg","file:///android_asset/demo-assets/tierra.gif","asset:///video.mp4","content://media/imagen","javascript:alert(1)").forEach {
            assertNull(resolveMediaUrl(origin,it,true))
        }
        assertNull(resolveMediaUrl(origin,"http://example.org/imagen.jpg",false))
        assertEquals("https://example.org/imagen.jpg",resolveMediaUrl(origin,"https://example.org/imagen.jpg",false))
    }

    @Test fun submissionStateKeepsReviewAndTeacherRetryPermission() = runBlocking {
        val client=OkHttpClient.Builder().addInterceptor { chain -> response(chain.request(),"""{"intentosUsados":1,"maxIntentos":2,"puedeReintentar":false,"ultimaEntrega":{"id":50,"estado":"EN_REVISION","permiteReintento":false,"respuestas":[]}}""") }.build()
        val api=Retrofit.Builder().baseUrl(origin).client(client).addConverterFactory(GsonConverterFactory.create()).build().create(PractikaApi::class.java)
        val state=api.submissionState(123,7)
        assertFalse(state.puedeReintentar);assertEquals("EN_REVISION",state.ultimaEntrega?.estado)
    }

    @Test fun photoUploadUsesTheAuthenticatedOwnProfileRouteAndMultipartField() = runBlocking {
        val client=OkHttpClient.Builder().addInterceptor { chain ->
            val request=chain.request()
            assertEquals("/api/v1/auth/me/foto",request.url.encodedPath);assertEquals("PUT",request.method)
            val buffer=Buffer();request.body!!.writeTo(buffer)
            assertTrue(buffer.readUtf8().contains("name=\"foto\""))
            response(request,"""{"run":123,"imgPerfil":"/api/v1/auth/usuarios/123/foto?v=1"}""")
        }.build()
        val api=Retrofit.Builder().baseUrl(origin).client(client).addConverterFactory(GsonConverterFactory.create()).build().create(PractikaApi::class.java)
        val part=MultipartBody.Part.createFormData("foto","perfil.jpg",byteArrayOf(1,2).toRequestBody("image/jpeg".toMediaType()))
        assertEquals("/api/v1/auth/usuarios/123/foto?v=1",api.profilePhoto(part).imgPerfil)
    }

    @Test fun bearerIsSentOnlyToTheGatewayAndNeverToLoginOrExternalMedia() {
        val captured=mutableListOf<Request>()
        val client=OkHttpClient.Builder().addInterceptor(BearerInterceptor(origin,{"token-secreto"}){})
            .addInterceptor { chain -> captured.add(chain.request());response(chain.request(),"{}") }.build()
        listOf("http://127.0.0.1:8080/api/v1/auth/me","http://127.0.0.1:8080/api/v1/auth/login",
            "https://images.example.org/photo.png","http://127.0.0.1:9999/photo.png").forEach { url ->
            client.newCall(Request.Builder().url(url).build()).execute().close()
        }
        assertEquals("Bearer token-secreto",captured[0].header("Authorization"))
        captured.drop(1).forEach { assertNull(it.header("Authorization")) }
    }
    @Test fun onlyAnAuthenticatedGatewayUnauthorizedResponseExpiresTheToken() {
        val expired=mutableListOf<String>()
        val client=OkHttpClient.Builder().addInterceptor(BearerInterceptor(origin,{"anterior"}){expired.add(it)})
            .addInterceptor { chain -> response(chain.request(),"{}",401) }.build()
        client.newCall(Request.Builder().url("https://example.org/image").build()).execute().close()
        assertTrue(expired.isEmpty())
        client.newCall(Request.Builder().url("http://127.0.0.1:8080/api/v1/auth/me").build()).execute().close()
        assertEquals(listOf("anterior"),expired)
    }
    @Test fun retrofitUsesBackendProfileFieldNames() = runBlocking {
        val client=OkHttpClient.Builder().addInterceptor { chain ->
            assertEquals("/api/v1/auth/me",chain.request().url.encodedPath)
            response(chain.request(),"""{"run":12345672,"dv":"6","nombre1":"Benjamín","nombreCompleto":"Benjamín Pino","rol":"ESTUDIANTE","email":"benjamin.pino@practika.local","seccion":{"id":1,"nivelEducativo":"1° Básico","letra":"A","anio":2026}}""")
        }.build()
        val api=Retrofit.Builder().baseUrl(origin).client(client).addConverterFactory(GsonConverterFactory.create()).build().create(PractikaApi::class.java)
        val user=api.me()
        assertEquals("ESTUDIANTE",user.rol);assertEquals("Benjamín",user.nombre1);assertEquals(1,user.seccion?.id)
    }
    @Test fun aFullAttemptIsOnePostContainingEveryAnswer() = runBlocking {
        var calls=0
        val client=OkHttpClient.Builder().addInterceptor { chain ->
            calls++
            val request=chain.request();assertEquals("/api/v1/grading/entregas",request.url.encodedPath);assertEquals("POST",request.method)
            val buffer=Buffer();request.body!!.writeTo(buffer)
            val body=JsonParser.parseString(buffer.readUtf8()).asJsonObject
            assertEquals(7,body["idActividad"].asInt);assertEquals(2,body["numeroIntento"].asInt)
            assertEquals(17,body["idEvaluacionAsignada"].asInt)
            assertEquals(2,body["respuestas"].asJsonArray.size())
            assertEquals(11,body["respuestas"].asJsonArray[0].asJsonObject["idsOpciones"].asJsonArray[0].asInt)
            assertEquals("Mi explicación",body["respuestas"].asJsonArray[1].asJsonObject["textoDesarrollo"].asString)
            response(request,"""{"id":50,"numeroIntento":2,"respuestas":[{"idPregunta":1,"idsOpciones":[11]},{"idPregunta":2,"textoDesarrollo":"Mi explicación","idsOpciones":[]}]}""",201)
        }.build()
        val api=Retrofit.Builder().baseUrl(origin).client(client).addConverterFactory(GsonConverterFactory.create()).build().create(PractikaApi::class.java)
        val submission=api.submit(SubmissionRequest(12345672,7,null,2,listOf(Answer(1,idsOpciones=listOf(11)),Answer(2,textoDesarrollo="Mi explicación")),17))
        assertEquals(1,calls);assertEquals(50,submission.id);assertEquals(2,submission.respuestas.size)
        assertEquals(listOf(11),submission.respuestas[0].idsOpciones)
    }
    @Test fun whitespaceAndTextInsteadOfSelectedOptionsDoNotCompleteAQuestion() {
        val selection=Question(id=1,opciones=listOf(Option(11,"Una opción")))
        val development=Question(id=2,tipo="DESARROLLO")
        assertFalse(Answer(1,textoDesarrollo="Texto ajeno a las alternativas").complete(selection))
        assertFalse(Answer(2,textoDesarrollo=" \n ").complete(development))
        assertTrue(Answer(1,idsOpciones=listOf(11)).complete(selection))
        assertTrue(Answer(2,textoDesarrollo="Mi respuesta").complete(development))
    }
}
