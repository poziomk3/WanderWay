package com.pwr.wanderway.presentation.forum

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pwr.wanderway.data.model.api.forum.CreatedPost
import com.pwr.wanderway.data.model.api.forum.PublicPost
import com.pwr.wanderway.data.repository.ForumRepository
import com.pwr.wanderway.data.repository.PoiImageRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ForumSearchState(
    val query: String? = null,
    val posts: List<PublicPost> = emptyList(),
    val nextPage: Int? = null,
    val isLoading: Boolean = false,
    val failed: Boolean = false
)

@HiltViewModel
class ForumViewModel @Inject constructor(
    private val forumRepository: ForumRepository,
    private val poiImageRepository: PoiImageRepository
) : ViewModel() {


    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> get() = _isLoading
    private val _search = MutableStateFlow(ForumSearchState())
    val search: StateFlow<ForumSearchState> get() = _search
    private var searchJob: Job? = null

    suspend fun getPoiImage(poiId: Int) = poiImageRepository.getPoiImage(poiId)

    fun searchPosts(query: String) {
        val term = query.trim()
        if (term.isEmpty()) return
        searchJob?.cancel()
        _search.value = ForumSearchState(query = term, nextPage = 1)
        loadMoreSearchResults()
    }

    fun clearSearch() {
        searchJob?.cancel()
        _search.value = ForumSearchState()
    }

    fun loadMoreSearchResults() {
        val current = _search.value
        val term = current.query ?: return
        val page = current.nextPage ?: return
        if (current.isLoading) return

        _search.value = current.copy(isLoading = true, failed = false)
        searchJob = viewModelScope.launch {
            try {
                val result = forumRepository.searchPosts(term, page)
                _search.value = current.copy(
                    posts = (current.posts + result.posts).distinctBy { it.id },
                    nextPage = if (result.hasMore) page + 1 else null,
                    failed = false
                )
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _search.value = current.copy(failed = true)
            }
        }
    }

    fun addPost(routeId: Int, title: String, post: String, rating: Int) {
        val newPost = CreatedPost(title, post, rating)

        viewModelScope.launch {
            _isLoading.value = true
            try {
                forumRepository.addPost(routeId, newPost)
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }

    suspend fun getPost(postId: Int): PublicPost? {
        _isLoading.value = true
        return try {
            forumRepository.getPostById(postId)
        } catch (e: Exception) {
            null
        } finally {
            _isLoading.value = false
        }
    }


    suspend fun getAllPosts(): List<PublicPost> {
        _isLoading.value = true
        return try {
            forumRepository.getPosts()
        } catch (e: Exception) {
            emptyList()
        } finally {
            _isLoading.value = false
        }
    }
}
