# Kiến trúc

## Trạng thái hiện tại

### Luồng dữ liệu và render tooltip

```text
data/lynhansmp_rpg/rpg/tooltips/<mod_id>/<type>/<name>.json   (server datapack reload)
data/lynhansmp_rpg/rpg/rarities/<mod_id>.json                  (server datapack reload)
data/lynhansmp_rpg/rpg/rarity_definitions/<rarity>.json        (server datapack reload)
        │
        ▼
RpgDataReloadListener (server, AddReloadListenerEvent; validate + cache raw JSON snapshot)
        │ OnDatapackSyncEvent
        ▼
RpgDataSync → TooltipSyncPayload (playToClient, raw tooltip + rarity + rarity definition maps)
        │ client enqueueWork
        ▼
TooltipManager.applySynced (parse + sort priority) + RarityDefaults.applySynced (default rarity + accent map)
        │
        ├── TooltipOverrideHandler:
        │     ItemTooltipEvent, xóa các dòng text sau tên item khi replace=true
        │
        ├── TooltipGatherHandler (RenderTooltipEvent.GatherComponents):
        │     - Alt (TooltipDebug.showVanilla): bỏ override, hiện tooltip gốc
        │     - reset ObscureTooltipCenter contentWidth
        │     - xóa các text component gốc sau title nếu replace
        │     - collect spells từ Iron's Spellbooks (mọi item có spell container)
        │     - chỉ update SpellTooltipState khi item type="spellbook"
        │     - build LynhanTooltipBody từ ItemStatsReader + Iron's compat + enchantment
        │     - register LynhanTooltipBody vào tooltip elements
        │
        ├── ClientSetup:
        │     đăng ký LynhanTooltipBody → ClientLynhanTooltipBody
        │     keybind F8 mở TooltipDebugScreen (owo-lib)
        │
        ├── Rarity:
        │     ModDataComponents.RARITY (DataComponentType<String>, id lynhansmp_rpg:rarity, per-instance override)
        │     RarityDefaults.effectiveRarity(stack) = component nếu có, nếu không lấy default đã sync từ datapack
        │     TooltipRarity.accent(stack) = accent theo rarity hiệu lực (scroll dùng rarity của spell)
        │     TagBadgeRenderer vẽ badge type (từ TooltipData) + rarity hiệu lực
        │
        └── Obscure Tooltips (optional):
              TooltipDefinitionMixin → ObscureTooltipsCompat.styleFor(stack)
              resolve style theme_rarity động theo component rarity / school của scroll
              TooltipRendererMixin capture content width vào ObscureTooltipCenter
              HeaderComponentMixin: dịch tên item +4px, floor width theo tag badge +8px,
                                  thêm chiều cao badge, vẽ badge dưới separator,
                                  kéo dài separator theo content width
              ObscureTooltipEffects: đăng ký hiệu ứng riêng vào effect registry của Obscure
```

### Các thành phần chính

