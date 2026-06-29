package com.hyperflow.operator.data.repository

import com.hyperflow.operator.data.network.ApiClientProvider
import com.hyperflow.operator.data.network.HyperflowApiService
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import retrofit2.Response
import java.io.IOException

/** Thrown by [BaseRepository.call] when no API client is configured yet (Settings empty). */
class NotConfiguredException : Exception("No Hyperflow server is configured yet")

private val errorJson = Json { ignoreUnknownKeys = true }

/**
 * Base class for every domain repository. Centralizes the "no service
 * configured yet" check, network-failure translation, and HTTP-error-body
 * parsing (api-server's `fail()` helper always returns
 * `{ error, code, correlationId }` — see CommonDto.ApiErrorBody) so every
 * screen gets a consistent, readable error message instead of a raw
 * exception stack.
 */
abstract class BaseRepository(protected val apiClientProvider: ApiClientProvider) {

    protected suspend fun <T> call(block: suspend (HyperflowApiService) -> Response<T>): Result<T> {
        val service = apiClientProvider.service.value
            ?: return Result.failure(NotConfiguredException())
        return try {
            val response = block(service)
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    Result.success(body)
                } else {
                    Result.failure(IOException("Empty response body"))
                }
            } else {
                val raw = response.errorBody()?.string()
                val message = raw?.let {
                    try {
                        val obj = errorJson.parseToJsonElement(it) as? JsonObject
                        (obj?.get("error") as? kotlinx.serialization.json.JsonPrimitive)?.content
                    } catch (e: Exception) {
                        null
                    }
                } ?: "Request failed (HTTP ${response.code()})"
                Result.failure(IOException(message))
            }
        } catch (e: IOException) {
            Result.failure(IOException("Network error — check the server URL and that it's reachable: ${e.message}", e))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
