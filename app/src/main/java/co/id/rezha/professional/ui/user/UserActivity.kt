package co.id.rezha.professional.ui.user

import android.os.Bundle
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import androidx.lifecycle.lifecycleScope
import co.id.rezha.professional.R
import co.id.rezha.professional.data.network.responses.User
import co.id.rezha.professional.data.repositories.LastLocationRepository
import co.id.rezha.professional.ui.user.adapter.UserAdapter
import javax.inject.Inject

@AndroidEntryPoint
class UserActivity : AppCompatActivity() {

    @Inject
    lateinit var lastLocationRepository: LastLocationRepository

    private val viewModel: UserViewModel by viewModels()
    private lateinit var adapter: UserAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var errorText: TextView
    private lateinit var retryButton: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user)

        initViews()
        setupObservers()

        lastLocationRepository.setLastLocation("UserActivity")

        viewModel.loadUsers()
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerView)
        progressBar = findViewById(R.id.progressBar)
        errorText = findViewById(R.id.errorText)
        retryButton = findViewById(R.id.retryButton)

        adapter = UserAdapter()
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        retryButton.setOnClickListener {
            viewModel.clearError()
            viewModel.loadUsers()
        }
    }

    private fun setupObservers() {
        lifecycleScope.launch {
            viewModel.usersState.collect { users ->
                if (users.isNotEmpty()) {
                    showUsers(users)
                } else {
                    showEmptyState()
                }
            }
        }

        lifecycleScope.launch {
            viewModel.isLoading.collect { isLoading ->
                progressBar.visibility = if (isLoading) ProgressBar.VISIBLE else ProgressBar.GONE

                if (!isLoading) {
                    errorText.visibility = TextView.GONE
                    retryButton.visibility = MaterialButton.GONE
                    recyclerView.visibility = RecyclerView.VISIBLE
                }
            }
        }

        lifecycleScope.launch {
            viewModel.errorMessage.collect { error ->
                if (error != null) {
                    errorText.text = error
                    errorText.visibility = TextView.VISIBLE
                    retryButton.visibility = MaterialButton.VISIBLE
                    recyclerView.visibility = RecyclerView.GONE
                } else {
                    errorText.visibility = TextView.GONE
                    retryButton.visibility = MaterialButton.GONE
                }
            }
        }
    }

    private fun showUsers(users: List<User>) {
        recyclerView.visibility = RecyclerView.VISIBLE
        adapter.submitList(users)
        println("DEBUG: Showing ${users.size} users in UI")
    }

    private fun showEmptyState() {
        errorText.text = "No users found"
        errorText.visibility = TextView.VISIBLE
        recyclerView.visibility = RecyclerView.GONE
        retryButton.visibility = MaterialButton.VISIBLE
    }
}