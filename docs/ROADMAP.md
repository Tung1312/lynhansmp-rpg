# Roadmap và tiến độ

Cập nhật lần cuối: 2026-12-21

## Tổng quan

| Milestone | Trạng thái | Ghi chú |
| --- | --- | --- |
| M0. Scaffold NeoForge | ✅ Đã xong | Build/chạy client; dependency chủ yếu tải từ Modrinth Maven, riêng Archaion/AAA Particles/Archie's Dinosaurs dùng jar local trong `libs/` |
| M1. Tooltip data-driven + RPG UI | ✅ Đã xong | 244 item definition (7 namespace), rarity component, spellbook/imbued spell, style/effect Obscure, HUD, debug UI |
| M2. Tài liệu hóa kiến trúc | ✅ Đã xong | Bộ tài liệu trong `docs/` + `AGENTS.md` cho AI Agent |
| M2.5. Tích hợp & can thiệp mod đích | 🟡 Đang làm | Đã có mixin cho Iron's/Unraveling/Obscure/vanilla HUD; mở rộng dần theo nhu cầu modpack |
| M3. Server-authoritative item data | 🟡 Đang làm | Tooltip/rarity definition đã ở datapack + sync; còn instance data/modifier |
| M4. Modifier/nâng cấp theo instance | ⬜ Backlog | Phụ thuộc M3; đã có nền DataComponent rarity và breakdown upgrade/enchant |
| M5. Gameplay stats/skills | ⬜ Backlog | Chưa thiết kế |

## M0 — Scaffold

- [x] NeoForge 21.1.268, Minecraft 1.21.1, Java 21.
- [x] Mod id `lynhansmp_rpg`, version `0.1.0`.
- [x] Compat loader optional theo mod đích (extension point; các compat hiện gọi static có guard).
- [x] `./gradlew build` thành công.
- [x] `./gradlew runClient` load mod thành công.
- [x] Chuyển dependency mod sang Modrinth Maven, pin version ID trong `gradle.properties`; giữ jar local trong `libs/` cho Archaion/AAA Particles/Archie's Dinosaurs.

## M1 — Tooltip

### Nền tảng tooltip

- [x] Load item definitions từ server datapack (`data/lynhansmp_rpg/rpg/items/<mod>/<category>/<item>.json`), sync payload.
- [x] Hỗ trợ item id, rarity, priority, `replace_vanilla`, stats auto/manual/hybrid, lore/passive.
- [x] Override giữ tên item, thay toàn bộ phần thân tooltip.
- [x] Body custom `LynhanTooltipBody` / `ClientLynhanTooltipBody` tự co giãn theo nội dung; optional `width` override.
- [x] Stats 2 cột: label trái, value phải; Attack Damage/Attack Speed là chỉ số flat màu xanh.
- [x] Stats đọc trực tiếp từ item attributes/Curios thay vì khai báo thủ công trong JSON.
- [x] `passive` field với bullet `✦`, hỗ trợ Minecraft legacy color code `§`/`&`.
- [x] Enchantment line một dòng, phân tách bằng dấu phẩy, màu xanh.
- [x] Lore được render sau passive và tham gia tính width tooltip.
- [x] `Alt` hiển thị tooltip gốc (bỏ qua override/style/badge của mod).

### Rarity và badge

- [x] Rarity chuyển sang DataComponent `lynhansmp_rpg:rarity` trên từng ItemStack.
- [x] Default rarity theo item trong `data/lynhansmp_rpg/rpg/items/<mod>/<category>/<item>.json` (107 mục hiện tại), sync từ server.
- [x] Default rarity chuyển sang `RarityDefaults` + sync từ datapack; `ModDataComponents.RARITY` giữ vai trò override per-instance.
- [x] Badge type/rarity dạng PNG 9px; badge type lấy từ tooltip data, rarity lấy từ stack component.
- [x] Thêm badge type `spellbook`, `firearm`, `scroll`, `ring`, `necklace`.
- [x] Bộ badge school (fire, ice, lightning, holy, blood, ender, evocation, nature, eldritch) cho spell.
- [x] Nâng rarity các set giáp phép theo hệ lên `rare`; `netherite_mage` rare; set common/uncommon giữ đúng phân loại.

### Iron's Spellbooks compat

