package co.id.rezha.professional.ui.home

import android.os.Bundle
import androidx.activity.viewModels
import androidx.fragment.app.Fragment
import co.id.rezha.professional.BaseActivity
import co.id.rezha.professional.R
import co.id.rezha.professional.databinding.ActivityHomeBinding
import co.id.rezha.professional.ui.home.fragment.BerandaFragment
import co.id.rezha.professional.ui.home.fragment.NotificationFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeActivity : BaseActivity() {

    private lateinit var binding: ActivityHomeBinding
    private val viewModel: HomeViewModel by viewModels()

    // Fragments dibuat sekali, disembunyikan/ditampilkan — bukan di-recreate setiap tab switch
    private val berandaFragment by lazy { BerandaFragment() }
    private val notificationFragment by lazy { NotificationFragment() }
    private var activeFragment: Fragment = berandaFragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            setupFragments()
        } else {
            // Restore fragment references setelah process death
            restoreFragments()
        }

        setupBottomNavigation()
        observeNotificationBadge()
    }

    // ─── Setup ───────────────────────────────────────────────────────────────

    private fun setupFragments() {
        supportFragmentManager.beginTransaction()
            .add(R.id.fragmentContainer, notificationFragment, NotificationFragment::class.java.simpleName)
            .hide(notificationFragment)
            .add(R.id.fragmentContainer, berandaFragment, BerandaFragment::class.java.simpleName)
            .commit()
        activeFragment = berandaFragment
    }

    private fun restoreFragments() {
        // Setelah process death, fragment manager otomatis me-restore fragment dari back stack
        val restored = supportFragmentManager.findFragmentByTag(BerandaFragment::class.java.simpleName)
        if (restored != null) activeFragment = restored
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            val target = when (item.itemId) {
                R.id.nav_beranda -> berandaFragment
                R.id.nav_notification -> notificationFragment
                else -> return@setOnItemSelectedListener false
            }
            if (target != activeFragment) {
                supportFragmentManager.beginTransaction()
                    .hide(activeFragment)
                    .show(target)
                    .commit()
                activeFragment = target
            }
            true
        }
    }

    private fun observeNotificationBadge() {
        // Badge di bottom nav untuk notifikasi baru
        // Gunakan getOrCreateBadge agar badge muncul di icon notifikasi
        // Dihapus jika count = 0
    }
}
