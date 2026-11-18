package com.example.practika

import com.example.practika.data.api.PractikaApi
import kotlinx.coroutines.runBlocking
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import org.junit.Assert.*
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class UtpContentApiTest {
    private fun api(check: (Request) -> String): PractikaApi {
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            val body = check(chain.request())
            Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1)
                .code(200).message("OK").body(body.toResponseBody("application/json".toMediaType())).build()
        }.build()
        return Retrofit.Builder().baseUrl("http://127.0.0.1:8080/").client(client)
            .addConverterFactory(GsonConverterFactory.create()).build().create(PractikaApi::class.java)
    }

    @Test fun questionUploadUsesItsOwnRouteAndMultipartField() = runBlocking {
        val api = api { request ->
            assertEquals("POST", request.method)
            assertEquals("/api/v1/content/preguntas/7/archivos", request.url.encodedPath)
            val buffer = Buffer(); request.body!!.writeTo(buffer)
            assertTrue(buffer.readUtf8().contains("name=\"archivo\""))
            """{"id":10,"tipo":"IMAGEN","contenidoUrl":"/api/v1/content/recursos/archivos/file","activo":true}"""
        }
        val file = MultipartBody.Part.createFormData("archivo", "imagen.jpg", byteArrayOf(1, 2).toRequestBody("image/jpeg".toMediaType()))
        assertEquals("IMAGEN", api.uploadQuestionFile(7, "IMAGEN", file).tipo)
    }

    @Test fun courseUnitsPreserveUnpublishedDraftsForTheEditor() = runBlocking {
        val api = api { request ->
            assertEquals("/api/v1/content/secciones/asignaturas/7/unidades", request.url.encodedPath)
            """[{"unidad":{"id":3,"idAsignatura":4,"titulo":"Unidad"},"actividades":[{"id":8,"titulo":"Borrador","estadoActivo":false,"preguntas":[]}],"pruebas":[]}]"""
        }
        val activity = api.units(7).single().actividades.single()
        assertEquals("Borrador", activity.titulo)
        assertFalse(activity.estadoActivo)
        assertNull(activity.idEvaluacionAsignada)
    }
}
