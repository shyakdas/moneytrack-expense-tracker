// Copyright (c) 2026 shyakdas

package com.moneytrack.common.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import com.moneytrack.R

/**
 * The launcher icon drawn from its two vector layers, so it can be shown inside the app
 * (adaptive-icon XML itself cannot be loaded as a painter).
 */
@Composable
fun AppIconMark(size: Dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * ICON_CORNER_FRACTION)),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_launcher_background),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        // Adaptive foregrounds are 108dp with a 72dp visible area, so scale up by 1.5.
        Image(
            painter = painterResource(id = R.drawable.ic_launcher_foreground),
            contentDescription = null,
            modifier = Modifier.requiredSize(size * FOREGROUND_SCALE),
        )
    }
}

private const val ICON_CORNER_FRACTION = 0.28f
private const val FOREGROUND_SCALE = 1.5f
