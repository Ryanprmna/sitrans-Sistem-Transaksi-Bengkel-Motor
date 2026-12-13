package dao;

import Config.Koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import model.detailTransaksi;

public class detailTransaksiDAO {

    private static final String SELECT_DETAIL_SQL =
            "SELECT d.id_detail, d.no_transaksi, d.id_sparepart, d.id_layanan, "
          + "CASE WHEN d.id_layanan IS NOT NULL THEN 'Layanan' ELSE 'Sparepart' END AS jenis, "
          + "COALESCE(l.nama_layanan, s.nama_sparepart, '-') AS nama_item, "
          + "d.jumlah, d.harga_satuan, d.subtotal "
          + "FROM transaksi_detail d "
          + "LEFT JOIN layanan l ON l.id_layanan = d.id_layanan "
          + "LEFT JOIN sparepart s ON s.id_sparepart = d.id_sparepart ";

    private detailTransaksi mapRow(ResultSet rs) throws SQLException {
        return new detailTransaksi(
            rs.getInt("id_detail"),
            rs.getString("no_transaksi"),
            rs.getObject("id_sparepart", Integer.class),
            rs.getObject("id_layanan", Integer.class),
            rs.getString("jenis"),
            rs.getString("nama_item"),
            rs.getInt("jumlah"),
            rs.getBigDecimal("harga_satuan"),
            rs.getBigDecimal("subtotal")
        );
    }

    /** Mengambil seluruh item detail_transaksi berdasarkan nomor transaksi. */
    public List<detailTransaksi> getByNoTransaksi(String noTransaksi) throws SQLException {
        String sql = SELECT_DETAIL_SQL + "WHERE d.no_transaksi = ? ORDER BY d.id_detail ASC";
        List<detailTransaksi> daftar = new ArrayList<>();
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, noTransaksi);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(mapRow(rs));
                }
            }
        }
        return daftar;
    }

    /** Mengambil seluruh data detail transaksi dari tabel transaksi_detail. */
    public List<detailTransaksi> getAll() throws SQLException {
        String sql = SELECT_DETAIL_SQL + "ORDER BY d.id_detail DESC";
        List<detailTransaksi> daftar = new ArrayList<>();
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(mapRow(rs));
            }
        }
        return daftar;
    }

    /** Menyimpan satu baris detail transaksi ke tabel transaksi_detail. */
    public int simpan(detailTransaksi detail) throws SQLException {
        String sql = "INSERT INTO transaksi_detail "
                   + "(no_transaksi, id_sparepart, id_layanan, jumlah, harga_satuan, subtotal) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, detail.getNoTransaksi());
            if (detail.getIdSparepart() == null) {
                ps.setNull(2, Types.INTEGER);
            } else {
                ps.setInt(2, detail.getIdSparepart());
            }
            if (detail.getIdLayanan() == null) {
                ps.setNull(3, Types.INTEGER);
            } else {
                ps.setInt(3, detail.getIdLayanan());
            }
            ps.setInt(4, detail.getJumlah());
            ps.setBigDecimal(5, detail.getHargaSatuan());
            ps.setBigDecimal(6, detail.getSubtotal());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return 0;
    }

    /** Menghapus seluruh rincian transaksi berdasarkan nomor transaksi. */
    public int hapusByNoTransaksi(String noTransaksi) throws SQLException {
        String sql = "DELETE FROM transaksi_detail WHERE no_transaksi = ?";
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, noTransaksi);
            return ps.executeUpdate();
        }
    }
}
