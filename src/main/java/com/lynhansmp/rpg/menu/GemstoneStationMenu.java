package com.lynhansmp.rpg.menu;

import com.lynhansmp.rpg.block.GemstoneStationBlockEntity;
import com.lynhansmp.rpg.data.ModBlocks;
import com.lynhansmp.rpg.data.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class GemstoneStationMenu extends AbstractContainerMenu {
    private static final int STATION_SLOTS = GemstoneStationBlockEntity.SIZE;
    private static final int PANEL_WIDTH = 176;
    private static final int SLOT_SIZE = 18;

    private final Container container;
    private final ContainerLevelAccess access;
    private int gemSlotCount;

    public GemstoneStationMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(id, inventory, buf.readBlockPos());
    }

    public GemstoneStationMenu(int id, Inventory inventory, BlockPos pos) {
        this(id, inventory, resolveContainer(inventory, pos), ContainerLevelAccess.create(inventory.player.level(), pos));
    }

    private GemstoneStationMenu(int id, Inventory inventory, Container container, ContainerLevelAccess access) {
        super(ModMenus.GEMSTONE_STATION.get(), id);
        this.container = container;
        this.access = access;
        this.gemSlotCount = getGemSlotCount();

        this.addSlot(createBaseSlot());
        int startX = gemSlotStartX(this.gemSlotCount);
        for (int i = 0; i < GemstoneStationBlockEntity.GEM_SLOTS; i++) {
            this.addSlot(createGemSlot(i, startX + i * SLOT_SIZE));
        }

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(inventory, col, 8 + col * 18, 142));
        }
    }

    private static int gemSlotStartX(int count) {
        return (PANEL_WIDTH - count * SLOT_SIZE) / 2 + 1;
    }

    private Slot createBaseSlot() {
        return new Slot(this.container, GemstoneStationBlockEntity.BASE_SLOT, 80, 50) {
            @Override
            public int getMaxStackSize() {
                return 1;
            }
        };
    }

    private Slot createGemSlot(int gemIndex, int x) {
        return new Slot(this.container, GemstoneStationBlockEntity.BASE_SLOT + 1 + gemIndex, x, 27) {
            @Override
            public boolean isActive() {
                return gemIndex < GemstoneStationMenu.this.getGemSlotCount();
            }

            @Override
            public boolean mayPlace(ItemStack stack) {
                return isActive() && GemstoneStationBlockEntity.isGem(stack);
            }

            @Override
            public boolean mayPickup(Player player) {
                return isActive();
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        };
    }

    private static Container resolveContainer(Inventory inventory, BlockPos pos) {
        if (inventory.player.level().getBlockEntity(pos) instanceof Container container) {
            return container;
        }
        return new SimpleContainer(STATION_SLOTS);
    }

    public int getGemSlotCount() {
        return GemstoneStationBlockEntity.gemSlotCount(
                this.container.getItem(GemstoneStationBlockEntity.BASE_SLOT));
    }

    /** Rebuilds gem slots when active count changes so they stay centered; slot indices stay unchanged. */
    public void syncGemSlotPositions() {
        int count = getGemSlotCount();
        if (count == this.gemSlotCount) {
            return;
        }
        this.gemSlotCount = count;
        int startX = gemSlotStartX(count);
        for (int i = 0; i < GemstoneStationBlockEntity.GEM_SLOTS; i++) {
            Slot slot = createGemSlot(i, startX + i * SLOT_SIZE);
            slot.index = GemstoneStationBlockEntity.BASE_SLOT + 1 + i;
            this.slots.set(GemstoneStationBlockEntity.BASE_SLOT + 1 + i, slot);
        }
    }

    @Override
    public void broadcastChanges() {
        syncGemSlotPositions();
        super.broadcastChanges();
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(this.access, player, ModBlocks.GEMSTONE_STATION.get());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack result = slot.getItem().copy();
        ItemStack stack = slot.getItem();
        if (index < STATION_SLOTS) {
            if (!this.moveItemStackTo(stack, STATION_SLOTS, this.slots.size(), false)) {
                return ItemStack.EMPTY;
            }
        } else if (GemstoneStationBlockEntity.isGem(stack)) {
            if (!this.moveItemStackTo(stack, 1, STATION_SLOTS, false)
                    && !this.moveItemStackTo(stack, 0, 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (!this.moveItemStackTo(stack, 0, 1, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        if (stack.getCount() == result.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        return result;
    }
}
