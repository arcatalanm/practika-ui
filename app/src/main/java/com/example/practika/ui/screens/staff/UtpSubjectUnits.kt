package com.example.practika.ui.screens.staff

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.practika.data.model.Subject
import com.example.practika.ui.components.*
import com.example.practika.ui.forms.editUnit
import com.example.practika.ui.navigation.Screen
import com.example.practika.ui.state.AppState
import com.example.practika.ui.viewmodel.SubjectsViewModel

@Composable
fun UtpSubjectUnits(subject: Subject,ui: AppState,vm: SubjectsViewModel) {
    val units=ui.units.filter {it.unidad.idAsignatura==subject.id}
    val theme=subjectTheme(subject.nombre)
    LazyColumn(contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(16.dp)) {
        item {SubjectBanner(subject.nombre)}
        item {Text("Unidades de aprendizaje",fontSize=18.sp,fontWeight=FontWeight.ExtraBold)}
        if(units.isEmpty()&&!ui.busy) item {EmptyCard("Esta asignatura aún no tiene unidades","Crea la primera unidad para preparar sus preguntas.", art = subjectEmptyArt(subject.nombre))}
        itemsIndexed(units,key={_,unit->unit.unidad.id}) {index,unit->
            val accent=theme.accents[index%theme.accents.size]
            StudentUnitCard(index+1,unit.unidad.titulo,unit.unidad.descripcion.orEmpty(),accent,
                image={UnitImage(unit.unidad,vm.repository,accent)}) {
                unit.actividades.forEachIndexed {i,evaluation->
                    EvaluationRow("Actividad ${i+1}",evaluation.titulo,false,false,actionLabel="¡Editar!") {
                        vm.open(Screen.EvaluationDetail(evaluation,false,unit.unidad.titulo,i+1,unit.unidad.id))
                    }
                }
                unit.pruebas.forEachIndexed {i,evaluation->
                    EvaluationRow("Prueba ${i+1}",evaluation.titulo,true,false,actionLabel="¡Editar!") {
                        vm.open(Screen.EvaluationDetail(evaluation,true,unit.unidad.titulo,i+1,unit.unidad.id))
                    }
                }
                OutlinedButton({vm.open(Screen.EvaluationDraft(unit.unidad))},enabled=!ui.busy,modifier=androidx.compose.ui.Modifier.fillMaxWidth()) {Text("+ Crear Actividad/Prueba")}
            }
        }
        item {ActionButton("+ Crear unidad",!ui.busy) {vm.editUnit(subject=subject)}}
        item {ParticipantsCard(ui.participants,vm.repository) {vm.open(Screen.SubjectRoster(subject))}}
    }
}
