# TECHSTORE MANAGER V4.0 — Research + Machine Learning Evaluation Lab

**Bản phát triển nghiên cứu từ V3.6 PRO** (không thay ứng dụng Java bằng web). Chạy Java 21 + NetBeans Maven + SQL Server Express; AI chat Ollama/Qwen cục bộ là tùy chọn. Không yêu cầu API có phí.

## Điều kiện bắt buộc để chạy đầy đủ
- Windows 10/11 + JDK 21, Maven 3.9+ hoặc NetBeans hỗ trợ Maven.
- SQL Server Express, TCP/IP, tài khoản SQL thích hợp; cấu hình riêng tại `config.properties` (không commit mật khẩu).
- Nếu dùng chat AI: Ollama, `ollama pull qwen2.5:3b` và `ollama serve` theo hướng dẫn V3.5.
- Nếu cần train ML: Python 3.10+ và `pip install -r ml/requirements.txt`.
- Bản demo cần database đã cài đủ 7 script phiên bản cũ. **Không chạy seed lại trên database có dữ liệu quan trọng nếu chưa backup.**

## Mở chương trình (Windows)
1. Sao lưu database bằng SSMS trước khi nâng cấp. KHÔNG chạy DROP/RESET.
2. Mở PowerShell trong thư mục dự án; `./CHECK_ENV_V4.ps1` (chỉ đọc).
3. Đọc `README.md` gốc để cấu hình `config.properties`.
4. Trong NetBeans: Open Project → chọn thư mục có `pom.xml` → Clean and Build → Run.
5. Hoặc dùng `BUILD_AND_TEST.bat` và `RUN_APP.bat` của dự án cũ.
6. Vào **Kiểm định mô hình** để xem dữ liệu thử nghiệm đã tạo bởi Python; trang này không cần SQL.

## Train/evaluate DEMO (chạy lại trên laptop)
```powershell
python -m pip install -r ml/requirements.txt
./TRAIN_EVALUATE_DEMO.bat
```
Kết quả: `ml/results/metrics.csv`, `forecast_metadata.json`, `forecast_validation.png`; model đã train nhưng **KHÔNG DEPLOY** tại `ml/models/random_forest_trial.joblib`.

## Kiểm thử ngoại tuyến
- Java gốc: `scripts/TEST_OFFLINE.bat`, các script `TEST_V3...TEST_V36`.
- V4 mới: `TEST_ALL_OFFLINE_V40.bat` (có `V40SelfTest`, `V40CopilotBenchmark`).
- Python: `python -m pytest -q ml/tests`.
- Khi có SQL: mở `database/08-v40-diagnostics-READ_ONLY.sql` trong SSMS và đối chiếu với màn hình.

## Giới hạn nghiêm túc
- **Không có SQL Server/Maven/Windows trên môi trường kiểm thử ban đầu**: chưa có bằng chứng nghiệm thu trên laptop.
- Số liệu huấn luyện chỉ là 100 đơn DEMO. WAPE >100% trên mẫu rất thưa: không dùng để đặt hàng.
- `ml/SQL_EXPORT_DAILY_V4.sql` không xuất PII. IsSynthetic=0 chưa đủ chứng minh dữ liệu là thật.
- Ảnh sản phẩm tiếp tục phải do người dùng xác minh đúng model/giấy phép trước khi xuất bản.

## Tài liệu
`docs/RESEARCH_V4.md`, `AUDIT_V4.md`, `ARCHITECTURE_V4.md`, `DATABASE_V4.md`, `UI_UX_V4.md`, `AI_TRAINING_V4.md`, `AI_EVALUATION_V4.md`, `AI_COPILOT_V4.md`, `TEST_REPORT_V4.md`, `PERFORMANCE_V4.md`, `RELEASE_NOTES_V4.md`.
