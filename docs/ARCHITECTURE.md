# Kiến trúc

## Trạng thái hiện tại

### Luồng dữ liệu và render tooltip

```text
data/lynhansmp_rpg/rpg/items/<mod_id>/<category>/<item_path>.json  (server datapack reload)
data/lynhansmp_rpg/rpg/rarity_definitions/<rarity>.json    (server datapack reload)
        │
        ▼
RpgDataReloadListener (server, AddReloadListenerEvent; validate + cache raw JSON snapshot)
        │ OnDatapackSyncEvent
        ▼
RpgDataSync → RpgDataSyncPayload (playToClient, raw item + rarity definition maps)
        │ client enqueueWork
        ▼
ItemDefinitionManager.applySynced
        ├── lọc definition `enabled != false`
        ├── RarityDefaults.applySynced (item default rarity + rarity accent/progression/style_theme)
        └── TooltipManager.applyDefinitions (priority sort, find by exact item id)
        │
        ├── TooltipOverrideHandler:
        │     ItemTooltipEvent, xóa các dòng text sau tên item khi replace_vanilla=true
        │
        ├── TooltipGatherHandler (RenderTooltipEvent.GatherComponents):
        │     - Alt (TooltipDebug.showVanilla): bỏ override, hiện tooltip gốc
        │     - reset ObscureTooltipCenter contentWidth
        │     - xóa các text component gốc sau title nếu replace_vanilla
        │     - stats: auto (ItemStatsReader + Iron's/Curios), manual, hoặc auto_and_manual
        │     - collect spells từ Iron's Spellbooks (mọi item có spell container)
        │     - chỉ update SpellTooltipState khi item type="spellbook"
        │     - build LynhanTooltipBody từ stats + lore + passive + spells + enchantment
        │     - register LynhanTooltipBody vào tooltip elements
        │
        ├── ClientSetup:
        │     đăng ký LynhanTooltipBody → ClientLynhanTooltipBody
        │     keybind F8 mở TooltipDebugScreen (owo-lib)
        │
        ├── Rarity:
        │     ModDataComponents.RARITY (DataComponentType<String>, id lynhansmp_rpg:rarity, per-instance override)
        │     RarityDefaults.effectiveRarity(stack) = component nếu có, nếu không lấy default rarity từ item definition
        │     TooltipRarity.accent(stack) = accent theo rarity hiệu lực (scroll dùng rarity của spell)
        │     TagBadgeRenderer vẽ badge type (từ TooltipData) + rarity hiệu lực
        │
        └── Obscure Tooltips (optional):
              TooltipDefinitionMixin → ObscureTooltipsCompat.styleFor(stack)
              style = <style_theme của rarity>_<rarity hiệu lực> (scroll vẫn ưu tiên theme theo school)
              TooltipRendererMixin capture content width vào ObscureTooltipCenter
              HeaderComponentMixin: dịch tên item +4px, floor width theo tag badge +8px,
                                  thêm chiều cao badge, vẽ badge dưới separator,
                                  kéo dài separator theo content width
              ObscureTooltipEffects: đăng ký hiệu ứng riêng vào effect registry của Obscure
```

### Các thành phần chính

