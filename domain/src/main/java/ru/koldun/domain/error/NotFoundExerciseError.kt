package ru.koldun.domain.error

import ru.koldun.domain.ExerciseError

data class NotFoundExerciseError(
    val id: String
): ExerciseError() {
    override fun toString() = "Exercise (ID $id) not found"
}