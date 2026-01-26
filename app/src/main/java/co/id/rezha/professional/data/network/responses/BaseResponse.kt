package co.id.rezha.professional.data.network.responses

import com.google.gson.annotations.SerializedName

data class BaseResponse<T>(
    @SerializedName("status") val status: Int?,
    @SerializedName("code") val code: Int?,
    @SerializedName("data") val data: T?,
    @SerializedName("message") val message: String?
)