package mods.eln.transparentnode.channellamp

import mods.eln.misc.Direction
import mods.eln.misc.Obj3D
import mods.eln.misc.UtilsClient
import org.lwjgl.opengl.GL11

class StringLightsDescriptor(name: String, obj: Obj3D) :
    ChannelLampDescriptor(name, obj, "xmas", ChannelLampRender::class.java) {
    private val base = obj.getPart("Lights_Cube.009")
    private val light = obj.getPart("LightOn_Cube.002")

    override fun draw(front: Direction, time: Float, powered: Boolean) {
        front.glRotateZnRef()
        GL11.glRotatef(180f, 0f, 1f, 0f)
        GL11.glTranslatef(-0.5f, -0.5f, -0.5f)
        base.draw()
        if (powered) UtilsClient.drawLight(light)
    }

    override fun mustHaveWall() = true
    override fun mustHaveFloor() = false
}
