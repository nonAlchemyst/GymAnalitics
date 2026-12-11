package ru.koldun.local

import androidx.room.Database
import androidx.room.RoomDatabase
import ru.koldun.local.exercise.ExerciseDao
import ru.koldun.local.exercise.ExerciseEntity
import ru.koldun.local.gymanstic.ExerciseGymnasticEntity
import ru.koldun.local.gymanstic.ExerciseGymnasticRepEntity
import ru.koldun.local.gymanstic.GymnasticDao
import ru.koldun.local.gymanstic.GymnasticEntity
import ru.koldun.local.measurement.MeasurementDao
import ru.koldun.local.measurement.MeasurementEntity

@Database(
    entities = [
        ExerciseEntity::class,
        GymnasticEntity::class,
        MeasurementEntity::class,
        ExerciseGymnasticEntity::class,
        ExerciseGymnasticRepEntity::class
    ],
    version = LocalDatabase.VERSION
)
abstract class LocalDatabase: RoomDatabase() {

    abstract fun exerciseDao(): ExerciseDao

    abstract fun gymnasticDao(): GymnasticDao

    abstract fun measurementDao(): MeasurementDao

    companion object {
        const val VERSION = 1
    }
}