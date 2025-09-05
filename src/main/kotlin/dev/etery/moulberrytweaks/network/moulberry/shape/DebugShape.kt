package dev.etery.moulberrytweaks.network.moulberry.shape

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.ShadowColor
import net.kyori.adventure.util.ARGBLike
import net.minestom.server.coordinate.Point
import net.minestom.server.network.NetworkBuffer
import net.minestom.server.network.NetworkBufferTemplate

class DebugShapeType : NetworkBuffer.Type<DebugShape<*>> {
    override fun write(
        buffer: NetworkBuffer?,
        value: DebugShape<*>?
    ) {
        buffer?.write(NetworkBuffer.STRING, value?.id)
        val serializer = value?.type as NetworkBuffer.Type<DebugShape<*>>
        serializer.write(buffer, value)
    }

    override fun read(buffer: NetworkBuffer?): DebugShape<*>? =
        null
}

private fun ARGBLike.value(): Int =
    ShadowColor.shadowColor(this).value()

interface DebugShape<T : DebugShape<T>> {
    val id: String
    val type: NetworkBuffer.Type<T>

    data class Box(
        val center: Point,
        val size: Point,
        val rotation: FloatArray = FloatArray(4) { _ -> 1.0f },
        val faceArgb: Int,
        val lineArgb: Int,
        val thickness: Float
    ) : DebugShape<Box> {
        constructor(
            center: Point,
            size: Point,
            rotation: FloatArray = FloatArray(4) { _ -> 1.0f},
            faceArgb: ARGBLike,
            lineArgb: ARGBLike,
            thickness: Float
        ): this(center, size, rotation, faceArgb.value(), lineArgb.value(), thickness)

        companion object {
            val SERIALIZER : NetworkBuffer.Type<Box> = NetworkBufferTemplate.template(
                NetworkBuffer.VECTOR3D, Box::center,
                NetworkBuffer.VECTOR3D, Box::size,
                NetworkBuffer.QUATERNION, Box::rotation,
                NetworkBuffer.INT, Box::faceArgb,
                NetworkBuffer.INT, Box::lineArgb,
                NetworkBuffer.FLOAT, Box::thickness,
                ::Box
            )
        }
        override val id: String = "box"
        override val type: NetworkBuffer.Type<Box>
            get() = SERIALIZER

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (javaClass != other?.javaClass) return false

            other as Box

            if (faceArgb != other.faceArgb) return false
            if (lineArgb != other.lineArgb) return false
            if (thickness != other.thickness) return false
            if (center != other.center) return false
            if (size != other.size) return false
            if (!rotation.contentEquals(other.rotation)) return false
            if (id != other.id) return false
            if (type != other.type) return false

            return true
        }
        override fun hashCode(): Int {
            var result = faceArgb
            result = 31 * result + lineArgb
            result = 31 * result + thickness.hashCode()
            result = 31 * result + center.hashCode()
            result = 31 * result + size.hashCode()
            result = 31 * result + rotation.contentHashCode()
            result = 31 * result + id.hashCode()
            result = 31 * result + type.hashCode()
            return result
        }
    }

    data class Text(
        val position: Point,
        val text: Component,
        val shadow: Boolean,
        val backgroundColor: Int
    ) : DebugShape<Text> {
        companion object {
            val CODEC = NetworkBufferTemplate.template(
                NetworkBuffer.VECTOR3D, Text::position,
                NetworkBuffer.COMPONENT, Text::text,
                NetworkBuffer.BOOLEAN, Text::shadow,
                NetworkBuffer.INT, Text::backgroundColor,
                ::Text
            )
        }

        override val id: String = "text"
        override val type: NetworkBuffer.Type<Text>
            get() = CODEC
    }

    data class GUI(
        val components: List<Component>,
        val location: Byte,
    ) : DebugShape<GUI> {
        constructor(components: List<Component>, location: Location): this(components, location.byte)

        enum class Location(val byte: Byte) {
            TOP_LEFT(0),
            TOP_RIGHT(1),
            BOTTOM_LEFT(2),
            BOTTOM_RIGHT(3),
            F3_LEFT(4),
            F3_RIGHT(5)
        }

        companion object {
            val SERIALIZER: NetworkBuffer.Type<GUI> = NetworkBufferTemplate.template(
                NetworkBuffer.COMPONENT.list(), GUI::components,
                NetworkBuffer.BYTE, GUI::location,
                ::GUI
            )
        }

        override val id: String = "gui_text"
        override val type: NetworkBuffer.Type<GUI>
            get() = SERIALIZER
    }

    companion object {
        val CODEC: NetworkBuffer.Type<DebugShape<*>> = DebugShapeType()
    }
}