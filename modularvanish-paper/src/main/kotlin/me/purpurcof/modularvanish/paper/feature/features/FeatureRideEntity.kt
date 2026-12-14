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
package me.purpurcof.modularvanish.paper.feature.features

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import me.purpurcof.modularvanish.api.feature.RegisteredFeature
import me.purpurcof.modularvanish.internal.paper.onEntity
import me.purpurcof.modularvanish.paper.api.ModularVanishPaperAPI.Companion.cachedVanishUser
import me.purpurcof.modularvanish.paper.api.PaperVanishUser.Companion.bukkitAdapt
import me.purpurcof.modularvanish.paper.feature.ListenedFeature
import me.purpurcof.modularvanish.paper.utils.PlayerUtils.sendPrefixComponent
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.player.PlayerInteractEntityEvent

@RegisteredFeature
@Serializable
@SerialName("ride_entity")
class FeatureRideEntity(
    val leaveVehicleWhenOthersEnter: Boolean = true,
    val exitMessage: String = "<red>You have been removed from the vehicle. because someone else entered it.",
) : ListenedFeature() {

    @Transient override val id = "ride_entity"
    override var enabled: Boolean = true

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    private fun removeVanishedPassengerOnEnter(event: PlayerInteractEntityEvent) {
        if (!leaveVehicleWhenOthersEnter) return
        val targetEntity = event.rightClicked
        // Only an attempt to board the vehicle matters. Feeding, naming or leashing
        // it (and a click from a passenger) must not eject vanished players.
        if (event.player.vehicle === targetEntity) return
        val vanishedPassengers = targetEntity.passengers
            .filterIsInstance<Player>()
            .filter { player -> player.uniqueId != event.player.uniqueId }
            .mapNotNull { player -> player.cachedVanishUser() }
            .filter { user -> user.isVanished && isActive(user) }
            .mapNotNull { user -> user.bukkitAdapt().player() }
        for (vanishedPassenger in vanishedPassengers) {
            onEntity(vanishedPassenger) { vanishedPassenger.leaveVehicle() }
            vanishedPassenger.sendPrefixComponent(exitMessage)
        }
    }
}
