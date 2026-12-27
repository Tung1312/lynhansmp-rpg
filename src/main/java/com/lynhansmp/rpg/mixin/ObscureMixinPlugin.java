package com.lynhansmp.rpg.mixin;

import java.util.List;
import java.util.Set;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/** Skips mixins whose optional target mod is not installed. */
public final class ObscureMixinPlugin implements IMixinConfigPlugin {
    private boolean obscurePresent;
    private boolean ironsPresent;
    private boolean sgEconomyPresent;
    private boolean curiosPresent;
    private boolean ironsArtificePresent;
    private boolean damageIndicatorsPresent;

    @Override
    public void onLoad(String mixinPackage) {
        ClassLoader loader = ObscureMixinPlugin.class.getClassLoader();
        obscurePresent = has(loader, "dev/obscuria/tooltips/client/component/HeaderComponent.class");
        ironsPresent = has(loader, "io/redspace/ironsspellbooks/api/spells/AbstractSpell.class");
        sgEconomyPresent = has(loader, "net/sirgrantd/sg_economy/SGEconomyMod.class");
        curiosPresent = has(loader, "top/theillusivec4/curios/Curios.class");
        ironsArtificePresent = has(loader, "io/redspace/irons_artifice/item/CowboyHatItem.class");
        damageIndicatorsPresent = has(loader, "toni/immersivedamageindicators/indicator/DamageIndicators.class");
    }

    private static boolean has(ClassLoader loader, String path) {
        return loader != null && loader.getResource(path) != null;
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (targetClassName.startsWith("dev.obscuria.tooltips.")) return obscurePresent;
        if (targetClassName.startsWith("io.redspace.ironsspellbooks.")) return ironsPresent;
        if (targetClassName.startsWith("net.sirgrantd.sg_economy.")) return sgEconomyPresent;
        if (targetClassName.startsWith("top.theillusivec4.curios.")) return curiosPresent;
        if (targetClassName.startsWith("io.redspace.irons_artifice.")) return ironsArtificePresent;
        if (targetClassName.startsWith("toni.immersivedamageindicators.")) return damageIndicatorsPresent;
        if (mixinClassName.endsWith(".ItemNameMixin")) return ironsPresent;
        if (mixinClassName.endsWith(".ArmorItemMixin")) return ironsArtificePresent;
        return true;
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
