package ru.koldun.local.exercise

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface ExerciseDao {
    @Query("SELECT * FROM ExerciseEntity")
    suspend fun getAllExercises(): List<ExerciseEntity>

    @Query("SELECT * FROM ExerciseEntity WHERE id = :id")
    suspend fun getExerciseBy(id: String): ExerciseEntity?

    @Insert(entity = ExerciseEntity::class, onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercise(exercise: ExerciseEntity)

    @Query("DELETE FROM EXERCISEENTITY WHERE id = :exerciseId")
    suspend fun deleteExerciseBy(exerciseId: String)
}