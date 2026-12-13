package dao;

import Config.Koneksi;
import model.sparepart;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class sparepartDAO {
        public List<sparepart> getAllWithKategori() throws SQLException {
            List<sparepart> daftar = new ArrayList<>();
            String sql = "SELECT s.id_sparepart, s.nama_sparepart, s.id_kategori, "
                   + "k.nama_kategori, s.satuan, s.harga_jual, s.stok, s.stok_minimum "
                   + "FROM sparepart s "
                   + "LEFT JOIN kategori_sparepart k ON s.id_kategori = k.id_kategori "
                   + "ORDER BY s.id_sparepart ASC";

            try (Connection con = Koneksi.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    sparepart sp = new sparepart();
                    sp.setIdSparepart(rs.getInt("id_sparepart"));
                    sp.setNamaSparepart(rs.getString("nama_sparepart"));
                    sp.setIdKategori(rs.getInt("id_kategori"));
                    sp.setNamaKategori(rs.getString("nama_kategori"));
                    sp.setSatuan(rs.getString("satuan"));
                    sp.setHargaJual(rs.getBigDecimal("harga_jual"));
                    sp.setStok(rs.getInt("stok"));
                    sp.setStokMinimum(rs.getInt("stok_minimum"));
                    daftar.add(sp);
                }
            }
            return daftar;
        }
        
        public List<sparepart> getStokMenipis() throws SQLException {
            List<sparepart> daftar = new ArrayList<>();
            String sql = "SELECT s.id_sparepart, s.nama_sparepart, s.id_kategori, "
               + "k.nama_kategori, s.satuan, s.harga_jual, s.stok, s.stok_minimum "
               + "FROM sparepart s "
               + "LEFT JOIN kategori_sparepart k ON s.id_kategori = k.id_kategori "
               + "WHERE s.stok <= s.stok_minimum "
               + "ORDER BY s.stok ASC, s.id_sparepart ASC";

            try (Connection con = Koneksi.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    sparepart sp = new sparepart();
                    sp.setIdSparepart(rs.getInt("id_sparepart"));
                    sp.setNamaSparepart(rs.getString("nama_sparepart"));
                    sp.setIdKategori(rs.getInt("id_kategori"));
                    sp.setNamaKategori(rs.getString("nama_kategori"));
                    sp.setSatuan(rs.getString("satuan"));
                    sp.setHargaJual(rs.getBigDecimal("harga_jual"));
                    sp.setStok(rs.getInt("stok"));
                    sp.setStokMinimum(rs.getInt("stok_minimum"));
                    daftar.add(sp);
                }
            }
            return daftar;
        }

        public int insert(sparepart sp) throws SQLException {
            String sql = "INSERT INTO sparepart (nama_sparepart, id_kategori, satuan, harga_jual, stok, stok_minimum) "
                       + "VALUES (?, ?, ?, ?, ?, ?)";

            try (Connection con = Koneksi.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, sp.getNamaSparepart());
                ps.setInt(2, sp.getIdKategori());
                ps.setString(3, sp.getSatuan());
                ps.setBigDecimal(4, sp.getHargaJual());
                ps.setInt(5, sp.getStok());
                ps.setInt(6, sp.getStokMinimum());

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

        public boolean update(sparepart sp) throws SQLException {
            String sql = "UPDATE sparepart "
                       + "SET nama_sparepart = ?, id_kategori = ?, satuan = ?, harga_jual = ?, stok_minimum = ? "
                       + "WHERE id_sparepart = ?";

            try (Connection con = Koneksi.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, sp.getNamaSparepart());
                ps.setInt(2, sp.getIdKategori());
                ps.setString(3, sp.getSatuan());
                ps.setBigDecimal(4, sp.getHargaJual());
                ps.setInt(5, sp.getStokMinimum());
                ps.setInt(6, sp.getIdSparepart());
                return ps.executeUpdate() > 0;
            }
        }

        public boolean delete(int idSparepart) throws SQLException {
            String sql = "DELETE FROM sparepart WHERE id_sparepart = ?";

            try (Connection con = Koneksi.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, idSparepart);
                return ps.executeUpdate() > 0;
            }
        }
}
