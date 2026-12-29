package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import model.PembelianBahan;
import util.KoneksiDB;

public class PembelianDAOImpl implements PembelianDAO {

    @Override
    public int simpanPembelian(PembelianBahan pembelian) throws SQLException {
        if (pembelian == null) {
            throw new IllegalArgumentException("Data pembelian tidak boleh null!");
        }

        String sqlInsert = "INSERT INTO pembelian_bahan "
                         + "(id_bahan, id_pengguna, jumlah, harga_beli, supplier, keterangan) "
                         + "VALUES (?, ?, ?, ?, ?, ?)";
        String sqlTambahStok = "UPDATE bahan SET stok = stok + ? WHERE id_bahan = ?";

        try (Connection conn = KoneksiDB.getConnection()) {
            conn.setAutoCommit(false);

            try {
                int idPembelian;

                // 1. Simpan catatan pembelian bahan
                try (PreparedStatement psInsert = conn.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS)) {
                    psInsert.setInt(1, pembelian.getIdBahan());
                    psInsert.setInt(2, pembelian.getIdPengguna());
                    psInsert.setBigDecimal(3, pembelian.getJumlah());
                    psInsert.setBigDecimal(4, pembelian.getHargaBeli());
                    psInsert.setString(5, pembelian.getSupplier());
                    psInsert.setString(6, pembelian.getKeterangan());
                    psInsert.executeUpdate();

                    try (ResultSet keys = psInsert.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Gagal mengambil ID pembelian baru.");
                        }
                        idPembelian = keys.getInt(1);
                        pembelian.setIdPembelian(idPembelian);
                    }
                }

                // 2. Tambah stok pada tabel bahan secara otomatis
                try (PreparedStatement psStok = conn.prepareStatement(sqlTambahStok)) {
                    psStok.setBigDecimal(1, pembelian.getJumlah());
                    psStok.setInt(2, pembelian.getIdBahan());
                    if (psStok.executeUpdate() == 0) {
                        throw new SQLException("Bahan dengan ID " + pembelian.getIdBahan() + " tidak ditemukan.");
                    }
                }

                conn.commit();
                return idPembelian;
            } catch (Exception e) {
                conn.rollback();
                if (e instanceof SQLException) {
                    throw (SQLException) e;
                }
                throw new SQLException("Transaksi pembelian gagal: " + e.getMessage(), e);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    @Override
    public List<PembelianBahan> findAll() throws SQLException {
        String sql = "SELECT pb.id_pembelian, pb.id_bahan, b.nama_bahan, b.satuan, "
                   + "pb.id_pengguna, p.nama_lengkap, pb.tanggal_beli, pb.jumlah, "
                   + "pb.harga_beli, pb.supplier, pb.keterangan "
                   + "FROM pembelian_bahan pb "
                   + "JOIN bahan b ON pb.id_bahan = b.id_bahan "
                   + "JOIN pengguna p ON pb.id_pengguna = p.id_pengguna "
                   + "ORDER BY pb.tanggal_beli DESC";

        List<PembelianBahan> list = new ArrayList<>();

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                PembelianBahan pb = new PembelianBahan();
                pb.setIdPembelian(rs.getInt("id_pembelian"));
                pb.setIdBahan(rs.getInt("id_bahan"));
                pb.setNamaBahan(rs.getString("nama_bahan"));
                pb.setSatuan(rs.getString("satuan"));
                pb.setIdPengguna(rs.getInt("id_pengguna"));
                pb.setNamaPengguna(rs.getString("nama_lengkap"));

                Timestamp ts = rs.getTimestamp("tanggal_beli");
                if (ts != null) {
                    pb.setTanggalBeli(ts.toLocalDateTime());
                }

                pb.setJumlah(rs.getBigDecimal("jumlah"));
                pb.setHargaBeli(rs.getBigDecimal("harga_beli"));
                pb.setSupplier(rs.getString("supplier"));
                pb.setKeterangan(rs.getString("keterangan"));
                list.add(pb);
            }
        }
        return list;
    }
}