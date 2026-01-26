package co.id.rezha.professional.data.network.api

import co.id.rezha.professional.data.network.responses.User
import retrofit2.Response
import retrofit2.http.GET


interface ApiService {
    @GET("users")
    suspend fun getUsers(): Response<List<User>> // Langsung return List<User>
}