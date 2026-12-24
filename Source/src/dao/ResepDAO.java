
package dao;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import model.Resep;

public interface ResepDAO {

    // Mengambil daftar komposisi resep berdasarkan ID menu
    List<Resep> findByMenuId(int idMenu) throws SQLException;

    // Menambahkan bahan ke dalam resep
    int insert(Resep resep) throws SQLException;

    // Mengubah takaran bahan pada resep
    boolean updateTakaran(int idResep, BigDecimal takaran)
            throws SQLException;

    // Menghapus bahan dari komposisi resep
    boolean delete(int idResep) throws SQLException;
}
