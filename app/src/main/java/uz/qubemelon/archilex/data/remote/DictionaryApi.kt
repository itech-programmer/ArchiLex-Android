package uz.qubemelon.archilex.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import uz.qubemelon.archilex.data.remote.dto.WordResultDto

interface DictionaryApi {

    @GET("/api/v2/entries/en/{word}")
    suspend fun getWordResult(
        @Path("word") word: String
    ): WordResultDto

}