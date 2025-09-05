package dev.etery.moulberrytweaks.command

import dev.etery.cartography.minestom.network.moulberry.AddDebugShapePacket
import dev.etery.cartography.minestom.network.write
import dev.etery.moulberrytweaks.network.moulberry.shape.DebugShape
import net.kyori.adventure.text.format.TextColor
import net.minestom.server.color.AlphaColor
import net.minestom.server.command.builder.Command
import net.minestom.server.command.builder.arguments.ArgumentType
import net.minestom.server.entity.Player
import kotlin.random.Random

object DebugCommand : Command("shape") {
    fun randomColor(): TextColor {
        val color = TextColor.color(
            Random.nextInt(0, 255),
            Random.nextInt(0, 255),
            Random.nextInt(0, 255)
        )
        return color
    }

    init {
        val add = ArgumentType.Literal("add")

        val box = ArgumentType.Literal("box")
        val text = ArgumentType.Literal("text")
        val gui = ArgumentType.Literal("gui")

        val positionArg = ArgumentType.RelativeVec3("position")
        val textArgument = ArgumentType.Component("component")
        val fromArg = ArgumentType.RelativeVec3("from")
        val toArg = ArgumentType.RelativeVec3("to")
        val screenPositionArg = ArgumentType.Enum("screen_position", DebugShape.GUI.Location::class.java)

        addSyntax({ sender, ctx ->
            if (sender !is Player) return@addSyntax

            val from = ctx.get(fromArg).from(sender)
            val to = ctx.get(toArg).from(sender)

            val a = from.min(to)
            val b = from.max(to)

            val center = b.add(a).mul(0.5)
            val size = b.sub(a).abs()
            val color = randomColor()

            val box = DebugShape.Box(
                center = center,
                faceArgb = AlphaColor(80, color),
                lineArgb = AlphaColor(255, color),
                size = size,
                rotation = FloatArray(4) { i -> if (i == 3) 1f else 0f},
                thickness = 2.0f
            )

            sender.sendMessage("Created a box from $from to $to")
            sender.sendPacket(AddDebugShapePacket(
                null,
                box,
                0,
                0
            ).write())
        }, add, box, fromArg, toArg)
        addSyntax({ sender, ctx ->
            if (sender !is Player) return@addSyntax

            val pos = ctx.get(positionArg).from(sender)
            val component = ctx.get(textArgument)

            val textShape = DebugShape.Text(
                position = pos,
                text = component,
                shadow = true,
                backgroundColor = 0,
            )

            sender.sendPacket(AddDebugShapePacket(
                null,
                textShape,
                0,
                0
            ).write())

            sender.sendMessage("Created a text debug shape at $pos")
        }, add, text, positionArg, textArgument)

        addSyntax({ sender, ctx ->
            if (sender !is Player) return@addSyntax

            val text = ctx.get(textArgument)
            val screenPosition = ctx.get(screenPositionArg)

            sender.sendPacket(AddDebugShapePacket(
                null,
                DebugShape.GUI(
                    listOf(text),
                    screenPosition
                ),
                0,
                0
            ).write())

            sender.sendMessage("rendered a gui debug shape at $screenPosition")
        }, add, gui, textArgument, screenPositionArg)
    }
}