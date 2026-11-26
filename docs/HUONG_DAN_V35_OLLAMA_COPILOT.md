# TECHSTORE MANAGER V3.5 – AI Business Copilot cục bộ

## 1. Mục tiêu
Nâng cấp từ V3.4 để người quản lý đặt câu hỏi tiếng Việt, nhận **số liệu SQL Server chỉ đọc** và (khi có Ollama) nhận **diễn giải tiếng Việt bởi Qwen2.5 3B**. Không cần huấn luyện lại LLM, không dùng API trả phí, không có tác vụ sửa CSDL từ chat.

## 2. Cấu trúc kỹ thuật
```
Java Swing (Main.copilot)
       │
       ▼
BusinessCopilot (kiểm soát chế độ, ngữ cảnh, fallback)
       ├─ ManagerAssistant → SQL có tham số / truy vấn cố định → SQL Server
       ├─ BusinessKnowledge → tài liệu nghiệp vụ cục bộ (retrieval từ khóa)
       └─ OllamaLocalClient → http://127.0.0.1:11434/api/chat
                                  └─ Qwen2.5:3b (chỉ diễn giải)
```
Không cho mô hình sinh SQL, không expose mật khẩu hoặc thông tin cá nhân vào prompt. Chỉ cung cấp nội dung đã tổng hợp từ truy vấn theo phạm vi dữ liệu đã chọn; không cung cấp hồ sơ khách hàng.

## 3. Cài đặt trên Windows 11
1. Cài **JDK 21**, NetBeans/Maven và SQL Server theo README. Sử dụng database demo riêng và sao lưu trước khi chạy migration cũ. **V3.5 không cần migration mới** so với V3.4.
2. Nếu đã có Ollama, mở PowerShell và kiểm tra:
   ```powershell
   ollama --version
   ollama list
   ```
3. Nếu chưa có model `qwen2.5:3b`, chạy *theo ý muốn* `ollama pull qwen2.5:3b` (khoảng 1.9GB, yêu cầu Internet một lần). Hoặc dùng `KIEM_TRA_OLLAMA.bat` và xác nhận tải nếu cần.
4. Kiểm tra Ollama đang hoạt động. Trên Windows, Ollama thường chạy như ứng dụng; nếu không chạy, thử `ollama serve` trong cửa sổ PowerShell khác.
5. Sao chép `config.example.properties` → `config.properties`, điền SQL Server và các cấu hình AI:
   ```properties
   copilot.mode=auto
   ollama.model=qwen2.5:3b
   ollama.port=11434
   ollama.timeoutSeconds=50
   ```
6. Mở dự án Maven trong NetBeans, chạy `BUILD_AND_TEST.bat`, sau đó `RUN_APP.bat`. Vào **Trợ lý quản lý → Kiểm tra Ollama**, chọn **Tự động: Ollama → SQL**. Hỏi “Doanh thu tháng này?” hoặc “Tại sao doanh thu giảm?”

## 4. Ba chế độ
- **AUTO**: ưu tiên Ollama nội bộ nếu sẵn sàng; lỗi/tắt Ollama thì dùng kết quả SQL gốc.
- **SQL_ONLY**: chỉ trả lời bằng truy vấn được lập trình sẵn; không gọi LLM, nhanh và có thể demo offline.
- **OLLAMA_LOCAL**: thử diễn giải bằng Qwen; tự chuyển SQL khi lỗi để không mất dữ liệu truy vấn.

## 5. Phạm vi và giới hạn
- Trợ lý không hỗ trợ câu hỏi tùy ý ngoài intent nghiệp vụ hiện có. Nếu không nhận ra, hiển thị hướng dẫn rõ ràng.
- Câu hỏi “tháng trước?”, “tuần trước?” có thể tiếp tục câu hỏi doanh thu/top trước đó. Các câu hỏi phức tạp chưa được phân tích thành nhiều lệnh SQL mới.
- Dữ liệu DEMO phải ghi nhãn; dự báo nhập hàng từ InventoryAdvisor hiện dùng DEMO, do đó nếu chọn nguồn khác trợ lý không đưa ra khuyến nghị nhập.
- Trả lời Ollama chỉ là gợi ý; **số liệu SQL gốc luôn hiển thị nguyên văn**. Phần diễn giải có số chưa tồn tại trong chứng cứ sẽ bị loại bỏ. Mô hình vẫn có thể diễn giải sai định tính nên cần đối chiếu trước khi ra quyết định.
- Kiến thức nội bộ là truy xuất **theo từ khóa từ tài liệu**; **chưa triển khai vector embedding/RAG ngữ nghĩa hay fine-tuning**.
- Ollama chỉ nhận dữ liệu qua `127.0.0.1`, không dùng Internet để trả lời sau khi đã tải model. Model chạy CPU/GPU tùy môi trường; máy RAM khoảng 16GB nên ưu tiên 3B và đóng ứng dụng nặng nếu thiếu RAM.
- Việc tách dòng chảy dữ liệu không thay thế phân quyền cấp CSDL. Nếu hệ thống nhiều người dùng, phải cấp quyền SQL **chỉ đọc riêng cho Copilot** và hoàn thiện đăng nhập/phân quyền trước môi trường thực.

## 6. Bảo vệ đồ án – khuyến nghị demo
- Dùng CSDL DEMO với nguồn đã đánh dấu, chứng minh số liệu đối chiếu bằng SSMS.
- Thử chế độ SQL, rồi bật Ollama để thấy phần phân tích mềm dẻo.
- Tắt Ollama và hỏi lại: hệ thống vẫn trả số liệu truy vấn, không bịa.
- Hỏi ngoài phạm vi hoặc đề nghị tự sửa dữ liệu: không có công cụ thao tác ghi dữ liệu.
- Dùng **hình giao diện thật trên Windows và SQL Server thật** khi đưa vào báo cáo nghiệm thu; ảnh Linux ảo hiện tại chỉ chứng minh phần bố cục Swing.

## 7. Kiểm thử
- `scripts/TEST_V35.bat` gồm 27 phép kiểm tra độc lập: JSON, kết nối mô phỏng Ollama trên loopback, fallback, kiểm tra số mới, ngữ cảnh, không dùng dự báo DEMO cho dữ liệu khác.
- `BUILD_AND_TEST.bat` chạy các bộ kiểm tra cũ và mới, rồi Maven nếu đã cài.
- Chưa nghiệm thu end-to-end Ollama thật/SQL Server trên máy Windows của người dùng. Cần ghi log thực tế để chốt báo cáo.

## 8. Tài liệu chính thức
- Ollama API: https://docs.ollama.com/api
- Ollama Models: https://ollama.com/library/qwen2.5:3b
- Microsoft JDBC Driver: https://learn.microsoft.com/sql/connect/jdbc/microsoft-jdbc-driver-for-sql-server
