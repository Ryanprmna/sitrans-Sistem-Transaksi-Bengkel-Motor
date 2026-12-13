package dao;

import Config.Koneksi;
import model.detailTransaksi;
import model.transaksiRingkas;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;

public class transaksiDAO {

    /** Ringkasan jumlah transaksi serta pendapatan servis dan sparepart untuk satu tanggal. */
    public static class RingkasanHarian {
        private final int jumlahTransaksi;
        private final BigDecimal pendapatanServis;
        private final BigDecimal pendapatanSparepart;

        public RingkasanHarian(int jumlahTransaksi, BigDecimal pendapatanServis, BigDecimal pendapatanSparepart) {
            this.jumlahTransaksi = jumlahTransaksi;
            this.pendapatanServis = pendapatanServis;
            this.pendapatanSparepart = pendapatanSparepart;
        }

        public int getJumlahTransaksi() { return jumlahTransaksi; }
        public BigDecimal getPendapatanServis() { return pendapatanServis; }
        public BigDecimal getPendapatanSparepart() { return pendapatanSparepart; }
    }

    /** Rekap pendapatan dan jumlah transaksi untuk satu tanggal. */
    public static class RekapHarian {
        private final LocalDate tanggal;
        private final int jumlahTransaksi;
        private final BigDecimal pendapatanServis;
        private final BigDecimal pendapatanSparepart;
        private final BigDecimal totalPendapatan;

        public RekapHarian(LocalDate tanggal, int jumlahTransaksi, BigDecimal pendapatanServis,
                           BigDecimal pendapatanSparepart, BigDecimal totalPendapatan) {
            this.tanggal = tanggal;
            this.jumlahTransaksi = jumlahTransaksi;
            this.pendapatanServis = pendapatanServis;
            this.pendapatanSparepart = pendapatanSparepart;
            this.totalPendapatan = totalPendapatan;
        }

        public LocalDate getTanggal() { return tanggal; }
        public int getJumlahTransaksi() { return jumlahTransaksi; }
        public BigDecimal getPendapatanServis() { return pendapatanServis; }
        public BigDecimal getPendapatanSparepart() { return pendapatanSparepart; }
        public BigDecimal getTotalPendapatan() { return totalPendapatan; }
    }

