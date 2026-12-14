# Worklog

## 2026-12-15 — Spellbook tooltip: Inscribed Spell grid + Ctrl scroll

### Đã làm

- Thêm `SpellEntry` + `IronsSpellbooksCompat`: đọc active spells từ `ISpellContainer` (fallback `UniqueSpellBook.getSpells()`), lấy icon `AbstractSpell.getSpellIconResource()`, tên, guide description và stat lines từ `TooltipsUtils`.
- `ClientLynhanTooltipBody`: thêm separator + tiêu đề `Inscribed Spell:`, grid icon 16x16 (8 cột, căn giữa, outline accent cho spell đang chọn), bên dưới là tên + mô tả + stats của spell đang chọn. Spellbook không có live spell sẽ fallback sang `skills`/`passives` trong JSON.
- `SpellTooltipState` + `MouseHandlerMixin`: giữ `Ctrl` và cuộn chuột để đổi spell đang chọn khi tooltip spellbook đang hiển thị.
- Giữ nguyên `MAX_CONTENT_WIDTH = 240`, `MIN_CONTENT_WIDTH = 190`; `SHIFT` vẫn hiển thị tooltip gốc.
- `./gradlew build` thành công; `runClient` khởi động sạch lỗi mixin, load 16 tooltip override. Chưa kiểm tra trực quan grid/Ctrl scroll.

## 2026-12-15 — Bố cục tooltip mới, min/max width, debug SHIFT

### Đã làm

- Chuyển phần thân tooltip sang custom `TooltipComponent`:
  - `LynhanTooltipBody` + `ClientLynhanTooltipBody` render stats 2 cột (label trái, value phải) và skills/passives có wrap.
  - `TooltipGatherHandler` chèn body trong `RenderTooltipEvent.GatherComponents`, xóa text gốc sau dòng title khi `replace`.
  - `ClientSetup` đăng ký factory cho `LynhanTooltipBody`.
- Bố cục: header icon + tên căn giữa → separator → tag badges → auto stats/stats → separator → skills/passives.
- Tạm ẩn lore khỏi render (parser vẫn đọc để giữ schema).
- Giới hạn chiều ngang: `MAX_CONTENT_WIDTH = 220`; thêm `MIN_CONTENT_WIDTH = 120`; header nới rộng tối thiểu theo tổng kích thước tag badges (+8px đệm) để tên/badge không bị chèn/cắt.
- Debug: giữ `SHIFT` để bỏ qua override, style tùy chỉnh, badge và căn giữa header → hiển thị tooltip gốc.
- `HEADER` dùng `TooltipDebug.showVanilla()` để trả layout Obscure mặc định khi giữ SHIFT.
- `./gradlew build` thành công; `runClient` load 16 tooltip override sạch lỗi. Đã quan sát bố cục stats 2 cột trước khi sửa nốt dòng text gốc bị sót và thêm min width; chưa có ảnh kiểm tra lại sau thay đổi cuối.

## 2026-12-15 — Tooltip data riêng cho Iron's Spellbooks

### Đã làm

- Tạm disable `flame_blade.json`: chuyển sang `assets/lynhansmp_rpg/lynhansmp_rpg/tooltips_disabled/` để không bị reload listener quét.
- Thêm 16 file tooltip riêng cho từng spellbook đã đăng ký của `irons_spellbooks` (copper, iron, gold, diamond, netherite, rotten, blaze, dragonskin, druidic, villager, ice, evoker, necronomicon, cursed_doll, wimpy, legendary).
- Mỗi file có `type: "spellbook"`, rarity theo cấp, accent theo trường phái, lore riêng, stats (spell slots, mana, spell power, cooldown/cast time, spell resistance) và danh sách spell đặc trưng cho Evoker/Necronomicon/Cursed Doll.
- `./gradlew build` thành công; `runClient` log `Loaded 16 tooltip override(s)`, không có lỗi parse.

