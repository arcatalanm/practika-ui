package com.example.practika.ui.screens.staff

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.SystemClock
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.example.practika.core.media.QuestionAudioRecorder
import com.example.practika.core.media.QuestionCapture
import com.example.practika.core.media.ResourceUpload
import com.example.practika.data.model.Material
import com.example.practika.data.repository.PractikaRepository
import com.example.practika.ui.components.*
import com.example.practika.ui.state.QuestionEditorState
import kotlinx.coroutines.delay

@Composable
fun QuestionSupportPanel(draft: QuestionEditorState,enabled: Boolean,repository: PractikaRepository,
    onChange: ((QuestionEditorState)->QuestionEditorState)->Unit,
    onFile: (Uri,String)->Unit,onRemove: (String)->Unit,onPreview: (Material)->Unit,
    onRecording: (Boolean)->Unit,onError: (String)->Unit) {
    val context=LocalContext.current
    var tab by rememberSaveable {mutableStateOf("IMAGEN")}
    var pickKind by rememberSaveable {mutableStateOf("IMAGEN")}
    var cameraUri by rememberSaveable {mutableStateOf<String?>(null)}
    val fileCallback by rememberUpdatedState(onFile)
    val stateCallback by rememberUpdatedState(onRecording)
    val errorCallback by rememberUpdatedState(onError)
    val recorder=remember {QuestionAudioRecorder(context.applicationContext,
        onFinished={fileCallback(it,"AUDIO")},onState={stateCallback(it)},onError={errorCallback(it)})}
    val lifecycle=LocalLifecycleOwner.current.lifecycle
    DisposableEffect(recorder,lifecycle) {
        val observer=LifecycleEventObserver {_,event->if(event==Lifecycle.Event.ON_STOP)recorder.stop()}
        lifecycle.addObserver(observer)
        onDispose {lifecycle.removeObserver(observer);recorder.stop(discard=true)}
    }
    var seconds by remember {mutableIntStateOf(0)}
    var liveWave by remember {mutableStateOf<List<Float>>(emptyList())}
    LaunchedEffect(recorder.recording) {
        seconds=0
        if(recorder.recording)liveWave=emptyList()
        while(recorder.recording) {
            seconds=((SystemClock.elapsedRealtime()-recorder.startedAt)/1000).toInt()
            liveWave=(liveWave+recorder.amplitude()).takeLast(64)
            delay(100)
        }
    }
    val permission=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {granted->
        if(granted) recorder.start() else onError("Para grabar, permite el acceso al micrófono. También puedes subir un audio.")
    }
    val picker=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) {uri->if(uri!=null)onFile(uri,pickKind)}
    val camera=rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) {success->
        val value=cameraUri;cameraUri=null
        if(success && value!=null)onFile(Uri.parse(value),"IMAGEN") else QuestionCapture.remove(context,value)
    }
    fun pick(kind: String) {
        pickKind=kind
        runCatching {picker.launch(if(kind=="IMAGEN") ResourceUpload.imageTypes else ResourceUpload.audioTypes)}
            .onFailure {onError("No se pudo abrir el selector de archivos.")}
    }
    val original=draft.existing?.materiales.orEmpty().filter {it.activo && it.id !in draft.removedMaterialIds}
    val image=if(draft.imageUri!=null) Material(tipo="IMAGEN",titulo="Imagen de la pregunta",contenidoUrl=draft.imageUri)
        else original.firstOrNull {it.tipo=="IMAGEN"}
    val audio=if(draft.audioUri!=null) Material(tipo="AUDIO",titulo="Audio de la pregunta",contenidoUrl=draft.audioUri)
        else original.firstOrNull {it.tipo=="AUDIO"}
    val accent=when(tab){"IMAGEN"->Color(0xFF059669);"AUDIO"->Color(0xFF7C3AED);else->Color(0xFF0284C7)}
    Surface(color=Paper,shape=RoundedCornerShape(18.dp),modifier=Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                listOf("IMAGEN" to "Imagen","AUDIO" to "Audio","TEXTO" to "Texto").forEach {(kind,label)->
                    OutlinedButton({tab=kind},enabled=!recorder.recording,modifier=Modifier.weight(1f),contentPadding=PaddingValues(horizontal=3.dp,vertical=8.dp),
                        shape=RoundedCornerShape(12.dp),colors=ButtonDefaults.outlinedButtonColors(containerColor=if(tab==kind)accent else Color.White,contentColor=if(tab==kind)Color.White else Ink)) {
                        Icon(when(kind){"IMAGEN"->Icons.Rounded.Image;"AUDIO"->Icons.Rounded.VolumeUp;else->Icons.Rounded.Description},null,Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp));Text(label,fontSize=12.sp)
                    }
                }
            }
            Surface(color=accent.copy(alpha=0.06f),shape=RoundedCornerShape(14.dp),modifier=Modifier.fillMaxWidth()) {
                Column(Modifier.padding(10.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                    when(tab) {
                        "IMAGEN" -> {
                            Row(horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                                SupportButton("Cámara",enabled,Modifier.weight(1f)) {
                                    runCatching {
                                        val uri=QuestionCapture.photoUri(context);cameraUri=uri.toString();camera.launch(uri)
                                    }.onFailure {QuestionCapture.remove(context,cameraUri);cameraUri=null;onError("No se pudo abrir la cámara. Puedes subir una imagen.")}
                                }
                                SupportButton("Subir",enabled,Modifier.weight(1f)) {pick("IMAGEN")}
                                SupportButton("Quitar",enabled && image!=null,Modifier.weight(1f)) {onRemove("IMAGEN")}
                            }
                            if(image!=null) {
                                val url=image.contenidoUrl?.takeIf {it.startsWith("content://")} ?: repository.mediaUrl(image.contenidoUrl)
                                AsyncImage(url,"Imagen de apoyo. Toca para ampliar.",Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(12.dp))
                                    .background(Color.White).clickable(enabled=enabled) {onPreview(image)},contentScale=ContentScale.Fit)
                                TextButton({onPreview(image)},enabled=enabled) {Text("Ampliar imagen")}
                            } else Text("Imagen opcional para esta pregunta.",color=Muted,fontSize=12.sp)
                        }
                        "AUDIO" -> {
                            Row(horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                                SupportButton(if(recorder.recording) "Detener" else "Grabar",enabled,Modifier.weight(1f)) {
                                    if(recorder.recording)recorder.stop() else {
                                        onChange {it}
                                        if(ContextCompat.checkSelfPermission(context,Manifest.permission.RECORD_AUDIO)==PackageManager.PERMISSION_GRANTED)recorder.start()
                                        else permission.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                                SupportButton("Subir",enabled && !recorder.recording,Modifier.weight(1f)) {pick("AUDIO")}
                                SupportButton("Retirar",enabled && !recorder.recording && audio!=null,Modifier.weight(1f)) {onRemove("AUDIO")}
                            }
                            if(recorder.recording) {
                                Row(Modifier.fillMaxWidth().background(Color(0xFFFFEDEE),RoundedCornerShape(10.dp)).padding(10.dp),horizontalArrangement=Arrangement.SpaceBetween) {
                                    Text("Grabando audio…",color=Color(0xFFDC2626),fontSize=12.sp)
                                    Text("${seconds/60}:${(seconds%60).toString().padStart(2,'0')}",color=Color(0xFFDC2626),fontSize=12.sp)
                                }
                                AudioWaveform(liveWave,1f)
                            } else if(audio!=null) {
                                val value=audio.contenidoUrl.orEmpty()
                                if(enabled)AudioPreview(if(value.startsWith("content://"))value else repository.mediaUrl(value).orEmpty(),repository)
                                else Text("Audio adjunto",color=Muted,fontSize=12.sp)
                            } else Text("Graba con el micrófono o sube un audio.",color=Muted,fontSize=12.sp)
                        }
                        else -> {
                            Row(verticalAlignment=Alignment.CenterVertically) {
                                Text("Texto de lectura adjunto",Modifier.weight(1f),color=accent,fontSize=12.sp)
                                IconButton({onRemove("TEXTO")},enabled=enabled && (draft.readingText.isNotEmpty()||draft.readingTitle.isNotEmpty()),modifier=Modifier.size(32.dp)) {Icon(Icons.Rounded.Close,"Quitar lectura",Modifier.size(18.dp))}
                            }
                            OutlinedTextField(draft.readingTitle,{value->onChange {it.copy(readingTitle=value)}},label={Text("Título de la lectura")},enabled=enabled,singleLine=true,modifier=Modifier.fillMaxWidth())
                            OutlinedTextField(draft.readingText,{value->onChange {it.copy(readingText=value)}},label={Text("Escribe o pega la lectura")},enabled=enabled,minLines=5,maxLines=12,modifier=Modifier.fillMaxWidth())
                            TextButton({onPreview(Material(tipo="TEXTO",titulo=draft.readingTitle,contenidoTexto=draft.readingText))},enabled=enabled && draft.readingText.isNotBlank()) {Text("Previsualizar lectura")}
                        }
                    }
                }
            }
        }
    }
}

@Composable private fun SupportButton(label: String,enabled: Boolean,modifier: Modifier,onClick: ()->Unit) {
    OutlinedButton(onClick,enabled=enabled,modifier=modifier.heightIn(min=40.dp),shape=RoundedCornerShape(10.dp),contentPadding=PaddingValues(horizontal=4.dp,vertical=7.dp),
        colors=ButtonDefaults.outlinedButtonColors(contentColor=if(label=="Detener")Color(0xFFDC2626) else Blue)) {
        Icon(when(label){"Cámara"->Icons.Rounded.CameraAlt;"Subir"->Icons.Rounded.FileUpload;"Grabar"->Icons.Rounded.Mic;"Detener"->Icons.Rounded.Stop;else->Icons.Rounded.DeleteOutline},null,Modifier.size(13.dp))
        Spacer(Modifier.width(3.dp));Text(label,fontSize=11.sp,maxLines=1)
    }
}
