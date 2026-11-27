package com.example.practika

import com.example.practika.core.network.BearerInterceptor
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Interceptor
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class LoginRequestTest {
    @Mock lateinit var cadena: Interceptor.Chain

    @Test
    fun enviaElLoginSinAgregarToken() {
        val servidor = "https://practika.example/".toHttpUrl()
        val peticion = Request.Builder().url("https://practika.example/api/v1/auth/login").build()
        val respuesta = Response.Builder().request(peticion)
            .protocol(Protocol.HTTP_1_1).code(200).message("OK").build()
        `when`(cadena.request()).thenReturn(peticion)
        `when`(cadena.proceed(peticion)).thenReturn(respuesta)
        val interceptor = BearerInterceptor(servidor, { "token-prueba" }, {})

        interceptor.intercept(cadena)

        verify(cadena).proceed(peticion)
    }
}
