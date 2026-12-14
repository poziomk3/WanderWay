package com.pwr.wanderway.data.repository

import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import com.pwr.wanderway.data.model.PlaceAttribution
import com.pwr.wanderway.data.model.PoiImage
import com.pwr.wanderway.network.ApiService
import java.io.IOException
import javax.inject.Inject

class PoiImageRepository @Inject constructor(private val apiService: ApiService) {
    private val gson = Gson()

    suspend fun getPoiImage(poiId: Int): PoiImage? {
        try {
            val response = apiService.getPoiImage(poiId)
            if (!response.isSuccessful) {
                response.errorBody()?.close()
                return null
            }
            val bytes = response.body()?.use { it.bytes() } ?: return null
            val headers = response.headers()
            val attributions = headers["X-POI-Photo-Attribution"]?.let { json ->
                try {
                    gson.fromJson(json, Array<PlaceAttribution>::class.java)?.toList().orEmpty()
                } catch (_: JsonSyntaxException) {
                    emptyList()
                }
            }
            return PoiImage(bytes, attributions, headers["X-POI-Image-Type"] == "map")
        } catch (_: IOException) {
            return null
        }
    }
}
