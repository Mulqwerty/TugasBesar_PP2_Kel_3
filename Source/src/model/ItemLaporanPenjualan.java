
package model;

import java.math.BigDecimal;

public class ItemLaporanPenjualan {

    private int idMenu;
    private String namaMenu;
    private int totalTerjual;
    private BigDecimal totalPendapatan;

    public ItemLaporanPenjualan(
            int idMenu,
            String namaMenu,
            int totalTerjual,
            BigDecimal totalPendapatan) {

        this.idMenu = idMenu;
        this.namaMenu = namaMenu;
        this.totalTerjual = totalTerjual;
        this.totalPendapatan = totalPendapatan;
    }

    public int getIdMenu() {
        return idMenu;
    }

    public String getNamaMenu() {
        return namaMenu;
    }

    public int getTotalTerjual() {
        return totalTerjual;
    }

    public BigDecimal getTotalPendapatan() {
        return totalPendapatan;
    }
}