| Thành phần | Vai trò |
| --- | --- |
| `tooltip/TooltipData` | Record dữ liệu đã parse: priority, targets, options, lore, skills, passives, type, passive, width, style |
| `tooltip/TooltipParser` | Parse JSON; hỗ trợ legacy color code `§`/`&` cho text primitive |
| `tooltip/TooltipManager` | Nhận snapshot từ payload, parse/sort override, `find(ItemStack)` theo item/tag + priority |
| `client/TooltipOverrideHandler` | Xóa line vanilla sau title khi `replace` |
| `client/TooltipGatherHandler` | Dựng body, thu thập stats/spells/enchantment/imbue/ability, đăng ký tooltip component |
| `client/LynhanTooltipBody` | Record dữ liệu render body (stats, auto stats, spells, selected spell, ability/imbue lines, accent, enchantment line) |
| `client/ClientLynhanTooltipBody` | Render body tự co giãn: stats 2 cột, passive `✦`, enchantment xanh, spellbook grid, imbued/scroll spell rows, icon, badge |
| `client/ItemStatsReader` | Đọc attribute modifiers từ item thành `TooltipData.Stat`; Attack Damage/Speed là flat |
| `compat/IronsSpellbooksCompat` | Đọc spell từ `ISpellContainer`/`UniqueSpellBook`, stats Curio/Spell Slots, imbue line, affinity ability, scroll school/rarity |
| `client/SpellTooltipState` + `SpellKeyHandler` | Chọn spell spellbook (mặc định spell đầu), `Ctrl` để cycle; `F9` toggle mô tả |
| `client/TagBadgeRenderer` | Vẽ badge ảnh type/rarity/school, cache width PNG |
| `client/TooltipDebug` | Giữ `Alt` để hiển thị tooltip gốc |
| `client/TooltipDebugScreen` | UI owo-lib (F8) gán rarity, copy/write entry vào `data/lynhansmp_rpg/rpg/rarities/<namespace>.json` nguồn |
| `data/ModDataComponents` | Đăng ký DataComponent `lynhansmp_rpg:rarity` (per-instance override) |
| `data/RarityDefaults` | Parse default rarity + rarity definitions (accent/progression) đã sync; `effectiveRarity`, `accentFor`, `nextRarity`, `upgradeStackRarity` (cap mythic, ngoài tiến trình no-op) |
| `client/TooltipRarity` | Resolve rarity hiệu lực (gồm scroll rarity của Iron's) và accent theo rarity cho render |
| `data/RpgDataReloadListener` | Server reload listener đọc `rpg/tooltips` + `rpg/rarities` + `rpg/rarity_definitions`, validate, cache raw snapshot |
| `data/RpgDataSync` | Gửi payload khi player join / `/reload` qua `OnDatapackSyncEvent` |
| `network/TooltipSyncPayload` | Payload `lynhansmp_rpg:tooltip_sync` chứa map raw tooltip/rarity/rarity-definition JSON |
| `compat/ObscureTooltipsCompat` | Resolve style Obscure theo theme/rarity/school thực tế của stack |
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
├── tooltips/
│   └── <mod_id>/<type>/<name>.json       # tooltip definition, resource id lynhansmp_rpg:<mod_id>/<type>/<name>
├── rarities/
│   └── <mod_id>.json                     # JSON object: itemId -> rarity
├── rarity_definitions/
│   └── <rarity>.json                     # {"accent":"#rrggbb","progression":0..5|null}
└── tooltips_disabled/
    └── <mod_id>/<type>/<name>.json       # không được loader quét
```

- `<mod_id>` là namespace của item đích (ví dụ `irons_spellbooks`, `minecraft`).
- `<type>` là badge type (`armor`, `weapon`, `spellbook`, `ring`, `necklace`, `scroll`, ...), cũng dùng để nhóm file.
- Tên file bỏ tiền tố type trùng lặp (ví dụ `armor_archevoker_boots.json` → `armor/archevoker_boots.json`).
- Loader đọc toàn bộ `tooltips` và `rarities` bằng `SimpleJsonResourceReloadListener.scanDirectory`; external datapack có thể thêm file dưới namespace của mình hoặc override cùng resource id.
- Rarity file vẫn là flat object `itemId -> rarity`; mọi file trong `rarities/` được gộp lại, trùng item id thì file sau ghi đè.
- `rarity_definitions/<rarity>.json` quy định `accent` dùng chung cho toàn bộ tooltip của rarity đó và `progression` (số thứ tự tiến trình hoặc `null`).
- Tiến trình hiện tại: `common`=0 → `uncommon`=1 → `rare`=2 → `epic`=3 → `legendary`=4 → `mythic`=5; `unique` có `progression: null` nằm ngoài tiến trình. Rarity thêm sau này muốn ngoài tiến trình thì để `progression` là `null` hoặc bỏ trống.
- `RarityDefaults` cung cấp `isProgressionRarity`, `progressionOrder`, `nextRarity` và `upgradeStackRarity(ItemStack)`; nâng rarity là no-op với rarity ngoài tiến trình (`null`) hoặc khi đã chạm `mythic` (cap lấy theo progression của `mythic`, không tăng quá). Chưa có item nâng cấp nào được thêm; đây chỉ là API/support dữ liệu.
- Tooltip JSON không còn field `accent` per item.

Các trường tooltip JSON được parser đọc (schema field giữ nguyên):

- `items` (bắt buộc, không rỗng): danh sách item id hoặc `#tag`.
- `priority` (mặc định `0`).
- `replace` (mặc định `true`).
- `auto_stats` (mặc định `false`): dùng `AttributeUtil.applyModifierTooltips`.
- `type`: tên badge type (ví dụ `spellbook`, `weapon`, `armor`, `ring`, `necklace`, `scroll`).
- `style`: id style Obscure `lynhansmp_rpg:<theme>_<rarity>` hoặc object style trực tiếp.
- `width`: số pixel tùy chọn; bỏ trống (`0`) để auto theo nội dung.
- `passive`: mảng/chuỗi/component/object `{name, description}`; render bullet `✦`; hỗ trợ legacy color code.
- `skills`, `passives`: legacy ability objects (dùng khi không có spell live).
- `lore`: vẫn được parse (hỗ trợ string/component) nhưng hiện tạm ẩn khi render.

Rarity và accent **không** khai báo trong tooltip JSON. Rarity hiệu lực lấy từ DataComponent `lynhansmp_rpg:rarity` nếu có
(override per-instance), nếu không sẽ lấy default từ file `rpg/rarities/` đã sync. Accent lấy từ `rpg/rarity_definitions/<rarity>.json`
theo rarity hiệu lực (scroll lấy rarity của spell). Stats cũng không khai báo trong JSON; đọc trực tiếp từ item attributes/Curios.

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
- Theme/rarity thực tế được resolve theo stack lúc render: rarity lấy từ component (fallback suffix trong style id);
  scroll lấy theme theo school của spell và rarity theo spell rarity. Nếu user đổi rarity component, style tự đổi theo.

### Điểm mạnh

- Data-driven server-side: thêm item/tooltip/rarity trong datapack không cần code; style dùng chung theo theme/rarity.
- Sync khi join và `/reload`: client nhận snapshot tooltip/rarity mới mà không cần resource pack riêng.
- Hoạt động không cần Obscure/owo/Iron's: các compat được guard bằng `ModList.isLoaded` / mixin plugin.
- Rarity và một phần stats đã theo item instance/component, sẵn sàng cho modifier sau này.
- Không hard-code stats trong tooltip data; Curio/Item attribute được đọc đúng slot.
- Debug UI owo giúp gán rarity và ghi trực tiếp `rarities.json` nhanh.

### Giới hạn hiện tại

- Definition đã server-authoritative và sync qua một payload snapshot; nếu dữ liệu lớn gần giới hạn payload (~1 MiB) cần chia batch.
- Default rarity không còn gắn vào default DataComponent lúc startup; item cũ đã lưu component rarity từ world cũ sẽ ưu tiên giá trị đã lưu đó thay vì default mới trong datapack.
- Chưa có dữ liệu modifier/nâng cấp hoàn chỉnh; mới là DataComponent rarity + hiển thị.
- Chưa có gameplay stat/modifier/skill thực sự.
- Chưa có test tự động.
- Mixin vào Obscure phụ thuộc phiên bản mod; cần kiểm tra lại khi nâng cấp Obscure.
- Legacy `skills`/`passives`/`lore` còn trong schema để tương thích dữ liệu cũ nhưng phần lớn đã được thay bằng đọc spell/stat live.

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
| Item definition | type, style, lore gốc, skill gốc (accent theo rarity definition) | Server datapack | Datapack/admin |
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
TooltipSyncPayload (definitions đã serialize)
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
- `network/TooltipSyncPayload`: sync definition tĩnh cho client.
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
- Debug UI ghi trực tiếp vào file rarity nguồn `data/lynhansmp_rpg/rpg/rarities/<namespace>.json`; cần cẩn thận khi dùng trên repo thật.

## Ghi chú migration

Đã hoàn thành migration tooltip/rarity definition sang server datapack (`data/lynhansmp_rpg/rpg/...`). Các bước M3 còn lại:

- Chuyển schema field sang `ItemDefinition`/codec chặt chẽ hơn nếu cần (hiện vẫn tương thích schema tooltip JSON cũ).
- Bổ sung `ItemInstanceData`/modifier ngoài `ModDataComponents.RARITY`.
- Không xóa dữ liệu người chơi; DataComponent mới phải có giá trị mặc định an toàn.
