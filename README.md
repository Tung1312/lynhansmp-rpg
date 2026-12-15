# LynhanSMP RPG (`lynhansmp_rpg`)

Mod NeoForge 1.21.1 cung cấp lớp RPG data-driven và tooltip tùy chỉnh cho modpack LynhanSMP.
Hiện tại mod tập trung vào tooltip/spellbook/equipment của Iron's Spellbooks, rarity theo từng item instance,
style/hiệu ứng Obscure Tooltips và công cụ debug rarity trong game.

- NeoForge `21.1.268`, Minecraft `1.21.1`, Java 21
- ModDevGradle `2.0.150`, Gradle 9.8.2 (wrapper có sẵn)
- Mod id: `lynhansmp_rpg`

## Tài liệu

Mục tiêu, kiến trúc, roadmap và worklog nằm trong [`docs/`](docs/README.md).
Đọc `docs/ARCHITECTURE.md` trước khi triển khai server-authoritative item data.

## Phụ thuộc môi trường dev

Các jar mod đích đặt trong `libs/` (đã ignore, không commit) và được `build.gradle` nạp bằng
`compileOnly` + `runtimeOnly fileTree('libs')`:

- Obscure Tooltips `4.2.5` + Fragmentum (optional dependency `obscure_tooltips`)
- owo-lib `0.12.15.6-beta.1+1.21` (optional dependency `owo`, dùng cho UI debug rarity)
- Iron's Spellbooks `1.21.1-3.16.4`, Iron's Lib, GeckoLib, Curios, Player Animator
  (compat được bảo vệ bằng `ModList.isLoaded("irons_spellbooks")`)

## Lệnh

```bash
./gradlew build --console=plain   # ra build/libs/lynhansmp_rpg-0.1.0.jar
./gradlew runClient              # chạy thử client với mod
./gradlew runServer              # chạy thử server (cần đồng ý EULA ở runs/server/eula.txt)
```

Gradle tự tải JDK 21 nếu máy chưa có (foojay resolver trong `settings.gradle`).

## Tính năng chính

- Tooltip JSON client-side trong `assets/lynhansmp_rpg/lynhansmp_rpg/tooltips/*.json`:
  override nội dung tooltip gốc, giữ tên item; hỗ trợ `replace`, `auto_stats`, `type`, `accent`,
  `style`, `width`, `passive`, `skills`, `passives`, `lore` (parser vẫn đọc, render tạm ẩn).
- `LynhanTooltipBody` / `ClientLynhanTooltipBody`: body tự co giãn, stats 2 cột (label trái, value phải),
  passive bullet `✦`, dòng enchantment màu xanh, imbued/scroll spell icon bên trái + mô tả bên phải,
  spellbook grid icon spell + Ctrl để chọn spell.
- Rarity gắn theo DataComponent `lynhansmp_rpg:rarity` trên từng ItemStack; mặc định đọc từ
  `assets/lynhansmp_rpg/lynhansmp_rpg/rarities.json` và được đăng ký qua `ModifyDefaultComponentsEvent`.
- Stats đọc trực tiếp từ thuộc tính item/Curios của Iron's Spellbooks; Attack Damage/Speed là chỉ số flat màu xanh.
- Tích hợp Obscure Tooltips: header name/separator/tag badges, style theo theme + rarity, hiệu ứng tùy chỉnh
  `lynhansmp_rpg:motes` và `lynhansmp_rpg:orbit`.
- Debug UI rarity bằng owo-lib (F8): chọn item, gán rarity, copy entry hoặc ghi trực tiếp vào `rarities.json`.

## Điều khiển trong game

| Phím | Chức năng |
| --- | --- |
| `Alt` | Giữ để hiển thị tooltip gốc (bỏ qua override của mod) |
| `F8` | Mở UI Debug Rarity (cần owo-lib) |
| `F9` | Bật/tắt mô tả spell trong tooltip |
| `Ctrl` | Chuyển spell đang chọn khi hover spellbook |

## Cấu trúc

```text
src/main/java/com/lynhansmp/rpg/
  LynhanSmpRpg.java              # @Mod entrypoint, đăng ký data components + compat
  client/                        # Tooltip render, keybinds, debug UI, effect classes
  compat/                        # Iron's Spellbooks / Obscure Tooltips compat
  data/                          # ModDataComponents, DefaultRarities
  mixin/                         # Mixin vào Obscure Tooltips, plugin optional guard
  tooltip/                       # TooltipData, TooltipParser, TooltipManager
src/main/resources/
  META-INF/neoforge.mods.toml
  lynhansmp_rpg.mixins.json
  assets/lynhansmp_rpg/
    lang/                        # en_us, vi_vn
    lynhansmp_rpg/
      rarities.json              # default rarity theo item id
      tooltips/*.json            # data tooltip
    texture/tags/                # badge type/rarity/school
    tooltips/
      style/                     # style theme_rarity
      element/{panel,effect,icon}/
```

## Thêm item tooltip mới

Tạo file JSON trong `src/main/resources/assets/lynhansmp_rpg/lynhansmp_rpg/tooltips/`:

```json
{
  "items": ["irons_spellbooks:some_item"],
  "priority": 10,
  "replace": true,
  "auto_stats": false,
  "type": "weapon",
  "accent": "#ff7a2f",
  "style": "lynhansmp_rpg:flame_rare"
}
```

- `style` có dạng `lynhansmp_rpg:<theme>_<rarity>`; khi render, rarity thực tế của stack sẽ tự thay suffix
  (scroll dùng school/rarity của spell bên trong). Theme hiện có: `flame`, `frost`, `lightning`, `holy`,
  `blood`, `void`, `arcane`, `nature`, `eldritch`, `gold`, `diamond`, `netherite`, `legendary`, `copper`,
  `iron`, `rotten`, `wimpy`.
- Rarity mặc định khai báo trong `rarities.json`; rarity trên từng instance có thể đổi bằng debug UI hoặc modifier sau này.
- `width` là tùy chọn; bỏ trống để auto theo nội dung, hoặc đặt số pixel để override.

## Ghi chú

- Không bundle jar mod khác vào jar này; modpack chịu trách nhiệm cài dependency.
- Chưa có test tự động; kiểm tra hiện tại dựa trên `./gradlew build` và thử nghiệm thủ công trong game.
- Tooltip data hiện vẫn load từ client assets; lộ trình chuyển sang server-authoritative nằm trong `docs/ROADMAP.md`.
