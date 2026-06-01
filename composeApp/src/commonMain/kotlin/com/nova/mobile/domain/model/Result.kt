package com.nova.mobile.domain.model

sealed class Result<out T> {
    data class Success<T>(val value: T) : Result<T>()
    data class Failure(val error: Throwable) : Result<Nothing>()

    inline fun <R> map(transform: (T) -> R): Result<R> = when (this) {
        is Success -> Success(transform(value))
        is Failure -> this
    }

    inline fun onSuccess(block: (T) -> Unit): Result<T> {
        if (this is Success) block(value)
        return this
    }

    inline fun onFailure(block: (Throwable) -> Unit): Result<T> {
        if (this is Failure) block(error)
        return this
    }

    companion object {
        inline fun <T> catching(block: () -> T): Result<T> =
            try { Success(block()) } catch (t: Throwable) { Failure(t) }
    }
}
