package uz.qubemelon.archilex.data.remote.dto

import com.google.gson.annotations.SerializedName

data class FeedbackRequestDto(
    @SerializedName("message") val message: String,
    @SerializedName("email") val email: String? = null
)
