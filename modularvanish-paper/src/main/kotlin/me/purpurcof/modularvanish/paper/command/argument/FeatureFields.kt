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
package me.purpurcof.modularvanish.paper.command.argument

import me.purpurcof.modularvanish.api.feature.Configurable
import me.purpurcof.modularvanish.api.feature.Feature
import java.lang.reflect.Field

/**
 * Returns the fields of [feature] annotated with [Configurable].
 *
 * Resolving declared fields also resolves their types, which fails for hooks
 * whose optional dependency is not installed (e.g. a field typed by a class
 * extending an API class of a plugin that is absent). Command suggestions run
 * on the server thread, so such features are treated as having no configurable
 * fields instead of letting the linkage error take the server down.
 */
internal fun configurableFields(feature: Feature): List<Field> = runCatching {
    feature::class.java.declaredFields.filter { it.isAnnotationPresent(Configurable::class.java) }
}.getOrDefault(emptyList())
