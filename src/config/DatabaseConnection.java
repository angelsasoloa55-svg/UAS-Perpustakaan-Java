DROP DATABASE IF EXISTS db_perpustakaan_uas;
CREATE DATABASE db_perpustakaan_uas CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE db_perpustakaan_uas;

CREATE TABLE petugas (
    id_petugas INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash CHAR(64) NOT NULL
);

CREATE TABLE kategori (
    id_kategori INT AUTO_INCREMENT PRIMARY KEY,
    nama_kategori VARCHAR(60) NOT NULL UNIQUE
);

CREATE TABLE buku (
    id_buku INT AUTO_INCREMENT PRIMARY KEY,
    isbn VARCHAR(20) NOT NULL UNIQUE,
    judul VARCHAR(150) NOT NULL,
    pengarang VARCHAR(100) NOT NULL,
    penerbit VARCHAR(100) NOT NULL,
    tahun INT NOT NULL,
    stok INT NOT NULL CHECK (stok >= 0),
    id_kategori INT NOT NULL,
    FOREIGN KEY (id_kategori) REFERENCES kategori(id_kategori)
);

CREATE TABLE anggota (
    id_anggota INT AUTO_INCREMENT PRIMARY KEY,
    no_anggota VARCHAR(15) NOT NULL UNIQUE,
    nama VARCHAR(100) NOT NULL,
    jenis_kelamin ENUM('Laki-laki', 'Perempuan') NOT NULL,
    alamat TEXT NOT NULL,
    no_hp VARCHAR(15) NOT NULL,
    status ENUM('Aktif', 'Nonaktif') DEFAULT 'Aktif',
    tgl_daftar DATE NOT NULL
);

CREATE TABLE peminjaman (
    id_pinjam INT AUTO_INCREMENT PRIMARY KEY,
    no_transaksi VARCHAR(20) NOT NULL UNIQUE,
    id_anggota INT NOT NULL,
    id_petugas INT NOT NULL,
    tgl_pinjam DATE NOT NULL,
    tgl_jatuh_tempo DATE NOT NULL,
    status ENUM('Dipinjam', 'Selesai') DEFAULT 'Dipinjam',
    FOREIGN KEY (id_anggota) REFERENCES anggota(id_anggota),
    FOREIGN KEY (id_petugas) REFERENCES petugas(id_petugas)
);

CREATE TABLE detail_peminjaman (
    id_detail INT AUTO_INCREMENT PRIMARY KEY,
    id_pinjam INT NOT NULL,
    id_buku INT NOT NULL,
    tgl_kembali DATE NULL,
    denda INT DEFAULT 0,
    FOREIGN KEY (id_pinjam) REFERENCES peminjaman(id_pinjam),
    FOREIGN KEY (id_buku) REFERENCES buku(id_buku)
);


INSERT INTO petugas (nama, username, password_hash) VALUES 
('Angelica Sasoloa (25210031)', 'admin', SHA2('admin123', 256));

INSERT INTO kategori (nama_kategori) VALUES 
('Pemrograman'), ('Basis Data'), ('Jaringan Komputer'), ('Rekayasa Perangkat Lunak'), ('Sains & Umum');

