# ẢNH SẢN PHẨM THẬT — NGUỒN VÀ QUYỀN SỬ DỤNG (V2.1)

**Cập nhật ngày 18/11/2026.** Đây là mô tả file ảnh được **tải tại máy người dùng** theo yêu cầu; file ZIP này **chưa chứa ảnh JPG** vì môi trường đóng gói không thể tải ảnh từ Internet.

Ảnh không được AI dựng. Các liên kết sau dẫn đến ảnh chụp thật của model ghi ở cột thứ hai, được cấp phép công khai trên Wikimedia Commons. Khi tải, ứng dụng giảm kích thước cạnh dài tối đa 1200 px, chuyển JPEG và lưu `assets/products/<SKU>.jpg`. Đây là thao tác **biến đổi ảnh**, vì vậy ảnh phái sinh tiếp tục chia sẻ theo **CC BY-SA 4.0** (điều khoản ShareAlike) cùng thông tin ghi công. Cần giữ file này trong gói nộp.

| Mã | Sản phẩm được chụp | Tác giả | Nguồn và giấy phép | Trạng thái |
|---|---|---|---|---|
| MOU001 | Logitech G305 LIGHTSPEED (model tên khu vực khác của G304, màu đen) | Julien Sinan | https://commons.wikimedia.org/wiki/File:Une_souris_Logitech_G305..jpg — CC BY-SA 4.0 | Trình tải có cấu hình; chưa tải trong ZIP |
| MOU005 | Logitech G703 | Slackman12 | https://commons.wikimedia.org/wiki/File:Logitech(G703)_mouse.jpg — CC BY-SA 4.0 | Trình tải có cấu hình; chưa tải trong ZIP |
| MOU006 | Logitech G403 | FASTILY | https://commons.wikimedia.org/wiki/File:Logitech_G403_1_2017-01-01.jpg — CC BY-SA 4.0 | Trình tải có cấu hình; chưa tải trong ZIP |
| MOU008 | Logitech G502 X PLUS bản 2026, trắng/mint | Stan Lee, supplied by Logitech (VRT confirmed) | https://commons.wikimedia.org/wiki/File:2026_G502_X_PLUS_(side_view).jpg — CC BY-SA 4.0 | Trình tải có cấu hình; chưa tải trong ZIP |

**Giấy phép:** https://creativecommons.org/licenses/by-sa/4.0/ (cho phép sao chép, phân phối, biến đổi khi ghi công, liên kết giấy phép, chỉ rõ thay đổi và phân phối bản phái sinh theo giấy phép tương thích). Không có bất kỳ tuyên bố nào rằng tác giả hay nhà sản xuất xác nhận/ủng hộ ứng dụng này.

**Lưu ý độ chính xác:** G304/G305 được Logitech ghi chung ở tài liệu `https://www.logitech.com/content/dam/logitech/en/sustainability/carbon-labeling-messaging/carbon-clarity/pdf/carbon-footprint-g304-g305-lightspeed-gaming-mouse.pdf`; không sử dụng ảnh G305 X Superlight thay G304! G502 X PLUS trong ảnh là màu và phiên bản 2026, không khẳng định đại diện cho mọi phiên bản bán tại cửa hàng. Ảnh G703 do người dùng chụp có chất lượng thấp; không chỉnh ảnh để tạo thông tin không tồn tại.

## Những sản phẩm KHÔNG có ảnh quyền dùng đã xác nhận

- LT001 — ASUS TUF Gaming F15 (2023) FX507VV
- RAM001 — Kingston FURY Beast DDR4 16GB KF432C16BB/16
- SSD001 — Samsung 990 EVO Plus 1TB MZ-V9S1T0BW (**không dùng ảnh 2TB từ Commons để giả là 1TB**)
- MOU002 — Logitech G502 X
- MOU003 — Logitech G102
- MOU004 — Logitech G309 LIGHTSPEED
- MOU007 — Logitech G502 X LIGHTSPEED
- RAM002 — Kingston FURY Beast DDR4 32GB Kit

Trang hãng/nhà bán đã xác nhận model nhưng ảnh thuộc các trang đó chưa có giấy phép phân phối lại được xác minh. Không tải hoặc đóng gói bừa các URL cũ. Mã không có ảnh sẽ hiển thị **Chưa có**; người quản trị có thể bổ sung ảnh đã được phép sử dụng theo mã sản phẩm và bổ sung dòng nguồn ở đây.

## Thực hiện trên Windows

1. Cài JDK 21, kết nối Internet.
2. Nhấp đúp `DOWNLOAD_REAL_IMAGES.bat` (không cần Maven, NetBeans hay SQL Server), hoặc mở phần mềm → Quản lý sản phẩm → **Tải ảnh CC**.
3. Đảm bảo bốn tệp `assets/products/MOU001.jpg`, `MOU005.jpg`, `MOU006.jpg`, `MOU008.jpg` có thật và đúng nội dung; mở ứng dụng hoặc **Làm mới** trang sản phẩm.
4. Mỗi sản phẩm có ảnh sẽ xuất hiện thumbnail trong bảng và ảnh lớn qua nút **Xem ảnh**. Có thể xem tác giả, đường dẫn giấy phép và ghi chú ở ngay giao diện.
5. Nếu lỗi tải (không có Internet, HTTP 429/403, firewall), ứng dụng báo `FAILED` / `LỖI`, không tạo ảnh giả. Có thể tải thủ công từ trang Commons nêu ở trên, đặt đúng mã và giữ nguyên ghi công.
6. Sau khi tải thành công, chạy lại không cần Internet, vì ảnh đã được lưu cục bộ.

**Yêu cầu nghiệm thu ảnh:** mở từng tệp, kiểm tra đúng sản phẩm, kích thước, nguồn, giấy phép, ứng dụng đọc được ảnh; chỉ được đánh dấu PASS sau kiểm tra thực tế.
