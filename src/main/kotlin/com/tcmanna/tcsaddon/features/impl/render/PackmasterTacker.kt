package com.tcmanna.tcsaddon.features.impl.render

import com.odtheking.odin.clickgui.settings.impl.BooleanSetting
import com.odtheking.odin.clickgui.settings.impl.ColorSetting
import com.odtheking.odin.clickgui.settings.impl.NumberSetting
import com.odtheking.odin.events.RenderExtractEvent
import com.odtheking.odin.events.TickEvent
import com.odtheking.odin.events.core.on
import com.odtheking.odin.features.Module
import com.odtheking.odin.utils.Color
import com.odtheking.odin.utils.Color.Companion.withAlpha
import com.odtheking.odin.utils.render.BoxStyle
import com.odtheking.odin.utils.render.drawStyledBox
import com.odtheking.odin.utils.render.drawTracer
import com.odtheking.odin.utils.renderBoundingBox
import net.minecraft.core.component.DataComponents
import net.minecraft.world.entity.animal.wolf.Wolf
import net.minecraft.world.entity.decoration.ArmorStand
import net.minecraft.world.phys.AABB
import net.minecraft.world.scores.DisplaySlot

object PackmasterTacker : Module(
    name = "Packmaster Tacker",
    description = "Tracks Sven boss and its hidden wolf"
) {
    val color by ColorSetting("Color", Color("FFFFFF55"), true, "")
    val tracer by BooleanSetting("Tracer", true, "")

    private var wolfBoss: Wolf? = null


    init {
        on<RenderExtractEvent> {
            val wolf = wolfBoss ?: return@on

            if (wolf.isAlive) {
                if (tracer) drawTracer(wolf.renderBoundingBox.center, color.withAlpha(1f, true), false)
                drawStyledBox(wolf.renderBoundingBox, color, BoxStyle.FILLED_OUTLINE, false)
            }
        }

        on<TickEvent.End> {
            tick()
        }
    }

    private fun tick() {
        val level = mc.level ?: return reset()
        val player = mc.player ?: return reset()

        if (!isSvenFight()) {
            reset()
            return
        }

        wolfBoss = findBoss()
    }

    private fun isSvenFight(): Boolean {
        val scoreboard = mc.level?.scoreboard ?: return false

        val objective = scoreboard.getDisplayObjective(
            DisplaySlot.SIDEBAR
        ) ?: return false

        return scoreboard.listPlayerScores(objective).any { entry ->
            val owner = entry.owner()
            val team = scoreboard.getPlayersTeam(owner)

            val line = buildString {
                append(team?.playerPrefix?.string.orEmpty())
                append(owner)
                append(team?.playerSuffix?.string.orEmpty())
            }

            line.contains("Slay the boss!", ignoreCase = true)
        }
    }

    private fun findBoss(): Wolf? {
        val player = mc.player ?: return null
        val level = mc.level ?: return null

        return level.entitiesForRendering().filterIsInstance<Wolf>().filter { wolf ->
            if (!wolf.isAlive || !isSnowy(wolf) || wolf.scale != 1.25f) {
                return@filter false
            }

            hasBossArmorStand(wolf, player.name.string)
        }.minByOrNull { it.distanceToSqr(player) }
    }

    private fun hasBossArmorStand(
        wolf: Wolf,
        playerName: String
    ): Boolean {
        val level = mc.level ?: return false
        val box = wolf.boundingBox.inflate(1.0, 5.0, 1.0)

        return level.getEntitiesOfClass(
            ArmorStand::class.java,
            box
        ).any { armorStand ->
            val name = armorStand.customName?.string ?: return@any false

            name.contains("SLAYER BOSS", ignoreCase = true) &&
                    name.contains(playerName, ignoreCase = true)
        }
    }

    private fun isSnowy(wolf: Wolf): Boolean {
        return wolf.get(DataComponents.WOLF_VARIANT)
            ?.unwrapKey()
            ?.orElse(null)
            ?.identifier()
            ?.path == "snowy"
    }

    private fun reset() {
        wolfBoss = null
    }
}
