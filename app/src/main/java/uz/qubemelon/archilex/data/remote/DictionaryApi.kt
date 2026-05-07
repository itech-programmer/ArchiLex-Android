package uz.qubemelon.archilex.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import uz.qubemelon.archilex.data.remote.dto.ApiResponseDto
import uz.qubemelon.archilex.data.remote.dto.FeedbackRequestDto

/**
 * Laravel API (archilex.uz): GET /api/v1/entries/{lang}/{word}
 * Response: { type, message, data: { source, word, phonetic, meanings: [...] }, meta }
 */
interface DictionaryApi {

    @GET("/api/v1/entries/{lang}/{word}")
    suspend fun getWordResult(
        @Path("lang") lang: String,
        @Path("word") word: String
    ): ApiResponseDto

    @POST("/api/v1/feedback")
    suspend fun sendFeedback(@Body body: FeedbackRequestDto): ApiResponseDto
}