- [x] Đọc spell từ `ISpellContainer` cho mọi item có spell container, kể cả spellbook addon.
- [x] Fallback `UniqueSpellBook.getSpells()` khi container rỗng.
- [x] Tooltip riêng cho 16 spellbook, vũ khí, giáp, ring/necklace và scroll.
- [x] Spellbook: grid icon spell + `Ctrl` đổi spell đang chọn; `F9` bật/tắt mô tả; hiển thị tên/description/stats/school badge.
- [x] Item imbued/scroll: mỗi spell hiển thị icon bên trái, tên + school badge, mô tả/stats bên phải/bên dưới.
- [x] Dòng `Can be Imbued (x/y)` căn trái trên cùng khu stats cho item có thể imbue.
- [x] Dòng affinity ability (`AffinityData`) cho Vampiric/Necronomicon; không coi affinity là spell có sẵn.
- [x] Spell cooldown/mana/cast time màu xanh; fix lỗi cooldown x2 khi attribute reduction trả 0.
- [x] Scroll lấy rarity/school động theo spell bên trong; accent theo rarity definition của spell.
- [x] Raise Hell hiển thị `Damage base (+bonus)` với phần bonus màu vàng.

### Obscure Tooltips + style/effect

- [x] Header Obscure: tên item dịch +4px, separator kéo dài theo content width, badge type/rarity căn giữa dưới separator, giữ layout mặc định cho item không có data.
- [x] 17 theme style × 7 rarity (`style/`, `element/panel/`); style resolve động theo rarity component và school của scroll.
- [x] Mixin `TooltipDefinitionMixin` inject style mod vào `TooltipDefinition.aggregateStyleFor`.
- [x] Hiệu ứng tùy chỉnh đăng ký vào Obscure effect registry: `lynhansmp_rpg:motes`, `lynhansmp_rpg:orbit`.
- [x] Phân tầng hiệu ứng:
  - common: none
  - uncommon: `shimmer_soft`
  - rare: `shimmer` + `motes`
  - epic: `shimmer` + `motes` + `orbit`
  - legendary: `shimmer` + `motes` + `orbit` + `ray_glow`
  - mythic/unique: thêm `inward_particle`
- [x] Icon `burst` cho epic, `spin` cho legendary/mythic/unique.
- [x] Đã loại bỏ các hiệu ứng thử nghiệm `sweep`, `pulse`, `shooting_star`.

### Debug UI

- [x] UI owo-lib mở bằng `F8`: chọn item (textbox/Prev/Next/Use Held), chọn rarity, `Apply to Held`.
- [x] `Copy Rarity Entry` chỉ copy đúng dòng `\"itemId\": \"rarity\"`.
- [x] `Write to File` ghi trực tiếp field `rarity` trong item definition nguồn `data/lynhansmp_rpg/rpg/items/`.
- [ ] Test tự động cho parser/UI (hiện chưa có test).

## M2 — Tài liệu

- [x] Mục tiêu và non-goals.
- [x] Kiến trúc hiện tại và kiến trúc đích.
- [x] Roadmap, trạng thái, backlog.
- [x] Worklog cập nhật theo các mốc tooltip/rarity/style/debug UI.
- [x] `AGENTS.md` làm điểm vào cho AI Agent (bản đồ repo, quy ước, mixin, gotchas, quy trình).
- [x] Cập nhật toàn bộ tài liệu theo định vị "mod tích hợp/gắn kết + hệ RPG dùng chung".
- [ ] Chốt các quyết định trong `ARCHITECTURE.md` trước khi code M3.

## M2.5 — Tích hợp & can thiệp mod đích

### Mục tiêu

Gắn kết các mod trong modpack thành hành vi thống nhất bằng Mixin/event hook có kiểm soát, đồng thời giữ
an toàn khi thiếu mod (`ModList` guard hoặc mixin plugin). Tooltip/rarity chỉ là một phần của lớp này.

### Đã xong

- [x] `ImbuedSpellMixin` + `UnravelingSpellsMixin` + `ImbuedSpellContext`: cast từ item imbued (`SWORD`) bỏ qua
  điều kiện học spell của Iron's/Unraveling; `SCROLL`/`SPELLBOOK` vẫn phải học.
