package com.example.practika.ui.components

import androidx.annotation.DrawableRes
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

private fun normalizedSubject(name: String) =
    Normalizer.normalize(name, Normalizer.Form.NFD).replace(Regex("\\p{M}"), "").lowercase(Locale.ROOT)

fun subjectTheme(name: String): SubjectTheme {
    val n = normalizedSubject(name)
    val purple = Color(0xFF7C3AED); val orange = Color(0xFFF59E0B); val teal = Color(0xFF0891B2); val green = Color(0xFF22C55E)
    return when {
        "matem" in n -> SubjectTheme(Color(0xFF2563EB), Color(0xFF38BDF8), Color(0xFF1E40AF), listOf(Color(0xFF2563EB), orange, purple), R.drawable.asig_mate_banner)
        "leng" in n -> SubjectTheme(Color(0xFFEC4899), Color(0xFFF9A8D4), Color(0xFFBE185D), listOf(Color(0xFFEC4899), orange, purple), R.drawable.asig_leng_banner)
        "hist" in n || "geograf" in n -> SubjectTheme(Color(0xFFF59E0B), Color(0xFFFDE68A), Color(0xFFB45309), listOf(Color(0xFFF59E0B), Color(0xFFEF4444), teal), R.drawable.asig_hist_banner)
        "cien" in n -> SubjectTheme(Color(0xFF22C55E), Color(0xFF86EFAC), Color(0xFF15803D), listOf(green, teal, purple), R.drawable.asig_cien_banner)
        else -> SubjectTheme(Color(0xFF375CCE), Color(0xFF0EA5E9), Color(0xFF2947A3), listOf(Blue, orange, green), null)
    }
}

fun subjectIcon(name: String): Int? {
    val n = normalizedSubject(name)
    return when {
        "matem" in n -> R.drawable.asig_mate_icono
        "leng" in n -> R.drawable.asig_leng_icono
        "hist" in n || "geograf" in n -> R.drawable.asig_hist_icono
        "cien" in n -> R.drawable.asig_cien_icono
        else -> null
    }
}

fun subjectEmptyArt(name: String): Int {
    val n = normalizedSubject(name)
    return when {
        "matem" in n -> R.drawable.asig_mate_vacio
        "leng" in n -> R.drawable.asig_leng_vacio
        "hist" in n || "geograf" in n -> R.drawable.asig_hist_vacio
        "cien" in n -> R.drawable.asig_cien_vacio
        else -> R.drawable.vacio_contenido
    }
}

@Composable
fun SubjectBanner(name: String) {
    val theme = subjectTheme(name)
    val shape = RoundedCornerShape(24.dp)
    Box(Modifier.fillMaxWidth().background(theme.edge, shape).padding(bottom = 5.dp)) {
        Box(Modifier.fillMaxWidth().clip(shape).background(Brush.linearGradient(listOf(theme.from, theme.to)))) {
            theme.banner?.let { Image(painterResource(it), null, Modifier.matchParentSize(), contentScale = ContentScale.Crop) }
            Box(Modifier.matchParentSize().background(Brush.horizontalGradient(
                0f to theme.edge.copy(alpha = 0.96f),
                0.5f to theme.edge.copy(alpha = 0.78f),
                0.78f to theme.edge.copy(alpha = 0.24f),
                1f to Color.Transparent
            )))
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
    summary: String? = null,
    initiallyExpanded: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    var expanded by rememberSaveable { mutableStateOf(initiallyExpanded) }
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
                summary?.let { Text(it, color = Ink, fontSize = 12.sp, lineHeight = 17.sp, fontWeight = FontWeight.SemiBold) }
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
