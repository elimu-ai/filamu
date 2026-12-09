package ai.elimu.filamu.util

import ai.elimu.filamu.BuildConfig
import android.content.ContentUris
import android.content.Context
import androidx.annotation.WorkerThread
import androidx.core.net.toUri
import timber.log.Timber
import java.io.ByteArrayOutputStream
import java.io.IOException

/**
 * Reads the bytes of an image file from the elimu.ai Content Provider's `ImageProvider`.
 *
 * See https://github.com/elimu-ai/content-provider
 */
@WorkerThread
suspend fun Context.readImageBytes(fileId: Long): ByteArray? {
    val uri = ("content://" + BuildConfig.CONTENT_PROVIDER_APPLICATION_ID
            + ".provider.image_provider/images/").toUri()

    val imageUri = ContentUris.withAppendedId(uri, fileId)

    try {
        contentResolver.openInputStream(imageUri).use { inputStream ->
            ByteArrayOutputStream().use { byteBuffer ->
                if (inputStream == null) return null
                val buffer = ByteArray(1024)
                var bytesRead: Int
                while ((inputStream.read(buffer).also { bytesRead = it }) != -1) {
                    byteBuffer.write(buffer, 0, bytesRead)
                }
                return byteBuffer.toByteArray()
            }
        }
    } catch (e: IOException) {
        e.printStackTrace()
        Timber.tag("readImageBytes").e("exception: %s", e.message)
        return null
    }
}
