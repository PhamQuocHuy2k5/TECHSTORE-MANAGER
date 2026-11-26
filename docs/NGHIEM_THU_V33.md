# V3.3 — Nhật ký kiểm thử (chỉ offline)

Ngày cập nhật: 21/11/2026.

- javac Java 21 cho tất cả lớp nguồn: PASS.
- V3.3 pure rules, safe discount, consent gating, Excel workbook, Java2D charts: 37/37 PASS.
- V3.2 statistical advisor: 26/26 PASS.
- V3.1 Excel+ảnh import: 14/14 PASS.
- V3.0 & V2 offline self-tests, dữ liệu DEMO: PASS.
- Các bảng mới: file SQL `07-market-intelligence.sql` được kiểm tra nội dung/cú pháp tĩnh; CHƯA thực thi trên SQL Server.
- V3.3 Windows GUI/NetBeans: CHƯA chạy tại máy người dùng.
- V3.3 dữ liệu bán thực tế, tự nguyện, consent: CHƯA kiểm thử tích hợp SQL Server.
- V3.3 kết quả marketing/độ tuổi: không đủ nguồn khảo sát thực để xác nhận nhận định thị trường; không khai báo có khảo sát thật.

Cần nghiệm thu TC33-01 đến TC33-12 trên máy Windows:
1. Sau sao lưu, chạy migration 07 hai lần không xóa dữ liệu.
2. Mở V3.3 không lỗi thư viện, kết nối SQL Server.
3. Lọc 30/90/180 ngày và cờ DEMO thay đổi đúng tổng.
4. So sánh doanh thu/ngày số lượng bán theo query SSMS.
5. Kiểm tra SKU hết và bán chậm; giải thích được ngưỡng.
6. Dữ liệu dự báo không đủ thì không đề xuất nhập.
7. Bấm xem kế hoạch marketing, kiểm tra không tự hạ giá.
8. Lưu khảo sát có consent; thiếu consent phải bị từ chối.
9. Thêm nhóm tuổi cho khách thật; không cho gán tuổi bịa cho khách DEMO.
10. Các nhóm <5 khách không hiển thị kết quả tuổi.
11. Thấy đầy đủ 7 biểu đồ Java, không crash khi dữ liệu trống.
12. Xuất Excel 8 sheet và biểu đồ; mở được trong Microsoft Excel.

**Không được đánh dấu các TC trên là PASS trước khi có bằng chứng thực tế.**

## Giao diện trực quan
- Khởi động Swing V3.3 trên Linux/Xvfb: PASS (cửa sổ xuất hiện). Ảnh `docs/evidence/v33/linux-no-sql.png` cho thấy SQL Server KHÔNG khả dụng; không được sử dụng làm bằng chứng truy vấn SQL thành công.
- Java2D xuất ảnh kiểm tra bố cục 7 biểu đồ từ fixture TỰ TẠO (không phải ảnh giao diện SQL chạy): `docs/evidence/v33/chart-styles-TEST-DATA.png`.
- SQL trực tiếp và Windows NetBeans: BLOCKED (không có máy/môi trường SQL Server của người dùng tại đây).
