package co.id.rezha.professional.helpers

import android.content.Context
import co.id.rezha.professional.R
import co.id.rezha.professional.ui.dialog.ErrorDialog
import co.id.rezha.professional.ui.dialog.WarningDialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class ErrorHelper(
    private val context: Context,
    private val errorResponse: Any?
) {
    private var funcName: String? = null

    fun setFuncName(funcName: String): ErrorHelper {
        this.funcName = funcName
        return this
    }

    suspend fun convertError(
        onForbiddenException: ((error: String) -> Unit)? = null,
        onTimeoutException: (() -> Unit)? = null,
        onNotModifiedException: (() -> Unit)? = null,
        onBadRequestException: ((error: String) -> Unit)? = null,
        onSocketException: (() -> Unit)? = null,
        onUnauthenticateException: ((response: String?) -> Unit)? = null,
        onNotFoundException: ((error: String) -> Unit)? = null,
        onUnreachableException: (() -> Unit)? = null,
        onPayloadTooLargeException: (() -> Unit)? = null,
        onHandledException: ((error: Any?) -> Unit)? = null,
        onUncaughtException: ((error: Any?) -> Unit)? = null
    ) {
        try {
            when (errorResponse) {
                is IOException -> {
                    when (errorResponse) {
                        is SocketTimeoutException -> handleTimeoutException(onTimeoutException)
                        is UnknownHostException -> handleSocketException(onSocketException)
                        else -> handleSocketException(onSocketException)
                    }
                }
                is HttpException -> {
                    handleHttpException(
                        errorResponse,
                        onForbiddenException,
                        onTimeoutException,
                        onNotModifiedException,
                        onBadRequestException,
                        onUnauthenticateException,
                        onNotFoundException,
                        onUnreachableException,
                        onPayloadTooLargeException,
                        onHandledException
                    )
                }
                else -> {
                    handleUncaughtException(errorResponse, onUncaughtException)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            handleUncaughtException(errorResponse, onUncaughtException)
        }
    }

    private suspend fun handleTimeoutException(onTimeoutException: (() -> Unit)?) {
        if (onTimeoutException != null) {
            onTimeoutException()
        } else {
            showWarningDialog(
                title = context.getString(R.string.error_title),
                message = context.getString(R.string.error_timeout)
            )
        }
    }

    private suspend fun handleSocketException(onSocketException: (() -> Unit)?) {
        if (onSocketException != null) {
            onSocketException()
        } else {
            showWarningDialog(
                title = context.getString(R.string.error_title),
                message = context.getString(R.string.error_network)
            )
        }
    }

    private suspend fun handleHttpException(
        httpException: HttpException,
        onForbiddenException: ((String) -> Unit)?,
        onTimeoutException: (() -> Unit)?,
        onNotModifiedException: (() -> Unit)?,
        onBadRequestException: ((String) -> Unit)?,
        onUnauthenticateException: ((String?) -> Unit)?,
        onNotFoundException: ((String) -> Unit)?,
        onUnreachableException: (() -> Unit)?,
        onPayloadTooLargeException: (() -> Unit)?,
        onHandledException: ((Any?) -> Unit)?
    ) {
        val errorCode = httpException.code()
        val errorMessage = parseErrorContentMessage(httpException)

        when (errorCode) {
            304 -> {
                onNotModifiedException?.invoke() ?: showWarningDialog(
                    title = context.getString(R.string.info_title),
                    message = "Tidak ada perubahan data"
                )
            }
            400 -> {
                onBadRequestException?.invoke(errorMessage) ?: showErrorDialog(
                    title = context.getString(R.string.error_title),
                    message = errorMessage
                )
            }
            401 -> {
                onUnauthenticateException?.invoke(errorMessage) ?: run {
                    // Handle logout atau navigasi ke login
                    // context.signOutApp()
                    showWarningDialog(
                        title = context.getString(R.string.error_title),
                        message = "Sesi kamu telah berakhir, silahkan masuk dengan akun kamu kembali"
                    )
                }
            }
            403 -> {
                onForbiddenException?.invoke(errorMessage) ?: showWarningDialog(
                    title = context.getString(R.string.error_title),
                    message = "Akses ditolak"
                )
            }
            404 -> {
                onNotFoundException?.invoke(errorMessage) ?: showErrorDialog(
                    title = context.getString(R.string.warning_title),
                    message = "Data tidak ditemukan"
                )
            }
            413 -> {
                onPayloadTooLargeException?.invoke() ?: showWarningDialog(
                    title = context.getString(R.string.error_title),
                    message = "File upload yang dikirim terlalu besar. Maksimal 2MB"
                )
            }
            500 -> {
                onHandledException?.invoke(httpException) ?: showWarningDialog(
                    title = context.getString(R.string.info_title),
                    message = "Internal Server Error (500). Hubungi developer untuk menyelesaikan masalah"
                )
            }
            501 -> {
                onHandledException?.invoke(httpException) ?: showWarningDialog(
                    title = context.getString(R.string.error_title),
                    message = "Not implemented. URL belum bisa diakses"
                )
            }
            503 -> {
                onHandledException?.invoke(httpException) ?: showWarningDialog(
                    title = "Under Maintenance",
                    message = "Saat ini server kami sedang dalam perbaikan. Silahkan ulangi beberapa saat lagi."
                )
            }
            504 -> {
                onUnreachableException?.invoke() ?: showWarningDialog(
                    title = context.getString(R.string.error_title),
                    message = "Server sedang sibuk. Silahkan coba beberapa saat lagi"
                )
            }
            else -> {
                onHandledException?.invoke(httpException) ?: showErrorDialog(
                    title = context.getString(R.string.warning_title),
                    message = "Terjadi kesalahan: $errorCode"
                )
            }
        }
    }

    private suspend fun handleUncaughtException(
        error: Any?,
        onUncaughtException: ((Any?) -> Unit)?
    ) {
        if (onUncaughtException != null) {
            onUncaughtException(error)
        } else {
            showWarningDialog(
                title = context.getString(R.string.info_title),
                message = "${funcName ?: ""}:\n${error ?: "Terjadi Kesalahan"}"
            )
        }
    }

    private suspend fun showWarningDialog(title: String, message: String) {
        withContext(Dispatchers.Main) {
            WarningDialog.show(
                context = context,
                title = title,
                message = message,
                buttonText = "Mengerti"
            )
        }
    }

    private suspend fun showErrorDialog(title: String, message: String) {
        withContext(Dispatchers.Main) {
            ErrorDialog.show(
                context = context,
                title = title,
                message = message,
                buttonText = "Mengerti"
            )
        }
    }

    private fun parseErrorContentMessage(exception: HttpException): String {
        return try {
            val errorBody = exception.response()?.errorBody()?.string()
            if (!errorBody.isNullOrEmpty()) {
                val jsonObject = JSONObject(errorBody)
                jsonObject.getString("message") ?: "Terjadi kesalahan"
            } else {
                exception.message() ?: "Terjadi kesalahan"
            }
        } catch (e: Exception) {
            exception.message() ?: "Terjadi kesalahan"
        }
    }
}