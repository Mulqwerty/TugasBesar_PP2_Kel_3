
package dao;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import model.ItemLaporanPenjualan;

public interface LaporanDAO {

    List<ItemLaporanPenjualan> getLaporanPenjualan(
            LocalDate tanggalMulai,
            LocalDate tanggalSelesai
    ) throws SQLException;

}
