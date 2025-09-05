package dev.etery.cartography.minestom.network

import net.minestom.server.network.NetworkBuffer

interface Payload<T : Payload<T>> {
    val id: String
    val type: NetworkBuffer.Type<T>
}