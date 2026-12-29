package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.Pengguna;
import util.KoneksiDB;
import util.PasswordUtil;

public class PenggunaDAOImpl implements PenggunaDAO {

    @Override
    public Pengguna login(String username, String plainPassword) throws SQLException {
        if (username == null || username.trim().isEmpty()
                || plainPassword == null || plainPassword.isEmpty()) {
            return null;
        }

        String passwordHash = PasswordUtil.hashPassword(plainPassword);
        String sql = "SELECT id_pengguna, username, password_hash, nama_lengkap, role, aktif "
                   + "FROM pengguna "
                   + "WHERE username = ? AND password_hash = ? AND aktif = 1";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username.trim());
            ps.setString(2, passwordHash);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapPengguna(rs);
                }
            }
        }
        return null;
    }

    @Override
    public Pengguna findByUsername(String username) throws SQLException {
        if (username == null || username.trim().isEmpty()) {
            return null;
        }

        String sql = "SELECT id_pengguna, username, password_hash, nama_lengkap, role, aktif "
                   + "FROM pengguna "
                   + "WHERE username = ?";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapPengguna(rs);
                }
            }
        }
        return null;
    }

    private Pengguna mapPengguna(ResultSet rs) throws SQLException {
        return new Pengguna(
                rs.getInt("id_pengguna"),
                rs.getString("username"),
                rs.getString("password_hash"),
                rs.getString("nama_lengkap"),
                rs.getString("role"),
                rs.getInt("aktif") == 1
        );
    }
}