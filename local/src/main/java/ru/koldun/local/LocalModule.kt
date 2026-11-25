package ru.koldun.local

import androidx.room.Room
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import ru.koldun.common.CoroutineDispatcherProvider
import ru.koldun.local.exercise.ExerciseDao
import java.util.concurrent.locks.ReentrantReadWriteLock

val localModule = module {
    single<ExerciseRepository> {
        ExerciseRepository(
            exerciseDao = get<ExerciseDao>(),
            dispatcher = get<CoroutineDispatcherProvider>().io,
            readWriteLock = get<ReentrantReadWriteLock>()
        )
    }

    single<ExerciseDao> {
        get<LocalDatabase>().exerciseDao()
    }

    single<LocalDatabase> {
        Room.databaseBuilder(
            context = androidContext(),
            klass = LocalDatabase::class.java,
            name = "exercises_db"
        ).build()
    }

    factory<ReentrantReadWriteLock> {
        ReentrantReadWriteLock()
    }
}