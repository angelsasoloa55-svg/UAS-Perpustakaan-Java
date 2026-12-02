CREATE DATABASE IF NOT EXISTS db_perpustakaan_uas;
USE db_perpustakaan_uas;

CREATE TABLE users (
    id_user INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    nama_petugas VARCHAR(100) NOT NULL
);

CREATE TABLE buku (
    kode_buku VARCHAR(10) PRIMARY KEY,
    judul VARCHAR(150) NOT NULL,
    pengarang VARCHAR(100) NOT NULL,
    stok INT NOT NULL CHECK (stok >= 0)
);

CREATE TABLE anggota (
    id_anggota VARCHAR(15) PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    nim VARCHAR(20) NOT NULL UNIQUE
);

CREATE TABLE peminjaman (
    id_pinjam INT AUTO_INCREMENT PRIMARY KEY,
    id_anggota VARCHAR(15) NOT NULL,
    kode_buku VARCHAR(10) NOT NULL,
    tgl_pinjam DATE NOT NULL,
    tgl_kembali DATE NULL,
    status ENUM('Dipinjam', 'Dikembalikan') DEFAULT 'Dipinjam',
    FOREIGN KEY (id_anggota) REFERENCES anggota(id_anggota) ON DELETE RESTRICT,
    FOREIGN KEY (kode_buku) REFERENCES buku(kode_buku) ON DELETE RESTRICT
);

INSERT INTO users (username, password, nama_petugas) VALUES 
('admin', 'admin123', 'Petugas Perpustakaan');

INSERT INTO buku (kode_buku, judul, pengarang, stok) VALUES 
('BK001', 'Pemrograman Java Dasar', 'Budi Raharjo', 5),
('BK002', 'Sistem Basis Data Relasional', 'Abdul Kadir', 3),
('BK003', 'Rekayasa Perangkat Lunak', 'Roger S. Pressman', 2);

INSERT INTO anggota (id_anggota, nama, nim) VALUES 
('AGT01', 'Andi Pratama', '23041101'),
('AGT02', 'Siti Aminah', '23041103');
