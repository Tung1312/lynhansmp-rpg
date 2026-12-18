package com.lynhansmp.rpg.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.lynhansmp.rpg.data.ModDataComponents;
import com.lynhansmp.rpg.tooltip.ItemDefinition;
import com.lynhansmp.rpg.tooltip.ItemDefinitionManager;
import com.lynhansmp.rpg.tooltip.TooltipData;
import io.wispforest.owo.ui.base.BaseOwoScreen;
import io.wispforest.owo.ui.component.ButtonComponent;
import io.wispforest.owo.ui.component.Components;
import io.wispforest.owo.ui.component.LabelComponent;
import io.wispforest.owo.ui.component.TextBoxComponent;
import io.wispforest.owo.ui.container.Containers;
import io.wispforest.owo.ui.container.FlowLayout;
import io.wispforest.owo.ui.core.HorizontalAlignment;
import io.wispforest.owo.ui.core.Insets;
import io.wispforest.owo.ui.core.OwoUIAdapter;
import io.wispforest.owo.ui.core.Sizing;
import io.wispforest.owo.ui.core.VerticalAlignment;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** In-game helper for assigning and exporting per-item rarity tags. */
public final class TooltipDebugScreen extends BaseOwoScreen<FlowLayout> {
    private static final List<String> RARITIES = List.of("common", "uncommon", "rare", "epic", "legendary", "mythic", "unique");
    private static final List<ResourceLocation> ITEM_IDS = BuiltInRegistries.ITEM.keySet().stream()
            .sorted(Comparator.comparing(ResourceLocation::toString))
            .toList();

    private ItemStack selectedStack = ItemStack.EMPTY;
    private String itemId = "minecraft:diamond_sword";
    private String rarity = "common";
    private boolean updatingFields;

    private TextBoxComponent itemBox;
    private LabelComponent itemInfoLabel;
    private LabelComponent rarityLabel;
    private LabelComponent statusLabel;

    public TooltipDebugScreen() {
        super(Component.literal("LynhanSMP Rarity Debug"));
        Minecraft mc = Minecraft.getInstance();
        ItemStack held = mc.player != null ? mc.player.getMainHandItem() : ItemStack.EMPTY;
        ItemStack initial = held.isEmpty() ? new ItemStack(Items.DIAMOND_SWORD) : held.copyWithCount(1);
        selectStack(initial);
    }

    @Override
    protected OwoUIAdapter<FlowLayout> createAdapter() {
        return OwoUIAdapter.create(this, Containers::verticalFlow);
    }

    @Override
    protected void build(FlowLayout root) {
        root.horizontalAlignment(HorizontalAlignment.LEFT);
        root.verticalAlignment(VerticalAlignment.TOP);
        root.padding(Insets.of(8));
        root.gap(6);

        FlowLayout itemRow = Containers.horizontalFlow(Sizing.fill(100), Sizing.content());
        itemRow.gap(4);
        itemBox = Components.textBox(Sizing.fixed(240), itemId);
        itemBox.setMaxLength(128);
        itemBox.onChanged().subscribe(value -> {
            if (updatingFields) return;
            String trimmed = value.trim();
            if (trimmed.equals(itemId)) return;
            ResourceLocation id = ResourceLocation.tryParse(trimmed);
            if (id != null && BuiltInRegistries.ITEM.getHolder(id).isPresent()) {
                selectItem(id);
            }
        });
        itemRow.child(Components.label(Component.literal("Item")))
                .child(asComponent(itemBox))
                .child(asComponent(button("Prev", () -> cycleItem(-1))))
                .child(asComponent(button("Next", () -> cycleItem(1))))
                .child(asComponent(button("Use Held", this::useHeldItem)));
        root.child(itemRow);

        itemInfoLabel = Components.label(Component.literal(""));
        root.child(itemInfoLabel);

        FlowLayout rarityRow = Containers.horizontalFlow(Sizing.fill(100), Sizing.content());
        rarityRow.gap(4);
        rarityLabel = Components.label(Component.literal(""));
        rarityRow.child(Components.label(Component.literal("Rarity")))
                .child(asComponent(button("<", () -> cycleRarity(-1))))
                .child(rarityLabel)
                .child(asComponent(button(">", () -> cycleRarity(1))))
                .child(asComponent(button("Apply to Held", this::applyRarityToHeld)))
                .child(asComponent(button("Copy Rarity Entry", this::copyRarityEntry)))
                .child(asComponent(button("Write to File", this::writeRarityEntry)));
        root.child(rarityRow);

        statusLabel = Components.label(Component.literal("Assign rarity to the preview item or copy its item definition entry."));
        root.child(statusLabel);
        refreshLabels();
    }

    private static ButtonComponent button(String label, Runnable action) {
        return Components.button(Component.literal(label), button -> action.run());
    }

