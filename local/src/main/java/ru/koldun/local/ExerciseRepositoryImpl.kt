package ru.koldun.local

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import ru.koldun.domain.ExerciseRepository
import ru.koldun.domain.ExerciseResultError
import ru.koldun.domain.entity.Exercise
import ru.koldun.domain.entity.GymnasticType
import ru.koldun.domain.entity.MeasurementType
import ru.koldun.domain.entity.UpdateExercise
import ru.koldun.domain.error.NotFoundExerciseError
import ru.koldun.local.exercise.ExerciseDao
import ru.koldun.local.exercise.ExerciseEntity
import ru.koldun.local.exercise.ExerciseMapper
import ru.koldun.local.gymanstic.ExerciseGymnasticEntity
import ru.koldun.local.gymanstic.ExerciseGymnasticRepEntity
import ru.koldun.local.gymanstic.GymnasticDao
import ru.koldun.local.gymanstic.GymnasticEntity
import ru.koldun.local.measurement.MeasurementDao
import ru.koldun.local.measurement.MeasurementEntity
import java.util.UUID

class ExerciseRepositoryImpl(
    private val exerciseDao: ExerciseDao,
    private val measurementDao: MeasurementDao,
    private val gymnasticDao: GymnasticDao,
    private val dispatcher: CoroutineDispatcher,
    private val mutex: Mutex,
    private val mapper: ExerciseMapper
): ExerciseRepository {

    override suspend fun openExerciseBy(id: String): ExerciseResultError<Exercise> =
        ExerciseErrorHandler.handle(dispatcher) {
            mutex.withLock {
                gymnasticDao.getExerciseWithDetails(id)?.let {
                    mapper(it)
                } ?: throw ExerciseErrorHandler.ExerciseErrorWrapperException(NotFoundExerciseError(id))
            }
        }

    override suspend fun deleteGymnasticFromExercise(
        exerciseId: String,
        exerciseGymnasticId: String
    ): ExerciseResultError<Exercise> =
        ExerciseErrorHandler.handle(dispatcher) {
            mutex.withLock {
                gymnasticDao.deleteExerciseGymnasticBy(exerciseGymnasticId)
            }
        }.flatMap { openExerciseBy(exerciseId) }

    override suspend fun deleteExercise(
        exerciseId: String
    ): ExerciseResultError<List<Exercise>> =
        ExerciseErrorHandler.handle(dispatcher) {
            mutex.withLock {
                exerciseDao.deleteExerciseBy(exerciseId)
            }
        }.flatMap { getAllExercises() }

    override suspend fun createExercise(): ExerciseResultError<Exercise> =
        ExerciseErrorHandler.handle(dispatcher) {
            val exerciseEntity = ExerciseEntity(
                uuid = UUID.randomUUID().toString(),
                date = System.currentTimeMillis(),
                updateAt = System.currentTimeMillis()
            )

            mutex.withLock {
                exerciseDao.insertExercise(exerciseEntity)
            }

            exerciseEntity.uuid
        }.flatMap { uuid -> openExerciseBy(uuid) }

    override suspend fun getGymnasticTypes(): ExerciseResultError<List<GymnasticType>> =
        ExerciseErrorHandler.handle(dispatcher) {
            mutex.withLock {
                gymnasticDao.getAllGymnastics().map {
                    GymnasticType(
                        id = it.uuid,
                        name = it.name
                    )
                }
            }
        }

    override suspend fun getMeasurementTypes(): ExerciseResultError<List<MeasurementType>> =
        ExerciseErrorHandler.handle(dispatcher) {
            mutex.withLock {
                measurementDao.getAllMeasurements().map {
                    MeasurementType(
                        id = it.uuid,
                        name = it.name
                    )
                }
            }
        }

    override suspend fun getAllExercises(): ExerciseResultError<List<Exercise>> =
        ExerciseErrorHandler.handle(dispatcher) {
            mutex.withLock {
                exerciseDao.getAllExercises().mapNotNull { exerciseEntity ->
                    gymnasticDao.getExerciseWithDetails(exerciseEntity.uuid)?.let {
                        mapper(it)
                    }
                }
            }
        }

    override suspend fun addGymnasticType(name: String): ExerciseResultError<List<GymnasticType>> =
        ExerciseErrorHandler.handle(dispatcher) {
            mutex.withLock {
                gymnasticDao.insertGymnastic(
                    GymnasticEntity(
                        uuid = UUID.randomUUID().toString(),
                        name = name
                    )
                )
            }
        }.flatMap { getGymnasticTypes() }

    override suspend fun addMeasurementType(name: String): ExerciseResultError<List<MeasurementType>> =
        ExerciseErrorHandler.handle(dispatcher) {
            mutex.withLock {
                measurementDao.insertMeasurement(
                    MeasurementEntity(
                        uuid = UUID.randomUUID().toString(),
                        name = name
                    )
                )
            }
        }.flatMap { getMeasurementTypes() }

    override suspend fun updateExercise(update: UpdateExercise): ExerciseResultError<Exercise> =
        ExerciseErrorHandler.handle(dispatcher) {
            when (update) {
                is UpdateExercise.AddGymnastic -> {
                    mutex.withLock {
                        gymnasticDao.insertExerciseGymnastic(
                            ExerciseGymnasticEntity(
                                uuid = UUID.randomUUID().toString(),
                                exerciseId = update.exerciseId,
                                gymnasticId = update.gymnasticTypeId,
                                date = System.currentTimeMillis()
                            )
                        )
                    }
                }

                is UpdateExercise.AddRepToGymnastic -> {
                    mutex.withLock {
                        gymnasticDao.insertExerciseGymnasticRep(
                            ExerciseGymnasticRepEntity(
                                uuid = UUID.randomUUID().toString(),
                                exerciseGymnasticId = update.exerciseGymnasticId,
                                count = update.count,
                                measurementId = update.measurementId,
                                measurementCount = update.measurementCount
                            )
                        )
                    }
                }

                is UpdateExercise.EditRepInGymnastic -> {
                    mutex.withLock {
                        gymnasticDao.insertExerciseGymnasticRep(
                            ExerciseGymnasticRepEntity(
                                uuid = update.repId,
                                exerciseGymnasticId = update.exerciseGymnasticId,
                                count = update.newCount,
                                measurementId = update.newMeasurementId,
                                measurementCount = update.newMeasurementCount
                            )
                        )
                    }
                }
            }
        }.flatMap { openExerciseBy(update.exerciseId) }
}