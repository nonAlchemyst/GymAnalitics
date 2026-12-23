package ru.koldun.domain.entity

data class Exercise(
    val id: String,
    val date: Long,
    val updateAt: Long,
    val gymnastics: List<Gymnastic>
) {
    data class Gymnastic(
        val id: String,
        val name: String,
        val date: Long,
        val reps: List<Rep>
    ) {
        data class Rep(
            val id: String,
            val count: Int,
            val measurementId: String,
            val measurementName: String,
            val measurementCount: Float
        )
    }
}

sealed class UpdateExercise(
    open val exerciseId: String
) {
    data class AddGymnastic(
        override val exerciseId: String,
        val gymnasticTypeId: String
    ): UpdateExercise(exerciseId)
    data class AddRepToGymnastic(
        override val exerciseId: String,
        val exerciseGymnasticId: String,
        val measurementId: String,
        val count: Int,
        val measurementCount: Float
    ): UpdateExercise(exerciseId)

    data class EditRepInGymnastic(
        override val exerciseId: String,
        val exerciseGymnasticId: String,
        val repId: String,
        val newMeasurementId: String,
        val newCount: Int,
        val newMeasurementCount: Float
    ): UpdateExercise(exerciseId)
}
