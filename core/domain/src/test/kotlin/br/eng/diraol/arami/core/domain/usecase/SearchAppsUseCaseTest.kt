package br.eng.diraol.arami.core.domain.usecase

import android.os.UserHandle
import br.eng.diraol.arami.core.domain.model.AppInfo
import com.google.common.truth.Truth.assertThat
import io.mockk.mockk
import org.junit.Before
import org.junit.Test

class SearchAppsUseCaseTest {

    private lateinit var searchAppsUseCase: SearchAppsUseCase
    private lateinit var testApps: List<AppInfo>
    private val mockUserHandle: UserHandle = mockk()

    @Before
    fun setup() {
        searchAppsUseCase = SearchAppsUseCase()

        // Create test app list
        testApps = listOf(
            AppInfo(
                packageName = "com.example.camera",
                label = "Camera",
                activityName = "MainActivity",
                userHandle = mockUserHandle,
            ),
            AppInfo(
                packageName = "com.example.photos",
                label = "Photos",
                activityName = "MainActivity",
                userHandle = mockUserHandle,
            ),
            AppInfo(
                packageName = "com.example.calculator",
                label = "Calculator",
                activityName = "MainActivity",
                userHandle = mockUserHandle,
            ),
            AppInfo(
                packageName = "com.whatsapp",
                label = "WhatsApp",
                activityName = "MainActivity",
                userHandle = mockUserHandle,
            ),
            AppInfo(
                packageName = "com.spotify.music",
                label = "Spotify",
                activityName = "MainActivity",
                userHandle = mockUserHandle,
            ),
        )
    }

    @Test
    fun `empty query returns all apps`() {
        val result = searchAppsUseCase(testApps, "")

        assertThat(result).hasSize(5)
        assertThat(result).containsExactlyElementsIn(testApps)
    }

    @Test
    fun `blank query returns all apps`() {
        val result = searchAppsUseCase(testApps, "   ")

        assertThat(result).hasSize(5)
        assertThat(result).containsExactlyElementsIn(testApps)
    }

    @Test
    fun `search by label returns matching apps`() {
        val result = searchAppsUseCase(testApps, "cam")

        assertThat(result).hasSize(1)
        assertThat(result.first().label).isEqualTo("Camera")
    }

    @Test
    fun `search by package name returns matching apps`() {
        val result = searchAppsUseCase(testApps, "spotify")

        assertThat(result).hasSize(1)
        assertThat(result.first().packageName).isEqualTo("com.spotify.music")
    }

    @Test
    fun `search is case insensitive`() {
        val resultLower = searchAppsUseCase(testApps, "whatsapp")
        val resultUpper = searchAppsUseCase(testApps, "WHATSAPP")
        val resultMixed = searchAppsUseCase(testApps, "WhAtSaPp")

        assertThat(resultLower).hasSize(1)
        assertThat(resultUpper).hasSize(1)
        assertThat(resultMixed).hasSize(1)
        assertThat(resultLower).isEqualTo(resultUpper)
        assertThat(resultUpper).isEqualTo(resultMixed)
    }

    @Test
    fun `search returns multiple matches`() {
        val result = searchAppsUseCase(testApps, "o")

        // Should match all apps that have "o" in label or package:
        // Camera (com.example.camera), Photos, Calculator, WhatsApp (com.whatsapp), Spotify (com.spotify.music)
        assertThat(result).hasSize(5)
        assertThat(result.map { it.label }).containsExactly(
            "Camera", "Photos", "Calculator", "WhatsApp", "Spotify"
        )
    }

    @Test
    fun `search with no matches returns empty list`() {
        val result = searchAppsUseCase(testApps, "nonexistent")

        assertThat(result).isEmpty()
    }

    @Test
    fun `search matches partial label`() {
        val result = searchAppsUseCase(testApps, "calc")

        assertThat(result).hasSize(1)
        assertThat(result.first().label).isEqualTo("Calculator")
    }

    @Test
    fun `search matches partial package name`() {
        val result = searchAppsUseCase(testApps, "example")

        // Should match all apps with "com.example" package
        assertThat(result).hasSize(3)
        assertThat(result.map { it.packageName }).containsExactly(
            "com.example.camera",
            "com.example.photos",
            "com.example.calculator"
        )
    }

    @Test
    fun `search with special characters`() {
        val result = searchAppsUseCase(testApps, "com.")

        // Should match all apps with "com." in package name
        assertThat(result).hasSize(5)
    }

    @Test
    fun `search maintains original order`() {
        val result = searchAppsUseCase(testApps, "o")

        // Results should maintain the original order
        assertThat(result.first().label).isEqualTo("Camera")
        assertThat(result.last().label).isEqualTo("Spotify")
    }
}
