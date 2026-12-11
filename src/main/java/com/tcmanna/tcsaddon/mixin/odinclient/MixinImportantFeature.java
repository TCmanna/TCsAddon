package com.tcmanna.tcsaddon.mixin.odinclient;

import foo.starred.odinclient.features.ImportantFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(ImportantFeature.class)
public class MixinImportantFeature {

    @Inject(method = "fn", at = @At("HEAD"), cancellable = true)
    private void removeFn(CallbackInfo ci) {
        ci.cancel();
    }
}