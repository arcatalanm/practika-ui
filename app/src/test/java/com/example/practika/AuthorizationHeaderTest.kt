package com.example.practika

import com.example.practika.core.network.BearerInterceptor
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Interceptor
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentCaptor
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class AuthorizationHeaderTest {
    @Mock lateinit var chain: Interceptor.Chain
    @Mock lateinit var expired: (String) -> Unit

    @Test fun addsTokenToBackendRequests() {
        val request = Request.Builder().url("http://127.0.0.1:8080/api/v1/auth/me").build()
        val response = Response.Builder().request(request).protocol(Protocol.HTTP_1_1)
            .code(200).message("Test").build()
        `when`(chain.request()).thenReturn(request)
        `when`(chain.proceed(any(Request::class.java) ?: request)).thenReturn(response)
        val interceptor = BearerInterceptor("http://127.0.0.1:8080/".toHttpUrl(), { "token-prueba" }, expired)

        val result = interceptor.intercept(chain)

        assertSame(response, result)
        val captor = ArgumentCaptor.forClass(Request::class.java)
        verify(chain).proceed(captor.capture() ?: request)
        assertEquals("Bearer token-prueba", captor.value.header("Authorization"))
        verifyNoInteractions(expired)
    }
}
