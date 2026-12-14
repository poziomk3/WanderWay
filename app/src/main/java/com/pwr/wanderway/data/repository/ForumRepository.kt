package com.pwr.wanderway.data.repository

import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import com.pwr.wanderway.data.model.PlaceAttribution
import com.pwr.wanderway.data.model.api.forum.CreatedPost
import com.pwr.wanderway.data.model.api.forum.ForumPoiImage
import com.pwr.wanderway.data.model.api.forum.PublicPost
import com.pwr.wanderway.network.ApiService
import java.io.IOException
import javax.inject.Inject

class ForumRepository @Inject constructor(
    private val apiService: ApiService,
) {
    private val gson = Gson()

    suspend fun getPosts(): List<PublicPost> {
        val response = apiService.getForumPosts()
        return if (response.isSuccessful) {
            response.body()?.posts.orEmpty()
        } else {
            throw Exception("Failed to fetch posts: ${response.errorBody()?.string()}")
        }
    }

    suspend fun getPostById(postId: Int): PublicPost? {
        val response = apiService.getForumPostById(postId)
        return if (response.isSuccessful) {
            response.body()
        } else {
            throw Exception("Failed to fetch posts: ${response.errorBody()?.string()}")
        }
    }

    suspend fun getPoiImage(poiId: Int): ForumPoiImage? {
        try {
            val response = apiService.getForumPoiImage(poiId)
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
            return ForumPoiImage(bytes, attributions, headers["X-POI-Image-Type"] == "map")
        } catch (_: IOException) {
            return null
        }
    }

    suspend fun addPost(routeId: Int, createdPost: CreatedPost) {
        val response = apiService.addForumPost(routeId, createdPost)
        if (!response.isSuccessful) {
            throw Exception("Failed to post a new post: ${response.errorBody()?.string()}")
        }
    }
}
