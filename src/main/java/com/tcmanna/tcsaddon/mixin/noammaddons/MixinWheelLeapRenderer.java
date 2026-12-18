package com.tcmanna.tcsaddon.mixin.noammaddons;

import com.github.noamm9.features.impl.dungeon.leapmenu.WheelLeapRenderer;
import com.github.noamm9.utils.dungeons.DungeonListener;
import com.github.noamm9.utils.dungeons.DungeonPlayer;
import com.github.noamm9.utils.dungeons.enums.DungeonClass;
import com.tcmanna.tcsaddon.features.impl.dungeon.NAWheelOffset;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

//coding by chatGPT
@Mixin(WheelLeapRenderer.class)
public abstract class MixinWheelLeapRenderer {
    @Final
    @Shadow private static int SLOTS;

    @ModifyConstant(
            method = "render",
            constant = @Constant(doubleValue = -1.5707963267948966)
    )
    private double tcsaddon$rotateFirstSegment(double constant) {
        if (NAWheelOffset.INSTANCE.getEnabled()) return -0.3 * Math.PI;
        return constant;
    }

    @ModifyConstant(
            method = "render",
            constant = @Constant(doubleValue = -2.199114857512855)
    )
    private double tcsaddon$rotateSeparators(double constant) {
        if (NAWheelOffset.INSTANCE.getEnabled()) return -Math.PI / 2.0;
        return constant;
    }

    @ModifyConstant(
            method = "hoveredSlot",
            constant = @Constant(doubleValue = 0.6283185307179586)
    )
    private double tcsaddon$rotateHoverDetection(double constant) {
        if (NAWheelOffset.INSTANCE.getEnabled()) return 0.0;
        return constant;
    }

    @Inject(method = "wheelSlots", at = @At("HEAD"), cancellable = true)
    private void tcsaddon$replaceWheelSlots(CallbackInfoReturnable<DungeonPlayer[]> cir) {
        if (NAWheelOffset.INSTANCE.getEnabled() && NAWheelOffset.INSTANCE.getYqlossSorting()) {
            cir.setReturnValue(getYqlossSort());
        }
    }

    @Unique
    private static DungeonPlayer[] getYqlossSort() {
        DungeonPlayer[] slots = new DungeonPlayer[SLOTS];

        List<DungeonPlayer> team = new ArrayList<>(
                DungeonListener.INSTANCE.getDungeonTeammates()
        );

        List<DungeonPlayer> leftovers = new ArrayList<>();

        List<DungeonClass> priority = List.of(
                DungeonClass.Berserk,
                DungeonClass.Mage,
                DungeonClass.Healer,
                DungeonClass.Tank,
                DungeonClass.Archer
        );

        for (DungeonPlayer player : team.stream().sorted(Comparator.comparing(DungeonPlayer::getName)).toList()) {
            int index = priority.indexOf(player.getClazz());
            if (index != -1 && index < SLOTS && slots[index] == null) {
                slots[index] = player;
            } else {
                leftovers.add(player);
            }
        }

        for (DungeonPlayer player : leftovers) {
            int free = -1;

            for (int i = 0; i < SLOTS; i++) {
                if (slots[i] == null) {
                    free = i;
                    break;
                }
            }

            if (free == -1) break;

            slots[free] = player;
        }

        return slots;
    }
}
