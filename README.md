# THÔNG BÁO PHIÊN BẢN 5.6 – CUỘN TRANG + DỮ LIỆU DEMO 2026

**Đọc `README_V56_LAN_DAU_CHAY.txt` trước.** Chạy `00_CHAY_TECHSTORE_PREMIUM.bat`, vào **Tổng quan → KHỞI TẠO DEMO 2026 • 12 THÁNG**, xác nhận tạo dữ liệu. Nút tự nhập các SKU DEMO còn thiếu, tạo 443 đơn hàng mô phỏng từ 01–12/2026 và các chứng từ nhập hàng mô phỏng riêng, chuyển nguồn dashboard sang DEMO. Có biểu đồ và tồn kho DEMO; nguồn VẬN HÀNH vẫn độc lập. Mouse wheel và thanh cuộn hoạt động trên nội dung dài, sidebar cuộn riêng.

**Tất cả dữ liệu đều mô phỏng, không phải số liệu doanh nghiệp thật.** Ngày hiện tại 25/11/2026 nên 12/2026 là tương lai. File `templates/TECHSTORE_DEMO_2026_12_THANG_CO_DU_LIEU.xlsx` là bộ minh họa độc lập để thuyết trình, không được import như giao dịch thật hoặc coi là xuất từ SQL Server. Không thay thế bản sao lưu SQL và không reset dữ liệu.

> Chưa kiểm chứng trực tiếp SQL Server/Windows của người dùng. Java21 source compilation và kiểm thử offline đã PASS; Maven+SQL integration chỉ xác nhận sau khi chạy trên laptop.

---

# TECHSTORE MANAGER V5.4 — QUẢN LÝ KHO KHÔNG ẢNH

**Phiên bản sử dụng hiện tại:** V5.4. Giao diện quản lý sản phẩm được chuyển sang bảng tên/SKU/tồn/giá, không cần ảnh.

**Hướng dẫn chính:** [README_V54_WAREHOUSE_NO_IMAGES.md](README_V54_WAREHOUSE_NO_IMAGES.md) hoặc [BAT_DAU_TAI_DAY.txt](BAT_DAU_TAI_DAY.txt).

**Chạy:** `00_CHAY_TECHSTORE_PREMIUM.bat` — xây lại từ source V5.4, không chạy JAR cũ.

**Mẫu 128 sản phẩm không có cột ảnh:** `src/main/resources/templates/SAN_PHAM_128_KHONG_CAN_ANH.csv`.

**Quan trọng:** 128 SKU chỉ là mẫu DEMO tham khảo. Chưa kiểm chứng nhập/xuất SQL trên máy Windows của người dùng.

---

> **V5.3 (25/11/2026) — BẮT ĐẦU TẠI ĐÂY:** Mở [`README_V53_PREMIUM.md`](README_V53_PREMIUM.md), chạy **`00_CHAY_TECHSTORE_PREMIUM.bat`**. Có **128 SKU DEMO** trong Excel/CSV, icon vector và bo góc, giao diện sản phẩm sửa lỗi không hiển thị DEMO. Hãy sao lưu SQL trước khi sử dụng các migration. 68 kiểm thử offline PASS; Maven/SQL Server trên laptop chưa kiểm chứng.

> **MỞ ĐẦU V5.1 RC1:** Xem [`README_V51_RC1.md`](README_V51_RC1.md) trước khi chạy. Không dùng setup/seed dữ liệu cũ trên cơ sở dữ liệu đang vận hành.

# TECHSTORE MANAGER V5.0 REVIEW — ĐỌC TRƯỚC KHI CHẠY

**Đây là bản mã nguồn nâng cấp và kiểm thử ngoại tuyến; chưa phải bản FINAL được nghiệm thu trên laptop Windows/SQL Server.**

- Xem **[README_V5_REVIEW.md](README_V5_REVIEW.md)** để biết thay đổi, giới hạn và hướng dẫn chạy một lần nhấp.
- **Không chạy bất kỳ lệnh reset/seed CSDL.** Giữ nguyên V4.1.5 và sao lưu `TechStoreManagerDemo` trước khi thử bản này.
- Mở `00_CHAY_TECHSTORE_V5.bat`, chạy ở thư mục không dấu nếu có thể.
- Ảnh chính hãng/ảnh Commons đều phải được đối chiếu đúng SKU và quyền sử dụng trước khi đưa vào album chính thức. Bộ nguồn không chứa 250 ảnh thật.

