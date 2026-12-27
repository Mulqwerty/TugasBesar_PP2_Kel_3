
package dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import model.StokOpname;
import util.KoneksiDB;

public class StokOpnameDAOImpl implements StokOpnameDAO {

    @Override
    public void simpan(StokOpname opname) throws SQLException {
        if (opname == null) {
            throw new IllegalArgumentException("Data stok opname tidak boleh kosong!");
        }

        if (opname.getStokFisik() == null
                || opname.getStokFisik().signum() < 0) {
            throw new IllegalArgumentException("Stok fisik tidak boleh negatif!");
        }

        String sqlInsert = "INSERT INTO stok_opname "
                + "(tanggal, id_bahan, stok_sistem, stok_fisik, selisih, keterangan, id_pengguna) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        String sqlUpdate = "UPDATE bahan SET stok = ? WHERE id_bahan = ?";

        try (Connection conn = KoneksiDB.getConnection()) {
            conn.setAutoCommit(false);

            try {
                BigDecimal stokSistem;

                // Ambil stok sistem terbaru dan kunci baris bahan.
                String sqlCek = "SELECT stok FROM bahan WHERE id_bahan = ? FOR UPDATE";

                try (PreparedStatement psCek = conn.prepareStatement(sqlCek)) {
                    psCek.setInt(1, opname.getIdBahan());

                    try (ResultSet rs = psCek.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Data bahan tidak ditemukan!");
                        }
                        stokSistem = rs.getBigDecimal("stok");
                    }
                }

                if (opname.getStokSistem() != null
                        && stokSistem.compareTo(opname.getStokSistem()) != 0) {
                    throw new SQLException("Stok berubah. Klik Refresh dan periksa kembali.");
                }
                opname.setStokSistem(stokSistem);
                BigDecimal selisih = opname.hitungSelisih();

                if (selisih.signum() != 0 && (opname.getKeterangan() == null
                        || opname.getKeterangan().trim().isEmpty())) {
                    throw new SQLException("Isi keterangan untuk selisih stok.");
                }

                try (PreparedStatement psInsert = conn.prepareStatement(sqlInsert)) {
                    psInsert.setTimestamp(1, Timestamp.valueOf(opname.getTanggal()));
                    psInsert.setInt(2, opname.getIdBahan());
                    psInsert.setBigDecimal(3, stokSistem);
                    psInsert.setBigDecimal(4, opname.getStokFisik());
                    psInsert.setBigDecimal(5, selisih);
                    psInsert.setString(6, opname.getKeterangan());
                    psInsert.setInt(7, opname.getIdPengguna());
                    psInsert.executeUpdate();
                }

                try (PreparedStatement psUpdate = conn.prepareStatement(sqlUpdate)) {
                    psUpdate.setBigDecimal(1, opname.getStokFisik());
                    psUpdate.setInt(2, opname.getIdBahan());

                    if (psUpdate.executeUpdate() == 0) {
                        throw new SQLException("Gagal memperbarui stok bahan!");
                    }
                }

                conn.commit();

            } catch (Exception e) {
                conn.rollback();

                if (e instanceof SQLException) {
                    throw (SQLException) e;
                }

                throw new SQLException("Gagal menyimpan stok opname: " + e.getMessage(), e);

            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    @Override
    public List<StokOpname> findAll() throws SQLException {
        String sql = "SELECT * FROM stok_opname ORDER BY tanggal DESC, id_opname DESC";
        return ambilData(sql, 0, false);
    }

    @Override
    public List<StokOpname> findByBahan(int idBahan) throws SQLException {
        String sql = "SELECT * FROM stok_opname "
                + "WHERE id_bahan = ? ORDER BY tanggal DESC, id_opname DESC";
        return ambilData(sql, idBahan, true);
    }

    private List<StokOpname> ambilData(
            String sql, int idBahan, boolean filter) throws SQLException {

        List<StokOpname> daftar = new ArrayList<>();

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (filter) {
                ps.setInt(1, idBahan);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    StokOpname opname = new StokOpname(
                            rs.getInt("id_opname"),
                            rs.getTimestamp("tanggal").toLocalDateTime(),
                            rs.getInt("id_bahan"),
                            rs.getBigDecimal("stok_sistem"),
                            rs.getBigDecimal("stok_fisik"),
                            rs.getString("keterangan"),
                            rs.getInt("id_pengguna")
                    );

                    daftar.add(opname);
                }
            }
        }

        return daftar;
    }
}
