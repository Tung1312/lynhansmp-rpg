# Roadmap và tiến độ

Cập nhật lần cuối: 2026-12-15

## Tổng quan

| Milestone | Trạng thái | Ghi chú |
| --- | --- | --- |
| M0. Scaffold NeoForge | ✅ Đã xong | Build và `runClient` chạy được |
| M1. Tooltip data-driven | ✅ Đã xong | JSON client-side, full override, style/effect Obscure |
| M2. Tài liệu hóa kiến trúc | ✅ Đã xong | Bộ tài liệu trong `docs/` |
| M3. Server-authoritative item data | ⏳ Chưa bắt đầu | Cần chốt schema và cách sync |
| M4. Modifier/nâng cấp theo instance | ⬜ Backlog | Phụ thuộc M3 |
| M5. Gameplay stats/skills | ⬜ Backlog | Chưa thiết kế |

## M0 — Scaffold

- [x] NeoForge 21.1.268, Minecraft 1.21.1, Java 21.
- [x] Mod id `lynhansmp_rpg`, version `0.1.0`.
- [x] Compat loader optional theo mod đích.
- [x] `./gradlew build` thành công.
- [x] `./gradlew runClient` load mod thành công.

## M1 — Tooltip

- [x] Load tooltip JSON từ client assets.
- [x] Hỗ trợ item id và item tag.
- [x] Priority, lore, stats, skills, passives, accent.
- [x] `replace` mặc định `true`, `auto_stats` mặc định `false`.
- [x] Override giữ tên item, thay toàn bộ phần thân tooltip.
- [x] Tích hợp Obscure Tooltips optional.
- [x] Style/effect JSON resources cho chủ đề lửa.
- [x] Căn giữa tên item và separator của Obscure cho item được chỉnh.
- [x] Hỗ trợ `type`/`rarity` trong tooltip JSON; vẽ badge type trước rarity sau dưới separator, giữ nguyên item name.
- [x] Đổi màu rarity Mythic ↔ Unique; thêm badge type Spellbook, Firearm, Scroll.
- [x] Item bình thường giữ layout Obscure mặc định.
- [x] Xóa file example không còn dùng.
- [x] Tạm disable data `flame_blade` (chuyển vào `tooltips_disabled/`).
- [x] Thêm data tooltip riêng cho 16 spellbook của Iron's Spellbooks (type `spellbook`, rarity/accent/lore/stats/spells riêng).
- [x] Bố cục mới: icon + tên / separator / tag badges / stats / separator / skills-passives.
- [x] Stats 2 cột: label trái, value phải; tạm ẩn lore.
- [x] Giới hạn chiều ngang: max 220px, min 120px và min theo tổng tag badges (+8px) để tên/badge không bị chèn.
- [x] Giữ `SHIFT` để xem tooltip gốc.
- [x] Spellbook: mục `Inscribed Spell:` có separator, grid icon spell Iron's Spellbooks, `Ctrl` + cuộn chuột đổi spell để xem mô tả/stats.
- [ ] Test tự động cho parser (hiện chưa có test).

## M2 — Tài liệu

- [x] Mục tiêu và non-goals.
- [x] Kiến trúc hiện tại và kiến trúc đích.
- [x] Roadmap, trạng thái, backlog.
- [x] Worklog.
- [ ] Chốt các quyết định trong `ARCHITECTURE.md` trước khi code M3.

## M3 — Server-authoritative item data

### Mục tiêu

Chuyển nguồn dữ liệu item sang server, client chỉ nhận và render.

### Task dự kiến

- [ ] Chốt schema `ItemDefinition` và `ItemInstanceData`.
- [ ] Đưa `type`/`rarity`/`style` vào definition server-side.
- [ ] Tạo DataComponent cho dữ liệu instance.
- [ ] Tạo server reload listener đọc definition từ `data/`.
- [ ] Tạo payload sync definition cho client.
- [ ] Sync khi player join và khi datapack reload.
- [ ] Client lưu definition đã sync và render tooltip từ đó.
- [ ] Giữ tương thích schema tooltip cũ nếu khả thi.
- [ ] Thêm kiểm tra parser/codec tối thiểu.
- [ ] Cập nhật tài liệu sau khi chốt schema.

### Điều kiện nghiệm thu

- [ ] Client không đọc trực tiếp definition gameplay từ assets.
- [ ] Server thay đổi definition → client nhận sau reload/join.
- [ ] Item instance giữ được dữ liệu riêng sau khi lưu world và vào lại.
- [ ] Dữ liệu instance đến được client qua sync của ItemStack.
- [ ] Không crash khi client chưa nhận definition.
- [ ] `./gradlew build` và `runClient` sạch lỗi.

## M4 — Modifier và nâng cấp

- [ ] Chọn nơi lưu modifier/nâng cấp: DataComponent.
- [ ] Validate modifier id, cấp, giá trị roll.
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

- [ ] Auto stats từ attribute có kiểm soát hiển thị.
- [ ] Nhiều theme tooltip hơn (băng, độc, sét...).
- [ ] GUI xem chi tiết item/modifier.
- [ ] Datagen cho definition.
- [ ] CI build.

## Câu hỏi mở

1. Base stats nên nằm trong definition hay snapshot vào từng instance?
2. Có cần hỗ trợ item vanilla có dữ liệu RPG ngay từ đầu không, hay chỉ item custom?
3. Payload sync có cần chia batch/version không?
4. Có giữ `TooltipData` hiện tại làm render model, hay thay bằng model mới?
5. Có cần hỗ trợ server không cài Obscure Tooltips nhưng client có cài không?
