# TECHSTORE MANAGER V4.1.5 — DỮ LIỆU SẢN PHẨM CÓ NGUỒN & BỘ THU THẬP WEB

## Điểm nâng cấp

- 28 dòng tham chiếu model sản phẩm, 10 nhóm hàng, 13 hãng, mỗi dòng có URL hãng sản xuất hoặc trang thông tin sản phẩm chính thức (được tra cứu bằng tìm kiếm web vào 23/11/2026).
- 100 dòng thuộc bộ sản phẩm trước đó **được giữ trong danh sách cần kiểm duyệt**, không tự nhập vì phần lớn chỉ có link tới *danh mục* thay vì URL sản phẩm cụ thể, một số tên cần xác minh tính tồn tại/model.
- `00_TAO_DANH_MUC_SAN_PHAM.bat`: xuất CSV import mẫu ngay, **không cần Internet**; dữ liệu tham chiếu đã được tra cứu web, không phải kết quả crawl online của script tại máy người dùng.
- `01_THU_THAP_THONG_TIN_ONLINE.bat`: **có Internet**, chỉ thử đọc các trang nguồn HTTPS đã liệt kê. Kiểm tra robots.txt, giới hạn tốc độ ≥2 giây/trang, chỉ đọc cấu trúc JSON-LD `Product` nếu khớp tên và không chuyển qua miền không được phép. Nếu bị chặn, ghi log và **giữ mẫu nền**; không vượt captcha, login hay chặn robots.
- Xuất `SAN_PHAM.csv` (đúng 16 cột trình nhập Java) + `WEB_SOURCE_AUDIT.csv` (dấu vết, trạng thái từng nguồn) + `manifest.json`.
- **KHÔNG gửi truy vấn INSERT/UPDATE/DELETE tới SQL; KHÔNG tự tải ảnh; KHÔNG coi giá online bằng ngoại tệ là giá VND.**

## Lựa chọn an toàn cho đề tài

Bộ sản phẩm được đưa vào trạng thái `DangKinhDoanh=0`, `LoaiDuLieu=DEMO`, `GiaNhap=0`, `GiaBan=0`, `TonDau=0`, `BaoHanhThang=0`. **Các số 0 là dấu hiệu chưa có dữ liệu nhà bán hàng, không phải số giá/stock/bảo hành thực tế**. Hãy xác nhận biến thể, mã SKU thật, nhà cung cấp, giá và số tồn thực tế trước khi kích hoạt bán.

## Sử dụng trong TECHSTORE MANAGER (sau khi SQL đã chạy ổn định)

1. Sao lưu CSDL `TechStoreManagerDemo` trước khi nhập. Nếu bạn vẫn đang lỗi migration số 05/BaoHanhThang, **đừng nhập dữ liệu, hãy hoàn thành và nghiệm thu SQL trước**.
2. Nhấp `00_TAO_DANH_MUC_SAN_PHAM.bat` để xem các dòng tham khảo có nguồn (hoặc dùng file sẵn ở `tools/web_catalog/output/SAN_PHAM.csv`).
3. Xem file `WEB_SOURCE_AUDIT.csv`: `MODEL_FAMILY` và `MODEL_VARIANT_CHECK` cần kiểm tra biến thể cụ thể (nếu không, sản phẩm chỉ là dòng sản phẩm, chưa đủ tiêu chí bán).
4. Dùng Excel sửa nội dung, giá và tồn có chứng cứ. **Giữ nguyên tên các cột và lưu CSV UTF-8 (BOM)** hoặc dùng Excel được cung cấp. Nếu chưa xác nhận, để trạng thái kinh doanh = 0.
5. TECHSTORE MANAGER → **Sản phẩm** → **Nhập Excel + ảnh** → chọn `SAN_PHAM.csv` / `SAN_PHAM.xlsx` → xem trước → Xác nhận nhập.
6. Mặc định SKUs trùng được bỏ qua. **Không nhập lại toàn bộ dữ liệu để thử lỗi nếu SQL đang thiếu bảng.**
7. Không dùng tên file ảnh khớp SKU để kết luận ảnh hợp pháp; cần bản quyền, nguồn và đúng biến thể. Ảnh trên trang hãng không mặc nhiên cho phép tải và phát hành lại.

## Tập dữ liệu 100 dòng V3.1 trước đó

`tools/web_catalog/sources/LEGACY_100_CHUA_KIEM_DUYET.csv`: đây là **dữ liệu tham khảo chờ kiểm duyệt**, chưa tự gộp vào gói chuẩn vì có model mới/cũ và link danh mục chung, chưa có bằng chứng xác nhận đủ cho từng SKU.

## Giải thích với giảng viên

- Dữ liệu **catalog** lấy từ nguồn công khai để mô phỏng bài toán quản lý mặt hàng, không thay cho dữ liệu giao dịch của cửa hàng.
- Hệ thống có dấu vết nguồn (`TrangNguon`), loại dữ liệu DEMO, hạn chế trùng SKU và chế độ xem trước trước khi ghi SQL.
- Bộ thu thập không là công cụ cào hàng loạt bất chấp robots hoặc quyền nội dung. Hạn chế: nhà sản xuất dùng JavaScript có thể không cung cấp JSON-LD đầy đủ; những trang bị chặn sẽ không được cào.
- Kết quả cuối cần kiểm thử lại import bằng SQL Server thực và Windows 11 (chưa nghiệm thu trong môi trường hiện tại).
