package com.mmdparsadev.cheghad.data.api

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Credentials
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.Authenticator
import java.net.InetSocketAddress
import java.net.PasswordAuthentication
import java.net.Proxy
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong

enum class ProxyProtocol(val id: String, val javaType: Proxy.Type) {
    SOCKS5("socks5", Proxy.Type.SOCKS),
    HTTP("http", Proxy.Type.HTTP);

    companion object {
        fun fromId(id: String?): ProxyProtocol =
            entries.find { it.id.equals(id, ignoreCase = true) } ?: SOCKS5
    }
}

data class ProxyConfig(
    val enabled: Boolean = false,
    val type: ProxyProtocol = ProxyProtocol.SOCKS5,
    val host: String = DEFAULT_HOST,
    val port: Int = DEFAULT_PORT,
    val username: String = "",
    val password: String = ""
) {
    val trimmedHost: String
        get() = host.trim()

    val isValidAndActive: Boolean
        get() = enabled && trimmedHost.isNotEmpty() && port in 1..65535

    fun toJavaProxy(): Proxy {
        if (!isValidAndActive) return Proxy.NO_PROXY
        // createUnresolved keeps DNS resolution on the proxy side to avoid local DNS leaks (Tor/Orbot).
        val address = InetSocketAddress.createUnresolved(trimmedHost, port)
        return Proxy(type.javaType, address)
    }

    companion object {
        const val DEFAULT_HOST = "127.0.0.1"
        const val DEFAULT_PORT = 9050
    }
}

sealed interface ProxyTestResult {
    data class Success(val latencyMs: Long, val statusCode: Int) : ProxyTestResult
    data object InvalidConfig : ProxyTestResult
    data class Failure(val message: String) : ProxyTestResult
}

object NetworkProxyManager {
    private const val PREFS_NAME = "proxy_config_prefs"
    private const val KEY_ENABLED = "proxy_enabled"
    private const val KEY_TYPE = "proxy_type"
    private const val KEY_HOST = "proxy_host"
    private const val KEY_PORT = "proxy_port"
    private const val KEY_USERNAME = "proxy_username"
    private const val KEY_PASSWORD = "proxy_password"
    private const val DEFAULT_TEST_URL = "https://call.tgju.org/ajax.json"

    @Volatile
    private var initializedFromPrefs = false

    @Volatile
    var currentConfig: ProxyConfig = ProxyConfig()
        private set

    private val configVersion = AtomicLong(0L)
    val version: Long
        get() = configVersion.get()

    @Volatile
    private var installedSocksAuth: ProxyConfig? = null

    fun ensureInitialized(context: Context) {
        if (initializedFromPrefs) return
        synchronized(this) {
            if (initializedFromPrefs) return
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val loaded = ProxyConfig(
                enabled = prefs.getBoolean(KEY_ENABLED, false),
                type = ProxyProtocol.fromId(prefs.getString(KEY_TYPE, ProxyProtocol.SOCKS5.id)),
                host = prefs.getString(KEY_HOST, ProxyConfig.DEFAULT_HOST) ?: ProxyConfig.DEFAULT_HOST,
                port = prefs.getInt(KEY_PORT, ProxyConfig.DEFAULT_PORT),
                username = prefs.getString(KEY_USERNAME, "") ?: "",
                password = prefs.getString(KEY_PASSWORD, "") ?: ""
            )
            applyConfigInternal(loaded)
            initializedFromPrefs = true
        }
    }

