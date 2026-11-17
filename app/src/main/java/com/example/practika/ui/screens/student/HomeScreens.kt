package com.example.practika.ui.screens.student
import com.example.practika.ui.components.*
import com.example.practika.ui.state.AppState

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable fun HomeScreen(ui: AppState, photoUrl: String?, onPeople: () -> Unit, onReviews: () -> Unit) {
    val user = ui.user ?: return
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        item { AppCard(color = Sky, shape = RoundedCornerShape(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("¡QUÉ BUENO VERTE!", fontSize = 11.sp, color = Blue, fontWeight = FontWeight.Black)
                    Text("¡Hola, ${user.nombre1.ifBlank { user.nombreCompleto.substringBefore(' ') }}!", fontSize = 30.sp, lineHeight = 34.sp, fontWeight = FontWeight.ExtraBold)
                    Text(when (user.rol) {
                        "ESTUDIANTE" -> "¿Qué aprenderemos hoy?"
                        "ADMIN" -> "Aquí administras las cuentas del colegio."
                        else -> "Tu comunidad educativa te espera."
                    }, color = Muted)
                }
                ProfileAvatar(photoUrl, user.nombreCompleto, 88.dp)
            }
        } }
        if (user.rol == "ADMIN") item { AppCard(shape = RoundedCornerShape(24.dp)) {
            Text("Cuentas y secciones", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Crea usuarios (profesores, UTP y estudiantes), asígnales su sección y activa o desactiva cuentas.", color = Muted)
            ActionButton("Ir a Personas", !ui.busy) { onPeople() }
        } }
        if (user.rol == "UTP") item { AppCard(shape = RoundedCornerShape(24.dp)) {
            Text("Prepara el contenido por asignatura", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Entra a Contenido, elige una asignatura y crea unidades con su objetivo de aprendizaje. Prepara actividades, pruebas y materiales para los profesores.", color = Muted)
        } }
        if (user.rol == "PROFESOR") item { AppCard(shape = RoundedCornerShape(24.dp)) {
            Text("El trabajo de tu sección", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Entra a Asignaturas, elige una asignatura y selecciona las actividades y pruebas que trabajarás con tus estudiantes. Allí también puedes revisar sus entregas.", color = Muted)
            ActionButton("Revisar entregas", !ui.busy, onReviews)
        } }
        if (user.rol == "ESTUDIANTE") {
            item { AppCard(shape = RoundedCornerShape(24.dp)) {
                Text("¿Qué aprenderemos hoy?", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
                Text("Entra a Asignaturas y elige una materia para ver tus actividades y pruebas.", color = Muted)
            } }
            item { AppCard(color = Color(0xFFFFF5D9), shape = RoundedCornerShape(24.dp)) { Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(Icons.Rounded.Star, null, tint = Color(0xFF8A6219))
                Text("Aprende a tu ritmo.\n¡Cada intento cuenta!", color = Color(0xFF78571A))
            } } }
        }
    }
}

