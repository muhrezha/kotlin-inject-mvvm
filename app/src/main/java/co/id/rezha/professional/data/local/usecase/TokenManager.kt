package co.id.rezha.professional.data.local.usecase

import android.util.Log
import co.id.rezha.professional.data.local.tables.Token
import co.id.rezha.professional.data.network.responses.AuthResponse
import co.id.rezha.professional.data.repositories.TokenRepository
import co.id.rezha.professional.helpers.Constant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenManager @Inject constructor(
    private val tokenRepository: TokenRepository
) {
    suspend fun saveTokenFromAuthResponse(authResponse: AuthResponse): Boolean {
        return try {
            val token = Token(
                id = 1,
                accessToken = authResponse.accessToken,
                refreshToken = authResponse.refreshToken,
                tokenType = authResponse.tokenType ?: "Bearer",
                expiresIn = authResponse.expiresIn ?: 3600,
                fcmToken = authResponse.fcmToken,
                papriRefreshToken = authResponse.papriRefreshToken,
                pakarRefreshToken = authResponse.pakarRefreshToken,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )

            val saveSuccess = tokenRepository.saveToken(token)

            if (saveSuccess) {
                Log.w(Constant.TAG,"✅ TokenManager: Token saved successfully")
            } else {
                Log.w(Constant.TAG,"❌ TokenManager: Failed to save token")
            }

            saveSuccess
        } catch (e: Exception) {
            Log.w(Constant.TAG,"💥 TokenManager Error: ${e.message}")
            false
        }
    }

    /**
     * Get access token for API calls
     * @return access token or null if not exists/expired
     */
    suspend fun getAccessToken(): String? {
        return try {
            val token = tokenRepository.getToken()
            if (token != null && !isTokenExpired(token)) {
                token.accessToken
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Check if user is logged in (has valid token)
     */
    suspend fun isLoggedIn(): Boolean {
        return try {
            val token = tokenRepository.getToken()
            token != null && !isTokenExpired(token)
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Check if token exists (regardless of expiry)
     */
    suspend fun hasToken(): Boolean {
        return tokenRepository.isTokenExist()
    }

    /**
     * Clear all tokens (logout)
     */
    suspend fun clearTokens() {
        tokenRepository.clearToken()
        Log.w(Constant.TAG,"🗑️ TokenManager: All tokens cleared")
    }

    /**
     * Get formatted authorization header
     * @return "Bearer <token>" or null
     */
    suspend fun getAuthorizationHeader(): String? {
        return getAccessToken()?.let { token ->
            "Bearer $token"
        }
    }

    /**
     * Check if token is expired
     */
    private fun isTokenExpired(token: co.id.rezha.professional.data.local.tables.Token): Boolean {
        return try {
            token.expiresIn?.let { expiresIn ->
                val currentTime = System.currentTimeMillis()
                val tokenAgeSeconds = (currentTime - token.updatedAt) / 1000
                tokenAgeSeconds > expiresIn
            } ?: true // Jika expiresIn null, anggap expired
        } catch (e: Exception) {
            true // Error, anggap expired
        }
    }

    /**
     * Get token info for debugging
     */
    suspend fun getTokenInfo(): String {
        return try {
            val token = tokenRepository.getToken()
            if (token != null) {
                """
                🔐 Token Status: VALID
                📝 Type: ${token.tokenType}
                ⏰ Expires In: ${token.expiresIn} seconds
                🕐 Last Updated: ${formatTime(token.updatedAt)}
                📊 Access Token: ${token.accessToken?.take(15)}...
                🔄 Refresh Token: ${token.refreshToken?.take(15)}...
                """.trimIndent()
            } else {
                "🔐 Token Status: NOT FOUND"
            }
        } catch (e: Exception) {
            "🔐 Token Status: ERROR - ${e.message}"
        }
    }

    /**
     * Simple time formatter
     */
    private fun formatTime(timestamp: Long): String {
        return try {
            val date = java.util.Date(timestamp)
            val formatter = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault())
            formatter.format(date)
        } catch (e: Exception) {
            "N/A"
        }
    }
}