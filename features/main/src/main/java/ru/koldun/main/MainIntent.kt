package ru.koldun.main

import ru.koldun.common.Intent

sealed class MainIntent: Intent {
    data object StartNewExercise: MainIntent()
    data class OpenExercise(
        val exerciseId: String
    ): MainIntent()

    data class DeleteExerciseClick(
        val exerciseId: String
    ): MainIntent()

    data class DeleteExercise(
        val exerciseId: String
    ): MainIntent()

    data object CancelDeleteExercise: MainIntent()
}