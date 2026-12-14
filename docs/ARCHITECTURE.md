# Kiến trúc

## Trạng thái hiện tại

Luồng tooltip hiện tại:

```text
assets/lynhansmp_rpg/lynhansmp_rpg/tooltips/*.json
        │
        ▼ (client resource reload)
TooltipDataReloadListener
        │
        ▼
TooltipManager (client, static)
        │
        ├── ItemTooltipEvent: tìm TooltipData khớp item/tag, override dòng gốc, gắn style Obscure
        ├── TooltipGatherHandler (RenderTooltipEvent.GatherComponents):
        │     chèn LynhanTooltipBody (stats 2 cột + skills/passives), giới hạn max width 220, min width 120
        └── TooltipDebug: giữ SHIFT để bỏ qua override và hiển thị tooltip gốc

ClientLynhanTooltipBody:
        ├── stats: label căn trái, value căn phải theo toàn bộ content width
        ├── separator trước skills/passives
        └── wrap trong MAX_CONTENT_WIDTH; lore tạm ẩn

HeaderComponentMixin + TagBadgeRenderer (client, chỉ khi có Obscure):
        ├── căn giữa item name và separator cho item có TooltipData
        ├── item có type/rarity: thay label phụ bằng badge ảnh
        ├── vẽ badge type trước, rarity sau, bên dưới separator
        └── getWidth luôn đủ rộng cho title/tổng badge (+8px đệm) và MIN_CONTENT_WIDTH
```

Điểm mạnh:

- Data-driven, thêm item/tooltip không cần code.
- Thay được nội dung vanilla, giữ tên item.
- Tích hợp Obscure Tooltips optional, có hiệu ứng và căn giữa riêng cho item được chỉnh.
- `type`/`rarity` tùy chọn trong tooltip JSON; badge lấy từ `assets/lynhansmp_rpg/texture/tags/{type,rarity}/<tên>.png`.
- Bảng màu rarity: Mythic dùng palette hồng tím, Unique dùng palette đỏ; type dùng palette xám chung.

Giới hạn:

- `TooltipData` là model render/UI đang được load ở client, kể cả `type`/`rarity`.
- Chưa có dữ liệu riêng cho từng ItemStack.
- Chưa có sync definitions từ server.
- Chưa có gameplay stat/modifier; mới là tooltip.
- Chưa phân tách rõ definition tĩnh và dữ liệu instance.
- Badge type/rarity thiếu file sẽ bị bỏ qua kèm cảnh báo, không làm hỏng tooltip.

## Kiến trúc đích

### Nguyên tắc

1. **Server là nguồn sự thật** cho chỉ số, modifier, nâng cấp và nội dung gameplay.
2. **Client chỉ render** dữ liệu đã được sync; không tính toán giá trị gameplay cuối cùng.
3. **Definition tĩnh** nằm trong datapack của server.
4. **Dữ liệu từng item instance** nằm trong DataComponent gắn trên `ItemStack`.
5. Mod phụ (ví dụ Obscure Tooltips) chỉ ảnh hưởng cách render, không ảnh hưởng dữ liệu.

### Phân tách dữ liệu

| Loại | Ví dụ | Nơi lưu | Ai sửa |
| --- | --- | --- | --- |
| Item definition | tên hiển thị, lore gốc, style, skill gốc | Server datapack | Datapack/admin |
| Base stats | attack power gốc, mana cost gốc | Server datapack, có thể snapshot vào instance | Server |
| Instance data | roll chỉ số, modifier, cấp nâng cấp, durability RPG | `ItemStack` DataComponent | Server only |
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
        ├── ItemStack.get(ModDataComponents.ITEM_DATA)  ← sync tự động qua component patch
        │
        ▼
ItemTooltipEvent
        │
        ├── resolve definition theo item/tag
        ├── áp instance data (modifier/upgrade/roll)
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

### Quyết định cần chốt trước khi code

1. **Tên và schema definition**: giữ tương thích schema hiện tại đến mức nào?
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

## Rủi ro

- Client vào server trước khi sync xong → cần trạng thái "chưa có definition" và không crash.
- Datapack reload làm thay đổi definition giữa chừng → cần version/revision trong payload.
- Dữ liệu instance quá lớn hoặc chứa NBT tùy ý → giới hạn schema, validate codec.
- Sửa trực tiếp tooltip JSON hiện tại có thể che mất lỗi kiến trúc; chỉ nên mở rộng sau khi có model server-side.
- Mixin vào Obscure có thể gãy khi mod cập nhật → giữ plugin kiểm tra class và fallback an toàn.
- Chưa có test tự động → parser/codec mới cần self-check hoặc test tối thiểu.

## Ghi chú migration

Khi chuyển tooltip JSON hiện tại sang server datapack:

- Chuyển cả `type`/`rarity`/`style` vào `ItemDefinition` server-side để client không tự quyết định tag hiển thị.
- Giữ file cũ trong một nhánh/changelog để đối chiếu.
- Parser mới nên đọc được schema cũ nếu có thể, hoặc cung cấp script chuyển đổi.
- Không xóa dữ liệu người chơi; DataComponent mới phải có giá trị mặc định an toàn.
