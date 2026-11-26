# TEST_REPORT_V4 — Kết quả kiểm tra thực sự chạy trong môi trường hiện tại

**Ngày:** 2026-11-21 (Asia/Ho_Chi_Minh)

| Bộ kiểm tra | Kết quả | Giới hạn |
|---|---|---|
| `TEST_OFFLINE.sh` | PASS 19 | pure Java không cần SQL |
| `TEST_V3.sh` | PASS seed tĩnh, ảnh, XLSX, order | SQL chỉ kiểm tra tĩnh, chưa chạy SSMS |
| `TEST_IMPORT_V31.sh` | PASS 14 | Excel/photo offline |
| `TEST_BULK_IMAGES.sh` | PASS | xử lý ảnh offline |
| `TEST_V32.sh` | PASS 26 | pure period / inventory logic |
| `TEST_V33.sh` | PASS 37 | kinh doanh/marketing thuần logic |
| `TEST_V34.sh` | PASS 21 | trợ lý & định kỳ offline |
| `TEST_V35.sh` | PASS 27 | test local HTTP Ollama giả lập |
| `TEST_V36.sh` | PASS 28 | phân nhóm ABC/XYZ thuần logic |
| `TEST_V40.sh` | PASS **12** | CSV metrics + preflight ảnh |
| `TEST_CHAT_V40.sh` | 120/120 **in-sample** | chỉ phân loại intent |
| `pytest ml/tests` | **6 passed** | parsing, leakage, temporal split, metrics, training DEMO |
| `forecast_pipeline.py --demo-seed` | RUN | model train thật trên DEMO, WAPE rất cao |
| GUI Linux Xvfb | PASS screenshot | Java Swing render khi không có SQL; KHÔNG phải Windows UI nghiệm thu |
| SQL Server Windows integration | **BLOCKED** | không có SQL Server Windows kết nối trong môi trường |
| `mvn clean verify` | **BLOCKED** | Maven không cài trong môi trường hiện tại |
| Ollama Qwen local thật | **BLOCKED** | chưa thử model inference thật trên Windows |
| Windows Task Scheduler | **BLOCKED** | chưa thử Windows thực |

**Bằng chứng:** `docs/evidence/v40/all_offline_tests.log`, `docs/evidence/v40/real-java-ml-lab-linux-demo.png`, `ml/results/metrics.csv`, `ml/results/forecast_metadata.json`.

## Regression sau thay đổi
- Bảo lưu logic kinh doanh trước đó, sửa vùng nhập ảnh và intent định tuyến.
- Đồng bộ phiên bản jar `techstore-manager-4.0.0-research.jar` trong RUN_APP, RUN_REPORT_JOB và SETUP_REPORT_SCHEDULE; các script Windows chưa chạy trực tiếp.
- Mọi kết quả PASS đều là môi trường **ngoại tuyến Linux**, không thể suy ra Windows SQL Server PASS.

## Quy trình nghiệm thu trên laptop
1. Backup SQL, clone DB test. Chạy `CHECK_ENV_V4.ps1` read-only.
2. `mvn clean verify`; mở GUI bằng NetBeans; ghi ảnh chụp thật.
3. Test CRUD, giao dịch bán/nhập đồng thời, ảnh Excel, bảng thống kê, backup/restore.
4. Chạy `database/08-v40-diagnostics-READ_ONLY.sql`, đối chiếu Dashboard.
5. `ollama list`, thử Qwen 3B thật bằng bộ câu hỏi độc lập (không phải 120 câu đã dùng để chỉnh luật).
6. Xuất báo cáo theo ngày/tuần/tháng/quý/năm và thử Task Scheduler có xác nhận.
