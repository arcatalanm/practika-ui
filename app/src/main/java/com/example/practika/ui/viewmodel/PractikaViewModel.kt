package com.example.practika.ui.viewmodel

import android.app.Application
import androidx.lifecycle.*
import com.example.practika.PractikaApplication
import com.example.practika.core.validation.requireForUser
import com.example.practika.ui.navigation.Screen
import com.example.practika.ui.state.AppState
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class PractikaViewModel(application: Application) : AndroidViewModel(application) {
    val repository = (application as PractikaApplication).repository
    private val history = mutableListOf<Screen>()
    private var loadJob: Job? = null
    private var pendingEditorNavigation: (() -> Unit)? = null
    private val screenStore = ViewModelStore()
    private val context: ScreenContext = ScreenContext(application, repository,
        navigate = { screen, root -> open(screen, root) },
        refresh = { load(state.value.screen) },
        resetSession = { history.clear(); evaluation.clearDrafts() },
        signOut = { logout() })
    val state: StateFlow<AppState> = context.state
    private val mutable = context.mutable
    private val provider: ViewModelProvider = ViewModelProvider(screenStore, object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = when (modelClass) {
            AuthViewModel::class.java -> AuthViewModel(context)
            HomeViewModel::class.java -> HomeViewModel(context)
            ProfileViewModel::class.java -> ProfileViewModel(context)
            CoursesViewModel::class.java -> CoursesViewModel(context)
            CourseViewModel::class.java -> CourseViewModel(context)
            CourseRosterViewModel::class.java -> CourseRosterViewModel(context)
            SubjectsViewModel::class.java -> SubjectsViewModel(context)
            UnitContentViewModel::class.java -> UnitContentViewModel(context)
            EvaluationViewModel::class.java -> EvaluationViewModel(context)
            ReviewsViewModel::class.java -> ReviewsViewModel(context)
            PeopleViewModel::class.java -> PeopleViewModel(context)
            ManagementViewModel::class.java -> ManagementViewModel(context)
            else -> error("ViewModel desconocido: $modelClass")
        } as T
    })
    val auth: AuthViewModel get() = provider[AuthViewModel::class.java]
    val home: HomeViewModel get() = provider[HomeViewModel::class.java]
    val profile: ProfileViewModel get() = provider[ProfileViewModel::class.java]
    val courses: CoursesViewModel get() = provider[CoursesViewModel::class.java]
    val course: CourseViewModel get() = provider[CourseViewModel::class.java]
    val roster: CourseRosterViewModel get() = provider[CourseRosterViewModel::class.java]
    val subjects: SubjectsViewModel get() = provider[SubjectsViewModel::class.java]
    val unitContent: UnitContentViewModel get() = provider[UnitContentViewModel::class.java]
    val evaluation: EvaluationViewModel get() = provider[EvaluationViewModel::class.java]
    val reviews: ReviewsViewModel get() = provider[ReviewsViewModel::class.java]
    val people: PeopleViewModel get() = provider[PeopleViewModel::class.java]
    val management: ManagementViewModel get() = provider[ManagementViewModel::class.java]

    init {
        auth.restore()
        viewModelScope.launch {
            repository.session.token.collect { token ->
                if (token == null && mutable.value.user != null) {
                    loadJob?.cancel(); history.clear(); evaluation.clearDrafts()
                    mutable.value = AppState(restoring = false, error = "La sesión terminó. Inicia sesión otra vez.")
                }
            }
        }
    }

    fun open(screen: Screen, root: Boolean = false) = requestEditorNavigation { navigate(screen, root, remember = true) }
    fun back() = requestEditorNavigation { navigate(if (history.isEmpty()) Screen.Home else history.removeAt(history.lastIndex), false, remember = false) }
    private fun requestEditorNavigation(action: () -> Unit) {
        if(state.value.recordingAudio) {mutable.update {it.copy(error="Detén la grabación antes de salir de la pregunta.")};return}
        if(state.value.busy && state.value.questionEditor!=null) return
        if (state.value.questionEditor != null || (state.value.screen is Screen.EvaluationDraft && state.value.evaluationSetup!=null)) {
            pendingEditorNavigation=action
            mutable.update { it.copy(confirmDiscardQuestion=true) }
        } else action()
    }
    fun keepEditingQuestion() { pendingEditorNavigation=null;mutable.update { it.copy(confirmDiscardQuestion=false) } }
    fun discardQuestionAndLeave() {
        val action=pendingEditorNavigation;pendingEditorNavigation=null
        state.value.questionEditor?.let {draft->
            com.example.practika.core.media.QuestionCapture.remove(getApplication(),draft.imageUri)
            com.example.practika.core.media.QuestionCapture.remove(getApplication(),draft.audioUri)
        }
        mutable.update { it.copy(questionEditor=null,confirmDiscardQuestion=false) }
        action?.invoke()
    }
    private fun navigate(screen: Screen, root: Boolean, remember: Boolean) {
        if (screen == state.value.screen && !root) return
        loadJob?.cancel()
        if (root) history.clear() else if (remember) history.add(state.value.screen)
        mutable.update { it.copy(screen = screen, error = null, form = null,
            questionEditor = null, focusedQuestionId = null, authoringPreview = null, confirmDiscardQuestion = false, evaluationSetup=null,
            submission = if (screen is Screen.EvaluationDetail) null else it.submission,
            course = if (screen is Screen.CourseDetail && it.course?.id != screen.id) null else it.course,
            contentUnit = if (screen is Screen.UnitContent) null else it.contentUnit,
            deliveries = if (screen is Screen.CourseReviews || screen == Screen.Reviews) emptyList() else it.deliveries,
            participants = if (screen is Screen.CourseRoster || screen is Screen.CourseDetail || screen is Screen.SubjectRoster || screen is Screen.SubjectDetail) emptyList() else it.participants,
            collection = if (screen is Screen.Collection) emptyList() else it.collection) }
        loadJob = context.action(viewModelScope) { load(screen) }
    }
    fun retry() {
        loadJob?.cancel()
        loadJob = context.action(viewModelScope) {
            if (mutable.value.user == null) { val user = repository.api.me(); mutable.update { it.copy(user = user) } }
            load(state.value.screen)
        }
    }
    fun logout() { loadJob?.cancel(); auth.signOut() }
    fun dismissMessage() { mutable.update { it.copy(message = null) } }
    fun dismissError() { mutable.update { it.copy(error = null) } }
    fun closeForm() { if (!state.value.busy) mutable.update { it.copy(form = null, error = null) } }
    fun saveForm(values: Map<String, String>) = context.action(viewModelScope) {
        val form = state.value.form ?: return@action
        form.fields.filter { it.visible(values) }.forEach { requireForUser(!it.required || !values[it.key].isNullOrBlank()) { "Completa ${it.label.lowercase()}." } }
        val previousScreen=state.value.screen
        form.submit(values)
        mutable.update { it.copy(form = null, message = "Cambios guardados.") }
        if(state.value.screen==previousScreen) load(state.value.screen)
    }
    private suspend fun load(screen: Screen) {
        if (state.value.user == null) return
        when (screen) {
            Screen.Home -> home.loadWeather()
            Screen.Courses -> courses.load()
            Screen.Profile -> profile.load()
            Screen.Subjects -> subjects.load()
            is Screen.SubjectDetail -> subjects.loadUnits(screen.subject)
            is Screen.SubjectRoster -> roster.loadSubject(screen.subject)
            is Screen.EvaluationDraft -> evaluation.beginEvaluation()
            is Screen.UnitContent -> unitContent.load(screen)
            is Screen.CourseDetail -> course.load(screen)
            is Screen.CourseRoster -> roster.load(screen.id)
            is Screen.EvaluationDetail -> evaluation.load(screen)
            is Screen.CourseReviews -> reviews.load(screen.id)
            Screen.Reviews -> reviews.load()
            is Screen.Collection -> if (screen.kind == "usuarios") people.load(screen.kind) else management.load(screen.kind)
            else -> Unit
        }
    }
    override fun onCleared() { screenStore.clear(); super.onCleared() }
}
