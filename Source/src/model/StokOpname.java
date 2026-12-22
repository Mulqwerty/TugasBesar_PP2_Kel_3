
package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class StokOpname {

    private int idOpname;
    private LocalDateTime tanggal;
    private int idBahan;
    private BigDecimal stokSistem;
    private BigDecimal stokFisik;
    private BigDecimal selisih;
    private String keterangan;
    private int idPengguna;

    public StokOpname() {
    }

    public StokOpname(int idOpname, LocalDateTime tanggal,
            int idBahan, BigDecimal stokSistem,
            BigDecimal stokFisik, String keterangan,
            int idPengguna) {

        this.idOpname = idOpname;
        this.tanggal = tanggal;
        this.idBahan = idBahan;
        this.stokSistem = stokSistem;
        this.stokFisik = stokFisik;
        this.keterangan = keterangan;
        this.idPengguna = idPengguna;
        this.selisih = hitungSelisih();
    }

    public BigDecimal hitungSelisih() {
        return stokFisik.subtract(stokSistem);
    }

    public void setStokFisik(BigDecimal stokFisik) {
        if (stokFisik == null || stokFisik.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Stok fisik tidak boleh negatif atau kosong!");
        }

        this.stokFisik = stokFisik;
        this.selisih = hitungSelisih();
    }

    public int getIdOpname() {
        return idOpname;
    }

    public void setIdOpname(int idOpname) {
        this.idOpname = idOpname;
    }

    public LocalDateTime getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDateTime tanggal) {
        this.tanggal = tanggal;
    }

    public int getIdBahan() {
        return idBahan;
    }

    public void setIdBahan(int idBahan) {
        this.idBahan = idBahan;
    }

    public BigDecimal getStokSistem() {
        return stokSistem;
    }

    public void setStokSistem(BigDecimal stokSistem) {
        this.stokSistem = stokSistem;
    }

    public BigDecimal getStokFisik() {
        return stokFisik;
    }

    public BigDecimal getSelisih() {
        return selisih;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }

    public int getIdPengguna() {
        return idPengguna;
    }

    public void setIdPengguna(int idPengguna) {
        this.idPengguna = idPengguna;
    }
}
