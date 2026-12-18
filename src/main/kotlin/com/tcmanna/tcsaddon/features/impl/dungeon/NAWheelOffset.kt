package com.tcmanna.tcsaddon.features.impl.dungeon

import com.odtheking.odin.clickgui.settings.impl.BooleanSetting
import com.odtheking.odin.features.Module

object NAWheelOffset: Module(
    name = "NAWheel Offset",
    description = "Rotate the wheel by 36 degrees."
) {
    val yqlossSorting by BooleanSetting("Yqloss Sorting", true, "Force replacement with Yqloss Sorting.")
}