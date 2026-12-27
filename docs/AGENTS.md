# AGENTS.md — Hướng dẫn làm việc cho AI Agent

> Đọc file này trước khi sửa code hoặc tài liệu. Đây là điểm vào trung tâm cho mọi AI agent/contributor.
> Tài liệu chi tiết nằm trong `docs/` (xem bảng cuối file).

## 1. Dự án là gì?

**LynhanSMP RPG (`lynhansmp_rpg`)** là **mod tích hợp/gắn kết (integration layer)** cho modpack LynhanSMP
trên NeoForge 1.21.1. Đây **không chỉ là mod tương thích hay mod tooltip**:

- Mod **điều phối, sửa đổi hành vi các mod khác** qua Mixin, event hook, patch logic và data-driven override.
- Mod bổ sung **hệ thống RPG dùng chung** cho cả modpack: item definition từ datapack, rarity theo từng
  `ItemStack`, tooltip tùy biến, HUD riêng, đồng bộ dữ liệu server → client.
- Tooltip/rarity/badge chỉ là **một phần tính năng** (phần đang hoàn thiện nhất), không phải toàn bộ phạm vi mod.
- Mục tiêu là biến các mod rời rạc (Iron's Spellbooks, Unraveling Spells, Obscure Tooltips, Curios,
  Cataclysm, Legendary Monsters, Iron's Artifice, ...) thành một trải nghiệm RPG thống nhất của modpack.

Khi thêm tính năng, hãy tự hỏi: **có cần gắn kết/điều chỉnh mod đích không, hay chỉ đang thêm dữ liệu tooltip?**
Cả hai đều hợp lệ, nhưng đừng mô tả dự án hẹp hơn thực tế.

## 2. Thông tin nhanh

| Mục | Giá trị |
| --- | --- |
| Mod id | `lynhansmp_rpg` |
| Version | `0.1.0` (`gradle.properties`) |
| Minecraft / NeoForge / Java | `1.21.1` / `21.1.268` / `21` |
| Gradle / ModDevGradle | `9.8.2` / `2.0.150` |
| Package gốc | `com.lynhansmp.rpg` |
| Entry point | `src/main/java/com/lynhansmp/rpg/LynhanSmpRpg.java` |
| Mixin config | `src/main/resources/lynhansmp_rpg.mixins.json` |
| Metadata mod | `src/main/resources/META-INF/neoforge.mods.toml` |

### Lệnh thường dùng

```bash
./gradlew build --console=plain     # build + compile check (bắt buộc chạy sau khi sửa code)
./gradlew runClient                 # chạy client dev để kiểm tra thủ công
./gradlew runServer                 # cần đồng ý EULA trong runs/server/eula.txt
./gradlew build --offline           # dùng cache local, không gọi mạng
```

- Java 21 được Gradle toolchain tự tải qua foojay (`settings.gradle`) nếu máy chưa có.
- **Không có unit test tự động** trong repo (`./gradlew test` không có test). Kiểm tra = build + chạy tay.
- Sửa Java/mixin → **phải khởi động lại client**; `/reload` chỉ nạp lại datapack JSON.
- Sau khi sửa `build.gradle`/`gradle.properties` phải sync Gradle/IDE.

### Dependency mod (Maven: Modrinth Maven + CurseMaven cho AAA Particles)

Các mod phụ thuộc được khai báo trong `build.gradle` và tự động tải về Gradle cache từ Maven.
Hầu hết lấy từ **Modrinth Maven** (`https://api.modrinth.com/maven`) với version pin trong `gradle.properties` bằng
**Modrinth version ID** (ví dụ `irons_spellbooks_version=Gzh2DpBL`) để tránh nhầm bản Fabric/Forge khi trùng
version number. **AAA Particles 2.3.4** (Archaion cần) chưa có trên Modrinth nên lấy từ **CurseMaven**
(`https://cursemaven.com`, pin bằng CurseForge file ID `aaa_particles_file_id=9239339`).
Không cần đặt sẵn jar trong `libs/` nữa; thư mục `libs/` chỉ còn trong `.gitignore` để tránh commit jar tay.

- `implementation`: mod được import trực tiếp trong code — Iron's Spellbooks, Curios, owo-lib,
  Obscure Tooltips, Fragmentum, Unraveling Spells.
- `runtimeOnly`: dependency chạy dev và mod test tương thích — GeckoLib, Player Animator, Iron's Lib,
  Cataclysm, Lionfish API, Legendary Monsters, Iron's Artifice, EMI, Archaion, AAA Particles, Archie's Dinosaurs,
  Astemir Re Lib.
- Gradle cache ở `~/.gradle/caches/modules-2/` tồn tại qua các lần tắt/mở máy; chỉ tải lần đầu hoặc khi đổi version.
- Khi nâng version mod: cập nhật đúng version ID tương ứng loader NeoForge + MC 1.21.1 (hoặc file ID CurseForge với
  AAA Particles), chạy lại build và kiểm tra mixin target/API vì mixin phụ thuộc chặt vào version mod đích.

## 3. Bản đồ thư mục

```text
src/main/java/com/lynhansmp/rpg/
├── LynhanSmpRpg.java              # @Mod entry: data components, payload, reload/sync, compat loader
├── client/                        # Render tooltip, HUD, keybind, debug UI, spell state
│   ├── TooltipOverrideHandler.java
│   ├── TooltipGatherHandler.java
│   ├── ClientLynhanTooltipBody.java / LynhanTooltipBody.java
│   ├── ItemStatsReader.java       # Attribute + enchantment stats, breakdown base/enchant/upgrade
│   ├── TooltipRarity.java         # Rarity hiệu lực + accent + màu tên item
│   ├── TagBadgeRenderer.java / TooltipSeparator.java / ObscureTooltipCenter.java
│   ├── HealthBarOverlay.java      # HUD máu/giáp riêng
│   ├── ClientSetup.java           # EventBus client: keybind F8, tooltip factory, GUI layers
│   ├── Spell*.java                # SpellEntry/State/KeyHandler/DescriptionToggle
│   ├── TooltipDebug.java          # Giữ Alt để xem tooltip gốc
│   ├── TooltipDebugScreen.java    # UI owo-lib (F8) gán rarity + ghi file definition
│   ├── GrayscaleSpellIcons.java   # Icon spell chưa học
│   └── effect/                    # HexColor, MotesEffect, OrbitEffect (hiệu ứng Obscure)
├── compat/                        # Tích hợp mod đích (optional, guard ModList)
│   ├── CompatLoader.java / CompatModule.java   # Extension point (hiện MODULES đang rỗng)
│   ├── IronsSpellbooksCompat.java # Spell container, spell stats, scroll, upgrade, imbue
│   ├── CuriosCompat.java          # Attribute modifiers theo slot Curios
│   ├── UnravelingSpellsCompat.java
│   ├── ImbuedSpellContext.java    # ThreadLocal context cho cast từ item imbued
│   ├── ObscureTooltipsCompat.java # Style theme/rarity + tint viền panel
│   └── ObscureTooltipEffects.java # Đăng ký motes/orbit vào registry Obscure
├── data/
│   ├── ModDataComponents.java     # DataComponent lynhansmp_rpg:rarity
│   ├── RarityDefaults.java        # Default rarity, accent, style_theme, progression
│   ├── RpgDataReloadListener.java # Server datapack reload (items + rarity_definitions)
│   └── RpgDataSync.java           # Gửi snapshot khi join/reload
├── mixin/                         # Can thiệp mod đích + một số hành vi vanilla
│   ├── ObscureMixinPlugin.java    # Bật/tắt mixin theo mod đích có mặt trên classpath
│   ├── ItemNameMixin.java         # Ẩn hậu tố "+N" (chỉ apply khi có Iron's)
│   ├── ScrollNameMixin.java       # Đổi tên mọi spell scroll thành "Magic Scroll"
│   ├── ImbuedSpellMixin.java      # Cho cast từ item imbued bỏ qua điều kiện học
│   ├── UnravelingSpellsMixin.java # Bypass learn gate theo context + tắt scramble tên
│   ├── ManaBarOverlayMixin.java   # Mana bar Iron's luôn hiện + hạ vị trí
│   ├── HeaderComponentMixin.java  # Header Obscure: offset tên, badge, separator
│   ├── TooltipDefinitionMixin.java# Inject style động vào Obscure
│   └── TooltipRendererMixin.java  # Capture content width của Obscure
├── network/
│   └── RpgDataSyncPayload.java    # Payload snapshot raw JSON definitions
└── tooltip/
    ├── ItemDefinition.java        # Record item + rarity + tooltip + enabled
    ├── ItemDefinitionParser.java  # Parse JSON schema, legacy color & text component
    ├── ItemDefinitionManager.java # Parse synced files, lọc enabled, duplicate/invalid handling
    ├── TooltipData.java           # Record phần hiển thị tooltip + Stat/StatsConfig
    └── TooltipManager.java        # Sort priority, find theo exact item id

src/main/resources/
├── META-INF/neoforge.mods.toml
├── lynhansmp_rpg.mixins.json
├── assets/lynhansmp_rpg/
│   ├── lang/{en_us,vi_vn}.json
│   ├── textures/gui/*.png         # health_bar.png, armor_icon.png
│   ├── textures/tags/{rarity,school,type}/*.png
│   ├── textures/tooltips/qmark.png
│   └── tooltips/element/{effect,icon,panel}/*.json   # asset Obscure sinh sẵn
└── data/lynhansmp_rpg/rpg/
    ├── items/<mod_namespace>/<category>/<item_path>.json   # 298 file definition
    └── rarity_definitions/<rarity>.json                    # 7 rarity
```

### Số lượng definition hiện tại

| Namespace | Số file | Category |
| --- | ---: | --- |
| `irons_spellbooks` | 112 | armor 53, weapon 17, spellbook 16, ring 14, necklace 6, scroll 1, item 5 |
| `cataclysm` | 51 | weapon 25, armor 13, accessory 7, shield 3, necklace 2, ring 1 |
| `legendary_monsters` | 39 | weapon 20, armor 11, shield 5, firearm 3 |
| `irons_artifice` | 10 | firearm 7, armor 2, modifier 1 |
| `ec_ad` | 33 | weapon 9, armor 24 |
| `archaion` | 2 | weapon 2 |
| `lynhansmp_rpg` | 51 | material 51 (`rarity_upgrader` + 50 gem) |

## 4. Kiến trúc cốt lõi (tóm tắt)

### 4.1 Luồng dữ liệu server → client

```text
data/<ns>/rpg/items + rpg/rarity_definitions (datapack server)
  → RpgDataReloadListener (prepare/apply, raw JSON snapshot)
  → RpgDataSync (OnDatapackSyncEvent)
  → RpgDataSyncPayload (playToClient, raw map<string,string>)
  → ItemDefinitionManager.applySynced
      ├── parse tất cả file (log lỗi, bỏ file invalid)
      ├── chỉ definition enabled != false → RarityDefaults + TooltipManager
      └── definitions map giữ tất cả (kể cả disabled) cho TooltipDebugScreen
  → Client render tooltip từ snapshot đã sync
```

- **Server-authoritative**: client không đọc JSON từ assets; mọi item/rarity definition đến từ payload.
- `ModDataComponents.RARITY` (`lynhansmp_rpg:rarity`, `String`, persistent + network synchronized) là override
  per-instance; `RarityDefaults.effectiveRarity(stack)` ưu tiên component rồi fallback default definition.
- Scroll của Iron's: rarity/accent/school động lấy từ spell bên trong qua `TooltipRarity`/`IronsSpellbooksCompat`.

### 4.2 Luồng tooltip

```text
TooltipOverrideHandler (ItemTooltipEvent):
  - tô màu tên item theo rarity
  - nếu replace_vanilla: xóa các dòng sau tên
TooltipGatherHandler (RenderTooltipEvent.GatherComponents):
  - nếu Alt (TooltipDebug.showVanilla): bỏ qua toàn bộ override/style/badge
  - TooltipManager.find(stack) theo exact item id (không hỗ trợ tag)
  - reset ObscureTooltipCenter content width
  - xóa text gốc sau title nếu replace_vanilla
  - collect spells từ Iron's (nếu có); SpellTooltipState chỉ dùng khi item là spellbook
  - stats auto: Irons Spell Slots (spellbook) + ItemStatsReader + CuriosCompat
  - stats manual/auto_and_manual theo schema
  - tạo LynhanTooltipBody, đăng ký như tooltip component
ClientLynhanTooltipBody: layout single-pass, stats 2 cột, passive ✦, lore, enchant, spellbook grid,
  imbued/scroll spell rows, icon grayscale + qmark cho spell chưa học, badge.
```

### 4.3 Lớp tích hợp / can thiệp mod khác

Đây là phần quan trọng nhất của dự án. Mọi can thiệp phải **optional-safe**:

1. **Mixin vào mod đích** khai báo trong `lynhansmp_rpg.mixins.json`.
   - Target mod ngoài Minecraft phải dùng `remap = false` (ví dụ `dev.obscuria.*`, `io.redspace.*`,
     `org.holy.*`).
   - `ObscureMixinPlugin` kiểm tra class đích trên classloader và trả `false` trong `shouldApplyMixin`
     nếu mod đích không có mặt. Lưu ý: plugin chỉ kiểm tra **sự hiện diện của class**, không kiểm tra
     API/version compatibility. Khi thêm mixin vào target mới, phải bổ sung nhánh guard trong plugin.
2. **Compat class** trong `compat/`: chỉ gọi khi đã guard `ModList.get().isLoaded("<modid>")` ở caller.
   Không được reference class của mod optional từ code luôn chạy khi chưa guard (tránh `NoClassDefFoundError`).
   `CompatLoader`/`CompatModule` là extension point cho module setup lúc `FMLCommonSetupEvent`
   (`enqueueWork`), hiện `MODULES` đang rỗng; các tích hợp hiện tại gọi trực tiếp từ handler có guard.
3. **Event hook client/vanilla** (`ClientSetup`, `Tooltip*Handler`, `SpellKeyHandler`, ...) phải tôn trọng
   `TooltipDebug.showVanilla()` nếu là thay đổi tooltip.

Bảng mixin/hook hiện có:

| Mixin / Hook | Target | Hành vi | Guard |
| --- | --- | --- | --- |
| `ItemNameMixin` | `Item#getName` (vanilla) | Trả về `translatable(descriptionId)`, ẩn hậu tố `+N` của Iron's. **Lưu ý: áp dụng cho mọi Item khi có Iron's, có thể bỏ custom name/rename** | `ObscureMixinPlugin` (`ironsPresent`) |
| `ScrollNameMixin` | `io.redspace.ironsspellbooks.item.Scroll#getName` | Mọi spell scroll thành `item.lynhansmp_rpg.magic_scroll` | plugin (`io.redspace.*`) |
| `ImbuedSpellMixin` | `AbstractSpell#attemptInitiateCast`, `isLearned` | Bật `ImbuedSpellContext` khi `CastSource.SWORD`; trong context coi như đã học | plugin |
| `UnravelingSpellsMixin` | `SpellLearningHelper` | Trong context: `usesCustomLearning=false`, `isLearned`/`isLearnedAtLevel=true`; luôn tắt `shouldObfuscate` | plugin |
| `ManaBarOverlayMixin` | `ManaBarOverlay` | Luôn hiện mana bar (trừ spectator), hạ `getBarY` +6px | plugin |
| `HeaderComponentMixin` | `HeaderComponent` (Obscure) | Dịch tên +4px, min width theo badge, thêm chiều cao badge, vẽ separator/badge | plugin (`dev.obscuria.tooltips.*`) |
| `TooltipDefinitionMixin` | `TooltipDefinition.aggregateStyleFor` | Merge style động của mod vào style Obscure | plugin |
| `TooltipRendererMixin` | `TooltipRenderer.render` | Capture content width vào `ObscureTooltipCenter` | plugin |
| `ClientSetup` GUI hooks | NeoForge client events | Vẽ `HealthBarOverlay` trên `ARMOR_LEVEL`; ẩn health/armor/food vanilla; giữ `rightHeight` để mana bar Iron's thẳng hàng; dịch selected item name lên 10px | luôn chạy phía client |
| `SpellKeyHandler` | `InputEvent.Key` | `F9` toggle mô tả spell, `Ctrl` cycle spell đang chọn | luôn chạy phía client |

Chi tiết đầy đủ: `docs/ARCHITECTURE.md` và `docs/FEATURES.md`.

## 5. Schema dữ liệu & tài nguyên

### Item definition (`data/<ns>/rpg/items/<mod_id>/<category>/<item>.json`)

```json
{
  "item": "irons_spellbooks:hellrazor",
  "enabled": true,
  "rarity": "epic",
  "tooltip": {
    "type": "weapon",
    "priority": 10,
    "replace_vanilla": true,
    "lore": ["&7..."],
    "passive": ["&7..."],
    "stats": {
      "mode": "auto",
      "attribute_tooltips": false,
      "manual": [{ "label": "Attack Damage", "value": 12.5, "format": "flat", "color": "#55ff55" }]
    }
  }
}
```

- `item` bắt buộc; `enabled` mặc định `true`; `rarity` có thể `null`; `tooltip` có thể vắng/null.
- `tooltip.type` đồng thời quyết định badge type và category thư mục.
- `stats.mode`: `auto` (mặc định), `manual`, `auto_and_manual`. Nếu `mode=auto` mà có `manual` → lỗi parse.
- Text hỗ trợ legacy `§`/`&`, `\n` tách dòng, hoặc object text component của Minecraft.
- Không dùng các field legacy `style`, `accent`, `items`, `auto_stats`, `skills`, `passives`.
- Duplicate item id: file sau trong thứ tự sort ghi đè, có log warn. File lỗi bị skip và log error.

### Rarity definition (`data/<ns>/rpg/rarity_definitions/<rarity>.json`)

- `accent`: hex color (bắt buộc, nếu sai bị skip).
- `style_theme`: theme Obscure (mặc định `arcane`).
- `progression`: số thứ tự hoặc `null`; hiện `common=0 → uncommon=1 → rare=2 → epic=3 → legendary=4 → mythic=5`,
  `unique=null`; cap nâng rarity là `mythic`.
- Style Obscure resolve theo `<style_theme>_<rarity>` trong `assets/lynhansmp_rpg/tooltips/`.

### Tài nguyên

- **Đường dẫn texture chuẩn là `assets/lynhansmp_rpg/textures/...` (số nhiều)** — đã gộp thư mục `texture/` cũ;
  không tạo lại `texture/` số ít.
- `textures/tags/{rarity,school,type}/*.png`: badge 9px; thiếu file thì renderer bỏ qua + cảnh báo.
- `textures/tooltips/qmark.png`: icon khóa vẽ đè spell chưa học.
- `textures/gui/*.png`: texture HUD.
- `assets/lynhansmp_rpg/tooltips/element/`: JSON sinh sẵn cho 17 theme × 7 rarity (panel/effect/icon) +
  effect `locked_shimmer`; không sửa tay hàng loạt nếu không có lý do.

## 6. Quy ước & điểm dễ sai

- **Client/server**: logic gameplay/server không được đặt trong `client/`. `ItemDefinitionManager`/`RarityDefaults`/
  `TooltipManager` là static state dùng chung trong JVM (singleplayer server+client cùng process); payload xử lý
  qua `context.enqueueWork` trên client.
- **Payload limit**: `RpgDataSyncPayload` gửi toàn bộ raw JSON trong 1 packet; giới hạn clientbound ~1 MiB.
  Nếu thêm nhiều definition, cần tính đến chia batch. Map size decode giới hạn 4096 entry.
- **`TooltipManager.find`** chỉ khớp exact item id, không có tag matching/priority cho nhiều definition cùng item
  (duplicate đã bị ghi đè từ trước ở `ItemDefinitionManager`).
- **`TooltipGatherHandler`**: `SpellTooltipState` chỉ update cho item `ISpellbook`; item khác clear state.
  `Alt` bỏ qua toàn bộ thay đổi tooltip của mod (kể cả override/style/badge/header offset).
- **Imbued cast context**: `ImbuedSpellContext` dùng `ThreadLocal`; luôn `begin(imbued)` ở HEAD và `end()` ở RETURN
  của `attemptInitiateCast`. Chỉ `CastSource.SWORD` được bypass; `SCROLL`/`SPELLBOOK` vẫn phải học.
- **Mixin version-sensitive**: các target `dev.obscuria.*`, `io.redspace.*`, `org.holy.*` là mod ngoài, có thể đổi
  method signature khi update. Sau khi nâng version dependency phải build + chạy client kiểm tra.
- **`CompatLoader` hiện rỗng**: đừng giả định module nào đã được đăng ký vào `MODULES`; nếu thêm module mới hãy
  thêm vào danh sách và giữ try/catch cô lập lỗi.
- **Debug UI `Write to File`** ghi trực tiếp vào `src/main/resources/data/lynhansmp_rpg/rpg/items/...` trong repo;
  cẩn thận khi dùng, tránh ghi đè dữ liệu thật ngoài ý muốn.
- **Không tự ý đổi schema legacy** nếu chưa cập nhật parser + toàn bộ 298 file data + docs.
- **Không commit jar mod**; mọi dependency (kể cả Archaion, AAA Particles, Archie's Dinosaurs) đi qua Maven trong
  `build.gradle`/`gradle.properties` (Modrinth Maven, riêng AAA Particles dùng CurseMaven).
- **Ngôn ngữ**: tài liệu viết tiếng Việt; tên class/method/identifier giữ tiếng Anh; comment code hiện chủ yếu tiếng Anh.
- **Định dạng**: Java 21, 4 space, không thêm dependency ngoài nếu không cần; giữ pattern hiện có (record, static
  utility class, `@EventBusSubscriber`, `@Mixin`).
- **Tài liệu phải cập nhật cùng code**: khi thêm/bớt tính năng, mixin, mod đích, field schema, đường dẫn resource,
  hoặc dependency → cập nhật `docs/FEATURES.md`, `docs/ARCHITECTURE.md` (nếu kiến trúc đổi), `docs/WORKLOG.md`
  (entry ngày mới ở đầu file), `docs/ROADMAP.md` nếu milestone đổi, và `AGENTS.md` nếu quy ước làm việc đổi.

## 7. Quy trình gợi ý khi làm task

1. Đọc `AGENTS.md` (file này) + phần liên quan trong `docs/FEATURES.md` / `docs/ARCHITECTURE.md`.
2. Xác định mod đích và guard optional tương ứng (`ModList`, `ObscureMixinPlugin`, datapack...).
3. Sửa code/data tối thiểu, giữ đúng pattern.
4. Cập nhật tài liệu cùng lúc.
5. Chạy `./gradlew build --console=plain`; nếu sửa mixin/render/datapack thì ghi rõ cần test tay trong `runClient`
   (restart client sau khi sửa Java; `/reload` chỉ reload JSON).
6. Ghi worklog ngày hiện tại vào đầu `docs/WORKLOG.md`.

## 8. Tài liệu liên quan

| File | Nội dung |
| --- | --- |
| [README.md](README.md) | Giới thiệu repo, lệnh build, dependency |
| [docs/README.md](docs/README.md) | Mục lục tài liệu & quy ước trạng thái |
| [docs/GOALS.md](docs/GOALS.md) | Tầm nhìn, mục tiêu, non-goals |
| [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) | Kiến trúc hiện tại, luồng dữ liệu, mixin/hook, kiến trúc đích |
| [docs/FEATURES.md](docs/FEATURES.md) | Đặc tả toàn bộ tính năng theo mod đích |
| [docs/ROADMAP.md](docs/ROADMAP.md) | Milestone, task, backlog, câu hỏi mở |
| [docs/WORKLOG.md](docs/WORKLOG.md) | Nhật ký thay đổi theo ngày |
