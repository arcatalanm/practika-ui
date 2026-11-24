package com.example.practika.ui.screens.staff

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.practika.R
import com.example.practika.data.model.*
import com.example.practika.ui.components.*
import com.example.practika.ui.forms.*
import com.example.practika.ui.state.AppState
import com.example.practika.ui.navigation.Screen
import com.example.practika.ui.viewmodel.ReviewsViewModel

@Composable fun ReviewsScreen(ui: AppState, vm: ReviewsViewModel) {
    var pendingOnly by remember { mutableStateOf(true) }
    val courseId=(ui.screen as? Screen.CourseReviews)?.id
    val selectedCourse=ui.courses.find {it.id==courseId}
    val deliveries=ui.deliveries.filter { !pendingOnly || it.estado=="EN_REVISION" }
    LazyColumn(contentPadding=PaddingValues(20.dp),verticalArrangement=Arrangement.spacedBy(16.dp)) {
        if(selectedCourse!=null) item {SubjectBanner(selectedCourse.asignatura)}
        item { PageTitle("Revisión de trabajos",selectedCourse?.let { "${it.seccion} · Revisa las respuestas y asigna los puntajes pendientes." }
            ?: "Revisa las respuestas escritas de tus estudiantes. Las alternativas se califican automáticamente.") }
        item { Row(horizontalArrangement=Arrangement.spacedBy(12.dp)) {
            FilterChip(pendingOnly,{pendingOnly=true},label={Text("En revisión")},colors=FilterChipDefaults.filterChipColors(containerColor=Color.White))
            FilterChip(!pendingOnly,{pendingOnly=false},label={Text("Todos")},colors=FilterChipDefaults.filterChipColors(containerColor=Color.White))
        } }
        if(deliveries.isEmpty()&&!ui.busy) item { EmptyCard("No hay entregas en esta lista", art = R.drawable.vacio_resultados) }
        items(deliveries,key={it.id}) { delivery ->
            val title=delivery.tituloEvaluacion.ifBlank { "Evaluación ${delivery.idEvaluacionAsignada}" }
            val course=ui.courses.find { it.id==delivery.idCursoPortal }
            ExpandCard(ui.reviewStudents[delivery.runEstudiante] ?: "Estudiante ${delivery.runEstudiante}","$title · Intento ${delivery.numeroIntento}",shape=RoundedCornerShape(24.dp)) {
                Pill(if(delivery.estado=="FINALIZADO")"Finalizado" else "En revisión")
                Text(listOfNotNull(course?.nombre ?: "Curso asignado",course?.seccion?.takeIf { it.isNotBlank() },course?.periodo?.takeIf { it.isNotBlank() },"Versión ${delivery.version}").joinToString(" · "),color=Muted)
                delivery.puntajeTotal?.let { Text("Puntaje total: $it",fontWeight=FontWeight.Bold) }
                delivery.respuestas.forEach { answer ->
                    val question=delivery.preguntas.find { it.id==answer.idPregunta }
                    AppCard(color=Paper) {
                        Text(question?.texto ?: "Pregunta ${answer.idPregunta}",fontWeight=FontWeight.Bold)
                        question?.materiales?.forEach { MaterialContent(it,vm.repository) }
                        if(answer.idsOpciones.isNotEmpty()) question?.opciones?.filter { it.id in answer.idsOpciones }?.forEach { Text("• ${it.texto}") }
                        else Text(answer.textoDesarrollo.orEmpty())
                        if(answer.idsOpciones.isNotEmpty()) Text("Alternativas correctas: ${question?.opciones?.filter { it.esCorrecta==true }?.joinToString { it.texto }.orEmpty()}")
                        Text("${answer.puntajeObtenido ?: "Sin calificar"} / ${question?.puntajeMaximo ?: "—"}")
                        if(delivery.estado=="EN_REVISION") TextButton({ vm.review(answer) },enabled=!ui.busy, shape = androidx.compose.foundation.shape.RoundedCornerShape(6.dp)) { Text(if(answer.estadoRevision=="REVISADA")"Editar puntaje" else "Calificar respuesta") }
                    }
                }
                val latest=ui.deliveries.none { it.runEstudiante==delivery.runEstudiante && it.idEvaluacionAsignada==delivery.idEvaluacionAsignada && it.numeroIntento>delivery.numeroIntento }
                if(delivery.estado=="FINALIZADO" && latest) {
                    if(delivery.permiteReintento) Pill("Nuevo intento autorizado",Mint)
                    else OutlinedButton({vm.allowRetry(delivery)},enabled=!ui.busy, shape = androidx.compose.foundation.shape.RoundedCornerShape(6.dp)){Text("Autorizar otro intento")}
                }
            }
        }
    }
}


