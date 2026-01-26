package co.id.rezha.professional.utils

import android.util.Log
import co.id.rezha.professional.helpers.Constant
import okhttp3.Interceptor
import okhttp3.Response
import okio.Buffer

class DebugInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val requestBody = request.body

        // Log request
        Log.w(Constant.TAG,"\n=== 🚀 API REQUEST ===")
        Log.w(Constant.TAG,"URL: ${request.url}")
        Log.w(Constant.TAG,"Method: ${request.method}")
        Log.w(Constant.TAG,"Headers: ${request.headers}")

        if (requestBody != null) {
            val buffer = Buffer()
            requestBody.writeTo(buffer)
            Log.w(Constant.TAG,"Body: ${buffer.readUtf8()}")
        }

        val startTime = System.currentTimeMillis()
        val response = chain.proceed(request)
        val endTime = System.currentTimeMillis()

        // Log response
        Log.w(Constant.TAG,"\n=== 📥 API RESPONSE ===")
        Log.w(Constant.TAG,"URL: ${response.request.url}")
        Log.w(Constant.TAG,"Status: ${response.code} ${response.message}")
        Log.w(Constant.TAG,"Time: ${endTime - startTime}ms")
        Log.w(Constant.TAG,"Headers: ${response.headers}")

        val responseBody = response.peekBody(1024 * 1024)
        Log.w(Constant.TAG,"Body: ${responseBody.string()}")
        Log.w(Constant.TAG,"=== END ===\n")

        return response
    }
}