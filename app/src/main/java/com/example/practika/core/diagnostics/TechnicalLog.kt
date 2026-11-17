package com.example.practika.core.diagnostics

import android.util.Log
import com.example.practika.BuildConfig
import java.io.IOException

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
            if (BuildConfig.DEBUG && throwable is IOException) {
                // Ayuda solo para desarrollo: nunca se muestra dentro de la app.
                Log.w(TAG, "¿Backend apagado? Revisa Docker y la conexión USB (Conectar-USB.bat).")
            }
        }
    }
}
