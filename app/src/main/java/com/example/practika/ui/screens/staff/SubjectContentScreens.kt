package com.example.practika.ui.screens.staff

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import com.example.practika.R
import com.example.practika.data.model.Subject
import com.example.practika.ui.components.*
import com.example.practika.ui.forms.editUnit
import com.example.practika.ui.navigation.Screen
import com.example.practika.ui.state.AppState
import com.example.practika.ui.viewmodel.*

@Composable fun SubjectsScreen(ui: AppState, vm: SubjectsViewModel) {
    LazyColumn(contentPadding=PaddingValues(20.dp),verticalArrangement=Arrangement.spacedBy(16.dp)) {
        item { PageTitle("Preparar contenido","Elige una asignatura. Después abre una unidad para crear sus actividades y pruebas.") }
        items(ui.subjects,key={it.id}) { subject ->
            AppCard(onClick={vm.open(Screen.SubjectDetail(subject))}) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    SubjectAvatar(subject.nombre)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(subject.nombre, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Ver unidades →", color = Blue)
                    }
                }
            }
        }
        if(ui.subjects.isEmpty()&&!ui.busy) item { EmptyCard("Todavía no hay asignaturas","Las asignaturas aparecerán aquí al configurar el establecimiento.", art = R.drawable.vacio_contenido) }
    }
}

@Composable fun SubjectUnitsScreen(subject: Subject, ui: AppState, vm: SubjectsViewModel) {
    UtpSubjectUnits(subject,ui,vm)
}
