package com.pwr.wanderway.route

import com.pwr.wanderway.data.model.PlaceAttribution
import com.pwr.wanderway.data.repository.PoiImageRepository
import com.pwr.wanderway.network.ApiService
import kotlinx.coroutines.test.runTest
import okhttp3.Headers
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import retrofit2.Response
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class PoiImageRepositoryTest {
    private val apiService = mock<ApiService>()
    private val repository = PoiImageRepository(apiService)

    @Test
    fun `returns photo bytes and author attribution`() = runTest {
        val bytes = byteArrayOf(1, 2, 3)
        val author = PlaceAttribution("Michał", "https://maps.google.com/example")
        val headers = Headers.Builder().add(
            "X-POI-Photo-Attribution",
            """[{"provider":"Micha\u0142","providerUri":"https://maps.google.com/example"}]"""
        ).build()
        whenever(apiService.getPoiImage(17)).thenReturn(Response.success(bytes.toResponseBody(), headers))

        val photo = assertNotNull(repository.getPoiImage(17))
        assertContentEquals(bytes, photo.bytes)
        assertEquals(listOf(author), photo.attributions)
        assertFalse(photo.isMapPreview)
    }

    @Test
    fun `distinguishes a fallback map from a photo`() = runTest {
        val headers = Headers.Builder().add("X-POI-Image-Type", "map").build()
        whenever(apiService.getPoiImage(17)).thenReturn(
            Response.success(byteArrayOf(1).toResponseBody(), headers)
        )

        assertTrue(assertNotNull(repository.getPoiImage(17)).isMapPreview)
    }
}
