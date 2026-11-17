package com.example.practika.core.media

import android.content.Context
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import androidx.core.content.FileProvider
import androidx.compose.runtime.*
import java.io.File

object QuestionCapture {
    fun file(context: Context,extension: String): File {
        val dir=File(context.cacheDir,"question-media").apply {mkdirs()}
        dir.listFiles()?.filter {it.lastModified()<System.currentTimeMillis()-86_400_000L}?.forEach {it.delete()}
        return File.createTempFile("question-",extension,dir)
    }
    fun uri(context: Context,file: File): Uri=FileProvider.getUriForFile(context,"${context.packageName}.files",file)
    fun photoUri(context: Context): Uri=uri(context,file(context,".jpg"))
    fun remove(context: Context,value: String?) {
        val uri=value?.let {Uri.parse(it)} ?: return
        if(uri.authority!="${context.packageName}.files" || uri.pathSegments.firstOrNull()!="question_media") return
        val name=uri.lastPathSegment ?: return
        val dir=File(context.cacheDir,"question-media").canonicalFile
        val target=File(dir,name).canonicalFile
        if(target.parentFile==dir && name.startsWith("question-")) target.delete()
    }
}

/** Foreground-only recorder. The composable owner stops it when the activity leaves the foreground. */
class QuestionAudioRecorder(private val context: Context,
    private val onFinished: (Uri)->Unit,private val onState: (Boolean)->Unit,private val onError: (String)->Unit) {
    var recording by mutableStateOf(false)
        private set
    var startedAt by mutableLongStateOf(0L)
        private set
    private var recorder: MediaRecorder?=null
    private var output: File?=null

    @Suppress("DEPRECATION")
    fun start() {
        if(recording) return
        val file=QuestionCapture.file(context,".m4a")
        val media=if(Build.VERSION.SDK_INT>=31) MediaRecorder(context) else MediaRecorder()
        try {
            output=file;recorder=media
            media.setAudioSource(MediaRecorder.AudioSource.MIC)
            media.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            media.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            media.setAudioEncodingBitRate(128000)
            media.setAudioSamplingRate(44100)
            media.setOutputFile(file.absolutePath)
            media.setMaxFileSize(25L*1024*1024)
            media.setOnInfoListener {_,what,_->if(what==MediaRecorder.MEDIA_RECORDER_INFO_MAX_FILESIZE_REACHED) stop()}
            media.setOnErrorListener {_,_,_->stop(discard=true);onError("No se pudo completar la grabación. Inténtalo otra vez.")}
            media.prepare();media.start()
            startedAt=SystemClock.elapsedRealtime();recording=true;onState(true)
        } catch(ex: Exception) {
            runCatching {media.release()};file.delete();recorder=null;output=null
            recording=false;onState(false)
            onError("No se pudo iniciar el micrófono. Revisa el permiso de audio e inténtalo otra vez.")
        }
    }
    fun amplitude(): Float=if(recording)runCatching {(recorder?.maxAmplitude ?: 0)/32768f}.getOrDefault(0f) else 0f
    fun stop(discard: Boolean=false) {
        val media=recorder ?: return
        val file=output
        recorder=null;output=null
        val succeeded=runCatching {if(recording) media.stop()}.isSuccess
        runCatching {media.release()}
        recording=false;onState(false)
        if(!discard && succeeded && file!=null && file.length()>0) onFinished(QuestionCapture.uri(context,file))
        else {
            file?.delete()
            if(!discard) onError("La grabación fue demasiado corta. Graba unos segundos y vuelve a detenerla.")
        }
    }
}
