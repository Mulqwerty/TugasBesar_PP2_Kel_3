package model;

import java.math.BigDecimal;

public class DetailPenjualan {

    private int idDetail;
    private int idPenjualan;
    private int idMenu;
    private String namaMenu;
    private String tipeMenu;
    private int jumlah;
    private BigDecimal hargaSatuan;
    private BigDecimal subtotal;

    public DetailPenjualan() {
    }

    public DetailPenjualan(int idMenu, int jumlah, BigDecimal hargaSatuan) {
        this.idMenu = idMenu;
        setJumlah(jumlah);
        setHargaSatuan(hargaSatuan);
        this.subtotal = this.hargaSatuan.multiply(BigDecimal.valueOf(this.jumlah));
    }

    public int getIdDetail() {
        return idDetail;
    }

    public void setIdDetail(int idDetail) {
        this.idDetail = idDetail;
    }

    public int getIdPenjualan() {
        return idPenjualan;
    }

    public void setIdPenjualan(int idPenjualan) {
        this.idPenjualan = idPenjualan;
    }

    public int getIdMenu() {
        return idMenu;
    }

    public void setIdMenu(int idMenu) {
        this.idMenu = idMenu;
    }

    public String getNamaMenu() {
        return namaMenu;
    }

    public void setNamaMenu(String namaMenu) {
        this.namaMenu = namaMenu;
    }

    public String getTipeMenu() {
        return tipeMenu;
    }

    public void setTipeMenu(String tipeMenu) {
        this.tipeMenu = tipeMenu;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah item harus lebih dari 0!");
        }
        this.jumlah = jumlah;
    }

    public BigDecimal getHargaSatuan() {
        return hargaSatuan;
    }

    public void setHargaSatuan(BigDecimal hargaSatuan) {
        if (hargaSatuan == null || hargaSatuan.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Harga satuan tidak boleh negatif!");
        }
        this.hargaSatuan = hargaSatuan;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
}