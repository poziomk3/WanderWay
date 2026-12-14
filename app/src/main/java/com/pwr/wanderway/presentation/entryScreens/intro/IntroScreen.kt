package com.pwr.wanderway.presentation.entryScreens.intro

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pwr.wanderway.R
import com.pwr.wanderway.presentation.commons.ButtonColor
import com.pwr.wanderway.presentation.commons.WideButton
import java.io.IOException
import kotlinx.coroutines.launch

private val slides = listOf(
    Triple(Icons.Outlined.Place, R.string.intro_stops_title, R.string.intro_stops_body),
    Triple(Icons.Outlined.Route, R.string.intro_routes_title, R.string.intro_routes_body),
    Triple(Icons.Outlined.Forum, R.string.intro_forum_title, R.string.intro_forum_body)
)

@Composable
fun IntroScreen(onComplete: suspend () -> Unit) {
    val pager = rememberPagerState(pageCount = { slides.size })
    val scope = rememberCoroutineScope()
    var saving by remember { mutableStateOf(false) }
    var saveFailed by remember { mutableStateOf(false) }
    val complete = {
        if (!saving) {
            saving = true
            saveFailed = false
            scope.launch {
                try {
                    onComplete()
                } catch (_: IOException) {
                    saveFailed = true
                } finally {
                    saving = false
                }
            }
        }
    }

    Surface(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TextButton(
                onClick = complete,
                enabled = !saving,
                modifier = Modifier.align(Alignment.End)
            ) {
                Text(stringResource(R.string.intro_skip))
            }

            HorizontalPager(
                state = pager,
                modifier = Modifier.fillMaxWidth().weight(1f)
            ) { page ->
                val (icon, title, body) = slides[page]
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically)
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.extraLarge,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Box(Modifier.size(112.dp), contentAlignment = Alignment.Center) {
                            Icon(
                                icon, contentDescription = null,
                                modifier = Modifier.size(56.dp),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    Text(
                        stringResource(title),
                        style = MaterialTheme.typography.headlineLarge,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        stringResource(body),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(slides.size) { index ->
                    val color = if (index == pager.currentPage) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outlineVariant
                    Box(Modifier.size(8.dp).background(color, CircleShape))
                }
            }

            if (saveFailed) {
                Text(stringResource(R.string.intro_save_failed), color = MaterialTheme.colorScheme.error)
            }

            val lastPage = pager.currentPage == slides.lastIndex
            WideButton(
                text = stringResource(if (lastPage) R.string.entry_screen_login else R.string.intro_next),
                enabled = !saving && !pager.isScrollInProgress,
                colorType = ButtonColor.PRIMARY,
                onClick = {
                    if (lastPage) {
                        complete()
                    } else {
                        scope.launch { pager.animateScrollToPage(pager.currentPage + 1) }
                    }
                }
            )
        }
    }
}
