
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

public class PenjualanDAOImpl implements PenjualanDAO {

    @Override
    public List<String> cekKecukupanBahan(List<DetailPenjualan> items)
            throws SQLException {

        List<String> bahanKurang = new ArrayList<>();

        if (items == null || items.isEmpty()) {
            return bahanKurang;
        }

        String sql = "SELECT r.id_bahan, "
                + "SUM(r.takaran * ?) AS kebutuhan, "
                + "b.stok, b.nama_bahan "
                + "FROM resep r "
                + "JOIN bahan b ON r.id_bahan = b.id_bahan "
                + "WHERE r.id_menu = ? "
                + "GROUP BY r.id_bahan, b.stok, b.nama_bahan";

        Map<Integer, BigDecimal> totalKebutuhan = new LinkedHashMap<>();
        Map<Integer, BigDecimal> stokTersedia = new LinkedHashMap<>();
        Map<Integer, String> namaBahan = new LinkedHashMap<>();

        try (Connection conn = KoneksiDB.getConnection()) {

            for (DetailPenjualan item : items) {

                if (item == null) {
                    bahanKurang.add("Detail menu tidak valid.");
                    continue;
                }

                if (item.getJumlah() <= 0) {
                    bahanKurang.add("Jumlah menu harus lebih dari 0.");
                    continue;
                }

                boolean resepDitemukan = false;

                try (PreparedStatement ps = conn.prepareStatement(sql)) {

                    ps.setInt(1, item.getJumlah());
                    ps.setInt(2, item.getIdMenu());

                    try (ResultSet rs = ps.executeQuery()) {

                        while (rs.next()) {

                            resepDitemukan = true;

                            int idBahan = rs.getInt("id_bahan");
                            BigDecimal kebutuhan = rs.getBigDecimal("kebutuhan");
                            BigDecimal stok = rs.getBigDecimal("stok");

                            totalKebutuhan.merge(
                                    idBahan,
                                    kebutuhan,
                                    BigDecimal::add);

                            stokTersedia.put(idBahan, stok);

                            namaBahan.put(
                                    idBahan,
                                    rs.getString("nama_bahan"));
                        }
                    }
                }

                if (!resepDitemukan) {
                    bahanKurang.add(
                            "Resep belum tersedia untuk menu ID "
                                    + item.getIdMenu());
                }
            }
        }

        for (Map.Entry<Integer, BigDecimal> entry : totalKebutuhan.entrySet()) {

            int idBahan = entry.getKey();
            BigDecimal kebutuhan = entry.getValue();
            BigDecimal stok = stokTersedia.get(idBahan);

            if (stok == null || stok.compareTo(kebutuhan) < 0) {
                bahanKurang.add(namaBahan.get(idBahan));
            }
        }

        return bahanKurang;
    }

