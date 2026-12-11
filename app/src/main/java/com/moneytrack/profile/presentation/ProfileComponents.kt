// Copyright (c) 2026 shyakdas

package com.moneytrack.profile.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.moneytrack.R
import ui.motion.tactileClickable
import ui.theme.AppTheme

/** Initial-letter avatar on a soft primary circle. */
@Composable
internal fun ProfileAvatar(name: String) {
    Box(
        modifier = Modifier
            .size(52.dp)
            .background(color = AppTheme.colors.primaryContainer, shape = CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = name.trim().take(1).uppercase().ifEmpty { "?" },
            style = AppTheme.typography.titleLarge,
            color = AppTheme.colors.primary,
        )
    }
}

@Composable
internal fun ProfileEditButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .tactileClickable(shape = CircleShape, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Outlined.Edit,
            contentDescription = stringResource(id = R.string.profile_edit_content_desc),
            tint = AppTheme.colors.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
    }
}
