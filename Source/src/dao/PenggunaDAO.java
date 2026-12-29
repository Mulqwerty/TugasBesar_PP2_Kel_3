package dao;

import java.sql.SQLException;
import model.Pengguna;

public interface PenggunaDAO {

    Pengguna login(String username, String plainPassword) throws SQLException;

    Pengguna findByUsername(String username) throws SQLException;
}