package com.tcmanna.tcsaddon.mixin.noammaddons;

import com.github.noamm9.features.FeatureManager;
import com.github.noamm9.init.ClassGraphInitializer;
import com.github.noamm9.lib.io.github.classgraph.ScanResult;
import com.tcmanna.tcsaddon.features.impl.misc.NoRotate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClassGraphInitializer.class)
public class MixinClassGraphInitializer {
    @Inject(method = "registerFeatures", at = @At("HEAD"))
    private void injectFeatures(ScanResult $this$registerFeatures, CallbackInfo ci) {
        NoRotate feature = NoRotate.INSTANCE;
        FeatureManager.INSTANCE.getHudElements().addAll(feature.getHudElements());
        FeatureManager.INSTANCE.getFeatures().add(feature);
    }
}
