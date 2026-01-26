package co.id.rezha.professional.utils

//import com.google.firebase.crashlytics.FirebaseCrashlytics
//import io.sentry.Sentry

object CrashlyticsHelper {
//    val crashlytics = FirebaseCrashlytics.getInstance()

    fun recordException(t: Throwable) {
//        crashlytics.recordException(t)
//        Sentry.captureException(t)
    }

    fun setUserId(identifier: String) {
//        crashlytics.setUserId(identifier)
    }
}