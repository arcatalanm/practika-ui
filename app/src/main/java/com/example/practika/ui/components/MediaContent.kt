package com.example.practika.ui.components

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.example.practika.data.repository.PractikaRepository
import com.example.practika.data.model.Material
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable fun MaterialContent(material: Material, repository: PractikaRepository) {
    val url=repository.mediaUrl(material.contenidoUrl)
    val opener=LocalUriHandler.current
    Column(verticalArrangement=Arrangement.spacedBy(10.dp)) {
        if(!material.titulo.isNullOrBlank()) Text(material.titulo,color=Muted,style=MaterialTheme.typography.labelLarge)
        when(material.tipo.uppercase()) {
            "TEXTO" -> AppCard(color=Color(0xFFFFF6E2)) { Text(material.contenidoTexto.orEmpty(),fontSize=21.sp,lineHeight=35.sp) }
            "IMAGEN","GIF" -> if(url!=null) {
                var failed by remember(url) { mutableStateOf(false) }
                AsyncImage(url,material.titulo ?: "Imagen de la pregunta",Modifier.fillMaxWidth().heightIn(min=120.dp,max=320.dp).clip(RoundedCornerShape(18.dp)),contentScale=ContentScale.Fit,onError={failed=true},onSuccess={failed=false})
                if(failed) Text("No se pudo cargar esta imagen. Intenta abrir el curso otra vez.",color=MaterialTheme.colorScheme.error)
                if(url.endsWith("/tierra.gif")) TextButton({opener.openUri("https://commons.wikimedia.org/wiki/File:Rotating_earth_(large).gif")}, shape = androidx.compose.foundation.shape.RoundedCornerShape(6.dp)) { Text("GIF: Marvel / Wikimedia · CC BY-SA 3.0",fontSize=11.sp) }
            } else Text("El recurso necesita una dirección válida.")
            "VIDEO" -> if(url!=null) MediaPlayer(url,false,repository) else Text("El recurso necesita una dirección válida.")
            "AUDIO" -> if(url!=null) AudioPreview(url,repository) else Text("El recurso necesita una dirección válida.")
            "PDF" -> if(url!=null) PdfContent(url,repository) else Text("El documento necesita una dirección válida.")
            "DOCUMENTO" -> if(url?.substringBefore('?')?.endsWith(".pdf",true)==true) PdfContent(url,repository) else if(url!=null) OutlinedButton({opener.openUri(url)}, shape = androidx.compose.foundation.shape.RoundedCornerShape(6.dp)) { Text("Abrir documento") }
            else -> if(url!=null) OutlinedButton({opener.openUri(url)}, shape = androidx.compose.foundation.shape.RoundedCornerShape(6.dp)) { Text("Abrir enlace ↗") }
        }
    }
}

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable private fun MediaPlayer(url: String, audio: Boolean, repository: PractikaRepository) {
    val context=LocalContext.current;val lifecycle=LocalLifecycleOwner.current.lifecycle
    val windowFocused=LocalWindowInfo.current.isWindowFocused
    val uri=remember(url) { runCatching { android.net.Uri.parse(url) }.getOrNull() }
    val host=uri?.host.orEmpty().removePrefix("www.")
    val embed=remember(url) {
        when(host) {
            "youtube.com","m.youtube.com","youtube-nocookie.com","youtu.be" -> {
                val id=if(host=="youtu.be")uri?.pathSegments?.firstOrNull() else uri?.getQueryParameter("v") ?: uri?.pathSegments?.takeIf { it.firstOrNull() in listOf("embed","shorts") }?.getOrNull(1)
                if(id?.matches(Regex("[a-zA-Z0-9_-]{11}"))==true) "https://www.youtube-nocookie.com/embed/$id" else null
            }
            "vimeo.com","player.vimeo.com" -> uri?.pathSegments?.firstOrNull { it.all(Char::isDigit) }?.let { "https://player.vimeo.com/video/$it" }
            else -> null
        }
    }
    if(embed!=null) {
        AndroidView(factory={ctx -> WebView(ctx).apply {
            settings.javaScriptEnabled=true;settings.allowFileAccess=false;settings.allowContentAccess=false
            settings.mediaPlaybackRequiresUserGesture=true
            webViewClient=WebViewClient()
            loadDataWithBaseURL(embed,"<html><meta name='viewport' content='width=device-width,initial-scale=1'><body style='margin:0'><iframe width='100%' height='100%' style='border:0' src='$embed' allowfullscreen></iframe></body></html>","text/html","UTF-8",null)
        }},modifier=Modifier.fillMaxWidth().aspectRatio(16f/9f).clip(RoundedCornerShape(16.dp)),onRelease={it.stopLoading();it.destroy()})
        return
    }
    var error by remember(url) { mutableStateOf(false) }
    val player=remember(url) {
        val data=DefaultDataSource.Factory(context,OkHttpDataSource.Factory(repository.http))
        ExoPlayer.Builder(context).setMediaSourceFactory(DefaultMediaSourceFactory(data)).build().apply {
            setMediaItem(MediaItem.fromUri(url))
            addListener(object : Player.Listener { override fun onPlayerError(e: PlaybackException) { error=true } })
            prepare();playWhenReady=false
        }
    }
    LaunchedEffect(windowFocused,player) {if(!windowFocused)player.pause()}
    DisposableEffect(player,lifecycle) {
        val observer=LifecycleEventObserver { _,event -> if(event==Lifecycle.Event.ON_STOP)player.pause() }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer);player.release() }
    }
    AndroidView(factory={PlayerView(it).apply { this.player=player;useController=true;controllerShowTimeoutMs=if(audio)0 else 4000 }},modifier=Modifier.fillMaxWidth().then(if(audio)Modifier.height(110.dp) else Modifier.aspectRatio(16f/9f)).clip(RoundedCornerShape(16.dp)),update={it.player=player})
    if(error) { Text("No se pudo reproducir este recurso.",color=MaterialTheme.colorScheme.error);TextButton({error=false;player.prepare()}, shape = androidx.compose.foundation.shape.RoundedCornerShape(6.dp)){Text("Reintentar carga")} }
}

