package com.pwr.wanderway.presentation.forum

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pwr.wanderway.R
import com.pwr.wanderway.data.model.PlaceAttribution
import com.pwr.wanderway.data.model.api.forum.PublicPost
import com.pwr.wanderway.presentation.commons.ButtonColor
import com.pwr.wanderway.presentation.commons.WideButton
import com.pwr.wanderway.presentation.forum.commons.ForumPostCard
import com.pwr.wanderway.presentation.routeCore.composable.GoogleMapsAttribution

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ForumHomeScreen(
    forumPostNav: (Int) -> Unit,
    forumViewModel: ForumViewModel = hiltViewModel()
) {
    val search by forumViewModel.search.collectAsState()
    val recentPosts by produceState<List<PublicPost>?>(null) {
        value = forumViewModel.getAllPosts()
    }
    var query by rememberSaveable { mutableStateOf(search.query.orEmpty()) }
    val photoCredits = remember { mutableStateMapOf<Int, List<PlaceAttribution>>() }
    val listState = rememberLazyListState()
    val focus = LocalFocusManager.current
    val showingSearch = search.query != null
    val posts = if (showingSearch) search.posts else recentPosts.orEmpty()
    val loading = if (showingSearch) search.isLoading else recentPosts == null
    val submit = {
        if (query.isNotBlank()) {
            focus.clearFocus()
            forumViewModel.searchPosts(query)
        }
    }

    LaunchedEffect(search.query) {
        listState.scrollToItem(0)
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = {
                    query = it.take(200)
                    if (query.isBlank()) forumViewModel.clearSearch()
                },
                label = { Text(stringResource(R.string.forum_search_label)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { submit() }),
                trailingIcon = if (query.isNotEmpty()) {
                    {
                        IconButton(onClick = {
                            query = ""
                            focus.clearFocus()
                            forumViewModel.clearSearch()
                        }) {
                            Icon(Icons.Default.Close, stringResource(R.string.forum_search_clear))
                        }
                    }
                } else null,
                modifier = Modifier.weight(1f)
            )
            Button(onClick = submit, enabled = query.isNotBlank()) {
                Text(stringResource(R.string.forum_search_button))
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            state = listState,
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text(
                    text = stringResource(
                        if (showingSearch) R.string.forum_search_results else R.string.forum_recent_routes
                    ),
                    style = MaterialTheme.typography.titleLarge
                )
            }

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

            when {
                loading -> item {
                    Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                showingSearch && search.failed -> item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(stringResource(R.string.forum_search_failed))
                        WideButton(
                            text = stringResource(R.string.forum_search_retry),
                            colorType = ButtonColor.SECONDARY,
                            onClick = forumViewModel::loadMoreSearchResults
                        )
                    }
                }
                posts.isEmpty() -> item {
                    Text(
                        stringResource(
                            if (showingSearch) R.string.forum_search_empty else R.string.forum_recent_empty
                        )
                    )
                }
                showingSearch && search.nextPage != null -> item {
                    WideButton(
                        text = stringResource(R.string.forum_search_load_more),
                        colorType = ButtonColor.SECONDARY,
                        onClick = forumViewModel::loadMoreSearchResults
                    )
                }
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
