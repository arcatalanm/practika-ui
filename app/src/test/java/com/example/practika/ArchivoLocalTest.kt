package com.example.practika

import com.example.practika.core.network.resolveMediaUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import org.junit.Assert.assertNull
import org.junit.Test

class ArchivoLocalTest {
    @Test
    fun rechazaUnaImagenGuardadaEnElDispositivo() {
        val servidor = "https://practika.example/".toHttpUrl()

        val url = resolveMediaUrl(servidor, "file:///foto.png", allowHttp = false)

        assertNull(url)
    }
}
