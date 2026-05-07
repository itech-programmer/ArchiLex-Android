package uz.qubemelon.archilex.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Laravel API envelope: { "type", "message", "data", "meta" }.
 * Success: data = word entry (WordItemDto).
 * Error (e.g. 404): data = null or error payload.
 */
data class ApiResponseDto(
    val type: String? = null,
    val message: String? = null,
    @SerializedName("data") val data: WordItemDto? = null,
    val meta: Any? = null
)
