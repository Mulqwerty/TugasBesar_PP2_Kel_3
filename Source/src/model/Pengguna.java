package model;

public class Pengguna {

    private int idPengguna;
    private String username;
    private String passwordHash;
    private String namaLengkap;
    private String role;
    private boolean aktif;

    public Pengguna() {
    }

    public Pengguna(int idPengguna, String username, String passwordHash, String namaLengkap, String role, boolean aktif) {
        this.idPengguna = idPengguna;
        setUsername(username);
        this.passwordHash = passwordHash;
        setNamaLengkap(namaLengkap);
        setRole(role);
        this.aktif = aktif;
    }

    public Pengguna(String username, String passwordHash, String namaLengkap, String role, boolean aktif) {
        setUsername(username);
        this.passwordHash = passwordHash;
        setNamaLengkap(namaLengkap);
        setRole(role);
        this.aktif = aktif;
    }

    public int getIdPengguna() {
        return idPengguna;
    }

    public void setIdPengguna(int idPengguna) {
        this.idPengguna = idPengguna;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username tidak boleh kosong!");
        }
        this.username = username.trim();
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        if (passwordHash == null || passwordHash.trim().isEmpty()) {
            throw new IllegalArgumentException("Password hash tidak boleh kosong!");
        }
        this.passwordHash = passwordHash;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public void setNamaLengkap(String namaLengkap) {
        if (namaLengkap == null || namaLengkap.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama lengkap tidak boleh kosong!");
        }
        this.namaLengkap = namaLengkap.trim();
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        if (role == null) {
            throw new IllegalArgumentException("Role tidak boleh kosong!");
        }
        String normalized = role.trim().toUpperCase();
        if (!"ADMIN".equals(normalized) && !"KASIR".equals(normalized)) {
            throw new IllegalArgumentException("Role harus ADMIN atau KASIR!");
        }
        this.role = normalized;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(this.role);
    }

    public boolean isKasir() {
        return "KASIR".equalsIgnoreCase(this.role);
    }
}