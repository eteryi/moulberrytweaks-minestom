package dev.etery.cartography.minestom.network.moulberry

import dev.etery.cartography.minestom.network.Payload
import net.kyori.adventure.key.Key
import net.minestom.server.network.NetworkBuffer
import net.minestom.server.network.NetworkBufferTemplate

data class RemoveDebugShapePacket(val key: Key) : Payload<RemoveDebugShapePacket> {
    override val id: String = "debugrender:remove"
    override val type: NetworkBuffer.Type<RemoveDebugShapePacket> =
        NetworkBufferTemplate.template(
            NetworkBuffer.KEY, RemoveDebugShapePacket::key,
            ::RemoveDebugShapePacket
        )
}