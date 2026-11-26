# TECHSTORE MANAGER V3.3 – AI KINH DOANH, KẾ HOẠCH MARKETING VÀ PHÂN KHÚC

## 1. Mục đích và giới hạn
Bộ phân tích V3.3 sử dụng **quy tắc giải thích được** và mô hình thống kê TS-WMA-1.0 của V3.2. Đây là **AI hỗ trợ quyết định (AI-lite)**, không phải LLM hay chứng cứ về độ chính xác thị trường; không gửi email, đăng quảng cáo, tự đặt hàng hoặc tự điều chỉnh giá.

**Quan trọng:** Doanh số nội bộ không phải “khảo sát thị trường”. Phản hồi khảo sát tự nguyện chỉ phản ánh mẫu người trả lời, không thể suy rộng cho toàn thị trường khi không có thiết kế lấy mẫu đại diện. Dữ liệu của TechStore hiện nay chủ yếu là **DEMO mô phỏng**.

## 2. Chuẩn bị và cập nhật CSDL
1. Sao lưu database TechStoreManagerDemo.
2. Với V3.2 đã cài đủ script 01–06: **CHỈ CHẠY `database/07-market-intelligence.sql`** bằng SSMS. Script tạo bảng mới nếu chưa tồn tại, không xóa bảng/dữ liệu cũ.
3. Với cài đặt mới: chạy tuần tự 01–07 theo README gốc. Script 01 là dữ liệu DEMO, tuyệt đối không dùng trên database vận hành có dữ liệu cần giữ.
4. Không tự tạo ngày sinh, nhóm tuổi, phản hồi khảo sát “thật” trong SQL.

Bảng mới:
- `dbo.DemoCustomerSegments`: mã khách đã có, nhóm tuổi 18–24 / 25–34 / 35–44 / 45+ **do khách tự khai**, Consent=1 khi có đồng ý; không lưu ngày tháng năm sinh.
- `dbo.DemoMarketSurveys`: phản hồi tự nguyện về danh mục và mức quan tâm 1–5, nhóm tuổi tùy chọn, cờ IsSynthetic, Consent=1. Không lưu tên/số điện thoại người trả lời.

## 3. Trang AI Kinh doanh
Mở: **AI Kinh doanh** trên sidebar. Chọn khoảng dữ liệu 30/90/180 ngày, nguồn DEMO hoặc IsSynthetic=0, nhấn **Phân tích lại**. Công việc SQL được chạy trên SwingWorker để tránh đóng băng cửa sổ khi tải trang.

Các tab:
1. **Kế hoạch theo sản phẩm:** SKU, danh mục, tồn hiện tại, số lượng bán trong kỳ, phân loại và độ ưu tiên. Chọn SKU và nhấn **Giải thích & kế hoạch SKU** để xem căn cứ, ý tưởng marketing, trần giảm giá tham khảo.
2. **Kế hoạch marketing:** chiến dịch thử nghiệm 14 ngày hoặc quy trình nhập hàng; nêu kênh, phân khúc nếu đủ mẫu, KPI, giới hạn ưu đãi. Mỗi kế hoạch là DỰ THẢO và phải do người dùng duyệt, chưa phân bổ ngân sách.
3. **Biểu đồ đa dạng:** đường doanh thu tuần; doughnut cơ cấu danh mục; thanh ngang top SKU; thanh ngang số khách theo tuổi; thanh ngang mức độ quan tâm khảo sát.
4. **Nhóm tuổi & khảo sát:** thống kê nhóm tuổi, giao điểm tuổi × danh mục, khảo sát tự nguyện. Chỉ hiển thị mỗi nhóm có ít nhất **5 người mua khác nhau** (với tuổi) hoặc **5 phản hồi** (với khảo sát). Dữ liệu ít hơn bị ẩn để hạn chế tiết lộ nhóm nhỏ.

Nếu mới có 30 khách DEMO cũ thì **không có nhóm tuổi thật**. Báo cáo sẽ ghi không đủ dữ liệu; không tự đoán độ tuổi qua họ tên hoặc sản phẩm.

## 4. Quy tắc quyết định – V3.3
- **Ưu tiên nhập:** hết hàng và bán ít nhất 3 chiếc 30 ngày gần nhất, hoặc dự báo có đủ dữ liệu và số ngày đủ hàng ≤ thời gian nhập hàng (7 ngày) + dự phòng (7 ngày), với ít nhất 3 chiếc bán 30 ngày.
- **Đẩy tồn - kiểm tra:** tồn ít nhất 10 và **không bán được chiếc nào trong 30 ngày**. Cảnh báo rà soát nguồn dữ liệu trước khi marketing.
- **Bán chậm:** tồn ít nhất 10, bán tối đa 2 chiếc trong 30 ngày và cả kỳ tương đối ít. Có thể thử combo phụ kiện tương thích, giới thiệu tại quầy/trang sản phẩm.
- **Có nhu cầu - theo dõi:** doanh số trong kỳ cao nhưng chưa có bằng chứng thiếu hàng.
- **Chưa đủ bằng chứng:** không khuyến nghị nhập tự động; tăng thu thập dữ liệu.

