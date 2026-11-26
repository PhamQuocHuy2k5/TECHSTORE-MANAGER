# BÁO CÁO ĐÁNH GIÁ GIẢNG VIÊN JAVA VÀ NGHIÊN CỨU UI/UX

**Đề tài:** TECHSTORE MANAGER — Java Desktop (V4.1, nhánh V4.1.1 UI Review).  
**Ngày kiểm tra:** 22/11/2026.  
**Căn cứ:** trực tiếp đọc ZIP V4.1, `pom.xml`, mã Java, SQL, hồ sơ kiểm thử và ảnh chạy thử; đối chiếu tài liệu chính thức Odoo, ERPNext, FlatLaf.  
**Phạm vi bằng chứng:** Linux, Java 21, `javac`, các bài kiểm tra offline và screenshot Java Swing bằng dữ liệu dựng sẵn. **Không** kết nối SQL Server Windows hoặc Ollama thật.

## 1. Nhận xét dưới góc nhìn giảng viên

**Phù hợp đề tài:** Có. Hệ thống đúng bản chất Java Desktop, dùng Swing, Maven, JDBC, có lược đồ SQL Server, CRUD cơ bản và nhiều phân hệ mở rộng. Trọng tâm môn Kỹ năng nghề nghiệp vẫn là khởi động được, kết nối được CSDL và chứng minh Thêm/Sửa/Xóa/Xem bằng dữ liệu thật.

**Điểm tích cực có chứng cứ trong source:**

- Cấu hình Maven Java 21, FlatLaf, JDBC; mã nguồn Java đã biên dịch bằng `javac`.
- Quy trình tải dữ liệu màn hình sử dụng `SwingWorker` và bỏ kết quả truy vấn cũ khi chuyển trang (`Main.java:showPage`) — tránh cập nhật nhầm giao diện.
- Truy vấn dữ liệu dùng `PreparedStatement`; `SalesService` áp dụng transaction và khóa bản ghi SKU để hạn chế bán vượt tồn.
- Bổ sung nhật ký kho và script đối chiếu đọc; SQL script có bài thử rollback để **chạy trên bản sao**.
- Có báo cáo đa kỳ, AI-lite và thống kê tồn kho, có phân biệt dữ liệu DEMO với dữ liệu chưa xác minh.

**Những tồn tại có thể ảnh hưởng điểm bảo vệ:**

| Mã | Mức | Phát hiện từ mã nguồn / tài liệu | Tác động | Hành động khuyến nghị |
|---|---|---|---|---|
| GV-01 | P0 | Chưa có log chạy Java CRUD cùng SQL Server trên Windows (`docs/TEST_REPORT_V41.md`) | Chưa chứng minh tiêu chí cốt lõi | Chạy 10 thao tác CRUD, chụp GUI và câu SELECT SSMS trước/sau |
| GV-02 | P0 | Script `09-v41-inventory-ledger.sql` chưa chạy thật trong SQL Server | Nhật ký kho chỉ qua kiểm tra tĩnh | Backup → chạy migration trên bản sao → `10` đối chiếu → `11` rollback |
| GV-03 | P1 | `Main.java` đã vượt 1.400 dòng, chứa nhiều UI và câu SQL | Khó bảo trì, khó giải thích phân lớp | Tách `DashboardPanel`, `ProductsPanel`, `InventoryPanel`, `DashboardDao`, `ReportService` **từng bước** |
| GV-04 | P1 | `SalesService.sell()` gán cố định `IsSynthetic=1` | Đơn bán người dùng nhập vẫn mang nhãn mô phỏng | Thiết kế môi trường DEMO/REAL có quyền kiểm soát và giao dịch thử riêng |
| GV-05 | P1 | Mô hình ML thử nghiệm WAPE test khoảng 203% (hồ sơ V4.0) | Không đủ tin cậy để tự đặt hàng | Giữ chế độ thử nghiệm, đánh giá theo thời gian, baseline và từng SKU |
| GV-06 | P1 | Ảnh sản phẩm thực tế trong gói chưa phủ đủ | Danh mục quản lý thiếu trực quan | Ảnh đúng SKU/model + bản quyền + xem trước, không dùng ảnh AI giả |
| GV-07 | P1 | Ảnh sau SQL COMMIT có thể lỗi giữa chừng (AUDIT V4.1) | Sai lệch DB và ảnh | Staging thư mục → validate → transaction/move + rollback/compensation |
| GV-08 | P1 | Chưa có RBAC theo người dùng, nhật ký chỉ biết SQL principal | Chưa truy trách nhiệm người sửa/xóa | Admin/nhân viên, audit actor, thực hiện hành vi có quyền |
| GV-09 | P2 | `JTable` kéo ngang với nhiều cột, menu 17 mục phải cuộn | Trải nghiệm khi chiếu màn hình 1366×768 còn nặng | Menu theo nhóm, các cột quan trọng nằm đầu, ẩn/hiện cột và xem chi tiết |
| GV-10 | P2 | Dữ liệu DEMO và thị trường thật dễ bị hiểu nhầm nếu bỏ nhãn | Thuyết trình sai kết quả nghiên cứu | Mỗi chart/KPI ghi rõ nguồn, kỳ, đơn vị và trạng thái |

