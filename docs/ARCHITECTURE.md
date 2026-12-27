# Kiến trúc

> Cập nhật: 2026-12-18. Xem [`../AGENTS.md`](../AGENTS.md) để có hướng dẫn thao tác nhanh cho AI Agent.

## Tổng quan

LynhanSMP RPG là **mod tích hợp/gắn kết** cho modpack LynhanSMP. Kiến trúc chia thành 4 lớp:

1. **Bootstrap & tích hợp** (`LynhanSmpRpg`, `compat/`, `mixin/`): đăng ký data component, payload, reload/sync;
   can thiệp hành vi mod đích qua Mixin/event hook; đăng ký hiệu ứng Obscure.
2. **Dữ liệu RPG** (`tooltip/`, `data/`, `network/`): item definition + rarity definition từ datapack server,
   parse/validate, lưu state và sync raw snapshot sang client.
3. **Trình bày** (`client/`, `client/effect/`): tooltip, badge, HUD health/mana, keybind, debug UI,
   hiệu ứng tooltip Obscure.
4. **Tài nguyên** (`assets/`, `data/`): JSON definition, lang, texture badge/HUD, asset Obscure sinh sẵn.

Nguyên tắc xuyên suốt:

- Can thiệp mod khác phải **optional-safe**: guard bằng `ModList.isLoaded(...)` hoặc `ObscureMixinPlugin`.
- Dữ liệu item/rarity là **server-authoritative**; client chỉ nhận snapshot đã sync và render.
- Rarity có thể override theo từng `ItemStack` qua DataComponent; default lấy từ item definition.
- Tooltip/rarity/badge là một phần tính năng; các mixin sửa hành vi mod khác (Unraveling learn gate,
  Iron's mana bar, scroll name, Obscure header/style, ...) là phần cốt lõi của mod.

## Trạng thái hiện tại

### Luồng dữ liệu server → client

```text
data/<namespace>/rpg/items/<mod_id>/<category>/<item_path>.json   (server datapack)
data/<namespace>/rpg/rarity_definitions/<rarity>.json             (server datapack)
        │
        ▼
RpgDataReloadListener (server, AddReloadListenerEvent; quét đệ quy, tạo raw JSON snapshot)
        │ currentPayload
        ▼ OnDatapackSyncEvent (join / reload)
RpgDataSync → RpgDataSyncPayload (playToClient, map raw JSON string)
        │ client enqueueWork
        ▼
ItemDefinitionManager.applySynced
        ├── parse tất cả item file (file lỗi bị skip + log error; duplicate bị ghi đè + log warn)
        ├── definitions = map tất cả definition (kể cả disabled) cho TooltipDebugScreen
        ├── lọc enabled != false
        ├── RarityDefaults.applySynced(enabled, rawRarityDefinitions)
        │     ├── default rarity theo item
        │     └── accent / style_theme / progression theo rarity definition
        └── TooltipManager.applyDefinitions(enabled) (sort priority giảm dần; find exact item id)
        │
        ▼
Client render tooltip/HUD từ snapshot đã sync
```

### Luồng render tooltip

```text
TooltipOverrideHandler (ItemTooltipEvent):
  - nếu Alt (TooltipDebug.showVanilla): bỏ qua
  - đổi màu dòng tên item theo rarity hiệu lực
  - nếu replace_vanilla: xóa các dòng text sau title

TooltipGatherHandler (RenderTooltipEvent.GatherComponents):
  - nếu Alt: clear SpellTooltipState, bỏ qua
  - TooltipManager.find(stack) → nếu không có TooltipData: clear state, bỏ qua
  - reset ObscureTooltipCenter contentWidth
  - nếu replace_vanilla: xóa text component gốc sau title
  - collectSpells (Iron's, nếu có)
  - SpellTooltipState.update chỉ khi item là spellbook; item khác clear
  - buildBody:
      stats auto = IronsSpellbooksCompat.collectStats (spellbook) + ItemStatsReader.read
                   + CuriosCompat.collectStats (nếu có Curios)
      slotLines cho type "accessory" (Curios)
      imbueLines + orbTooltipLines từ Iron's (nếu có)
      manual stats theo mode manual / auto_and_manual
      accent = TooltipRarity.accent(stack)
      enchantmentLine
  - đăng ký LynhanTooltipBody như tooltip element nếu không rỗng

ClientLynhanTooltipBody (ClientTooltipComponent):
  - layout single-pass; width lấy max, wrap passive/lore, tối đa ~1/3 chiều rộng GUI
  - stats 2 cột; value căn phải theo content width thực tế Obscure
  - passive bullet ✦ màu accent; lore; enchantment xanh
  - spellbook grid + highlight spell chọn; imbued/scroll spell rows
  - spell chưa học: grayscale icon + qmark overlay, tên xám, ẩn school/stats/description
  - badge type/school/rarity qua TagBadgeRenderer
```

### Lớp tích hợp — Mixin & event hook

| Mixin / Hook | Target | Hành vi | Guard |
| --- | --- | --- | --- |
| `ItemNameMixin` | `Item#getName` (vanilla) | Trả `Component.translatable(item.getDescriptionId(stack))`, ẩn hậu tố `+N` của Iron's. **Có tác dụng phụ toàn cục**: mọi Item khi có Iron's đều mất custom name/rename | `ObscureMixinPlugin` (`ironsPresent`) |
| `ScrollNameMixin` | `io.redspace.ironsspellbooks.item.Scroll#getName` | Mọi spell scroll trả `item.lynhansmp_rpg.magic_scroll` | plugin (`io.redspace.*`) |
| `ImbuedSpellMixin` | `AbstractSpell#attemptInitiateCast`, `isLearned` | `begin(castSource == SWORD)` ở HEAD `attemptInitiateCast`, `end()` ở RETURN; trong context `isLearned` trả `true` | plugin (`io.redspace.*`) |
| `UnravelingSpellsMixin` | `SpellLearningHelper` | Trong `ImbuedSpellContext`: `usesCustomLearning=false`, `isLearned=true`, `isLearnedAtLevel=true`; ngoài context `shouldObfuscate` luôn trả `false` | plugin (`org.holy.unraveling_spells.*`) |
| `ManaBarOverlayMixin` | `ManaBarOverlay` | `shouldShowManaBar` = `!spectator`; `getBarY` +6px | plugin (`io.redspace.*`) |
| `HeaderComponentMixin` | `dev.obscuria.tooltips.client.component.HeaderComponent` | `getWidth` +4px và min width theo badge +8; `renderText` dịch X +4px; `getHeight` tối thiểu cho badge; `renderImage` vẽ separator/badge; redirect delimiter dùng content width | plugin (`dev.obscuria.tooltips.*`) |
| `TooltipDefinitionMixin` | `TooltipDefinition.aggregateStyleFor` | Merge `ObscureTooltipsCompat.styleFor(stack)` vào style Obscure | plugin |
| `TooltipRendererMixin` | `TooltipRenderer.render` | Redirect `TooltipHelper.widthOf` để lưu content width vào `ObscureTooltipCenter` | plugin |
| `ClientSetup` | NeoForge client events | Đăng ký keybind `F8`, tooltip component factory, GUI layer `health_bar` trên `ARMOR_LEVEL`, wrap `SELECTED_ITEM_NAME` dịch lên 10px, ẩn `PLAYER_HEALTH`/`ARMOR_LEVEL`/`FOOD_LEVEL` (cộng bù `rightHeight += 10`) | luôn chạy phía client |
| `SpellKeyHandler` | `InputEvent.Key` | `F9` toggle mô tả spell; `Ctrl` trái/phải gọi `SpellTooltipState.next()` | luôn chạy phía client |

Lưu ý vận hành:

- `ObscureMixinPlugin` được đặt tên theo Obscure nhưng guard cả Iron's và Unraveling; kiểm tra class tồn tại
  trên classloader, **không kiểm tra API/version**.
- Các target ngoài Minecraft dùng `@Mixin(..., remap = false)`.
- `CompatLoader`/`CompatModule` là extension point setup lúc `FMLCommonSetupEvent` (qua `enqueueWork`),
  chạy try/catch từng module để lỗi một module không kéo sập pack. Hiện `MODULES` đang rỗng; các compat
  hiện tại là utility static được handler gọi trực tiếp với `ModList` guard.

### Các thành phần chính

| Thành phần | Vai trò |
| --- | --- |
| `LynhanSmpRpg` | Entry `@Mod`: đăng ký `ModDataComponents`, payload `rpg_data_sync`, reload listener, datapack sync, `CompatLoader`; đăng ký effect Obscure khi client có Obscure |
| `block/GemstoneStationBlock` + `GemstoneStationBlockEntity` | Block `EntityBlock` mở menu khi chuột phải; block entity là `Container` 5 ô (1 ô item cơ bản + 4 ô gem), lưu NBT, drop item khi phá block |
| `menu/GemstoneStationMenu` | Menu bàn gem: ô cơ bản (80,50), 4 ô gem (x=53+i*18, y=27) kích hoạt theo rarity item cơ bản (rare 1/epic 2/legendary 3/mythic 4), chỉ nhận item tag `lynhansmp_rpg:gemstones`, shift-click logic |
| `client/GemstoneStationScreen` | GUI 176×166 chỉ panel chính + khung ô cơ bản/ô gem active, title căn giữa màu `0xF0E0C0` |
| `data/ModBlocks` / `ModBlockEntities` / `ModMenus` / `ModTags` | Đăng ký block, block entity type, menu type `gemstone_station`, tag item `lynhansmp_rpg:gemstones` (chứa 50 gem) |
| `data/ModItems` / `ModCreativeTabs` | Đăng ký block item và các item mod gốc (`gold_coin`, `coin_bag`, `rarity_upgrader`, 10 loại gem × 5 cấp); creative tab `lynhansmp_rpg` |
| `tooltip/ItemDefinition` | Record dữ liệu item đã parse: `item`, `rarity` default (nullable), `tooltip` (nullable), `enabled` |
| `tooltip/ItemDefinitionParser` | Parse schema item; legacy `§`/`&`, `\n`, text component; validate `stats.mode`/`manual`/`format`/`color` |
| `tooltip/ItemDefinitionManager` | Parse raw JSON map đã sync; giữ tất cả definition; chỉ `enabled != false` vào `RarityDefaults` + `TooltipManager`; log lỗi/duplicate |
| `tooltip/TooltipData` | Record phần hiển thị: item, priority, replace_vanilla, lore, passive, type, stats config; `Stat` format/breakdown |
| `tooltip/TooltipManager` | Sort tooltip definition theo priority giảm dần; `find(ItemStack)` khớp exact item id |
| `client/TooltipOverrideHandler` | Đổi màu title theo rarity; xóa line vanilla sau title khi `replace_vanilla` |
| `client/TooltipGatherHandler` | Dựng body, chọn stats auto/manual/hybrid, collect spells/imbue/orb/slot lines, đăng ký body component |
| `client/LynhanTooltipBody` | Record dữ liệu render body (stats, auto stats, spells, selected spell, imbue lines, accent, enchantment line, ...) |
| `client/ClientLynhanTooltipBody` | Render body tự co giãn: stats 2 cột, passive `✦`, lore, enchant, spellbook grid, imbued/scroll rows, icon grayscale + qmark, badge |
| `client/ItemStatsReader` | Đọc attribute modifiers + enchantment attribute/damage effects; gộp breakdown base/enchant/upgrade; Attack Damage/Speed là flat |
| `client/TooltipRarity` | Resolve rarity hiệu lực (scroll lấy rarity spell), accent, màu tên item theo rarity |
| `client/HealthBarOverlay` | Vẽ health/absorption/armor bar riêng tại vị trí khớp mana bar Iron's; xử lý poison/wither/frozen/underwater |
| `client/ClientSetup` | Client event: keybind F8, tooltip factory, GUI layers, ẩn HUD vanilla |
| `client/TooltipDebugScreen` | UI owo-lib (F8): chọn item, gán rarity, `Apply to Held`, `Copy Rarity Entry`, `Write to File` |
| `client/SpellTooltipState` + `SpellKeyHandler` + `SpellDescriptionToggle` | Chọn spell spellbook (`Ctrl`), toggle mô tả (`F9`) |
| `client/GrayscaleSpellIcons` | Cache `DynamicTexture` icon grayscale cho spell chưa học |
| `client/TagBadgeRenderer` | Vẽ badge PNG type/rarity/school, cache width ảnh, cảnh báo nếu thiếu file |
| `client/TooltipDebug` | `showVanilla()` khi giữ `Alt` |
| `client/ObscureTooltipCenter` | Giữ content width thực tế từ Obscure để header/body dùng chung |
| `client/effect/*` | `HexColor`, `MotesEffect`, `OrbitEffect` triển khai `TooltipEffect` của Obscure |
| `compat/IronsSpellbooksCompat` | Đọc spell từ `ISpellContainer`/`UniqueSpellBook`, spell stats/cooldown, scroll rarity/school, Spell Slots, imbue line, upgrade bonus/orb lines |
| `compat/CuriosCompat` | Đọc attribute modifiers theo slot hợp lệ từ `CuriosApi.getItemStackSlots`; xử lý upgrade slot Iron's, `SlotAttribute`, percentage; slot lines cho accessory |
| `compat/UnravelingSpellsCompat` | Đọc trạng thái học theo API Unraveling (`isLearned`/`isLearnedAtLevel`/`studying_by_levels`) |
| `compat/ImbuedSpellContext` | `ThreadLocal<Boolean>` đánh dấu đang initiate cast từ imbued item (`CastSource.SWORD`) |
| `compat/ObscureTooltipsCompat` | Resolve style `<style_theme>_<rarity>` (scroll ưu tiên theme school), tint viền `ColorRectPanel` theo accent rarity |
| `compat/ObscureTooltipEffects` | Đăng ký `lynhansmp_rpg:motes`, `lynhansmp_rpg:orbit` vào `TooltipRegistries.TOOLTIP_EFFECT_TYPE` |
| `compat/CompatLoader` / `CompatModule` | Extension point cho compat module optional; chạy khi `FMLCommonSetupEvent`, cô lập lỗi từng module |
| `data/ModDataComponents` | DataComponent `lynhansmp_rpg:rarity` (`String`, persistent + network synchronized) |
| `data/RarityDefaults` | Default rarity theo item; parse/validate rarity definitions; `effectiveRarity`, `accentFor`, `styleThemeFor`, progression/`nextRarity`/`upgradeStackRarity` |
| `data/RpgDataReloadListener` | Server reload listener đọc `rpg/items` + `rpg/rarity_definitions`, lưu snapshot raw JSON |
| `data/RpgDataSync` | Gửi payload khi `OnDatapackSyncEvent` (player join, `/reload`) |
| `network/RpgDataSyncPayload` | Payload `lynhansmp_rpg:rpg_data_sync` chứa 2 map raw JSON string; decode giới hạn 4096 entry/map |
| `mixin/*` | Các mixin can thiệp mod đích/vanilla (xem bảng trên) |

### Schema dữ liệu datapack hiện tại

Thư mục gốc: `data/<namespace>/rpg/` (namespace mặc định `lynhansmp_rpg`, loader quét mọi namespace).

```text
data/lynhansmp_rpg/rpg/
├── items/
│   └── <mod_id>/<category>/<item_path>.json  # một file định nghĩa đầy đủ cho item; category = tooltip.type
├── rarity_definitions/
│   └── <rarity>.json                         # accent, progression, style_theme
└── (definition tạm tắt đặt ngay trong items/<mod_id>/<category>/ với "enabled": false)
```

Ví dụ item file:

```json
{
  "item": "irons_spellbooks:hellrazor",
  "enabled": true,
  "rarity": "epic",
  "tooltip": {
    "type": "weapon",
    "priority": 10,
    "replace_vanilla": true,
    "lore": ["&7Dòng lore tùy chọn"],
    "passive": ["&7Passive text..."],
    "stats": {
      "mode": "auto",
      "attribute_tooltips": false,
      "manual": [
        { "label": "Attack Damage", "value": 12.5, "format": "flat", "color": "#55ff55" }
      ]
    }
  }
}
```

- `item`: bắt buộc, id item duy nhất mà file quản lý.
- `enabled`: tùy chọn, mặc định `true`; `false` giữ file để review nhưng loại definition khỏi `RarityDefaults` và
  `TooltipManager`.
- `rarity`: rarity default của item (ví dụ `rare`, `epic`); `null`/bỏ trống nếu rarity động, như scroll (`scroll`
  hiện khai báo `common` làm fallback vì `TooltipRarity` ưu tiên rarity của spell).
- `tooltip`: tùy chọn; nếu có thì override tooltip và có các field:
  - `type`: badge type và category thư mục (`spellbook`, `weapon`, `armor`, `shield`, `accessory`, `ring`,
    `necklace`, `scroll`, `firearm`, `cosmetic`, `tool`, `utility`, ...).
  - `priority`: mặc định `0` (cao hơn thắng khi sort; hiện `find` vẫn khớp exact item id nên priority chủ yếu
    cho tương thích danh sách).
  - `replace_vanilla`: mặc định `true` — xóa line vanilla sau tên item.
  - `lore`: string hoặc mảng string/component; render text thường sau stats/passive; hỗ trợ xuống dòng bằng `\n`.
  - `passive`: string hoặc mảng string/component; render bullet `✦` màu accent; hỗ trợ xuống dòng bằng `\n`.
  - `stats`: cấu hình stats:
    - `mode`: `"auto"` (mặc định — đọc attribute/Curios + Iron's stats), `"manual"` (chỉ dùng `manual`),
      hoặc `"auto_and_manual"` (auto + manual).
    - `attribute_tooltips`: mặc định `false` — bật để thêm dòng `AttributeUtil.applyModifierTooltips`.
    - `manual`: mảng stat tự khai báo, mỗi entry gồm `label` (text/component), `value` (số),
      `format` (`"number"`, `"percent"`, `"flat"`; mặc định `"number"`), `color` (hex tùy chọn).
      Không được dùng `manual` khi `mode = "auto"` (parser báo lỗi).
- Không còn `style` trong item file: style resolve theo rarity (`rarity_definitions/<rarity>.json` →
  `style_theme` + suffix rarity hiệu lực; scroll ưu tiên theme theo school).
- `rarity_definitions/<rarity>.json`:
  - `accent`: màu accent hex dùng chung cho tooltip của rarity (body, bullet passive và viền panel Obscure).
  - `progression`: số thứ tự tiến trình hoặc `null` (ngoài tiến trình).
  - `style_theme`: theme Obscure dùng cho rarity (mặc định `arcane` khi thiếu; data hiện dùng
    `wimpy`/`nature`/`diamond`/`arcane`/`legendary`/`blood`/`void` theo màu accent).
- Tiến trình hiện tại: `common`=0 → `uncommon`=1 → `rare`=2 → `epic`=3 → `legendary`=4 → `mythic`=5;
  `unique`=`null` ngoài tiến trình; cap nâng rarity là `mythic`.
- `RarityDefaults` cung cấp `isProgressionRarity`, `progressionOrder`, `nextRarity`, `upgradeStackRarity(ItemStack)`;
  nâng rarity là no-op với rarity ngoài tiến trình hoặc đã chạm `mythic`.
- Loader quét `rpg/items` và `rpg/rarity_definitions` bằng `SimpleJsonResourceReloadListener.scanDirectory`;
  external datapack có thể thêm file dưới namespace của mình hoặc override cùng resource id.

### Số lượng dữ liệu / tài nguyên hiện tại

- Item definition: 298 file — `irons_spellbooks` 112, `cataclysm` 51, `legendary_monsters` 39,
  `irons_artifice` 10, `ec_ad` 33, `archaion` 2, `lynhansmp_rpg` 51 (material: `rarity_upgrader` + 50 gem).
- Recipe: 40 file shaped 3×3 nâng cấp gem (`data/lynhansmp_rpg/recipe/<id>.json`).
- Rarity definition: 7 file.
- Asset Obscure: `assets/lynhansmp_rpg/tooltips/element/` gồm 17 theme × 7 rarity (panel/effect/style) +
  effect `locked_shimmer`, icon `burst`/`spin`.
- Texture: `assets/lynhansmp_rpg/textures/` (số nhiều) với `gui/`, `tags/{rarity,school,type}/`, `tooltips/qmark.png`.
- Lang: `en_us.json`, `vi_vn.json` (key như `item.lynhansmp_rpg.magic_scroll`, keybind debug).

### Style và hiệu ứng Obscure Tooltips

- 17 theme: `flame`, `frost`, `lightning`, `holy`, `blood`, `void`, `arcane`, `nature`, `eldritch`, `gold`,
  `diamond`, `netherite`, `legendary`, `copper`, `iron`, `rotten`, `wimpy`.
- 7 rarity: `common`, `uncommon`, `rare`, `epic`, `legendary`, `mythic`, `unique`.
- Style id resolve: `<style_theme>_<rarity>`; scroll map school → theme:
  `fire→flame`, `ice→frost`, `lightning→lightning`, `holy→holy`, `ender→void`, `blood→blood`,
  `evocation→arcane`, `nature→nature`, `eldritch→eldritch`.
- Phân tầng hiệu ứng:
  - common: không hiệu ứng
  - uncommon: `shimmer_soft`
  - rare: `shimmer` + `motes`
  - epic: `shimmer` + `motes` + `orbit`
  - legendary: `shimmer` + `motes` + `orbit` + `ray_glow`
  - mythic/unique: thêm `inward_particle`
- Icon: `burst` cho epic, `spin` cho legendary/mythic/unique.
- Hiệu ứng riêng của mod: `lynhansmp_rpg:motes` (renderBack), `lynhansmp_rpg:orbit` (renderIcon).
- Style thực tế resolve theo stack lúc render: rarity hiệu lực lấy từ component/default item definition
  (scroll lấy rarity của spell), theme lấy từ `style_theme` của rarity definition (scroll ưu tiên theme
  theo school). Viền panel lấy `accent` của rarity hiệu lực (giữ alpha của panel gốc).

### Điểm mạnh

- Lớp tích hợp can thiệp sâu vào mod đích (logic học spell, tên item/scroll, mana bar, Obscure render)
  nhưng vẫn optional-safe nhờ mixin plugin/`ModList`.
- Data-driven server-side: thêm item/tooltip/rarity trong datapack không cần code; style dùng chung theo theme/rarity.
- Sync khi join và `/reload`: client nhận snapshot tooltip/rarity mới mà không cần resource pack riêng.
- Hoạt động không cần Obscure/owo/Iron's: các compat được guard bằng `ModList.isLoaded` / mixin plugin.
- Rarity và một phần stats đã theo item instance/component, sẵn sàng cho modifier sau này.
- Không hard-code stats trong tooltip data; Curio/Item attribute được đọc đúng slot; breakdown base/enchant/upgrade.
- Debug UI owo giúp gán rarity và ghi trực tiếp field `rarity` trong item definition nguồn.

### Giới hạn hiện tại

- Definition đã server-authoritative và sync qua một payload snapshot; nếu dữ liệu lớn gần giới hạn payload
  (~1 MiB) cần chia batch.
- Default rarity không gắn vào default DataComponent lúc startup; item cũ đã lưu component rarity từ world cũ
  sẽ ưu tiên giá trị đã lưu đó thay vì default mới trong datapack.
- Chưa có dữ liệu modifier/nâng cấp hoàn chỉnh; mới là DataComponent rarity + hiển thị.
- Chưa có gameplay stat/modifier/skill thực sự.
- Chưa có test tự động.
- Mixin vào mod ngoài (Obscure/Iron's/Unraveling) phụ thuộc phiên bản; cần kiểm tra lại khi nâng cấp dependency.
- `ObscureMixinPlugin` chỉ kiểm tra class tồn tại, không kiểm tra signature/version API.
- `ItemNameMixin` can thiệp `Item#getName` toàn cục khi có Iron's, có thể ảnh hưởng custom name/rename của
  mọi item; cần cân nhắc nếu mở rộng hành vi này.
- `CompatLoader.MODULES` hiện rỗng; các compat hiện tại được gọi trực tiếp từ handler có guard.
- Debug UI `Write to File` ghi trực tiếp vào source `data/.../items/...` của repo; cẩn thận khi dùng.
- Không còn schema legacy `items`/`style`/`auto_stats`/`skills`/`passives`; item definition mới gộp rarity +
  tooltip. Scroll vẫn lấy rarity động từ spell qua `TooltipRarity`.

## Kiến trúc đích

### Nguyên tắc

1. **Server là nguồn sự thật** cho chỉ số, modifier, nâng cấp và nội dung gameplay.
2. **Client chỉ render** dữ liệu đã được sync; không tính toán giá trị gameplay cuối cùng.
3. **Definition tĩnh** nằm trong datapack của server.
4. **Dữ liệu từng item instance** nằm trong DataComponent gắn trên `ItemStack`.
5. **Tích hợp mod đích** là optional-safe, có tài liệu hành vi và guard rõ ràng.

### Phân tách dữ liệu

| Loại | Ví dụ | Nơi lưu | Ai sửa |
| --- | --- | --- | --- |
| Item definition | item, rarity default, tooltip (type, priority, lore, passive, stats) | Server datapack | Datapack/admin |
| Base stats | attack power gốc, mana cost gốc | Server datapack, có thể snapshot vào instance | Server |
| Instance data | rarity, roll chỉ số, modifier, cấp nâng cấp | `ItemStack` DataComponent (ví dụ `lynhansmp_rpg:rarity`) | Server only |
| Render model | component đã parse, tooltip lines | Client memory | Sinh ra từ definition + instance data |

### Luồng đề xuất

```text
Server datapack
  data/lynhansmp_rpg/.../items/*.json
        │
        ▼
RpgDataReloadListener / ItemDefinitionManager (server)
        │  OnDatapackSyncEvent
        ▼
RpgDataSyncPayload (definitions đã serialize)
        │
        ▼
ClientItemDefinitionManager (hiện ItemDefinitionManager dùng chung)
        │
        ├── ItemStack.get(ModDataComponents.RARITY) / ITEM_DATA ← sync qua component patch
        │
        ▼
ItemTooltipEvent / GatherComponents
        │
        ├── resolve definition theo item
        ├── áp instance data (rarity/modifier/upgrade/roll)
        ├── build tooltip render model
        └── Obscure style/effects nếu mod có mặt
```

### Thành phần dự kiến

- `data/ItemInstanceData` (tên tạm): record codec gắn vào DataComponent ngoài `RARITY`.
- `data/ServerItemDefinitionManager` tách khỏi client nếu cần state riêng server.
- `client/ClientItemDefinitionManager` nếu cần tách state render client.
- `CompatLoader`/`CompatModule`: đăng ký các module cần setup sớm (registry, event, cấu hình) thay vì
  gọi static rải rác; giữ cô lập lỗi từng module.
- Mở rộng mixin/hook cho các mod đích khác khi có yêu cầu gameplay/tương tác mới.

### Quyết định cần chốt trước khi code M3/M4

1. **Tên và schema definition**: giữ tương thích schema item JSON hiện tại đến mức nào?
2. **Base stats thuộc definition hay snapshot vào instance?**
   - Definition: dễ cập nhật balance, nhưng thay đổi ảnh hưởng item cũ.
   - Snapshot: ổn định item cũ, nhưng tăng kích thước dữ liệu và cần migration.
3. **DataComponent hay DataAttachment?**
   - Ưu tiên DataComponent vì tự động đi theo `ItemStack` và được vanilla sync.
4. **Item custom hay vanilla item?**
   - Nếu dùng vanilla item, cần cơ chế gắn component khi tạo/nhận item.
5. **Giới hạn kích thước sync**: payload clientbound tối đa 1 MiB; cần chia batch nếu definition lớn.
6. **Reload ordering**: definition phải sẵn sàng trước khi client nhận và render.
7. **Singleplayer**: server và client cùng JVM, phải tách rõ state server/client.
8. **Rarity component**: có cần thêm revision/fallback khi client chưa nhận default từ server không?
9. **Mixin safety**: khi nào cần chuyển từ mixin class-target sang event/API hook để giảm rủi ro version?

## Rủi ro

- Client vào server trước khi sync xong → cần trạng thái "chưa có definition" và không crash.
- Datapack reload làm thay đổi definition giữa chừng → cần version/revision trong payload.
- Dữ liệu instance quá lớn hoặc chứa NBT tùy ý → giới hạn schema, validate codec.
- Sửa trực tiếp tooltip JSON hiện tại có thể che mất lỗi kiến trúc; chỉ nên mở rộng sau khi có model server-side.
- Mixin vào mod ngoài (Obscure/Iron's/Unraveling) có thể gãy khi mod cập nhật → giữ plugin kiểm tra class
  và fallback an toàn; nâng cấp dependency phải test lại trong client.
- `ItemNameMixin` ảnh hưởng toàn cục `Item#getName` khi có Iron's → tránh phụ thuộc custom name từ mod khác.
- Chưa có test tự động → parser/codec/mixin guard mới cần self-check hoặc test tối thiểu.
- Debug UI ghi trực tiếp vào item definition nguồn `data/lynhansmp_rpg/rpg/items/<namespace>/<category>/<item_path>.json`;
  cần cẩn thận khi dùng trên repo thật.

## Ghi chú migration

Đã hoàn thành migration tooltip/rarity definition sang server datapack (`data/lynhansmp_rpg/rpg/...`).
Các bước M3 còn lại:

- Chuyển schema field sang `ItemDefinition`/codec chặt chẽ hơn nếu cần (hiện vẫn tương thích schema JSON hiện tại).
- Bổ sung `ItemInstanceData`/modifier ngoài `ModDataComponents.RARITY`.
- Không xóa dữ liệu người chơi; DataComponent mới phải có giá trị mặc định an toàn.