- [x] Tắt scramble/obfuscation tên spell/scroll của Unraveling (`shouldObfuscate=false`).
- [x] `ScrollNameMixin`: mọi spell scroll Iron's thành "Magic Scroll".
- [x] `ItemNameMixin`: ẩn hậu tố `+N` upgrade trên tên item (chỉ apply khi có Iron's).
- [x] `ManaBarOverlayMixin`: mana bar Iron's luôn hiện và hạ vị trí khớp health bar mới.
- [x] HUD client: health/armor/absorption riêng, ẩn health/armor/food vanilla, giữ `rightHeight`, dịch tên item
  đang chọn lên 10px.
- [x] Obscure Tooltips: header offset/badge/separator, style động theme×rarity/school, tint viền panel theo
  accent rarity, hiệu ứng riêng `motes`/`orbit`.
- [x] Optional-safe: `ObscureMixinPlugin` bỏ qua mixin đích khi thiếu mod; compat guard `ModList.isLoaded`.

### Backlog / mở rộng

- [ ] Chuẩn hóa các module tích hợp vào `CompatLoader`/`CompatModule` khi cần setup sớm.
- [ ] Rà soát `ItemNameMixin` để tránh ảnh hưởng custom name/rename toàn cục (chỉ target hành vi Iron's nếu khả thi).
- [ ] Bổ sung mixin/hook cho các tương tác modpack mới khi có yêu cầu (Cataclysm/Legendary Monsters/Artifice/EMI/...).
- [ ] Test thiếu từng mod đích (chỉ Iron's, không Obscure, không Unraveling, không Curios) để xác nhận không crash.
- [ ] Ghi danh sách mixin + version mod đích tương thích vào tài liệu khi nâng cấp dependency.

## M3 — Server-authoritative item data

### Mục tiêu

Chuyển nguồn dữ liệu item sang server, client chỉ nhận và render.

### Task dự kiến

- [ ] Chốt schema `ItemDefinition` và `ItemInstanceData`.
- [ ] Đưa `type`/`style`/`width`/`accent` và các field tooltip vào definition server-side.
- [x] Chuyển default rarity trong `rarities.json` sang dữ liệu server-side (đã đọc từ datapack qua reload listener).
- [ ] Tạo DataComponent cho dữ liệu instance (mở rộng ngoài rarity).
- [x] Tạo server reload listener đọc definition từ `data/`.
- [x] Tạo payload sync definition cho client.
- [x] Sync khi player join và khi datapack reload.
- [x] Client lưu definition đã sync và render tooltip từ đó.
- [ ] Giữ tương thích schema tooltip cũ nếu khả thi.
- [ ] Thêm kiểm tra parser/codec tối thiểu.
- [ ] Cập nhật tài liệu sau khi chốt schema.

### Điều kiện nghiệm thu

- [ ] Client không đọc trực tiếp definition gameplay từ assets.
- [ ] Server thay đổi definition → client nhận sau reload/join.
- [ ] Item instance giữ được dữ liệu riêng sau khi lưu world và vào lại.
- [ ] Dữ liệu instance đến được client qua sync của ItemStack.
- [ ] Không crash khi client chưa nhận definition.
- [ ] `./gradlew build` sạch lỗi và có kiểm tra thủ công trong game.

## M4 — Modifier và nâng cấp

- [ ] Chọn nơi lưu modifier/nâng cấp: DataComponent.
- [ ] Validate modifier id, cấp, giá trị roll.
- [ ] Rarity per-instance có thể tăng/giảm bởi modifier (đã có nền component rarity).
- [ ] Tooltip hiển thị base + modifier + nâng cấp.
- [ ] Server command/admin tool để thêm/bớt modifier.
- [ ] Migration dữ liệu item cũ.
- [ ] Test round-trip codec và sync.

## M5 — Gameplay

- [ ] Áp stats vào attribute/modifier thật.
- [ ] Skill/cooldown/cost hoạt động server-side.
- [ ] Chống exploit client gửi dữ liệu sai.
- [ ] Cân bằng và kiểm thử nhiều người chơi.

## Backlog khác

- [x] UI debug rarity bằng owo-lib.
- [x] Style/effect theo theme và rarity.
- [ ] Nhiều theme/hiệu ứng Obscure hơn nếu cần.
- [ ] GUI xem chi tiết item/modifier.
- [ ] Datagen cho definition.
- [ ] CI build.
- [ ] Kiểm tra tự động parser/rarity/style.
- [x] Gộp 2 thư mục texture (`texture/` + `textures/`) về `textures/` chuẩn Minecraft.
- [x] Tự động tải mod dependency từ Modrinth Maven; dùng thêm jar local trong `libs/` cho Archaion/AAA Particles/Archie's Dinosaurs.

## Câu hỏi mở

1. Base stats nên nằm trong definition hay snapshot vào từng instance?
2. Có cần hỗ trợ item vanilla có dữ liệu RPG ngay từ đầu không, hay chỉ item custom?
3. Payload sync có cần chia batch/version không?
4. Có giữ `TooltipData` hiện tại làm render model, hay thay bằng model mới?
5. Có cần hỗ trợ server không cài Obscure Tooltips nhưng client có cài không?
6. Có cần đồng bộ thay đổi rarity data mà không cần khởi động lại game không? (đã sync qua `/reload` và payload).
