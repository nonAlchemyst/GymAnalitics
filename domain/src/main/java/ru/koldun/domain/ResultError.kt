package ru.koldun.domain

typealias ResultError<T> = Either<BaseError, T>

abstract class BaseError {
    override fun toString(): String {
        throw NotImplementedError()
    }
}

abstract class ExerciseError: BaseError()
typealias ExerciseResultError<T> = Either<ExerciseError, T>

sealed class Either<out L, out R> {
    fun getRight(): R? = when (this) {
        is Right -> value
        is Left -> null
    }

    fun getLeft(): L? = when (this) {
        is Right -> null
        is Left -> error
    }

    inline fun <T> fold(onError: (L) -> T, onSuccess: (R) -> T): T = when (this) {
        is Right -> onSuccess(value)
        is Left -> onError(error)
    }

    inline fun <R1> map(block: (R) -> R1): Either<L, R1> = when (this) {
        is Right -> Right(block(value))
        is Left -> Left(error)
    }

    inline fun <R1> flatMap(block: (R) -> Either<@UnsafeVariance L, R1>): Either<L, R1> = when (this) {
        is Right -> block(value)
        is Left -> Left(error)
    }

    data class Left<out L>(val error: L): Either<L, Nothing>()
    data class Right<out R>(val value: R): Either<Nothing, R>()

    companion object {
        fun <L> left(error: L): Left<L> = Left(error)

        fun <R> right(value: R): Right<R> = Right(value)

        inline fun <R, L, R1, R2> chainOfThree(first: () -> Either<L, R>, second: () -> Either<L, R1>, third: () -> Either<L, R2>, onError: (L) -> Unit, onSuccess: (R, R1, R2) -> Unit) {
            first().fold(
                onError = onError,
                onSuccess = { it1 ->
                    second().fold(
                        onError = onError,
                        onSuccess = { it2 ->
                            third().fold(
                                onError = onError,
                                onSuccess = { it3 ->
                                    onSuccess(it1, it2, it3)
                                }
                            )
                        }
                    )
                }
            )
        }
    }
}