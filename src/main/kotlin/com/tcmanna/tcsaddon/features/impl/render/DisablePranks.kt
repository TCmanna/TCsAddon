package com.tcmanna.tcsaddon.features.impl.render

import com.odtheking.odin.clickgui.settings.RenderableSetting.Companion.withDependency
import com.odtheking.odin.clickgui.settings.impl.BooleanSetting
import com.odtheking.odin.features.Module
import com.tcmanna.tcsaddon.TCsAddon
import foo.starred.kontext.core.misc.DonatorTextReplacer
import net.fabricmc.loader.api.FabricLoader

object DisablePranks: Module(
    name = "Disable Pranks",
    description = ":)"
) {
    val odinDungeon by BooleanSetting("Odin Dungeon", false, "")
    val starredDonators by BooleanSetting("Starred Donators", true, "").withDependency { starredLoaded }
    val naRat by BooleanSetting("NA RAT", true, "").withDependency { TCsAddon.isNoammAddonsLoaded }

    private var starredLoaded = false

    init {
        starredLoaded = FabricLoader.getInstance().isModLoaded("kontext")
    }

    override fun onEnable() {
        starredDonators
        super.onEnable()
        if (starredLoaded) DonatorTextReplacer.enabled.value = !starredDonators
    }
}