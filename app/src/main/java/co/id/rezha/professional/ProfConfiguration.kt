package co.id.rezha.professional

import android.content.Context
import android.os.Build
import co.id.rezha.professional.helpers.Constant
import co.id.rezha.professional.helpers.LogHelper
import co.id.rezha.professional.helpers.SharedPreferencesHelper
import co.id.rezha.professional.utils.HttpHeader
import com.google.gson.FieldNamingPolicy
import com.google.gson.GsonBuilder
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.TimeZone
import java.util.concurrent.TimeUnit
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLSession

class ProfConfiguration {
    companion object{
        fun getRetrofit(context: Context, header: HttpHeader, timeOut: Long = 20): Retrofit {
            var client: OkHttpClient? = null

            try {
                val httpClient = OkHttpClient.Builder()
                httpClient.hostnameVerifier(object : HostnameVerifier {
                    override fun verify(hostname: String?, session: SSLSession?): Boolean {
                        return true
                    }
                })

                httpClient.addInterceptor {
                    val preferencesHelper = SharedPreferencesHelper(context)

                    val original = it.request()

                    val request = original.newBuilder()
                        .header("Authorization", header.token)
                        .header("FCM-Token", "preferencesHelper.fcmToken")
                        .method(original.method, original.body)
                        .build()

                    it.proceed(request)
                }

                httpClient.connectTimeout(timeOut, TimeUnit.SECONDS)
                httpClient.writeTimeout(timeOut, TimeUnit.SECONDS)
                httpClient.readTimeout(timeOut, TimeUnit.SECONDS)

                httpClient.retryOnConnectionFailure(true)

                client = httpClient.build()
            } catch (e: Exception) {
                LogHelper.addLog(context, e)
            }

            val gson = GsonBuilder()
                .serializeNulls()
                .enableComplexMapKeySerialization()
                .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
                .create()

            return client?.let {
                Retrofit.Builder()
                    .baseUrl(Constant.BASE_URL_DEV)
                    .addConverterFactory(GsonConverterFactory.create(gson))
                    .client(it)
                    .build()
            } ?: Retrofit.Builder()
                .baseUrl(Constant.BASE_URL_DEV)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build()
        }
    }
}