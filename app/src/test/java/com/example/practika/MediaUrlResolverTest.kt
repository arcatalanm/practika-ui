package com.example.practika

import com.example.practika.core.network.resolveMediaUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MediaUrlResolverTest {
    private val servidor = "https://practika.example/".toHttpUrl()

    @Test
    fun completaLaRutaDeUnaImagen() {
        val url = resolveMediaUrl(servidor, "/imagenes/foto.png", allowHttp = false)

        assertEquals("https://practika.example/imagenes/foto.png", url)
    }

    @Test
    fun devuelveNullSiLaRutaEstaVacia() {
        val url = resolveMediaUrl(servidor, "", allowHttp = false)

        assertNull(url)
    }

    @Test
    fun rechazaHttpCuandoSeRequiereHttps() {
        val url = resolveMediaUrl(servidor, "http://practika.example/foto.png", allowHttp = false)

        assertNull(url)
    }
}
