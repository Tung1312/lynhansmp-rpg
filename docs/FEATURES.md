# Đặc tả tính năng theo mod mục tiêu

## Tóm tắt

Tài liệu này tổng hợp toàn bộ tính năng đã triển khai trong mod **LynhanSMP RPG** (`lynhansmp_rpg`),
được phân nhóm theo mod đích hoặc thư viện mà tính năng đó can thiệp/tương tác. Nội dung phản ánh
trạng thái mã nguồn hiện tại (NeoForge 1.21.1, Minecraft 1.21.1, Java 21), không bao gồm các hạng mục
mới chỉ nằm trong roadmap.

**Định vị dự án:** `lynhansmp_rpg` là **mod tích hợp/gắn kết (integration layer)** cho modpack LynhanSMP:
mod điều phối và sửa đổi hành vi các mod khác qua Mixin/event hook (Unraveling learn gate, tên scroll/item,
mana bar Iron's, Obscure header/style, HUD...), đồng thời bổ sung hệ thống RPG dùng chung (item definition,
rarity, tooltip, HUD). Tooltip/rarity/badge là **một phần tính năng chính**, không phải toàn bộ phạm vi mod.
Cập nhật lần cuối: 2026-12-28.

### Phạm vi và phương pháp

- Đối tượng khảo sát: mã nguồn Java, mixin, tài nguyên JSON/PNG trong `src/main/java` và `src/main/resources`.
- Hình thức: đặc tả chức năng theo từng mod đầu (target mod), kèm cơ chế kỹ thuật và điểm tích hợp.
- Không đánh giá hiệu năng định lượng hay kiểm thử tự động vì repo hiện chưa có bộ test tự động.
- Các tính năng chỉ hoạt động khi mod đích được cài được bảo vệ bằng `ModList.isLoaded(...)` hoặc mixin plugin.

---

## 1. Mod gốc: LynhanSMP RPG (`lynhansmp_rpg`)

### 1.0 Block Gemstone Station

- Block `lynhansmp_rpg:gemstone_station` (`GemstoneStationBlock`, `ModBlocks`, `ModBlockEntities`) lấy cảm hứng từ
  Jewelry Table của mod Legendary Gemstones (CC-BY-4.0): đặt được với property `facing` (4 hướng ngang), có
  blockstate, block model, item model, 5 texture riêng và loot table drop chính nó; mineable bằng axe. Block item
  nằm trong creative tab `lynhansmp_rpg`.
- Chuột phải mở menu `GemstoneStationMenu` (lưu bằng `GemstoneStationBlockEntity`, `ModMenus`) và GUI
  `GemstoneStationScreen` (chỉ panel chính 176×166 + khung ô cơ bản/ô gem, không có ô công cụ): 1 ô item cơ bản
  (`Slot` tối đa 1 item) và 4 ô gem (`lynhansmp_rpg:gemstones` tag, tối đa 1 item/ô, mỗi ô chỉ dùng được khi đang
  kích hoạt). Các ô gem đang kích hoạt tự căn giữa theo chiều ngang panel (18px/ô, bắt đầu tại
  `(176 - số_ô * 18) / 2`).
- Số ô gem kích hoạt theo rarity hiệu lực của item trong ô cơ bản (`RarityDefaults.effectiveRarity`): `rare` = 1,
  `epic` = 2, `legendary` = 3, `mythic` = 4, rarity khác = 0. Đổi/bỏ item cơ bản làm giảm số ô sẽ drop các gem ở ô
  không còn kích hoạt; phá block drop toàn bộ item trong bàn.
- Tag `lynhansmp_rpg:gemstones` (`data/lynhansmp_rpg/tags/item/gemstones.json`) chứa 50 item gem (mục 1.0.1).

### 1.0.1 Gem

- 10 loại gem, mỗi loại 5 cấp (`<tier>_<gem>`): Ruby, Amber, Jade, Jasper, Onyx, Opal, Topaz, Aquamarine,
  Peridot, Sapphire. Tất cả đăng ký trong `ModItems`, có trong creative tab `lynhansmp_rpg`, item model và texture
  trong `assets/lynhansmp_rpg/textures/item/<gem>/` (`perfect_*.png` là texture animation):
  - `rough_*` — rarity `common`
  - `flawed_*` — rarity `uncommon`
  - `fine_*` — rarity `rare`
  - `flawless_*` — rarity `epic`
  - `perfect_*` — rarity `legendary`
- Mỗi gem có item definition tại `data/lynhansmp_rpg/rpg/items/lynhansmp_rpg/material/<id>.json` với rarity tương
  ứng và tooltip `type: "material"`; cả 50 item nằm trong tag `lynhansmp_rpg:gemstones` nên đặt được vào ô gem của
  Gemstone Station.
- 40 công thức crafting shaped 3×3 tại `data/lynhansmp_rpg/recipe/<id>.json`: 9 gem cấp trước → 1 gem cấp sau
  (rough → flawed → fine → flawless → perfect) cho từng loại gem.
- Texture `amber/refined_amber.png` hiện chưa được đăng ký/sử dụng.

### 1.1 Hệ thống item definition & tooltip data-driven phía server

- **Nạp dữ liệu**: `RpgDataReloadListener` phía server đọc `data/<namespace>/rpg/items/` và
  `data/<namespace>/rpg/rarity_definitions/` mỗi lần datapack reload; snapshot raw JSON được gửi cho client qua
  `RpgDataSyncPayload` khi join/`/reload`.
