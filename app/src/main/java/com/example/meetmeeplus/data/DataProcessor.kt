package com.example.meetmeeplus.data

import com.example.meetmeeplus.database.DatabaseClient

interface DataProcessor {
    fun process(input: Map<String, Any>): Result<Unit>
}

class DefaultDataProcessor(private val databaseClient: DatabaseClient) : DataProcessor {
    override fun process(input: Map<String, Any>): Result<Unit> {
        // Input validation
        if (input.isEmpty()) {
            return Result.failure(DataProcessingError.InvalidInputError("Input cannot be empty"))
        }

        if (!input.containsKey("requiredField")) {
            return Result.failure(DataProcessingError.InvalidInputError("Missing required field: requiredField"))
        }

        // Type validation
        if (input["requiredField"] !is String) {
            return Result.failure(DataProcessingError.InvalidInputError("requiredField must be a String"))
        }

        // Data processing
        val data = input["requiredField"] as String
        val processedData = data.uppercase()

        // Persistence using database client
        return databaseClient.saveData(processedData)
    }
}

sealed class DataProcessingError : Exception() {
    data class InvalidInputError(override val message: String) : DataProcessingError()
    data class PersistenceError(override val cause: Throwable) : DataProcessingError()
}