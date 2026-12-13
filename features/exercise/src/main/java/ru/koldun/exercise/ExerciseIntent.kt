package ru.koldun.exercise

import ru.koldun.common.Intent

sealed class ExerciseIntent: Intent {
    // Gymnastic
    data object NewGymnasticClick: ExerciseIntent()
    data object NewGymnasticCancel: ExerciseIntent()
    data object GymnasticAddCancel: ExerciseIntent()
    data class GymnasticAdd(
        val gymnasticTypeId: String
    ): ExerciseIntent()
    data object NewGymnasticCreate: ExerciseIntent()
    data class NewGymnasticCreated(
        val name: String
    ): ExerciseIntent()

    // Set
    data class NewSetClick(
        val exerciseGymnasticId: String
    ): ExerciseIntent()
    data class NewSetCreated(
        val exerciseGymnasticId: String,
        val count: Int,
        val measurementId: String,
        val measurementCount: Float
    ): ExerciseIntent()
    data object NewSetCancel: ExerciseIntent()

    // Measurement
    data object NewMeasurementCreateClick: ExerciseIntent()
    data class NewMeasurementCreated(
        val name: String
    ): ExerciseIntent()
    data object NewMeasurementCreateCancel: ExerciseIntent()

    // Delete
    data class DeleteGymnasticClick(
        val exerciseGymnasticId: String
    ): ExerciseIntent()

    data class DeleteGymnastic(
        val exerciseGymnasticId: String
    ): ExerciseIntent()

    data object CancelDeleteGymnastic: ExerciseIntent()
}