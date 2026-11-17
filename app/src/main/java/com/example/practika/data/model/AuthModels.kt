package com.example.practika.data.model

import androidx.annotation.Keep

@Keep data class LoginRequest(val usuario: String, val password: String)
@Keep data class LoginResponse(val token: String = "")
@Keep data class Section(val id: Int = 0, val nivelEducativo: String = "")
@Keep data class User(val run: Int = 0, val dv: String = "", val nombre1: String = "", val nombre2: String? = null,
    val appaterno: String = "", val apmaterno: String = "", val nombreCompleto: String = "",
    val email: String? = null, val rol: String = "ESTUDIANTE", val seccion: Section? = null, val activo: Boolean = true, val imgPerfil: String? = null)
