# Worklog

## 2026-12-28 — Thêm 9 loại gem mới (45 item)

- Thêm Amber, Jade, Jasper, Onyx, Opal, Topaz, Aquamarine, Peridot, Sapphire; mỗi loại 5 cấp
  `rough`/`flawed`/`fine`/`flawless`/`perfect` với rarity lần lượt common/uncommon/rare/epic/legendary.
- Đăng ký 45 item trong `ModItems` + creative tab `lynhansmp_rpg`; thêm item model, item definition material,
  lang `en_us`/`vi_vn`, 36 recipe shaped 3×3 nâng cấp và đưa vào tag `lynhansmp_rpg:gemstones` (tag còn 50 item).
- `textures/item/amber/refined_amber.png` có sẵn nhưng chưa đăng ký do không khớp chuỗi 5 cấp hiện tại.
- Cập nhật `docs/FEATURES.md` mục 1.0.1, số lượng definition (298), `docs/ARCHITECTURE.md`, `docs/AGENTS.md`.
- `./gradlew build --console=plain --offline` thành công; chưa chạy `runClient` kiểm tra thủ công.

## 2026-12-28 — Thêm 5 item ruby và công thức nâng cấp

- Đăng ký 5 ruby trong `ModItems` và creative tab `lynhansmp_rpg`: `rough_ruby` (common), `flawed_ruby`
  (uncommon), `fine_ruby` (rare), `flawless_ruby` (epic), `perfect_ruby` (legendary).
- Thêm item model (`assets/lynhansmp_rpg/models/item/<id>.json`) trỏ texture `textures/item/ruby/<id>.png`;
  lang `en_us`/`vi_vn`.
- Thêm 5 item definition `data/lynhansmp_rpg/rpg/items/lynhansmp_rpg/material/<id>.json` (rarity tương ứng,
  tooltip `type: "material"`); đưa cả 5 vào tag `lynhansmp_rpg:gemstones` để dùng trong Gemstone Station.
- Thêm 4 recipe shaped 3×3 tại `data/lynhansmp_rpg/recipe/<id>.json`: 9 gem cấp trước → 1 gem cấp sau.
- Cập nhật `docs/FEATURES.md` (mục 1.0.1, số lượng definition), `docs/ARCHITECTURE.md`, `docs/AGENTS.md`.
- `./gradlew build --console=plain --offline` thành công; chưa chạy `runClient` kiểm tra thủ công.

## 2026-12-27 — Thêm block Gemstone Station

- Thêm block `lynhansmp_rpg:gemstone_station` (`block/GemstoneStationBlock`, `data/ModBlocks`, block item trong
  `ModItems`, creative tab): `HorizontalDirectionalBlock` với property `facing`, đặt được 4 hướng.
- Copy 5 texture từ Jewelry Table của Legendary Gemstones (CC-BY-4.0) sang
  `assets/lynhansmp_rpg/textures/block/gemstone_station/`; thêm blockstate, block model, item model, loot table
  `data/lynhansmp_rpg/loot_table/blocks/gemstone_station.json`, tag `mineable/axe`, lang `en_us`/`vi_vn`.
- Thêm menu/GUI cho bàn: `GemstoneStationBlockEntity` (Container 5 ô: 1 ô item cơ bản + 4 ô gem, lưu NBT, drop
  gem thừa khi đổi item cơ bản), `GemstoneStationMenu`, `GemstoneStationScreen` (panel chính + khung ô cơ bản/ô gem
  từ texture `textures/gui/gemstone_station.png` cắt từ Jewelry Table, CC-BY-4.0), `ModBlockEntities`, `ModMenus`,
  `ModTags.Items.GEMSTONES` (tag rỗng), đăng ký screen trong `ClientSetup`, lang `container.lynhansmp_rpg.gemstone_station`.
- Số ô gem theo rarity item cơ bản: rare 1, epic 2, legendary 3, mythic 4; ô gem chỉ nhận item trong tag
  `lynhansmp_rpg:gemstones`. Các ô gem đang kích hoạt tự căn giữa ngang panel theo số lượng.
- Cập nhật `docs/FEATURES.md` mục 1.0, `docs/ARCHITECTURE.md` bảng thành phần.
## 2026-12-28 — Màu stat auto trong tooltip

