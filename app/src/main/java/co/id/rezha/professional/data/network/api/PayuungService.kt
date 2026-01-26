package co.id.rezha.professional.data.network.api

import co.id.rezha.professional.data.network.request.AuthRequest
import co.id.rezha.professional.data.network.responses.AuthResponse
import co.id.rezha.professional.data.network.responses.BaseResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface PayuungService {
    @POST("v2/m/public/users/auth")
    suspend fun auth(@Body body: AuthRequest): BaseResponse<AuthResponse>
}