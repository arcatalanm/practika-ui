package com.example.practika.ui.screens.staff

import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.practika.data.model.Material
import com.example.practika.data.model.Question
import com.example.practika.data.repository.PractikaRepository
import com.example.practika.ui.components.*

@Composable
private fun PreviewFrame(title: String,onClose: ()->Unit,scrollKey: Any?=null,content: @Composable ColumnScope.()->Unit) {
    val scroll=rememberScrollState()
    LaunchedEffect(scrollKey) {scroll.scrollTo(0)}
    Dialog(onClose,properties=DialogProperties(usePlatformDefaultWidth=false)) {
        Surface(Modifier.fillMaxSize().safeDrawingPadding().padding(12.dp),shape=RoundedCornerShape(18.dp),color=Paper) {
            Column(Modifier.padding(18.dp)) {
                Row(verticalAlignment=Alignment.CenterVertically) {
                    Text(title,Modifier.weight(1f),style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold)
                    IconButton(onClose) { Icon(Icons.Rounded.Close,"Cerrar previsualización") }
                }
                HorizontalDivider(Modifier.padding(vertical=12.dp))
                Column(Modifier.weight(1f).verticalScroll(scroll),verticalArrangement=Arrangement.spacedBy(16.dp),content=content)
            }
        }
    }
}

@Composable
fun MaterialPreviewDialog(material: Material,repository: PractikaRepository,onClose: ()->Unit) {
    PreviewFrame(material.titulo ?: "Previsualizar material",onClose) {
        if(material.tipo in listOf("IMAGEN","GIF")) {
            var scale by remember(material.id) { mutableFloatStateOf(1f) }
            var failed by remember(material.id) { mutableStateOf(false) }
            val transform=rememberTransformableState { zoom,_,_->scale=(scale*zoom).coerceIn(1f,4f) }
            Text("Amplía la imagen con dos dedos.",color=Muted)
            Box(Modifier.fillMaxWidth().height(420.dp).clip(RoundedCornerShape(12.dp)).transformable(transform),contentAlignment=Alignment.Center) {
                AsyncImage(material.contenidoUrl?.takeIf {it.startsWith("content://")} ?: repository.mediaUrl(material.contenidoUrl),material.titulo ?: "Imagen de apoyo",
                    Modifier.fillMaxSize().graphicsLayer(scaleX=scale,scaleY=scale),contentScale=ContentScale.Fit,
                    onError={failed=true},onSuccess={failed=false})
            }
            if(failed) Text("No se pudo cargar la imagen. Cierra la vista y vuelve a abrirla.",color=MaterialTheme.colorScheme.error)
            TextButton({scale=1f}) { Text("Restablecer tamaño") }
        } else if(material.tipo=="AUDIO" && material.contenidoUrl?.startsWith("content://")==true) AudioPreview(material.contenidoUrl,repository)
        else MaterialContent(material,repository)
        TextButton(onClose,modifier=Modifier.fillMaxWidth()) { Text("Volver a la pregunta") }
    }
}

@Composable
fun EvaluationStudentPreview(title: String,test: Boolean,questions: List<Question>,repository: PractikaRepository,onClose: ()->Unit) {
    var index by remember {mutableIntStateOf(0)}
    var selected by remember(index) {mutableStateOf<Set<Int>>(emptySet())}
    var answer by remember(index) {mutableStateOf("")}
    PreviewFrame("Vista estudiante",onClose,scrollKey=index) {
        Text(if(test) "Prueba" else "Actividad",color=Blue,style=MaterialTheme.typography.labelLarge)
        Text(title.ifBlank {if(test) "Prueba sin título" else "Actividad sin título"},fontSize=24.sp,fontWeight=FontWeight.Bold)
        if(questions.isEmpty()) {
            EmptyCard("Todavía no hay preguntas","Vuelve al editor para agregar las preguntas.")
            return@PreviewFrame
        }
        val question=questions[index.coerceIn(questions.indices)]
        Text("Pregunta ${index+1} de ${questions.size}",fontWeight=FontWeight.Bold,color=Blue)
        LinearProgressIndicator(progress={(index+1f)/questions.size},modifier=Modifier.fillMaxWidth())
        question.materiales.filter { it.activo }.forEach {material->
            val local=material.contenidoUrl?.takeIf {it.startsWith("content://")}
            if(local!=null && material.tipo=="IMAGEN") AsyncImage(local,material.titulo ?: "Imagen de apoyo",Modifier.fillMaxWidth().height(240.dp),contentScale=ContentScale.Fit)
            else if(local!=null && material.tipo=="AUDIO") AudioPreview(local,repository)
            else MaterialContent(material,repository)
        }
        Text(question.texto,fontSize=22.sp,lineHeight=31.sp,fontWeight=FontWeight.Bold,color=Ink)
        if(question.opciones.isEmpty()) OutlinedTextField(answer,{answer=it},label={Text("Tu respuesta")},minLines=3,modifier=Modifier.fillMaxWidth())
        else question.opciones.forEachIndexed {optionIndex,option->
            Row(verticalAlignment=Alignment.CenterVertically) {
                val toggle={selected=if(question.tipo=="SELECCION_MULTIPLE") {if(optionIndex in selected)selected-optionIndex else selected+optionIndex} else setOf(optionIndex)}
                if(question.tipo=="SELECCION_MULTIPLE") Checkbox(optionIndex in selected,{toggle()}) else RadioButton(optionIndex in selected,toggle)
                Text(option.texto,fontSize=20.sp,modifier=Modifier.padding(start=8.dp))
            }
        }
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(12.dp)) {
            OutlinedButton({index--},enabled=index>0,modifier=Modifier.weight(1f)) {Text("Anterior")}
            Button({if(index<questions.lastIndex)index++ else onClose()},modifier=Modifier.weight(1f)) {Text(if(index<questions.lastIndex) "Siguiente" else "Volver al editor")}
        }
    }
}
