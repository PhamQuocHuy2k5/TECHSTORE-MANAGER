# ARCHITECTURE_V4 — Kiến trúc triển khai hiện tại và phần mới

```text
[JAVA DESKTOP / Java 21 + Swing + FlatLaf optional]
  ├─ [UI Main]: Dashboard / Products / Orders / Inventory / Reports / Copilot
  │     └─ [Kiểm định mô hình V4] --read-only--> ml/results/metrics.csv
  ├─ [DAO/Db]: JDBC/PreparedStatement (nghiệp vụ SQL cố định)
  │     └─ SQL Server Express (KHÔNG có trong môi trường kiểm thử này)
  ├─ [BusinessCopilot]: rule intent → trusted SQL → optional Ollama Qwen local
  │     └─ Không cấp quyền thực thi SQL tự do cho LLM
  └─ [AI Lite V3.2–V3.6]: WMA, ABC/XYZ, hàng bán chậm, marketing hỗ trợ duyệt

[PYTHON ML EVALUATION LAB V4 / chạy riêng theo yêu cầu]
  SQL SEED DEMO hoặc CSV không PII
    → validate provenance
    → lấp ngày không bán (mỗi SKU)
    → tạo lag quá khứ (1,7), rolling (7,28)
    → chia chronological train / validation / test
    → baseline vs RandomForestRegressor
    → metrics + plot + trial model
    → KHÔNG tự động deploy dự báo vào quy trình đặt hàng
```

## Giới hạn đã biết
- Source hiện tại chưa tách triệt để Main 120kB thành nhiều view/controller độc lập, refactor lớn có rủi ro regression.
- Chiều sâu dữ liệu thấp: không có stock movement ledger, không có dữ liệu chi phí chiến dịch được kiểm chứng.
- Không nối Python API vào Java mỗi khi mở ứng dụng; bản V4 chỉ có nghiên cứu, huấn luyện/đánh giá batch có tái lập.
- Lưu joblib mang tính thử nghiệm. Không tải lại file model từ người không tin cậy vì pickle/joblib không an toàn với nguồn lạ.
