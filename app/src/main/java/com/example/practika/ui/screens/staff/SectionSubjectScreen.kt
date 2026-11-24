package com.example.practika.ui.screens.staff

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.practika.data.model.Subject
import com.example.practika.ui.components.*
import com.example.practika.ui.navigation.Screen
import com.example.practika.ui.state.AppState
import com.example.practika.ui.viewmodel.CourseViewModel

@Composable
fun SectionSubjectScreen(ui: AppState, vm: CourseViewModel) {
    val course = ui.course ?: return
    val subject = Subject(course.idAsignatura, course.asignatura)
    val theme = subjectTheme(course.asignatura)
    val teacher = ui.user?.rol == "PROFESOR"
    var selectedOnly by rememberSaveable(course.id) { mutableStateOf(false) }
    val units = ui.units.filter { unit ->
        !selectedOnly || (unit.actividades + unit.pruebas).any { it.idEvaluacion in ui.selectedEvaluationIds }
    }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { SubjectBanner(course.asignatura) }
        if (course.seccion.isNotBlank() || course.periodo.isNotBlank()) item {
            Text(listOf(course.seccion, course.periodo).filter { it.isNotBlank() }.joinToString(" · "), color = Muted,
                style = MaterialTheme.typography.labelLarge)
        }
        item {
            AppCard(shape = RoundedCornerShape(24.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Rounded.AssignmentTurnedIn, null, tint = Blue, modifier = Modifier.size(32.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Entregas de la sección", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Revisa las respuestas, asigna puntajes y autoriza nuevos intentos.", color = Muted,
                            style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Button({ vm.open(Screen.CourseReviews(course.id)) }, enabled = !ui.busy,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), shape = RoundedCornerShape(12.dp)) {
                    Text("Revisar entregas", fontWeight = FontWeight.Bold)
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Unidades de trabajo", style = MaterialTheme.typography.titleLarge, color = Ink, fontWeight = FontWeight.ExtraBold)
                Text(if (teacher) "Abre una unidad y selecciona las actividades o pruebas que trabajará tu sección."
                    else "Abre una unidad para consultar sus actividades y pruebas.", color = Muted, style = MaterialTheme.typography.bodyMedium)
                if (teacher) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(!selectedOnly, { selectedOnly = false }, label = { Text("Todas") },
                        colors = FilterChipDefaults.filterChipColors(containerColor = Color.White))
                    FilterChip(selectedOnly, { selectedOnly = true }, label = { Text("Con selección") },
                        colors = FilterChipDefaults.filterChipColors(containerColor = Color.White))
                }
            }
        }
        if (units.isEmpty() && !ui.busy) item {
            EmptyCard(if (selectedOnly) "Aún no seleccionas trabajo" else "Todavía no hay unidades",
                if (selectedOnly) "Vuelve a Todas, abre una unidad y selecciona una actividad o prueba para tus estudiantes."
                else "UTP prepara las unidades y sus evaluaciones para esta asignatura.", art = subjectEmptyArt(course.asignatura))
        }
        itemsIndexed(units, key = { _, unit -> unit.unidad.id }) { _, unit ->
            val index = ui.units.indexOfFirst { it.unidad.id == unit.unidad.id }
            val accent = theme.accents[index % theme.accents.size]
            val selectedCount = (unit.actividades + unit.pruebas).count { it.idEvaluacion in ui.selectedEvaluationIds }
            StudentUnitCard(index + 1, unit.unidad.titulo, unit.unidad.descripcion.orEmpty(), accent,
                image = { UnitImage(unit.unidad, vm.repository, accent) },
                summary = "${unit.actividades.size} actividades · ${unit.pruebas.size} pruebas" + if (teacher) " · $selectedCount seleccionadas" else "",
                initiallyExpanded = index == 0) {
                if (unit.actividades.isEmpty() && unit.pruebas.isEmpty()) {
                    Text("UTP está preparando las actividades y pruebas de esta unidad.", color = Muted)
                }
                val evaluations = unit.actividades.mapIndexed { i, evaluation -> Triple(false, i + 1, evaluation) } +
                    unit.pruebas.mapIndexed { i, evaluation -> Triple(true, i + 1, evaluation) }
                evaluations.forEach { (test, number, evaluation) ->
                    val onOpen = { vm.open(Screen.EvaluationDetail(evaluation, test, unit.unidad.titulo, number, unit.unidad.id)) }
                    if (teacher) TeacherEvaluationCard(evaluation, test, evaluation.idEvaluacion in ui.selectedEvaluationIds, !ui.busy,
                        onOpen = onOpen,
                        onSelect = { vm.selectEvaluation(course.id, evaluation, true) },
                        onRemove = { vm.selectEvaluation(course.id, evaluation, false) })
                    else EvaluationRow(if (test) "Prueba $number" else "Actividad $number", evaluation.titulo, test, false, onClick = onOpen)
                }
                OutlinedButton({ vm.open(Screen.UnitContent(unit.unidad.id, subject, course.id)) }, enabled = !ui.busy,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White)) {
                    Text("Ver toda la unidad")
                }
            }
        }
        item { ParticipantsCard(ui.participants, vm.repository) { vm.open(Screen.CourseRoster(course.id)) } }
    }
}
