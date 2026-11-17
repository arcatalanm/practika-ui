package com.example.practika.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.example.practika.core.media.AudioWaveformReader
import com.example.practika.data.repository.PractikaRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
fun AudioWavePlayer(url: String,repository: PractikaRepository) {
    if(url.isBlank()) {Text("El audio todavía no está disponible.",color=Muted);return}
    val context=LocalContext.current
    val lifecycle=LocalLifecycleOwner.current.lifecycle
    val focused=LocalWindowInfo.current.isWindowFocused
    var playing by remember(url) {mutableStateOf(false)}
    var buffering by remember(url) {mutableStateOf(false)}
    var failed by remember(url) {mutableStateOf(false)}
    var position by remember(url) {mutableLongStateOf(0L)}
    var duration by remember(url) {mutableLongStateOf(0L)}
    val player=remember(url) {
        val source=DefaultDataSource.Factory(context,OkHttpDataSource.Factory(repository.http))
        ExoPlayer.Builder(context).setMediaSourceFactory(DefaultMediaSourceFactory(source)).build().apply {
            setMediaItem(MediaItem.fromUri(url));prepare();playWhenReady=false
        }
    }
    DisposableEffect(player,lifecycle) {
        val listener=object: Player.Listener {
            override fun onIsPlayingChanged(value: Boolean) {playing=value}
            override fun onPlaybackStateChanged(state: Int) {buffering=state==Player.STATE_BUFFERING}
            override fun onPlayerError(error: PlaybackException) {failed=true;buffering=false}
        }
        val observer=LifecycleEventObserver {_,event->if(event==Lifecycle.Event.ON_STOP)player.pause()}
        player.addListener(listener);lifecycle.addObserver(observer)
        playing=player.isPlaying;buffering=player.playbackState==Player.STATE_BUFFERING
        onDispose {lifecycle.removeObserver(observer);player.removeListener(listener);player.release()}
    }
    LaunchedEffect(focused,player) {if(!focused)player.pause()}
    LaunchedEffect(player) {
        while(true) {
            position=player.currentPosition.coerceAtLeast(0);duration=player.duration.coerceAtLeast(0)
            delay(if(player.isPlaying)100 else 300)
        }
    }
    var waveform by remember(url) {mutableStateOf<List<Float>>(emptyList())}
    LaunchedEffect(url) {
        waveform=try {withContext(Dispatchers.IO) {AudioWaveformReader.read(context.applicationContext,repository,url)}}
            catch(e: CancellationException) {throw e}
            catch(_: Exception) {emptyList()}
    }
    val seek: ((Float)->Unit)?=remember(player,duration,failed) {
        if(duration>0 && !failed) ({ratio: Float->
            val target=(ratio.coerceIn(0f,1f)*duration).toLong()
            player.seekTo(target);position=target
        }) else null
    }
    Surface(color=Sky.copy(alpha=0.65f),shape=RoundedCornerShape(18.dp),modifier=Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.spacedBy(7.dp)) {
            Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                FilledIconButton({
                    if(player.isPlaying)player.pause() else {
                        if(player.playbackState==Player.STATE_ENDED)player.seekTo(0)
                        player.play()
                    }
                },enabled=!failed,modifier=Modifier.size(46.dp)) {
                    if(buffering)CircularProgressIndicator(Modifier.size(21.dp),color=MaterialTheme.colorScheme.onPrimary,strokeWidth=2.dp)
                    else Icon(if(playing)Icons.Rounded.Pause else Icons.Rounded.PlayArrow,if(playing) "Pausar audio" else "Reproducir audio")
                }
                Column(Modifier.weight(1f)) {
                    AudioWaveform(waveform,if(duration>0)position.toFloat()/duration else 0f,onSeek=seek)
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
                        Text(audioTime(position),fontSize=11.sp,color=Muted)
                        Text(audioTime(duration),fontSize=11.sp,color=Muted)
                    }
                }
            }
            if(failed) {
                Text("No se pudo reproducir el audio.",color=MaterialTheme.colorScheme.error,fontSize=12.sp)
                TextButton({failed=false;player.prepare()}) {Text("Reintentar")}
            }
        }
    }
}

@Composable
fun AudioWaveform(amplitudes: List<Float>,progress: Float,modifier: Modifier=Modifier,onSeek: ((Float)->Unit)?=null) {
    val fraction=progress.coerceIn(0f,1f)
    val gestures=if(onSeek==null)Modifier else Modifier
        .pointerInput(onSeek) {detectTapGestures {point->onSeek((point.x/size.width.coerceAtLeast(1)).coerceIn(0f,1f))}}
        .pointerInput(onSeek) {detectHorizontalDragGestures {change,_->change.consume();onSeek((change.position.x/size.width.coerceAtLeast(1)).coerceIn(0f,1f))}}
    Canvas(modifier.fillMaxWidth().height(45.dp).then(gestures).semantics {
        contentDescription="Onda de audio"
        progressBarRangeInfo=ProgressBarRangeInfo(fraction,0f..1f)
        if(onSeek!=null)setProgress {value->onSeek(value.coerceIn(0f,1f));true}
    }) {
        val count=64
        val spacing=size.width/count
        for(i in 0 until count) {
            val sample=if(amplitudes.isEmpty())0f else amplitudes[(i*amplitudes.size/count).coerceAtMost(amplitudes.lastIndex)]
            val height=(sample.coerceIn(0f,1f)*size.height*0.85f).coerceAtLeast(3.dp.toPx())
            val x=(i+0.5f)*spacing
            drawLine(if((i+0.5f)/count<=fraction)Blue else Muted.copy(alpha=0.35f),Offset(x,(size.height-height)/2),Offset(x,(size.height+height)/2),strokeWidth=(spacing*0.5f).coerceAtLeast(1f),cap=StrokeCap.Round)
        }
    }
}

private fun audioTime(milliseconds: Long): String {
    val seconds=milliseconds.coerceAtLeast(0)/1000
    return "${seconds/60}:${(seconds%60).toString().padStart(2,'0')}"
}
