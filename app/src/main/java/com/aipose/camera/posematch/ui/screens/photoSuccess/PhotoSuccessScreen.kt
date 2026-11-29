package com.aipose.camera.posematch.ui.screens.photoSuccess

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import com.aipose.camera.posematch.ui.common.safeBottomSystemBarsPadding
import com.aipose.camera.posematch.ui.common.safeTopSystemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.aipose.camera.posematch.R
import com.aipose.camera.posematch.ads.SuccessScreenBottom
import com.aipose.camera.posematch.ads.rememberInnerInterstitial
import com.aipose.camera.posematch.ui.common.PoseScreenBackground
import com.aipose.camera.posematch.ui.common.adaptiveWidth
import com.aipose.camera.posematch.ui.common.shareImageFile
import com.aipose.camera.posematch.ui.common.RateUsPrompt
import com.aipose.camera.posematch.ui.graph.NavRoute
import com.aipose.camera.posematch.ui.firebaseRemote.PremiumCloseButtonPosition
import com.aipose.camera.posematch.ui.graph.acceptNavigationClick
import com.aipose.camera.posematch.ui.graph.navigateAboveHome
import com.aipose.camera.posematch.ui.screens.pro.components.ProTopBar
import com.aipose.camera.posematch.ui.screens.photoSuccess.components.PhotoSuccessActions
import com.aipose.camera.posematch.ui.screens.photoSuccess.components.PhotoSuccessHeader
import com.aipose.camera.posematch.ui.screens.photoSuccess.components.PhotoSuccessShot
import com.aipose.camera.posematch.ui.screens.photoSuccess.models.PhotoSuccessUiState
import com.aipose.camera.posematch.ui.vm.PhotoSuccessViewModel
import com.example.ads.AdPlacement
import com.example.ads.compose.AdsSlot
import org.koin.androidx.compose.koinViewModel

@Composable
fun PhotoSuccessScreen(
    navController: NavHostController,
    captureId: Long,
    viewModel: PhotoSuccessViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val shareChooserTitle = stringResource(R.string.share_frame)
    val innerInterstitial = rememberInnerInterstitial()

    fun leaveTo(route: String) {
        if (navController.acceptNavigationClick()) {
            innerInterstitial.showThen { navController.navigateAboveHome(route) }
        }
    }

    LaunchedEffect(captureId) { viewModel.onCaptureRequested(captureId) }

    val content = uiState as? PhotoSuccessUiState.Content

    PoseScreenBackground() {
        if (content == null) return@PoseScreenBackground
        val capture = content.capture
        val place = capture.location.name ?: stringResource(R.string.unknown_location)
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .safeTopSystemBarsPadding()
                .safeBottomSystemBarsPadding(),
        ) {
            ProTopBar(
                closeSecondsRemaining = 0,
                closePosition = PremiumCloseButtonPosition.Right,
                onClose = { leaveTo(NavRoute.HomeScreenRoute.route) },
                modifier = Modifier.adaptiveWidth(),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .adaptiveWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                PhotoSuccessHeader(placeLabel = stringResource(R.string.saved_place_now, place))
                PhotoSuccessShot(
                    imagePath = capture.imagePath,
                    matchScore = capture.matchScore.takeIf { capture.poseId != null && it > 0 },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp, vertical = 20.dp),
                )
                PhotoSuccessActions(
                    onShare = {
                        viewModel.onShared()
                        context.shareImageFile(capture.imagePath, shareChooserTitle)
                    },
                    onViewCollections = { leaveTo(NavRoute.CollectionsScreenRoute.route) },
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
            AdsSlot(placement = AdPlacement.SuccessScreenBottom)
        }
        RateUsPrompt(savedShotCount = content.savedShotCount)
    }
}
