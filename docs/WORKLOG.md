## 2026-12-16 — Gộp item definition + stats manual + style theo rarity

- Gộp tooltip + rarity thành một file item duy nhất: `data/lynhansmp_rpg/rpg/items/<mod>/<item_path>.json`
  (bỏ `rpg/tooltips`, `rpg/rarities`), migrate 107 item của Iron's Spellbooks.
- Schema tường minh: `item`, `rarity`, `tooltip.{type, priority, replace_vanilla, lore, passive, stats}`;
  bỏ `style`, `items`, `accent`, `auto_stats`, `skills`, `passives`.
- Bỏ `style` khỏi item: `ObscureTooltipsCompat` resolve style từ rarity hiệu lực + `style_theme` trong rarity definition
  (scroll ưu tiên theme theo school); thêm `style_theme: arcane` vào 7 rarity definitions.
- Thêm `stats.mode` (`auto` / `manual` / `auto_and_manual`) + `stats.manual` (label/value/format/color) và
  render `lore`; rename payload thành `RpgDataSyncPayload`; thêm `ItemDefinition`/`ItemDefinitionParser`/`ItemDefinitionManager`.
- Debug UI ghi rarity vào item definition mới; `./gradlew build --console=plain` thành công.
- Sửa accent Obscure theo rarity: `style_theme` của 7 rarity definitions đổi sang theme cùng màu accent
  (`wimpy`/`nature`/`diamond`/`arcane`/`legendary`/`blood`/`void`); viền `ColorRectPanel` được tô lại bằng đúng `accent` của rarity hiệu lực.

## 2026-12-16 — Tooltip/rarity server datapack + sync

- Chuyển toàn bộ tooltip definition (107 file) và rarity default (106 mục) khỏi `assets/lynhansmp_rpg/lynhansmp_rpg/`
  sang datapack server-side:
  - `data/lynhansmp_rpg/rpg/tooltips/<mod_id>/<type>/<name>.json`
  - `data/lynhansmp_rpg/rpg/rarities/<mod_id>.json`
  - file disabled chuyển sang `data/lynhansmp_rpg/rpg/tooltips_disabled/<mod_id>/<type>/<name>.json`.
- Bỏ `TooltipDataReloadListener` client và `DefaultRarities` startup; thêm `RpgDataReloadListener` (AddReloadListenerEvent)
  đọc/validate datapack, `RpgDataSync` gửi `TooltipSyncPayload` qua `OnDatapackSyncEvent`.
- Client `TooltipManager.applySynced` và `RarityDefaults.applySynced` nhận snapshot qua `enqueueWork`; rarity hiệu lực
  ưu tiên DataComponent `lynhansmp_rpg:rarity`, fallback default đã sync.
- Debug UI F8 đọc rarity hiệu lực và ghi file rarity nguồn theo namespace trong schema datapack mới.
- Accent tooltip chuyển khỏi từng file tooltip sang datapack `rpg/rarity_definitions/<rarity>.json`; thêm `TooltipRarity`
- Thêm trường `progression` vào rarity definitions: common=0 → uncommon=1 → rare=2 → epic=3 → legendary=4 → mythic=5,
  unique=`null` (ngoài tiến trình); `RarityDefaults.nextRarity`/`upgradeStackRarity` hỗ trợ vật phẩm nâng rarity sau này,
  no-op với rarity ngoài tiến trình và dừng ở mythic.
  resolve rarity hiệu lực (gồm scroll rarity) và accent theo rarity; sync thêm map rarity definitions qua payload.
- `./gradlew build --console=plain` thành công.

# Worklog

## 2026-12-16 — Gom nhóm item theo category + passive/lore ảnh hưởng width

- Gom 107 item definition Iron's Spellbooks vào thư mục con theo `tooltip.type`:
  `rpg/items/irons_spellbooks/{armor,weapon,spellbook,ring,necklace,scroll}/<item>.json`; loader datapack quét đệ quy.
