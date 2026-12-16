package view.kasir;


public class riwayatForm extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(riwayatForm.class.getName());
    private static final String PH_CARI_PLAT = "Cari plat nomor kendaraan (cth: E 1234 YAF)...";

    public riwayatForm() {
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
        util.sidebarHelper.setMenuAktif(btnNavRiwayat, navButtons);
        styleRiwayatUI();
        btnCari.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        btnCari.addActionListener(e -> tampilRiwayat(getKeywordPlat()));
        txtCariPlat.addActionListener(e -> tampilRiwayat(getKeywordPlat()));
        tampilRiwayat("");
    }

    private String getKeywordPlat() {
        String teks = txtCariPlat.getText();
        if (teks == null) {
            return "";
        }
        java.awt.Color placeholderColor = new java.awt.Color(148, 163, 184);
        if (PH_CARI_PLAT.equals(teks) && placeholderColor.equals(txtCariPlat.getForeground())) {
            return "";
        }
        return teks.trim();
    }

    private void tampilRiwayat(String keywordPlat) {
        javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) tblRiwayat.getModel();
        model.setRowCount(0);

        Integer idKasir = util.session.getIdPenggunaAktif();
        if (idKasir == null) {
            return;
        }

        try {
            java.util.List<dao.transaksiDAO.RiwayatTransaksi> daftar =
                    new dao.transaksiDAO().getRiwayatByPengguna(idKasir, keywordPlat);

            for (dao.transaksiDAO.RiwayatTransaksi r : daftar) {
                model.addRow(new Object[] {
                    util.tanggalHelper.formatTanggal(r.getTanggal(), "dd MMM yyyy"),
                    r.getNoTransaksi(),
                    r.getLayanan(),
                    r.getSparepart(),
                    r.getNamaMekanik(),
                    util.formatHelper.rupiah(r.getTotal()),
                    "Nota"
                });
            }
        } catch (java.sql.SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(getWindowAktif(), "Gagal memuat riwayat transaksi: " + e.getMessage());
        }
    }

    private java.awt.Window getWindowAktif() {
        java.awt.Window w = javax.swing.SwingUtilities.getWindowAncestor(panelKonten);
        return (w != null && w.isDisplayable()) ? w : null;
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

    private void styleRiwayatUI() {
        btnKeluar.setBackground(new java.awt.Color(251, 249, 244));
        btnKeluar.setForeground(new java.awt.Color(163, 40, 24));
        btnKeluar.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(163, 40, 24), 1, false));
        btnKeluar.setBorderPainted(true);
        btnKeluar.setFocusPainted(false);
        btnKeluar.setOpaque(true);
        btnKeluar.setContentAreaFilled(true);
        btnKeluar.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));

        btnCari.setBackground(new java.awt.Color(251, 249, 244));
        btnCari.setForeground(new java.awt.Color(30, 28, 25));
        btnCari.setFocusPainted(false);
        btnCari.setBorderPainted(true);
        btnCari.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(30, 28, 25), 1, false));
        btnCari.setOpaque(true);
        btnCari.setContentAreaFilled(true);

        panelKendaraanRingkas.setVisible(false);
        panelMainCard.removeAll();
        javax.swing.GroupLayout mainCardLayout = new javax.swing.GroupLayout(panelMainCard);
        panelMainCard.setLayout(mainCardLayout);
        mainCardLayout.setHorizontalGroup(
            mainCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainCardLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(mainCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(mainCardLayout.createSequentialGroup()
                        .addComponent(txtCariPlat, javax.swing.GroupLayout.DEFAULT_SIZE, 816, Short.MAX_VALUE)
                        .addGap(10, 10, 10)
                        .addComponent(btnCari, javax.swing.GroupLayout.PREFERRED_SIZE, 76, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(scrollRiwayat, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addComponent(lblCatatan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18))
        );
        mainCardLayout.setVerticalGroup(
            mainCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainCardLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(mainCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtCariPlat, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCari, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14)
                .addComponent(scrollRiwayat, javax.swing.GroupLayout.DEFAULT_SIZE, 380, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(lblCatatan)
                .addGap(18, 18, 18))
        );

        attachPlaceholder(txtCariPlat, PH_CARI_PLAT);
        txtCariPlat.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createLineBorder(new java.awt.Color(203, 213, 225), 1, true),
            javax.swing.BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));

        styleRiwayatTable();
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

    private void styleRiwayatTable() {
        scrollRiwayat.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240), 1, true));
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
            lbl.setHorizontalAlignment(column == 5 ? javax.swing.SwingConstants.RIGHT : javax.swing.SwingConstants.LEFT);
            return lbl;
        });

        javax.swing.table.TableColumnModel cols = tblRiwayat.getColumnModel();
        cols.getColumn(0).setPreferredWidth(105);
        cols.getColumn(1).setPreferredWidth(145);
        cols.getColumn(2).setPreferredWidth(160);
        cols.getColumn(3).setPreferredWidth(175);
        cols.getColumn(4).setPreferredWidth(130);
        cols.getColumn(5).setPreferredWidth(110);
        cols.getColumn(6).setPreferredWidth(65);
        cols.getColumn(6).setMaxWidth(80);

        cols.getColumn(0).setCellRenderer(createCellRenderer(javax.swing.SwingConstants.LEFT, new java.awt.Color(51, 65, 85), false));
        cols.getColumn(1).setCellRenderer(createCellRenderer(javax.swing.SwingConstants.LEFT, new java.awt.Color(51, 65, 85), false));
        cols.getColumn(2).setCellRenderer(createCellRenderer(javax.swing.SwingConstants.LEFT, new java.awt.Color(15, 23, 42), false));
        cols.getColumn(3).setCellRenderer(createCellRenderer(javax.swing.SwingConstants.LEFT, new java.awt.Color(51, 65, 85), false));
        cols.getColumn(4).setCellRenderer(createCellRenderer(javax.swing.SwingConstants.LEFT, new java.awt.Color(51, 65, 85), false));
        cols.getColumn(5).setCellRenderer(createCellRenderer(javax.swing.SwingConstants.RIGHT, new java.awt.Color(15, 23, 42), false));
        cols.getColumn(6).setCellRenderer(createCellRenderer(javax.swing.SwingConstants.CENTER, new java.awt.Color(37, 99, 235), false));
        util.notaDialogHelper.pasangKlikNota(tblRiwayat, this, 1, 6);
    }

    private javax.swing.table.TableCellRenderer createCellRenderer(int alignment, java.awt.Color color, boolean bold) {
        return (table, value, isSelected, hasFocus, row, column) -> {
            javax.swing.JLabel lbl = new javax.swing.JLabel(value == null ? "" : value.toString());
            lbl.setOpaque(true);
            lbl.setBackground(isSelected ? table.getSelectionBackground() : java.awt.Color.WHITE);
            lbl.setForeground(color);
            lbl.setFont(new java.awt.Font("Segoe UI", bold ? java.awt.Font.BOLD : java.awt.Font.PLAIN, 13));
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
        txtCariPlat = new javax.swing.JTextField();
        btnCari = new javax.swing.JButton();
        panelKendaraanRingkas = new javax.swing.JPanel();
        lblNamaKendaraan = new javax.swing.JLabel();
        lblInfoPemilik = new javax.swing.JLabel();
        lblBadgeServisTerakhir = new javax.swing.JLabel();
        lblJumlahServis = new javax.swing.JLabel();
        scrollRiwayat = new javax.swing.JScrollPane();
        tblRiwayat = new javax.swing.JTable();
        lblCatatan = new javax.swing.JLabel();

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
        lblHeaderTitle.setText("Riwayat Servis");

        lblHeaderSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblHeaderSubtitle.setForeground(new java.awt.Color(100, 116, 139));
        lblHeaderSubtitle.setText("Telusuri servis yang pernah dilakukan per kendaraan");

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

        txtCariPlat.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtCariPlat.setForeground(new java.awt.Color(148, 163, 184));
        txtCariPlat.setText("Cari plat nomor kendaraan (cth: E 1234 YAF)...");

        btnCari.setBackground(new java.awt.Color(37, 99, 235));
        btnCari.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnCari.setForeground(new java.awt.Color(255, 255, 255));
        btnCari.setText("Cari");

        panelKendaraanRingkas.setBackground(new java.awt.Color(248, 250, 252));
        panelKendaraanRingkas.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(226, 232, 240), 1, true));

        lblNamaKendaraan.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblNamaKendaraan.setForeground(new java.awt.Color(100, 116, 139));
        lblNamaKendaraan.setText("Belum ada kendaraan dipilih");

        lblInfoPemilik.setForeground(new java.awt.Color(100, 116, 139));
        lblInfoPemilik.setText("- · Pemilik: - · -");

        lblBadgeServisTerakhir.setBackground(new java.awt.Color(219, 234, 254));
        lblBadgeServisTerakhir.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblBadgeServisTerakhir.setForeground(new java.awt.Color(29, 78, 216));
        lblBadgeServisTerakhir.setText("Servis terakhir: -");
        lblBadgeServisTerakhir.setOpaque(true);

        lblJumlahServis.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblJumlahServis.setForeground(new java.awt.Color(51, 65, 85));
        lblJumlahServis.setText("0 kali servis");

        javax.swing.GroupLayout panelKendaraanRingkasLayout = new javax.swing.GroupLayout(panelKendaraanRingkas);
        panelKendaraanRingkas.setLayout(panelKendaraanRingkasLayout);
        panelKendaraanRingkasLayout.setHorizontalGroup(
            panelKendaraanRingkasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelKendaraanRingkasLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(panelKendaraanRingkasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblNamaKendaraan)
                    .addComponent(lblInfoPemilik))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblBadgeServisTerakhir)
                .addGap(12, 12, 12)
                .addComponent(lblJumlahServis)
                .addGap(16, 16, 16))
        );
        panelKendaraanRingkasLayout.setVerticalGroup(
            panelKendaraanRingkasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelKendaraanRingkasLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(panelKendaraanRingkasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addGroup(panelKendaraanRingkasLayout.createSequentialGroup()
                        .addComponent(lblNamaKendaraan)
                        .addGap(4, 4, 4)
                        .addComponent(lblInfoPemilik))
                    .addComponent(lblBadgeServisTerakhir)
                    .addComponent(lblJumlahServis))
                .addGap(14, 14, 14))
        );

        tblRiwayat.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Tanggal", "No. Transaksi", "Layanan", "Sparepart", "Mekanik", "Total", ""
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollRiwayat.setViewportView(tblRiwayat);

        lblCatatan.setForeground(new java.awt.Color(100, 116, 139));
        lblCatatan.setText("Urut dari yang terbaru. Plat belum pernah servis? Tampilkan: \"Belum ada riwayat servis untuk kendaraan ini.\"");

        javax.swing.GroupLayout panelMainCardLayout = new javax.swing.GroupLayout(panelMainCard);
        panelMainCard.setLayout(panelMainCardLayout);
        panelMainCardLayout.setHorizontalGroup(
            panelMainCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelMainCardLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(panelMainCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelMainCardLayout.createSequentialGroup()
                        .addComponent(txtCariPlat, javax.swing.GroupLayout.DEFAULT_SIZE, 816, Short.MAX_VALUE)
                        .addGap(10, 10, 10)
                        .addComponent(btnCari, javax.swing.GroupLayout.PREFERRED_SIZE, 76, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(panelKendaraanRingkas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(scrollRiwayat, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addComponent(lblCatatan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18))
        );
        panelMainCardLayout.setVerticalGroup(
            panelMainCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelMainCardLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(panelMainCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtCariPlat, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCari, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14)
                .addComponent(panelKendaraanRingkas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addComponent(scrollRiwayat, javax.swing.GroupLayout.DEFAULT_SIZE, 380, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(lblCatatan)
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

        java.awt.EventQueue.invokeLater(() -> new riwayatForm().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCari;
    private javax.swing.JButton btnKeluar;
    private javax.swing.JButton btnNavDashboard;
    private javax.swing.JButton btnNavKendaraan;
    private javax.swing.JButton btnNavRiwayat;
    private javax.swing.JButton btnNavSparepart;
    private javax.swing.JButton btnNavTransaksi;
    private javax.swing.JLabel lblBadgeServisTerakhir;
    private javax.swing.JLabel lblCatatan;
    private javax.swing.JLabel lblData;
    private javax.swing.JLabel lblHeaderSubtitle;
    private javax.swing.JLabel lblHeaderTitle;
    private javax.swing.JLabel lblInfoPemilik;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblJumlahServis;
    private javax.swing.JLabel lblNamaKendaraan;
    private javax.swing.JLabel lblNamaPengguna;
    private javax.swing.JLabel lblPeranPengguna;
    private javax.swing.JLabel lblSubJudul;
    private javax.swing.JLabel lblUtama;
    private javax.swing.JPanel panelHeader;
    private javax.swing.JPanel panelKendaraanRingkas;
    private javax.swing.JPanel panelKonten;
    private javax.swing.JPanel panelMainCard;
    private javax.swing.JScrollPane scrollRiwayat;
    private javax.swing.JPanel sideBar;
    private javax.swing.JTable tblRiwayat;
    private javax.swing.JTextField txtCariPlat;
    // End of variables declaration//GEN-END:variables
}
