package com.example.practika.ui.screens.staff

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.practika.data.model.Subject
import com.example.practika.ui.components.*
import com.example.practika.ui.forms.*
import com.example.practika.ui.navigation.Screen
import com.example.practika.ui.state.AppState
import com.example.practika.ui.viewmodel.CourseViewModel

@Composable
fun SectionSubjectScreen(ui: AppState, vm: CourseViewModel) {
    val course = ui.course ?: return
    val subject = Subject(course.idAsignatura, course.asignatura)
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        item { SubjectOverview(course.asignatura, course.descripcion, course.seccion) }
        item {
            AppCard {
                Text("Trabajo de la sección", style=MaterialTheme.typography.titleMedium, fontWeight=FontWeight.Bold)
                ActionButton("Revisar entregas", !ui.busy) { vm.open(Screen.CourseReviews(course.id)) }
            }
        }
        item { PageTitle("Unidades de aprendizaje", "Selecciona las actividades o pruebas para tu sección.") }
        if (ui.units.isEmpty() && !ui.busy) item {
            EmptyCard("Todavía no hay unidades", "UTP prepara las unidades y sus evaluaciones para esta asignatura.", art = subjectEmptyArt(course.asignatura))
        }
        items(ui.units, key = { it.unidad.id }) { unit ->
            LearningUnitCard(unit.unidad.titulo, unit.unidad.descripcion.orEmpty()) {
                ActionButton("Ver actividades y pruebas", !ui.busy) { vm.open(Screen.UnitContent(unit.unidad.id, subject, course.id)) }
            }
        }
        item { ParticipantsCard(ui.participants, vm.repository) { vm.open(Screen.CourseRoster(course.id)) } }
    }
}
