package ru.koldun.local

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import ru.koldun.common.ResultError
import ru.koldun.local.error.UnknownExerciseError
import ru.koldun.local.exercise.ExerciseDao
import ru.koldun.local.exercise.LocalExercise
import java.util.concurrent.locks.ReentrantReadWriteLock
import kotlin.concurrent.read

class ExerciseRepository(
    private val exerciseDao: ExerciseDao,
    private val dispatcher: CoroutineDispatcher,
    private val readWriteLock: ReentrantReadWriteLock
) {
    suspend fun loadExercises(): ResultError<Flow<List<LocalExercise>>> = withContext(dispatcher) {
        try {
            return@withContext readWriteLock.read {
                val flow = combine(
                    exerciseDao.getExercisesWithGymnastics(),
                    exerciseDao.getGymnasticsWithMeasurements()
                ) { exercises, gymnastics ->
                    val byGymnasticId = gymnastics.associateBy { it.gymnastic.uuid }

                    exercises.map { ex ->
                        LocalExercise(
                            uuid = ex.exercise.uuid,
                            date = ex.exercise.date,
                            gymnastics = ex.gymnastics.mapNotNull {
                                byGymnasticId[it.uuid]?.let { gwm ->
                                    LocalExercise.LocalGymnastic(
                                        uuid = gwm.gymnastic.uuid,
                                        name = gwm.gymnastic.name,
                                        count = gwm.gymnastic.count,
                                        measurement = gwm.measurement.name,
                                        measurementCount = gwm.gymnastic.measurementCount
                                    )
                                }
                            }
                        )
                    }
                }

                ResultError.right(flow)
            }
        } catch (ex: Exception) {
            ResultError.left(UnknownExerciseError(ex))
        }
    }
}