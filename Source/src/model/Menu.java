package model;

import java.math.BigDecimal;

public abstract class Menu {

    private int idMenu;
    private String namaMenu;
    private BigDecimal hargaDasar;
    private boolean promoAktif;

    public Menu() {
    }

    public Menu(int idMenu, String namaMenu, BigDecimal hargaDasar, boolean promoAktif) {
        this.idMenu = idMenu;
        setNamaMenu(namaMenu);
        setHargaDasar(hargaDasar);
        this.promoAktif = promoAktif;
    }

    public Menu(String namaMenu, BigDecimal hargaDasar, boolean promoAktif) {
        setNamaMenu(namaMenu);
        setHargaDasar(hargaDasar);
        this.promoAktif = promoAktif;
    }

    // Abstraksi
    public abstract String getTipeMenu();

    public abstract BigDecimal hitungHargaJual();

    public abstract String getInfoKategori();

    public int getIdMenu() {
        return idMenu;
    }

    public void setIdMenu(int idMenu) {
        if (idMenu < 0) {
            throw new IllegalArgumentException("ID menu tidak valid!");
        }
        this.idMenu = idMenu;
    }

    public String getNamaMenu() {
        return namaMenu;
    }

    public void setNamaMenu(String namaMenu) {
        if (namaMenu == null || namaMenu.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama menu tidak boleh kosong!");
        }
        this.namaMenu = namaMenu.trim();
    }

    public BigDecimal getHargaDasar() {
        return hargaDasar;
    }

    public void setHargaDasar(BigDecimal hargaDasar) {
        if (hargaDasar == null ||
            hargaDasar.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                "Harga dasar harus lebih dari 0!"
            );
        }
        this.hargaDasar = hargaDasar;
    }

    public boolean isPromoAktif() {
        return promoAktif;
    }

    public void setPromoAktif(boolean promoAktif) {
        this.promoAktif = promoAktif;
    }

    // Menampilkan nama menu pada JComboBox
    @Override
    public String toString() {
        return namaMenu;
    }
}