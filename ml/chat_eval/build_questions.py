"""Curated, repeatable Vietnamese question-to-intent evaluation; not LLM answer grading."""
from pathlib import Path
import csv
items={
'REVENUE':[
'Doanh thu hôm nay bao nhiêu','Lợi nhuận tháng này thế nào','Lãi gộp tháng trước','Đơn hàng hoàn thành quý này','Giá vốn bán hàng theo năm',
'So sánh doanh số tháng 8 và tháng 9','Doanh thu 7 ngày qua','Tỷ lệ lợi nhuận gộp theo năm','Tháng này bán ra được bao nhiêu tiền','Tổng tiền các đơn hàng',
'Cho biết doanh thu cuối tuần','Lợi nhuận gộp của cửa hàng','Tổng doanh thu tháng 10','Bao nhiêu đơn hàng trong năm','Tình hình doanh số quý 4'],
'TOP':[
'Top 5 sản phẩm bán chạy','Hàng nào bán nhiều nhất','Cho tôi top sản phẩm trong tháng','Top 10 theo số lượng bán','Liệt kê mặt hàng bán chạy',
'Sản phẩm bán nhiều tuần trước','Top doanh thu các sản phẩm','Top 3 mẫu chuột được bán','Thống kê hàng bán chạy nhất','Các sản phẩm top đầu',
'Top bán chạy của quý','Sản phẩm nào bán nhiều ngày qua','Cho xem top 5 theo tháng','Danh sách sản phẩm bán chạy','Hàng nào bán nhiều nhất trong năm'],
'INVENTORY':[
'Còn bao nhiêu hàng tồn kho','Sản phẩm nào sắp hết','Mặt hàng hết hàng','Tình trạng kho hiện tại','Tồn kho của sản phẩm',
'SKU nào có tồn kho thấp','Liệt kê hàng sắp hết','Cửa hàng còn bao nhiêu hàng','Số lượng hàng trong kho','Kiểm tra tồn kho theo SKU',
'Các sản phẩm hết hàng','Tồn kho còn bao nhiêu','Hàng nào có nguy cơ sắp hết','Danh sách tồn kho','Cho xem các mã có tồn kho'],
'RESTOCK':[
'Nên nhập sản phẩm nào','Dự báo nhu cầu tuần sau','Ưu tiên nhập hàng theo tồn','Hãy gợi ý nhập thêm chuột','Mặt hàng nào nên nhập thêm',
'Bao nhiêu hàng nên nhập','Dự báo thiếu hàng tuần tới','Đặt hàng thêm sản phẩm nào','Ưu tiên nhập nhóm RAM','Nhu cầu dự báo tháng sau',
'Dự báo nhu cầu phụ kiện','Nên nhập thêm SSD không','Gợi ý số lượng nhập thêm','Có nên nhập thêm hàng không','Ưu tiên nhập hàng nào'],
'MARKETING':[
'Chiến dịch marketing hàng tồn','Khuyến mãi cho chuột bán chậm','Hàng nào cần đẩy tồn','Sản phẩm bán chậm cần marketing','Đề xuất giảm giá',
'Lập kế hoạch marketing tuần sau','Gợi ý combo hàng tồn','Chiến dịch quảng bá hàng bán chậm','Sản phẩm nào nên khuyến mãi','Nên đẩy tồn kho sản phẩm nào',
'Chạy marketing cho RAM','Có cần giảm giá sản phẩm tồn lâu','Tạo ý tưởng chiến dịch','Đề xuất marketing danh mục','Chiến dịch giảm giá cuối năm'],
'AGE':[
'Khách theo nhóm tuổi','Độ tuổi khách hàng','Nhóm khách trẻ mua gì','Phân tích khách theo tuổi','Tuổi người mua phổ biến',
'Nhóm tuổi 18 đến 24 thích gì','Các nhóm tuổi mua nhiều nhất','Khách hàng độ tuổi nào mua RAM','Thống kê theo nhóm tuổi','Phân tích độ tuổi người mua',
'Khách trẻ quan tâm danh mục nào','Nhóm tuổi nào mua laptop','Tỷ lệ khách theo tuổi','Thống kê tuổi khách','Thông tin nhóm tuổi khách hàng'],
'PRODUCTS':[
'Có bao nhiêu sản phẩm','Danh mục đang có','Danh sách thương hiệu','Cho xem SKU','Thống kê số sản phẩm',
'Các danh mục hiện có','Sản phẩm đang kinh doanh','Số SKU hoạt động','Tôi cần xem thương hiệu','Thông tin danh mục của cửa hàng',
'SKU có trong hệ thống','Danh sách sản phẩm','Thương hiệu nào đã thêm','Các sản phẩm đang bán','Cửa hàng có những danh mục nào'],
'REPORTS':[
'Lập lịch báo cáo','Xuất báo cáo định kỳ','Báo cáo tự động gửi lúc nào','Cho biết cách lập lịch','Xuất báo cáo tháng tự động',
'Lập lịch hàng tuần','Cấu hình báo cáo tự động','Tạo báo cáo định kỳ','Tôi muốn xuất báo cáo','Cách bật lịch xuất báo cáo',
'Đổi giờ lập lịch','Tự động xuất báo cáo quý','Hướng dẫn xuất báo cáo','Báo cáo định kỳ theo năm','Cho biết lịch xuất báo cáo'],
}
# Every question has an explicit intended label. Some intentionally ambiguous questions may fail;
# benchmark reports that failure, rather than treating all generated labels as correct by fiat.
out=Path(__file__).with_name('questions.csv')
with out.open('w',encoding='utf-8',newline='') as f:
 w=csv.writer(f);w.writerow(['expected','question'])
 for expected,qs in items.items():
  for q in qs:w.writerow([expected,q])
print('written',sum(map(len,items.values())),out)