    @Override
    public int simpanTransaksi(Penjualan penjualan)
            throws SQLException {

        if (penjualan == null
                || penjualan.getItems() == null
                || penjualan.getItems().isEmpty()) {

            throw new IllegalArgumentException(
                    "Item penjualan tidak boleh kosong!");
        }

        List<String> bahanTidakCukup =
                cekKecukupanBahan(penjualan.getItems());

        if (!bahanTidakCukup.isEmpty()) {
            throw new SQLException(
                    "Transaksi tidak dapat diproses: "
                            + String.join(", ", bahanTidakCukup));
        }

        String sqlInsertHeader = "INSERT INTO penjualan "
                + "(id_pengguna, total_bayar, uang_diterima, kembalian) "
                + "VALUES (?, ?, ?, ?)";

        String sqlInsertDetail = "INSERT INTO detail_penjualan "
                + "(id_penjualan, id_menu, qty, harga_satuan, subtotal) "
                + "VALUES (?, ?, ?, ?, ?)";
        String sqlCekStok = "SELECT stok, nama_bahan FROM bahan WHERE id_bahan = ? FOR UPDATE";
        String sqlPotongStok = "UPDATE bahan SET stok = stok - ? "
                + "WHERE id_bahan = ? AND stok >= ?";

        Map<Integer, BigDecimal> totalKebutuhanBahan =
                new LinkedHashMap<>();

        BigDecimal totalBayar = BigDecimal.ZERO;

        try (Connection conn = KoneksiDB.getConnection()) {

            conn.setAutoCommit(false);

            try {

                String sqlKebutuhan = "SELECT r.id_bahan, "
                        + "SUM(r.takaran * ?) AS kebutuhan "
                        + "FROM resep r "
                        + "WHERE r.id_menu = ? "
                        + "GROUP BY r.id_bahan";

                for (DetailPenjualan item : penjualan.getItems()) {

                    if (item == null
                            || item.getJumlah() <= 0
                            || item.getHargaSatuan() == null) {

                        throw new SQLException(
                                "Detail penjualan tidak valid.");
                    }

                    BigDecimal subtotal = item.getHargaSatuan().multiply(
                            BigDecimal.valueOf(item.getJumlah()));

                    item.setSubtotal(subtotal);
                    totalBayar = totalBayar.add(subtotal);

                    try (PreparedStatement ps =
                            conn.prepareStatement(sqlKebutuhan)) {

                        ps.setInt(1, item.getJumlah());
                        ps.setInt(2, item.getIdMenu());

                        try (ResultSet rs = ps.executeQuery()) {

                            while (rs.next()) {

                                int idBahan = rs.getInt("id_bahan");

                                BigDecimal kebutuhan =
                                        rs.getBigDecimal("kebutuhan");

                                totalKebutuhanBahan.merge(
                                        idBahan,
                                        kebutuhan,
                                        BigDecimal::add);
                            }
                        }
                    }
                }
try (PreparedStatement psCekStok =
        conn.prepareStatement(sqlCekStok)) {

    for (Map.Entry<Integer, BigDecimal> entry
            : totalKebutuhanBahan.entrySet()) {

        int idBahan = entry.getKey();
        BigDecimal kebutuhan = entry.getValue();

        psCekStok.setInt(1, idBahan);

        try (ResultSet rs = psCekStok.executeQuery()) {

            if (!rs.next()) {
                throw new SQLException(
                        "Bahan tidak ditemukan: " + idBahan);
            }

            BigDecimal stok = rs.getBigDecimal("stok");
            String namaBahan = rs.getString("nama_bahan");

            if (stok == null || stok.compareTo(kebutuhan) < 0) {
                throw new SQLException(
                        "Stok tidak cukup untuk bahan: " + namaBahan);
            }
        }
    }
}
                BigDecimal uangDiterima = penjualan.getUangDiterima();

                if (uangDiterima == null
                        || uangDiterima.compareTo(totalBayar) < 0) {

                    throw new SQLException(
                            "Uang pembayaran tidak mencukupi.");
                }

                BigDecimal kembalian =
                        uangDiterima.subtract(totalBayar);

                int idPenjualan;

                try (PreparedStatement psHeader =
                        conn.prepareStatement(
                                sqlInsertHeader,
                                Statement.RETURN_GENERATED_KEYS)) {

                    psHeader.setInt(
                            1,
                            penjualan.getIdPengguna());

                    psHeader.setBigDecimal(2, totalBayar);
                    psHeader.setBigDecimal(3, uangDiterima);
                    psHeader.setBigDecimal(4, kembalian);

                    psHeader.executeUpdate();

                    try (ResultSet keys = psHeader.getGeneratedKeys()) {

                        if (!keys.next()) {
                            throw new SQLException(
                                    "Gagal mengambil ID penjualan baru.");
                        }

                        idPenjualan = keys.getInt(1);
                    }
                }

                penjualan.setIdPenjualan(idPenjualan);
                penjualan.setTotalBayar(totalBayar);

                try (PreparedStatement psDetail =
                        conn.prepareStatement(sqlInsertDetail)) {

                    for (DetailPenjualan item : penjualan.getItems()) {

                        psDetail.setInt(1, idPenjualan);
                        psDetail.setInt(2, item.getIdMenu());
                        psDetail.setInt(3, item.getJumlah());
                        psDetail.setBigDecimal(
                                4, item.getHargaSatuan());
                        psDetail.setBigDecimal(
                                5, item.getSubtotal());

                        psDetail.addBatch();
                    }

                    psDetail.executeBatch();
                }

                try (PreparedStatement psStok =
                        conn.prepareStatement(sqlPotongStok)) {

                    for (Map.Entry<Integer, BigDecimal> entry
                            : totalKebutuhanBahan.entrySet()) {

                        int idBahan = entry.getKey();
                        BigDecimal kebutuhan = entry.getValue();

                        psStok.setBigDecimal(1, kebutuhan);
                        psStok.setInt(2, idBahan);
                        psStok.setBigDecimal(3, kebutuhan);

                        if (psStok.executeUpdate() == 0) {
                            throw new SQLException(
                                    "Gagal memotong stok bahan ID: "
                                            + idBahan);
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

                throw new SQLException(
                        "Transaksi gagal: " + e.getMessage(),
                        e);

            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    @Override
    public List<Penjualan> ambilRiwayatPenjualan()
            throws SQLException {

        String sql = "SELECT id_penjualan, id_pengguna, tanggal, "
                + "total_bayar, uang_diterima, kembalian "
                + "FROM penjualan "
                + "ORDER BY tanggal DESC";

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
                p.setUangDiterima(rs.getBigDecimal("uang_diterima"));
                p.setKembalian(rs.getBigDecimal("kembalian"));
                
                list.add(p);
            }
        }

        return list;
    }
}
