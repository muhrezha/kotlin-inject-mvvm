package co.id.rezha.professional.data.network.responses

import com.google.gson.annotations.SerializedName

data class FilterItem(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String
) {
    // AutoCompleteTextView memanggil toString() untuk menampilkan teks di dropdown
    override fun toString() = name
}
