package model;

import java.math.BigDecimal;

public class detailTransaksi {
    private int idDetail;
    private String noTransaksi;
    private Integer idSparepart;
    private Integer idLayanan;
    private int jumlah;
    private BigDecimal hargaSatuan;
    private BigDecimal subtotal;
    private String jenis;
    private String namaItem;

    public detailTransaksi() { }

    public detailTransaksi(int idDetail, String noTransaksi, Integer idSparepart,
                           Integer idLayanan, int jumlah, BigDecimal hargaSatuan,
                           BigDecimal subtotal) {
        this.idDetail = idDetail;
        this.noTransaksi = noTransaksi;
        this.idSparepart = idSparepart;
        this.idLayanan = idLayanan;
        this.jumlah = jumlah;
        this.hargaSatuan = hargaSatuan;
        this.subtotal = subtotal;
    }

    public detailTransaksi(int idDetail, String noTransaksi, Integer idSparepart,
                           Integer idLayanan, String jenis, String namaItem,
                           int jumlah, BigDecimal hargaSatuan, BigDecimal subtotal) {
        this(idDetail, noTransaksi, idSparepart, idLayanan, jumlah, hargaSatuan, subtotal);
        this.jenis = jenis;
        this.namaItem = namaItem;
    }

    public int getIdDetail() {
        return idDetail;
    }

    public void setIdDetail(int idDetail) {
        this.idDetail = idDetail;
    }

    public String getNoTransaksi() {
        return noTransaksi;
    }

    public void setNoTransaksi(String noTransaksi) {
        this.noTransaksi = noTransaksi;
    }

    public Integer getIdSparepart() {
        return idSparepart;
    }

    public void setIdSparepart(Integer idSparepart) {
        this.idSparepart = idSparepart;
    }

    public Integer getIdLayanan() {
        return idLayanan;
    }

    public void setIdLayanan(Integer idLayanan) {
        this.idLayanan = idLayanan;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        this.jumlah = jumlah;
    }

    public BigDecimal getHargaSatuan() {
        return hargaSatuan;
    }

    public void setHargaSatuan(BigDecimal hargaSatuan) {
        this.hargaSatuan = hargaSatuan;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public String getJenis() {
        if (jenis == null || jenis.isBlank()) {
            return idLayanan != null ? "Layanan" : "Sparepart";
        }
        return jenis;
    }

    public void setJenis(String jenis) {
        this.jenis = jenis;
    }

    public String getNamaItem() {
        return namaItem;
    }

    public void setNamaItem(String namaItem) {
        this.namaItem = namaItem;
    }
}
