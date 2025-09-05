package dev.etery.moulberrytweaks

import dev.etery.moulberrytweaks.command.DebugCommand
import net.minestom.server.MinecraftServer
import net.minestom.server.coordinate.Pos
import net.minestom.server.event.player.AsyncPlayerConfigurationEvent
import net.minestom.server.instance.LightingChunk
import net.minestom.server.instance.block.Block
import net.minestom.server.utils.chunk.ChunkSupplier

fun main() {
    val server = MinecraftServer.init()
    val container = MinecraftServer.getInstanceManager().createInstanceContainer()

    container.setGenerator {
        it.modifier().fillHeight(-64, 40, Block.STONE)
    }
    container.chunkSupplier = ChunkSupplier { instance, x, y ->
        LightingChunk(instance, x, y)
    }

    MinecraftServer.getGlobalEventHandler().addListener(AsyncPlayerConfigurationEvent::class.java) { evt ->
        evt.spawningInstance = container
        evt.player.respawnPoint = Pos(0.0, 45.0, 0.0)
    }

    MinecraftServer.getCommandManager().register(DebugCommand)

    server.start("0.0.0.0", 25565)
}