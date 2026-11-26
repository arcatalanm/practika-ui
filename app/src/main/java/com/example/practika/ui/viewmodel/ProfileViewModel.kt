package com.example.practika.ui.viewmodel

import com.example.practika.data.model.*
import com.example.practika.data.repository.*
import com.example.practika.core.validation.requireForUser
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import okhttp3.MultipartBody
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody

class ProfileViewModel(context: ScreenContext) : ScreenViewModel(context) {
    suspend fun load() { val profile = api.me(); mutable.update { it.copy(user = profile) } }
    fun uploadPhoto(uri: android.net.Uri) = action {
        requireForUser(mutable.value.user != null) { "Inicia sesión para cambiar tu foto." }
        try {
            val bytes = com.example.practika.core.media.ProfilePhoto.jpeg(context.application, uri)
            val photo = MultipartBody.Part.createFormData("foto", "perfil.jpg", bytes.toRequestBody("image/jpeg".toMediaType()))
            val user = api.profilePhoto(photo)
            mutable.update { it.copy(user=user, message="Foto de perfil actualizada.") }
        } finally {
            com.example.practika.core.media.ProfilePhoto.clearCache(context.application)
        }
    }



}
