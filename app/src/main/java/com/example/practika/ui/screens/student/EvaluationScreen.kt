package com.example.practika.ui.screens.student
import com.example.practika.ui.components.*
import com.example.practika.ui.navigation.Screen
import com.example.practika.ui.state.AppState

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.practika.R
import com.example.practika.data.model.*
import com.example.practika.ui.viewmodel.*

@Composable fun EvaluationScreen(screen: Screen.EvaluationDetail,ui: AppState,vm: EvaluationViewModel) {
    if (ui.user?.rol == "UTP") {
        com.example.practika.ui.screens.staff.EvaluationEditorScreen(screen, ui, vm)
        return
    }
    val student=ui.user?.rol=="ESTUDIANTE"
    val status=ui.submission
    val completed=screen.item.preguntas.count { ui.draft[it.id]?.complete(it)==true }
    val total=screen.item.preguntas.size

    if (student && status != null && ui.editing && total > 0) {
    QuizAttemptScreen(screen, ui, vm)
    return
    }
    
    val listState=rememberLazyListState()
    var previousEditing by remember { mutableStateOf(ui.editing) }
    LaunchedEffect(ui.editing,status?.ultimaEntrega?.id) {
        if(previousEditing!=ui.editing && status!=null) listState.scrollToItem(0)
        previousEditing=ui.editing
    }
    val progress by animateFloatAsState(if(total==0)0f else completed.toFloat()/total,label="Avance del intento")
    LazyColumn(state=listState,contentPadding=PaddingValues(20.dp),verticalArrangement=Arrangement.spacedBy(20.dp)) {
        item { PageTitle(screen.item.titulo,screen.unitTitle) }
        if(student && status==null) { item { if(!ui.busy)EmptyCard("No pudimos cargar tu intento","Usa Reintentar para volver a conectar.", art = R.drawable.error_timeout, artHeight = 130.dp) };return@LazyColumn }
        if(student && status!=null) {
            item { AppCard(color=if(completed==total&&total>0)Mint else Color.White) {
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text(if(ui.editing)"Tu avance" else "Trabajo enviado",fontSize=20.sp,fontWeight=FontWeight.Bold);Text("${if(total==0)0 else completed*100/total}%",fontSize=25.sp,fontWeight=FontWeight.Bold,color=Blue)}
                LinearProgressIndicator(progress={progress},modifier=Modifier.fillMaxWidth().height(14.dp),color=Blue,trackColor=Sky)
                Text("$completed de $total preguntas ${if(ui.editing)"completas" else "enviadas"}",color=Muted)
                Pill("Intento ${if(ui.editing)status.intentosUsados+1 else status.ultimaEntrega?.numeroIntento ?: status.intentosUsados} de ${status.maxIntentos} de ${if(screen.test)"esta prueba" else "esta actividad"}")
                if(status.hayRespuestasAnteriores)Text("Tus intentos anteriores se conservan.",fontSize=13.sp,color=Muted)
                status.ultimaEntrega?.let { delivery ->
                    Pill(if(delivery.estado=="FINALIZADO") "¡Revisado!" else "Tu profe lo está revisando", if(delivery.estado=="FINALIZADO")Mint else Sky)
                    delivery.puntajeTotal?.let { Text("Puntaje: $it de ${screen.item.preguntas.sumOf { q -> q.puntajeMaximo }}",fontWeight=FontWeight.Bold) }
                }
            } }
        }
        items(screen.item.preguntas,key={it.id}) { question ->
            AppCard {
                Text("Pregunta ${screen.item.preguntas.indexOf(question)+1}",color=Blue,fontWeight=FontWeight.ExtraBold)
                Text(question.texto,fontSize=21.sp,lineHeight=29.sp,fontWeight=FontWeight.Bold)
                if(!ui.editing && status?.ultimaEntrega?.estado=="FINALIZADO") {
                    status.ultimaEntrega.respuestas.firstOrNull { it.idPregunta==question.id }?.puntajeObtenido?.let {
                        Pill("Puntaje: $it de ${question.puntajeMaximo}",Mint)
                    }
                }
                question.materiales.filter { it.activo }.forEach { MaterialContent(it,vm.repository) }
                if(question.opciones.isEmpty()) OutlinedTextField(ui.draft[question.id]?.textoDesarrollo.orEmpty(),{vm.answer(question,text=it)},modifier=Modifier.fillMaxWidth(),minLines=3,enabled=student&&ui.editing&&!ui.busy,label={Text("Tu respuesta")})
                else question.opciones.forEach { option ->
                    val selected=option.id in ui.draft[question.id]?.idsOpciones.orEmpty()
                    Surface(color=if(selected)Sky else Paper,shape=androidx.compose.foundation.shape.RoundedCornerShape(16.dp)) {
                        Row(Modifier.fillMaxWidth().heightIn(min=58.dp).clickable(enabled=student&&ui.editing&&!ui.busy){vm.answer(question,option=option.id)}.padding(12.dp),verticalAlignment=Alignment.CenterVertically) {
                            if(question.tipo=="SELECCION_MULTIPLE")Checkbox(selected,null,enabled=student&&ui.editing&&!ui.busy) else RadioButton(selected,null,enabled=student&&ui.editing&&!ui.busy)
                            Spacer(Modifier.width(10.dp))
                            Text(option.texto,Modifier.weight(1f),fontSize=17.sp)
                        }
                    }
                }
            }
        }
        if(student && status!=null) item {
            if(ui.editing) {
                Text(if(total>0&&completed==total)"Enviarás todas las respuestas juntas y usarás un intento." else "Completa todas las preguntas antes de enviar.",color=Muted,modifier=Modifier.padding(bottom=12.dp))
                ActionButton(if(ui.busy)"Enviando tu trabajo…" else "Enviar mi trabajo",!ui.busy&&total>0&&completed==total){vm.submit()}
            } else {
                if(status.ultimaEntrega!=null)Pill("Tu trabajo completo fue enviado",Mint)
                if(status.puedeReintentar) {
                    val left=(status.maxIntentos-status.intentosUsados).coerceAtLeast(1)
                    Spacer(Modifier.height(16.dp))
                    Text(if(left==1)"Te queda 1 intento." else "Te quedan $left intentos.",color=Muted,modifier=Modifier.padding(bottom=8.dp))
                    ActionButton("¡Quiero intentarlo otra vez!",!ui.busy){vm.newAttempt()}
                }
                else Text(if(status.ultimaEntrega?.estado=="EN_REVISION")"¡Listo! Tu profe va a revisar tu trabajo." else "Ya usaste todos tus intentos. Pídele a tu profe otro intento.",color=Muted)
            }
        }
    }
}