---

# V4.1.2 — ONE-CLICK START & AUTO SQL SERVER

**On Windows: double-click `START_TECHSTORE.bat`** to detect local SQL Server, verify connection through Windows Auth + actual JDBC, build and launch. If no DEMO database exists, run the separate, opt-in `INITIALIZE_DEMO_DB.bat` first. No schema modifications occur on a normal launch. Full steps and troubleshooting: [README_AUTO_SQL_V4_1_2.md](README_AUTO_SQL_V4_1_2.md).

> SQL Server, Maven, Windows integrated authentication and UI still require local Windows verification. All previous functionality is preserved.

---

# ⚠️ V4.0 RESEARCH / ML LAB: ĐỌC [README_V40.md](README_V40.md) TRƯỚC KHI SỬ DỤNG. CHƯA NGHIỆM THU SQL SERVER/WINDOWS.

# TECHSTORE MANAGER V3.6 PRO — Kho thông minh ABC/XYZ

**Mới:** màn hình Kho thông minh PRO, ma trận ABC/XYZ, cảnh báo chất lượng dữ liệu, xuất Excel 4 sheet, sửa lỗi trùng SKU giỏ hàng, có script sao lưu SQL Server thủ công. Xem `README_V36_PRO.md` và `docs/NGHIEM_THU_V36.md`.

---

# TECHSTORE MANAGER V3.5 – AI Business Copilot cục bộ

**Cập nhật V3.5:** Trợ lý quản lý có tùy chọn Ollama/Qwen2.5:3b, luôn dựa vào số liệu SQL chỉ đọc, có fallback, không cần huấn luyện lại. Xem `README_V35.md` và `docs/HUONG_DAN_V35_OLLAMA_COPILOT.md`.

---

# TECHSTORE MANAGER V3.4 — Modern Control Center + Trợ lý + Báo cáo định kỳ

**Bản nâng cấp từ V3.3 (Java Swing + FlatLaf + SQL Server), giữ nguyên các phân hệ quản lý.**

Mới trong V3.4:

- Dashboard 8 KPI, 4 tab phân tích chi tiết tháng/SKU/danh mục, lọc theo năm & IsSynthetic, Excel 4 sheet.
- Trợ lý quản lý truy vấn SQL bằng tiếng Việt, dạng **quy tắc có giải thích, không phải LLM**; mặc định chỉ đọc.
- Báo cáo Excel tự động Ngày/Tuần/Tháng/Quý/Năm, TẮT mặc định; tránh xuất trùng kỳ; hỗ trợ Windows Task Scheduler khi ứng dụng đóng.
- Giao diện menu cải tiến, sidebar cuộn được, card thống kê hiện đại và biểu đồ Java2D.
- Ảnh màn hình giao diện thực (Linux ảo, thử nghiệm ngoại tuyến): `docs/evidence/v34/`.

**Hướng dẫn đầy đủ:** `docs/HUONG_DAN_V34_UI_COPILOT_BAO_CAO.md`

**Chạy:** cấu hình `config.properties` từ `config.example.properties`, chạy 7 script SQL cũ theo phiên bản đang có (SAO LƯU trước, KHÔNG chạy script tạo lại trên CSDL đã dùng), build bằng Maven/NetBeans và chạy `RUN_APP.bat`.

**Thử nhanh:** `scripts/TEST_V34.bat` hoặc `bash scripts/TEST_V34.sh` (21 test ngoại tuyến). Không coi PASS offline là nghiệm thu SQL Server hoặc Windows.

**Lưu ý:** Chưa có kiểm thử SQL Server thực tế trong môi trường tạo bản này; không được tự nhận hệ thống đã chạy với dữ liệu thật.

---

# TECHSTORE MANAGER V3.2 — Báo cáo đa kỳ + AI-lite tồn kho, giữ nhập Excel/ảnh V3.1

