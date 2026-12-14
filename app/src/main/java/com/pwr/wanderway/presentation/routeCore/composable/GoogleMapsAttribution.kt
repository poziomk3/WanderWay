package com.pwr.wanderway.presentation.routeCore.composable

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.pwr.wanderway.R
import com.pwr.wanderway.data.model.PlaceAttribution

@Composable
fun GoogleMapsAttribution(
    modifier: Modifier = Modifier,
    sources: List<PlaceAttribution> = emptyList()
) {
    val authors = sources.distinct()
    var showAttributions by rememberSaveable { mutableStateOf(false) }
    val logo = if (MaterialTheme.colorScheme.surface.luminance() < 0.3f) {
        R.drawable.google_maps_attribution_light
    } else {
        R.drawable.google_maps_attribution
    }
    Column(modifier, horizontalAlignment = Alignment.End) {
        Image(
            painter = painterResource(logo),
            contentDescription = "Google Maps",
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp).height(18.dp)
        )
        if (authors.isNotEmpty()) {
            TextButton(
                onClick = { showAttributions = true },
                contentPadding = PaddingValues(horizontal = 10.dp)
            ) {
                Text(
                    text = stringResource(R.string.image_attributions),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
    if (showAttributions && authors.isNotEmpty()) {
        val uriHandler = LocalUriHandler.current
        AlertDialog(
            onDismissRequest = { showAttributions = false },
            title = { Text(stringResource(R.string.image_attributions)) },
            text = {
                Column(
                    Modifier.heightIn(max = 320.dp).verticalScroll(rememberScrollState())
                ) {
                    for ((provider, uri) in authors) {
                        if (uri != null && (uri.startsWith("https://") || uri.startsWith("http://"))) {
                            TextButton(
                                onClick = { runCatching { uriHandler.openUri(uri) } },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(provider, Modifier.fillMaxWidth())
                            }
                        } else {
                            Text(provider, Modifier.padding(horizontal = 12.dp, vertical = 10.dp))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAttributions = false }) {
                    Text(stringResource(android.R.string.ok))
                }
            }
        )
    }
}
