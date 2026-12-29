
package model;

import java.math.BigDecimal;

public class Makanan extends Menu {

    private String porsi;
    private String kemasan;

    private static final BigDecimal TAMBAHAN_PORSI_BESAR =
            new BigDecimal("5000");

    public Makanan() {
        super();
        this.porsi = "BIASA";
        this.kemasan = "PIRING";
    }

    public Makanan(int idMenu, String namaMenu,
                   BigDecimal hargaDasar, boolean promoAktif) {
        super(idMenu, namaMenu, hargaDasar, promoAktif);
        this.porsi = "BIASA";
        this.kemasan = "PIRING";
    }

    public Makanan(String namaMenu, BigDecimal hargaDasar,
                   boolean promoAktif) {
        super(namaMenu, hargaDasar, promoAktif);
        this.porsi = "BIASA";
        this.kemasan = "PIRING";
    }

    public Makanan(String namaMenu, BigDecimal hargaDasar,
                   boolean promoAktif, String porsi, String kemasan) {
        super(namaMenu, hargaDasar, promoAktif);
        setPorsi(porsi);
        setKemasan(kemasan);
    }

    public String getPorsi() {
        return porsi;
    }

    public void setPorsi(String porsi) {
        if (porsi == null || porsi.trim().isEmpty()) {
            throw new IllegalArgumentException("Porsi tidak boleh kosong!");
        }
        this.porsi = porsi.trim().toUpperCase();
    }

    public String getKemasan() {
        return kemasan;
    }

    public void setKemasan(String kemasan) {
        if (kemasan == null || kemasan.trim().isEmpty()) {
            throw new IllegalArgumentException("Kemasan tidak boleh kosong!");
        }
        this.kemasan = kemasan.trim();
    }

    @Override
    public String getTipeMenu() {
        return "MAKANAN";
    }

    @Override
    public BigDecimal hitungHargaJual() {
        BigDecimal harga = getHargaDasar();

        if ("BESAR".equals(porsi)) {
            harga = harga.add(TAMBAHAN_PORSI_BESAR);
        }

        return harga;
    }

    @Override
    public String getInfoKategori() {
        return "Makanan - Porsi: " + porsi
                + ", Kemasan: " + kemasan;
    }
}
