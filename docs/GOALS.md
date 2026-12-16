# Mục tiêu dự án

## Tầm nhìn

Xây dựng lớp RPG data-driven cho modpack LynhanSMP trên NeoForge 1.21.1:

- Dữ liệu gameplay do server quyết định và lưu trữ.
- Client chỉ đọc dữ liệu đã được đồng bộ rồi hiển thị.
- Nội dung (tooltip, chỉ số, kỹ năng, modifier, nâng cấp) cấu hình bằng JSON/datapack, không hard-code từng item.
- Tương thích tăng dần với các mod có sẵn trong modpack, không làm sập pack nếu thiếu mod phụ.

## Trạng thái hiện tại (2026-12-15)

Đã có nền tảng tooltip/spellbook/equipment hoàn chỉnh ở phía client:

- Tooltip JSON cho 107 item/spellbook/weapon/armor/accessory/scroll của Iron's Spellbooks.
- Rarity gắn theo từng ItemStack qua DataComponent `lynhansmp_rpg:rarity`, có default theo item trong datapack `rpg/items/<mod>/<category>/<item>.json` (sync từ server).
- Stats đọc trực tiếp từ thuộc tính item/Curios; spell đọc từ `ISpellContainer` của Iron's Spellbooks (kể cả spellbook addon và item được imbue).
- Tooltip tự co giãn, stats 2 cột, passive, enchantment, spellbook grid + Ctrl cycle, imbued spell icon trái/mô tả phải.
- Style/effect Obscure Tooltips theo 17 theme × 7 rarity, mixin vào Obscure để resolve style động theo school/rarity của stack.
- Hai hiệu ứng tùy chỉnh của mod đăng ký vào Obscure: `lynhansmp_rpg:motes`, `lynhansmp_rpg:orbit`.
- UI debug rarity bằng owo-lib (F8): gán rarity cho item đang cầm, copy entry hoặc ghi trực tiếp field `rarity` trong item definition nguồn `data/lynhansmp_rpg/rpg/items/`.
- Debug tooltip: giữ `Alt` để xem tooltip gốc; `F9` bật/tắt mô tả spell.

## Mục tiêu ngắn hạn

1. **Server-authoritative item data**
   - Định nghĩa item tĩnh nằm ở server datapack.
   - Dữ liệu riêng của từng ItemStack nằm trong DataComponent và được vanilla đồng bộ sang client.
   - Client không tự quyết định chỉ số, modifier hay nâng cấp.

2. **Tooltip là lớp render**
   - Tooltip hiện tại tiếp tục hoạt động trong lúc chuyển đổi.
   - Tooltip mới đọc definition đã đồng bộ + dữ liệu instance trên stack.
   - Không đưa logic gameplay vào client resource pack.

3. **Nền tảng cho modifier và nâng cấp**
   - Mỗi item instance có thể có chỉ số roll, modifier, cấp nâng cấp riêng.
   - Cùng một loại item nhưng hai instance có thể hiển thị và hoạt động khác nhau.

## Mục tiêu dài hạn

- Hệ thống modifier/nâng cấp có validation và migration dữ liệu.
- Kỹ năng/chỉ số có hiệu lực gameplay thật, không chỉ hiển thị tooltip.
- API nội bộ cho datapack và các mod compat khác đăng ký nội dung.
- Có kiểm thử cho parser, data component và đồng bộ client/server.

## Non-goals hiện tại

- Chưa làm hệ thống chiến đấu hoàn chỉnh.
- Chưa làm GUI nâng cấp/modifier (UI hiện tại chỉ là debug rarity).
- Chưa hỗ trợ sửa dữ liệu item từ phía client.
- Chưa bundle mod khác vào jar; modpack chịu trách nhiệm cài dependency.

## Tiêu chí thành công của giai đoạn kế tiếp

- Server load được definition từ `data/` và sync cho client khi join/reload.
- ItemStack có thể mang dữ liệu instance riêng và dữ liệu đó đến được client.
- Tooltip hiển thị đúng dữ liệu đã sync, kể cả khi client không có file datapack gốc.
- Không còn đường nào để client tự tạo hoặc sửa dữ liệu gameplay.
- Build sạch lỗi; có ít nhất một kiểm tra tự động cho parser/codec mới.