Java 21 / Swing / FlatLaf / Maven / NetBeans / SQL Server. Không chuyển sang web.

## Cài đặt lần đầu trên Windows
1. Cài JDK 21, NetBeans, Maven, SQL Server Express, SSMS. Xác nhận kết nối bằng SSMS. Bật TCP/IP và cấu hình SQL Browser/port nếu cần.
2. Dùng CSDL DEMO riêng `TechStoreManagerDemo`, sao lưu trước khi áp dụng script. Chạy lần lượt 01 đến 06 trong `database/` bằng SSMS (lần đầu). Nếu đã vận hành V2.2 và đủ migration 01–05, **chỉ chạy 06**. Script 01 là seed: chạy lại có thể thêm lại bản ghi DEMO đã xóa. Không dùng để nâng cấp database đang vận hành.
3. Copy `config.example.properties` thành `config.properties`. Điền chính xác server (ví dụ `localhost\\SQLEXPRESS` trong Java properties), port nếu cố định, tài khoản và mật khẩu SQL của bạn. Không gửi file có mật khẩu.
4. NetBeans: File > Open Project > chọn thư mục có `pom.xml`; Clean and Build, Run. Hoặc nhấp `BUILD_AND_TEST.bat`, sau đó `RUN_APP.bat`. Sau khi build/cấu hình lần đầu, chỉ cần `RUN_APP.bat` để mở lại. File BAT không tự reset database.
5. Chạy `DOWNLOAD_REAL_IMAGES.bat` nếu muốn tải 4 nguồn CC cũ; hoặc đặt ảnh đủ quyền vào `bulk_inbox`, tên đúng SKU, chạy `NHAP_ANH_HANG_LOAT.bat` hay dùng nút Nhập ảnh loạt trong trang Sản phẩm. Tên SKU không tự chứng minh nội dung ảnh đúng model. ZIP không chứa ảnh sản phẩm được tải từ mạng.