- **Một file definition cho mỗi item**: `data/lynhansmp_rpg/rpg/items/<mod_id>/<category>/<item_path>.json` khai báo
  `item`, `enabled` (mặc định `true`), `rarity`, và block `tooltip` (nếu có); `<category>` là `tooltip.type`
  (`armor`, `weapon`, `shield`, `accessory`, `spellbook`, `ring`, `necklace`, `scroll`, fallback `item`).
  `ItemDefinitionManager` parse tất cả file, chỉ đưa definition `enabled != false` vào `RarityDefaults` và
  `TooltipManager` (sắp xếp `priority` giảm dần, khớp theo item id); definition tắt vẫn được parse/validate và log số lượng.
- **Số lượng dữ liệu**: tổng 298 item definition JSON (tất cả đang bật):
  - 112 file Iron's Spellbooks tại `data/lynhansmp_rpg/rpg/items/irons_spellbooks/<category>/*.json`
    (armor 53, weapon 17, spellbook 16, ring 14, necklace 6, scroll 1, item 5).
  - 51 file Cataclysm tại `data/lynhansmp_rpg/rpg/items/cataclysm/<category>/*.json`
    (weapon 25, armor 13, accessory 7, shield 3, necklace 2, ring 1).
  - 39 file Legendary Monsters tại `data/lynhansmp_rpg/rpg/items/legendary_monsters/<category>/*.json`.
  - 10 file Iron's Artifice tại `data/lynhansmp_rpg/rpg/items/irons_artifice/` (firearm 7, armor 2,
    `breaching_shell_modifier.json` 1).
  - 33 file Archie's Dinosaurs (`ec_ad`) tại `data/lynhansmp_rpg/rpg/items/ec_ad/<weapon|armor>/*.json`
    (9 weapon, 24 armor).
  - 2 file Archaion tại `data/lynhansmp_rpg/rpg/items/archaion/weapon/*.json` (2 weapon).
  - 51 file mod gốc tại `data/lynhansmp_rpg/rpg/items/lynhansmp_rpg/material/*.json` (`rarity_upgrader` + 50 gem).
  Dependency mod được Gradle tải tự động từ Maven (Modrinth Maven; riêng AAA Particles dùng CurseMaven vì bản
  2.3.4 chưa có trên Modrinth; xem `README.md`/`docs/AGENTS.md`).
- **Schema item definition hiện tại** (`ItemDefinitionParser`):
  - `item` (bắt buộc): id item duy nhất (ví dụ `irons_spellbooks:hellrazor`).
  - `enabled` (tùy chọn, mặc định `true`): đặt `false` để giữ file definition nhưng không áp dụng rarity/tooltip cho tới khi duyệt.
  - `rarity`: default rarity (`common`…`unique`); `null`/bỏ trống nếu rarity động. Scroll khai báo `common`
    làm fallback nhưng `TooltipRarity` ưu tiên rarity của spell bên trong.
  - `tooltip` (tùy chọn):
    - `type`: badge type (`spellbook`, `weapon`, `armor`, `shield`, `ring`, `necklace`, `scroll`, ...).
    - `priority` (mặc định `0`), `replace_vanilla` (mặc định `true`).
    - `lore`: string hoặc mảng string/component, render dạng text sau stats/passive; xuống dòng bằng `\n` (mỗi dòng thành một line tooltip).
    - `passive`: string hoặc mảng string/component, render bullet `✦` màu accent; xuống dòng bằng `\n`.
    - `stats`: `mode` (`auto` mặc định / `manual` / `auto_and_manual`), `attribute_tooltips` (mặc định `false`),
      `manual` là mảng stat thủ công `{ label, value, format: number|percent|flat, color? }`.
  - Không còn `style`, `accent`, `items` array, `auto_stats`, `skills`, `passives` trong item file.
  - Hỗ trợ legacy color code `§`/`&` cho text primitive.
- **Override nội dung**: `TooltipOverrideHandler` giữ tên item và xóa các text gốc sau tên khi `replace_vanilla=true`;
  `TooltipGatherHandler` gom stats auto/manual, spell, imbue, enchantment, lore/passive thành body.
- **Body tùy chỉnh**: `LynhanTooltipBody` (payload) và `ClientLynhanTooltipBody` (render) tự co giãn:
  - Layout single-pass, tự co giãn theo nội dung thực tế; cả passive và lore đều tham gia tính width (tối đa 1/3 chiều rộng cửa sổ GUI).
  - Thứ tự: attribute tooltips (nếu bật) → stats hai cột → passive bullet `✦` → lore → enchantment → separator/spells.
  - Hỗ trợ wrap text nhiều dòng, căn phải giá trị stats theo content width thực tế Obscure cung cấp.
- **Stats**:
  - `auto`: `ItemStatsReader` đọc attribute modifiers của item; nếu Curios có mặt, `CuriosCompat` đọc thêm
    `ICurioItem.getAttributeModifiers(...)` theo các slot mà item thuộc về; `IronsSpellbooksCompat` bổ sung Spell Slots
    và imbue cho spellbook. Slot modifier Curios hiển thị dạng `<Slot> Slots +N`.
  - `manual`: chỉ dùng danh sách `stats.manual` (dùng khi auto stats của item không hợp lệ).
  - `auto_and_manual`: auto cộng thêm manual.
  - Attack Damage/Speed là flat; các stat khác hiển thị `+`/`-` màu xanh/đỏ; `format=percent` thêm `%`; operation
    `ADD_MULTIPLIED_*` của Curios tự chuyển thành phần trăm.
  - Màu số stat auto: `attack_damage` (nhãn "Damage"), `max_health` (nhãn "Health") và
    `irons_spellbooks:spell_power` đỏ; `attack_speed` vàng; `armor`/`armor_toughness` xanh lá;
    `irons_spellbooks:max_mana`/`cooldown_reduction`/`cast_time_reduction` xanh dương.
