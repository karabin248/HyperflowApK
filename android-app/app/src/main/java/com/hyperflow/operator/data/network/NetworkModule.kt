package com.hyperflow.operator.data.network

import com.hyperflow.operator.data.repository.ConnectionSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

private val json = Json {
    ignoreUnknownKeys = true
    isLenient = true
    coerceInputValues = true
    explicitNulls = false
}

/**
 * Holds the current [HyperflowApiService] and rebuilds it whenever the
 * configured base URL changes (Retrofit's base URL is fixed per instance).
 * Token changes alone don't require a rebuild — AuthInterceptor reads the
 * latest token from [currentToken] on every request.
 *
 * This is a small hand-rolled service locator rather than a DI framework
 * (Hilt/Koin) — kept deliberately simple for an app this size and to avoid
 * an annotation-processor/version matrix that can't be verified by an actual
 * build in the environment this project was authored in (see README.md).
 */
class ApiClientProvider(
    private val settingsFlow: Flow<ConnectionSettings>,
    scope: CoroutineScope,
) {
    @Volatile private var currentToken: String = ""
    @Volatile private var currentBaseUrl: String = ""

    private val _service = MutableStateFlow<HyperflowApiService?>(null)
    val service: StateFlow<HyperflowApiService?> = _service

    private val _connectionState = MutableStateFlow(ConnectionState.UNCONFIGURED)
    val connectionState: StateFlow<ConnectionState> = _connectionState

    init {
        settingsFlow
            .onEach { settings ->
                currentToken = settings.apiToken
                if (settings.baseUrl != currentBaseUrl || _service.value == null) {
                    currentBaseUrl = settings.baseUrl
                    _service.value = buildService(settings.baseUrl)
                }
                _connectionState.value = if (settings.isConfigured) {
                    if (settings.apiToken.isBlank()) ConnectionState.NO_TOKEN else ConnectionState.CONFIGURED
                } else {
                    ConnectionState.UNCONFIGURED
                }
            }
            .launchIn(scope)
    }

    private fun buildService(baseUrl: String): HyperflowApiService? {
        return try {
            val client = OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .addInterceptor(AuthInterceptor { currentToken })
                .addInterceptor(
                    HttpLoggingInterceptor().apply {
                        level = HttpLoggingInterceptor.Level.BASIC
                    },
                )
                .build()

            Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(client)
                .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                .build()
                .create(HyperflowApiService::class.java)
        } catch (e: IllegalArgumentException) {
            // Malformed base URL (e.g. missing scheme) — surface as
            // "no service available" rather than crashing the app.
            null
        }
    }
}

enum class ConnectionState { UNCONFIGURED, NO_TOKEN, CONFIGURED }