- Debug UI F8 `Write to File` ghi đúng file theo category (`tooltip.type`, fallback `item`).
- Bỏ layout hai pass cho passive: `ClientLynhanTooltipBody` build một pass, wrap theo max width và
  tính width từ mọi section gồm cả passive và lore (tối đa 1/3 chiều rộng GUI).
- `./gradlew build --console=plain` thành công.

## 2026-12-15 — Hoàn thiện style/effect Obscure theo theme + rarity

### Đã làm

- Thêm lại trường `style` vào `TooltipData`/`TooltipParser`; gắn style cho toàn bộ 107 file tooltip JSON.
- Tạo `ObscureTooltipsCompat` + `TooltipDefinitionMixin`: resolve style động theo theme/rarity của stack,
  mixin vào `TooltipDefinition.aggregateStyleFor`; scroll tự lấy theme theo school và rarity theo spell.
- Tạo 17 theme × 7 rarity style/panel:
  `flame`, `frost`, `lightning`, `holy`, `blood`, `void`, `arcane`, `nature`, `eldritch`, `gold`, `diamond`,
  `netherite`, `legendary`, `copper`, `iron`, `rotten`, `wimpy` ×
  `common`, `uncommon`, `rare`, `epic`, `legendary`, `mythic`, `unique`.
- Đăng ký hiệu ứng riêng của mod vào effect registry của Obscure:
  `lynhansmp_rpg:motes` (đốm sáng lấp lánh), `lynhansmp_rpg:orbit` (chấm sáng xoay quanh icon item).
  Các hiệu ứng thử nghiệm `sweep`, `pulse`, `shooting_star` đã được tạo rồi loại bỏ theo phản hồi người dùng.
- Chốt phân tầng hiệu ứng:
  - common: none
  - uncommon: `shimmer_soft`
  - rare: `shimmer` + `motes`
  - epic: `shimmer` + `motes` + `orbit`
  - legendary: `shimmer` + `motes` + `orbit` + `ray_glow`
  - mythic/unique: thêm `inward_particle`
- Icon: `burst` cho epic, `spin` cho legendary/mythic/unique.
- Nâng rarity các set giáp phép theo hệ (pyromancer, electromancer, archevoker, cryomancer, cultist,
  shadowwalker, priest, plagued) từ `uncommon` lên `rare`; cập nhật style tương ứng từ `*_uncommon` sang `*_rare`.

### Kiểm tra

- `./gradlew build --console=plain` thành công sau các thay đổi.
- Chưa chạy `runClient` để kiểm tra trực quan theo yêu cầu người dùng.

## 2026-12-15 — Tooltip RPG, rarity component, debug UI, spellbook/imbued spells

### Tooltip và stats

- Chuyển body tooltip sang `LynhanTooltipBody` / `ClientLynhanTooltipBody` tự co giãn:
  stats 2 cột (label trái, value phải), passive bullet `✦`, enchantment một dòng màu xanh, dòng
  `Can be Imbued (x/y)` căn trái trên stats, affinity ability cho Vampiric/Necronomicon.
- `ItemStatsReader` đọc attribute modifiers trực tiếp; Attack Damage/Attack Speed là flat stats màu xanh,
  sửa base Attack Damage về 1.0. `IronsSpellbooksCompat` đọc stats Curio theo đúng slot
  (`spellbook`/`ring`/`necklace`), Spell Slots, affinity ability.
- Thêm trường `passive` hỗ trợ legacy color code `§`/`&`; `lore` vẫn parse nhưng tạm ẩn.
- Width tự động theo nội dung; có optional override nếu cần.
- Debug: giữ `Alt` để hiện tooltip gốc; `F9` bật/tắt mô tả spell; `Ctrl` chuyển spell đang chọn.

### Rarity

- Rarity chuyển từ JSON data sang DataComponent `lynhansmp_rpg:rarity` trên ItemStack.
- `DefaultRarities` đọc `assets/lynhansmp_rpg/lynhansmp_rpg/rarities.json` và gắn default qua
  `ModifyDefaultComponentsEvent`; hiện có 106 mục (spellbook, vũ khí, giáp, ring/necklace).
