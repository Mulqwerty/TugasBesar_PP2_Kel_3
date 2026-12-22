
package dao;

import java.sql.SQLException;
import java.util.List;
import model.Menu;

public interface MenuDAO {

    // Mengambil seluruh data menu
    List<Menu> findAll() throws SQLException;

    // Mengambil menu berdasarkan ID
    Menu findById(int idMenu) throws SQLException;

    // Menambahkan menu baru
    int insert(Menu menu) throws SQLException;

    // Mengubah data menu
    boolean update(Menu menu) throws SQLException;

    // Menghapus menu berdasarkan ID
    boolean delete(int idMenu) throws SQLException;

    // Memeriksa apakah nama menu sudah digunakan
    boolean existsByNamaMenu(String namaMenu) throws SQLException;

    // Memeriksa duplikasi nama menu saat update
    boolean existsByNamaMenuExceptId(String namaMenu, int idMenu)
            throws SQLException;
}
