package com.pwr.wanderway.presentation.routeCore.composable

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import com.pwr.wanderway.R
import com.pwr.wanderway.data.model.PlaceAttribution

@Composable
fun GoogleMapsAttribution(
    modifier: Modifier = Modifier,
    sources: List<PlaceAttribution> = emptyList()
) {
    Column(modifier, horizontalAlignment = Alignment.End) {
        Surface(color = Color.White) {
            Image(
                painter = painterResource(R.drawable.google_maps_attribution),
                contentDescription = "Google Maps",
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp).height(18.dp)
            )
        }
        for ((provider, uri) in sources.distinct()) {
            Text(
                text = buildAnnotatedString {
                    if (uri != null && (uri.startsWith("https://") || uri.startsWith("http://"))) {
                        val styles = TextLinkStyles(style = SpanStyle(textDecoration = TextDecoration.Underline))
                        withLink(LinkAnnotation.Url(uri, styles)) { append(provider) }
                    } else {
                        append(provider)
                    }
                },
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
