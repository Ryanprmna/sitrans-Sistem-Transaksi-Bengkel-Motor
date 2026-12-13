package view.admin;

import dao.sparepartDAO;
import dao.stokMasukDAO;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Window;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import model.pengguna;
import model.sparepart;
import model.stokMasuk;

public class stokMasukForm extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(stokMasukForm.class.getName());
    private static final String PH_PILIH = "Pilih sparepart...";
    private static final String PH_JUMLAH = "0";
    private static final String PH_KETERANGAN = "Contoh: Sales Honda";
    private static final Color COLOR_PLACEHOLDER = new Color(148, 163, 184);
    private static final Color COLOR_TEXT = new Color(15, 23, 42);

    private List<sparepart> daftarSparepart = Collections.emptyList();
    private boolean sedangMemuat = false;

    public stokMasukForm() {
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
        util.sidebarHelper.setMenuAktif(btnNavStok, navButtons);
        styleStokMasukUI();
        inisialisasiForm();
        muatSparepart(null);
        tampilRiwayat();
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
        java.awt.Color bg = new java.awt.Color(251, 249, 244);
        java.awt.Color fg = new java.awt.Color(30, 28, 25);
        java.awt.Color hover = new java.awt.Color(233, 227, 214);
        java.awt.Color garis = new java.awt.Color(216, 209, 194);
        Cursor hand = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR);
        javax.swing.border.Border padding = javax.swing.BorderFactory.createEmptyBorder(4, 8, 4, 8);
        for (javax.swing.JComboBox<?> cmb : combos) {
            if (cmb == null) {
                continue;
            }
            cmb.setUI(new javax.swing.plaf.basic.BasicComboBoxUI() {
                @Override
                protected javax.swing.JButton createArrowButton() {
                    javax.swing.JButton arrow = new javax.swing.JButton("\u25BE");
                    arrow.setBackground(bg);
                    arrow.setForeground(fg);
                    arrow.setFocusPainted(false);
                    arrow.setOpaque(true);
                    arrow.setContentAreaFilled(true);
                    arrow.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 1, 0, 0, garis));
                    arrow.setPreferredSize(new java.awt.Dimension(26, 26));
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
                public java.awt.Component getListCellRendererComponent(javax.swing.JList<?> list, Object value,
                        int index, boolean isSelected, boolean cellHasFocus) {
                    super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    setBorder(padding);
                    setBackground(index == -1 ? bg : (isSelected ? hover : java.awt.Color.WHITE));
                    setForeground(fg);
                    return this;
                }
            });
        }
    }

    private void styleStokMasukUI() {
        btnKeluar.setBackground(new java.awt.Color(251, 249, 244));
        btnKeluar.setForeground(new java.awt.Color(163, 40, 24));
        btnKeluar.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(163, 40, 24), 1, false));
        btnKeluar.setBorderPainted(true);
        btnKeluar.setFocusPainted(false);
        btnKeluar.setOpaque(true);
        btnKeluar.setContentAreaFilled(true);

        Cursor handCursor = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR);
        btnKeluar.setCursor(handCursor);
        styleComboBox(cmbSukuCadang);
        btnReset.setFocusPainted(false);
        btnReset.setBackground(new java.awt.Color(251, 249, 244));
        btnReset.setForeground(new java.awt.Color(30, 28, 25));
        btnReset.setOpaque(true);
        btnReset.setContentAreaFilled(true);
        btnReset.setBorderPainted(true);
        btnReset.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(30, 28, 25), 1, false));
        btnReset.setCursor(handCursor);

        btnSimpan.setFocusPainted(false);
        btnSimpan.setBackground(new java.awt.Color(30, 28, 25));
        btnSimpan.setForeground(new java.awt.Color(243, 239, 231));
        btnSimpan.setBorderPainted(false);
        btnSimpan.setOpaque(true);
        btnSimpan.setContentAreaFilled(true);
        btnSimpan.setCursor(handCursor);

        lblBadgeRiwayat.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 10, 4, 10));

        javax.swing.border.Border inputBorder = javax.swing.BorderFactory.createCompoundBorder(
            new javax.swing.border.LineBorder(new java.awt.Color(203, 213, 225), 1, true),
            javax.swing.BorderFactory.createEmptyBorder(4, 10, 4, 10)
        );
        javax.swing.JTextField[] fields = {
            txtJumlahMasuk, txtTanggalMasuk, txtKeterangan
        };
        for (javax.swing.JTextField field : fields) {
            field.setBorder(inputBorder);
        }

        scrollRiwayat.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(226, 232, 240), 1, true));
        scrollRiwayat.getViewport().setBackground(java.awt.Color.WHITE);
        scrollRiwayat.setBackground(java.awt.Color.WHITE);

        tblRiwayat.setBackground(java.awt.Color.WHITE);
        tblRiwayat.setForeground(new java.awt.Color(15, 23, 42));
        tblRiwayat.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
        tblRiwayat.setRowHeight(42);
        tblRiwayat.setShowHorizontalLines(true);
        tblRiwayat.setShowVerticalLines(false);
        tblRiwayat.setGridColor(new java.awt.Color(241, 245, 249));
        tblRiwayat.setIntercellSpacing(new java.awt.Dimension(0, 1));
        tblRiwayat.setFillsViewportHeight(true);
        tblRiwayat.setSelectionBackground(new java.awt.Color(248, 250, 252));
        tblRiwayat.setSelectionForeground(new java.awt.Color(15, 23, 42));
        tblRiwayat.setFocusable(false);

        javax.swing.table.JTableHeader header = tblRiwayat.getTableHeader();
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
            lbl.setHorizontalAlignment(column == 2 ? javax.swing.SwingConstants.RIGHT : javax.swing.SwingConstants.LEFT);
            return lbl;
        });

        javax.swing.table.TableColumnModel cols = tblRiwayat.getColumnModel();
        cols.getColumn(0).setPreferredWidth(100);
        cols.getColumn(1).setPreferredWidth(160);
        cols.getColumn(2).setPreferredWidth(70);
        cols.getColumn(2).setMaxWidth(90);
        cols.getColumn(3).setPreferredWidth(140);
        cols.getColumn(4).setPreferredWidth(115);

        cols.getColumn(0).setCellRenderer(createTextRenderer(javax.swing.SwingConstants.LEFT, new java.awt.Color(51, 65, 85)));
        cols.getColumn(1).setCellRenderer(createTextRenderer(javax.swing.SwingConstants.LEFT, new java.awt.Color(15, 23, 42)));
        cols.getColumn(2).setCellRenderer(createTextRenderer(javax.swing.SwingConstants.RIGHT, new java.awt.Color(15, 23, 42)));
        cols.getColumn(3).setCellRenderer(createTextRenderer(javax.swing.SwingConstants.LEFT, new java.awt.Color(71, 85, 105)));
        cols.getColumn(4).setCellRenderer(createTextRenderer(javax.swing.SwingConstants.LEFT, new java.awt.Color(51, 65, 85)));

        setupPlaceholder(txtJumlahMasuk, PH_JUMLAH);
        txtTanggalMasuk.setEditable(false);
        txtTanggalMasuk.setBackground(new Color(248, 250, 252));
        txtTanggalMasuk.setForeground(COLOR_TEXT);
        txtTanggalMasuk.setText(util.tanggalHelper.formatTanggal(LocalDate.now(), "dd MMM yyyy"));
        setupPlaceholder(txtKeterangan, PH_KETERANGAN);
    }

    private void inisialisasiForm() {
        panelStokSetelah.setVisible(false);
        cmbSukuCadang.addActionListener(e -> {
            if (!sedangMemuat) {
                perbaruiInfoStok();
                panelStokSetelah.setVisible(false);
                panelForm.revalidate();
                panelForm.repaint();
            }
        });
        btnReset.addActionListener(e -> resetForm());
        btnSimpan.addActionListener(e -> simpanStokMasuk());
    }

    private void muatSparepart(Integer idTerpilih) {
        sedangMemuat = true;
        try {
            daftarSparepart = new sparepartDAO().getAllWithKategori();
            DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
            model.addElement(PH_PILIH);

            int indexTerpilih = 0;
            for (int i = 0; i < daftarSparepart.size(); i++) {
                sparepart sp = daftarSparepart.get(i);
                model.addElement(sp.getIdSparepart() + " - " + sp.getNamaSparepart());
                if (idTerpilih != null && sp.getIdSparepart() == idTerpilih) {
                    indexTerpilih = i + 1;
                }
            }

            cmbSukuCadang.setModel(model);
            cmbSukuCadang.setSelectedIndex(indexTerpilih);
        } catch (SQLException e) {
            daftarSparepart = Collections.emptyList();
            DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
            model.addElement(PH_PILIH);
            cmbSukuCadang.setModel(model);
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Gagal memuat daftar sparepart: " + e.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        } finally {
            sedangMemuat = false;
        }
        perbaruiInfoStok();
    }

    private sparepart getSparepartTerpilih() {
        int idx = cmbSukuCadang.getSelectedIndex();
        if (idx <= 0 || idx > daftarSparepart.size()) {
            return null;
        }
        return daftarSparepart.get(idx - 1);
    }

    private String resolveSatuan(sparepart sp) {
        if (sp == null || sp.getSatuan() == null || sp.getSatuan().isBlank()) {
            return "pcs";
        }
        return sp.getSatuan();
    }

    private void perbaruiInfoStok() {
        sparepart sp = getSparepartTerpilih();
        if (sp == null) {
            lblStokSekarangValue.setText("0 pcs · min 0");
            return;
        }
        String satuan = resolveSatuan(sp);
        lblStokSekarangValue.setText(sp.getStok() + " " + satuan + " · min " + sp.getStokMinimum());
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

    private void setFieldPlaceholder(JTextField field, String placeholder) {
        field.setForeground(COLOR_PLACEHOLDER);
        field.setText(placeholder);
    }

    private void simpanStokMasuk() {
        sparepart sp = getSparepartTerpilih();
        if (sp == null) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Pilih sparepart terlebih dahulu.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            cmbSukuCadang.requestFocusInWindow();
            return;
        }

        String jumlahRaw = getFieldValue(txtJumlahMasuk, PH_JUMLAH);
        if (jumlahRaw.isEmpty()) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Jumlah masuk wajib diisi.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            txtJumlahMasuk.requestFocusInWindow();
            return;
        }

        int jumlah;
        try {
            jumlah = Integer.parseInt(jumlahRaw);
            if (jumlah <= 0) {
                throw new NumberFormatException("Jumlah harus > 0");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Jumlah masuk harus berupa angka lebih dari 0.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            txtJumlahMasuk.requestFocusInWindow();
            return;
        }

        String keterangan = getFieldValue(txtKeterangan, PH_KETERANGAN);
        if (keterangan.length() > 100) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Keterangan maksimal 100 karakter.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            txtKeterangan.requestFocusInWindow();
            return;
        }

        LocalDate hariIni = LocalDate.now();
        try {
            stokMasukDAO dao = new stokMasukDAO();
            int idPengguna = resolveIdPengguna(dao);

            stokMasuk sm = new stokMasuk();
            sm.setTanggal(hariIni);
            sm.setIdSparepart(sp.getIdSparepart());
            sm.setJumlah(jumlah);
            sm.setIdPengguna(idPengguna);
            sm.setKeterangan(keterangan.isEmpty() ? null : keterangan);

            dao.simpan(sm);

            int stokBaru = sp.getStok() + jumlah;
            String satuan = resolveSatuan(sp);

            muatSparepart(sp.getIdSparepart());
            tampilRiwayat();

            setFieldPlaceholder(txtJumlahMasuk, PH_JUMLAH);
            setFieldPlaceholder(txtKeterangan, PH_KETERANGAN);
            txtTanggalMasuk.setForeground(COLOR_TEXT);
            txtTanggalMasuk.setText(util.tanggalHelper.formatTanggal(hariIni, "dd MMM yyyy"));

            lblStokSetelahLabel.setText("Berhasil disimpan · Stok sekarang");
            lblStokSetelahValue.setText(stokBaru + " " + satuan);
            panelStokSetelah.setVisible(true);
            panelForm.revalidate();
            panelForm.repaint();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Gagal menyimpan stok masuk: " + e.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private int resolveIdPengguna(stokMasukDAO dao) throws SQLException {
        pengguna aktif = util.session.getPengguna();
        if (aktif != null && aktif.getIdPengguna() != null) {
            try {
                return Integer.parseInt(aktif.getIdPengguna());
            } catch (NumberFormatException ignored) {
                // fallback ke pengguna default jika ID bukan angka
            }
        }
        return dao.getDefaultIdPengguna();
    }

    private void resetForm() {
        sedangMemuat = true;
        try {
            if (cmbSukuCadang.getItemCount() > 0) {
                cmbSukuCadang.setSelectedIndex(0);
            }
        } finally {
            sedangMemuat = false;
        }
        lblStokSekarangValue.setText("0 pcs · min 0");
        setFieldPlaceholder(txtJumlahMasuk, PH_JUMLAH);
        setFieldPlaceholder(txtKeterangan, PH_KETERANGAN);
        txtTanggalMasuk.setForeground(COLOR_TEXT);
        txtTanggalMasuk.setText(util.tanggalHelper.formatTanggal(LocalDate.now(), "dd MMM yyyy"));
        panelStokSetelah.setVisible(false);
        panelForm.revalidate();
        panelForm.repaint();
    }

    private void tampilRiwayat() {
        DefaultTableModel model = (DefaultTableModel) tblRiwayat.getModel();
        model.setRowCount(0);
        try {
            List<stokMasuk> daftar = new stokMasukDAO().getAll();
            for (stokMasuk r : daftar) {
                String ket = (r.getKeterangan() == null || r.getKeterangan().isBlank()) ? "-" : r.getKeterangan();
                model.addRow(new Object[]{
                    util.tanggalHelper.formatTanggal(r.getTanggal(), "dd MMM yyyy"),
                    r.getNamaSparepart(),
                    "+" + r.getJumlah(),
                    ket,
                    r.getNamaPengguna()
                });
            }
            lblBadgeRiwayat.setText(daftar.size() + " terbaru");
        } catch (SQLException e) {
            lblBadgeRiwayat.setText("0 terbaru");
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Gagal memuat riwayat stok masuk: " + e.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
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
        panelBody = new javax.swing.JPanel();
        panelForm = new javax.swing.JPanel();
        lblFormTitle = new javax.swing.JLabel();
        lblSukuCadang = new javax.swing.JLabel();
        cmbSukuCadang = new javax.swing.JComboBox<>();
        lblHintCari = new javax.swing.JLabel();
        panelStokSekarang = new javax.swing.JPanel();
        lblStokSekarangLabel = new javax.swing.JLabel();
        lblStokSekarangValue = new javax.swing.JLabel();
        lblJumlahMasuk = new javax.swing.JLabel();
        txtJumlahMasuk = new javax.swing.JTextField();
        panelStokSetelah = new javax.swing.JPanel();
        lblStokSetelahLabel = new javax.swing.JLabel();
        lblStokSetelahValue = new javax.swing.JLabel();
        lblTanggalMasuk = new javax.swing.JLabel();
        txtTanggalMasuk = new javax.swing.JTextField();
        lblKeterangan = new javax.swing.JLabel();
        txtKeterangan = new javax.swing.JTextField();
        btnReset = new javax.swing.JButton();
        btnSimpan = new javax.swing.JButton();
        panelRiwayat = new javax.swing.JPanel();
        lblRiwayatTitle = new javax.swing.JLabel();
        lblBadgeRiwayat = new javax.swing.JLabel();
        scrollRiwayat = new javax.swing.JScrollPane();
        tblRiwayat = new javax.swing.JTable();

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
        lblHeaderTitle.setText("Stok Masuk");

        lblHeaderSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblHeaderSubtitle.setForeground(new java.awt.Color(100, 116, 139));
        lblHeaderSubtitle.setText("Catat penambahan stok sparepart dari pemasok");

        javax.swing.GroupLayout panelHeaderLayout = new javax.swing.GroupLayout(panelHeader);
        panelHeader.setLayout(panelHeaderLayout);
        panelHeaderLayout.setHorizontalGroup(
            panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelHeaderLayout.createSequentialGroup()
                .addGroup(panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblHeaderTitle)
                    .addComponent(lblHeaderSubtitle))
                .addGap(0, 0, Short.MAX_VALUE))
        );
        panelHeaderLayout.setVerticalGroup(
            panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelHeaderLayout.createSequentialGroup()
                .addComponent(lblHeaderTitle)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblHeaderSubtitle)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        panelBody.setBackground(new java.awt.Color(255, 255, 255));

        panelForm.setBackground(new java.awt.Color(255, 255, 255));
        panelForm.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(203, 213, 225), 1, true));
        panelForm.setPreferredSize(new java.awt.Dimension(350, 560));

        lblFormTitle.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblFormTitle.setForeground(new java.awt.Color(15, 23, 42));
        lblFormTitle.setText("Catat Barang Masuk");

        lblSukuCadang.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblSukuCadang.setForeground(new java.awt.Color(71, 85, 105));
        lblSukuCadang.setText("Sparepart *");

        cmbSukuCadang.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cmbSukuCadang.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Pilih sparepart..." }));

        lblHintCari.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        lblHintCari.setForeground(new java.awt.Color(100, 116, 139));
        lblHintCari.setText("Ketik untuk mencari nama atau kode.");

        panelStokSekarang.setBackground(new java.awt.Color(248, 250, 252));
        panelStokSekarang.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(226, 232, 240), 1, true));

        lblStokSekarangLabel.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblStokSekarangLabel.setForeground(new java.awt.Color(100, 116, 139));
        lblStokSekarangLabel.setText("Stok sekarang");

        lblStokSekarangValue.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblStokSekarangValue.setForeground(new java.awt.Color(15, 23, 42));
        lblStokSekarangValue.setText("0 pcs · min 0");

        javax.swing.GroupLayout panelStokSekarangLayout = new javax.swing.GroupLayout(panelStokSekarang);
        panelStokSekarang.setLayout(panelStokSekarangLayout);
        panelStokSekarangLayout.setHorizontalGroup(
            panelStokSekarangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelStokSekarangLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(lblStokSekarangLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblStokSekarangValue)
                .addGap(12, 12, 12))
        );
        panelStokSekarangLayout.setVerticalGroup(
            panelStokSekarangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelStokSekarangLayout.createSequentialGroup()
                .addGap(9, 9, 9)
                .addGroup(panelStokSekarangLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblStokSekarangLabel)
                    .addComponent(lblStokSekarangValue))
                .addGap(9, 9, 9))
        );

        lblJumlahMasuk.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblJumlahMasuk.setForeground(new java.awt.Color(71, 85, 105));
        lblJumlahMasuk.setText("Jumlah masuk *");

        txtJumlahMasuk.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtJumlahMasuk.setForeground(new java.awt.Color(148, 163, 184));
        txtJumlahMasuk.setText("0");

        panelStokSetelah.setBackground(new java.awt.Color(220, 252, 231));
        panelStokSetelah.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(187, 247, 208), 1, true));

        lblStokSetelahLabel.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblStokSetelahLabel.setForeground(new java.awt.Color(21, 128, 61));
        lblStokSetelahLabel.setText("Stok setelah disimpan");

        lblStokSetelahValue.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblStokSetelahValue.setForeground(new java.awt.Color(21, 128, 61));
        lblStokSetelahValue.setText("0 pcs");

        javax.swing.GroupLayout panelStokSetelahLayout = new javax.swing.GroupLayout(panelStokSetelah);
        panelStokSetelah.setLayout(panelStokSetelahLayout);
        panelStokSetelahLayout.setHorizontalGroup(
            panelStokSetelahLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelStokSetelahLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(lblStokSetelahLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblStokSetelahValue)
                .addGap(12, 12, 12))
        );
        panelStokSetelahLayout.setVerticalGroup(
            panelStokSetelahLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelStokSetelahLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(panelStokSetelahLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblStokSetelahLabel)
                    .addComponent(lblStokSetelahValue))
                .addGap(10, 10, 10))
        );

        lblTanggalMasuk.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblTanggalMasuk.setForeground(new java.awt.Color(71, 85, 105));
        lblTanggalMasuk.setText("Tanggal masuk");

        txtTanggalMasuk.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtTanggalMasuk.setForeground(new java.awt.Color(148, 163, 184));
        txtTanggalMasuk.setText("dd MMM yyyy");

        lblKeterangan.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblKeterangan.setForeground(new java.awt.Color(71, 85, 105));
        lblKeterangan.setText("Keterangan / pemasok");

        txtKeterangan.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtKeterangan.setForeground(new java.awt.Color(148, 163, 184));
        txtKeterangan.setText("Contoh: Sales Honda");

        btnReset.setBackground(new java.awt.Color(255, 255, 255));
        btnReset.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnReset.setForeground(new java.awt.Color(51, 65, 85));
        btnReset.setText("Reset");

        btnSimpan.setBackground(new java.awt.Color(37, 99, 235));
        btnSimpan.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnSimpan.setForeground(new java.awt.Color(255, 255, 255));
        btnSimpan.setText("Simpan Stok Masuk");

        javax.swing.GroupLayout panelFormLayout = new javax.swing.GroupLayout(panelForm);
        panelForm.setLayout(panelFormLayout);
        panelFormLayout.setHorizontalGroup(
            panelFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelFormLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(panelFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cmbSukuCadang, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelStokSekarang, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtJumlahMasuk)
                    .addComponent(panelStokSetelah, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtTanggalMasuk)
                    .addComponent(txtKeterangan)
                    .addGroup(panelFormLayout.createSequentialGroup()
                        .addGroup(panelFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblFormTitle)
                            .addComponent(lblSukuCadang)
                            .addComponent(lblHintCari)
                            .addComponent(lblJumlahMasuk)
                            .addComponent(lblTanggalMasuk)
                            .addComponent(lblKeterangan))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(panelFormLayout.createSequentialGroup()
                        .addComponent(btnReset, javax.swing.GroupLayout.PREFERRED_SIZE, 78, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(btnSimpan, javax.swing.GroupLayout.DEFAULT_SIZE, 228, Short.MAX_VALUE)))
                .addGap(16, 16, 16))
        );
        panelFormLayout.setVerticalGroup(
            panelFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelFormLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblFormTitle)
                .addGap(14, 14, 14)
                .addComponent(lblSukuCadang)
                .addGap(4, 4, 4)
                .addComponent(cmbSukuCadang, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(lblHintCari)
                .addGap(12, 12, 12)
                .addComponent(panelStokSekarang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addComponent(lblJumlahMasuk)
                .addGap(4, 4, 4)
                .addComponent(txtJumlahMasuk, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(panelStokSetelah, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addComponent(lblTanggalMasuk)
                .addGap(4, 4, 4)
                .addComponent(txtTanggalMasuk, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lblKeterangan)
                .addGap(4, 4, 4)
                .addComponent(txtKeterangan, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 68, Short.MAX_VALUE)
                .addGroup(panelFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnReset, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(16, 16, 16))
        );

        panelRiwayat.setBackground(new java.awt.Color(255, 255, 255));
        panelRiwayat.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(203, 213, 225), 1, true));

        lblRiwayatTitle.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblRiwayatTitle.setForeground(new java.awt.Color(15, 23, 42));
        lblRiwayatTitle.setText("Riwayat Stok Masuk");

        lblBadgeRiwayat.setBackground(new java.awt.Color(241, 245, 249));
        lblBadgeRiwayat.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblBadgeRiwayat.setForeground(new java.awt.Color(100, 116, 139));
        lblBadgeRiwayat.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblBadgeRiwayat.setText("0 terbaru");
        lblBadgeRiwayat.setOpaque(true);

        tblRiwayat.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Tanggal", "Sparepart", "Jumlah", "Keterangan", "Dicatat oleh"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblRiwayat.setRowHeight(42);
        scrollRiwayat.setViewportView(tblRiwayat);

        javax.swing.GroupLayout panelRiwayatLayout = new javax.swing.GroupLayout(panelRiwayat);
        panelRiwayat.setLayout(panelRiwayatLayout);
        panelRiwayatLayout.setHorizontalGroup(
            panelRiwayatLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelRiwayatLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(panelRiwayatLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollRiwayat, javax.swing.GroupLayout.DEFAULT_SIZE, 540, Short.MAX_VALUE)
                    .addGroup(panelRiwayatLayout.createSequentialGroup()
                        .addComponent(lblRiwayatTitle)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblBadgeRiwayat)))
                .addGap(16, 16, 16))
        );
        panelRiwayatLayout.setVerticalGroup(
            panelRiwayatLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelRiwayatLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(panelRiwayatLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblRiwayatTitle)
                    .addComponent(lblBadgeRiwayat))
                .addGap(14, 14, 14)
                .addComponent(scrollRiwayat, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout panelBodyLayout = new javax.swing.GroupLayout(panelBody);
        panelBody.setLayout(panelBodyLayout);
        panelBodyLayout.setHorizontalGroup(
            panelBodyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelBodyLayout.createSequentialGroup()
                .addComponent(panelForm, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addComponent(panelRiwayat, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelBodyLayout.setVerticalGroup(
            panelBodyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panelForm, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(panelRiwayat, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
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
        java.awt.EventQueue.invokeLater(() -> new stokMasukForm().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnKeluar;
    private javax.swing.JButton btnNavDashboard;
    private javax.swing.JButton btnNavKasir;
    private javax.swing.JButton btnNavLaporan;
    private javax.swing.JButton btnNavLayanan;
    private javax.swing.JButton btnNavMekanik;
    private javax.swing.JButton btnNavSparepart;
    private javax.swing.JButton btnNavStok;
    private javax.swing.JButton btnReset;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JComboBox<String> cmbSukuCadang;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel lblAdmin;
    private javax.swing.JLabel lblBadgeRiwayat;
    private javax.swing.JLabel lblData;
    private javax.swing.JLabel lblFormTitle;
    private javax.swing.JLabel lblHeaderSubtitle;
    private javax.swing.JLabel lblHeaderTitle;
    private javax.swing.JLabel lblHintCari;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblJumlahMasuk;
    private javax.swing.JLabel lblKeterangan;
    private javax.swing.JLabel lblMenu;
    private javax.swing.JLabel lblRiwayatTitle;
    private javax.swing.JLabel lblStokSekarangLabel;
    private javax.swing.JLabel lblStokSekarangValue;
    private javax.swing.JLabel lblStokSetelahLabel;
    private javax.swing.JLabel lblStokSetelahValue;
    private javax.swing.JLabel lblSubJudul;
    private javax.swing.JLabel lblSukuCadang;
    private javax.swing.JLabel lblTanggalMasuk;
    private javax.swing.JPanel panelBody;
    private javax.swing.JPanel panelForm;
    private javax.swing.JPanel panelHeader;
    private javax.swing.JPanel panelKonten;
    private javax.swing.JPanel panelRiwayat;
    private javax.swing.JPanel panelStokSekarang;
    private javax.swing.JPanel panelStokSetelah;
    private javax.swing.JScrollPane scrollRiwayat;
    private javax.swing.JPanel sideBar;
    private javax.swing.JTable tblRiwayat;
    private javax.swing.JTextField txtJumlahMasuk;
    private javax.swing.JTextField txtKeterangan;
    private javax.swing.JTextField txtTanggalMasuk;
    // End of variables declaration//GEN-END:variables
}
