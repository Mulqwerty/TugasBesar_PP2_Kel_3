package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import model.Menu;
import model.Makanan;
import model.Minuman;
import util.KoneksiDB;

public class MenuDAOImpl implements MenuDAO {
    @Override
    public List<Menu> findAll() throws SQLException {
        String sql = "SELECT id_menu, nama_menu, tipe_menu, "
                   + "harga_dasar, promo_aktif "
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

    @Override
    public Menu findById(int idMenu) throws SQLException {
        String sql = "SELECT id_menu, nama_menu, tipe_menu, "
                   + "harga_dasar, promo_aktif "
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

    @Override
    public int insert(Menu menu) throws SQLException {
        if (menu == null) {
            throw new IllegalArgumentException("Menu tidak boleh null!");
        }

        if (existsByNamaMenu(menu.getNamaMenu())) {
            throw new SQLException("Nama menu sudah digunakan!");
        }

        String sql = "INSERT INTO menu "
                   + "(nama_menu, tipe_menu, harga_dasar, promo_aktif) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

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

    @Override
    public boolean update(Menu menu) throws SQLException {
        if (menu == null) {
            throw new IllegalArgumentException("Menu tidak boleh null!");
        }

        if (existsByNamaMenuExceptId(
                menu.getNamaMenu(), menu.getIdMenu())) {
            throw new SQLException("Nama menu sudah digunakan!");
        }

        String sql = "UPDATE menu SET nama_menu = ?, "
                   + "tipe_menu = ?, harga_dasar = ?, promo_aktif = ? "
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

    @Override
    public boolean delete(int idMenu) throws SQLException {
        String sql = "DELETE FROM menu WHERE id_menu = ?";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idMenu);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean existsByNamaMenu(String namaMenu)
            throws SQLException {

        String sql = "SELECT COUNT(*) FROM menu "
                   + "WHERE LOWER(nama_menu) = LOWER(?)";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, namaMenu.trim());

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    @Override
    public boolean existsByNamaMenuExceptId(
            String namaMenu, int idMenu) throws SQLException {

        String sql = "SELECT COUNT(*) FROM menu "
                   + "WHERE LOWER(nama_menu) = LOWER(?) "
                   + "AND id_menu <> ?";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, namaMenu.trim());
            ps.setInt(2, idMenu);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    // Pencarian menu berdasarkan nama dan filter tipe menu
    public List<Menu> searchAndFilter(String keyword, String tipeMenu)
            throws SQLException {

        if (keyword == null) {
            keyword = "";
        }

        StringBuilder sql = new StringBuilder(
            "SELECT id_menu, nama_menu, tipe_menu, "
          + "harga_dasar, promo_aktif "
          + "FROM menu WHERE nama_menu LIKE ? "
        );

        boolean filterTipe = tipeMenu != null
                && !tipeMenu.trim().isEmpty()
                && !tipeMenu.equalsIgnoreCase("SEMUA");

        if (filterTipe) {
            sql.append("AND tipe_menu = ? ");
        }

        sql.append("ORDER BY nama_menu ASC");

        List<Menu> daftarMenu = new ArrayList<>();

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            ps.setString(1, "%" + keyword.trim() + "%");

            if (filterTipe) {
                ps.setString(2, tipeMenu.trim().toUpperCase());
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftarMenu.add(mapMenu(rs));
                }
            }
        }

        return daftarMenu;
    }

    private Menu mapMenu(ResultSet rs) throws SQLException {
        int idMenu = rs.getInt("id_menu");
        String namaMenu = rs.getString("nama_menu");
        String tipeMenu = rs.getString("tipe_menu");
        BigDecimal hargaDasar = rs.getBigDecimal("harga_dasar");
        boolean promoAktif = rs.getInt("promo_aktif") == 1;

        if ("MAKANAN".equalsIgnoreCase(tipeMenu)) {
            return new Makanan(
                idMenu, namaMenu, hargaDasar, promoAktif
            );
        }

        return new Minuman(
            idMenu, namaMenu, hargaDasar, promoAktif
        );
    }
}
