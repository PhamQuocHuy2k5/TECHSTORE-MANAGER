# TECHSTORE — Bo anh san pham that theo SKU (V4.1.7 candidate pipeline)

## Hien trang
- Da co 12 duong dan tra cuu thong tin san pham cua hang (Logitech, ASUS, Kingston, Samsung).
- **Khong co JPG san pham chinh hang nao duoc dinh kem san trong goi nay**: moi truong dong goi khong co duong tai anh truc tiep. Khong duoc goi cac thumbnail AI la anh that.
- Chuong trinh download chi tao **ung vien anh that** trong `tools/real_photo_pipeline/REVIEW_FIRST/<SKU>/`, chua tu nhan duyet hoac phat hanh.
- Anh phai qua kiem tra dung model, mau/variant va quyen su dung truoc khi copy vao `assets/products`.

## Trinh tu
1. Trong `C:\Users\Admin\TECHSTORE_MANAGER_V415`, sao luu source va database hien dang hoat dong truoc khi ghi de code (khuyen nghi thao tac tren ban sao du an).
2. Sao chep `02_TAI_ANH_SAN_PHAM_THAT.bat`, `03_DUYET_VA_NHAP_ANH.bat` va thu muc `tools/real_photo_pipeline` vao thu muc du an.
3. Neu may chua co Pillow: `py -3 -m pip install Pillow`. Sau do nhap dup `02_TAI_ANH_SAN_PHAM_THAT.bat`.
4. Mo `PHOTO_REVIEW.csv` va tung anh trong `REVIEW_FIRST`. Neu anh khac model, watermark, sai mau hoac khong ro quyen su dung -> KHONG nhap.
5. Chi sao chep file da duyet vao `assets/products/` (vi du `MOU001.jpg`, `MOU001_2.jpg`). Khong ghi de anh cu khi chua sao luu.
6. Mo lai Java Desktop: thumbnail va xem anh theo SKU trong app se tu doc file tren o dia; khong can reset SQL.

## Vi sao can duyet anh?
Cac trang hang cho thay anh that nhung nhieu khi `og:image` la banner bo suu tap, nguoi dung phai xac minh dung bien the. Viec anh hien thi tren web khong dong nghia co giay phep sao chep/phat hanh. Goi nay khong xac nhan quyen su dung.

## 12 SKU
`LT001`, `MOU001`...`MOU008`, `RAM001`, `RAM002`, `SSD001`. Nguon xem file `tools/real_photo_pipeline/PRODUCT_SOURCES.csv`. `RAM001`, `RAM002`, `LT001` la trang dong san pham, can doi chieu part number.

## Cac diem giup bai noi bat so voi game trang tri
- **Thu thach ban hang (gamification)**: tinh KPI tren don hang do nguoi dung thao tac, tach doanh thu demo; huy chuong cho ky nang, khong tao don ao.
- **Phieu kiem tra laptop / phu kien**: serial, hang, bao hanh va lich su giao dich.
- **Phan quyen va audit trail**: giao dich co the truy vet.
- **Product gallery**: anh 360 (neu co quyen) / anh da duyet / thong so theo loai may.

**Chua thuc hien**: dong bo 12/12 anh that vao SQL laptop, kiem thu downloader tren Internet may ban, xac minh giay phep. Bao cao dung trang thai thuc te.
