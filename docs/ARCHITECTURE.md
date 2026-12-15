# Kiến trúc

## Trạng thái hiện tại

### Luồng dữ liệu và render tooltip

```text
assets/lynhansmp_rpg/lynhansmp_rpg/tooltips/*.json   (client resource reload)
        │
        ▼
TooltipDataReloadListener → TooltipManager (static, parse + sort priority)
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
        │     ModDataComponents.RARITY (DataComponentType<String>, id lynhansmp_rpg:rarity)
        │     DefaultRarities đọc rarities.json, gắn default qua ModifyDefaultComponentsEvent
        │     TagBadgeRenderer vẽ badge type (từ TooltipData) + rarity (từ stack component)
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
| `tooltip/TooltipManager` | Load/sort các override, `find(ItemStack)` theo item/tag + priority |
| `client/TooltipOverrideHandler` | Xóa line vanilla sau title khi `replace` |
| `client/TooltipGatherHandler` | Dựng body, thu thập stats/spells/enchantment/imbue/ability, đăng ký tooltip component |
| `client/LynhanTooltipBody` | Record dữ liệu render body (stats, auto stats, spells, selected spell, ability/imbue lines, accent, enchantment line) |
| `client/ClientLynhanTooltipBody` | Render body tự co giãn: stats 2 cột, passive `✦`, enchantment xanh, spellbook grid, imbued/scroll spell rows, icon, badge |
| `client/ItemStatsReader` | Đọc attribute modifiers từ item thành `TooltipData.Stat`; Attack Damage/Speed là flat |
| `compat/IronsSpellbooksCompat` | Đọc spell từ `ISpellContainer`/`UniqueSpellBook`, stats Curio/Spell Slots, imbue line, affinity ability, scroll school/rarity/accent |
| `client/SpellTooltipState` + `SpellKeyHandler` | Chọn spell spellbook (mặc định spell đầu), `Ctrl` để cycle; `F9` toggle mô tả |
| `client/TagBadgeRenderer` | Vẽ badge ảnh type/rarity/school, cache width PNG |
| `client/TooltipDebug` | Giữ `Alt` để hiển thị tooltip gốc |
| `client/TooltipDebugScreen` | UI owo-lib (F8) gán rarity, copy/write entry vào `rarities.json` |
| `data/ModDataComponents` | Đăng ký DataComponent `lynhansmp_rpg:rarity` |
| `data/DefaultRarities` | Gắn rarity mặc định từ `rarities.json` |
| `compat/ObscureTooltipsCompat` | Resolve style Obscure theo theme/rarity/school thực tế của stack |
| `compat/ObscureTooltipEffects` | Đăng ký `lynhansmp_rpg:motes`, `lynhansmp_rpg:orbit` vào effect registry của Obscure |
| `client/effect/*` | `HexColor`, `MotesEffect`, `OrbitEffect` triển khai `TooltipEffect` |
| `mixin/TooltipDefinitionMixin` | Inject style của mod vào `TooltipDefinition.aggregateStyleFor` |
| `mixin/HeaderComponentMixin` | Can thiệp header Obscure: tên item, separator, tag badges |
| `mixin/TooltipRendererMixin` | Capture content width thực tế của tooltip Obscure |
| `mixin/ObscureMixinPlugin` | Bỏ qua mixin target `dev.obscuria.*` nếu không có Obscure Tooltips |

### Schema tooltip JSON hiện tại

Các trường được parser đọc:

- `items` (bắt buộc, không rỗng): danh sách item id hoặc `#tag`.
- `priority` (mặc định `0`).
- `replace` (mặc định `true`).
- `auto_stats` (mặc định `false`): dùng `AttributeUtil.applyModifierTooltips`.
- `type`: tên badge type (ví dụ `spellbook`, `weapon`, `armor`, `ring`, `necklace`, `scroll`).
- `accent`: mã màu hex.
- `style`: id style Obscure `lynhansmp_rpg:<theme>_<rarity>` hoặc object style trực tiếp.
- `width`: số pixel tùy chọn; bỏ trống (`0`) để auto theo nội dung.
- `passive`: mảng/chuỗi/component/object `{name, description}`; render bullet `✦`; hỗ trợ legacy color code.
- `skills`, `passives`: legacy ability objects (dùng khi không có spell live).
- `lore`: vẫn được parse (hỗ trợ string/component) nhưng hiện tạm ẩn khi render.

Rarity **không** khai báo trong tooltip JSON; rarity nằm ở DataComponent `lynhansmp_rpg:rarity` với default từ
`assets/lynhansmp_rpg/lynhansmp_rpg/rarities.json`. Stats cũng không khai báo trong JSON; đọc trực tiếp từ item
attributes/Curios.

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

- Data-driven, thêm item/tooltip không cần code; style dùng chung theo theme/rarity.
- Hoạt động không cần Obscure/owo/Iron's: các compat được guard bằng `ModList.isLoaded` / mixin plugin.
- Rarity và một phần stats đã theo item instance/component, sẵn sàng cho modifier sau này.
- Không hard-code stats trong tooltip data; Curio/Item attribute được đọc đúng slot.
- Debug UI owo giúp gán rarity và ghi trực tiếp `rarities.json` nhanh.

### Giới hạn hiện tại

- Tooltip JSON definition vẫn được load ở client từ assets; chưa server-authoritative.
- Rarity component mới có default loader từ JSON, chưa có sync/reload server cho definition.
- Chưa có dữ liệu modifier/nâng cấp hoàn chỉnh; mới là DataComponent rarity + hiển thị.
- Chưa có gameplay stat/modifier/skill thực sự.
- `rarities.json` thay đổi lúc runtime cần khởi động lại game để default component mới có hiệu lực.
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
| Item definition | type, accent, style, lore gốc, skill gốc | Server datapack | Datapack/admin |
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
- Debug UI ghi trực tiếp vào `rarities.json` nguồn; cần cẩn thận khi dùng trên repo thật.

## Ghi chú migration

Khi chuyển tooltip JSON hiện tại sang server datapack:

- Chuyển `type`/`style`/`width`/`accent` và các field tooltip vào `ItemDefinition` server-side.
- Rarity mặc định từ `rarities.json` nên chuyển thành default component/definition phía server; `ModDataComponents.RARITY` tiếp tục giữ giá trị per-instance.
- Giữ file cũ trong một nhánh/changelog để đối chiếu.
- Parser mới nên đọc được schema cũ nếu có thể, hoặc cung cấp script chuyển đổi.
- Không xóa dữ liệu người chơi; DataComponent mới phải có giá trị mặc định an toàn.
