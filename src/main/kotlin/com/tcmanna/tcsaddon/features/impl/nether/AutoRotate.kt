package com.tcmanna.tcsaddon.features.impl.nether

import com.odtheking.odin.clickgui.settings.RenderableSetting.Companion.withDependency
import com.odtheking.odin.clickgui.settings.impl.BooleanSetting
import com.odtheking.odin.clickgui.settings.impl.NumberSetting
import com.odtheking.odin.events.LevelEvent
import com.odtheking.odin.events.core.on
import com.odtheking.odin.events.core.onReceive
import com.odtheking.odin.features.Module
import com.odtheking.odin.utils.handlers.schedule
import com.odtheking.odin.utils.itemId
import com.odtheking.odin.utils.modMessage
import com.odtheking.odin.utils.skyblock.Island
import com.odtheking.odin.utils.skyblock.LocationUtils
import com.tcmanna.tcsaddon.events.TickEventStart
import com.tcmanna.tcsaddon.mixin.accessors.KeyMappingAccessor
import com.tcmanna.tcsaddon.utils.Animation
import com.tcmanna.tcsaddon.utils.RotationUtils.rotate
import com.tcmanna.tcsaddon.utils.RotationUtils.rotateSmoothly
import com.tcmanna.tcsaddon.utils.Utils
import net.minecraft.client.KeyMapping
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.monster.cubemob.MagmaCube
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3


object AutoRotate: Module(
    name = "Auto Rotate",
    description = ""
) {
    private val stunRotate by BooleanSetting("Stun Rotate", true, "")
    private val delay by NumberSetting("Delay", 2, 1.. 10, 1, "How many delay to start rotate.", "tick")
    private val smooth by BooleanSetting("Smoothly", true, "")
    private val smoothSpeed by NumberSetting("Speed", 100f, 50.. 200, 10f, "").withDependency { smooth }
    private val autoPool by BooleanSetting("Auto Pool", false, "")
    private val poolDelay by NumberSetting("Pool Delay", 0, 0..10, 1, "", "tick")

    private val stunPos = AABB(Vec3(-161.0, 49.0, -186.0), Vec3(-161.0, 49.0, -186.0)).inflate(2.0)
    private const val WAND = "HOLLOW_WAND"

    private var clickType = 0
    private var clickDelay = 0

    private var enableP5 = true
    private var enableStun = true

    fun getInKuudra() = LocationUtils.isCurrentArea(Island.Kuudra)

    init {
        onReceive<ClientboundPlayerPositionPacket> {
            if (!getInKuudra()) return@onReceive
            val player = mc.player ?: return@onReceive
            val level = mc.level ?: return@onReceive


            if (stunRotate && enableStun && stunPos.contains(change.position())) {
                enableStun = false
                val oldYaw = player.yRot
                val oldPitch = player.xRot

                schedule(1) {
                    player.rotate(oldYaw, oldPitch)
                }
            }

            if (enableP5 && change.position.y == 6.0) {
                enableP5 = false
                clickDelay = poolDelay
                schedule(delay) {
                    findKuudraBoss(level)?.let {
                        val yaw = player.yRot + getDirection(it)

                        if (smooth) player.rotateSmoothly(yaw, player.xRot, smoothSpeed, Animation.Style.EaseInOutQuint)
                        else player.rotate(yaw, player.xRot)
                    }?: modMessage("not found Kuudra")
                }
            }
        }

        on<TickEventStart> {
            if (!autoPool) return@on
            if (enableP5) return@on
            val player = mc.player ?: return@on

            if (clickDelay > 0) {
                clickDelay--
                return@on
            }

            when(clickType) {
                0 -> {
                    clickType = 1
                    if (player.mainHandItem.itemId.contains(WAND)) {
                        mc.options.keyAttack.isDown = true
                        KeyMapping.click((mc.options.keyAttack as KeyMappingAccessor).boundKey)
                        clickDelay = 3
                    }
                }

                1 -> {
                    clickType = 2
                    mc.options.keyAttack.isDown = false
                    Utils.realRightClick()
                }
            }
        }

        on<LevelEvent.Load> {
            enableP5 = true
            enableStun = true
            clickType = 0
            clickDelay = 0
        }
    }

    override fun onDisable() {
        super.onDisable()
        enableP5 = true
        enableStun = true
        clickType = 0
        clickDelay = 0
    }

    fun getDirection(entity: Entity): Float {
        val x: Double = entity.x
        val z: Double = entity.z

        if (x < -128) return 90f
        if (z > -84) return 0f
        if (x > -72) return -90f
        if (z < -132) return 180f

        return 0f
    }

    private fun findKuudraBoss(world: ClientLevel): MagmaCube? {
        var kuudra: MagmaCube? = null
        var maxY = 0.0
        var cubesFound = 0
        for (entity in world.entitiesForRendering()) {
            if (entity !is MagmaCube) continue
            if (entity.size != 30) continue

            val y = entity.y
            cubesFound++
            if (y > maxY) {
                kuudra = entity
                maxY = y
            }
        }

        if (kuudra == null || cubesFound == 0) return null
        if (kuudra.health <= 0) return null
        if (cubesFound == 2) {
            return kuudra
        }

        return kuudra
    }
}