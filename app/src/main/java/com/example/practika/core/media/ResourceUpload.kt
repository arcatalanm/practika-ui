package com.example.practika.core.media

import com.example.practika.core.validation.requireForUser

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

object ResourceUpload {
    val imageTypes=arrayOf("image/jpeg","image/png")
    val audioTypes=arrayOf("audio/mpeg","audio/mp4","audio/x-m4a","audio/wav","audio/x-wav","audio/ogg")
    private const val MAX_BYTES=25*1024*1024

    suspend fun part(context: Context,uri: Uri,kind: String): MultipartBody.Part = withContext(Dispatchers.IO) {
        val resolver=context.contentResolver
        val mime=resolver.getType(uri)
        val allowed=if(kind=="IMAGEN") imageTypes else if(kind=="AUDIO") audioTypes else emptyArray()
        requireForUser(mime in allowed) { "Selecciona ${if(kind=="IMAGEN") "una imagen JPG o PNG" else "un audio MP3, M4A, WAV u OGG"}." }
        var name="Recurso"
        resolver.query(uri,arrayOf(OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE),null,null,null)?.use { cursor ->
            if(cursor.moveToFirst()) {
                val size=cursor.getColumnIndex(OpenableColumns.SIZE)
                requireForUser(size<0 || cursor.isNull(size) || cursor.getLong(size)<=MAX_BYTES) { "El archivo no puede superar 25 MB." }
                val title=cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if(title>=0) name=cursor.getString(title) ?: name
            }
        }
        val data=ByteArrayOutputStream().use { output ->
            resolver.openInputStream(uri)?.use { input ->
                val buffer=ByteArray(8192)
                while(true) {
                    val read=input.read(buffer);if(read<0)break
                    requireForUser(output.size()+read<=MAX_BYTES) { "El archivo no puede superar 25 MB." }
                    output.write(buffer,0,read)
                }
            } ?: error("No se pudo leer el archivo seleccionado.")
            output.toByteArray()
        }
        requireForUser(data.isNotEmpty()) { "El archivo está vacío." }
        MultipartBody.Part.createFormData("archivo",name.take(200),data.toRequestBody(mime?.toMediaTypeOrNull()))
    }
}
