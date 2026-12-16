package view.kasir;

import dao.kategoriSparepartDAO;
import dao.sparepartDAO;
import java.awt.Color;
import java.awt.event.KeyEvent;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.KeyStroke;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import model.kategoriSparepart;
import model.sparepart;

public class sparepartForm extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(sparepartForm.class.getName());
    private static final String PH_CARI_BARANG = "Cari nama atau kode barang...";
    private static final String SEMUA_KATEGORI = "Semua kategori";
    private static final String SEMUA_STATUS = "Semua status";
    private static final Color COLOR_PLACEHOLDER = new Color(148, 163, 184);

    private List<sparepart> daftarSparepart = Collections.emptyList();
    private boolean sedangMemuat = false;

    public sparepartForm() {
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
        util.sidebarHelper.setMenuAktif(btnNavSparepart, navButtons);
        styleSparepartUI();
        muatKategori();
        pasangFilterListener();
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
        java.awt.Color bg = new java.awt.Color(251, 249, 244);
        java.awt.Color fg = new java.awt.Color(30, 28, 25);
        java.awt.Color hover = new java.awt.Color(233, 227, 214);
        java.awt.Color garis = new java.awt.Color(216, 209, 194);
        java.awt.Cursor hand = java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR);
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

    private void styleSparepartUI() {
        btnKeluar.setBackground(new java.awt.Color(251, 249, 244));
        btnKeluar.setForeground(new java.awt.Color(163, 40, 24));
        btnKeluar.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(163, 40, 24), 1, false));
        btnKeluar.setBorderPainted(true);
        btnKeluar.setFocusPainted(false);
        btnKeluar.setOpaque(true);
        btnKeluar.setContentAreaFilled(true);
        btnKeluar.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        styleComboBox(cmbKategori, cmbStatus);
        attachPlaceholder(txtCariBarang, PH_CARI_BARANG);
        txtCariBarang.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createLineBorder(new java.awt.Color(203, 213, 225), 1, true),
            javax.swing.BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));

        styleSparepartTable();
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

    private void styleSparepartTable() {
        scrollSparepart.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240), 1, true));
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
        tblSparepart.setSelectionBackground(new java.awt.Color(248, 250, 252));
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
                javax.swing.BorderFactory.createEmptyBorder(0, 12, 0, 12)
            ));
            int align = javax.swing.SwingConstants.LEFT;
            if (column == 3 || column == 4) {
                align = javax.swing.SwingConstants.RIGHT;
            } else if (column == 5) {
                align = javax.swing.SwingConstants.CENTER;
            }
            lbl.setHorizontalAlignment(align);
            return lbl;
        });

        javax.swing.table.TableColumnModel cols = tblSparepart.getColumnModel();
        cols.getColumn(0).setPreferredWidth(85);
        cols.getColumn(0).setMaxWidth(110);
        cols.getColumn(1).setPreferredWidth(280);
        cols.getColumn(2).setPreferredWidth(140);
        cols.getColumn(3).setPreferredWidth(110);
        cols.getColumn(4).setPreferredWidth(90);
        cols.getColumn(5).setPreferredWidth(100);
        cols.getColumn(5).setMaxWidth(120);

        cols.getColumn(0).setCellRenderer(createTextRenderer(javax.swing.SwingConstants.LEFT, new java.awt.Color(51, 65, 85)));
        cols.getColumn(1).setCellRenderer(createTextRenderer(javax.swing.SwingConstants.LEFT, new java.awt.Color(15, 23, 42)));
        cols.getColumn(2).setCellRenderer(createTextRenderer(javax.swing.SwingConstants.LEFT, new java.awt.Color(51, 65, 85)));
        cols.getColumn(3).setCellRenderer(createTextRenderer(javax.swing.SwingConstants.RIGHT, new java.awt.Color(15, 23, 42)));
        cols.getColumn(4).setCellRenderer(createTextRenderer(javax.swing.SwingConstants.RIGHT, new java.awt.Color(15, 23, 42)));
        cols.getColumn(5).setCellRenderer(createStatusBadgeRenderer());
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
            if ("Habis".equalsIgnoreCase(status)) {
                badge.setBackground(new java.awt.Color(254, 226, 226));
                badge.setForeground(new java.awt.Color(220, 38, 38));
            } else if ("Menipis".equalsIgnoreCase(status)) {
                badge.setBackground(new java.awt.Color(254, 243, 199));
                badge.setForeground(new java.awt.Color(180, 83, 9));
            } else {
                badge.setBackground(new java.awt.Color(220, 252, 231));
                badge.setForeground(new java.awt.Color(22, 163, 74));
            }
            wrapper.add(badge);
            return wrapper;
        };
    }

    private void muatKategori() {
        sedangMemuat = true;
        try {
            DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
            model.addElement(SEMUA_KATEGORI);
            for (kategoriSparepart k : new kategoriSparepartDAO().getAll()) {
                if (k.getNamaKategori() != null && !k.getNamaKategori().isBlank()) {
                    model.addElement(k.getNamaKategori());
                }
            }
            cmbKategori.setModel(model);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(getWindowAktif(), "Gagal memuat kategori: " + e.getMessage());
        } finally {
            sedangMemuat = false;
        }
    }

    private void tampilData() {
        try {
            daftarSparepart = new sparepartDAO().getAllWithKategori();
            terapkanFilter();
        } catch (SQLException e) {
            daftarSparepart = Collections.emptyList();
            ((DefaultTableModel) tblSparepart.getModel()).setRowCount(0);
            JOptionPane.showMessageDialog(getWindowAktif(), "Gagal memuat data sparepart: " + e.getMessage());
        }
    }

    private java.awt.Window getWindowAktif() {
        java.awt.Window w = javax.swing.SwingUtilities.getWindowAncestor(panelKonten);
        return (w != null && w.isDisplayable()) ? w : null;
    }

    private void pasangFilterListener() {
        txtCariBarang.addActionListener(e -> terapkanFilter());
        txtCariBarang.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { terapkanFilter(); }
            @Override
            public void removeUpdate(DocumentEvent e) { terapkanFilter(); }
            @Override
            public void changedUpdate(DocumentEvent e) { terapkanFilter(); }
        });

        cmbKategori.addActionListener(e -> {
            if (!sedangMemuat) {
                terapkanFilter();
            }
        });
        cmbStatus.addActionListener(e -> {
            if (!sedangMemuat) {
                terapkanFilter();
            }
        });

        getRootPane().registerKeyboardAction(e -> {
            txtCariBarang.requestFocusInWindow();
            txtCariBarang.selectAll();
        }, KeyStroke.getKeyStroke(KeyEvent.VK_F, KeyEvent.CTRL_DOWN_MASK), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private String getKeywordCari() {
        String teks = txtCariBarang.getText();
        if (teks == null) {
            return "";
        }
        if (PH_CARI_BARANG.equals(teks) && COLOR_PLACEHOLDER.equals(txtCariBarang.getForeground())) {
            return "";
        }
        return teks.trim().toLowerCase(Locale.ROOT);
    }

    private void terapkanFilter() {
        String keyword = getKeywordCari();
        Object katObj = cmbKategori.getSelectedItem();
        String kategoriDipilih = katObj == null ? SEMUA_KATEGORI : katObj.toString();
        Object statusObj = cmbStatus.getSelectedItem();
        String statusDipilih = statusObj == null ? SEMUA_STATUS : statusObj.toString();

        DefaultTableModel model = (DefaultTableModel) tblSparepart.getModel();
        model.setRowCount(0);

        for (sparepart sp : daftarSparepart) {
            String kodeStr = String.valueOf(sp.getIdSparepart());
            String nama = sp.getNamaSparepart() == null ? "" : sp.getNamaSparepart();
            String kategori = sp.getNamaKategori() == null || sp.getNamaKategori().isBlank()
                    ? "-"
                    : sp.getNamaKategori();
            String status = sp.getStatusStok();

            boolean cocokCari = keyword.isEmpty()
                    || kodeStr.toLowerCase(Locale.ROOT).contains(keyword)
                    || nama.toLowerCase(Locale.ROOT).contains(keyword)
                    || kategori.toLowerCase(Locale.ROOT).contains(keyword);

            boolean cocokKategori = SEMUA_KATEGORI.equalsIgnoreCase(kategoriDipilih)
                    || kategori.equalsIgnoreCase(kategoriDipilih);

            boolean cocokStatus = SEMUA_STATUS.equalsIgnoreCase(statusDipilih)
                    || status.equalsIgnoreCase(statusDipilih);

            if (cocokCari && cocokKategori && cocokStatus) {
                model.addRow(new Object[] {
                    sp.getIdSparepart(),
                    nama,
                    kategori,
                    util.formatHelper.rupiah(sp.getHargaJual()),
                    sp.getStok(),
                    status
                });
            }
        }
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
        panelMainCard = new javax.swing.JPanel();
        txtCariBarang = new javax.swing.JTextField();
        cmbKategori = new javax.swing.JComboBox<>();
        cmbStatus = new javax.swing.JComboBox<>();
        scrollSparepart = new javax.swing.JScrollPane();
        tblSparepart = new javax.swing.JTable();
        panelInfoReadOnly = new javax.swing.JPanel();
        lblInfoReadOnly = new javax.swing.JLabel();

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
        lblHeaderTitle.setText("Stok Sparepart");

        lblHeaderSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblHeaderSubtitle.setForeground(new java.awt.Color(100, 116, 139));
        lblHeaderSubtitle.setText("Cari barang dan cek sisa stok");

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

        panelMainCard.setBackground(new java.awt.Color(255, 255, 255));
        panelMainCard.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(203, 213, 225), 1, true));

        txtCariBarang.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtCariBarang.setForeground(new java.awt.Color(148, 163, 184));
        txtCariBarang.setText("Cari nama atau kode barang...  (Ctrl+F)");

        cmbKategori.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cmbKategori.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua kategori", "Pelumasan", "Filter", "Pengereman", "Kelistrikan", "Transmisi" }));

        cmbStatus.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua status", "Aman", "Menipis", "Habis" }));

        tblSparepart.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Kode", "Nama sparepart", "Kategori", "Harga jual", "Sisa stok", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollSparepart.setViewportView(tblSparepart);

        panelInfoReadOnly.setBackground(new java.awt.Color(248, 250, 252));
        panelInfoReadOnly.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(226, 232, 240), 1, true));

        lblInfoReadOnly.setForeground(new java.awt.Color(100, 116, 139));
        lblInfoReadOnly.setText("Mode lihat saja. Penambahan, perubahan harga, dan penghapusan barang dilakukan oleh Pemilik.");

        javax.swing.GroupLayout panelInfoReadOnlyLayout = new javax.swing.GroupLayout(panelInfoReadOnly);
        panelInfoReadOnly.setLayout(panelInfoReadOnlyLayout);
        panelInfoReadOnlyLayout.setHorizontalGroup(
            panelInfoReadOnlyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelInfoReadOnlyLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(lblInfoReadOnly, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(14, 14, 14))
        );
        panelInfoReadOnlyLayout.setVerticalGroup(
            panelInfoReadOnlyLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelInfoReadOnlyLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(lblInfoReadOnly)
                .addGap(12, 12, 12))
        );

        javax.swing.GroupLayout panelMainCardLayout = new javax.swing.GroupLayout(panelMainCard);
        panelMainCard.setLayout(panelMainCardLayout);
        panelMainCardLayout.setHorizontalGroup(
            panelMainCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelMainCardLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(panelMainCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelMainCardLayout.createSequentialGroup()
                        .addComponent(txtCariBarang, javax.swing.GroupLayout.DEFAULT_SIZE, 578, Short.MAX_VALUE)
                        .addGap(10, 10, 10)
                        .addComponent(cmbKategori, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(cmbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 144, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(scrollSparepart, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addComponent(panelInfoReadOnly, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18))
        );
        panelMainCardLayout.setVerticalGroup(
            panelMainCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelMainCardLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(panelMainCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtCariBarang, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbKategori, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(16, 16, 16)
                .addComponent(scrollSparepart, javax.swing.GroupLayout.DEFAULT_SIZE, 434, Short.MAX_VALUE)
                .addGap(14, 14, 14)
                .addComponent(panelInfoReadOnly, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18))
        );

        javax.swing.GroupLayout panelKontenLayout = new javax.swing.GroupLayout(panelKonten);
        panelKonten.setLayout(panelKontenLayout);
        panelKontenLayout.setHorizontalGroup(
            panelKontenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelKontenLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(panelKontenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(panelHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelMainCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(24, 24, 24))
        );
        panelKontenLayout.setVerticalGroup(
            panelKontenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelKontenLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(panelHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(panelMainCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(20, 20, 20))
        );

        getContentPane().add(panelKonten, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents


    public static void main(String args[]) {

        java.awt.EventQueue.invokeLater(() -> new sparepartForm().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnKeluar;
    private javax.swing.JButton btnNavDashboard;
    private javax.swing.JButton btnNavKendaraan;
    private javax.swing.JButton btnNavRiwayat;
    private javax.swing.JButton btnNavSparepart;
    private javax.swing.JButton btnNavTransaksi;
    private javax.swing.JComboBox<String> cmbKategori;
    private javax.swing.JComboBox<String> cmbStatus;
    private javax.swing.JLabel lblData;
    private javax.swing.JLabel lblHeaderSubtitle;
    private javax.swing.JLabel lblHeaderTitle;
    private javax.swing.JLabel lblInfoReadOnly;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblNamaPengguna;
    private javax.swing.JLabel lblPeranPengguna;
    private javax.swing.JLabel lblSubJudul;
    private javax.swing.JLabel lblUtama;
    private javax.swing.JPanel panelHeader;
    private javax.swing.JPanel panelInfoReadOnly;
    private javax.swing.JPanel panelKonten;
    private javax.swing.JPanel panelMainCard;
    private javax.swing.JScrollPane scrollSparepart;
    private javax.swing.JPanel sideBar;
    private javax.swing.JTable tblSparepart;
    private javax.swing.JTextField txtCariBarang;
    // End of variables declaration//GEN-END:variables
}
