package co.id.rezha.professional.utils

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize


@Parcelize
open class HttpHeader(
    var token: String = "",
) : Parcelable {

    companion object {
        fun build(token: String): HttpHeader {
            return HttpHeader(token)
        }

//        fun build(account: Account? = null): HttpHeader {
//            return account?.let {
//                HttpHeader(it.token, it.idkString, it.name, it.companyName)
//            } ?: HttpHeader("", "", "", "")
//        }
    }
}

