# PERFORMANCE_V4 — tình trạng hiệu năng

Môi trường có Java 21, Python 3, scikit-learn; không có SQL Server Windows, Ollama local thật, Maven. Vì vậy **không có benchmark trước/sau hợp lệ** cho tải trang SQL/khởi động Windows/trả lời AI.

Đã kiểm tra tĩnh:
- Trang tải SQL sử dụng `SwingWorker`; render UI trở lại EDT.
- Màn hình mới Kiểm định mô hình chỉ đọc file `metrics.csv` tối đa 100KB; không mở SQL/LLM.
- ML batch dùng `RandomForestRegressor` 90 cây, `n_jobs=1` tránh tranh CPU; không tự train khi bật app.
- Dataset ảnh có kiểm tra kích thước ảnh đầu vào để tránh file không hợp lệ.

## Kế hoạch benchmark chính thức
| Phép đo | Cách đo | Mốc đạt | Tình trạng |
|---|---|---|---|
| Cold start Windows | đo 10 lần trên máy thật | đo p50/p95 | BLOCKED |
| Dashboard SQL | 1000/10000 dòng, truy vấn 20 lần | đo p50/p95 | BLOCKED |
| Import Excel+ảnh | 100/1000 SKU, xác minh input | giữ dữ liệu đúng, không lỗi | BLOCKED |
| Copilot Qwen | 50 câu đo thời gian, RAM | log thời gian p50/p95 | BLOCKED |
| Python training | log thời gian train/validation/test, CPU | kết quả tái lập | RUN, chưa so sánh baseline runtime |

Không tự tuyên bố cải thiện phần trăm tốc độ khi chưa đo trước/sau trên cùng máy.
