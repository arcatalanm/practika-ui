package com.example.practika.ui.screens.student

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.practika.R
import com.example.practika.ui.components.*
import com.example.practika.ui.state.AppState
import com.example.practika.ui.viewmodel.CourseRosterViewModel

@Composable
fun CourseRosterScreen(ui: AppState, vm: CourseRosterViewModel) {
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { PageTitle((ui.screen as? com.example.practika.ui.navigation.Screen.SubjectRoster)?.subject?.nombre ?: ui.course?.asignatura.orEmpty(), "Profesores y estudiantes de la asignatura.") }
        if (ui.participants.isEmpty() && !ui.busy && ui.error == null) {
            item { EmptyCard("Todavía no hay personas en esta lista", art = R.drawable.vacio_usuarios) }
        }
        items(ui.participants, key = { it.run }) { person ->
            AppCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    ProfileAvatar(vm.repository.mediaUrl(person.imgPerfil), person.nombreCompleto)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(person.nombreCompleto, fontWeight = FontWeight.Bold)
                        Text(if (person.rol == "PROFESOR") "Profesor" else "Estudiante", color = Muted)
                    }
                }
            }
        }
    }
}
