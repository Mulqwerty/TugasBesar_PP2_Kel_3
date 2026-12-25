
package test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import dao.PenjualanDAO;
import dao.PenjualanDAOImpl;
import model.DetailPenjualan;
import model.Penjualan;

public class TestPenjualan {

    public static void main(String[] args) {

        try {
            PenjualanDAO dao = new PenjualanDAOImpl();

            // Membuat detail transaksi Es Kopi Susu
            DetailPenjualan detail = new DetailPenjualan(
                    1,
                    1,
                    new BigDecimal("18000")
            );

            List<DetailPenjualan> items = new ArrayList<>();
            items.add(detail);

            // Membuat transaksi
            Penjualan penjualan = new Penjualan();
            penjualan.setIdPengguna(1);
            penjualan.setItems(items);
            penjualan.setTotalBayar(new BigDecimal("18000"));
            penjualan.setUangDiterima(new BigDecimal("20000"));

            // Menyimpan transaksi
            int idPenjualan = dao.simpanTransaksi(penjualan);

            System.out.println("Transaksi berhasil disimpan!");
            System.out.println("ID Penjualan: " + idPenjualan);
            System.out.println("Total Bayar: Rp18.000");
            System.out.println("Uang Diterima: Rp20.000");
            System.out.println("Kembalian: Rp2.000");

        } catch (Exception e) {
            System.out.println("Transaksi gagal: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
