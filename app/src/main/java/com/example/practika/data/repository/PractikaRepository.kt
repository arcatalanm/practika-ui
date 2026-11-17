package com.example.practika.data.repository

import android.content.Context
import com.example.practika.BuildConfig
import com.example.practika.data.api.PractikaApi
import com.example.practika.core.network.BearerInterceptor
import com.example.practika.core.network.resolveMediaUrl
import com.example.practika.core.security.SessionStore
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.*
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class PractikaRepository(private val context: Context) {
    val session = SessionStore(context)
    val baseUrl = BuildConfig.API_BASE_URL.toHttpUrl()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    val http = OkHttpClient.Builder().connectTimeout(15,TimeUnit.SECONDS).readTimeout(35,TimeUnit.SECONDS)
        .addInterceptor(BearerInterceptor(baseUrl,{session.token.value}) { token -> scope.launch { session.clear(token) } }).build()
    val api: PractikaApi = Retrofit.Builder().baseUrl(baseUrl).client(http)
        .addConverterFactory(GsonConverterFactory.create()).build().create(PractikaApi::class.java)

    fun mediaUrl(value: String?): String? = resolveMediaUrl(baseUrl, value, BuildConfig.DEBUG)
    suspend fun pdfFile(url: String): File = withContext(Dispatchers.IO) {
        val file = File.createTempFile("practika-pdf-",".pdf",context.cacheDir)
        try {
            http.newCall(Request.Builder().url(url).build()).execute().use { response ->
                if (!response.isSuccessful) throw IOException("No se pudo cargar el PDF (${response.code}).")
                val body = response.body ?: throw IOException("El documento está vacío.")
                file.outputStream().use { output -> body.byteStream().use { it.copyTo(output) } }
            }
            file
        } catch (e: Exception) { file.delete(); throw e }
    }
}

