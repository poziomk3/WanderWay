package com.pwr.wanderway.presentation.forum

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pwr.wanderway.data.model.PlaceAttribution
import com.pwr.wanderway.data.model.api.forum.PublicPost
import com.pwr.wanderway.presentation.commons.Loader
import com.pwr.wanderway.presentation.forum.commons.ForumPostCard
import com.pwr.wanderway.presentation.routeCore.composable.GoogleMapsAttribution

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ForumHomeScreen(
    forumPostNav: (Int) -> Unit,
    forumViewModel: ForumViewModel = hiltViewModel()
) {
    val isLoading by forumViewModel.isLoading.collectAsState()
    val posts by produceState<List<PublicPost>>(initialValue = emptyList()) {
        value = forumViewModel.getAllPosts()
    }
    val photoCredits = remember { mutableStateMapOf<Int, List<PlaceAttribution>>() }

    if (isLoading) {
        Loader()
    } else
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(posts, key = { it.id }) { post ->
                    ForumPostCard(
                        post = post,
                        loadImage = { poiId ->
                            forumViewModel.getPoiImage(poiId)?.also { image ->
                                image.attributions?.let { photoCredits[poiId] = it }
                            }
                        },
                        onClick = { forumPostNav(post.id) }
                    )
                }
                if (posts.any { photoCredits.containsKey(it.random_poi_id) }) {
                    item {
                        GoogleMapsAttribution(
                            modifier = Modifier.fillMaxWidth(),
                            sources = posts.flatMap { photoCredits[it.random_poi_id].orEmpty() }
                        )
                    }
                }
            }

        }
}
