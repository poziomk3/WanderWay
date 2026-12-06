package com.pwr.wanderway.presentation.routeCore.composable

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.pwr.wanderway.R
import com.pwr.wanderway.data.model.PointOfInterest

@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    results: List<PointOfInterest>,
    onSelect: (PointOfInterest) -> Unit,
    expanded: Boolean,
    searching: Boolean,
    failed: Boolean
) {
    val focus = LocalFocusManager.current
    val canSearch = !searching && query.trim().length >= 2
    val submit = {
        if (canSearch) {
            focus.clearFocus()
            onSearch()
        }
    }
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                label = { Text(stringResource(R.string.add_location_search_placeholder)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { submit() }),
                modifier = Modifier.weight(1f).testTag("SearchInput")
            )
            Button(onClick = submit, enabled = canSearch, modifier = Modifier.testTag("SearchSubmit")) {
                Text(stringResource(R.string.add_location_search_button))
            }
        }

        if (expanded) {
            Surface(
                modifier = Modifier.fillMaxWidth().testTag("SuggestionsContainer"),
                shape = MaterialTheme.shapes.medium,
                shadowElevation = 4.dp
            ) {
                when {
                    searching -> LinearProgressIndicator(Modifier.fillMaxWidth())
                    failed -> Text(
                        stringResource(R.string.add_location_search_failed),
                        Modifier.padding(16.dp)
                    )
                    results.isEmpty() -> Text(
                        stringResource(R.string.add_location_search_empty),
                        Modifier.padding(16.dp)
                    )
                    else -> Column {
                        Column(Modifier.heightIn(max = 280.dp).verticalScroll(rememberScrollState())) {
                            results.forEach { place ->
                                ListItem(
                                    headlineContent = { Text(place.name) },
                                    supportingContent = { Text(place.description) },
                                    modifier = Modifier
                                        .clickable { onSelect(place) }
                                        .testTag("SuggestionItem-${place.id}")
                                )
                            }
                        }
                        GoogleMapsAttribution(
                            Modifier.align(Alignment.End).padding(8.dp),
                            sources = results.flatMap { it.attributions.orEmpty() }
                        )
                    }
                }
            }
        }
    }
}
