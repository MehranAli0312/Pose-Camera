package com.aipose.camera.posematch.ui.screens.photoEdit.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.aipose.camera.posematch.domain.models.ColorGrade
import com.aipose.camera.posematch.domain.models.PhotoFilterId
import com.aipose.camera.posematch.ui.common.click
import com.aipose.camera.posematch.ui.common.imageModelOf
import com.aipose.camera.posematch.ui.screens.photoEdit.models.labelRes
import com.aipose.camera.posematch.ui.theme.LocalAppPalette
import com.aipose.camera.posematch.ui.theme.PosePhotoScrim
import com.aipose.camera.posematch.ui.theme.Violet
import com.aipose.camera.posematch.ui.theme.poseTextStyle

private val ThumbSize = 60.dp
private val ThumbShape = RoundedCornerShape(12.dp)
private val SelectedRingWidth = 2.dp

@Composable
internal fun PhotoFilterStrip(
    imagePath: String,
    filterGrades: Map<PhotoFilterId, ColorGrade?>,
    selectedFilter: PhotoFilterId,
    onFilterSelected: (PhotoFilterId) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(PhotoFilterId.entries, key = { filterId -> filterId.key }) { filterId ->
            PhotoFilterThumb(
                imagePath = imagePath,
                grade = filterGrades[filterId],
                label = stringResource(filterId.labelRes()),
                isSelected = filterId == selectedFilter,
                onClick = { onFilterSelected(filterId) },
            )
        }
    }
}

@Composable
private fun PhotoFilterThumb(
    imagePath: String,
    grade: ColorGrade?,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val colorFilter = remember(grade) {
        grade?.let { ColorFilter.colorMatrix(ColorMatrix(it.values.toFloatArray())) }
    }
    Column(
        modifier = Modifier
            .width(ThumbSize)
            .click(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AsyncImage(
            model = imageModelOf(imagePath),
            contentDescription = label,
            contentScale = ContentScale.Crop,
            colorFilter = colorFilter,
            modifier = Modifier
                .size(ThumbSize)
                .clip(ThumbShape)
                .background(PosePhotoScrim)
                .border(
                    width = SelectedRingWidth,
                    color = if (isSelected) Violet else Color.Transparent,
                    shape = ThumbShape,
                ),
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = poseTextStyle(
                10.5.sp,
                if (isSelected) FontWeight.Bold else FontWeight.Normal,
                if (isSelected) Color.White else LocalAppPalette.current.textMuted,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
