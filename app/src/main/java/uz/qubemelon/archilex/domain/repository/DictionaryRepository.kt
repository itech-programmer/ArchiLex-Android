package uz.qubemelon.archilex.domain.repository

import kotlinx.coroutines.flow.Flow
import uz.qubemelon.archilex.core.common.Result
import uz.qubemelon.archilex.domain.model.WordItem

interface DictionaryRepository {
    suspend fun getWordResult(
        word: String,
        lang: String
    ): Flow<Result<WordItem>>

    suspend fun sendFeedback(message: String, email: String?): Result<Unit>
}