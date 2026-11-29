package com.aipose.camera.posematch.ui.screens.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aipose.camera.posematch.ui.screens.bottomSheet.NoInternetBottomSheet
import com.aipose.camera.posematch.ui.vm.ConnectivityViewModel
import com.aipose.camera.posematch.util.openWifiSettings
import org.koin.androidx.compose.koinViewModel

@Composable
fun NoInternetHost(viewModel: ConnectivityViewModel = koinViewModel()) {
    val context = LocalContext.current
    val showOfflineDialog by viewModel.showOfflineDialog.collectAsStateWithLifecycle()
    val openWifiSettings by viewModel.openWifiSettings.collectAsStateWithLifecycle()

    LaunchedEffect(openWifiSettings) {
        if (!openWifiSettings) return@LaunchedEffect
        viewModel.onWifiSettingsOpened()
        context.openWifiSettings()
    }

    if (showOfflineDialog) {
        NoInternetBottomSheet(onRetryClick = viewModel::retry)
    }
}
