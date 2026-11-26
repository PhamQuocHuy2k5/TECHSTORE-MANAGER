# TECHSTORE — AUDIT V4.0 / 21-11-2026

## Baseline nguồn
- Input ZIP: `TechStoreManager_V3_6_PRO_ABC_XYZ_SQLServer.zip` (bản V3.6 từ cuộc trò chuyện).
- Bản gốc được giữ nguyên trong file ZIP trước khi tạo nhánh workspace V4; commit baseline local.
- Đã đọc cấu trúc Maven, source 20 file Java, kiểm tra các đường chính `Main`, `Db`, `SalesService`, `ProductBatchImport`, `InventoryPro`, `BusinessCopilot`, `ManagerAssistant`, `PeriodReports` và script SQL.
- Công cụ ở môi trường hiện tại: Java 21/javac, Python + scikit-learn; KHÔNG có `mvn`, SQL Server Windows hoặc Ollama đã khởi chạy.

## Findings / bằng chứng
| ID | Mức độ | Vị trí | Hiện tượng/nguyên nhân | Biện pháp/trạng thái |
|---|---|---|---|---|
| A-V40-01 | P0 / BLOCKED | toàn ứng dụng, SQL script | Chưa có kết quả Java↔SQL Server Express, CRUD Windows, rollback, backup/restore. | Tạo `database/08-v40-diagnostics-READ_ONLY.sql`, `CHECK_ENV_V4.ps1`, chưa tuyên bố PASS. |
| A-V40-02 | P1 / FIXED | `ProductBatchImport.apply` | SQL có thể COMMIT trước khi ảnh lỗi phát hiện; có thể nhập ảnh cho SKU bị bỏ qua vì đã tồn tại. | `preflightDeclaredPhotos` kiểm tra trước commit; chỉ nhập ảnh với SKU đã thêm/cập nhật. Vẫn chưa atomic giữa SQL và hệ thống file. |
| A-V40-03 | P1 / OPEN | `ProductBatchImport.apply` | Ảnh lưu sau khi commit SQL nên hết dung lượng ổ đĩa có thể gây partial import; chưa transaction phối hợp SQL+file. | Cần staging/compensation + kiểm thử Windows. Báo cáo rõ kết quả ảnh. |
| A-V40-04 | P1 / OPEN | `SalesService.sell` | Đơn tạo mới luôn `IsSynthetic=1`; quy trình xác nhận đơn thực chưa được hiện thực. | Không trình bày doanh thu người mua thật từ app. Thiết kế thêm cơ chế phân quyền/nguồn xuất xứ. |
| A-V40-05 | P1 / OPEN | `DemoProducts.TonDau` / nhiều truy vấn | Tồn kho là `TonDau - SUM(bán)`, phiếu nhập tăng trực tiếp `TonDau`; thiếu ledger đầy đủ theo thời gian, không thể audit tồn đầu/cuối mọi kỳ. | Đề xuất migration StockMovements, KHÔNG tự tạo migration phá hủy. |
| A-V40-06 | P1 / OPEN | `InventoryAdvisor` | Dự báo WMA bản cũ phụ thuộc dữ liệu DEMO và chưa có benchmark trên dữ liệu thật. | V4 thêm ML Lab nhưng không tự dùng kết quả để ra quyết định. |
| A-V40-07 | P2 / FIXED | `ManagerAssistant.intent` | Bộ câu hỏi tiếng Việt không nhận 5/120 câu kiểm định ban đầu (bao gồm 'doanh số', 'combo', 'xuất báo cáo'). | Chỉnh routing, bộ cố định 120/120 trong-sample; chưa phải test LLM độc lập. |
| A-V40-08 | P2 / ADDED | UI / ML | Thiếu cửa sổ công bố phiên bản, mô hình, sai số và provenance. | Bổ sung `ForecastEvaluation` + 'Kiểm định mô hình' trong Swing; có cảnh báo DEMO. |
| A-V40-09 | P2 / WARN | DEMO 100 đơn, 12 SKU | Dataset quá nhỏ/thưa; WAPE validation mô hình ~186%, test ~203%. | Huấn luyện demo chỉ kiểm tra quy trình, không triển khai model tự động. |
| A-V40-10 | P2 / OPEN | `BusinessCopilot.validNumbers` | Kiểm tra token số không đảm bảo ngữ nghĩa, có nguy cơ hoán đổi số và kết luận sai. | Giữ SQL làm nguồn chuẩn; khuyến nghị kiểm tra mức bằng chứng/claim đơn lẻ trước khi dùng thật. |

## Kết luận
Không có cơ sở để công bố TechStore V4.0 là phiên bản FINAL/đạt 90/100. Các cải tiến **đã build và kiểm thử ngoại tuyến** nhưng toàn bộ hành trình Windows/SQL/NetBeans/real Ollama vẫn BLOCKED. Không chạy `DROP` hay sửa CSDL của người dùng.
