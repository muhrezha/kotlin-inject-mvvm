package co.id.rezha.professional.data.network

sealed class BaseState<out T> {
    object Idle : BaseState<Nothing>()
    object Loading : BaseState<Nothing>()
    data class Success<T>(val data: T) : BaseState<T>()
    data class Error(
        val message: String,
        val errorCode: Int? = null,
        val throwable: Throwable? = null
    ) : BaseState<Nothing>()

    fun isLoading(): Boolean = this is Loading
    fun isSuccess(): Boolean = this is Success
    fun isError(): Boolean = this is Error
}