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
import model.stokMasuk;

public class stokMasukDAO {

    /**
     * Menyimpan catatan stok masuk dan menambahkan stok pada tabel sparepart
     * dalam satu transaksi database.
     */
    public int simpan(stokMasuk sm) throws SQLException {
        String sqlInsert = "INSERT INTO stok_masuk (tanggal, id_sparepart, jumlah, id_pengguna, keterangan) "
                         + "VALUES (?, ?, ?, ?, ?)";
        String sqlUpdateStok = "UPDATE sparepart SET stok = stok + ? WHERE id_sparepart = ?";

        Connection con = Koneksi.getConnection();
        try {
            con.setAutoCommit(false);

            int idBaru = 0;
            try (PreparedStatement psInsert = con.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS)) {
                psInsert.setDate(1, java.sql.Date.valueOf(sm.getTanggal()));
                psInsert.setInt(2, sm.getIdSparepart());
                psInsert.setInt(3, sm.getJumlah());
                psInsert.setInt(4, sm.getIdPengguna());
                if (sm.getKeterangan() == null || sm.getKeterangan().isBlank()) {
                    psInsert.setNull(5, Types.VARCHAR);
                } else {
                    psInsert.setString(5, sm.getKeterangan().trim());
                }
                psInsert.executeUpdate();
                try (ResultSet keys = psInsert.getGeneratedKeys()) {
                    if (keys.next()) {
                        idBaru = keys.getInt(1);
                    }
                }
            }

            try (PreparedStatement psUpdate = con.prepareStatement(sqlUpdateStok)) {
                psUpdate.setInt(1, sm.getJumlah());
                psUpdate.setInt(2, sm.getIdSparepart());
                if (psUpdate.executeUpdate() == 0) {
                    throw new SQLException("Data sparepart tidak ditemukan.");
                }
            }

            con.commit();
            return idBaru;
        } catch (SQLException e) {
            try {
                con.rollback();
            } catch (SQLException rollbackEx) {
                e.addSuppressed(rollbackEx);
            }
            throw e;
        } finally {
            try {
                con.setAutoCommit(true);
            } finally {
                con.close();
            }
        }
    }

    /** Mengambil seluruh riwayat stok masuk diurutkan dari yang terbaru. */
    public List<stokMasuk> getAll() throws SQLException {
        String sql = "SELECT sm.id_stok_masuk, sm.tanggal, sm.id_sparepart, s.nama_sparepart, "
                   + "sm.jumlah, sm.id_pengguna, u.nama AS nama_pengguna, sm.keterangan "
                   + "FROM stok_masuk sm "
                   + "JOIN sparepart s ON s.id_sparepart = sm.id_sparepart "
                   + "JOIN pengguna u ON u.id_pengguna = sm.id_pengguna "
                   + "ORDER BY sm.tanggal DESC, sm.id_stok_masuk DESC";

        List<stokMasuk> daftar = new ArrayList<>();
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(new stokMasuk(
                    rs.getInt("id_stok_masuk"),
                    rs.getDate("tanggal").toLocalDate(),
                    rs.getInt("id_sparepart"),
                    rs.getString("nama_sparepart"),
                    rs.getInt("jumlah"),
                    rs.getInt("id_pengguna"),
                    rs.getString("nama_pengguna"),
                    rs.getString("keterangan")));
            }
        }
        return daftar;
    }

    /** Mengambil ID pengguna default (prioritas Pemilik) jika session belum terisi. */
    public int getDefaultIdPengguna() throws SQLException {
        String sql = "SELECT id_pengguna FROM pengguna "
                   + "ORDER BY CASE WHEN peran = 'Pemilik' THEN 0 ELSE 1 END, id_pengguna ASC "
                   + "LIMIT 1";
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("id_pengguna");
            }
        }
        throw new SQLException("Data pengguna tidak ditemukan.");
    }
}