@Composable fun AudioPreview(uri: String,repository: PractikaRepository) {AudioWavePlayer(uri,repository)}

private class OpenPdf(val file: File) : AutoCloseable {
    private val descriptor=ParcelFileDescriptor.open(file,ParcelFileDescriptor.MODE_READ_ONLY)
    private val renderer=PdfRenderer(descriptor)
    val count=renderer.pageCount
    @Synchronized fun bitmap(index: Int): Bitmap = renderer.openPage(index).use { page ->
        val width=1000;val height=(width.toFloat()*page.height/page.width).toInt().coerceAtLeast(1)
        Bitmap.createBitmap(width,height,Bitmap.Config.ARGB_8888).also { bitmap -> bitmap.eraseColor(android.graphics.Color.WHITE);page.render(bitmap,null,null,PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY) }
    }
    @Synchronized override fun close() { renderer.close();descriptor.close();file.delete() }
}
@Composable private fun PdfContent(url: String, repository: PractikaRepository) {
    var error by remember(url) { mutableStateOf<String?>(null) }
    var page by remember(url) { mutableIntStateOf(0) }
    val document by produceState<OpenPdf?>(null,url) {
        try { val file=repository.pdfFile(url);val pdf=withContext(Dispatchers.IO) { try { OpenPdf(file) } catch(e:Exception){file.delete();throw e} };value=pdf;awaitDispose { pdf.close() } }
        catch(e:Exception) { if(e is kotlinx.coroutines.CancellationException)throw e;error="No se pudo abrir el PDF. Revisa la conexión y el archivo." }
    }
    val bitmap by produceState<Bitmap?>(null,document,page) { value=document?.let { withContext(Dispatchers.IO) { it.bitmap(page) } } }
    if(error!=null) Text(error!!,color=MaterialTheme.colorScheme.error)
    else if(bitmap==null) LinearProgressIndicator(Modifier.fillMaxWidth())
    else {
        Image(bitmap!!.asImageBitmap(),"Página ${page+1} del documento",Modifier.fillMaxWidth().heightIn(max=600.dp),contentScale=ContentScale.Fit)
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
            TextButton({page--},enabled=page>0, shape = androidx.compose.foundation.shape.RoundedCornerShape(6.dp)){Text("← Anterior")};Text("${page+1} / ${document?.count ?: 0}")
            TextButton({page++},enabled=page+1<(document?.count ?: 0), shape = androidx.compose.foundation.shape.RoundedCornerShape(6.dp)){Text("Siguiente →")}
        }
    }
}
