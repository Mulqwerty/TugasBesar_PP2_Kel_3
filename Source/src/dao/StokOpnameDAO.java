
package dao;

import java.sql.SQLException;
import java.util.List;
import model.StokOpname;

public interface StokOpnameDAO {

    void simpan(StokOpname stokOpname) throws SQLException;

    List<StokOpname> findAll() throws SQLException;

    List<StokOpname> findByBahan(int idBahan) throws SQLException;
}
