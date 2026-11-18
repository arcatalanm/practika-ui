package com.example.practika.ui.screens.student

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.practika.R
import com.example.practika.data.model.*
import com.example.practika.ui.components.MaterialContent
import com.example.practika.ui.navigation.Screen
import com.example.practika.ui.state.AppState
import com.example.practika.ui.viewmodel.EvaluationViewModel

// Colores tomados de las imágenes
private val QBlue = Color(0xFF0284C7)
private val QBlueLight = Color(0xFFE0F2FE)
private val QBlueBorder = Color(0xFFBAE6FD)
private val QBg = Color(0xFFF8FAFC)
private val QBorder = Color(0xFFE2E8F0)
private val QText = Color(0xFF0F172A)
private val QMuted = Color(0xFF64748B)
private val QGreen = Color(0xFF16A34A)
private val QGreenBg = Color(0xFFDCFCE7)
private val QRed = Color(0xFFDC2626)
private val QRedBg = Color(0xFFFEE2E2)

@Composable
fun QuizAttemptScreen(screen: Screen.EvaluationDetail, ui: AppState, vm: EvaluationViewModel) {
    val questions = screen.item.preguntas
    val total = questions.size
    var index by rememberSaveable(screen.item.id) { mutableIntStateOf(0) }
    var hint by remember { mutableStateOf<String?>(null) }
    val question = questions[index.coerceIn(0, total - 1)]
    val last = index == total - 1
    val scroll = rememberScrollState()
    LaunchedEffect(index) { scroll.scrollTo(0) }
    BackHandler(enabled = index > 0) { index-- }

    Column(Modifier.fillMaxSize().background(QBg)) {
        QuizHeader(index, total)
        Column(
            Modifier.weight(1f).verticalScroll(scroll).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            question.materiales.filter { it.activo }.forEach { MaterialCard(it, vm) }
            QuestionCard(question, ui, vm)
        }
        Surface(color = Color.White, shadowElevation = 8.dp) {
            Column(Modifier.padding(16.dp)) {
                hint?.let { Text(it, color = QRed, fontSize = 13.sp, modifier = Modifier.padding(bottom = 8.dp)) }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = { hint = null; index-- },
                        enabled = index > 0 && !ui.busy,
                        modifier = Modifier.weight(1f).height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(2.dp, QBorder),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = QText)
                    ) { Text("Volver", fontWeight = FontWeight.Bold, fontSize = 16.sp) }
                    Button(
                        onClick = {
                            if (!last) { hint = null; index++ }
                            else {
                                val firstPending = questions.indexOfFirst { ui.draft[it.id]?.complete(it) != true }
                                if (firstPending == -1) vm.submit()
                                else { index = firstPending; hint = "Responde esta pregunta para poder enviar." }
                            }
                        },
                        enabled = !ui.busy,
                        modifier = Modifier.weight(1f).height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = QBlue, contentColor = Color.White)
                    ) { Text(if (last) "¡Enviar!" else "Siguiente", fontWeight = FontWeight.Bold, fontSize = 16.sp) }
                }
            }
        }
    }
}

@Composable
private fun QuizHeader(index: Int, total: Int) {
    val progress by animateFloatAsState((index + 1f) / total, label = "progreso")
    Surface(
        color = QBlue,
        shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
        shadowElevation = 4.dp
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 18.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Pregunta ${index + 1} de $total", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Surface(color = Color.White.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp)) {
                    Text("${(index + 1) * 100 / total}%", Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                color = Color.White,
                trackColor = Color.White.copy(alpha = 0.3f),
                strokeCap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun MaterialCard(material: Material, vm: EvaluationViewModel) {
    val (label, icon) = when (material.tipo.uppercase()) {
        "TEXTO" -> "TEXTO DE LECTURA" to Icons.AutoMirrored.Rounded.MenuBook
        "VIDEO" -> "VIDEO EXPLICATIVO" to Icons.Rounded.PlayCircle
        "IMAGEN", "GIF" -> "ILUSTRACIÓN" to Icons.Rounded.Image
        "AUDIO" -> "AUDIO" to Icons.Rounded.Headphones
        else -> "DOCUMENTO" to Icons.Rounded.Description
    }
    Surface(
        color = Color(0xFFF0F9FF), shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, QBlueBorder), modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(icon, null, tint = QBlue, modifier = Modifier.size(18.dp))
                Text(label, color = QBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 0.6.sp)
            }
            if (material.tipo.equals("TEXTO", true)) {
                if (!material.titulo.isNullOrBlank()) Text(material.titulo, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = QText)
                Text(material.contenidoTexto.orEmpty(), fontSize = 15.sp, lineHeight = 24.sp, color = QText)
            } else MaterialContent(material, vm.repository)
        }
    }
}

