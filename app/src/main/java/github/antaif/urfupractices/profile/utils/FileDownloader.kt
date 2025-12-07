package github.antaif.urfupractices.profile.utils

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Environment
import android.util.Log
import android.widget.Toast
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

object FileDownloader {
    private const val TAG = "FileDownloader"

    suspend fun downloadAndOpenFile(context: Context, url: String) {
        withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "Start download: $url")
                val fileName = url.substringAfterLast("/").takeIf { it.isNotEmpty() && it.contains(".") }
                    ?: "resume_${System.currentTimeMillis()}.pdf"
                val downloadsDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                    ?: context.filesDir
                val file = File(downloadsDir, fileName)

                if (file.exists()) {
                    file.delete()
                }

                val connection = URL(url).openConnection() as HttpURLConnection
                connection.connectTimeout = 15_000
                connection.readTimeout = 15_000
                connection.requestMethod = "GET"
                connection.connect()
                val responseCode = connection.responseCode
                if (responseCode !in 200..299) {
                    throw Exception("HTTP error code: $responseCode")
                }

                connection.inputStream.use { input ->
                    FileOutputStream(file).use { output ->
                        input.copyTo(output)
                    }
                }
                connection.disconnect()

                Log.d(TAG, "File saved to ${file.absolutePath}")

                withContext(Dispatchers.Main) {
                    try {
                        openFile(context, file)
                    } catch (e: Exception) {
                        Log.e(TAG, "Error opening file", e)
                        Toast.makeText(context, "Не удалось открыть файл: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error downloading file", e)
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Ошибка загрузки: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun openFile(context: Context, file: File) {
        val authority = "${context.packageName}.fileprovider"
        val uri = FileProvider.getUriForFile(context, authority, file)

        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, getMimeType(file.name))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        try {
            context.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Log.e(TAG, "No activity found to open file", e)
            throw e
        }
    }

    private fun getMimeType(fileName: String): String {
        return when (fileName.substringAfterLast(".").lowercase()) {
            "pdf" -> "application/pdf"
            "doc" -> "application/msword"
            "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            "ppt", "pptx" -> "application/vnd.ms-powerpoint"
            "xls", "xlsx" -> "application/vnd.ms-excel"
            "jpg", "jpeg", "png" -> "image/*"
            else -> "*/*"
        }
    }
}
