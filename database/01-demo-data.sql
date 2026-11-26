-- TECHSTORE MANAGER - DEMO DATASET ONLY; SQL SERVER
-- San pham: ten model co that, gia/ton kho GIA DINH; khach hang va giao dich HOAN TOAN GIA LAP.
-- Chay trong SSMS tren database demo, khong chay tren database san xuat.
-- V2: idempotent seed, KHONG DROP bang, KHONG ghi de du lieu da sua.
-- Khuyen nghi BACKUP DB truoc khi chay.
IF DB_ID(N'TechStoreManagerDemo') IS NULL CREATE DATABASE TechStoreManagerDemo;
GO
USE TechStoreManagerDemo;
GO
IF OBJECT_ID(N'dbo.DemoProducts',N'U') IS NULL
CREATE TABLE dbo.DemoProducts (
 MaSP varchar(20) PRIMARY KEY, TenSanPham nvarchar(220) NOT NULL, DanhMuc nvarchar(80) NOT NULL,
 ThuongHieu nvarchar(80) NOT NULL, GiaNhap decimal(18,0) NOT NULL CHECK(GiaNhap>=0),
 GiaBan decimal(18,0) NOT NULL CHECK(GiaBan>=0), TonDau int NOT NULL CHECK(TonDau>=0),
 TrangNguon nvarchar(1000), HinhAnhURL nvarchar(1000), IsDemo bit NOT NULL DEFAULT(1));
IF OBJECT_ID(N'dbo.DemoCustomers',N'U') IS NULL
CREATE TABLE dbo.DemoCustomers (MaKH varchar(20) PRIMARY KEY, HoTen nvarchar(120) NOT NULL, Email varchar(120), IsSynthetic bit NOT NULL DEFAULT(1));
IF OBJECT_ID(N'dbo.DemoOrders',N'U') IS NULL
CREATE TABLE dbo.DemoOrders (MaDon varchar(20) PRIMARY KEY, MaKH varchar(20) NOT NULL REFERENCES dbo.DemoCustomers(MaKH),
 Ngay date NOT NULL, TrangThai nvarchar(30) NOT NULL, IsSynthetic bit NOT NULL DEFAULT(1));
IF OBJECT_ID(N'dbo.DemoOrderDetails',N'U') IS NULL
CREATE TABLE dbo.DemoOrderDetails (MaDon varchar(20) NOT NULL REFERENCES dbo.DemoOrders(MaDon),
 MaSP varchar(20) NOT NULL REFERENCES dbo.DemoProducts(MaSP), SoLuong int NOT NULL CHECK(SoLuong>0),
 DonGia decimal(18,0) NOT NULL, GiaVon decimal(18,0) NOT NULL,
 PRIMARY KEY(MaDon,MaSP));
