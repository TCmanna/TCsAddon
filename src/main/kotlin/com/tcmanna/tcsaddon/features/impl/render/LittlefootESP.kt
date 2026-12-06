package com.tcmanna.tcsaddon.features.impl.render

import com.odtheking.odin.clickgui.settings.impl.ColorSetting
import com.odtheking.odin.events.RenderExtractEvent
import com.odtheking.odin.events.TickEvent
import com.odtheking.odin.events.core.on
import com.odtheking.odin.features.Module
import com.odtheking.odin.utils.Colors
import com.odtheking.odin.utils.addVec
import com.odtheking.odin.utils.render.BoxStyle
import com.odtheking.odin.utils.render.drawStyledBox
import com.odtheking.odin.utils.render.drawTracer
import com.odtheking.odin.utils.renderBoundingBox
import com.odtheking.odin.utils.renderPos
import com.odtheking.odin.utils.skyblock.Island
import com.odtheking.odin.utils.skyblock.LocationUtils
import com.tcmanna.tcsaddon.utils.Utils.getEntityTextureString
import net.minecraft.world.entity.player.Player

object LittlefootESP: Module(
    name = "Littlefoot ESP",
    description = "ESP for Mineshaft mob Littlefoot."
) {
    private val color by ColorSetting("color", Colors.MINECRAFT_GOLD, false, "")

    const val SKIN = "f2b33640bfb71557e0e1d852287263ceafc9bec205301acf046b7c29fe8cb37b"
    val littlefootList = ArrayList<Player>()

    init {
        on<TickEvent.End> {
            if (LocationUtils.currentArea != Island.Mineshaft) return@on

            val level = mc.level?: return@on
            val player = mc.player?: return@on

            littlefootList.clear()

            val filter = level.players().filter {
                it.getEntityTextureString()?.contains(SKIN) == true
            }

            littlefootList.addAll(filter)
        }

        on<RenderExtractEvent> {
            if (LocationUtils.currentArea != Island.Mineshaft) return@on
            if (littlefootList.isEmpty()) return@on

            littlefootList.forEach {
                drawStyledBox(it.renderBoundingBox, color, BoxStyle.FILLED_OUTLINE, false)
                drawTracer(it.renderPos.addVec(y = it.bbHeight.toDouble() / 2), color, false)
            }
        }
    }


}