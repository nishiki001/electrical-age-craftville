package mods.eln.transparentnode.channellamp

import mods.eln.ghost.GhostGroup
import mods.eln.misc.Direction
import mods.eln.misc.Obj3D
import mods.eln.misc.UtilsClient
import org.lwjgl.opengl.GL11

class StreetLightWallDescriptor(name: String, obj: Obj3D) :
    ChannelLampDescriptor(name, obj, "light", ChannelLampRender::class.java) {
    private val fixture = obj.getPart("Structure_StreetLightWall_socket")
    private val lights = arrayOf(obj.getPart("Glass_StreetLightWall_socket.002"), obj.getPart("Light_StreetLightWall_socket.003"))

    init {
        setGhostGroup(GhostGroup().apply { addElement(0, 1, 0) })
    }

    override fun draw(front: Direction, time: Float, powered: Boolean) {
        front.glRotateZnRef()
        GL11.glTranslated(0.0, -0.5, -0.5)
        GL11.glRotated(90.0, 0.0, 0.0, 1.0)
        for (light in lights) if (powered) UtilsClient.drawLight(light) else light.draw()
        fixture.draw()
    }

    override fun mustHaveWall() = true
    override fun mustHaveFloor() = false
}
