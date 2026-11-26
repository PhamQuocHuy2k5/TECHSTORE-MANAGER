# AI_COPILOT_V4 — Guardrails & kiểm tra 120 câu hỏi

Hiện trạng: `ManagerAssistant` phân loại intent, gọi **SQL cố định**; `BusinessCopilot` có thể gửi bằng chứng đã truy vấn sang Ollama local để diễn giải. Không cho LLM tự tạo INSERT/UPDATE/DELETE/SQL tùy ý.

## Cải tiến V4
- Bộ 120 câu hỏi tiếng Việt dạng fixed CSV tại `ml/chat_eval/questions.csv` với 8 nhãn: REVENUE, TOP, INVENTORY, RESTOCK, MARKETING, AGE, PRODUCTS, REPORTS.
- `V40CopilotBenchmark` đo **độ đúng định tuyến intent**, không đánh giá câu trả lời số liệu.
- Trước sửa: 115/120 (95,8%). Sau sửa routing: 120/120 (100%) trên **cùng tập câu hỏi**.
- Đây **không phải chỉ số chất lượng LLM**. Kết quả có rủi ro overfitting vì tối ưu ngay theo bộ test đã biết.

## Vấn đề còn mở
- Phải xây dựng **tập câu hỏi blind test khác**, gồm các câu nhiều lượt, phủ định, câu hỏi giao thoa nhiều intent.
- Dữ liệu trả lời phải đối chiếu SQL; kiểm tra token số của LLM chưa đủ bảo đảm ngữ nghĩa hoặc quan hệ giữa các con số.
- Không có đo độ trễ/Ollama thật trong V4 này; test V3.5 dùng máy chủ HTTP giả lập.
- Không đăng nhập mới, không triển khai tự động đặt hàng, không thêm tính năng gây mất dữ liệu.

## Run benchmark
`bash scripts/TEST_CHAT_V40.sh` (Linux) hoặc `TEST_ALL_OFFLINE_V40.bat` trên máy đã cài JDK.
