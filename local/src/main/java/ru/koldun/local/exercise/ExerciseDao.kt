package ru.koldun.local.exercise

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ExerciseDao {
    @Transaction
    @Query("SELECT * FROM ExerciseEntity")
    fun getExercisesWithGymnastics(): Flow<List<ExerciseWithGymnastics>>

    @Transaction
    @Query("SELECT * FROM GymnasticEntity")
    fun getGymnasticsWithMeasurements(): Flow<List<GymnasticWithMeasurement>>
}

data class ExerciseWithGymnastics(
    @Embedded val exercise: ExerciseEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "exercise_id"
    )
    val gymnastics: List<GymnasticEntity>
)

data class GymnasticWithMeasurement(
    @Embedded val gymnastic: GymnasticEntity,
    @Relation(
        parentColumn = "measurement_id",
        entityColumn = "id"
    )
    val measurement: MeasurementEntity
)