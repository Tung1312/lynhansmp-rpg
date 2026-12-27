package com.lynhansmp.rpg.compat;

import com.lynhansmp.rpg.LynhanSmpRpg;
import com.lynhansmp.rpg.tooltip.TooltipData;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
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
import org.jetbrains.annotations.Nullable;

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

    private static boolean gunStatsInitialized;
    private static boolean gunStatsFailed;
    private static Class<?> gunStatsItemClass;
    private static Method gunGetProfile;
    private static Method gunCompose;
    private static Method shotValue;
    private static Method shotFireDelayTicks;
    private static Method gunProfileMagazineCapacity;
    private static Method gunProfileReloadTimeTicks;
    private static Method gunProfileModifierSlots;
    private static Constructor<?> gunContainerConstructor;
    private static Method gunContainerSize;
    private static Method gunContainerGetItem;
    private static Object shotDamage;
    private static Object shotProjectileCount;
    private static Object shotBulletSpeed;
    private static Object shotReloadSpeedMultiplier;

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

    public static List<TooltipData.Stat> collectGunStats(ItemStack stack, @Nullable LivingEntity player) {
        if (stack.isEmpty() || !ModList.get().isLoaded("irons_artifice")) return List.of();
        if (!gunStatsInitialized) {
            gunStatsInitialized = true;
            gunStatsFailed = !initGunStatsApi();
        }
        if (gunStatsFailed || gunStatsItemClass == null || !gunStatsItemClass.isInstance(stack.getItem())) {
            return List.of();
        }
        try {
            Object gunProfile = gunGetProfile.invoke(stack.getItem());
            Object shotProfile = gunCompose.invoke(null, player, gunProfile, stack);
            if (shotProfile == null) return List.of();
            double damage = ((Number) shotValue.invoke(shotProfile, shotDamage)).doubleValue();
            int projectileCount = ((Number) shotValue.invoke(shotProfile, shotProjectileCount)).intValue();
            double bulletSpeed = ((Number) shotValue.invoke(shotProfile, shotBulletSpeed)).doubleValue();
            double reloadSpeed = ((Number) shotValue.invoke(shotProfile, shotReloadSpeedMultiplier)).doubleValue();
            int fireDelayTicks = ((Number) shotFireDelayTicks.invoke(shotProfile)).intValue();
            int magazine = ((Number) gunProfileMagazineCapacity.invoke(gunProfile)).intValue();
            int reloadTicks = ((Number) gunProfileReloadTimeTicks.invoke(gunProfile)).intValue();

            List<TooltipData.Stat> stats = new ArrayList<>();
            if (projectileCount > 1) {
                addGunStat(stats, "stat.lynhansmp_rpg.gun_damage_per_bullet", damage, false);
                addGunStat(stats, "stat.lynhansmp_rpg.gun_bullet_count", projectileCount, false);
            } else {
                addGunStat(stats, "stat.lynhansmp_rpg.gun_damage", damage, false);
            }
            addGunStat(stats, "stat.lynhansmp_rpg.gun_bullet_speed", 100.0 * bulletSpeed / 12.0, true);
            if (fireDelayTicks > 0) {
                addGunStat(stats, "stat.lynhansmp_rpg.gun_fire_rate", 20.0 / fireDelayTicks, false);
            }
            if (reloadSpeed > 0.0) {
                addGunStat(stats, "stat.lynhansmp_rpg.gun_reload_time", (reloadTicks / 20.0) / reloadSpeed, false, "s");
            }
            addGunStat(stats, "stat.lynhansmp_rpg.gun_ammo_capacity", magazine, false);
            return List.copyOf(stats);
        } catch (ReflectiveOperationException | RuntimeException e) {
            LynhanSmpRpg.LOG.error("Iron's Artifice gun stats failed", e);
            return List.of();
        }
    }

    private static boolean initGunStatsApi() {
        try {
            Class<?> itemClass = Class.forName("io.redspace.irons_artifice.item.GunItem");
            Class<?> profileClass = Class.forName("io.redspace.irons_artifice.gun.GunProfile");
            Class<?> shotProfileClass = Class.forName("io.redspace.irons_artifice.gun.ShotProfile");
            Class<?> managerClass = Class.forName("io.redspace.irons_artifice.item.GunplayManager");
            Class<?> componentsClass = Class.forName("io.redspace.irons_artifice.data.ShotComponents");
            Class<?> componentTypeClass = Class.forName("io.redspace.irons_artifice.data.ComponentType");
            Class<?> containerClass = Class.forName("io.redspace.irons_artifice.menu.GunContainer");

            gunStatsItemClass = itemClass;
            gunGetProfile = itemClass.getMethod("getGun");
            gunCompose = managerClass.getMethod("compose", LivingEntity.class, profileClass, ItemStack.class);
            shotValue = shotProfileClass.getMethod("value", componentTypeClass);
            shotFireDelayTicks = shotProfileClass.getMethod("fireDelayTicks");
            gunProfileMagazineCapacity = profileClass.getMethod("magazineCapacity");
            gunProfileReloadTimeTicks = profileClass.getMethod("reloadTimeTicks");
            gunProfileModifierSlots = profileClass.getMethod("modifierSlots");
            gunContainerConstructor = containerClass.getDeclaredConstructor(ItemStack.class);
            gunContainerConstructor.setAccessible(true);
            gunContainerSize = containerClass.getMethod("getContainerSize");
            gunContainerGetItem = containerClass.getMethod("getItem", int.class);
            shotDamage = componentsClass.getField("DAMAGE").get(null);
            shotProjectileCount = componentsClass.getField("PROJECTILE_COUNT").get(null);
            shotBulletSpeed = componentsClass.getField("BULLET_SPEED").get(null);
            shotReloadSpeedMultiplier = componentsClass.getField("RELOAD_SPEED_MULTIPLIER").get(null);
            return true;
        } catch (Throwable t) {
            LynhanSmpRpg.LOG.error("Iron's Artifice gun stats API failed to resolve", t);
            return false;
        }
    }

    private static void addGunStat(List<TooltipData.Stat> stats, String key, double value, boolean percent) {
        addGunStat(stats, key, value, percent, null);
    }

    private static void addGunStat(List<TooltipData.Stat> stats, String key, double value, boolean percent,
                                    @Nullable String suffix) {
        if (!Double.isFinite(value)) return;
        stats.add(new TooltipData.Stat(Component.translatable(key), value, percent, null, true, null, suffix));
    }

    public static List<Component> collectGunModifierLines(ItemStack stack) {
        if (stack.isEmpty() || !ModList.get().isLoaded("irons_artifice")) return List.of();
        if (!gunStatsInitialized) {
            gunStatsInitialized = true;
            gunStatsFailed = !initGunStatsApi();
        }
        if (gunStatsFailed || gunStatsItemClass == null || !gunStatsItemClass.isInstance(stack.getItem())) {
            return List.of();
        }
        try {
            Object gunProfile = gunGetProfile.invoke(stack.getItem());
            int maxSlots = ((Number) gunProfileModifierSlots.invoke(gunProfile)).intValue();
            Object container = gunContainerConstructor.newInstance(stack);
            int containerSize = ((Number) gunContainerSize.invoke(container)).intValue();
            List<Component> lines = new ArrayList<>();
            int used = 0;
            for (int i = 0; i < containerSize; i++) {
                ItemStack modifier = (ItemStack) gunContainerGetItem.invoke(container, i);
                if (modifier == null || modifier.isEmpty()) continue;
                used++;
                lines.add(Component.literal(" * ").withStyle(ChatFormatting.DARK_GRAY)
                        .append(modifier.getHoverName().copy().withStyle(ChatFormatting.GRAY)));
            }
            List<Component> result = new ArrayList<>();
            result.add(Component.translatable("tooltip.lynhansmp_rpg.gun_modifiers", used, maxSlots)
                    .withStyle(ChatFormatting.GOLD));
            result.addAll(lines);
            return List.copyOf(result);
        } catch (ReflectiveOperationException | RuntimeException e) {
            LynhanSmpRpg.LOG.error("Iron's Artifice gun modifiers failed", e);
            return List.of();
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