- Tạo badge type `ring`, `necklace` và bộ badge school; thêm tooltip data cho accessories và scroll.

### Iron's Spellbooks

- Spellbook: grid icon spell, chọn spell đầu tiên mặc định, `Ctrl` cycle; hiển thị tên, school badge,
  stats và mô tả (toggle F9). Vampiric/Cursed Doll không có spell sẵn, chỉ hiện affinity ability.
- Item imbued/scroll: đọc spell từ `ISpellContainer` của bất kỳ item nào (kể cả spellbook addon),
  hiển thị icon bên trái + tên/mô tả/stats bên phải; scroll lấy rarity/accent/school động.
- Fix crash khi hover do `List.of(container.getAllSpells())` gặp phần tử null; duyệt mảng có null-check.
- Spell cooldown/mana/cast time màu xanh; fix cooldown bị x2 khi attribute cooldown reduction về 0.
- Raise Hell hiển thị `Damage base (+bonus)` với phần bonus màu vàng.

### Debug UI

- Tích hợp owo-lib (optional dependency `owo`) và mở UI bằng `F8`.
- UI gán rarity cho item đang chọn/cầm tay: chọn item, chọn rarity, `Apply to Held`,
  `Copy Rarity Entry` (chỉ copy dòng entry, không có `{}`), `Write to File` ghi trực tiếp `rarities.json`.

### Obscure header và mixin

- `HeaderComponentMixin`: dịch tên item +4px, kéo dài separator theo content width, thêm chiều cao và vẽ badge
  type/rarity căn giữa dưới separator cho item có TooltipData; item thường giữ layout mặc định.
- `TooltipRendererMixin` capture content width; `ObscureMixinPlugin` bỏ qua mixin Obscure nếu mod không có mặt.
- Build thành công ở từng bước; các kiểm tra trực quan do người dùng thực hiện trong `runClient`.

## 2026-12-14 — Tooltip data-driven và Obscure Tooltips ban đầu

### Đã làm

- Dựng luồng tooltip JSON client-side: `TooltipDataReloadListener` → `TooltipManager` → `TooltipOverrideHandler`.
- Override nội dung tooltip vanilla, giữ tên item; hỗ trợ item/tag, priority, `replace`, `auto_stats`, lore, skills.
- Tích hợp Obscure Tooltips optional: style/effect resource, style áp theo item/rarity/spellbook; các hiệu ứng
  ban đầu dùng effect built-in (`shimmer`, `ray_glow`, `inward_particle`) và thử nghiệm `rim_light`/icon particle
  (sau đó bỏ `rim_light` và `spark.png`).
- Căn giữa title/separator cho item có TooltipData; ẩn label Obscure khi có tag.
- Tạo công cụ sinh badge type/rarity PNG 9px, thêm badge type mới và đổi palette Mythic ↔ Unique.
- Tạo 16 tooltip data ban đầu cho spellbook Iron's Spellbooks, tạm chuyển `flame_blade.json` vào
  `tooltips_disabled/`.
- Tạo bộ tài liệu `docs/` (GOALS, ARCHITECTURE, ROADMAP, WORKLOG, README).

### Vấn đề đã biết

- Tooltip JSON vẫn load ở client từ assets, chưa server-authoritative.
- Chưa có modifier/nâng cấp hoàn chỉnh; mới có nền DataComponent rarity.
- Chưa có test tự động; kiểm tra chủ yếu bằng `./gradlew build` + thử tay trong `runClient`.
- Mixin vào Obscure phụ thuộc phiên bản mod, cần kiểm tra khi nâng cấp.

### Việc tiếp theo

1. Chốt các câu hỏi trong `ROADMAP.md` và `ARCHITECTURE.md`.
2. Thiết kế schema `ItemDefinition` + `ItemInstanceData`.
3. Triển khai M3 server-authoritative theo điều kiện nghiệm thu đã ghi.
