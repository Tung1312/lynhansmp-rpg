# Đặc tả tính năng theo mod mục tiêu

## Tóm tắt

Tài liệu này tổng hợp toàn bộ tính năng đã triển khai trong mod **LynhanSMP RPG** (`lynhansmp_rpg`),
được phân nhóm theo mod đích hoặc thư viện mà tính năng đó can thiệp/tương tác. Nội dung phản ánh
trạng thái mã nguồn hiện tại (NeoForge 1.21.1, Minecraft 1.21.1, Java 21), không bao gồm các hạng mục
mới chỉ nằm trong roadmap.

### Phạm vi và phương pháp

- Đối tượng khảo sát: mã nguồn Java, mixin, tài nguyên JSON/PNG trong `src/main/java` và `src/main/resources`.
- Hình thức: đặc tả chức năng theo từng mod đầu (target mod), kèm cơ chế kỹ thuật và điểm tích hợp.
- Không đánh giá hiệu năng định lượng hay kiểm thử tự động vì repo hiện chưa có bộ test tự động.
- Các tính năng chỉ hoạt động khi mod đích được cài được bảo vệ bằng `ModList.isLoaded(...)` hoặc mixin plugin.

---

## 1. Mod gốc: LynhanSMP RPG (`lynhansmp_rpg`)

### 1.1 Hệ thống tooltip data-driven phía client

- **Nạp dữ liệu**: `TooltipDataReloadListener` đọc toàn bộ JSON trong
  `assets/lynhansmp_rpg/lynhansmp_rpg/tooltips/` mỗi lần client reload tài nguyên;
  `TooltipManager` parse, sắp xếp theo `priority` giảm dần và tìm bản ghi khớp đầu tiên theo item id hoặc `#tag`.
- **Số lượng dữ liệu**: 107 file tooltip JSON cho spellbook, vũ khí, giáp, ring/necklace và scroll của Iron's Spellbooks.
- **Schema JSON hiện tại** (`TooltipParser`):
  - `items` (bắt buộc): danh sách item id hoặc tag `#namespace:path`.
  - `priority` (mặc định `0`), `replace` (mặc định `true`), `auto_stats` (mặc định `false`).
  - `type`: badge loại item (`spellbook`, `weapon`, `armor`, `ring`, `necklace`, `scroll`, ...).
  - `accent`: màu nhấn dạng hex.
  - `style`: id style Obscure `lynhansmp_rpg:<theme>_<rarity>` hoặc object style.
  - `width`: tùy chọn override chiều rộng (mặc định bỏ trống để tự co giãn).
  - `passive`: chuỗi/mảng/component/object `{name, description}`, hỗ trợ legacy color code `§`/`&`.
  - `skills`, `passives`, `lore`: giữ để tương thích dữ liệu cũ; lore vẫn parse nhưng tạm ẩn khỏi render.
- **Override nội dung**: `TooltipOverrideHandler` nhận `ItemTooltipEvent`, giữ tên item và xóa các text gốc sau tên
  khi `replace=true`; `TooltipGatherHandler` loại bỏ các phần text gốc còn sót trong `RenderTooltipEvent.GatherComponents`.
- **Body tùy chỉnh**: `LynhanTooltipBody` (payload) và `ClientLynhanTooltipBody` (render) thay thế phần thân tooltip:
  - Tự động tính chiều rộng từ nội dung, có giới hạn mềm `guiScaledWidth / 3` hoặc bằng `width` khai báo trong JSON.
  - Layout hai pass: đo nội dung không gồm `passive` trước, sau đó render `passive` wrap theo đúng chiều rộng đã tính;
    `passive` không làm tăng chiều rộng tooltip.
  - Hỗ trợ wrap text nhiều dòng, căn phải giá trị stats theo content width thực tế mà Obscure Tooltips cung cấp.
- **Bố cục thân tooltip**:
  - `auto_stats` (nếu bật) → `abilityLines` → stats hai cột (nhãn căn trái, giá trị căn phải)
  - `passive` với bullet `✦` màu accent
  - dòng enchantment một dòng, phân tách bằng dấu phẩy, màu xanh (`ChatFormatting.BLUE`)
  - separator và vùng spell/imbued/ability; mỗi spellbook grid/imbued có separator riêng.
  - `Can be Imbued (x/y)` căn giữa phía trên danh sách spell imbued.
- **Stats sống**: `ItemStatsReader` đọc `stack.getAttributeModifiers()` thay vì khai báo cứng trong JSON:
  - Attack Damage và Attack Speed là chỉ số flat, cộng từ base mặc định (Attack Damage 1.0) với modifiers, hiển thị số không dấu và màu xanh.
  - Thuộc tính khác hiển thị `+`/`-` màu xanh/đỏ; operation không phải `ADD_VALUE` quy đổi phần trăm.
- **Enchantment**: đọc `stack.getEnchantments().addToTooltip(...)`, gộp thành một dòng cách nhau bởi dấu phẩy màu xanh.
- **Legacy color code**: parser chuyển `§` và `&` thành style Minecraft khi đọc text primitive.
- **Debug tooltip**: `TooltipDebug.showVanilla()` kiểm tra `Screen.hasAltDown()`; giữ `Alt` để hiển thị nguyên tooltip gốc,
  bỏ qua override, style, badge của mod.

### 1.2 Rarity, dữ liệu mặc định và badge

