package com.example.practika.ui.screens.student

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.practika.R
import com.example.practika.ui.components.PageTitle
import com.example.practika.ui.components.CourseCard
import com.example.practika.ui.components.EmptyCard
import com.example.practika.ui.navigation.Screen
import com.example.practika.ui.state.AppState
import com.example.practika.ui.viewmodel.CoursesViewModel

@Composable
fun CoursesScreen(ui: AppState, vm: CoursesViewModel) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { PageTitle("Asignaturas", "Elige una asignatura.") }
        if (ui.courses.isEmpty() && !ui.busy && ui.error == null) item {
            EmptyCard("Aún no tienes asignaturas disponibles", "El administrador debe asignarte una sección activa. UTP prepara las asignaturas y sus contenidos.", art = R.drawable.vacio_contenido)
        }
        items(ui.courses, key = { it.id }) { course ->
            CourseCard(course, onClick = { vm.open(Screen.CourseDetail(course.id)) })
        }
    }
}
