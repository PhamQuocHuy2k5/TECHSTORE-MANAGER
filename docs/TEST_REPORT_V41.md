# TEST REPORT V4.1 — 22/11/2026

## Đã thực hiện trong môi trường Linux

- `javac -encoding UTF-8 -d build/v41-classes src/main/java/vn/techstore/*.java` → **PASS**.
- `scripts/TEST_V41.sh` → **24/24 PASS**, gồm toán đối chiếu, phát hiện tràn số, cấu trúc trigger, idempotent baseline, không có lệnh xóa phá hủy và truy vấn kiểm tra chỉ đọc.
- `scripts/TEST_OFFLINE.sh` → **19 PASS**.
- `scripts/TEST_V3.sh` → **PASS** (ảnh, batch, XLSX, dữ liệu seed tĩnh 12/30/100/128).
- `scripts/TEST_IMPORT_V31.sh` → **14 PASS**.
- `scripts/TEST_V32.sh` → **26 PASS**.
- `scripts/TEST_V33.sh` → **37 PASS**.
- `scripts/TEST_V34.sh` → **21 PASS**.
- `scripts/TEST_V35.sh` → **27 PASS**.
- `scripts/TEST_V36.sh` → **28 PASS**.
- `scripts/TEST_V40.sh` → **12 PASS**.
- `xvfb-run java ... V41GuiPreview` → **PASS**, ảnh Swing thực từ dữ liệu tổng hợp, không phải SQL.

## Chưa được thực hiện

- **BLOCKED:** `database/09...` và `database/11...` chưa được chạy trong SQL Server của laptop.
- **BLOCKED:** NetBeans Windows, SQL Server transaction rollback, backup/restore, phân quyền.
- **BLOCKED:** full Maven dependency resolve/test/package trong môi trường hiện tại.
- **BLOCKED:** số liệu AI và Copilot trên dữ liệu kinh doanh thật.

### PASS có nghĩa gì?

PASS offline xác nhận Java biên dịch và các kiểm tra thuật toán/tệp thành công. **Không xác nhận SQL Server trigger có hiệu lực**, môi trường Windows chạy thành công hay ứng dụng đủ điều kiện nộp cuối kỳ.
