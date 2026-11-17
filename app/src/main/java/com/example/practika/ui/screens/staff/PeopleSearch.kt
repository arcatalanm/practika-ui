package com.example.practika.ui.screens.staff

import com.example.practika.data.repository.text
import com.google.gson.JsonObject
import java.text.Normalizer
import java.util.Locale

private fun String.searchText() = Normalizer.normalize(this,Normalizer.Form.NFD)
    .replace(Regex("\\p{M}+"),"").lowercase(Locale.ROOT).trim()

fun personMatches(person: JsonObject, query: String): Boolean {
    val search=query.searchText()
    if(search.isBlank()) return true
    val name=listOf("nombreCompleto","nombre1","nombre2","appaterno","apmaterno").joinToString(" ") { person.text(it) }.searchText()
    val email=person.text("email").searchText()
    if(search.split(Regex("\\s+")).all { it in name || it in email }) return true
    if(!query.matches(Regex("[0-9kK.\\-\\s]+"))) return false
    val runQuery=query.replace(Regex("[.\\-\\s]"),"").uppercase(Locale.ROOT)
    return runQuery.isNotEmpty() && runQuery in (person.text("run")+person.text("dv")).uppercase(Locale.ROOT)
}
