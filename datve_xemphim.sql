-- RESET DATABASE
DROP TABLE IF EXISTS chitiet_hoadon;
DROP TABLE IF EXISTS hoadon;
DROP TABLE IF EXISTS suatchieu;
DROP TABLE IF EXISTS phongchieu;
DROP TABLE IF EXISTS phim;
DROP TABLE IF EXISTS theloai;
DROP TABLE IF EXISTS khachhang;

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+07:00";

-- ========================
-- KHÁCH HÀNG (ROLE + STATUS)
-- ========================
CREATE TABLE khachhang (
  makh INT AUTO_INCREMENT PRIMARY KEY,
  tenkh VARCHAR(100),
  email VARCHAR(100) UNIQUE,
  matkhau VARCHAR(255),
  sodt VARCHAR(15),
  diachi VARCHAR(255),
  role VARCHAR(20) DEFAULT 'USER',
  trangthai VARCHAR(20) DEFAULT 'ACTIVE'
);

INSERT INTO khachhang VALUES
(1,'Nguyễn Văn An','nva@gmail.com','123456','0901234567','TP.HCM','USER','ACTIVE'),
(2,'Trần Thị Bình','ttb@gmail.com','123456','0987654321','Hà Nội','USER','ACTIVE'),
(3,'Admin','admin@gmail.com','admin123','0900000000','Hệ thống','ADMIN','ACTIVE');

-- ========================
-- THỂ LOẠI
-- ========================
CREATE TABLE theloai (
  maloai INT AUTO_INCREMENT PRIMARY KEY,
  tenloai VARCHAR(100)
);

INSERT INTO theloai VALUES
(1,'Hành Động'),
(2,'Tình Cảm'),
(3,'Khoa Học Viễn Tưởng'),
(4,'Kinh Dị');

-- ========================
-- PHIM
-- ========================
CREATE TABLE phim (
  maphim INT AUTO_INCREMENT PRIMARY KEY,
  tenphim VARCHAR(255),
  maloai INT,
  daodien VARCHAR(100),
  thoiluong INT,
  mota TEXT,
  poster VARCHAR(255),
  trangthai TINYINT DEFAULT 1,
  FOREIGN KEY (maloai) REFERENCES theloai(maloai)
);

INSERT INTO phim VALUES
(1,'Blade Runner 2049',3,'Denis Villeneuve',164,'Sci-fi đỉnh cao','blade_runner_2049.jpg',1),
(2,'The Matrix Resurrections',3,'Lana Wachowski',148,'Neo trở lại','matrix_resurrections.jpg',1),
(3,'Inception',3,'Christopher Nolan',148,'Giấc mơ','inception.jpg',1),
(4,'Interstellar',3,'Christopher Nolan',169,'Không gian','interstellar.jpg',1),
(5,'Mai',2,'Trấn Thành',131,'Tình cảm','mai_poster.jpg',1),
(6,'Dune 2',3,'Denis Villeneuve',166,'Arrakis','dune2.jpg',0),
(7,'Avatar 3',3,'James Cameron',190,'Pandora','avatar3.jpg',0),
(8,'Deadpool 3',1,'Shawn Levy',130,'Marvel','deadpool3.jpg',0);

-- ========================
-- PHÒNG CHIẾU
-- ========================
CREATE TABLE phongchieu (
  maphong INT AUTO_INCREMENT PRIMARY KEY,
  tenphong VARCHAR(50),
  tong_so_ghe INT,
  loaiphong VARCHAR(50)
);

INSERT INTO phongchieu VALUES
(1,'Rạp 1',100,'Standard'),
(2,'Rạp 2',100,'Standard'),
(3,'Rạp 3',80,'IMAX'),
(4,'Rạp VIP',60,'4DX');

-- ========================
-- SUẤT CHIẾU
-- ========================
CREATE TABLE suatchieu (
  masuat INT AUTO_INCREMENT PRIMARY KEY,
  maphim INT,
  maphong INT,
  thoigian_chieu DATETIME,
  gia_ve DECIMAL(10,2),
  FOREIGN KEY (maphim) REFERENCES phim(maphim),
  FOREIGN KEY (maphong) REFERENCES phongchieu(maphong)
);

INSERT INTO suatchieu VALUES
(1,1,1,'2026-04-02 10:00:00',90000),
(2,1,3,'2026-04-02 14:30:00',120000),
(3,1,4,'2026-04-02 19:00:00',150000),
(4,1,2,'2026-04-02 22:15:00',100000),

(5,2,1,'2026-04-02 09:00:00',90000),
(6,2,3,'2026-04-02 13:30:00',120000),
(7,2,4,'2026-04-02 18:30:00',150000),

(8,3,1,'2026-04-03 10:00:00',90000),
(9,3,3,'2026-04-03 14:00:00',120000),
(10,3,4,'2026-04-03 20:00:00',110000),

(11,4,3,'2026-04-03 09:30:00',120000),
(12,4,4,'2026-04-03 15:00:00',150000),
(13,4,1,'2026-04-03 21:00:00',90000),

(14,5,1,'2026-04-04 18:00:00',85000);

-- ========================
-- HÓA ĐƠN
-- ========================
CREATE TABLE hoadon (
  mahd INT AUTO_INCREMENT PRIMARY KEY,

  -- 🔥 CHO PHÉP NULL (guest)
  makh INT NULL,

  masuat INT,
  ngaydat DATETIME DEFAULT CURRENT_TIMESTAMP,
  tongtien DECIMAL(10,2),
  trangthai VARCHAR(50),

  -- 👉 THÊM THÔNG TIN KHÁCH VÃNG LAI
  tenkh VARCHAR(100),
  email VARCHAR(100),
  sodt VARCHAR(15),

  FOREIGN KEY (makh) REFERENCES khachhang(makh) ON DELETE SET NULL,
  FOREIGN KEY (masuat) REFERENCES suatchieu(masuat)
);

INSERT INTO hoadon (mahd, makh, masuat, ngaydat, tongtien, trangthai, tenkh, email, sodt)
VALUES
(1,1,1,'2026-03-28 10:15:00',190000,'SUCCESS', NULL, NULL, NULL),
(2,1,2,'2026-04-01 09:00:00',240000,'SUCCESS', NULL, NULL, NULL),
(3,2,3,'2026-04-01 10:30:00',300000,'SUCCESS', NULL, NULL, NULL),
(4,1,5,'2026-04-02 08:00:00',180000,'SUCCESS', NULL, NULL, NULL),
(5,2,6,'2026-04-02 11:00:00',120000,'PENDING', NULL, NULL, NULL),
(6,1,7,'2026-04-02 13:00:00',150000,'CANCELLED', NULL, NULL, NULL),
(7,2,1,'2026-04-02 15:00:00',90000,'SUCCESS', NULL, NULL, NULL);

-- ========================
-- CHI TIẾT GHẾ
-- ========================
CREATE TABLE chitiet_hoadon (
  id_cthd INT AUTO_INCREMENT PRIMARY KEY,
  mahd INT,
  maghe VARCHAR(10),
  giave DECIMAL(10,2),
  FOREIGN KEY (mahd) REFERENCES hoadon(mahd) ON DELETE CASCADE
);

INSERT INTO chitiet_hoadon VALUES
(1,1,'H7',95000),
(2,1,'H8',95000),

(3,2,'A1',120000),
(4,2,'A2',120000),

(5,3,'B1',150000),
(6,3,'B2',150000),

(7,4,'C1',90000),
(8,4,'C2',90000),

(9,5,'D1',120000),
(10,6,'E1',150000),
(11,7,'F1',90000);

COMMIT;