# TECHSTORE MANAGER V5.1 RC1 — BÀN GIAO MÃ NGUỒN / CHƯA NGHIỆM THU WINDOWS

**Ngày:** 25/11/2026  ·  **Công nghệ:** Java 21 + Swing/FlatLaf + Maven + SQL Server Express + Ollama tùy chọn.

## Những phần được sửa trong lần nâng cấp này

1. **Cô lập dữ liệu khởi tạo**: các màn vận hành chính thức chỉ lấy sản phẩm `IsDemo=0` và đơn hàng `IsSynthetic=0`; danh sách nguồn 128 SKU chưa xác minh xuất hiện riêng trong **Trung tâm nghiệm thu**, không giả là hàng đang bán. Giá/tồn gốc chưa kiểm kê thì vẫn phải xem là chưa xác minh. Khi nhập lại SKU đã có, chọn cập nhật và ghi rõ loại `THUC_TE` sau khi xác minh để đổi cờ từ dữ liệu khởi tạo; hệ thống không tự suy đoán nguồn gốc.
2. **Tồn kho**: tính tồn chính thức = tồn đầu của SKU hoạt động – số lượng từ đơn **vận hành** hoàn thành. Màn kiểm toán lịch sử tiếp tục được giữ để truy cứu dữ liệu cũ (không được cộng gộp với tồn vận hành).
3. **POS chặt chẽ**: chỉ chấp nhận SKU vận hành đang kinh doanh và khách hàng vận hành; khóa hàng/transaction `SERIALIZABLE`, rollback nếu không đủ tồn. Giỏ hàng cập nhật tổng tiền, xem ảnh theo SKU nếu đã có.
4. **Phiếu bán hàng**: `InvoiceHtml.java` xuất phiếu bán hàng HTML theo đơn SQL, in/Lưu PDF bằng trình duyệt, escape HTML, ngăn đường dẫn không an toàn. **Không phải hóa đơn thuế**.
5. **Ảnh sản phẩm**: `ProductImages` kiểm tra hồ sơ duyệt và mã SHA-256 trước khi gắn nhãn ảnh đã duyệt. Bộ script tải ứng viên 40 model và nhập ảnh có kiểm duyệt được giữ lại.
6. **Trung tâm nghiệm thu**: tab SKU trong SQL và **128 mẫu ứng viên tham khảo có nguồn**, kèm số lượng SKU chưa duyệt ảnh; truy cập nhanh URL nguồn model. Không tự nhập ứng viên vào bán hàng.
7. **Một lần nhấp khởi động**: `00_CHAY_TECHSTORE_V51.bat` gọi PowerShell launcher, nếu đường dẫn OneDrive/dấu sẽ dùng bản sao **C:\Users\Admin\TECHSTORE_MANAGER_V51_RC1_LOCAL**. Copy `config.properties` và DLL JDBC từ V4.1.5 đã chạy tốt khi cần; không reset DB, không overwrite V4.1.5.
8. **Kiểm thử**: `05_KIEM_THU_NGOAI_TUYEN.bat` chạy 20 kiểm thử offline mới; các bộ trước 24 + 14 + 6 test vẫn hoạt động trong môi trường Java 21.
9. **SQL audit đọc-only**: `database/12-production-audit-READ_ONLY.sql` đối chiếu nguồn, doanh thu, đơn hàng và tồn theo cờ vận hành, không CREATE/UPDATE/DELETE.

## Hướng dẫn chạy trên laptop

- Không xóa bản **`C:\Users\Admin\TECHSTORE_MANAGER_V415`**, sao lưu DB hiện có bằng SSMS trước khi ghi thêm.
- Giải nén ZIP vào một thư mục **mới**, nhấp **`00_CHAY_TECHSTORE_V51.bat`**. Cần Java 21 và Maven trong `PATH`, SQL Server instance cũ chạy, file DLL x64 của JDBC 12.8.1 đã có trong bản V415.
- Nếu thư mục `TECHSTORE_MANAGER_V51_RC1_LOCAL` đã tồn tại do lần chạy V5.1 trước, launcher cố ý không chép đè; kiểm tra bản cũ trước khi sử dụng để tránh chạy sai code.
- Chạy **`05_KIEM_THU_NGOAI_TUYEN.bat`** để lấy log bằng chứng kiểm thử, sau đó vào **Trung tâm nghiệm thu** để xem chênh lệch giữa SKU vận hành và ứng viên.
- Trên SSMS mở `database/12-production-audit-READ_ONLY.sql` và kiểm tra đúng CSDL đã backup. Không chạy các file seed/migration cũ.
- Để thêm SKU thực, dùng nhập Excel, giá và tồn cần được nhập từ nguồn kiểm toán/kiểm kê. Dòng nhập `THUC_TE` chỉ sử dụng cho dữ liệu đã thực sự xác minh; sau đó chấp thuận ảnh theo `03_DUYET_VA_NHAP_ANH.bat`.

## Chưa đủ để gọi FINAL

- **Không kèm sẵn ảnh thật đã duyệt (0)**: môi trường đóng gói không truy cập được máy chủ ảnh; nguồn hãng/Commons cần tải trên laptop, kiểm tra đúng model, giấy phép/quyền sử dụng. Không đưa ảnh minh họa AI thay thế ảnh sản phẩm thật.
- **128 dòng chỉ là ứng viên**. Không có 100 SKU đã kiểm duyệt, không có 250 ảnh thật, không có 100 giá bán/tồn kho xác thực.
- **Chưa chạy SQL Server trên laptop này từ môi trường tạo ZIP**, nên chưa kiểm thử toàn luồng Windows, CRUD/POS nhập kho thật và khởi động lại; phải chụp log/ảnh như `docs/RELEASE_EVIDENCE_MATRIX_V51.md`.
- AI chưa được kiểm định trên dữ liệu giao dịch thực tế; nếu thiếu dữ liệu hệ thống phải báo thiếu, không báo “dự báo chính xác”.
- Có thể cần điều chỉnh cấu hình nguồn ảnh và script khi trang hãng chặn tải tự động; không thể tự cấp quyền sử dụng ảnh từ nguồn có bản quyền.

## Phần mềm đã có trước khi nâng cấp

Java Swing/FlatLaf; SQL Server JDBC; CRUD sản phẩm/danh mục/hãng/khách/NCC; nhập Excel/ảnh, báo cáo Excel và lịch tự động; kho ABC/XYZ, AI tồn kho WMA, báo cáo phân kỳ, trợ lý Ollama tùy chọn, kiểm định mô hình, nhật ký kho. Các module cũ được bảo tồn, không có tuyên bố đã chạy end-to-end trong RC1.

**Đính kèm để viết báo cáo:** `docs/RELEASE_EVIDENCE_MATRIX_V51.md` và tài liệu Word `TECHSTORE_BO_SUNG_BAO_CAO_KNNN_V51.docx` được bàn giao riêng.
