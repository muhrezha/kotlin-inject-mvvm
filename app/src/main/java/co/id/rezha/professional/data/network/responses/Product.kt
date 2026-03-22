package co.id.rezha.professional.data.network.responses

import com.google.gson.annotations.SerializedName

data class ProductsApiResponse(
    @SerializedName("count") val count: Int,
    @SerializedName("data") val data: List<Product>
)

data class Product(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("status") val status: String,
    @SerializedName("type") val type: String,
    @SerializedName("sub_type") val subType: String?,
    @SerializedName("sale_price") val salePrice: Long,
    @SerializedName("original_price") val originalPrice: Long,
    @SerializedName("is_discount") val isDiscount: Boolean,
    @SerializedName("discount_price") val discountPrice: Long?,
    @SerializedName("is_pre_order") val isPreOrder: Boolean,
    @SerializedName("filename_image") val filenameImage: String?,
    @SerializedName("vendor") val vendor: ProductVendor,
    @SerializedName("point_price") val pointPrice: Int,
    @SerializedName("is_wishlist") val isWishlist: Boolean,
    @SerializedName("product_categories") val productCategories: List<ProductCategory>,
    // Field UI-only: tidak dari API, Gson akan pakai default false saat deserialisasi
    val isLoadingWishlist: Boolean = false
)

data class ProductVendor(
    @SerializedName("id") val id: Int,
    @SerializedName("vendor_name") val vendorName: String,
    @SerializedName("url_logo") val urlLogo: String?,
    @SerializedName("city") val city: String?
)

data class ProductCategory(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("lang_en") val langEn: String,
    @SerializedName("lang_in") val langIn: String
)
