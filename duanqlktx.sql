-- DuAnQLKTX | MySQL 8 / MariaDB (XAMPP)
-- Nhập bằng phpMyAdmin. Tạo tài khoản đầu tiên trong Đăng ký.
-- Mật khẩu PBKDF2, không lưu bản rõ. Ngày đầu tháng biểu diễn kỳ thanh toán.
-- MaPhong chứa tên phòng duy nhất; MaToa là khóa nội bộ, giao diện dùng TenToa.
SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS duanqlktx CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE duanqlktx;

CREATE TABLE IF NOT EXISTS ToaNha (
    MaToa varchar(50) NOT NULL PRIMARY KEY,
    TenToa varchar(150) NOT NULL UNIQUE,
    SoTang int NOT NULL CHECK (SoTang >= 1),
    GhiChu varchar(10) NOT NULL CHECK (GhiChu IN ('Nam', 'Nữ'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS Phong (
    MaPhong varchar(50) NOT NULL PRIMARY KEY,
    MaToa varchar(50) NOT NULL,
    Tang int NOT NULL CHECK (Tang >= 1),
    SucChua int NOT NULL CHECK (SucChua >= 1),
    TienPhong bigint NOT NULL CHECK (TienPhong >= 0),
    TrangThai varchar(50) NOT NULL,
    FOREIGN KEY (MaToa) REFERENCES ToaNha(MaToa)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS SinhVien (
    MaSV varchar(50) NOT NULL PRIMARY KEY,
    HoTen varchar(150) NOT NULL,
    NgaySinh date NOT NULL,
    DiaChi varchar(300) NOT NULL,
    GioiTinh varchar(20) NOT NULL,
    DienThoai varchar(20) NOT NULL,
    Lop varchar(50) NOT NULL,
    CCCD varchar(12) NOT NULL UNIQUE CHECK (CCCD REGEXP '^[0-9]{12}$')
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS NhanVien (
    MaNV varchar(50) NOT NULL PRIMARY KEY,
    HoTen varchar(150) NOT NULL,
    NgaySinh date NOT NULL,
    DiaChi varchar(300) NOT NULL,
    GioiTinh varchar(20) NOT NULL,
    DienThoai varchar(20) NOT NULL,
    ChucVu varchar(150) NOT NULL,
    TrangThai varchar(50) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS TaiKhoan (
    TenDangNhap varchar(100) NOT NULL PRIMARY KEY,
    HoTen varchar(150) NOT NULL,
    MatKhauHash varchar(255) NOT NULL,
    TrangThai varchar(50) NOT NULL,
    MaNV varchar(50) NULL,
    UNIQUE (MaNV),
    FOREIGN KEY (MaNV) REFERENCES NhanVien(MaNV)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS HopDong (
    MaHD varchar(50) NOT NULL PRIMARY KEY,
    MaSV varchar(50) NOT NULL,
    MaPhong varchar(50) NOT NULL,
    NgayLap date NOT NULL,
    DaiDien varchar(150) NOT NULL,
    TienCoc bigint NOT NULL DEFAULT 0 CHECK (TienCoc >= 0),
    ChuKy varchar(20) NOT NULL DEFAULT 'Tháng' CHECK (ChuKy='Tháng'),
    NgayBatDau date NOT NULL,
    NgayKetThuc date NOT NULL,
    NgayNgung date NULL,
    TrangThai varchar(50) NOT NULL,
    CHECK (NgayKetThuc >= NgayBatDau),
    INDEX IX_HopDong_Phong (MaPhong, NgayBatDau, NgayKetThuc),
    INDEX IX_HopDong_SV (MaSV, NgayBatDau),
    FOREIGN KEY (MaSV) REFERENCES SinhVien(MaSV),
    FOREIGN KEY (MaPhong) REFERENCES Phong(MaPhong)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS ViPham (
    MaVP varchar(50) NOT NULL PRIMARY KEY,
    MaSV varchar(50) NOT NULL,
    TenPhong varchar(100) NOT NULL,
    NgayViPham date NOT NULL,
    NoiDung text NOT NULL,
    HinhThuc varchar(255) NOT NULL,
    FOREIGN KEY (MaSV) REFERENCES SinhVien(MaSV)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS ThietBi (
    MaTB varchar(50) NOT NULL PRIMARY KEY,
    TenTB varchar(150) NOT NULL,
    MaPhong varchar(50) NOT NULL,
    SoLuong int NOT NULL CHECK (SoLuong >= 1),
    TinhTrang varchar(150) NOT NULL,
    FOREIGN KEY (MaPhong) REFERENCES Phong(MaPhong)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS YeuCauSuaChua (
    MaYC varchar(50) NOT NULL PRIMARY KEY,
    MaTB varchar(50) NOT NULL,
    NoiDung TEXT NOT NULL,
    NgayYeuCau date NOT NULL,
    TrangThai varchar(50) NOT NULL,
    FOREIGN KEY (MaTB) REFERENCES ThietBi(MaTB)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS DichVu (
    MaDV varchar(50) NOT NULL PRIMARY KEY,
    TenDV varchar(150) NOT NULL,
    DonGia bigint NOT NULL CHECK (DonGia >= 0),
    TrangThai varchar(50) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS DangKyDichVu (
    MaDK varchar(50) NOT NULL PRIMARY KEY,
    MaSV varchar(50) NULL,
    MaPhong varchar(50) NULL,
    MaDV varchar(50) NOT NULL,
    TuThang date NOT NULL CHECK (DAY(TuThang) = 1),
    DenThang date NOT NULL CHECK (DAY(DenThang) = 1),
    DonGia bigint NOT NULL CHECK (DonGia >= 0),
    CHECK (DenThang >= TuThang),
    CHECK ((MaSV IS NULL AND MaPhong IS NOT NULL) OR (MaSV IS NOT NULL AND MaPhong IS NULL)),
    UNIQUE (MaPhong, MaDV, TuThang),
    FOREIGN KEY (MaPhong) REFERENCES Phong(MaPhong),
    UNIQUE (MaSV, MaDV, TuThang),
    FOREIGN KEY (MaSV) REFERENCES SinhVien(MaSV),
    FOREIGN KEY (MaDV) REFERENCES DichVu(MaDV)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS PhuongTien (
    MaPT varchar(50) NOT NULL PRIMARY KEY,
    BienSo varchar(50) NOT NULL,
    MaSV varchar(50) NOT NULL,
    LoaiXe varchar(150) NOT NULL,
    TuThang date NOT NULL CHECK (DAY(TuThang) = 1),
    DenThang date NOT NULL CHECK (DAY(DenThang) = 1),
    DonGia bigint NOT NULL CHECK (DonGia >= 0),
    CHECK (DenThang >= TuThang),
    FOREIGN KEY (MaSV) REFERENCES SinhVien(MaSV)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS DienNuoc (
    MaDienNuoc varchar(50) NOT NULL PRIMARY KEY,
    MaPhong varchar(50) NOT NULL,
    Thang date NOT NULL CHECK (DAY(Thang) = 1),
    DienCu bigint NOT NULL CHECK (DienCu >= 0),
    DienMoi bigint NOT NULL CHECK (DienMoi >= 0),
    NuocCu bigint NOT NULL CHECK (NuocCu >= 0),
    NuocMoi bigint NOT NULL CHECK (NuocMoi >= 0),
    GiaDien bigint NOT NULL CHECK (GiaDien >= 0),
    GiaNuoc bigint NOT NULL CHECK (GiaNuoc >= 0),
    CHECK (DienMoi >= DienCu AND NuocMoi >= NuocCu),
    UNIQUE (MaPhong, Thang),
    FOREIGN KEY (MaPhong) REFERENCES Phong(MaPhong)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS HoaDon (
    MaHD varchar(50) NOT NULL PRIMARY KEY,
    MaPhong varchar(50) NOT NULL,
    Thang date NOT NULL CHECK (DAY(Thang) = 1),
    TienPhong bigint NOT NULL CHECK (TienPhong >= 0),
    TienDien bigint NOT NULL CHECK (TienDien >= 0),
    TienNuoc bigint NOT NULL CHECK (TienNuoc >= 0),
    TienDV bigint NOT NULL CHECK (TienDV >= 0),
    TrangThai varchar(50) NOT NULL,
    TongTien bigint GENERATED ALWAYS AS (TienPhong + TienDien + TienNuoc + TienDV) STORED,
    UNIQUE (MaPhong, Thang),
    FOREIGN KEY (MaPhong, Thang) REFERENCES DienNuoc(MaPhong, Thang)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS KhoanChi (
    MaChi varchar(50) NOT NULL PRIMARY KEY,
    NoiDung TEXT NOT NULL,
    NgayChi date NOT NULL,
    SoTien bigint NOT NULL CHECK (SoTien >= 1),
    LoaiChi varchar(150) NOT NULL,
    MaNV varchar(50) NULL,
    MaToa varchar(50) NULL,
    FOREIGN KEY (MaNV) REFERENCES NhanVien(MaNV),
    FOREIGN KEY (MaToa) REFERENCES ToaNha(MaToa)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Đồng bộ khi hai cửa sổ cùng cập nhật và giữ số thứ tự kể cả khi xóa dòng.
CREATE TABLE IF NOT EXISTS PhienBan (
    ID int PRIMARY KEY,
    LanGhi bigint NOT NULL
) ENGINE=InnoDB;
INSERT IGNORE INTO PhienBan VALUES (1,0);
CREATE TABLE IF NOT EXISTS SoThuTu (
    LoaiMa varchar(12) PRIMARY KEY,
    SoTiepTheo bigint NOT NULL
) ENGINE=InnoDB;

SET NAMES utf8mb4;
SET @themCot=IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='HopDong' AND column_name='NgayNgung'),
    'SELECT 1','ALTER TABLE HopDong ADD COLUMN NgayNgung DATE NULL');
PREPARE themCot FROM @themCot;
EXECUTE themCot;
DEALLOCATE PREPARE themCot;
SET @themCot=IF(EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='DangKyDichVu' AND column_name='DaNgung'),
    'SELECT 1','ALTER TABLE DangKyDichVu ADD COLUMN DaNgung BOOLEAN NOT NULL DEFAULT FALSE');
PREPARE themCot FROM @themCot;
EXECUTE themCot;
DEALLOCATE PREPARE themCot;
START TRANSACTION;
SELECT LanGhi INTO @phien FROM PhienBan WHERE ID=1 FOR UPDATE;
UPDATE HopDong SET TrangThai=CASE
    WHEN TrangThai='Hủy' THEN 'Đã hủy'
    WHEN TrangThai='Thanh lý' OR NgayKetThuc<CURDATE() THEN 'Đã hết hạn'
    ELSE 'Đang hiệu lực' END
WHERE TrangThai IN ('Hiệu lực','Thanh lý','Hủy');
UPDATE PhienBan SET LanGhi=LanGhi+1 WHERE ID=1 AND ROW_COUNT()>0;
COMMIT;

-- Dữ liệu minh họa. Chỉ thêm khi các bảng nghiệp vụ trống, giữ nguyên tài khoản.
START TRANSACTION;
SELECT LanGhi INTO @phien FROM PhienBan WHERE ID=1 FOR UPDATE;
SET @mau = NOT EXISTS(SELECT 1 FROM ToaNha)
    AND NOT EXISTS(SELECT 1 FROM Phong)
    AND NOT EXISTS(SELECT 1 FROM SinhVien)
    AND NOT EXISTS(SELECT 1 FROM NhanVien)
    AND NOT EXISTS(SELECT 1 FROM HopDong)
    AND NOT EXISTS(SELECT 1 FROM ViPham)
    AND NOT EXISTS(SELECT 1 FROM ThietBi)
    AND NOT EXISTS(SELECT 1 FROM YeuCauSuaChua)
    AND NOT EXISTS(SELECT 1 FROM DichVu)
    AND NOT EXISTS(SELECT 1 FROM DangKyDichVu)
    AND NOT EXISTS(SELECT 1 FROM PhuongTien)
    AND NOT EXISTS(SELECT 1 FROM DienNuoc)
    AND NOT EXISTS(SELECT 1 FROM HoaDon)
    AND NOT EXISTS(SELECT 1 FROM KhoanChi)
    AND NOT EXISTS(SELECT 1 FROM SoThuTu);
SET @ky=DATE_FORMAT(CURDATE(),'%Y-%m-01');
SET @cuoi=LAST_DAY(@ky + INTERVAL 5 MONTH);
SET @den=@ky + INTERVAL 2 MONTH;
INSERT INTO ToaNha(MaToa,TenToa,SoTang,GhiChu)
    SELECT 'TOA001','Tòa A',4,'Nam' WHERE @mau
    UNION ALL
    SELECT 'TOA002','Tòa B',5,'Nữ' WHERE @mau
    UNION ALL
    SELECT 'TOA003','Tòa C',5,'Nam' WHERE @mau
    UNION ALL
    SELECT 'TOA004','Tòa D',5,'Nữ' WHERE @mau;
INSERT INTO Phong(MaPhong,MaToa,Tang,SucChua,TienPhong,TrangThai)
    SELECT 'A101','TOA001',1,4,1200000,'Hoạt động' WHERE @mau
    UNION ALL
    SELECT 'A102','TOA001',1,6,1500000,'Hoạt động' WHERE @mau
    UNION ALL
    SELECT 'B201','TOA002',2,4,1200000,'Hoạt động' WHERE @mau
    UNION ALL
    SELECT 'C101','TOA003',1,4,1000000,'Hoạt động' WHERE @mau
    UNION ALL
    SELECT 'C102','TOA003',1,4,1100000,'Hoạt động' WHERE @mau
    UNION ALL
    SELECT 'C202','TOA003',2,4,1200000,'Hoạt động' WHERE @mau
    UNION ALL
    SELECT 'C203','TOA003',2,4,1300000,'Hoạt động' WHERE @mau
    UNION ALL
    SELECT 'D101','TOA004',1,4,1050000,'Hoạt động' WHERE @mau
    UNION ALL
    SELECT 'D102','TOA004',1,4,1150000,'Hoạt động' WHERE @mau
    UNION ALL
    SELECT 'D202','TOA004',2,4,1250000,'Hoạt động' WHERE @mau
    UNION ALL
    SELECT 'D203','TOA004',2,4,1350000,'Hoạt động' WHERE @mau;
INSERT INTO SinhVien(MaSV,HoTen,NgaySinh,DiaChi,GioiTinh,DienThoai,Lop,CCCD)
    SELECT 'SV001','Nguyễn Minh An','2005-03-18','Hà Nội','Nam','0900000001','CNTT01','000000000001' WHERE @mau
    UNION ALL
    SELECT 'SV002','Trần Thu Hà','2005-08-09','Hải Phòng','Nữ','0900000002','KT02','000000000002' WHERE @mau
    UNION ALL
    SELECT 'SV003','Lê Văn Bình','2006-02-10','Hà Nam','Nam','0900000003','CNTT01','000000000003' WHERE @mau
    UNION ALL
    SELECT 'SV004','Vũ Anh Tú','2006-05-20','Bắc Ninh','Nam','0900000004','CNTT02','000000000004' WHERE @mau
    UNION ALL
    SELECT 'SV100','Phan Minh Đức','2004-01-10','Hà Nội','Nam','0900000200','CNTT01','000000000100' WHERE @mau
    UNION ALL
    SELECT 'SV101','Mai Ngọc Anh','2005-02-11','Hải Dương','Nữ','0900000201','CNTT02','000000000101' WHERE @mau
    UNION ALL
    SELECT 'SV102','Đỗ Quang Huy','2006-03-12','Huế','Nam','0900000202','CNTT03','000000000102' WHERE @mau
    UNION ALL
    SELECT 'SV103','Lê Thảo Vy','2004-04-13','Đà Nẵng','Nữ','0900000203','CNTT04','000000000103' WHERE @mau
    UNION ALL
    SELECT 'SV104','Vũ Gia Bảo','2005-05-14','Bắc Ninh','Nam','0900000204','CNTT05','000000000104' WHERE @mau
    UNION ALL
    SELECT 'SV105','Đinh Khánh Linh','2006-06-15','Ninh Bình','Nữ','0900000205','CNTT06','000000000105' WHERE @mau
    UNION ALL
    SELECT 'SV106','Trịnh Tuấn Anh','2004-07-16','Hải Phòng','Nam','0900000206','CNTT07','000000000106' WHERE @mau
    UNION ALL
    SELECT 'SV107','Hồ Mai Phương','2005-08-17','Quảng Ninh','Nữ','0900000207','CNTT08','000000000107' WHERE @mau
    UNION ALL
    SELECT 'SV108','Bùi Gia Minh','2004-01-11','Hà Nội','Nam','0900000408','KT01','000000000108' WHERE @mau
    UNION ALL
    SELECT 'SV109','Nguyễn Hà My','2005-02-12','Huế','Nữ','0900000409','CNTT02','000000000109' WHERE @mau
    UNION ALL
    SELECT 'SV110','Mai Đức Nam','2006-03-13','Đà Nẵng','Nam','0900000410','QTKD03','000000000110' WHERE @mau
    UNION ALL
    SELECT 'SV111','Trần Thanh Thảo','2004-04-14','Hải Phòng','Nữ','0900000411','KT01','000000000111' WHERE @mau
    UNION ALL
    SELECT 'SV112','Lê Nhật Anh','2005-05-15','Hà Nội','Nam','0900000412','CNTT02','000000000112' WHERE @mau
    UNION ALL
    SELECT 'SV113','Lâm Ngọc Diệp','2006-06-16','Huế','Nữ','0900000413','QTKD03','000000000113' WHERE @mau
    UNION ALL
    SELECT 'SV114','Phạm Hải Đăng','2004-07-17','Đà Nẵng','Nam','0900000414','KT01','000000000114' WHERE @mau
    UNION ALL
    SELECT 'SV115','Cao Thu Trang','2005-08-18','Hải Phòng','Nữ','0900000415','CNTT02','000000000115' WHERE @mau
    UNION ALL
    SELECT 'SV116','Hà Trung Kiên','2006-09-19','Hà Nội','Nam','0900000416','QTKD03','000000000116' WHERE @mau
    UNION ALL
    SELECT 'SV117','Lê Bảo Ngọc','2004-10-20','Huế','Nữ','0900000417','KT01','000000000117' WHERE @mau
    UNION ALL
    SELECT 'SV118','Phan Hoàng Long','2005-11-21','Đà Nẵng','Nam','0900000418','CNTT02','000000000118' WHERE @mau
    UNION ALL
    SELECT 'SV119','Đỗ Thùy Dương','2006-12-22','Hải Phòng','Nữ','0900000419','QTKD03','000000000119' WHERE @mau;
INSERT INTO NhanVien(MaNV,HoTen,NgaySinh,DiaChi,GioiTinh,DienThoai,ChucVu,TrangThai)
    SELECT 'NV001','Phạm Mai Lan','1990-02-11','Hà Nội','Nữ','0900000011','Quản lý','Đang làm' WHERE @mau
    UNION ALL
    SELECT 'NV100','Đặng Hữu Hải','1996-12-22','Hà Nội','Nam','0900000300','Bảo vệ','Đang làm' WHERE @mau
    UNION ALL
    SELECT 'NV101','Trần Hải Yến','1995-12-22','Hải Dương','Nữ','0900000301','Kế toán','Đang làm' WHERE @mau
    UNION ALL
    SELECT 'NV102','Bùi Đức Long','1994-12-22','Huế','Nam','0900000302','Kỹ thuật','Đang làm' WHERE @mau
    UNION ALL
    SELECT 'NV103','Đào Thu Hằng','1993-12-22','Đà Nẵng','Nữ','0900000303','Quản lý','Đang làm' WHERE @mau
    UNION ALL
    SELECT 'NV104','Nguyễn Quốc Việt','1992-12-22','Bắc Ninh','Nam','0900000304','Bảo vệ','Đang làm' WHERE @mau
    UNION ALL
    SELECT 'NV105','Hà Ngọc Anh','1991-12-22','Ninh Bình','Nữ','0900000305','Kế toán','Đang làm' WHERE @mau
    UNION ALL
    SELECT 'NV106','Lê Anh Khoa','1990-12-22','Hải Phòng','Nam','0900000306','Kỹ thuật','Đang làm' WHERE @mau
    UNION ALL
    SELECT 'NV107','Lưu Mỹ Duyên','1989-12-22','Quảng Ninh','Nữ','0900000307','Quản lý','Đang làm' WHERE @mau;
INSERT INTO HopDong(MaHD,MaSV,MaPhong,NgayLap,DaiDien,TienCoc,ChuKy,NgayBatDau,NgayKetThuc,TrangThai)
    SELECT 'HD001','SV001','A101',@ky,'Phạm Mai Lan',500000,'Tháng',@ky,@cuoi,'Đang hiệu lực' WHERE @mau
    UNION ALL
    SELECT 'HD002','SV002','B201',@ky,'Phạm Mai Lan',500000,'Tháng',@ky,@cuoi,'Đang hiệu lực' WHERE @mau
    UNION ALL
    SELECT 'HD003','SV003','A101',@ky,'Phạm Mai Lan',500000,'Tháng',@ky,@cuoi,'Đang hiệu lực' WHERE @mau
    UNION ALL
    SELECT 'HD004','SV004','A102',@ky,'Phạm Mai Lan',500000,'Tháng',@ky + INTERVAL 1 MONTH,@cuoi,'Đang hiệu lực' WHERE @mau
    UNION ALL
    SELECT 'HD005','SV100','C101',CURDATE(),'Ban quản lý ký túc xá',500000,'Tháng',CURDATE(),CURDATE() + INTERVAL 6 MONTH,'Đang hiệu lực' WHERE @mau
    UNION ALL
    SELECT 'HD006','SV101','D101',CURDATE(),'Ban quản lý ký túc xá',500000,'Tháng',CURDATE(),CURDATE() + INTERVAL 7 MONTH,'Đang hiệu lực' WHERE @mau
    UNION ALL
    SELECT 'HD007','SV102','C102',CURDATE(),'Ban quản lý ký túc xá',500000,'Tháng',CURDATE(),CURDATE() + INTERVAL 8 MONTH,'Đang hiệu lực' WHERE @mau
    UNION ALL
    SELECT 'HD008','SV103','D102',CURDATE(),'Ban quản lý ký túc xá',500000,'Tháng',CURDATE(),CURDATE() + INTERVAL 6 MONTH,'Đang hiệu lực' WHERE @mau
    UNION ALL
    SELECT 'HD009','SV104','C202',CURDATE(),'Ban quản lý ký túc xá',500000,'Tháng',CURDATE(),CURDATE() + INTERVAL 7 MONTH,'Đang hiệu lực' WHERE @mau
    UNION ALL
    SELECT 'HD010','SV105','D202',CURDATE(),'Ban quản lý ký túc xá',500000,'Tháng',CURDATE(),CURDATE() + INTERVAL 8 MONTH,'Đang hiệu lực' WHERE @mau
    UNION ALL
    SELECT 'HD011','SV106','C203',CURDATE(),'Ban quản lý ký túc xá',500000,'Tháng',CURDATE(),CURDATE() + INTERVAL 6 MONTH,'Đang hiệu lực' WHERE @mau
    UNION ALL
    SELECT 'HD012','SV107','D203',CURDATE(),'Ban quản lý ký túc xá',500000,'Tháng',CURDATE(),CURDATE() + INTERVAL 7 MONTH,'Đang hiệu lực' WHERE @mau
    UNION ALL
    SELECT 'HD013','SV108','A101',CURDATE(),'Phạm Mai Lan',500000,'Tháng',CURDATE(),@cuoi,'Đang hiệu lực' WHERE @mau
    UNION ALL
    SELECT 'HD014','SV109','D101',CURDATE(),'Phạm Mai Lan',500000,'Tháng',CURDATE(),@cuoi,'Đang hiệu lực' WHERE @mau
    UNION ALL
    SELECT 'HD015','SV110','A102',CURDATE(),'Phạm Mai Lan',500000,'Tháng',CURDATE(),@cuoi,'Đang hiệu lực' WHERE @mau
    UNION ALL
    SELECT 'HD016','SV111','D102',CURDATE(),'Phạm Mai Lan',500000,'Tháng',CURDATE(),@cuoi,'Đang hiệu lực' WHERE @mau
    UNION ALL
    SELECT 'HD017','SV112','A102',CURDATE(),'Phạm Mai Lan',500000,'Tháng',CURDATE(),@cuoi,'Đang hiệu lực' WHERE @mau
    UNION ALL
    SELECT 'HD018','SV113','D202',CURDATE(),'Phạm Mai Lan',500000,'Tháng',CURDATE(),@cuoi,'Đang hiệu lực' WHERE @mau
    UNION ALL
    SELECT 'HD019','SV114','A101',CURDATE(),'Phạm Mai Lan',500000,'Tháng',CURDATE(),@cuoi,'Đang hiệu lực' WHERE @mau
    UNION ALL
    SELECT 'HD020','SV115','D203',CURDATE(),'Phạm Mai Lan',500000,'Tháng',CURDATE(),@cuoi,'Đang hiệu lực' WHERE @mau;
INSERT INTO ViPham(MaVP,MaSV,TenPhong,NgayViPham,NoiDung,HinhThuc)
    SELECT 'VP001','SV003','A101',CURDATE(),'Gây ồn sau giờ nghỉ','Nhắc nhở' WHERE @mau
    UNION ALL
    SELECT 'VP100','SV100','C101',CURDATE(),'Gây ồn','Lập biên bản' WHERE @mau
    UNION ALL
    SELECT 'VP101','SV101','D101',CURDATE(),'Để xe sai vị trí','Nhắc nhở' WHERE @mau
    UNION ALL
    SELECT 'VP102','SV102','C102',CURDATE(),'Không trực nhật','Nhắc nhở' WHERE @mau
    UNION ALL
    SELECT 'VP103','SV103','D102',CURDATE(),'Để đồ ở hành lang','Lập biên bản' WHERE @mau
    UNION ALL
    SELECT 'VP104','SV104','C202',CURDATE(),'Về muộn','Nhắc nhở' WHERE @mau
    UNION ALL
    SELECT 'VP105','SV105','D202',CURDATE(),'Xả rác sai nơi','Nhắc nhở' WHERE @mau
    UNION ALL
    SELECT 'VP106','SV106','C203',CURDATE(),'Quên tắt điện','Lập biên bản' WHERE @mau
    UNION ALL
    SELECT 'VP107','SV107','D203',CURDATE(),'Phơi đồ sai khu vực','Nhắc nhở' WHERE @mau;
INSERT INTO ThietBi(MaTB,TenTB,MaPhong,SoLuong,TinhTrang)
    SELECT 'TB001','Quạt trần','A101',1,'Hỏng' WHERE @mau
    UNION ALL
    SELECT 'TB002','Đèn bàn','B201',4,'Tốt' WHERE @mau
    UNION ALL
    SELECT 'TB003','Đèn bàn','C101',1,'Hỏng' WHERE @mau
    UNION ALL
    SELECT 'TB004','Bình nóng lạnh','D101',1,'Đang sửa' WHERE @mau
    UNION ALL
    SELECT 'TB005','Quạt trần','C102',1,'Tốt' WHERE @mau
    UNION ALL
    SELECT 'TB006','Tủ đồ','D102',1,'Hỏng' WHERE @mau
    UNION ALL
    SELECT 'TB007','Vòi nước','C202',1,'Đang sửa' WHERE @mau
    UNION ALL
    SELECT 'TB008','Điều hòa','D202',1,'Tốt' WHERE @mau
    UNION ALL
    SELECT 'TB009','Giường tầng','C203',1,'Hỏng' WHERE @mau
    UNION ALL
    SELECT 'TB010','Cửa sổ','D203',1,'Đang sửa' WHERE @mau;
INSERT INTO YeuCauSuaChua(MaYC,MaTB,NoiDung,NgayYeuCau,TrangThai)
    SELECT 'YC001','TB001','Quạt không quay',CURDATE(),'Chờ xử lý' WHERE @mau
    UNION ALL
    SELECT 'YC002','TB003','Đèn chập chờn',CURDATE(),'Chờ xử lý' WHERE @mau
    UNION ALL
    SELECT 'YC003','TB004','Nước không nóng',CURDATE(),'Đang sửa' WHERE @mau
    UNION ALL
    SELECT 'YC004','TB005','Quạt quay chậm',CURDATE(),'Hoàn thành' WHERE @mau
    UNION ALL
    SELECT 'YC005','TB006','Kẹt khóa',CURDATE(),'Chờ xử lý' WHERE @mau
    UNION ALL
    SELECT 'YC006','TB007','Rò nước',CURDATE(),'Đang sửa' WHERE @mau
    UNION ALL
    SELECT 'YC007','TB008','Không làm lạnh',CURDATE(),'Hoàn thành' WHERE @mau
    UNION ALL
    SELECT 'YC008','TB009','Lỏng ốc vít',CURDATE(),'Chờ xử lý' WHERE @mau
    UNION ALL
    SELECT 'YC009','TB010','Kẹt chốt',CURDATE(),'Đang sửa' WHERE @mau;
INSERT INTO DichVu(MaDV,TenDV,DonGia,TrangThai)
    SELECT 'DV001','Internet',80000,'Hoạt động' WHERE @mau
    UNION ALL
    SELECT 'DV002','Giặt đồ',100000,'Hoạt động' WHERE @mau
    UNION ALL
    SELECT 'DV003','Nước uống',35000,'Hoạt động' WHERE @mau
    UNION ALL
    SELECT 'DV004','Vệ sinh phòng',30000,'Hoạt động' WHERE @mau
    UNION ALL
    SELECT 'DV005','Thuê tủ cá nhân',35000,'Hoạt động' WHERE @mau
    UNION ALL
    SELECT 'DV006','Thuê chăn ga',40000,'Hoạt động' WHERE @mau
    UNION ALL
    SELECT 'DV007','Nước nóng',45000,'Hoạt động' WHERE @mau
    UNION ALL
    SELECT 'DV008','Máy giặt',50000,'Hoạt động' WHERE @mau
    UNION ALL
    SELECT 'DV009','Thuê bàn học',55000,'Hoạt động' WHERE @mau
    UNION ALL
    SELECT 'DV010','Vệ sinh điều hòa',60000,'Hoạt động' WHERE @mau
    UNION ALL
    SELECT 'DV011','Thuê quạt',65000,'Hoạt động' WHERE @mau;
INSERT INTO DangKyDichVu(MaDK,MaSV,MaPhong,MaDV,TuThang,DenThang,DonGia)
    SELECT 'DK001',NULL,'A101','DV001',@ky,@den,80000 WHERE @mau
    UNION ALL
    SELECT 'DK002','SV001',NULL,'DV002',@ky,@den,100000 WHERE @mau
    UNION ALL
    SELECT 'DK100','SV100',NULL,'DV004',@ky,@ky,30000 WHERE @mau
    UNION ALL
    SELECT 'DK101',NULL,'D101','DV005',@ky,@ky,35000 WHERE @mau
    UNION ALL
    SELECT 'DK102','SV102',NULL,'DV006',@ky,@ky,40000 WHERE @mau
    UNION ALL
    SELECT 'DK103',NULL,'D102','DV007',@ky,@ky,45000 WHERE @mau
    UNION ALL
    SELECT 'DK104','SV104',NULL,'DV008',@ky,@ky,50000 WHERE @mau
    UNION ALL
    SELECT 'DK105',NULL,'D202','DV009',@ky,@ky,55000 WHERE @mau
    UNION ALL
    SELECT 'DK106','SV106',NULL,'DV010',@ky,@ky,60000 WHERE @mau
    UNION ALL
    SELECT 'DK107',NULL,'D203','DV011',@ky,@ky,65000 WHERE @mau;
INSERT INTO PhuongTien(MaPT,BienSo,MaSV,LoaiXe,TuThang,DenThang,DonGia)
    SELECT 'PT001','29A1-123.45','SV003','Xe máy',@ky,@den,60000 WHERE @mau
    UNION ALL
    SELECT 'PT100','29B1-000.10','SV100','Xe máy',@ky,@ky,50000 WHERE @mau
    UNION ALL
    SELECT 'PT101','29B1-000.11','SV101','Xe máy',@ky,@ky,50000 WHERE @mau
    UNION ALL
    SELECT 'PT102','29B1-000.12','SV102','Xe máy',@ky,@ky,50000 WHERE @mau
    UNION ALL
    SELECT 'PT103','29B1-000.13','SV103','Xe máy',@ky,@ky,50000 WHERE @mau
    UNION ALL
    SELECT 'PT104','29B1-000.14','SV104','Xe máy',@ky,@ky,50000 WHERE @mau
    UNION ALL
    SELECT 'PT105','29B1-000.15','SV105','Xe máy',@ky,@ky,50000 WHERE @mau
    UNION ALL
    SELECT 'PT106','29B1-000.16','SV106','Xe máy',@ky,@ky,50000 WHERE @mau
    UNION ALL
    SELECT 'PT107','29B1-000.17','SV107','Xe máy',@ky,@ky,50000 WHERE @mau;
INSERT INTO DienNuoc(MaDienNuoc,MaPhong,Thang,DienCu,DienMoi,NuocCu,NuocMoi,GiaDien,GiaNuoc)
    SELECT 'DN001','A101',@ky,100,140,20,25,3000,10000 WHERE @mau
    UNION ALL
    SELECT 'DN002','B201',@ky,80,110,10,14,3000,10000 WHERE @mau
    UNION ALL
    SELECT 'DN003','C101',@ky,100,130,10,15,3000,10000 WHERE @mau
    UNION ALL
    SELECT 'DN004','D101',@ky,100,131,10,15,3000,10000 WHERE @mau
    UNION ALL
    SELECT 'DN005','C102',@ky,100,132,10,15,3000,10000 WHERE @mau
    UNION ALL
    SELECT 'DN006','D102',@ky,100,133,10,15,3000,10000 WHERE @mau
    UNION ALL
    SELECT 'DN007','C202',@ky,100,134,10,15,3000,10000 WHERE @mau
    UNION ALL
    SELECT 'DN008','D202',@ky,100,135,10,15,3000,10000 WHERE @mau
    UNION ALL
    SELECT 'DN009','C203',@ky,100,136,10,15,3000,10000 WHERE @mau
    UNION ALL
    SELECT 'DN010','D203',@ky,100,137,10,15,3000,10000 WHERE @mau;
INSERT INTO HoaDon(MaHD,MaPhong,Thang,TienPhong,TienDien,TienNuoc,TienDV,TrangThai)
    SELECT 'BILL001','A101',@ky,1200000,120000,50000,240000,'Chưa thanh toán' WHERE @mau
    UNION ALL
    SELECT 'BILL002','B201',@ky,1200000,90000,40000,0,'Đã thanh toán' WHERE @mau
    UNION ALL
    SELECT 'BILL003','C101',@ky,1000000,90000,50000,80000,'Đã thanh toán' WHERE @mau
    UNION ALL
    SELECT 'BILL004','D101',@ky,1050000,93000,50000,85000,'Chưa thanh toán' WHERE @mau
    UNION ALL
    SELECT 'BILL005','C102',@ky,1100000,96000,50000,90000,'Đã thanh toán' WHERE @mau
    UNION ALL
    SELECT 'BILL006','D102',@ky,1150000,99000,50000,95000,'Chưa thanh toán' WHERE @mau
    UNION ALL
    SELECT 'BILL007','C202',@ky,1200000,102000,50000,100000,'Đã thanh toán' WHERE @mau
    UNION ALL
    SELECT 'BILL008','D202',@ky,1250000,105000,50000,105000,'Chưa thanh toán' WHERE @mau
    UNION ALL
    SELECT 'BILL009','C203',@ky,1300000,108000,50000,110000,'Đã thanh toán' WHERE @mau
    UNION ALL
    SELECT 'BILL010','D203',@ky,1350000,111000,50000,115000,'Chưa thanh toán' WHERE @mau;
INSERT INTO KhoanChi(MaChi,NoiDung,NgayChi,SoTien,LoaiChi,MaNV,MaToa)
    SELECT 'KC001','Mua bóng đèn',CURDATE(),150000,'Vật tư',NULL,NULL WHERE @mau
    UNION ALL
    SELECT 'KC002','Bảo trì đèn bàn phòng C101',CURDATE(),45000,'Sửa chữa',NULL,NULL WHERE @mau
    UNION ALL
    SELECT 'KC003','Bảo trì bình nóng lạnh phòng D101',CURDATE(),60000,'Sửa chữa',NULL,NULL WHERE @mau
    UNION ALL
    SELECT 'KC004','Bảo trì quạt trần phòng C102',CURDATE(),75000,'Sửa chữa',NULL,NULL WHERE @mau
    UNION ALL
    SELECT 'KC005','Bảo trì tủ đồ phòng D102',CURDATE(),90000,'Sửa chữa',NULL,NULL WHERE @mau
    UNION ALL
    SELECT 'KC006','Bảo trì vòi nước phòng C202',CURDATE(),105000,'Sửa chữa',NULL,NULL WHERE @mau
    UNION ALL
    SELECT 'KC007','Bảo trì điều hòa phòng D202',CURDATE(),120000,'Sửa chữa',NULL,NULL WHERE @mau
    UNION ALL
    SELECT 'KC008','Bảo trì giường tầng phòng C203',CURDATE(),135000,'Sửa chữa',NULL,NULL WHERE @mau
    UNION ALL
    SELECT 'KC009','Bảo trì cửa sổ phòng D203',CURDATE(),150000,'Sửa chữa',NULL,NULL WHERE @mau;
INSERT INTO SoThuTu(LoaiMa,SoTiepTheo)
    SELECT 'BILL',11 WHERE @mau
    UNION ALL
    SELECT 'DN',11 WHERE @mau
    UNION ALL
    SELECT 'DV',12 WHERE @mau
    UNION ALL
    SELECT 'HD',21 WHERE @mau
    UNION ALL
    SELECT 'KC',10 WHERE @mau
    UNION ALL
    SELECT 'TB',11 WHERE @mau
    UNION ALL
    SELECT 'TOA',5 WHERE @mau
    UNION ALL
    SELECT 'YC',10 WHERE @mau;
UPDATE PhienBan SET LanGhi=LanGhi+1 WHERE ID=1 AND @mau;
COMMIT;
SELECT @mau AS DaThemDuLieuMau;
