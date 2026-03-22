package co.id.rezha.professional.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor() : ViewModel() {

    // Badge count untuk notifikasi — bisa di-update dari push notification / API
    private val _notificationBadgeCount = MutableStateFlow(0)
    val notificationBadgeCount: StateFlow<Int> = _notificationBadgeCount.asStateFlow()

    fun setNotificationCount(count: Int) {
        _notificationBadgeCount.value = count
    }
}
