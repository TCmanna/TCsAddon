package com.tcmanna.tcsaddon.mixin;

import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

public class MixinPlugin implements IMixinConfigPlugin {

    private static boolean loaded;
    private static boolean isKontextPresent;
    private static boolean isOdinClientPresent;
    private static boolean isNAPresent;
    private static boolean isIQPresent;

    @Override
    public void onLoad(String mixinPackage) {
        if (loaded) return;
        isKontextPresent = FabricLoader.getInstance().isModLoaded("kontext");
        isOdinClientPresent = FabricLoader.getInstance().isModLoaded("odin-client");
        isNAPresent = FabricLoader.getInstance().isModLoaded("noammaddons");
        isIQPresent = FabricLoader.getInstance().isModLoaded("iqaddons");
        loaded = true;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (mixinClassName.startsWith("com.tcmanna.tcsaddon.mixin.kontext")) {
            return isKontextPresent;
        }
        if (mixinClassName.startsWith("com.tcmanna.tcsaddon.mixin.odinclient")) {
            return isOdinClientPresent;
        }
        if (mixinClassName.startsWith("com.tcmanna.tcsaddon.mixin.noammaddons")) {
            return isNAPresent;
        }
        if (mixinClassName.startsWith("com.tcmanna.tcsaddon.mixin.iqaddons")) {
            return isIQPresent;
        }
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {

    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {

    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {

    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }
}