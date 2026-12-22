package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PembelianBahan {

    private int idPembelian;
    private int idBahan;
    private String namaBahan;
    private String satuan;
    private int idPengguna;
    private String namaPengguna;
    private LocalDateTime tanggalBeli;
    private BigDecimal jumlah = BigDecimal.ZERO;
    private BigDecimal hargaBeli = BigDecimal.ZERO;
    private String supplier;
    private String keterangan;

    public PembelianBahan() {
    }

    public PembelianBahan(int idBahan, int idPengguna, BigDecimal jumlah, BigDecimal hargaBeli,
                          String supplier, String keterangan) {
        setIdBahan(idBahan);
        setIdPengguna(idPengguna);
        setJumlah(jumlah);
        setHargaBeli(hargaBeli);
        setSupplier(supplier);
        setKeterangan(keterangan);
    }

    public int getIdPembelian() {
        return idPembelian;
    }

    public void setIdPembelian(int idPembelian) {
        this.idPembelian = idPembelian;
    }

    public int getIdBahan() {
        return idBahan;
    }

    public void setIdBahan(int idBahan) {
        if (idBahan <= 0) {
            throw new IllegalArgumentException("ID bahan harus lebih dari 0!");
        }
        this.idBahan = idBahan;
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

    public int getIdPengguna() {
        return idPengguna;
    }

    public void setIdPengguna(int idPengguna) {
        if (idPengguna <= 0) {
            throw new IllegalArgumentException("ID pengguna harus lebih dari 0!");
        }
        this.idPengguna = idPengguna;
    }

    public String getNamaPengguna() {
        return namaPengguna;
    }

    public void setNamaPengguna(String namaPengguna) {
        this.namaPengguna = namaPengguna;
    }

    public LocalDateTime getTanggalBeli() {
        return tanggalBeli;
    }

    public void setTanggalBeli(LocalDateTime tanggalBeli) {
        this.tanggalBeli = tanggalBeli;
    }

    public BigDecimal getJumlah() {
        return jumlah;
    }

    public void setJumlah(BigDecimal jumlah) {
        if (jumlah == null || jumlah.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Jumlah pembelian harus lebih dari 0!");
        }
        this.jumlah = jumlah;
    }

    public BigDecimal getHargaBeli() {
        return hargaBeli;
    }

    public void setHargaBeli(BigDecimal hargaBeli) {
        if (hargaBeli == null || hargaBeli.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Harga beli tidak boleh negatif!");
        }
        this.hargaBeli = hargaBeli;
    }

    public String getSupplier() {
        return supplier;
    }

    public void setSupplier(String supplier) {
        this.supplier = (supplier != null && !supplier.trim().isEmpty()) ? supplier.trim() : null;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = (keterangan != null && !keterangan.trim().isEmpty()) ? keterangan.trim() : null;
    }
}