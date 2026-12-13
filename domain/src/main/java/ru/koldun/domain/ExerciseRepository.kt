package ru.koldun.domain

import ru.koldun.domain.entity.Exercise
import ru.koldun.domain.entity.GymnasticType
import ru.koldun.domain.entity.MeasurementType
import ru.koldun.domain.entity.UpdateExercise

interface ExerciseRepository {
    suspend fun getGymnasticTypes(): ExerciseResultError<List<GymnasticType>>
    suspend fun getMeasurementTypes(): ExerciseResultError<List<MeasurementType>>
    suspend fun getAllExercises(): ExerciseResultError<List<Exercise>>
    suspend fun addGymnasticType(name: String): ExerciseResultError<List<GymnasticType>>
    suspend fun addMeasurementType(name: String): ExerciseResultError<List<MeasurementType>>
    suspend fun updateExercise(update: UpdateExercise): ExerciseResultError<Exercise>
    suspend fun createExercise(): ExerciseResultError<Exercise>
    suspend fun openExerciseBy(id: String): ExerciseResultError<Exercise>
    suspend fun deleteGymnasticFromExercise(exerciseId: String, exerciseGymnasticId: String): ExerciseResultError<Exercise>
    suspend fun deleteExercise(exerciseId: String): ExerciseResultError<List<Exercise>>
}