**Kết luận chấm bài:** Chưa thể xác định điểm cuối kỳ vì điều kiện Windows/SQL Server/CRUD chưa nghiệm thu. Phần mã nguồn có tiềm năng tốt, nhưng thêm tính năng mới trước khi chứng minh các chức năng cốt lõi sẽ làm tăng rủi ro. Không dùng tỷ lệ PASS offline như bằng chứng tích hợp.

## 2. Nghiên cứu giao diện thực tế

| Tham khảo | Nội dung đáng học | Cách áp dụng vào TECHSTORE |
|---|---|---|
| **ERPNext – Stock dashboard** (https://frappe.io/erpnext) | KPI tồn kho, phân bố giá trị theo kho, không ép quá nhiều chỉ số chung một chỗ | Dashboard chỉ KPI ra quyết định, từng phân hệ có màn hình chuyên biệt |
| **ERPNext – Stock Ledger** (https://docs.frappe.io/erpnext/stock-ledger) | Truy nguyên mọi biến động tồn có chứng từ | Bảng `Nhật ký & đối chiếu`: thời gian, SKU, nguyên nhân, chứng từ, tăng/giảm, số dư |
| **Odoo – Replenishment report** (https://www.odoo.com/documentation/master/applications/inventory_and_mrp/inventory/warehouses_storage/replenishment/report.html) | On hand, dự kiến, nhu cầu, lead time, lượng đặt | Màn hình nhập hàng đề xuất: tồn, tốc độ bán, ngày giao hàng, mức an toàn, lý do đề xuất |
| **FlatLaf – Customizing** (https://www.formdev.com/flatlaf/customizing/) | Component theme, bo góc, tương phản focus và độ cao | Dùng nhất quán cho bảng, form, nút, keyboard focus và HiDPI |
| **FlatLaf – JTable** (https://www.formdev.com/flatlaf/components/table/) | Dòng bảng, header, lưới, khoảng cách | Bảng cao 38–44 px, cột số căn phải, SKU rõ, có phân nhóm action |

**Nguyên tắc thiết kế đề xuất:** 'Ứng dụng bán lẻ thật', không phải poster hoặc landing page. Dùng trắng ngà/xám lạnh cho vùng nội dung, navy cho điều hướng, xanh dương cho thao tác chính, xanh lá chỉ cho kết quả tích cực, cam cho cảnh báo và đỏ chỉ cho thao tác nguy hiểm. Hạn chế gradient nặng, icon lộn xộn và biểu đồ không rõ đơn vị.

## 3. Nâng cấp giao diện đã thực hiện ở nhánh V4.1.1 UI Review

**Thay đổi mã nguồn thật trong `src/main/java/vn/techstore/Main.java`:**

1. Gom 17 menu thành ba nhóm: Bảng điều hành; Vận hành cửa hàng; Phân tích & hỗ trợ AI.
2. Thêm ba lối tắt có thao tác thật đến trang Sản phẩm, Kho PRO và Trợ lý.
3. Chuyển trạng thái SQL và nhắc provenance xuống thanh chân trang, giảm chen chúc tiêu đề.
4. Gắn các phím `Ctrl+1` → Tổng quan, `Ctrl+2` → Sản phẩm, `Ctrl+3` → Tồn kho, `Ctrl+4` → Báo cáo, `Ctrl+5` → Trợ lý; key binding nằm trên cửa sổ, tránh giữ callback global sau đóng.
5. Giảm độ dài tiền trên KPI bằng triệu/tỷ đồng để không tràn ở 1366×768; số chính xác vẫn có trong tooltip và bảng chi tiết.
6. **Sửa lỗi dễ gây hiểu nhầm trên biểu đồ:** tháng không có bản ghi không còn được nối đột ngột xuống 0. Khoảng trống là khoảng chưa có dòng dữ liệu, không tự coi là doanh thu bằng 0.
7. Nổi bật nhãn `DỮ LIỆU DEMO`, tránh nhầm là số liệu thương mại.

**Ảnh chụp là từ code Java Swing đã chạy** với fixture dựng sẵn, có nhãn thử nghiệm; không phải ảnh AI và không chứng minh đã chạy SQL Server:
- `docs/evidence/ui_review/dashboard_1366x768.png` — đúng kích thước laptop phổ biến.
- `docs/evidence/ui_review/dashboard_1440x900.png` — màn hình lớn.
- `docs/evidence/ui_review/stock_ledger_1450x900.png` — đối chiếu kho.

**Giới hạn của nhánh:** Đây là lần nâng cấp bố cục và trải nghiệm, không phải viết lại toàn bộ UI; chưa hoàn thiện login, đa kho, thanh toán, đổi trả hoặc tác vụ Windows. Không thay thế phiên bản V4.1 bạn đang chạy nếu chưa kiểm thử tích hợp.

## 4. Kết quả kiểm tra mới

- Java 21: `javac -encoding UTF-8 ...` **PASS** (mã UI mới).
- Screenshot Swing qua `xvfb-run` trên Linux, kích thước **1366×768** và **1440×900**: **PASS ở mức render**.
- Chạy lại `scripts/TEST_OFFLINE.sh`, `TEST_V3.sh`, `TEST_IMPORT_V31.sh`, `TEST_V32.sh`, `TEST_V33.sh`, `TEST_V34.sh`, `TEST_V35.sh`, `TEST_V36.sh`, `TEST_V40.sh`, `TEST_V41.sh`: **tất cả trả exit code 0** (test offline).
- SQL Server Express / SSMS / Windows 11 / Maven package / Ollama thật: **BLOCKED – chưa chạy trong môi trường kiểm tra**.

## 5. Ma trận nghiệm thu trước khi trình bày cô Trinh

| Yêu cầu | Bằng chứng phải có | Tình trạng hiện tại |
|---|---|---|
| NetBeans mở dự án Maven | Screenshot NetBeans và log `mvn clean test package` | BLOCKED |
| Kết nối SQL | GUI báo kết nối, SSMS `SELECT DB_NAME()` | BLOCKED |
| Thêm/Sửa/Xóa/Xem | Bốn thao tác GUI + trước/sau trong SSMS | BLOCKED |
| Transaction bán và nhập | Tồn trước/sau, test lỗi rollback | BLOCKED |
| Nhật ký kho | Script 10 đối chiếu chênh lệch bằng 0 | BLOCKED |
| Hình sản phẩm | đúng model, giấy phép, thumbnail + ảnh lớn | CHƯA ĐỦ |
| AI Copilot | 10 câu hỏi với SQL nguồn và log Ollama | BLOCKED |
| ML | baseline/validation/test/báo cáo sai số trung thực | Đã có nghiên cứu DEMO, chưa dùng ra quyết định |
| UI 1366×768 | Không cắt thao tác chính, bảng cuộn, filter dùng được | PASS render; chưa thử bằng người dùng thật |

## 6. Các câu hỏi phản biện quan trọng

- Khi xóa một sản phẩm đã xuất hóa đơn thì điều gì xảy ra? Cơ sở dữ liệu đảm bảo như thế nào?
- Làm sao kiểm chứng số doanh thu trên Dashboard khớp với SQL Server?
- Nếu tạo đơn bán thất bại ở dòng thứ hai, tồn kho và hóa đơn có bị ghi một nửa không?
- `IsSynthetic` là gì? Vì sao không được dùng giao dịch DEMO làm doanh thu thật?
- Những dữ liệu nào Qwen được đọc? Có thể tự sửa giá và nhập kho không?
- Vì sao mô hình Random Forest chưa được đưa vào đặt hàng tự động khi WAPE cao?
- Khi không có Internet, SQL Server hoặc Ollama, người dùng nhận thông báo gì?
- Tại sao dùng SwingWorker? Nếu truy vấn mất 20 giây thì giao diện có bị đơ không?
- Ảnh sản phẩm nhập bằng SKU có đảm bảo ảnh đúng model không? Có bằng chứng nào?
- Việc cuộn bảng trên màn hình 1366×768 có dễ sử dụng không?

## 7. Kiến nghị thực hiện theo thứ tự

**GATE 1 – Chạy thực tế (P0):** SQL Server + CRUD + rollback + báo cáo khớp SQL.  
**GATE 2 – Giao diện dùng được (P1):** kiểm thử trên Windows 1366×768, nâng form nhập, trạng thái tải, phân nhóm menu.  
**GATE 3 – Dữ liệu thật (P1):** ảnh đúng model/giấy phép, kiểm soát sản phẩm không có giá, tách DEMO/REAL.  
**GATE 4 – AI có chứng cứ (P1):** kiểm thử câu hỏi độc lập, đánh giá mô hình có baseline, không tự quyết định giao dịch.  
**GATE 5 – Bảo vệ (P1):** ảnh chụp GUI thật, báo cáo DNC 30–40 trang và kịch bản demo.

**Nhận xét giảng viên:** Nâng cấp có định hướng tốt, nhưng chưa có bằng chứng nghiệm thu đầy đủ. Muốn đạt điểm cao, trình bày một hệ thống thực sự chạy và giải thích được dữ liệu có sức thuyết phục hơn nhiều tính năng mới chưa qua kiểm thử.
