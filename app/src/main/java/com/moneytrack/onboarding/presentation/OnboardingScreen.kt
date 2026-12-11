// Copyright (c) 2026 shyakdas

@file:Suppress("MagicNumber", "LongMethod")

package com.moneytrack.onboarding.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.moneytrack.R
import com.moneytrack.common.ui.LottieAnimationView
import com.moneytrack.onboarding.domain.model.OnboardingPage
import kotlin.math.absoluteValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import ui.components.navigation.button.LargeButton
import ui.motion.HapticKind
import ui.motion.tactileClickable
import ui.theme.AppTheme
import ui.theme.Dimens
import ui.theme.MoneyTrackTheme

private const val PAGER_ANIMATION_DURATION_MS = 320
private const val DOT_SIZE_DP = 8
private const val DOT_ACTIVE_WIDTH_DP = 24

@Composable
fun OnboardingScreen(
    pages: List<OnboardingPage>,
    onFinished: () -> Unit,
    initialPage: Int = 0,
) {
    val pagerState = rememberPagerState(
        initialPage = initialPage,
        pageCount = { pages.size },
    )
    val coroutineScope = rememberCoroutineScope()
    val currentPage = pagerState.currentPage
    val isFirstPage = currentPage == 0
    val isLastPage = currentPage == pages.lastIndex

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppTheme.colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(48.dp))

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) { pageIndex ->
            OnboardingPageItem(
                page = pages[pageIndex],
                pageIndex = pageIndex,
                modifier = Modifier.graphicsLayer {
                    val offset = pagerState.currentPage - pageIndex + pagerState.currentPageOffsetFraction
                    val fraction = offset.absoluteValue.coerceIn(0f, 1f)
                    alpha = 1f - fraction * 0.6f
                    translationY = fraction * 48f
                },
            )
        }

        PageIndicators(
            pagesCount = pages.size,
            currentPage = pagerState.currentPage,
        )

        Spacer(modifier = Modifier.height(24.dp))

        OnboardingNavigationRow(
            isFirstPage = isFirstPage,
            isLastPage = isLastPage,
            onPreviousClick = {
                navigateToOnboardingPage(coroutineScope, pagerState, currentPage - 1)
            },
            onNextClick = {
                if (isLastPage) {
                    onFinished()
                } else {
                    navigateToOnboardingPage(coroutineScope, pagerState, currentPage + 1)
                }
            },
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}

private fun navigateToOnboardingPage(
    coroutineScope: CoroutineScope,
    pagerState: PagerState,
    page: Int,
) {
    coroutineScope.launch {
        pagerState.animateScrollToPage(
            page = page,
            animationSpec = tween(durationMillis = PAGER_ANIMATION_DURATION_MS),
        )
    }
}

@Composable
private fun PageIndicators(
    pagesCount: Int,
    currentPage: Int,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(pagesCount) { index ->
            val isActive = currentPage == index
            val width by animateDpAsState(
                targetValue = if (isActive) DOT_ACTIVE_WIDTH_DP.dp else DOT_SIZE_DP.dp,
                animationSpec = tween(durationMillis = PAGER_ANIMATION_DURATION_MS),
                label = "dotWidth",
            )
            val color by animateColorAsState(
                targetValue = if (isActive) AppTheme.colors.primary else AppTheme.colors.outline,
                animationSpec = tween(durationMillis = PAGER_ANIMATION_DURATION_MS),
                label = "dotColor",
            )
            Box(
                modifier = Modifier
                    .height(DOT_SIZE_DP.dp)
                    .width(width)
                    .background(color = color, shape = CircleShape),
            )
        }
    }
}

@Composable
private fun OnboardingNavigationRow(
    isFirstPage: Boolean,
    isLastPage: Boolean,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
) {
    val nextDescription = if (isLastPage) {
        stringResource(R.string.onboarding_finish)
    } else {
        stringResource(R.string.onboarding_next)
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AnimatedVisibility(
            visible = !isFirstPage,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut(),
        ) {
            BackCircleButton(onClick = onPreviousClick)
        }
        AnimatedContent(
            targetState = isLastPage,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            modifier = Modifier.weight(1f),
            label = "onboardingCta",
        ) { last ->
            LargeButton(
                text = stringResource(if (last) R.string.onboarding_cta_start else R.string.onboarding_cta_next),
                onClick = onNextClick,
                modifier = Modifier.semantics { contentDescription = nextDescription },
            )
        }
    }
}

@Composable
private fun BackCircleButton(onClick: () -> Unit) {
    val description = stringResource(R.string.onboarding_prev)
    Box(
        modifier = Modifier
            .size(Dimens.buttonLargeHeight)
            .border(width = 1.dp, color = AppTheme.colors.outline, shape = RoundedCornerShape(16.dp))
            .tactileClickable(haptic = HapticKind.Tap, shape = RoundedCornerShape(16.dp), onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = null,
            tint = AppTheme.colors.onSurface,
        )
    }
}

@Composable
private fun OnboardingPageItem(
    page: OnboardingPage,
    pageIndex: Int,
    modifier: Modifier = Modifier,
) {
    val animationRes = when (pageIndex) {
        0 -> R.raw.lottie_onboarding_finance
        1 -> R.raw.lottie_onboarding_track
        else -> R.raw.lottie_budget_wallet
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimens.onboardingIllustrationHeight)
                .background(color = AppTheme.colors.primaryContainer, shape = RoundedCornerShape(28.dp)),
            contentAlignment = Alignment.Center,
        ) {
            LottieAnimationView(
                rawRes = animationRes,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = stringResource(id = page.titleRes),
            style = AppTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
            color = AppTheme.colors.onBackground,
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = stringResource(id = page.descriptionRes),
            style = AppTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = AppTheme.colors.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
fun OnboardingScreenPreview() {
    MoneyTrackTheme(darkTheme = false) {
        OnboardingScreen(
            pages = listOf(
                OnboardingPage(
                    imageRes = com.moneytrack.designsystem.R.drawable.variant_gain_total_control_of_your_money,
                    titleRes = R.string.onboarding_title_control,
                    descriptionRes = R.string.onboarding_desc_control,
                ),
                OnboardingPage(
                    imageRes = com.moneytrack.designsystem.R.drawable.variant_know_where_your_money_goes,
                    titleRes = R.string.onboarding_title_track,
                    descriptionRes = R.string.onboarding_desc_track,
                ),
                OnboardingPage(
                    imageRes = com.moneytrack.designsystem.R.drawable.variant_planning_ahead,
                    titleRes = R.string.onboarding_title_plan,
                    descriptionRes = R.string.onboarding_desc_plan,
                ),
            ),
            onFinished = {},
        )
    }
}
