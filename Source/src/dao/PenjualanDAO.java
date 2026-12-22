package dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.DetailPenjualan;
import model.Penjualan;
import util.KoneksiDB;

public class PenjualanDAO {

    public int simpanTransaksi(Penjualan penjualan) throws SQLException {
        if (penjualan == null || penjualan.getItems() == null || penjualan.getItems().isEmpty()) {
            throw new IllegalArgumentException("Item penjualan tidak boleh kosong!");
        }

        String sqlKebutuhan = "SELECT r.id_bahan, SUM(r.takaran * ?) AS kebutuhan, b.stok, b.nama_bahan "
                           + "FROM resep r "
                           + "JOIN bahan b ON r.id_bahan = b.id_bahan "
                           + "WHERE r.id_menu = ? "
                           + "GROUP BY r.id_bahan, b.stok, b.nama_bahan";

        String sqlInsertHeader = "INSERT INTO penjualan (id_pengguna, total_bayar, uang_diterima, kembalian) "
                               + "VALUES (?, ?, ?, ?)";
        String sqlInsertDetail = "INSERT INTO detail_penjualan (id_penjualan, id_menu, qty, harga_satuan, subtotal) "
                               + "VALUES (?, ?, ?, ?, ?)";
        String sqlPotongStok = "UPDATE bahan SET stok = stok - ? "
                              + "WHERE id_bahan = ? AND stok >= ?";

        Map<Integer, BigDecimal> totalKebutuhanBahan = new LinkedHashMap<>();
        Map<Integer, String> namaBahanMap = new LinkedHashMap<>();
        BigDecimal totalBayar = BigDecimal.ZERO;

        try (Connection conn = KoneksiDB.getConnection()) {
            conn.setAutoCommit(false);

            try {
                // 1. Hitung kebutuhan bahan per item menu & subtotal
                for (DetailPenjualan item : penjualan.getItems()) {
                    BigDecimal hargaSatuan = item.getHargaSatuan();
                    BigDecimal subtotal = hargaSatuan.multiply(BigDecimal.valueOf(item.getJumlah()));
                    item.setSubtotal(subtotal);
                    totalBayar = totalBayar.add(subtotal);

                    try (PreparedStatement psKeb = conn.prepareStatement(sqlKebutuhan)) {
                        psKeb.setInt(1, item.getJumlah());
                        psKeb.setInt(2, item.getIdMenu());
                        try (ResultSet rs = psKeb.executeQuery()) {
                            while (rs.next()) {
                                int idBahan = rs.getInt("id_bahan");
                                BigDecimal keb = rs.getBigDecimal("kebutuhan");
                                String namaBahan = rs.getString("nama_bahan");
                                totalKebutuhanBahan.merge(idBahan, keb, BigDecimal::add);
                                namaBahanMap.put(idBahan, namaBahan);
                            }
                        }
                    }
                }

                // 2. Validasi uang diterima & hitung kembalian
                BigDecimal uangDiterima = penjualan.getUangDiterima() != null
                        ? penjualan.getUangDiterima()
                        : BigDecimal.ZERO;
                if (uangDiterima.compareTo(totalBayar) < 0) {
                    throw new IllegalArgumentException("Uang diterima kurang dari total bayar!");
                }
                penjualan.setTotalBayar(totalBayar);
                penjualan.setUangDiterima(uangDiterima); // otomatis menghitung kembalian di model
                BigDecimal kembalian = penjualan.getKembalian();

                // 3. Validasi stok cukup sebelum menulis transaksi
                for (Map.Entry<Integer, BigDecimal> entry : totalKebutuhanBahan.entrySet()) {
                    int idBahan = entry.getKey();
                    BigDecimal butuh = entry.getValue();
                    try (PreparedStatement psCek = conn.prepareStatement("SELECT stok FROM bahan WHERE id_bahan = ?")) {
                        psCek.setInt(1, idBahan);
                        try (ResultSet rs = psCek.executeQuery()) {
                            if (!rs.next() || rs.getBigDecimal("stok").compareTo(butuh) < 0) {
                                throw new SQLException("Stok bahan tidak cukup untuk: " + namaBahanMap.get(idBahan));
                            }
                        }
                    }
                }

                // 4. Simpan header penjualan
                int idPenjualan;
                try (PreparedStatement psHeader = conn.prepareStatement(sqlInsertHeader, Statement.RETURN_GENERATED_KEYS)) {
                    psHeader.setInt(1, penjualan.getIdPengguna());
                    psHeader.setBigDecimal(2, totalBayar);
                    psHeader.setBigDecimal(3, uangDiterima);
                    psHeader.setBigDecimal(4, kembalian);
                    psHeader.executeUpdate();

                    try (ResultSet keys = psHeader.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Gagal mengambil ID penjualan baru.");
                        }
                        idPenjualan = keys.getInt(1);
                        penjualan.setIdPenjualan(idPenjualan);
                    }
                }

                // 5. Simpan detail penjualan
                try (PreparedStatement psDetail = conn.prepareStatement(sqlInsertDetail)) {
                    for (DetailPenjualan item : penjualan.getItems()) {
                        psDetail.setInt(1, idPenjualan);
                        psDetail.setInt(2, item.getIdMenu());
                        psDetail.setInt(3, item.getJumlah());
                        psDetail.setBigDecimal(4, item.getHargaSatuan());
                        psDetail.setBigDecimal(5, item.getSubtotal());
                        psDetail.addBatch();
                    }
                    psDetail.executeBatch();
                }

                // 6. Potong stok bahan baku
                try (PreparedStatement psStok = conn.prepareStatement(sqlPotongStok)) {
                    for (Map.Entry<Integer, BigDecimal> entry : totalKebutuhanBahan.entrySet()) {
                        int idBahan = entry.getKey();
                        BigDecimal butuh = entry.getValue();
                        psStok.setBigDecimal(1, butuh);
                        psStok.setInt(2, idBahan);
                        psStok.setBigDecimal(3, butuh);
                        if (psStok.executeUpdate() == 0) {
                            throw new SQLException("Gagal memotong stok bahan ID: " + idBahan);
                        }
                    }
                }

                conn.commit();
                return idPenjualan;
            } catch (Exception e) {
                conn.rollback();
                if (e instanceof SQLException) {
                    throw (SQLException) e;
                }
                throw new SQLException("Transaksi gagal: " + e.getMessage(), e);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public List<Penjualan> findAll() throws SQLException {
        String sql = "SELECT id_penjualan, id_pengguna, tanggal, total_bayar, uang_diterima, kembalian "
                   + "FROM penjualan ORDER BY tanggal DESC";
        List<Penjualan> list = new ArrayList<>();

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Penjualan p = new Penjualan();
                p.setIdPenjualan(rs.getInt("id_penjualan"));
                p.setIdPengguna(rs.getInt("id_pengguna"));
                Timestamp ts = rs.getTimestamp("tanggal");
                if (ts != null) {
                    p.setTanggalJual(ts.toLocalDateTime());
                }
                p.setTotalBayar(rs.getBigDecimal("total_bayar"));
                p.setUangDiterima(rs.getBigDecimal("uang_diterima")); // otomatis menyinkronkan kembalian
                list.add(p);
            }
        }
        return list;
    }
}