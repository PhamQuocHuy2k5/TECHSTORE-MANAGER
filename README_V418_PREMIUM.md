# TECHSTORE MANAGER V4.1.8 — PREMIUM CATALOG PREVIEW

## Đã triển khai
- Thêm màn hình **Bộ sưu tập ảnh** trong `Sản phẩm`, bố cục 4 cột responsive theo kích thước cửa sổ, ảnh lớn, tên sản phẩm, SKU, thương hiệu, giá và trạng thái nguồn ảnh.
- Cải thiện khoảng cách nút, thanh cuộn và chiều cao dòng của bảng sản phẩm; giữ nguyên Java Swing + FlatLaf + SQL.
- Giữ nguyên toàn bộ logic bán hàng, tồn kho, AI và database. **Không chạy migration**, không ghi đè cấu hình SQL.
- Đóng gói dữ liệu tham chiếu 28 mẫu từ V4.1.5 và file `catalog/KIEM_DUYET_ANH_THEO_SKU.csv` (128 SKU ứng viên: 28 từ catalog mới + 100 từ danh mục cũ CHƯA kiểm duyệt) để kiểm soát tải/duyệt ảnh quy mô lớn.
- `04_KIEM_TRA_ANH.bat`: kiểm tra từng SKU đã có ảnh chính và ảnh phụ hay chưa, không ghi gì vào SQL.

## Ảnh thật
Gói này KHÔNG tuyên bố có 28 ảnh thực: các trang hãng có thể hạn chế bản quyền và môi trường đóng gói không tải được ảnh gốc. Trong V4.1.7 đã có 4 ảnh Commons có hồ sơ tác giả/giấy phép làm nguồn ứng viên, chỉ tải bằng script trên máy bạn nếu ảnh vẫn tồn tại và đạt xác minh model. Mục tiêu tiếp theo là 28/28, sau đó 100/100 với >= 2 ảnh/SKU, nhưng chỉ tính là hoàn thành khi thực tế có tệp đã duyệt.

**Đừng xóa nhãn DEMO bằng cách đổi chữ:** dữ liệu đơn hàng mẫu vẫn là dữ liệu giả lập. Sản phẩm chưa có giá/ảnh được duyệt không được đưa vào báo cáo giao dịch thực tế.

## Cài trên Windows (đang chạy V4.1.5)
1. Sao lưu thư mục `C:\Users\Admin\TECHSTORE_MANAGER_V415` và database `TechStoreManagerDemo` trước khi thay đổi.
2. Giải nén mã nguồn V4.1.8 tại đường dẫn không dấu, **không đè `config.properties`** (ZIP không chứa config).
3. Sao chép file `config.properties` và thư mục `native` từ bản V4.1.5 đang chạy sang gói V4.1.8; kiểm tra `db.port=51433` nếu SQL Server của bạn đang dùng cổng đó.
4. Ở thư mục V4.1.8, chạy `mvn -DskipTests package` sau đó chạy `java -Djava.library.path=native -jar target/techstore-manager-4.1.1-ui-review.jar`.
5. Vào **Sản phẩm → Bộ sưu tập ảnh**. Ảnh thật chỉ hiển thị sau khi có đúng tên `assets/products/SKU.jpg`, `SKU_2.jpg` v.v.
6. Không chạy `00_BAT_DAU.bat` nếu bản V4.1.5 của bạn đã chạy tốt — script cũ có thể ghi lại cấu hình JDBC.

## Kiểm thử
Java 21 `javac` offline PASS. Chưa thử Windows + SQL trên máy bạn. Các kết quả cấu hình và nút hình ảnh cần nghiệm thu trên bản chạy Windows.
