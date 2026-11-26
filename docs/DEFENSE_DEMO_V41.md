# HƯỚNG DẪN DEMO V4.1 — Học phần Kỹ năng nghề nghiệp

**Giảng viên:** Bùi Thị Diễm Trinh · Dự án Java Desktop TechStore Manager.

1. Mở Java Desktop qua NetBeans, chứng minh có sidebar, nút Thêm/Sửa/Xóa và kết nối SQL Server.
2. Mở menu **Nhật ký & đối chiếu**: giải thích `Tồn hệ thống = TonDau - lượng bán hoàn thành`; `Tồn nhật ký = BASELINE + Σ(QuantityDelta)`.
3. Chỉ vào `Chênh lệch` ở bảng: 0 nghĩa là số dư khớp; khác 0 thì cảnh báo, không tự điều chỉnh.
4. Tạo phiếu nhập DEMO, xem `SUPPLY_DELTA` và số dư thay đổi. Bán hàng DEMO, xem `SALE_DELTA` âm. Đối chiếu kết quả ngay trên SSMS.
5. Hỏi giảng viên: Nếu hủy đơn, có nên bỏ mất lịch sử không? Trả lời: không; trigger `ORDER_STATUS` ghi lượng đảo chiều, vẫn giữ lịch sử.
6. Thực hiện smoke SQL trong transaction có rollback để thử điều kiện lỗi. Kết quả PASS chỉ ghi nhận sau khi thực sự chạy trên máy.
7. Nhấn xuất Excel bảng đối chiếu, mở lại Excel và so sánh SQL.
8. Nêu hạn chế: baseline là tại lúc cài V4.1, chưa tái tạo lịch sử trước đó; `DbPrincipal` chưa thay thế phân quyền nhân viên; AI DEMO chưa triển khai sản xuất.

**Câu hỏi phản biện trọng tâm:** Vì sao ghi trigger DB thay vì chỉ ghi ở Java? Vì thao tác ghi có thể đến từ ứng dụng, script khác hoặc SSMS. Trigger hoạt động bên trong cùng SQL transaction, nên nếu transaction rollback thì log cũng rollback.
