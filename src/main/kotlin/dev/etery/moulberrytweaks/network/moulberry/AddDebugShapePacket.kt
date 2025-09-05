package dev.etery.cartography.minestom.network.moulberry

import dev.etery.cartography.minestom.network.Payload
import dev.etery.moulberrytweaks.network.moulberry.shape.DebugShape
import net.kyori.adventure.key.Key
import net.minestom.server.network.NetworkBuffer
import net.minestom.server.network.NetworkBufferTemplate

data class AddDebugShapePacket(
    val key: Key?,
    val shape: DebugShape<*>,
    val flags: Int,
    val lifetime: Int
) : Payload<AddDebugShapePacket> {
    override val id: String = "debugrender:add"

    override val type: NetworkBuffer.Type<AddDebugShapePacket> =
        NetworkBufferTemplate.template(
            NetworkBuffer.KEY.optional(), AddDebugShapePacket::key,
            DebugShape.CODEC, AddDebugShapePacket::shape,
            NetworkBuffer.VAR_INT, AddDebugShapePacket::flags,
            NetworkBuffer.VAR_INT, AddDebugShapePacket::lifetime,
            ::AddDebugShapePacket
        )
}
