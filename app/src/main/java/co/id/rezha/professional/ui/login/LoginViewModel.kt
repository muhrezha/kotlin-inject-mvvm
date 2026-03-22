package co.id.rezha.professional.ui.login

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.id.rezha.professional.data.local.tables.Token
import co.id.rezha.professional.data.network.BaseState
import co.id.rezha.professional.data.network.request.AuthRequest
import co.id.rezha.professional.data.network.responses.AuthResponse
import co.id.rezha.professional.data.repositories.PayuungRepository
import co.id.rezha.professional.data.repositories.TokenRepository
import co.id.rezha.professional.helpers.Constant
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val payuungRepository: PayuungRepository,
    private val tokenRepository: TokenRepository,
    ) : ViewModel() {

    private val _authState = MutableStateFlow<BaseState<AuthResponse>>(BaseState.Idle)
    val authState: StateFlow<BaseState<AuthResponse>> = _authState

    fun authLogin(model: AuthRequest) {
        _authState.value = BaseState.Loading
        viewModelScope.launch {
            try {
                payuungRepository.postLogin(model)
                    .onSuccess { baseResponse ->
                        baseResponse.data?.let { authData ->
                            _authState.value = BaseState.Success(authData)
                            saveTokenToDatabase(authData)
                        } ?: run {
                            _authState.value = BaseState.Error(
                                message = baseResponse.message ?: "Data is empty",
                                errorCode = baseResponse.code
                            )
                        }
                    }
                    .onFailure { exception ->
                        _authState.value = BaseState.Error(
                            message = exception.message ?: "Login failed",
                            throwable = exception
                        )
                    }
            } catch (e: Exception) {
                _authState.value = BaseState.Error(message = e.message ?: "Unknown error", throwable = e)
            }
        }
    }


    private suspend fun saveTokenToDatabase(authResponse: AuthResponse) {
        try {
            val token = Token(
                id = 1,
                accessToken = authResponse.accessToken,
                refreshToken = authResponse.refreshToken,
                tokenType = authResponse.tokenType,
                expiresIn = authResponse.expiresIn,
                fcmToken = authResponse.fcmToken,
//                isPakarActive = authResponse.isPakarActive ?: false,
                papriRefreshToken = authResponse.papriRefreshToken,
                pakarRefreshToken = authResponse.pakarRefreshToken,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )

            val saveSuccess = tokenRepository.saveToken(token)

            if (saveSuccess) {
                Log.w(Constant.TAG,"Token saved successfully")
                Log.w(Constant.TAG,"Access Token: ${authResponse.accessToken?.take(20)}...")
                Log.w(Constant.TAG,"Refresh Token: ${authResponse.refreshToken?.take(20)}...")
                // Verifikasi token tersimpan
//                verifyTokenSaved()
            } else {
                Log.w(Constant.TAG,"Failed to save token")
            }

//            tokenRepository.saveToken(token)
//            Log.w(Constant.TAG,"Token saved successfully")
//            Log.w(Constant.TAG,"Access Token: ${authResponse.accessToken?.take(20)}...")
//            Log.w(Constant.TAG,"Refresh Token: ${authResponse.refreshToken?.take(20)}...")
        } catch (e: Exception) {
            Log.w(Constant.TAG,"Error saving token: ${e.message}")
            e.printStackTrace()
        }
    }
//
//    private suspend fun verifyTokenSaved() {
//        // Cek apakah token benar-benar tersimpan
//        val tokenExists = tokenRepository.isTokenSaved()
//        println("🔍 Token exists in DB: $tokenExists")
//
//        // Ambil dan print token yang tersimpan
//        val savedToken = tokenRepository.getToken()
//        savedToken?.let {
//            Log.w(Constant.TAG,"📋 Saved Token Details:")
//            Log.w(Constant.TAG,"   ID: ${it.id}")
//            Log.w(Constant.TAG,"   Access Token: ${it.accessToken?.take(30)}...")
//            Log.w(Constant.TAG,"   Token Type: ${it.tokenType}")
//            Log.w(Constant.TAG,"   Expires In: ${it.expiresIn}")
//            Log.w(Constant.TAG,"   Updated At: ${SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(it.updatedAt))}")
//        }
//    }

}