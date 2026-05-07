package uz.qubemelon.archilex.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import uz.qubemelon.archilex.data.remote.DictionaryApi
import uz.qubemelon.archilex.data.remote.dto.ApiResponseDto
import uz.qubemelon.archilex.data.remote.dto.FeedbackRequestDto
import uz.qubemelon.archilex.domain.model.WordItem
import uz.qubemelon.archilex.domain.repository.DictionaryRepository
import uz.qubemelon.archilex.core.common.Result
import uz.qubemelon.archilex.data.mapper.toWordItem
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DictionaryRepositoryImplementation @Inject constructor(
    private val api: DictionaryApi,
    private val gson: com.google.gson.Gson
) : DictionaryRepository {

    override suspend fun getWordResult(
        word: String,
        lang: String
    ): Flow<Result<WordItem>> {
        return flow {
            emit(Result.Loading())

            val response = try {
                api.getWordResult(lang = lang, word = word)
            } catch (e: HttpException) {
                e.printStackTrace()
                val message = parseErrorMessage(e) ?: "No Definitions Found"
                emit(Result.Error(message))
                return@flow
            }             catch (e: IOException) {
                e.printStackTrace()
                emit(Result.Error(e.message ?: "Network Error"))
                return@flow
            } catch (e: com.google.gson.JsonSyntaxException) {
                e.printStackTrace()
                emit(Result.Error("Server returned an unexpected response. Please try again."))
                return@flow
            } catch (e: Exception) {
                e.printStackTrace()
                emit(Result.Error(e.message ?: "Unknown Error"))
                return@flow
            }

            val data = response.data
            if (data == null) {
                emit(Result.Error(response.message ?: "No data found for '$word'"))
                return@flow
            }

            emit(Result.Success(data.toWordItem()))
        }
    }

    override suspend fun sendFeedback(message: String, email: String?): Result<Unit> {
        return try {
            api.sendFeedback(FeedbackRequestDto(message = message, email = email))
            Result.Success(Unit)
        } catch (e: HttpException) {
            e.printStackTrace()
            Result.Error(parseErrorMessage(e) ?: "Error sending feedback")
        } catch (e: IOException) {
            e.printStackTrace()
            Result.Error(e.message ?: "Network Error")
        } catch (e: Exception) {
            e.printStackTrace()
            Result.Error(e.message ?: "Unknown Error")
        }
    }

    private fun parseErrorMessage(e: HttpException): String {
        return try {
            e.response()?.errorBody()?.string()?.let { body ->
                gson.fromJson(body, ApiResponseDto::class.java)?.message
            }
        } catch (_: Exception) {
            null
        } ?: e.message()
    }
}
