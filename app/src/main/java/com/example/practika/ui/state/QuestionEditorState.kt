package com.example.practika.ui.state

import com.example.practika.data.model.Question

data class QuestionEditorState(
    val existing: Question? = null,
    val text: String = "",
    val type: String = "SELECCION_UNICA",
    val score: String = "1",
    val options: List<String> = List(3) { "" },
    val correct: Set<Int> = emptySet(),
    val imageUri: String? = null, val audioUri: String? = null,
    val readingTitle: String = "", val readingText: String = "", val readingMaterialId: Int? = null,
    val removedMaterialIds: Set<Int> = emptySet()
)

data class EvaluationSetupState(
    val title: String = "", val test: Boolean = false, val attempts: String = "3",
    val date: String = java.time.LocalDateTime.now().withSecond(0).withNano(0).toString()
)

fun Question.toEditorState(): QuestionEditorState {
    val reading=materiales.firstOrNull {it.activo && it.tipo=="TEXTO"}
    return QuestionEditorState(existing=this,text=texto,type=tipo,score=puntajeMaximo.toString(),
        options=opciones.map {it.texto}.ifEmpty {List(3){""}},
        correct=opciones.mapIndexedNotNull {i,option->i.takeIf {option.esCorrecta==true}}.toSet(),
        readingTitle=reading?.titulo.orEmpty(),readingText=reading?.contenidoTexto.orEmpty(),readingMaterialId=reading?.id)
}
