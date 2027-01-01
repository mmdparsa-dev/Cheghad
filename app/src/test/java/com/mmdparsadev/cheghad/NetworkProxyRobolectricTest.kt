package com.mmdparsadev.cheghad

import android.app.Application
import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.mmdparsadev.cheghad.data.api.NetworkProxyManager
import com.mmdparsadev.cheghad.data.api.ProxyAwareOkHttpClient
import com.mmdparsadev.cheghad.data.api.ProxyConfig
import com.mmdparsadev.cheghad.data.api.ProxyProtocol
import com.mmdparsadev.cheghad.data.repository.SettingsRepository
import com.mmdparsadev.cheghad.ui.settings.ProxySettingsCard
import com.mmdparsadev.cheghad.ui.theme.MyApplicationTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.net.InetSocketAddress
import java.net.Proxy

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = Application::class)
class NetworkProxyRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var appContext: Context

    @Before
    fun setUp() {
        appContext = ApplicationProvider.getApplicationContext()
        NetworkProxyManager.resetForTests()
    }

    @After
    fun tearDown() {
        NetworkProxyManager.resetForTests()
    }

    @Test
    fun toJavaProxy_usesUnresolvedAddressForSocks5AndHttp() {
        val disabled = ProxyConfig(enabled = false, type = ProxyProtocol.SOCKS5, host = "127.0.0.1", port = 9050)
        assertEquals(Proxy.NO_PROXY, disabled.toJavaProxy())

        val socksProxy = ProxyConfig(
            enabled = true,
            type = ProxyProtocol.SOCKS5,
            host = "example.onion",
            port = 9050
        ).toJavaProxy()
        assertEquals(Proxy.Type.SOCKS, socksProxy.type())
        val socksAddress = socksProxy.address() as InetSocketAddress
        assertTrue(socksAddress.isUnresolved)
        assertEquals("example.onion", socksAddress.hostString)
        assertEquals(9050, socksAddress.port)

        val httpProxy = ProxyConfig(
            enabled = true,
            type = ProxyProtocol.HTTP,
            host = "127.0.0.1",
            port = 8080
        ).toJavaProxy()
        assertEquals(Proxy.Type.HTTP, httpProxy.type())
        val httpAddress = httpProxy.address() as InetSocketAddress
        assertTrue(httpAddress.isUnresolved)
        assertEquals(8080, httpAddress.port)
    }

    @Test
    fun isValidAndActive_rejectsBlankHostAndOutOfRangePorts() {
        assertFalse(ProxyConfig(enabled = true, host = "   ", port = 9050).isValidAndActive)
        assertFalse(ProxyConfig(enabled = true, host = "127.0.0.1", port = 0).isValidAndActive)
        assertFalse(ProxyConfig(enabled = true, host = "127.0.0.1", port = 70000).isValidAndActive)
        assertTrue(ProxyConfig(enabled = true, host = "127.0.0.1", port = 9050).isValidAndActive)
    }

    @Test
    fun proxyAwareOkHttpClient_rebuildsClientWhenConfigChanges() {
        val wrapper = ProxyAwareOkHttpClient(connectTimeoutSeconds = 5, readTimeoutSeconds = 5)
        val initialClient = wrapper.get()
        assertEquals(Proxy.NO_PROXY, initialClient.proxy)

        NetworkProxyManager.updateConfig(
            ProxyConfig(enabled = true, type = ProxyProtocol.SOCKS5, host = "127.0.0.1", port = 9050)
        )
        val proxiedClient = wrapper.get()
        assertNotSame(initialClient, proxiedClient)
        assertEquals(Proxy.Type.SOCKS, proxiedClient.proxy?.type())
    }

    @Test
    fun settingsRepository_persistsAndRestoresProxyConfig() = runBlocking {
        val repository = SettingsRepository(appContext)
        val saved = ProxyConfig(
            enabled = true,
            type = ProxyProtocol.HTTP,
            host = "10.0.0.2",
            port = 8118,
            username = "alice",
            password = "secret"
        )
        repository.updateProxyConfig(saved)

        val loaded = repository.settingsFlow.first().proxyConfig
        assertEquals(saved, loaded)

        NetworkProxyManager.resetForTests()
        NetworkProxyManager.ensureInitialized(appContext)
        assertEquals(saved, NetworkProxyManager.currentConfig)
    }

    @Test
    fun proxySettingsCard_togglesOptionsAndSavesProtocol() {
        var currentConfig by mutableStateOf(ProxyConfig())

        composeTestRule.setContent {
            MyApplicationTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    ProxySettingsCard(
                        config = currentConfig,
                        onConfigChanged = { currentConfig = it },
                        digitType = "en"
                    )
                }
            }
        }

        val enableLabel = appContext.getString(R.string.settings_proxy_enable)
        val httpLabel = appContext.getString(R.string.settings_proxy_http)
        val saveLabel = appContext.getString(R.string.settings_proxy_save)

        composeTestRule.onAllNodesWithText(saveLabel).assertCountEquals(0)
        composeTestRule.onNodeWithText(enableLabel).performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertTrue(currentConfig.enabled)

        composeTestRule.onNodeWithText(httpLabel).performScrollTo().performClick()
        composeTestRule.onNodeWithText(saveLabel).performScrollTo().performClick()
        composeTestRule.waitForIdle()

        assertEquals(ProxyProtocol.HTTP, currentConfig.type)
        assertTrue(currentConfig.enabled)
        composeTestRule.onNodeWithText(appContext.getString(R.string.settings_proxy_test))
            .assertIsDisplayed()
    }
}
