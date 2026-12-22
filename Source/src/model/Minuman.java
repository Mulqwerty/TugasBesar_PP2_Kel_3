
package model;

import java.math.BigDecimal;

public class Minuman extends Menu implements Diskon {

    private static final double PERSENTASE_DISKON = 10.0;

    public Minuman() {
        super();
    }

    public Minuman(int idMenu, String namaMenu, BigDecimal hargaDasar, boolean promoAktif) {
        super(idMenu, namaMenu, hargaDasar, promoAktif);
    }

    public Minuman(String namaMenu, BigDecimal hargaDasar, boolean promoAktif) {
        super(namaMenu, hargaDasar, promoAktif);
    }

    @Override
    public String getTipeMenu() {
        return "MINUMAN";
    }

    @Override
    public double hitungDiskon(double subtotal) {
        if (subtotal < 0) {
            throw new IllegalArgumentException("Subtotal tidak boleh negatif!");
        }

        if (isPromoAktif()) {
            return subtotal * PERSENTASE_DISKON / 100.0;
        }

        return 0.0;
    }
}