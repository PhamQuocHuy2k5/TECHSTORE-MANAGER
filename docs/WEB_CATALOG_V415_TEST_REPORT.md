# TECHSTORE V4.1.5 — KẾT QUẢ KIỂM THỬ DỮ LIỆU WEB

- Ngày: 23/11/2026
- Mục tiêu: nâng cấp **catalog**; không thay đổi database SQL đang khởi tạo dở.
- 28 model/reference items; 10 danh mục, 13 thương hiệu, link nguồn nhà sản xuất / trang công bố chính thức.
- 100 item từ gói V3.1 chuyển sang danh sách **CẦN KIỂM DUYỆT**, không tự cộng vào gói SQL chuẩn.
- `python -m unittest discover ...`: **6/6 PASS** (chặn URL ngoài whitelist, demo flags, phát hiện SKU trùng, JSON-LD matching).
- `WebCatalogImportSelfTest`: **2/2 PASS** (đọc file CSV + workbook XLSX bởi chính bộ đọc Java ProductBatchImport).
- `scripts/TEST_IMPORT_V31.sh`: **14/14 PASS**, tính tương thích module nhập cũ.
- `scripts/TEST_V41.sh`: **24/24 PASS**, regression V4.1 ngoại tuyến.
- **Không có bằng chứng đã thu thập HTML trực tiếp từ trang hãng trong container** vì container không có kết nối Internet. URL và tên model đã được đối chiếu qua tìm kiếm web; file `OFFICIAL_PRODUCT_PAGES.csv` là danh mục nguồn tra cứu, không phải kết quả fetch HTML của script.
- Chưa có ảnh hợp pháp hoặc giá bán VND thực được đồng bộ; không có thí nghiệm bán hàng/SQL Server/JDBC/Windows trong lượt này.
- Giá nhập/bán, tồn kho, bảo hành ở mức 0 và `DangKinhDoanh=0`; dữ liệu mô tả **không chứng minh giá 0 là giá thị trường**.
- Giới hạn: sản phẩm `MODEL_FAMILY` hoặc `MODEL_VARIANT_CHECK` chưa xác nhận cấu hình/part number; cần duyệt trước khi kích hoạt.
