package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Bahan;
import util.KoneksiDB;

public class BahanDAOImpl implements BahanDAO {

    @Override
    public List<Bahan> findAll() throws SQLException {
        String sql = "SELECT id_bahan, nama_bahan, satuan, stok, stok_minimum "
                   + "FROM bahan ORDER BY nama_bahan ASC";
        List<Bahan> list = new ArrayList<>();

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapBahan(rs));
            }
        }
        return list;
    }

    @Override
    public Bahan findById(int idBahan) throws SQLException {
        String sql = "SELECT id_bahan, nama_bahan, satuan, stok, stok_minimum "
                   + "FROM bahan WHERE id_bahan = ?";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idBahan);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapBahan(rs);
                }
            }
        }
        return null;
    }

    @Override
    public int insert(Bahan bahan) throws SQLException {
        if (bahan == null) {
            throw new IllegalArgumentException("Data bahan tidak boleh null!");
        }

        String sql = "INSERT INTO bahan (nama_bahan, satuan, stok, stok_minimum) VALUES (?, ?, ?, ?)";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, bahan.getNamaBahan());
            ps.setString(2, bahan.getSatuan());
            ps.setBigDecimal(3, bahan.getStok());
            ps.setBigDecimal(4, bahan.getStokMinimum());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int idBaru = keys.getInt(1);
                    bahan.setIdBahan(idBaru);
                    return idBaru;
                }
            }
        }
        throw new SQLException("Gagal mengambil ID bahan baru.");
    }

    @Override
    public boolean update(Bahan bahan) throws SQLException {
        if (bahan == null || bahan.getIdBahan() <= 0) {
            throw new IllegalArgumentException("ID bahan tidak valid untuk update!");
        }

        String sql = "UPDATE bahan SET nama_bahan = ?, satuan = ?, stok = ?, stok_minimum = ? "
                   + "WHERE id_bahan = ?";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, bahan.getNamaBahan());
            ps.setString(2, bahan.getSatuan());
            ps.setBigDecimal(3, bahan.getStok());
            ps.setBigDecimal(4, bahan.getStokMinimum());
            ps.setInt(5, bahan.getIdBahan());

            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int idBahan) throws SQLException {
        String sql = "DELETE FROM bahan WHERE id_bahan = ?";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idBahan);
            return ps.executeUpdate() > 0;
        }
    }

    private Bahan mapBahan(ResultSet rs) throws SQLException {
        return new Bahan(
                rs.getInt("id_bahan"),
                rs.getString("nama_bahan"),
                rs.getString("satuan"),
                rs.getBigDecimal("stok"),
                rs.getBigDecimal("stok_minimum")
        );
    }
}