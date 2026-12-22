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

-- 4. Tabel Menu
CREATE TABLE menu (
    id_menu INT AUTO_INCREMENT PRIMARY KEY,
    nama_menu VARCHAR(100) NOT NULL UNIQUE,
    tipe_menu ENUM('MINUMAN', 'MAKANAN') NOT NULL,
    harga_dasar DECIMAL(12,2) NOT NULL,
    promo_aktif TINYINT(1) NOT NULL DEFAULT 0
) ENGINE=InnoDB;

-- 5. Tabel Resep (Relasi Menu dengan Bahan Baku)
CREATE TABLE resep (
    id_resep INT AUTO_INCREMENT PRIMARY KEY,
    id_menu INT NOT NULL,
    id_bahan INT NOT NULL,
    takaran DECIMAL(10,2) NOT NULL,
    UNIQUE KEY uq_resep_menu_bahan (id_menu, id_bahan),
    CONSTRAINT fk_resep_menu
        FOREIGN KEY (id_menu) REFERENCES menu(id_menu)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_resep_bahan
        FOREIGN KEY (id_bahan) REFERENCES bahan(id_bahan)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 6. Tabel Penjualan (Header Transaksi)
CREATE TABLE penjualan (
    id_penjualan INT AUTO_INCREMENT PRIMARY KEY,
    id_pengguna INT NOT NULL,
    tanggal DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total_bayar DECIMAL(12,2) NOT NULL,
    uang_diterima DECIMAL(12,2) NOT NULL,
    kembalian DECIMAL(12,2) NOT NULL,
    CONSTRAINT fk_penjualan_pengguna
        FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 7. Tabel Detail Penjualan (Item per Transaksi)
CREATE TABLE detail_penjualan (
    id_detail INT AUTO_INCREMENT PRIMARY KEY,
    id_penjualan INT NOT NULL,
    id_menu INT NOT NULL,
    qty INT NOT NULL,
    harga_satuan DECIMAL(12,2) NOT NULL,
    subtotal DECIMAL(12,2) NOT NULL,
    CONSTRAINT fk_detail_penjualan
        FOREIGN KEY (id_penjualan) REFERENCES penjualan(id_penjualan)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_detail_menu
        FOREIGN KEY (id_menu) REFERENCES menu(id_menu)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 8. Tabel Stok Opname
CREATE TABLE stok_opname (
    id_opname INT AUTO_INCREMENT PRIMARY KEY,
    tanggal DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    id_bahan INT NOT NULL,
    stok_sistem DECIMAL(10,2) NOT NULL,
    stok_fisik DECIMAL(10,2) NOT NULL,
    selisih DECIMAL(10,2) NOT NULL,
    keterangan VARCHAR(255) NULL,
    id_pengguna INT NOT NULL,

    CONSTRAINT fk_opname_bahan
        FOREIGN KEY (id_bahan)
        REFERENCES bahan(id_bahan)
        ON UPDATE CASCADE ON DELETE RESTRICT,

    CONSTRAINT fk_opname_pengguna
        FOREIGN KEY (id_pengguna)
        REFERENCES pengguna(id_pengguna)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;
