package ru.koldun.local

import androidx.room.Database
import androidx.room.RoomDatabase
import ru.koldun.local.exercise.ExerciseDao
import ru.koldun.local.exercise.ExerciseEntity
import ru.koldun.local.exercise.GymnasticEntity
import ru.koldun.local.exercise.MeasurementEntity

@Database(
    entities = [
        ExerciseEntity::class,
        GymnasticEntity::class,
        MeasurementEntity::class
    ],
    version = LocalDatabase.VERSION
)
abstract class LocalDatabase: RoomDatabase() {

    abstract fun exerciseDao(): ExerciseDao

    companion object {
        const val VERSION = 1
    }
}