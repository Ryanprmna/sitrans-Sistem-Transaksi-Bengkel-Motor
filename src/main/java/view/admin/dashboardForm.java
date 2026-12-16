package view.admin;

import dao.sparepartDAO;
import dao.transaksiDAO;
import model.sparepart;
import model.transaksiRingkas;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class dashboardForm extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger
            .getLogger(dashboardForm.class.getName());

    public dashboardForm() {
        initComponents();
        tampilData();
        tampilTransaksi();
        tampilRingkasanHariIni();
        lblTanggal.setText(util.tanggalHelper.getTanggalHariIni());
        setExtendedState(javax.swing.JFrame.MAXIMIZED_BOTH);

        javax.swing.JButton[] navButtons = {
                btnNavDashboard, btnNavSparepart, btnNavStok,
                btnNavLayanan, btnNavMekanik, btnNavLaporan, btnNavKasir
        };
        for (javax.swing.JButton btn : navButtons) {
            styleNavButton(btn);
        }

        view.admin.navigasiAdmin.pasang(navButtons, btnKeluar);
        util.sidebarHelper.setMenuAktif(btnNavDashboard, navButtons);
        view.admin.navigasiAdmin.pasangLink(lblLihatStok,
                () -> new view.admin.laporanForm(view.admin.laporanForm.TAB_STOK));
        view.admin.navigasiAdmin.pasangLink(lblLihatTransaksi,
                () -> new view.admin.laporanForm(view.admin.laporanForm.TAB_NOTA));
        styleDashboardPanels();

    }

    // Data sparepart
    private void tampilData() {
        DefaultTableModel model = (DefaultTableModel) tblStokMenipis.getModel();
        model.setRowCount(0);
        try {
            List<sparepart> daftar = new sparepartDAO().getStokMenipis();

            for (sparepart sp : daftar) {
                model.addRow(new Object[] {
                        sp.getIdSparepart(),
                        sp.getNamaSparepart(),
                        sp.getStok(),
                        sp.getStokMinimum(),
                        sp.getStatusStok()
                });
            }
            lblBadgeStok.setText(daftar.size() + " item");
        } catch (SQLException e) {
            lblBadgeStok.setText("0 item");
            JOptionPane.showMessageDialog(getWindowAktif(), "Gagal memuat data: " + e.getMessage());
        }
    }

    // Data transaksi
    private void tampilTransaksi() {
        DefaultTableModel model = (DefaultTableModel) tblTransaksi.getModel();
        model.setRowCount(0);
        try {
            for (transaksiRingkas t : new transaksiDAO().getTerakhirByTanggal(java.time.LocalDate.now(), 5)) {
                model.addRow(new Object[] {
                        t.getNoTransaksi(),
                        util.tanggalHelper.formatTanggal(t.getTanggal(), "dd MMM"),
                        t.getJumlahItem(),
                        util.formatHelper.rupiah(t.getTotal()),
                        "Nota"
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(getWindowAktif(), "Gagal memuat transaksi: " + e.getMessage());
        }
    }

    // Ringkasan transaksi, pendapatan service, dan penjualan sparepart hari ini
    private void tampilRingkasanHariIni() {
        try {
            transaksiDAO.RingkasanHarian ringkasan = new transaksiDAO().getRingkasanHarian(java.time.LocalDate.now());
            jLabel4.setText(String.valueOf(ringkasan.getJumlahTransaksi()));
            jLabel11.setText(util.formatHelper.angka(ringkasan.getPendapatanServis()));
            jLabel15.setText(util.formatHelper.angka(ringkasan.getPendapatanSparepart()));
        } catch (SQLException e) {
            jLabel4.setText("0");
            jLabel11.setText("0");
            jLabel15.setText("0");
            JOptionPane.showMessageDialog(getWindowAktif(), "Gagal memuat ringkasan hari ini: " + e.getMessage());
        }
    }

    private java.awt.Window getWindowAktif() {
        java.awt.Window w = javax.swing.SwingUtilities.getWindowAncestor(panelKonten);
        return (w != null && w.isDisplayable()) ? w : null;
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

    private void styleDashboardPanels() {
        btnKeluar.setBackground(new java.awt.Color(251, 249, 244));
        btnKeluar.setForeground(new java.awt.Color(163, 40, 24));
        btnKeluar.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(163, 40, 24), 1, false));
        btnKeluar.setBorderPainted(true);
        btnKeluar.setFocusPainted(false);
        btnKeluar.setOpaque(true);
        btnKeluar.setContentAreaFilled(true);
        btnKeluar.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));

        // Badge pill "3 item" pada panel Stok Menipis
        lblBadgeStok.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 10, 4, 10));

        // Cursor tangan pada link footer
        java.awt.Cursor handCursor = java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR);
        lblLihatStok.setCursor(handCursor);
        lblLihatTransaksi.setCursor(handCursor);

        styleTable(tblStokMenipis, scrollStok);
        styleTable(tblTransaksi, scrollTransaksi);

        // Pengaturan lebar & alignment kolom tabel Stok Menipis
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

        stokCols.getColumn(0).setCellRenderer(
                createTextRenderer(javax.swing.SwingConstants.LEFT, new java.awt.Color(71, 85, 105), false));
        stokCols.getColumn(1).setCellRenderer(
                createTextRenderer(javax.swing.SwingConstants.LEFT, new java.awt.Color(15, 23, 42), false));
        stokCols.getColumn(2).setCellRenderer(
                createTextRenderer(javax.swing.SwingConstants.RIGHT, new java.awt.Color(15, 23, 42), false));
        stokCols.getColumn(3).setCellRenderer(
                createTextRenderer(javax.swing.SwingConstants.RIGHT, new java.awt.Color(15, 23, 42), false));
        stokCols.getColumn(4).setCellRenderer(createStatusBadgeRenderer());

        // Pengaturan lebar & alignment kolom tabel Transaksi Terakhir
        javax.swing.table.TableColumnModel trxCols = tblTransaksi.getColumnModel();
        trxCols.getColumn(0).setPreferredWidth(105);
        trxCols.getColumn(1).setPreferredWidth(65);
        trxCols.getColumn(2).setPreferredWidth(50);
        trxCols.getColumn(2).setMaxWidth(70);
        trxCols.getColumn(3).setPreferredWidth(110);
        trxCols.getColumn(4).setPreferredWidth(60);
        trxCols.getColumn(4).setMaxWidth(75);

        trxCols.getColumn(0).setCellRenderer(
                createTextRenderer(javax.swing.SwingConstants.LEFT, new java.awt.Color(51, 65, 85), false));
        trxCols.getColumn(1).setCellRenderer(
                createTextRenderer(javax.swing.SwingConstants.LEFT, new java.awt.Color(15, 23, 42), true));
        trxCols.getColumn(2).setCellRenderer(
                createTextRenderer(javax.swing.SwingConstants.RIGHT, new java.awt.Color(51, 65, 85), false));
        trxCols.getColumn(3).setCellRenderer(
                createTextRenderer(javax.swing.SwingConstants.RIGHT, new java.awt.Color(15, 23, 42), false));
        trxCols.getColumn(4).setCellRenderer(
                createTextRenderer(javax.swing.SwingConstants.CENTER, new java.awt.Color(37, 99, 235), false));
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
                    javax.swing.BorderFactory.createEmptyBorder(0, 12, 0, 12)));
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
        jLabel1 = new javax.swing.JLabel();
        lblTanggal = new javax.swing.JLabel();
        cardSummary = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jLabel14 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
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
        setBackground(new java.awt.Color(204, 204, 204));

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
        btnNavSparepart.addActionListener(this::btnNavSparepartActionPerformed);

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
                                                        .createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING,
                                                                false)
                                                        .addComponent(lblMenu)
                                                        .addComponent(lblData)
                                                        .addComponent(btnNavSparepart,
                                                                javax.swing.GroupLayout.DEFAULT_SIZE, 279,
                                                                Short.MAX_VALUE)
                                                        .addComponent(btnNavStok, javax.swing.GroupLayout.DEFAULT_SIZE,
                                                                279, Short.MAX_VALUE)
                                                        .addComponent(btnNavLayanan,
                                                                javax.swing.GroupLayout.DEFAULT_SIZE, 279,
                                                                Short.MAX_VALUE)
                                                        .addComponent(btnNavLaporan,
                                                                javax.swing.GroupLayout.DEFAULT_SIZE, 279,
                                                                Short.MAX_VALUE)
                                                        .addComponent(lblAdmin)
                                                        .addComponent(btnNavMekanik,
                                                                javax.swing.GroupLayout.DEFAULT_SIZE, 279,
                                                                Short.MAX_VALUE)
                                                        .addComponent(btnNavKasir, javax.swing.GroupLayout.DEFAULT_SIZE,
                                                                279, Short.MAX_VALUE)
                                                        .addComponent(btnKeluar, javax.swing.GroupLayout.DEFAULT_SIZE,
                                                                279, Short.MAX_VALUE)
                                                        .addComponent(jLabel6)
                                                        .addComponent(jLabel7)
                                                        .addComponent(btnNavDashboard,
                                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                                Short.MAX_VALUE))))
                                .addContainerGap(14, Short.MAX_VALUE)));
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

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setText("Dashboard");

        lblTanggal.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblTanggal.setText("Tanggal");

        cardSummary.setBackground(new java.awt.Color(255, 255, 255));
        cardSummary.setLayout(new java.awt.GridLayout(1, 0, 16, 0));

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel1.setPreferredSize(new java.awt.Dimension(280, 170));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        jLabel3.setText("Jumlah Transaksi");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 48)); // NOI18N
        jLabel4.setText("0");

        jLabel5.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        jLabel5.setText("Transaksi Hari Ini");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
                jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(16, 16, 16)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jLabel5)
                                        .addComponent(jLabel4)
                                        .addComponent(jLabel3))
                                .addContainerGap(160, Short.MAX_VALUE)));
        jPanel1Layout.setVerticalGroup(
                jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(16, 16, 16)
                                .addComponent(jLabel3)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel4)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel5)
                                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)));

        cardSummary.add(jPanel1);

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel2.setPreferredSize(new java.awt.Dimension(280, 170));

        jLabel8.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        jLabel8.setText("Hari Ini");

        jLabel10.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        jLabel10.setText("Pendapatan Service");

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 48)); // NOI18N
        jLabel9.setText("Rp");

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        jLabel11.setText("0");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
                jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel2Layout.createSequentialGroup()
                                .addContainerGap()
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jLabel8)
                                        .addGroup(jPanel2Layout.createSequentialGroup()
                                                .addComponent(jLabel9)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                .addComponent(jLabel11))
                                        .addComponent(jLabel10))
                                .addContainerGap(42, Short.MAX_VALUE)));
        jPanel2Layout.setVerticalGroup(
                jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGap(14, 14, 14)
                                .addComponent(jLabel10)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                        .addComponent(jLabel9)
                                        .addComponent(jLabel11))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(jLabel8)
                                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)));

        cardSummary.add(jPanel2);

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel3.setPreferredSize(new java.awt.Dimension(280, 170));

        jLabel14.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        jLabel14.setText("Pendapatan Penjualan Sparepart");

        jLabel12.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        jLabel12.setText("Hari Ini");

        jLabel13.setFont(new java.awt.Font("Segoe UI", 1, 48)); // NOI18N
        jLabel13.setText("Rp");

        jLabel15.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        jLabel15.setText("0");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
                jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel3Layout.createSequentialGroup()
                                .addContainerGap()
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jLabel12)
                                        .addGroup(jPanel3Layout.createSequentialGroup()
                                                .addComponent(jLabel13)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                .addComponent(jLabel15))
                                        .addComponent(jLabel14))
                                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)));
        jPanel3Layout.setVerticalGroup(
                jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGap(15, 15, 15)
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                        .addGroup(jPanel3Layout.createSequentialGroup()
                                                .addComponent(jLabel14)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                .addComponent(jLabel13))
                                        .addComponent(jLabel15))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(jLabel12)
                                .addContainerGap(27, Short.MAX_VALUE)));

        cardSummary.add(jPanel3);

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
                new Object[][] {

                },
                new String[] {
                        "Kode", "Nama", "Stok", "Min", "Status"
                }) {
            boolean[] canEdit = new boolean[] {
                    false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit[columnIndex];
            }
        });
        tblStokMenipis.setRowHeight(38);
        scrollStok.setViewportView(tblStokMenipis);

        lblLihatStok.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblLihatStok.setForeground(new java.awt.Color(37, 99, 235));
        lblLihatStok.setText("Lihat laporan stok →");

        javax.swing.GroupLayout panelStokMenipisLayout = new javax.swing.GroupLayout(panelStokMenipis);
        panelStokMenipis.setLayout(panelStokMenipisLayout);
        panelStokMenipisLayout.setHorizontalGroup(
                panelStokMenipisLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(panelStokMenipisLayout.createSequentialGroup()
                                .addGap(16, 16, 16)
                                .addGroup(panelStokMenipisLayout
                                        .createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(panelStokMenipisLayout.createSequentialGroup()
                                                .addComponent(lblLihatStok)
                                                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelStokMenipisLayout
                                                .createSequentialGroup()
                                                .addGroup(panelStokMenipisLayout
                                                        .createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                                        .addComponent(scrollStok,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE, 0,
                                                                Short.MAX_VALUE)
                                                        .addGroup(panelStokMenipisLayout.createSequentialGroup()
                                                                .addComponent(lblTitleStok)
                                                                .addPreferredGap(
                                                                        javax.swing.LayoutStyle.ComponentPlacement.RELATED,
                                                                        javax.swing.GroupLayout.DEFAULT_SIZE,
                                                                        Short.MAX_VALUE)
                                                                .addComponent(lblBadgeStok)))
                                                .addGap(16, 16, 16)))));
        panelStokMenipisLayout.setVerticalGroup(
                panelStokMenipisLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(panelStokMenipisLayout.createSequentialGroup()
                                .addGap(14, 14, 14)
                                .addGroup(panelStokMenipisLayout
                                        .createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(lblTitleStok)
                                        .addComponent(lblBadgeStok))
                                .addGap(12, 12, 12)
                                .addComponent(scrollStok, javax.swing.GroupLayout.PREFERRED_SIZE, 192,
                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(12, 12, 12)
                                .addComponent(lblLihatStok)
                                .addContainerGap(14, Short.MAX_VALUE)));

        panelBawah.add(panelStokMenipis);

        panelTransaksi.setBackground(new java.awt.Color(255, 255, 255));
        panelTransaksi.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(203, 213, 225), 1, true));

        lblTitleTransaksi.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblTitleTransaksi.setForeground(new java.awt.Color(15, 23, 42));
        lblTitleTransaksi.setText("Transaksi Terakhir");

        tblTransaksi.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][] {

                },
                new String[] {
                        "No. Transaksi", "Waktu", "Item", "Total", ""
                }) {
            boolean[] canEdit = new boolean[] {
                    false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit[columnIndex];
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
                                .addGroup(panelTransaksiLayout
                                        .createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(panelTransaksiLayout.createSequentialGroup()
                                                .addComponent(lblLihatTransaksi)
                                                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                        .addGroup(panelTransaksiLayout.createSequentialGroup()
                                                .addGroup(panelTransaksiLayout
                                                        .createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                        .addComponent(scrollTransaksi,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE, 0,
                                                                Short.MAX_VALUE)
                                                        .addComponent(lblTitleTransaksi))
                                                .addGap(16, 16, 16)))));
        panelTransaksiLayout.setVerticalGroup(
                panelTransaksiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(panelTransaksiLayout.createSequentialGroup()
                                .addGap(14, 14, 14)
                                .addComponent(lblTitleTransaksi)
                                .addGap(12, 12, 12)
                                .addComponent(scrollTransaksi, javax.swing.GroupLayout.PREFERRED_SIZE, 192,
                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(12, 12, 12)
                                .addComponent(lblLihatTransaksi)
                                .addContainerGap(14, Short.MAX_VALUE)));

        panelBawah.add(panelTransaksi);

        javax.swing.GroupLayout panelHeaderLayout = new javax.swing.GroupLayout(panelHeader);
        panelHeader.setLayout(panelHeaderLayout);
        panelHeaderLayout.setHorizontalGroup(
                panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(cardSummary, javax.swing.GroupLayout.DEFAULT_SIZE, 924, Short.MAX_VALUE)
                        .addComponent(panelBawah, javax.swing.GroupLayout.DEFAULT_SIZE,
                                javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(panelHeaderLayout.createSequentialGroup()
                                .addGroup(
                                        panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                .addComponent(jLabel1)
                                                .addComponent(lblTanggal, javax.swing.GroupLayout.PREFERRED_SIZE, 200,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(0, 0, Short.MAX_VALUE)));
        panelHeaderLayout.setVerticalGroup(
                panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(panelHeaderLayout.createSequentialGroup()
                                .addGap(13, 13, 13)
                                .addComponent(jLabel1)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lblTanggal)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(cardSummary, javax.swing.GroupLayout.PREFERRED_SIZE,
                                        javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(panelBawah, javax.swing.GroupLayout.PREFERRED_SIZE,
                                        javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addContainerGap(24, Short.MAX_VALUE)));

        javax.swing.GroupLayout panelKontenLayout = new javax.swing.GroupLayout(panelKonten);
        panelKonten.setLayout(panelKontenLayout);
        panelKontenLayout.setHorizontalGroup(
                panelKontenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(panelKontenLayout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(panelHeader, javax.swing.GroupLayout.DEFAULT_SIZE,
                                        javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addContainerGap()));
        panelKontenLayout.setVerticalGroup(
                panelKontenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(panelKontenLayout.createSequentialGroup()
                                .addGap(18, 18, 18)
                                .addComponent(panelHeader, javax.swing.GroupLayout.DEFAULT_SIZE,
                                        javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addContainerGap()));

        getContentPane().add(panelKonten, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnNavSparepartActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_btnNavSparepartActionPerformed
        // util.navigasiHelper.pindah(evt, new view.admin.sparepartForm());
    }// GEN-LAST:event_btnNavSparepartActionPerformed

    private void btnNavStokActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_btnNavStokActionPerformed
        // util.navigasiHelper.pindah(evt, new view.admin.stokMasukForm());
    }// GEN-LAST:event_btnNavStokActionPerformed

    private void btnNavLayananActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_btnNavLayananActionPerformed
        // util.navigasiHelper.pindah(evt, new view.admin.layananForm());
    }// GEN-LAST:event_btnNavLayananActionPerformed

    private void btnNavMekanikActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_btnNavMekanikActionPerformed
        // util.navigasiHelper.pindah(evt, new view.admin.mekanikForm());
    }// GEN-LAST:event_btnNavMekanikActionPerformed

    private void btnNavLaporanActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_btnNavLaporanActionPerformed
        // util.navigasiHelper.pindah(evt, new view.admin.laporanForm());
    }// GEN-LAST:event_btnNavLaporanActionPerformed

    private void btnNavKasirActionPerformed(java.awt.event.ActionEvent evt) {// GEN-FIRST:event_btnNavKasirActionPerformed
        // util.navigasiHelper.pindah(evt, new view.admin.akunKasirForm());
    }// GEN-LAST:event_btnNavKasirActionPerformed

    public static void main(String args[]) {

        java.awt.EventQueue.invokeLater(() -> new dashboardForm().setVisible(true));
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
    private javax.swing.JPanel cardSummary;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JLabel lblAdmin;
    private javax.swing.JLabel lblBadgeStok;
    private javax.swing.JLabel lblData;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblLihatStok;
    private javax.swing.JLabel lblLihatTransaksi;
    private javax.swing.JLabel lblMenu;
    private javax.swing.JLabel lblSubJudul;
    private javax.swing.JLabel lblTanggal;
    private javax.swing.JLabel lblTitleStok;
    private javax.swing.JLabel lblTitleTransaksi;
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
