# Hồ sơ chuẩn bị báo cáo và kịch bản demo TECHSTORE MANAGER
Học phần Kỹ năng nghề nghiệp • Đại học Nam Cần Thơ • Giảng viên Bùi Thị Diễm Trinh
Phiên bản dự kiến chốt: V5.7.3 sau nghiệm thu trên Windows/SQL Server.

## 1. Đề tài và mục tiêu
**Xây dựng phần mềm quản lý kho và phân tích kinh doanh cửa hàng máy tính, linh kiện, phụ kiện công nghệ TECHSTORE MANAGER.**
Mục tiêu: quản lý danh mục, nhập kho, bán hàng và tồn kho; hỗ trợ nhập/xuất Excel, báo cáo theo thời gian và phân tích kinh doanh từ dữ liệu SQL Server. Java 21, Swing, FlatLaf, Maven, JDBC, SQL Server. Bộ mô phỏng 2026 dùng để kiểm thử và trình diễn, không phải doanh thu của doanh nghiệp có thật.

## 2. Bố cục báo cáo đề xuất (36 trang, kể cả phần đầu)
| Phần | Số trang | Nội dung |
|---|---:|---|
| Bìa, phụ bìa, mục lục, danh mục | 6 | Mẫu DNC, logo, học phần, giảng viên; mục lục tự động |
| Chương 1. Tổng quan | 4 | Bối cảnh, mục tiêu, phạm vi, yêu cầu nghiệp vụ |
| Chương 2. Cơ sở lý thuyết | 5 | Java, Swing, FlatLaf, SQL Server, JDBC; nhập xuất tồn, transaction |
| Chương 3. Phân tích và thiết kế | 7 | Use case, kiến trúc lớp, ERD từ schema thực tế, luồng dữ liệu, kiểm tra đầu vào |
| Chương 4. Xây dựng và triển khai | 9 | Ảnh giao diện, CRUD, nhập Excel, nhập/xuất kho, báo cáo, AI nếu chạy được |
| Chương 5. Kiểm thử và đánh giá | 4 | Đối soát 12 tháng, test lỗi, hiệu năng đo thật, hạn chế |
| Kết luận, tài liệu tham khảo | 1 | Kết quả, hướng mở rộng |
| Tổng | 36 | Có thể điều chỉnh trong giới hạn 30–39 trang |
Dùng Times New Roman 13, A4; định dạng lề, đánh số trang theo mẫu DNC đã có. Không viết đủ 36 phân hệ nếu chưa triển khai. Không dùng ảnh mockup thay ảnh Windows thực tế. Không bịa sơ đồ, nguồn tham khảo, thời gian benchmark hoặc kết quả SQL.

## 3. Danh sách ảnh minh chứng cần chụp
01. Dashboard cả năm 2026 có KPI và nhãn nguồn nhỏ gọn.
02. Biểu đồ doanh thu/giá vốn/lợi nhuận theo tháng.
03. Biểu đồ nhập xuất tồn, doanh thu quý, top SKU (cuộn xuống).
04. Danh sách sản phẩm: tìm kiếm/lọc, SKU, tên, tồn, giá.
05. Form thêm sản phẩm (trên cơ sở dữ liệu thử nghiệm).
06. Danh mục và thương hiệu.
07. Nhà cung cấp và khách hàng.
08. Phiếu nhập kho (kiểm tra tồn trước/sau trong cùng nguồn vận hành thử nghiệm).
09. Đơn bán hàng (kiểm tra tồn trước/sau).
10. Cảnh báo tồn: hết hàng, sắp hết, còn hàng.
11. Nhật ký biến động kho.
12. Import Excel: xem trước, xác nhận, kết quả SQL.
13. Báo cáo kinh doanh: quý III hoặc tháng 08/2026.
14. File Excel được xuất trực tiếp từ ứng dụng và sheet biểu đồ.
15. AI/đề xuất nhập hàng: giải thích dữ liệu đầu vào, nếu chạy thành công.
16. Log Maven BUILD SUCCESS và [AUDIT SQL] PASS; che thông tin nhạy cảm.