- **DataComponent**: `ModDataComponents.RARITY` (`lynhansmp_rpg:rarity`, kiểu `String`) gắn rarity theo từng `ItemStack`,
  cho phép modifier/nâng cấp sau này thay đổi rarity trên từng instance.
- **Default rarity**: `DefaultRarities` đọc `assets/lynhansmp_rpg/lynhansmp_rpg/rarities.json` (106 mục hiện tại)
  và gắn default component qua `ModifyDefaultComponentsEvent`.
- **Badge renderer**: `TagBadgeRenderer` vẽ badge type từ `TooltipData.type` và badge rarity từ component thực tế của stack;
  cache width PNG đã đọc, bỏ qua kèm cảnh báo nếu thiếu file.
- **Tài nguyên badge** (`assets/lynhansmp_rpg/texture/tags/`):
  - `rarity/`: common, uncommon, rare, epic, legendary, mythic, unique.
  - `type/`: accessory, armor, cosmetic, firearm, item, necklace, other, ring, scroll, spellbook, tool, utility, weapon.
  - `school/`: fire, ice, lightning, holy, blood, ender, evocation, nature, eldritch.
- **Màu rarity**: palette Mythic/Unique đã được hoán đổi theo yêu cầu; badge type dùng palette xám đồng nhất.

### 1.3 Tiện ích và điều khiển

- `F8`: mở UI debug rarity (cần owo-lib).
- `F9`: bật/tắt mô tả spell trong tooltip (mặc định tắt).
- `Ctrl` trái/phải: chuyển spell đang chọn của spellbook đang hover.
- `Alt`: giữ để xem tooltip gốc.

---

## 2. Iron's Spellbooks (`irons_spellbooks`)

### 2.1 Tích hợp dữ liệu tooltip cho toàn bộ item

- Toàn bộ spellbook, vũ khí, giáp, ring/necklace và scroll được gắn tooltip data riêng.
- Rarity mặc định trong `rarities.json` bao gồm: 16 spellbook, vũ khí, các bộ giáp (wandering magician/pumpkin common,
  wizard uncommon, các bộ pháp sư theo hệ rare, netherite battlemage rare, các mảnh giáp đặc biệt), ring/necklace và scroll.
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
- **Curios**: với ring/necklace dùng `ICurioItem.getAttributeModifiers(...)` đúng slot (`ring`/`necklace`);
  spellbook đọc attribute modifier ở slot `spellbook`.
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
    vẽ đè `texture/tooltips/qmark.png` 16×16 lên icon; vẫn giữ khung icon.
  - Hàng spell imbued/scroll có thêm padding 4px bên dưới icon.
  - Toàn bộ tooltip dùng style `lynhansmp_rpg:locked` (panel xám + duy nhất hiệu ứng `locked_shimmer` màu xám).
- Khi spell đã học: hiển thị tên, school badge, stats, mô tả (nếu F9 bật) và style theme/rarity bình thường.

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
  padding dưới icon và style `locked` chỉ có gray shimmer.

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
  và rarity theo spell bên trong; item có spell chưa học dùng style `locked`.
- Phân tầng hiệu ứng hiện tại:
  - common: không hiệu ứng
  - uncommon: `shimmer_soft`
  - rare: `shimmer` + `motes`
  - epic: `shimmer` + `motes` + `orbit`
  - legendary: `shimmer` + `motes` + `orbit` + `ray_glow`
  - mythic/unique: thêm `inward_particle`
- Icon động: `burst` (epic), `spin` (legendary/mythic/unique).
- Style `locked`: chỉ có `locked_shimmer` màu xám và panel xám `locked_panel`.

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
- `Write to File`: tìm file `src/main/resources/assets/lynhansmp_rpg/lynhansmp_rpg/rarities.json` trong thư mục
  hiện tại hoặc tối đa 3 cấp cha, cập nhật/thêm entry và ghi lại JSON indent 2 space + newline; hiển thị trạng thái thành công/lỗi.
- UI chỉ phục vụ debug/gắn rarity, không còn phần preview, width, type/accent hay copy tooltip JSON.

---

## 6. Các thư viện/mod phụ trợ khác

- **Curios**: attribute modifier của ring/necklace/spellbook được đọc qua `ICurioItem` với đúng `SlotContext`.
- **Fragmentum**: nền tảng registry của Obscure Tooltips; mod đăng ký effect type qua registry của Obscure.
- **Iron's Lib / GeckoLib / Player Animator**: chỉ là dependency runtime của Iron's Spellbooks trong `libs/`, không bị sửa hay inject.
- **EMI**: có trong `libs/` runtime, không có tính năng nào của mod can thiệp vào EMI.

---

## 7. Kiểm chứng và hạn chế hiện tại

- Trạng thái build: các thay đổi đều được kiểm tra bằng `./gradlew build --console=plain` và build thành công;
  không có bộ unit test tự động trong repo.
- Kiểm thử trong game được thực hiện thủ công bởi người dùng; một số thay đổi UI mới nhất (grayscale icon, locked style,
  layout passive, tên Magic Scroll) chưa có ảnh/log kiểm chứng đầy đủ trong tài liệu này.
- Tooltip data vẫn được nạp từ client assets; kiến trúc server-authoritative item data (M3) chưa được triển khai.
- Mixin phụ thuộc phiên bản mod đích; `ObscureMixinPlugin` chỉ kiểm tra sự hiện diện của class, không kiểm tra compatibility API.
- Một số chi tiết phụ thuộc cấu hình Unraveling/Iron's (ví dụ `studying_by_levels`, danh sách school blacklist).
