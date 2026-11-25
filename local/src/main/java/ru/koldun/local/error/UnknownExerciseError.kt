package ru.koldun.local.error

import ru.koldun.common.BaseError

class UnknownExerciseError(
    val ex: Exception
): BaseError() {
    override fun toString(): String {
        return ex.stackTraceToString()
    }
}