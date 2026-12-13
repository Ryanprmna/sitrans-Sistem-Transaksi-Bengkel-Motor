package model;

public abstract class pengguna {
    
    private String idPengguna;
    private String namaLengkap;
    private String namaPengguna;
    private String kataSandi;

    public pengguna() { }

    public pengguna(String idPengguna, String namaLengkap,
                    String namaPengguna, String kataSandi) {
        this.idPengguna = idPengguna;
        this.namaLengkap = namaLengkap;
        this.namaPengguna = namaPengguna;
        this.kataSandi = kataSandi;
    }

    public abstract String getPeran();

    public String getIdPengguna() { return idPengguna; }
    public void setIdPengguna(String idPengguna) { this.idPengguna = idPengguna; }

    public String getNamaLengkap() { return namaLengkap; }
    public void setNamaLengkap(String namaLengkap) {
        if (namaLengkap == null || namaLengkap.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama lengkap tidak boleh kosong");
        }
        this.namaLengkap = namaLengkap;
    }

    public String getNamaPengguna() { return namaPengguna; }
    public void setNamaPengguna(String namaPengguna) { this.namaPengguna = namaPengguna; }

    public String getKataSandi() { return kataSandi; }
    public void setKataSandi(String kataSandi) { this.kataSandi = kataSandi; }

    @Override
    public String toString() { return namaLengkap + " (" + getPeran() + ")"; }
}
