# LynhanSMP RPG (`lynhansmp_rpg`)

Mod NeoForge 1.21.1 làm **lớp tương thích + mở rộng** cho các mod có sẵn trong modpack RPG.
Hiện tại là scaffold chạy được: mỗi compat module chỉ chạy khi mod đích thật sự được cài,
và lỗi ở một module không làm sập cả pack.

- NeoForge `21.1.268`, Minecraft `1.21.1`, Java 21
- ModDevGradle `2.0.150`, Gradle 9.8.2 (wrapper có sẵn)

## Tài liệu

Mục tiêu, kiến trúc, roadmap và worklog nằm trong [`docs/`](docs/README.md).
Đọc `docs/ARCHITECTURE.md` trước khi triển khai server-authoritative item data.

## Lệnh

```bash
./gradlew build        # ra build/libs/lynhansmp_rpg-0.1.0.jar
./gradlew runClient    # chạy thử client với mod
./gradlew runServer    # chạy thử server (cần đồng ý EULA ở runs/server/eula.txt)
```

Gradle tự tải JDK 21 nếu máy chưa có (foojay resolver trong `settings.gradle`).

## Cấu trúc

```
src/main/java/com/lynhansmp/rpg/
  LynhanSmpRpg.java          # @Mod entrypoint, gọi compat loader ở common setup
  compat/CompatModule.java   # 1 interface = 1 mod đích
  compat/CompatLoader.java   # chạy các module có mod đích đã cài
src/main/resources/
  META-INF/neoforge.mods.toml
  pack.mcmeta
```

## Thêm compat cho một mod mới

1. Bỏ jar của mod đích vào `libs/` (không commit), thêm vào `build.gradle`:

   ```groovy
   dependencies {
       compileOnly files('libs/ten_mod.jar')
   }
   ```

2. Khai báo dependency optional trong `neoforge.mods.toml` (để NeoForge biết thứ tự load):

   ```toml
   [[dependencies.${mod_id}]]
   modId = "ten_mod"
   type = "optional"
   versionRange = "[1.0,)"
   ordering = "AFTER"
   side = "BOTH"
   ```

3. Viết module và đăng ký vào `CompatLoader.MODULES`:

   ```java
   final class TenModCompat implements CompatModule {
       public String targetModId() { return "ten_mod"; }
       public void setup() { /* code dùng API của ten_mod */ }
   }
   ```

   Class này chỉ được load khi mod đích có mặt, nên gọi thẳng API của nó là an toàn.

Nếu cần can thiệp sâu (sửa hành vi mod khác) thì mới thêm Mixin: tạo `src/main/resources/lynhansmp_rpg.mixins.json`
và khai báo `[[mixins]] config = "lynhansmp_rpg.mixins.json"` trong `neoforge.mods.toml`.

## Ghi chú

- Không bundle jar mod khác vào mod này; modpack chịu trách nhiệm cài chúng.
- `pack_format` = 34 (resource pack 1.21.x); data pack 1.21.1 dùng 48 nếu sau này cần datagen.
