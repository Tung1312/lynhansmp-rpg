# LynhanSMP RPG (`lynhansmp_rpg`)

Mod NeoForge 1.21.1 cung cấp lớp RPG data-driven và tooltip tùy chỉnh cho modpack LynhanSMP.
Hiện tại mod tập trung vào tooltip/equipment của Iron's Spellbooks, L_Ender's Cataclysm và Legendary Monsters, rarity theo từng item
instance, style/hiệu ứng Obscure Tooltips và công cụ debug rarity trong game.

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
  (compat được bảo vệ bằng `ModList.isLoaded("irons_spellbooks")`, `ModList.isLoaded("curios")`)
- L_Ender's Cataclysm `1.21.1-3.33` (chỉ cần cho dữ liệu/tooltip item Cataclysm, không inject Java)
- Legendary Monsters `2.2.4 MC 1.21.1` (chỉ cần cho dữ liệu/tooltip item Legendary Monsters, không inject Java)

## Lệnh

```bash
./gradlew build --console=plain   # ra build/libs/lynhansmp_rpg-0.1.0.jar
./gradlew runClient              # chạy thử client với mod
./gradlew runServer              # chạy thử server (cần đồng ý EULA ở runs/server/eula.txt)
```

Gradle tự tải JDK 21 nếu máy chưa có (foojay resolver trong `settings.gradle`).

## Tính năng chính

- **Item definition server datapack**: `data/lynhansmp_rpg/rpg/items/<mod_id>/<category>/<item>.json`
  khai báo `item`, `enabled` (mặc định `true`), `rarity`, `tooltip`; category khớp `tooltip.type`
  (`weapon`, `armor`, `shield`, `accessory`, `spellbook`, `ring`, `necklace`, `scroll`, ...).
  Definition `enabled: false` vẫn được parse/validate nhưng chưa áp dụng rarity/tooltip.
- **Rarity definitions**: `data/lynhansmp_rpg/rpg/rarity_definitions/<rarity>.json` chứa `accent`,
  `progression`, `style_theme`; rarity trên từng stack ưu tiên DataComponent `lynhansmp_rpg:rarity`.
- **Tooltip body** (`LynhanTooltipBody` / `ClientLynhanTooltipBody`): body tự co giãn, stats 2 cột
  (label trái, value phải), passive bullet `✦`, lore, dòng enchantment màu xanh, imbued/scroll spell icon
  bên trái + mô tả bên phải, spellbook grid icon spell + `Ctrl` để chọn spell.
- **Stats**: `ItemStatsReader` đọc attribute modifiers của item (Attack Damage/Speed dạng flat màu xanh);
  `CuriosCompat` đọc thêm `ICurioItem` attributes theo slot Curios (gồm slot modifier và phần trăm);
  `IronsSpellbooksCompat` đọc Spell Slots/imbue/spell và scroll rarity/school.
- **Rarity gắn theo DataComponent** `lynhansmp_rpg:rarity` trên từng `ItemStack`.
- **Tích hợp Obscure Tooltips**: header name/separator/tag badges, style theo theme + rarity, hiệu ứng tùy chỉnh
  `lynhansmp_rpg:motes` và `lynhansmp_rpg:orbit`.
- **Iron's Spellbooks**: 107 item definition (spellbook, vũ khí, giáp, ring/necklace, scroll).
- **L_Ender's Cataclysm**: 51 item definition cho vũ khí/khiên/giáp/Curios (25 weapon, 13 armor, 3 shield,
  7 accessory, 2 necklace, 1 ring), tất cả đang bật; category `tool` đã được bỏ.
- **Legendary Monsters**: 39 item definition cho vũ khí/súng/giáp/khiên (20 weapon, 3 firearm, 11 armor, 5 shield),
  tất cả đang bật; bỏ qua công cụ và item không phải trang bị.
- **Debug UI rarity** bằng owo-lib (`F8`): chọn item, gán rarity, copy entry hoặc ghi trực tiếp vào field `rarity`
  của item definition nguồn.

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
  compat/                        # Iron's Spellbooks / Curios / Obscure Tooltips compat
  data/                          # ModDataComponents, RarityDefaults, RpgDataReloadListener
  mixin/                         # Mixin vào Obscure Tooltips, plugin optional guard
  tooltip/                       # ItemDefinition*, TooltipData, TooltipManager, parser
src/main/resources/
  META-INF/neoforge.mods.toml
  lynhansmp_rpg.mixins.json
  data/lynhansmp_rpg/rpg/
    items/<mod_id>/<category>/<item>.json
    rarity_definitions/<rarity>.json
  assets/lynhansmp_rpg/
    lang/                        # en_us, vi_vn
    texture/tags/                # badge type/rarity/school
    tooltips/style/{theme}_{rarity}.json
    tooltips/element/{panel,effect,icon}/
```

## Thêm item tooltip mới

Tạo file JSON trong `src/main/resources/data/lynhansmp_rpg/rpg/items/<namespace>/<category>/<item>.json`:

```json
{
  "item": "irons_spellbooks:some_item",
  "rarity": "epic",
  "tooltip": {
    "type": "weapon",
    "priority": 10,
    "replace_vanilla": true,
    "lore": "&7Mô tả tùy chọn\n&7Dòng thứ hai",
    "passive": "&7Passive text...",
    "stats": {
      "mode": "auto",
      "attribute_tooltips": false
    }
  }
}
```

- `lore`/`passive` nhận string hoặc mảng string/component; `\n` tách thành từng dòng tooltip.
- `stats.mode`: `auto` (mặc định), `manual` (chỉ dùng `stats.manual`), hoặc `auto_and_manual`.
- Thêm `"enabled": false` để staging definition mà chưa áp dụng.
- Style được resolve theo rarity hiệu lực + `style_theme` trong rarity definition; không khai báo `style` trong item file.

## Ghi chú

- Không bundle jar mod khác vào jar này; modpack chịu trách nhiệm cài dependency.
- Chưa có test tự động; kiểm tra dựa trên `./gradlew build --console=plain` và thử nghiệm thủ công trong game.
- Sau khi sửa Java/parser, cần khởi động lại client hoàn toàn; `/reload` chỉ nạp lại datapack JSON.
