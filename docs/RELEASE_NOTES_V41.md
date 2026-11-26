# Release Notes V4.1 — Research Preview + Inventory Audit

- Thêm `database/09-v41-inventory-ledger.sql`: ledger an toàn theo kiểu bổ sung, baseline, 3 audit triggers và một trigger ngăn sửa/xóa log.
- Thêm `database/10-v41-verify-ledger-READ_ONLY.sql` và `database/11-v41-smoke-ROLLBACK.sql`.
- Thêm `StockLedger.java`: đối chiếu tồn hiện tại/nhật ký và xem 500 sự kiện mới nhất.
- Thêm mục **Nhật ký & đối chiếu** trên sidebar, xuất Excel cho bảng đang xem.
- Bổ sung bài kiểm thử `V41SelfTest.java` (24 PASS ngoại tuyến), script `TEST_V41.sh`, `TEST_V41.bat`, `TEST_ALL_OFFLINE_V41.bat`.
- Bổ sung màn hình thử nghiệm `V41GuiPreview.java`, bằng chứng là ảnh chụp Swing với dữ liệu minh họa.
- Chưa thay SQL Server inventory source-of-truth; chưa thay mô hình ML/LLM; không khẳng định đã nghiệm thu Windows.
