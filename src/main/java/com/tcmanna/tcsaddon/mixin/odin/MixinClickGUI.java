package com.tcmanna.tcsaddon.mixin.odin;

import com.odtheking.odin.clickgui.ClickGUI;
import com.tcmanna.tcsaddon.TCsAddon;
import com.tcmanna.tcsaddon.features.impl.fishing.Debug;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClickGUI.class)
public class MixinClickGUI {

    @Shadow private static float scale;

    @Inject(method = "init", at = @At(value = "INVOKE", target = "Lcom/odtheking/odin/clickgui/ClickGUI;focusSearch()V"))
    private void modifyScale(CallbackInfo ci) {
        if (TCsAddon.INSTANCE.isDebugUser()) scale = Debug.INSTANCE.getClickGuiScale();
    }
}
