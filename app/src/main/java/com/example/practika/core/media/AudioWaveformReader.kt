package com.example.practika.core.media

import android.content.Context
import android.media.AudioFormat
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.SystemClock
import com.example.practika.data.repository.PractikaRepository
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs
import kotlin.math.sqrt
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import okhttp3.Request

/** Decode only the audio envelope. No playback, microphone access or server-side processing. */
object AudioWaveformReader {
    suspend fun read(context: Context,repository: PractikaRepository,url: String): List<Float> {
        var temporary: File?=null
        val extractor=MediaExtractor()
        var codec: MediaCodec?=null
        try {
            val local=Uri.parse(url).scheme=="content"
            if(local) extractor.setDataSource(context,Uri.parse(url),null)
            else {
                val file=File.createTempFile("audio-wave-",".media",context.cacheDir);temporary=file
                repository.http.newCall(Request.Builder().url(url).build()).execute().use {response->
                    check(response.isSuccessful)
                    val body=checkNotNull(response.body)
                    check(body.contentLength()<=25L*1024*1024)
                    body.byteStream().use {input->file.outputStream().use {output->
                        val buffer=ByteArray(8192);var total=0L
                        while(true) {
                            currentCoroutineContext().ensureActive()
                            val count=input.read(buffer);if(count<0)break
                            total+=count;check(total<=25L*1024*1024);output.write(buffer,0,count)
                        }
                    }}
                }
                extractor.setDataSource(file.absolutePath)
            }
            val track=(0 until extractor.trackCount).firstOrNull {extractor.getTrackFormat(it).getString(MediaFormat.KEY_MIME)?.startsWith("audio/")==true}
                ?: return emptyList()
            extractor.selectTrack(track)
            val format=extractor.getTrackFormat(track)
            val mime=checkNotNull(format.getString(MediaFormat.KEY_MIME))
            var duration=if(format.containsKey(MediaFormat.KEY_DURATION))format.getLong(MediaFormat.KEY_DURATION) else 0L
            if(duration<=0) {
                val metadata=MediaMetadataRetriever()
                try {
                    if(local)metadata.setDataSource(context,Uri.parse(url)) else metadata.setDataSource(checkNotNull(temporary).absolutePath)
                    duration=(metadata.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L)*1000
                } finally {metadata.release()}
            }
            if(duration<=0)return emptyList()
            val peaks=FloatArray(64)
            fun accumulate(buffer: ByteBuffer,time: Long,encoding: Int) {
                buffer.order(ByteOrder.LITTLE_ENDIAN)
                val sampleBytes=when(encoding){AudioFormat.ENCODING_PCM_FLOAT,AudioFormat.ENCODING_PCM_32BIT->4;AudioFormat.ENCODING_PCM_8BIT->1;AudioFormat.ENCODING_PCM_24BIT_PACKED->3;else->2}
                var peak=0f
                while(buffer.remaining()>=sampleBytes) {
                    val value=when(encoding) {
                        AudioFormat.ENCODING_PCM_FLOAT->abs(buffer.float).coerceIn(0f,1f)
                        AudioFormat.ENCODING_PCM_32BIT->(abs(buffer.int.toDouble())/2147483648.0).toFloat()
                        AudioFormat.ENCODING_PCM_8BIT->abs(((buffer.get().toInt() and 255)-128)/128f)
                        AudioFormat.ENCODING_PCM_24BIT_PACKED->{
                            val a=buffer.get().toInt() and 255;val b=buffer.get().toInt() and 255;val c=buffer.get().toInt()
                            abs(((c shl 16) or (b shl 8) or a)/8388608f)
                        }
                        else->abs(buffer.short.toInt())/32768f
                    }
                    if(value.isFinite())peak=maxOf(peak,value)
                }
                val bucket=((time.coerceAtLeast(0)*peaks.size)/duration).toInt().coerceIn(peaks.indices)
                peaks[bucket]=maxOf(peaks[bucket],peak)
            }
            if(mime=="audio/raw") {
                val buffer=ByteBuffer.allocateDirect(512*1024)
                val encoding=if(format.containsKey(MediaFormat.KEY_PCM_ENCODING))format.getInteger(MediaFormat.KEY_PCM_ENCODING) else AudioFormat.ENCODING_PCM_16BIT
                while(true) {
                    currentCoroutineContext().ensureActive();buffer.clear()
                    val count=extractor.readSampleData(buffer,0);if(count<0)break
                    buffer.position(0);buffer.limit(count);accumulate(buffer,extractor.sampleTime,encoding);extractor.advance()
                }
            } else {
                val decoder=MediaCodec.createDecoderByType(mime);codec=decoder
                decoder.configure(format,null,null,0);decoder.start()
                val info=MediaCodec.BufferInfo()
                var inputEnded=false;var outputEnded=false;var encoding=AudioFormat.ENCODING_PCM_16BIT
                var lastProgress=SystemClock.elapsedRealtime()
                while(!outputEnded) {
                    currentCoroutineContext().ensureActive()
                    if(SystemClock.elapsedRealtime()-lastProgress>10000)return emptyList()
                    if(!inputEnded) {
                        val inputIndex=decoder.dequeueInputBuffer(10000)
                        if(inputIndex>=0) {
                            lastProgress=SystemClock.elapsedRealtime()
                            val input=checkNotNull(decoder.getInputBuffer(inputIndex));input.clear()
                            val count=extractor.readSampleData(input,0)
                            if(count<0) {decoder.queueInputBuffer(inputIndex,0,0,0,MediaCodec.BUFFER_FLAG_END_OF_STREAM);inputEnded=true}
                            else {decoder.queueInputBuffer(inputIndex,0,count,extractor.sampleTime,0);extractor.advance()}
                        }
                    }
                    val outputIndex=decoder.dequeueOutputBuffer(info,10000)
                    if(outputIndex==MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                        val output=decoder.outputFormat
                        if(output.containsKey(MediaFormat.KEY_PCM_ENCODING))encoding=output.getInteger(MediaFormat.KEY_PCM_ENCODING)
                    } else if(outputIndex>=0) {
                        lastProgress=SystemClock.elapsedRealtime()
                        try {
                            if(info.size>0) {
                                val output=checkNotNull(decoder.getOutputBuffer(outputIndex)).duplicate()
                                output.position(info.offset);output.limit(info.offset+info.size)
                                accumulate(output,info.presentationTimeUs,encoding)
                            }
                            outputEnded=(info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM)!=0
                        } finally {decoder.releaseOutputBuffer(outputIndex,false)}
                    }
                }
            }
            val maximum=peaks.maxOrNull() ?: 0f
            return peaks.map {if(maximum>0)sqrt((it/maximum).toDouble()).toFloat() else 0f}
        } finally {
            codec?.let {runCatching {it.stop()};runCatching {it.release()}}
            runCatching {extractor.release()};temporary?.delete()
        }
    }
}
