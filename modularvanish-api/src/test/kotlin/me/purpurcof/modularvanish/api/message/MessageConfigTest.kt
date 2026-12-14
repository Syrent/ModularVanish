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
package me.purpurcof.modularvanish.api.message

import kotlinx.serialization.decodeFromString
import me.purpurcof.modularvanish.internal.core.configuration.Config
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class MessageConfigTest {

    @Test
    fun `decodes the messaging transport`() {
        val config = Config.yaml.decodeFromString<MessageConfig>("type: REDIS")

        assertEquals(MessagingTypes.REDIS, config.type)
    }

    @Test
    fun `defaults to WebSocket`() {
        val config = Config.yaml.decodeFromString<MessageConfig>("thread-count: 5")

        assertEquals(MessagingTypes.WEBSOCKET, config.type)
    }

    @Test
    fun `decodes the enabled categories`() {
        val config = Config.yaml.decodeFromString<MessageConfig>(
            """
            category-types:
              - "HEALTH_CHECK"
            """.trimIndent(),
        )

        assertEquals(listOf(MessagingCategoryTypes.HEALTH_CHECK), config.categoryTypes)
    }
}
