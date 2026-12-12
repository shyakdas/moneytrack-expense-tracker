// Copyright (c) 2026 shyakdas

@file:Suppress("MagicNumber")

package com.moneytrack.profile.presentation

import android.graphics.BitmapFactory
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moneytrack.R
import com.moneytrack.profile.domain.repository.ProfilePhoto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import ui.motion.HapticKind
import ui.motion.isMotionReduced
import ui.motion.tactileClickable
import ui.theme.AppTheme

/**
 * Initial-letter avatar inside a slowly turning blue-violet ring. The letter swaps with
 * a small pop whenever the name changes, so the name sheet feels live while you type.
 */
@Composable
internal fun ProfileAvatar(name: String, size: Dp = 52.dp, photo: ProfilePhoto? = null) {
    val colors = AppTheme.colors
    val photoBitmap = rememberProfilePhoto(photo)
    val spin = if (isMotionReduced()) {
        0f
    } else {
        val transition = rememberInfiniteTransition(label = "avatarRing")
        val angle by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
            label = "avatarRingAngle",
        )
        angle
    }
    val ring = Brush.sweepGradient(
        listOf(colors.primaryGradientStart, colors.primaryGradientEnd, colors.success, colors.primaryGradientStart),
    )
    Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = (size.toPx() * 0.05f).coerceAtLeast(2.dp.toPx())
            rotate(spin) {
                drawCircle(brush = ring, radius = this.size.minDimension / 2f - stroke / 2f, style = Stroke(stroke))
            }
        }
        Box(
            modifier = Modifier
                .size(size * 0.82f)
                .clip(CircleShape)
                .background(colors.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Crossfade(targetState = photoBitmap, label = "avatarPhoto") { bitmap ->
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    AvatarInitial(name = name, size = size)
                }
            }
        }
    }
}

@Composable
private fun AvatarInitial(name: String, size: Dp) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        AnimatedContent(
            targetState = name.trim().take(1).uppercase().ifEmpty { "?" },
            transitionSpec = { (scaleIn() + fadeIn()) togetherWith (scaleOut() + fadeOut()) },
            label = "avatarInitial",
        ) { initial ->
            Text(
                text = initial,
                style = AppTheme.typography.headlineMedium.copy(
                    brush = AppTheme.colors.primaryGradient,
                    fontSize = (size.value * 0.38f).sp,
                ),
            )
        }
    }
}

/** Reads the saved photo off the main thread; a new version (a fresh save) reloads it. */
@Composable
private fun rememberProfilePhoto(photo: ProfilePhoto?): ImageBitmap? {
    val bitmap by produceState<ImageBitmap?>(initialValue = null, photo?.path, photo?.version) {
        value = photo?.let {
            withContext(Dispatchers.IO) {
                runCatching { BitmapFactory.decodeFile(it.path)?.asImageBitmap() }.getOrNull()
            }
        }
    }
    return bitmap
}

/**
 * The big avatar on the profile screen. Tapping it opens the photo options; a small camera badge
 * shows that it can be changed, and a spinner shows while a new photo is being saved.
 */
@Composable
internal fun ProfilePhotoButton(
    name: String,
    photo: ProfilePhoto?,
    isSaving: Boolean,
    onClick: () -> Unit,
) {
    val actionLabel = stringResource(id = R.string.profile_photo_change)
    val stateLabel = stringResource(
        id = if (photo != null) R.string.profile_photo_state_set else R.string.profile_photo_state_empty,
    )
    // Only the round tap area is clipped, so the camera badge on the ring is never cut off.
    Box(modifier = Modifier.size(PHOTO_BUTTON_SIZE)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .tactileClickable(haptic = HapticKind.Tap, shape = CircleShape, onClick = onClick)
                .semantics(mergeDescendants = true) {
                    role = Role.Button
                    contentDescription = actionLabel
                    stateDescription = stateLabel
                },
            contentAlignment = Alignment.Center,
        ) {
            ProfileAvatar(name = name, size = PHOTO_BUTTON_SIZE, photo = photo)
            if (isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(PHOTO_BUTTON_SIZE * 0.4f),
                    color = AppTheme.colors.primary,
                    strokeWidth = 3.dp,
                )
            }
        }
        // Centred on the ring at the bottom-right (45 degrees), with a rim in the page colour so it reads as a
        // separate button sitting on top of the ring instead of being cut by it.
        Box(
            modifier = Modifier
                .offset(x = PHOTO_BADGE_OFFSET, y = PHOTO_BADGE_OFFSET)
                .size(PHOTO_BADGE_SIZE)
                .clearAndSetSemantics { }
                .tactileClickable(haptic = HapticKind.Tap, role = null, shape = CircleShape, onClick = onClick)
                .background(AppTheme.colors.background, CircleShape)
                .padding(PHOTO_BADGE_RIM)
                .background(AppTheme.colors.primary, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.PhotoCamera,
                contentDescription = null,
                tint = AppTheme.colors.onPrimary,
                modifier = Modifier.size(PHOTO_BADGE_ICON_SIZE),
            )
        }
    }
}

private val PHOTO_BUTTON_SIZE = 96.dp
private val PHOTO_BADGE_SIZE = 34.dp
private val PHOTO_BADGE_RIM = 3.dp
private val PHOTO_BADGE_ICON_SIZE = 16.dp

/** The ring's radius is the avatar's half size less half its stroke (5% of the size). cos(45°) is about 0.7071. */
private val PHOTO_BADGE_OFFSET =
    PHOTO_BUTTON_SIZE / 2 + (PHOTO_BUTTON_SIZE / 2 - PHOTO_BUTTON_SIZE * 0.025f) * 0.7071f - PHOTO_BADGE_SIZE / 2

/** Small "Edit name" pill under the avatar. */
@Composable
internal fun ProfileEditButton(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .tactileClickable(haptic = HapticKind.Tap, shape = CircleShape, onClick = onClick)
            .background(AppTheme.colors.surface, CircleShape)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = Icons.Outlined.Edit,
            contentDescription = null,
            tint = AppTheme.colors.primary,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = stringResource(id = R.string.profile_edit_content_desc),
            style = AppTheme.typography.labelLarge,
            color = AppTheme.colors.primary,
        )
    }
}
