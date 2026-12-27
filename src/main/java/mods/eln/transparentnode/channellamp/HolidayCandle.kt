package mods.eln.transparentnode.channellamp

import mods.eln.misc.Direction
import mods.eln.misc.Obj3D
import mods.eln.misc.UtilsClient
import org.lwjgl.opengl.GL11

class HolidayCandleDescriptor(name: String, obj: Obj3D) :
    ChannelLampDescriptor(name, obj, "xmas", ChannelLampRender::class.java) {
    private val base = obj.getPart("CandleLamp_Cylinder.001")
    private val glass = obj.getPart("Glass_Cylinder.000")
    private val light = obj.getPart("LampOn_Cylinder.002")

    override fun draw(front: Direction, time: Float, powered: Boolean) {
        front.glRotateZnRef()
        GL11.glTranslatef(-0.5f, -0.5f, 0.5f)
        base.draw()
        UtilsClient.disableCulling()
        if (powered) UtilsClient.drawLight(light)
        UtilsClient.enableBlend()
        glass.draw()
        UtilsClient.disableBlend()
        UtilsClient.enableCulling()
    }
}
