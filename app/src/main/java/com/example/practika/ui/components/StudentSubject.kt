package com.example.practika.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.annotation.DrawableRes
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.practika.R
import com.example.practika.data.model.UnitInfo
import com.example.practika.data.model.User
import com.example.practika.data.repository.PractikaRepository
import java.text.Normalizer
import java.util.Locale

private val CardBorder = Color(0xFFE2E8F0)

/** Colores y banner (en res/drawable-nodpi) de cada asignatura. */
data class SubjectTheme(val from: Color, val to: Color, val edge: Color, val accents: List<Color>, @DrawableRes val banner: Int?)

fun subjectTheme(name: String): SubjectTheme {
    val n = Normalizer.normalize(name, Normalizer.Form.NFD).replace(Regex("\\p{M}"), "").lowercase(Locale.ROOT)
    val purple = Color(0xFF4F46E5); val orange = Color(0xFFF59E0B); val green = Color(0xFF059669); val teal = Color(0xFF0891B2)
    return when {
        "matem" in n -> SubjectTheme(Color(0xFF059669), Color(0xFF06B6D4), Color(0xFF047857), listOf(green, orange, purple), R.drawable.banner_matematicas)
        "leng" in n -> SubjectTheme(Color(0xFF4F46E5), Color(0xFF0EA5E9), Color(0xFF3730A3), listOf(purple, orange, green), R.drawable.banner_lenguaje)
        "hist" in n || "geograf" in n -> SubjectTheme(Color(0xFF7C3AED), Color(0xFFEC4899), Color(0xFF5B21B6), listOf(purple, orange, teal), R.drawable.banner_historia)
        "cien" in n -> SubjectTheme(Color(0xFF0D9488), Color(0xFF65A30D), Color(0xFF0F766E), listOf(teal, orange, purple), R.drawable.banner_ciencias)
        else -> SubjectTheme(Color(0xFF2563EB), Color(0xFF0EA5E9), Color(0xFF1E40AF), listOf(Blue, orange, green), null)
    }
}

@Composable
fun SubjectBanner(name: String) {
    val theme = subjectTheme(name)
    val shape = RoundedCornerShape(24.dp)
    Box(Modifier.fillMaxWidth().background(theme.edge, shape).padding(bottom = 5.dp)) {
        Box(Modifier.fillMaxWidth().clip(shape).background(Brush.linearGradient(listOf(theme.from, theme.to)))) {
            theme.banner?.let { Image(painterResource(it), null, Modifier.matchParentSize(), contentScale = ContentScale.Crop, alpha = 0.25f) }
            Text(name, Modifier.padding(horizontal = 24.dp, vertical = 34.dp), color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

/** Imagen de la unidad: viene del backend (imgUnidad). Si no hay, muestra un icono con el color de la unidad. */
@Composable
fun UnitImage(unit: UnitInfo, repository: PractikaRepository, accent: Color) {
    val url = repository.mediaUrl(unit.imgUnidad)
    Box(Modifier.size(56.dp).clip(RoundedCornerShape(16.dp)).background(accent.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
        if (url != null) AsyncImage(url, unit.titulo, Modifier.fillMaxSize().padding(6.dp), contentScale = ContentScale.Fit)
        else Icon(Icons.Rounded.AutoStories, null, tint = accent, modifier = Modifier.size(30.dp))
    }
}

@Composable
fun StudentUnitCard(
    number: Int, title: String, description: String, accent: Color,
    image: @Composable () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val shape = RoundedCornerShape(24.dp)
    Column(
        Modifier.fillMaxWidth().clip(shape)
            .background(if (expanded) accent.copy(alpha = 0.06f) else Color.White)
            .border(1.5.dp, if (expanded) accent.copy(alpha = 0.30f) else CardBorder, shape)
    ) {
        Row(
            Modifier.fillMaxWidth()
                .clickable(role = Role.Button, onClickLabel = if (expanded) "Cerrar unidad" else "Abrir unidad") { expanded = !expanded }
                .semantics { stateDescription = if (expanded) "Expandida" else "Contraída" }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            image()
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(color = accent, shape = RoundedCornerShape(20.dp)) {
                    Text("UNIDAD $number", Modifier.padding(horizontal = 10.dp, vertical = 3.dp), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                }
                Text(title, color = Ink, fontSize = 17.sp, lineHeight = 22.sp, fontWeight = FontWeight.ExtraBold)
                if (description.isNotBlank()) Text(description, color = Muted, fontSize = 13.sp, lineHeight = 18.sp)
            }
            Box(Modifier.size(40.dp).background(accent.copy(alpha = 0.12f), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                Icon(if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, null, tint = accent)
            }
        }
        AnimatedVisibility(expanded) {
            Column {
                HorizontalDivider(color = accent.copy(alpha = 0.2f))
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
            }
        }
    }
}

@Composable
fun EvaluationRow(label: String, title: String, test: Boolean, student: Boolean, submitted: Boolean = false, actionLabel: String? = null, onClick: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        Modifier.fillMaxWidth().clip(shape).background(Color.White).border(1.dp, CardBorder, shape)
            .clickable(onClick = onClick).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            Modifier.size(52.dp).background(if (test) Color(0xFFECFDF5) else Color(0xFFEFF6FF), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Image(painterResource(if (test) R.drawable.ic_prueba else R.drawable.ic_actividad), null, Modifier.size(38.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(label, color = if (test) Color(0xFF047857) else Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(title, color = Ink, fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.ExtraBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        Button(
            onClick, shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = if (student && submitted) Color(0xFF047857) else Color(0xFF2563EB), contentColor = Color.White),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
        ) { Text(actionLabel ?: when { student && submitted -> "Entregado"; student -> "¡Empezar!"; else -> "Abrir" }, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold) }
    }
}

@Composable
fun ParticipantsCard(participants: List<User>, repository: PractikaRepository, onClick: () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    val students = participants.filter { it.rol == "ESTUDIANTE" }.take(3)
    Row(
        Modifier.fillMaxWidth().clip(shape).background(Color.White).border(1.dp, CardBorder, shape)
            .clickable(onClick = onClick).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (students.isEmpty()) ProfileAvatar(null, "Participantes", 40.dp)
        else Row(horizontalArrangement = Arrangement.spacedBy((-10).dp)) {
            students.forEach { person ->
                Box(Modifier.size(44.dp).background(Color.White, CircleShape).padding(2.dp)) {
                    ProfileAvatar(repository.mediaUrl(person.imgPerfil), person.nombreCompleto, 40.dp)
                }
            }
        }
        Text("Ver participantes", Modifier.weight(1f), color = Ink, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
        Box(Modifier.size(36.dp).background(Color(0xFFE0F2FE), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.ChevronRight, null, tint = Color(0xFF0284C7))
        }
    }
}
