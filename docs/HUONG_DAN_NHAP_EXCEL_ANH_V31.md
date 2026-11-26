# TECHSTORE MANAGER V3.1 — NHẬP NHANH EXCEL / CSV / ZIP + ẢNH

## Mục tiêu
- **Một file ZIP là nhanh nhất:** chứa đúng một `SAN_PHAM.xlsx` hoặc `SAN_PHAM.csv` và thư mục `images/` có ảnh JPG/PNG đúng mã sản phẩm.
- Có thể chọn **Excel đơn lẻ** nếu bên cạnh Excel có thư mục `images/`.
- Có thể chọn **CSV UTF-8** (UTF-8 BOM cũng hỗ trợ); tiêu đề phải giữ đúng mẫu.
- Không cần cài Microsoft Excel để đọc `.xlsx`; trình đọc OOXML tích hợp trong Java 21.

## Các bước thao tác trên giao diện
1. Backup CSDL trước khi nhập. Cài và chạy SQL Server, kiểm tra nút quản lý sản phẩm có dữ liệu.
2. Trang **Sản phẩm** → **Tải mẫu Excel** để lưu file mẫu (cũng có ở thư mục `templates/`).
3. Trong sheet `SAN_PHAM`, từ dòng 2 điền **mỗi SKU một dòng**. Sheet `VI_DU` chỉ giải thích, **không nhập**.
4. Chuẩn bị `images/LT001.jpg`, `images/LT001_2.png`, `images/RAM001.jpg`... (ảnh thật, đúng phiên bản và được phép sử dụng). Không nhúng ảnh nổi vào các ô Excel.
5. Nếu muốn **chỉ chọn một file**: nén `SAN_PHAM.xlsx` và thư mục `images/` thành ZIP. Không để nhiều file Excel trong một ZIP.
6. Trang **Sản phẩm** → **Nhập Excel + ảnh** → chọn file `.xlsx`, `.csv` hoặc `.zip`.
7. Xem trước mã mới, mã đã có, số ảnh tìm được, lỗi nhà cung cấp và thiếu ảnh khai báo. Khi còn lỗi thì không cho nhập.
8. Mặc định mã đã có **không bị thay đổi**. Chỉ bật tùy chọn cập nhật khi thực sự muốn sửa thông tin/giá (không sửa `TonDau`).
9. Nhấn **Xác nhận nhập**. Dữ liệu SQL được ghi trong một transaction. Ảnh được sao chép sau SQL commit; lỗi ảnh được báo riêng, không giả vờ rollback SQL.
10. Nhấn **Làm mới**, kiểm tra sản phẩm và ảnh. Đối chiếu bằng SQL Server Management Studio.

## Cấu trúc 1 ZIP
```
TECHSTORE_NHAP_SAN_PHAM.zip
├── SAN_PHAM.xlsx
└── images/
    ├── LT001.jpg
    ├── LT001_2.jpg
    ├── RAM001.jpg
    └── SSD001.png
```
- Các ảnh có thể không đầy đủ; ảnh trống hiển thị placeholder.
- Ảnh chính `SKU.jpg`/`SKU.png`/`SKU.jpeg`; ảnh phụ `SKU_2` đến `SKU_9`. Không đặt ảnh sai SKU, kể cả khi tên file hợp lệ.
- Nếu ảnh đã có trên máy thì sẽ **không ghi đè**. Có sidecar `.origin.txt` để ghi nguồn là ảnh nhập thủ công, **chưa xác minh quyền/model**.

## Các cột Excel
| Cột | Mô tả | Bắt buộc |
|---|---|---|
| MaSP | SKU viết HOA, tối đa 20 ký tự A-Z, 0-9, `_`, `-` | Có |
| TenSanPham | Tên model tối đa 220 ký tự | Có |
| DanhMuc | Danh mục; phần mềm tạo mục mới khi cần | Có |
| ThuongHieu | Hãng; phần mềm tạo hãng mới khi cần | Có |
| MaNCC | Nếu nhập, mã này phải tồn tại trong bảng NCC | Không |
| GiaNhap, GiaBan | Số nguyên VND >= 0 | Có |
| TonDau | Tổng nguồn hàng ban đầu, số nguyên không âm | Có |
| BaoHanhThang | Số nguyên 0–120 | Có |
| MoTa | Tối đa 1.200 ký tự | Không |
| TrangNguon | URL HTTPS tham chiếu model thực | Không |
| HinhAnhURL | URL HTTPS tham chiếu; **không tự tải ảnh** | Không |
| DangKinhDoanh | 1 hoặc 0 | Có |
| LoaiDuLieu | DEMO hoặc THUC_TE (chỉ tự đánh dấu thật khi đúng thực tế) | Có |
| AnhChinh | Tên file ảnh chính đúng SKU; nếu khai báo phải có file | Không |
| AnhPhu | Danh sách `SKU_2.jpg;SKU_3.jpg`; nếu khai báo phải có đủ file | Không |

## An toàn dữ liệu
- Bộ nhập không chạy `DROP`/`DELETE`; không ghi đè ảnh cũ, không tải ảnh tự động từ URL bất kỳ.
- `UPDATE` sản phẩm không thay đổi `TonDau`, không thay đổi lịch sử bán/nhập.
- Nếu lỗi khi ghi SQL, `ROLLBACK` toàn bộ đợt ghi sản phẩm và danh mục/thương hiệu mới. Ảnh bắt đầu nhập **sau khi** SQL đã lưu.
- Khi có xung đột với mã đã tồn tại: mặc định `SKIP` thay vì ghi đè.
- `LoaiDuLieu=THUC_TE` là thông tin do người dùng tự khai báo, **không phải xác minh** nguồn model hay giá.
- Giới hạn 3.000 sản phẩm mỗi file, ZIP tối đa 120 MB dữ liệu giải nén; JPG/PNG mỗi ảnh tối đa 14 MB.

## Kiểm thử V3.1
`java -Djava.awt.headless=true -cp build/v31-classes vn.techstore.ProductBatchImportSelfTest docs/test-fixture-import.xlsx`
Bộ kiểm thử ngoại tuyến kiểm tra XLSX, CSV UTF-8 BOM, lỗi SKU trùng, tên ảnh sai SKU, ZIP, ghép ảnh, không ghi đè và chặn đường dẫn không an toàn. **Chưa thể xác nhận JDBC/SQL/Windows khi không có môi trường đó.**
