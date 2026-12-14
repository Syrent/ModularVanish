/*
 * This file is derived from Syrent/SayanVanish (https://github.com/Syrent/SayanVanish),
 * which is licensed under the GNU General Public License v3.0.
 *
 * SayanVanish: Copyright (C) SayanVanish contributors.
 * ModularVanish modifications: Copyright (C) the ModularVanish project.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY;
 * without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License along with this program.
 * If not, see <https://www.gnu.org/licenses/>.
 */
package me.purpurcof.modularvanish.api.utils

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.CompletableFuture

object HangarUtils {
    private val gson = Gson()

    fun getLatestRelease(): CompletableFuture<VersionInfo> = get("https://hangar.papermc.io/api/v1/projects/modularvanish/latestrelease")

    fun getLatestSnapshot(): CompletableFuture<VersionInfo> = get("https://hangar.papermc.io/api/v1/projects/modularvanish/latest?channel=Snapshot")

    private fun get(urlString: String): CompletableFuture<VersionInfo> {
        val future = CompletableFuture<VersionInfo>()

        CompletableFuture.runAsync {
            try {
                // latestrelease answers with a plain version string, so a missing
                // body is an error and must not turn into a request for ".../null".
                val version = request(urlString, "text/plain").use { it.readLine() }
                    ?.takeIf { it.isNotBlank() }
                    ?: throw IOException("Hangar returned no version for $urlString")

                val versionUrl = "$HANGAR_API_URL/$version"
                val versionInfo = request(versionUrl, "application/json").use { reader ->
                    gson.fromJson(reader, VersionInfo::class.java)
                        ?: throw IOException("Hangar returned no payload for $versionUrl")
                }

                future.complete(versionInfo)
            } catch (exception: Exception) {
                // Without this, an HTTP error kept the future pending forever and
                // the update check silently stopped.
                future.completeExceptionally(exception)
            }
        }

        return future
    }

    private fun request(urlString: String, accept: String): BufferedReader {
        val connection = URL(urlString).openConnection() as HttpURLConnection
        connection.requestMethod = "GET"
        connection.connectTimeout = TIMEOUT_MILLIS
        connection.readTimeout = TIMEOUT_MILLIS
        connection.setRequestProperty("User-Agent", USER_AGENT)
        connection.setRequestProperty("Accept", accept)

        val responseCode = connection.responseCode
        if (responseCode !in 200..299) {
            connection.disconnect()
            throw IOException("Hangar request to $urlString failed with HTTP $responseCode")
        }

        return BufferedReader(InputStreamReader(connection.inputStream))
    }

    private const val HANGAR_API_URL = "https://hangar.papermc.io/api/v1/projects/modularvanish/versions"
    private const val USER_AGENT: String = "Mozilla/5.0"
    private const val TIMEOUT_MILLIS = 5000
}

data class VersionInfo(
    val name: String,
    val description: String,
    val downloads: Downloads,
)

data class Downloads(
    @SerializedName("PAPER") val PAPER: PlatformInfo?,
    @SerializedName("WATERFALL") val WATERFALL: PlatformInfo?,
    @SerializedName("VELOCITY") val VELOCITY: PlatformInfo?,
)

data class PlatformInfo(
    val externalUrl: String?,
    @SerializedName("downloadUrl") val downloadUrl: String?,
) {
    fun downloadUrl(): String = externalUrl ?: downloadUrl ?: ""
}
