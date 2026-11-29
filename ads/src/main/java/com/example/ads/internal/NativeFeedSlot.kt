package com.example.ads.internal

import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAd

internal sealed interface NativeFeedSlot {

    data object Loading : NativeFeedSlot

    data class Loaded(val ad: NativeAd, val shownSince: Long) : NativeFeedSlot {
        fun isStale(now: Long): Boolean = now - shownSince >= REFRESH_AFTER_MS
    }

    data class Failed(val failedAt: Long, val attempts: Int) : NativeFeedSlot {
        fun canRetry(now: Long, ignoreRetryGap: Boolean): Boolean =
            attempts < MAX_ATTEMPTS && (ignoreRetryGap || now - failedAt >= RETRY_GAP_MS)
    }

    private companion object {
        const val REFRESH_AFTER_MS = 60_000L
        const val RETRY_GAP_MS = 30_000L
        const val MAX_ATTEMPTS = 3
    }
}