## Tính năng mới V3.1 — Nhập Excel/CSV/ZIP và ảnh theo SKU
- Trang **Sản phẩm → Tải mẫu Excel** để lưu bảng mẫu có sheet SAN_PHAM, HUONG_DAN, VI_DU.
- Trang **Sản phẩm → Nhập Excel + ảnh**: chọn XLSX/CSV hoặc **một ZIP gồm bảng tính và thư mục images/**; kiểm tra và xem trước, chọn cập nhật hoặc bỏ qua mã cũ, rồi xác nhận.
- Không ghi đè hình ảnh, không tự tải ảnh URL; tự ghép theo SKU; có hướng dẫn chi tiết tại `docs/HUONG_DAN_NHAP_EXCEL_ANH_V31.md`.
- Cập nhật sản phẩm cũ không thay đổi tồn đầu hay lịch sử đơn. Thêm sản phẩm và danh mục/thương hiệu trong transaction SQL, ảnh lưu sau khi SQL commit.
- Đã chạy kiểm thử offline cho bộ nhập nhưng **chưa nghiệm thu tích hợp SQL Server trên Windows**. Chạy `scripts/TEST_IMPORT_V31.bat` để kiểm thử lại.

## Thay đổi V3
- Sửa lỗi Sửa khi chưa chọn dòng mở nhầm form Thêm. Mã SKU mới được kiểm tra định dạng chữ hoa/số và ký tự _/-. Giữ mã cũ khi sửa.
- Thêm phiếu nhập một sản phẩm mỗi phiếu; lưu lịch sử nhập và tăng tổng nguồn hàng trong cùng transaction. `TonDau` trong schema cũ được dùng như **tổng nguồn hàng tích lũy**, không phải tồn hiện tại. Tồn khả dụng = tổng nguồn hàng - số lượng bán hoàn thành. Điều chỉnh tổng nguồn hàng qua form sản phẩm vẫn được phép theo luật không âm; chưa có lịch sử kiểm toán các điều chỉnh thủ công. Giá nhập trong phiếu là lịch sử tham khảo, **không tự thay đổi giá vốn hiện hành**, không phải phương pháp FIFO/bình quân.
- Giỏ hàng nhiều sản phẩm, gộp trùng SKU, kiểm tra tồn và trạng thái khi lưu, khóa sản phẩm theo thứ tự SKU, rollback nếu bất kỳ dòng lỗi. Giá bán và giá vốn là giá tại thời điểm lưu đơn; không phải giá hiển thị trước đó nếu có người khác sửa.
- Dashboard lọc theo năm (doanh thu, lãi gộp, số đơn, top bán chạy); KPI tồn/danh mục/sản phẩm/khách hiện tại không lọc theo năm. Không dùng số liệu giả khi SQL lỗi. Doanh thu và lãi gộp lấy từ chi tiết đơn hoàn thành.
- Xuất XLSX thực: bảng có header, lọc, cố định dòng đầu, cột số giữ kiểu số. Dashboard xuất 3 sheet và biểu đồ doanh thu tháng; nội dung nhập dạng công thức được lưu như text. CSV vẫn có thể sử dụng. XLSX xuất toàn bộ dữ liệu đang tải, không chỉ dòng sau lọc tìm kiếm; giá trị tổng là snapshot, không có công thức Excel cho chỉ số tổng.
- Cửa sổ mặc định 1280×740; thêm icon thương hiệu, nút phiếu nhập, thanh tìm kiếm riêng, cột số sắp xếp kiểu số, đếm ảnh cục bộ. UI chưa nghiệm thu bản Windows/FlatLaf thật.
- Bổ sung query timeout cho các truy vấn Db.query/update; tác vụ tạo đơn/phiếu nhập chạy nền. Các form CRUD cũ vẫn có một số truy vấn chạy trên EDT, cần tối ưu sau khi đo thực tế.
- Giữ V2.2 bulk import. Bảo vệ xóa sản phẩm khi có lịch sử bán/nhập hoặc ảnh chính để giảm nguy cơ tái sử dụng SKU sai ảnh. Với sản phẩm đã có ảnh, người dùng không đổi model sang model khác dưới cùng mã.

## Kết quả
Xem `docs/evidence/v3/` và `docs/NGHIEM_THU_V3.md`. Đã chạy javac, self-test, đọc lại XLSX bằng openpyxl, kiểm tra tĩnh seed và GUI Linux khi thiếu JDBC. Chưa chạy Maven, SQL Server, Windows, ảnh thật. Dữ liệu khách/đơn/giá/tồn DEMO mọi lúc; không coi số liệu là doanh thu thực.

## Bàn giao
Gói ZIP gồm code, migration, seed, logo, tài liệu, test. PDF kỹ thuật V3 là bản nháp, cần bổ sung thông tin STT/MSSV/họ tên, ảnh chụp chạy Windows/SQL và kết quả nghiệm thu trước khi đặt tên `STT_MSSV_Họ Tên.pdf` và ghi CD. Không đóng gói config.properties hoặc dữ liệu thật cá nhân.

## Nâng cấp V3.2 — Báo cáo đa kỳ và phân tích tồn kho có giải thích
- **Báo cáo đa kỳ:** Ngày, Tuần (thứ hai–chủ nhật), Tháng, Quý, Năm; nguồn DEMO tách riêng các đơn không mô phỏng; so sánh kỳ trước, bảng xu hướng, top sản phẩm và Excel 3 sheet có biểu đồ.
- **AI Tồn kho (AI-lite):** phân tích 84 ngày doanh số, trung bình 28 ngày có trọng số, gợi ý nhập hàng theo số ngày chờ + dự phòng, đo MAE và WAPE. Không tạo phiếu nhập tự động. Thiếu lịch sử sẽ không dự báo.
- Không dùng API/LLM trả phí. Không cần migration SQL mới nếu đã cài đầy đủ V3.1 (database 01–06).
- Test offline: `scripts\\TEST_V32.bat` trên Windows, hoặc `bash scripts/TEST_V32.sh` trên Linux.
- Chi tiết về công thức, phạm vi dữ liệu và cách demo: `docs/HUONG_DAN_AI_BAO_CAO_V32.md`.
- Trạng thái: đã biên dịch và kiểm thử ngoại tuyến; **chưa** xác minh tích hợp SQL Server/Windows trên máy người dùng. Doanh thu/số lượng DEMO là mô phỏng. Báo cáo PDF V3 trước đó **chưa** được cập nhật các hình mới khi chưa nghiệm thu Windows.

## Nâng cấp V3.3 — AI kinh doanh, nghiên cứu nhu cầu có kiểm soát
- Tab **AI Kinh doanh**: xem lịch sử bán 30/90/180 ngày; phân biệt DEMO và không DEMO; đánh giá hàng bán chậm/không bán, SKU nguy cơ thiếu hàng và kế hoạch marketing thử nghiệm 14 ngày; không tự thực hiện quảng cáo, giảm giá hoặc nhập hàng.
- Tab **Kế hoạch marketing**: mục tiêu, kênh, KPI, thời hạn, phân khúc có đủ bằng chứng, hạn mức chiết khấu an toàn và trạng thái CHỜ DUYỆT. Các đề xuất gắn SKU và có giải thích.
- Tab **Biểu đồ đa dạng**: đường xu hướng, vòng tròn cơ cấu, thanh ngang top SKU, nhóm tuổi và khảo sát tự nguyện. Có thể thiếu biểu đồ tuổi/khảo sát/heatmap nếu chưa có dữ liệu hợp lệ.
- Tab **Nhóm tuổi & khảo sát**: chỉ nhóm tuổi tự khai có consent và tối thiểu 5 khách khác nhau; phản hồi khảo sát tối thiểu 5 mẫu mới hiển thị. Không suy đoán tuổi khách DEMO.
- **Bắt buộc chạy migration `database/07-market-intelligence.sql` sau khi sao lưu**, nếu đã có đủ 01–06; không chạy lại seed 01 khi đã có dữ liệu cần giữ. Không cần dịch vụ AI trả phí.
- Xuất Excel **8 sheet và 1 biểu đồ Excel**; trên Java Desktop có 7 biểu đồ, gồm 6 kiểu (đường, doughnut, ngang, cột, vùng, heatmap). Chi tiết xem `docs/HUONG_DAN_AI_KINH_DOANH_V33.md`.
- Test offline: `scripts/TEST_V33.bat` và `BUILD_AND_TEST.bat` (nếu có Maven). Chưa xác minh SQL Server/Windows của bạn. Dữ liệu DEMO không đại diện thị trường thật.

## UPDATE V4.1 – Reliability Gate / Nhật ký kho

Xem hướng dẫn mới tại [`README_V41.md`](README_V41.md). Bắt buộc **sao lưu và dừng mọi thao tác ghi** trước khi chạy `database/09-v41-inventory-ledger.sql`; sau đó chạy `10-v41-verify-ledger-READ_ONLY.sql` và `11-v41-smoke-ROLLBACK.sql` (thử nghiệm có rollback). Tính năng mới nằm trong sidebar **Nhật ký & đối chiếu**. Chưa có bằng chứng nghiệm thu SQL Server trên Windows.



<!-- PROJECT-OVERVIEW-START -->

## Professional Project Overview

### TECHSTORE MANAGER

TECHSTORE MANAGER is a desktop application designed to support the management of computer hardware, electronic components and technology retail stores.

### Core Business Modules
- Product and SKU management
- Category and brand management
- Customer and supplier management
- Employee management
- Sales and order processing
- Warehouse and inventory operations
- Excel data import and reporting

### Intelligent Management Modules
- Smart Warehouse PRO
- AI Inventory
- AI Business Analytics
- Management Assistant

### Business Intelligence
- Revenue analysis
- Inventory performance
- Fast-moving and slow-moving products
- Customer analytics
- Inventory replenishment recommendations
- Marketing decision support
- Excel and PDF reporting

### Technology Stack
Java 21, Java Swing, FlatLaf, JDBC, Microsoft SQL Server and Apache Maven.

### Project Value
Connects traditional retail management with data analytics and business decision support.

### Data Transparency
Simulated business data is used for academic testing and demonstration.

<!-- PROJECT-OVERVIEW-END -->