    /** Mengambil rekap harian transaksi, servis, sparepart, dan total pendapatan dalam rentang tanggal. */
    public List<RekapHarian> getRekapByRentang(LocalDate dari, LocalDate sampai) throws SQLException {
        String sql = "SELECT t.tanggal, "
                   + "COUNT(t.no_transaksi) AS jumlah_transaksi, "
                   + "COALESCE(SUM(dt.pendapatan_servis), 0) AS pendapatan_servis, "
                   + "COALESCE(SUM(dt.pendapatan_sparepart), 0) AS pendapatan_sparepart, "
                   + "COALESCE(SUM(t.total), 0) AS total_pendapatan "
                   + "FROM transaksi t "
                   + "LEFT JOIN ( "
                   + "    SELECT no_transaksi, "
                   + "           COALESCE(SUM(CASE WHEN id_layanan IS NOT NULL THEN subtotal ELSE 0 END), 0) AS pendapatan_servis, "
                   + "           COALESCE(SUM(CASE WHEN id_sparepart IS NOT NULL THEN subtotal ELSE 0 END), 0) AS pendapatan_sparepart "
                   + "    FROM transaksi_detail "
                   + "    GROUP BY no_transaksi "
                   + ") dt ON dt.no_transaksi = t.no_transaksi "
                   + "WHERE t.tanggal BETWEEN ? AND ? "
                   + "GROUP BY t.tanggal "
                   + "ORDER BY t.tanggal ASC";

        List<RekapHarian> daftar = new ArrayList<>();
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(dari));
            ps.setDate(2, java.sql.Date.valueOf(sampai));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(new RekapHarian(
                        rs.getDate("tanggal").toLocalDate(),
                        rs.getInt("jumlah_transaksi"),
                        rs.getBigDecimal("pendapatan_servis"),
                        rs.getBigDecimal("pendapatan_sparepart"),
                        rs.getBigDecimal("total_pendapatan")));
                }
            }
        }
        return daftar;
    }

    /** Mengambil jumlah transaksi serta total pendapatan servis dan sparepart pada tanggal tertentu. */
    public RingkasanHarian getRingkasanHarian(LocalDate tanggal) throws SQLException {
        String sql = "SELECT COUNT(DISTINCT t.no_transaksi) AS jumlah_transaksi, "
                   + "COALESCE(SUM(CASE WHEN d.id_layanan IS NOT NULL THEN d.subtotal ELSE 0 END), 0) AS pendapatan_servis, "
                   + "COALESCE(SUM(CASE WHEN d.id_sparepart IS NOT NULL THEN d.subtotal ELSE 0 END), 0) AS pendapatan_sparepart "
                   + "FROM transaksi t "
                   + "LEFT JOIN transaksi_detail d ON d.no_transaksi = t.no_transaksi "
                   + "WHERE t.tanggal = ?";

        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(tanggal));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new RingkasanHarian(
                        rs.getInt("jumlah_transaksi"),
                        rs.getBigDecimal("pendapatan_servis"),
                        rs.getBigDecimal("pendapatan_sparepart"));
                }
            }
        }
        return new RingkasanHarian(0, BigDecimal.ZERO, BigDecimal.ZERO);
    }

    /** Mengambil ringkasan transaksi harian khusus untuk satu kasir berdasarkan id_pengguna. */
    public RingkasanHarian getRingkasanHarianByPengguna(LocalDate tanggal, int idPengguna) throws SQLException {
        String sql = "SELECT COUNT(DISTINCT t.no_transaksi) AS jumlah_transaksi, "
                   + "COALESCE(SUM(CASE WHEN d.id_layanan IS NOT NULL THEN d.subtotal ELSE 0 END), 0) AS pendapatan_servis, "
                   + "COALESCE(SUM(CASE WHEN d.id_sparepart IS NOT NULL THEN d.subtotal ELSE 0 END), 0) AS pendapatan_sparepart "
                   + "FROM transaksi t "
                   + "LEFT JOIN transaksi_detail d ON d.no_transaksi = t.no_transaksi "
                   + "WHERE t.tanggal = ? AND t.id_pengguna = ?";

        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(tanggal));
            ps.setInt(2, idPengguna);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new RingkasanHarian(
                        rs.getInt("jumlah_transaksi"),
                        rs.getBigDecimal("pendapatan_servis"),
                        rs.getBigDecimal("pendapatan_sparepart"));
                }
            }
        }
        return new RingkasanHarian(0, BigDecimal.ZERO, BigDecimal.ZERO);
    }

    /** Baris item pada detail nota transaksi. */
    public static class DetailItem {
        private final String jenis;
        private final String namaItem;
        private final int jumlah;
        private final BigDecimal hargaSatuan;
        private final BigDecimal subtotal;

        public DetailItem(String jenis, String namaItem, int jumlah,
                          BigDecimal hargaSatuan, BigDecimal subtotal) {
            this.jenis = jenis;
            this.namaItem = namaItem;
            this.jumlah = jumlah;
            this.hargaSatuan = hargaSatuan;
            this.subtotal = subtotal;
        }

        public String getJenis() { return jenis; }
        public String getNamaItem() { return namaItem; }
        public int getJumlah() { return jumlah; }
        public BigDecimal getHargaSatuan() { return hargaSatuan; }
        public BigDecimal getSubtotal() { return subtotal; }
    }

    public List<transaksiRingkas> getTerakhirByTanggal(LocalDate tanggal, int batas)
            throws SQLException {
        String sql = "SELECT t.no_transaksi, t.tanggal, t.total, "
                   + "COUNT(d.no_transaksi) AS jumlah_item "
                   + "FROM transaksi t "
                   + "LEFT JOIN transaksi_detail d ON d.no_transaksi = t.no_transaksi "
                   + "WHERE t.tanggal = ? "
                   + "GROUP BY t.no_transaksi, t.tanggal, t.total "
                   + "ORDER BY t.no_transaksi DESC "
                   + "LIMIT ?";

        List<transaksiRingkas> daftar = new ArrayList<>();
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(tanggal));
            ps.setInt(2, batas);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(new transaksiRingkas(
                        rs.getString("no_transaksi"),
                        rs.getDate("tanggal").toLocalDate(),
                        rs.getInt("jumlah_item"),
                        rs.getBigDecimal("total")));
                }
            }
        }
        return daftar;
    }

    public List<transaksiRingkas> getTerakhirByTanggalDanPengguna(LocalDate tanggal, int idPengguna, int batas)
            throws SQLException {
        String sql = "SELECT t.no_transaksi, t.tanggal, t.id_pengguna, t.total, "
                   + "COUNT(d.no_transaksi) AS jumlah_item "
                   + "FROM transaksi t "
                   + "LEFT JOIN transaksi_detail d ON d.no_transaksi = t.no_transaksi "
                   + "WHERE t.tanggal = ? AND t.id_pengguna = ? "
                   + "GROUP BY t.no_transaksi, t.tanggal, t.id_pengguna, t.total "
                   + "ORDER BY t.no_transaksi DESC "
                   + "LIMIT ?";

        List<transaksiRingkas> daftar = new ArrayList<>();
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(tanggal));
            ps.setInt(2, idPengguna);
            ps.setInt(3, batas);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    transaksiRingkas trx = new transaksiRingkas(
                        rs.getString("no_transaksi"),
                        rs.getDate("tanggal").toLocalDate(),
                        rs.getInt("jumlah_item"),
                        rs.getBigDecimal("total"));
                    trx.setIdPengguna(rs.getInt("id_pengguna"));
                    daftar.add(trx);
                }
            }
        }
        return daftar;
    }

    /** Baris riwayat servis/transaksi untuk satu kasir. */
    public static class RiwayatTransaksi {
        private final String noTransaksi;
        private final LocalDate tanggal;
        private final String layanan;
        private final String sparepart;
        private final String namaMekanik;
        private final BigDecimal total;
        private final String platNomor;
        private final String merek;
        private final String tipe;
        private final Integer tahun;
        private final String namaPelanggan;
        private final String noHp;
        private final int idPengguna;

        public RiwayatTransaksi(String noTransaksi, LocalDate tanggal, String layanan,
                                String sparepart, String namaMekanik, BigDecimal total,
                                String platNomor, String merek, String tipe, Integer tahun,
                                String namaPelanggan, String noHp, int idPengguna) {
            this.noTransaksi = noTransaksi;
            this.tanggal = tanggal;
            this.layanan = layanan;
            this.sparepart = sparepart;
            this.namaMekanik = namaMekanik;
            this.total = total;
            this.platNomor = platNomor;
            this.merek = merek;
            this.tipe = tipe;
            this.tahun = tahun;
            this.namaPelanggan = namaPelanggan;
            this.noHp = noHp;
            this.idPengguna = idPengguna;
        }

        public String getNoTransaksi() { return noTransaksi; }
        public LocalDate getTanggal() { return tanggal; }
        public String getLayanan() { return layanan; }
        public String getSparepart() { return sparepart; }
        public String getNamaMekanik() { return namaMekanik; }
        public BigDecimal getTotal() { return total; }
        public String getPlatNomor() { return platNomor; }
        public String getMerek() { return merek; }
        public String getTipe() { return tipe; }
        public Integer getTahun() { return tahun; }
        public String getNamaPelanggan() { return namaPelanggan; }
        public String getNoHp() { return noHp; }
        public int getIdPengguna() { return idPengguna; }
    }

    /** Mengambil riwayat transaksi milik kasir tertentu (opsional filter plat nomor). */
    public List<RiwayatTransaksi> getRiwayatByPengguna(int idPengguna, String keywordPlat) throws SQLException {
        boolean pakaiKeyword = keywordPlat != null && !keywordPlat.trim().isEmpty();
        String sql = "SELECT t.no_transaksi, t.tanggal, t.id_pengguna, t.total, "
                   + "COALESCE(dt.layanan, '-') AS layanan, "
                   + "COALESCE(dt.sparepart, '-') AS sparepart, "
                   + "COALESCE(m.nama_mekanik, '-') AS nama_mekanik, "
                   + "COALESCE(k.plat_nomor, '-') AS plat_nomor, "
                   + "COALESCE(k.merek, '-') AS merek, "
                   + "COALESCE(k.tipe, '-') AS tipe, "
                   + "k.tahun, "
                   + "COALESCE(p.nama_pelanggan, '-') AS nama_pelanggan, "
                   + "COALESCE(p.no_hp, '-') AS no_hp "
                   + "FROM transaksi t "
                   + "LEFT JOIN ( "
                   + "    SELECT d.no_transaksi, "
                   + "           GROUP_CONCAT(DISTINCT l.nama_layanan ORDER BY l.nama_layanan SEPARATOR ', ') AS layanan, "
                   + "           GROUP_CONCAT(DISTINCT s.nama_sparepart ORDER BY s.nama_sparepart SEPARATOR ', ') AS sparepart "
                   + "    FROM transaksi_detail d "
                   + "    LEFT JOIN layanan l ON l.id_layanan = d.id_layanan "
                   + "    LEFT JOIN sparepart s ON s.id_sparepart = d.id_sparepart "
                   + "    GROUP BY d.no_transaksi "
                   + ") dt ON dt.no_transaksi = t.no_transaksi "
                   + "LEFT JOIN kendaraan k ON k.id_kendaraan = t.id_kendaraan "
                   + "LEFT JOIN pelanggan p ON p.id_pelanggan = k.id_pelanggan "
                   + "LEFT JOIN mekanik m ON m.id_mekanik = t.id_mekanik "
                   + "WHERE t.id_pengguna = ? "
                   + (pakaiKeyword ? "AND LOWER(COALESCE(k.plat_nomor, '')) LIKE ? " : "")
                   + "ORDER BY t.tanggal DESC, t.no_transaksi DESC";

        List<RiwayatTransaksi> daftar = new ArrayList<>();
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPengguna);
            if (pakaiKeyword) {
                ps.setString(2, "%" + keywordPlat.trim().toLowerCase(java.util.Locale.ROOT) + "%");
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(new RiwayatTransaksi(
                        rs.getString("no_transaksi"),
                        rs.getDate("tanggal").toLocalDate(),
                        rs.getString("layanan"),
                        rs.getString("sparepart"),
                        rs.getString("nama_mekanik"),
                        rs.getBigDecimal("total"),
                        rs.getString("plat_nomor"),
                        rs.getString("merek"),
                        rs.getString("tipe"),
                        rs.getObject("tahun", Integer.class),
                        rs.getString("nama_pelanggan"),
                        rs.getString("no_hp"),
                        rs.getInt("id_pengguna")));
                }
            }
        }
        return daftar;
    }

    /** Mengambil satu data ringkas transaksi lengkap berdasarkan nomor transaksi. */
    public transaksiRingkas getByNoTransaksi(String noTransaksi) throws SQLException {
        String sql = "SELECT t.no_transaksi, t.tanggal, t.id_pengguna, t.total, "
                   + "COUNT(d.no_transaksi) AS jumlah_item, "
                   + "COALESCE(u.nama, '-') AS nama_kasir, "
                   + "COALESCE(k.plat_nomor, '-') AS plat_nomor, "
                   + "COALESCE(p.nama_pelanggan, '-') AS nama_pelanggan, "
                   + "COALESCE(m.nama_mekanik, '-') AS nama_mekanik "
                   + "FROM transaksi t "
                   + "LEFT JOIN transaksi_detail d ON d.no_transaksi = t.no_transaksi "
                   + "LEFT JOIN pengguna u ON u.id_pengguna = t.id_pengguna "
                   + "LEFT JOIN kendaraan k ON k.id_kendaraan = t.id_kendaraan "
                   + "LEFT JOIN pelanggan p ON p.id_pelanggan = k.id_pelanggan "
                   + "LEFT JOIN mekanik m ON m.id_mekanik = t.id_mekanik "
                   + "WHERE t.no_transaksi = ? "
                   + "GROUP BY t.no_transaksi, t.tanggal, t.id_pengguna, t.total, "
                   + "u.nama, k.plat_nomor, p.nama_pelanggan, m.nama_mekanik";

        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, noTransaksi);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    transaksiRingkas trx = new transaksiRingkas(
                        rs.getString("no_transaksi"),
                        rs.getDate("tanggal").toLocalDate(),
                        rs.getInt("jumlah_item"),
                        rs.getBigDecimal("total"),
                        rs.getString("nama_kasir"),
                        rs.getString("plat_nomor"),
                        rs.getString("nama_pelanggan"),
                        rs.getString("nama_mekanik"));
                    trx.setIdPengguna(rs.getInt("id_pengguna"));
                    return trx;
                }
            }
        }
        return null;
    }

    /** Mengambil seluruh data transaksi tanpa filter tanggal maupun batas jumlah. */
    public List<transaksiRingkas> getSemua() throws SQLException {
        String sql = "SELECT t.no_transaksi, t.tanggal, t.id_pengguna, t.total, "
                   + "COUNT(d.no_transaksi) AS jumlah_item, "
                   + "COALESCE(u.nama, '-') AS nama_kasir, "
                   + "COALESCE(k.plat_nomor, '-') AS plat_nomor, "
                   + "COALESCE(p.nama_pelanggan, '-') AS nama_pelanggan, "
                   + "COALESCE(m.nama_mekanik, '-') AS nama_mekanik "
                   + "FROM transaksi t "
                   + "LEFT JOIN transaksi_detail d ON d.no_transaksi = t.no_transaksi "
                   + "LEFT JOIN pengguna u ON u.id_pengguna = t.id_pengguna "
                   + "LEFT JOIN kendaraan k ON k.id_kendaraan = t.id_kendaraan "
                   + "LEFT JOIN pelanggan p ON p.id_pelanggan = k.id_pelanggan "
                   + "LEFT JOIN mekanik m ON m.id_mekanik = t.id_mekanik "
                   + "GROUP BY t.no_transaksi, t.tanggal, t.id_pengguna, t.total, "
                   + "u.nama, k.plat_nomor, p.nama_pelanggan, m.nama_mekanik "
                   + "ORDER BY t.tanggal DESC, t.no_transaksi DESC";

        List<transaksiRingkas> daftar = new ArrayList<>();
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                transaksiRingkas trx = new transaksiRingkas(
                    rs.getString("no_transaksi"),
                    rs.getDate("tanggal").toLocalDate(),
                    rs.getInt("jumlah_item"),
                    rs.getBigDecimal("total"),
                    rs.getString("nama_kasir"),
                    rs.getString("plat_nomor"),
                    rs.getString("nama_pelanggan"),
                    rs.getString("nama_mekanik"));
                trx.setIdPengguna(rs.getInt("id_pengguna"));
                daftar.add(trx);
            }
        }
        return daftar;
    }

    /** Mengambil rincian item untuk satu nomor transaksi. */
    public List<DetailItem> getDetailByNoTransaksi(String noTransaksi) throws SQLException {
        String sql = "SELECT CASE WHEN d.id_layanan IS NOT NULL THEN 'Layanan' ELSE 'Sparepart' END AS jenis, "
                   + "COALESCE(l.nama_layanan, s.nama_sparepart, '-') AS nama_item, "
                   + "d.jumlah, d.harga_satuan, d.subtotal "
                   + "FROM transaksi_detail d "
                   + "LEFT JOIN layanan l ON l.id_layanan = d.id_layanan "
                   + "LEFT JOIN sparepart s ON s.id_sparepart = d.id_sparepart "
                   + "WHERE d.no_transaksi = ? "
                   + "ORDER BY d.id_detail ASC";

        List<DetailItem> daftar = new ArrayList<>();
        try (Connection con = Koneksi.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, noTransaksi);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(new DetailItem(
                        rs.getString("jenis"),
                        rs.getString("nama_item"),
                        rs.getInt("jumlah"),
                        rs.getBigDecimal("harga_satuan"),
                        rs.getBigDecimal("subtotal")));
                }
            }
        }
        return daftar;
    }

    /** Menghasilkan nomor transaksi berikutnya berformat TRX-xxx. */
    public String generateNoTransaksi() throws SQLException {
        try (Connection con = Koneksi.getConnection()) {
            return generateNoTransaksi(con, false);
        }
    }

    private String generateNoTransaksi(Connection con, boolean lockRows) throws SQLException {
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(no_transaksi, 5) AS UNSIGNED)), 0) AS max_no "
                   + "FROM transaksi WHERE no_transaksi REGEXP '^TRX-[0-9]+$'"
                   + (lockRows ? " FOR UPDATE" : "");
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            int max = 0;
            if (rs.next()) {
                max = rs.getInt("max_no");
            }
            return String.format("TRX-%03d", max + 1);
        }
    }

    /**
     * Menyimpan header transaksi, seluruh detail item ke transaksi_detail,
     * dan mengurangi stok sparepart secara atomik dalam satu transaksi database.
     */
    public String simpanTransaksi(LocalDate tanggal, int idPengguna, Integer idKendaraan,
                                  Integer idMekanik, List<detailTransaksi> items) throws SQLException {
        if (items == null || items.isEmpty()) {
            throw new SQLException("Rincian pesanan tidak boleh kosong.");
        }

        String sqlHeader = "INSERT INTO transaksi (no_transaksi, tanggal, id_pengguna, id_kendaraan, id_mekanik, total) "
                         + "VALUES (?, ?, ?, ?, ?, ?)";
        String sqlDetail = "INSERT INTO transaksi_detail (no_transaksi, id_sparepart, id_layanan, jumlah, harga_satuan, subtotal) "
                         + "VALUES (?, ?, ?, ?, ?, ?)";
        String sqlUpdateStok = "UPDATE sparepart SET stok = stok - ? WHERE id_sparepart = ? AND stok >= ?";

        Connection con = Koneksi.getConnection();
        try {
            con.setAutoCommit(false);

            String noTransaksi = generateNoTransaksi(con, true);
            BigDecimal total = BigDecimal.ZERO;
            for (detailTransaksi item : items) {
                if (item.getSubtotal() != null) {
                    total = total.add(item.getSubtotal());
                }
            }

            try (PreparedStatement psH = con.prepareStatement(sqlHeader)) {
                psH.setString(1, noTransaksi);
                psH.setDate(2, java.sql.Date.valueOf(tanggal));
                psH.setInt(3, idPengguna);
                if (idKendaraan == null) {
                    psH.setNull(4, Types.INTEGER);
                } else {
                    psH.setInt(4, idKendaraan);
                }
                if (idMekanik == null) {
                    psH.setNull(5, Types.INTEGER);
                } else {
                    psH.setInt(5, idMekanik);
                }
                psH.setBigDecimal(6, total);
                psH.executeUpdate();
            }

            try (PreparedStatement psD = con.prepareStatement(sqlDetail);
                 PreparedStatement psStok = con.prepareStatement(sqlUpdateStok)) {
                for (detailTransaksi item : items) {
                    psD.setString(1, noTransaksi);
                    if (item.getIdSparepart() == null) {
                        psD.setNull(2, Types.INTEGER);
                    } else {
                        psD.setInt(2, item.getIdSparepart());
                    }
                    if (item.getIdLayanan() == null) {
                        psD.setNull(3, Types.INTEGER);
                    } else {
                        psD.setInt(3, item.getIdLayanan());
                    }
                    psD.setInt(4, item.getJumlah());
                    psD.setBigDecimal(5, item.getHargaSatuan());
                    psD.setBigDecimal(6, item.getSubtotal());
                    psD.executeUpdate();

                    if (item.getIdSparepart() != null) {
                        psStok.setInt(1, item.getJumlah());
                        psStok.setInt(2, item.getIdSparepart());
                        psStok.setInt(3, item.getJumlah());
                        if (psStok.executeUpdate() == 0) {
                            String nama = item.getNamaItem() != null ? item.getNamaItem() : "ID " + item.getIdSparepart();
                            throw new SQLException("Stok sparepart tidak mencukupi: " + nama);
                        }
                    }
                }
            }

            con.commit();
            return noTransaksi;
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
