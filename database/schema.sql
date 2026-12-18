CREATE DATABASE IF NOT EXISTS db_kedai_kopi;
USE db_kedai_kopi;

-- 1. Tabel Pengguna (Admin & Kasir digabung via kolom role)
CREATE TABLE pengguna (
    id_pengguna INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    nama_lengkap VARCHAR(100) NOT NULL,
    role ENUM('ADMIN', 'KASIR') NOT NULL,
    aktif TINYINT(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB;

-- 2. Tabel Bahan Baku (Master Stok)
CREATE TABLE bahan (
    id_bahan INT AUTO_INCREMENT PRIMARY KEY,
    nama_bahan VARCHAR(100) NOT NULL UNIQUE,
    satuan VARCHAR(20) NOT NULL,
    stok DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    stok_minimum DECIMAL(10,2) NOT NULL DEFAULT 0.00
) ENGINE=InnoDB;

-- 3. Tabel Pembelian Bahan
CREATE TABLE pembelian_bahan (
    id_pembelian INT AUTO_INCREMENT PRIMARY KEY,
    id_bahan INT NOT NULL,
    id_pengguna INT NOT NULL,
    tanggal_beli DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    jumlah DECIMAL(10,2) NOT NULL,
    harga_beli DECIMAL(12,2) NOT NULL,
    supplier VARCHAR(100) NULL,
    keterangan VARCHAR(255) NULL,
    CONSTRAINT fk_pembelian_bahan
        FOREIGN KEY (id_bahan) REFERENCES bahan(id_bahan)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_pembelian_pengguna
        FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;