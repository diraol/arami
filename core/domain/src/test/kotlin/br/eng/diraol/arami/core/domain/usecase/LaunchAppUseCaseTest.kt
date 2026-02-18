package br.eng.diraol.arami.core.domain.usecase

import android.os.UserHandle
import br.eng.diraol.arami.core.domain.model.AppBlockingConfig
import br.eng.diraol.arami.core.domain.model.AppInfo
import br.eng.diraol.arami.core.domain.model.LaunchResult
import br.eng.diraol.arami.core.domain.repository.AppRepository
import br.eng.diraol.arami.core.domain.repository.BlockingRepository
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class LaunchAppUseCaseTest {

    private lateinit var launchAppUseCase: LaunchAppUseCase
    private lateinit var appRepository: AppRepository
    private lateinit var blockingRepository: BlockingRepository
    private lateinit var testApp: AppInfo
    private val mockUserHandle: UserHandle = mockk()

    @Before
    fun setup() {
        appRepository = mockk(relaxed = true)
        blockingRepository = mockk(relaxed = true)
        launchAppUseCase = LaunchAppUseCase(appRepository, blockingRepository)

        testApp = AppInfo(
            packageName = "com.example.app",
            label = "Test App",
            activityName = "MainActivity",
            userHandle = mockUserHandle,
        )
    }

    @Test
    fun `launches app when not blocked and no mindful delay`() = runTest {
        // Given: app is not blocked and has no mindful delay
        coEvery { blockingRepository.isAppCurrentlyBlocked(any()) } returns false
        coEvery { blockingRepository.getAppBlockingConfig(any()) } returns flowOf(null)

        // When: launching the app
        val result = launchAppUseCase(testApp)

        // Then: app is launched successfully
        assertThat(result).isEqualTo(LaunchResult.Launched)
        coVerify { appRepository.launchApp(testApp) }
    }

    @Test
    fun `returns Blocked when app is currently blocked`() = runTest {
        // Given: app is currently blocked
        coEvery { blockingRepository.isAppCurrentlyBlocked(testApp.packageName) } returns true

        // When: attempting to launch the app
        val result = launchAppUseCase(testApp)

        // Then: returns Blocked and does not launch
        assertThat(result).isEqualTo(LaunchResult.Blocked)
        coVerify(exactly = 0) { appRepository.launchApp(any()) }
    }

    @Test
    fun `returns MindfulDelay when app has delay configured`() = runTest {
        // Given: app has mindful delay of 10 seconds
        val config = AppBlockingConfig(
            packageName = testApp.packageName,
            isBlocked = false,
            hasMindfulDelay = true,
            mindfulDelaySeconds = 10,
        )
        coEvery { blockingRepository.isAppCurrentlyBlocked(any()) } returns false
        coEvery { blockingRepository.getAppBlockingConfig(testApp.packageName) } returns flowOf(config)

        // When: attempting to launch the app
        val result = launchAppUseCase(testApp)

        // Then: returns MindfulDelay with correct duration
        assertThat(result).isInstanceOf(LaunchResult.MindfulDelay::class.java)
        assertThat((result as LaunchResult.MindfulDelay).seconds).isEqualTo(10)
        coVerify(exactly = 0) { appRepository.launchApp(any()) }
    }

    @Test
    fun `bypasses block when bypassBlock is true`() = runTest {
        // Given: app is blocked
        coEvery { blockingRepository.isAppCurrentlyBlocked(testApp.packageName) } returns true

        // When: launching with bypassBlock = true
        val result = launchAppUseCase(testApp, bypassBlock = true)

        // Then: app is launched despite being blocked
        assertThat(result).isEqualTo(LaunchResult.Launched)
        coVerify { appRepository.launchApp(testApp) }
        coVerify(exactly = 0) { blockingRepository.isAppCurrentlyBlocked(any()) }
    }

    @Test
    fun `bypasses mindful delay when bypassBlock is true`() = runTest {
        // Given: app has mindful delay
        val config = AppBlockingConfig(
            packageName = testApp.packageName,
            isBlocked = false,
            hasMindfulDelay = true,
            mindfulDelaySeconds = 15,
        )
        coEvery { blockingRepository.isAppCurrentlyBlocked(any()) } returns false
        coEvery { blockingRepository.getAppBlockingConfig(testApp.packageName) } returns flowOf(config)

        // When: launching with bypassBlock = true
        val result = launchAppUseCase(testApp, bypassBlock = true)

        // Then: app is launched without delay
        assertThat(result).isEqualTo(LaunchResult.Launched)
        coVerify { appRepository.launchApp(testApp) }
    }

    @Test
    fun `checks blocking before mindful delay`() = runTest {
        // Given: app is both blocked AND has mindful delay
        val config = AppBlockingConfig(
            packageName = testApp.packageName,
            isBlocked = true,
            hasMindfulDelay = true,
            mindfulDelaySeconds = 10,
        )
        coEvery { blockingRepository.isAppCurrentlyBlocked(testApp.packageName) } returns true
        coEvery { blockingRepository.getAppBlockingConfig(testApp.packageName) } returns flowOf(config)

        // When: attempting to launch
        val result = launchAppUseCase(testApp)

        // Then: returns Blocked (not MindfulDelay)
        assertThat(result).isEqualTo(LaunchResult.Blocked)
        coVerify(exactly = 0) { appRepository.launchApp(any()) }
    }

    @Test
    fun `launches when config exists but delay is disabled`() = runTest {
        // Given: app has config but mindful delay is disabled
        val config = AppBlockingConfig(
            packageName = testApp.packageName,
            isBlocked = false,
            hasMindfulDelay = false,
            mindfulDelaySeconds = 10, // value exists but disabled
        )
        coEvery { blockingRepository.isAppCurrentlyBlocked(any()) } returns false
        coEvery { blockingRepository.getAppBlockingConfig(testApp.packageName) } returns flowOf(config)

        // When: launching the app
        val result = launchAppUseCase(testApp)

        // Then: app is launched (delay is disabled)
        assertThat(result).isEqualTo(LaunchResult.Launched)
        coVerify { appRepository.launchApp(testApp) }
    }

    @Test
    fun `returns correct delay value for different configurations`() = runTest {
        // Test with 5 seconds
        var config = AppBlockingConfig(
            packageName = testApp.packageName,
            isBlocked = false,
            hasMindfulDelay = true,
            mindfulDelaySeconds = 5,
        )
        coEvery { blockingRepository.isAppCurrentlyBlocked(any()) } returns false
        coEvery { blockingRepository.getAppBlockingConfig(testApp.packageName) } returns flowOf(config)

        var result = launchAppUseCase(testApp) as LaunchResult.MindfulDelay
        assertThat(result.seconds).isEqualTo(5)

        // Test with 30 seconds
        config = config.copy(mindfulDelaySeconds = 30)
        coEvery { blockingRepository.getAppBlockingConfig(testApp.packageName) } returns flowOf(config)

        result = launchAppUseCase(testApp) as LaunchResult.MindfulDelay
        assertThat(result.seconds).isEqualTo(30)
    }
}
