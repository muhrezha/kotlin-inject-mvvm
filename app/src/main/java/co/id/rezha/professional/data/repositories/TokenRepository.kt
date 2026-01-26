package co.id.rezha.professional.data.repositories

import android.util.Log
import co.id.rezha.professional.data.local.dao.TokenDao
import co.id.rezha.professional.data.local.tables.Token
import co.id.rezha.professional.helpers.Constant
import javax.inject.Inject

class TokenRepository @Inject constructor(
    private val tokenDao: TokenDao
) {

    suspend fun saveToken(token: Token): Boolean {
        return try {
            val rowId = tokenDao.insert(token)
            Log.w(Constant.TAG,"✅ Token inserted with rowId: $rowId")
            rowId > 0 // Return true jika berhasil
        } catch (e: Exception) {
            Log.w(Constant.TAG,"💥 Error inserting token: ${e.message}")
            e.printStackTrace()
            false
        }
    }

    suspend fun getToken(): Token? {
        return try {
            val token = tokenDao.getToken()
            if (token != null) {
                Log.w(Constant.TAG,"✅ Token found in database")
                Log.w(Constant.TAG,"   Access Token: ${token.accessToken?.take(20)}...")
                Log.w(Constant.TAG,"   Refresh Token: ${token.refreshToken?.take(20)}...")
            } else {
                Log.w(Constant.TAG,"📭 No token found in database")
            }
            token
        } catch (e: Exception) {
            Log.w(Constant.TAG,"💥 Error getting token: ${e.message}")
            null
        }
    }

    suspend fun isTokenSaved(): Boolean {
        return try {
            val count = tokenDao.getTokenCount()
            val hasToken = count > 0
            Log.w(Constant.TAG,"🔍 Token count in DB: $count, Has token: $hasToken")
            hasToken
        } catch (e: Exception) {
            Log.w(Constant.TAG,"💥 Error checking token: ${e.message}")
            false
        }
    }

    suspend fun updateToken(token: Token) {
        tokenDao.update(token)
    }

    suspend fun getAccessToken(): String? {
        return tokenDao.getAccessToken()
    }

    suspend fun getRefreshToken(): String? {
        return tokenDao.getRefreshToken()
    }

    suspend fun clearToken() {
        tokenDao.clearToken()
    }

    suspend fun isTokenExist(): Boolean {
        return tokenDao.getTokenCount() > 0
    }

    suspend fun saveTokenFromResponse(
        accessToken: String?,
        refreshToken: String?,
        tokenType: String? = "Bearer",
        expiresIn: Int? = 3600
    ) {
        val token = Token(
            id = 1,
            accessToken = accessToken,
            refreshToken = refreshToken,
            tokenType = tokenType,
            expiresIn = expiresIn,
            updatedAt = System.currentTimeMillis()
        )
        tokenDao.insert(token)
    }
}