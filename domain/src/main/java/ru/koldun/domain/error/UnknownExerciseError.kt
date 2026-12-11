package ru.koldun.domain.error

import ru.koldun.domain.ExerciseError

class UnknownExerciseError(
    val ex: Exception
): ExerciseError() {
    override fun toString(): String {
        return ex.stackTraceToString()
    }
}