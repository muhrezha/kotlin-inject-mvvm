package co.id.rezha.professional.data.repositories


import co.id.rezha.professional.data.network.responses.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    suspend fun getUsers(): Flow<List<User>>
}