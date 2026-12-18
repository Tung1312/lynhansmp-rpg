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

## Lệnh

```bash
./gradlew build --console=plain   # ra build/libs/lynhansmp_rpg-0.1.0.jar
./gradlew runClient              # chạy thử client với mod
./gradlew runServer              # chạy thử server (cần đồng ý EULA ở runs/server/eula.txt)
```

Gradle tự tải JDK 21 nếu máy chưa có (foojay resolver trong `settings.gradle`).