## 4. Kịch bản demo 8 phút
| Thời gian | Thao tác | Lời nói và tiêu chí |
|---|---|---|
| 0:00–0:45 | Mở Dashboard | “Đây là phần mềm quản lý kho thiết bị công nghệ. Em dùng dữ liệu mô phỏng đủ 12 tháng năm 2026 để kiểm thử quy mô lớn.” Chỉ KPI, không gọi doanh thu mô phỏng là thực. |
| 0:45–1:45 | Biểu đồ kho & doanh thu, cuộn xuống | Chỉ tháng 8, 11, 12; nhu cầu theo mùa giả lập. Chỉ biểu đồ nhập xuất và tồn, giải thích tồn đầu + nhập − xuất. |
| 1:45–2:30 | Sản phẩm | Tìm một SKU, lọc danh mục, chỉ tồn và giá. Không cần ảnh vì quản lý kho nội bộ. |
| 2:30–3:15 | Import Excel | Chọn bộ A ở DB thử nghiệm; xem trước 5 dòng; xác nhận và làm mới. Không import nếu chưa sao lưu hoặc không đủ khóa ngoại. |
| 3:15–4:30 | Nghiệp vụ nhập/xuất | Trong nguồn vận hành của DB thử nghiệm, chọn SKU hoạt động và có hàng, ghi nhận phiếu nhập hoặc đơn bán, đối chiếu tồn trước/sau. Nếu thao tác lỗi, báo đúng lỗi, không đổi sang nguồn mô phỏng để giả lập kết quả. |
| 4:30–5:15 | Tồn kho trình diễn | Chỉ hết hàng, sắp hết, tồn cao. Phân biệt tồn cuối năm mô phỏng với tồn hiện tại. |
| 5:15–6:15 | Báo cáo theo kỳ | Chọn tháng 08, quý III, năm 2026; đối chiếu số liệu cùng nguồn. |
| 6:15–7:15 | Xuất Excel | Xuất báo cáo từ Dashboard, mở sheet Phân tích biểu đồ; chỉ bảng số liệu và chart Excel chỉnh sửa được. |
| 7:15–8:00 | AI và kết luận | Nếu AI chạy: giải thích đề xuất dựa trên lịch sử và tồn, không tự ghi phiếu. Tóm tắt tính toàn vẹn, giới hạn dữ liệu mô phỏng. |

## 5. Số liệu tham chiếu offline để chuẩn bị lời nói
- 128 SKU, 13 danh mục, 13 thương hiệu, 3.000 khách, 12.000 đơn, 32.621 chi tiết, 365 ngày.
- 2.695 tồn đầu + 71.652 nhập − 69.211 xuất = 5.136 tồn cuối.
- Doanh thu 161.177.958.100 đồng, giá vốn 132.079.899.900 đồng, lãi gộp 29.098.058.200 đồng. Chưa trừ chi phí vận hành, thuế và phí giao hàng.
- 10 SKU hết hàng và 20 SKU sắp hết (1–5 sản phẩm). Tháng 12 là dữ liệu tương lai mô phỏng.
- Không cố học thuộc các số trên nếu SQL trên máy đã có giao dịch bổ sung. Lấy số liệu [TOTAL] và file Excel xuất từ bản chạy cuối làm nguồn chính thức cho báo cáo.

## 6. Câu hỏi phản biện trọng tâm
1. Vì sao tách dữ liệu mô phỏng và vận hành? — Tránh số liệu giả làm sai lệch tồn và doanh thu thực tế.
2. Làm sao bảo đảm tồn kho? — Tính từ chứng từ hợp lệ; dùng transaction, kiểm tra số dư theo ngày cho bộ M26. Không khẳng định kiểm tra theo giờ.
3. Vì sao số đơn theo danh mục không cộng bằng tổng đơn? — Một đơn có thể chứa nhiều danh mục.
4. Vì sao dùng SQL Server? — Khóa chính/ngoại, transaction và truy vấn tổng hợp, giúp giữ nhất quán dữ liệu.
5. Vì sao Swing không bị đơ khi đọc SQL? — SwingWorker chạy truy vấn ở luồng nền; giao diện cập nhật trên EDT. Cần benchmark thật mới khẳng định tốc độ.
6. Xuất Excel có dữ liệu thật không? — Xuất từ dữ liệu đã tải của báo cáo SQL, chart dựa trên bảng nguồn. Không tự sinh KPI.
7. Lãi gộp khác lãi ròng thế nào? — Lãi gộp = doanh thu − giá vốn; chưa trừ chi phí khác.
8. AI có quyết định nhập kho không? — Chỉ đề xuất, nhân viên quyết định. Kết quả mô phỏng không chứng minh độ chính xác thực tế.

## 7. Cổng chốt trước khi viết báo cáo chính thức
- [ ] BUILD SUCCESS V5.7.3 trên Windows.
- [ ] [AUDIT SQL] PASS; đủ 12 tháng, đối chiếu [TOTAL].
- [ ] Dashboard và Excel cùng nguồn, cùng kỳ, tổng khớp.
- [ ] Chạy lại launcher lần hai không nhân đôi dữ liệu nền.
- [ ] Thử import hợp lệ và trùng mã; kiểm tra SQL.
- [ ] Thử nhập kho/bán hàng trên DB thử nghiệm; kiểm tra xuất vượt tồn.
- [ ] Đo thời gian mở dashboard, tìm kiếm, nhập 5 dòng, xuất báo cáo bằng đồng hồ hoặc log trên cùng môi trường; ghi rõ kết quả thực tế.
- [ ] Chụp 16 ảnh minh chứng theo danh sách trên.
- [ ] Chốt chức năng đạt/chưa đạt, sao lưu source và DB; mới viết báo cáo 30–39 trang.
