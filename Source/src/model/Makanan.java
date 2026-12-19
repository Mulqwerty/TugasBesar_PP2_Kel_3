package model;

import java.math.BigDecimal;

public class Makanan extends Menu {

    public Makanan() {
        super();
    }

    public Makanan(int idMenu, String namaMenu, BigDecimal hargaDasar, boolean promoAktif) {
        super(idMenu, namaMenu, hargaDasar, promoAktif);
    }

    public Makanan(String namaMenu, BigDecimal hargaDasar, boolean promoAktif) {
        super(namaMenu, hargaDasar, promoAktif);
    }

    @Override
    public String getTipeMenu() {
        return "MAKANAN";
    }
}