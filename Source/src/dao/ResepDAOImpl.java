
package dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Resep;
import util.KoneksiDB;

public class ResepDAOImpl implements ResepDAO {

    @Override
    public List<Resep> findByMenuId(int idMenu) throws SQLException {
        String sql = "SELECT r.id_resep, r.id_menu, r.id_bahan, "
                   + "r.takaran, b.nama_bahan, b.satuan "
                   + "FROM resep r "
                   + "JOIN bahan b ON r.id_bahan = b.id_bahan "
                   + "WHERE r.id_menu = ? "
                   + "ORDER BY b.nama_bahan ASC";

        List<Resep> daftarResep = new ArrayList<>();

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idMenu);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Resep resep = new Resep(
                        rs.getInt("id_menu"),
                        rs.getInt("id_bahan"),
                        rs.getString("nama_bahan"),
                        rs.getBigDecimal("takaran"),
                        rs.getString("satuan")
                    );

                    resep.setIdResep(rs.getInt("id_resep"));
                    daftarResep.add(resep);
                }
            }
        }

        return daftarResep;
    }

    @Override
    public int insert(Resep resep) throws SQLException {
        if (resep == null) {
            throw new IllegalArgumentException(
                "Data resep tidak boleh null!"
            );
        }

        if (resep.getTakaran() == null
                || resep.getTakaran().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                "Takaran harus lebih dari 0!"
            );
        }

        String sql = "INSERT INTO resep (id_menu, id_bahan, takaran) "
                   + "VALUES (?, ?, ?)";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 sql, PreparedStatement.RETURN_GENERATED_KEYS
             )) {

            ps.setInt(1, resep.getIdMenu());
            ps.setInt(2, resep.getIdBahan());
            ps.setBigDecimal(3, resep.getTakaran());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int generatedId = keys.getInt(1);
                    resep.setIdResep(generatedId);
                    return generatedId;
                }
            }
        }

        return -1;
    }

    @Override
    public boolean updateTakaran(
            int idResep, BigDecimal takaran) throws SQLException {

        if (takaran == null
                || takaran.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                "Takaran harus lebih dari 0!"
            );
        }

        String sql = "UPDATE resep SET takaran = ? WHERE id_resep = ?";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setBigDecimal(1, takaran);
            ps.setInt(2, idResep);

            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int idResep) throws SQLException {
        String sql = "DELETE FROM resep WHERE id_resep = ?";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idResep);

            return ps.executeUpdate() > 0;
        }
    }
}
