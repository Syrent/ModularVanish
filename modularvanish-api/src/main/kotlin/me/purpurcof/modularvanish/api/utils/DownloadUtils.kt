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

import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.concurrent.CompletableFuture

object DownloadUtils {

    /**
     * Downloads [url] into [destination] on a worker thread.
     *
     * The file is written to a sibling temp file and moved into place only after a
     * complete transfer, so a failed download never truncates a working jar. I/O
     * errors surface through the returned future instead of the calling thread.
     */
    fun download(url: String, destination: File): CompletableFuture<Boolean> = CompletableFuture.supplyAsync {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.requestMethod = "GET"
        connection.connectTimeout = CONNECT_TIMEOUT_MILLIS
        connection.readTimeout = READ_TIMEOUT_MILLIS

        try {
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                return@supplyAsync false
            }

            destination.parentFile?.mkdirs()
            val tempFile = File(destination.parentFile ?: File("."), "${destination.name}.download")
            try {
                BufferedInputStream(connection.inputStream).use { input ->
                    FileOutputStream(tempFile).use { output -> input.copyTo(output) }
                }
                moveIntoPlace(tempFile, destination)
            } finally {
                tempFile.delete()
            }

            true
        } finally {
            connection.disconnect()
        }
    }

    private fun moveIntoPlace(source: File, destination: File) {
        runCatching {
            Files.move(
                source.toPath(),
                destination.toPath(),
                StandardCopyOption.REPLACE_EXISTING,
                StandardCopyOption.ATOMIC_MOVE,
            )
        }.onFailure {
            Files.move(source.toPath(), destination.toPath(), StandardCopyOption.REPLACE_EXISTING)
        }
    }

    private const val CONNECT_TIMEOUT_MILLIS = 5000
    private const val READ_TIMEOUT_MILLIS = 5000
}
