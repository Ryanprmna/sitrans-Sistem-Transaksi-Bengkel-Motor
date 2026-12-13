package dao;

import Config.Koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.pegawai;
import model.pemilik;
import model.pengguna;
import util.hashUtil;

public class penggunaDAO {
    public pengguna cariByUsername(String username) throws SQLException {
        String sql = "SELECT id_pengguna, nama, username, password, peran "
                   + "FROM pengguna WHERE username = ?";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return buatObjek(rs);
            }
        }
    }
    
    private pengguna buatObjek(ResultSet rs) throws SQLException {
        String id    = String.valueOf(rs.getInt("id_pengguna"));
        String nama  = rs.getString("nama");
        String user  = rs.getString("username");
        String sandi = rs.getString("password");

        if ("Pemilik".equals(rs.getString("peran"))) {
            return new pemilik(id, nama, user, sandi);
        }
        return new pegawai(id, nama, user, sandi);
    }

    /** Mengambil seluruh akun kasir (peran Pegawai) diurutkan berdasarkan ID. */
    public List<pengguna> getAllKasir() throws SQLException {
        String sql = "SELECT id_pengguna, nama, username, password, peran "
                   + "FROM pengguna WHERE peran = 'Pegawai' ORDER BY id_pengguna ASC";
        List<pengguna> daftar = new ArrayList<>();

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(buatObjek(rs));
            }
        }
        return daftar;
    }

    /** Memeriksa apakah username sudah digunakan (tidak peka huruf besar/kecil). */
    public boolean existsByUsername(String username) throws SQLException {
        String sql = "SELECT 1 FROM pengguna WHERE LOWER(TRIM(username)) = LOWER(TRIM(?)) LIMIT 1";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Menambahkan akun kasir baru dengan password terenkripsi SHA-256. */
    public int insertKasir(String nama, String username, String passwordPlain) throws SQLException {
        String sql = "INSERT INTO pengguna (nama, username, password, peran) VALUES (?, ?, ?, 'Pegawai')";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nama);
            ps.setString(2, username);
            ps.setString(3, hashUtil.sha256(passwordPlain));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return 0;
    }

    /** Memperbarui password akun kasir dengan hash SHA-256. */
    public boolean updatePassword(int idPengguna, String passwordPlain) throws SQLException {
        String sql = "UPDATE pengguna SET password = ? WHERE id_pengguna = ? AND peran = 'Pegawai'";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, hashUtil.sha256(passwordPlain));
            ps.setInt(2, idPengguna);
            return ps.executeUpdate() > 0;
        }
    }

    /** Menghapus akun kasir berdasarkan ID pengguna. */
    public boolean deleteKasir(int idPengguna) throws SQLException {
        String sql = "DELETE FROM pengguna WHERE id_pengguna = ? AND peran = 'Pegawai'";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPengguna);
            return ps.executeUpdate() > 0;
        }
    }
}
