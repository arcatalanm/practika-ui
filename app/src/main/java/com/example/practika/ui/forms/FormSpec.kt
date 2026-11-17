package com.example.practika.ui.forms
import com.example.practika.ui.components.*
import com.example.practika.ui.viewmodel.*

data class Choice(val value: String, val label: String)
data class FormField(val key: String, val label: String, val type: String = "text", val required: Boolean = true, val choices: List<Choice> = emptyList(),
    val visibleWhenKey: String? = null, val visibleWhenValues: Set<String> = emptySet()) {
    fun visible(values: Map<String,String>): Boolean =
        (key != "contenidoTexto" || values["tipo"] == "TEXTO") &&
        (key != "contenidoUrl" || values["tipo"] != "TEXTO") &&
        (visibleWhenKey == null || values[visibleWhenKey] in visibleWhenValues)
}
data class FormSpec(val title: String, val fields: List<FormField>, val initial: Map<String,String> = emptyMap(), val submitLabel: String = "Guardar", val submit: suspend (Map<String,String>) -> Unit)
