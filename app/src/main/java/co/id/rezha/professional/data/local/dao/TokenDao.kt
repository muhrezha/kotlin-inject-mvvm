package co.id.rezha.professional.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import co.id.rezha.professional.data.local.tables.Token
import kotlinx.coroutines.flow.Flow

@Dao
interface TokenDao {
    @Query("SELECT * FROM token")
    fun getAll(): Flow<List<Token>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(token: Token): Long

    @Update
    suspend fun update(token: Token)

    @Query("SELECT * FROM token WHERE id = 1")
    suspend fun getToken(): Token?

    @Query("SELECT access_token FROM token WHERE id = 1")
    suspend fun getAccessToken(): String?

    @Query("SELECT refresh_token FROM token WHERE id = 1")
    suspend fun getRefreshToken(): String?

    @Query("DELETE FROM token")
    suspend fun clearToken()

    @Query("SELECT COUNT(*) FROM token")
    suspend fun getTokenCount(): Int

}