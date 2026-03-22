package co.id.rezha.professional.ui.home.fragment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.id.rezha.professional.data.network.responses.FilterItem
import co.id.rezha.professional.data.network.responses.Product
import co.id.rezha.professional.data.repositories.PayuungRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BerandaUiState(
    // ── Product list ─────────────────────────────────────────────
    val products: List<Product> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val loadMoreError: String? = null,
    val isEndOfList: Boolean = false,
    val totalCount: Int = 0,

    // ── Filter ───────────────────────────────────────────────────
    val filterItems: List<FilterItem> = emptyList(),   // semua filter dari API
    val selectedFilter: FilterItem? = null,            // filter aktif saat ini
    val isLoadingFilter: Boolean = false,
    val filterError: String? = null
)

@HiltViewModel
class BerandaViewModel @Inject constructor(
    private val repository: PayuungRepository
) : ViewModel() {

    companion object {
        private const val PAGE_SIZE = 10
        private const val SEARCH_DEBOUNCE_MS = 400L
    }

    private val _uiState = MutableStateFlow(BerandaUiState())
    val uiState: StateFlow<BerandaUiState> = _uiState.asStateFlow()

    private var currentPage = 1
    private var currentSearchQuery = ""
    private var searchJob: Job? = null

    init {
        loadFilters()   // load filter list sekali saat ViewModel pertama dibuat
        loadProducts()
    }

    // ─── Filter ───────────────────────────────────────────────────────────────

    /** Ambil list filter dari API — dipanggil sekali di init */
    private fun loadFilters() {
        _uiState.update { it.copy(isLoadingFilter = true, filterError = null) }
        viewModelScope.launch {
            repository.getFilters()
                .onSuccess { filters ->
                    _uiState.update { it.copy(filterItems = filters, isLoadingFilter = false) }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoadingFilter = false, filterError = e.message) }
                }
        }
    }

    /**
     * Dipanggil saat user memilih item dari dropdown.
     * [filter] null berarti "Semua Kategori" (reset filter).
     */
    fun selectFilter(filter: FilterItem?) {
        // Abaikan jika filter tidak berubah
        if (_uiState.value.selectedFilter?.id == filter?.id) return

        currentPage = 1
        _uiState.update {
            it.copy(
                selectedFilter = filter,
                isLoading = true,
                products = emptyList(),
                isEndOfList = false,
                error = null
            )
        }
        viewModelScope.launch { fetchProducts() }
    }

    // ─── Product List ─────────────────────────────────────────────────────────

    fun loadProducts() {
        currentPage = 1
        _uiState.value = BerandaUiState(
            // Pertahankan filter state saat full reload
            filterItems = _uiState.value.filterItems,
            selectedFilter = _uiState.value.selectedFilter,
            isLoading = true
        )
        viewModelScope.launch { fetchProducts() }
    }

    fun refresh() {
        currentPage = 1
        _uiState.update { it.copy(isRefreshing = true, error = null, loadMoreError = null) }
        viewModelScope.launch { fetchProducts() }
    }

    fun loadMore() {
        val state = _uiState.value
        if (state.isLoadingMore || state.isEndOfList || state.isLoading || state.isRefreshing) return

        _uiState.update { it.copy(isLoadingMore = true, loadMoreError = null) }
        viewModelScope.launch { fetchProducts(isLoadMore = true) }
    }

    fun onSearchQueryChanged(query: String) {
        if (query == currentSearchQuery) return
        currentSearchQuery = query

        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            currentPage = 1
            _uiState.update {
                it.copy(isLoading = true, error = null, products = emptyList(), isEndOfList = false)
            }
            fetchProducts()
        }
    }

    private suspend fun fetchProducts(isLoadMore: Boolean = false) {
        repository.getProducts(
            page = currentPage,
            count = PAGE_SIZE,
            search = currentSearchQuery.takeIf { it.isNotBlank() },
            categoryId = _uiState.value.selectedFilter?.id
        ).onSuccess { response ->
            val newProducts = response.data
            val allProducts = if (isLoadMore) _uiState.value.products + newProducts else newProducts
            val isEnd = newProducts.isEmpty() || allProducts.size >= response.count

            _uiState.update { state ->
                state.copy(
                    products = allProducts,
                    isLoading = false,
                    isRefreshing = false,
                    isLoadingMore = false,
                    isEndOfList = isEnd,
                    error = null,
                    loadMoreError = null,
                    totalCount = response.count
                )
            }
            if (!isEnd) currentPage++

        }.onFailure { exception ->
            _uiState.update { state ->
                if (isLoadMore) {
                    state.copy(isLoadingMore = false, loadMoreError = exception.message ?: "Gagal memuat lebih banyak")
                } else {
                    state.copy(isLoading = false, isRefreshing = false, error = exception.message ?: "Gagal memuat produk")
                }
            }
        }
    }

    // ─── Wishlist ─────────────────────────────────────────────────────────────

    fun toggleWishlist(productId: Int, currentIsWishlist: Boolean) {
        if (_uiState.value.products.find { it.id == productId }?.isLoadingWishlist == true) return

        updateProductWishlistState(productId, isLoadingWishlist = true)

        viewModelScope.launch {
            val result = if (currentIsWishlist) repository.removeWishlist(productId)
                         else repository.addWishlist(productId)

            result
                .onSuccess {
                    _uiState.update { state ->
                        state.copy(
                            products = state.products.map { product ->
                                if (product.id == productId)
                                    product.copy(isWishlist = !currentIsWishlist, isLoadingWishlist = false)
                                else product
                            }
                        )
                    }
                }
                .onFailure { updateProductWishlistState(productId, isLoadingWishlist = false) }
        }
    }

    private fun updateProductWishlistState(productId: Int, isLoadingWishlist: Boolean) {
        _uiState.update { state ->
            state.copy(
                products = state.products.map { product ->
                    if (product.id == productId) product.copy(isLoadingWishlist = isLoadingWishlist)
                    else product
                }
            )
        }
    }
}
