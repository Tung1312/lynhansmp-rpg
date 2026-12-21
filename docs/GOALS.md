# Mục tiêu dự án

## Tầm nhìn

Xây dựng **lớp tích hợp/gắn kết (integration layer)** cho modpack LynhanSMP trên NeoForge 1.21.1:
kết nối các mod rời rạc thành một trải nghiệm RPG thống nhất, đồng thời bổ sung hệ thống RPG dùng chung
do server quyết định.

- **Điều phối & sửa đổi hành vi mod khác**: dùng Mixin, event hook, override logic/render để các mod
  (Iron's Spellbooks, Unraveling Spells, Obscure Tooltips, Curios, Cataclysm, Legendary Monsters,
  Iron's Artifice, owo-lib, ...) hoạt động ăn ý theo luật của modpack thay vì mỗi mod một kiểu.
- **Hệ RPG dùng chung**: item definition, rarity, tooltip, HUD, chỉ số, modifier, nâng cấp, kỹ năng —
  cấu hình bằng JSON/datapack, không hard-code từng item.
- **Server-authoritative**: dữ liệu gameplay do server quyết định và lưu trữ; client chỉ nhận dữ liệu đã
  đồng bộ rồi hiển thị.
- **Optional-safe**: mod vẫn hoạt động và không làm sập pack khi thiếu mod đích; mọi can thiệp mod ngoài
  đều có guard (`ModList.isLoaded` hoặc mixin plugin).

Tooltip/rarity/badge là **một phần tính năng chính** đã hoàn thiện, không phải toàn bộ phạm vi của mod.

## Trạng thái hiện tại (2026-12-18)

### Lớp tích hợp / can thiệp mod khác

- Iron's Spellbooks + Unraveling Spells:
  - Cho phép cast spell từ item imbued (`CastSource.SWORD`) bỏ qua điều kiện đã học qua
    `ImbuedSpellMixin` + `UnravelingSpellsMixin` + `ImbuedSpellContext`.
  - Tắt scramble/obfuscation tên spell và scroll của Unraveling.
  - Đổi mọi spell scroll của Iron's thành tên chung "Magic Scroll"; ẩn hậu tố `+N` trên tên item.
- Iron's Spellbooks HUD: mana bar luôn hiển thị (trừ spectator) và hạ vị trí để khớp health bar của mod.
- Obscure Tooltips + Fragmentum: header offset/badge/separator, style động theo rarity/theme/school,
  viền panel theo accent rarity, đăng ký hiệu ứng riêng `lynhansmp_rpg:motes`, `lynhansmp_rpg:orbit`.
- HUD client: health/armor bar riêng thay health/armor/food vanilla, giữ chiều cao food row để mana bar
  Iron's thẳng hàng, dịch tên item đang chọn lên 10px.

### Hệ thống RPG data-driven

- 244 item definition từ server datapack: `irons_spellbooks` 107, `cataclysm` 51,
  `legendary_monsters` 39, `irons_artifice` 9, `artifice_heavy_artillery` 3, `ec_ad` 33, `archaion` 2.
- 7 rarity definition (`common`, `uncommon`, `rare`, `epic`, `legendary`, `mythic`, `unique`) chứa
  accent, progression, style_theme.
- Rarity gắn theo từng `ItemStack` qua DataComponent `lynhansmp_rpg:rarity`, default theo item sync từ server.
- Stats đọc trực tiếp từ attribute item/Curios/Iron's (kể cả upgrade orb, enchantment breakdown);
  spell đọc từ `ISpellContainer` (kể cả spellbook addon và item được imbue).
- Tooltip tự co giãn, stats 2 cột, passive, lore, enchantment, spellbook grid + `Ctrl` cycle,
  imbued/scroll spell rows, spell chưa học grayscale + qmark.
- Style/effect Obscure theo 17 theme × 7 rarity.
- Debug UI rarity bằng owo-lib (`F8`): gán rarity cho item đang cầm, copy entry hoặc ghi trực tiếp field
  `rarity` trong item definition nguồn.
- Debug tooltip: giữ `Alt` xem tooltip gốc; `F9` bật/tắt mô tả spell.
- Dependency mod phần lớn được Gradle tải từ Modrinth Maven; riêng Archaion, AAA Particles và Archie's Dinosaurs
  dùng jar local trong `libs/` (không commit jar; `Astemir Re Lib` tải từ Modrinth Maven).

### Chưa có

- Gameplay stat/modifier/skill áp thực sự vào gameplay (hiện chủ yếu phục vụ hiển thị/tooltip).
- Dữ liệu instance ngoài rarity; hệ modifier/nâng cấp hoàn chỉnh.
- Test tự động.

## Mục tiêu ngắn hạn

1. **Mở rộng lớp tích hợp mod (trọng tâm)**
   - Tiếp tục điều phối luật chơi/hiển thị giữa các mod đích (Iron's/Unraveling/Curios/Obscure/Cataclysm/
     Legendary Monsters/Artifice...) bằng mixin/event hook có kiểm soát.
   - Chuẩn hóa `CompatLoader`/`CompatModule` cho các module cần setup lúc common setup.
   - Giữ mọi can thiệp optional-safe và ghi rõ phạm vi ảnh hưởng khi thêm mixin.

2. **Server-authoritative item data**
   - Định nghĩa item tĩnh nằm ở server datapack (đã có).
   - Dữ liệu riêng của từng `ItemStack` nằm trong DataComponent và được vanilla đồng bộ sang client.
   - Client không tự quyết định chỉ số, modifier hay nâng cấp.

3. **Tooltip là lớp render**
   - Tooltip hiện tại tiếp tục hoạt động trong lúc chuyển đổi.
   - Tooltip mới đọc definition đã đồng bộ + dữ liệu instance trên stack.
   - Không đưa logic gameplay vào client resource pack.

4. **Nền tảng cho modifier và nâng cấp**
   - Mỗi item instance có thể có chỉ số roll, modifier, cấp nâng cấp riêng.
   - Cùng một loại item nhưng hai instance có thể hiển thị và hoạt động khác nhau.

## Mục tiêu dài hạn

- Bộ tích hợp hoàn chỉnh cho toàn modpack: các mod tương tác theo luật thống nhất, có tài liệu hành vi.
- Hệ thống modifier/nâng cấp có validation và migration dữ liệu.
- Kỹ năng/chỉ số có hiệu lực gameplay thật, không chỉ hiển thị tooltip.
- API nội bộ cho datapack và các mod compat khác đăng ký nội dung.
- Có kiểm thử cho parser, data component, mixin guard và đồng bộ client/server.

## Non-goals hiện tại

- Chưa làm hệ thống chiến đấu hoàn chỉnh từ đầu.
- Chưa làm GUI nâng cấp/modifier (UI hiện tại chỉ là debug rarity).
- Chưa hỗ trợ sửa dữ liệu item từ phía client.
- Không bundle mod khác vào jar; modpack chịu trách nhiệm cài dependency runtime (Gradle chỉ tải dependency
  cho môi trường dev/build).

## Tiêu chí thành công của giai đoạn kế tiếp

- Server load được definition từ `data/` và sync cho client khi join/reload.
- ItemStack có thể mang dữ liệu instance riêng và dữ liệu đó đến được client.
- Tooltip hiển thị đúng dữ liệu đã sync, kể cả khi client không có file datapack gốc.
- Không còn đường nào để client tự tạo hoặc sửa dữ liệu gameplay.
- Mỗi mod đích có ít nhất một hành vi tích hợp được ghi rõ trong `FEATURES.md` và có guard khi thiếu mod.
- Build sạch lỗi; có ít nhất một kiểm tra tự động cho parser/codec mới.
