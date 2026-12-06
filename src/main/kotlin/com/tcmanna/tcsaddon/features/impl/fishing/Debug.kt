package com.tcmanna.tcsaddon.features.impl.fishing

import com.odtheking.odin.clickgui.settings.impl.NumberSetting
import com.odtheking.odin.events.MessageEvent
import com.odtheking.odin.events.core.on
import com.odtheking.odin.features.Module
import com.tcmanna.tcsaddon.TCsAddon
import net.minecraft.network.chat.ClickEvent
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.HoverEvent

//nan
object Debug : Module(
    name = "Debug",
    category = TCsAddon.Fishing,
    description = "Test."
) {
    val clickGuiScale by NumberSetting(
        "Click GUI Size",
        0.5f,
        0.1..1.0,
        0.1,
        desc = "GUI scale the Click GUI is drawn at, whatever the video setting says."
    )

    init {
        on<MessageEvent.ModifyChat> {
            component = component.addClickEventTooltips()
        }
    }

    private fun Component.addClickEventTooltips(): Component {
        val result = copy()

        val tooltip = when (val clickEvent = result.style.clickEvent) {
            is ClickEvent.RunCommand -> {
                Component.literal(clickEvent.command)
            }

            is ClickEvent.Custom -> {
                Component.literal("ID: ${clickEvent.id}")
                    .append(Component.literal("\nPayload: ${clickEvent.payload.orElse(null) ?: "None"}"))
            }

            else -> null
        }

        if (tooltip != null) {
            result.style = result.style.withHoverEvent(
                HoverEvent.ShowText(tooltip)
            )
        }

        result.siblings.indices.forEach { index ->
            result.siblings[index] =
                result.siblings[index].addClickEventTooltips()
        }

        return result
    }

    override fun onEnable() {
        super.onEnable()
    }

    override fun onDisable() {
     super.onDisable()
    }


}
