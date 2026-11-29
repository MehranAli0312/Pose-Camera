package com.aipose.camera.posematch.ui.screens.bottomSheet.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aipose.camera.posematch.R
import com.aipose.camera.posematch.ui.theme.PoseGlowIndigo
import com.aipose.camera.posematch.ui.theme.PosePremiumSheet

private val BadgeSize = 40.dp
private val BadgeBorderWidth = 3.dp
private val BadgeIconSize = 20.dp

@Composable
internal fun OfflineBadge(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(BadgeSize)
            .background(PoseGlowIndigo, CircleShape)
            .border(BadgeBorderWidth, PosePremiumSheet, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_wifi_off),
            contentDescription = stringResource(R.string.no_internet_badge_cd),
            tint = Color.White,
            modifier = Modifier.size(BadgeIconSize),
        )
    }
}
