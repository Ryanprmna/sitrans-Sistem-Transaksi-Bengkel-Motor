package dao;

import Config.Koneksi;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class kendaraanDAO {

    /** Data lengkap kendaraan beserta pemilik dan tanggal servis terakhir. */
    public static class InfoKendaraan {
        private final int idKendaraan;
        private final String platNomor;
        private final String merek;
        private final String tipe;
        private final Integer tahun;
        private final int idPelanggan;
        private final String namaPelanggan;
        private final String noHp;
        private final String alamat;
        private final LocalDate servisTerakhir;

        public InfoKendaraan(int idKendaraan, String platNomor, String merek, String tipe,
                             Integer tahun, int idPelanggan, String namaPelanggan,
                             String noHp, String alamat, LocalDate servisTerakhir) {
            this.idKendaraan = idKendaraan;
            this.platNomor = platNomor;
            this.merek = merek;
            this.tipe = tipe;
            this.tahun = tahun;
            this.idPelanggan = idPelanggan;
            this.namaPelanggan = namaPelanggan;
            this.noHp = noHp;
            this.alamat = alamat;
            this.servisTerakhir = servisTerakhir;
        }

        public int getIdKendaraan() { return idKendaraan; }
        public String getPlatNomor() { return platNomor; }
        public String getMerek() { return merek; }
        public String getTipe() { return tipe; }
        public Integer getTahun() { return tahun; }
        public int getIdPelanggan() { return idPelanggan; }
        public String getNamaPelanggan() { return namaPelanggan; }
        public String getNoHp() { return noHp; }
        public String getAlamat() { return alamat; }
        public LocalDate getServisTerakhir() { return servisTerakhir; }
    }

    /** Mengambil seluruh data kendaraan beserta pemiliknya. */
    public List<InfoKendaraan> getAll() throws SQLException {
        return cariByPlat("");
    }

    /** Mencari kendaraan berdasarkan plat nomor (tidak peka huruf besar/kecil dan spasi). */
    public List<InfoKendaraan> cariByPlat(String keyword) throws SQLException {
        String raw = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        String tanpaSpasi = raw.replace(" ", "");
        String sql = "SELECT k.id_kendaraan, k.plat_nomor, k.merek, k.tipe, k.tahun, "
                   + "p.id_pelanggan, p.nama_pelanggan, p.no_hp, p.alamat, t.servis_terakhir "
                   + "FROM kendaraan k "
                   + "JOIN pelanggan p ON p.id_pelanggan = k.id_pelanggan "
                   + "LEFT JOIN ( "
                   + "    SELECT id_kendaraan, MAX(tanggal) AS servis_terakhir "
                   + "    FROM transaksi "
                   + "    WHERE id_kendaraan IS NOT NULL "
                   + "    GROUP BY id_kendaraan "
                   + ") t ON t.id_kendaraan = k.id_kendaraan "
                   + (raw.isEmpty()
                        ? ""
                        : "WHERE LOWER(REPLACE(k.plat_nomor, ' ', '')) LIKE ? OR LOWER(k.plat_nomor) LIKE ? ")
                   + "ORDER BY k.plat_nomor ASC";

        List<InfoKendaraan> daftar = new ArrayList<>();
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (!raw.isEmpty()) {
                ps.setString(1, "%" + tanpaSpasi + "%");
                ps.setString(2, "%" + raw + "%");
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date tglServis = rs.getDate("servis_terakhir");
                    daftar.add(new InfoKendaraan(
                        rs.getInt("id_kendaraan"),
                        rs.getString("plat_nomor"),
                        rs.getString("merek"),
                        rs.getString("tipe"),
                        rs.getObject("tahun", Integer.class),
                        rs.getInt("id_pelanggan"),
                        rs.getString("nama_pelanggan"),
                        rs.getString("no_hp"),
                        rs.getString("alamat"),
                        tglServis == null ? null : tglServis.toLocalDate()));
                }
            }
        }
        return daftar;
    }

    /** Mendaftarkan pelanggan dan kendaraan baru dalam satu transaksi database. */
    public InfoKendaraan simpanBaru(String platNomor, String merek, String tipe, Integer tahun,
                                    String namaPelanggan, String noHp, String alamat) throws SQLException {
        String platRapi = platNomor == null ? "" : platNomor.trim().toUpperCase(Locale.ROOT);
        String sqlCek = "SELECT 1 FROM kendaraan WHERE UPPER(REPLACE(plat_nomor, ' ', '')) = UPPER(REPLACE(?, ' ', '')) LIMIT 1";
        String sqlCariPelanggan = "SELECT id_pelanggan FROM pelanggan "
                + "WHERE LOWER(TRIM(COALESCE(nama_pelanggan, ''))) = LOWER(TRIM(?)) "
                + "AND TRIM(COALESCE(no_hp, '')) = TRIM(?) LIMIT 1";
        String sqlPelanggan = "INSERT INTO pelanggan (nama_pelanggan, no_hp, alamat) VALUES (?, ?, ?)";
        String sqlKendaraan = "INSERT INTO kendaraan (plat_nomor, merek, tipe, tahun, id_pelanggan) VALUES (?, ?, ?, ?, ?)";

        Connection con = Koneksi.getConnection();
        try {
            con.setAutoCommit(false);

            try (PreparedStatement psCek = con.prepareStatement(sqlCek)) {
                psCek.setString(1, platRapi);
                try (ResultSet rs = psCek.executeQuery()) {
                    if (rs.next()) {
                        throw new SQLException("Plat nomor " + platRapi + " sudah terdaftar.");
                    }
                }
            }

            int idPelanggan = 0;
            String namaBersih = namaPelanggan == null ? "" : namaPelanggan.trim();
            String hpBersih = noHp == null ? "" : noHp.trim();
            String alamatBersih = alamat == null ? "" : alamat.trim();

            if (!namaBersih.isEmpty() && !hpBersih.isEmpty()) {
                try (PreparedStatement psCari = con.prepareStatement(sqlCariPelanggan)) {
                    psCari.setString(1, namaBersih);
                    psCari.setString(2, hpBersih);
                    try (ResultSet rs = psCari.executeQuery()) {
                        if (rs.next()) {
                            idPelanggan = rs.getInt("id_pelanggan");
                        }
                    }
                }
            }

            if (idPelanggan == 0) {
                try (PreparedStatement psP = con.prepareStatement(sqlPelanggan, Statement.RETURN_GENERATED_KEYS)) {
                    if (namaBersih.isEmpty()) {
                        psP.setNull(1, Types.VARCHAR);
                    } else {
                        psP.setString(1, namaBersih);
                    }
                    if (hpBersih.isEmpty()) {
                        psP.setNull(2, Types.VARCHAR);
                    } else {
                        psP.setString(2, hpBersih);
                    }
                    if (alamatBersih.isEmpty()) {
                        psP.setNull(3, Types.VARCHAR);
                    } else {
                        psP.setString(3, alamatBersih);
                    }
                    psP.executeUpdate();
                    try (ResultSet keys = psP.getGeneratedKeys()) {
                        if (keys.next()) {
                            idPelanggan = keys.getInt(1);
                        }
                    }
                }
            }

            int idKendaraan = 0;
            try (PreparedStatement psK = con.prepareStatement(sqlKendaraan, Statement.RETURN_GENERATED_KEYS)) {
                psK.setString(1, platRapi);
                psK.setString(2, merek.trim());
                psK.setString(3, tipe.trim());
                if (tahun == null) {
                    psK.setNull(4, Types.SMALLINT);
                } else {
                    psK.setInt(4, tahun);
                }
                psK.setInt(5, idPelanggan);
                psK.executeUpdate();
                try (ResultSet keys = psK.getGeneratedKeys()) {
                    if (keys.next()) {
                        idKendaraan = keys.getInt(1);
                    }
                }
            }

            con.commit();
            return new InfoKendaraan(
                idKendaraan,
                platRapi,
                merek.trim(),
                tipe.trim(),
                tahun,
                idPelanggan,
                namaBersih,
                hpBersih,
                alamatBersih,
                null);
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

    /** Memperbarui data kendaraan beserta data pemiliknya. */
    public boolean update(int idKendaraan, int idPelanggan, String platNomor, String merek, String tipe,
                          Integer tahun, String namaPelanggan, String noHp, String alamat) throws SQLException {
        String platRapi = platNomor == null ? "" : platNomor.trim().toUpperCase(Locale.ROOT);
        String sqlCek = "SELECT 1 FROM kendaraan WHERE UPPER(REPLACE(plat_nomor, ' ', '')) = UPPER(REPLACE(?, ' ', '')) "
                      + "AND id_kendaraan <> ? LIMIT 1";
        String sqlKendaraan = "UPDATE kendaraan SET plat_nomor = ?, merek = ?, tipe = ?, tahun = ? WHERE id_kendaraan = ?";
        String sqlPelanggan = "UPDATE pelanggan SET nama_pelanggan = ?, no_hp = ?, alamat = ? WHERE id_pelanggan = ?";

        Connection con = Koneksi.getConnection();
        try {
            con.setAutoCommit(false);

            try (PreparedStatement psCek = con.prepareStatement(sqlCek)) {
                psCek.setString(1, platRapi);
                psCek.setInt(2, idKendaraan);
                try (ResultSet rs = psCek.executeQuery()) {
                    if (rs.next()) {
                        throw new SQLException("Plat nomor " + platRapi + " sudah terdaftar pada kendaraan lain.");
                    }
                }
            }

            int updatedK;
            try (PreparedStatement psK = con.prepareStatement(sqlKendaraan)) {
                psK.setString(1, platRapi);
                psK.setString(2, merek.trim());
                psK.setString(3, tipe.trim());
                if (tahun == null) {
                    psK.setNull(4, Types.SMALLINT);
                } else {
                    psK.setInt(4, tahun);
                }
                psK.setInt(5, idKendaraan);
                updatedK = psK.executeUpdate();
            }

            String namaBersih = namaPelanggan == null ? "" : namaPelanggan.trim();
            String hpBersih = noHp == null ? "" : noHp.trim();
            String alamatBersih = alamat == null ? "" : alamat.trim();
            try (PreparedStatement psP = con.prepareStatement(sqlPelanggan)) {
                if (namaBersih.isEmpty()) {
                    psP.setNull(1, Types.VARCHAR);
                } else {
                    psP.setString(1, namaBersih);
                }
                if (hpBersih.isEmpty()) {
                    psP.setNull(2, Types.VARCHAR);
                } else {
                    psP.setString(2, hpBersih);
                }
                if (alamatBersih.isEmpty()) {
                    psP.setNull(3, Types.VARCHAR);
                } else {
                    psP.setString(3, alamatBersih);
                }
                psP.setInt(4, idPelanggan);
                psP.executeUpdate();
            }

            con.commit();
            return updatedK > 0;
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

    /** Menghapus kendaraan, dan menghapus pemilik jika tidak memiliki kendaraan lain. */
    public boolean delete(int idKendaraan, int idPelanggan) throws SQLException {
        String sqlDelK = "DELETE FROM kendaraan WHERE id_kendaraan = ?";
        String sqlCekP = "SELECT COUNT(*) FROM kendaraan WHERE id_pelanggan = ?";
        String sqlDelP = "DELETE FROM pelanggan WHERE id_pelanggan = ?";

        Connection con = Koneksi.getConnection();
        try {
            con.setAutoCommit(false);

            int deleted;
            try (PreparedStatement psK = con.prepareStatement(sqlDelK)) {
                psK.setInt(1, idKendaraan);
                deleted = psK.executeUpdate();
            }

            if (deleted > 0 && idPelanggan > 0) {
                int sisa = 0;
                try (PreparedStatement psCek = con.prepareStatement(sqlCekP)) {
                    psCek.setInt(1, idPelanggan);
                    try (ResultSet rs = psCek.executeQuery()) {
                        if (rs.next()) {
                            sisa = rs.getInt(1);
                        }
                    }
                }
                if (sisa == 0) {
                    try (PreparedStatement psP = con.prepareStatement(sqlDelP)) {
                        psP.setInt(1, idPelanggan);
                        psP.executeUpdate();
                    }
                }
            }

            con.commit();
            return deleted > 0;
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
}
