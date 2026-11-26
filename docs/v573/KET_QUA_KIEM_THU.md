# TECHSTORE MANAGER V5.7.3 — Kiểm toán và ổn định dữ liệu

Ngày kiểm tra: 26/11/2026 (giờ Việt Nam theo cuộc trao đổi). Mã nguồn đầu vào V5.7.2; dữ liệu CSV V5.7 và báo cáo mẫu Excel V5.7.2. Môi trường kiểm thử Linux, OpenJDK 21. Không có SQL Server Windows của người dùng.

## Thay đổi thực tế
- Dashboard, biểu đồ, báo cáo kỳ và các phân tích AI đã sửa truy vấn doanh số mô phỏng: đơn hoàn thành, IsSynthetic=1, mã M26, phạm vi 2026. Dữ liệu vận hành giữ riêng. Không xóa bản ghi cũ ngoài phạm vi; không đổi dữ liệu thực.
- Dashboard lấy tổng số đơn, số lượng bán, doanh thu và giá vốn từ cùng bảng tổng hợp tháng, bỏ 4 truy vấn tổng riêng; sử dụng điều kiện ngày nửa mở thay YEAR trên cột ngày. Chế độ trình diễn cố định năm 2026. Cảnh báo kho và tổng tồn lấy từ chứng từ mô phỏng, không phải tồn vật lý.
- Dashboard/biểu đồ đọc trong một transaction SERIALIZABLE ngắn để giảm sai lệch do cập nhật đồng thời. Có thể tăng tranh chấp khóa khi có nhiều người ghi; chưa benchmark trên Windows. Không tự bật snapshot isolation hoặc thay cấu hình DB.
- Kiểm tra tồn cuối ngày từng SKU bằng SUM OVER PARTITION BY trong SQL, thay kiểm tra cuối tháng. Ngày nhập được ghi nhận trước xuất trong ngày; không chứng minh thứ tự từng giờ vì schema chỉ có ngày.
- Audit2026 kiểm tra 12.000 mã đơn nền, tham chiếu nguồn, tồn không âm; in số liệu SQL 12 tháng và tổng trước khi mở dashboard trình diễn. Lỗi audit dừng launcher, không hiển thị dashboard giả.
- Import đơn: kiểm tra tiền tố M26 khi xem trước và trùng dòng SKU không phân biệt hoa thường. Đơn nhập thử có thể làm số liệu tăng; giao dịch bị thiếu tồn phải rollback. Các bộ QA dùng riêng DB thử nghiệm, không phải dữ liệu vận hành.
- Phiên bản Maven và thư mục local riêng V573, kế thừa config và DLL JDBC V57 nếu có. Giữ nguyên các biểu mẫu V572; không thay cơ chế SQL auth đã sửa ở V571.
- Index bổ sung là tùy chọn, không chạy tự động. Không tuyên bố đã đạt thời gian đáp ứng hoặc đã cài index vào SQL thật.

## Đối soát độc lập dữ liệu ngoại tuyến
128 SKU × 365 ngày = 46.720 số dư cuối ngày, tất cả không âm. 12 tháng đối chiếu đủ 8 chỉ số, 12 tháng Excel đối chiếu 5 chỉ số; 18 biểu đồ Excel có cặp tham chiếu nguồn. 37 kiểm tra độc lập PASS. 5 CSV sinh lại từ Java giống từng byte với bộ gốc.

Tồn đầu 2.695 + nhập 71.652 - xuất 69.211 = tồn cuối 5.136. Doanh thu 161.177.958.100 VND - giá vốn 132.079.899.900 VND = lãi gộp 29.098.058.200 VND. Không phải lợi nhuận ròng; giá và giao dịch đều mô phỏng. 12.000 đơn, 32.621 chi tiết, 3.000 khách, 10 SKU hết hàng, 20 SKU còn 1–5.

## Kiểm thử chạy thực tế trong môi trường ngoại tuyến
- javac Java 21: biên dịch toàn bộ source chính và các self-test không phụ thuộc JUnit: PASS.
- V57EnterprisePlanSelfTest: 20/20; sinh lại 5 CSV khớp.
- V571DemoLockSelfTest: 9/9 mô phỏng JDBC, không phải SQL thật.
- V55BulkImportSelfTest: 37/37.
- V572AnalyticsSelfTest: đọc 28 file Excel và tạo 7 chart trong fixture test, XML tham chiếu hợp lệ.
- V56ScrollAndDemoSelfTest: kiểm tra lịch năm và thanh cuộn headless PASS (không phải ảnh màn hình Windows).
- Chưa chạy Maven package trong môi trường này, chưa chạy Audit2026 trên SQL Server thật, chưa đo hiệu năng đa người dùng hoặc xác minh xuất Excel trực tiếp trên Windows. Không dùng các kiểm thử offline để tuyên bố nghiệm thu toàn bộ 36 phân hệ.

Số liệu cơ sở dữ liệu của người dùng có thể khác bộ gốc nếu có đơn M26 bổ sung, catalog thay đổi hoặc giao dịch từ các phiên bản trước. Không ghi đè dữ liệu để ép khớp; dùng [TOTAL] từ launcher làm bằng chứng cuối cùng.
