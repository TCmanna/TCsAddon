package com.tcmanna.tcsaddon.mixin;

import com.odtheking.odin.OdinMod;
import com.tcmanna.tcsaddon.TCsAddon;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Minecraft.class)
public class MixinMinecraft {
    @ModifyVariable(
            method = "setScreenAndShow(Lnet/minecraft/client/gui/screens/Screen;)V",
            at = @At("HEAD"),
            argsOnly = true,
            name = "screen")
    private Screen modifyScreen(Screen screen) {
        if (screen == OdinMod.INSTANCE.getClickGUI()) {
            return TCsAddon.INSTANCE.getClickGUI();
        }
        return screen;
    }
}
