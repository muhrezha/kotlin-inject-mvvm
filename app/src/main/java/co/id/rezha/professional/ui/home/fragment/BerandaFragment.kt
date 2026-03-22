package co.id.rezha.professional.ui.home.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.core.view.isVisible
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import co.id.rezha.professional.R
import co.id.rezha.professional.data.network.responses.FilterItem
import co.id.rezha.professional.databinding.FragmentBerandaBinding
import co.id.rezha.professional.ui.home.adapter.ProductAdapter
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class BerandaFragment : Fragment() {

    private var _binding: FragmentBerandaBinding? = null
    private val binding get() = _binding!!

    private val viewModel: BerandaViewModel by viewModels()

    // Flag untuk membedakan perubahan teks oleh user vs oleh program
    // Mencegah infinite loop: programmatic setText → textChanged → selectFilter → setState → setText...
    private var isProgrammaticFilterUpdate = false

    private val productAdapter by lazy {
        ProductAdapter(
            onItemClick = { /* TODO: navigasi ke detail */ },
            onWishlistClick = { productId, currentIsWishlist ->
                viewModel.toggleWishlist(productId, currentIsWishlist)
            }
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBerandaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupSearch()
        setupFilterDropdown()
        setupSwipeRefresh()
        setupRetry()
        observeUiState()
    }

    // ─── Setup ───────────────────────────────────────────────────────────────

    private fun setupRecyclerView() {
        val layoutManager = LinearLayoutManager(requireContext())
        binding.rvProducts.apply {
            this.layoutManager = layoutManager
            adapter = productAdapter
            setHasFixedSize(true)
        }
        binding.rvProducts.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                if (dy <= 0) return
                val total = layoutManager.itemCount
                val lastVisible = layoutManager.findLastVisibleItemPosition()
                if (lastVisible >= total - 3) viewModel.loadMore()
            }
        })
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener { editable ->
            viewModel.onSearchQueryChanged(editable?.toString().orEmpty())
        }
    }

    private fun setupFilterDropdown() {
        // Tampilkan semua item saat dropdown di-tap (meski field kosong)
        binding.actvFilter.setOnClickListener {
            binding.actvFilter.showDropDown()
        }

        // User memilih salah satu filter dari dropdown
        binding.actvFilter.setOnItemClickListener { parent, _, position, _ ->
            val selected = parent.getItemAtPosition(position) as FilterItem
            viewModel.selectFilter(selected)
        }

        // Deteksi saat teks dikosongkan (user tap clear atau hapus manual)
        // isProgrammaticFilterUpdate mencegah loop saat kita yang set teks lewat kode
        binding.actvFilter.addTextChangedListener { text ->
            if (!isProgrammaticFilterUpdate && text?.isEmpty() == true) {
                viewModel.selectFilter(null)
            }
        }
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener { viewModel.refresh() }
    }

    private fun setupRetry() {
        binding.btnRetry.setOnClickListener { viewModel.loadProducts() }
    }

    // ─── Observe ─────────────────────────────────────────────────────────────

    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    renderFilterState(state)
                    renderProductState(state)
                }
            }
        }
    }

    // ─── Render ──────────────────────────────────────────────────────────────

    /**
     * Render filter section:
     * - isLoadingFilter  → shimmer nyala, dropdown sembunyi
     * - sukses           → shimmer mati, dropdown tampil dengan data
     * - setelah rotate   → restore selected filter text tanpa trigger ViewModel
     */
    private fun renderFilterState(state: BerandaUiState) {
        val isLoading = state.isLoadingFilter

        binding.shimmerFilter.isVisible = isLoading
        if (isLoading) binding.shimmerFilter.startShimmer()
        else binding.shimmerFilter.stopShimmer()

        binding.tilFilter.isVisible = !isLoading

        // Set adapter sekali saat filter items berubah (dari kosong ke hasil API)
        if (!isLoading && state.filterItems.isNotEmpty()) {
            val adapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                state.filterItems
            )
            binding.actvFilter.setAdapter(adapter)
        }

        // Restore teks selected filter saat Fragment di-recreate (rotate/back)
        // Gunakan flag agar addTextChangedListener tidak trigger selectFilter(null)
        val currentText = binding.actvFilter.text?.toString().orEmpty()
        val expectedText = state.selectedFilter?.name.orEmpty()
        if (currentText != expectedText) {
            isProgrammaticFilterUpdate = true
            binding.actvFilter.setText(expectedText, false)  // false = jangan filter dropdown
            isProgrammaticFilterUpdate = false
        }
    }

    private fun renderProductState(state: BerandaUiState) {
        binding.progressInitial.isVisible = state.isLoading
        binding.swipeRefresh.isVisible = !state.isLoading && state.error == null
        binding.swipeRefresh.isRefreshing = state.isRefreshing

        binding.layoutError.isVisible = state.error != null && !state.isLoading
        binding.tvError.text = state.error

        binding.progressLoadMore.isVisible = state.isLoadingMore
        binding.tvLoadMoreError.isVisible = state.loadMoreError != null
        binding.tvLoadMoreError.text = state.loadMoreError
        binding.tvEndOfList.isVisible = state.isEndOfList && state.products.isNotEmpty()

        binding.layoutEmpty.isVisible =
            !state.isLoading && state.error == null && state.products.isEmpty() && !state.isRefreshing

        if (!state.isLoading) {
            productAdapter.submitList(state.products)
        }
    }

    // ─── Lifecycle ───────────────────────────────────────────────────────────

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvProducts.adapter = null
        _binding = null
    }
}
