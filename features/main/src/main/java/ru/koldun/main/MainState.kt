package ru.koldun.main

import ru.koldun.common.State

sealed class MainState: State {
    data object Loading: MainState()

    data class Content(
        val history: List<UiExercise>,
        val exerciseIdToDelete: String? = null
    ): MainState() {
        data class UiExercise(
            val id: String,
            val dateStr: String,
            val gymnasticsCount: Int,
            val setsCount: Int
        )
    }
}