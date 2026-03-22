package co.id.rezha.professional.ui.home.adapter

import co.id.rezha.professional.data.network.responses.Product

/**
 * UI model yang membungkus [Product] dengan state tambahan untuk keperluan tampilan.
 * Dipisah dari domain model agar model API tidak terkontaminasi logika UI.
 *
 * [isWishlistLoading] true → tampilkan ProgressBar, sembunyikan icon hati
 */
data class ProductUiModel(
    val product: Product,
    val isWishlistLoading: Boolean = false
)