- **Debug tooltip**: `TooltipDebug.showVanilla()` kiểm tra `Alt`; giữ `Alt` để hiện nguyên tooltip gốc, bỏ qua override/style/badge.

### 1.2 Rarity, dữ liệu mặc định và badge

- **DataComponent**: `ModDataComponents.RARITY` (`lynhansmp_rpg:rarity`, kiểu `String`) gắn rarity theo từng `ItemStack`,
  cho phép modifier/nâng cấp sau này thay đổi rarity trên từng instance.
- **Default rarity**: lấy từ field `rarity` trong các item definitions đang bật (298 file thuộc 7 namespace);
  `RarityDefaults.effectiveRarity(stack)` ưu tiên DataComponent override trên stack, fallback default item
  definition. Không còn gắn default component lúc startup.
- **Badge renderer**: `TagBadgeRenderer` vẽ badge type từ `TooltipData.type` và badge rarity từ component thực tế của stack;
  cache width PNG đã đọc, bỏ qua kèm cảnh báo nếu thiếu file.
- **Tài nguyên badge** (`assets/lynhansmp_rpg/textures/tags/`):
  - `rarity/`: common, uncommon, rare, epic, legendary, mythic, unique.
  - `type/`: accessory, armor, cosmetic, firearm, item, necklace, other, ring, scroll, shield, spellbook, tool, utility, weapon.
  - `school/`: fire, ice, lightning, holy, blood, ender, evocation, nature, eldritch.
- **Màu rarity**: palette Mythic/Unique đã được hoán đổi theo yêu cầu; badge type dùng palette xám đồng nhất.
- **Rarity definitions**: `data/lynhansmp_rpg/rpg/rarity_definitions/<rarity>.json` chứa `accent`, `progression`,
  `style_theme`; tiến trình `common` 0 → `mythic` 5, `unique` null ngoài tiến trình; accent tooltip, theme và viền panel lấy theo rarity này
  (`wimpy`, `nature`, `diamond`, `arcane`, `legendary`, `blood`, `void`).

### 1.3 Tiện ích và điều khiển

- `F8`: mở UI debug rarity (cần owo-lib).
- `F9`: bật/tắt mô tả spell trong tooltip (mặc định tắt).
- `Ctrl` trái/phải: chuyển spell đang chọn của spellbook đang hover.
- `Alt`: giữ để xem tooltip gốc.

### 1.4 HUD và can thiệp giao diện client

- **Health bar riêng** (`HealthBarOverlay`, đăng ký layer `lynhansmp_rpg:health_bar` trên `ARMOR_LEVEL`):
  - Thay thế thanh máu/giáp vanilla: `ClientSetup` ẩn `PLAYER_HEALTH`, `ARMOR_LEVEL`, `FOOD_LEVEL`; cộng bù
    `rightHeight += 10` để mana bar Iron's (neo theo food row) giữ đúng hàng.
  - Vẽ thanh máu + absorption theo capacity (`max(health, health + absorption)`), icon giáp + số giáp, text
    `health/maxHealth`; đổi màu/texture theo poison (ưu tiên cao nhất), wither, frozen, absorption.
  - Tự dịch lên 10px khi đang ở dưới nước/thiếu air; vị trí khớp với mana bar Iron's đã hạ trong mixin.
  - Texture: `assets/lynhansmp_rpg/textures/gui/health_bar.png`, `armor_icon.png`.
- **Tên item đang chọn**: `ClientSetup` wrap layer `SELECTED_ITEM_NAME` và dịch lên 10px.
- **Mana bar Iron's** (`ManaBarOverlayMixin`): luôn hiển thị khi không phải spectator (kể cả khi không dùng
  spellbook) và hạ `getBarY` +6px để thẳng hàng với health bar của mod.
