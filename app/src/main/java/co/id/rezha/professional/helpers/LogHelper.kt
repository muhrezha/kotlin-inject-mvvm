package co.id.rezha.professional.helpers

import android.content.Context
import android.util.Log
import java.io.BufferedWriter
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStreamWriter

object LogHelper {
    fun createLogFile(context: Context) {
        try {
            val storageDir = context.getExternalFilesDir(Constant.Logs.DIRECTORY)
            val file = File(storageDir, Constant.Logs.FILE_NAME)

            if (!file.exists()) {
                val out = FileOutputStream(file)
                out.flush()
                out.close()
            } else {
                return
            }
        } catch (e: Exception) {
            Log.e("createLogFile","${e.message}");
//            CrashlyticsHelper.recordException(e)
        }
    }

    fun addLog(context: Context, e: Exception) {
//        CrashlyticsHelper.recordException(e)

        val storageDir = context.getExternalFilesDir(Constant.Logs.DIRECTORY)
        val file = File(storageDir, Constant.Logs.FILE_NAME)

        try {
            val out = FileOutputStream(file, true)
            val ow = OutputStreamWriter(out)

            val writer = BufferedWriter(ow)
            writer.newLine()
            writer.write(e.message)
            writer.flush()
            out.close()
        } catch (e: Exception) {
            Log.e("createLogFile","${e.message}");
//            CrashlyticsHelper.recordException(e)
        }
    }
}