INSERT INTO buku (isbn, judul, pengarang, penerbit, tahun, stok, id_kategori) VALUES
('9786020001', 'Pemrograman Java Dasar', 'Budi Raharjo', 'Informatika', 2022, 5, 1),
('9786020002', 'Java Swing Desktop GUI', 'Abdul Kadir', 'Andi Publisher', 2021, 4, 1),
('9786020003', 'Algoritma & Struktur Data', 'Rinaldi Munir', 'Informatika', 2023, 6, 1),
('9786020004', 'Pemrograman Berorientasi Objek', 'Rosa A.S', 'Modula', 2022, 5, 1),
('9786020005', 'Sistem Basis Data MySQL', 'Abdul Kadir', 'Andi Publisher', 2021, 4, 2),
('9786020006', 'Perancangan ERD & SQL', 'Fathansyah', 'Informatika', 2020, 3, 2),
('9786020007', 'Administrasi Database Server', 'Eko Kurniawan', 'Elex Media', 2023, 5, 2),
('9786020008', 'Jaringan Komputer & TCP/IP', 'Onno W. Purbo', 'Andi Publisher', 2021, 4, 3),
('9786020009', 'Keamanan Siber Kampus', 'Richardus Eko', 'Gramedia', 2022, 3, 3),
('9786020010', 'Rekayasa Perangkat Lunak', 'Roger S. Pressman', 'Andi Publisher', 2020, 5, 4),
('9786020011', 'Analisis & Desain Sistem', 'Jogiyanto HM', 'Andi Publisher', 2019, 4, 4),
('9786020012', 'Manajemen Proyek TI', 'Imam Heryanto', 'Informatika', 2022, 3, 4),
('9786020013', 'Matematika Diskrit', 'Rinaldi Munir', 'Informatika', 2021, 6, 5),
('9786020014', 'Kecerdasan Buatan Dasar', 'Suyanto', 'Informatika', 2023, 4, 5),
('9786020015', 'Logika Informatika', 'Janner Simarmata', 'Kita Menulis', 2022, 5, 5);

INSERT INTO anggota (no_anggota, nama, jenis_kelamin, alamat, no_hp, status, tgl_daftar) VALUES
('AGT-0001', 'Angelica Sasoloa', 'Perempuan', 'Tondano, Minahasa', '081234567801', 'Aktif', '2026-11-01'),
('AGT-0002', 'Bima Saputra', 'Laki-laki', 'Manado', '081234567802', 'Aktif', '2026-11-02'),
('AGT-0003', 'Citra Lestari', 'Perempuan', 'Tomohon', '081234567803', 'Aktif', '2026-11-03'),
('AGT-0004', 'Dimas Pratama', 'Laki-laki', 'Bitung', '081234567804', 'Aktif', '2026-11-04'),
('AGT-0005', 'Eka Putri (Nonaktif)', 'Perempuan', 'Airmadidi', '081234567805', 'Nonaktif', '2026-11-05');

INSERT INTO peminjaman (no_transaksi, id_anggota, id_petugas, tgl_pinjam, tgl_jatuh_tempo, status) VALUES
('PJM031-0001', 1, 1, '2026-11-01', '2026-11-08', 'Selesai'),
('PJM031-0002', 2, 1, '2026-11-03', '2026-11-10', 'Selesai'),
('PJM031-0003', 3, 1, '2026-11-05', '2026-11-12', 'Selesai'),
('PJM031-0004', 4, 1, '2026-11-08', '2026-11-15', 'Selesai'),
('PJM031-0005', 1, 1, '2026-11-10', '2026-11-17', 'Selesai'),
('PJM031-0006', 2, 1, '2026-11-15', '2026-11-22', 'Dipinjam'),
('PJM031-0007', 3, 1, '2026-11-18', '2026-11-25', 'Dipinjam'),
('PJM031-0008', 4, 1, '2026-11-27', '2026-12-04', 'Dipinjam'),
('PJM031-0009', 1, 1, '2026-11-28', '2026-12-05', 'Dipinjam'),
('PJM031-0010', 2, 1, '2026-11-30', '2026-12-07', 'Dipinjam');

INSERT INTO detail_peminjaman (id_pinjam, id_buku, tgl_kembali, denda) VALUES
(1, 1, '2026-11-07', 0), (2, 2, '2026-11-12', 2000), (3, 3, '2026-11-12', 0),
(4, 5, '2026-11-18', 3000), (5, 10, '2026-11-16', 0), (6, 4, NULL, 0),
(7, 6, NULL, 0), (8, 8, NULL, 0), (9, 13, NULL, 0), (10, 14, NULL, 0);
