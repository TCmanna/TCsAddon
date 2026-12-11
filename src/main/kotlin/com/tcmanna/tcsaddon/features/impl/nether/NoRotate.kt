package com.tcmanna.tcsaddon.features.impl.nether

import com.github.noamm9.mixin.ILocalPlayer
import com.github.noamm9.utils.*
import com.github.noamm9.utils.PlayerUtils.serverPitch
import com.github.noamm9.utils.PlayerUtils.serverYaw
import com.github.noamm9.utils.dungeons.map.utils.ScanUtils
import com.github.noamm9.utils.items.*
import com.odtheking.odin.events.LevelEvent
import com.odtheking.odin.events.core.on
import com.odtheking.odin.events.core.onReceive
import com.odtheking.odin.events.core.onSend
import com.odtheking.odin.features.Module
import com.odtheking.odin.utils.skyblock.Island
import com.odtheking.odin.utils.skyblock.LocationUtils
import com.tcmanna.tcsaddon.utils.Utils.send
import net.minecraft.network.protocol.game.*
import net.minecraft.tags.BlockTags
import net.minecraft.world.entity.PositionMoveRotation
import net.minecraft.world.item.ItemStack
import net.minecraft.world.phys.Vec3
import java.util.concurrent.*

//from NoammAddons
object NoRotate: Module(
    name = "No Rotate",
    description = "Prevents the server from snapping back your head when teleporting."
) {
    val pendingTeleports = CopyOnWriteArrayList<TeleportUtils.Prediction>()
    private var lastWitherImpact = System.currentTimeMillis()

    fun getInKuudra() = LocationUtils.isCurrentArea(Island.Kuudra)

    init {
        on<LevelEvent.Load> {
            pendingTeleports.clear()
            lastWitherImpact = System.currentTimeMillis()
        }

        onSend<ServerboundUseItemOnPacket> {
            if (!getInKuudra()) return@onSend
            val player = mc.player?: return@onSend
            if (WorldUtils.getBlockAt(hitResult.blockPos) !in TeleportUtils.TILLABLE_BLOCKS) return@onSend
            val tpInfo = getInfo(player.getItemInHand(hand)) ?: return@onSend
            attemptTeleport(tpInfo, player.serverYaw, player.serverPitch)
        }

        onSend<ServerboundUseItemPacket> {
            if (!getInKuudra()) return@onSend
            val player = mc.player?: return@onSend
            val tpInfo = getInfo(player.getItemInHand(hand)) ?: return@onSend
            attemptTeleport(tpInfo, yRot, xRot)
        }

        onReceive<ClientboundPlayerPositionPacket> {
            if (!getInKuudra()) return@onReceive
            val player = mc.player?: return@onReceive
            if (pendingTeleports.isEmpty()) return@onReceive
            pendingTeleports.removeFirst()

            val old = PositionMoveRotation.of(player)
            val new = PositionMoveRotation.calculateAbsolute(old, change, relatives)

            player.setPos(new.position())
            player.deltaMovement = new.deltaMovement()

            val newOldPos = PositionMoveRotation.calculateAbsolute(
                PositionMoveRotation(player.oldPosition(), Vec3.ZERO, player.yRotO, player.xRotO), change(), relatives()
            )

            player.xo = newOldPos.position().x.also { player.xOld = it }
            player.yo = newOldPos.position().y.also { player.yOld = it }
            player.zo = newOldPos.position().z.also { player.zOld = it }

            ServerboundAcceptTeleportationPacket(id, player.x, player.y, player.z, new.yRot, new.xRot).send()

            (player as ILocalPlayer).setLastYaw(new.yRot)
            (player as ILocalPlayer).setLastPitch(new.xRot)

            it.cancel()
        }
    }

    private fun attemptTeleport(tpInfo: TeleportUtils.Info, yaw: Float, pitch: Float) {
        if (LocationUtils.isCurrentArea(Island.PrivateIsland, Island.Garden)) return
        if (TeleportUtils.canTeleport(yaw, pitch)) when (tpInfo.type) {
            TeleportUtils.Etherwarp -> doZeroPingEtherwarp(tpInfo, yaw, pitch)
            TeleportUtils.InstantTransmission -> doZeroPingInstantTransmission(tpInfo, yaw, pitch)
            TeleportUtils.WitherImpact -> doZeroPingWitherImpact(tpInfo, yaw, pitch)
        }
    }

    private fun teleport(prediction: TeleportUtils.Prediction) {
        ThreadUtils.scheduledTaskServer(10) { pendingTeleports.remove(prediction) }
        pendingTeleports.add(prediction)
    }

    private fun doZeroPingEtherwarp(tpInfo: TeleportUtils.Info, yaw: Float? = null, pitch: Float? = null) {
        val player = mc.player as ILocalPlayer

        val playerPos = pendingTeleports.lastOrNull()?.position ?: player.let { Vec3(it.serverX, it.serverY, it.serverZ) }
        val etherPos = EtherwarpHelper.getEtherPos(playerPos, MathUtils.getLookVec(yaw ?: player.serverYaw, pitch ?: player.serverPitch), tpInfo.distance)
        if (! etherPos.succeeded || etherPos.pos == null) return
        if (ScanUtils.getRoomFromPos(etherPos.vec !!)?.data?.name.equalsOneOf("Teleport Maze", "Boulder")) return

        val tags = WorldUtils.getStateAt(etherPos.pos!!).tags().toList()
        val prediction = if (tags.containsOneOf(BlockTags.FENCES, BlockTags.WALLS, BlockTags.FENCE_GATES)) etherPos.vec!!.add(0.5, 2.05, 0.5) else etherPos.vec!!.add(0.5, 1.05, 0.5)
        teleport(TeleportUtils.Prediction(prediction, tpInfo))
    }

    private fun doZeroPingInstantTransmission(tpInfo: TeleportUtils.Info, yaw: Float? = null, pitch: Float? = null) {
        val player = mc.player as ILocalPlayer

        val playerPos = pendingTeleports.lastOrNull()?.position ?: Vec3(player.serverX, player.serverY, player.serverZ)
        val pos = InstantTransmissionHelper.predictTeleport(tpInfo.distance, playerPos, yaw ?: player.serverYaw, pitch ?: player.serverPitch) ?: return
        if (ScanUtils.getRoomFromPos(pos)?.data?.name.equalsOneOf("Teleport Maze", "Boulder")) return
        teleport(TeleportUtils.Prediction(pos, tpInfo))
    }

    private fun doZeroPingWitherImpact(tpInfo: TeleportUtils.Info, yaw: Float? = null, pitch: Float? = null) {
        if (System.currentTimeMillis() - lastWitherImpact <= 125) return // ~8 CPS limit
        lastWitherImpact = System.currentTimeMillis()
        doZeroPingInstantTransmission(tpInfo, yaw, pitch)
    }

    private fun getInfo(stack: ItemStack?): TeleportUtils.Info? {
        val info = TeleportUtils.getInfo(stack) ?: return null
        return if (info.type == TeleportUtils.Etherwarp) info else null
    }
}