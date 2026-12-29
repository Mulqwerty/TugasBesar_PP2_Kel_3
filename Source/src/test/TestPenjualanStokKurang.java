
package test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import dao.PenjualanDAO;
import dao.PenjualanDAOImpl;
import model.DetailPenjualan;
import model.Penjualan;

public class TestPenjualanStokKurang {

    public static void main(String[] args) {

        try {
            PenjualanDAO dao = new PenjualanDAOImpl();

            DetailPenjualan detail = new DetailPenjualan(
                    1,
                    2,
                    new BigDecimal("18000")
            );

            List<DetailPenjualan> items = new ArrayList<>();
            items.add(detail);

            Penjualan penjualan = new Penjualan();
            penjualan.setIdPengguna(1);
            penjualan.setItems(items);
            penjualan.setTotalBayar(new BigDecimal("36000"));
            penjualan.setUangDiterima(new BigDecimal("40000"));

            dao.simpanTransaksi(penjualan);

            System.out.println("PENGUJIAN GAGAL: Transaksi seharusnya ditolak!");

        } catch (Exception e) {
            System.out.println("PENGUJIAN BERHASIL!");
            System.out.println("Transaksi ditolak: " + e.getMessage());
        }
    }
}
