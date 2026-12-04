package com.tcmanna.tcsaddon.features.impl.nether

import com.odtheking.odin.clickgui.settings.impl.BooleanSetting
import com.odtheking.odin.events.MessageEvent
import com.odtheking.odin.events.ScreenEvent
import com.odtheking.odin.events.core.on
import com.odtheking.odin.features.Module
import com.odtheking.odin.utils.skyblock.Island
import com.odtheking.odin.utils.skyblock.LocationUtils
import foo.starred.odinclient.events.TickStartEvent
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen

object AutoCloseCannon: Module(
    name = "Auto Close GUI",
    description = ""
) {
    private const val TEXT = "You purchased Human Cannonball!"

    init {
        on<MessageEvent> {
            if (!LocationUtils.isCurrentArea(Island.Kuudra)) return@on
            if (message == TEXT) {
                if (mc.screen is AbstractContainerScreen<*>) {
                    mc.player?.closeContainer()
                }
            }
        }
    }
}