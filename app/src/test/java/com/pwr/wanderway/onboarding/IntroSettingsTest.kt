package com.pwr.wanderway.onboarding

import com.pwr.wanderway.data.local.SettingsManager
import com.pwr.wanderway.data.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.doAnswer
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class IntroSettingsTest {
    @Test
    fun `completion survives a new repository without logging in`() = runTest {
        val settings = mock<SettingsManager>()
        val storedValue = MutableStateFlow<String?>(null)
        whenever(settings.getSettingFlow("intro_completed")).thenReturn(storedValue)
        whenever(settings.saveSetting("intro_completed", "true")).doAnswer {
            storedValue.value = "true"
        }
        val repository = SettingsRepository(settings)

        assertFalse(repository.hasCompletedIntro())
        repository.completeIntro()
        assertTrue(SettingsRepository(settings).hasCompletedIntro())
    }
}
