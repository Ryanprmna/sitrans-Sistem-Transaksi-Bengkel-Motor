package view.admin;

import dao.mekanikDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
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
import model.mekanik;

public class mekanikForm extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(mekanikForm.class.getName());
    private static final String PH_CARI = "Cari nama mekanik...";
    private static final String PH_KODE = "Kode otomatis";
    private static final String PH_NAMA = "Contoh: Nama Mekanik";
    private static final Color COLOR_PLACEHOLDER = new Color(148, 163, 184);
    private static final Color COLOR_TEXT = new Color(15, 23, 42);

    private List<mekanik> daftarMekanik = Collections.emptyList();
    private mekanik mekanikTerpilih;

    public mekanikForm() {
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
        util.sidebarHelper.setMenuAktif(btnNavMekanik, navButtons);
        styleMekanikUI();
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

    private void styleMekanikUI() {
        btnKeluar.setBackground(new java.awt.Color(251, 249, 244));
        btnKeluar.setForeground(new java.awt.Color(163, 40, 24));
        btnKeluar.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(163, 40, 24), 1, false));
        btnKeluar.setBorderPainted(true);
        btnKeluar.setFocusPainted(false);
        btnKeluar.setOpaque(true);
        btnKeluar.setContentAreaFilled(true);

        Cursor handCursor = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR);
        btnKeluar.setCursor(handCursor);
        btnTambah.setBackground(new java.awt.Color(30, 28, 25));
        btnTambah.setForeground(new java.awt.Color(243, 239, 231));
        btnTambah.setFocusPainted(false);
        btnTambah.setBorderPainted(false);
        btnTambah.setOpaque(true);
        btnTambah.setContentAreaFilled(true);
        btnTambah.setCursor(handCursor);

        btnCari.setBackground(new java.awt.Color(251, 249, 244));
        btnCari.setForeground(new java.awt.Color(30, 28, 25));
        btnCari.setFocusPainted(false);
        btnCari.setOpaque(true);
        btnCari.setContentAreaFilled(true);
        btnCari.setBorderPainted(true);
        btnCari.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(30, 28, 25), 1, false));
        btnCari.setCursor(handCursor);

        btnHapus.setBackground(new java.awt.Color(251, 249, 244));
        btnHapus.setForeground(new java.awt.Color(163, 40, 24));
        btnHapus.setFocusPainted(false);
        btnHapus.setOpaque(true);
        btnHapus.setContentAreaFilled(true);
        btnHapus.setBorderPainted(true);
        btnHapus.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(163, 40, 24), 1, false));
        btnHapus.setCursor(handCursor);

        btnSimpan.setBackground(new java.awt.Color(30, 28, 25));
        btnSimpan.setForeground(new java.awt.Color(243, 239, 231));
        btnSimpan.setFocusPainted(false);
        btnSimpan.setBorderPainted(false);
        btnSimpan.setOpaque(true);
        btnSimpan.setContentAreaFilled(true);
        btnSimpan.setCursor(handCursor);

        chkAktif.setFocusPainted(false);

        // Field No. HP & Status tidak ada di tabel mekanik database
        lblNoHp.setVisible(false);
        txtNoHp.setVisible(false);
        chkAktif.setVisible(false);
        lblHintStatus.setVisible(false);

        javax.swing.border.Border inputBorder = javax.swing.BorderFactory.createCompoundBorder(
            new javax.swing.border.LineBorder(new java.awt.Color(203, 213, 225), 1, true),
            javax.swing.BorderFactory.createEmptyBorder(4, 10, 4, 10)
        );
        javax.swing.JTextField[] fields = {
            txtCari, txtKode, txtNama, txtNoHp
        };
        for (javax.swing.JTextField field : fields) {
            field.setBorder(inputBorder);
        }

        scrollMekanik.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(226, 232, 240), 1, true));
        scrollMekanik.getViewport().setBackground(java.awt.Color.WHITE);
        scrollMekanik.setBackground(java.awt.Color.WHITE);

        tblMekanik.setModel(new DefaultTableModel(
            new Object[][]{},
            new String[]{"Kode", "Nama mekanik", ""}
        ) {
            @Override
            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return false;
            }
        });

        tblMekanik.setBackground(java.awt.Color.WHITE);
        tblMekanik.setForeground(new java.awt.Color(15, 23, 42));
        tblMekanik.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
        tblMekanik.setRowHeight(42);
        tblMekanik.setShowHorizontalLines(true);
        tblMekanik.setShowVerticalLines(false);
        tblMekanik.setGridColor(new java.awt.Color(241, 245, 249));
        tblMekanik.setIntercellSpacing(new java.awt.Dimension(0, 1));
        tblMekanik.setFillsViewportHeight(true);
        tblMekanik.setSelectionBackground(new java.awt.Color(219, 234, 254));
        tblMekanik.setSelectionForeground(new java.awt.Color(15, 23, 42));
        tblMekanik.setFocusable(false);

        javax.swing.table.JTableHeader header = tblMekanik.getTableHeader();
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
            lbl.setHorizontalAlignment(column == 2 ? javax.swing.SwingConstants.CENTER : javax.swing.SwingConstants.LEFT);
            return lbl;
        });

        javax.swing.table.TableColumnModel cols = tblMekanik.getColumnModel();
        cols.getColumn(0).setPreferredWidth(95);
        cols.getColumn(0).setMaxWidth(115);
        cols.getColumn(1).setPreferredWidth(340);
        cols.getColumn(2).setPreferredWidth(70);
        cols.getColumn(2).setMaxWidth(85);

        cols.getColumn(0).setCellRenderer(createTextRenderer(javax.swing.SwingConstants.LEFT, new java.awt.Color(51, 65, 85)));
        cols.getColumn(1).setCellRenderer(createTextRenderer(javax.swing.SwingConstants.LEFT, new java.awt.Color(15, 23, 42)));
        cols.getColumn(2).setCellRenderer(createTextRenderer(javax.swing.SwingConstants.CENTER, new java.awt.Color(37, 99, 235)));

        setupPlaceholder(txtCari, PH_CARI);
        setupPlaceholder(txtNama, PH_NAMA);
        setupPlaceholder(txtNoHp, "Contoh: 0812-xxxx-xxxx");
    }

    private void pasangListener() {
        tblMekanik.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evt) {
                int baris = tblMekanik.getSelectedRow();
                if (baris == -1) {
                    return;
                }
                int idTerpilih = Integer.parseInt(tblMekanik.getValueAt(baris, 0).toString());
                for (mekanik m : daftarMekanik) {
                    if (m.getIdMekanik() == idTerpilih) {
                        isiFormDariMekanik(m);
                        return;
                    }
                }
            }
        });

        btnCari.addActionListener(e -> terapkanFilter());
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

        btnTambah.addActionListener(e -> tampilkanDialogTambah());
        btnSimpan.addActionListener(e -> simpanPerubahan());
        btnHapus.addActionListener(e -> hapusMekanik());

        getRootPane().registerKeyboardAction(
                e -> txtCari.requestFocusInWindow(),
                KeyStroke.getKeyStroke(KeyEvent.VK_F, java.awt.event.InputEvent.CTRL_DOWN_MASK),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private void tampilData() {
        try {
            daftarMekanik = new mekanikDAO().getAll();
            terapkanFilter();
        } catch (SQLException e) {
            daftarMekanik = Collections.emptyList();
            ((DefaultTableModel) tblMekanik.getModel()).setRowCount(0);
            lblInfoTabel.setText("0 mekanik · Mekanik tidak memakai aplikasi, hanya dipilih pada transaksi");
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Gagal memuat data mekanik: " + e.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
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

    private void terapkanFilter() {
        DefaultTableModel model = (DefaultTableModel) tblMekanik.getModel();
        model.setRowCount(0);

        String keyword = getFieldValue(txtCari, PH_CARI).toLowerCase(Locale.ROOT);
        for (mekanik m : daftarMekanik) {
            String idStr = String.valueOf(m.getIdMekanik()).toLowerCase(Locale.ROOT);
            String namaStr = m.getNamaMekanik() == null ? "" : m.getNamaMekanik().toLowerCase(Locale.ROOT);
            if (keyword.isEmpty() || idStr.contains(keyword) || namaStr.contains(keyword)) {
                model.addRow(new Object[]{
                    m.getIdMekanik(),
                    m.getNamaMekanik(),
                    "Ubah"
                });
            }
        }
        lblInfoTabel.setText(model.getRowCount() + " mekanik · Mekanik tidak memakai aplikasi, hanya dipilih pada transaksi");
    }

    private void isiFormDariMekanik(mekanik m) {
        mekanikTerpilih = m;
        txtKode.setForeground(COLOR_TEXT);
        txtKode.setText(String.valueOf(m.getIdMekanik()));

        txtNama.setForeground(COLOR_TEXT);
        txtNama.setText(m.getNamaMekanik() == null ? "" : m.getNamaMekanik());
    }

    private void resetFormKosong() {
        mekanikTerpilih = null;
        tblMekanik.clearSelection();

        txtKode.setForeground(COLOR_PLACEHOLDER);
        txtKode.setText(PH_KODE);
        txtNama.setForeground(COLOR_PLACEHOLDER);
        txtNama.setText(PH_NAMA);
    }

    private String validasiNamaMekanik(Component parent, JTextField fieldNama) {
        String nama = getFieldValue(fieldNama, PH_NAMA);
        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(parent,
                    "Nama mekanik wajib diisi.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            fieldNama.requestFocusInWindow();
            return null;
        }
        if (nama.length() > 50) {
            JOptionPane.showMessageDialog(parent,
                    "Nama mekanik maksimal 50 karakter.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            fieldNama.requestFocusInWindow();
            return null;
        }
        return nama;
    }

    private void tampilkanDialogTambah() {
        final JDialog dialog = new JDialog(getWindowAktif(), "Tambah Mekanik",
                JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel konten = new JPanel(new BorderLayout(0, 16));
        konten.setBackground(Color.WHITE);
        konten.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel lblJudulDialog = new JLabel("Tambah Mekanik");
        lblJudulDialog.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblJudulDialog.setForeground(COLOR_TEXT);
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
        header.add(lblJudulDialog, BorderLayout.WEST);
        header.add(btnTutup, BorderLayout.EAST);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);

        JTextField fKode = buatFieldDialog("Kode otomatis (DB)");
        fKode.setEditable(false);
        fKode.setBackground(new Color(241, 245, 249));
        final JTextField fNama = buatFieldDialog(PH_NAMA);

        form.add(buatBlokField("Kode", fKode));
        form.add(Box.createVerticalStrut(10));
        form.add(buatBlokField("Nama mekanik *", fNama));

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
            String nama = validasiNamaMekanik(dialog, fNama);
            if (nama == null) {
                return;
            }
            try {
                mekanikDAO dao = new mekanikDAO();
                if (dao.existsByNama(nama, null)) {
                    JOptionPane.showMessageDialog(dialog,
                            "Nama mekanik tidak boleh sama",
                            "Validasi", JOptionPane.WARNING_MESSAGE);
                    fNama.requestFocusInWindow();
                    fNama.selectAll();
                    return;
                }
                int idBaru = dao.insert(new mekanik(0, nama));
                if (idBaru > 0) {
                    dialog.dispose();
                    tampilData();
                    pilihBarisById(idBaru);
                    JOptionPane.showMessageDialog(getWindowAktif(),
                            "Data mekanik berhasil ditambahkan.",
                            "Berhasil", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(dialog,
                            "Data mekanik gagal ditambahkan.",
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

    private void simpanPerubahan() {
        if (mekanikTerpilih == null) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Pilih data mekanik pada tabel terlebih dahulu.",
                    "Informasi", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String nama = validasiNamaMekanik(getWindowAktif(), txtNama);
        if (nama == null) {
            return;
        }

        int idUpdate = mekanikTerpilih.getIdMekanik();
        mekanikDAO dao = new mekanikDAO();
        try {
            if (dao.existsByNama(nama, idUpdate)) {
                JOptionPane.showMessageDialog(getWindowAktif(),
                        "Nama mekanik tidak boleh sama",
                        "Validasi", JOptionPane.WARNING_MESSAGE);
                txtNama.requestFocusInWindow();
                txtNama.selectAll();
                return;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Gagal memeriksa nama mekanik: " + e.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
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

        try {
            boolean berhasil = dao.update(new mekanik(idUpdate, nama));
            if (berhasil) {
                tampilData();
                pilihBarisById(idUpdate);
                JOptionPane.showMessageDialog(getWindowAktif(),
                        "Perubahan data mekanik berhasil disimpan.",
                        "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(getWindowAktif(),
                        "Data mekanik tidak ditemukan di database.",
                        "Peringatan", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Gagal menyimpan perubahan: " + e.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapusMekanik() {
        if (mekanikTerpilih == null) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Pilih data mekanik pada tabel terlebih dahulu.",
                    "Informasi", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(getWindowAktif(),
                "Yakin ingin menghapus mekanik \"" + mekanikTerpilih.getNamaMekanik() + "\"?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            boolean berhasil = new mekanikDAO().delete(mekanikTerpilih.getIdMekanik());
            if (berhasil) {
                resetFormKosong();
                tampilData();
                JOptionPane.showMessageDialog(getWindowAktif(),
                        "Data mekanik berhasil dihapus.",
                        "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(getWindowAktif(),
                        "Data mekanik tidak ditemukan di database.",
                        "Peringatan", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLIntegrityConstraintViolationException ex) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Mekanik tidak dapat dihapus karena sudah digunakan pada transaksi.",
                    "Tidak Dapat Dihapus", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Gagal menghapus data: " + e.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void pilihBarisById(int idMekanik) {
        for (mekanik m : daftarMekanik) {
            if (m.getIdMekanik() == idMekanik) {
                isiFormDariMekanik(m);
                break;
            }
        }
        DefaultTableModel model = (DefaultTableModel) tblMekanik.getModel();
        for (int i = 0; i < model.getRowCount(); i++) {
            if (Integer.parseInt(model.getValueAt(i, 0).toString()) == idMekanik) {
                tblMekanik.setRowSelectionInterval(i, i);
                break;
            }
        }
    }

    private Window getWindowAktif() {
        Window w = SwingUtilities.getWindowAncestor(panelKonten);
        return w != null ? w : this;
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

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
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
        panelBody = new javax.swing.JPanel();
        panelTabel = new javax.swing.JPanel();
        txtCari = new javax.swing.JTextField();
        btnCari = new javax.swing.JButton();
        scrollMekanik = new javax.swing.JScrollPane();
        tblMekanik = new javax.swing.JTable();
        lblInfoTabel = new javax.swing.JLabel();
        panelForm = new javax.swing.JPanel();
        lblFormTitle = new javax.swing.JLabel();
        lblKode = new javax.swing.JLabel();
        txtKode = new javax.swing.JTextField();
        lblNama = new javax.swing.JLabel();
        txtNama = new javax.swing.JTextField();
        lblNoHp = new javax.swing.JLabel();
        txtNoHp = new javax.swing.JTextField();
        chkAktif = new javax.swing.JCheckBox();
        lblHintStatus = new javax.swing.JLabel();
        btnHapus = new javax.swing.JButton();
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

        btnNavLayanan.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnNavLayanan.setText("Layanan");
        btnNavLayanan.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);

        btnNavLaporan.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnNavLaporan.setText("Laporan");
        btnNavLaporan.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);

        lblAdmin.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        lblAdmin.setText("Admin");

        btnNavMekanik.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnNavMekanik.setText("Mekanik");
        btnNavMekanik.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);

        btnNavKasir.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnNavKasir.setText("Akun Kasir");
        btnNavKasir.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);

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
                        .addGroup(sideBarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnNavDashboard, javax.swing.GroupLayout.PREFERRED_SIZE, 279, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblMenu)
                            .addComponent(lblData)
                            .addComponent(btnNavSparepart, javax.swing.GroupLayout.PREFERRED_SIZE, 279, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnNavStok, javax.swing.GroupLayout.PREFERRED_SIZE, 279, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnNavLayanan, javax.swing.GroupLayout.PREFERRED_SIZE, 279, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnNavLaporan, javax.swing.GroupLayout.PREFERRED_SIZE, 279, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblAdmin)
                            .addComponent(btnNavMekanik, javax.swing.GroupLayout.PREFERRED_SIZE, 279, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnNavKasir, javax.swing.GroupLayout.PREFERRED_SIZE, 279, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnKeluar, javax.swing.GroupLayout.PREFERRED_SIZE, 279, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel6)
                            .addComponent(jLabel7))))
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
                .addComponent(lblMenu)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnNavDashboard, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(lblData)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnNavSparepart, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnNavStok, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnNavLayanan, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnNavMekanik, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lblAdmin)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnNavLaporan, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnNavKasir, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 76, Short.MAX_VALUE)
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel7)
                .addGap(18, 18, 18)
                .addComponent(btnKeluar, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(21, 21, 21))
        );

        getContentPane().add(sideBar, java.awt.BorderLayout.WEST);

        panelKonten.setBackground(new java.awt.Color(255, 255, 255));

        panelHeader.setBackground(new java.awt.Color(255, 255, 255));

        lblHeaderTitle.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblHeaderTitle.setForeground(new java.awt.Color(15, 23, 42));
        lblHeaderTitle.setText("Kelola Mekanik");

        lblHeaderSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblHeaderSubtitle.setForeground(new java.awt.Color(100, 116, 139));
        lblHeaderSubtitle.setText("Daftar mekanik yang dapat dipilih pada transaksi servis");

        btnTambah.setBackground(new java.awt.Color(37, 99, 235));
        btnTambah.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnTambah.setForeground(new java.awt.Color(255, 255, 255));
        btnTambah.setText("+ Tambah Mekanik");

        javax.swing.GroupLayout panelHeaderLayout = new javax.swing.GroupLayout(panelHeader);
        panelHeader.setLayout(panelHeaderLayout);
        panelHeaderLayout.setHorizontalGroup(
            panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelHeaderLayout.createSequentialGroup()
                .addGroup(panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblHeaderTitle)
                    .addComponent(lblHeaderSubtitle))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnTambah, javax.swing.GroupLayout.PREFERRED_SIZE, 165, javax.swing.GroupLayout.PREFERRED_SIZE))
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
                        .addGap(8, 8, 8)
                        .addComponent(btnTambah, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(0, 0, Short.MAX_VALUE))
        );

        panelBody.setBackground(new java.awt.Color(255, 255, 255));

        panelTabel.setBackground(new java.awt.Color(255, 255, 255));
        panelTabel.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(203, 213, 225), 1, true));

        txtCari.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtCari.setForeground(new java.awt.Color(148, 163, 184));
        txtCari.setText("Cari nama mekanik...");

        btnCari.setBackground(new java.awt.Color(255, 255, 255));
        btnCari.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnCari.setForeground(new java.awt.Color(51, 65, 85));
        btnCari.setText("Cari");

        tblMekanik.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Kode", "Nama mekanik", "No. HP", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblMekanik.setRowHeight(42);
        scrollMekanik.setViewportView(tblMekanik);

        lblInfoTabel.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblInfoTabel.setForeground(new java.awt.Color(100, 116, 139));
        lblInfoTabel.setText("0 mekanik · Mekanik tidak memakai aplikasi, hanya dipilih pada transaksi");

        javax.swing.GroupLayout panelTabelLayout = new javax.swing.GroupLayout(panelTabel);
        panelTabel.setLayout(panelTabelLayout);
        panelTabelLayout.setHorizontalGroup(
            panelTabelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTabelLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(panelTabelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollMekanik, javax.swing.GroupLayout.DEFAULT_SIZE, 545, Short.MAX_VALUE)
                    .addGroup(panelTabelLayout.createSequentialGroup()
                        .addComponent(txtCari)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnCari, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(panelTabelLayout.createSequentialGroup()
                        .addComponent(lblInfoTabel)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(16, 16, 16))
        );
        panelTabelLayout.setVerticalGroup(
            panelTabelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTabelLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(panelTabelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtCari, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCari, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14)
                .addComponent(scrollMekanik, javax.swing.GroupLayout.PREFERRED_SIZE, 168, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lblInfoTabel)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        panelForm.setBackground(new java.awt.Color(255, 255, 255));
        panelForm.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(203, 213, 225), 1, true));
        panelForm.setPreferredSize(new java.awt.Dimension(345, 560));

        lblFormTitle.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblFormTitle.setForeground(new java.awt.Color(15, 23, 42));
        lblFormTitle.setText("Ubah Mekanik");

        lblKode.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblKode.setForeground(new java.awt.Color(71, 85, 105));
        lblKode.setText("Kode");

        txtKode.setEditable(false);
        txtKode.setBackground(new java.awt.Color(241, 245, 249));
        txtKode.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtKode.setForeground(new java.awt.Color(148, 163, 184));
        txtKode.setText("Kode otomatis");

        lblNama.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblNama.setForeground(new java.awt.Color(71, 85, 105));
        lblNama.setText("Nama mekanik *");

        txtNama.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtNama.setForeground(new java.awt.Color(148, 163, 184));
        txtNama.setText("Contoh: Nama Mekanik");

        lblNoHp.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblNoHp.setForeground(new java.awt.Color(71, 85, 105));
        lblNoHp.setText("No. HP");

        txtNoHp.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtNoHp.setForeground(new java.awt.Color(148, 163, 184));
        txtNoHp.setText("Contoh: 0812-xxxx-xxxx");

        chkAktif.setBackground(new java.awt.Color(255, 255, 255));
        chkAktif.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        chkAktif.setForeground(new java.awt.Color(15, 23, 42));
        chkAktif.setSelected(true);
        chkAktif.setText("Aktif (muncul di pilihan mekanik saat transaksi)");

        lblHintStatus.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        lblHintStatus.setForeground(new java.awt.Color(100, 116, 139));
        lblHintStatus.setText("<html>Mekanik nonaktif tidak muncul di transaksi baru, riwayat lama<br>tetap tersimpan. Lebih aman daripada menghapus.</html>");

        btnHapus.setBackground(new java.awt.Color(255, 255, 255));
        btnHapus.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnHapus.setForeground(new java.awt.Color(220, 38, 38));
        btnHapus.setText("Hapus");

        btnSimpan.setBackground(new java.awt.Color(37, 99, 235));
        btnSimpan.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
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
                    .addComponent(txtNoHp)
                    .addComponent(chkAktif, javax.swing.GroupLayout.DEFAULT_SIZE, 311, Short.MAX_VALUE)
                    .addComponent(lblHintStatus, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(panelFormLayout.createSequentialGroup()
                        .addGroup(panelFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblFormTitle)
                            .addComponent(lblKode)
                            .addComponent(lblNama)
                            .addComponent(lblNoHp))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelFormLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnHapus, javax.swing.GroupLayout.PREFERRED_SIZE, 78, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(16, 16, 16))
        );
        panelFormLayout.setVerticalGroup(
            panelFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelFormLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblFormTitle)
                .addGap(14, 14, 14)
                .addComponent(lblKode)
                .addGap(4, 4, 4)
                .addComponent(txtKode, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lblNama)
                .addGap(4, 4, 4)
                .addComponent(txtNama, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lblNoHp)
                .addGap(4, 4, 4)
                .addComponent(txtNoHp, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addComponent(chkAktif)
                .addGap(4, 4, 4)
                .addComponent(lblHintStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 200, Short.MAX_VALUE)
                .addGroup(panelFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnHapus, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(16, 16, 16))
        );

        javax.swing.GroupLayout panelBodyLayout = new javax.swing.GroupLayout(panelBody);
        panelBody.setLayout(panelBodyLayout);
        panelBodyLayout.setHorizontalGroup(
            panelBodyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelBodyLayout.createSequentialGroup()
                .addComponent(panelTabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(16, 16, 16)
                .addComponent(panelForm, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        panelBodyLayout.setVerticalGroup(
            panelBodyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panelTabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(panelForm, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout panelKontenLayout = new javax.swing.GroupLayout(panelKonten);
        panelKonten.setLayout(panelKontenLayout);
        panelKontenLayout.setHorizontalGroup(
            panelKontenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelKontenLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(panelKontenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(panelHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelBody, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(20, 20, 20))
        );
        panelKontenLayout.setVerticalGroup(
            panelKontenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelKontenLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(panelHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(panelBody, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(20, 20, 20))
        );

        getContentPane().add(panelKonten, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new mekanikForm().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCari;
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
    private javax.swing.JCheckBox chkAktif;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel lblAdmin;
    private javax.swing.JLabel lblData;
    private javax.swing.JLabel lblFormTitle;
    private javax.swing.JLabel lblHeaderSubtitle;
    private javax.swing.JLabel lblHeaderTitle;
    private javax.swing.JLabel lblHintStatus;
    private javax.swing.JLabel lblInfoTabel;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblKode;
    private javax.swing.JLabel lblMenu;
    private javax.swing.JLabel lblNama;
    private javax.swing.JLabel lblNoHp;
    private javax.swing.JLabel lblSubJudul;
    private javax.swing.JPanel panelBody;
    private javax.swing.JPanel panelForm;
    private javax.swing.JPanel panelHeader;
    private javax.swing.JPanel panelKonten;
    private javax.swing.JPanel panelTabel;
    private javax.swing.JScrollPane scrollMekanik;
    private javax.swing.JPanel sideBar;
    private javax.swing.JTable tblMekanik;
    private javax.swing.JTextField txtCari;
    private javax.swing.JTextField txtKode;
    private javax.swing.JTextField txtNama;
    private javax.swing.JTextField txtNoHp;
    // End of variables declaration//GEN-END:variables
}
