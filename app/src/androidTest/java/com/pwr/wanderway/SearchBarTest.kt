package com.pwr.wanderway.presentation.routeCore.composable

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.pwr.wanderway.data.model.PointOfInterest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SearchBarTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun submitsOnlyWhenSearchIsPressedAndDisplaysServerResults() {
        val match = PointOfInterest(17, "Ogród Japoński", "Wrocław", 51.109, 17.079)
        val submitted = mutableListOf<String>()
        var selection: PointOfInterest? = null
        composeTestRule.setContent {
            var query by remember { mutableStateOf("") }
            var expanded by remember { mutableStateOf(false) }
            SearchBar(
                query = query,
                onQueryChange = { query = it },
                onSearch = {
                    submitted.add(query)
                    expanded = true
                },
                results = listOf(match),
                onSelect = {
                    selection = it
                    expanded = false
                },
                expanded = expanded,
                searching = false,
                failed = false
            )
        }

        composeTestRule.onNodeWithTag("SearchSubmit").assertIsNotEnabled()
        composeTestRule.onNodeWithTag("SearchInput").performTextInput("Japanese Garden Wrocław")
        composeTestRule.onNodeWithTag("SuggestionsContainer").assertDoesNotExist()
        composeTestRule.runOnIdle { assertEquals(emptyList<String>(), submitted) }

        composeTestRule.onNodeWithTag("SearchSubmit").performClick()
        composeTestRule.onNodeWithTag("SuggestionItem-17").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("SuggestionsContainer").assertDoesNotExist()
        composeTestRule.runOnIdle {
            assertEquals(listOf("Japanese Garden Wrocław"), submitted)
            assertEquals(match, selection)
        }
    }
}
