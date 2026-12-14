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
package me.purpurcof.modularvanish.velocity.utils

import me.purpurcof.modularvanish.api.Platform
import me.purpurcof.modularvanish.api.VanishAPI
import me.purpurcof.modularvanish.api.feature.Features
import me.purpurcof.modularvanish.api.health.HealthReport
import me.purpurcof.modularvanish.api.health.HealthService
import me.purpurcof.modularvanish.api.storage.DatabaseType
import me.purpurcof.modularvanish.api.storage.StorageConfig
import me.purpurcof.modularvanish.internal.velocity.VelocityRuntime

object HealthUtils {

    fun getHealthReport(): HealthReport {
        val features = Features.features()
        val vanished = VanishAPI.get().getCacheService().getVanishUsers().values.count { user -> user.isVanished && user.isOnline }
        val databaseTypes = VanishAPI.get().getDatabase().types
        val usesSql = DatabaseType.SQL in databaseTypes

        return HealthReport(
            serverId = Platform.get().serverId,
            platform = "Velocity",
            pluginVersion = VelocityRuntime.container.description.version.orElse("unknown"),
            serverVersion = VelocityRuntime.server.version.version,
            onlinePlayers = VelocityRuntime.server.playerCount,
            vanishedPlayers = vanished,
            // Hooks whose plugin is missing are enabled but not active; counting
            // them as enabled made every setup report a healthy 9/9.
            featuresEnabled = features.count { feature -> feature.isActive() },
            featuresTotal = features.size,
            database = databaseTypes.sortedBy { it.name }.joinToString("+") { it.name }.ifEmpty { "unknown" },
            sqlMethod = if (usesSql) StorageConfig.get().sql.method.name else "",
            proxyMode = true,
            messaging = HealthService.messagingStatus(),
            uptimeMillis = HealthService.uptimeMillis(),
            createdAt = System.currentTimeMillis(),
        )
    }
}
