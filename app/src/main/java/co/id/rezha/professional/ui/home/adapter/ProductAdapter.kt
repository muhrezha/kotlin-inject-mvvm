package co.id.rezha.professional.ui.home.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import coil.transform.RoundedCornersTransformation
import co.id.rezha.professional.R
import co.id.rezha.professional.data.network.responses.Product
import co.id.rezha.professional.databinding.ItemProductBinding
import java.text.NumberFormat
import java.util.Locale

class ProductAdapter(
    private val onItemClick: (Product) -> Unit,
    private val onWishlistClick: (productId: Int, currentIsWishlist: Boolean) -> Unit
) : ListAdapter<Product, ProductAdapter.ProductViewHolder>(ProductDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ProductViewHolder(
        private val binding: ItemProductBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        init {
            binding.root.setOnClickListener {
                val pos = bindingAdapterPosition
                if (pos != RecyclerView.NO_ID.toInt()) {
                    onItemClick(getItem(pos))
                }
            }

            binding.btnWishlist.setOnClickListener {
                val pos = bindingAdapterPosition
                if (pos != RecyclerView.NO_ID.toInt()) {
                    val product = getItem(pos)
                    if (!product.isLoadingWishlist) {
                        onWishlistClick(product.id, product.isWishlist)
                    }
                }
            }
        }

        fun bind(product: Product) {
            binding.tvProductName.text = product.name
            binding.tvVendorName.text = product.vendor.vendorName
            binding.tvPrice.text = formatRupiah(product.salePrice)
            binding.tvPointPrice.text = "${formatNumber(product.pointPrice)} pts"
            binding.tvCategory.text = product.productCategories.firstOrNull()?.langIn.orEmpty()
            binding.tvDiscount.isVisible = product.isDiscount

            binding.ivProduct.load(product.filenameImage) {
                crossfade(true)
                placeholder(R.drawable.ic_warning)
                error(R.drawable.ic_error)
                transformations(RoundedCornersTransformation(8f))
            }

            bindWishlistState(product)
        }

        private fun bindWishlistState(product: Product) {
            // Toggle antara spinner dan icon hati
            binding.progressWishlist.isVisible = product.isLoadingWishlist
            binding.btnWishlist.isVisible = !product.isLoadingWishlist

            if (!product.isLoadingWishlist) {
                binding.btnWishlist.setImageResource(
                    if (product.isWishlist) R.drawable.ic_heart_filled
                    else R.drawable.ic_heart_outline
                )
            }
        }
    }

    // isLoadingWishlist dan isWishlist adalah bagian dari Product (data class),
    // sehingga areContentsTheSame = false saat salah satu berubah →
    // DiffUtil hanya rebind item itu saja, tidak seluruh list
    private class ProductDiffCallback : DiffUtil.ItemCallback<Product>() {
        override fun areItemsTheSame(oldItem: Product, newItem: Product) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Product, newItem: Product) =
            oldItem == newItem
    }

    private companion object {
        fun formatRupiah(amount: Long): String =
            "Rp ${NumberFormat.getNumberInstance(Locale("id", "ID")).format(amount)}"

        fun formatNumber(amount: Int): String =
            NumberFormat.getNumberInstance(Locale("id", "ID")).format(amount)
    }
}
