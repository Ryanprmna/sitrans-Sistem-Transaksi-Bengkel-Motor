package view.admin;

import dao.penggunaDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.Window;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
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
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import model.pengguna;

public class akunKasirForm extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(akunKasirForm.class.getName());
    private static final String PH_CARI = "Cari nama kasir...";
    private static final String PH_KODE = "Kode otomatis";
    private static final String PH_NAMA = "Pilih baris pada tabel";
    private static final String PH_USERNAME = "Pilih baris pada tabel";
    private static final String PH_PASSWORD = "Masukkan password baru";
    private static final Color COLOR_PLACEHOLDER = new Color(148, 163, 184);
    private static final Color COLOR_TEXT = new Color(15, 23, 42);
    private static final Color COLOR_READONLY_BG = new Color(241, 245, 249);

    private List<pengguna> daftarKasir = Collections.emptyList();
    private pengguna kasirTerpilih;
    private JPasswordField pwdUpdate;
    private final boolean[] passwordUpdateTerlihat = { false };

    public akunKasirForm() {
        initComponents();
        setExtendedState(javax.swing.JFrame.MAXIMIZED_BOTH);

        javax.swing.JButton[] navButtons = {
            btnNavDashboard, btnNavSparepart, btnNavStok,
            btnNavLayanan, btnNavMekanik, btnNavLaporan, btnNavKasir
        };
        for (javax.swing.JButton btn : navButtons) {
            styleNavButton(btn);
        }
        
        view.admin.navigasiAdmin.pasang(navButtons,btnKeluar);
        
        util.sidebarHelper.setMenuAktif(btnNavKasir, navButtons);
        
        styleAkunKasirUI();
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

    private void styleComboBox(javax.swing.JComboBox<?>... combos) {
        Color bg = new Color(251, 249, 244);
        Color fg = new Color(30, 28, 25);
        Color hover = new Color(233, 227, 214);
        Color garis = new Color(216, 209, 194);
        Cursor hand = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR);
        javax.swing.border.Border padding = BorderFactory.createEmptyBorder(4, 8, 4, 8);
        for (javax.swing.JComboBox<?> cmb : combos) {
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
            cmb.setBorder(new LineBorder(garis, 1, false));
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

    private void styleAkunKasirUI() {
        btnKeluar.setBackground(new java.awt.Color(251, 249, 244));
        btnKeluar.setForeground(new java.awt.Color(163, 40, 24));
        btnKeluar.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(163, 40, 24), 1, false));
        btnKeluar.setBorderPainted(true);
        btnKeluar.setFocusPainted(false);
        btnKeluar.setOpaque(true);
        btnKeluar.setContentAreaFilled(true);

        Cursor handCursor = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR);
        btnKeluar.setCursor(handCursor);
        styleComboBox(cmbPeran);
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
        lblTampilkan.setCursor(handCursor);

        // Hilangkan cmbPeran dan chkAktif pada form update; hanya password yang dapat diubah
        lblPeran.setVisible(false);
        cmbPeran.setVisible(false);
        chkAktif.setVisible(false);
        lblHintUsername.setVisible(false);

        txtKode.setEditable(false);
        txtKode.setBackground(COLOR_READONLY_BG);
        txtNama.setEditable(false);
        txtNama.setBackground(COLOR_READONLY_BG);
        txtUsername.setEditable(false);
        txtUsername.setBackground(COLOR_READONLY_BG);

        javax.swing.border.Border inputBorder = javax.swing.BorderFactory.createCompoundBorder(
            new javax.swing.border.LineBorder(new java.awt.Color(203, 213, 225), 1, true),
            javax.swing.BorderFactory.createEmptyBorder(4, 10, 4, 10)
        );
        javax.swing.JTextField[] fields = {
            txtCari, txtKode, txtNama, txtUsername
        };
        for (javax.swing.JTextField field : fields) {
            field.setBorder(inputBorder);
        }

        pwdUpdate = new JPasswordField();
        pwdUpdate.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        pwdUpdate.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 6));
        pwdUpdate.setOpaque(false);

        panelPassword.removeAll();
        panelPassword.setLayout(new BorderLayout(6, 0));
        panelPassword.setPreferredSize(new Dimension(panelPassword.getPreferredSize().width, 36));
        lblTampilkan.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
        panelPassword.add(pwdUpdate, BorderLayout.CENTER);
        panelPassword.add(lblTampilkan, BorderLayout.EAST);

        scrollPengguna.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(226, 232, 240), 1, true));
        scrollPengguna.getViewport().setBackground(java.awt.Color.WHITE);
        scrollPengguna.setBackground(java.awt.Color.WHITE);

        tblPengguna.setModel(new DefaultTableModel(
            new Object[][]{},
            new String[]{"Kode", "Nama lengkap", "Username", "Peran"}
        ) {
            @Override
            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return false;
            }
        });

        tblPengguna.setBackground(java.awt.Color.WHITE);
        tblPengguna.setForeground(new java.awt.Color(15, 23, 42));
        tblPengguna.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
        tblPengguna.setRowHeight(42);
        tblPengguna.setShowHorizontalLines(true);
        tblPengguna.setShowVerticalLines(false);
        tblPengguna.setGridColor(new java.awt.Color(241, 245, 249));
        tblPengguna.setIntercellSpacing(new java.awt.Dimension(0, 1));
        tblPengguna.setFillsViewportHeight(true);
        tblPengguna.setSelectionBackground(new java.awt.Color(219, 234, 254));
        tblPengguna.setSelectionForeground(new java.awt.Color(15, 23, 42));
        tblPengguna.setFocusable(false);

        javax.swing.table.JTableHeader header = tblPengguna.getTableHeader();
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
            lbl.setHorizontalAlignment(column == 3 ? javax.swing.SwingConstants.CENTER : javax.swing.SwingConstants.LEFT);
            return lbl;
        });

        javax.swing.table.TableColumnModel cols = tblPengguna.getColumnModel();
        cols.getColumn(0).setPreferredWidth(85);
        cols.getColumn(0).setMaxWidth(105);
        cols.getColumn(1).setPreferredWidth(200);
        cols.getColumn(2).setPreferredWidth(140);
        cols.getColumn(3).setPreferredWidth(95);
        cols.getColumn(3).setMaxWidth(115);

        cols.getColumn(0).setCellRenderer(createTextRenderer(javax.swing.SwingConstants.LEFT, new java.awt.Color(51, 65, 85)));
        cols.getColumn(1).setCellRenderer(createTextRenderer(javax.swing.SwingConstants.LEFT, new java.awt.Color(15, 23, 42)));
        cols.getColumn(2).setCellRenderer(createTextRenderer(javax.swing.SwingConstants.LEFT, new java.awt.Color(51, 65, 85)));
        cols.getColumn(3).setCellRenderer(createPeranBadgeRenderer());

        setupPlaceholder(txtCari, PH_CARI);
        setupPlaceholder(txtKode, PH_KODE);
        setupPlaceholder(txtNama, PH_NAMA);
        setupPlaceholder(txtUsername, PH_USERNAME);
        setupPasswordField(pwdUpdate, lblTampilkan, passwordUpdateTerlihat, PH_PASSWORD);
    }

    private void pasangListener() {
        tblPengguna.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evt) {
                int baris = tblPengguna.getSelectedRow();
                if (baris == -1) {
                    return;
                }
                String idTerpilih = tblPengguna.getValueAt(baris, 0).toString();
                for (pengguna p : daftarKasir) {
                    if (idTerpilih.equals(p.getIdPengguna())) {
                        isiFormDariKasir(p);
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
        btnSimpan.addActionListener(e -> simpanPerubahanPassword());
        btnHapus.addActionListener(e -> hapusKasir());

        getRootPane().registerKeyboardAction(
                e -> txtCari.requestFocusInWindow(),
                KeyStroke.getKeyStroke(KeyEvent.VK_F, java.awt.event.InputEvent.CTRL_DOWN_MASK),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private void tampilData() {
        try {
            daftarKasir = new penggunaDAO().getAllKasir();
            terapkanFilter();
        } catch (SQLException e) {
            daftarKasir = Collections.emptyList();
            ((DefaultTableModel) tblPengguna.getModel()).setRowCount(0);
            lblInfoTabel.setText("0 kasir · pilih baris untuk mengubah password");
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Gagal memuat data kasir: " + e.getMessage(),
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

    private String getPasswordValue(JPasswordField field, String placeholder) {
        String teks = new String(field.getPassword());
        if (placeholder.equals(teks) && COLOR_PLACEHOLDER.equals(field.getForeground())) {
            return "";
        }
        return teks;
    }

    private void terapkanFilter() {
        DefaultTableModel model = (DefaultTableModel) tblPengguna.getModel();
        model.setRowCount(0);

        String keyword = getFieldValue(txtCari, PH_CARI).toLowerCase(Locale.ROOT);
        for (pengguna p : daftarKasir) {
            String idStr = p.getIdPengguna() == null ? "" : p.getIdPengguna().toLowerCase(Locale.ROOT);
            String namaStr = p.getNamaLengkap() == null ? "" : p.getNamaLengkap().toLowerCase(Locale.ROOT);
            String userStr = p.getNamaPengguna() == null ? "" : p.getNamaPengguna().toLowerCase(Locale.ROOT);
            if (keyword.isEmpty() || namaStr.contains(keyword) || userStr.contains(keyword) || idStr.contains(keyword)) {
                model.addRow(new Object[]{
                    p.getIdPengguna(),
                    p.getNamaLengkap(),
                    p.getNamaPengguna(),
                    "Kasir"
                });
            }
        }
        lblInfoTabel.setText(model.getRowCount() + " kasir · pilih baris untuk mengubah password");
    }

    private void isiFormDariKasir(pengguna p) {
        kasirTerpilih = p;
        txtKode.setForeground(COLOR_TEXT);
        txtKode.setText(p.getIdPengguna());

        txtNama.setForeground(COLOR_TEXT);
        txtNama.setText(p.getNamaLengkap());

        txtUsername.setForeground(COLOR_TEXT);
        txtUsername.setText(p.getNamaPengguna());

        resetPasswordPlaceholder(pwdUpdate, lblTampilkan, passwordUpdateTerlihat, PH_PASSWORD);
    }

    private void resetFormKosong() {
        kasirTerpilih = null;
        tblPengguna.clearSelection();

        txtKode.setForeground(COLOR_PLACEHOLDER);
        txtKode.setText(PH_KODE);
        txtNama.setForeground(COLOR_PLACEHOLDER);
        txtNama.setText(PH_NAMA);
        txtUsername.setForeground(COLOR_PLACEHOLDER);
        txtUsername.setText(PH_USERNAME);
        resetPasswordPlaceholder(pwdUpdate, lblTampilkan, passwordUpdateTerlihat, PH_PASSWORD);
    }

    private void simpanPerubahanPassword() {
        if (kasirTerpilih == null) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Pilih akun kasir pada tabel terlebih dahulu.",
                    "Informasi", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String passwordBaru = getPasswordValue(pwdUpdate, PH_PASSWORD);
        if (passwordBaru.trim().isEmpty()) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Password baru wajib diisi.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            pwdUpdate.requestFocusInWindow();
            return;
        }
        if (passwordBaru.length() > 100) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Password maksimal 100 karakter.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            pwdUpdate.requestFocusInWindow();
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(getWindowAktif(),
                "Yakin ingin menyimpan perubahan password?",
                "Konfirmasi Simpan",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        int idUpdate = Integer.parseInt(kasirTerpilih.getIdPengguna());
        try {
            boolean berhasil = new penggunaDAO().updatePassword(idUpdate, passwordBaru);
            if (berhasil) {
                tampilData();
                pilihBarisById(idUpdate);
                JOptionPane.showMessageDialog(getWindowAktif(),
                        "Password akun kasir berhasil diperbarui.",
                        "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(getWindowAktif(),
                        "Akun kasir tidak ditemukan di database.",
                        "Peringatan", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Gagal memperbarui password: " + e.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapusKasir() {
        if (kasirTerpilih == null) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Pilih akun kasir pada tabel terlebih dahulu.",
                    "Informasi", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(getWindowAktif(),
                "Yakin ingin menghapus akun kasir \"" + kasirTerpilih.getNamaLengkap() + "\"?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            boolean berhasil = new penggunaDAO().deleteKasir(Integer.parseInt(kasirTerpilih.getIdPengguna()));
            if (berhasil) {
                resetFormKosong();
                tampilData();
                JOptionPane.showMessageDialog(getWindowAktif(),
                        "Akun kasir berhasil dihapus.",
                        "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(getWindowAktif(),
                        "Akun kasir tidak ditemukan di database.",
                        "Peringatan", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLIntegrityConstraintViolationException ex) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Akun kasir tidak dapat dihapus karena sudah tercatat pada transaksi atau stok masuk.",
                    "Tidak Dapat Dihapus", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Gagal menghapus akun kasir: " + e.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tampilkanDialogTambah() {
        final JDialog dialog = new JDialog(getWindowAktif(), "Tambah Akun Kasir",
                JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel konten = new JPanel(new BorderLayout(0, 16));
        konten.setBackground(Color.WHITE);
        konten.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel lblJudulDialog = new JLabel("Tambah Akun Kasir");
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
        fKode.setBackground(COLOR_READONLY_BG);

        final JTextField fNama = buatFieldDialog("Contoh: Nama Kasir");
        final JTextField fUsername = buatFieldDialog("Contoh: kasir1");

        final JPasswordField fPassword = new JPasswordField();
        fPassword.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        fPassword.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 6));
        fPassword.setOpaque(false);

        final JLabel lblToggleDialog = new JLabel("Tampilkan");
        lblToggleDialog.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblToggleDialog.setForeground(new Color(37, 99, 235));
        lblToggleDialog.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lblToggleDialog.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));

        final boolean[] passwordDialogTerlihat = { false };
        final String phPwdDialog = "Masukkan password";
        setupPasswordField(fPassword, lblToggleDialog, passwordDialogTerlihat, phPwdDialog);

        JPanel panelPwdDialog = new JPanel(new BorderLayout(6, 0));
        panelPwdDialog.setBackground(Color.WHITE);
        panelPwdDialog.setBorder(new LineBorder(new Color(203, 213, 225), 1, true));
        panelPwdDialog.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        panelPwdDialog.setPreferredSize(new Dimension(320, 34));
        panelPwdDialog.add(fPassword, BorderLayout.CENTER);
        panelPwdDialog.add(lblToggleDialog, BorderLayout.EAST);

        JTextField fPeran = buatFieldDialog("Kasir");
        fPeran.setForeground(COLOR_TEXT);
        fPeran.setText("Kasir");
        fPeran.setEditable(false);
        fPeran.setBackground(COLOR_READONLY_BG);

        form.add(buatBlokField("Kode", fKode));
        form.add(Box.createVerticalStrut(10));
        form.add(buatBlokField("Nama lengkap *", fNama));
        form.add(Box.createVerticalStrut(10));
        form.add(buatBlokField("Username *", fUsername));
        form.add(Box.createVerticalStrut(10));
        form.add(buatBlokField("Password *", panelPwdDialog));
        form.add(Box.createVerticalStrut(10));
        form.add(buatBlokField("Peran", fPeran));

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
        btnBatalDialog.setBorder(new LineBorder(new java.awt.Color(30, 28, 25), 1, false));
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
            String nama = getFieldValue(fNama, "Contoh: Nama Kasir");
            if (nama.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Nama lengkap wajib diisi.",
                        "Validasi", JOptionPane.WARNING_MESSAGE);
                fNama.requestFocusInWindow();
                return;
            }
            if (nama.length() > 50) {
                JOptionPane.showMessageDialog(dialog, "Nama lengkap maksimal 50 karakter.",
                        "Validasi", JOptionPane.WARNING_MESSAGE);
                fNama.requestFocusInWindow();
                return;
            }

            String username = getFieldValue(fUsername, "Contoh: kasir1");
            if (username.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Username wajib diisi.",
                        "Validasi", JOptionPane.WARNING_MESSAGE);
                fUsername.requestFocusInWindow();
                return;
            }
            if (username.contains(" ")) {
                JOptionPane.showMessageDialog(dialog, "Username tidak boleh mengandung spasi.",
                        "Validasi", JOptionPane.WARNING_MESSAGE);
                fUsername.requestFocusInWindow();
                return;
            }
            if (username.length() > 50) {
                JOptionPane.showMessageDialog(dialog, "Username maksimal 50 karakter.",
                        "Validasi", JOptionPane.WARNING_MESSAGE);
                fUsername.requestFocusInWindow();
                return;
            }

            String password = getPasswordValue(fPassword, phPwdDialog);
            if (password.trim().isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Password wajib diisi.",
                        "Validasi", JOptionPane.WARNING_MESSAGE);
                fPassword.requestFocusInWindow();
                return;
            }
            if (password.length() > 100) {
                JOptionPane.showMessageDialog(dialog, "Password maksimal 100 karakter.",
                        "Validasi", JOptionPane.WARNING_MESSAGE);
                fPassword.requestFocusInWindow();
                return;
            }

            try {
                penggunaDAO dao = new penggunaDAO();
                if (dao.existsByUsername(username)) {
                    JOptionPane.showMessageDialog(dialog, "Username sudah digunakan.",
                            "Validasi", JOptionPane.WARNING_MESSAGE);
                    fUsername.requestFocusInWindow();
                    fUsername.selectAll();
                    return;
                }
                int idBaru = dao.insertKasir(nama, username, password);
                if (idBaru > 0) {
                    dialog.dispose();
                    tampilData();
                    pilihBarisById(idBaru);
                    JOptionPane.showMessageDialog(getWindowAktif(),
                            "Akun kasir berhasil ditambahkan.",
                            "Berhasil", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(dialog,
                            "Akun kasir gagal ditambahkan.",
                            "Peringatan", JOptionPane.WARNING_MESSAGE);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Gagal menambahkan akun kasir: " + ex.getMessage(),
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
                new LineBorder(new Color(203, 213, 225), 1, true),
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

    private void pilihBarisById(int idPengguna) {
        String idTarget = String.valueOf(idPengguna);
        for (pengguna p : daftarKasir) {
            if (idTarget.equals(p.getIdPengguna())) {
                isiFormDariKasir(p);
                break;
            }
        }
        DefaultTableModel model = (DefaultTableModel) tblPengguna.getModel();
        for (int i = 0; i < model.getRowCount(); i++) {
            if (idTarget.equals(model.getValueAt(i, 0).toString())) {
                tblPengguna.setRowSelectionInterval(i, i);
                break;
            }
        }
    }

    private Window getWindowAktif() {
        Window w = SwingUtilities.getWindowAncestor(panelKonten);
        return w != null ? w : this;
    }

    private void setupPasswordField(JPasswordField field, JLabel toggle, boolean[] terlihat, String placeholder) {
        resetPasswordPlaceholder(field, toggle, terlihat, placeholder);
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent evt) {
                String teks = new String(field.getPassword());
                if (placeholder.equals(teks) && COLOR_PLACEHOLDER.equals(field.getForeground())) {
                    field.setForeground(COLOR_TEXT);
                    field.setText("");
                    field.setEchoChar(terlihat[0] ? (char) 0 : '\u2022');
                }
            }

            @Override
            public void focusLost(FocusEvent evt) {
                if (new String(field.getPassword()).trim().isEmpty()) {
                    field.setEchoChar((char) 0);
                    field.setForeground(COLOR_PLACEHOLDER);
                    field.setText(placeholder);
                }
            }
        });
        toggle.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (!SwingUtilities.isLeftMouseButton(e)) {
                    return;
                }
                terlihat[0] = !terlihat[0];
                toggle.setText(terlihat[0] ? "Sembunyikan" : "Tampilkan");
                String teks = new String(field.getPassword());
                boolean isPlaceholder = placeholder.equals(teks) && COLOR_PLACEHOLDER.equals(field.getForeground());
                field.setEchoChar((isPlaceholder || terlihat[0]) ? (char) 0 : '\u2022');
            }
        });
    }

    private void resetPasswordPlaceholder(JPasswordField field, JLabel toggle, boolean[] terlihat, String placeholder) {
        terlihat[0] = false;
        toggle.setText("Tampilkan");
        field.setEchoChar((char) 0);
        field.setForeground(COLOR_PLACEHOLDER);
        field.setText(placeholder);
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

    private javax.swing.table.TableCellRenderer createPeranBadgeRenderer() {
        return (table, value, isSelected, hasFocus, row, column) -> {
            String peran = value == null ? "" : value.toString();
            boolean isPemilik = "Pemilik".equalsIgnoreCase(peran);

            javax.swing.JPanel wrapper = new javax.swing.JPanel(new java.awt.GridBagLayout());
            wrapper.setOpaque(true);
            wrapper.setBackground(isSelected ? table.getSelectionBackground() : java.awt.Color.WHITE);

            javax.swing.JLabel badge = new javax.swing.JLabel(peran);
            badge.setOpaque(true);
            badge.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 11));
            badge.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
            badge.setBackground(isPemilik ? new java.awt.Color(219, 234, 254) : new java.awt.Color(241, 245, 249));
            badge.setForeground(isPemilik ? new java.awt.Color(37, 99, 235) : new java.awt.Color(71, 85, 105));
            badge.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 10, 3, 10));

            wrapper.add(badge);
            return wrapper;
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
        scrollPengguna = new javax.swing.JScrollPane();
        tblPengguna = new javax.swing.JTable();
        lblInfoTabel = new javax.swing.JLabel();
        panelForm = new javax.swing.JPanel();
        lblFormTitle = new javax.swing.JLabel();
        lblKode = new javax.swing.JLabel();
        txtKode = new javax.swing.JTextField();
        lblNama = new javax.swing.JLabel();
        txtNama = new javax.swing.JTextField();
        lblUsername = new javax.swing.JLabel();
        txtUsername = new javax.swing.JTextField();
        lblHintUsername = new javax.swing.JLabel();
        lblPassword = new javax.swing.JLabel();
        panelPassword = new javax.swing.JPanel();
        txtPassword = new javax.swing.JTextField();
        lblTampilkan = new javax.swing.JLabel();
        lblHintPassword = new javax.swing.JLabel();
        lblPeran = new javax.swing.JLabel();
        cmbPeran = new javax.swing.JComboBox<>();
        chkAktif = new javax.swing.JCheckBox();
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
        lblHeaderTitle.setText("Kelola Pengguna");

        lblHeaderSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblHeaderSubtitle.setForeground(new java.awt.Color(100, 116, 139));
        lblHeaderSubtitle.setText("Akun pegawai dan pemilik yang dapat masuk ke aplikasi");

        btnTambah.setBackground(new java.awt.Color(37, 99, 235));
        btnTambah.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnTambah.setForeground(new java.awt.Color(255, 255, 255));
        btnTambah.setText("+ Tambah Akun Kasir");

        javax.swing.GroupLayout panelHeaderLayout = new javax.swing.GroupLayout(panelHeader);
        panelHeader.setLayout(panelHeaderLayout);
        panelHeaderLayout.setHorizontalGroup(
            panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelHeaderLayout.createSequentialGroup()
                .addGroup(panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblHeaderTitle)
                    .addComponent(lblHeaderSubtitle))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnTambah, javax.swing.GroupLayout.PREFERRED_SIZE, 185, javax.swing.GroupLayout.PREFERRED_SIZE))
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
        txtCari.setText("Cari nama atau username...");

        btnCari.setBackground(new java.awt.Color(255, 255, 255));
        btnCari.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnCari.setForeground(new java.awt.Color(51, 65, 85));
        btnCari.setText("Cari");

        tblPengguna.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Kode", "Nama lengkap", "Username", "Peran", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblPengguna.setRowHeight(42);
        scrollPengguna.setViewportView(tblPengguna);

        lblInfoTabel.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblInfoTabel.setForeground(new java.awt.Color(100, 116, 139));
        lblInfoTabel.setText("0 kasir · pilih baris untuk mengubah password");

        javax.swing.GroupLayout panelTabelLayout = new javax.swing.GroupLayout(panelTabel);
        panelTabel.setLayout(panelTabelLayout);
        panelTabelLayout.setHorizontalGroup(
            panelTabelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTabelLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(panelTabelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollPengguna, javax.swing.GroupLayout.DEFAULT_SIZE, 545, Short.MAX_VALUE)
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
                .addComponent(scrollPengguna, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lblInfoTabel)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        panelForm.setBackground(new java.awt.Color(255, 255, 255));
        panelForm.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(203, 213, 225), 1, true));
        panelForm.setPreferredSize(new java.awt.Dimension(345, 560));

        lblFormTitle.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblFormTitle.setForeground(new java.awt.Color(15, 23, 42));
        lblFormTitle.setText("Ubah Pengguna");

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
        lblNama.setText("Nama lengkap *");

        txtNama.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtNama.setForeground(new java.awt.Color(148, 163, 184));
        txtNama.setText("Contoh: Nama Pegawai");

        lblUsername.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblUsername.setForeground(new java.awt.Color(71, 85, 105));
        lblUsername.setText("Username *");

        txtUsername.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtUsername.setForeground(new java.awt.Color(148, 163, 184));
        txtUsername.setText("Contoh: pegawai1");

        lblHintUsername.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        lblHintUsername.setForeground(new java.awt.Color(100, 116, 139));
        lblHintUsername.setText("Tidak boleh kembar.");

        lblPassword.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblPassword.setForeground(new java.awt.Color(71, 85, 105));
        lblPassword.setText("Password");

        panelPassword.setBackground(new java.awt.Color(255, 255, 255));
        panelPassword.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(203, 213, 225), 1, true));

        txtPassword.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtPassword.setForeground(new java.awt.Color(148, 163, 184));
        txtPassword.setText("Kosongkan bila tidak diubah");
        txtPassword.setBorder(null);

        lblTampilkan.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTampilkan.setForeground(new java.awt.Color(37, 99, 235));
        lblTampilkan.setText("Tampilkan");

        javax.swing.GroupLayout panelPasswordLayout = new javax.swing.GroupLayout(panelPassword);
        panelPassword.setLayout(panelPasswordLayout);
        panelPasswordLayout.setHorizontalGroup(
            panelPasswordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelPasswordLayout.createSequentialGroup()
                .addComponent(txtPassword)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblTampilkan)
                .addGap(10, 10, 10))
        );
        panelPasswordLayout.setVerticalGroup(
            panelPasswordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelPasswordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(txtPassword, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(lblTampilkan, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        lblHintPassword.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        lblHintPassword.setForeground(new java.awt.Color(100, 116, 139));
        lblHintPassword.setText("Disimpan terenkripsi (hash), tidak bisa dilihat kembali.");

        lblPeran.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblPeran.setForeground(new java.awt.Color(71, 85, 105));
        lblPeran.setText("Peran *");

        cmbPeran.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cmbPeran.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Pilih peran", "Pegawai", "Pemilik" }));

        chkAktif.setBackground(new java.awt.Color(255, 255, 255));
        chkAktif.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        chkAktif.setForeground(new java.awt.Color(15, 23, 42));
        chkAktif.setSelected(true);
        chkAktif.setText("Aktif");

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
                    .addComponent(txtUsername)
                    .addComponent(panelPassword, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cmbPeran, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblHintUsername, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblHintPassword, javax.swing.GroupLayout.DEFAULT_SIZE, 311, Short.MAX_VALUE)
                    .addGroup(panelFormLayout.createSequentialGroup()
                        .addGroup(panelFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblFormTitle)
                            .addComponent(lblKode)
                            .addComponent(lblNama)
                            .addComponent(lblUsername)
                            .addComponent(lblPassword)
                            .addComponent(lblPeran)
                            .addComponent(chkAktif))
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
                .addGap(12, 12, 12)
                .addComponent(lblKode)
                .addGap(4, 4, 4)
                .addComponent(txtKode, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(lblNama)
                .addGap(4, 4, 4)
                .addComponent(txtNama, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(lblUsername)
                .addGap(4, 4, 4)
                .addComponent(txtUsername, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(lblHintUsername)
                .addGap(10, 10, 10)
                .addComponent(lblPassword)
                .addGap(4, 4, 4)
                .addComponent(panelPassword, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(lblHintPassword)
                .addGap(10, 10, 10)
                .addComponent(lblPeran)
                .addGap(4, 4, 4)
                .addComponent(cmbPeran, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(chkAktif)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 45, Short.MAX_VALUE)
                .addGroup(panelFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnHapus, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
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
        java.awt.EventQueue.invokeLater(() -> new akunKasirForm().setVisible(true));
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
    private javax.swing.JComboBox<String> cmbPeran;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel lblAdmin;
    private javax.swing.JLabel lblData;
    private javax.swing.JLabel lblFormTitle;
    private javax.swing.JLabel lblHeaderSubtitle;
    private javax.swing.JLabel lblHeaderTitle;
    private javax.swing.JLabel lblHintPassword;
    private javax.swing.JLabel lblHintUsername;
    private javax.swing.JLabel lblInfoTabel;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblKode;
    private javax.swing.JLabel lblMenu;
    private javax.swing.JLabel lblNama;
    private javax.swing.JLabel lblPassword;
    private javax.swing.JLabel lblPeran;
    private javax.swing.JLabel lblSubJudul;
    private javax.swing.JLabel lblTampilkan;
    private javax.swing.JLabel lblUsername;
    private javax.swing.JPanel panelBody;
    private javax.swing.JPanel panelForm;
    private javax.swing.JPanel panelHeader;
    private javax.swing.JPanel panelKonten;
    private javax.swing.JPanel panelPassword;
    private javax.swing.JPanel panelTabel;
    private javax.swing.JScrollPane scrollPengguna;
    private javax.swing.JPanel sideBar;
    private javax.swing.JTable tblPengguna;
    private javax.swing.JTextField txtCari;
    private javax.swing.JTextField txtKode;
    private javax.swing.JTextField txtNama;
    private javax.swing.JTextField txtPassword;
    private javax.swing.JTextField txtUsername;
    // End of variables declaration//GEN-END:variables
}