    fun updateConfig(config: ProxyConfig, context: Context? = null) {
        synchronized(this) {
            context?.applicationContext?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)?.edit {
                putBoolean(KEY_ENABLED, config.enabled)
                putString(KEY_TYPE, config.type.id)
                putString(KEY_HOST, config.trimmedHost)
                putInt(KEY_PORT, config.port)
                putString(KEY_USERNAME, config.username)
                putString(KEY_PASSWORD, config.password)
            }
            initializedFromPrefs = context != null || initializedFromPrefs
            if (config != currentConfig) {
                applyConfigInternal(config)
            }
        }
    }

    internal fun resetForTests() {
        synchronized(this) {
            initializedFromPrefs = false
            applyConfigInternal(ProxyConfig())
        }
    }

    private fun applyConfigInternal(config: ProxyConfig) {
        currentConfig = config
        syncSocksAuthenticator(config)
        configVersion.incrementAndGet()
    }

    private fun syncSocksAuthenticator(config: ProxyConfig) {
        val needsSocksAuth =
            config.isValidAndActive &&
                config.type == ProxyProtocol.SOCKS5 &&
                config.username.isNotBlank()
        if (needsSocksAuth) {
            installedSocksAuth = config
            Authenticator.setDefault(object : Authenticator() {
                override fun getPasswordAuthentication(): PasswordAuthentication? {
                    val active = installedSocksAuth ?: return null
                    if (requestorType != RequestorType.PROXY) return null
                    val matchesHost =
                        requestingHost.equals(active.trimmedHost, ignoreCase = true) ||
                            requestingHost.isNullOrEmpty()
                    val matchesPort = requestingPort == active.port || requestingPort <= 0
                    return if (matchesHost && matchesPort) {
                        PasswordAuthentication(active.username, active.password.toCharArray())
                    } else {
                        null
                    }
                }
            })
        } else if (installedSocksAuth != null) {
            installedSocksAuth = null
            Authenticator.setDefault(null)
        }
    }

    fun buildClient(
        connectTimeoutSeconds: Long,
        readTimeoutSeconds: Long,
        followRedirects: Boolean = true,
        config: ProxyConfig = currentConfig
    ): OkHttpClient {
        val builder = OkHttpClient.Builder()
            .connectTimeout(connectTimeoutSeconds, TimeUnit.SECONDS)
            .readTimeout(readTimeoutSeconds, TimeUnit.SECONDS)
            .followRedirects(followRedirects)
            .proxy(config.toJavaProxy())

        if (config.isValidAndActive &&
            config.type == ProxyProtocol.HTTP &&
            config.username.isNotBlank()
        ) {
            val credential = Credentials.basic(config.username, config.password)
            builder.proxyAuthenticator { _, response ->
                // Stop retrying if the proxy already rejected our credentials once.
                if (response.request.header("Proxy-Authorization") != null) {
                    null
                } else {
                    response.request.newBuilder()
                        .header("Proxy-Authorization", credential)
                        .build()
                }
            }
        }

        return builder.build()
    }

    suspend fun testConnection(
        config: ProxyConfig,
        targetUrl: String = DEFAULT_TEST_URL
    ): ProxyTestResult = withContext(Dispatchers.IO) {
        if (config.trimmedHost.isEmpty() || config.port !in 1..65535) {
            return@withContext ProxyTestResult.InvalidConfig
        }
        val activeTestConfig = config.copy(enabled = true)
        val previousAuth = installedSocksAuth
        val shouldTemporarilySetSocksAuth =
            activeTestConfig.type == ProxyProtocol.SOCKS5 && activeTestConfig.username.isNotBlank()
        if (shouldTemporarilySetSocksAuth) {
            syncSocksAuthenticator(activeTestConfig)
        }
        val testClient = buildClient(
            connectTimeoutSeconds = 10,
            readTimeoutSeconds = 10,
            config = activeTestConfig
        )
        try {
            val request = Request.Builder()
                .url(targetUrl)
                .header(
                    "User-Agent",
                    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
                )
                .head()
                .build()
            val startNs = System.nanoTime()
            testClient.newCall(request).execute().use { response ->
                val latencyMs = ((System.nanoTime() - startNs) / 1_000_000L).coerceAtLeast(1L)
                when {
                    response.code == 407 -> ProxyTestResult.Failure("Proxy authentication failed (HTTP 407)")
                    response.code in 502..504 -> ProxyTestResult.Failure("Proxy gateway error (HTTP ${response.code})")
                    else -> ProxyTestResult.Success(latencyMs = latencyMs, statusCode = response.code)
                }
            }
        } catch (e: Exception) {
            ProxyTestResult.Failure(e.message ?: e.javaClass.simpleName)
        } finally {
            testClient.connectionPool.evictAll()
            if (shouldTemporarilySetSocksAuth) {
                syncSocksAuthenticator(previousAuth ?: ProxyConfig())
            }
        }
    }
}

class ProxyAwareOkHttpClient(
    private val connectTimeoutSeconds: Long,
    private val readTimeoutSeconds: Long,
    private val followRedirects: Boolean = true
) {
    @Volatile
    private var cachedVersion: Long = -1L

    @Volatile
    private var cachedClient: OkHttpClient? = null

    fun get(): OkHttpClient {
        val currentVer = NetworkProxyManager.version
        val existing = cachedClient
        if (existing != null && cachedVersion == currentVer) {
            return existing
        }
        synchronized(this) {
            val refreshedVer = NetworkProxyManager.version
            val refreshedExisting = cachedClient
            if (refreshedExisting != null && cachedVersion == refreshedVer) {
                return refreshedExisting
            }
            val newClient = NetworkProxyManager.buildClient(
                connectTimeoutSeconds = connectTimeoutSeconds,
                readTimeoutSeconds = readTimeoutSeconds,
                followRedirects = followRedirects
            )
            // Evict pooled connections immediately so subsequent calls route through the new proxy.
            refreshedExisting?.connectionPool?.evictAll()
            cachedClient = newClient
            cachedVersion = refreshedVer
            return newClient
        }
    }
}