@Composable
private fun QuestionCard(question: Question, ui: AppState, vm: EvaluationViewModel) {
    val enabled = ui.editing && !ui.busy
    val selectedIds = ui.draft[question.id]?.idsOpciones.orEmpty()
    val multiple = question.tipo == "SELECCION_MULTIPLE"
    val typeLabel = when (question.tipo) {
        "SELECCION_UNICA" -> "Alternativa única"
        "SELECCION_MULTIPLE" -> "Selección múltiple"
        "VERDADERO_FALSO" -> "Verdadero y Falso"
        else -> "Desarrollo"
    }
    Surface(color = Color.White, shape = RoundedCornerShape(20.dp), border = BorderStroke(1.dp, QBorder), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Surface(color = QBlueLight, shape = RoundedCornerShape(20.dp)) {
                    Text(typeLabel, Modifier.padding(horizontal = 12.dp, vertical = 6.dp), color = Color(0xFF075985), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
            Text(question.texto, fontSize = 22.sp, lineHeight = 31.sp, fontWeight = FontWeight.Bold, color = QText)
            if (multiple) Text("Selecciona todas las opciones que correspondan:", color = QMuted, fontSize = 13.sp, fontWeight = FontWeight.Medium)

            when {
                question.opciones.isEmpty() -> OutlinedTextField(
                    value = ui.draft[question.id]?.textoDesarrollo.orEmpty(),
                    onValueChange = { vm.answer(question, text = it) },
                    modifier = Modifier.fillMaxWidth(), minLines = 4, enabled = enabled,
                    shape = RoundedCornerShape(14.dp), label = { Text("Tu respuesta") }
                )
                question.tipo == "VERDADERO_FALSO" -> Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    question.opciones.forEach { option ->
                        val isTrue = option.texto.trim().startsWith("V", ignoreCase = true)
                        TrueFalseCard(option.texto, isTrue, option.id in selectedIds, enabled, Modifier.weight(1f)) { vm.answer(question, option = option.id) }
                    }
                }
                else -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    question.opciones.forEachIndexed { i, option ->
                        OptionRow(('a' + i).toString(), option.texto, option.id in selectedIds, multiple, enabled) { vm.answer(question, option = option.id) }
                    }
                }
            }
        }
    }
}

@Composable
private fun OptionRow(letter: String, text: String, selected: Boolean, multiple: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        Modifier.fillMaxWidth().clip(shape)
            .background(if (selected) QBlueLight else Color.White)
            .border(2.dp, if (selected) QBlue else QBorder, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (multiple) Indicator(selected, square = true)
        else Box(Modifier.size(32.dp).background(QBg, CircleShape), contentAlignment = Alignment.Center) {
            Text(letter, fontWeight = FontWeight.Bold, color = QText, fontSize = 14.sp)
        }
        Text(text, Modifier.weight(1f), fontSize = 20.sp, color = QText)
        if (!multiple) Indicator(selected, square = false)
    }
}

@Composable
private fun Indicator(selected: Boolean, square: Boolean) {
    val shape = if (square) RoundedCornerShape(7.dp) else CircleShape
    Box(
        Modifier.size(26.dp).background(if (selected) QBlue else Color.White, shape).border(2.dp, if (selected) QBlue else Color(0xFFCBD5E1), shape),
        contentAlignment = Alignment.Center
    ) { if (selected) Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(16.dp)) }
}

@Composable
private fun TrueFalseCard(label: String, isTrue: Boolean, selected: Boolean, enabled: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    val tint = if (isTrue) QGreen else QRed
    Column(
        modifier.clip(shape).background(if (selected) tint.copy(alpha = 0.06f) else Color.White)
            .border(2.dp, if (selected) tint else QBorder, shape)
            .clickable(enabled = enabled, onClick = onClick).padding(vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(Modifier.size(48.dp).background(if (isTrue) QGreenBg else QRedBg, CircleShape), contentAlignment = Alignment.Center) {
            Icon(if (isTrue) Icons.Rounded.Check else Icons.Rounded.Close, null, tint = tint)
        }
        Text(label, fontWeight = FontWeight.Bold, color = QText, fontSize = 16.sp)
    }
}

@Composable
fun SubmitSuccessDialog(onDone: () -> Unit) {
    val done by rememberUpdatedState(onDone)
    LaunchedEffect(Unit) { kotlinx.coroutines.delay(2200); done() }
    androidx.compose.ui.window.Dialog(
        onDismissRequest = {},
        properties = androidx.compose.ui.window.DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Surface(shape = RoundedCornerShape(24.dp), color = Color.White) {
            Column(Modifier.padding(horizontal = 28.dp, vertical = 32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Image(painterResource(R.drawable.exito_entrega), null, Modifier.size(156.dp), contentScale = ContentScale.Fit)
                Text("¡Respuestas enviadas!", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = QText)
                Text("Puedes ver el estado de tu trabajo en la actividad.", color = QMuted, fontSize = 14.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
        }
    }
}
