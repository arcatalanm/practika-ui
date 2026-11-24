package com.example.practika.ui.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.practika.core.validation.requireForUser
import com.example.practika.data.model.Evaluation
import com.example.practika.data.repository.*
import com.example.practika.ui.forms.FormSpec
import com.example.practika.ui.navigation.Screen
import com.example.practika.ui.state.AppState
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

/** Shared session, navigation and feedback; screen logic belongs to each ViewModel. */
class ScreenContext(
    val application: Application,
    val repository: PractikaRepository,
    val navigate: (Screen, Boolean) -> Unit,
    val refresh: suspend () -> Unit,
    val resetSession: () -> Unit,
    val signOut: () -> Unit
) {
    internal val mutable = MutableStateFlow(AppState())
    val state = mutable.asStateFlow()
    private var activeActions = 0

    fun action(scope: CoroutineScope, block: suspend () -> Unit): Job = scope.launch {
        activeActions++
        mutable.update { it.copy(busy = true, error = null) }
        try { block() }
        catch (e: Exception) {
            if (e is CancellationException) throw e
            mutable.update { it.copy(error = e.userMessage()) }
        } finally {
            activeActions--
            mutable.update { it.copy(busy = activeActions > 0) }
        }
    }
}

open class ScreenViewModel(protected val context: ScreenContext) : ViewModel() {
    val repository get() = context.repository
    val api get() = repository.api
    val state get() = context.state
    protected val mutable get() = context.mutable
    fun action(block: suspend () -> Unit): Job = context.action(viewModelScope, block)
    fun open(screen: Screen, root: Boolean = false) = context.navigate(screen, root)
    fun logout() = context.signOut()
    fun reportError(message: String) { mutable.update { it.copy(error = message) } }
    fun showForm(form: FormSpec) { mutable.update { it.copy(form = form, error = null) } }
    fun changeState(path: String, active: Boolean, authStyle: Boolean = false) = action {
        api.patch(path, if (authStyle) emptyMap() else mapOf("activo" to active.toString()),
            if (authStyle) json("activo" to active) else com.google.gson.JsonObject())
        context.refresh()
    }
    fun confirmDelete(label: String, path: String) = showForm(FormSpec("¿Eliminar $label?", emptyList()) { api.delete(path) })
}

/** Common editing actions shared by course, unit and evaluation screens. */
open class ContentViewModel(context: ScreenContext) : ScreenViewModel(context) {
    fun selectEvaluation(courseId: Int, evaluation: Evaluation, selected: Boolean) = action {
        requireForUser(state.value.user?.rol == "PROFESOR") {
            "Solo el profesor selecciona el trabajo de su sección."
        }
        val id=evaluation.idEvaluacion ?: error("Actualiza el catálogo antes de seleccionar esta evaluación.")
        val path="api/v1/content/secciones/asignaturas/$courseId/evaluaciones/$id/seleccionar"
        if(selected) api.create(path,json()) else api.delete(path)
        context.refresh()
        mutable.update { it.copy(message=if(selected) "Evaluación disponible para la sección." else "Evaluación retirada. Las entregas anteriores se conservan.") }
    }
}
