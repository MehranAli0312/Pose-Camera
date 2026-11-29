package com.aipose.camera.posematch.ui.screens.collections.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aipose.camera.posematch.ui.screens.collections.models.CaptureAlbum
import com.aipose.camera.posematch.ui.screens.collections.models.CaptureUi

internal const val ALBUM_PREVIEW_SIZE = 3

@Composable
internal fun CaptureAlbumSection(
    album: CaptureAlbum,
    onCaptureClick: (CaptureUi) -> Unit,
    onSeeAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = CaptureShotSidePadding),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        CaptureAlbumHeader(
            locationLabel = album.locationLabel,
            count = album.count,
            onSeeAll = if (album.count > ALBUM_PREVIEW_SIZE) onSeeAll else null,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(CaptureShotGap),
        ) {
            val preview = album.captures.take(ALBUM_PREVIEW_SIZE)
            preview.forEach { captureUi ->
                CaptureShotCard(
                    capture = captureUi.capture,
                    contentDescription = captureUi.titleLabel,
                    onClick = { onCaptureClick(captureUi) },
                    modifier = Modifier.weight(1f),
                )
            }
            repeat(ALBUM_PREVIEW_SIZE - preview.size) { Spacer(modifier = Modifier.weight(1f)) }
        }
    }
}
