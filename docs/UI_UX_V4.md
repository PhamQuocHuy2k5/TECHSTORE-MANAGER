# UI_UX_V4 — Java Swing/FlatLaf

## Phong cách
Premium Dark-Navy sidebar + Light Surface: NAVY `#0F1B31`, BLUE `#2463EB`, background `#F4F7FC`, cyan và cảnh báo màu đỏ. Cố gắng giữ tỷ lệ ổn định cho laptop 1366×768 và 1920×1080, layout Swing (không giả CSS responsive).

## Thực hiện mã thật trong V4
- `UIManager` với button arc/component arc/alternating row color, giảm cảm giác Swing mặc định khi FlatLaf có sẵn.
- Sidebar mới **Kiểm định mô hình**, không truy vấn SQL khi mở tab này.
- 3 thẻ KPI: mô hình tốt nhất validation, MAE, WAPE. Tất cả ghi nhãn thử nghiệm và giới hạn.
- Bảng gồm baseline, Random Forest trên validation/test, nguồn DEMO rõ.
- Tab Actual vs Predicted đọc từ file PNG sinh bởi Python; KHÔNG phải ảnh AI giả.
- Empty state nếu chưa có kết quả train, lỗi dễ hiểu nếu file bị hỏng.

Ảnh giao diện do Swing chạy qua Xvfb Linux:
`docs/evidence/v40/real-java-ml-lab-linux-demo.png`.

## Chưa nghiệm thu
Màn hình 1366×768 Windows HiDPI, FlatLaf thực được Maven tải, độ tương phản ở chế độ Windows Dark, bàn phím/đọc màn hình, thao tác với SQL kết nối thật.
