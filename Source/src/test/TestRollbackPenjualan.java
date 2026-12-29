
package test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import dao.PenjualanDAO;
import dao.PenjualanDAOImpl;
import model.DetailPenjualan;
import model.Penjualan;

public class TestRollbackPenjualan {

    public static void main(String[] args) {

        PenjualanDAO dao = new PenjualanDAOImpl();

        try {
            DetailPenjualan detail = new DetailPenjualan(
                    1,
                    1,
                    new BigDecimal("18000")
            );

            List<DetailPenjualan> items = new ArrayList<>();
            items.add(detail);

            Penjualan penjualan = new Penjualan();
            penjualan.setIdPengguna(1);
            penjualan.setItems(items);
            penjualan.setTotalBayar(new BigDecimal("18000"));
            penjualan.setUangDiterima(new BigDecimal("20000"));

            dao.simpanTransaksi(penjualan);

            System.out.println(
                    "PENGUJIAN GAGAL: Transaksi seharusnya dibatalkan!"
            );

        } catch (Exception e) {
            System.out.println("PENGUJIAN ROLLBACK BERHASIL!");
            System.out.println("Penyebab: " + e.getMessage());
            System.out.println("Transaksi seharusnya dibatalkan.");
        }
    }
}
