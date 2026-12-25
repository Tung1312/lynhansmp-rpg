package com.lynhansmp.rpg.compat;

import com.lynhansmp.rpg.LynhanSmpRpg;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

/** Iron's Artifice integration: Curios hat armor cleanup and Cowboy Hat insta-reload ability. */
public final class IronsArtificeCompat {
    private static final ResourceLocation COWBOY_HAT_ID =
            ResourceLocation.fromNamespaceAndPath("irons_artifice", "cowboy_hat");
    private static final ResourceLocation TRICORNE_ID =
            ResourceLocation.fromNamespaceAndPath("irons_artifice", "tricorne");
    private static final ResourceKey<DamageType> BULLET_DAMAGE =
            ResourceKey.create(Registries.DAMAGE_TYPE,
                    ResourceLocation.fromNamespaceAndPath("irons_artifice", "bullet"));
    private static final int COOLDOWN_TICKS = 100;

    private static Class<?> gunItemClass;
    private static Method magazineCapacity;
    private static Method magazineHas;
    private static Method magazineGet;
    private static Method magazineSet;
    private static Method magazineIsFull;
    private static Method magazineWith;
    private static Method magazineMissing;
    private static Method gunIsReloading;
    private static Method reloadStateRemove;
    private static Method cancelGunAnimation;
    private static Method markInstaReload;
    private static SoundEvent instantReloadSound;

    private IronsArtificeCompat() {}

    public static void register() {
        NeoForge.EVENT_BUS.addListener(IronsArtificeCompat::onItemAttributeModifiers);
        if (initApi()) {
            NeoForge.EVENT_BUS.addListener(IronsArtificeCompat::onLivingDeath);
        }
    }

    private static boolean initApi() {
        try {
            gunItemClass = Class.forName("io.redspace.irons_artifice.item.GunItem");
            Class<?> magazineClass = Class.forName("io.redspace.irons_artifice.item.MagazineContents");
            Class<?> reloadStateClass = Class.forName("io.redspace.irons_artifice.item.ReloadState");
            Class<?> managerClass = Class.forName("io.redspace.irons_artifice.item.GunplayManager");
            Class<?> soundsClass = Class.forName("io.redspace.irons_artifice.registry.IronsArtificeSounds");
            Class<?> criteriaClass = Class.forName("io.redspace.irons_artifice.advancement.GunCriteria");

            magazineCapacity = gunItemClass.getMethod("magazineCapacity");
            magazineHas = magazineClass.getMethod("has", ItemStack.class);
            magazineGet = magazineClass.getMethod("get", ItemStack.class);
            magazineSet = magazineClass.getMethod("set", ItemStack.class, magazineClass);
            magazineIsFull = magazineClass.getMethod("isFull", int.class);
            magazineWith = magazineClass.getMethod("with", int.class);
            magazineMissing = magazineClass.getMethod("missing", int.class);
            gunIsReloading = gunItemClass.getMethod("isReloading", ItemStack.class);
            reloadStateRemove = reloadStateClass.getMethod("remove", ItemStack.class);
            cancelGunAnimation = managerClass.getMethod("cancelGunAnimation", LivingEntity.class, ItemStack.class);
            markInstaReload = criteriaClass.getMethod("markInstaReload", ServerPlayer.class);

            Field soundField = soundsClass.getField("INSTANT_RELOAD");
            Object holder = soundField.get(null);
            Object sound = holder.getClass().getMethod("get").invoke(holder);
            if (sound instanceof SoundEvent soundEvent) {
                instantReloadSound = soundEvent;
            }
            return true;
        } catch (Throwable t) {
            LynhanSmpRpg.LOG.error("Iron's Artifice compat failed to resolve API", t);
            return false;
        }
    }

    private static boolean isCuriosHat(ItemStack stack) {
        if (stack.isEmpty()) return false;
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return COWBOY_HAT_ID.equals(id) || TRICORNE_ID.equals(id);
    }

    private static void onItemAttributeModifiers(ItemAttributeModifierEvent event) {
        if (isCuriosHat(event.getItemStack())) {
            event.clearModifiers();
        }
    }

    private static void onLivingDeath(LivingDeathEvent event) {
        if (event.getEntity().level().isClientSide()) return;
        if (!event.getSource().is(BULLET_DAMAGE)) return;
        Entity attacker = event.getSource().getEntity();
        if (!(attacker instanceof ServerPlayer player)) return;
        if (!ModList.get().isLoaded("curios")
                || !CuriosCowboyHatCompat.isWearingHead(player, COWBOY_HAT_ID)) return;

        ItemStack gunStack = player.getMainHandItem();
        if (gunStack.isEmpty() || !gunItemClass.isInstance(gunStack.getItem())) return;
        try {
            if (!(boolean) magazineHas.invoke(null, gunStack)) return;
            Object contents = magazineGet.invoke(null, gunStack);
            if (contents == null) return;
            int capacity = (int) magazineCapacity.invoke(gunStack.getItem());
            if ((boolean) magazineIsFull.invoke(contents, capacity)) return;
            if (player.getCooldowns().isOnCooldown(gunStack.getItem())) return;

            int missing = (int) magazineMissing.invoke(contents, capacity);
            Object filled = magazineWith.invoke(contents, capacity);
            magazineSet.invoke(null, gunStack, filled);
            if (instantReloadSound != null) {
                player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                        instantReloadSound, SoundSource.NEUTRAL, 1.0F, 1.0F);
            }
            if ((boolean) gunIsReloading.invoke(null, gunStack)) {
                reloadStateRemove.invoke(null, gunStack);
                cancelGunAnimation.invoke(null, player, gunStack);
            }
            player.getCooldowns().addCooldown(gunStack.getItem(), COOLDOWN_TICKS);
            player.displayClientMessage(Component.translatable(
                    "item.irons_artifice.cowboy_hat.ability.gain_ammo", missing)
                    .withStyle(ChatFormatting.LIGHT_PURPLE), true);
            markInstaReload.invoke(null, player);
        } catch (ReflectiveOperationException | RuntimeException e) {
            LynhanSmpRpg.LOG.error("Cowboy Hat insta-reload failed", e);
        }
    }
}
