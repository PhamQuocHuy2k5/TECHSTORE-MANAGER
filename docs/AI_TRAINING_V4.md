# AI_TRAINING_V4 — Reproducible demand forecasting lab

## Mục tiêu và phân biệt
- **Ollama/Qwen**: dùng để diễn giải/chát, KHÔNG huấn luyện hay fine-tune trong V4 này.
- **Machine Learning**: `ml/forecast_pipeline.py` huấn luyện mô hình Random Forest và so sánh 4 baseline dự báo **số lượng bán ngày kế tiếp cho từng SKU**.
- Dữ liệu hiện tại là **DEMO/mô phỏng**. Việc train thành công không chứng minh độ chính xác của dự báo thị trường thật.

## Dữ liệu
Dùng `database/01-demo-data.sql` với 100 đơn mô phỏng/128 chi tiết/12 SKU. Script đọc chính các `INSERT` đã có, không phát sinh giao dịch giả mới. Sau đó điền các ngày không có giao dịch bằng 0 (trong phạm vi nhật ký đã biết) và tạo đặc trưng: `lag1`, `lag7`, `roll7`, `roll28`, `weekday`, `month`, `sku_code`.

**Lưu ý quan trọng:** ngày không có giao dịch có thể là hết hàng hoặc thiếu ghi nhận, không đồng nghĩa cầu thị trường bằng 0. Cần dữ liệu out-of-stock để đánh giá thực tế.

## Tách dữ liệu
Theo thứ tự ngày, không shuffle; khoảng 65% train, 17% validation, 18% test sau tạo đặc trưng, đồng bộ ngày giữa mọi SKU. Chọn mô hình chỉ dựa trên **MAE validation** và báo cáo riêng test. Dự báo one-step-ahead sử dụng số bán ngày trước thật trong tập đánh giá; không phải forecast nhiều bước hoàn toàn tự hồi quy.

## Mô hình
- naive (lag1), seasonal_naive (lag7), moving_average_7, weighted_average (70% 7 ngày + 30% 28 ngày), RandomForestRegressor n_estimators=90, min_samples_leaf=5, max_depth=12, random_state=42.
- Dự báo âm clip về 0, báo lỗi thiếu dữ liệu hoặc nguồn DEMO/REAL_UNVERIFIED bị trộn.
- WAPE bỏ trống khi tổng số bán thực bằng 0 (không chia 0 hoặc bịa số).
- Artifact RandomForest ở `ml/models/random_forest_trial.joblib` chỉ là bản thử nghiệm, KHÔNG được tự nạp trong Java/cửa hàng.

## Chạy
```powershell
python -m pip install -r ml/requirements.txt
python ml/forecast_pipeline.py --demo-seed database/01-demo-data.sql --allow-demo --output ml/results
python -m pytest -q ml/tests
```
Hoặc trên Windows chạy `TRAIN_EVALUATE_DEMO.bat` sau khi cài đủ packages.

Nếu muốn dữ liệu thật, xuất **CSV không chứa thông tin cá nhân** từ `ml/SQL_EXPORT_DAILY_V4.sql` và chạy:
```powershell
python ml/forecast_pipeline.py --input C:\\path\\daily_sales.csv --output ml/results
```
Nguồn `IsSynthetic=0` vẫn được gắn nhãn `REAL_UNVERIFIED` và không được trình bày là đã xác minh.
