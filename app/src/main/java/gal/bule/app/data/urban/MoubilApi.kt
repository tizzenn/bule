package gal.bule.app.data.urban

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

enum class MoubilResource(val path: String) {
    LINES("/api/v1/lineas"),
    STOPS("/api/v1/paradas"),
    HOLIDAYS("/api/v1/festivos")
}

sealed interface MoubilResponse {
    data class Success(val resource: MoubilResource, val body: String) : MoubilResponse
    data class HttpError(val statusCode: Int, val detail: String) : MoubilResponse
    data class NetworkError(val detail: String) : MoubilResponse
}

/**
 * Thin transport layer for the Ourense mOUbil endpoints observed during
 * application analysis. The API host and any authorized authentication
 * headers must be supplied by the app configuration; no credentials are
 * embedded in the repository or source code.
 *
 * A 401/403 is returned to the caller. This client never attempts to bypass
 * authentication or discover private credentials.
 */
class MoubilApi(
    private val baseUrl: String,
    private val authorizedHeaders: Map<String, String> = emptyMap(),
    private val connectTimeoutMs: Int = 10_000,
    private val readTimeoutMs: Int = 15_000
) {
    suspend fun fetch(resource: MoubilResource): MoubilResponse = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            val normalizedBase = baseUrl.trimEnd('/')
            connection = (URL(normalizedBase + resource.path).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = connectTimeoutMs
                readTimeout = readTimeoutMs
                setRequestProperty("Accept", "application/json")
                authorizedHeaders.forEach { (name, value) ->
                    if (name.isNotBlank() && value.isNotBlank()) setRequestProperty(name, value)
                }
            }

            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()

            if (status in 200..299) {
                MoubilResponse.Success(resource, body)
            } else {
                MoubilResponse.HttpError(status, body.take(500))
            }
        } catch (exception: Exception) {
            MoubilResponse.NetworkError(exception.message ?: exception::class.java.simpleName)
        } finally {
            connection?.disconnect()
        }
    }
}
