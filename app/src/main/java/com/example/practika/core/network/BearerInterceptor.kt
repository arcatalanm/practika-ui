package com.example.practika.core.network

import okhttp3.HttpUrl
import okhttp3.Interceptor
import okhttp3.Response

class BearerInterceptor(private val origin: HttpUrl, private val token: ()->String?, private val expired: (String)->Unit) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request=chain.request()
        val trusted=request.url.host==origin.host && request.url.port==origin.port && request.url.scheme==origin.scheme
        val value=if(trusted && request.url.encodedPath!="/api/v1/auth/login") token() else null
        val authenticated=if(value.isNullOrBlank()) request else request.newBuilder().header("Authorization","Bearer $value").build()
        return chain.proceed(authenticated).also { if(it.code==401 && !value.isNullOrBlank()) expired(value) }
    }
}
