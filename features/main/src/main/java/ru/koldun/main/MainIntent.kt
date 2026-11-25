package ru.koldun.main

import ru.koldun.common.Intent

sealed class MainIntent: Intent {
    data object StartNewExercise: MainIntent()
}