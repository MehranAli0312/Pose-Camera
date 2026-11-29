package com.aipose.camera.posematch.ads

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import org.koin.compose.koinInject
import java.util.concurrent.atomic.AtomicInteger

class PaywallVisibility {

    private val visibleCount = AtomicInteger(0)

    val isVisible: Boolean get() = visibleCount.get() > 0

    fun onShown() {
        visibleCount.incrementAndGet()
    }

    fun onHidden() {
        visibleCount.updateAndGet { (it - 1).coerceAtLeast(0) }
    }
}

@Composable
fun TrackPaywallVisibility() {
    val paywallVisibility: PaywallVisibility = koinInject()
    DisposableEffect(paywallVisibility) {
        paywallVisibility.onShown()
        onDispose { paywallVisibility.onHidden() }
    }
}
