package com.tcmanna.tcsaddon.features.impl.fishing

import com.odtheking.odin.events.MessageEvent
import com.odtheking.odin.events.core.on
import com.odtheking.odin.features.Category
import com.odtheking.odin.features.Module
import net.minecraft.network.chat.ClickEvent
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.HoverEvent

//nan
object Debug : Module(
    name = "Debug",
    category = Category.custom("Fishing"),
    description = "Test."
) {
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
