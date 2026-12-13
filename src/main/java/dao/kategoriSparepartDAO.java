package dao;

import Config.Koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.kategoriSparepart;

public class kategoriSparepartDAO {

    public List<kategoriSparepart> getAll() throws SQLException {
        List<kategoriSparepart> daftar = new ArrayList<>();
        String sql = "SELECT id_kategori, nama_kategori FROM kategori_sparepart ORDER BY id_kategori ASC";

        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(mapRow(rs));
            }
        }
        return daftar;
    }

    public Map<String, Integer> getAllMap() throws SQLException {
        Map<String, Integer> daftar = new LinkedHashMap<>();
        for (kategoriSparepart kategori : getAll()) {
            daftar.put(kategori.getNamaKategori(), kategori.getIdKategori());
        }
        return daftar;
    }

    public kategoriSparepart getById(int idKategori) throws SQLException {
        String sql = "SELECT id_kategori, nama_kategori FROM kategori_sparepart WHERE id_kategori = ?";

        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idKategori);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public int insert(kategoriSparepart kategori) throws SQLException {
        String sql = "INSERT INTO kategori_sparepart (nama_kategori) VALUES (?)";

        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, kategori.getNamaKategori());

            if (ps.executeUpdate() == 0) {
                return 0;
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return 0;
    }

    public boolean update(kategoriSparepart kategori) throws SQLException {
        String sql = "UPDATE kategori_sparepart SET nama_kategori = ? WHERE id_kategori = ?";

        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, kategori.getNamaKategori());
            ps.setInt(2, kategori.getIdKategori());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int idKategori) throws SQLException {
        String sql = "DELETE FROM kategori_sparepart WHERE id_kategori = ?";

        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idKategori);
            return ps.executeUpdate() > 0;
        }
    }

    private kategoriSparepart mapRow(ResultSet rs) throws SQLException {
        return new kategoriSparepart(
                rs.getInt("id_kategori"),
                rs.getString("nama_kategori"));
    }
}
