# Release Notes — TECHSTORE MANAGER V4.0 RESEARCH / ML LAB

**Loại bản phát hành:** Development Preview, KHÔNG PHẢI FINAL.

## Đã thay đổi
- Nghiên cứu nguồn chính thức và ghi tài liệu.
- Giữ nguyên Java Swing/SQL Server thay vì chuyển sang web.
- Giao diện thêm trang kiểm định ML; có thẻ MAE/WAPE và biểu đồ thực từ Python.
- Python sklearn đào tạo RandomForest trên DEMO và so sánh Naive/Seasonal/Moving Average/WMA theo tách thời gian.
- 120 câu hỏi định tuyến Chatbox, cải thiện 5 trường hợp được nhận diện sai.
- Import Excel+ảnh tiền kiểm ảnh trước SQL, không gắn ảnh mới vào SKU đã bị bỏ qua.
- Thêm công cụ kiểm tra môi trường Windows và script SQL read-only diagnostics.
- Tài liệu báo cáo test/provenance/kiến trúc.

## Chưa hoàn thành
- SQL/CRUD/backup/restore trên laptop Windows.
- Maven build/test toàn bộ (Maven không cài trong môi trường thực hiện).
- Tích hợp dự báo mới trực tiếp vào tồn kho thật, multi-horizon 7/30/90 ngày.
- LLM tool calling/RAG full, fine-tuning Qwen, train trên dữ liệu kinh doanh thật.
- Stock movement ledger đầy đủ, ảnh thật đầy đủ bản quyền.
- Release Windows jpackage và báo cáo DNC đã cập nhật ảnh nghiệm thu mới.

Không thay nội dung báo cáo học phần hiện hành thành bằng chứng "đã nghiệm thu Windows".
