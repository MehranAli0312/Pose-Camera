package com.aipose.camera.posematch.ui.common

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aipose.camera.posematch.R
import com.aipose.camera.posematch.ui.theme.AppTheme
import com.aipose.camera.posematch.ui.theme.White

val PremiumRateUsCorner = 32.dp
val PremiumRateUsMaxWidth = 340.dp
private val PremiumRateUsBottomPadding = 20.dp

private val BadgeOverhang = 52.dp
private val BadgeSize = 104.dp
private val BadgeStarSize = 50.dp
private val CardSidePadding = 18.dp
private val TitleTopPadding = 70.dp
private val StarSize = 24.dp
private val StarSpacing = 13.dp
private val ButtonHeight = 45.dp
private val CloseSize = 30.dp

private val CardEdgeGold = Color(0xFFD6B05C)
private val StarMid = Color(0xFFF2B437)
private val ButtonMid = Color(0xFFF7C245)
private val ButtonLabelColor = Color(0xFF271600)
private val BadgeMid = Color(0xFFF7C241)
private val BadgeStarColor = Color(0xFFFFFDF3)

@Immutable
private data class PremiumRateUsPalette(
    val cardMid: Color,
    val cardEdge: Color,
    val title: Color,
    val subtitle: Color,
    val starEmpty: Color,
    val closeBackground: Color,
    val closeIcon: Color,
)

@Composable
private fun rememberPremiumRateUsPalette(): PremiumRateUsPalette {
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = AppTheme.extendedColors
    val isDark = colorScheme.background.luminance() < 0.5f

    return remember(colorScheme, extendedColors, isDark) {
        val surface = colorScheme.secondaryContainer
        PremiumRateUsPalette(
            cardMid = surface,
            cardEdge = CardEdgeGold.copy(alpha = if (isDark) 0.28f else 0.45f),
            title = colorScheme.onBackground,
            subtitle = colorScheme.onSurfaceVariant,
            starEmpty = extendedColors.mediaPlaceholder,
            closeBackground = if (isDark) {
                White.copy(alpha = 0.07f)
            } else {
                extendedColors.mutedBackground
            },
            closeIcon = colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun PremiumRateUsContent(
    rating: Float,
    onRatingChanged: (Float) -> Unit,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    maxStars: Int = 5,
    cardShape: Shape = RoundedCornerShape(PremiumRateUsCorner),
    cardBottomPadding: Dp = PremiumRateUsBottomPadding,
) {
    val palette = rememberPremiumRateUsPalette()

    Box(
        modifier = modifier,
        contentAlignment = Alignment.TopCenter,
    ) {
        PremiumRateUsCard(
            rating = rating,
            maxStars = maxStars,
            palette = palette,
            cardShape = cardShape,
            cardBottomPadding = cardBottomPadding,
            onRatingChanged = onRatingChanged,
            onSubmit = onSubmit,
            onDismiss = onDismiss,
        )

        PremiumRateUsBadge()
    }
}

@Composable
private fun PremiumRateUsCard(
    rating: Float,
    maxStars: Int,
    palette: PremiumRateUsPalette,
    cardShape: Shape,
    cardBottomPadding: Dp,
    onRatingChanged: (Float) -> Unit,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = BadgeOverhang)
            .clip(cardShape)
            .background(palette.cardMid)
            .border(1.dp, palette.cardEdge, cardShape),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = CardSidePadding)
                .padding(top = TitleTopPadding, bottom = cardBottomPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.rate_us_premium_title),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.title,
                ),
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stringResource(R.string.rate_us_premium_subtitle),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    color = palette.subtitle,
                ),
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(20.dp))

            PremiumRateUsStars(
                rating = rating,
                maxStars = maxStars,
                emptyStarColor = palette.starEmpty,
                onRatingChanged = onRatingChanged,
            )

            Spacer(modifier = Modifier.height(20.dp))

            PremiumRateUsButton(onClick = onSubmit)
        }

        PremiumRateUsClose(
            palette = palette,
            onClick = onDismiss,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 22.dp, end = 22.dp),
        )
    }
}

@Composable
private fun PremiumRateUsBadge() {
    Box(
        modifier = Modifier
            .size(BadgeSize)
            .clip(CircleShape)
            .background(BadgeMid),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_rate_star),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            colorFilter = ColorFilter.tint(BadgeStarColor),
            modifier = Modifier.size(BadgeStarSize),
        )
    }
}

@Composable
private fun PremiumRateUsStars(
    rating: Float,
    maxStars: Int,
    emptyStarColor: Color,
    onRatingChanged: (Float) -> Unit,
) {
    Row(
        modifier = Modifier.selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(StarSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (star in 1..maxStars) {
            val isSelected = star <= rating
            Image(
                painter = painterResource(R.drawable.ic_rate_star),
                contentDescription = pluralStringResource(
                    R.plurals.rate_us_premium_star,
                    star,
                    star,
                ),
                contentScale = ContentScale.Fit,
                colorFilter = ColorFilter.tint(if (isSelected) StarMid else emptyStarColor),
                modifier = Modifier
                    .size(StarSize)
                    .selectable(
                        selected = isSelected,
                        onClick = { onRatingChanged(star.toFloat()) },
                    )
            )
        }
    }
}

@Composable
private fun PremiumRateUsButton(onClick: () -> Unit) {
    val shape = RoundedCornerShape(ButtonHeight / 2)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(ButtonHeight)
            .clip(shape)
            .background(ButtonMid)
            .bounceClick(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.rate_us_premium_action),
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = ButtonLabelColor,
            ),
        )
    }
}

@Composable
private fun PremiumRateUsClose(
    palette: PremiumRateUsPalette,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(CloseSize)
            .clip(CircleShape)
            .background(palette.closeBackground)
            .click(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_close),
            contentDescription = stringResource(R.string.close),
            contentScale = ContentScale.Fit,
            colorFilter = ColorFilter.tint(palette.closeIcon),
            modifier = Modifier.size(13.dp),
        )
    }
}
