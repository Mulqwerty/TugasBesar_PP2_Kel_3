package dao;

import java.sql.SQLException;
import java.util.List;
import model.DetailPenjualan;
import model.Penjualan;

public interface PenjualanDAO {

    List<String> cekKecukupanBahan(List<DetailPenjualan> items)
            throws SQLException;

    int simpanTransaksi(Penjualan penjualan)
            throws SQLException;

    List<Penjualan> ambilRiwayatPenjualan()
            throws SQLException;

    List<DetailPenjualan> ambilDetailPenjualan(int idPenjualan)
            throws SQLException;

    List<String> ambilRingkasanPemakaianBahan(int idPenjualan)
            throws SQLException;
}