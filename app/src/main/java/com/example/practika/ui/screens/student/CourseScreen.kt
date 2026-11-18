package com.example.practika.ui.screens.student
import com.example.practika.ui.components.*
import com.example.practika.ui.navigation.Screen
import com.example.practika.ui.state.AppState

import androidx.compose.foundation.lazy.itemsIndexed

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.practika.data.model.*
import com.example.practika.ui.viewmodel.*

@Composable fun CourseScreen(ui: AppState,vm: CourseViewModel) {
    if (ui.user?.rol in listOf("UTP", "PROFESOR")) {
        com.example.practika.ui.screens.staff.SectionSubjectScreen(ui, vm)
        return
    }
    val course=ui.course ?: return
    val role=ui.user?.rol.orEmpty()
    val theme=subjectTheme(course.asignatura)
    LazyColumn(contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(16.dp)) {
        item { SubjectBanner(course.asignatura) }
        item { Text("Unidades de aprendizaje",fontSize=18.sp,fontWeight=FontWeight.ExtraBold) }
        if(ui.units.isEmpty()) item { EmptyCard("Tu profe está preparando las unidades", art = subjectEmptyArt(course.asignatura)) }
        itemsIndexed(ui.units,key={_,u->u.unidad.id}) { i,unit ->
            val accent=theme.accents[i % theme.accents.size]
            StudentUnitCard(i+1,unit.unidad.titulo,unit.unidad.descripcion.orEmpty(),accent,
                image={ UnitImage(unit.unidad,vm.repository,accent) }) {
                unit.actividades.forEachIndexed { idx,item ->
                    EvaluationRow("Actividad ${idx+1}",item.titulo,false,role=="ESTUDIANTE",
                        submitted=item.idEvaluacionAsignada?.let { it in ui.submittedEvaluationIds } == true) {
                        vm.open(Screen.EvaluationDetail(item,false,unit.unidad.titulo,idx+1,unit.unidad.id))
                    }
                }
                unit.pruebas.forEachIndexed { idx,item ->
                    EvaluationRow("Prueba ${idx+1}",item.titulo,true,role=="ESTUDIANTE",
                        submitted=item.idEvaluacionAsignada?.let { it in ui.submittedEvaluationIds } == true) {
                        vm.open(Screen.EvaluationDetail(item,true,unit.unidad.titulo,idx+1,unit.unidad.id))
                    }
                }
            }
        }
        item { ParticipantsCard(ui.participants, vm.repository) { vm.open(Screen.CourseRoster(course.id)) } }
    }
}
@Composable fun UnitBlock(unit: UnitDetail,vm: ContentViewModel,role: String) {
    LearningUnitCard(unit.unidad.titulo, unit.unidad.descripcion.orEmpty()) { UnitContents(unit,vm,role) }
}
@Composable fun UnitContents(unit: UnitDetail,vm: ContentViewModel,role: String) {
    ExpandCard("Actividades") {
        unit.actividades.forEachIndexed { index,item -> EvaluationTile(item,false,index+1,unit.unidad,vm,role=="ESTUDIANTE") }
    }
    ExpandCard("Pruebas") {
        unit.pruebas.forEachIndexed { index,item -> EvaluationTile(item,true,index+1,unit.unidad,vm,role=="ESTUDIANTE") }
    }
}
@Composable private fun EvaluationTile(item: Evaluation,test: Boolean,number: Int,unit: UnitInfo,vm: ContentViewModel,student: Boolean) {
    AppCard(color=Paper,onClick={vm.open(Screen.EvaluationDetail(item,test,unit.titulo,number,unit.id))}) {
        Text("${if(test)"Prueba" else "Actividad"} $number",fontSize=12.sp,color=Muted)
        Text(item.titulo,fontSize=19.sp,fontWeight=FontWeight.Bold)
        Text("${if(student)"Empezar" else "Abrir"} →",color=Blue,fontWeight=FontWeight.Bold)
    }
}

