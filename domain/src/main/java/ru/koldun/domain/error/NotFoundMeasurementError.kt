package ru.koldun.domain.error

import ru.koldun.domain.ExerciseError

data class NotFoundMeasurementError(
    val id: String
): ExerciseError() {
    override fun toString() = "Measurement (ID $id) not found"
}

data class NotFoundMeasurementByNameError(
    val name: String
): ExerciseError() {
    override fun toString() = "Measurement (Name $name) not found"
}
