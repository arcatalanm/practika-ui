package com.example.practika.ui.viewmodel

import com.example.practika.data.model.*
import com.example.practika.data.repository.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class CoursesViewModel(context: ScreenContext) : ScreenViewModel(context) {
    suspend fun load() {
        val courses = api.courses()
        mutable.update { it.copy(courses = courses) }
    }

}
