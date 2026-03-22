package co.id.rezha.professional.data.repositories

import co.id.rezha.professional.data.network.api.PayuungService
import co.id.rezha.professional.data.network.request.AuthRequest
import co.id.rezha.professional.data.network.responses.AuthResponse
import co.id.rezha.professional.data.network.responses.BaseResponse
import co.id.rezha.professional.data.network.responses.FilterItem
import co.id.rezha.professional.data.network.responses.ProductsApiResponse
import javax.inject.Inject

interface PayuungRepository {
    suspend fun postLogin(model: AuthRequest): Result<BaseResponse<AuthResponse>>
    suspend fun getProducts(page: Int, count: Int, search: String? = null, categoryId: Int? = null): Result<ProductsApiResponse>
    suspend fun getFilters(): Result<List<FilterItem>>
    suspend fun addWishlist(productId: Int): Result<Unit>
    suspend fun removeWishlist(productId: Int): Result<Unit>
}

class PayuungRepositoryImpl @Inject constructor(
    private val payuungService: PayuungService
) : PayuungRepository {

    override suspend fun postLogin(model: AuthRequest): Result<BaseResponse<AuthResponse>> = try {
        Result.success(payuungService.auth(model))
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun getProducts(page: Int, count: Int, search: String?, categoryId: Int?): Result<ProductsApiResponse> = try {
        Result.success(payuungService.getProducts(page = page, count = count, search = search, categoryId = categoryId))
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun getFilters(): Result<List<FilterItem>> = try {
        Result.success(payuungService.getFilters())
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun addWishlist(productId: Int): Result<Unit> = try {
        payuungService.addWishlist(productId).close()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun removeWishlist(productId: Int): Result<Unit> = try {
        payuungService.removeWishlist(productId).close()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
