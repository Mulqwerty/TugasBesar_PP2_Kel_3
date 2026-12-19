package model;

import java.math.BigDecimal;

public class Minuman extends Menu {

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
}