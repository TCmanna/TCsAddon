package com.tcmanna.tcsaddon.features.impl.skyblock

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

object PackmasterTacker : Module(
    name = "Packmaster Tacker",
    description = "Tracks Sven boss and its hidden wolf"
) {
    val searchRange by NumberSetting("Search Range", 15.0, 10.. 30, 1.0, "")
    val color by ColorSetting("Color", Color("FFFFFF55"), true, "")
    val tracer by BooleanSetting("Tracer", true, "")

    private enum class State {
        IDLE,
        TRACKING,
        HIDDEN
    }

    private var state = State.IDLE

    private var wolfBoss: Wolf? = null
    private var snowyWolf: Wolf? = null
    private var hiddenWolf: Wolf? = null

    private var lastSnowyBox: AABB? = null

    private const val HIDDEN_SEARCH_RANGE = 3.0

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

        // 优先寻找重新出现的 Pale Wolf
        val pale = findBoss()

        if (pale != null) {
            onPaleVisible(pale)
            return
        }

        // Pale Wolf 消失
        if (state == State.TRACKING) {
            state = State.HIDDEN
        }

        if (state == State.HIDDEN) {
            // 尝试保留之前记录的隐藏载体
            hiddenWolf = hiddenWolf?.takeIf {
                it.isAlive && !isSnowy(it)
            }

            // 如果隐藏载体尚未找到，继续搜索
            if (hiddenWolf == null) {
                hiddenWolf = findHiddenWolf()
            }

            wolfBoss = hiddenWolf

            // 两个实体都已经消失时，暂时保留最后位置
            // 等待 Pale 或隐藏载体重新出现
        } else {
            wolfBoss = null
        }
    }

    private fun onPaleVisible(pale: Wolf) {
        // Pale 重新出现
        state = State.TRACKING

        snowyWolf = pale
        wolfBoss = pale

        // 保存最后位置及搜索范围
        lastSnowyBox = pale.boundingBox.inflate(HIDDEN_SEARCH_RANGE)

        // 每 Tick 更新附近隐藏载体
        hiddenWolf = findHiddenWolf(pale)
    }

    private fun isSvenFight(): Boolean {
        val scoreboard = mc.level?.scoreboard ?: return false

        val objective = scoreboard.getDisplayObjective(
            net.minecraft.world.scores.DisplaySlot.SIDEBAR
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

        val searchBox = player.boundingBox.inflate(
            searchRange,
            6.0,
            searchRange
        )

        return level.getEntitiesOfClass(
            Wolf::class.java,
            searchBox
        ).firstOrNull { wolf ->
            if (!wolf.isAlive || !isSnowy(wolf) || wolf.scale != 1.25f) {
                return@firstOrNull false
            }

            hasBossArmorStand(wolf, player.name.string)
        }
    }

    private fun hasBossArmorStand(
        wolf: Wolf,
        playerName: String
    ): Boolean {
        val level = mc.level ?: return false

        val box = wolf.boundingBox.inflate(3.0, 6.0, 3.0)

        return level.getEntitiesOfClass(
            ArmorStand::class.java,
            box
        ).any { armorStand ->
            val name = armorStand.customName?.string ?: return@any false

            name.contains("SLAYER BOSS", ignoreCase = true) &&
                    name.contains(playerName, ignoreCase = true)
        }
    }

    private fun findHiddenWolf(pale: Wolf): Wolf? {
        val box = pale.boundingBox.inflate(HIDDEN_SEARCH_RANGE)

        return findNonSnowyWolf(box, pale)
    }

    private fun findHiddenWolf(): Wolf? {
        val box = lastSnowyBox ?: return null

        return findNonSnowyWolf(box, snowyWolf)
    }

    private fun findNonSnowyWolf(
        box: AABB,
        excluded: Wolf?
    ): Wolf? {
        val level = mc.level ?: return null

        return level.getEntitiesOfClass(
            Wolf::class.java,
            box
        ).asSequence()
            .filter { it.isAlive }
            .filter { it !== excluded }
            .filterNot { isSnowy(it) }
            .minByOrNull {
                val reference = snowyWolf?.position()
                if (reference != null) {
                    it.distanceToSqr(reference)
                } else {
                    it.distanceToSqr(box.center)
                }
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
        state = State.IDLE
        wolfBoss = null
        snowyWolf = null
        hiddenWolf = null
        lastSnowyBox = null
    }
}
