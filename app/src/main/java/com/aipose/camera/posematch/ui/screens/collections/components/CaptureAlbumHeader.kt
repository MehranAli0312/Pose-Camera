package com.aipose.camera.posematch.ui.screens.collections.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aipose.camera.posematch.R
import com.aipose.camera.posematch.ui.common.click
import com.aipose.camera.posematch.ui.theme.LocalAppPalette
import com.aipose.camera.posematch.ui.theme.PoseVioletLight
import com.aipose.camera.posematch.ui.theme.poseTextStyle

private val PinGlyphSize = 14.dp

@Composable
internal fun CaptureAlbumHeader(
    locationLabel: String,
    count: Int,
    onSeeAll: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val mutedColor = LocalAppPalette.current.textMuted
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(R.drawable.ic_saved_pin),
                contentDescription = null,
                colorFilter = ColorFilter.tint(mutedColor),
                modifier = Modifier.size(PinGlyphSize),
            )
            Text(
                text = locationLabel,
                style = poseTextStyle(15.sp, FontWeight.Bold, Color.White),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f, fill = false)
                    .padding(horizontal = 6.dp),
            )
            Text(
                text = count.toString(),
                style = poseTextStyle(13.sp, FontWeight.Medium, mutedColor),
                maxLines = 1,
            )
        }
        if (onSeeAll != null) {
            Text(
                text = stringResource(R.string.see_all),
                style = poseTextStyle(13.sp, FontWeight.SemiBold, PoseVioletLight),
                maxLines = 1,
                modifier = Modifier
                    .padding(start = 12.dp)
                    .click(onClick = onSeeAll)
                    .padding(vertical = 4.dp),
            )
        }
    }
}
