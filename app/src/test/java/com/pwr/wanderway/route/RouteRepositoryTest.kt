package com.pwr.wanderway.route

import com.google.gson.Gson
import com.pwr.wanderway.data.local.RoutePreferencesManager
import com.pwr.wanderway.data.model.PointOfInterest
import com.pwr.wanderway.data.model.api.route.RouteGenerateDTO
import com.pwr.wanderway.data.model.api.route.RouteGenerateRequest
import com.pwr.wanderway.data.model.preferences.preferenceConfigurations
import com.pwr.wanderway.data.repository.RoutePreferencesRepository
import com.pwr.wanderway.data.repository.RouteRepository
import com.pwr.wanderway.network.ApiService
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import retrofit2.Response

class RouteRepositoryTest {
    @Test
    fun `generation sends saved preferences and defaults as a JSON object`() = runTest {
        val manager: RoutePreferencesManager = mock()
        val api: ApiService = mock()
        preferenceConfigurations.forEach { config ->
            val savedPreference = if (config.category.label == "transport") "walking" else null
            whenever(manager.getPreferenceFlow(config.category.label)).thenReturn(flowOf(savedPreference))
        }
        whenever(api.generateRoute(any())).thenReturn(Response.success(RouteGenerateDTO(listOf(21, 22, 23))))
        val repository = RouteRepository(api, RoutePreferencesRepository(manager))

        val routeIds = repository.generateRoutes(listOf(PointOfInterest(5, "Park", "", 51.0, 17.0)))

        assertEquals(listOf(21, 22, 23), routeIds)
        val request = argumentCaptor<RouteGenerateRequest>()
        verify(api).generateRoute(request.capture())
        val body = Gson().toJsonTree(request.firstValue).asJsonObject
        val preferences = body.getAsJsonObject("preferences")
        assertEquals(5, body.getAsJsonArray("pois")[0].asInt)
        assertEquals(preferenceConfigurations.size, preferences.size())
        assertEquals("walking", preferences["transport"].asString)
        assertEquals("nature", preferences["sightseeing"].asString)
    }
}