    private static io.wispforest.owo.ui.core.Component asComponent(Object widget) {
        return (io.wispforest.owo.ui.core.Component) widget;
    }

    private void selectStack(ItemStack stack) {
        selectedStack = stack.copyWithCount(1);
        itemId = BuiltInRegistries.ITEM.getKey(selectedStack.getItem()).toString();
        String stored = TooltipRarity.effectiveRarity(selectedStack);
        rarity = stored != null && !stored.isBlank() ? stored : "common";
        refreshFields();
    }

    private void selectItem(ResourceLocation id) {
        BuiltInRegistries.ITEM.getHolder(id).ifPresent(holder -> selectStack(new ItemStack(holder.value())));
    }

    private void cycleItem(int delta) {
        if (selectedStack.isEmpty()) return;
        ResourceLocation current = BuiltInRegistries.ITEM.getKey(selectedStack.getItem());
        int index = ITEM_IDS.indexOf(current);
        selectItem(ITEM_IDS.get(Math.floorMod(index + delta, ITEM_IDS.size())));
        if (itemBox != null) {
            updatingFields = true;
            itemBox.text(itemId);
            updatingFields = false;
        }
    }

    private void useHeldItem() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        ItemStack held = mc.player.getMainHandItem();
        if (held.isEmpty()) {
            setStatus("Hand is empty");
            return;
        }
        selectStack(held);
        setStatus("Loaded held item");
    }

    private void cycleRarity(int delta) {
        int index = RARITIES.indexOf(rarity);
        if (index < 0) index = 0;
        rarity = RARITIES.get(Math.floorMod(index + delta, RARITIES.size()));
        if (!selectedStack.isEmpty()) {
            selectedStack.set(ModDataComponents.RARITY.get(), rarity);
        }
        refreshLabels();
    }

    private void applyRarityToHeld() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        ItemStack held = mc.player.getMainHandItem();
        if (held.isEmpty()) {
            setStatus("Hand is empty");
            return;
        }
        held.set(ModDataComponents.RARITY.get(), rarity);
        mc.player.setItemInHand(InteractionHand.MAIN_HAND, held);
        setStatus("Set rarity '" + rarity + "' on held item");
    }

    private void copyRarityEntry() {
        Gson gson = new Gson();
        String entry = gson.toJson(itemId) + ": " + gson.toJson(rarity);
        Minecraft.getInstance().keyboardHandler.setClipboard(entry);
        setStatus("Copied rarity entry for " + itemId);
    }

    private void writeRarityEntry() {
        ResourceLocation id = ResourceLocation.tryParse(itemId);
        if (id == null) {
            setStatus("Invalid item id");
            return;
        }
        ItemDefinition definition = ItemDefinitionManager.find(selectedStack);
        TooltipData tooltip = definition != null ? definition.tooltip() : null;
        String category = tooltip != null && tooltip.type() != null ? tooltip.type() : "item";
        Path path = itemDefinitionPath(id, category);
        if (path == null) {
            setStatus("Item source directory not found (source resources only)");
            return;
        }
        try {
            JsonObject root;
            if (Files.isRegularFile(path)) {
                root = JsonParser.parseString(Files.readString(path)).getAsJsonObject();
            } else {
                root = new JsonObject();
                root.addProperty("item", itemId);
            }
            root.addProperty("rarity", rarity);
            String json = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(root) + "\n";
            Files.createDirectories(path.getParent());
            Files.writeString(path, json);
            setStatus("Wrote rarity '" + rarity + "' to " + path.getFileName());
        } catch (IOException | RuntimeException e) {
            setStatus("Failed to write item definition: " + e.getMessage());
        }
    }

    private static Path itemDefinitionPath(ResourceLocation itemId, String category) {
        Path relative = Path.of("src/main/resources/data/lynhansmp_rpg/rpg/items/"
                + itemId.getNamespace() + "/" + category + "/" + itemId.getPath() + ".json");
        Path dir = Path.of("").toAbsolutePath();
        for (int i = 0; i < 4 && dir != null; i++, dir = dir.getParent()) {
            if (Files.isDirectory(dir.resolve("src/main/resources"))) return dir.resolve(relative);
        }
        return null;
    }

    private void refreshFields() {
        if (itemBox != null) {
            updatingFields = true;
            itemBox.text(itemId);
            updatingFields = false;
        }
        refreshLabels();
    }

    private void refreshLabels() {
        if (rarityLabel != null) rarityLabel.text(Component.literal("[" + rarity + "]"));
        if (itemInfoLabel != null) {
            itemInfoLabel.text(Component.literal(selectedStack.getHoverName().getString() + "  (" + itemId + ")"));
        }
    }

    private void setStatus(String message) {
        if (statusLabel != null) statusLabel.text(Component.literal(message));
    }
}