- `ItemStatsReader`: đổi nhãn `attack_damage` thành "Damage", `max_health` thành "Health"; gán màu số stat theo
  attribute: Attack Damage/Health/Spell Power đỏ, Attack Speed vàng, Armor/Armor Toughness xanh lá, Max Mana/Cooldown
  Reduction/Cast Time Reduction xanh dương.
- Cập nhật `docs/FEATURES.md` mục 1.1.
- `./gradlew build --console=plain --offline` thành công; chưa chạy `runClient` kiểm tra thủ công.

## 2026-12-23 — Chuyển dependency runtime sang Maven (bỏ jar local trong `libs/`)

- `build.gradle`: bỏ 3 dependency `runtimeOnly files('libs/...')` (AAA Particles, Archaion, Archie's Dinosaurs);
  thay bằng Maven: `maven.modrinth:archaion:ZaCOggz3`, `maven.modrinth:archies-dinosaurs:KRv9a1y2`,
  `curse.maven:aaa-particles-979809:9239339` (AAA Particles 2.3.4 chưa có trên Modrinth); thêm repo CurseMaven
  (`https://cursemaven.com`, giới hạn group `curse.maven`).
- `gradle.properties`: thêm `archaion_version=ZaCOggz3`, `aaa_particles_file_id=9239339`,
  `archies_dinosaurs_version=KRv9a1y2`.
- Cập nhật `README.md`, `docs/AGENTS.md`, `docs/FEATURES.md`, `docs/GOALS.md`, `docs/ROADMAP.md`: dependency tải tự
  động về Gradle cache, không cần đặt jar trong `libs/`.
- `./gradlew build --console=plain` thành công; `runtimeClasspath` resolve đủ 4 jar (archaion 1.4.5, AAA Particles 2.3.4,
  Archie's Dinosaurs 1.0.10, Astemir Re Lib 1.5.3-SNAPSHOT). Cần chạy `./gradlew runClient` để kiểm tra mod load.

## 2026-12-21 — Tooltip definitions cho Archie's Dinosaurs (`ec_ad`)

- Thêm 33 item definition tại `data/lynhansmp_rpg/rpg/items/ec_ad/<weapon|armor>/*.json`:
  9 weapon và 24 armor cho 6 bộ `lushsaur`, `chorusoatl`, `obsidiceratops`, `sculksaur`, `coralosaur`, `therimoss`.
- Đưa mô tả đặc biệt của mod vào `passive` (giữ màu keyword gốc, thay keybind bằng phím mặc định `I`, điền sẵn giá trị
  damage/cooldown); lặp set bonus trên cả 4 món giáp; thêm dòng `Two-Handed` cho scythe, mace và theri claws.
- Rarity: 24 món giáp cùng `chorus_scythe`, `lush_mace`, `sculk_bow`, `theri_claw_netherite` `epic`; `rib_bow`,
  `theri_claw_diamond` `rare`; `theri_claw_iron`, `theri_claw_gold` `uncommon`; `theri_claw_copper` `common`.
- Tinh chỉnh wording tooltip: ghi rõ yêu cầu đủ 4 món, cơ chế set bonus theo từng bộ và giảm 25% food exhaustion;
  `theri_claw_gold` chuyển sang `uncommon`; cập nhật mục 11 `docs/FEATURES.md`.
- Khai báo runtime local `libs/ec_ad-neoforge-1.21.1-1.0.10.jar` và Astemir Re Lib qua Modrinth version ID `wQkCWcQf`.
- Cập nhật tài liệu: tổng 244 definition (7 namespace), mục 11 `ec_ad` trong `docs/FEATURES.md`, dependency local jar
  trong `README.md`/`docs/AGENTS.md`/`docs/GOALS.md`/`docs/ROADMAP.md`/`docs/ARCHITECTURE.md`.
- `./gradlew build --console=plain` thành công.

## 2026-12-19 — Khôi phục bullet `✦` cho passive tooltip

- `ClientLynhanTooltipBody`: khôi phục tiền tố `✦ ` màu accent (theo rarity) trước mỗi dòng `passive`;
  bullet bị bỏ nhầm trong commit `63b019f` (unify accessory tooltip handling).
- `./gradlew build --console=plain` thành công; kiểm tra hiển thị trong `./gradlew runClient` (restart client).

## 2026-12-18 — Gộp texture, dependency Modrinth Maven, tài liệu cho AI Agent

- Gộp hai thư mục texture trong `assets/lynhansmp_rpg/`: chuyển `texture/tags/**` và `texture/tooltips/qmark.png`
  sang `textures/` (chuẩn Minecraft), xóa thư mục `texture/` cũ; cập nhật `TagBadgeRenderer`,
  `ClientLynhanTooltipBody`, `README.md`, `docs/FEATURES.md`, `docs/WORKLOG.md`.
- Bỏ cơ chế `libs/*.jar` trong `build.gradle`; thêm repo Modrinth Maven và khai báo 14 dependency bằng
  version ID trong `gradle.properties` (Iron's Spellbooks, Curios, owo-lib, Obscure Tooltips, Fragmentum,
  Unraveling Spells, GeckoLib, Player Animator, Iron's Lib, Cataclysm, Lionfish API, Legendary Monsters,
  Iron's Artifice, EMI). Xóa thư mục `libs/` rỗng; cập nhật `README.md` ghi chú cache/offline.
- Tạo `AGENTS.md`: định vị dự án là mod tích hợp/gắn kết các mod (mixin/event hook + hệ RPG dùng chung,
  tooltip chỉ là một phần), bản đồ repo, bảng mixin/hook, schema datapack, quy ước và gotchas cho AI Agent.
- Cập nhật toàn bộ `README.md`, `docs/README.md`, `docs/GOALS.md`, `docs/ARCHITECTURE.md`,
  `docs/FEATURES.md`, `docs/ROADMAP.md` theo định vị trên; bổ sung tài liệu HUD client, `ItemNameMixin`,
  `ManaBarOverlayMixin`, upgrade stats Iron's và 2 namespace `irons_artifice`/`artifice_heavy_artillery`
  (tổng 209 item definition, 5 namespace).
- `./gradlew build --console=plain` thành công sau thay đổi texture và dependency mới.

## 2026-12-17 — Cataclysm equipment definitions + `enabled` staging + Curios stats chung

- Thêm field `enabled` (mặc định `true`) vào `ItemDefinition`/`ItemDefinitionParser`; `ItemDefinitionManager`
  chỉ đưa definition đang bật vào `RarityDefaults` và `TooltipManager`, vẫn parse/validate và log số definition tắt.
- Tạo 51 item definition Cataclysm dưới `data/lynhansmp_rpg/rpg/items/cataclysm/<category>/`:
  17 file đang bật (vũ khí/khiên/giáp không có tooltip gốc + Curios không có mô tả riêng) và
  34 file `"enabled": false` cho equipment có tooltip gốc Cataclysm chờ duyệt. Không tạo file cho
  `necklace_of_the_desert` (summon/utility item, không phải trang bị/Curios).
- Rarity Cataclysm theo rarity gốc, nâng gear boss/endgame lên `legendary`/`mythic`; `coral_spear`/`cursed_bow`
  giữ nguyên definition đang bật.
- Thêm `compat/CuriosCompat`: đọc `ICurioItem.getAttributeModifiers(...)` theo các slot từ
  `CuriosApi.getItemStackSlots(stack, player)` cho mọi item Curios (Cataclysm lẫn Iron's), chuyển slot modifier
  thành nhãn `<Slot> Slots +N` và operation nhân thành phần trăm. `IronsSpellbooksCompat` chỉ còn đọc Spell Slots
  cho spellbook; `TooltipGatherHandler` gọi `CuriosCompat` khi Curios có mặt.
- `TooltipDebugScreen` lấy category từ `ItemDefinitionManager.find` (kể cả definition tắt) khi ghi rarity.
- Cập nhật `README.md`, `docs/FEATURES.md`, `docs/ARCHITECTURE.md`; `./gradlew build --console=plain` thành công
  (cần khởi động lại client hoàn toàn để thử parser/curios mới).
- Theo phản hồi sau kiểm tra: xóa category `tool` của Cataclysm (4 file black steel axe/hoe/pickaxe/shovel), còn 51
  definition; giữ nguyên `armorPreviewEnabled = false` trong config Obscure của môi trường `run/`.
- Thêm tooltip type/badge `shield`: tạo `assets/lynhansmp_rpg/textures/tags/type/shield.png`; chuyển 3 definition khiên
  Cataclysm (`azure_sea_shield`, `black_steel_targe`, `bulwark_of_the_flame`) sang `cataclysm/shield/` với
  `tooltip.type = "shield"`. Tổng 51 file: 25 weapon, 13 armor, 3 shield, 7 accessory, 2 necklace, 1 ring.
- Sau khi review hoàn tất, bỏ `"enabled": false` khỏi toàn bộ item Cataclysm; cả 51 definition đang bật và được áp dụng
  rarity/tooltip (field `enabled` vẫn được parser hỗ trợ cho staging sau này).

## 2026-12-16 — Gộp item definition + stats manual + style theo rarity

- Gộp tooltip + rarity thành một file item duy nhất: `data/lynhansmp_rpg/rpg/items/<mod>/<item_path>.json`
  (bỏ `rpg/tooltips`, `rpg/rarities`), migrate 107 item của Iron's Spellbooks.
- Schema tường minh: `item`, `rarity`, `tooltip.{type, priority, replace_vanilla, lore, passive, stats}`;
  bỏ `style`, `items`, `accent`, `auto_stats`, `skills`, `passives`.
- Bỏ `style` khỏi item: `ObscureTooltipsCompat` resolve style từ rarity hiệu lực + `style_theme` trong rarity definition
  (scroll ưu tiên theme theo school); thêm `style_theme: arcane` vào 7 rarity definitions.
- Thêm `stats.mode` (`auto` / `manual` / `auto_and_manual`) + `stats.manual` (label/value/format/color) và
  render `lore`; rename payload thành `RpgDataSyncPayload`; thêm `ItemDefinition`/`ItemDefinitionParser`/`ItemDefinitionManager`.
- Debug UI ghi rarity vào item definition mới; `./gradlew build --console=plain` thành công.
- Sửa accent Obscure theo rarity: `style_theme` của 7 rarity definitions đổi sang theme cùng màu accent
  (`wimpy`/`nature`/`diamond`/`arcane`/`legendary`/`blood`/`void`); viền `ColorRectPanel` được tô lại bằng đúng `accent` của rarity hiệu lực.

## 2026-12-16 — Tooltip/rarity server datapack + sync

- Chuyển toàn bộ tooltip definition (107 file) và rarity default (106 mục) khỏi `assets/lynhansmp_rpg/lynhansmp_rpg/`
  sang datapack server-side:
  - `data/lynhansmp_rpg/rpg/tooltips/<mod_id>/<type>/<name>.json`
  - `data/lynhansmp_rpg/rpg/rarities/<mod_id>.json`
  - file disabled chuyển sang `data/lynhansmp_rpg/rpg/tooltips_disabled/<mod_id>/<type>/<name>.json`.
- Bỏ `TooltipDataReloadListener` client và `DefaultRarities` startup; thêm `RpgDataReloadListener` (AddReloadListenerEvent)
  đọc/validate datapack, `RpgDataSync` gửi `TooltipSyncPayload` qua `OnDatapackSyncEvent`.
- Client `TooltipManager.applySynced` và `RarityDefaults.applySynced` nhận snapshot qua `enqueueWork`; rarity hiệu lực
  ưu tiên DataComponent `lynhansmp_rpg:rarity`, fallback default đã sync.
- Debug UI F8 đọc rarity hiệu lực và ghi file rarity nguồn theo namespace trong schema datapack mới.
- Accent tooltip chuyển khỏi từng file tooltip sang datapack `rpg/rarity_definitions/<rarity>.json`; thêm `TooltipRarity`
- Thêm trường `progression` vào rarity definitions: common=0 → uncommon=1 → rare=2 → epic=3 → legendary=4 → mythic=5,
  unique=`null` (ngoài tiến trình); `RarityDefaults.nextRarity`/`upgradeStackRarity` hỗ trợ vật phẩm nâng rarity sau này,
  no-op với rarity ngoài tiến trình và dừng ở mythic.
  resolve rarity hiệu lực (gồm scroll rarity) và accent theo rarity; sync thêm map rarity definitions qua payload.
- `./gradlew build --console=plain` thành công.

## 2026-12-16 — Gom nhóm item theo category + passive/lore ảnh hưởng width

- Gom 107 item definition Iron's Spellbooks vào thư mục con theo `tooltip.type`:
  `rpg/items/irons_spellbooks/{armor,weapon,spellbook,ring,necklace,scroll}/<item>.json`; loader datapack quét đệ quy.
- Debug UI F8 `Write to File` ghi đúng file theo category (`tooltip.type`, fallback `item`).
- Bỏ layout hai pass cho passive: `ClientLynhanTooltipBody` build một pass, wrap theo max width và
  tính width từ mọi section gồm cả passive và lore (tối đa 1/3 chiều rộng GUI).
- `./gradlew build --console=plain` thành công.

## 2026-12-15 — Hoàn thiện style/effect Obscure theo theme + rarity

### Đã làm

- Thêm lại trường `style` vào `TooltipData`/`TooltipParser`; gắn style cho toàn bộ 107 file tooltip JSON.
- Tạo `ObscureTooltipsCompat` + `TooltipDefinitionMixin`: resolve style động theo theme/rarity của stack,
  mixin vào `TooltipDefinition.aggregateStyleFor`; scroll tự lấy theme theo school và rarity theo spell.
- Tạo 17 theme × 7 rarity style/panel:
  `flame`, `frost`, `lightning`, `holy`, `blood`, `void`, `arcane`, `nature`, `eldritch`, `gold`, `diamond`,
  `netherite`, `legendary`, `copper`, `iron`, `rotten`, `wimpy` ×
  `common`, `uncommon`, `rare`, `epic`, `legendary`, `mythic`, `unique`.
- Đăng ký hiệu ứng riêng của mod vào effect registry của Obscure:
  `lynhansmp_rpg:motes` (đốm sáng lấp lánh), `lynhansmp_rpg:orbit` (chấm sáng xoay quanh icon item).
  Các hiệu ứng thử nghiệm `sweep`, `pulse`, `shooting_star` đã được tạo rồi loại bỏ theo phản hồi người dùng.
- Chốt phân tầng hiệu ứng:
  - common: none
  - uncommon: `shimmer_soft`
  - rare: `shimmer` + `motes`
  - epic: `shimmer` + `motes` + `orbit`
  - legendary: `shimmer` + `motes` + `orbit` + `ray_glow`
  - mythic/unique: thêm `inward_particle`
- Icon: `burst` cho epic, `spin` cho legendary/mythic/unique.
- Nâng rarity các set giáp phép theo hệ (pyromancer, electromancer, archevoker, cryomancer, cultist,
  shadowwalker, priest, plagued) từ `uncommon` lên `rare`; cập nhật style tương ứng từ `*_uncommon` sang `*_rare`.

### Kiểm tra

- `./gradlew build --console=plain` thành công sau các thay đổi.
- Chưa chạy `runClient` để kiểm tra trực quan theo yêu cầu người dùng.

## 2026-12-15 — Tooltip RPG, rarity component, debug UI, spellbook/imbued spells

### Tooltip và stats

- Chuyển body tooltip sang `LynhanTooltipBody` / `ClientLynhanTooltipBody` tự co giãn:
  stats 2 cột (label trái, value phải), passive bullet `✦`, enchantment một dòng màu xanh, dòng
  `Can be Imbued (x/y)` căn trái trên stats, affinity ability cho Vampiric/Necronomicon.
- `ItemStatsReader` đọc attribute modifiers trực tiếp; Attack Damage/Attack Speed là flat stats màu xanh,
  sửa base Attack Damage về 1.0. `IronsSpellbooksCompat` đọc stats Curio theo đúng slot
  (`spellbook`/`ring`/`necklace`), Spell Slots, affinity ability.
- Thêm trường `passive` hỗ trợ legacy color code `§`/`&`; `lore` vẫn parse nhưng tạm ẩn.
- Width tự động theo nội dung; có optional override nếu cần.
- Debug: giữ `Alt` để hiện tooltip gốc; `F9` bật/tắt mô tả spell; `Ctrl` chuyển spell đang chọn.

### Rarity

- Rarity chuyển từ JSON data sang DataComponent `lynhansmp_rpg:rarity` trên ItemStack.
- `DefaultRarities` đọc `assets/lynhansmp_rpg/lynhansmp_rpg/rarities.json` và gắn default qua
  `ModifyDefaultComponentsEvent`; hiện có 106 mục (spellbook, vũ khí, giáp, ring/necklace).
- Tạo badge type `ring`, `necklace` và bộ badge school; thêm tooltip data cho accessories và scroll.

### Iron's Spellbooks

- Spellbook: grid icon spell, chọn spell đầu tiên mặc định, `Ctrl` cycle; hiển thị tên, school badge,
  stats và mô tả (toggle F9). Vampiric/Cursed Doll không có spell sẵn, chỉ hiện affinity ability.
- Item imbued/scroll: đọc spell từ `ISpellContainer` của bất kỳ item nào (kể cả spellbook addon),
  hiển thị icon bên trái + tên/mô tả/stats bên phải; scroll lấy rarity/accent/school động.
- Fix crash khi hover do `List.of(container.getAllSpells())` gặp phần tử null; duyệt mảng có null-check.
- Spell cooldown/mana/cast time màu xanh; fix cooldown bị x2 khi attribute cooldown reduction về 0.
- Raise Hell hiển thị `Damage base (+bonus)` với phần bonus màu vàng.

### Debug UI

- Tích hợp owo-lib (optional dependency `owo`) và mở UI bằng `F8`.
- UI gán rarity cho item đang chọn/cầm tay: chọn item, chọn rarity, `Apply to Held`,
  `Copy Rarity Entry` (chỉ copy dòng entry, không có `{}`), `Write to File` ghi trực tiếp `rarities.json`.

### Obscure header và mixin

- `HeaderComponentMixin`: dịch tên item +4px, kéo dài separator theo content width, thêm chiều cao và vẽ badge
  type/rarity căn giữa dưới separator cho item có TooltipData; item thường giữ layout mặc định.
- `TooltipRendererMixin` capture content width; `ObscureMixinPlugin` bỏ qua mixin Obscure nếu mod không có mặt.
- Build thành công ở từng bước; các kiểm tra trực quan do người dùng thực hiện trong `runClient`.

## 2026-12-14 — Tooltip data-driven và Obscure Tooltips ban đầu

### Đã làm

- Dựng luồng tooltip JSON client-side: `TooltipDataReloadListener` → `TooltipManager` → `TooltipOverrideHandler`.
- Override nội dung tooltip vanilla, giữ tên item; hỗ trợ item/tag, priority, `replace`, `auto_stats`, lore, skills.
- Tích hợp Obscure Tooltips optional: style/effect resource, style áp theo item/rarity/spellbook; các hiệu ứng
  ban đầu dùng effect built-in (`shimmer`, `ray_glow`, `inward_particle`) và thử nghiệm `rim_light`/icon particle
  (sau đó bỏ `rim_light` và `spark.png`).
- Căn giữa title/separator cho item có TooltipData; ẩn label Obscure khi có tag.
- Tạo công cụ sinh badge type/rarity PNG 9px, thêm badge type mới và đổi palette Mythic ↔ Unique.
- Tạo 16 tooltip data ban đầu cho spellbook Iron's Spellbooks, tạm chuyển `flame_blade.json` vào
  `tooltips_disabled/`.
- Tạo bộ tài liệu `docs/` (GOALS, ARCHITECTURE, ROADMAP, WORKLOG, README).

### Vấn đề đã biết

- Tooltip JSON vẫn load ở client từ assets, chưa server-authoritative.
- Chưa có modifier/nâng cấp hoàn chỉnh; mới có nền DataComponent rarity.
- Chưa có test tự động; kiểm tra chủ yếu bằng `./gradlew build` + thử tay trong `runClient`.
- Mixin vào Obscure phụ thuộc phiên bản mod, cần kiểm tra khi nâng cấp.

### Việc tiếp theo

1. Chốt các câu hỏi trong `ROADMAP.md` và `ARCHITECTURE.md`.
2. Thiết kế schema `ItemDefinition` + `ItemInstanceData`.
3. Triển khai M3 server-authoritative theo điều kiện nghiệm thu đã ghi.
