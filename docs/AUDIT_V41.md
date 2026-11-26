# AUDIT V4.1 — Reliability Gate

| Mã | Mức độ | Vấn đề / nguồn | Phương án | Trạng thái |
|---|---|---|---|---|
| V41-01 | P0 | Chưa từng có bằng chứng SQL Server Windows chạy với source V4.0 | Script smoke có rollback; kiểm tra thực tế tại SSMS | BLOCKED (chưa có Windows/SQL) |
| V41-02 | P1 | `TonDau - số lượng bán` không truy được mọi thay đổi theo từng thời điểm | `09-v41-inventory-ledger.sql`: bảng audit + trigger sản phẩm, dòng bán, trạng thái đơn | IMPLEMENTED; chưa kiểm thử SQL |
| V41-03 | P1 | Không có đối chiếu độc lập giữa số dư và biến động | `StockLedger` và màn hình **Nhật ký & đối chiếu**, script read-only | Java PASS; SQL BLOCKED |
| V41-04 | P1 | Thao tác ngoài ứng dụng có thể đổi tồn mà thiếu nhật ký | Trigger DB ghi giao dịch nguyên tử, không chỉ service Java | SQL BLOCKED |
| V41-05 | P1 | Việc nhập ảnh sau COMMIT DB có thể lỗi một nửa | Chưa xử lý V4.1, cần cơ chế staging/compensation | OPEN |
| V41-06 | P1 | Đơn hàng mới luôn ghi `IsSynthetic=1` | Bảo toàn DEMO, chưa ghi là giao dịch thật | OPEN |
| V41-07 | P1 | Cơ chế RBAC người dùng và lịch sử người thao tác chưa có | `DbPrincipal` chỉ nhận biết tài khoản SQL; cần login/app actor | OPEN |
| V41-08 | P1 | ML dự báo mẫu DEMO WAPE rất cao | Không tự dùng mô hình để đặt hàng; cần Gate V4.2 đánh giá độc lập | OPEN |
| V41-09 | P2 | Chưa đủ ảnh thật được phép sử dụng | Giữ danh sách nguồn ảnh; không bịa ảnh | OPEN |
| V41-10 | P2 | Chưa xuất chứng cứ trên laptop Windows | Kịch bản demo/kiểm thử SQL 11 | BLOCKED |

**Cảnh báo migration:** Dừng ứng dụng và tất cả writer trước khi chạy SQL 09. Tạo backup và kiểm tra quyền phục hồi. Baseline chỉ thể hiện thời điểm cài ledger. Không chạy script trên DB sản xuất cho đến khi thử nghiệm trên bản sao.
