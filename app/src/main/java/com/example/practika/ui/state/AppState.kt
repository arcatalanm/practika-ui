package com.example.practika.ui.state
import com.example.practika.data.model.*
import com.example.practika.ui.navigation.Screen
import com.example.practika.ui.forms.FormSpec
import com.google.gson.JsonObject

data class AppState(val restoring: Boolean = true, val user: User? = null, val busy: Boolean = false, val screen: Screen = Screen.Home,
    val error: String? = null, val message: String? = null, val courses: List<Course> = emptyList(), val course: Course? = null,
    val weather: WeatherInfo? = null, val weatherLoading: Boolean = false, val weatherError: String? = null,
    val units: List<UnitDetail> = emptyList(), val participants: List<User> = emptyList(),
    val collection: List<JsonObject> = emptyList(),
    val submittedEvaluationIds: Set<Int> = emptySet(),
    val questionEditor: QuestionEditorState? = null, val focusedQuestionId: Int? = null,
    val evaluationSetup: EvaluationSetupState? = null, val recordingAudio: Boolean = false,
    val authoringPreview: Material? = null,
    val confirmDiscardQuestion: Boolean = false,
    val submission: SubmissionState? = null, val editing: Boolean = false, val draft: Map<Int,Answer> = emptyMap(),
    val form: FormSpec? = null,
    val deliveries: List<Submission> = emptyList(), val reviewQuestions: Map<Int,Question> = emptyMap(),
    val reviewStudents: Map<Int,String> = emptyMap(), val reviewTitles: Map<String,String> = emptyMap(),
    val selectedEvaluationIds: Set<Int> = emptySet(),
    val objectiveLabels: Map<Int,String> = emptyMap(),
    val subjects: List<Subject> = emptyList(), val contentUnit: UnitDetail? = null,
    val submitSuccess: Boolean = false)
    
