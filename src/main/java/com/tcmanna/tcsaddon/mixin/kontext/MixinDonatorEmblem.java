package com.tcmanna.tcsaddon.mixin.kontext;

import com.tcmanna.tcsaddon.features.impl.render.DisablePranks;
import foo.starred.kontext.core.misc.DonatorEmblem;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DonatorEmblem.class)
public class MixinDonatorEmblem {
    @Inject(method = "fn(Ljava/lang/String;)Z", at = @At("HEAD"), cancellable = true)
    private void cancelFn(String name, CallbackInfoReturnable<Boolean> cir) {
        if (DisablePranks.INSTANCE.getEnabled() && DisablePranks.INSTANCE.getStarredDonators()) cir.setReturnValue(false);
    }

    @Inject(method = "fn(Ljava/lang/String;Lnet/minecraft/network/chat/Component;)Lnet/minecraft/network/chat/Component;", at = @At("HEAD"), cancellable = true)
    private void cancelFn2(String name, Component tag, CallbackInfoReturnable<Component> cir) {
        if (DisablePranks.INSTANCE.getEnabled() && DisablePranks.INSTANCE.getStarredDonators()) cir.setReturnValue(tag);
    }
}
