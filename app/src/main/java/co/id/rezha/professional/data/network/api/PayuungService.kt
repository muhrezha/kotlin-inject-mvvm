package co.id.rezha.professional.data.network.api

import co.id.rezha.professional.data.network.request.AuthRequest
import co.id.rezha.professional.data.network.responses.AuthResponse
import co.id.rezha.professional.data.network.responses.BaseResponse
import co.id.rezha.professional.data.network.responses.FilterItem
import co.id.rezha.professional.data.network.responses.ProductsApiResponse
import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface PayuungService {

    @POST("v2/m/public/users/auth")
    suspend fun auth(@Body body: AuthRequest): BaseResponse<AuthResponse>

    @GET("v3/products")
    suspend fun getProducts(
        @Query("page") page: Int,
        @Query("count") count: Int,
        @Query("search") search: String? = null,
        @Query("category_id") categoryId: Int? = null
    ): ProductsApiResponse

    @GET("products/filter")
    suspend fun getFilters(): List<FilterItem>

    @POST("products/{productId}/wishlist")
    suspend fun addWishlist(@Path("productId") productId: Int): ResponseBody

    @POST("products/{productId}/unwishlist")
    suspend fun removeWishlist(@Path("productId") productId: Int): ResponseBody
}
