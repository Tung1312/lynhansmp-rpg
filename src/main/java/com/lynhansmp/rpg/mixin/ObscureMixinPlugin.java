package com.lynhansmp.rpg.mixin;

import java.util.List;
import java.util.Set;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/** Skips Obscure Tooltips mixins when the optional mod is not installed. */
public final class ObscureMixinPlugin implements IMixinConfigPlugin {
    private static final String OBSCURE_PREFIX = "dev.obscuria.tooltips.";
    private boolean obscurePresent;

    @Override
    public void onLoad(String mixinPackage) {
        String path = "dev/obscuria/tooltips/client/component/HeaderComponent.class";
        ClassLoader loader = ObscureMixinPlugin.class.getClassLoader();
        obscurePresent = loader != null && loader.getResource(path) != null;
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return !targetClassName.startsWith(OBSCURE_PREFIX) || obscurePresent;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
