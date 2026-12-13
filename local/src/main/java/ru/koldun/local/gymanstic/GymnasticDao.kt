package ru.koldun.local.gymanstic

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

@Dao
interface GymnasticDao {
    @Query("SELECT * FROM GymnasticEntity")
    suspend fun getAllGymnastics(): List<GymnasticEntity>

    @Query("SELECT * FROM GymnasticEntity WHERE id = :id")
    suspend fun getGymnasticBy(id: String): GymnasticEntity?

    @Insert(entity = GymnasticEntity::class, onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGymnastic(gymnasticEntity: GymnasticEntity)

    @Query("SELECT * FROM ExerciseGymnasticEntity WHERE exercise_id = :exerciseId")
    suspend fun getGymnasticsBy(exerciseId: String): List<ExerciseGymnasticEntity>

    @Query("SELECT * FROM ExerciseGymnasticRepEntity WHERE exercise_gymnastic_id = :gymnasticId")
    suspend fun getRepsBy(gymnasticId: String): List<ExerciseGymnasticRepEntity>

    @Insert(entity = ExerciseGymnasticEntity::class, onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExerciseGymnastic(exerciseGymnasticEntity: ExerciseGymnasticEntity)

    @Insert(entity = ExerciseGymnasticRepEntity::class, onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExerciseGymnasticRep(exerciseGymnasticRepEntity: ExerciseGymnasticRepEntity)

    @Transaction
    @Query("SELECT * FROM ExerciseEntity WHERE id = :exerciseId")
    suspend fun getExerciseWithDetails(exerciseId: String): ExerciseWithGymnasticsAndReps?

    @Query("DELETE FROM ExerciseGymnasticEntity WHERE id = :exerciseGymnasticId")
    suspend fun deleteExerciseGymnasticBy(exerciseGymnasticId: String)
}