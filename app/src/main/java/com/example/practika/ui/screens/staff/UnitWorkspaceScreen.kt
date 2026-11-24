package com.example.practika.ui.screens.staff

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.practika.R
import com.example.practika.ui.components.*
import com.example.practika.ui.forms.*
import com.example.practika.ui.navigation.Screen
import com.example.practika.ui.state.AppState
import com.example.practika.ui.viewmodel.UnitContentViewModel

@Composable
fun UnitContentScreen(screen: Screen.UnitContent, ui: AppState, vm: UnitContentViewModel) {
    val picker=rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri->uri?.let {vm.uploadUnitImage(screen.id,it)} }
    val unit=ui.contentUnit?.takeIf {it.unidad.id==screen.id} ?: return
    val author=ui.user?.rol=="UTP"
    val courseId=screen.idCursoPortal
    val teacher=ui.user?.rol=="PROFESOR" && courseId!=null
    var filter by rememberSaveable(screen.id,courseId) {mutableStateOf("TODAS")}
    val evaluations=(unit.actividades.map {false to it}+unit.pruebas.map {true to it})
        .filter { filter=="TODAS" || (it.first && filter=="PRUEBAS") || (!it.first && filter=="ACTIVIDADES") ||
            (teacher && filter=="SELECCIONADAS" && it.second.idEvaluacion in ui.selectedEvaluationIds) }
        .sortedBy {it.second.titulo.lowercase()}
    LazyColumn(Modifier.fillMaxSize(),contentPadding=PaddingValues(20.dp),verticalArrangement=Arrangement.spacedBy(18.dp)) {
        item { Text("${screen.subject.nombre} / Unidad",color=Muted,style=MaterialTheme.typography.labelLarge) }
        item {
            Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                UnitImage(unit.unidad,vm.repository,Blue)
                Column(Modifier.weight(1f)) {PageTitle(unit.unidad.titulo)}
                if(author) ActionsMenu("Datos de la unidad",!ui.busy,listOf(
                    MenuAction("Editar unidad y objetivo") {vm.editUnit(unit.unidad,screen.subject)},
                    MenuAction("Cambiar imagen") {picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))}
                ))
            }
            unit.unidad.descripcion?.takeIf {it.isNotBlank()}?.let {Text(it,color=Muted,modifier=Modifier.padding(top=12.dp))}
        }
        if(author) {
            item { Text("¿Qué quieres preparar?",style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.Bold) }
            item {
                ActionButton("+ Crear Actividad/Prueba",!ui.busy) {vm.open(Screen.EvaluationDraft(unit.unidad))}
            }
            item {Text("Ponle un nombre y continúa dentro para escribir las preguntas y agregar su apoyo.",color=Muted)}
        }
        if(teacher) item {
            AppCard(shape=RoundedCornerShape(24.dp)) {
                Text("Trabajo de la sección",style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.Bold)
                val selectedCount=(unit.actividades+unit.pruebas).count {it.idEvaluacion in ui.selectedEvaluationIds}
                Text("$selectedCount seleccionadas · ${unit.actividades.size} actividades · ${unit.pruebas.size} pruebas",color=Muted)
                Text("Revisa las preguntas antes de seleccionar el contenido. Lo que selecciones quedará disponible para tus estudiantes.",color=Muted,
                    style=MaterialTheme.typography.bodyMedium)
                OutlinedButton({vm.open(Screen.CourseReviews(requireNotNull(courseId)))},enabled=!ui.busy,
                    modifier=Modifier.fillMaxWidth().heightIn(min=48.dp),shape=RoundedCornerShape(12.dp),
                    colors=ButtonDefaults.outlinedButtonColors(containerColor=Color.White)) {
                    Icon(Icons.Rounded.AssignmentTurnedIn,null)
                    Spacer(Modifier.width(8.dp))
                    Text("Revisar entregas de la sección")
                }
            }
        }
        item {
            val filters=listOf("TODAS" to "Todo","ACTIVIDADES" to "Actividades","PRUEBAS" to "Pruebas")+
                if(teacher) listOf("SELECCIONADAS" to "Seleccionadas") else emptyList()
            LazyRow(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                items(filters,key={it.first}) {(key,label)->
                    FilterChip(filter==key,{filter=key},label={Text(label)},
                        colors=FilterChipDefaults.filterChipColors(containerColor=Color.White))
                }
            }
        }
        if(evaluations.isEmpty()&&!ui.busy) item {
            EmptyCard(if(teacher && filter=="SELECCIONADAS") "Aún no seleccionas trabajo en esta unidad" else "No hay contenido en esta lista",
                when {
                    teacher && filter=="SELECCIONADAS" -> "Abre Todo y selecciona una actividad o prueba para tu sección."
                    author -> "Crea una actividad o una prueba para empezar."
                    filter!="TODAS" -> "Prueba con otro filtro para ver el contenido de esta unidad."
                    else -> "UTP está preparando el contenido de esta unidad."
                }, art = R.drawable.vacio_contenido)
        }
        itemsIndexed(evaluations,key={_,pair->pair.second.idEvaluacion ?: "${pair.first}:${pair.second.id}"}) {index,(tests,evaluation)->
            if(teacher) TeacherEvaluationCard(evaluation,tests,evaluation.idEvaluacion in ui.selectedEvaluationIds,!ui.busy,
                onOpen={vm.open(Screen.EvaluationDetail(evaluation,tests,unit.unidad.titulo,index+1,unit.unidad.id))},
                onSelect={vm.selectEvaluation(requireNotNull(courseId),evaluation,true)},
                onRemove={vm.selectEvaluation(requireNotNull(courseId),evaluation,false)})
            else AppCard(shape=RoundedCornerShape(16.dp),onClick={vm.open(Screen.EvaluationDetail(evaluation,tests,unit.unidad.titulo,index+1,unit.unidad.id))}) {
                Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                    Icon(if(tests) Icons.Rounded.Assignment else Icons.Rounded.EditNote,null,tint=Blue)
                    Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(5.dp)) {
                        Text(evaluation.titulo,style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.Bold)
                        Text("${if(tests) "Prueba" else "Actividad"} · ${evaluation.preguntas.size} preguntas${if(!evaluation.estadoActivo) " · Inactiva" else ""}",color=Muted)
                        if(author) Text(if(evaluation.preguntas.isEmpty()) "Escribir primera pregunta" else "Continuar preparando",color=Blue,style=MaterialTheme.typography.labelLarge)
                    }
                    Icon(Icons.Rounded.ChevronRight,null,tint=Blue)
                }
            }
        }
    }
}
