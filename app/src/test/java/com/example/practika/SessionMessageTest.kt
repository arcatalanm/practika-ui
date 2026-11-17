package com.example.practika

import com.example.practika.data.repository.userMessage
import com.example.practika.core.validation.UserMessageException
import com.example.practika.core.validation.requireForUser
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class SessionMessageTest {
    private val genericMessage = "Algo salió mal. Por favor, inténtalo más tarde."
    private fun http(code: Int, body: String) =
        HttpException(Response.error<Any>(code, body.toResponseBody("application/json".toMediaType())))

    @Test fun unauthorizedResponsesNeverShowTheTechnicalReason() {
        listOf(
            """{"message":"El token ha expirado"}""",
            """{"detail":"JWT signature verification failed"}""",
            "<html>Error interno</html>",
            ""
        ).forEach { body ->
            assertEquals("La sesión terminó. Inicia sesión otra vez.", http(401, body).userMessage())
        }
    }

    @Test fun serverFailuresShowAGenericMessage() {
        val expected = genericMessage
        listOf(
            http(500, "<html>Internal Server Error</html>"),
            http(502, """{"message":"java.lang.NullPointerException at com.example.Service"}"""),
            http(503, """{"detail":"SQLSTATE[HY000] [2002] Connection refused"}""")
        ).forEach { assertEquals(expected, it.userMessage()) }
    }

    @Test fun serverMessagesAreNeverTrustedEvenWhenTheyLookFriendly() {
        assertEquals(
            genericMessage,
            http(400, """{"message":"La nota debe estar entre 1 y 7."}""").userMessage()
        )
    }

    @Test fun technicalValidationDetailsAreReplaced() {
        val expected = genericMessage
        listOf(
            """{"detail":"SQLSTATE[23000]: Integrity constraint violation"}""",
            """{"message":"KeyError: 'idCursoPortal'"}""",
            """<html><body>Bad Request</body></html>""",
            """{"error":"android.database.sqlite.SQLiteException: no such table: usuarios"}"""
        ).forEach { body -> assertEquals(expected, http(400, body).userMessage()) }
    }

    @Test fun permissionFailuresAreExplainedWithoutDetails() {
        assertEquals(
            "Tu cuenta no tiene permiso para esta acción.",
            http(403, """{"detail":"ROLE_UTP missing scope academic:write"}""").userMessage()
        )
    }

    @Test fun connectivityFailuresNeverMentionDockerOrUsb() {
        val expected = genericMessage
        val failures = listOf(
            IOException("Failed to connect to /127.0.0.1:8080"),
            ConnectException("Failed to connect to /10.0.2.2:8080")
        )
        failures.forEach { failure ->
            val message = failure.userMessage()
            assertEquals(expected, message)
            assertFalse(message.contains("Docker", ignoreCase = true))
            assertFalse(message.contains("USB", ignoreCase = true))
        }
    }

    @Test fun slowConnectionsAlsoGetAGenericMessage() {
        assertEquals(
            genericMessage,
            SocketTimeoutException("timeout").userMessage()
        )
    }

    @Test fun unexpectedFailuresNeverLeakInternalMessages() {
        val expected = genericMessage
        assertEquals(expected, NullPointerException().userMessage())
        assertEquals(expected, IllegalStateException("kotlinx.coroutines.JobCancellationException").userMessage())
    }

    @Test fun ownValidationMessagesAreKept() {
        assertEquals(
            "Completa tu correo o RUN y contraseña.",
            UserMessageException("Completa tu correo o RUN y contraseña.").userMessage()
        )
    }

    @Test fun infrastructureDetailsNeverEscapeInAnyFailureType() {
        listOf("Docker está apagado.", "Conecta el dispositivo por USB.", "Servicio en 192.168.1.2:8080 no disponible.").forEach { detail ->
            listOf(
                IllegalStateException(detail), IllegalArgumentException(detail), IOException(detail),
                *listOf(400, 404, 408, 422, 500, 502, 503).map { http(it, """{"message":"$detail"}""") }.toTypedArray()
            ).forEach { assertEquals(genericMessage, it.userMessage()) }
        }
    }

    @Test fun localValidationExplicitlyMarksItsMessageAsSafe() {
        val failure = runCatching { requireForUser(false) { "Completa tu correo o RUN y contraseña." } }.exceptionOrNull()!!
        assertEquals("Completa tu correo o RUN y contraseña.", failure.userMessage())
    }
}
