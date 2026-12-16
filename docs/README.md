# Tài liệu dự án LynhanSMP RPG

Bộ tài liệu này dùng để chốt mục tiêu, kiến trúc và tiến độ trước khi triển khai thêm tính năng.
Khi có thay đổi lớn, cập nhật tài liệu trước hoặc cùng lúc với code.

## Danh sách

| Tài liệu | Nội dung |
| --- | --- |
| [GOALS.md](GOALS.md) | Tầm nhìn, mục tiêu ngắn/dài hạn, phạm vi và non-goals |
| [ARCHITECTURE.md](ARCHITECTURE.md) | Kiến trúc hiện tại và thiết kế server-authoritative cho item data |
| [ROADMAP.md](ROADMAP.md) | Milestone, trạng thái, task đang làm và backlog |
| [WORKLOG.md](WORKLOG.md) | Nhật ký công việc đã hoàn thành |
| [FEATURES.md](FEATURES.md) | Đặc tả toàn bộ tính năng đã thêm, phân nhóm theo mod mục tiêu |

## Quy ước

- **Đã xong**: build được, chạy được và đã kiểm tra ở mức phù hợp.
- **Đang làm**: có thiết kế hoặc code dở, chưa đủ điều kiện nghiệm thu.
- **Backlog**: đã ghi nhận, chưa bắt đầu.
- Thay đổi ảnh hưởng dữ liệu người chơi phải ghi rõ yêu cầu migration trong `ROADMAP.md`.
- Không coi tooltip JSON hiện tại là dữ liệu gameplay cuối cùng; xem `ARCHITECTURE.md` để biết hướng thay thế.
