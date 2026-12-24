package com.ensar.qmimisot.data.repository

import android.database.sqlite.SQLiteConstraintException
import kotlinx.coroutines.CancellationException

sealed class DataResult<out T> {
    data class Success<T>(val data: T): DataResult<T>()
    data class Error(val error: DataError): DataResult<Nothing>()
}

sealed class DataError {
    data object DuplicateName: DataError()
    data class StoreHasPurchases(val purchaseCount: Int): DataError()
    data object NotFound: DataError()
    data class Unexpected(val cause: Throwable): DataError()
}

internal suspend inline fun <T> safeWrite(
    onConstraintViolation: (SQLiteConstraintException) -> DataError
    = { DataError.Unexpected(it) },
    crossinline block: suspend () -> T
): DataResult<T> {
    return try {
        DataResult.Success(block())
    } catch(e: CancellationException) {
        throw e
    } catch(e: SQLiteConstraintException) {
        DataResult.Error(onConstraintViolation(e))
    } catch(e: Exception) {
        DataResult.Error(DataError.Unexpected(e))
    }
}