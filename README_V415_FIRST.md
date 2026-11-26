# TECHSTORE MANAGER V4.1.5 — WEB PRODUCT CATALOG RESEARCH

**Không sửa/chạy lại SQL bootstrap khi database hiện tại đang lỗi migration 05.**

- `00_TAO_DANH_MUC_SAN_PHAM.bat`: chuẩn bị CSV tham chiếu 28 model không cần internet; nguồn đã được tra cứu web.
- `01_THU_THAP_THONG_TIN_ONLINE.bat`: thử quét JSON-LD từ 28 URL chính hãng trên máy có Internet, tôn trọng robots.txt. Kết quả online phụ thuộc từng website.
- `tools/web_catalog/TECHSTORE_WEB_CATALOG_KIEM_DUYET.xlsx`: file Excel với các tab `SAN_PHAM`, `NGUON_WEB`, `100_CAN_KIEM_DUYET`, `TONG_QUAN`.
- `tools/web_catalog/output/SAN_PHAM.csv`: file nhập tương thích màn hình Sản phẩm → Nhập Excel + ảnh; tất cả sản phẩm chờ duyệt, không có giá thật.
- `tools/web_catalog/output/WEB_SOURCE_AUDIT.csv`: metadata trạng thái từng URL.
- `README_DU_LIEU_WEB_V415.md`: hướng dẫn chi tiết.
- `docs/WEB_CATALOG_V415_TEST_REPORT.md`: log/giới hạn xác minh.

Toàn bộ Java/Swing/FlatLaf/SQL Server và các scripts V4.1.4 được giữ nguyên. Bản V4.1.5 chỉ thêm dữ liệu và công cụ thu thập; không cam kết giải quyết các lỗi SQL còn tồn tại trên máy người dùng.
