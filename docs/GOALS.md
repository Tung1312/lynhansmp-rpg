# Mục tiêu dự án

## Tầm nhìn

Xây dựng lớp RPG data-driven cho modpack LynhanSMP trên NeoForge 1.21.1:

- Dữ liệu gameplay do server quyết định và lưu trữ.
- Client chỉ đọc dữ liệu đã được đồng bộ rồi hiển thị.
- Nội dung (tooltip, chỉ số, kỹ năng, modifier, nâng cấp) cấu hình bằng JSON/datapack, không hard-code từng item.
- Tương thích tăng dần với các mod có sẵn trong modpack, không làm sập pack nếu thiếu mod phụ.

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
- Chưa làm GUI nâng cấp/modifier.
- Chưa hỗ trợ sửa dữ liệu item từ phía client.
- Chưa bundle mod khác vào jar; modpack chịu trách nhiệm cài dependency.

## Tiêu chí thành công của giai đoạn kế tiếp

- Server load được definition từ `data/` và sync cho client khi join/reload.
- ItemStack có thể mang dữ liệu instance riêng và dữ liệu đó đến được client.
- Tooltip hiển thị đúng dữ liệu đã sync, kể cả khi client không có file datapack gốc.
- Không còn đường nào để client tự tạo hoặc sửa dữ liệu gameplay.
- Build và `runClient` sạch lỗi; có ít nhất một kiểm tra tự động cho parser/codec mới.
