# TECHSTORE MANAGER V3.5 — AI Business Copilot (Ollama/Qwen Offline)

Phiên bản V3.5 nâng cấp nguyên dự án V3.4. **Không thay Java Swing/FlatLaf, SQL Server, báo cáo định kỳ, dashboard, nhập Excel/ảnh hay các chức năng quản lý.**

- Có Ollama + `qwen2.5:3b`: câu trả lời SQL kèm diễn giải AI cục bộ.
- Không có Ollama: tự chuyển chế độ SQL có kiểm soát; không tạo số liệu giả.
- Không cần train/fine-tune. Không có SQL động từ chatbot. Không tự sửa giá/tồn kho.
- Có kiểm tra Ollama trong GUI, chọn chế độ, ngữ cảnh câu hỏi kỳ trước, tài liệu nghiệp vụ cục bộ, giới hạn số liệu được phép diễn giải.
- **Hướng dẫn cài đặt và hạn chế:** `docs/HUONG_DAN_V35_OLLAMA_COPILOT.md`.
- **Thử V3.5:** `scripts/TEST_V35.bat` và `BUILD_AND_TEST.bat`.
- **Ảnh chạy thử Java Linux không SQL:** `docs/evidence/v35/copilot-ui-v35-linux-offline.png`.
- **Chưa xác minh end-to-end:** SQL Server, Ollama thật và Windows trên laptop của người dùng; không được coi đó là PASS.
