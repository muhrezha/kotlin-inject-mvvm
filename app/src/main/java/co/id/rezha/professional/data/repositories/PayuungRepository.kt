package co.id.rezha.professional.data.repositories

import co.id.rezha.professional.data.network.api.PayuungService
import co.id.rezha.professional.data.network.request.AuthRequest
import co.id.rezha.professional.data.network.responses.AuthResponse
import co.id.rezha.professional.data.network.responses.BaseResponse
import javax.inject.Inject

interface PayuungRepository {
    suspend fun postLogin(model: AuthRequest): Result<BaseResponse<AuthResponse>>
}

class PayuungRepositoryImpl @Inject constructor(
    private val payuungService: PayuungService
) : PayuungRepository {

    override suspend fun postLogin(model: AuthRequest): Result<BaseResponse<AuthResponse>> = try {
        val users = payuungService.auth(model)
        Result.success(users)
    } catch (e: Exception) {
        Result.failure(e)
    }
}