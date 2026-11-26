# TECHSTORE MANAGER V2.2 — Nhập ảnh hàng loạt theo mã sản phẩm

## Hai cách nhập nhanh

### Cách 1 — Trong phần mềm (khuyến nghị)
1. Mở TECHSTORE MANAGER V2.2 đã được cấu hình và chạy cùng SQL Server.
2. Chọn **Sản phẩm → Nhập ảnh loạt**.
3. Chọn thư mục bất kỳ có hình JPG, JPEG, PNG được phép sử dụng, đã được kiểm tra đúng mã model.
4. Ứng dụng đọc mã sản phẩm thực tế từ bảng `DemoProducts` trên SQL Server.
5. Chỉ những ảnh trùng đúng mã SKU được nhập vào `assets/products/` và hiện thumbnail trong bảng; nút **Xem ảnh** có xem ảnh chính cùng ảnh phụ.
6. Nếu một SKU không có trong SQL Server, file ảnh bị bỏ qua, được báo tên và lý do. Ảnh hiện có không bị ghi đè.

### Cách 2 — Không mở ứng dụng, chỉ cần một lần nhấp
1. Chép ảnh vào `bulk_inbox/`.
2. Đúp chuột `NHAP_ANH_HANG_LOAT.bat` (yêu cầu JDK 21).
3. Tool tra cứu **danh sách 12 SKU demo** tại `docs/SKU_LIST.txt`, nhập ảnh đúng mã vào `assets/products/`.
4. Sau đó mở TECHSTORE MANAGER và xem ảnh.

**Lưu ý:** BAT hoạt động offline và chỉ đối chiếu SKU trong `docs/SKU_LIST.txt`. Đối với các mã sản phẩm mới thêm vào SQL Server, nên dùng **Cách 1** (lấy mã từ CSDL thật), hoặc cập nhật danh sách file trước khi chạy BAT.

### Quy tắc đặt tên
- `LT001.jpg`: ảnh chính cho sản phẩm `LT001`.
- `LT001_1.png`: cũng là ảnh chính (không nhập đồng thời với `LT001.jpg` vì trùng vị trí).
- `LT001_2.jpg`, `LT001_3.png`: ảnh bổ sung (hỗ trợ tối đa 9 vị trí trong bản này).
- Không tự đổi tên ảnh dựa vào tên gần giống, không gán ảnh của model khác, không tự đoán SKU.
- Ảnh được thu nhỏ cạnh dài tối đa 1200 pixel và chuẩn hóa JPG.
- Dữ liệu ảnh được lưu **trên ổ đĩa**, không sửa cột SQL, không lưu BLOB trong SQL Server.
- Không chấp nhận file rỗng, ảnh hỏng, ảnh quá nhỏ, sai định dạng, hoặc file >14 MB.

### Tải nhanh 4 ảnh đã có nguồn Creative Commons
- Đúp chuột `DOWNLOAD_REAL_IMAGES.bat`, hoặc từ màn hình Sản phẩm bấm **Tải ảnh CC**.
- Chỉ có 4 nguồn ảnh có hồ sơ hiện hữu trong `docs/PRODUCT_IMAGE_SOURCES.csv`: MOU001, MOU005, MOU006, MOU008.
- 8 model khác chưa có ảnh và giấy phép được xác minh: KHÔNG coi là hoàn thành.
- Trình tải cần Internet; không được khẳng định ảnh có sẵn trong ZIP.

### Ghi nguồn và quyền sử dụng
- Ảnh nhập thủ công được đánh dấu **chưa xác minh nguồn/model/giấy phép** tại `assets/products/<mã>.jpg.origin.txt`.
- Phải tra cứu thông tin model, xuất xứ và điều kiện cấp phép trước khi sử dụng trong phần mềm/báo cáo hoặc phân phối ZIP chứa ảnh.
- Không tự coi ảnh chụp từ website bán hàng hoặc Google Images là ảnh cho phép tái phân phối.
- File `docs/IMAGE_MATCHING_GUIDE.csv` cho biết tên file chính/phụ và trang sản phẩm tham khảo, không phải bằng chứng quyền sử dụng ảnh.
- Ảnh lấy về bằng tính năng Creative Commons có sidecar riêng (tác giả, giấy phép, URL nguồn).

### Kiểm thử nhanh
```
scripts\TEST_BULK_IMAGES.bat
```
Kiểm thử Java offline kiểm tra mã khớp, nhiều ảnh, ảnh hỏng, mã lạ, ảnh trùng, không ghi đè, nhãn nguồn. Chưa thay thế kiểm thử GUI/SQL Server trên Windows.
