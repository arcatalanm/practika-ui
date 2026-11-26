package com.example.practika.data.model

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

data class WeatherInfo(
    val ubicacion: String,
    val temperatura: Double,
    val minima: Double,
    val maxima: Double,
    val codigo: Int,
    val esDia: Boolean,
    val descripcion: String,
    val observadoEn: String,
    val zonaHoraria: String,
    val fuente: String
) {
    fun horaLocal(): String = runCatching {
        LocalDateTime.parse(observadoEn).format(DateTimeFormatter.ofPattern("dd/MM · HH:mm"))
    }.getOrDefault("")
}

fun temperatureLabel(value: Double): String = "${value.roundToInt()}°C"
