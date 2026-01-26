package co.id.rezha.professional.data.local.tables

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "token")
data class Token(
    @PrimaryKey(autoGenerate = false)
    @ColumnInfo(name = "id")
    @SerializedName("id")
    val id: Int = 1,

    @ColumnInfo(name = "refresh_token")
    @SerializedName("refresh_token")
    val refreshToken: String? = null,

    @ColumnInfo(name = "access_token")
    @SerializedName("access_token")
    val accessToken: String? = null,

    @ColumnInfo(name = "token_type")
    @SerializedName("token_type")
    val tokenType: String? = null,

    @ColumnInfo(name = "expires_in")
    @SerializedName("expires_in")
    val expiresIn: Int? = null,

    @ColumnInfo(name = "fcm_token")
    @SerializedName("fcm_token")
    val fcmToken: String? = null,

    @ColumnInfo(name = "is_pakar_active")
    @SerializedName("is_pakar_active")
    val isPakarActive: Boolean? = null,

    @ColumnInfo(name = "papri_refresh_token")
    @SerializedName("papri_refresh_token")
    val papriRefreshToken: String? = null,

    @ColumnInfo(name = "pakar_refresh_token")
    @SerializedName("pakar_refresh_token")
    val pakarRefreshToken: String? = null,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)