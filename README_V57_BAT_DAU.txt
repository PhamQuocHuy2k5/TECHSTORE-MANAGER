TECHSTORE MANAGER V5.7 — ENTERPRISE DEMO 2026

1. Dong ung dung cu. Giai nen ZIP vao thu muc moi (khong ghi de V5.6).
2. Neu CSDL hien co du lieu that, sao luu SQL Server truoc khi chay.
3. Chay START_TECHSTORE_DEMO.bat. Day la lenh CHU DONG cho phep them du lieu MO PHONG vao CSDL dang cau hinh.
   Launcher dung Java 21, Maven, SQL JDBC va config cu neu tim thay.
   Neu SQL/schema khong san sang, launcher dung va in loi; khong tu xoa hay reset DB.
4. Seeder nap catalog 128 SKU tham khao neu chua co (transaction catalog rieng), sau do tao/bo sung 12000 don, 3000 khach va 24 nha cung cap DEMO trong transaction.
   Chay lai chi bo sung phan thieu; giu don M26 da co, khong ghi de. Don va khach co ma trung voi van hanh thi dung.
   Phieu nhap kho DEMO rieng, khong tang TonDau kho van hanh; tinh phan nhap bo sung dua tren du lieu M26 da co.
   Nha cung cap DEMO nam trong bang rieng, khong pha tron danh muc nha cung cap van hanh.
5. Khi seed thanh cong, launcher mo app o che do DEMO 2026. Xem Tong quan, Bieu do, San pham, Nha cung cap, Don hang, Phieu nhap, Ton kho, Nhat ky (tab bien dong DEMO), AI kho va AI kinh doanh.
   Ngay tham chieu AI: 31/12/2026 (mo phong). Khong thay doi ngay Windows.
   Muon chay khong seed: 00_CHAY_TECHSTORE_PREMIUM.bat.
6. Kiem tra SQL bang database/18-V57-VERIFY-ENTERPRISE-DEMO.sql (chi doc).

QUY MO KE HOACH: 12.000 don hoan thanh, 3.000 khach, 24 NCC gia lap. 128 SKU catalog (13 danh muc, 13 thuong hieu); neu DB co SKU DEMO cu, con so co the lon hon.
Fresh offline plan: 32.621 dong ban, 69.211 san pham ban, 1.461 phieu nhap va 113 phieu ton dau, 5.136 ton cuoi; 10 het, 20 sap het. Tat ca la mo phong, khong phai doanh thu that.
CSV trong docs/v57_demo_preview la ke hoach OFFLINE moi hoan toan, khong phai export SQL va khong can import lai.
So lieu tren SQL co the khac do giu du lieu cu. Khong doi IsSynthetic=1 thanh du lieu that.

GIOI HAN: Chua kiem thu Maven/Windows/SQL Server live. Chua co phan he kho vi tri, kiem ke, tra hang, dieu chinh, cong no, tai khoan phan quyen day du. Xuat kho mo phong duoc bieu dien bang dong ban da hoan thanh (khong tao trung phieu xuat lam giam ton hai lan). Chua benchmark UI 12.000 don tren may nguoi dung. Khong tu tao du lieu cho phan he chua co.
Config local neu chay tu OneDrive: %USERPROFILE%\TECHSTORE_MANAGER_V57_ENTERPRISE_LOCAL\config.properties