IF NOT EXISTS (SELECT 1 FROM dbo.DemoProducts WHERE MaSP=N'LT001')
INSERT dbo.DemoProducts(MaSP,TenSanPham,DanhMuc,ThuongHieu,GiaNhap,GiaBan,TonDau,TrangNguon,HinhAnhURL) VALUES (N'LT001',N'ASUS TUF Gaming F15 (2023) FX507VV',N'Laptop',N'ASUS',20500000,23990000,18,N'https://www.asus.com/laptops/for-gaming/tuf-gaming/asus-tuf-gaming-f15-2023/techspec/',N'');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoProducts WHERE MaSP=N'RAM001')
INSERT dbo.DemoProducts(MaSP,TenSanPham,DanhMuc,ThuongHieu,GiaNhap,GiaBan,TonDau,TrangNguon,HinhAnhURL) VALUES (N'RAM001',N'Kingston FURY Beast DDR4 16GB 3200MT/s KF432C16BB/16',N'RAM',N'Kingston',750000,1090000,70,N'https://www.kingston.com/vn/memory/gaming/kingston-fury-beast-ddr4-memory',N'https://pcbox.vtexassets.com/arquivos/ids/1294104/KF432C16BB1-16_GAL_1.jpg');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoProducts WHERE MaSP=N'SSD001')
INSERT dbo.DemoProducts(MaSP,TenSanPham,DanhMuc,ThuongHieu,GiaNhap,GiaBan,TonDau,TrangNguon,HinhAnhURL) VALUES (N'SSD001',N'Samsung 990 EVO Plus 1TB MZ-V9S1T0BW',N'SSD',N'Samsung',1850000,2390000,48,N'https://www.samsung.com/vn/memory-storage/nvme-ssd/990-evo-plus-1tb-nvme-pcie-gen-4-mz-v9s1t0bw/',N'https://ttgshop.vn/media/product/1071630156_ssd_samsung_990_evo_plus_1tb_2_d431a0750ca14ceead88e9eebdc78ddb.jpg');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoProducts WHERE MaSP=N'MOU001')
INSERT dbo.DemoProducts(MaSP,TenSanPham,DanhMuc,ThuongHieu,GiaNhap,GiaBan,TonDau,TrangNguon,HinhAnhURL) VALUES (N'MOU001',N'Logitech G304 LIGHTSPEED',N'Chuột',N'Logitech',590000,790000,80,N'https://www.logitechg.com/vi-vn/shop/c/gaming-mice',N'https://img14.360buyimg.com/pop/jfs/t1/798/35/3784/282717/5b99cd06E547dc00d/79e66e7c55b59a50.png');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoProducts WHERE MaSP=N'MOU002')
INSERT dbo.DemoProducts(MaSP,TenSanPham,DanhMuc,ThuongHieu,GiaNhap,GiaBan,TonDau,TrangNguon,HinhAnhURL) VALUES (N'MOU002',N'Logitech G502 X',N'Chuột',N'Logitech',1150000,1490000,38,N'https://www.logitechg.com/vi-vn/shop/c/gaming-mice',N'');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoProducts WHERE MaSP=N'MOU003')
INSERT dbo.DemoProducts(MaSP,TenSanPham,DanhMuc,ThuongHieu,GiaNhap,GiaBan,TonDau,TrangNguon,HinhAnhURL) VALUES (N'MOU003',N'Logitech G102',N'Chuột',N'Logitech',285000,450000,85,N'https://www.logitechg.com/vi-vn/shop/c/gaming-mice',N'');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoProducts WHERE MaSP=N'MOU004')
INSERT dbo.DemoProducts(MaSP,TenSanPham,DanhMuc,ThuongHieu,GiaNhap,GiaBan,TonDau,TrangNguon,HinhAnhURL) VALUES (N'MOU004',N'Logitech G309 LIGHTSPEED',N'Chuột',N'Logitech',1150000,1490000,38,N'https://www.logitechg.com/vi-vn/shop/c/gaming-mice',N'');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoProducts WHERE MaSP=N'MOU005')
INSERT dbo.DemoProducts(MaSP,TenSanPham,DanhMuc,ThuongHieu,GiaNhap,GiaBan,TonDau,TrangNguon,HinhAnhURL) VALUES (N'MOU005',N'Logitech G703 LIGHTSPEED',N'Chuột',N'Logitech',1290000,1690000,32,N'https://www.logitechg.com/vi-vn/shop/c/gaming-mice',N'');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoProducts WHERE MaSP=N'MOU006')
INSERT dbo.DemoProducts(MaSP,TenSanPham,DanhMuc,ThuongHieu,GiaNhap,GiaBan,TonDau,TrangNguon,HinhAnhURL) VALUES (N'MOU006',N'Logitech G403',N'Chuột',N'Logitech',850000,1090000,40,N'https://www.logitechg.com/vi-vn/shop/c/gaming-mice',N'');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoProducts WHERE MaSP=N'MOU007')
INSERT dbo.DemoProducts(MaSP,TenSanPham,DanhMuc,ThuongHieu,GiaNhap,GiaBan,TonDau,TrangNguon,HinhAnhURL) VALUES (N'MOU007',N'Logitech G502 X LIGHTSPEED',N'Chuột',N'Logitech',2090000,2590000,29,N'https://www.logitechg.com/vi-vn/shop/c/gaming-mice',N'');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoProducts WHERE MaSP=N'MOU008')
INSERT dbo.DemoProducts(MaSP,TenSanPham,DanhMuc,ThuongHieu,GiaNhap,GiaBan,TonDau,TrangNguon,HinhAnhURL) VALUES (N'MOU008',N'Logitech G502 X PLUS',N'Chuột',N'Logitech',2690000,3290000,26,N'https://www.logitechg.com/vi-vn/shop/c/gaming-mice',N'');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoProducts WHERE MaSP=N'RAM002')
INSERT dbo.DemoProducts(MaSP,TenSanPham,DanhMuc,ThuongHieu,GiaNhap,GiaBan,TonDau,TrangNguon,HinhAnhURL) VALUES (N'RAM002',N'Kingston FURY Beast DDR4 32GB Kit 3200MT/s',N'RAM',N'Kingston',1450000,1890000,46,N'https://www.kingston.com/vn/memory/gaming/kingston-fury-beast-ddr4-memory',N'');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoCustomers WHERE MaKH=N'DEMO001')
INSERT dbo.DemoCustomers(MaKH,HoTen,Email) VALUES (N'DEMO001',N'Huỳnh Anh Minh',N'demo.customer001@example.com');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoCustomers WHERE MaKH=N'DEMO002')
INSERT dbo.DemoCustomers(MaKH,HoTen,Email) VALUES (N'DEMO002',N'Phan Tuấn Hà',N'demo.customer002@example.com');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoCustomers WHERE MaKH=N'DEMO003')
INSERT dbo.DemoCustomers(MaKH,HoTen,Email) VALUES (N'DEMO003',N'Bùi Ngọc Trang',N'demo.customer003@example.com');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoCustomers WHERE MaKH=N'DEMO004')
INSERT dbo.DemoCustomers(MaKH,HoTen,Email) VALUES (N'DEMO004',N'Lý Minh Lan',N'demo.customer004@example.com');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoCustomers WHERE MaKH=N'DEMO005')
INSERT dbo.DemoCustomers(MaKH,HoTen,Email) VALUES (N'DEMO005',N'Đặng Hải Bình',N'demo.customer005@example.com');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoCustomers WHERE MaKH=N'DEMO006')
INSERT dbo.DemoCustomers(MaKH,HoTen,Email) VALUES (N'DEMO006',N'Dương Khánh Ngân',N'demo.customer006@example.com');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoCustomers WHERE MaKH=N'DEMO007')
INSERT dbo.DemoCustomers(MaKH,HoTen,Email) VALUES (N'DEMO007',N'Võ Quốc Hưng',N'demo.customer007@example.com');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoCustomers WHERE MaKH=N'DEMO008')
INSERT dbo.DemoCustomers(MaKH,HoTen,Email) VALUES (N'DEMO008',N'Hồ Ngọc Vy',N'demo.customer008@example.com');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoCustomers WHERE MaKH=N'DEMO009')
INSERT dbo.DemoCustomers(MaKH,HoTen,Email) VALUES (N'DEMO009',N'Phạm Gia Long',N'demo.customer009@example.com');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoCustomers WHERE MaKH=N'DEMO010')
INSERT dbo.DemoCustomers(MaKH,HoTen,Email) VALUES (N'DEMO010',N'Ngô Nhật Châu',N'demo.customer010@example.com');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoCustomers WHERE MaKH=N'DEMO011')
INSERT dbo.DemoCustomers(MaKH,HoTen,Email) VALUES (N'DEMO011',N'Lê Thanh Phúc',N'demo.customer011@example.com');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoCustomers WHERE MaKH=N'DEMO012')
INSERT dbo.DemoCustomers(MaKH,HoTen,Email) VALUES (N'DEMO012',N'Mai Đức Huyền',N'demo.customer012@example.com');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoCustomers WHERE MaKH=N'DEMO013')
INSERT dbo.DemoCustomers(MaKH,HoTen,Email) VALUES (N'DEMO013',N'Trần Hoàng Yến',N'demo.customer013@example.com');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoCustomers WHERE MaKH=N'DEMO014')
INSERT dbo.DemoCustomers(MaKH,HoTen,Email) VALUES (N'DEMO014',N'Đỗ Phương Mai',N'demo.customer014@example.com');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoCustomers WHERE MaKH=N'DEMO015')
INSERT dbo.DemoCustomers(MaKH,HoTen,Email) VALUES (N'DEMO015',N'Nguyễn Minh Dũng',N'demo.customer015@example.com');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoCustomers WHERE MaKH=N'DEMO016')
INSERT dbo.DemoCustomers(MaKH,HoTen,Email) VALUES (N'DEMO016',N'Huỳnh Anh Quân',N'demo.customer016@example.com');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoCustomers WHERE MaKH=N'DEMO017')
INSERT dbo.DemoCustomers(MaKH,HoTen,Email) VALUES (N'DEMO017',N'Phan Tuấn Khang',N'demo.customer017@example.com');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoCustomers WHERE MaKH=N'DEMO018')
INSERT dbo.DemoCustomers(MaKH,HoTen,Email) VALUES (N'DEMO018',N'Bùi Ngọc An',N'demo.customer018@example.com');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoCustomers WHERE MaKH=N'DEMO019')
INSERT dbo.DemoCustomers(MaKH,HoTen,Email) VALUES (N'DEMO019',N'Lý Minh Minh',N'demo.customer019@example.com');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoCustomers WHERE MaKH=N'DEMO020')
INSERT dbo.DemoCustomers(MaKH,HoTen,Email) VALUES (N'DEMO020',N'Đặng Hải Hà',N'demo.customer020@example.com');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoCustomers WHERE MaKH=N'DEMO021')
INSERT dbo.DemoCustomers(MaKH,HoTen,Email) VALUES (N'DEMO021',N'Dương Khánh Trang',N'demo.customer021@example.com');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoCustomers WHERE MaKH=N'DEMO022')
INSERT dbo.DemoCustomers(MaKH,HoTen,Email) VALUES (N'DEMO022',N'Võ Quốc Lan',N'demo.customer022@example.com');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoCustomers WHERE MaKH=N'DEMO023')
INSERT dbo.DemoCustomers(MaKH,HoTen,Email) VALUES (N'DEMO023',N'Hồ Ngọc Bình',N'demo.customer023@example.com');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoCustomers WHERE MaKH=N'DEMO024')
INSERT dbo.DemoCustomers(MaKH,HoTen,Email) VALUES (N'DEMO024',N'Phạm Gia Ngân',N'demo.customer024@example.com');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoCustomers WHERE MaKH=N'DEMO025')
INSERT dbo.DemoCustomers(MaKH,HoTen,Email) VALUES (N'DEMO025',N'Ngô Nhật Hưng',N'demo.customer025@example.com');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoCustomers WHERE MaKH=N'DEMO026')
INSERT dbo.DemoCustomers(MaKH,HoTen,Email) VALUES (N'DEMO026',N'Lê Thanh Vy',N'demo.customer026@example.com');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoCustomers WHERE MaKH=N'DEMO027')
INSERT dbo.DemoCustomers(MaKH,HoTen,Email) VALUES (N'DEMO027',N'Mai Đức Long',N'demo.customer027@example.com');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoCustomers WHERE MaKH=N'DEMO028')
INSERT dbo.DemoCustomers(MaKH,HoTen,Email) VALUES (N'DEMO028',N'Trần Hoàng Châu',N'demo.customer028@example.com');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoCustomers WHERE MaKH=N'DEMO029')
INSERT dbo.DemoCustomers(MaKH,HoTen,Email) VALUES (N'DEMO029',N'Đỗ Phương Phúc',N'demo.customer029@example.com');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoCustomers WHERE MaKH=N'DEMO030')
INSERT dbo.DemoCustomers(MaKH,HoTen,Email) VALUES (N'DEMO030',N'Nguyễn Minh Huyền',N'demo.customer030@example.com');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0001')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0001',N'DEMO021',N'2026-06-03',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0002')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0002',N'DEMO011',N'2026-07-11',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0003')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0003',N'DEMO026',N'2026-04-28',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0004')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0004',N'DEMO005',N'2026-10-01',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0005')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0005',N'DEMO027',N'2026-07-25',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0006')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0006',N'DEMO007',N'2026-10-05',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0007')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0007',N'DEMO024',N'2026-05-16',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0008')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0008',N'DEMO002',N'2026-09-04',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0009')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0009',N'DEMO016',N'2026-05-04',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0010')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0010',N'DEMO029',N'2026-10-07',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0011')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0011',N'DEMO009',N'2026-02-11',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0012')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0012',N'DEMO010',N'2026-09-12',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0013')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0013',N'DEMO019',N'2026-01-26',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0014')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0014',N'DEMO001',N'2026-06-10',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0015')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0015',N'DEMO026',N'2026-03-29',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0016')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0016',N'DEMO026',N'2026-01-02',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0017')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0017',N'DEMO027',N'2026-04-05',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0018')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0018',N'DEMO015',N'2026-01-06',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0019')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0019',N'DEMO003',N'2026-07-31',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0020')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0020',N'DEMO013',N'2026-10-17',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0021')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0021',N'DEMO023',N'2026-10-14',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0022')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0022',N'DEMO023',N'2026-06-18',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0023')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0023',N'DEMO018',N'2026-02-21',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0024')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0024',N'DEMO004',N'2026-06-14',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0025')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0025',N'DEMO027',N'2026-08-05',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0026')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0026',N'DEMO003',N'2026-11-08',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0027')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0027',N'DEMO006',N'2026-01-31',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0028')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0028',N'DEMO012',N'2026-10-02',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0029')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0029',N'DEMO023',N'2026-09-06',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0030')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0030',N'DEMO029',N'2026-05-10',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0031')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0031',N'DEMO009',N'2026-04-24',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0032')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0032',N'DEMO025',N'2026-09-27',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0033')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0033',N'DEMO010',N'2026-06-27',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0034')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0034',N'DEMO015',N'2026-09-19',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0035')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0035',N'DEMO015',N'2026-10-10',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0036')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0036',N'DEMO025',N'2026-09-09',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0037')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0037',N'DEMO005',N'2026-07-22',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0038')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0038',N'DEMO007',N'2026-04-25',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0039')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0039',N'DEMO026',N'2026-10-04',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0040')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0040',N'DEMO014',N'2026-08-12',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0041')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0041',N'DEMO020',N'2026-09-22',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0042')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0042',N'DEMO009',N'2026-07-24',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0043')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0043',N'DEMO002',N'2026-03-01',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0044')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0044',N'DEMO007',N'2026-01-07',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0045')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0045',N'DEMO012',N'2026-02-15',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0046')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0046',N'DEMO024',N'2026-08-07',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0047')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0047',N'DEMO025',N'2026-06-16',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0048')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0048',N'DEMO018',N'2026-07-31',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0049')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0049',N'DEMO012',N'2026-03-21',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0050')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0050',N'DEMO007',N'2026-02-18',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0051')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0051',N'DEMO026',N'2026-03-26',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0052')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0052',N'DEMO020',N'2026-06-30',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0053')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0053',N'DEMO022',N'2026-03-03',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0054')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0054',N'DEMO025',N'2026-10-07',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0055')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0055',N'DEMO029',N'2026-03-13',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0056')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0056',N'DEMO024',N'2026-08-18',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0057')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0057',N'DEMO027',N'2026-07-17',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0058')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0058',N'DEMO001',N'2026-10-26',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0059')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0059',N'DEMO003',N'2026-03-21',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0060')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0060',N'DEMO020',N'2026-09-06',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0061')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0061',N'DEMO022',N'2026-05-14',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0062')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0062',N'DEMO020',N'2026-05-20',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0063')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0063',N'DEMO028',N'2026-02-18',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0064')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0064',N'DEMO012',N'2026-09-10',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0065')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0065',N'DEMO002',N'2026-08-12',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0066')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0066',N'DEMO014',N'2026-07-10',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0067')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0067',N'DEMO011',N'2026-06-28',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0068')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0068',N'DEMO028',N'2026-08-23',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0069')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0069',N'DEMO018',N'2026-06-09',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0070')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0070',N'DEMO003',N'2026-02-19',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0071')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0071',N'DEMO011',N'2026-03-13',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0072')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0072',N'DEMO008',N'2026-06-27',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0073')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0073',N'DEMO015',N'2026-04-28',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0074')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0074',N'DEMO012',N'2026-01-01',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0075')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0075',N'DEMO027',N'2026-03-20',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0076')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0076',N'DEMO019',N'2026-07-09',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0077')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0077',N'DEMO010',N'2026-08-11',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0078')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0078',N'DEMO005',N'2026-08-13',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0079')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0079',N'DEMO016',N'2026-01-21',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0080')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0080',N'DEMO003',N'2026-09-13',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0081')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0081',N'DEMO023',N'2026-03-24',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0082')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0082',N'DEMO015',N'2026-07-23',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0083')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0083',N'DEMO018',N'2026-02-06',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0084')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0084',N'DEMO016',N'2026-02-14',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0085')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0085',N'DEMO029',N'2026-08-20',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0086')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0086',N'DEMO012',N'2026-05-25',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0087')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0087',N'DEMO007',N'2026-09-29',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0088')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0088',N'DEMO023',N'2026-09-17',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0089')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0089',N'DEMO003',N'2026-06-30',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0090')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0090',N'DEMO003',N'2026-01-29',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0091')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0091',N'DEMO028',N'2026-04-12',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0092')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0092',N'DEMO019',N'2026-06-21',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0093')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0093',N'DEMO009',N'2026-06-03',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0094')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0094',N'DEMO021',N'2026-03-07',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0095')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0095',N'DEMO016',N'2026-10-09',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0096')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0096',N'DEMO008',N'2026-09-05',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0097')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0097',N'DEMO012',N'2026-10-25',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0098')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0098',N'DEMO002',N'2026-05-16',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0099')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0099',N'DEMO010',N'2026-04-01',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrders WHERE MaDon=N'DH0100')
INSERT dbo.DemoOrders(MaDon,MaKH,Ngay,TrangThai) VALUES (N'DH0100',N'DEMO022',N'2026-03-05',N'HOAN_THANH');
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0001' AND MaSP=N'MOU007')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0001',N'MOU007',2,2590000,2090000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0002' AND MaSP=N'MOU006')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0002',N'MOU006',1,1090000,850000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0003' AND MaSP=N'MOU006')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0003',N'MOU006',2,1090000,850000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0004' AND MaSP=N'RAM002')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0004',N'RAM002',2,1890000,1450000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0005' AND MaSP=N'SSD001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0005',N'SSD001',2,2390000,1850000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0006' AND MaSP=N'SSD001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0006',N'SSD001',1,2390000,1850000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0007' AND MaSP=N'RAM001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0007',N'RAM001',1,1090000,750000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0008' AND MaSP=N'SSD001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0008',N'SSD001',2,2390000,1850000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0009' AND MaSP=N'RAM001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0009',N'RAM001',1,1090000,750000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0010' AND MaSP=N'MOU004')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0010',N'MOU004',1,1490000,1150000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0010' AND MaSP=N'RAM001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0010',N'RAM001',1,1090000,750000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0011' AND MaSP=N'SSD001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0011',N'SSD001',1,2390000,1850000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0012' AND MaSP=N'RAM001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0012',N'RAM001',1,1090000,750000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0013' AND MaSP=N'MOU007')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0013',N'MOU007',1,2590000,2090000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0014' AND MaSP=N'MOU001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0014',N'MOU001',2,790000,590000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0014' AND MaSP=N'RAM002')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0014',N'RAM002',2,1890000,1450000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0015' AND MaSP=N'MOU001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0015',N'MOU001',1,790000,590000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0015' AND MaSP=N'MOU005')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0015',N'MOU005',1,1690000,1290000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0016' AND MaSP=N'MOU003')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0016',N'MOU003',2,450000,285000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0017' AND MaSP=N'LT001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0017',N'LT001',1,23990000,20500000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0018' AND MaSP=N'SSD001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0018',N'SSD001',1,2390000,1850000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0019' AND MaSP=N'MOU001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0019',N'MOU001',1,790000,590000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0020' AND MaSP=N'MOU008')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0020',N'MOU008',2,3290000,2690000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0021' AND MaSP=N'SSD001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0021',N'SSD001',1,2390000,1850000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0022' AND MaSP=N'RAM001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0022',N'RAM001',1,1090000,750000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0022' AND MaSP=N'MOU005')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0022',N'MOU005',1,1690000,1290000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0023' AND MaSP=N'MOU008')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0023',N'MOU008',1,3290000,2690000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0023' AND MaSP=N'RAM002')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0023',N'RAM002',1,1890000,1450000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0024' AND MaSP=N'MOU004')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0024',N'MOU004',1,1490000,1150000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0025' AND MaSP=N'MOU001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0025',N'MOU001',1,790000,590000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0026' AND MaSP=N'MOU007')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0026',N'MOU007',1,2590000,2090000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0026' AND MaSP=N'MOU001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0026',N'MOU001',2,790000,590000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0027' AND MaSP=N'MOU006')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0027',N'MOU006',1,1090000,850000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0027' AND MaSP=N'LT001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0027',N'LT001',1,23990000,20500000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0028' AND MaSP=N'MOU003')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0028',N'MOU003',1,450000,285000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0029' AND MaSP=N'MOU004')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0029',N'MOU004',1,1490000,1150000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0029' AND MaSP=N'MOU008')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0029',N'MOU008',2,3290000,2690000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0030' AND MaSP=N'MOU001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0030',N'MOU001',2,790000,590000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0031' AND MaSP=N'LT001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0031',N'LT001',1,23990000,20500000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0032' AND MaSP=N'MOU006')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0032',N'MOU006',1,1090000,850000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0033' AND MaSP=N'RAM001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0033',N'RAM001',2,1090000,750000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0034' AND MaSP=N'RAM002')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0034',N'RAM002',2,1890000,1450000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0034' AND MaSP=N'RAM001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0034',N'RAM001',1,1090000,750000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0035' AND MaSP=N'LT001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0035',N'LT001',1,23990000,20500000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0036' AND MaSP=N'MOU001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0036',N'MOU001',1,790000,590000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0036' AND MaSP=N'MOU003')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0036',N'MOU003',2,450000,285000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0037' AND MaSP=N'MOU007')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0037',N'MOU007',2,2590000,2090000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0038' AND MaSP=N'MOU004')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0038',N'MOU004',1,1490000,1150000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0039' AND MaSP=N'MOU002')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0039',N'MOU002',1,1490000,1150000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0040' AND MaSP=N'RAM001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0040',N'RAM001',1,1090000,750000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0041' AND MaSP=N'MOU004')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0041',N'MOU004',2,1490000,1150000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0042' AND MaSP=N'MOU006')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0042',N'MOU006',1,1090000,850000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0043' AND MaSP=N'MOU008')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0043',N'MOU008',1,3290000,2690000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0043' AND MaSP=N'MOU004')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0043',N'MOU004',1,1490000,1150000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0044' AND MaSP=N'LT001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0044',N'LT001',1,23990000,20500000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0045' AND MaSP=N'RAM002')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0045',N'RAM002',1,1890000,1450000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0045' AND MaSP=N'MOU008')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0045',N'MOU008',1,3290000,2690000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0046' AND MaSP=N'MOU004')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0046',N'MOU004',2,1490000,1150000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0046' AND MaSP=N'MOU003')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0046',N'MOU003',1,450000,285000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0047' AND MaSP=N'MOU008')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0047',N'MOU008',2,3290000,2690000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0047' AND MaSP=N'RAM001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0047',N'RAM001',1,1090000,750000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0048' AND MaSP=N'MOU007')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0048',N'MOU007',1,2590000,2090000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0049' AND MaSP=N'MOU003')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0049',N'MOU003',1,450000,285000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0050' AND MaSP=N'MOU003')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0050',N'MOU003',1,450000,285000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0050' AND MaSP=N'MOU006')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0050',N'MOU006',1,1090000,850000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0051' AND MaSP=N'MOU003')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0051',N'MOU003',1,450000,285000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0052' AND MaSP=N'MOU006')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0052',N'MOU006',1,1090000,850000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0052' AND MaSP=N'LT001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0052',N'LT001',1,23990000,20500000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0053' AND MaSP=N'MOU004')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0053',N'MOU004',1,1490000,1150000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0054' AND MaSP=N'MOU008')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0054',N'MOU008',2,3290000,2690000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0054' AND MaSP=N'MOU002')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0054',N'MOU002',1,1490000,1150000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0055' AND MaSP=N'MOU003')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0055',N'MOU003',2,450000,285000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0056' AND MaSP=N'RAM002')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0056',N'RAM002',1,1890000,1450000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0057' AND MaSP=N'MOU002')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0057',N'MOU002',1,1490000,1150000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0057' AND MaSP=N'MOU005')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0057',N'MOU005',1,1690000,1290000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0058' AND MaSP=N'MOU005')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0058',N'MOU005',1,1690000,1290000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0059' AND MaSP=N'MOU004')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0059',N'MOU004',1,1490000,1150000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0060' AND MaSP=N'SSD001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0060',N'SSD001',1,2390000,1850000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0061' AND MaSP=N'MOU006')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0061',N'MOU006',1,1090000,850000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0062' AND MaSP=N'MOU004')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0062',N'MOU004',1,1490000,1150000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0063' AND MaSP=N'MOU008')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0063',N'MOU008',1,3290000,2690000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0064' AND MaSP=N'RAM002')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0064',N'RAM002',1,1890000,1450000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0065' AND MaSP=N'RAM001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0065',N'RAM001',2,1090000,750000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0065' AND MaSP=N'MOU007')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0065',N'MOU007',1,2590000,2090000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0066' AND MaSP=N'SSD001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0066',N'SSD001',1,2390000,1850000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0067' AND MaSP=N'MOU005')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0067',N'MOU005',2,1690000,1290000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0068' AND MaSP=N'SSD001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0068',N'SSD001',1,2390000,1850000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0069' AND MaSP=N'RAM001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0069',N'RAM001',1,1090000,750000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0070' AND MaSP=N'MOU007')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0070',N'MOU007',1,2590000,2090000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0071' AND MaSP=N'MOU004')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0071',N'MOU004',2,1490000,1150000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0072' AND MaSP=N'MOU007')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0072',N'MOU007',1,2590000,2090000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0073' AND MaSP=N'LT001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0073',N'LT001',2,23990000,20500000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0074' AND MaSP=N'MOU008')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0074',N'MOU008',1,3290000,2690000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0075' AND MaSP=N'MOU008')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0075',N'MOU008',1,3290000,2690000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0076' AND MaSP=N'MOU001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0076',N'MOU001',2,790000,590000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0077' AND MaSP=N'LT001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0077',N'LT001',1,23990000,20500000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0077' AND MaSP=N'MOU007')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0077',N'MOU007',1,2590000,2090000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0078' AND MaSP=N'MOU001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0078',N'MOU001',1,790000,590000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0079' AND MaSP=N'LT001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0079',N'LT001',1,23990000,20500000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0080' AND MaSP=N'MOU003')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0080',N'MOU003',1,450000,285000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0080' AND MaSP=N'MOU008')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0080',N'MOU008',1,3290000,2690000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0081' AND MaSP=N'RAM001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0081',N'RAM001',1,1090000,750000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0082' AND MaSP=N'RAM002')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0082',N'RAM002',2,1890000,1450000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0082' AND MaSP=N'RAM001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0082',N'RAM001',1,1090000,750000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0083' AND MaSP=N'MOU003')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0083',N'MOU003',1,450000,285000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0083' AND MaSP=N'MOU005')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0083',N'MOU005',1,1690000,1290000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0084' AND MaSP=N'MOU006')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0084',N'MOU006',1,1090000,850000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0085' AND MaSP=N'MOU004')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0085',N'MOU004',1,1490000,1150000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0085' AND MaSP=N'MOU005')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0085',N'MOU005',1,1690000,1290000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0086' AND MaSP=N'MOU008')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0086',N'MOU008',1,3290000,2690000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0087' AND MaSP=N'SSD001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0087',N'SSD001',2,2390000,1850000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0087' AND MaSP=N'RAM002')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0087',N'RAM002',1,1890000,1450000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0088' AND MaSP=N'RAM001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0088',N'RAM001',1,1090000,750000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0089' AND MaSP=N'RAM002')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0089',N'RAM002',1,1890000,1450000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0090' AND MaSP=N'MOU008')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0090',N'MOU008',1,3290000,2690000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0091' AND MaSP=N'MOU002')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0091',N'MOU002',1,1490000,1150000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0092' AND MaSP=N'MOU001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0092',N'MOU001',1,790000,590000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0093' AND MaSP=N'SSD001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0093',N'SSD001',1,2390000,1850000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0094' AND MaSP=N'MOU008')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0094',N'MOU008',1,3290000,2690000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0095' AND MaSP=N'RAM002')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0095',N'RAM002',1,1890000,1450000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0095' AND MaSP=N'MOU005')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0095',N'MOU005',1,1690000,1290000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0096' AND MaSP=N'MOU001')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0096',N'MOU001',2,790000,590000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0097' AND MaSP=N'RAM002')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0097',N'RAM002',1,1890000,1450000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0098' AND MaSP=N'MOU007')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0098',N'MOU007',1,2590000,2090000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0098' AND MaSP=N'MOU004')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0098',N'MOU004',1,1490000,1150000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0099' AND MaSP=N'MOU006')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0099',N'MOU006',1,1090000,850000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0099' AND MaSP=N'MOU007')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0099',N'MOU007',2,2590000,2090000);
IF NOT EXISTS (SELECT 1 FROM dbo.DemoOrderDetails WHERE MaDon=N'DH0100' AND MaSP=N'MOU003')
INSERT dbo.DemoOrderDetails(MaDon,MaSP,SoLuong,DonGia,GiaVon) VALUES (N'DH0100',N'MOU003',1,450000,285000);
-- Dashboard: So sanh doanh thu - loi nhuan gop theo thang (du lieu GIA LAP)
SELECT CONVERT(char(7),o.Ngay,120) AS Thang,
 COUNT(DISTINCT o.MaDon) AS SoDon,
 SUM(d.SoLuong*d.DonGia) AS DoanhThu,
 SUM(d.SoLuong*(d.DonGia-d.GiaVon)) AS LoiNhuanGop
FROM dbo.DemoOrders o JOIN dbo.DemoOrderDetails d ON d.MaDon=o.MaDon
WHERE o.TrangThai=N'HOAN_THANH'
GROUP BY CONVERT(char(7),o.Ngay,120) ORDER BY Thang;
-- Doi chieu ton kho
SELECT p.MaSP,p.TenSanPham,p.TonDau, COALESCE(SUM(d.SoLuong),0) AS DaBan,
 p.TonDau-COALESCE(SUM(d.SoLuong),0) AS TonCuoi
FROM dbo.DemoProducts p LEFT JOIN dbo.DemoOrderDetails d ON p.MaSP=d.MaSP
GROUP BY p.MaSP,p.TenSanPham,p.TonDau ORDER BY p.MaSP;
-- Top san pham ban chay
SELECT TOP 10 p.TenSanPham, SUM(d.SoLuong) AS SoLuongBan, SUM(d.SoLuong*d.DonGia) AS DoanhThu
FROM dbo.DemoOrderDetails d JOIN dbo.DemoProducts p ON p.MaSP=d.MaSP
GROUP BY p.TenSanPham ORDER BY SoLuongBan DESC;
