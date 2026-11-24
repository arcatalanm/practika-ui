package com.example.practika.core.diagnostics

import android.util.Log
import com.example.practika.BuildConfig
import java.io.IOException
import retrofit2.HttpException
import com.google.gson.JsonParser

/**
 * El detalle técnico de un fallo se escribe únicamente en el registro del dispositivo.
 * Nada de lo que pasa por aquí debe mostrarse en pantalla: el usuario recibe un mensaje
 * humano y accionable, y quien depura el problema lo lee en Logcat.
 */
object TechnicalLog {
    private const val TAG = "Practika"

    fun failure(context: String, throwable: Throwable) {
        runCatching {
            Log.w(TAG, "$context · ${throwable.javaClass.simpleName}: ${throwable.message}", throwable)
            if (BuildConfig.DEBUG && throwable is HttpException) {
                val response = throwable.response()
                val request = response?.raw()?.request
                // No registrar cabeceras, tokens, consultas ni el contenido enviado por el usuario.
                Log.w(TAG, "HTTP ${throwable.code()} · ${request?.method} ${request?.url?.encodedPath}")
                if (throwable.code() in listOf(400, 409, 413, 422) &&
                    request?.url?.encodedPath?.startsWith("/api/v1/content/") == true) {
                    runCatching {
                        // peek conserva el cuerpo para otros consumidores y limita lo que se lee.
                        response?.errorBody()?.source()?.peek()?.use { source ->
                            source.request(2048)
                            val body = source.readUtf8(minOf(source.buffer.size, 2048L))
                            val json = JsonParser.parseString(body).takeIf { it.isJsonObject }?.asJsonObject
                            val reason = listOf("message", "detail", "error").firstNotNullOfOrNull { key ->
                                json?.get(key)?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isString }
                                    ?.asString?.takeIf { it.isNotBlank() }
                            }
                            if (reason != null) Log.w(TAG, "Motivo del rechazo: ${reason.replace(Regex("[\\r\\n\\t]"), " ").take(500)}")
                        }
                    }
                }
            }
            if (BuildConfig.DEBUG && throwable is IOException) {
                // Ayuda solo para desarrollo: nunca se muestra dentro de la app.
                Log.w(TAG, "¿Backend apagado? Revisa Docker y la conexión USB (Conectar-USB.bat).")
            }
        }
    }
}
