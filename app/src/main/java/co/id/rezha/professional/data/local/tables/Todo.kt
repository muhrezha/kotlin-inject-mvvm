package co.id.rezha.professional.data.local.tables

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "todos")
data class Todo(
    @SerializedName("finish_upgrade")
    val finish_upgrade: String = "",

    @SerializedName("fixed")
    val fixed: String = "",

    @SerializedName("versi")
    val versi: String = "",

    @SerializedName("okelah")
    val okelah: String = "",

    @PrimaryKey
    @SerializedName("id")
    val id: Int,

    @SerializedName("title")
    val title: String,

    @SerializedName("completed")
    val completed: Boolean,

    @SerializedName("userId")
    val userId: Int,
)