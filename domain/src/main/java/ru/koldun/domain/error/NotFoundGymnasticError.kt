package ru.koldun.domain.error

import ru.koldun.domain.ExerciseError

data class NotFoundGymnasticError(
    val id: String
): ExerciseError() {
    override fun toString() = "Gymnastic (ID $id) not found"
}