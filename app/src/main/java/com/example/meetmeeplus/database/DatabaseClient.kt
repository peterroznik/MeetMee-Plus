package com.example.meetmeeplus.database

interface DatabaseClient {
    fun saveData(data: String): Result<Unit>
}

class DefaultDatabaseClient : DatabaseClient {
    override fun saveData(data: String): Result<Unit> {
        // Simulated database persistence
        if (data.length > 1000) {
            return Result.failure(PersistenceError.DatabaseError("Data size exceeds limit"))
        }

        // In a real implementation, this would interact with the actual database
        // For example: Firestore, Room, or other persistence mechanism
        return Result.success(Unit)
    }
}

sealed class PersistenceError : Exception() {
    data class DatabaseError(override val message: String) : PersistenceError()
    data class NetworkError(override val cause: Throwable) : PersistenceError()
}