# TECHSTORE MANAGER V4.1 RELIABILITY GATE — Nhật ký và đối chiếu kho

## Phạm vi đã triển khai

V4.1 mở rộng từ V4.0 Research Preview, **không xóa mã nguồn hay dữ liệu cũ**. Bổ sung SQL migration ghi biến động kho, màn hình Java Desktop **Nhật ký & đối chiếu**, xuất Excel, script đối chiếu chỉ đọc và smoke test giao dịch có rollback. Các chức năng trước đây được giữ nguyên.

**Đây chưa phải V5.0 FINAL.** Java 21 và các bộ kiểm thử ngoại tuyến đã chạy đạt trong container Linux; chưa có bằng chứng chạy SQL Server, NetBeans, Ollama hoặc Windows Task Scheduler trên máy người dùng. Để tránh gây mất dữ liệu, KHÔNG chạy migration khi ứng dụng đang hoạt động và KHÔNG chạy lại script 01 để dựng database từ đầu trên dữ liệu có giá trị.

## Cài đặt đúng cách trên Windows / SQL Server Express

1. Đảm bảo dự án gốc đã có **database 01–07** và ứng dụng Java V4.0 đang chạy được. Kiểm tra `config.properties` đã cấu hình (không chia sẻ mật khẩu).
2. **Dừng ứng dụng, lịch báo cáo, các script nhập/bán hàng** và các kết nối có thao tác ghi. Tạo **backup `.bak` bằng SSMS**; xác minh file backup và quyền khôi phục trên môi trường thử nghiệm.
3. Mở SSMS, kết nối đúng **TechStoreManagerDemo** rồi đọc và thực thi `database/09-v41-inventory-ledger.sql`. Script tạo bảng mới, chụp số dư hiện có thành `BASELINE` và cài ba trigger bắt biến động cùng trigger chặn sửa/xóa nhật ký. Không chứa `DROP` hoặc câu xóa dữ liệu cũ.
4. Thực thi **chỉ đọc** `database/10-v41-verify-ledger-READ_ONLY.sql`: kiểm tra các dòng `ChenhLech=0`. Nếu chênh lệch, **không tự sửa dữ liệu**; điều tra phát sinh ngoài luồng hoặc thao tác chạy migration.
5. Khi đã sao lưu và sẵn sàng trong môi trường DEMO: chạy `database/11-v41-smoke-ROLLBACK.sql`. Script kiểm tra +2 nhập nguồn, -1 bán, +1 hủy đơn, -1 khôi phục đơn, rồi **ROLLBACK** toàn bộ thử nghiệm. Không chạy chung với nghiệp vụ đang phát sinh.
6. NetBeans → File → Open Project → chọn thư mục chứa `pom.xml` → Clean and Build → Run. Hoặc dùng `TEST_ALL_OFFLINE_V41.bat` để kiểm tra Java độc lập trước.
7. Vào menu **Nhật ký & đối chiếu**. Mở tab đối chiếu và tab lịch sử, xuất Excel và chụp ảnh bằng chứng Windows. Nếu dữ liệu bất thường, sử dụng SSMS để đối chiếu và kiểm tra trigger, không reset dữ liệu.

## Vì sao cần ghi log tại SQL Server?

- `DemoProducts.TonDau` hiện là **tổng nguồn hàng tích lũy** (gồm số nhập), còn tồn khả dụng = tổng nguồn − tổng số lượng thuộc các đơn `HOAN_THANH`.
- Chỉ sửa Java không bao phủ những thao tác SQL trực tiếp, do đó migration mới sử dụng **trigger phía database** để ghi nhật ký trong cùng giao dịch với thay đổi.
- `BASELINE` ghi nhận tồn tại **thời điểm cài V4.1**; **không** ngụ ý tái tạo được lịch sử tồn của các năm trước.
- `SUPPLY_DELTA` ghi thay đổi nguồn hàng dù thay đổi qua phiếu nhập hay sửa trực tiếp: **chưa phân biệt chính xác chứng từ nhập** trong toàn bộ legacy logic.
- `SALE_DELTA` ghi lượng bán thuộc đơn hoàn thành; khi hủy/khôi phục đơn đã hoàn thành, ghi `ORDER_STATUS` đảo chiều.
- `DbPrincipal` là tài khoản kết nối SQL, không phải định danh nhân viên ứng dụng. Để audit người thao tác từng nhân viên cần thêm module đăng nhập/phân quyền.
- Trong V4.1, **tồn theo công thức cũ vẫn là dữ liệu nghiệp vụ**, nhật ký là phép kiểm chứng độc lập. `ChenhLech <> 0` chỉ báo lỗi, không tự sửa.

## Bài kiểm thử & mức bằng chứng

| Bài kiểm tra | Môi trường | Trạng thái |
|---|---|---|
| `javac` tất cả source Java 21 | Linux/container | PASS |
| 24 kiểm thử V4.1 arithmetic và SQL-script static | Linux/container | PASS |
| Unit/self-test V1–V4.0 | Linux/container | PASS (theo log mới) |
| Java Swing màn hình Nhật ký | Linux/Xvfb, dữ liệu tự tạo | PASS (visual only) |
| SQL triggers, backup/restore, 11-v41-smoke | SQL Server Windows | **BLOCKED – chưa chạy** |
| Maven full build + NetBeans + GUI thực tế Windows | Windows | **BLOCKED – chưa chạy** |
| Ollama/Qwen và ML trên dữ liệu thực | Windows/local | **BLOCKED – chưa chạy** |

Hình `docs/evidence/v41/stock-ledger-preview-DEMO.png` **chỉ là screenshot mã Swing thật với fixture DEMO, không phải dữ liệu SQL thật**.

## Tham khảo trong gói
- `docs/AUDIT_V41.md` – vấn đề và giải pháp.
- `docs/TEST_REPORT_V41.md` – bằng chứng kiểm thử.
- `docs/RELEASE_NOTES_V41.md` – tóm tắt thay đổi.
- `docs/DEFENSE_DEMO_V41.md` – kịch bản trình bày cô Trinh.
