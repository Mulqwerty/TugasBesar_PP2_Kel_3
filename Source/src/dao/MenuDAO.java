package dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Makanan;
import model.Menu;
import model.Minuman;
import model.Resep;
import util.KoneksiDB;

public class MenuDAO {

    public List<Menu> findAll() throws SQLException {
        String sql = "SELECT id_menu, nama_menu, tipe_menu, harga_dasar, promo_aktif "
                   + "FROM menu ORDER BY nama_menu ASC";
        List<Menu> daftarMenu = new ArrayList<>();

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                daftarMenu.add(mapMenu(rs));
            }
        }
        return daftarMenu;
    }

    public Menu findById(int idMenu) throws SQLException {
        String sql = "SELECT id_menu, nama_menu, tipe_menu, harga_dasar, promo_aktif "
                   + "FROM menu WHERE id_menu = ?";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idMenu);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapMenu(rs);
                }
            }
        }
        return null;
    }

    public int insert(Menu menu) throws SQLException {
        String sql = "INSERT INTO menu (nama_menu, tipe_menu, harga_dasar, promo_aktif) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, menu.getNamaMenu());
            ps.setString(2, menu.getTipeMenu());
            ps.setBigDecimal(3, menu.getHargaDasar());
            ps.setInt(4, menu.isPromoAktif() ? 1 : 0);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int generatedId = keys.getInt(1);
                    menu.setIdMenu(generatedId);
                    return generatedId;
                }
            }
        }
        return -1;
    }

    public boolean update(Menu menu) throws SQLException {
        String sql = "UPDATE menu SET nama_menu = ?, tipe_menu = ?, harga_dasar = ?, promo_aktif = ? "
                   + "WHERE id_menu = ?";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, menu.getNamaMenu());
            ps.setString(2, menu.getTipeMenu());
            ps.setBigDecimal(3, menu.getHargaDasar());
            ps.setInt(4, menu.isPromoAktif() ? 1 : 0);
            ps.setInt(5, menu.getIdMenu());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int idMenu) throws SQLException {
        String sql = "DELETE FROM menu WHERE id_menu = ?";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idMenu);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Resep> findResepByMenu(int idMenu) throws SQLException {
        String sql = "SELECT r.id_resep, r.id_menu, r.id_bahan, r.takaran, "
                   + "b.nama_bahan, b.satuan "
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
                    Resep resep = new Resep();
                    resep.setIdResep(rs.getInt("id_resep"));
                    resep.setIdMenu(rs.getInt("id_menu"));
                    resep.setIdBahan(rs.getInt("id_bahan"));
                    resep.setTakaran(rs.getBigDecimal("takaran"));
                    resep.setNamaBahan(rs.getString("nama_bahan"));
                    resep.setSatuan(rs.getString("satuan"));
                    daftarResep.add(resep);
                }
            }
        }
        return daftarResep;
    }

    public boolean upsertResep(Resep resep) throws SQLException {
        String sql = "INSERT INTO resep (id_menu, id_bahan, takaran) VALUES (?, ?, ?) "
                   + "ON DUPLICATE KEY UPDATE takaran = VALUES(takaran)";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, resep.getIdMenu());
            ps.setInt(2, resep.getIdBahan());
            ps.setBigDecimal(3, resep.getTakaran());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteResep(int idResep) throws SQLException {
        String sql = "DELETE FROM resep WHERE id_resep = ?";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idResep);
            return ps.executeUpdate() > 0;
        }
    }

    private Menu mapMenu(ResultSet rs) throws SQLException {
        int idMenu = rs.getInt("id_menu");
        String namaMenu = rs.getString("nama_menu");
        String tipeMenu = rs.getString("tipe_menu");
        BigDecimal hargaDasar = rs.getBigDecimal("harga_dasar");
        boolean promoAktif = rs.getInt("promo_aktif") == 1;

        if ("MAKANAN".equalsIgnoreCase(tipeMenu)) {
            return new Makanan(idMenu, namaMenu, hargaDasar, promoAktif);
        }
        return new Minuman(idMenu, namaMenu, hargaDasar, promoAktif);
    }
}