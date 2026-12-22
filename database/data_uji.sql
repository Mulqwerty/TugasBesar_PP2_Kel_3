USE db_kedai_kopi;

-- ============================================================
-- DATA UJI SINTETIS — SK-03 KASIR DAN STOK KEDAI KOPI
-- Catatan akun dummy untuk pengujian & README:
--   Admin : username = admin   | password = admin123
--   Kasir : username = kasir1  | password = kasir123
-- ============================================================

-- 1. Data Pengguna (Hash SHA-256 cocok dengan PasswordUtil.java)
INSERT INTO pengguna (id_pengguna, username, password_hash, nama_lengkap, role, aktif) VALUES
(1, 'admin',  SHA2('admin123', 256), 'Admin Kedai Kopi', 'ADMIN', 1),
(2, 'kasir1', SHA2('kasir123', 256), 'Kasir Shift Pagi', 'KASIR', 1);

-- 2. Data Bahan Baku (Master Stok)
INSERT INTO bahan (id_bahan, nama_bahan, satuan, stok, stok_minimum) VALUES
(1, 'Biji Kopi Arabika', 'gram', 1500.00, 300.00),
(2, 'Susu Fresh Milk',   'ml',   4000.00, 1000.00),
(3, 'Gula Aren Cair',    'ml',   1200.00, 250.00),
(4, 'Bubuk Matcha',      'gram',  450.00, 100.00),
(5, 'Sirup Vanila',      'ml',    600.00, 150.00),
(6, 'Butter Croissant',  'pcs',    25.00,   5.00);

-- 3. Data Pembelian Bahan Awal
INSERT INTO pembelian_bahan (id_pembelian, id_bahan, id_pengguna, tanggal_beli, jumlah, harga_beli, supplier, keterangan) VALUES
(1, 1, 1, '2026-12-17 08:00:00', 2000.00, 320000.00, 'Roastery Bandung', 'Stok awal biji kopi'),
(2, 2, 1, '2026-12-17 08:30:00', 5000.00, 110000.00, 'Dairy Fresh Jaya', 'Restock susu harian'),
(3, 6, 1, '2026-12-17 09:00:00',   30.00, 300000.00, 'Bakery Nusantara', 'Pasokan pastry mingguan');

-- 4. Data Menu (Minuman & Makanan)
INSERT INTO menu (id_menu, nama_menu, tipe_menu, harga_dasar, promo_aktif) VALUES
(1, 'Kopi Susu Gula Aren', 'MINUMAN', 22000.00, 0),
(2, 'Americano',           'MINUMAN', 18000.00, 0),
(3, 'Matcha Latte',        'MINUMAN', 25000.00, 1),
(4, 'Vanilla Latte',       'MINUMAN', 24000.00, 0),
(5, 'Butter Croissant',    'MAKANAN', 20000.00, 0);

-- 5. Data Resep (Takaran Bahan per 1 Porsi Menu)
INSERT INTO resep (id_resep, id_menu, id_bahan, takaran) VALUES
-- Kopi Susu Gula Aren
(1, 1, 1,  18.00),
(2, 1, 2, 120.00),
(3, 1, 3,  25.00),
-- Americano
(4, 2, 1,  18.00),
-- Matcha Latte
(5, 3, 4,  15.00),
(6, 3, 2, 150.00),
-- Vanilla Latte
(7, 4, 1,  18.00),
(8, 4, 2, 130.00),
(9, 4, 5,  20.00),
-- Butter Croissant
(10, 5, 6, 1.00);

-- 6. Data Penjualan Awal (Header Transaksi di Beberapa Tanggal)
INSERT INTO penjualan (id_penjualan, id_pengguna, tanggal, total_bayar, uang_diterima, kembalian) VALUES
(1, 2, '2026-12-18 09:15:00', 64000.00,  70000.00,  6000.00),
(2, 2, '2026-12-19 14:30:00', 68000.00, 100000.00, 32000.00),
(3, 1, '2026-12-20 16:45:00', 66000.00,  70000.00,  4000.00);

-- 7. Data Detail Penjualan (Item per Transaksi)
INSERT INTO detail_penjualan (id_detail, id_penjualan, id_menu, qty, harga_satuan, subtotal) VALUES
-- Transaksi 1 (2x Kopi Susu Gula Aren + 1x Butter Croissant = 64.000)
(1, 1, 1, 2, 22000.00, 44000.00),
(2, 1, 5, 1, 20000.00, 20000.00),
-- Transaksi 2 (1x Americano + 2x Matcha Latte = 68.000)
(3, 2, 2, 1, 18000.00, 18000.00),
(4, 2, 3, 2, 25000.00, 50000.00),
-- Transaksi 3 (3x Kopi Susu Gula Aren = 66.000)
(5, 3, 1, 3, 22000.00, 66000.00);

-- 8. Data Sampel Stok Opname
INSERT INTO stok_opname (id_opname, tanggal, id_bahan, stok_sistem, stok_fisik, selisih, keterangan, id_pengguna) VALUES
(1, '2026-12-19 21:00:00', 1, 1520.00, 1500.00, -20.00, 'Selisih kalibrasi grinder', 1),
(2, '2026-12-19 21:10:00', 6,   25.00,   25.00,   0.00, 'Stok fisik sesuai sistem',  1);