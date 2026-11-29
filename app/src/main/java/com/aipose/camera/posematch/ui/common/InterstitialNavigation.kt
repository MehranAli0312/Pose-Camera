package com.aipose.camera.posematch.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavController
import com.aipose.camera.posematch.ads.rememberInnerInterstitial
import com.aipose.camera.posematch.ui.graph.acceptNavigationClick

@Composable
fun rememberNavigateWithInterstitial(navController: NavController): (route: String) -> Unit {
    val innerInterstitial = rememberInnerInterstitial()
    return remember(navController, innerInterstitial) {
        { route ->
            if (navController.acceptNavigationClick()) {
                innerInterstitial.showThen { navController.navigate(route) }
            }
        }
    }
}