## 2026-12-15 — Tag badge cho tooltip, hoàn thiện title item

### Đã làm

- Đổi bảng màu rarity: `mythic.png` dùng palette hồng tím cũ của Unique; `unique.png` dùng palette đỏ cũ của Mythic.
- Thêm badge type `spellbook` (60x9), `firearm` (48x9), `scroll` (42x9) theo palette xám của các type hiện có.
- Mở rộng tooltip JSON với `type` và `rarity` tùy chọn (tên file trong `texture/tags/type/` và `texture/tags/rarity/`).
- Thêm `TagBadgeRenderer`: đọc kích thước PNG (cache theo ResourceLocation), căn giữa và vẽ type trước, rarity sau (cách 2px); badge thiếu bị bỏ qua và ghi cảnh báo.
- Cập nhật `HeaderComponentMixin`:
  - Item name vẫn được render căn giữa cho item có `TooltipData`.
  - Item có `type`/`rarity`: ẩn label phụ của Obscure, tăng chiều cao header thêm 12px và vẽ badge căn giữa bên dưới thanh separator.
  - Item không có tag hoặc không có data giữ layout cũ.
- Cập nhật `flame_blade.json` mẫu: `"type": "weapon"`, `"rarity": "mythic"`.
- `./gradlew build` thành công; `runClient` khởi động sạch lỗi mixin, load 1 tooltip override. Người dùng đã kiểm tra trực quan và xác nhận đúng.

## 2026-12-14 — Tài liệu hóa trước khi triển khai server data

### Đã làm

- Tạo bộ tài liệu dự án trong `docs/`:
  - `README.md`: mục lục và quy ước trạng thái.
  - `GOALS.md`: mục tiêu ngắn/dài hạn, non-goals, tiêu chí thành công.
  - `ARCHITECTURE.md`: luồng hiện tại, kiến trúc đích server-authoritative, quyết định cần chốt và rủi ro.
  - `ROADMAP.md`: milestone M0–M5, task, điều kiện nghiệm thu, backlog, câu hỏi mở.
  - `WORKLOG.md`: file này.
- Chưa sửa code, chưa đổi schema, chưa chạy build lại vì chỉ thêm tài liệu.

### Kết quả trước đó

- Mod build thành công trên NeoForge 21.1.268 / Minecraft 1.21.1 / Java 21.
- `runClient` tải mod, Obscure Tooltips và Fragmentum thành công.
- Tooltip JSON client-side hoạt động:
  - Override toàn bộ phần thân tooltip, giữ tên item.
  - Hỗ trợ item/tag, priority, lore, stats, skills, passives, accent, style.
- Tích hợp Obscure Tooltips:
  - Load style/effect resources của mod.
  - Đăng ký definition động theo item khớp dữ liệu.
  - Hiệu ứng lửa hoạt động ở mức resource/render.
  - Căn giữa tiêu đề và separator chỉ cho item có TooltipData.
- Đã xóa `examples/tooltips/flame_blade.json` vì không còn tham chiếu.
- Không còn unit test trong repo; mới kiểm tra bằng build, log resource reload và quan sát tooltip trong `runClient`.

### Vấn đề đã biết

- Dữ liệu tooltip vẫn được load ở client từ assets, chưa phải server-authoritative.
- Chưa có dữ liệu riêng theo từng ItemStack.
- Chưa có modifier/nâng cấp, chỉ có nội dung hiển thị.
- Chưa có test tự động cho parser/style sync.
- Mixin vào Obscure phụ thuộc phiên bản mod; plugin đã có kiểm tra class nhưng cần kiểm tra lại khi nâng cấp Obscure.

### Việc tiếp theo

1. Chốt các câu hỏi trong `ROADMAP.md` và `ARCHITECTURE.md`.
2. Thiết kế schema `ItemDefinition` + `ItemInstanceData`.
3. Triển khai M3 theo điều kiện nghiệm thu đã ghi.
