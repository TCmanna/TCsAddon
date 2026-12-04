package com.tcmanna.tcsaddon.mixin.packdisabler;

import com.github.noamm9.packdisabler.DynamicItemModels;
import com.tcmanna.tcsaddon.features.impl.render.CancelPackDisabler;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(DynamicItemModels.class)
public class MixinDynamicItemModels {

    @Inject(method = "resolve", at = @At(value = "HEAD"), cancellable = true)
    private void injectResolve(String skyblockId, ItemStack stack, CompoundTag customData, Identifier currentModel, Identifier fallback, CallbackInfoReturnable<Identifier> cir) {
        if (CancelPackDisabler.INSTANCE.getEnabled()) cir.setReturnValue(currentModel);
    }
}
