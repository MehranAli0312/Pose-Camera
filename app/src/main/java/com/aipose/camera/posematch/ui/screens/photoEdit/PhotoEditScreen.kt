package com.aipose.camera.posematch.ui.screens.photoEdit

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.aipose.camera.posematch.ads.EditorScreenBottom
import com.aipose.camera.posematch.ads.SuccessScreenBottom
import com.aipose.camera.posematch.ads.rememberPhotoSaveInterstitial
import com.aipose.camera.posematch.ads.rememberScreenAds
import com.aipose.camera.posematch.ui.common.PoseScreenBackground
import com.aipose.camera.posematch.ui.common.adaptiveWidth
import com.aipose.camera.posematch.ui.common.safeBottomSystemBarsPadding
import com.aipose.camera.posematch.ui.common.safeTopSystemBarsPadding
import com.aipose.camera.posematch.ui.graph.NavRoute
import com.aipose.camera.posematch.ui.screens.photoEdit.components.AdjustPanel
import com.aipose.camera.posematch.ui.screens.photoEdit.components.CropPanel
import com.aipose.camera.posematch.ui.screens.photoEdit.components.FiltersPanel
import com.aipose.camera.posematch.ui.screens.photoEdit.components.PhotoEditTabRow
import com.aipose.camera.posematch.ui.screens.photoEdit.components.PhotoEditTopBar
import com.aipose.camera.posematch.ui.screens.photoEdit.components.PhotoEditWorkspace
import com.aipose.camera.posematch.ui.screens.photoEdit.models.PhotoEditTab
import com.aipose.camera.posematch.ui.vm.PhotoEditViewModel
import com.example.ads.AdPlacement
import com.example.ads.compose.AdsSlot
import org.koin.androidx.compose.koinViewModel

@Composable
fun PhotoEditScreen(
    navController: NavHostController,
    viewModel: PhotoEditViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val saveInterstitial = rememberPhotoSaveInterstitial()
    val ads = rememberScreenAds()
    val draft = uiState.draft ?: return

    LaunchedEffect(draft.poseId) { saveInterstitial.prepare(draft.poseId) }

    LaunchedEffect(Unit) { ads.preload(AdPlacement.SuccessScreenBottom) }

    LaunchedEffect(uiState.savedCaptureId) {
        val captureId = uiState.savedCaptureId ?: return@LaunchedEffect
        viewModel.onSavedCaptureHandled()
        saveInterstitial.showThen(draft.poseId) {
            navController.navigate(NavRoute.PhotoSuccessScreenRoute.routeFor(captureId)) {
                popUpTo(NavRoute.PhotoEditScreenRoute.route) { inclusive = true }
            }
        }
    }

    PoseScreenBackground() {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .adaptiveWidth()
                .safeTopSystemBarsPadding()
                .safeBottomSystemBarsPadding()
        ) {
            PhotoEditTopBar(
                isSaving = uiState.isSaving,
                canUndo = uiState.history.canUndo,
                canRedo = uiState.history.canRedo,
                onDiscard = {
                    viewModel.discard()
                    navController.popBackStack()
                },
                onUndo = viewModel::undo,
                onRedo = viewModel::redo,
                onReset = viewModel::reset,
                onSave = viewModel::save,
            )

            PhotoEditWorkspace(
                uiState = uiState,
                imagePath = draft.imagePath,
                onCompareChange = viewModel::setComparing,
                onCropRectChange = viewModel::setCropRect,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )

            Spacer(modifier = Modifier.height(12.dp))

            when (uiState.selectedTab) {
                PhotoEditTab.Filters -> FiltersPanel(
                    imagePath = draft.imagePath,
                    filterGrades = uiState.filterGrades,
                    selectedFilter = uiState.selectedFilter,
                    intensity = uiState.filterIntensity,
                    onFilterSelected = viewModel::selectFilter,
                    onIntensityChange = viewModel::setFilterIntensity,
                )

                PhotoEditTab.Adjust -> AdjustPanel(
                    activeTool = uiState.activeTool,
                    value = uiState.activeToolValue,
                    isToolTouched = uiState::isToolTouched,
                    onToolSelected = viewModel::selectTool,
                    onValueChange = viewModel::setActiveToolValue,
                    onResetTool = viewModel::resetActiveTool,
                )

                PhotoEditTab.Crop -> CropPanel(
                    selectedAspect = uiState.cropAspect,
                    straightenDegrees = uiState.geometry.straightenDegrees,
                    onAspectSelected = { aspect -> viewModel.setCropAspect(aspect.ratio) },
                    onTransform = viewModel::applyTransform,
                    onStraightenChange = viewModel::setStraighten,
                )
            }

            PhotoEditTabRow(
                selectedTab = uiState.selectedTab,
                onTabSelected = viewModel::selectTab,
                modifier = Modifier.padding(top = 4.dp),
            )

            AdsSlot(placement = AdPlacement.EditorScreenBottom)
        }
    }
}
