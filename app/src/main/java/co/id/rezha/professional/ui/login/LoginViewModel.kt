package co.id.rezha.professional.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.id.rezha.professional.data.local.usecase.TokenManager
import co.id.rezha.professional.data.network.BaseState
import co.id.rezha.professional.data.network.request.AuthRequest
import co.id.rezha.professional.data.repositories.PayuungRepository
import co.id.rezha.professional.helpers.Constant
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class LoginEvent {
    object NavigateToHome : LoginEvent()
}

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val payuungRepository: PayuungRepository,
    private val tokenManager: TokenManager,
) : ViewModel() {

    private val _authState = MutableStateFlow<BaseState<Unit>>(BaseState.Idle)
    val authState: StateFlow<BaseState<Unit>> = _authState.asStateFlow()

    // Channel untuk one-time navigation events — tidak akan di-replay ke collector baru
    private val _loginEvent = Channel<LoginEvent>(Channel.BUFFERED)
    val loginEvent = _loginEvent.receiveAsFlow()

    fun authLogin(email: String, password: String) {
        _authState.value = BaseState.Loading
        viewModelScope.launch {
            val request = AuthRequest(
                email = email,
                password = password,
                scope = "mobile",
                grantType = "password",
                authExternalId = "",
                fcmToken = Constant.FCM_TOKEN_WANDA4DES
            )

            payuungRepository.postLogin(request)
                .onSuccess { response ->
                    val authData = response.data
                    if (authData != null) {
                        val saved = tokenManager.saveTokenFromAuthResponse(authData)
                        if (saved) {
                            _authState.value = BaseState.Success(Unit)
                            _loginEvent.send(LoginEvent.NavigateToHome)
                        } else {
                            _authState.value = BaseState.Error(message = "Gagal menyimpan sesi login, coba lagi")
                        }
                    } else {
                        _authState.value = BaseState.Error(
                            message = response.message ?: "Data kosong dari server"
                        )
                    }
                }
                .onFailure { exception ->
                    _authState.value = BaseState.Error(
                        message = exception.message ?: "Login gagal",
                        throwable = exception
                    )
                }
        }
    }
}
