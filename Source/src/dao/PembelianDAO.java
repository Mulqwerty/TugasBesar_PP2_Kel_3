package dao;

import java.sql.SQLException;
import java.util.List;
import model.PembelianBahan;

public interface PembelianDAO {

    int simpanPembelian(PembelianBahan pembelian) throws SQLException;

    List<PembelianBahan> findAll() throws SQLException;
}