package com.pwr.wanderway.data.repository

import com.pwr.wanderway.data.model.PointOfInterest
import com.pwr.wanderway.data.model.api.route.RouteGenerateRequest
import com.pwr.wanderway.network.ApiService
import kotlinx.coroutines.flow.first
import retrofit2.HttpException
import java.io.InputStream
import javax.inject.Inject

class RouteRepository @Inject constructor(
    private val apiService: ApiService,
    private val routePreferencesRepository: RoutePreferencesRepository
) {


    suspend fun searchPOIs(query: String): List<PointOfInterest> {
        val response = apiService.searchPOIs(query)
        return if (response.isSuccessful) {
            response.body()?.pois.orEmpty()
        } else {
            throw HttpException(response)
        }
    }

    suspend fun generateRoutes(poisArg: List<PointOfInterest>): List<Int> {
        val preferences = routePreferencesRepository.getAllActivePreferences().first()
            .entries.associate { (category, option) -> category.label to option.label }
        val pois = poisArg.map { it.id }

        val response = apiService.generateRoute(RouteGenerateRequest(pois, preferences))

        return if (response.isSuccessful) {
            response.body()?.routeIds.orEmpty()
        } else {
            val errorMessage = response.errorBody()?.string()
            throw Exception("Failed to fetch routes: $errorMessage")
        }
    }

    suspend fun getRouteById(id: Int): InputStream {
        val response = apiService.getRouteById(id)
        if (response.isSuccessful) {
            val responseBody = response.body()
            return responseBody?.byteStream() ?: throw Exception("Empty GPX file from backend")
        } else {
            throw Exception("Failed to fetch GPX file: ${response.errorBody()?.string()}")
        }
    }

}
