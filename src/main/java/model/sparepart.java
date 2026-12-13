package model;

import java.math.BigDecimal;

public class sparepart {
    private int idSparepart;
    private String namaSparepart;
    private int idKategori;
    private String namaKategori;
    private String satuan;
    private BigDecimal hargaJual;
    private int stok;
    private int stokMinimum;

    public sparepart() { }

    public sparepart(int idSparepart, String namaSparepart, int idKategori,String namaKategori,
                     String satuan, BigDecimal hargaJual, int stok, int stokMinimum) {
        this.idSparepart = idSparepart;
        this.namaSparepart = namaSparepart;
        this.idKategori = idKategori;
        this.namaKategori = namaKategori;
        this.satuan = satuan;
        this.hargaJual = hargaJual;
        this.stok = stok;
        this.stokMinimum = stokMinimum;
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

    public int getIdKategori() {
        return idKategori;
    }

    public void setIdKategori(int idKategori) {
        this.idKategori = idKategori;
    }
    
    public String getNamaKategori() {
        return namaKategori;
    }

    public void setNamaKategori(String namaKategori) {
        this.namaKategori = namaKategori;
    }

    public String getSatuan() {
        return satuan;
    }

    public void setSatuan(String satuan) {
        this.satuan = satuan;
    }

    public BigDecimal getHargaJual() {
        return hargaJual;
    }

    public void setHargaJual(BigDecimal hargaJual) {
        this.hargaJual = hargaJual;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        this.stok = stok;
    }

    public int getStokMinimum() {
        return stokMinimum;
    }

    public void setStokMinimum(int stokMinimum) {
        this.stokMinimum = stokMinimum;
    }
    
    public boolean isMenipis() {
        return stok <= stokMinimum;
    }
    
    public String getStatusStok() {
        if (stok == 0) {
            return "Habis";
        } else if (isMenipis()) {
            return "Menipis";
        } else {
            return "Aman";
        }
    }
}
