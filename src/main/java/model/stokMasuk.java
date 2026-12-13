package model;

import java.time.LocalDate;

public class stokMasuk {
    private int idStokMasuk;
    private LocalDate tanggal;
    private int idSparepart;
    private String namaSparepart;
    private int jumlah;
    private int idPengguna;
    private String namaPengguna;
    private String keterangan;

    public stokMasuk() { }

    public stokMasuk(int idStokMasuk, LocalDate tanggal, int idSparepart,
                     String namaSparepart, int jumlah, int idPengguna,
                     String namaPengguna, String keterangan) {
        this.idStokMasuk = idStokMasuk;
        this.tanggal = tanggal;
        this.idSparepart = idSparepart;
        this.namaSparepart = namaSparepart;
        this.jumlah = jumlah;
        this.idPengguna = idPengguna;
        this.namaPengguna = namaPengguna;
        this.keterangan = keterangan;
    }

    public int getIdStokMasuk() {
        return idStokMasuk;
    }

    public void setIdStokMasuk(int idStokMasuk) {
        this.idStokMasuk = idStokMasuk;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        this.tanggal = tanggal;
    }

    public int getIdSparepart() {
        return idSparepart;
    }

    public void setIdSparepart(int idSparepart) {
        this.idSparepart = idSparepart;
    }

    public String getNamaSparepart() {
        return namaSparepart;
    }

    public void setNamaSparepart(String namaSparepart) {
        this.namaSparepart = namaSparepart;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        this.jumlah = jumlah;
    }

    public int getIdPengguna() {
        return idPengguna;
    }

    public void setIdPengguna(int idPengguna) {
        this.idPengguna = idPengguna;
    }

    public String getNamaPengguna() {
        return namaPengguna;
    }

    public void setNamaPengguna(String namaPengguna) {
        this.namaPengguna = namaPengguna;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }
}
