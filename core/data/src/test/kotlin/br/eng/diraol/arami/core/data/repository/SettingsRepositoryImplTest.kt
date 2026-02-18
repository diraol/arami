package br.eng.diraol.arami.core.data.repository

import app.cash.turbine.test
import br.eng.diraol.arami.core.data.local.datastore.SettingsDataStore
import br.eng.diraol.arami.core.domain.model.AppListDisplayMode
import br.eng.diraol.arami.core.domain.model.ClockStyle
import br.eng.diraol.arami.core.domain.model.DEFAULT_GESTURES
import br.eng.diraol.arami.core.domain.model.GestureAction
import br.eng.diraol.arami.core.domain.model.GestureType
import br.eng.diraol.arami.core.domain.model.ThemeMode
import br.eng.diraol.arami.core.domain.model.UserSettings
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class SettingsRepositoryImplTest {

    private lateinit var repository: SettingsRepositoryImpl
    private lateinit var settingsDataStore: SettingsDataStore

    private val defaultSettings = UserSettings(
        themeMode = ThemeMode.SYSTEM,
        clockStyle = ClockStyle.DIGITAL_LARGE,
        fontSize = 16f,
        isMonochromeEnabled = false,
        appListDisplayMode = AppListDisplayMode.TEXT_ONLY,
        defaultPhonePackage = null,
        defaultCameraPackage = null,
        defaultBrowserPackage = null,
        gestures = DEFAULT_GESTURES,
    )

    @Before
    fun setup() {
        settingsDataStore = mockk(relaxed = true)
        repository = SettingsRepositoryImpl(settingsDataStore)
    }

    @Test
    fun `getSettings returns flow from datastore`() = runTest {
        // Given
        val testSettings = defaultSettings.copy(themeMode = ThemeMode.DARK)
        every { settingsDataStore.userSettings } returns flowOf(testSettings)

        // When
        repository.getSettings().test {
            // Then
            val emittedSettings = awaitItem()
            assertThat(emittedSettings).isEqualTo(testSettings)
            awaitComplete()
        }
    }

    @Test
    fun `updateThemeMode calls datastore`() = runTest {
        // Given
        coEvery { settingsDataStore.updateThemeMode(any()) } returns Unit

        // When
        repository.updateThemeMode(ThemeMode.DARK)

        // Then
        coVerify { settingsDataStore.updateThemeMode(ThemeMode.DARK) }
    }

    @Test
    fun `updateClockStyle calls datastore`() = runTest {
        // Given
        coEvery { settingsDataStore.updateClockStyle(any()) } returns Unit

        // When
        repository.updateClockStyle(ClockStyle.ANALOG_SIMPLE)

        // Then
        coVerify { settingsDataStore.updateClockStyle(ClockStyle.ANALOG_SIMPLE) }
    }

    @Test
    fun `updateFontSize calls datastore`() = runTest {
        // Given
        coEvery { settingsDataStore.updateFontSize(any()) } returns Unit

        // When
        repository.updateFontSize(20f)

        // Then
        coVerify { settingsDataStore.updateFontSize(20f) }
    }

    @Test
    fun `updateMonochromeEnabled calls datastore`() = runTest {
        // Given
        coEvery { settingsDataStore.updateMonochromeEnabled(any()) } returns Unit

        // When
        repository.updateMonochromeEnabled(true)

        // Then
        coVerify { settingsDataStore.updateMonochromeEnabled(true) }
    }

    @Test
    fun `updateAppListDisplayMode calls datastore`() = runTest {
        // Given
        coEvery { settingsDataStore.updateAppListDisplayMode(any()) } returns Unit

        // When
        repository.updateAppListDisplayMode(AppListDisplayMode.ICON_AND_TEXT)

        // Then
        coVerify { settingsDataStore.updateAppListDisplayMode(AppListDisplayMode.ICON_AND_TEXT) }
    }

    @Test
    fun `updateDefaultPhonePackage calls datastore`() = runTest {
        // Given
        coEvery { settingsDataStore.updateDefaultPhonePackage(any()) } returns Unit

        // When
        repository.updateDefaultPhonePackage("com.example.phone")

        // Then
        coVerify { settingsDataStore.updateDefaultPhonePackage("com.example.phone") }
    }

    @Test
    fun `updateDefaultCameraPackage calls datastore`() = runTest {
        // Given
        coEvery { settingsDataStore.updateDefaultCameraPackage(any()) } returns Unit

        // When
        repository.updateDefaultCameraPackage("com.example.camera")

        // Then
        coVerify { settingsDataStore.updateDefaultCameraPackage("com.example.camera") }
    }

    @Test
    fun `updateDefaultBrowserPackage calls datastore`() = runTest {
        // Given
        coEvery { settingsDataStore.updateDefaultBrowserPackage(any()) } returns Unit

        // When
        repository.updateDefaultBrowserPackage("com.example.browser")

        // Then
        coVerify { settingsDataStore.updateDefaultBrowserPackage("com.example.browser") }
    }

    @Test
    fun `updateGestureAction calls datastore`() = runTest {
        // Given
        coEvery { settingsDataStore.updateGestureAction(any(), any()) } returns Unit

        // When
        repository.updateGestureAction(GestureType.SWIPE_UP, GestureAction.OPEN_SETTINGS)

        // Then
        coVerify {
            settingsDataStore.updateGestureAction(GestureType.SWIPE_UP, GestureAction.OPEN_SETTINGS)
        }
    }

    @Test
    fun `settings flow emits updated values`() = runTest {
        // Given
        val initialSettings = defaultSettings
        val updatedSettings = defaultSettings.copy(
            themeMode = ThemeMode.LIGHT,
            isMonochromeEnabled = true,
        )

        every { settingsDataStore.userSettings } returns flowOf(initialSettings, updatedSettings)

        // When/Then
        repository.getSettings().test {
            assertThat(awaitItem()).isEqualTo(initialSettings)
            assertThat(awaitItem()).isEqualTo(updatedSettings)
            awaitComplete()
        }
    }

    @Test
    fun `repository passes through all default values correctly`() = runTest {
        // Given
        every { settingsDataStore.userSettings } returns flowOf(defaultSettings)

        // When/Then
        repository.getSettings().test {
            val settings = awaitItem()

            assertThat(settings.themeMode).isEqualTo(ThemeMode.SYSTEM)
            assertThat(settings.clockStyle).isEqualTo(ClockStyle.DIGITAL_LARGE)
            assertThat(settings.fontSize).isEqualTo(16f)
            assertThat(settings.isMonochromeEnabled).isFalse()
            assertThat(settings.appListDisplayMode).isEqualTo(AppListDisplayMode.TEXT_ONLY)
            assertThat(settings.defaultPhonePackage).isNull()
            assertThat(settings.defaultCameraPackage).isNull()
            assertThat(settings.defaultBrowserPackage).isNull()
            assertThat(settings.gestures).isEqualTo(DEFAULT_GESTURES)

            awaitComplete()
        }
    }
}
