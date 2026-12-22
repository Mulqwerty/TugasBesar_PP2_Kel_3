USE db_kedai_kopi;

-- DATA PENGGUNA
INSERT INTO pengguna
(username, password_hash, nama_lengkap, role, aktif)
VALUES
('admin01', 'HASH_DUMMY_ADMIN', 'Administrator', 'ADMIN', 1),
('kasir01', 'HASH_DUMMY_KASIR', 'Kasir Pertama', 'KASIR', 1);

-- DATA BAHAN
INSERT INTO bahan
(nama_bahan, satuan, stok, stok_minimum)
VALUES
('Biji Kopi', 'gram', 5000, 500),
('Susu UHT', 'ml', 3000, 500),
('Gula Aren', 'ml', 2000, 300),
('Cokelat Bubuk', 'gram', 1500, 200);

-- DATA MENU
INSERT INTO menu
(nama_menu, tipe_menu, harga_dasar, promo_aktif)
VALUES
('Kopi Susu Aren', 'MINUMAN', 18000, 0),
('Americano', 'MINUMAN', 15000, 0),
('Cokelat Latte', 'MINUMAN', 20000, 1),
('Croissant', 'MAKANAN', 12000, 0),
('Roti Cokelat', 'MAKANAN', 10000, 0);

-- DATA RESEP
INSERT INTO resep
(id_menu, id_bahan, takaran)
VALUES
(1, 1, 18),
(1, 2, 100),
(1, 3, 30),
(2, 1, 18),
(3, 2, 100),
(3, 4, 25);

-- DATA PENJUALAN
INSERT INTO penjualan
(id_pengguna, tanggal, total_bayar, uang_diterima, kembalian)
VALUES
(2, '2026-12-20 09:15:00', 18000, 20000, 2000),
(2, '2026-12-20 10:30:00', 27000, 30000, 3000),
(2, '2026-12-20 11:45:00', 32000, 50000, 18000);

-- DATA DETAIL PENJUALAN
INSERT INTO detail_penjualan
(id_penjualan, id_menu, qty, harga_satuan, subtotal)
VALUES
(1, 1, 1, 18000, 18000),
(2, 1, 1, 18000, 18000),
(2, 2, 1, 9000, 9000),
(3, 3, 1, 20000, 20000),
(3, 4, 1, 12000, 12000);

-- DATA STOK OPNAME
INSERT INTO stok_opname
(tanggal, id_bahan, stok_sistem, stok_fisik, selisih, keterangan, id_pengguna)
VALUES
('2026-12-20 14:00:00', 1, 5000, 4900, -100, 'Stok kopi berkurang', 2),
('2026-12-20 14:10:00', 2, 3000, 3000, 0, 'Stok sesuai', 2),
('2026-12-20 14:20:00', 3, 2000, 1950, -50, 'Selisih stok gula aren', 2),
('2026-12-20 14:30:00', 4, 1500, 1550, 50, 'Terdapat kelebihan stok', 2);