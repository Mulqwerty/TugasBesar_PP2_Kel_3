package model;

import java.math.BigDecimal;

public class Bahan {

    private int idBahan;
    private String namaBahan;
    private String satuan;
    private BigDecimal stok = BigDecimal.ZERO;
    private BigDecimal stokMinimum = BigDecimal.ZERO;

    public Bahan() {
    }

    public Bahan(int idBahan, String namaBahan, String satuan, BigDecimal stok, BigDecimal stokMinimum) {
        this.idBahan = idBahan;
        setNamaBahan(namaBahan);
        setSatuan(satuan);
        setStok(stok);
        setStokMinimum(stokMinimum);
    }

    public Bahan(String namaBahan, String satuan, BigDecimal stok, BigDecimal stokMinimum) {
        setNamaBahan(namaBahan);
        setSatuan(satuan);
        setStok(stok);
        setStokMinimum(stokMinimum);
    }

    public int getIdBahan() {
        return idBahan;
    }

    public void setIdBahan(int idBahan) {
        this.idBahan = idBahan;
    }

    public String getNamaBahan() {
        return namaBahan;
    }

    public void setNamaBahan(String namaBahan) {
        if (namaBahan == null || namaBahan.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama bahan tidak boleh kosong!");
        }
        this.namaBahan = namaBahan.trim();
    }

    public String getSatuan() {
        return satuan;
    }

    public void setSatuan(String satuan) {
        if (satuan == null || satuan.trim().isEmpty()) {
            throw new IllegalArgumentException("Satuan tidak boleh kosong!");
        }
        this.satuan = satuan.trim();
    }

    public BigDecimal getStok() {
        return stok;
    }

    public void setStok(BigDecimal stok) {
        if (stok == null || stok.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif!");
        }
        this.stok = stok;
    }

    public BigDecimal getStokMinimum() {
        return stokMinimum;
    }

    public void setStokMinimum(BigDecimal stokMinimum) {
        if (stokMinimum == null || stokMinimum.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Stok minimum tidak boleh negatif!");
        }
        this.stokMinimum = stokMinimum;
    }

    public boolean isStokMenipis() {
        return stok.compareTo(stokMinimum) <= 0;
    }

    @Override
    public String toString() {
        return namaBahan + " (" + satuan + ")";
    }
}