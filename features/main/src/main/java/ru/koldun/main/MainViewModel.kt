package ru.koldun.main

import android.util.Log
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.koldun.common.BaseViewModel
import ru.koldun.common.Exercise
import ru.koldun.common.Main
import ru.koldun.common.dateAsString
import ru.koldun.domain.ExerciseRepository
import ru.koldun.domain.ExerciseResultError

class MainViewModel(
    private val exerciseRepository: ExerciseRepository
) : BaseViewModel<MainState, MainIntent, Main>(initialState = MainState.Loading){

    override fun initialize(route: Main) {
        mutableUiState.update { MainState.Loading }
        viewModelScope.launch {
            runForExercises { exerciseRepository.getAllExercises() }
        }
    }
    override fun handleIntent(intent: MainIntent) {
        when (intent) {
            is MainIntent.StartNewExercise -> {
                navigate(Exercise())
            }
            is MainIntent.OpenExercise -> {
                navigate(Exercise(intent.exerciseId))
            }
            is MainIntent.DeleteExerciseClick -> {
                updateForState<MainState.Content> { state ->
                    state.copy(exerciseIdToDelete = intent.exerciseId)
                }
            }
            is MainIntent.DeleteExercise -> {
                viewModelScope.launch {
                    runForExercises { exerciseRepository.deleteExercise(intent.exerciseId) }
                }
            }
            is MainIntent.CancelDeleteExercise -> {
                updateForState<MainState.Content> { state ->
                    state.copy(exerciseIdToDelete = null)
                }
            }
        }
    }

    private suspend fun runForExercises(block: suspend () -> ExerciseResultError<List<ru.koldun.domain.entity.Exercise>>) {
        block().fold(
            onError = {
                // error
                Log.d("Error", "$it")
            },
            onSuccess = { exercises ->
                val uiExercises = exercises.map { exercise ->
                    MainState.Content.UiExercise(
                        id = exercise.id,
                        dateStr = exercise.date.dateAsString().replaceFirstChar { char -> char.uppercase() },
                        gymnasticsCount = exercise.gymnastics.size,
                        setsCount = exercise.gymnastics.sumOf { gymnastic ->
                            gymnastic.reps.sumOf { rep ->
                                rep.count
                            }
                        }
                    )
                }

                mutableUiState.update { MainState.Content(uiExercises) }
            }
        )
    }
}