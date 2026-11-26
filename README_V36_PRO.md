# TECHSTORE MANAGER V3.6 PRO — Kho thông minh & Nghiệm thu an toàn

## Mục tiêu
Bản V3.6 được nâng cấp **trực tiếp** từ V3.5, không viết lại ứng dụng, không bỏ các màn hình cũ, không thay đổi công nghệ Java Swing/FlatLaf/SQL Server/JDBC/NetBeans/Maven/Ollama.

## Chức năng mới có mã nguồn
- Menu **Kho thông minh PRO**: đọc dữ liệu SQL Server trên luồng nền (`SwingWorker`).
- Bốn KPI: doanh thu 90 ngày theo nguồn, giá trị tồn ước tính, số SKU cần xem xét, cảnh báo chất lượng dữ liệu.
- Tab **Quyết định theo SKU**: lượng bán, doanh thu, lãi gộp, phân hạng ABC/XYZ, độ phủ tồn và gợi ý nhập có điều kiện.
- Tab **Ma trận ABC × XYZ**: số SKU theo ma trận 4×4, có nhóm N/A riêng khi thiếu số liệu.
- Tab **Chất lượng dữ liệu**: cảnh báo SKU tồn âm, giá thiếu/âm, bán dưới giá nhập hiện tại, thiếu file ảnh cục bộ và sản phẩm ngừng kinh doanh.
- Tab **Giải thích phương pháp**: giải thích ngưỡng và giới hạn. Không giả định nhu cầu thị trường từ dữ liệu mô phỏng.
- Xuất **Excel PRO gồm 4 sheet + biểu đồ**: Top doanh thu, ABC XYZ và Tồn, Cảnh báo dữ liệu, Phương pháp. Giữ số kiểu số khi xuất.
- Sửa lỗi giỏ hàng trùng SKU sau chuẩn hóa (hai mã chỉ khác khoảng trắng có thể ghi đè số lượng trước đây).
- Cải thiện độ rộng cột và hiển thị số có dấu phân tách hàng nghìn; không thay đổi dữ liệu gốc.
- `SAO_LUU_SQLSERVER.ps1`: công cụ sao lưu **thủ công, xác nhận rõ ràng**, dùng `COPY_ONLY`, không xóa DB, không tự restore, không ghi đè tên file hiện có; có bước `RESTORE VERIFYONLY`.

## Phân tích ABC / XYZ
- **ABC** dựa trên **doanh thu đơn hoàn thành của 90 ngày gần nhất**: A đến ngưỡng tích lũy ~80%, B đến ~95%, C là phần còn lại. Không có doanh thu → N/A.
- **XYZ** dựa trên hệ số biến thiên (CV) của doanh số 12 tuần gần nhất: X ≤ 0,50; Y ≤ 1,00; Z > 1,00. Chỉ kết luận khi có **ít nhất 8 sản phẩm bán trong 90 ngày** và **4 tuần phát sinh**; còn lại N/A.
- **Ngày đủ hàng** = tồn hiện tại / (lượng bán 90 ngày / 90), chỉ có khi đủ mẫu. Không phải dự báo ML.
- **Đề xuất nhập** = max(0, ceil(tốc độ bán/ngày × (ngày giao hàng + dự phòng)) – tồn hiện tại). Chỉ là tham khảo; không tự tạo phiếu nhập.
- **Giá trị tồn ước tính** = tồn hiện tại × giá nhập hiện tại. Không phải giá vốn kế toán FIFO hoặc bình quân.
- Cần tối thiểu dữ liệu theo mốc thời gian; model không tự khẳng định một mặt hàng đang bán chậm khi không đủ lịch sử.

## Chạy lần đầu trên laptop Windows
1. Giải nén ZIP, dùng JDK 21 và NetBeans. Giữ nguyên dữ liệu V3.5 và **sao lưu database** trước khi thử bất kỳ migration nào.
2. Bản V3.6 **không bổ sung bảng SQL/migration**; nếu đã chạy đủ 01–07 của V3.5, không chạy lại `database/01-demo-data.sql` hay DROP dữ liệu cũ.
3. Copy `config.example.properties` → `config.properties`, điền thông tin SQL Server. Không chia sẻ file mật khẩu.
4. Chạy `scripts/TEST_V36.bat` trước; sau đó `BUILD_AND_TEST.bat` để test toàn bộ và build Maven.
5. Chạy `RUN_APP.bat`; vào **Kho thông minh PRO** → chọn `DEMO` hoặc `IsSynthetic=0` → **Phân tích lại** → kiểm tra bốn tab → **Xuất Excel PRO**.
6. Bấm **Trợ lý quản lý** để dùng Ollama/Qwen cũ; không cần train lại mô hình. Kết quả phải gắn nguồn SQL hoặc cảnh báo thiếu dữ liệu.

## Sao lưu SQL Server (tùy chọn, không tự chạy)
Trên PowerShell của máy Windows chạy SQL Server, có quyền sao lưu và đường dẫn máy chủ truy cập được:

```powershell
.\SAO_LUU_SQLSERVER.ps1 -Server '.\SQLEXPRESS' -Database 'TechStoreManagerDemo' -BackupFolder 'C:\TechStoreBackups'
```

Script hỏi gõ chính xác `SAO LUU` và không khởi chạy nếu từ chối. SQL Server service cần quyền ghi thư mục; nếu dịch vụ SQL trên máy khác, đường dẫn sao lưu thuộc máy chủ SQL hoặc UNC có quyền phù hợp. Chỉ coi backup hoàn tất nếu chạy thành công và VERIFYONLY báo đạt. `VERIFYONLY` không thay thế việc thử khôi phục trên môi trường riêng.

## Phân biệt kiểm thử
- **Đã kiểm tra ở môi trường tạo bản:** javac Java 21, 28 test V3.6, 19 test cơ bản, 14 test Excel/ảnh, 26 test V3.2, 37 test V3.3, 21 test V3.4, 27 test V3.5; ZIP Excel test có biểu đồ; GUI Swing render bằng số liệu fixture trong Linux ảo.
- **Chưa xác nhận:** Maven đầy đủ, SQL Server thật trên Windows, Ollama thực tế, sao lưu SQL trên Windows, tác vụ báo cáo định kỳ trên máy thật, và quyền/độ đúng của tất cả ảnh sản phẩm.
- Ảnh `docs/evidence/v36/stockpro-preview-test-data.png` là **ảnh render Java Swing từ dữ liệu kiểm thử rõ ràng**, không phải dữ liệu SQL thật hoặc hình sinh bằng AI.

## Giới hạn quan trọng
- Vẫn có 100 model trong Excel mẫu độc lập, **chưa bảo đảm đã nhập SQL Server**, chưa có đủ ảnh hợp lệ cho 100 sản phẩm.
- Quyết định nhập/giảm giá/marketing do người quản lý thực hiện, không tự động đặt hàng.
- Các bước đánh giá khách hàng theo tuổi chỉ dựa trên dữ liệu tự nguyện có đồng ý; không suy đoán hoặc sáng tác khảo sát thị trường.
- Chưa có nhật ký kiểm toán điều chỉnh tồn thủ công và cơ chế phân quyền người dùng đa vai trò đã nghiệm thu. Đây là việc ưu tiên trước phát hành thực tế.
