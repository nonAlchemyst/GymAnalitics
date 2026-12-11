package ru.koldun.local

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import ru.koldun.domain.ExerciseError
import ru.koldun.domain.ExerciseResultError
import ru.koldun.domain.error.UnknownExerciseError

object ExerciseErrorHandler {
    suspend fun <T> handle(dispatcher: CoroutineDispatcher, block: suspend () -> T): ExerciseResultError<T> = withContext(dispatcher) {
        try {
            val result = block()
            ExerciseResultError.right(result)
        } catch (errorWrapper: ExerciseErrorWrapperException) {
            ExerciseResultError.left(errorWrapper.exerciseError)
        } catch (ex: Exception) {
            ExerciseResultError.left(UnknownExerciseError(ex))
        }
    }

    class ExerciseErrorWrapperException(val exerciseError: ExerciseError): Exception()
}