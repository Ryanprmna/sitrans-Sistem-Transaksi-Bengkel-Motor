package controller;

import dao.kategoriSparepartDAO;
import dao.sparepartDAO;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import model.kategoriSparepart;
import model.sparepart;

public class sparepartController {

    private final sparepartDAO dao = new sparepartDAO();
    private final kategoriSparepartDAO kategoriDAO = new kategoriSparepartDAO();

    /**
     * Data siap tampil untuk tabel.
     * Urutan kolom: 0 id, 1 nama, 2 kategori, 3 satuan,
     * 4 harga (BigDecimal), 5 stok, 6 stok minimum, 7 status.
     */
    public List<Object[]> getDaftarSparepart() throws SQLException {
        List<Object[]> daftar = new ArrayList<>();
        for (sparepart sp : dao.getAllWithKategori()) {
            daftar.add(new Object[] {
                sp.getIdSparepart(),
                sp.getNamaSparepart(),
                sp.getNamaKategori(),
                sp.getSatuan(),
                sp.getHargaJual(),
                sp.getStok(),
                sp.getStokMinimum(),
                sp.getStatusStok()
            });
        }
        return daftar;
    }

    public Map<String, Integer> getKategori() throws SQLException {
        return kategoriDAO.getAllMap();
    }

    public int tambahSparepart(String nama, int idKategori, String satuan,
                               BigDecimal hargaJual, int stok, int stokMinimum) throws SQLException {
        sparepart sp = new sparepart(0, nama, idKategori, null,
                satuan, hargaJual, stok, stokMinimum);
        return dao.insert(sp);
    }

    public boolean ubahSparepart(int idSparepart, String nama, int idKategori, String satuan,
                                 BigDecimal hargaJual, int stokMinimum) throws SQLException {
        sparepart sp = new sparepart(idSparepart, nama, idKategori, null,
                satuan, hargaJual, 0, stokMinimum);
        return dao.update(sp);
    }

    public boolean hapusSparepart(int idSparepart) throws SQLException {
        return dao.delete(idSparepart);
    }

    public int tambahKategori(String namaKategori) throws SQLException {
        return kategoriDAO.insert(new kategoriSparepart(0, namaKategori));
    }
}
