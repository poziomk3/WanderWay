package com.pwr.wanderway.data.model

class PoiImage(
    val bytes: ByteArray,
    val attributions: List<PlaceAttribution>?,
    val isMapPreview: Boolean
)