| Thành phần | Vai trò |
| --- | --- |
| `tooltip/ItemDefinition` | Record dữ liệu item đã parse: `item` id, `rarity` default (nullable), `tooltip` (nullable), `enabled` |
| `tooltip/ItemDefinitionParser` | Parse schema item file; hỗ trợ legacy `§`/`&` cho text primitive, `\n` chia dòng lore/passive, field `enabled` (mặc định `true`) |
| `tooltip/ItemDefinitionManager` | Parse toàn bộ item files đã sync; chỉ definition `enabled != false` được feed vào `RarityDefaults` + `TooltipManager`; giữ map definition theo item |
| `tooltip/TooltipData` | Phần hiển thị tooltip: item, priority, replace_vanilla, lore, passive, type, stats config |
| `tooltip/TooltipManager` | Sort các tooltip theo priority, `find(ItemStack)` theo đúng item id |
| `client/TooltipOverrideHandler` | Xóa line vanilla sau title khi `replace_vanilla` |
| `client/TooltipGatherHandler` | Dựng body, chọn stats auto/manual/hybrid, collect spells/enchantment/imbue, đăng ký tooltip component |
| `client/LynhanTooltipBody` | Record dữ liệu render body (stats, auto stats, spells, selected spell, imbue lines, accent, enchantment line) |
| `client/ClientLynhanTooltipBody` | Render body tự co giãn single-pass (passive/lore tham gia width): stats 2 cột, passive `✦`, lore, enchantment xanh, spellbook grid, imbued/scroll spell rows, icon, badge |
| `client/ItemStatsReader` | Đọc attribute modifiers từ item thành `TooltipData.Stat`; Attack Damage/Speed là flat |
| `compat/IronsSpellbooksCompat` | Đọc spell từ `ISpellContainer`/`UniqueSpellBook`, Spell Slots, imbue line, scroll school/rarity |
| `compat/CuriosCompat` | Đọc `ICurioItem.getAttributeModifiers(...)` theo slot hợp lệ từ `CuriosApi.getItemStackSlots`; hiển thị slot modifier và phần trăm Curios |
| `client/SpellTooltipState` + `SpellKeyHandler` | Chọn spell spellbook (mặc định spell đầu), `Ctrl` để cycle; `F9` toggle mô tả |
| `client/TagBadgeRenderer` | Vẽ badge ảnh type/rarity/school, cache width PNG |
| `client/TooltipDebug` | Giữ `Alt` để hiển thị tooltip gốc |
| `client/TooltipDebugScreen` | UI owo-lib (F8) gán rarity, copy/write `rarity` vào item definition nguồn |
| `data/ModDataComponents` | Đăng ký DataComponent `lynhansmp_rpg:rarity` (per-instance override) |
| `data/RarityDefaults` | Parse item default rarity + rarity definitions (accent/progression/style_theme); `effectiveRarity`, `accentFor`, `styleThemeFor`, `nextRarity`, `upgradeStackRarity` |
| `client/TooltipRarity` | Resolve rarity hiệu lực (gồm scroll rarity của Iron's) và accent theo rarity cho render |
| `data/RpgDataReloadListener` | Server reload listener đọc `rpg/items` + `rpg/rarity_definitions`, validate, cache raw snapshot |
| `data/RpgDataSync` | Gửi payload khi player join / `/reload` qua `OnDatapackSyncEvent` |
| `network/RpgDataSyncPayload` | Payload `lynhansmp_rpg:rpg_data_sync` chứa map raw item definition + rarity definition JSON |
| `compat/ObscureTooltipsCompat` | Resolve style Obscure theo rarity + `style_theme` (scroll ưu tiên theme school); spell chưa học không đổi style item |
| `compat/ObscureTooltipEffects` | Đăng ký `lynhansmp_rpg:motes`, `lynhansmp_rpg:orbit` vào effect registry của Obscure |
| `client/effect/*` | `HexColor`, `MotesEffect`, `OrbitEffect` triển khai `TooltipEffect` |
| `mixin/TooltipDefinitionMixin` | Inject style của mod vào `TooltipDefinition.aggregateStyleFor` |
| `mixin/HeaderComponentMixin` | Can thiệp header Obscure: tên item, separator, tag badges |
| `mixin/TooltipRendererMixin` | Capture content width thực tế của tooltip Obscure |
| `mixin/ObscureMixinPlugin` | Bỏ qua mixin target `dev.obscuria.*` nếu không có Obscure Tooltips |

### Schema dữ liệu datapack hiện tại

Thư mục gốc: `data/<namespace>/rpg/` (namespace mặc định của mod là `lynhansmp_rpg`, loader quét mọi namespace).

```text
data/lynhansmp_rpg/rpg/
├── items/
│   └── <mod_id>/<category>/<item_path>.json  # một file định nghĩa đầy đủ cho item; category = tooltip.type
├── rarity_definitions/
│   └── <rarity>.json                      # accent, progression, style_theme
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
- `rarity`: rarity default của item (ví dụ `rare`, `epic`); `null`/bỏ trống nếu rarity động, như scroll (`scroll` hiện khai báo `common` làm fallback vì `TooltipRarity` ưu tiên rarity của spell).
- `tooltip`: tùy chọn; nếu có thì override tooltip và có các field:
  - `type`: badge type và category thư mục (`spellbook`, `weapon`, `armor`, `shield`, `accessory`, `ring`, `necklace`, `scroll`, ...).
  - `priority`: mặc định `0` (cao hơn thắng).
  - `replace_vanilla`: mặc định `true` — xóa line vanilla sau tên item.
  - `lore`: string hoặc mảng string/component; render text thường sau stats/passive; hỗ trợ xuống dòng bằng `\n`.
  - `passive`: string hoặc mảng string/component; render bullet `✦` màu accent; hỗ trợ xuống dòng bằng `\n`.
  - `stats`: cấu hình stats:
    - `mode`: `"auto"` (mặc định — đọc attribute/Curios + Iron's stats), `"manual"` (chỉ dùng `manual`), hoặc `"auto_and_manual"` (auto + manual).
    - `attribute_tooltips`: mặc định `false` — bật để thêm dòng `AttributeUtil.applyModifierTooltips`.
    - `manual`: mảng stat tự khai báo, mỗi entry gồm `label` (text/component), `value` (số), `format` (`"number"`, `"percent"`, `"flat"`; mặc định `"number"`), `color` (hex tùy chọn). Dùng khi stats đọc tự động không hợp lệ.
- Không còn `style` trong item file: style resolve theo rarity (`rarity_definitions/<rarity>.json` → `style_theme` + suffix rarity hiệu lực; scroll ưu tiên theme theo school).
- `rarity_definitions/<rarity>.json`:
  - `accent`: màu accent hex dùng chung cho tooltip của rarity (body, bullet passive và viền panel Obscure).
  - `progression`: số thứ tự tiến trình hoặc `null` (ngoài tiến trình).
  - `style_theme`: theme Obscure dùng cho rarity (mặc định `wimpy`/`nature`/`diamond`/`arcane`/`legendary`/`blood`/`void` theo màu accent; có thể sửa trong data).
- Tiến trình hiện tại: `common`=0 → `uncommon`=1 → `rare`=2 → `epic`=3 → `legendary`=4 → `mythic`=5; `unique`=`null` ngoài tiến trình.
- `RarityDefaults` cung cấp `isProgressionRarity`, `progressionOrder`, `nextRarity`, `upgradeStackRarity(ItemStack)`; nâng rarity là no-op với rarity ngoài tiến trình hoặc đã chạm `mythic`.
- Loader quét `rpg/items` và `rpg/rarity_definitions` bằng `SimpleJsonResourceReloadListener.scanDirectory`; external datapack có thể thêm file dưới namespace của mình hoặc override cùng resource id.

### Style và hiệu ứng Obscure Tooltips

- 17 theme: `flame`, `frost`, `lightning`, `holy`, `blood`, `void`, `arcane`, `nature`, `eldritch`, `gold`,
  `diamond`, `netherite`, `legendary`, `copper`, `iron`, `rotten`, `wimpy`.
- 7 rarity: `common`, `uncommon`, `rare`, `epic`, `legendary`, `mythic`, `unique`.
- 119 style, 119 panel, 102 effect resource trong `assets/lynhansmp_rpg/tooltips/`.
- Phân tầng hiệu ứng:
  - common: không hiệu ứng
  - uncommon: `shimmer_soft`
  - rare: `shimmer` + `motes`
  - epic: `shimmer` + `motes` + `orbit`
  - legendary: `shimmer` + `motes` + `orbit` + `ray_glow`
  - mythic/unique: thêm `inward_particle`
- Icon: `burst` cho epic, `spin` cho legendary/mythic/unique.
- Hiệu ứng riêng của mod: `lynhansmp_rpg:motes` (đốm sáng lấp lánh), `lynhansmp_rpg:orbit` (chấm sáng xoay quanh icon item).
- Style thực tế resolve theo stack lúc render: rarity hiệu lực lấy từ component/default item definition (scroll lấy rarity của spell),
  theme lấy từ `style_theme` của rarity definition (scroll ưu tiên theme theo school). Không còn `style` per item;
  viền panel lấy `accent` của rarity hiệu lực (giữ alpha của panel gốc).

### Điểm mạnh

- Data-driven server-side: thêm item/tooltip/rarity trong datapack không cần code; style dùng chung theo theme/rarity.
- Sync khi join và `/reload`: client nhận snapshot tooltip/rarity mới mà không cần resource pack riêng.
- Hoạt động không cần Obscure/owo/Iron's: các compat được guard bằng `ModList.isLoaded` / mixin plugin.
- Rarity và một phần stats đã theo item instance/component, sẵn sàng cho modifier sau này.
- Không hard-code stats trong tooltip data; Curio/Item attribute được đọc đúng slot.
- Debug UI owo giúp gán rarity và ghi trực tiếp field `rarity` trong item definition nguồn.

### Giới hạn hiện tại

- Definition đã server-authoritative và sync qua một payload snapshot; nếu dữ liệu lớn gần giới hạn payload (~1 MiB) cần chia batch.
- Default rarity không còn gắn vào default DataComponent lúc startup; item cũ đã lưu component rarity từ world cũ sẽ ưu tiên giá trị đã lưu đó thay vì default mới trong datapack.
- Chưa có dữ liệu modifier/nâng cấp hoàn chỉnh; mới là DataComponent rarity + hiển thị.
- Chưa có gameplay stat/modifier/skill thực sự.
- Chưa có test tự động.
- Mixin vào Obscure phụ thuộc phiên bản mod; cần kiểm tra lại khi nâng cấp Obscure.
- Không còn schema legacy `items`/`style`/`auto_stats`/`skills`/`passives`; item definition mới gộp rarity + tooltip. Scroll vẫn lấy rarity động từ spell qua `TooltipRarity`.

## Kiến trúc đích

### Nguyên tắc

1. **Server là nguồn sự thật** cho chỉ số, modifier, nâng cấp và nội dung gameplay.
2. **Client chỉ render** dữ liệu đã được sync; không tính toán giá trị gameplay cuối cùng.
3. **Definition tĩnh** nằm trong datapack của server.
4. **Dữ liệu từng item instance** nằm trong DataComponent gắn trên `ItemStack`.
5. Mod phụ (Obscure Tooltips, owo, Iron's) chỉ ảnh hưởng render/compat, không quyết định dữ liệu gameplay.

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
  data/lynhansmp_rpg/.../item_definitions/*.json
        │
        ▼
ServerItemDefinitionManager
        │  OnDatapackSyncEvent
        ▼
RpgDataSyncPayload (definitions đã serialize)
        │
        ▼
ClientItemDefinitionManager
        │
        ├── ItemStack.get(ModDataComponents.RARITY) / ITEM_DATA ← sync qua component patch
        │
        ▼
ItemTooltipEvent / GatherComponents
        │
        ├── resolve definition theo item/tag
        ├── áp instance data (rarity/modifier/upgrade/roll)
        ├── build tooltip render model
        └── Obscure style/effects nếu mod có mặt
```

### Thành phần dự kiến

- `data/ItemDefinition` (tên tạm): dữ liệu tĩnh, không chứa `ItemStack`.
- `data/ItemInstanceData` (tên tạm): record codec gắn vào DataComponent.
- `data/ServerItemDefinitionManager`: load/reload definition, giữ bản server.
- `network/RpgDataSyncPayload`: sync definition tĩnh cho client.
- `client/ClientItemDefinitionManager`: nhận definition, tra cứu khi render.
- `client/TooltipOverrideHandler`: chỉ còn nhiệm vụ build/render tooltip.
- `client/TagBadgeRenderer`: chỉ vẽ badge đã được sync/định nghĩa, không quyết định gameplay.
- `compat/ObscureTooltipsCompat`: vẫn optional, chỉ nhận style/effect từ dữ liệu đã sync.

### Quyết định cần chốt trước khi code M3

1. **Tên và schema definition**: giữ tương thích schema tooltip JSON hiện tại đến mức nào?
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

## Rủi ro

- Client vào server trước khi sync xong → cần trạng thái "chưa có definition" và không crash.
- Datapack reload làm thay đổi definition giữa chừng → cần version/revision trong payload.
- Dữ liệu instance quá lớn hoặc chứa NBT tùy ý → giới hạn schema, validate codec.
- Sửa trực tiếp tooltip JSON hiện tại có thể che mất lỗi kiến trúc; chỉ nên mở rộng sau khi có model server-side.
- Mixin vào Obscure có thể gãy khi mod cập nhật → giữ plugin kiểm tra class và fallback an toàn.
- Chưa có test tự động → parser/codec mới cần self-check hoặc test tối thiểu.
- Debug UI ghi trực tiếp vào item definition nguồn `data/lynhansmp_rpg/rpg/items/<namespace>/<category>/<item_path>.json`; cần cẩn thận khi dùng trên repo thật.

## Ghi chú migration

Đã hoàn thành migration tooltip/rarity definition sang server datapack (`data/lynhansmp_rpg/rpg/...`). Các bước M3 còn lại:

- Chuyển schema field sang `ItemDefinition`/codec chặt chẽ hơn nếu cần (hiện vẫn tương thích schema tooltip JSON cũ).
- Bổ sung `ItemInstanceData`/modifier ngoài `ModDataComponents.RARITY`.
- Không xóa dữ liệu người chơi; DataComponent mới phải có giá trị mặc định an toàn.
