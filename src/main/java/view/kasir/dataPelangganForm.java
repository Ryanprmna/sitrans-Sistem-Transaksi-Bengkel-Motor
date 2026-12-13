package view.kasir;

import dao.kendaraanDAO;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class dataPelangganForm extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(dataPelangganForm.class.getName());

    private static final String PH_CARI = "Cari plat nomor, mis. E 1234 YAF  (Ctrl+F)";
    private static final String PH_PLAT = "cth: E 1234 YAF";
    private static final String PH_MEREK = "cth: Honda";
    private static final String PH_TIPE = "cth: Beat";
    private static final String PH_TAHUN = "cth: 2019";
    private static final String PH_NAMA = "Masukkan nama pelanggan";
    private static final String PH_HP = "cth: 0812-xxxx-xxxx";
    private static final String PH_ALAMAT = "Masukkan alamat pelanggan";
    private static final Color COLOR_PLACEHOLDER = new Color(148, 163, 184);
    private static final Color COLOR_TEXT = new Color(15, 23, 42);

    private List<kendaraanDAO.InfoKendaraan> daftarKendaraan = Collections.emptyList();
    private final List<kendaraanDAO.InfoKendaraan> daftarTampil = new ArrayList<>();
    private kendaraanDAO.InfoKendaraan kendaraanTerpilih;
    private boolean sedangMengisiForm = false;

    public dataPelangganForm() {
        initComponents();
        view.kasir.navigasiKasir.tampilkanNamaPengguna(lblNamaPengguna);
        setExtendedState(javax.swing.JFrame.MAXIMIZED_BOTH);

        javax.swing.JButton[] navButtons = {
            btnNavDashboard, btnNavTransaksi, btnNavKendaraan,
            btnNavRiwayat, btnNavSparepart
        };
        for (javax.swing.JButton btn : navButtons) {
            styleNavButton(btn);
        }
        view.kasir.navigasiKasir.pasang(navButtons, btnKeluar);
        util.sidebarHelper.setMenuAktif(btnNavKendaraan, navButtons);
        styleDataPelangganUI();
        pasangListener();
        tampilData();
    }

    private void styleNavButton(javax.swing.JButton btn) {
        btn.setBackground(new java.awt.Color(255, 255, 255));  // latar normal
        btn.setForeground(new java.awt.Color(30, 28, 25));  // teks
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
    }

    private void styleDataPelangganUI() {
        btnKeluar.setBackground(new java.awt.Color(251, 249, 244));
        btnKeluar.setForeground(new java.awt.Color(163, 40, 24));
        btnKeluar.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(163, 40, 24), 1, false));
        btnKeluar.setBorderPainted(true);
        btnKeluar.setFocusPainted(false);
        btnKeluar.setOpaque(true);
        btnKeluar.setContentAreaFilled(true);
        btnKeluar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        javax.swing.JButton[] actionButtons = {
            btnTambahKendaraan, btnCari, btnHapus, btnBatal, btnSimpan
        };
        for (javax.swing.JButton btn : actionButtons) {
            btn.setFocusPainted(false);
            btn.setOpaque(true);
            btn.setContentAreaFilled(true);
        }
        btnTambahKendaraan.setBackground(new java.awt.Color(30, 28, 25));
        btnTambahKendaraan.setForeground(new java.awt.Color(243, 239, 231));
        btnTambahKendaraan.setBorderPainted(false);

        btnSimpan.setBackground(new java.awt.Color(30, 28, 25));
        btnSimpan.setForeground(new java.awt.Color(243, 239, 231));
        btnSimpan.setBorderPainted(false);

        btnCari.setBackground(new java.awt.Color(251, 249, 244));
        btnCari.setForeground(new java.awt.Color(30, 28, 25));
        btnCari.setBorderPainted(true);
        btnCari.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(30, 28, 25), 1, false));

        btnBatal.setBackground(new java.awt.Color(251, 249, 244));
        btnBatal.setForeground(new java.awt.Color(30, 28, 25));
        btnBatal.setBorderPainted(true);
        btnBatal.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(30, 28, 25), 1, false));

        btnHapus.setBackground(new java.awt.Color(251, 249, 244));
        btnHapus.setForeground(new java.awt.Color(163, 40, 24));
        btnHapus.setBorderPainted(true);
        btnHapus.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(163, 40, 24), 1, false));

        attachPlaceholder(txtCariPlat, PH_CARI);
        attachPlaceholder(txtPlat, PH_PLAT);
        attachPlaceholder(txtMerek, PH_MEREK);
        attachPlaceholder(txtTipe, PH_TIPE);
        attachPlaceholder(txtTahun, PH_TAHUN);
        attachPlaceholder(txtNamaPelanggan, PH_NAMA);
        attachPlaceholder(txtNoHp, PH_HP);
        attachPlaceholder(txtAlamat, PH_ALAMAT);

        javax.swing.JTextField[] fields = {
            txtCariPlat, txtPlat, txtMerek, txtTipe, txtTahun, txtNamaPelanggan, txtNoHp, txtAlamat
        };
        for (javax.swing.JTextField field : fields) {
            field.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(new java.awt.Color(203, 213, 225), 1, true),
                javax.swing.BorderFactory.createEmptyBorder(5, 10, 5, 10)
            ));
        }

        styleKendaraanTable();
    }

    private void attachPlaceholder(javax.swing.JTextField field, String placeholder) {
        java.awt.Color placeholderColor = new java.awt.Color(148, 163, 184);
        java.awt.Color textColor = new java.awt.Color(15, 23, 42);
        field.setText(placeholder);
        field.setForeground(placeholderColor);
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (placeholder.equals(field.getText()) && placeholderColor.equals(field.getForeground())) {
                    field.setText("");
                    field.setForeground(textColor);
                }
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent evt) {
                if (field.getText().trim().isEmpty()) {
                    field.setText(placeholder);
                    field.setForeground(placeholderColor);
                }
            }
        });
    }

    private void styleKendaraanTable() {
        scrollKendaraan.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240), 1, true));
        scrollKendaraan.getViewport().setBackground(java.awt.Color.WHITE);
        scrollKendaraan.setBackground(java.awt.Color.WHITE);

        tblKendaraan.setBackground(java.awt.Color.WHITE);
        tblKendaraan.setForeground(new java.awt.Color(15, 23, 42));
        tblKendaraan.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
        tblKendaraan.setRowHeight(40);
        tblKendaraan.setShowHorizontalLines(true);
        tblKendaraan.setShowVerticalLines(false);
        tblKendaraan.setGridColor(new java.awt.Color(241, 245, 249));
        tblKendaraan.setIntercellSpacing(new java.awt.Dimension(0, 1));
        tblKendaraan.setFillsViewportHeight(true);
        tblKendaraan.setSelectionBackground(new java.awt.Color(219, 234, 254));
        tblKendaraan.setSelectionForeground(new java.awt.Color(15, 23, 42));

        javax.swing.table.JTableHeader header = tblKendaraan.getTableHeader();
        header.setReorderingAllowed(false);
        header.setResizingAllowed(false);
        header.setPreferredSize(new java.awt.Dimension(header.getPreferredSize().width, 36));
        header.setDefaultRenderer((tbl, value, isSelected, hasFocus, row, column) -> {
            javax.swing.JLabel lbl = new javax.swing.JLabel(value == null ? "" : value.toString());
            lbl.setOpaque(true);
            lbl.setBackground(new java.awt.Color(248, 250, 252));
            lbl.setForeground(new java.awt.Color(100, 116, 139));
            lbl.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 12));
            lbl.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(226, 232, 240)),
                javax.swing.BorderFactory.createEmptyBorder(0, 12, 0, 12)
            ));
            lbl.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
            return lbl;
        });

        javax.swing.table.TableColumnModel cols = tblKendaraan.getColumnModel();
        cols.getColumn(0).setPreferredWidth(105);
        cols.getColumn(1).setPreferredWidth(185);
        cols.getColumn(2).setPreferredWidth(150);
        cols.getColumn(3).setPreferredWidth(120);

        cols.getColumn(0).setCellRenderer(createCellRenderer(true));
        cols.getColumn(1).setCellRenderer(createCellRenderer(false));
        cols.getColumn(2).setCellRenderer(createCellRenderer(false));
        cols.getColumn(3).setCellRenderer(createCellRenderer(false));
    }

    private javax.swing.table.TableCellRenderer createCellRenderer(boolean bold) {
        return (table, value, isSelected, hasFocus, row, column) -> {
            javax.swing.JLabel lbl = new javax.swing.JLabel(value == null ? "" : value.toString());
            lbl.setOpaque(true);
            lbl.setBackground(isSelected ? table.getSelectionBackground() : java.awt.Color.WHITE);
            lbl.setForeground(new java.awt.Color(15, 23, 42));
            lbl.setFont(new java.awt.Font("Segoe UI", bold ? java.awt.Font.BOLD : java.awt.Font.PLAIN, 13));
            lbl.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 12, 0, 12));
            return lbl;
        };
    }

    private void pasangListener() {
        Cursor handCursor = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR);
        btnTambahKendaraan.setCursor(handCursor);
        btnCari.setCursor(handCursor);
        btnHapus.setCursor(handCursor);
        btnBatal.setCursor(handCursor);
        btnSimpan.setCursor(handCursor);

        btnCari.addActionListener(e -> terapkanFilter());
        txtCariPlat.addActionListener(e -> terapkanFilter());
        txtCariPlat.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { terapkanFilter(); }
            @Override
            public void removeUpdate(DocumentEvent e) { terapkanFilter(); }
            @Override
            public void changedUpdate(DocumentEvent e) { terapkanFilter(); }
        });

        tblKendaraan.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !sedangMengisiForm) {
                int row = tblKendaraan.getSelectedRow();
                if (row >= 0 && row < daftarTampil.size()) {
                    isiFormDariData(daftarTampil.get(row));
                }
            }
        });

        btnTambahKendaraan.addActionListener(e -> modeTambahBaru());
        btnSimpan.addActionListener(e -> simpanData());
        btnBatal.addActionListener(e -> batalPerubahan());
        btnHapus.addActionListener(e -> hapusData());

        getRootPane().registerKeyboardAction(e -> {
            txtCariPlat.requestFocusInWindow();
            txtCariPlat.selectAll();
        }, KeyStroke.getKeyStroke(KeyEvent.VK_F, KeyEvent.CTRL_DOWN_MASK), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private void tampilData() {
        try {
            daftarKendaraan = new kendaraanDAO().getAll();
            terapkanFilter();
        } catch (SQLException e) {
            daftarKendaraan = Collections.emptyList();
            terapkanFilter();
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Gagal memuat data kendaraan & pelanggan: " + e.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void terapkanFilter() {
        String keyword = getFieldValue(txtCariPlat, PH_CARI).toLowerCase(Locale.ROOT);
        String tanpaSpasi = keyword.replace(" ", "");

        DefaultTableModel model = (DefaultTableModel) tblKendaraan.getModel();
        sedangMengisiForm = true;
        try {
            model.setRowCount(0);
            daftarTampil.clear();

            for (kendaraanDAO.InfoKendaraan k : daftarKendaraan) {
                String plat = k.getPlatNomor() == null ? "" : k.getPlatNomor();
                String merek = k.getMerek() == null ? "" : k.getMerek();
                String tipe = k.getTipe() == null ? "" : k.getTipe();
                String nama = k.getNamaPelanggan() == null ? "" : k.getNamaPelanggan();

                boolean cocok = keyword.isEmpty()
                        || plat.toLowerCase(Locale.ROOT).contains(keyword)
                        || plat.toLowerCase(Locale.ROOT).replace(" ", "").contains(tanpaSpasi)
                        || merek.toLowerCase(Locale.ROOT).contains(keyword)
                        || tipe.toLowerCase(Locale.ROOT).contains(keyword)
                        || nama.toLowerCase(Locale.ROOT).contains(keyword);

                if (cocok) {
                    daftarTampil.add(k);
                    String kendaraanStr = merek + " " + tipe
                            + (k.getTahun() != null ? " (" + k.getTahun() + ")" : "");
                    String pemilikStr = nama.isBlank() ? "-" : nama;
                    String servisStr = k.getServisTerakhir() == null
                            ? "-"
                            : util.tanggalHelper.formatTanggal(k.getServisTerakhir(), "dd MMM yyyy");
                    model.addRow(new Object[] {
                        plat,
                        kendaraanStr,
                        pemilikStr,
                        servisStr
                    });
                }
            }
            lblInfoTabel.setText(daftarTampil.size()
                    + " kendaraan · pilih baris untuk melihat/ubah detail di kanan");
        } finally {
            sedangMengisiForm = false;
        }
    }

    private void modeTambahBaru() {
        sedangMengisiForm = true;
        try {
            tblKendaraan.clearSelection();
        } finally {
            sedangMengisiForm = false;
        }
        kendaraanTerpilih = null;
        lblDetailTitle.setText("Tambah Kendaraan Baru");
        resetFieldForm();
        txtPlat.requestFocusInWindow();
    }

    private void isiFormDariData(kendaraanDAO.InfoKendaraan k) {
        if (k == null) {
            return;
        }
        kendaraanTerpilih = k;
        lblDetailTitle.setText("Detail Kendaraan");
        setFieldValue(txtPlat, PH_PLAT, k.getPlatNomor());
        setFieldValue(txtMerek, PH_MEREK, k.getMerek());
        setFieldValue(txtTipe, PH_TIPE, k.getTipe());
        setFieldValue(txtTahun, PH_TAHUN, k.getTahun() == null ? "" : String.valueOf(k.getTahun()));
        setFieldValue(txtNamaPelanggan, PH_NAMA, k.getNamaPelanggan());
        setFieldValue(txtNoHp, PH_HP, k.getNoHp());
        setFieldValue(txtAlamat, PH_ALAMAT, k.getAlamat());
    }

    private void resetFieldForm() {
        setFieldValue(txtPlat, PH_PLAT, "");
        setFieldValue(txtMerek, PH_MEREK, "");
        setFieldValue(txtTipe, PH_TIPE, "");
        setFieldValue(txtTahun, PH_TAHUN, "");
        setFieldValue(txtNamaPelanggan, PH_NAMA, "");
        setFieldValue(txtNoHp, PH_HP, "");
        setFieldValue(txtAlamat, PH_ALAMAT, "");
    }

    private void setFieldValue(JTextField field, String placeholder, String value) {
        if (value == null || value.trim().isEmpty()) {
            field.setForeground(COLOR_PLACEHOLDER);
            field.setText(placeholder);
        } else {
            field.setForeground(COLOR_TEXT);
            field.setText(value);
        }
    }

    private String getFieldValue(JTextField field, String placeholder) {
        String teks = field.getText();
        if (teks == null) {
            return "";
        }
        if (placeholder.equals(teks) && COLOR_PLACEHOLDER.equals(field.getForeground())) {
            return "";
        }
        return teks.trim();
    }

    private void simpanData() {
        String plat = getFieldValue(txtPlat, PH_PLAT).toUpperCase(Locale.ROOT);
        String merek = getFieldValue(txtMerek, PH_MEREK);
        String tipe = getFieldValue(txtTipe, PH_TIPE);
        String tahunStr = getFieldValue(txtTahun, PH_TAHUN);
        String nama = getFieldValue(txtNamaPelanggan, PH_NAMA);
        String noHp = getFieldValue(txtNoHp, PH_HP);
        String alamat = getFieldValue(txtAlamat, PH_ALAMAT);

        if (plat.isEmpty() || merek.isEmpty() || tipe.isEmpty()) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Plat nomor, merek, dan tipe wajib diisi.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            if (plat.isEmpty()) {
                txtPlat.requestFocusInWindow();
            } else if (merek.isEmpty()) {
                txtMerek.requestFocusInWindow();
            } else {
                txtTipe.requestFocusInWindow();
            }
            return;
        }
        if (plat.length() > 12) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Plat nomor maksimal 12 karakter.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            txtPlat.requestFocusInWindow();
            return;
        }
        if (merek.length() > 30 || tipe.length() > 40) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Merek maksimal 30 karakter dan tipe maksimal 40 karakter.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (nama.length() > 50 || noHp.length() > 20 || alamat.length() > 120) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Nama maksimal 50, No. HP maksimal 20, dan Alamat maksimal 120 karakter.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Integer tahun = null;
        if (!tahunStr.isEmpty()) {
            try {
                tahun = Integer.valueOf(tahunStr);
                if (tahun < 1900 || tahun > 2100) {
                    throw new NumberFormatException("Rentang tahun tidak valid");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(getWindowAktif(),
                        "Tahun harus berupa angka tahun yang valid (contoh: 2019).",
                        "Validasi", JOptionPane.WARNING_MESSAGE);
                txtTahun.requestFocusInWindow();
                return;
            }
        }

        boolean modeTambah = kendaraanTerpilih == null;
        int konfirmasi = JOptionPane.showConfirmDialog(getWindowAktif(),
                modeTambah ? "Yakin ingin menambahkan data kendaraan ini?"
                        : "Yakin ingin menyimpan perubahan?",
                modeTambah ? "Konfirmasi Tambah" : "Konfirmasi Ubah",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            int idTarget;
            if (modeTambah) {
                kendaraanDAO.InfoKendaraan baru = new kendaraanDAO().simpanBaru(
                        plat, merek, tipe, tahun, nama, noHp, alamat);
                idTarget = baru.getIdKendaraan();
                JOptionPane.showMessageDialog(getWindowAktif(),
                        "Data kendaraan " + baru.getPlatNomor() + " berhasil ditambahkan.",
                        "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            } else {
                idTarget = kendaraanTerpilih.getIdKendaraan();
                boolean sukses = new kendaraanDAO().update(
                        kendaraanTerpilih.getIdKendaraan(),
                        kendaraanTerpilih.getIdPelanggan(),
                        plat, merek, tipe, tahun, nama, noHp, alamat);
                if (!sukses) {
                    JOptionPane.showMessageDialog(getWindowAktif(),
                            "Data kendaraan tidak ditemukan.",
                            "Peringatan", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                JOptionPane.showMessageDialog(getWindowAktif(),
                        "Data kendaraan berhasil diperbarui.",
                        "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            }
            tampilData();
            pilihBarisById(idTarget);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Gagal menyimpan data: " + ex.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void batalPerubahan() {
        if (kendaraanTerpilih != null) {
            isiFormDariData(kendaraanTerpilih);
        } else {
            lblDetailTitle.setText("Detail Kendaraan");
            resetFieldForm();
        }
    }

    private void hapusData() {
        if (kendaraanTerpilih == null) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Pilih data kendaraan pada tabel terlebih dahulu.",
                    "Informasi", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(getWindowAktif(),
                "Yakin ingin menghapus kendaraan " + kendaraanTerpilih.getPlatNomor() + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            boolean sukses = new kendaraanDAO().delete(
                    kendaraanTerpilih.getIdKendaraan(), kendaraanTerpilih.getIdPelanggan());
            if (sukses) {
                kendaraanTerpilih = null;
                lblDetailTitle.setText("Detail Kendaraan");
                resetFieldForm();
                tampilData();
                JOptionPane.showMessageDialog(getWindowAktif(),
                        "Data kendaraan berhasil dihapus.",
                        "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(getWindowAktif(),
                        "Data kendaraan gagal dihapus.",
                        "Peringatan", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLIntegrityConstraintViolationException ex) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Kendaraan tidak dapat dihapus karena sudah tercatat pada transaksi.",
                    "Tidak Dapat Dihapus", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Gagal menghapus data: " + ex.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void pilihBarisById(int idKendaraan) {
        for (int i = 0; i < daftarTampil.size(); i++) {
            if (daftarTampil.get(i).getIdKendaraan() == idKendaraan) {
                final int rowIdx = i;
                tblKendaraan.setRowSelectionInterval(rowIdx, rowIdx);
                tblKendaraan.scrollRectToVisible(tblKendaraan.getCellRect(rowIdx, 0, true));
                isiFormDariData(daftarTampil.get(rowIdx));
                return;
            }
        }
    }

    private Window getWindowAktif() {
        Window w = SwingUtilities.getWindowAncestor(panelKonten);
        return w != null ? w : this;
    }


    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        sideBar = new javax.swing.JPanel();
        lblJudul = new javax.swing.JLabel();
        lblSubJudul = new javax.swing.JLabel();
        lblUtama = new javax.swing.JLabel();
        btnNavDashboard = new javax.swing.JButton();
        btnNavTransaksi = new javax.swing.JButton();
        lblData = new javax.swing.JLabel();
        btnNavKendaraan = new javax.swing.JButton();
        btnNavRiwayat = new javax.swing.JButton();
        btnNavSparepart = new javax.swing.JButton();
        lblNamaPengguna = new javax.swing.JLabel();
        lblPeranPengguna = new javax.swing.JLabel();
        btnKeluar = new javax.swing.JButton();
        panelKonten = new javax.swing.JPanel();
        panelHeader = new javax.swing.JPanel();
        lblHeaderTitle = new javax.swing.JLabel();
        lblHeaderSubtitle = new javax.swing.JLabel();
        btnTambahKendaraan = new javax.swing.JButton();
        panelMainGrid = new javax.swing.JPanel();
        panelDaftar = new javax.swing.JPanel();
        txtCariPlat = new javax.swing.JTextField();
        btnCari = new javax.swing.JButton();
        scrollKendaraan = new javax.swing.JScrollPane();
        tblKendaraan = new javax.swing.JTable();
        lblInfoTabel = new javax.swing.JLabel();
        panelDetail = new javax.swing.JPanel();
        lblDetailTitle = new javax.swing.JLabel();
        lblSectionKendaraan = new javax.swing.JLabel();
        lblPlat = new javax.swing.JLabel();
        txtPlat = new javax.swing.JTextField();
        lblHintPlat = new javax.swing.JLabel();
        lblMerek = new javax.swing.JLabel();
        txtMerek = new javax.swing.JTextField();
        lblTipe = new javax.swing.JLabel();
        txtTipe = new javax.swing.JTextField();
        lblTahun = new javax.swing.JLabel();
        txtTahun = new javax.swing.JTextField();
        lblSectionPemilik = new javax.swing.JLabel();
        lblNamaPelanggan = new javax.swing.JLabel();
        txtNamaPelanggan = new javax.swing.JTextField();
        lblNoHp = new javax.swing.JLabel();
        txtNoHp = new javax.swing.JTextField();
        lblAlamat = new javax.swing.JLabel();
        txtAlamat = new javax.swing.JTextField();
        lblHintPemilik = new javax.swing.JLabel();
        btnHapus = new javax.swing.JButton();
        btnBatal = new javax.swing.JButton();
        btnSimpan = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        sideBar.setBackground(new java.awt.Color(255, 255, 255));
        sideBar.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(51, 51, 51)));
        sideBar.setPreferredSize(new java.awt.Dimension(310, 681));

        lblJudul.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblJudul.setText("SITRANS");

        lblSubJudul.setText("Sistem Informasi Transaksi");

        lblUtama.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblUtama.setForeground(new java.awt.Color(100, 116, 139));
        lblUtama.setText("UTAMA");

        btnNavDashboard.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnNavDashboard.setText("Dashboard");
        btnNavDashboard.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);

        btnNavTransaksi.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnNavTransaksi.setText("Transaksi Baru");
        btnNavTransaksi.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);

        lblData.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblData.setForeground(new java.awt.Color(100, 116, 139));
        lblData.setText("DATA");

        btnNavKendaraan.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnNavKendaraan.setText("Kendaraan & Pelanggan");
        btnNavKendaraan.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);

        btnNavRiwayat.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnNavRiwayat.setText("Riwayat Transaksi");
        btnNavRiwayat.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);

        btnNavSparepart.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnNavSparepart.setText("Sparepart");
        btnNavSparepart.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);

        lblNamaPengguna.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblNamaPengguna.setText("@Nama Kasir");

        lblPeranPengguna.setText("Kasir");

        btnKeluar.setBackground(new java.awt.Color(255, 51, 51));
        btnKeluar.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnKeluar.setText("Keluar");
        btnKeluar.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);

        javax.swing.GroupLayout sideBarLayout = new javax.swing.GroupLayout(sideBar);
        sideBar.setLayout(sideBarLayout);
        sideBarLayout.setHorizontalGroup(
            sideBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sideBarLayout.createSequentialGroup()
                .addGroup(sideBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(sideBarLayout.createSequentialGroup()
                        .addGap(82, 82, 82)
                        .addGroup(sideBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblSubJudul)
                            .addComponent(lblJudul)))
                    .addGroup(sideBarLayout.createSequentialGroup()
                        .addGap(15, 15, 15)
                        .addGroup(sideBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblUtama)
                            .addComponent(btnNavDashboard, javax.swing.GroupLayout.PREFERRED_SIZE, 279, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnNavTransaksi, javax.swing.GroupLayout.PREFERRED_SIZE, 279, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblData)
                            .addComponent(btnNavKendaraan, javax.swing.GroupLayout.PREFERRED_SIZE, 279, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnNavRiwayat, javax.swing.GroupLayout.PREFERRED_SIZE, 279, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnNavSparepart, javax.swing.GroupLayout.PREFERRED_SIZE, 279, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblNamaPengguna)
                            .addComponent(lblPeranPengguna)
                            .addComponent(btnKeluar, javax.swing.GroupLayout.PREFERRED_SIZE, 279, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        sideBarLayout.setVerticalGroup(
            sideBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sideBarLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblJudul)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblSubJudul)
                .addGap(24, 24, 24)
                .addComponent(lblUtama)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnNavDashboard, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnNavTransaksi, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(lblData)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnNavKendaraan, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnNavRiwayat, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnNavSparepart, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 198, Short.MAX_VALUE)
                .addComponent(lblNamaPengguna)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblPeranPengguna)
                .addGap(18, 18, 18)
                .addComponent(btnKeluar, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(21, 21, 21))
        );

        getContentPane().add(sideBar, java.awt.BorderLayout.WEST);

        panelKonten.setBackground(new java.awt.Color(255, 255, 255));

        panelHeader.setBackground(new java.awt.Color(255, 255, 255));

        lblHeaderTitle.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblHeaderTitle.setForeground(new java.awt.Color(15, 23, 42));
        lblHeaderTitle.setText("Kendaraan & Pelanggan");

        lblHeaderSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblHeaderSubtitle.setForeground(new java.awt.Color(100, 116, 139));
        lblHeaderSubtitle.setText("Kelola data kendaraan beserta pemiliknya");

        btnTambahKendaraan.setBackground(new java.awt.Color(37, 99, 235));
        btnTambahKendaraan.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnTambahKendaraan.setForeground(new java.awt.Color(255, 255, 255));
        btnTambahKendaraan.setText("+ Kendaraan Baru");

        javax.swing.GroupLayout panelHeaderLayout = new javax.swing.GroupLayout(panelHeader);
        panelHeader.setLayout(panelHeaderLayout);
        panelHeaderLayout.setHorizontalGroup(
            panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelHeaderLayout.createSequentialGroup()
                .addGroup(panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblHeaderTitle)
                    .addComponent(lblHeaderSubtitle))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnTambahKendaraan, javax.swing.GroupLayout.PREFERRED_SIZE, 156, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        panelHeaderLayout.setVerticalGroup(
            panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelHeaderLayout.createSequentialGroup()
                .addGroup(panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelHeaderLayout.createSequentialGroup()
                        .addComponent(lblHeaderTitle)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblHeaderSubtitle))
                    .addGroup(panelHeaderLayout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(btnTambahKendaraan, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(0, 0, Short.MAX_VALUE))
        );

        panelMainGrid.setBackground(new java.awt.Color(255, 255, 255));

        panelDaftar.setBackground(new java.awt.Color(255, 255, 255));
        panelDaftar.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(203, 213, 225), 1, true));

        txtCariPlat.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtCariPlat.setForeground(new java.awt.Color(148, 163, 184));
        txtCariPlat.setText("Cari plat nomor, mis. E 1234 YAF  (Ctrl+F)");

        btnCari.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnCari.setForeground(new java.awt.Color(15, 23, 42));
        btnCari.setText("Cari");
        btnCari.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(203, 213, 225), 1, true));

        tblKendaraan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Plat", "Kendaraan", "Pemilik", "Servis terakhir"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollKendaraan.setViewportView(tblKendaraan);

        lblInfoTabel.setForeground(new java.awt.Color(100, 116, 139));
        lblInfoTabel.setText("0 kendaraan · pilih baris untuk melihat/ubah detail di kanan");

        javax.swing.GroupLayout panelDaftarLayout = new javax.swing.GroupLayout(panelDaftar);
        panelDaftar.setLayout(panelDaftarLayout);
        panelDaftarLayout.setHorizontalGroup(
            panelDaftarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelDaftarLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(panelDaftarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelDaftarLayout.createSequentialGroup()
                        .addComponent(txtCariPlat, javax.swing.GroupLayout.DEFAULT_SIZE, 466, Short.MAX_VALUE)
                        .addGap(8, 8, 8)
                        .addComponent(btnCari, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(scrollKendaraan, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addComponent(lblInfoTabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(16, 16, 16))
        );
        panelDaftarLayout.setVerticalGroup(
            panelDaftarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelDaftarLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(panelDaftarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtCariPlat, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCari, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14)
                .addComponent(scrollKendaraan, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(lblInfoTabel)
                .addGap(16, 16, 16))
        );

        panelDetail.setBackground(new java.awt.Color(255, 255, 255));
        panelDetail.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(203, 213, 225), 1, true));
        panelDetail.setPreferredSize(new java.awt.Dimension(356, 580));

        lblDetailTitle.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblDetailTitle.setForeground(new java.awt.Color(15, 23, 42));
        lblDetailTitle.setText("Detail Kendaraan");

        lblSectionKendaraan.setFont(new java.awt.Font("Segoe UI", 1, 11)); // NOI18N
        lblSectionKendaraan.setForeground(new java.awt.Color(100, 116, 139));
        lblSectionKendaraan.setText("KENDARAAN");

        lblPlat.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblPlat.setForeground(new java.awt.Color(51, 65, 85));
        lblPlat.setText("Plat nomor *");

        txtPlat.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtPlat.setForeground(new java.awt.Color(148, 163, 184));
        txtPlat.setText("cth: E 1234 YAF");

        lblHintPlat.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        lblHintPlat.setForeground(new java.awt.Color(100, 116, 139));
        lblHintPlat.setText("Format: huruf, angka, huruf. Tidak boleh kembar.");

        lblMerek.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblMerek.setForeground(new java.awt.Color(51, 65, 85));
        lblMerek.setText("Merek *");

        txtMerek.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtMerek.setForeground(new java.awt.Color(148, 163, 184));
        txtMerek.setText("cth: Honda");

        lblTipe.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblTipe.setForeground(new java.awt.Color(51, 65, 85));
        lblTipe.setText("Tipe *");

        txtTipe.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtTipe.setForeground(new java.awt.Color(148, 163, 184));
        txtTipe.setText("cth: Beat");

        lblTahun.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblTahun.setForeground(new java.awt.Color(51, 65, 85));
        lblTahun.setText("Tahun");

        txtTahun.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtTahun.setForeground(new java.awt.Color(148, 163, 184));
        txtTahun.setText("cth: 2019");

        lblSectionPemilik.setFont(new java.awt.Font("Segoe UI", 1, 11)); // NOI18N
        lblSectionPemilik.setForeground(new java.awt.Color(100, 116, 139));
        lblSectionPemilik.setText("PEMILIK");

        lblNamaPelanggan.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblNamaPelanggan.setForeground(new java.awt.Color(51, 65, 85));
        lblNamaPelanggan.setText("Nama pelanggan");

        txtNamaPelanggan.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtNamaPelanggan.setForeground(new java.awt.Color(148, 163, 184));
        txtNamaPelanggan.setText("Masukkan nama pelanggan");

        lblNoHp.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblNoHp.setForeground(new java.awt.Color(51, 65, 85));
        lblNoHp.setText("No. HP");

        txtNoHp.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtNoHp.setForeground(new java.awt.Color(148, 163, 184));
        txtNoHp.setText("cth: 0812-xxxx-xxxx");

        lblAlamat.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblAlamat.setForeground(new java.awt.Color(51, 65, 85));
        lblAlamat.setText("Alamat");

        txtAlamat.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtAlamat.setForeground(new java.awt.Color(148, 163, 184));
        txtAlamat.setText("Masukkan alamat pelanggan");

        lblHintPemilik.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        lblHintPemilik.setForeground(new java.awt.Color(100, 116, 139));
        lblHintPemilik.setText("Satu pelanggan dapat memiliki beberapa kendaraan.");

        btnHapus.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnHapus.setForeground(new java.awt.Color(220, 38, 38));
        btnHapus.setText("Hapus");
        btnHapus.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(252, 165, 165), 1, true));

        btnBatal.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnBatal.setForeground(new java.awt.Color(15, 23, 42));
        btnBatal.setText("Batal");
        btnBatal.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(203, 213, 225), 1, true));

        btnSimpan.setBackground(new java.awt.Color(37, 99, 235));
        btnSimpan.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnSimpan.setForeground(new java.awt.Color(255, 255, 255));
        btnSimpan.setText("Simpan");

        javax.swing.GroupLayout panelDetailLayout = new javax.swing.GroupLayout(panelDetail);
        panelDetail.setLayout(panelDetailLayout);
        panelDetailLayout.setHorizontalGroup(
            panelDetailLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelDetailLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(panelDetailLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtPlat)
                    .addComponent(txtTahun)
                    .addComponent(txtNamaPelanggan)
                    .addComponent(txtNoHp)
                    .addComponent(txtAlamat)
                    .addGroup(panelDetailLayout.createSequentialGroup()
                        .addGroup(panelDetailLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblMerek)
                            .addComponent(txtMerek, javax.swing.GroupLayout.DEFAULT_SIZE, 156, Short.MAX_VALUE))
                        .addGap(12, 12, 12)
                        .addGroup(panelDetailLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblTipe)
                            .addComponent(txtTipe, javax.swing.GroupLayout.DEFAULT_SIZE, 156, Short.MAX_VALUE)))
                    .addGroup(panelDetailLayout.createSequentialGroup()
                        .addGroup(panelDetailLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblDetailTitle)
                            .addComponent(lblSectionKendaraan)
                            .addComponent(lblPlat)
                            .addComponent(lblHintPlat)
                            .addComponent(lblTahun)
                            .addComponent(lblSectionPemilik)
                            .addComponent(lblNamaPelanggan)
                            .addComponent(lblNoHp)
                            .addComponent(lblAlamat)
                            .addComponent(lblHintPemilik))
                        .addGap(0, 49, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelDetailLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnHapus, javax.swing.GroupLayout.PREFERRED_SIZE, 74, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(btnBatal, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(16, 16, 16))
        );
        panelDetailLayout.setVerticalGroup(
            panelDetailLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelDetailLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblDetailTitle)
                .addGap(10, 10, 10)
                .addComponent(lblSectionKendaraan)
                .addGap(8, 8, 8)
                .addComponent(lblPlat)
                .addGap(4, 4, 4)
                .addComponent(txtPlat, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(lblHintPlat)
                .addGap(10, 10, 10)
                .addGroup(panelDetailLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblMerek)
                    .addComponent(lblTipe))
                .addGap(4, 4, 4)
                .addGroup(panelDetailLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtMerek, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTipe, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addComponent(lblTahun)
                .addGap(4, 4, 4)
                .addComponent(txtTahun, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addComponent(lblSectionPemilik)
                .addGap(8, 8, 8)
                .addComponent(lblNamaPelanggan)
                .addGap(4, 4, 4)
                .addComponent(txtNamaPelanggan, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(lblNoHp)
                .addGap(4, 4, 4)
                .addComponent(txtNoHp, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(lblAlamat)
                .addGap(4, 4, 4)
                .addComponent(txtAlamat, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(lblHintPemilik)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 18, Short.MAX_VALUE)
                .addGroup(panelDetailLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnHapus, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBatal, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(16, 16, 16))
        );

        javax.swing.GroupLayout panelMainGridLayout = new javax.swing.GroupLayout(panelMainGrid);
        panelMainGrid.setLayout(panelMainGridLayout);
        panelMainGridLayout.setHorizontalGroup(
            panelMainGridLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelMainGridLayout.createSequentialGroup()
                .addComponent(panelDaftar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(16, 16, 16)
                .addComponent(panelDetail, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        panelMainGridLayout.setVerticalGroup(
            panelMainGridLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panelDaftar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(panelDetail, javax.swing.GroupLayout.DEFAULT_SIZE, 584, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout panelKontenLayout = new javax.swing.GroupLayout(panelKonten);
        panelKonten.setLayout(panelKontenLayout);
        panelKontenLayout.setHorizontalGroup(
            panelKontenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelKontenLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(panelKontenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(panelHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelMainGrid, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(24, 24, 24))
        );
        panelKontenLayout.setVerticalGroup(
            panelKontenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelKontenLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(panelHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(panelMainGrid, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(20, 20, 20))
        );

        getContentPane().add(panelKonten, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents


    public static void main(String args[]) {

        java.awt.EventQueue.invokeLater(() -> new dataPelangganForm().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBatal;
    private javax.swing.JButton btnCari;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnKeluar;
    private javax.swing.JButton btnNavDashboard;
    private javax.swing.JButton btnNavKendaraan;
    private javax.swing.JButton btnNavRiwayat;
    private javax.swing.JButton btnNavSparepart;
    private javax.swing.JButton btnNavTransaksi;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JButton btnTambahKendaraan;
    private javax.swing.JLabel lblAlamat;
    private javax.swing.JLabel lblData;
    private javax.swing.JLabel lblDetailTitle;
    private javax.swing.JLabel lblHeaderSubtitle;
    private javax.swing.JLabel lblHeaderTitle;
    private javax.swing.JLabel lblHintPemilik;
    private javax.swing.JLabel lblHintPlat;
    private javax.swing.JLabel lblInfoTabel;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblMerek;
    private javax.swing.JLabel lblNamaPelanggan;
    private javax.swing.JLabel lblNamaPengguna;
    private javax.swing.JLabel lblNoHp;
    private javax.swing.JLabel lblPeranPengguna;
    private javax.swing.JLabel lblPlat;
    private javax.swing.JLabel lblSectionKendaraan;
    private javax.swing.JLabel lblSectionPemilik;
    private javax.swing.JLabel lblSubJudul;
    private javax.swing.JLabel lblTahun;
    private javax.swing.JLabel lblTipe;
    private javax.swing.JLabel lblUtama;
    private javax.swing.JPanel panelDaftar;
    private javax.swing.JPanel panelDetail;
    private javax.swing.JPanel panelHeader;
    private javax.swing.JPanel panelKonten;
    private javax.swing.JPanel panelMainGrid;
    private javax.swing.JScrollPane scrollKendaraan;
    private javax.swing.JPanel sideBar;
    private javax.swing.JTable tblKendaraan;
    private javax.swing.JTextField txtAlamat;
    private javax.swing.JTextField txtCariPlat;
    private javax.swing.JTextField txtMerek;
    private javax.swing.JTextField txtNamaPelanggan;
    private javax.swing.JTextField txtNoHp;
    private javax.swing.JTextField txtPlat;
    private javax.swing.JTextField txtTahun;
    private javax.swing.JTextField txtTipe;
    // End of variables declaration//GEN-END:variables
}
