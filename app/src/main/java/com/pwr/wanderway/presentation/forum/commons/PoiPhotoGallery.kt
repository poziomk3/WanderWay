package com.pwr.wanderway.presentation.forum.commons

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.pwr.wanderway.R
import com.pwr.wanderway.data.model.PoiImage
import com.pwr.wanderway.presentation.routeCore.composable.GoogleMapsAttribution

@Composable
fun PoiPhotoGallery(poiIds: List<Int>, loadImage: suspend (Int) -> PoiImage?) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        itemsIndexed(poiIds) { index, poiId ->
            val photo by produceState<PoiImage?>(null, poiId) {
                value = null
                value = loadImage(poiId)
            }
            Column(
                modifier = Modifier.width(224.dp),
                horizontalAlignment = Alignment.End
            ) {
                AsyncImage(
                    model = photo?.bytes,
                    contentDescription = stringResource(R.string.forum_post_poi_photo, index + 1),
                    contentScale = if (photo?.isMapPreview == true) ContentScale.Fit else ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(144.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
                photo?.attributions?.let { GoogleMapsAttribution(sources = it) }
            }
        }
    }
}
