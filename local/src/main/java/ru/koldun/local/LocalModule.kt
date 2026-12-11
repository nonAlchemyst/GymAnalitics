package ru.koldun.local

import androidx.room.Room
import kotlinx.coroutines.sync.Mutex
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import ru.koldun.common.CoroutineDispatcherProvider
import ru.koldun.domain.ExerciseRepository
import ru.koldun.local.exercise.ExerciseDao
import ru.koldun.local.exercise.ExerciseMapper
import ru.koldun.local.gymanstic.GymnasticDao
import ru.koldun.local.measurement.MeasurementDao

val localModule = module {
    single<ExerciseRepository> {
        ExerciseRepositoryImpl(
            exerciseDao = get<ExerciseDao>(),
            measurementDao = get<MeasurementDao>(),
            gymnasticDao = get<GymnasticDao>(),
            dispatcher = get<CoroutineDispatcherProvider>().io,
            mutex = get<Mutex>(),
            mapper = get<ExerciseMapper>()
        )
    }

    single<ExerciseDao> {
        get<LocalDatabase>().exerciseDao()
    }

    single<GymnasticDao> {
        get<LocalDatabase>().gymnasticDao()
    }

    single<MeasurementDao> {
        get<LocalDatabase>().measurementDao()
    }

    single<LocalDatabase> {
        Room.databaseBuilder(
            context = androidContext(),
            klass = LocalDatabase::class.java,
            name = "exercises_db"
        ).build()
    }

    factory<Mutex> {
        Mutex()
    }

    factory<ExerciseMapper> {
        ExerciseMapper()
    }
}