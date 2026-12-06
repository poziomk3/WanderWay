package com.pwr.wanderway.presentation.routeCore

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.pwr.wanderway.R
import com.pwr.wanderway.data.model.PointOfInterest
import com.pwr.wanderway.presentation.commons.ButtonColor
import com.pwr.wanderway.presentation.commons.WideButton
import com.pwr.wanderway.presentation.routeCore.composable.SearchBar
import java.io.IOException
import kotlinx.coroutines.launch
import retrofit2.HttpException

@Composable
fun LocationAdditionScreen(
    backNav: () -> Unit,
    routeViewModel: RouteViewModel,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var lastQuery by remember { mutableStateOf<String?>(null) }
    var results by remember { mutableStateOf<List<PointOfInterest>?>(null) }
    var selectedPoi by remember { mutableStateOf<PointOfInterest?>(null) }
    var searching by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    BackHandler(enabled = expanded) { expanded = false }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SearchBar(
            query = query,
            onQueryChange = { text ->
                query = text.take(200)
                selectedPoi = null
                expanded = false
            },
            onSearch = {
                val submitted = query.trim()
                selectedPoi = null
                expanded = true
                if (submitted != lastQuery || results == null) {
                    searching = true
                    lastQuery = submitted
                    results = null
                    scope.launch {
                        try {
                            results = routeViewModel.searchPOIs(submitted)
                        } catch (_: IOException) {
                            results = null
                        } catch (_: HttpException) {
                            results = null
                        } finally {
                            searching = false
                        }
                    }
                }
            },
            results = results.orEmpty(),
            onSelect = {
                selectedPoi = it
                expanded = false
            },
            expanded = expanded,
            searching = searching,
            failed = !searching && results == null
        )

        val poi = selectedPoi
        if (poi == null) {
            Spacer(Modifier.weight(1f))
        } else {
            val selectedPosition = LatLng(poi.latitude, poi.longitude)
            val camera = rememberCameraPositionState {
                position = CameraPosition.fromLatLngZoom(selectedPosition, 17f)
            }
            GoogleMap(
                modifier = Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(8.dp)),
                cameraPositionState = camera
            ) {
                val marker = remember(selectedPosition) { MarkerState(position = selectedPosition) }
                Marker(state = marker)
            }
        }

        WideButton(
            text = stringResource(id = R.string.add_location_screen_button),
            onClick = {
                if (poi != null) {
                    routeViewModel.addPointOfInterest(poi)
                    backNav()
                }
            },
            colorType = ButtonColor.PRIMARY,
            enabled = poi != null
        )
    }
}
