package dao;

import Config.Koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.layanan;

public class layananDAO {

    /** Mengambil seluruh data layanan dari database diurutkan berdasarkan ID. */
    public List<layanan> getAll() throws SQLException {
        String sql = "SELECT id_layanan, nama_layanan, harga FROM layanan ORDER BY id_layanan ASC";
        List<layanan> daftar = new ArrayList<>();

        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(new layanan(
                    rs.getInt("id_layanan"),
                    rs.getString("nama_layanan"),
                    rs.getBigDecimal("harga")));
            }
        }
        return daftar;
    }

    /** Menambahkan layanan baru dan mengembalikan ID yang dibuat otomatis oleh database. */
    public int insert(layanan l) throws SQLException {
        String sql = "INSERT INTO layanan (nama_layanan, harga) VALUES (?, ?)";

        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, l.getNamaLayanan());
            ps.setBigDecimal(2, l.getHarga());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return 0;
    }

    /** Memperbarui nama layanan dan harga berdasarkan ID layanan. */
    public boolean update(layanan l) throws SQLException {
        String sql = "UPDATE layanan SET nama_layanan = ?, harga = ? WHERE id_layanan = ?";

        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, l.getNamaLayanan());
            ps.setBigDecimal(2, l.getHarga());
            ps.setInt(3, l.getIdLayanan());
            return ps.executeUpdate() > 0;
        }
    }

    /** Menghapus data layanan berdasarkan ID layanan. */
    public boolean delete(int idLayanan) throws SQLException {
        String sql = "DELETE FROM layanan WHERE id_layanan = ?";

        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idLayanan);
            return ps.executeUpdate() > 0;
        }
    }
}
