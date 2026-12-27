package com.lynhansmp.rpg.block;

import com.lynhansmp.rpg.data.ModBlockEntities;
import com.lynhansmp.rpg.data.ModTags;
import com.lynhansmp.rpg.data.RarityDefaults;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class GemstoneStationBlockEntity extends BlockEntity implements Container {
    public static final int BASE_SLOT = 0;
    public static final int GEM_SLOTS = 4;
    public static final int SIZE = 1 + GEM_SLOTS;
    public static final Component TITLE = Component.translatable("container.lynhansmp_rpg.gemstone_station");
    private final NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);

    public GemstoneStationBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GEMSTONE_STATION.get(), pos, state);
    }

    public static int gemSlotCount(ItemStack base) {
        if (base.isEmpty()) {
            return 0;
        }
        return switch (RarityDefaults.effectiveRarity(base).toLowerCase(Locale.ROOT)) {
            case "rare" -> 1;
            case "epic" -> 2;
            case "legendary" -> 3;
            case "mythic" -> 4;
            default -> 0;
        };
    }

    public static boolean isGem(ItemStack stack) {
        return stack.is(ModTags.Items.GEMSTONES);
    }

    private void dropExcessGems() {
        int active = gemSlotCount(this.items.get(BASE_SLOT));
        for (int i = 1 + active; i < SIZE; i++) {
            ItemStack stack = this.items.get(i);
            if (stack.isEmpty()) {
                continue;
            }
            this.items.set(i, ItemStack.EMPTY);
            if (this.level != null && !this.level.isClientSide) {
                Containers.dropItemStack(this.level,
                        this.getBlockPos().getX() + 0.5,
                        this.getBlockPos().getY() + 0.5,
                        this.getBlockPos().getZ() + 0.5,
                        stack);
            }
        }
    }

    @Override
    public int getContainerSize() {
        return SIZE;
    }

    @Override
    public boolean isEmpty() {
        return this.items.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public ItemStack getItem(int slot) {
        return this.items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack removed = ContainerHelper.removeItem(this.items, slot, amount);
        if (!removed.isEmpty()) {
            if (slot == BASE_SLOT) {
                dropExcessGems();
            }
            this.setChanged();
        }
        return removed;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack removed = ContainerHelper.takeItem(this.items, slot);
        if (slot == BASE_SLOT && !removed.isEmpty()) {
            dropExcessGems();
        }
        return removed;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        this.items.set(slot, stack);
        if (slot == BASE_SLOT) {
            dropExcessGems();
        }
        this.setChanged();
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (slot == BASE_SLOT) {
            return true;
        }
        return slot < SIZE && slot <= gemSlotCount(this.items.get(BASE_SLOT)) && isGem(stack);
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        this.items.clear();
    }

    public Component getDisplayName() {
        return TITLE;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, this.items, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        ContainerHelper.loadAllItems(tag, this.items, registries);
    }
}
