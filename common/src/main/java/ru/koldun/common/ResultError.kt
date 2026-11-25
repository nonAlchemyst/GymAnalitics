package ru.koldun.common

typealias ResultError<T> = Either<BaseError, T>

abstract class BaseError {
    override fun toString(): String {
        throw NotImplementedError()
    }
}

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
    }
}