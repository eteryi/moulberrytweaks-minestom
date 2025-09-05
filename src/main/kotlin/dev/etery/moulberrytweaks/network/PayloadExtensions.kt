package dev.etery.cartography.minestom.network

import net.minestom.server.network.NetworkBuffer
import net.minestom.server.network.packet.server.common.PluginMessagePacket

fun Payload<*>.write() : PluginMessagePacket {
    val buf = NetworkBuffer.resizableBuffer()
    val serializer = (this.type) as NetworkBuffer.Type<Payload<*>>
    buf.write(serializer, this)

    val data = ByteArray(buf.writeIndex().toInt())
    buf.copyTo(0, data, 0, data.size.toLong())

    return (PluginMessagePacket(this.id, data))
}