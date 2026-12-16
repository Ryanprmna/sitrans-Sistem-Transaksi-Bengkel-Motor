package view.admin;

import controller.sparepartController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class sparepartForm extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger
            .getLogger(sparepartForm.class.getName());
    private static final String PH_CARI = "Cari nama atau kode...";
    private static final String PH_KODE = "Kode otomatis";
    private static final String PH_NAMA = "Contoh: Kampas Rem Depan";
    private static final String PH_SATUAN = "Contoh: pcs";
    private static final String PH_HARGA = "0";
    private static final String PH_STOK = "0";
    private static final String PH_STOK_MIN = "0";
    private static final String SEMUA_KATEGORI = "Semua kategori";
    private static final String PILIH_KATEGORI = "Pilih kategori";
    private static final String SEMUA_STATUS = "Semua status";
    private static final BigDecimal HARGA_MAKSIMAL = new BigDecimal("99999999");
    private static final Color COLOR_PLACEHOLDER = new Color(148, 163, 184);
    private static final Color COLOR_TEXT = new Color(15, 23, 42);

    private final sparepartController controller = new sparepartController();
    private List<Object[]> daftarSparepart = Collections.emptyList();
    private Map<String, Integer> kategoriMap = new LinkedHashMap<>();
    private int idTerpilih = -1;
    private String namaTerpilih = "";

    public sparepartForm() {
        initComponents();
        setExtendedState(javax.swing.JFrame.MAXIMIZED_BOTH);

        javax.swing.JButton[] navButtons = {
                btnNavDashboard, btnNavSparepart, btnNavStok,
                btnNavLayanan, btnNavMekanik, btnNavLaporan, btnNavKasir
        };
        for (javax.swing.JButton btn : navButtons) {
            styleNavButton(btn);
        }

        view.admin.navigasiAdmin.pasang(navButtons, btnKeluar);

        util.sidebarHelper.setMenuAktif(btnNavSparepart, navButtons);

        styleSparepartUI();
        muatKategori();
        pasangFilterListener();
        pasangAksiTombol();
        tampilData();
    }

    private void tampilData() {
        try {
            daftarSparepart = controller.getDaftarSparepart();
            terapkanFilter();
        } catch (SQLException e) {
            daftarSparepart = Collections.emptyList();
            ((DefaultTableModel) tblSparepart.getModel()).setRowCount(0);
            JOptionPane.showMessageDialog(getWindowAktif(), "Gagal memuat data: " + e.getMessage());
        }
    }

    private void muatKategori() {
        DefaultComboBoxModel<String> filterModel = new DefaultComboBoxModel<>();
        filterModel.addElement(SEMUA_KATEGORI);

        DefaultComboBoxModel<String> formModel = new DefaultComboBoxModel<>();
        formModel.addElement(PILIH_KATEGORI);

        try {
            kategoriMap = controller.getKategori();
            for (String kategori : kategoriMap.keySet()) {
                if (kategori != null && !kategori.isBlank()) {
                    filterModel.addElement(kategori);
                    formModel.addElement(kategori);
                }
            }
        } catch (SQLException e) {
            kategoriMap = new LinkedHashMap<>();
            JOptionPane.showMessageDialog(getWindowAktif(), "Gagal memuat kategori: " + e.getMessage());
        }

        cmbKategori.setModel(filterModel);
        cmbFormKategori.setModel(formModel);
    }

    private void pasangAksiTombol() {
        Cursor handCursor = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR);
        btnTambah.setCursor(handCursor);
        btnTambahKategori.setCursor(handCursor);
        btnSimpan.setCursor(handCursor);
        btnBatal.setCursor(handCursor);
        btnHapus.setCursor(handCursor);

        btnTambah.addActionListener(e -> tampilkanDialogTambah());
        btnTambahKategori.addActionListener(e -> tampilkanDialogTambahKategori());
        btnSimpan.addActionListener(e -> simpanPerubahan());
        btnBatal.addActionListener(e -> batalPerubahan());
        btnHapus.addActionListener(e -> hapusSparepart());
    }

    private void tampilkanDialogTambah() {
        final JDialog dialog = new JDialog(getWindowAktif(), "Tambah Sparepart",
                JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel konten = new JPanel(new BorderLayout(0, 16));
        konten.setBackground(Color.WHITE);
        konten.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel lblJudul = new JLabel("Tambah Sparepart");
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblJudul.setForeground(COLOR_TEXT);
        JButton btnTutup = new JButton("\u00D7");
        btnTutup.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        btnTutup.setBackground(new java.awt.Color(251, 249, 244));
        btnTutup.setForeground(new java.awt.Color(30, 28, 25));
        btnTutup.setOpaque(true);
        btnTutup.setContentAreaFilled(true);
        btnTutup.setBorderPainted(true);
        btnTutup.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(30, 28, 25), 1, false));
        btnTutup.setFocusPainted(false);
        btnTutup.setToolTipText("Tutup");
        btnTutup.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        header.add(lblJudul, BorderLayout.WEST);
        header.add(btnTutup, BorderLayout.EAST);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);

        final JTextField fNama = buatFieldDialog(PH_NAMA);

        DefaultComboBoxModel<String> kategoriModel = new DefaultComboBoxModel<>();
        kategoriModel.addElement(PILIH_KATEGORI);
        for (String kategori : kategoriMap.keySet()) {
            if (kategori != null && !kategori.isBlank()) {
                kategoriModel.addElement(kategori);
            }
        }
        final JComboBox<String> cmbKat = new JComboBox<>(kategoriModel);
        cmbKat.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmbKat.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        cmbKat.setPreferredSize(new Dimension(320, 34));
        cmbKat.setAlignmentX(Component.LEFT_ALIGNMENT);
        styleComboBox(cmbKat);

        final JTextField fSatuan = buatFieldDialog(PH_SATUAN);
        final JTextField fHarga = buatFieldDialog(PH_HARGA);
        final JTextField fStokMin = buatFieldDialog(PH_STOK_MIN);
        final JTextField fStok = buatFieldDialog(PH_STOK);

        form.add(buatBlokField("Nama sparepart *", fNama));
        form.add(Box.createVerticalStrut(10));
        form.add(buatBlokField("Kategori *", cmbKat));
        form.add(Box.createVerticalStrut(10));
        form.add(buatBlokField("Satuan *", fSatuan));
        form.add(Box.createVerticalStrut(10));
        form.add(buatBlokField("Harga jual *", fHarga));
        form.add(Box.createVerticalStrut(10));
        form.add(buatBlokField("Stok minimum *", fStokMin));
        form.add(Box.createVerticalStrut(10));
        form.add(buatBlokField("Stok saat ini *", fStok));

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        footer.setOpaque(false);

        JButton btnBatalDialog = new JButton("Batal");
        btnBatalDialog.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnBatalDialog.setForeground(new java.awt.Color(30, 28, 25));
        btnBatalDialog.setBackground(new java.awt.Color(251, 249, 244));
        btnBatalDialog.setFocusPainted(false);
        btnBatalDialog.setOpaque(true);
        btnBatalDialog.setContentAreaFilled(true);
        btnBatalDialog.setBorderPainted(true);
        btnBatalDialog.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(30, 28, 25), 1, false));
        btnBatalDialog.setPreferredSize(new Dimension(90, 34));
        btnBatalDialog.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JButton btnSimpanDialog = new JButton("Simpan");
        btnSimpanDialog.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnSimpanDialog.setForeground(new java.awt.Color(243, 239, 231));
        btnSimpanDialog.setBackground(new java.awt.Color(30, 28, 25));
        btnSimpanDialog.setFocusPainted(false);
        btnSimpanDialog.setBorderPainted(false);
        btnSimpanDialog.setOpaque(true);
        btnSimpanDialog.setContentAreaFilled(true);
        btnSimpanDialog.setPreferredSize(new Dimension(100, 34));
        btnSimpanDialog.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        footer.add(btnBatalDialog);
        footer.add(btnSimpanDialog);

        btnTutup.addActionListener(e -> dialog.dispose());
        btnBatalDialog.addActionListener(e -> dialog.dispose());
        btnSimpanDialog.addActionListener(e -> {
            String nama = getFieldValue(fNama, PH_NAMA);
            if (nama.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Nama sparepart wajib diisi.",
                        "Validasi", JOptionPane.WARNING_MESSAGE);
                fNama.requestFocusInWindow();
                return;
            }
            if (nama.length() > 100) {
                JOptionPane.showMessageDialog(dialog, "Nama sparepart maksimal 100 karakter.",
                        "Validasi", JOptionPane.WARNING_MESSAGE);
                fNama.requestFocusInWindow();
                return;
            }

            Object katObj = cmbKat.getSelectedItem();
            String namaKategori = katObj == null ? "" : katObj.toString();
            Integer idKategori = kategoriMap.get(namaKategori);
            if (idKategori == null) {
                JOptionPane.showMessageDialog(dialog, "Pilih kategori sparepart terlebih dahulu.",
                        "Validasi", JOptionPane.WARNING_MESSAGE);
                cmbKat.requestFocusInWindow();
                return;
            }

            String satuan = getFieldValue(fSatuan, PH_SATUAN);
            if (satuan.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Satuan wajib diisi.",
                        "Validasi", JOptionPane.WARNING_MESSAGE);
                fSatuan.requestFocusInWindow();
                return;
            }
            if (satuan.length() > 10) {
                JOptionPane.showMessageDialog(dialog, "Satuan maksimal 10 karakter.",
                        "Validasi", JOptionPane.WARNING_MESSAGE);
                fSatuan.requestFocusInWindow();
                return;
            }

            BigDecimal hargaJual;
            try {
                hargaJual = parseHarga(getFieldValue(fHarga, PH_HARGA));
                if (hargaJual.compareTo(BigDecimal.ZERO) <= 0) {
                    throw new NumberFormatException("Harga harus lebih dari 0");
                }
                if (hargaJual.compareTo(HARGA_MAKSIMAL) > 0) {
                    JOptionPane.showMessageDialog(dialog, "Harga jual maksimal Rp 99.999.999 (8 digit).",
                            "Validasi", JOptionPane.WARNING_MESSAGE);
                    fHarga.requestFocusInWindow();
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Harga jual harus berupa angka lebih dari 0.",
                        "Validasi", JOptionPane.WARNING_MESSAGE);
                fHarga.requestFocusInWindow();
                return;
            }

            int stokMinimum;
            try {
                stokMinimum = Integer.parseInt(getFieldValue(fStokMin, PH_STOK_MIN));
                if (stokMinimum < 0) {
                    throw new NumberFormatException("Stok minimum negatif");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Stok minimum harus berupa bilangan bulat (>= 0).",
                        "Validasi", JOptionPane.WARNING_MESSAGE);
                fStokMin.requestFocusInWindow();
                return;
            }

            int stok;
            try {
                stok = Integer.parseInt(getFieldValue(fStok, PH_STOK));
                if (stok < 0) {
                    throw new NumberFormatException("Stok negatif");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Stok saat ini harus berupa bilangan bulat (>= 0).",
                        "Validasi", JOptionPane.WARNING_MESSAGE);
                fStok.requestFocusInWindow();
                return;
            }

            try {
                int idBaru = controller.tambahSparepart(nama, idKategori, satuan,
                        hargaJual, stok, stokMinimum);
                if (idBaru > 0) {
                    dialog.dispose();
                    tampilData();
                    pilihBarisById(idBaru);
                    JOptionPane.showMessageDialog(getWindowAktif(),
                            "Data sparepart berhasil ditambahkan.",
                            "Berhasil", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(dialog,
                            "Data sparepart gagal ditambahkan.",
                            "Peringatan", JOptionPane.WARNING_MESSAGE);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Gagal menambahkan data: " + ex.getMessage(),
                        "Kesalahan", JOptionPane.ERROR_MESSAGE);
            }
        });

        konten.add(header, BorderLayout.NORTH);
        konten.add(form, BorderLayout.CENTER);
        konten.add(footer, BorderLayout.SOUTH);

        dialog.setContentPane(konten);
        dialog.getRootPane().setDefaultButton(btnSimpanDialog);
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.pack();
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(getWindowAktif());
        dialog.setVisible(true);
    }

    private void tampilkanDialogTambahKategori() {
        final JDialog dialog = new JDialog(getWindowAktif(), "Tambah Kategori",
                JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel konten = new JPanel(new BorderLayout(0, 16));
        konten.setBackground(Color.WHITE);
        konten.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel lblJudul = new JLabel("Tambah Kategori");
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblJudul.setForeground(COLOR_TEXT);
        JButton btnTutup = new JButton("\u00D7");
        btnTutup.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        btnTutup.setBackground(new java.awt.Color(251, 249, 244));
        btnTutup.setForeground(new java.awt.Color(30, 28, 25));
        btnTutup.setOpaque(true);
        btnTutup.setContentAreaFilled(true);
        btnTutup.setBorderPainted(true);
        btnTutup.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(30, 28, 25), 1, false));
        btnTutup.setFocusPainted(false);
        btnTutup.setToolTipText("Tutup");
        btnTutup.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        header.add(lblJudul, BorderLayout.WEST);
        header.add(btnTutup, BorderLayout.EAST);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);

        final JTextField fNama = buatFieldDialog("Contoh: Ban");

        form.add(buatBlokField("Nama kategori *", fNama));

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        footer.setOpaque(false);

        JButton btnBatalDialog = new JButton("Batal");
        btnBatalDialog.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnBatalDialog.setForeground(new java.awt.Color(30, 28, 25));
        btnBatalDialog.setBackground(new java.awt.Color(251, 249, 244));
        btnBatalDialog.setFocusPainted(false);
        btnBatalDialog.setOpaque(true);
        btnBatalDialog.setContentAreaFilled(true);
        btnBatalDialog.setBorderPainted(true);
        btnBatalDialog.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(30, 28, 25), 1, false));
        btnBatalDialog.setPreferredSize(new Dimension(90, 34));
        btnBatalDialog.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JButton btnSimpanDialog = new JButton("Simpan");
        btnSimpanDialog.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnSimpanDialog.setForeground(new java.awt.Color(243, 239, 231));
        btnSimpanDialog.setBackground(new java.awt.Color(30, 28, 25));
        btnSimpanDialog.setFocusPainted(false);
        btnSimpanDialog.setBorderPainted(false);
        btnSimpanDialog.setOpaque(true);
        btnSimpanDialog.setContentAreaFilled(true);
        btnSimpanDialog.setPreferredSize(new Dimension(100, 34));
        btnSimpanDialog.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        footer.add(btnBatalDialog);
        footer.add(btnSimpanDialog);

        btnTutup.addActionListener(e -> dialog.dispose());
        btnBatalDialog.addActionListener(e -> dialog.dispose());
        btnSimpanDialog.addActionListener(e -> {
            String nama = getFieldValue(fNama, "Contoh: Ban");
            if (nama.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Nama kategori wajib diisi.",
                        "Validasi", JOptionPane.WARNING_MESSAGE);
                fNama.requestFocusInWindow();
                return;
            }
            if (nama.length() > 40) {
                JOptionPane.showMessageDialog(dialog, "Nama kategori maksimal 40 karakter.",
                        "Validasi", JOptionPane.WARNING_MESSAGE);
                fNama.requestFocusInWindow();
                return;
            }
            if (kategoriMap.keySet().stream().anyMatch(k -> k != null && k.equalsIgnoreCase(nama))) {
                JOptionPane.showMessageDialog(dialog, "Kategori \"" + nama + "\" sudah ada.",
                        "Validasi", JOptionPane.WARNING_MESSAGE);
                fNama.requestFocusInWindow();
                return;
            }

            try {
                int idBaru = controller.tambahKategori(nama);
                if (idBaru > 0) {
                    dialog.dispose();
                    muatKategori();
                    cmbFormKategori.setSelectedItem(nama);
                    JOptionPane.showMessageDialog(getWindowAktif(),
                            "Kategori \"" + nama + "\" berhasil ditambahkan.",
                            "Berhasil", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(dialog,
                            "Kategori gagal ditambahkan.",
                            "Peringatan", JOptionPane.WARNING_MESSAGE);
                }
            } catch (SQLIntegrityConstraintViolationException ex) {
                JOptionPane.showMessageDialog(dialog, "Kategori \"" + nama + "\" sudah ada.",
                        "Validasi", JOptionPane.WARNING_MESSAGE);
                fNama.requestFocusInWindow();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Gagal menambahkan kategori: " + ex.getMessage(),
                        "Kesalahan", JOptionPane.ERROR_MESSAGE);
            }
        });

        konten.add(header, BorderLayout.NORTH);
        konten.add(form, BorderLayout.CENTER);
        konten.add(footer, BorderLayout.SOUTH);

        dialog.setContentPane(konten);
        dialog.getRootPane().setDefaultButton(btnSimpanDialog);
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.pack();
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(getWindowAktif());
        dialog.setVisible(true);
    }

    private JTextField buatFieldDialog(String placeholder) {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
                new javax.swing.border.LineBorder(new Color(203, 213, 225), 1, true),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        field.setPreferredSize(new Dimension(320, 34));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        setupPlaceholder(field, placeholder);
        return field;
    }

    private JPanel buatBlokField(String labelText, JComponent field) {
        JPanel blok = new JPanel();
        blok.setLayout(new BoxLayout(blok, BoxLayout.Y_AXIS));
        blok.setOpaque(false);
        blok.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label.setForeground(new Color(71, 85, 105));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        blok.add(label);
        blok.add(Box.createVerticalStrut(4));
        blok.add(field);
        blok.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        return blok;
    }

    private Window getWindowAktif() {
        Window w = SwingUtilities.getWindowAncestor(panelKonten);
        return w != null ? w : this;
    }

    private Object[] cariBarisById(int idSparepart) {
        for (Object[] baris : daftarSparepart) {
            if ((Integer) baris[0] == idSparepart) {
                return baris;
            }
        }
        return null;
    }

    private void isiFormDariBaris(Object[] baris) {
        idTerpilih = (Integer) baris[0];
        namaTerpilih = baris[1] == null ? "" : baris[1].toString();

        txtKode.setForeground(COLOR_TEXT);
        txtKode.setText(String.valueOf(baris[0]));

        txtNama.setForeground(COLOR_TEXT);
        txtNama.setText(namaTerpilih);

        String namaKategori = baris[2] == null ? "" : baris[2].toString();
        if (kategoriMap.containsKey(namaKategori)) {
            cmbFormKategori.setSelectedItem(namaKategori);
        } else {
            cmbFormKategori.setSelectedIndex(0);
        }

        String satuan = baris[3] == null ? "" : baris[3].toString();
        if (satuan.isBlank()) {
            txtSatuan.setForeground(COLOR_PLACEHOLDER);
            txtSatuan.setText(PH_SATUAN);
        } else {
            txtSatuan.setForeground(COLOR_TEXT);
            txtSatuan.setText(satuan);
        }

        txtHargaJual.setForeground(COLOR_TEXT);
        txtHargaJual.setText(util.formatHelper.angka((BigDecimal) baris[4]));

        txtStokSaatIni.setForeground(COLOR_TEXT);
        txtStokSaatIni.setText(String.valueOf(baris[5]));

        txtStokMinimum.setForeground(COLOR_TEXT);
        txtStokMinimum.setText(String.valueOf(baris[6]));
    }

    private void resetFormKosong() {
        idTerpilih = -1;
        namaTerpilih = "";
        tblSparepart.clearSelection();

        txtKode.setForeground(COLOR_PLACEHOLDER);
        txtKode.setText(PH_KODE);
        txtNama.setForeground(COLOR_PLACEHOLDER);
        txtNama.setText(PH_NAMA);
        if (cmbFormKategori.getItemCount() > 0) {
            cmbFormKategori.setSelectedIndex(0);
        }
        txtSatuan.setForeground(COLOR_PLACEHOLDER);
        txtSatuan.setText(PH_SATUAN);
        txtHargaJual.setForeground(COLOR_PLACEHOLDER);
        txtHargaJual.setText(PH_HARGA);
        txtStokSaatIni.setForeground(COLOR_PLACEHOLDER);
        txtStokSaatIni.setText(PH_STOK);
        txtStokMinimum.setForeground(COLOR_PLACEHOLDER);
        txtStokMinimum.setText(PH_STOK_MIN);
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

    private BigDecimal parseHarga(String raw) {
        String bersih = raw.replaceAll("(?i)rp", "")
                .replaceAll("\\s+", "")
                .replaceFirst("[.,]0{1,2}$", "")
                .replace(".", "")
                .replace(",", "");
        if (bersih.isEmpty() || !bersih.matches("\\d+")) {
            throw new NumberFormatException("Format harga tidak valid");
        }
        return new BigDecimal(bersih);
    }

    private void simpanPerubahan() {
        if (idTerpilih <= 0) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Pilih data sparepart pada tabel terlebih dahulu.",
                    "Informasi", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String nama = getFieldValue(txtNama, PH_NAMA);
        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Nama sparepart wajib diisi.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            txtNama.requestFocusInWindow();
            return;
        }
        if (nama.length() > 100) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Nama sparepart maksimal 100 karakter.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            txtNama.requestFocusInWindow();
            return;
        }

        Object katObj = cmbFormKategori.getSelectedItem();
        String namaKategori = katObj == null ? "" : katObj.toString();
        Integer idKategori = kategoriMap.get(namaKategori);
        if (idKategori == null) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Pilih kategori sparepart terlebih dahulu.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            cmbFormKategori.requestFocusInWindow();
            return;
        }

        String satuan = getFieldValue(txtSatuan, PH_SATUAN);
        if (satuan.isEmpty()) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Satuan wajib diisi.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            txtSatuan.requestFocusInWindow();
            return;
        }
        if (satuan.length() > 10) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Satuan maksimal 10 karakter.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            txtSatuan.requestFocusInWindow();
            return;
        }

        BigDecimal hargaJual;
        String hargaRaw = getFieldValue(txtHargaJual, PH_HARGA);
        try {
            hargaJual = parseHarga(hargaRaw);
            if (hargaJual.compareTo(BigDecimal.ZERO) <= 0) {
                throw new NumberFormatException("Harga harus lebih dari 0");
            }
            if (hargaJual.compareTo(HARGA_MAKSIMAL) > 0) {
                JOptionPane.showMessageDialog(getWindowAktif(),
                        "Harga jual maksimal Rp 99.999.999 (8 digit).",
                        "Validasi", JOptionPane.WARNING_MESSAGE);
                txtHargaJual.requestFocusInWindow();
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Harga jual harus berupa angka lebih dari 0.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            txtHargaJual.requestFocusInWindow();
            return;
        }

        int stokMinimum;
        String stokMinRaw = getFieldValue(txtStokMinimum, PH_STOK_MIN);
        if (stokMinRaw.isEmpty()) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Stok minimum wajib diisi dengan angka (>= 0).",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            txtStokMinimum.requestFocusInWindow();
            return;
        }
        try {
            stokMinimum = Integer.parseInt(stokMinRaw);
            if (stokMinimum < 0) {
                throw new NumberFormatException("Stok minimum negatif");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Stok minimum harus berupa bilangan bulat (>= 0).",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            txtStokMinimum.requestFocusInWindow();
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(getWindowAktif(),
                "Yakin ingin menyimpan perubahan?",
                "Konfirmasi Simpan",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        int idSimpan = idTerpilih;

        try {
            boolean berhasil = controller.ubahSparepart(idSimpan, nama, idKategori,
                    satuan, hargaJual, stokMinimum);
            if (berhasil) {
                tampilData();
                pilihBarisById(idSimpan);
                JOptionPane.showMessageDialog(getWindowAktif(),
                        "Perubahan data sparepart berhasil disimpan.",
                        "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(getWindowAktif(),
                        "Data sparepart tidak ditemukan di database.",
                        "Peringatan", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Gagal menyimpan perubahan: " + ex.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void batalPerubahan() {
        Object[] baris = cariBarisById(idTerpilih);
        if (baris != null) {
            isiFormDariBaris(baris);
        } else {
            resetFormKosong();
        }
    }

    private void hapusSparepart() {
        if (idTerpilih <= 0) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Pilih data sparepart pada tabel terlebih dahulu.",
                    "Informasi", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(getWindowAktif(),
                "Yakin ingin menghapus sparepart \"" + namaTerpilih + "\"?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            boolean berhasil = controller.hapusSparepart(idTerpilih);
            if (berhasil) {
                resetFormKosong();
                tampilData();
                JOptionPane.showMessageDialog(getWindowAktif(),
                        "Data sparepart berhasil dihapus.",
                        "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(getWindowAktif(),
                        "Data sparepart tidak ditemukan di database.",
                        "Peringatan", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLIntegrityConstraintViolationException ex) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Sparepart tidak dapat dihapus karena sudah digunakan pada transaksi atau stok masuk.",
                    "Tidak Dapat Dihapus", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Gagal menghapus data: " + ex.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void pilihBarisById(int idSparepart) {
        Object[] barisData = cariBarisById(idSparepart);
        if (barisData != null) {
            isiFormDariBaris(barisData);
        }
        DefaultTableModel model = (DefaultTableModel) tblSparepart.getModel();
        for (int i = 0; i < model.getRowCount(); i++) {
            if (Integer.parseInt(model.getValueAt(i, 0).toString()) == idSparepart) {
                tblSparepart.setRowSelectionInterval(i, i);
                break;
            }
        }
    }

    private void pasangFilterListener() {
        cmbKategori.addActionListener(e -> terapkanFilter());
        cmbStatus.addActionListener(e -> terapkanFilter());
        txtCari.addActionListener(e -> terapkanFilter());
        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                terapkanFilter();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                terapkanFilter();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                terapkanFilter();
            }
        });

        getRootPane().registerKeyboardAction(
                e -> txtCari.requestFocusInWindow(),
                KeyStroke.getKeyStroke(KeyEvent.VK_F, java.awt.event.InputEvent.CTRL_DOWN_MASK),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private String getKeywordCari() {
        String teks = txtCari.getText();
        if (teks == null) {
            return "";
        }
        if (PH_CARI.equals(teks) && COLOR_PLACEHOLDER.equals(txtCari.getForeground())) {
            return "";
        }
        return teks.trim().toLowerCase(Locale.ROOT);
    }

    private void terapkanFilter() {
        DefaultTableModel model = (DefaultTableModel) tblSparepart.getModel();
        model.setRowCount(0);

        String keyword = getKeywordCari();
        Object katObj = cmbKategori.getSelectedItem();
        String kategoriDipilih = katObj == null ? SEMUA_KATEGORI : katObj.toString();
        Object statusObj = cmbStatus.getSelectedItem();
        String statusDipilih = statusObj == null ? SEMUA_STATUS : statusObj.toString();

        for (Object[] sp : daftarSparepart) {
            int id = (Integer) sp[0];
            String nama = sp[1] == null ? "" : sp[1].toString();
            String idStr = String.valueOf(id).toLowerCase(Locale.ROOT);
            String namaStr = nama.toLowerCase(Locale.ROOT);
            boolean cocokCari = keyword.isEmpty() || idStr.contains(keyword) || namaStr.contains(keyword);

            String katStr = sp[2] == null ? "" : sp[2].toString();
            boolean cocokKategori = SEMUA_KATEGORI.equalsIgnoreCase(kategoriDipilih)
                    || katStr.equalsIgnoreCase(kategoriDipilih);

            String statusStr = sp[7] == null ? "" : sp[7].toString();
            boolean cocokStatus = SEMUA_STATUS.equalsIgnoreCase(statusDipilih)
                    || statusStr.equalsIgnoreCase(statusDipilih);

            if (cocokCari && cocokKategori && cocokStatus) {
                model.addRow(new Object[] {
                        id, // 0 Kode
                        nama, // 1 Nama
                        sp[2], // 2 Kategori
                        util.formatHelper.rupiah((BigDecimal) sp[4]), // 3 Harga
                        sp[5], // 4 Stok
                        statusStr, // 5 Status
                        sp[6] // 6 Stok Min
                });
            }
        }
    }

    // Button style
    private void styleComboBox(JComboBox<?>... combos) {
        Color bg = new Color(251, 249, 244);
        Color fg = new Color(30, 28, 25);
        Color hover = new Color(233, 227, 214);
        Color garis = new Color(216, 209, 194);
        Cursor hand = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR);
        javax.swing.border.Border padding = BorderFactory.createEmptyBorder(4, 8, 4, 8);
        for (JComboBox<?> cmb : combos) {
            if (cmb == null) {
                continue;
            }
            cmb.setUI(new javax.swing.plaf.basic.BasicComboBoxUI() {
                @Override
                protected JButton createArrowButton() {
                    JButton arrow = new JButton("\u25BE");
                    arrow.setBackground(bg);
                    arrow.setForeground(fg);
                    arrow.setFocusPainted(false);
                    arrow.setOpaque(true);
                    arrow.setContentAreaFilled(true);
                    arrow.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, garis));
                    arrow.setPreferredSize(new Dimension(26, 26));
                    arrow.setCursor(hand);
                    return arrow;
                }

                @Override
                public void paintCurrentValueBackground(java.awt.Graphics g, java.awt.Rectangle bounds, boolean hasFocus) {
                    g.setColor(bg);
                    g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
                }
            });
            cmb.setBackground(bg);
            cmb.setForeground(fg);
            cmb.setOpaque(true);
            cmb.setBorder(new javax.swing.border.LineBorder(garis, 1, false));
            cmb.setCursor(hand);
            cmb.setRenderer(new javax.swing.DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(javax.swing.JList<?> list, Object value,
                        int index, boolean isSelected, boolean cellHasFocus) {
                    super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    setBorder(padding);
                    setBackground(index == -1 ? bg : (isSelected ? hover : Color.WHITE));
                    setForeground(fg);
                    return this;
                }
            });
        }
    }

    private void styleNavButton(javax.swing.JButton btn) {
        btn.setBackground(new java.awt.Color(255, 255, 255)); // latar normal
        btn.setForeground(new java.awt.Color(30, 28, 25)); // teks
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
    }

    private void styleSparepartUI() {
        btnKeluar.setBackground(new java.awt.Color(251, 249, 244));
        btnKeluar.setForeground(new java.awt.Color(163, 40, 24));
        btnKeluar.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(163, 40, 24), 1, false));
        btnKeluar.setBorderPainted(true);
        btnKeluar.setFocusPainted(false);
        btnKeluar.setOpaque(true);
        btnKeluar.setContentAreaFilled(true);
        btnKeluar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        styleComboBox(cmbKategori, cmbStatus, cmbFormKategori);

        // Styling tombol header & form
        btnTambah.setBackground(new java.awt.Color(30, 28, 25));
        btnTambah.setForeground(new java.awt.Color(243, 239, 231));
        btnTambah.setFocusPainted(false);
        btnTambah.setBorderPainted(false);
        btnTambah.setOpaque(true);
        btnTambah.setContentAreaFilled(true);

        btnTambahKategori.setBackground(new java.awt.Color(251, 249, 244));
        btnTambahKategori.setForeground(new java.awt.Color(30, 28, 25));
        btnTambahKategori.setFocusPainted(false);
        btnTambahKategori.setOpaque(true);
        btnTambahKategori.setContentAreaFilled(true);
        btnTambahKategori.setBorderPainted(true);
        btnTambahKategori.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(30, 28, 25), 1, false));

        btnSimpan.setBackground(new java.awt.Color(30, 28, 25));
        btnSimpan.setForeground(new java.awt.Color(243, 239, 231));
        btnSimpan.setFocusPainted(false);
        btnSimpan.setBorderPainted(false);
        btnSimpan.setOpaque(true);
        btnSimpan.setContentAreaFilled(true);

        btnBatal.setBackground(new java.awt.Color(251, 249, 244));
        btnBatal.setForeground(new java.awt.Color(30, 28, 25));
        btnBatal.setFocusPainted(false);
        btnBatal.setOpaque(true);
        btnBatal.setContentAreaFilled(true);
        btnBatal.setBorderPainted(true);
        btnBatal.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(30, 28, 25), 1, false));

        btnHapus.setBackground(new java.awt.Color(251, 249, 244));
        btnHapus.setForeground(new java.awt.Color(163, 40, 24));
        btnHapus.setFocusPainted(false);
        btnHapus.setOpaque(true);
        btnHapus.setContentAreaFilled(true);
        btnHapus.setBorderPainted(true);
        btnHapus.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(163, 40, 24), 1, false));

        // Padding internal input text field
        javax.swing.border.Border inputBorder = javax.swing.BorderFactory.createCompoundBorder(
                new javax.swing.border.LineBorder(new java.awt.Color(203, 213, 225), 1, true),
                javax.swing.BorderFactory.createEmptyBorder(4, 10, 4, 10));
        javax.swing.JTextField[] fields = {
                txtCari, txtKode, txtNama, txtSatuan, txtHargaJual, txtStokSaatIni, txtStokMinimum
        };
        for (javax.swing.JTextField field : fields) {
            field.setBorder(inputBorder);
        }

        // Styling tabel & scrollpane
        scrollSparepart.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(226, 232, 240), 1, true));
        scrollSparepart.getViewport().setBackground(java.awt.Color.WHITE);
        scrollSparepart.setBackground(java.awt.Color.WHITE);

        tblSparepart.setBackground(java.awt.Color.WHITE);
        tblSparepart.setForeground(new java.awt.Color(15, 23, 42));
        tblSparepart.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
        tblSparepart.setRowHeight(42);
        tblSparepart.setShowHorizontalLines(true);
        tblSparepart.setShowVerticalLines(false);
        tblSparepart.setGridColor(new java.awt.Color(241, 245, 249));
        tblSparepart.setIntercellSpacing(new java.awt.Dimension(0, 1));
        tblSparepart.setFillsViewportHeight(true);
        tblSparepart.setSelectionBackground(new java.awt.Color(219, 234, 254));
        tblSparepart.setSelectionForeground(new java.awt.Color(15, 23, 42));
        tblSparepart.setFocusable(false);

        javax.swing.table.JTableHeader header = tblSparepart.getTableHeader();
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
                    javax.swing.BorderFactory.createEmptyBorder(0, 12, 0, 12)));
            int align = javax.swing.SwingConstants.LEFT;
            if (column == 3 || column == 4) {
                align = javax.swing.SwingConstants.RIGHT;
            } else if (column == 5 || column == 6) {
                align = javax.swing.SwingConstants.CENTER;
            }
            lbl.setHorizontalAlignment(align);
            return lbl;
        });

        javax.swing.table.TableColumnModel cols = tblSparepart.getColumnModel();
        cols.getColumn(0).setPreferredWidth(70);
        cols.getColumn(0).setMaxWidth(90);
        cols.getColumn(1).setPreferredWidth(180);
        cols.getColumn(2).setPreferredWidth(105);
        cols.getColumn(3).setPreferredWidth(105);
        cols.getColumn(3).setMinWidth(90);
        cols.getColumn(4).setPreferredWidth(55);
        cols.getColumn(4).setMaxWidth(75);
        cols.getColumn(5).setPreferredWidth(95);
        cols.getColumn(5).setMaxWidth(115);
        cols.getColumn(6).setPreferredWidth(65);
        cols.getColumn(6).setMaxWidth(80);

        cols.getColumn(0)
                .setCellRenderer(createTextRenderer(javax.swing.SwingConstants.LEFT, new java.awt.Color(51, 65, 85)));
        cols.getColumn(1)
                .setCellRenderer(createTextRenderer(javax.swing.SwingConstants.LEFT, new java.awt.Color(15, 23, 42)));
        cols.getColumn(2)
                .setCellRenderer(createTextRenderer(javax.swing.SwingConstants.LEFT, new java.awt.Color(71, 85, 105)));
        cols.getColumn(3)
                .setCellRenderer(createTextRenderer(javax.swing.SwingConstants.RIGHT, new java.awt.Color(15, 23, 42)));
        cols.getColumn(4)
                .setCellRenderer(createTextRenderer(javax.swing.SwingConstants.RIGHT, new java.awt.Color(15, 23, 42)));
        cols.getColumn(5).setCellRenderer(createStatusBadgeRenderer());
        cols.getColumn(6).setCellRenderer(
                createTextRenderer(javax.swing.SwingConstants.CENTER, new java.awt.Color(37, 99, 235)));

        // Setup placeholder teks input
        setupPlaceholder(txtCari, PH_CARI);
        setupPlaceholder(txtNama, PH_NAMA);
        setupPlaceholder(txtSatuan, PH_SATUAN);
        setupPlaceholder(txtHargaJual, PH_HARGA);
        setupPlaceholder(txtStokMinimum, PH_STOK_MIN);
    }

    private void setupPlaceholder(javax.swing.JTextField field, String placeholder) {
        field.setForeground(COLOR_PLACEHOLDER);
        field.setText(placeholder);
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (field.getText().equals(placeholder) && field.getForeground().equals(COLOR_PLACEHOLDER)) {
                    field.setForeground(COLOR_TEXT);
                    field.setText("");
                }
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent evt) {
                if (field.getText().trim().isEmpty()) {
                    field.setForeground(COLOR_PLACEHOLDER);
                    field.setText(placeholder);
                }
            }
        });
    }

    private javax.swing.table.TableCellRenderer createTextRenderer(int alignment, java.awt.Color color) {
        return (table, value, isSelected, hasFocus, row, column) -> {
            javax.swing.JLabel lbl = new javax.swing.JLabel(value == null ? "" : value.toString());
            lbl.setOpaque(true);
            lbl.setBackground(isSelected ? table.getSelectionBackground() : java.awt.Color.WHITE);
            lbl.setForeground(color);
            lbl.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
            lbl.setHorizontalAlignment(alignment);
            lbl.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 12, 0, 12));
            return lbl;
        };
    }

    private javax.swing.table.TableCellRenderer createStatusBadgeRenderer() {
        return (table, value, isSelected, hasFocus, row, column) -> {
            String status = value == null ? "" : value.toString();

            javax.swing.JPanel wrapper = new javax.swing.JPanel(new java.awt.GridBagLayout());
            wrapper.setOpaque(true);
            wrapper.setBackground(isSelected ? table.getSelectionBackground() : java.awt.Color.WHITE);

            javax.swing.JLabel badge = new javax.swing.JLabel(status);
            badge.setOpaque(true);
            badge.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 11));
            badge.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
            badge.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 10, 3, 10));

            if ("Aman".equalsIgnoreCase(status)) {
                badge.setBackground(new java.awt.Color(220, 252, 231));
                badge.setForeground(new java.awt.Color(21, 128, 61));
            } else if ("Habis".equalsIgnoreCase(status)) {
                badge.setBackground(new java.awt.Color(254, 226, 226));
                badge.setForeground(new java.awt.Color(220, 38, 38));
            } else {
                badge.setBackground(new java.awt.Color(254, 243, 199));
                badge.setForeground(new java.awt.Color(180, 83, 9));
            }

            wrapper.add(badge);
            return wrapper;
        };
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated
    // Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        sideBar = new javax.swing.JPanel();
        lblJudul = new javax.swing.JLabel();
        btnNavDashboard = new javax.swing.JButton();
        lblMenu = new javax.swing.JLabel();
        lblSubJudul = new javax.swing.JLabel();
        lblData = new javax.swing.JLabel();
        btnNavSparepart = new javax.swing.JButton();
        btnNavStok = new javax.swing.JButton();
        btnNavLayanan = new javax.swing.JButton();
        btnNavLaporan = new javax.swing.JButton();
        lblAdmin = new javax.swing.JLabel();
        btnNavMekanik = new javax.swing.JButton();
        btnNavKasir = new javax.swing.JButton();
        btnKeluar = new javax.swing.JButton();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        panelKonten = new javax.swing.JPanel();
        panelHeader = new javax.swing.JPanel();
        lblHeaderTitle = new javax.swing.JLabel();
        lblHeaderSubtitle = new javax.swing.JLabel();
        btnTambah = new javax.swing.JButton();
        btnTambahKategori = new javax.swing.JButton();
        panelBody = new javax.swing.JPanel();
        panelTabel = new javax.swing.JPanel();
        txtCari = new javax.swing.JTextField();
        cmbKategori = new javax.swing.JComboBox<>();
        cmbStatus = new javax.swing.JComboBox<>();
        scrollSparepart = new javax.swing.JScrollPane();
        tblSparepart = new javax.swing.JTable();
        panelForm = new javax.swing.JPanel();
        lblFormTitle = new javax.swing.JLabel();
        lblKode = new javax.swing.JLabel();
        txtKode = new javax.swing.JTextField();
        lblNama = new javax.swing.JLabel();
        txtNama = new javax.swing.JTextField();
        lblKategori = new javax.swing.JLabel();
        cmbFormKategori = new javax.swing.JComboBox<>();
        lblSatuan = new javax.swing.JLabel();
        txtSatuan = new javax.swing.JTextField();
        lblHargaJual = new javax.swing.JLabel();
        txtHargaJual = new javax.swing.JTextField();
        lblStokSaatIni = new javax.swing.JLabel();
        txtStokSaatIni = new javax.swing.JTextField();
        lblHintStok = new javax.swing.JLabel();
        lblStokMinimum = new javax.swing.JLabel();
        txtStokMinimum = new javax.swing.JTextField();
        lblHintMin = new javax.swing.JLabel();
        btnHapus = new javax.swing.JButton();
        btnBatal = new javax.swing.JButton();
        btnSimpan = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        sideBar.setBackground(new java.awt.Color(255, 255, 255));
        sideBar.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(51, 51, 51)));
        sideBar.setPreferredSize(new java.awt.Dimension(310, 681));

        lblJudul.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblJudul.setText("SITRANS");

        btnNavDashboard.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnNavDashboard.setText("Dashboard");
        btnNavDashboard.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavDashboard.addActionListener(this::btnNavDashboardActionPerformed);

        lblMenu.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        lblMenu.setText("Menu");

        lblSubJudul.setText("Sistem Informasi  Transaksi");

        lblData.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        lblData.setText("Data");

        btnNavSparepart.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnNavSparepart.setText("Sparepart");
        btnNavSparepart.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);

        btnNavStok.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnNavStok.setText("Stok Masuk");
        btnNavStok.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavStok.addActionListener(this::btnNavStokActionPerformed);

        btnNavLayanan.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnNavLayanan.setText("Layanan");
        btnNavLayanan.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavLayanan.addActionListener(this::btnNavLayananActionPerformed);

        btnNavLaporan.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnNavLaporan.setText("Laporan");
        btnNavLaporan.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavLaporan.addActionListener(this::btnNavLaporanActionPerformed);

        lblAdmin.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        lblAdmin.setText("Admin");

        btnNavMekanik.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnNavMekanik.setText("Mekanik");
        btnNavMekanik.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavMekanik.addActionListener(this::btnNavMekanikActionPerformed);

        btnNavKasir.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnNavKasir.setText("Akun Kasir");
        btnNavKasir.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavKasir.addActionListener(this::btnNavKasirActionPerformed);

        btnKeluar.setBackground(new java.awt.Color(255, 51, 51));
        btnKeluar.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnKeluar.setText("Keluar");
        btnKeluar.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jLabel6.setText("@Owner");

        jLabel7.setText("Owner");

        javax.swing.GroupLayout sideBarLayout = new javax.swing.GroupLayout(sideBar);
        sideBar.setLayout(sideBarLayout);
        sideBarLayout.setHorizontalGroup(
                sideBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(sideBarLayout.createSequentialGroup()
                                .addGroup(sideBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(sideBarLayout.createSequentialGroup()
                                                .addGap(82, 82, 82)
                                                .addComponent(lblJudul))
                                        .addGroup(sideBarLayout.createSequentialGroup()
                                                .addGap(82, 82, 82)
                                                .addComponent(lblSubJudul))
                                        .addGroup(sideBarLayout.createSequentialGroup()
                                                .addGap(15, 15, 15)
                                                .addGroup(sideBarLayout
                                                        .createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                        .addComponent(btnNavDashboard,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE, 279,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                                        .addComponent(lblMenu)
                                                        .addComponent(lblData)
                                                        .addComponent(btnNavSparepart,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE, 279,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                                        .addComponent(btnNavStok,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE, 279,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                                        .addComponent(btnNavLayanan,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE, 279,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                                        .addComponent(btnNavLaporan,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE, 279,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                                        .addComponent(lblAdmin)
                                                        .addComponent(btnNavMekanik,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE, 279,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                                        .addComponent(btnNavKasir,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE, 279,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                                        .addComponent(btnKeluar, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                                279, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                        .addComponent(jLabel6)
                                                        .addComponent(jLabel7))))
                                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)));
        sideBarLayout.setVerticalGroup(
                sideBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(sideBarLayout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(lblJudul)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lblSubJudul)
                                .addGap(24, 24, 24)
                                .addComponent(lblMenu)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnNavDashboard, javax.swing.GroupLayout.PREFERRED_SIZE, 32,
                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(lblData)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnNavSparepart, javax.swing.GroupLayout.PREFERRED_SIZE, 32,
                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnNavStok, javax.swing.GroupLayout.PREFERRED_SIZE, 32,
                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnNavLayanan, javax.swing.GroupLayout.PREFERRED_SIZE, 32,
                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnNavMekanik, javax.swing.GroupLayout.PREFERRED_SIZE, 32,
                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(12, 12, 12)
                                .addComponent(lblAdmin)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnNavLaporan, javax.swing.GroupLayout.PREFERRED_SIZE, 32,
                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnNavKasir, javax.swing.GroupLayout.PREFERRED_SIZE, 32,
                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 76,
                                        Short.MAX_VALUE)
                                .addComponent(jLabel6)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel7)
                                .addGap(18, 18, 18)
                                .addComponent(btnKeluar, javax.swing.GroupLayout.PREFERRED_SIZE, 32,
                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(21, 21, 21)));

        getContentPane().add(sideBar, java.awt.BorderLayout.WEST);

        panelKonten.setBackground(new java.awt.Color(255, 255, 255));

        panelHeader.setBackground(new java.awt.Color(255, 255, 255));

        lblHeaderTitle.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblHeaderTitle.setForeground(new java.awt.Color(15, 23, 42));
        lblHeaderTitle.setText("Kelola Sparepart");

        lblHeaderSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblHeaderSubtitle.setForeground(new java.awt.Color(100, 116, 139));
        lblHeaderSubtitle.setText("Data barang, harga jual, dan batas stok minimum");

        btnTambah.setBackground(new java.awt.Color(37, 99, 235));
        btnTambah.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnTambah.setForeground(new java.awt.Color(255, 255, 255));
        btnTambah.setText("+ Tambah Sparepart");

        btnTambahKategori.setBackground(new java.awt.Color(255, 255, 255));
        btnTambahKategori.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnTambahKategori.setForeground(new java.awt.Color(37, 99, 235));
        btnTambahKategori.setText("+ Tambah Kategori");
        btnTambahKategori.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(37, 99, 235), 1, true));
        btnTambahKategori.setBorderPainted(true);
        btnTambahKategori.setFocusPainted(false);

        javax.swing.GroupLayout panelHeaderLayout = new javax.swing.GroupLayout(panelHeader);
        panelHeader.setLayout(panelHeaderLayout);
        panelHeaderLayout.setHorizontalGroup(
                panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(panelHeaderLayout.createSequentialGroup()
                                .addGroup(
                                        panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                .addComponent(lblHeaderTitle)
                                                .addComponent(lblHeaderSubtitle))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED,
                                        javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(btnTambahKategori, javax.swing.GroupLayout.PREFERRED_SIZE, 155,
                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnTambah, javax.swing.GroupLayout.PREFERRED_SIZE, 185,
                                        javax.swing.GroupLayout.PREFERRED_SIZE)));
        panelHeaderLayout.setVerticalGroup(
                panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(panelHeaderLayout.createSequentialGroup()
                                .addGroup(panelHeaderLayout
                                        .createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(panelHeaderLayout.createSequentialGroup()
                                                .addComponent(lblHeaderTitle)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                .addComponent(lblHeaderSubtitle))
                                        .addGroup(panelHeaderLayout.createSequentialGroup()
                                                .addGap(8, 8, 8)
                                                .addGroup(panelHeaderLayout
                                                        .createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                        .addComponent(btnTambahKategori,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE, 38,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                                        .addComponent(btnTambah, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                                38, javax.swing.GroupLayout.PREFERRED_SIZE))))
                                .addGap(0, 0, Short.MAX_VALUE)));

        panelBody.setBackground(new java.awt.Color(255, 255, 255));

        panelTabel.setBackground(new java.awt.Color(255, 255, 255));
        panelTabel.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(203, 213, 225), 1, true));

        txtCari.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtCari.setForeground(new java.awt.Color(148, 163, 184));
        txtCari.setText("Cari nama atau kode... (Ctrl+F)");

        cmbKategori.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cmbKategori.setModel(new javax.swing.DefaultComboBoxModel<>(
                new String[] { "Semua kategori", "Pelumasan", "Filter", "Pengereman", "Kelistrikan", "Transmisi" }));

        cmbStatus.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cmbStatus.setModel(
                new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua status", "Aman", "Menipis", "Habis" }));

        tblSparepart.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][] {

                },
                new String[] {
                        "Kode", "Nama", "Kategori", "Harga", "Stok", "Status", "Stok Minimum"
                }) {
            boolean[] canEdit = new boolean[] {
                    false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit[columnIndex];
            }
        });
        tblSparepart.setRowHeight(42);
        tblSparepart.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblSparepartMouseClicked(evt);
            }
        });
        scrollSparepart.setViewportView(tblSparepart);

        javax.swing.GroupLayout panelTabelLayout = new javax.swing.GroupLayout(panelTabel);
        panelTabel.setLayout(panelTabelLayout);
        panelTabelLayout.setHorizontalGroup(
                panelTabelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(panelTabelLayout.createSequentialGroup()
                                .addGap(16, 16, 16)
                                .addGroup(panelTabelLayout
                                        .createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(scrollSparepart, javax.swing.GroupLayout.PREFERRED_SIZE, 0,
                                                Short.MAX_VALUE)
                                        .addGroup(panelTabelLayout.createSequentialGroup()
                                                .addComponent(txtCari, javax.swing.GroupLayout.DEFAULT_SIZE, 241,
                                                        Short.MAX_VALUE)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                                .addComponent(cmbKategori, javax.swing.GroupLayout.PREFERRED_SIZE, 145,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                                .addComponent(cmbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 135,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGap(16, 16, 16)));
        panelTabelLayout.setVerticalGroup(
                panelTabelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(panelTabelLayout.createSequentialGroup()
                                .addGap(16, 16, 16)
                                .addGroup(
                                        panelTabelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                                .addComponent(txtCari, javax.swing.GroupLayout.PREFERRED_SIZE, 36,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addComponent(cmbKategori, javax.swing.GroupLayout.PREFERRED_SIZE, 36,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addComponent(cmbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 36,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(14, 14, 14)
                                .addComponent(scrollSparepart, javax.swing.GroupLayout.PREFERRED_SIZE, 294,
                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)));

        panelForm.setBackground(new java.awt.Color(255, 255, 255));
        panelForm.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(203, 213, 225), 1, true));
        panelForm.setPreferredSize(new java.awt.Dimension(345, 540));

        lblFormTitle.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblFormTitle.setForeground(new java.awt.Color(15, 23, 42));
        lblFormTitle.setText("Ubah Sparepart");

        lblKode.setForeground(new java.awt.Color(71, 85, 105));
        lblKode.setText("Kode");

        txtKode.setEditable(false);
        txtKode.setBackground(new java.awt.Color(241, 245, 249));
        txtKode.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtKode.setForeground(new java.awt.Color(148, 163, 184));
        txtKode.setText("Kode otomatis");

        lblNama.setForeground(new java.awt.Color(71, 85, 105));
        lblNama.setText("Nama sparepart *");

        txtNama.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtNama.setForeground(new java.awt.Color(148, 163, 184));
        txtNama.setText("Contoh: Kampas Rem Depan");

        lblKategori.setForeground(new java.awt.Color(71, 85, 105));
        lblKategori.setText("Kategori *");

        cmbFormKategori.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cmbFormKategori.setModel(new javax.swing.DefaultComboBoxModel<>(
                new String[] { "Pilih kategori", "Pelumasan", "Filter", "Pengereman", "Kelistrikan", "Transmisi" }));
        cmbFormKategori.addActionListener(this::cmbFormKategoriActionPerformed);

        lblSatuan.setForeground(new java.awt.Color(71, 85, 105));
        lblSatuan.setText("Satuan");

        txtSatuan.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtSatuan.setForeground(new java.awt.Color(148, 163, 184));
        txtSatuan.setText("Contoh: pcs");

        lblHargaJual.setForeground(new java.awt.Color(71, 85, 105));
        lblHargaJual.setText("Harga jual *");

        txtHargaJual.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtHargaJual.setForeground(new java.awt.Color(148, 163, 184));
        txtHargaJual.setText("0");

        lblStokSaatIni.setForeground(new java.awt.Color(71, 85, 105));
        lblStokSaatIni.setText("Stok saat ini");

        txtStokSaatIni.setEditable(false);
        txtStokSaatIni.setBackground(new java.awt.Color(241, 245, 249));
        txtStokSaatIni.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtStokSaatIni.setForeground(new java.awt.Color(148, 163, 184));
        txtStokSaatIni.setText("0");

        lblHintStok.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        lblHintStok.setForeground(new java.awt.Color(100, 116, 139));
        lblHintStok.setText("<html>Tidak diubah di sini. Tambah stok lewat menu Stok Masuk<br>agar tercatat.</html>");

        lblStokMinimum.setForeground(new java.awt.Color(71, 85, 105));
        lblStokMinimum.setText("Stok minimum");

        txtStokMinimum.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtStokMinimum.setForeground(new java.awt.Color(148, 163, 184));
        txtStokMinimum.setText("0");

        lblHintMin.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        lblHintMin.setForeground(new java.awt.Color(100, 116, 139));
        lblHintMin.setText("Peringatan \"Menipis\" muncul bila stok ≤ nilai ini.");

        btnHapus.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnHapus.setForeground(new java.awt.Color(220, 38, 38));
        btnHapus.setText("Hapus");

        btnBatal.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnBatal.setForeground(new java.awt.Color(51, 65, 85));
        btnBatal.setText("Batal");

        btnSimpan.setBackground(new java.awt.Color(37, 99, 235));
        btnSimpan.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnSimpan.setForeground(new java.awt.Color(255, 255, 255));
        btnSimpan.setText("Simpan");

        javax.swing.GroupLayout panelFormLayout = new javax.swing.GroupLayout(panelForm);
        panelForm.setLayout(panelFormLayout);
        panelFormLayout.setHorizontalGroup(
                panelFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(panelFormLayout.createSequentialGroup()
                                .addGap(16, 16, 16)
                                .addGroup(panelFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(txtKode)
                                        .addComponent(txtNama)
                                        .addComponent(cmbFormKategori, 0, javax.swing.GroupLayout.DEFAULT_SIZE,
                                                Short.MAX_VALUE)
                                        .addComponent(txtStokSaatIni)
                                        .addComponent(txtStokMinimum)
                                        .addComponent(lblHintStok)
                                        .addComponent(lblHintMin, javax.swing.GroupLayout.DEFAULT_SIZE, 311,
                                                Short.MAX_VALUE)
                                        .addGroup(panelFormLayout.createSequentialGroup()
                                                .addGroup(panelFormLayout
                                                        .createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                        .addComponent(lblSatuan)
                                                        .addComponent(txtSatuan, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                                148, javax.swing.GroupLayout.PREFERRED_SIZE))
                                                .addGap(12, 12, 12)
                                                .addGroup(panelFormLayout
                                                        .createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                        .addComponent(lblHargaJual)
                                                        .addComponent(txtHargaJual)))
                                        .addGroup(panelFormLayout.createSequentialGroup()
                                                .addGroup(panelFormLayout
                                                        .createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                        .addComponent(lblFormTitle)
                                                        .addComponent(lblKode)
                                                        .addComponent(lblNama)
                                                        .addComponent(lblKategori)
                                                        .addComponent(lblStokSaatIni)
                                                        .addComponent(lblStokMinimum))
                                                .addGap(0, 0, Short.MAX_VALUE))
                                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING,
                                                panelFormLayout.createSequentialGroup()
                                                        .addGap(0, 0, Short.MAX_VALUE)
                                                        .addComponent(btnHapus, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                                78, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                        .addGap(8, 8, 8)
                                                        .addComponent(btnBatal, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                                72, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                        .addGap(8, 8, 8)
                                                        .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                                82, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGap(16, 16, 16)));
        panelFormLayout.setVerticalGroup(
                panelFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(panelFormLayout.createSequentialGroup()
                                .addGap(16, 16, 16)
                                .addComponent(lblFormTitle)
                                .addGap(14, 14, 14)
                                .addComponent(lblKode)
                                .addGap(4, 4, 4)
                                .addComponent(txtKode, javax.swing.GroupLayout.PREFERRED_SIZE, 34,
                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(10, 10, 10)
                                .addComponent(lblNama)
                                .addGap(4, 4, 4)
                                .addComponent(txtNama, javax.swing.GroupLayout.PREFERRED_SIZE, 34,
                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(10, 10, 10)
                                .addComponent(lblKategori)
                                .addGap(4, 4, 4)
                                .addComponent(cmbFormKategori, javax.swing.GroupLayout.PREFERRED_SIZE, 34,
                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(10, 10, 10)
                                .addGroup(
                                        panelFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                                .addComponent(lblSatuan)
                                                .addComponent(lblHargaJual))
                                .addGap(4, 4, 4)
                                .addGroup(
                                        panelFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                                .addComponent(txtSatuan, javax.swing.GroupLayout.PREFERRED_SIZE, 34,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addComponent(txtHargaJual, javax.swing.GroupLayout.PREFERRED_SIZE, 34,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(10, 10, 10)
                                .addComponent(lblStokSaatIni)
                                .addGap(4, 4, 4)
                                .addComponent(txtStokSaatIni, javax.swing.GroupLayout.PREFERRED_SIZE, 34,
                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(4, 4, 4)
                                .addComponent(lblHintStok, javax.swing.GroupLayout.PREFERRED_SIZE,
                                        javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(10, 10, 10)
                                .addComponent(lblStokMinimum)
                                .addGap(4, 4, 4)
                                .addComponent(txtStokMinimum, javax.swing.GroupLayout.PREFERRED_SIZE, 34,
                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(4, 4, 4)
                                .addComponent(lblHintMin)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 34,
                                        Short.MAX_VALUE)
                                .addGroup(
                                        panelFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                                .addComponent(btnHapus, javax.swing.GroupLayout.PREFERRED_SIZE, 34,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addComponent(btnBatal, javax.swing.GroupLayout.PREFERRED_SIZE, 34,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 34,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(16, 16, 16)));

        javax.swing.GroupLayout panelBodyLayout = new javax.swing.GroupLayout(panelBody);
        panelBody.setLayout(panelBodyLayout);
        panelBodyLayout.setHorizontalGroup(
                panelBodyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(panelBodyLayout.createSequentialGroup()
                                .addComponent(panelTabel, javax.swing.GroupLayout.DEFAULT_SIZE,
                                        javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGap(16, 16, 16)
                                .addComponent(panelForm, javax.swing.GroupLayout.PREFERRED_SIZE,
                                        javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)));
        panelBodyLayout.setVerticalGroup(
                panelBodyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(panelTabel, javax.swing.GroupLayout.DEFAULT_SIZE,
                                javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(panelForm, javax.swing.GroupLayout.DEFAULT_SIZE, 565, Short.MAX_VALUE));

        javax.swing.GroupLayout panelKontenLayout = new javax.swing.GroupLayout(panelKonten);
        panelKonten.setLayout(panelKontenLayout);
        panelKontenLayout.setHorizontalGroup(
                panelKontenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(panelKontenLayout.createSequentialGroup()
                                .addGap(20, 20, 20)
                                .addGroup(
                                        panelKontenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                .addComponent(panelHeader, javax.swing.GroupLayout.DEFAULT_SIZE,
                                                        javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                .addComponent(panelBody, javax.swing.GroupLayout.DEFAULT_SIZE,
                                                        javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addGap(20, 20, 20)));
        panelKontenLayout.setVerticalGroup(
                panelKontenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(panelKontenLayout.createSequentialGroup()
                                .addGap(20, 20, 20)
                                .addComponent(panelHeader, javax.swing.GroupLayout.PREFERRED_SIZE,
                                        javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(panelBody, javax.swing.GroupLayout.DEFAULT_SIZE,
                                        javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGap(20, 20, 20)));

        getContentPane().add(panelKonten, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // GEN-FIRST:event_tblSparepartMouseClicked
    private void tblSparepartMouseClicked(java.awt.event.MouseEvent evt) {
        int baris = tblSparepart.getSelectedRow();
        if (baris == -1)
            return; // tidak ada baris terpilih

        int idBaris = Integer.parseInt(tblSparepart.getValueAt(baris, 0).toString());
        Object[] barisData = cariBarisById(idBaris);
        if (barisData != null) {
            isiFormDariBaris(barisData);
        }
    }
    // GEN-LAST:event_tblSparepartMouseClicked

    private void btnNavDashboardActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_btnNavDashboardActionPerformed

    }// GEN-LAST:event_btnNavDashboardActionPerformed

    private void btnNavStokActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_btnNavStokActionPerformed

    }// GEN-LAST:event_btnNavStokActionPerformed

    private void btnNavLayananActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_btnNavLayananActionPerformed

    }// GEN-LAST:event_btnNavLayananActionPerformed

    private void btnNavMekanikActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_btnNavMekanikActionPerformed

    }// GEN-LAST:event_btnNavMekanikActionPerformed

    private void btnNavLaporanActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_btnNavLaporanActionPerformed

    }// GEN-LAST:event_btnNavLaporanActionPerformed

    private void btnNavKasirActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_btnNavKasirActionPerformed

    }// GEN-LAST:event_btnNavKasirActionPerformed

    private void cmbFormKategoriActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_cmbFormKategoriActionPerformed

    }// GEN-LAST:event_cmbFormKategoriActionPerformed

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new sparepartForm().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBatal;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnKeluar;
    private javax.swing.JButton btnNavDashboard;
    private javax.swing.JButton btnNavKasir;
    private javax.swing.JButton btnNavLaporan;
    private javax.swing.JButton btnNavLayanan;
    private javax.swing.JButton btnNavMekanik;
    private javax.swing.JButton btnNavSparepart;
    private javax.swing.JButton btnNavStok;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JButton btnTambah;
    private javax.swing.JButton btnTambahKategori;
    private javax.swing.JComboBox<String> cmbFormKategori;
    private javax.swing.JComboBox<String> cmbKategori;
    private javax.swing.JComboBox<String> cmbStatus;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel lblAdmin;
    private javax.swing.JLabel lblData;
    private javax.swing.JLabel lblFormTitle;
    private javax.swing.JLabel lblHargaJual;
    private javax.swing.JLabel lblHeaderSubtitle;
    private javax.swing.JLabel lblHeaderTitle;
    private javax.swing.JLabel lblHintMin;
    private javax.swing.JLabel lblHintStok;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblKategori;
    private javax.swing.JLabel lblKode;
    private javax.swing.JLabel lblMenu;
    private javax.swing.JLabel lblNama;
    private javax.swing.JLabel lblSatuan;
    private javax.swing.JLabel lblStokMinimum;
    private javax.swing.JLabel lblStokSaatIni;
    private javax.swing.JLabel lblSubJudul;
    private javax.swing.JPanel panelBody;
    private javax.swing.JPanel panelForm;
    private javax.swing.JPanel panelHeader;
    private javax.swing.JPanel panelKonten;
    private javax.swing.JPanel panelTabel;
    private javax.swing.JScrollPane scrollSparepart;
    private javax.swing.JPanel sideBar;
    private javax.swing.JTable tblSparepart;
    private javax.swing.JTextField txtCari;
    private javax.swing.JTextField txtHargaJual;
    private javax.swing.JTextField txtKode;
    private javax.swing.JTextField txtNama;
    private javax.swing.JTextField txtSatuan;
    private javax.swing.JTextField txtStokMinimum;
    private javax.swing.JTextField txtStokSaatIni;
    // End of variables declaration//GEN-END:variables
}
