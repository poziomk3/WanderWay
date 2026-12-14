package com.pwr.wanderway.data.model.api.forum

import com.pwr.wanderway.data.model.PlaceAttribution

class ForumPoiImage(
    val bytes: ByteArray,
    val attributions: List<PlaceAttribution>?,
    val isMapPreview: Boolean
)
