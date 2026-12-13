package dao;

import Config.Koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.mekanik;

public class mekanikDAO {

    /** Mengambil seluruh data mekanik diurutkan berdasarkan ID. */
    public List<mekanik> getAll() throws SQLException {
        String sql = "SELECT id_mekanik, nama_mekanik FROM mekanik ORDER BY id_mekanik ASC";
        List<mekanik> daftar = new ArrayList<>();

        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(new mekanik(
                    rs.getInt("id_mekanik"),
                    rs.getString("nama_mekanik")));
            }
        }
        return daftar;
    }

    /** Memeriksa apakah nama mekanik sudah terdaftar (tidak peka huruf besar/kecil). */
    public boolean existsByNama(String namaMekanik, Integer excludeId) throws SQLException {
        String sql = excludeId == null
                ? "SELECT 1 FROM mekanik WHERE LOWER(TRIM(nama_mekanik)) = LOWER(TRIM(?)) LIMIT 1"
                : "SELECT 1 FROM mekanik WHERE LOWER(TRIM(nama_mekanik)) = LOWER(TRIM(?)) AND id_mekanik <> ? LIMIT 1";

        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, namaMekanik);
            if (excludeId != null) {
                ps.setInt(2, excludeId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Menambahkan mekanik baru dan mengembalikan ID yang dibuat otomatis oleh database. */
    public int insert(mekanik m) throws SQLException {
        String sql = "INSERT INTO mekanik (nama_mekanik) VALUES (?)";

        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, m.getNamaMekanik());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return 0;
    }

    /** Memperbarui nama mekanik berdasarkan ID mekanik. */
    public boolean update(mekanik m) throws SQLException {
        String sql = "UPDATE mekanik SET nama_mekanik = ? WHERE id_mekanik = ?";

        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, m.getNamaMekanik());
            ps.setInt(2, m.getIdMekanik());
            return ps.executeUpdate() > 0;
        }
    }

    /** Menghapus data mekanik berdasarkan ID mekanik. */
    public boolean delete(int idMekanik) throws SQLException {
        String sql = "DELETE FROM mekanik WHERE id_mekanik = ?";

        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idMekanik);
            return ps.executeUpdate() > 0;
        }
    }
}
