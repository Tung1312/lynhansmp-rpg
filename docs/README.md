# Tài liệu dự án LynhanSMP RPG

Bộ tài liệu này dùng để chốt mục tiêu, kiến trúc và tiến độ trước khi triển khai thêm tính năng.
Khi có thay đổi lớn, cập nhật tài liệu trước hoặc cùng lúc với code.

> **AI Agent/contributor mới:** đọc [`../AGENTS.md`](../AGENTS.md) trước để nắm bản đồ repo, quy ước,
> mixin/hook và các điểm dễ sai. File đó là điểm vào trung tâm; các file dưới đây chứa chi tiết chuyên sâu.

## Danh sách

| Tài liệu | Nội dung |
| --- | --- |
| [AGENTS.md](../AGENTS.md) | Hướng dẫn làm việc cho AI Agent: định vị dự án, lệnh, bản đồ code, quy ước, gotchas |
| [GOALS.md](GOALS.md) | Tầm nhìn, mục tiêu ngắn/dài hạn, phạm vi và non-goals |
| [ARCHITECTURE.md](ARCHITECTURE.md) | Kiến trúc hiện tại (lớp tích hợp/mixin + RPG data) và thiết kế server-authoritative |
| [ROADMAP.md](ROADMAP.md) | Milestone, trạng thái, task đang làm và backlog |
| [WORKLOG.md](WORKLOG.md) | Nhật ký công việc đã hoàn thành theo ngày |
| [FEATURES.md](FEATURES.md) | Đặc tả toàn bộ tính năng đã thêm, phân nhóm theo mod mục tiêu |

## Thứ tự đọc gợi ý

1. `AGENTS.md` — tổng quan thực tế và cách làm việc.
2. `GOALS.md` — dự án muốn đạt gì (mod gắn kết các mod + hệ RPG dùng chung).
3. `ARCHITECTURE.md` — luồng dữ liệu, mixin/hook, thành phần.
4. `FEATURES.md` — chi tiết hành vi tính năng theo từng mod đích.
5. `ROADMAP.md` + `WORKLOG.md` — trạng thái và lịch sử thay đổi.

## Quy ước

- **Đã xong**: build được, chạy được và đã kiểm tra ở mức phù hợp.
- **Đang làm**: có thiết kế hoặc code dở, chưa đủ điều kiện nghiệm thu.
- **Backlog**: đã ghi nhận, chưa bắt đầu.
- Thay đổi ảnh hưởng dữ liệu người chơi phải ghi rõ yêu cầu migration trong `ROADMAP.md`.
- Không coi tooltip JSON hiện tại là dữ liệu gameplay cuối cùng; xem `ARCHITECTURE.md` để biết hướng thay thế.
- Mọi tính năng can thiệp mod khác phải optional-safe (`ModList` guard hoặc mixin plugin), không làm sập pack
  khi thiếu mod đích.
- Tài liệu viết tiếng Việt; tên class/method/identifier giữ tiếng Anh.
