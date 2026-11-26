TECHSTORE MANAGER V5.7.3 — DATA AUDIT & STABILITY
1. Giải nén vào thư mục mới, đóng phần mềm cũ.
2. Chạy START_TECHSTORE_DEMO.bat. Launcher build, nạp bổ sung, kiểm tra SQL thực tế trước khi mở Dashboard.
3. Kiểm tra log [MONTH 01] tới [MONTH 12], [TOTAL], [AUDIT SQL] PASS. Nếu FAIL, gửi toàn bộ lỗi, không reset database.
4. Chọn Trình diễn 2026 ở Dashboard; kiểm tra Biểu đồ kho & doanh thu, Báo cáo theo kỳ và Xuất Excel.
5. File docs/v573/KET_QUA_KIEM_THU.md mô tả thay đổi và giới hạn kiểm thử. File docs/v573/CHUAN_BI_BAO_CAO_DEMO.md hướng dẫn chuẩn bị báo cáo và bảo vệ.
6. 19-V573-INDEXES-OPTIONAL.sql là tùy chọn cho DBA, không bắt buộc để chạy. Không xóa dữ liệu cũ.
