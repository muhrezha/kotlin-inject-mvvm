package co.id.rezha.professional

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import co.id.rezha.professional.data.local.database.AppDatabase
import co.id.rezha.professional.databinding.ActivityMainBinding
import co.id.rezha.professional.ui.login.LoginActivity
import co.id.rezha.professional.ui.todo.TodoActivity
import co.id.rezha.professional.ui.user.UserActivity

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    private val db by lazy { AppDatabase.getInstance(this) }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.btnUserActivity.setOnClickListener {
            val intent = Intent(this, UserActivity::class.java)
            startActivity(intent)        }

        binding.btnTodoActivity.setOnClickListener {
            val intent = Intent(this, TodoActivity::class.java)
            startActivity(intent)        }

        binding.btnLogin.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)        }
    }

}