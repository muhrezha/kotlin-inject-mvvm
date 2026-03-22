package co.id.rezha.professional.ui.login

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.viewModels
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import co.id.rezha.professional.BaseActivity
import co.id.rezha.professional.data.network.BaseState
import co.id.rezha.professional.databinding.ActivityLoginBinding
import co.id.rezha.professional.helpers.Constant
import co.id.rezha.professional.helpers.ErrorHelper
import co.id.rezha.professional.helpers.SharedPreferencesHelper
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
@SuppressLint("UseSwitchCompatOrMaterialCode")
class LoginActivity : BaseActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val viewModel: LoginViewModel by viewModels()

    // Digunakan untuk UI control (theme switch & language toggle)
    private lateinit var prefs: SharedPreferencesHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = SharedPreferencesHelper(this)

        setupWindowInsets()
        setupThemeSwitch()
        setupLanguageButton()
        setupClickListeners()
        observeAuthState()
        observeLoginEvents()
    }

    // ─── Setup ───────────────────────────────────────────────────────────────

    private fun setupWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun setupThemeSwitch() {
        val isBlue = prefs.getBoolean(Constant.KEY_THEME_IS_BLUE, false)
        binding.switchTheme.isChecked = isBlue
        binding.switchTheme.setOnCheckedChangeListener { _, isChecked ->
            prefs.putBoolean(Constant.KEY_THEME_IS_BLUE, isChecked)
            recreate()
        }
    }

    private fun setupLanguageButton() {
        binding.btnLang.setOnClickListener {
            val current = prefs.getString("app_lang", "id")
            prefs.setString("app_lang", if (current == "id") "en" else "id")
            recreate()
        }
    }

    private fun setupClickListeners() {
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString()
            if (validateForm(email, password)) {
                viewModel.authLogin(email, password)
            }
        }
    }

    // ─── Observers ───────────────────────────────────────────────────────────

    private fun observeAuthState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.authState.collect { state ->
                    when (state) {
                        is BaseState.Idle -> Unit
                        is BaseState.Loading -> setFormEnabled(false)
                        is BaseState.Success -> setFormEnabled(true)
                        is BaseState.Error -> {
                            setFormEnabled(true)
                            handleError(state.throwable ?: Exception(state.message))
                        }
                    }
                }
            }
        }
    }

    private fun observeLoginEvents() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.loginEvent.collect { event ->
                    when (event) {
                        is LoginEvent.NavigateToHome -> navigateToHome()
                    }
                }
            }
        }
    }

    // ─── UI Helpers ──────────────────────────────────────────────────────────

    private fun validateForm(email: String, password: String): Boolean {
        if (email.isEmpty()) {
            binding.etEmail.error = "Email wajib diisi"
            return false
        }
        if (password.isEmpty()) {
            binding.etPassword.error = "Password wajib diisi"
            return false
        }
        return true
    }

    private fun setFormEnabled(enabled: Boolean) {
        binding.etEmail.isEnabled = enabled
        binding.etPassword.isEnabled = enabled
        binding.btnLogin.isEnabled = enabled
    }

    private fun navigateToHome() {
        startActivity(android.content.Intent(this, co.id.rezha.professional.ui.home.HomeActivity::class.java))
        finish()
    }

    private fun handleError(exception: Throwable) {
        lifecycleScope.launch {
            ErrorHelper(
                context = this@LoginActivity,
                errorResponse = exception
            ).convertError()
        }
    }
}
