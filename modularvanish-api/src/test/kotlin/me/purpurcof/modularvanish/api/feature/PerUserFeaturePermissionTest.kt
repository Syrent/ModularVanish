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
package me.purpurcof.modularvanish.api.feature

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test

class PerUserFeaturePermissionTest {

    @Test
    fun `per-user feature toggles use their own namespace`() {
        assertEquals(
            "modularvanish-peruser.disable.prevent_chat",
            Feature.perUserDisablePermission("prevent_chat"),
        )
    }

    @Test
    fun `the plugin wildcard does not grant per-user feature toggles`() {
        for (id in listOf("prevent_chat", "state", "level", "register_permissions")) {
            val node = Feature.perUserDisablePermission(id)

            assertFalse(node.startsWith("modularvanish."), "`modularvanish.*` must not grant `$node`")
        }
    }
}
