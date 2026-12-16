// Copyright (c) 2026 shyakdas

// The framework ExifInterface reads streams from API 24, the app's minimum, so no extra library is needed.
@file:SuppressLint("ExifInterface")

package com.moneytrack.profile.data.local

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.core.graphics.scale
import androidx.core.net.toUri
import com.moneytrack.crash.FirebaseCrashReporter
import com.moneytrack.profile.domain.repository.ProfilePhoto
import com.moneytrack.profile.domain.repository.ProfilePhotoRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

/**
 * Keeps the profile photo as one small square JPEG in the app's private files. Pictures are scaled down while
 * they are read, turned the right way up from their camera orientation, and cropped to the middle square.
 */
@Singleton
class ProfilePhotoStore @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : ProfilePhotoRepository {

    private val photoFile: File get() = File(File(context.filesDir, PHOTO_DIRECTORY), PHOTO_FILE_NAME)
    private val photo = MutableStateFlow(currentPhoto())

    override fun observePhoto(): Flow<ProfilePhoto?> = photo.asStateFlow()

    override suspend fun savePhoto(sourceUri: String): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val uri = sourceUri.toUri()
            val square = decodeSquare(uri)
            val directory = photoFile.parentFile?.apply { mkdirs() } ?: error("No photo folder")
            val temporary = File(directory, TEMPORARY_FILE_NAME)
            temporary.outputStream().use { stream -> square.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, stream) }
            square.recycle()
            if (!temporary.renameTo(photoFile)) {
                temporary.copyTo(photoFile, overwrite = true)
                temporary.delete()
            }
            photo.value = currentPhoto()
        }.onFailure { FirebaseCrashReporter.recordNonFatal(it, where = "profile_photo_save") }.isSuccess
    }

    override suspend fun removePhoto() {
        withContext(Dispatchers.IO) {
            photoFile.parentFile?.deleteRecursively()
            photo.value = null
        }
    }

    private fun currentPhoto(): ProfilePhoto? =
        photoFile.takeIf(File::exists)?.let { file ->
            ProfilePhoto(path = file.absolutePath, version = file.lastModified())
        }

    private fun decodeSquare(uri: Uri): Bitmap {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { stream -> BitmapFactory.decodeStream(stream, null, bounds) }
        require(bounds.outWidth > 0 && bounds.outHeight > 0) { "Not a picture" }
        val options = BitmapFactory.Options().apply {
            inSampleSize = sampleSizeFor(minOf(bounds.outWidth, bounds.outHeight))
        }
        val decoded = resolver.openInputStream(uri)?.use { stream -> BitmapFactory.decodeStream(stream, null, options) }
            ?: error("Picture could not be read")
        val upright = rotateUpright(decoded, orientationOf(uri))
        val side = minOf(upright.width, upright.height)
        val cropped = Bitmap.createBitmap(upright, (upright.width - side) / 2, (upright.height - side) / 2, side, side)
        val target = minOf(side, PHOTO_SIZE_PX)
        return if (side > target) cropped.scale(target, target) else cropped
    }

    private fun sampleSizeFor(shortSide: Int): Int {
        var sample = 1
        while (shortSide / (sample * 2) >= PHOTO_SIZE_PX) sample *= 2
        return sample
    }

    private fun orientationOf(uri: Uri): Int =
        runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                ExifInterface(stream).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
            }
        }.getOrNull() ?: ExifInterface.ORIENTATION_NORMAL

    private fun rotateUpright(bitmap: Bitmap, orientation: Int): Bitmap {
        val degrees = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> QUARTER_TURN
            ExifInterface.ORIENTATION_ROTATE_180 -> HALF_TURN
            ExifInterface.ORIENTATION_ROTATE_270 -> THREE_QUARTER_TURN
            else -> return bitmap
        }
        val matrix = Matrix().apply { postRotate(degrees) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    private companion object {
        const val PHOTO_DIRECTORY = "profile"
        const val PHOTO_FILE_NAME = "photo.jpg"
        const val TEMPORARY_FILE_NAME = "photo.tmp"
        const val PHOTO_SIZE_PX = 512
        const val JPEG_QUALITY = 90
        const val QUARTER_TURN = 90f
        const val HALF_TURN = 180f
        const val THREE_QUARTER_TURN = 270f
    }
}
