package com.tcmanna.tcsaddon.features.impl.fishing

import com.odtheking.odin.clickgui.settings.impl.BooleanSetting
import com.odtheking.odin.events.MessageEvent
import com.odtheking.odin.events.core.on
import com.odtheking.odin.features.Module
import com.odtheking.odin.utils.alert
import com.odtheking.odin.utils.handlers.schedule
import com.tcmanna.tcsaddon.TCsAddon
import com.tcmanna.tcsaddon.utils.Utils
import org.lwjgl.sdl.SDLVideo

object GoldenFishNotif: Module(
    name = "Golden Fish Notif",
    category = TCsAddon.Fishing,
    description = "title."
) {
    val closeGui by BooleanSetting("Close GUI", true, "Auto close current GUI when spawned.")
    val forceFocus by BooleanSetting("Force Focus", true, "Auto refocus the game window.")

    const val TEXT = "You spot a Golden Fish surface from beneath the lava!"

    init {


        on<MessageEvent.Chat> {
            if (message.trim() == TEXT) {
                if (forceFocus) {
                    val handle = mc.window.handle()
                    SDLVideo.SDL_RaiseWindow(handle)
                    SDLVideo.SDL_ShowWindow(handle)
                }

                alert("Golden Fish Spawned")
                if (closeGui) {
                    schedule(5) {
                        Utils.closeCurrentScreen()
                    }
                }
            }
        }
    }
}