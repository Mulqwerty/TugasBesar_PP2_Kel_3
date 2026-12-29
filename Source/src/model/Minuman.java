
package model;

import java.math.BigDecimal;

public class Minuman extends Menu implements Diskon {

    private static final double PERSENTASE_DISKON = 10.0;

    private String ukuran;
    private String suhu;

    private static final BigDecimal TAMBAHAN_UKURAN_BESAR =
            new BigDecimal("5000");

    public Minuman() {
        super();
        this.ukuran = "REGULER";
        this.suhu = "DINGIN";
    }

    public Minuman(int idMenu, String namaMenu,
                   BigDecimal hargaDasar, boolean promoAktif) {
        super(idMenu, namaMenu, hargaDasar, promoAktif);
        this.ukuran = "REGULER";
        this.suhu = "DINGIN";
    }

    public Minuman(String namaMenu, BigDecimal hargaDasar,
                   boolean promoAktif) {
        super(namaMenu, hargaDasar, promoAktif);
        this.ukuran = "REGULER";
        this.suhu = "DINGIN";
    }

    public Minuman(String namaMenu, BigDecimal hargaDasar,
                   boolean promoAktif, String ukuran, String suhu) {
        super(namaMenu, hargaDasar, promoAktif);
        setUkuran(ukuran);
        setSuhu(suhu);
    }

    public String getUkuran() {
        return ukuran;
    }

    public void setUkuran(String ukuran) {
        if (ukuran == null || ukuran.trim().isEmpty()) {
            throw new IllegalArgumentException("Ukuran tidak boleh kosong!");
        }
        this.ukuran = ukuran.trim().toUpperCase();
    }

    public String getSuhu() {
        return suhu;
    }

    public void setSuhu(String suhu) {
        if (suhu == null || suhu.trim().isEmpty()) {
            throw new IllegalArgumentException("Suhu tidak boleh kosong!");
        }

        String nilai = suhu.trim().toUpperCase();

        if (!nilai.equals("PANAS") && !nilai.equals("DINGIN")) {
            throw new IllegalArgumentException(
                "Suhu harus PANAS atau DINGIN!"
            );
        }

        this.suhu = nilai;
    }

    @Override
    public String getTipeMenu() {
        return "MINUMAN";
    }

    @Override
    public BigDecimal hitungHargaJual() {
        BigDecimal harga = getHargaDasar();

        if ("BESAR".equals(ukuran)) {
            harga = harga.add(TAMBAHAN_UKURAN_BESAR);
        }

        return harga;
    }

    @Override
    public String getInfoKategori() {
        return "Minuman - Ukuran: " + ukuran
                + ", Suhu: " + suhu;
    }

    @Override
    public double hitungDiskon(double subtotal) {
        if (subtotal < 0) {
            throw new IllegalArgumentException(
                "Subtotal tidak boleh negatif!"
            );
        }

        if (isPromoAktif()) {
            return subtotal * PERSENTASE_DISKON / 100.0;
        }

        return 0.0;
    }
}
