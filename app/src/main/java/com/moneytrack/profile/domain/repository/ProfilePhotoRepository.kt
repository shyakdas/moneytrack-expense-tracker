// Copyright (c) 2026 shyakdas

package com.moneytrack.profile.domain.repository

import kotlinx.coroutines.flow.Flow

/** The user's profile photo, kept inside the app so it stays after the original picture is deleted. */
interface ProfilePhotoRepository {

    /** The saved photo, or null when there is none. Emits again whenever it is replaced or removed. */
    fun observePhoto(): Flow<ProfilePhoto?>

    /**
     * Copies the picture at [sourceUri] (from the camera or the photo picker) into the app as a square photo.
     * Returns false when the picture can't be read, and keeps the old photo then.
     */
    suspend fun savePhoto(sourceUri: String): Boolean

    suspend fun removePhoto()
}

/** A saved photo. [version] changes with every save, so screens know to load the new picture. */
data class ProfilePhoto(
    val path: String,
    val version: Long,
)
