
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.ItemLaporanPenjualan;
import util.KoneksiDB;

public class LaporanDAOImpl implements LaporanDAO {

    @Override
    public List<ItemLaporanPenjualan> getLaporanPenjualan(
            LocalDate tanggalMulai,
            LocalDate tanggalSelesai) throws SQLException {

        if (tanggalMulai == null || tanggalSelesai == null) {
            throw new IllegalArgumentException(
                    "Tanggal laporan wajib diisi!");
        }

        if (tanggalMulai.isAfter(tanggalSelesai)) {
            throw new IllegalArgumentException(
                    "Tanggal mulai tidak boleh melebihi tanggal selesai!");
        }

        String sql = "SELECT m.id_menu, m.nama_menu, "
                + "SUM(dp.qty) AS total_terjual, "
                + "SUM(dp.subtotal) AS total_pendapatan "
                + "FROM detail_penjualan dp "
                + "JOIN penjualan p "
                + "ON dp.id_penjualan = p.id_penjualan "
                + "JOIN menu m ON dp.id_menu = m.id_menu "
                + "WHERE p.tanggal >= ? AND p.tanggal < ? "
                + "GROUP BY m.id_menu, m.nama_menu "
                + "ORDER BY total_pendapatan DESC";

        List<ItemLaporanPenjualan> daftar = new ArrayList<>();

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setTimestamp(
                    1,
                    Timestamp.valueOf(tanggalMulai.atStartOfDay())
            );

            ps.setTimestamp(
                    2,
                    Timestamp.valueOf(
                            tanggalSelesai.plusDays(1).atStartOfDay())
            );

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {

                    ItemLaporanPenjualan item =
                            new ItemLaporanPenjualan(
                                    rs.getInt("id_menu"),
                                    rs.getString("nama_menu"),
                                    rs.getInt("total_terjual"),
                                    rs.getBigDecimal("total_pendapatan")
                            );

                    daftar.add(item);
                }
            }
        }

        return daftar;
    }
}
