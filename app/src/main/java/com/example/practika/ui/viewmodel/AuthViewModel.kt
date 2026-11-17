package com.example.practika.ui.viewmodel

import com.example.practika.ui.navigation.Screen
import com.example.practika.ui.state.AppState
import com.example.practika.data.model.*
import com.example.practika.data.repository.*
import com.example.practika.core.validation.requireForUser
import com.example.practika.core.validation.UserMessageException
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import retrofit2.HttpException

class AuthViewModel(context: ScreenContext) : ScreenViewModel(context) {
    fun restore() = action {
        mutable.update { it.copy(restoring=true,error=null) }
        try {
            repository.session.restore()
            if (repository.session.token.value != null) {
                val user = api.me(); mutable.update { it.copy(user=user) }; context.refresh()
            }
        } catch (e: Exception) { if (e is CancellationException) throw e; mutable.update { it.copy(error=e.userMessage()) } }
        finally { mutable.update { it.copy(restoring=false) } }
    }
    fun login(identifier: String, password: String) = action {
        requireForUser(identifier.isNotBlank() && password.isNotBlank()) { "Completa tu correo o RUN y contraseña." }
        val response = try { api.login(LoginRequest(identifier.trim(),password)) } catch(e: HttpException) {
            if (e.code()==401) throw UserMessageException("Correo, RUN o contraseña incorrectos.") else throw e
        }
        check(response.token.isNotBlank())
        repository.session.save(response.token)
        val user = api.me(); context.resetSession()
        mutable.update { it.copy(user=user,screen=Screen.Home,error=null) }; context.refresh()
    }
    fun signOut() = action {
        repository.session.clear(); context.resetSession(); mutable.value=AppState(restoring=false)
    }

}