Các điều kiện trên là **heuristic hỗ trợ**, không phải mô hình phân loại thị trường đã được huấn luyện và đánh giá bên ngoài.

### Trần ưu đãi kiểm soát giá vốn
Nếu giá bán hiện tại `P>0`, giá nhập hiện tại `C>0` và `P>C` thì:
`MinPrice = C / 0.95`; `MaxDiscountPercent = max(0, min(10, (P - MinPrice)/P * 100))`.
Giữ tối thiểu 5% lãi gộp hàng hóa theo dữ liệu đang có **trước các chi phí vận chuyển, phí sàn, thuế, bảo hành, chiết khấu khác**. Đây không phải cam kết có lãi ròng và không phải mức giá được hệ thống tự áp dụng.

### Mẫu kế hoạch xử lý tồn kho
- Mục tiêu: tăng tốc độ bán SKU chậm luân chuyển.
- Kiểm tra đầu vào: SKU, tồn thực tế, nguồn ảnh đúng model, giá nhập hiện tại, lịch sử 30/90 ngày, tình trạng bảo hành và khả năng tương thích của combo.
- Thử nghiệm: đặt sản phẩm nổi bật trên kệ, viết bài hướng dẫn sử dụng, ghép combo hợp lệ, chạy thử hai thông điệp nếu đủ lượng truy cập.
- Thời hạn: 14 ngày.
- Chỉ số: lượng bán 14 ngày, tồn cuối kỳ, lãi gộp sau ưu đãi, mức thay đổi so với 14 ngày trước (không khẳng định nguyên nhân nếu không có nhóm đối chứng).
- Phê duyệt: nhân viên xác nhận nội dung, giá bán, ngân sách; chưa kết nối Facebook/Google/Zalo Ads.

## 5. Phân tích nhóm tuổi đúng đạo đức dữ liệu
- Thu thập **chỉ nhóm tuổi**, không cần ngày sinh; người dùng chủ động cung cấp và đồng ý.
- Hiện tại UI chỉ cho ghi tuổi vào khách hàng không DEMO (IsSynthetic=0). Không tạo tuổi tưởng tượng cho khách DEMO.
- Hệ thống đếm **khách mua khác nhau** trong mỗi nhóm tuổi và tuổi × danh mục; chỉ hiển thị nhóm `n >= 5`.
- Số lượng mua/chi tiêu của khách từng nhóm phản ánh dữ liệu cửa hàng, **không chứng minh nhóm tuổi đó có tỷ lệ nhu cầu toàn thị trường cao hơn**.
- Đồng ý dùng dữ liệu để thống kê không đồng nghĩa đồng ý nhận tin marketing; hệ thống không gửi tin nhắn tự động.
- Thu hồi consent có thể thực hiện qua SQL bởi người quản trị sau khi xác minh yêu cầu và tuân thủ quy trình lưu trữ dữ liệu.

## 6. Biểu đồ và Excel
Xuất **8 sheet** gồm:
1. Doanh thu tuần (dữ liệu số + 1 biểu đồ cột Excel).
2. Kế hoạch marketing.
3. Hành động theo SKU.
4. Danh mục.
5. Nhóm tuổi có đồng ý.
6. Tuổi theo danh mục.
7. Khảo sát tự nguyện.
8. Giới hạn và phương pháp.

Trên **giao diện Java** hiển thị 7 biểu đồ, gồm 6 kiểu (đường, doughnut, ngang, cột, vùng, heatmap); **Excel hiện chỉ có 1 biểu đồ cột**, các bảng khác đủ dữ liệu để lập thêm biểu đồ thủ công trong Excel. Không tuyên bố có 7 biểu đồ trong Excel nếu chưa lập trình.

## 7. Kiểm thử
- `scripts/TEST_V33.bat`: 37 phép kiểm tra quy tắc, trạng thái tồn, trần ưu đãi, không tạo nhóm tuổi, biểu đồ vẽ ngoại tuyến và 8 sheet Excel.
- `BUILD_AND_TEST.bat`: kiểm tra cũ và mới, sau đó thử Maven nếu có trên laptop.
- **Chưa xác minh**: SQL Server/SSMS trên Windows, nhập phản hồi thật, kiểm tra GUI đa kỳ, toàn bộ dữ liệu và rollback khi thao tác thật. Có thể cần cấu hình kết nối và quyền CSDL tại máy bạn.

## 8. Nguồn/giá trị dữ liệu
- Mọi số liệu doanh thu, giá, tồn trong bộ seed V3.2 đều là **mô phỏng**.
- Kế hoạch marketing và “nhu cầu” là phân tích lịch sử nội bộ, không có số liệu khảo sát thị trường ngoài.
- Khảo sát không được khai báo là đại diện thị trường nếu không có thiết kế lấy mẫu và minh bạch cỡ mẫu.
