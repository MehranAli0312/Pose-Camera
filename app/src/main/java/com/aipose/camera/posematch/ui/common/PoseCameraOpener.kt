package com.aipose.camera.posematch.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavController
import com.aipose.camera.posematch.ads.rememberInnerInterstitial
import com.aipose.camera.posematch.ui.graph.NavRoute
import com.aipose.camera.posematch.ui.graph.acceptNavigationClick

@Composable
fun rememberPoseCameraOpener(navController: NavController): (poseId: Int) -> Unit {
    val innerInterstitial = rememberInnerInterstitial()
    return remember(navController, innerInterstitial) {
        { poseId ->
            if (navController.acceptNavigationClick()) {
                innerInterstitial.showThen {
                    navController.navigate(NavRoute.CameraScreenRoute.routeFor(poseId)) {
                        launchSingleTop = true
                    }
                }
            }
        }
    }
}