- **Tên item** (`ItemNameMixin`, chỉ apply khi có Iron's): trả về tên gốc từ `descriptionId`, ẩn hậu tố `+N`
  (số upgrade) của Iron's khỏi tên item. Lưu ý hành vi hiện tại can thiệp `Item#getName` toàn cục nên cũng
  bỏ custom name/rename của mọi item khi mod Iron's được cài.
- **Tên scroll** (`ScrollNameMixin`): mọi spell scroll của Iron's đổi thành "Magic Scroll"
  (`item.lynhansmp_rpg.magic_scroll`).

---

## 2. Iron's Spellbooks (`irons_spellbooks`)

### 2.1 Tích hợp dữ liệu tooltip cho toàn bộ item

- Toàn bộ 107 item (spellbook, vũ khí, giáp, ring/necklace và scroll) có item definition riêng tại
  `data/lynhansmp_rpg/rpg/items/irons_spellbooks/<category>/*.json`; rarity default lấy từ field `rarity` của các
  definition đang bật, gồm: 16 spellbook, vũ khí, các bộ giáp (wandering magician/pumpkin common, wizard uncommon,
  các bộ pháp sư theo hệ rare, netherite battlemage rare, các mảnh giáp đặc biệt), ring/necklace và scroll.
- `ScrollNameMixin` inject vào `io.redspace.ironsspellbooks.item.Scroll#getName(ItemStack)` để mọi spell scroll đều có tên
  chung **"Magic Scroll"** qua key `item.lynhansmp_rpg.magic_scroll` (en_us/vi_vn).
- Tooltip dùng `type: "scroll"` cho scroll; accent/rarity của scroll được suy ra động từ spell chứa bên trong.

### 2.2 Đọc spell từ spell container (tổng quát cho mọi item)

- `IronsSpellbooksCompat.readSpellData` đọc `ISpellContainer.getActiveSpells()`, fallback sang mảng `getAllSpells()`
  (có kiểm tra null) và fallback `UniqueSpellBook.getSpells()` cho sách unique.
- Không giới hạn ở class `SpellBook`, nên hoạt động với vũ khí/giáp/curio được imbue spell và spellbook của mod addon.
- Tooltip spellbook (type `spellbook`): grid icon spell (tối đa 6 cột, tự tính số cột theo chiều rộng), khung highlight
  cho spell đang chọn; `Ctrl` xoay vòng spell; mặc định chọn spell đầu tiên; phần chi tiết hiển thị tên spell, badge school,
  stats hai cột, mô tả nếu F9 bật.
- Tooltip vật phẩm imbued/scroll: mỗi spell là một hàng gồm icon bên trái + khung viền, tên spell bên phải, badge school
  căn phải, mô tả (khi F9 bật) và stats của spell.
- Không còn tiêu đề `Inscribed Spell:` hay dòng hướng dẫn cycle; chỉ còn separator và danh sách spell.

### 2.3 Thống kê item, spell và ability đặc thù

- **Spell Slots**: đọc `ISpellContainer.getMaxSpellCount()` hoặc `SpellBook.getMaxSpellSlots()`, hiển thị stat màu vàng.
- **Curios**: với mọi item `ICurioItem` (ring/necklace/hands/feet/talisman/waist/...), `CuriosCompat` đọc
  `getAttributeModifiers(...)` theo đúng slot từ `CuriosApi.getItemStackSlots(stack, player)`; Spell Slots chỉ đọc cho spellbook.
- **Upgrade stats Iron's**:
  - `IronsSpellbooksCompat.collectUpgradeBonuses` đọc `UpgradeData` (upgrade orb) để tách phần bonus khỏi
    attribute gốc; `ItemStatsReader` và `CuriosCompat` gộp breakdown base/enchant/upgrade (tooltip hiển thị
    base + bonus enchant màu xanh + bonus upgrade màu vàng khi mở rộng).
  - Item cầm trên tay có component `UPGRADE_ORB_TYPE` hiển thị thêm block header + dòng attribute của orb.
  - `ItemNameMixin` ẩn hậu tố `+N` trên tên item (xem mục 1.4).
- **Spell stats**:
  - Tách numeric value khỏi unique info; giá trị dương màu xanh, âm màu đỏ.
  - Cast time, mana cost, cooldown màu xanh.
  - Cooldown dùng công thức hiệu lực `cooldown * (2 - softCap(reduction))`, fallback reduction = 1.0 khi attribute trả 0
    để tránh lỗi hiển thị cooldown gấp đôi.
  - Spell `Raise Hell` hiển thị `Damage base (+bonus)` với `base` là spell power gốc và phần `(+bonus)` màu vàng từ weapon damage.
- **Affinity ability**: Vampiric/Cursed Doll Spell Book và Necronomicon không coi affinity là spell có sẵn;
  `AffinityData.getDescriptionComponent()` được gộp thành một dòng căn trái ở đầu khu stats
  (ví dụ tăng max level cho các spell affinity).
- **Can be Imbued**: item có `ISpellContainer` và `Utils.canImbue(stack)` hiển thị dòng `Can be Imbued (active/max)`
  màu vàng/đỏ căn giữa phía trên danh sách spell imbued.

### 2.4 Spell chưa học và hiển thị khóa

- `SpellEntry` mang cờ `unlearned`; trạng thái học được tính theo Unraveling Spells nếu mod đó có mặt (kể cả chế độ học theo cấp),
  ngược lại theo `requiresLearning()/isLearned(player)` của Iron's.
- Khi spell chưa học:
  - Không tạo stats, không lấy school/không render tag school, không tạo description; các phần này không tham gia layout tooltip.
  - Tên spell render màu xám (`ChatFormatting.GRAY`), không bị scramble.
  - Icon spell chuyển sang grayscale thực sự qua `GrayscaleSpellIcons` (cache `DynamicTexture` dựng từ `NativeImage`);
    vẽ đè `textures/tooltips/qmark.png` 16×16 lên icon; vẫn giữ khung icon.
  - Hàng spell imbued/scroll có thêm padding 4px bên dưới icon.
- Chỉ phần hiển thị của spell đó bị khóa; style tooltip của item chứa spell vẫn theo rarity/school bình thường
  (spellbook/imbued weapon không bị đổi sang style `locked`).

---

## 3. Unraveling Spells (`unraveling_spells`)

### 3.1 Tích hợp luật học spell

- `UnravelingSpellsCompat.isLearned` đọc trạng thái học theo API của Unraveling
  (`SpellLearningHelper.isLearned`, `isLearnedAtLevel` khi `studying_by_levels`), có fallback theo logic Iron's khi không có Unraveling.
- Việc học spell vẫn là điều kiện bắt buộc khi sử dụng scroll hoặc niệm thủ công từ spellbook.

### 3.2 Cho phép cast spell imbued khi chưa học

- `ImbuedSpellMixin` (vào `AbstractSpell`) và `UnravelingSpellsMixin` (vào `SpellLearningHelper`) phối hợp qua `ImbuedSpellContext`:
  - Khi `attemptInitiateCast(...)` bắt đầu với `CastSource.SWORD` (nguồn từ vũ khí/giáp/curio/offhand có spell container),
    bật context cho thread hiện tại; xóa context khi method return.
  - Trong context: `usesCustomLearning` trả `false`, `isLearned`/`isLearnedAtLevel` của Unraveling trả `true`,
    `AbstractSpell.isLearned` trả `true` để qua kiểm tra của Iron's.
  - Với `CastSource.SCROLL` và `CastSource.SPELLBOOK`, context không bật nên vẫn bị chặn nếu chưa học.
- Context dùng `ThreadLocal` và được clear ở `RETURN` của `attemptInitiateCast`.

### 3.3 Loại bỏ scramble tên

- `UnravelingSpellsMixin` inject vào `SpellLearningHelper.shouldObfuscate(...)` và luôn trả `false`.
- Kết quả: tên spell, tên item scroll (trước khi đổi thành Magic Scroll), mô tả/style không còn bị đổi sang font `alt`/scramble
  ở bất kỳ tooltip nào; việc che thông tin spell chưa học được thay bằng cơ chế riêng của mod ở mục 2.4.

### 3.4 Hành vi tooltip mới cho spell chưa học

- Thay vì scramble, tooltip của mod tự ẩn/làm mờ như mô tả tại mục 2.4: gray name, icon grayscale + qmark, ẩn stats/school/description,
  padding dưới icon; style tooltip của item giữ theo rarity/school.

---

## 4. Obscure Tooltips (`obscure_tooltips`) + Fragmentum

### 4.1 Mixin vào renderer/header

- `HeaderComponentMixin` (vào `dev.obscuria.tooltips.client.component.HeaderComponent`, `remap=false`):
  - Dịch vị trí text tên item/label thêm 4px; tăng width header thêm 4px.
  - Với item có `TooltipData` và có tag badge: nới width tối thiểu theo tổng width badge + 8px, tăng chiều cao header thêm 12px.
  - Vẽ badge type/rarity căn giữa bên dưới delimiter; delimiter được kéo dài theo content width thực tế của tooltip.
  - Item không có `TooltipData` không bị thêm badge/đổi delimiter; riêng offset text +4px được áp dụng toàn cục cho mọi tooltip (trừ khi giữ `Alt`).
- `TooltipRendererMixin`: capture content width từ `TooltipHelper.widthOf(...)` vào `ObscureTooltipCenter`
  để body/header dùng chung số đo chiều rộng.
- `TooltipDefinitionMixin`: inject vào `TooltipDefinition.aggregateStyleFor(ItemStack)` để ghép style động của mod
  (`ObscureTooltipsCompat.styleFor(stack)`) vào style tổng hợp của Obscure.
- `ObscureMixinPlugin`: kiểm tra classpath và bỏ qua mixin đích Obscure/Iron's/Unraveling khi mod tương ứng không được cài.

### 4.2 Style động theo theme, rarity và school

- 17 theme: `flame`, `frost`, `lightning`, `holy`, `blood`, `void`, `arcane`, `nature`, `eldritch`,
  `gold`, `diamond`, `netherite`, `legendary`, `copper`, `iron`, `rotten`, `wimpy`.
- 7 rarity: `common`, `uncommon`, `rare`, `epic`, `legendary`, `mythic`, `unique`.
- Tài nguyên sinh sẵn: 119 style theme×rarity, 119 panel riêng theo theme×rarity, bộ effect tương ứng
  (shimmer, shimmer_soft, ray_glow, inward_particle, motes, orbit) cho từng theme, thêm style `locked` + `locked_panel` + `locked_shimmer`.
- Style của item được suy ra động từ rarity thực tế trên stack (fallback suffix trong style id); scroll lấy theme theo school
  và rarity theo spell bên trong; spell chưa học chỉ ảnh hưởng phần hiển thị của spell đó, không đổi style item.
- Phân tầng hiệu ứng hiện tại:
  - common: không hiệu ứng
  - uncommon: `shimmer_soft`
  - rare: `shimmer` + `motes`
  - epic: `shimmer` + `motes` + `orbit`
  - legendary: `shimmer` + `motes` + `orbit` + `ray_glow`
  - mythic/unique: thêm `inward_particle`
- Icon động: `burst` (epic), `spin` (legendary/mythic/unique).
- Style `locked`: chỉ có `locked_shimmer` màu xám và panel xám `locked_panel` (asset cũ, hiện không tự động áp cho item).

### 4.3 Hiệu ứng tùy chỉnh của mod

- `lynhansmp_rpg:motes`: các đốm sáng lấp lánh bay/trôi trong nền tooltip (`renderBack`).
- `lynhansmp_rpg:orbit`: các chấm sáng quay quanh icon item (`renderIcon`).
- Đăng ký vào registry `TooltipRegistries.TOOLTIP_EFFECT_TYPE` của Obscure bằng `DeferredRegister`
  thông qua `ObscureTooltipEffects`, chỉ chạy khi ở client và có Obscure Tooltips.
- Các hiệu ứng thử nghiệm từng có (`sweep`, `pulse`, `shooting_star`) và hiệu ứng built-in bị loại khỏi style (`rim_light`, icon particle/spark)
  đã được gỡ bỏ theo phản hồi thiết kế.

---

## 5. owo-lib (`owo`)

### 5.1 UI debug rarity trong game

- `TooltipDebugScreen` kế thừa `BaseOwoScreen<FlowLayout>` của owo-lib, mở bằng keybind `F8`
  (`ClientSetup.OPEN_DEBUG`, đăng ký qua `RegisterKeyMappingsEvent`, xử lý trong `ClientTickEvent.Post` bằng `consumeClick()`).
- Chọn item:
  - Textbox nhập item id (chỉ nhận id hợp lệ trong `BuiltInRegistries.ITEM`).
  - Nút `Prev` / `Next` duyệt toàn bộ item đã đăng ký theo thứ tự id.
  - Nút `Use Held` lấy item đang cầm trên tay chính.
- Gán rarity: nút `<`/`>` xoay vòng `common`, `uncommon`, `rare`, `epic`, `legendary`, `mythic`, `unique`.
- `Apply to Held`: ghi trực tiếp `ModDataComponents.RARITY` lên stack đang cầm.
- `Copy Rarity Entry`: copy đúng dòng `"itemId": "rarity"` (không kèm `{}`) vào clipboard.
- `Write to File`: tìm/thêm file `src/main/resources/data/lynhansmp_rpg/rpg/items/<namespace>/<category>/<item_path>.json`
  trong thư mục repo, cập nhật field `rarity` (tạo file tối thiểu nếu chưa có) và ghi lại JSON indent 2 space; hiển thị trạng thái.
- UI chỉ phục vụ debug/gắn rarity, không còn phần preview, width, type/accent hay copy tooltip JSON.

---

## 6. Các thư viện/mod phụ trợ khác

- **Curios**: `CuriosCompat` đọc attribute modifier của mọi item `ICurioItem` (ring/necklace/spellbook, hands/feet/talisman/waist và Curios Cataclysm) qua `ICurioItem.getAttributeModifiers(...)` với đúng `SlotContext`; slot modifier hiển thị dạng `<Slot> Slots +N`.
- **Fragmentum**: nền tảng registry của Obscure Tooltips; mod đăng ký effect type qua registry của Obscure.
- **Iron's Lib / GeckoLib / Player Animator**: chỉ là dependency runtime của Iron's Spellbooks, được Gradle tải từ Modrinth Maven, không bị sửa hay inject.
- **EMI**: là dependency runtime được Gradle tải từ Modrinth Maven, không có tính năng nào của mod can thiệp vào EMI.

---

## 7. Kiểm chứng và hạn chế hiện tại

- Trạng thái build: các thay đổi đều được kiểm tra bằng `./gradlew build --console=plain` và build thành công;
  không có bộ unit test tự động trong repo.
- Kiểm thử trong game được thực hiện thủ công bởi người dùng; cần khởi động lại client hoàn toàn sau khi sửa
  Java/mixin; `/reload` chỉ nạp lại datapack JSON.
- Tooltip data nạp từ server datapack (`rpg/items`, `rpg/rarity_definitions`) và sync qua `RpgDataSyncPayload`;
  kiến trúc instance/modifier đầy đủ hơn vẫn đang ở roadmap.
- Mixin phụ thuộc phiên bản mod đích; `ObscureMixinPlugin` chỉ kiểm tra sự hiện diện của class, không kiểm tra
  compatibility API. Nâng version dependency phải build và test lại trong client.
- `ItemNameMixin` can thiệp `Item#getName` toàn cục khi có Iron's (có thể bỏ custom name/rename của mọi item).
- `CompatLoader`/`CompatModule` là extension point hiện chưa đăng ký module nào (`MODULES` rỗng); các compat
  đang được gọi trực tiếp từ handler có guard `ModList.isLoaded`.
- Một số chi tiết phụ thuộc cấu hình Unraveling/Iron's (ví dụ `studying_by_levels`, danh sách school blacklist).
- Dependency mod được quản lý trong `build.gradle`/`gradle.properties` và tải tự động từ Maven (Modrinth Maven;
  AAA Particles qua CurseMaven) — xem `docs/AGENTS.md`.

---

## 8. L_Ender's Cataclysm (`cataclysm`)

### 8.1 Phạm vi và trạng thái definition

- Scope: vũ khí, khiên, giáp, ring/necklace và Curios/accessory của Cataclysm; bỏ qua công cụ (`tool`), block, nguyên liệu,
  đồ ăn, spawn egg, summon/utility item, đạn dược và các skull block không có thuộc tính.
- 51 item definition tại
  `data/lynhansmp_rpg/rpg/items/cataclysm/<weapon|armor|shield|ring|necklace|accessory>/*.json`
  (25 weapon, 13 armor, 3 shield, 7 accessory, 2 necklace, 1 ring), tất cả đang bật (mặc định `enabled` không khai báo).
- Toàn bộ equipment có tooltip gốc Cataclysm (`appendHoverText` riêng hoặc kế thừa) đã được duyệt và bật:
  vũ khí/khiên boss (`ancient_spear`, `astrape`, `brontes`, `bulwark_of_the_flame`, `ceraunus`, `gauntlet_of_*`,
  `infernal_forge`, `laser_gatling`, `meat_shredder`, `soul_render`, `the_*`, `tidal_claws`,
  `void_assault_shoulder_weapon`, `void_forge`, `wither_assault_shoulder_weapon`, `wrath_of_the_desert`),
  toàn bộ `cursium_*` và `ignitium_*` (trừ `ignitium_elytra_chestplate` không có tooltip riêng), `bloom_stone_pauldrons`,
  `monstrous_helm`, `blazing_grips`, `sticky_gloves`, `sturdy_boots`, `unbreakable_skull`.
- `coral_spear` và `cursed_bow` được giữ nguyên định dạng/nội dung hiện có.
- Các item không có tooltip gốc (vũ khí/khiên black steel, `athame`, `azure_sea_shield`, `black_steel_targe`,
  `coral_bardiche`, `khopesh`, `bone_reptile_*`, `ignitium_elytra_chestplate`, `ring_of_grudged`, `berserker_soul_amulet`,
  `vitality_ankh`, `chitin_claw`, `belt_of_*`) dùng `stats.mode = "auto"`.
- Khiên Cataclysm dùng `tooltip.type = "shield"` và badge `assets/lynhansmp_rpg/textures/tags/type/shield.png`
  (9px, cùng palette xám với các badge type khác); `bulwark_of_the_flame` nằm trong nhóm boss có tooltip gốc đang bật.
- Rarity theo rarity gốc Cataclysm, nâng gear boss/endgame: boss/endgame lên `legendary`/`mythic`; giáp boss/mythic
  `cursium_*`/`ignitium_*`/`monstrous_helm` lên `legendary`; `berserker_soul_amulet`/`vitality_ankh`/`ring_of_grudged`/
  `chitin_claw` giữ `epic`; `bloom_stone_pauldrons`/`sturdy_boots` `uncommon`; còn lại `common`.
- Không tạo definition cho `necklace_of_the_desert` vì đây là item summon/utility, không phải trang bị hay Curios.
- Không tạo definition cho nhóm công cụ Cataclysm (`black_steel_axe`, `black_steel_hoe`, `black_steel_pickaxe`,
  `black_steel_shovel`) vì hiện chỉ cần tooltip cho vũ khí/trang bị.

### 8.2 Stats Curios Cataclysm

- Các curio Cataclysm (`ring_of_grudged`, `berserker_soul_amulet`, `vitality_ankh`, `chitin_claw`, `sturdy_boots`,
  `belt_of_*`, ...) khai báo attribute qua `ICurioItem.getAttributeModifiers(...)` thay vì `Item.Properties.attributes`,
  nên được đọc bởi `CuriosCompat` (guard `ModList.isLoaded("curios")`).
- `CuriosCompat` lấy danh sách slot hợp lệ từ `CuriosApi.getItemStackSlots(stack, player)`, tạo `SlotContext` cho slot đó,
  đọc modifiers và map sang `TooltipData.Stat`; `SlotAttribute` (ví dụ `belt_of_*` +2 talisman slot) đổi thành nhãn
  `<Tên slot> Slots`; attribute `ADD_MULTIPLIED_TOTAL` (ví dụ `+10% Attack Damage`, `-25% Armor`) hiển thị dạng phần trăm.
- Các item Cataclysm không phải Curios vẫn dùng `ItemStatsReader` từ attribute modifiers trên item.

---

## 9. Legendary Monsters (`legendary_monsters`)

### 9.1 Phạm vi và trạng thái definition

- Scope: vũ khí, súng, giáp và khiên của Legendary Monsters 2.2.4 MC 1.21.1; bỏ qua công cụ, nguyên liệu, đạn dược,
  rune, eye, summoner, spawn egg, sách, đĩa nhạc, smithing template và item tiện ích.
- 39 item definition tại
  `data/lynhansmp_rpg/rpg/items/legendary_monsters/<weapon|firearm|armor|shield>/*.json`
  (20 weapon, 3 firearm, 11 armor, 5 shield), tất cả đang bật (mặc định `enabled` không khai báo).
- `chorus_cannon`, `sand_cannon` và `atom_splitter` dùng `tooltip.type = "firearm"` với badge `firearm.png`;
  `the_tesseract` vẫn là `weapon`.
- `anchor_handle` và `somber_key` là `SwordItem` có chỉ số chiến đấu nên nằm trong nhóm weapon; `mossy_hammer` và
  `sharp_battle_axe` cũng là weapon; `enderitium_hoe`, `enderitium_shovel`, `enderitium_axe`, `enderitium_pickaxe`
  bị bỏ qua vì là công cụ.
- Các item có tooltip kỹ năng/khả năng đặc biệt của mod vẫn bật (không dùng `enabled: false`); mô tả được tóm tắt
  lại thành các dòng `passive` tiếng Anh theo phong cách Cataclysm (xuống dòng bằng `\n` khi có nhiều ý).
- Các item chỉ có mô tả bị động/miễn nhiễm giữ passive tóm tắt (`shulker_helmet`, `chorus_mask`, `atmospheric_boots`,
  `blastproof_helmet`, `annihilator_boots`, `dinosaur_bone_shield`); `shattered_greatsword` và `resurrected_javelin`
  giữ câu flavor trong `lore`.
- Rarity theo rarity gốc của mod: 31 `epic`, `golden_halbert` `rare`, còn lại `common`.
- Tất cả dùng `stats.mode = "auto"` và `attribute_tooltips = false`.

---

## 10. Iron's Arms 'n Artifice (`irons_artifice`) & Artifice: Heavy Artillery (`artifice_heavy_artillery`)

### 10.1 Phạm vi và trạng thái definition

- 9 item definition cho `irons_artifice` tại
  `data/lynhansmp_rpg/rpg/items/irons_artifice/<category>/*.json`: 7 `firearm` (`arquebus`,
  `blackpowder_revolver`, `blunderbuss`, `clockwork_rifle`, `flintlock`, `musket`, `six_shooter`) và 2 `armor`
  (`cowboy_hat`, `tricorne`).
- 3 item definition cho `artifice_heavy_artillery` tại
  `data/lynhansmp_rpg/rpg/items/artifice_heavy_artillery/firearm/*.json`:
  `gunsteel_congreve`, `gunsteel_crucible`, `gunsteel_gatling`.
- Tất cả đang bật, dùng badge type `firearm`/`armor`, stats auto từ attribute/Curios (không có code Java riêng
  cho hai namespace này; chúng được xử lý bởi hệ thống item definition/tooltip chung).
- Iron's Artifice là mod addon của Iron's Spellbooks; dependency runtime được khai báo trong `build.gradle`.
- `artifice_heavy_artillery` hiện là namespace dữ liệu definition, không phải mod dependency riêng trong
  `build.gradle` (chỉ cần khi test tương thích trong dev nếu mod có mặt).

---

## 11. Archie's Dinosaurs (`ec_ad`)

### 11.1 Phạm vi và trạng thái definition

- Scope: vũ khí và giáp của Archie's Dinosaurs; bỏ qua nguyên liệu, fossil/egg, spawn egg, thực phẩm, đạn dược,
  guidebook và item tiện ích.
- 33 item definition tại `data/lynhansmp_rpg/rpg/items/ec_ad/<weapon|armor>/*.json`
  (9 weapon, 24 armor), tất cả đang bật (mặc định `enabled` không khai báo).
- 9 weapon: `chorus_scythe`, `lush_mace`, `rib_bow`, `sculk_bow`, và 5 bậc
  `theri_claw_{copper,iron,gold,diamond,netherite}`.
- 24 armor: 6 bộ `lushsaur`, `chorusoatl`, `obsidiceratops`, `sculksaur`, `coralosaur`, `therimoss` × 4 món
  (`helmet`, `chestplate`, `leggings`, `boots`).
- Mô tả kỹ năng gốc của mod (`appendHoverText` + lang) được diễn đạt lại trong `passive` cho dễ đọc; người chơi
  dùng phím mặc định `I` thay cho placeholder `[{key:ec_ad.armor}]` (`ADKeyMappings.ARMOR_ABILITY`). Set bonus ghi rõ
  `Requires all 4 pieces to activate` ở dòng cuối (màu vàng `&e`).
- Set bonus của mỗi bộ giáp lặp lại trên cả 4 món vì mọi lớp giáp `ec_ad` đều gắn cùng mô tả set bonus:
  - `chorusoatl`: `Slow Falling`, `Sneak + I` teleport tối đa 45 block.
  - `coralosaur`: `Water Breathing` + `Conduit Power`; `I` triệu hồi allied Guardians, chỉ dùng trong nước/mưa.
  - `lushsaur`: `Resistance I`; camouflage khi sneak (50% khi di chuyển, 100% khi đứng yên).
  - `obsidiceratops`: đi bộ trên lava, miễn nhiễm Fire & Lava damage.
  - `sculksaur`: triệt tiêu movement/vibration noise; giữ `I` tạo explosion blind/confuse/knockback.
  - `therimoss`: giảm 25% food exhaustion; `I` cho `Speed I` 15s.
- `chorus_scythe`, `lush_mace` và `theri_claw_*` có thêm dòng `Two-Handed` theo tag `ec_ad:two_handed`;
  `chorus_scythe`/`lush_mace` diễn đạt lại là right-click spin attack, damage tính toán lần lượt 16.5 và 15.0.
- Rarity: toàn bộ 24 món giáp cùng `chorus_scythe`, `lush_mace`, `sculk_bow`, `theri_claw_netherite` `epic`;
  `rib_bow`, `theri_claw_diamond` `rare`; `theri_claw_iron`, `theri_claw_gold` `uncommon`; `theri_claw_copper`
  `common`.
- Tất cả dùng `tooltip.type = "weapon"`/`"armor"`, `priority = 10`, `replace_vanilla = true`,
  `stats.mode = "auto"` và `attribute_tooltips = false`.

---

## 12. Tổng hợp điểm tích hợp mã nguồn (dành cho AI Agent)

- Điểm vào & đăng ký: `LynhanSmpRpg`, `ClientSetup`, `lynhansmp_rpg.mixins.json`, `ObscureMixinPlugin`.
- Luồng dữ liệu: `RpgDataReloadListener` → `RpgDataSync` → `RpgDataSyncPayload` →
  `ItemDefinitionManager` → `RarityDefaults` / `TooltipManager`.
- Render tooltip: `TooltipOverrideHandler`, `TooltipGatherHandler`, `LynhanTooltipBody`,
  `ClientLynhanTooltipBody`, `TagBadgeRenderer`.
- Tích hợp mod đích: `compat/*` + `mixin/*` (bảng đầy đủ trong `docs/ARCHITECTURE.md` và `AGENTS.md`).
- Hướng dẫn thao tác, quy ước, gotchas và quy trình kiểm tra: [`../AGENTS.md`](../AGENTS.md).
