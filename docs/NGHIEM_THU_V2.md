# BIÊN BẢN NGHIỆM THU CÓ BẰNG CHỨNG — V2.0

**Ngày:** 18/11/2026. **Đề tài:** TECHSTORE MANAGER Java Desktop.

## Kiểm tra đạt trong môi trường hiện tại

- PASS: `javac -encoding UTF-8` biên dịch toàn bộ source chính (JDK 21).
- PASS: `SelfTest` 19/19 (validation, CSV sanitization).
- PASS: `check_seed_static.py`: đủ 12/30/100/128 dòng, quan hệ ID hợp lệ, tính nhất quán giá và tồn trong seed, doanh thu 492.460.000 VND, lãi gộp 91.290.000 VND.
- PASS: Java Swing `JFrame` khởi động trong Linux Xvfb, hiển thị lỗi driver/kết nối một cách rõ ràng. Không dùng dữ liệu giả thay thế truy vấn thất bại.
- PASS tĩnh: không có DROP TABLE trong seed 01 và mọi INSERT seed có IF NOT EXISTS.
- PASS: PDF báo cáo nháp đã được render và kiểm tra bố cục bốn trang.

## Chưa có bằng chứng nghiệm thu

- BLOCKED: Maven build, chạy các JUnit test (Maven không có sẵn).
- BLOCKED: SQL Server migration 01-05 thực thi thành công trên máy Windows.
- BLOCKED: CRUD end-to-end, transaction/rollback, đồng thời hai giao dịch, khớp dashboard với SQL Server.
- BLOCKED: GUI NetBeans/FlatLaf trên Windows ở độ phân giải 1366×768, ảnh chụp dashboard thực.
- BLOCKED: quyền sử dụng ảnh sản phẩm đúng model, tích hợp ảnh local hợp lệ.
- OPEN: còn một số thao tác modal CRUD dùng JDBC trực tiếp trong EDT, có nguy cơ tạm đơ khi máy chủ chậm.

**Kết luận:** Chưa nghiệm thu 100%; chưa có cơ sở chấm đạt >=90/100 theo Master Prompt. Không tự điền kết quả test hay điểm số của những mục chưa được thực hiện.
