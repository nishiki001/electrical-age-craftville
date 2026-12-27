package mods.eln.transparentnode.channellamp

import mods.eln.ghost.GhostGroup
import mods.eln.misc.Direction
import mods.eln.misc.Obj3D
import mods.eln.misc.UtilsClient
import org.lwjgl.opengl.GL11

class ChristmasTreeDescriptor(name: String, obj: Obj3D) :
    ChannelLampDescriptor(name, obj, "xmas", ChannelLampRender::class.java) {
    private val star = obj.getPart("StarOn_Star.002")
    private val strings = arrayOf(obj.getPart("Strip1_Star.000"), obj.getPart("Strip2_Star.001"))
    private val tree = obj.getPart("Tree_Cone.006")

    init {
        setGhostGroup(GhostGroup().apply {
            addRectangle(0, 2, 0, 1, -1, 1)
            addElement(1, 2, 0)
            addElement(1, 3, 0)
            removeElement(0, 0, 0)
        })
    }

    override fun draw(front: Direction, time: Float, powered: Boolean) {
        front.glRotateZnRef()
        GL11.glTranslatef(0.5f, -0.5f, 0.5f)
        strings.forEachIndexed { i, string ->
            if (powered && time.toInt() == i) UtilsClient.drawLight(string) else string.draw()
        }
        if (powered) UtilsClient.drawLight(star) else star.draw()
        tree.draw()
    }
}
