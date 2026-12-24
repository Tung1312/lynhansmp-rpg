package com.lynhansmp.rpg.compat;

import com.lynhansmp.rpg.LynhanSmpRpg;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import top.theillusivec4.curios.api.event.CurioAttributeModifierEvent;

/** Keeps Cataclysm's ring_of_grudged bonus working after its duplicate "rings" slot is merged into "ring". */
public final class CataclysmRingCompat {
    private static final ResourceLocation RING_ID =
            ResourceLocation.fromNamespaceAndPath("cataclysm", "ring_of_grudged");
    private static final ResourceLocation ATTRIBUTE_ID =
            ResourceLocation.fromNamespaceAndPath("cataclysm", "additional_critical_damage");

    private CataclysmRingCompat() {}

    public static void register() {
        if (BuiltInRegistries.ITEM.containsKey(RING_ID)) {
            NeoForge.EVENT_BUS.addListener(CataclysmRingCompat::onAttributeModifiers);
        } else {
            LynhanSmpRpg.LOG.debug("Cataclysm ring compat skipped: item missing");
        }
    }

    private static void onAttributeModifiers(CurioAttributeModifierEvent event) {
        if (!"ring".equals(event.getSlotContext().identifier())) return;
        ItemStack stack = event.getItemStack();
        if (!RING_ID.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()))) return;
        Holder<Attribute> attribute = BuiltInRegistries.ATTRIBUTE.getHolder(ATTRIBUTE_ID).orElse(null);
        if (attribute != null) {
            event.addModifier(attribute, new AttributeModifier(event.getId(), 10.0,
                    AttributeModifier.Operation.ADD_VALUE));
        }
    }
}
