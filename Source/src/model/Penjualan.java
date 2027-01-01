package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Penjualan {

    private int idPenjualan;
    private int idPengguna;
    private String namaKasir;
    private String ringkasanPesanan;
    private LocalDateTime tanggalJual;
    private BigDecimal totalBayar = BigDecimal.ZERO;
    private BigDecimal uangDiterima = BigDecimal.ZERO;
    private BigDecimal kembalian = BigDecimal.ZERO;
    private String metodeBayar;
    private String status;
    private List<DetailPenjualan> items = new ArrayList<>();

    public Penjualan() {
    }

    public int getIdPenjualan() {
        return idPenjualan;
    }

    public void setIdPenjualan(int idPenjualan) {
        this.idPenjualan = idPenjualan;
    }

    public int getIdPengguna() {
        return idPengguna;
    }

    public void setIdPengguna(int idPengguna) {
        this.idPengguna = idPengguna;
    }

    public String getNamaKasir() {
        return namaKasir;
    }

    public void setNamaKasir(String namaKasir) {
        this.namaKasir = namaKasir;
    }

    public String getRingkasanPesanan() {
        return ringkasanPesanan;
    }

    public void setRingkasanPesanan(String ringkasanPesanan) {
        this.ringkasanPesanan = ringkasanPesanan;
    }

    public LocalDateTime getTanggalJual() {
        return tanggalJual;
    }

    public void setTanggalJual(LocalDateTime tanggalJual) {
        this.tanggalJual = tanggalJual;
    }

    public BigDecimal getTotalBayar() {
        return totalBayar;
    }

    public void setTotalBayar(BigDecimal totalBayar) {
        this.totalBayar = totalBayar;
    }

    public BigDecimal getUangDiterima() {
        return uangDiterima;
    }

    public void setUangDiterima(BigDecimal uangDiterima) {
        if (uangDiterima == null || uangDiterima.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Uang diterima tidak boleh negatif!");
        }
        this.uangDiterima = uangDiterima;
        hitungKembalian();
    }

    public BigDecimal getKembalian() {
        return kembalian;
    }

    public void setKembalian(BigDecimal kembalian) {
        this.kembalian = kembalian;
    }

    public void hitungTotal() {
        totalBayar = BigDecimal.ZERO;
        for (DetailPenjualan item : items) {
            if (item.getSubtotal() != null) {
                totalBayar = totalBayar.add(item.getSubtotal());
            }
        }
        hitungKembalian();
    }

    private void hitungKembalian() {
        kembalian = uangDiterima.subtract(totalBayar);
    }

    public String getMetodeBayar() {
        return metodeBayar;
    }

    public void setMetodeBayar(String metodeBayar) {
        this.metodeBayar = metodeBayar;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<DetailPenjualan> getItems() {
        return items;
    }

    public void setItems(List<DetailPenjualan> items) {
        this.items = items;
    }
}