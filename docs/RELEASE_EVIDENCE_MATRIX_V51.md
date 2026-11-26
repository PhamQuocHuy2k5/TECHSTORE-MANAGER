# TECHSTORE MANAGER V5.1 — MINH CHỨNG NGHIỆM THU / PHỤ LỤC BÁO CÁO

> Không điền PASS nếu chưa có ảnh màn hình hoặc log trên Windows thực tế.

| Gate | Chứng cứ cần chụp | Lệnh / Thao tác | Trạng thái hiện tại |
|---|---|---|---|
| G0. Sao lưu | SSMS BACKUP thành công + file .bak và lệnh RESTORE VERIFYONLY | sao lưu ngoài chương trình | Chưa kiểm chứng trên laptop |
| G0. JDBC | `[SQL/JDBC] PASS` + 11 bảng + mở Main | `00_CHAY_TECHSTORE_V5.bat` | Chưa kiểm chứng Windows |
| G1. Dữ liệu vận hành | Truy vấn `IsSynthetic=0` khớp KPI Dashboard | `database/12-production-audit-READ_ONLY.sql` | Logic nguồn đã sửa, chưa SQL live |
| G2. Catalog | Ảnh thực + SKU/biến thể + 2 ảnh/SKU + quyền sử dụng + hồ sơ gốc | `03_DUYET_VA_NHAP_ANH.bat` | 0 ảnh thật đã duyệt trong ZIP |
| G3. UI/UX | Dashboard 1366x768 và 1920x1080, màn sản phẩm, thư viện ảnh, POS | screenshot Windows | Chưa kiểm chứng Windows |
| G4. POS | Tạo 1 khách mới, 1 SKU có tồn, 1 đơn, phiếu HTML, kiểm tra tồn và khởi động lại | `Đơn hàng → Thêm → Chi tiết` | Code giao dịch + biên lai có, chưa SQL live |
| G4. Kho | Nhập hàng +5, bán -2, đối chiếu tồn và sổ | UI + SQL SELECT | Chưa SQL live |
| G5. AI | Kết quả từ SQL và kiểm định 84 ngày; nếu thiếu dữ liệu hiển thị thiếu | `AI Tồn kho` | Chưa đánh giá dữ liệu vận hành |
| G6. Đóng gói | Offline tests + Maven Build + SQL integration + biên bản bảo vệ | `05_KIEM_THU_NGOAI_TUYEN.bat` | Chạy lại trên Windows |

## Ghi chú bắt buộc cho báo cáo
- Hệ thống chạy Java 21 + Swing/FlatLaf, JDBC Microsoft và SQL Server. **Không được trình bày** thuật toán WMA như mạng neural/AI tạo sinh.
- Các báo cáo KPI dùng các đơn được gắn `IsSynthetic=0`, nhưng cờ này **không tự chứng minh** phát sinh kinh doanh ngoài đời.
- Mã SQL nội bộ `Demo*` vẫn tồn tại để giữ tương thích schema cũ; không mặc nhiên xem toàn bộ DB là vận hành thật.
- Nhà cung cấp, giá, tồn đầu, ảnh và quyền sử dụng cần kiểm định theo thực tế trước khi công bố.
- Phiếu bán hàng HTML không phải hóa đơn thuế; không có tích hợp thanh toán ngân hàng.
- Chưa nghiệm thu full trên Windows thì không ghi phần 'kiểm thử tích hợp PASS'.
