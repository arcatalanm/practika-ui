package com.example.practika.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.practika.data.model.WeatherInfo
import com.example.practika.data.model.temperatureLabel

@Composable
fun WeatherCard(weather: WeatherInfo?, loading: Boolean, error: String?, onRefresh: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    AppCard(color = Color(0xFFFFF5D9), shape = RoundedCornerShape(24.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("EL TIEMPO DE HOY", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF78571A))
                Text(weather?.ubicacion ?: "Antonio Varas 666, Providencia", fontSize = 14.sp, color = Ink)
            }
            if (loading) Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = Blue)
            } else IconButton(onClick = onRefresh, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Rounded.Refresh, "Actualizar el tiempo", tint = Blue)
            }
        }
        if (weather != null) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(temperatureLabel(weather.temperatura), fontSize = 44.sp, lineHeight = 48.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
                    Text(weather.descripcion, fontSize = 16.sp, color = Ink)
                }
                val icon = when (weather.codigo) {
                    0, 1 -> if (weather.esDia) Icons.Rounded.WbSunny else Icons.Rounded.DarkMode
                    45, 48 -> Icons.Rounded.Air
                    51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82 -> Icons.Rounded.WaterDrop
                    71, 73, 75, 77, 85, 86 -> Icons.Rounded.AcUnit
                    95, 96, 99 -> Icons.Rounded.Thunderstorm
                    else -> Icons.Rounded.Cloud
                }
                Icon(icon, null, Modifier.size(56.dp), tint = if (weather.codigo in 0..1 && weather.esDia) Color(0xFFE2A315) else Blue)
            }
            Text("Mín. ${temperatureLabel(weather.minima)}    Máx. ${temperatureLabel(weather.maxima)}", fontSize = 14.sp, color = Ink)
            if (error != null) Text(error, fontSize = 13.sp, color = Color(0xFF78571A))
            Text("Datos del ${weather.horaLocal()} · Hora local", fontSize = 12.sp, color = Muted)
        } else {
            Text(if (loading || error == null) "Consultando el tiempo…" else error, color = Muted, fontSize = 14.sp)
            if (!loading && error != null) TextButton(onClick = onRefresh) { Text("Reintentar") }
        }
        TextButton(onClick = { uriHandler.openUri("https://open-meteo.com/") }, contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp)) {
            Text("Datos: Open-Meteo", fontSize = 12.sp, color = Blue)
        }
    }
}
