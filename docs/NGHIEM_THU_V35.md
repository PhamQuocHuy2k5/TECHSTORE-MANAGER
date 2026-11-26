# TECHSTORE MANAGER V3.5 — Kết quả kiểm tra 21/11/2026

## Những gì thực sự đã chạy
- `javac` toàn bộ Java 21: PASS.
- `scripts/TEST_V35.sh`: 27/27 assertions PASS, có HTTP Ollama GIẢ LẬP chỉ trên 127.0.0.1, không gọi model thật.
- Các bộ kiểm tra ngoại tuyến cũ: `TEST_OFFLINE` 19, `TEST_IMPORT_V31` 14, `TEST_V32` 26, `TEST_V33` 37, `TEST_V34` 21: PASS.
- `TEST_IMAGES`, `TEST_BULK_IMAGES`, `TEST_V3`: PASS (có kiểm tra tĩnh số liệu DEMO; không phải chạy SQL Server).
- Screenshot Swing qua xvfb/LINUX ảo: `docs/evidence/v35/copilot-ui-v35-linux-offline.png` — PASS UI launch, chưa kiểm tra hành vi chat dùng SQL.

## Chưa thực hiện, không được gọi PASS
- Ollama service/model Qwen2.5:3b thực trên laptop Windows của người dùng: BLOCKED.
- Kết nối SQL Server và so sánh doanh thu, tồn kho qua SSMS: BLOCKED.
- Hiệu năng Qwen trên laptop 16GB RAM / GPU RTX 3050 và đo tốc độ phản hồi: BLOCKED.
- Build Maven & JUnit full: BLOCKED (máy kiểm tra hiện không có `mvn`).
- Windows GUI / Windows Task Scheduler: BLOCKED.
- Phân quyền sản xuất, tài khoản SQL chỉ đọc chuyên biệt, kiểm thử bảo mật tổng thể: CHƯA HOÀN THIỆN.

## Nguy cơ và biện pháp
- Trợ lý LLM có khả năng diễn giải sai dù có chỉ dẫn. Bằng chứng SQL luôn đi cùng kết quả; nội dung có con số mới bị từ chối; người quản lý phải kiểm tra khuyến nghị.
- SQL Server cũ có phần mô phỏng; phải tách riêng báo cáo DEMO. Dự báo nhập chưa có chuỗi dữ liệu thật đủ để khuyến nghị trên cửa hàng thật.
- `OllamaLocalClient` buộc 127.0.0.1, không nhận URL ngoài từ cấu hình; chỉ gửi dữ liệu kết quả tổng hợp, không gửi thông tin đăng nhập SQL.
- Cơ chế tra cứu hướng dẫn hiện là keyword retrieval từ tài liệu cục bộ, không phải embedding-based RAG.
- Model phải được cài hoặc pull **chủ động** trên laptop; script kiểm tra có hỏi trước khi tải.

## Chốt nghiệm thu
Trạng thái: **PASS offline; BLOCKED end-to-end Windows/SQL/Ollama**. Đây là bản phát triển V3.5, chưa phải bản đã hoàn tất mọi nghiệm thu môn học.
