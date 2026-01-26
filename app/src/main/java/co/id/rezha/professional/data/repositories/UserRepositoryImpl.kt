package co.id.rezha.professional.data.repositories

import co.id.rezha.professional.data.network.api.ApiService
import co.id.rezha.professional.data.network.responses.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) : UserRepository {

    override suspend fun getUsers(): Flow<List<User>> = flow {
        try {
            val response = apiService.getUsers()
            if (response.isSuccessful) {
                val users = response.body() ?: emptyList()
                emit(users)
                println("DEBUG: Successfully loaded ${users.size} users")
            } else {
                println("DEBUG: API Error - ${response.code()}: ${response.message()}")
                emit(emptyList())
            }
        } catch (e: Exception) {
            println("DEBUG: Network Error - ${e.message}")
            emit(emptyList())
        }
    }
}