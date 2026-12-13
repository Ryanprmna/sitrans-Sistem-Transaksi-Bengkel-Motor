package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class transaksiRingkas {
    private String noTransaksi;
    private LocalDate tanggal;
    private int jumlahItem;
    private BigDecimal total;
    private String namaKasir;
    private String platNomor;
    private String namaPelanggan;
    private String namaMekanik;
    private int idPengguna;

    public transaksiRingkas() { }

    public transaksiRingkas(String noTransaksi, LocalDate tanggal,
                            int jumlahItem, BigDecimal total) {
        this.noTransaksi = noTransaksi;
        this.tanggal = tanggal;
        this.jumlahItem = jumlahItem;
        this.total = total;
    }

    public transaksiRingkas(String noTransaksi, LocalDate tanggal,
                            int jumlahItem, BigDecimal total,
                            String namaKasir, String platNomor,
                            String namaPelanggan, String namaMekanik) {
        this(noTransaksi, tanggal, jumlahItem, total);
        this.namaKasir = namaKasir;
        this.platNomor = platNomor;
        this.namaPelanggan = namaPelanggan;
        this.namaMekanik = namaMekanik;
    }

    public String getNoTransaksi() { return noTransaksi; }
    public void setNoTransaksi(String noTransaksi) { this.noTransaksi = noTransaksi; }

    public LocalDate getTanggal() { return tanggal; }
    public void setTanggal(LocalDate tanggal) { this.tanggal = tanggal; }

    public int getJumlahItem() { return jumlahItem; }
    public void setJumlahItem(int jumlahItem) { this.jumlahItem = jumlahItem; }

    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }

    public String getNamaKasir() { return namaKasir; }
    public void setNamaKasir(String namaKasir) { this.namaKasir = namaKasir; }

    public String getPlatNomor() { return platNomor; }
    public void setPlatNomor(String platNomor) { this.platNomor = platNomor; }

    public String getNamaPelanggan() { return namaPelanggan; }
    public void setNamaPelanggan(String namaPelanggan) { this.namaPelanggan = namaPelanggan; }

    public String getNamaMekanik() { return namaMekanik; }
    public void setNamaMekanik(String namaMekanik) { this.namaMekanik = namaMekanik; }

    public int getIdPengguna() { return idPengguna; }
    public void setIdPengguna(int idPengguna) { this.idPengguna = idPengguna; }
}
