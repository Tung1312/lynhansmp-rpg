# LynhanSMP RPG (`lynhansmp_rpg`)

Mod NeoForge 1.21.1 đóng vai trò làm **integration layer** cho modpack LynhanSMP:
điều phối và sửa đổi hành vi các mod khác qua Mixin/event hook, đồng thời cung cấp hệ thống RPG dùng chung
(item definition từ datapack, rarity theo từng item instance, tooltip, HUD, đồng bộ server → client).

## Yêu cầu & dependency

- NeoForge `21.1.268`, Minecraft `1.21.1`, Java 21
- ModDevGradle `2.0.150`, Gradle 9.8.2 (wrapper có sẵn)
- Mod id: `lynhansmp_rpg`

Các mod phụ thuộc (Iron's Spellbooks, Curios, Obscure Tooltips, Fragmentum, owo-lib, Unraveling Spells,
Cataclysm, Legendary Monsters, Iron's Artifice, EMI, Archaion, Archie's Dinosaurs, AAA Particles, Astemir Re Lib,
và dependency runtime) được khai báo trong `build.gradle` và tự động tải về Gradle cache theo version pin
trong `gradle.properties`: Modrinth Maven cho hầu hết mod, riêng AAA Particles dùng CurseMaven (bản 2.3.4 chưa
có trên Modrinth). Không cần đặt sẵn jar trong `libs/`. Gradle cache lại file đã tải nên các lần build/chạy sau
không phải tải lại.

## Tài liệu
  schema dữ liệu, điểm dễ sai và quy trình sửa code.
- [`docs/`](docs/README.md): mục tiêu, kiến trúc, roadmap và worklog.

## Lệnh

```bash
./gradlew build --console=plain   # ra build/libs/lynhansmp_rpg-0.1.0.jar
./gradlew runClient              # chạy thử client với mod
./gradlew runServer              # chạy thử server (cần đồng ý EULA ở runs/server/eula.txt)
./gradlew build --offline        # dùng cache local, không gọi mạng
```

Gradle tự tải JDK 21 nếu máy chưa có (foojay resolver trong `settings.gradle`).
