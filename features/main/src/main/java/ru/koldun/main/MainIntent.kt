package ru.koldun.main

import ru.koldun.common.Intent

sealed class MainIntent: Intent {
    data object StartNewExercise: MainIntent()
    data class OpenExercise(
        val exerciseId: String
    ): MainIntent()
}