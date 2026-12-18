package com.tcmanna.tcsaddon.mixin.iqaddons;

import net.iqaddons.mod.features.kuudra.alerts.RendDamageAlertFeature;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.*;

import java.util.regex.Pattern;

@Pseudo
@Mixin(RendDamageAlertFeature.class)
public abstract class MixinRendDamageAlertFeature {

    @Shadow @Final private static Pattern BONEMERANG_PATTERN;
    @Shadow @Final private static Pattern REND_PATTERN;

    /**
     * @author TCmanna
     * @reason shit code
     */
    @Overwrite
    private static boolean isRendWeapon(@NotNull ItemStack stack) {
        if (!stack.is(Items.BOW) && !stack.is(Items.BONE) && !stack.is(Items.GHAST_TEAR)) {
            return false;
        } else {
            String name = stack.getHoverName().getString();
            if ((stack.is(Items.BONE) || stack.is(Items.GHAST_TEAR)) && BONEMERANG_PATTERN.matcher(name).find()) {
                return true;
            } else if (REND_PATTERN.matcher(name).find()) {
                return true;
            } else {
                ItemLore lore = stack.get(DataComponents.LORE);
                if (lore != null && !lore.lines().isEmpty()) {
                    for(Component line : lore.lines()) {
                        if (REND_PATTERN.matcher(line.getString()).find()) {
                            return true;
                        }
                    }

                    return false;
                } else {
                    return true;
                }
            }
        }
    }
}
