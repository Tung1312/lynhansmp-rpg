package com.lynhansmp.rpg.mixin;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.world.entity.EntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.theillusivec4.curios.api.type.ISlotType;
import top.theillusivec4.curios.common.data.CuriosEntityManager;

/** Hides Cataclysm's duplicate "rings" slot and maps its "waist" slot to the base "belt" slot. */
@Mixin(value = CuriosEntityManager.class, remap = false)
public abstract class CuriosEntityManagerMixin {
    @Inject(method = "getEntitySlots", at = @At("RETURN"), cancellable = true, remap = false)
    private void lynhansmp$removeRenamedSlots(EntityType<?> type,
                                              CallbackInfoReturnable<Map<String, ISlotType>> cir) {
        Map<String, ISlotType> slots = cir.getReturnValue();
        if (slots != null && (slots.containsKey("rings") || slots.containsKey("waist"))) {
            Map<String, ISlotType> filtered = new LinkedHashMap<>(slots);
            filtered.remove("rings");
            filtered.remove("waist");
            cir.setReturnValue(Collections.unmodifiableMap(filtered));
        }
    }
}
