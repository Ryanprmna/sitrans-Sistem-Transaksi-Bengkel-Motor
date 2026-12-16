package view.kasir;

public class dashboardForm extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(dashboardForm.class.getName());

    public dashboardForm() {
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
        util.sidebarHelper.setMenuAktif(btnNavDashboard, navButtons);
        styleKasirDashboardUI();
        lblTanggal.setText(util.tanggalHelper.getTanggalHariIni());
        btnTransaksiBaru.addActionListener(e -> util.navigasiHelper.pindah(e, new view.kasir.transaksiForm()));
        view.kasir.navigasiKasir.pasangLink(lblLihatStok, view.kasir.sparepartForm::new);
        view.kasir.navigasiKasir.pasangLink(lblLihatTransaksi, view.kasir.riwayatForm::new);
        tampilStokMenipis();
        tampilRingkasanKasir();
        tampilTransaksiKasir();
    }

    private void tampilStokMenipis() {
        javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) tblStokMenipis.getModel();
        model.setRowCount(0);
        try {
            java.util.List<model.sparepart> daftar = new dao.sparepartDAO().getStokMenipis();
            for (model.sparepart sp : daftar) {
                model.addRow(new Object[] {
                    sp.getIdSparepart(),
                    sp.getNamaSparepart(),
                    sp.getStok(),
                    sp.getStokMinimum(),
                    sp.getStatusStok()
                });
            }
            lblBadgeStok.setText(daftar.size() + " item");
        } catch (java.sql.SQLException e) {
            lblBadgeStok.setText("0 item");
            javax.swing.JOptionPane.showMessageDialog(getWindowAktif(), "Gagal memuat stok menipis: " + e.getMessage());
        }
    }

    private void tampilRingkasanKasir() {
        Integer idKasir = util.session.getIdPenggunaAktif();
        if (idKasir == null) {
            lblTransaksiValue.setText("0");
            return;
        }
        try {
            dao.transaksiDAO.RingkasanHarian ringkasan =
                    new dao.transaksiDAO().getRingkasanHarianByPengguna(java.time.LocalDate.now(), idKasir);
            lblTransaksiValue.setText(String.valueOf(ringkasan.getJumlahTransaksi()));
        } catch (java.sql.SQLException e) {
            lblTransaksiValue.setText("0");
            javax.swing.JOptionPane.showMessageDialog(getWindowAktif(), "Gagal memuat ringkasan transaksi: " + e.getMessage());
        }
    }

    private void tampilTransaksiKasir() {
        javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) tblTransaksi.getModel();
        model.setRowCount(0);
        Integer idKasir = util.session.getIdPenggunaAktif();
        if (idKasir == null) {
            return;
        }
        try {
            java.util.List<model.transaksiRingkas> daftar =
                    new dao.transaksiDAO().getTerakhirByTanggalDanPengguna(java.time.LocalDate.now(), idKasir, 5);
            for (model.transaksiRingkas t : daftar) {
                model.addRow(new Object[] {
                    t.getNoTransaksi(),
                    util.tanggalHelper.formatTanggal(t.getTanggal(), "dd MMM"),
                    t.getJumlahItem(),
                    util.formatHelper.rupiah(t.getTotal()),
                    "Nota"
                });
            }
        } catch (java.sql.SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(getWindowAktif(), "Gagal memuat transaksi kasir: " + e.getMessage());
        }
    }

    private java.awt.Window getWindowAktif() {
        java.awt.Window w = javax.swing.SwingUtilities.getWindowAncestor(panelKonten);
        return (w != null && w.isDisplayable()) ? w : null;
    }

    private void styleNavButton(javax.swing.JButton btn) {
        btn.setBackground(new java.awt.Color(255, 255, 255));
        btn.setForeground(new java.awt.Color(30, 28, 25));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
    }

    private void styleKasirDashboardUI() {
        btnKeluar.setBackground(new java.awt.Color(251, 249, 244));
        btnKeluar.setForeground(new java.awt.Color(163, 40, 24));
        btnKeluar.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(163, 40, 24), 1, false));
        btnKeluar.setBorderPainted(true);
        btnKeluar.setFocusPainted(false);
        btnKeluar.setOpaque(true);
        btnKeluar.setContentAreaFilled(true);
        btnKeluar.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));

        btnTransaksiBaru.setBackground(new java.awt.Color(30, 28, 25));
        btnTransaksiBaru.setForeground(new java.awt.Color(243, 239, 231));
        btnTransaksiBaru.setFocusPainted(false);
        btnTransaksiBaru.setBorderPainted(false);
        btnTransaksiBaru.setOpaque(true);
        btnTransaksiBaru.setContentAreaFilled(true);

        lblBadgeStok.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 10, 4, 10));

        java.awt.Cursor handCursor = java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR);
        lblLihatStok.setCursor(handCursor);
        lblLihatTransaksi.setCursor(handCursor);

        styleTable(tblStokMenipis, scrollStok);
        styleTable(tblTransaksi, scrollTransaksi);

        javax.swing.table.TableColumnModel stokCols = tblStokMenipis.getColumnModel();
        stokCols.getColumn(0).setPreferredWidth(75);
        stokCols.getColumn(0).setMaxWidth(95);
        stokCols.getColumn(1).setPreferredWidth(180);
        stokCols.getColumn(2).setPreferredWidth(55);
        stokCols.getColumn(2).setMaxWidth(70);
        stokCols.getColumn(3).setPreferredWidth(55);
        stokCols.getColumn(3).setMaxWidth(70);
        stokCols.getColumn(4).setPreferredWidth(95);
        stokCols.getColumn(4).setMaxWidth(115);

        stokCols.getColumn(0).setCellRenderer(createTextRenderer(javax.swing.SwingConstants.LEFT, new java.awt.Color(71, 85, 105), false));
        stokCols.getColumn(1).setCellRenderer(createTextRenderer(javax.swing.SwingConstants.LEFT, new java.awt.Color(15, 23, 42), false));
        stokCols.getColumn(2).setCellRenderer(createTextRenderer(javax.swing.SwingConstants.RIGHT, new java.awt.Color(15, 23, 42), false));
        stokCols.getColumn(3).setCellRenderer(createTextRenderer(javax.swing.SwingConstants.RIGHT, new java.awt.Color(15, 23, 42), false));
        stokCols.getColumn(4).setCellRenderer(createStatusBadgeRenderer());

        javax.swing.table.TableColumnModel trxCols = tblTransaksi.getColumnModel();
        trxCols.getColumn(0).setPreferredWidth(105);
        trxCols.getColumn(1).setPreferredWidth(65);
        trxCols.getColumn(2).setPreferredWidth(50);
        trxCols.getColumn(2).setMaxWidth(70);
        trxCols.getColumn(3).setPreferredWidth(110);
        trxCols.getColumn(4).setPreferredWidth(60);
        trxCols.getColumn(4).setMaxWidth(75);

        trxCols.getColumn(0).setCellRenderer(createTextRenderer(javax.swing.SwingConstants.LEFT, new java.awt.Color(51, 65, 85), false));
        trxCols.getColumn(1).setCellRenderer(createTextRenderer(javax.swing.SwingConstants.LEFT, new java.awt.Color(15, 23, 42), true));
        trxCols.getColumn(2).setCellRenderer(createTextRenderer(javax.swing.SwingConstants.RIGHT, new java.awt.Color(51, 65, 85), false));
        trxCols.getColumn(3).setCellRenderer(createTextRenderer(javax.swing.SwingConstants.RIGHT, new java.awt.Color(15, 23, 42), false));
        trxCols.getColumn(4).setCellRenderer(createTextRenderer(javax.swing.SwingConstants.CENTER, new java.awt.Color(37, 99, 235), false));
        util.notaDialogHelper.pasangKlikNota(tblTransaksi, this, 0, 4);
    }

    private void styleTable(javax.swing.JTable table, javax.swing.JScrollPane scrollPane) {
        scrollPane.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240), 1, true));
        scrollPane.getViewport().setBackground(java.awt.Color.WHITE);
        scrollPane.setBackground(java.awt.Color.WHITE);

        table.setBackground(java.awt.Color.WHITE);
        table.setForeground(new java.awt.Color(15, 23, 42));
        table.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
        table.setRowHeight(38);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(new java.awt.Color(241, 245, 249));
        table.setIntercellSpacing(new java.awt.Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(new java.awt.Color(248, 250, 252));
        table.setSelectionForeground(new java.awt.Color(15, 23, 42));
        table.setFocusable(false);

        javax.swing.table.JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setResizingAllowed(false);
        header.setPreferredSize(new java.awt.Dimension(header.getPreferredSize().width, 34));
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
            if (tbl == tblStokMenipis && (column == 2 || column == 3)) {
                align = javax.swing.SwingConstants.RIGHT;
            } else if (tbl == tblStokMenipis && column == 4) {
                align = javax.swing.SwingConstants.CENTER;
            } else if (tbl == tblTransaksi && (column == 2 || column == 3)) {
                align = javax.swing.SwingConstants.RIGHT;
            }
            lbl.setHorizontalAlignment(align);
            return lbl;
        });
    }

    private javax.swing.table.TableCellRenderer createTextRenderer(int alignment, java.awt.Color color, boolean bold) {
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

    private javax.swing.table.TableCellRenderer createStatusBadgeRenderer() {
        return (table, value, isSelected, hasFocus, row, column) -> {
            String status = value == null ? "" : value.toString();
            boolean isHabis = "Habis".equalsIgnoreCase(status);

            javax.swing.JPanel wrapper = new javax.swing.JPanel(new java.awt.GridBagLayout());
            wrapper.setOpaque(true);
            wrapper.setBackground(isSelected ? table.getSelectionBackground() : java.awt.Color.WHITE);

            javax.swing.JLabel badge = new javax.swing.JLabel(status);
            badge.setOpaque(true);
            badge.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 11));
            badge.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
            badge.setBackground(isHabis ? new java.awt.Color(254, 226, 226) : new java.awt.Color(254, 243, 199));
            badge.setForeground(isHabis ? new java.awt.Color(220, 38, 38) : new java.awt.Color(180, 83, 9));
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
        lblTanggal = new javax.swing.JLabel();
        btnTransaksiBaru = new javax.swing.JButton();
        cardSummary = new javax.swing.JPanel();
        cardTransaksi = new javax.swing.JPanel();
        lblTransaksiTitle = new javax.swing.JLabel();
        lblTransaksiValue = new javax.swing.JLabel();
        lblTransaksiSub = new javax.swing.JLabel();
        panelBawah = new javax.swing.JPanel();
        panelStokMenipis = new javax.swing.JPanel();
        lblTitleStok = new javax.swing.JLabel();
        lblBadgeStok = new javax.swing.JLabel();
        scrollStok = new javax.swing.JScrollPane();
        tblStokMenipis = new javax.swing.JTable();
        lblLihatStok = new javax.swing.JLabel();
        panelTransaksi = new javax.swing.JPanel();
        lblTitleTransaksi = new javax.swing.JLabel();
        scrollTransaksi = new javax.swing.JScrollPane();
        tblTransaksi = new javax.swing.JTable();
        lblLihatTransaksi = new javax.swing.JLabel();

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
        lblHeaderTitle.setText("Dashboard");

        lblTanggal.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblTanggal.setForeground(new java.awt.Color(100, 116, 139));
        lblTanggal.setText("Tanggal");

        btnTransaksiBaru.setBackground(new java.awt.Color(37, 99, 235));
        btnTransaksiBaru.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnTransaksiBaru.setForeground(new java.awt.Color(255, 255, 255));
        btnTransaksiBaru.setText("+ Transaksi Baru");

        javax.swing.GroupLayout panelHeaderLayout = new javax.swing.GroupLayout(panelHeader);
        panelHeader.setLayout(panelHeaderLayout);
        panelHeaderLayout.setHorizontalGroup(
            panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelHeaderLayout.createSequentialGroup()
                .addGroup(panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblHeaderTitle)
                    .addComponent(lblTanggal))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnTransaksiBaru, javax.swing.GroupLayout.PREFERRED_SIZE, 178, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        panelHeaderLayout.setVerticalGroup(
            panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelHeaderLayout.createSequentialGroup()
                .addGroup(panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelHeaderLayout.createSequentialGroup()
                        .addComponent(lblHeaderTitle)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblTanggal))
                    .addGroup(panelHeaderLayout.createSequentialGroup()
                        .addGap(8, 8, 8)
                        .addComponent(btnTransaksiBaru, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(0, 0, Short.MAX_VALUE))
        );

        cardSummary.setBackground(new java.awt.Color(255, 255, 255));
        cardSummary.setLayout(new java.awt.GridLayout(1, 3, 16, 0));

        cardTransaksi.setBackground(new java.awt.Color(255, 255, 255));
        cardTransaksi.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(203, 213, 225), 1, true));

        lblTransaksiTitle.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblTransaksiTitle.setForeground(new java.awt.Color(100, 116, 139));
        lblTransaksiTitle.setText("Jumlah Transaksi");

        lblTransaksiValue.setFont(new java.awt.Font("Segoe UI", 1, 32)); // NOI18N
        lblTransaksiValue.setForeground(new java.awt.Color(15, 23, 42));
        lblTransaksiValue.setText("0");

        lblTransaksiSub.setForeground(new java.awt.Color(100, 116, 139));
        lblTransaksiSub.setText("Transaksi");

        javax.swing.GroupLayout cardTransaksiLayout = new javax.swing.GroupLayout(cardTransaksi);
        cardTransaksi.setLayout(cardTransaksiLayout);
        cardTransaksiLayout.setHorizontalGroup(
            cardTransaksiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardTransaksiLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(cardTransaksiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTransaksiSub)
                    .addComponent(lblTransaksiValue)
                    .addComponent(lblTransaksiTitle))
                .addContainerGap(817, Short.MAX_VALUE))
        );
        cardTransaksiLayout.setVerticalGroup(
            cardTransaksiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(cardTransaksiLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblTransaksiTitle)
                .addGap(6, 6, 6)
                .addComponent(lblTransaksiValue)
                .addGap(6, 6, 6)
                .addComponent(lblTransaksiSub)
                .addContainerGap(16, Short.MAX_VALUE))
        );

        cardSummary.add(cardTransaksi);

        panelBawah.setBackground(new java.awt.Color(255, 255, 255));
        panelBawah.setLayout(new java.awt.GridLayout(1, 2, 16, 0));

        panelStokMenipis.setBackground(new java.awt.Color(255, 255, 255));
        panelStokMenipis.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(203, 213, 225), 1, true));

        lblTitleStok.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblTitleStok.setForeground(new java.awt.Color(15, 23, 42));
        lblTitleStok.setText("Stok Menipis");

        lblBadgeStok.setBackground(new java.awt.Color(254, 243, 199));
        lblBadgeStok.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblBadgeStok.setForeground(new java.awt.Color(180, 83, 9));
        lblBadgeStok.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblBadgeStok.setText("0 item");
        lblBadgeStok.setOpaque(true);

        tblStokMenipis.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Kode", "Nama", "Stok", "Min", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblStokMenipis.setRowHeight(38);
        scrollStok.setViewportView(tblStokMenipis);

        lblLihatStok.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblLihatStok.setForeground(new java.awt.Color(37, 99, 235));
        lblLihatStok.setText("Lihat stok sparepart →");

        javax.swing.GroupLayout panelStokMenipisLayout = new javax.swing.GroupLayout(panelStokMenipis);
        panelStokMenipis.setLayout(panelStokMenipisLayout);
        panelStokMenipisLayout.setHorizontalGroup(
            panelStokMenipisLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelStokMenipisLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(panelStokMenipisLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelStokMenipisLayout.createSequentialGroup()
                        .addComponent(lblLihatStok)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelStokMenipisLayout.createSequentialGroup()
                        .addGroup(panelStokMenipisLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(scrollStok, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                            .addGroup(panelStokMenipisLayout.createSequentialGroup()
                                .addComponent(lblTitleStok)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(lblBadgeStok)))
                        .addGap(16, 16, 16))))
        );
        panelStokMenipisLayout.setVerticalGroup(
            panelStokMenipisLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelStokMenipisLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(panelStokMenipisLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTitleStok)
                    .addComponent(lblBadgeStok))
                .addGap(12, 12, 12)
                .addComponent(scrollStok, javax.swing.GroupLayout.PREFERRED_SIZE, 192, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lblLihatStok)
                .addContainerGap(14, Short.MAX_VALUE))
        );

        panelBawah.add(panelStokMenipis);

        panelTransaksi.setBackground(new java.awt.Color(255, 255, 255));
        panelTransaksi.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(203, 213, 225), 1, true));

        lblTitleTransaksi.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblTitleTransaksi.setForeground(new java.awt.Color(15, 23, 42));
        lblTitleTransaksi.setText("Transaksi Terakhir");

        tblTransaksi.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "No. Transaksi", "Waktu", "Item", "Total", ""
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblTransaksi.setRowHeight(38);
        scrollTransaksi.setViewportView(tblTransaksi);

        lblLihatTransaksi.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblLihatTransaksi.setForeground(new java.awt.Color(37, 99, 235));
        lblLihatTransaksi.setText("Lihat semua transaksi →");

        javax.swing.GroupLayout panelTransaksiLayout = new javax.swing.GroupLayout(panelTransaksi);
        panelTransaksi.setLayout(panelTransaksiLayout);
        panelTransaksiLayout.setHorizontalGroup(
            panelTransaksiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTransaksiLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(panelTransaksiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelTransaksiLayout.createSequentialGroup()
                        .addComponent(lblLihatTransaksi)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(panelTransaksiLayout.createSequentialGroup()
                        .addGroup(panelTransaksiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(scrollTransaksi, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                            .addComponent(lblTitleTransaksi))
                        .addGap(16, 16, 16))))
        );
        panelTransaksiLayout.setVerticalGroup(
            panelTransaksiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTransaksiLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(lblTitleTransaksi)
                .addGap(12, 12, 12)
                .addComponent(scrollTransaksi, javax.swing.GroupLayout.PREFERRED_SIZE, 192, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(lblLihatTransaksi)
                .addContainerGap(14, Short.MAX_VALUE))
        );

        panelBawah.add(panelTransaksi);

        javax.swing.GroupLayout panelKontenLayout = new javax.swing.GroupLayout(panelKonten);
        panelKonten.setLayout(panelKontenLayout);
        panelKontenLayout.setHorizontalGroup(
            panelKontenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelKontenLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(panelKontenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(panelHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cardSummary, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelBawah, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(20, 20, 20))
        );
        panelKontenLayout.setVerticalGroup(
            panelKontenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelKontenLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(panelHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(cardSummary, javax.swing.GroupLayout.PREFERRED_SIZE, 134, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(panelBawah, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(147, Short.MAX_VALUE))
        );

        getContentPane().add(panelKonten, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new dashboardForm().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnKeluar;
    private javax.swing.JButton btnNavDashboard;
    private javax.swing.JButton btnNavKendaraan;
    private javax.swing.JButton btnNavRiwayat;
    private javax.swing.JButton btnNavSparepart;
    private javax.swing.JButton btnNavTransaksi;
    private javax.swing.JButton btnTransaksiBaru;
    private javax.swing.JPanel cardSummary;
    private javax.swing.JPanel cardTransaksi;
    private javax.swing.JLabel lblBadgeStok;
    private javax.swing.JLabel lblData;
    private javax.swing.JLabel lblHeaderTitle;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblLihatStok;
    private javax.swing.JLabel lblLihatTransaksi;
    private javax.swing.JLabel lblNamaPengguna;
    private javax.swing.JLabel lblPeranPengguna;
    private javax.swing.JLabel lblSubJudul;
    private javax.swing.JLabel lblTanggal;
    private javax.swing.JLabel lblTitleStok;
    private javax.swing.JLabel lblTitleTransaksi;
    private javax.swing.JLabel lblTransaksiSub;
    private javax.swing.JLabel lblTransaksiTitle;
    private javax.swing.JLabel lblTransaksiValue;
    private javax.swing.JLabel lblUtama;
    private javax.swing.JPanel panelBawah;
    private javax.swing.JPanel panelHeader;
    private javax.swing.JPanel panelKonten;
    private javax.swing.JPanel panelStokMenipis;
    private javax.swing.JPanel panelTransaksi;
    private javax.swing.JScrollPane scrollStok;
    private javax.swing.JScrollPane scrollTransaksi;
    private javax.swing.JPanel sideBar;
    private javax.swing.JTable tblStokMenipis;
    private javax.swing.JTable tblTransaksi;
    // End of variables declaration//GEN-END:variables
}
