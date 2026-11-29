package com.aipose.camera.posematch.ui.screens.captureAlbum

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.aipose.camera.posematch.ads.CaptureAlbumScreenBottom
import com.aipose.camera.posematch.ads.rememberInnerInterstitial
import com.aipose.camera.posematch.ui.common.PoseScreenBackground
import com.aipose.camera.posematch.ui.common.PoseTopBar
import com.aipose.camera.posematch.ui.common.adaptiveWidth
import com.aipose.camera.posematch.ui.common.poseScreenPadding
import com.aipose.camera.posematch.ui.common.safeBottomSystemBarsPadding
import com.aipose.camera.posematch.ui.graph.popBackStackOnClick
import com.aipose.camera.posematch.ui.graph.NavRoute
import com.aipose.camera.posematch.ui.graph.acceptNavigationClick
import com.aipose.camera.posematch.ui.screens.captureAlbum.models.CaptureAlbumUiState
import com.aipose.camera.posematch.ui.screens.collections.components.CaptureShotCard
import com.aipose.camera.posematch.ui.screens.collections.components.CaptureShotGap
import com.aipose.camera.posematch.ui.screens.collections.components.CaptureShotSidePadding
import com.aipose.camera.posematch.ui.vm.CaptureAlbumViewModel
import com.example.ads.AdPlacement
import com.example.ads.compose.AdsSlot
import org.koin.androidx.compose.koinViewModel

private const val ALBUM_COLUMNS = 3

@Composable
fun CaptureAlbumScreen(
    navController: NavHostController,
    locationLabel: String,
    viewModel: CaptureAlbumViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val innerInterstitial = rememberInnerInterstitial()

    LaunchedEffect(locationLabel) { viewModel.onAlbumRequested(locationLabel) }

    LaunchedEffect(uiState) {
        if (uiState is CaptureAlbumUiState.Removed) navController.popBackStack()
    }

    val content = uiState as? CaptureAlbumUiState.Content

    PoseScreenBackground {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .adaptiveWidth()
                .safeBottomSystemBarsPadding(),
        ) {
            PoseTopBar(
                title = content?.locationLabel ?: locationLabel,
                onBack = navController::popBackStackOnClick,
                modifier = Modifier.poseScreenPadding(),
            )
            if (content != null) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(ALBUM_COLUMNS),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(
                        start = CaptureShotSidePadding,
                        end = CaptureShotSidePadding,
                        top = 16.dp,
                        bottom = 16.dp,
                    ),
                    horizontalArrangement = Arrangement.spacedBy(CaptureShotGap),
                    verticalArrangement = Arrangement.spacedBy(CaptureShotGap),
                ) {
                    items(content.shots, key = { shot -> shot.id }) { shot ->
                        CaptureShotCard(
                            capture = shot,
                            contentDescription = shot.title,
                            onClick = {
                                if (navController.acceptNavigationClick()) {
                                    innerInterstitial.showThen {
                                        navController.navigate(
                                            NavRoute.CaptureDetailScreenRoute.routeFor(shot.id),
                                        )
                                    }
                                }
                            },
                        )
                    }
                }
            }
            AdsSlot(placement = AdPlacement.CaptureAlbumScreenBottom)
        }
    }
}
