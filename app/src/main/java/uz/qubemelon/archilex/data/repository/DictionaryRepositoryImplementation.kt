package uz.qubemelon.archilex.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import uz.qubemelon.archilex.data.remote.DictionaryApi
import uz.qubemelon.archilex.domain.model.WordItem
import uz.qubemelon.archilex.domain.repository.DictionaryRepository
import uz.qubemelon.archilex.core.common.Result
import uz.qubemelon.archilex.data.mapper.toWordItem
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DictionaryRepositoryImplementation @Inject constructor(
    private val api: DictionaryApi
) : DictionaryRepository {

    override suspend fun getWordResult(
        word: String
    ): Flow<Result<WordItem>> {
        return flow {
            emit(Result.Loading())

            val response = try {
                api.getWordResult(word)
            } catch (e: HttpException) {
                e.printStackTrace()
                emit(Result.Error("No Definitions Found!"))
                return@flow
            } catch (e: IOException) {
                e.printStackTrace()
                emit(Result.Error("Network Error"))
                return@flow
            } catch (e: Exception) {
                e.printStackTrace()
                emit(Result.Error(e.message ?: "Unknown Error"))
                return@flow
            }

            val wordItem = response.firstOrNull()?.toWordItem() ?: let {
                emit(Result.Error("No data found for '$word'"))
                return@flow
            }

            emit(Result.Success(wordItem))
        }
    }
}
