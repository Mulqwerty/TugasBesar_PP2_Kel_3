package dao;

import java.sql.SQLException;
import java.util.List;
import model.Bahan;

public interface BahanDAO {

    List<Bahan> findAll() throws SQLException;

    Bahan findById(int idBahan) throws SQLException;

    int insert(Bahan bahan) throws SQLException;

    boolean update(Bahan bahan) throws SQLException;

    boolean delete(int idBahan) throws SQLException;
}