package com.lynhansmp.rpg.data;

import com.lynhansmp.rpg.LynhanSmpRpg;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/** Template class registry; classes currently only select their class and skill textures. */
public final class RpgClasses {
    public record ClassDef(String id, ResourceLocation icon, ResourceLocation skillIcon) {
        public String nameKey() {
            return "class.lynhansmp_rpg." + id;
        }

        public String skillKey() {
            return "class.lynhansmp_rpg." + id + ".skill";
        }

        public String descriptionKey() {
            return "class.lynhansmp_rpg." + id + ".desc";
        }

        public String skillDescriptionKey() {
            return "class.lynhansmp_rpg." + id + ".skill_desc";
        }

        public Component name() {
            return Component.translatable(nameKey());
        }

        public Component skillName() {
            return Component.translatable(skillKey());
        }

        public Component description() {
            return Component.translatable(descriptionKey());
        }

        public Component skillDescription() {
            return Component.translatable(skillDescriptionKey());
        }
    }

    private static final Map<String, ClassDef> CLASSES = new LinkedHashMap<>();
    private static final Map<String, String> ALIASES = Map.of("enchater", "enchanter");

    static {
        add("berserker", "berserker", "berserker_thirst_for_blood");
        add("tanker", "tanker", "tanker_protector_aura");
        add("mage", "mage", "mage_arcane_power");
        add("enchanter", "enchanter", "enchanter_blessing_steps");
        add("archer", "archer", "archer_rain_arrow");
        add("marksman", "marksman", "marksman_trickshot_master");
    }

    private RpgClasses() {}

    private static void add(String id, String icon, String skillIcon) {
        CLASSES.put(id, new ClassDef(id,
                texture("class/" + icon),
                texture("class/class_ability/" + skillIcon)));
    }

    private static ResourceLocation texture(String path) {
        return ResourceLocation.fromNamespaceAndPath(LynhanSmpRpg.MOD_ID, "textures/" + path + ".png");
    }

    @Nullable
    public static ClassDef find(@Nullable String raw) {
        if (raw == null || raw.isBlank()) return null;
        String id = raw.trim().toLowerCase(Locale.ROOT);
        id = ALIASES.getOrDefault(id, id);
        return CLASSES.get(id);
    }

    public static Collection<ClassDef> all() {
        return CLASSES.values();
    }

    public static List<String> ids() {
        return List.copyOf(CLASSES.keySet());
    }
}
