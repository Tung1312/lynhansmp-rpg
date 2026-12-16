# Roadmap và tiến độ

Cập nhật lần cuối: 2026-12-15

## Tổng quan

| Milestone | Trạng thái | Ghi chú |
| --- | --- | --- |
| M0. Scaffold NeoForge | ✅ Đã xong | Build và chạy client được |
| M1. Tooltip data-driven + RPG UI | ✅ Đã xong | 107 tooltip data, rarity component, spellbook/imbued spell, style/effect Obscure, debug UI |
| M2. Tài liệu hóa kiến trúc | ✅ Đã xong | Bộ tài liệu trong `docs/` cập nhật theo trạng thái hiện tại |
| M3. Server-authoritative item data | 🟡 Đang làm | Tooltip/rarity definition đã ở datapack + sync; còn instance data/modifier |
| M4. Modifier/nâng cấp theo instance | ⬜ Backlog | Phụ thuộc M3; đã có nền DataComponent rarity |
| M5. Gameplay stats/skills | ⬜ Backlog | Chưa thiết kế |

## M0 — Scaffold

- [x] NeoForge 21.1.268, Minecraft 1.21.1, Java 21.
- [x] Mod id `lynhansmp_rpg`, version `0.1.0`.
- [x] Compat loader optional theo mod đích.
- [x] `./gradlew build` thành công.
- [x] `./gradlew runClient` load mod thành công.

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
- [ ] Chốt các quyết định trong `ARCHITECTURE.md` trước khi code M3.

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

## Câu hỏi mở

1. Base stats nên nằm trong definition hay snapshot vào từng instance?
2. Có cần hỗ trợ item vanilla có dữ liệu RPG ngay từ đầu không, hay chỉ item custom?
3. Payload sync có cần chia batch/version không?
4. Có giữ `TooltipData` hiện tại làm render model, hay thay bằng model mới?
5. Có cần hỗ trợ server không cài Obscure Tooltips nhưng client có cài không?
6. Có cần đồng bộ thay đổi rarity data mà không cần khởi động lại game không? (đã sync qua `/reload` và payload).
