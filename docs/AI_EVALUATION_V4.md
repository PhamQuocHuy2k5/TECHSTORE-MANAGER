# AI_EVALUATION_V4 — đánh giá có bằng chứng (21/11/2026)

## Phạm vi
**DEMO**: 12 SKU, 100 đơn mô phỏng, 128 dòng chi tiết; không phải dữ liệu thị trường thực. 312 ngày giữa đơn đầu và đơn cuối, sau khi bổ sung các ngày 0 và bỏ 28 ngày đầu tạo đặc trưng còn **2.220 dòng train, 576 validation, 612 test**. Dự báo 1 ngày trước, không phải nhiều bước 7/30/90 ngày.

## Kết quả chạy Python (từ `ml/results/metrics.csv`)
| Mô hình | MAE validation | MAE test | WAPE validation | WAPE test |
|---|---:|---:|---:|---:|
| Naive lag1 | 0.104167 | 0.093137 | 193.55% | 190.00% |
| Seasonal naive lag7 | 0.100694 | 0.096405 | 187.10% | 196.67% |
| MA7 | 0.102431 | **0.092904** | 190.32% | **189.52%** |
| WMA (70/30) | 0.102096 | 0.095950 | 189.70% | 195.74% |
| Random Forest | **0.100004** | 0.099674 | **185.81%** | 203.34% |

- Random Forest được chọn theo MAE validation. Đây không phải mô hình tốt nhất trên **test MAE**.
- WAPE vượt 100% trên data thưa; mô hình **không đủ tin cậy để đề xuất nhập hàng**.
- Mã nguồn cố tình đặt `deployed=false` và không kết nối model thử nghiệm với phân hệ quyết định kho.
- Số liệu lưu ở `ml/results/forecast_metadata.json`, `metrics.csv`, `forecast_validation.png`. Dữ liệu đầu vào được hash SHA-256.
- `RandomForestRegressor` được train thật bằng scikit-learn, chỉ trên dữ liệu mô phỏng. Qwen/LLM **không được fine-tune**.

## Đánh giá định tuyến chat theo tiếng Việt
`V40CopilotBenchmark` chạy 120 câu hỏi có nhãn intent ở `ml/chat_eval/questions.csv`:
- **Trước sửa:** 115/120 = 95,8%.
- **Sau sửa:** 120/120 = 100% trên cùng tập (in-sample). Không được gọi đây là độ chính xác trên tình huống chưa gặp.
- Chỉ đánh giá **intent routing**; chưa có bộ kiểm tra độc lập đáp án SQL, chưa gọi Ollama thật hoặc đánh giá tốc độ/thực tế.
- Không đo prompt-injection end-to-end với user permissions; vẫn cần kiểm thử bảo mật.

## Điều kiện sử dụng mô hình với dữ liệu thật
1. Có lịch sử bán, nhập, tồn và thiếu hàng (out-of-stock), tối thiểu đủ nhiều kỳ thời gian và SKU có lượng giao dịch hữu ích.
2. Tách dữ liệu theo thời gian, có test độc lập chưa được dùng để điều chỉnh mô hình.
3. Báo MAE/RMSE/WAPE và độ ổn định theo nhóm SKU; nếu không tốt hơn baseline thì không triển khai.
4. Không dùng dữ liệu mô phỏng làm minh chứng hiệu quả kinh doanh.
5. Sẵn sàng rollback sang dự báo baseline nếu drift hoặc WAPE tăng.
