package com.example.practika.ui.viewmodel

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.update

class HomeViewModel(context: ScreenContext) : ScreenViewModel(context) {
    private var weatherJob: Job? = null
    private var ownerRun: Int? = null

    fun loadWeather() {
        val run = state.value.user?.run ?: return
        if (weatherJob?.isActive == true && ownerRun == run) return
        weatherJob?.cancel()
        ownerRun = run
        weatherJob = viewModelScope.launch {
            mutable.update { it.copy(weatherLoading = true, weatherError = null) }
            try {
                val weather = api.weather()
                if (state.value.user?.run == run && ownerRun == run) mutable.update { it.copy(weather = weather) }
            } catch (ex: Exception) {
                if (ex is CancellationException) throw ex
                if (state.value.user?.run == run && ownerRun == run) mutable.update {
                    it.copy(weatherError = "No pudimos actualizar el tiempo. Intenta nuevamente.")
                }
            } finally {
                if (state.value.user?.run == run && ownerRun == run) mutable.update { it.copy(weatherLoading = false) }
            }
        }
    }
}
