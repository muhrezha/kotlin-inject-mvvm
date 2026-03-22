package co.id.rezha.professional.ui.login

import android.annotation.SuppressLint
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.widget.Switch
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import co.id.rezha.professional.BaseActivity
import co.id.rezha.professional.R
import co.id.rezha.professional.data.local.tables.Token
import co.id.rezha.professional.data.network.BaseState
import co.id.rezha.professional.data.network.request.AuthRequest
import co.id.rezha.professional.data.network.responses.AuthResponse
import co.id.rezha.professional.data.local.usecase.TokenManager
import co.id.rezha.professional.databinding.ActivityLoginBinding
import co.id.rezha.professional.helpers.Constant
import co.id.rezha.professional.helpers.ErrorHelper
import co.id.rezha.professional.helpers.SharedPreferencesHelper
import co.id.rezha.professional.utils.HttpHeader
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class LoginActivity : BaseActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val viewModel: LoginViewModel by viewModels()

    private lateinit var prefs: SharedPreferencesHelper

    @Inject
    lateinit var tokenManager: TokenManager

    @SuppressLint("UseSwitchCompatOrMaterialCode")
    override fun onCreate(savedInstanceState: Bundle?) {
        prefs = SharedPreferencesHelper(this)
        val isBlue = prefs.getBoolean(Constant.KEY_THEME_IS_BLUE, false)

        setTheme(
            if (isBlue) R.style.Theme_MyApp_Blue
            else R.style.Theme_MyApp_Yellow
        )

        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val switchTheme = binding.switchTheme
        switchTheme.isChecked = isBlue
        switchTheme.setOnCheckedChangeListener { _, isChecked ->
            prefs.putBoolean(Constant.KEY_THEME_IS_BLUE, isChecked)
            recreate()   // refresh activity agar ganti theme
        }

        binding.btnLang.setOnClickListener {
            val current = prefs.getString("app_lang", "id")
            val newLang = if (current == "id") "en" else "id"
            prefs.setString("app_lang", newLang)
            recreate() // restart activity agar bahasa berubah
        }

        setupObservers()
        setupClickListeners()
    }

    private fun setupObservers() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.authState.collect { state ->
                    when (state) {
                        is BaseState.Idle -> {
                            // Initial state, do nothing
                        }
                        is BaseState.Loading -> {
                            showLoading(true)
                            disableForm()
                        }
                        is BaseState.Success -> {
                            showLoading(false)
                            enableForm()
                            onLoginSuccess(state.data)
                        }
                        is BaseState.Error -> {
                            showLoading(false)
                            enableForm()
                            showErrorMessage(state.message)
                            handleError(state.throwable ?: Exception(state.message))
                        }
                    }
                }
            }
        }
    }

    private fun setupClickListeners() {
        binding.btnLogin.setOnClickListener {
//            val email = binding.etEmail.text.toString()
//            val password = binding.etPassword.text.toString()
            val email = "rezha1@mailinator.com"
            val password = "Asdasd123!"

            if (validateForm(email, password)) {
                val authRequest = AuthRequest(
                    email = email,
                    password = password,
                    "mobile",
                    "password",
                    "",
                    Constant.FCM_TOKEN_WANDA4DES
                )
                viewModel.authLogin(authRequest)
            }
        }
    }

    private fun validateForm(email: String, password: String): Boolean {
        if (email.isEmpty()) {
            binding.etEmail.error = "Email is required"
            return false
        }

        if (password.isEmpty()) {
            binding.etPassword.error = "Password is required"
            return false
        }

        return true
    }

    private fun showLoading(show: Boolean) {
//        binding.progressBar.isVisible = show
        binding.btnLogin.isEnabled = !show
    }

    private fun disableForm() {
        binding.etEmail.isEnabled = false
        binding.etPassword.isEnabled = false
        binding.btnLogin.isEnabled = false
    }

    private fun enableForm() {
        binding.etEmail.isEnabled = true
        binding.etPassword.isEnabled = true
        binding.btnLogin.isEnabled = true
    }

    private fun onLoginSuccess(authResponse: AuthResponse) {
        lifecycleScope.launch {
            val saveSuccess = tokenManager.saveTokenFromAuthResponse(authResponse)

            if (saveSuccess) {
                Log.w(Constant.TAG, "✅ Login & token save successful!")

                val tokenInfo = tokenManager.getTokenInfo()
                Log.w(Constant.TAG, tokenInfo)

//                delay(1000)

                showToast("Success!")
            } else {
                Log.w(Constant.TAG, "❌ Login success but token save failed")
                showErrorMessage("Gagal menyimpan sesi login, coba kembali")
            }
        }
    }

    private fun showErrorMessage(message: String) {
        // Show error dialog or snackbar
        showToast("Error: $message")
    }

    private fun showToast(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show()
    }


    private fun handleError(exception: Throwable) {
        lifecycleScope.launch {
            ErrorHelper(
                context = this@LoginActivity,
                errorResponse = exception
            ).convertError()
//            ErrorHelper(
//                context = this@LoginActivity,
//                errorResponse = exception
//            ).convertError(
//                onBadRequestException = { errorMessage ->
//                    showCustomDialog("Error", errorMessage)
//                },
//                onUnauthenticateException = { response ->
//                    showCustomDialog("Session Expired", response ?: "Please login again")
//                }
//            )
        }
    }

    private fun showCustomDialog(title: String, message: String) {
        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .show()
    }

}
