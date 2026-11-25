package ru.koldun.local.exercise

data class LocalExercise(
    val uuid: String,
    val date: Long,
    val gymnastics: List<LocalGymnastic>
) {
    data class LocalGymnastic(
        val uuid: String,
        val name: String,
        val count: Int,
        val measurement: String,
        val measurementCount: Int
    )
}
