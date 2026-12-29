
package model;

import java.math.BigDecimal;

public class Resep {

    private int idResep;
    private int idMenu;
    private int idBahan;
    private BigDecimal takaran;

    // Informasi tambahan untuk tampilan komposisi resep
    private String namaBahan;
    private String satuan;

    public Resep() {
    }

    public Resep(int idResep, int idMenu, int idBahan, BigDecimal takaran) {
        this.idResep = idResep;
        this.idMenu = idMenu;
        this.idBahan = idBahan;
        setTakaran(takaran);
    }

    public Resep(int idMenu, int idBahan, BigDecimal takaran) {
        this.idMenu = idMenu;
        this.idBahan = idBahan;
        setTakaran(takaran);
    }

    // Constructor dengan informasi lengkap bahan resep
    public Resep(int idMenu, int idBahan, String namaBahan,
                 BigDecimal takaran, String satuan) {
        this.idMenu = idMenu;
        this.idBahan = idBahan;
        this.namaBahan = namaBahan;
        setTakaran(takaran);
        this.satuan = satuan;
    }

    public int getIdResep() {
        return idResep;
    }

    public void setIdResep(int idResep) {
        this.idResep = idResep;
    }

    public int getIdMenu() {
        return idMenu;
    }

    public void setIdMenu(int idMenu) {
        this.idMenu = idMenu;
    }

    public int getIdBahan() {
        return idBahan;
    }

    public void setIdBahan(int idBahan) {
        this.idBahan = idBahan;
    }

    public BigDecimal getTakaran() {
        return takaran;
    }

    public void setTakaran(BigDecimal takaran) {
        if (takaran == null || takaran.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                "Takaran harus lebih dari 0!"
            );
        }
        this.takaran = takaran;
    }

    public String getNamaBahan() {
        return namaBahan;
    }

    public void setNamaBahan(String namaBahan) {
        this.namaBahan = namaBahan;
    }

    public String getSatuan() {
        return satuan;
    }

    public void setSatuan(String satuan) {
        this.satuan = satuan;
    }
}
