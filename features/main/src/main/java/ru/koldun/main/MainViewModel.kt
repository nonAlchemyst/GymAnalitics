package ru.koldun.main

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.koldun.common.BaseViewModel
import ru.koldun.common.Main
import ru.koldun.local.ExerciseRepository

class MainViewModel(
    private val exerciseRepository: ExerciseRepository
) : BaseViewModel<MainState, MainIntent, Main>(initialState = MainState.Loading){

    override fun initialize(route: Main) {
        loadHistory()
    }
    override fun handleIntent(intent: MainIntent) {
        when (intent) {
            is MainIntent.StartNewExercise -> {
                // Переход на экран тренировки
            }
        }
    }

    private fun loadHistory() {
        mutableUiState.update { MainState.Loading }

        viewModelScope.launch {
            exerciseRepository.loadExercises().fold(
                onError = {
                    // error
                },
                onSuccess = { flow ->
                    flow.collect { history ->
                        val uiExercises = history.map { exercise ->
                            MainState.Content.UiExercise(
                                dateStr = "",
                                gymnasticsCount = exercise.gymnastics.size,
                                setsCount = exercise.gymnastics.sumOf { it.count }
                            )
                        }

                        mutableUiState.update { MainState.Content(uiExercises) }
                    }
                }
            )
        }
    }
}