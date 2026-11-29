package com.aipose.camera.posematch.ui.screens.onboard

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.aipose.camera.posematch.ads.LaunchFlowAds
import com.aipose.camera.posematch.ads.AdSlotReleaseEffect
import com.aipose.camera.posematch.ads.OnboardScreenBottom
import com.aipose.camera.posematch.ads.rememberMissedSplashAd
import com.aipose.camera.posematch.ads.rememberOnboardingNativeAd
import com.aipose.camera.posematch.domain.models.AnalyticsEvent
import com.aipose.camera.posematch.ui.screens.onboard.components.OnboardBackdrop
import com.aipose.camera.posematch.ui.screens.onboard.components.OnboardBottomAd
import com.aipose.camera.posematch.ui.screens.onboard.components.OnboardChrome
import com.aipose.camera.posematch.ui.screens.onboard.components.OnboardNativeAdPage
import com.aipose.camera.posematch.ui.screens.onboard.components.OnboardStepPage
import com.aipose.camera.posematch.ui.screens.onboard.data.onboardSteps
import com.aipose.camera.posematch.ui.screens.onboard.models.OnboardPage
import com.aipose.camera.posematch.ui.screens.onboard.models.onboardPages
import com.aipose.camera.posematch.ui.screens.onboard.models.stepIndexAt
import com.aipose.camera.posematch.ui.screens.launch.navigateLaunchFlow
import com.aipose.camera.posematch.ui.screens.launch.models.LaunchFlow
import com.aipose.camera.posematch.ui.screens.launch.models.LaunchStep
import com.aipose.camera.posematch.ui.vm.SplashViewModel
import com.example.ads.AdPlacement
import kotlin.math.abs
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

@Composable
fun OnboardScreen(
    navController: NavHostController,
    launchFlow: LaunchFlow,
    splashViewModel: SplashViewModel = koinViewModel(),
) {
    AdSlotReleaseEffect(AdPlacement.OnboardScreenBottom)
    val steps = remember { onboardSteps }
    val nativeAd = rememberOnboardingNativeAd()
    val adPageIndex = nativeAd.pageIndex
    val pages = remember(steps, adPageIndex) { onboardPages(steps, adPageIndex) }
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    val missedSplashAd = rememberMissedSplashAd()
    val launchFlowAds: LaunchFlowAds = koinInject()
    val currentPage = pagerState.currentPage
    val currentStepIndex = pages.stepIndexAt(currentPage)
    val currentStep = steps[currentStepIndex]
    val isLastPage = currentPage == pages.lastIndex
    val isChromeVisible by remember(pagerState, adPageIndex) {
        derivedStateOf { pagerState.chromeAlpha(adPageIndex) > 0f }
    }
    val isBottomAdVisible by remember(pagerState, adPageIndex) {
        derivedStateOf { pagerState.settledPage != adPageIndex }
    }
    var bottomAdHeight by remember { mutableStateOf(0.dp) }
    val adPageBottomReserved by animateDpAsState(
        targetValue = if (isBottomAdVisible) bottomAdHeight else 0.dp,
        label = AD_PAGE_BOTTOM_LABEL,
    )

    LaunchedEffect(nativeAd, pagerState) {
        nativeAd.insertWhenReady(lastStepIndex = steps.lastIndex) {
            pagerState.currentPage.takeUnless { pagerState.isScrollInProgress }
        }
    }

    LaunchedEffect(isLastPage, missedSplashAd, launchFlow) {
        if (isLastPage) {
            missedSplashAd.prepareOnboardEndInterstitial()
        }
    }

    fun finishOnboarding() {
        missedSplashAd.showAtOnboardEndThen(
            showPremiumAfterOnboarding = launchFlow.steps.firstOrNull() == LaunchStep.Premium,
        ) {
            scope.launch {
                splashViewModel.trackScreen(AnalyticsEvent.OnboardComplete)
                splashViewModel.writeSplashStatus()
                navController.navigateLaunchFlow(launchFlow, launchFlowAds)
            }
        }
    }

    fun goToPage(page: Int) {
        scope.launch { pagerState.animateScrollToPage(page) }
    }

    fun goToNextPage() {
        goToPage(currentPage + 1)
    }

    LaunchedEffect(Unit) {
        splashViewModel.trackScreen(AnalyticsEvent.Onboard)
    }

    BackHandler(enabled = true) {}

    OnboardBackdrop {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            key = { page -> pages[page].key },
        ) { page ->
            when (val onboardPage = pages[page]) {
                is OnboardPage.Step -> OnboardStepPage(
                    step = onboardPage.step,
                    bottomReserved = bottomAdHeight,
                )
                OnboardPage.NativeAd -> OnboardNativeAdPage(
                    isSettled = pagerState.settledPage == page,
                    closeDelaySeconds = nativeAd.closeDelaySeconds,
                    onClose = { goToPage(page + 1) },
                    onPrevious = { goToPage(page - 1) },
                    bottomReserved = adPageBottomReserved,
                )
            }
        }
        if (isChromeVisible) {
            OnboardChrome(
                totalSteps = steps.size,
                currentStep = currentStepIndex,
                ctaText = stringResource(currentStep.ctaRes),
                onCta = { if (isLastPage) finishOnboarding() else goToNextPage() },
                modifier = Modifier.graphicsLayer { alpha = pagerState.chromeAlpha(adPageIndex) },
                bottomReserved = bottomAdHeight,
            )
        }
        if (isBottomAdVisible) {
            OnboardBottomAd(
                onHeightChanged = { height -> bottomAdHeight = height },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}

private const val AD_PAGE_BOTTOM_LABEL = "onboardAdPageBottom"

private fun PagerState.chromeAlpha(adPageIndex: Int?): Float {
    if (adPageIndex == null) return 1f
    val position = currentPage + currentPageOffsetFraction
    return abs(position - adPageIndex).coerceIn(0f, 1f)
}
