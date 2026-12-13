package view.admin;

import dao.stokMasukDAO;
import dao.transaksiDAO;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.GroupLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;
import model.stokMasuk;
import model.transaksiRingkas;

public class laporanForm extends javax.swing.JFrame {

    public static final String TAB_PENDAPATAN = "PENDAPATAN";
    public static final String TAB_STOK = "STOK";
    public static final String TAB_NOTA = "NOTA";

    private static final java.util.logging.Logger logger = java.util.logging.Logger
            .getLogger(laporanForm.class.getName());

    private static final Color WARNA_TEKS_UTAMA = new Color(15, 23, 42);
    private static final Color WARNA_TEKS_SEKUNDER = new Color(51, 65, 85);
    private static final Color WARNA_TEKS_REDUP = new Color(100, 116, 139);
    private static final Color WARNA_BORDER_KARTU = new Color(203, 213, 225);
    private static final Color WARNA_BORDER_TABEL = new Color(226, 232, 240);
    private static final Color WARNA_GRID_TABEL = new Color(241, 245, 249);
    private static final Color WARNA_HEADER_TABEL = new Color(248, 250, 252);
    private static final Color WARNA_BIRU = new Color(37, 99, 235);
    private static final Color WARNA_BIRU_LEMBUT = new Color(219, 234, 254);

    private CardLayout tabCardLayout;
    private JPanel panelTabContent;

    private LocalDate filterDari = LocalDate.now().withDayOfMonth(1);
    private LocalDate filterSampai = LocalDate.now();
    private JButton filterTombolAktif;
    private String tabAktif = TAB_PENDAPATAN;
    private GrafikPendapatanPanel grafikPendapatan;

    private JLabel lblNotaTotalTrxValue;
    private JLabel lblNotaTotalNominalValue;
    private JLabel lblNotaHariIniValue;
    private JLabel lblNotaTotalItemValue;
    private JLabel lblBadgeNota;
    private JTable tblNota;
    private DefaultTableModel modelNota;
    private List<transaksiRingkas> daftarNota = Collections.emptyList();

    private JLabel lblStokTotalValue;
    private JLabel lblStokUnitValue;
    private JLabel lblStokHariIniValue;
    private JLabel lblStokJenisValue;
    private JLabel lblBadgeLaporanStok;
    private JTable tblLaporanStok;
    private DefaultTableModel modelLaporanStok;

    public laporanForm() {
        this(TAB_PENDAPATAN);
    }

    public laporanForm(String initialTab) {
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

        util.sidebarHelper.setMenuAktif(btnNavLaporan, navButtons);

        styleLaporanUI();
        inisialisasiTab();
        pasangAksiLaporan();
        filterTombolAktif = btnBulanIni;
        setFilterAktif(btnBulanIni);
        isiFieldTanggal(filterDari, filterSampai);
        pilihTab(initialTab == null ? TAB_PENDAPATAN : initialTab);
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

    private void styleLaporanUI() {
        btnKeluar.setBackground(new java.awt.Color(251, 249, 244));
        btnKeluar.setForeground(new java.awt.Color(163, 40, 24));
        btnKeluar.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(163, 40, 24), 1, false));
        btnKeluar.setBorderPainted(true);
        btnKeluar.setFocusPainted(false);
        btnKeluar.setOpaque(true);
        btnKeluar.setContentAreaFilled(true);
        btnKeluar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btnEksporPdf.setFocusPainted(false);
        btnEksporPdf.setBackground(new java.awt.Color(251, 249, 244));
        btnEksporPdf.setForeground(new java.awt.Color(30, 28, 25));
        btnEksporPdf.setOpaque(true);
        btnEksporPdf.setContentAreaFilled(true);
        btnEksporPdf.setBorderPainted(true);
        btnEksporPdf.setBorder(new LineBorder(new java.awt.Color(30, 28, 25), 1, false));

        btnCetak.setVisible(false);
        panelHeader.removeAll();
        GroupLayout headerLayout = new GroupLayout(panelHeader);
        panelHeader.setLayout(headerLayout);
        headerLayout.setHorizontalGroup(
                headerLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
                        .addGroup(headerLayout.createSequentialGroup()
                                .addGroup(headerLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
                                        .addComponent(lblHeaderTitle)
                                        .addComponent(lblHeaderSubtitle))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED,
                                        GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(btnEksporPdf, GroupLayout.PREFERRED_SIZE, 108,
                                        GroupLayout.PREFERRED_SIZE)));
        headerLayout.setVerticalGroup(
                headerLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
                        .addGroup(headerLayout.createSequentialGroup()
                                .addGroup(headerLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
                                        .addGroup(headerLayout.createSequentialGroup()
                                                .addComponent(lblHeaderTitle)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                .addComponent(lblHeaderSubtitle))
                                        .addGroup(headerLayout.createSequentialGroup()
                                                .addGap(8, 8, 8)
                                                .addComponent(btnEksporPdf, GroupLayout.PREFERRED_SIZE, 38,
                                                        GroupLayout.PREFERRED_SIZE)))
                                .addGap(0, 0, Short.MAX_VALUE)));

        btnTampilkan.setFocusPainted(false);
        btnTampilkan.setBackground(new java.awt.Color(30, 28, 25));
        btnTampilkan.setForeground(new java.awt.Color(243, 239, 231));
        btnTampilkan.setBorderPainted(false);
        btnTampilkan.setOpaque(true);
        btnTampilkan.setContentAreaFilled(true);

        Cursor handCursor = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR);
        btnTabPendapatan.setFocusPainted(false);
        btnTabPendapatan.setOpaque(true);
        btnTabPendapatan.setContentAreaFilled(true);
        btnTabPendapatan.setCursor(handCursor);

        btnTabStok.setFocusPainted(false);
        btnTabStok.setOpaque(true);
        btnTabStok.setContentAreaFilled(true);
        btnTabStok.setCursor(handCursor);

        btnTabNota.setFocusPainted(false);
        btnTabNota.setOpaque(true);
        btnTabNota.setContentAreaFilled(true);
        btnTabNota.setCursor(handCursor);

        btnHariIni.setFocusPainted(false);
        btnHariIni.setBackground(new java.awt.Color(251, 249, 244));
        btnHariIni.setForeground(new java.awt.Color(30, 28, 25));
        btnHariIni.setOpaque(true);
        btnHariIni.setContentAreaFilled(true);
        btnHariIni.setBorderPainted(true);
        btnHariIni.setBorder(new LineBorder(new java.awt.Color(30, 28, 25), 1, false));

        btn7Hari.setFocusPainted(false);
        btn7Hari.setBackground(new java.awt.Color(251, 249, 244));
        btn7Hari.setForeground(new java.awt.Color(30, 28, 25));
        btn7Hari.setOpaque(true);
        btn7Hari.setContentAreaFilled(true);
        btn7Hari.setBorderPainted(true);
        btn7Hari.setBorder(new LineBorder(new java.awt.Color(30, 28, 25), 1, false));

        btnBulanIni.setFocusPainted(false);
        btnBulanIni.setBackground(new java.awt.Color(30, 28, 25));
        btnBulanIni.setForeground(new java.awt.Color(243, 239, 231));
        btnBulanIni.setBorderPainted(false);
        btnBulanIni.setOpaque(true);
        btnBulanIni.setContentAreaFilled(true);

        btnEksporPdf.setCursor(handCursor);
        btnTampilkan.setCursor(handCursor);
        btnHariIni.setCursor(handCursor);
        btn7Hari.setCursor(handCursor);
        btnBulanIni.setCursor(handCursor);

        grafikPendapatan = new GrafikPendapatanPanel();
        panelChart.removeAll();
        panelChart.add(grafikPendapatan, BorderLayout.CENTER);

        javax.swing.border.Border inputBorder = BorderFactory.createCompoundBorder(
                new LineBorder(WARNA_BORDER_KARTU, 1, true),
                BorderFactory.createEmptyBorder(4, 10, 4, 10));
        txtDariTanggal.setBorder(inputBorder);
        txtSampaiTanggal.setBorder(inputBorder);

        styleTable(tblRincian, scrollRincian, column -> column == 0 ? SwingConstants.LEFT : SwingConstants.RIGHT);

        TableColumnModel cols = tblRincian.getColumnModel();
        cols.getColumn(0).setPreferredWidth(70);
        cols.getColumn(1).setPreferredWidth(45);
        cols.getColumn(1).setMaxWidth(60);
        cols.getColumn(2).setPreferredWidth(80);
        cols.getColumn(3).setPreferredWidth(95);
        cols.getColumn(4).setPreferredWidth(90);

        cols.getColumn(0).setCellRenderer(createTextRenderer(SwingConstants.LEFT, WARNA_TEKS_SEKUNDER));
        cols.getColumn(1).setCellRenderer(createTextRenderer(SwingConstants.RIGHT, WARNA_TEKS_SEKUNDER));
        cols.getColumn(2).setCellRenderer(createTextRenderer(SwingConstants.RIGHT, WARNA_TEKS_UTAMA));
        cols.getColumn(3).setCellRenderer(createTextRenderer(SwingConstants.RIGHT, WARNA_TEKS_UTAMA));
        cols.getColumn(4).setCellRenderer(createTextRenderer(SwingConstants.RIGHT, WARNA_TEKS_UTAMA));

        setupPlaceholder(txtDariTanggal, "dd MMM yyyy");
        setupPlaceholder(txtSampaiTanggal, "dd MMM yyyy");
    }

    private void inisialisasiTab() {
        // Rapikan tata letak panelTabs agar jarak ketiga tombol tab seragam
        btnTabPendapatan.setPreferredSize(new Dimension(145, 30));
        btnTabStok.setPreferredSize(new Dimension(155, 30));
        btnTabNota.setPreferredSize(new Dimension(115, 30));
        panelTabs.removeAll();
        panelTabs.setLayout(new FlowLayout(FlowLayout.LEFT, 4, 4));
        panelTabs.add(btnTabPendapatan);
        panelTabs.add(btnTabStok);
        panelTabs.add(btnTabNota);

        // Bungkus konten tab Rekap Pendapatan yang sudah ada
        JPanel panelPendapatan = buatPanelPendapatan();
        JPanel panelStok = buatPanelStok();
        JPanel panelNota = buatPanelNota();

        tabCardLayout = new CardLayout();
        panelTabContent = new JPanel(tabCardLayout);
        panelTabContent.setBackground(Color.WHITE);
        panelTabContent.add(panelPendapatan, TAB_PENDAPATAN);
        panelTabContent.add(panelStok, TAB_STOK);
        panelTabContent.add(panelNota, TAB_NOTA);

        // Susun ulang panelKonten dengan panelHeader, panelTabs, dan panelTabContent
        panelKonten.removeAll();
        GroupLayout kontenLayout = new GroupLayout(panelKonten);
        panelKonten.setLayout(kontenLayout);
        kontenLayout.setHorizontalGroup(
                kontenLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
                        .addGroup(kontenLayout.createSequentialGroup()
                                .addGap(20, 20, 20)
                                .addGroup(kontenLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
                                        .addComponent(panelHeader, GroupLayout.DEFAULT_SIZE,
                                                GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addGroup(kontenLayout.createSequentialGroup()
                                                .addComponent(panelTabs, GroupLayout.PREFERRED_SIZE,
                                                        GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                                                .addGap(0, 0, Short.MAX_VALUE))
                                        .addComponent(panelTabContent, GroupLayout.DEFAULT_SIZE,
                                                GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addGap(20, 20, 20)));
        kontenLayout.setVerticalGroup(
                kontenLayout.createParallelGroup(GroupLayout.Alignment.LEADING)
                        .addGroup(kontenLayout.createSequentialGroup()
                                .addGap(20, 20, 20)
                                .addComponent(panelHeader, GroupLayout.PREFERRED_SIZE,
                                        GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                                .addGap(14, 14, 14)
                                .addComponent(panelTabs, GroupLayout.PREFERRED_SIZE,
                                        GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                                .addGap(14, 14, 14)
                                .addComponent(panelTabContent, GroupLayout.DEFAULT_SIZE,
                                        GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGap(20, 20, 20)));

        btnTabPendapatan.addActionListener(e -> pilihTab(TAB_PENDAPATAN));
        btnTabStok.addActionListener(e -> pilihTab(TAB_STOK));
        btnTabNota.addActionListener(e -> pilihTab(TAB_NOTA));
    }

    private JPanel buatPanelPendapatan() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        GroupLayout layout = new GroupLayout(panel);
        panel.setLayout(layout);
        layout.setHorizontalGroup(
                layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                        .addComponent(panelFilter, GroupLayout.DEFAULT_SIZE,
                                GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(panelSummary, GroupLayout.DEFAULT_SIZE,
                                940, Short.MAX_VALUE)
                        .addComponent(panelBawah, GroupLayout.DEFAULT_SIZE,
                                GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE));
        layout.setVerticalGroup(
                layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                                .addComponent(panelFilter, GroupLayout.PREFERRED_SIZE,
                                        GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                                .addGap(14, 14, 14)
                                .addComponent(panelSummary, GroupLayout.PREFERRED_SIZE,
                                        102, GroupLayout.PREFERRED_SIZE)
                                .addGap(14, 14, 14)
                                .addComponent(panelBawah, GroupLayout.DEFAULT_SIZE,
                                        252, Short.MAX_VALUE)));
        return panel;
    }

    private JPanel buatPanelStok() {
        JPanel summary = new JPanel(new GridLayout(1, 4, 14, 0));
        summary.setBackground(Color.WHITE);
        lblStokTotalValue = buatLabelNilai("0");
        lblStokUnitValue = buatLabelNilai("0");
        lblStokHariIniValue = buatLabelNilai("0");
        lblStokJenisValue = buatLabelNilai("0");

        String tglHariIni = util.tanggalHelper.formatTanggal(LocalDate.now(), "dd MMM yyyy");
        summary.add(buatKartuRingkasan("Total Riwayat", lblStokTotalValue, "Seluruh catatan stok masuk"));
        summary.add(buatKartuRingkasan("Total Unit Masuk", lblStokUnitValue, "Akumulasi jumlah masuk"));
        summary.add(buatKartuRingkasan("Masuk Hari Ini", lblStokHariIniValue, tglHariIni));
        summary.add(buatKartuRingkasan("Sparepart Direstok", lblStokJenisValue, "Jenis sparepart tercatat"));

        modelLaporanStok = new DefaultTableModel(
                new String[] { "Tanggal", "Sparepart", "Jumlah", "Keterangan", "Dicatat oleh" },
                0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblLaporanStok = new JTable(modelLaporanStok);
        JScrollPane scrollStok = new JScrollPane(tblLaporanStok);
        styleTable(tblLaporanStok, scrollStok, column -> column == 2 ? SwingConstants.RIGHT : SwingConstants.LEFT);

        TableColumnModel cols = tblLaporanStok.getColumnModel();
        cols.getColumn(0).setPreferredWidth(110);
        cols.getColumn(1).setPreferredWidth(210);
        cols.getColumn(2).setPreferredWidth(85);
        cols.getColumn(2).setMaxWidth(105);
        cols.getColumn(3).setPreferredWidth(200);
        cols.getColumn(4).setPreferredWidth(140);

        cols.getColumn(0).setCellRenderer(createTextRenderer(SwingConstants.LEFT, WARNA_TEKS_SEKUNDER));
        cols.getColumn(1).setCellRenderer(createTextRenderer(SwingConstants.LEFT, WARNA_TEKS_UTAMA));
        cols.getColumn(2).setCellRenderer(createTextRenderer(SwingConstants.RIGHT, WARNA_TEKS_UTAMA));
        cols.getColumn(3).setCellRenderer(createTextRenderer(SwingConstants.LEFT, WARNA_TEKS_SEKUNDER));
        cols.getColumn(4).setCellRenderer(createTextRenderer(SwingConstants.LEFT, WARNA_TEKS_SEKUNDER));

        lblBadgeLaporanStok = buatBadge("0 riwayat");
        JPanel cardTabel = buatKartuTabel("Riwayat Stok Masuk",
                "Seluruh data riwayat penambahan stok sparepart", lblBadgeLaporanStok, scrollStok);

        return susunTabRingkasanDanTabel(summary, cardTabel);
    }

    private JPanel buatPanelNota() {
        JPanel summary = new JPanel(new GridLayout(1, 4, 14, 0));
        summary.setBackground(Color.WHITE);
        lblNotaTotalTrxValue = buatLabelNilai("0");
        lblNotaTotalNominalValue = buatLabelNilai("Rp 0");
        lblNotaHariIniValue = buatLabelNilai("0");
        lblNotaTotalItemValue = buatLabelNilai("0");

        String tglHariIni = util.tanggalHelper.formatTanggal(LocalDate.now(), "dd MMM yyyy");
        summary.add(buatKartuRingkasan("Total Transaksi", lblNotaTotalTrxValue, "Seluruh transaksi tanpa filter"));
        summary.add(buatKartuRingkasan("Total Nominal", lblNotaTotalNominalValue, "Akumulasi semua nota"));
        summary.add(buatKartuRingkasan("Transaksi Hari Ini", lblNotaHariIniValue, tglHariIni));
        summary.add(buatKartuRingkasan("Total Item", lblNotaTotalItemValue, "Item layanan & sparepart"));

        modelNota = new DefaultTableModel(
                new String[] {
                        "No. Transaksi", "Tanggal", "Pelanggan", "Kendaraan",
                        "Mekanik", "Kasir", "Item", "Total", ""
                }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblNota = new JTable(modelNota);
        JScrollPane scrollNota = new JScrollPane(tblNota);
        styleTable(tblNota, scrollNota, column -> {
            if (column == 6 || column == 7) {
                return SwingConstants.RIGHT;
            }
            if (column == 8) {
                return SwingConstants.CENTER;
            }
            return SwingConstants.LEFT;
        });

        TableColumnModel cols = tblNota.getColumnModel();
        cols.getColumn(0).setPreferredWidth(110);
        cols.getColumn(1).setPreferredWidth(105);
        cols.getColumn(2).setPreferredWidth(140);
        cols.getColumn(3).setPreferredWidth(110);
        cols.getColumn(4).setPreferredWidth(130);
        cols.getColumn(5).setPreferredWidth(120);
        cols.getColumn(6).setPreferredWidth(60);
        cols.getColumn(6).setMaxWidth(75);
        cols.getColumn(7).setPreferredWidth(120);
        cols.getColumn(8).setPreferredWidth(70);
        cols.getColumn(8).setMaxWidth(85);

        cols.getColumn(0).setCellRenderer(createTextRenderer(SwingConstants.LEFT, WARNA_TEKS_SEKUNDER));
        cols.getColumn(1).setCellRenderer(createTextRenderer(SwingConstants.LEFT, WARNA_TEKS_UTAMA));
        cols.getColumn(2).setCellRenderer(createTextRenderer(SwingConstants.LEFT, WARNA_TEKS_SEKUNDER));
        cols.getColumn(3).setCellRenderer(createTextRenderer(SwingConstants.LEFT, WARNA_TEKS_SEKUNDER));
        cols.getColumn(4).setCellRenderer(createTextRenderer(SwingConstants.LEFT, WARNA_TEKS_SEKUNDER));
        cols.getColumn(5).setCellRenderer(createTextRenderer(SwingConstants.LEFT, WARNA_TEKS_SEKUNDER));
        cols.getColumn(6).setCellRenderer(createTextRenderer(SwingConstants.RIGHT, WARNA_TEKS_SEKUNDER));
        cols.getColumn(7).setCellRenderer(createTextRenderer(SwingConstants.RIGHT, WARNA_TEKS_UTAMA));
        cols.getColumn(8).setCellRenderer(createTextRenderer(SwingConstants.CENTER, WARNA_BIRU));

        tblNota.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int row = tblNota.rowAtPoint(e.getPoint());
                int col = tblNota.columnAtPoint(e.getPoint());
                boolean overAction = row >= 0 && col == 8;
                tblNota.setCursor(overAction
                        ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                        : Cursor.getDefaultCursor());
            }
        });
        tblNota.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblNota.rowAtPoint(e.getPoint());
                int col = tblNota.columnAtPoint(e.getPoint());
                if (row >= 0 && (col == 8 || e.getClickCount() == 2)) {
                    bukaDetailNota(row);
                }
            }
        });

        lblBadgeNota = buatBadge("0 transaksi");
        JPanel cardTabel = buatKartuTabel("Daftar Nota Transaksi",
                "Menampilkan seluruh data transaksi tanpa filter", lblBadgeNota, scrollNota);

        return susunTabRingkasanDanTabel(summary, cardTabel);
    }

    private JPanel susunTabRingkasanDanTabel(JPanel summary, JPanel cardTabel) {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        GroupLayout layout = new GroupLayout(panel);
        panel.setLayout(layout);
        layout.setHorizontalGroup(
                layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                        .addComponent(summary, GroupLayout.DEFAULT_SIZE, 940, Short.MAX_VALUE)
                        .addComponent(cardTabel, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE));
        layout.setVerticalGroup(
                layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                                .addComponent(summary, GroupLayout.PREFERRED_SIZE, 102, GroupLayout.PREFERRED_SIZE)
                                .addGap(14, 14, 14)
                                .addComponent(cardTabel, GroupLayout.DEFAULT_SIZE,
                                        GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)));
        return panel;
    }

    private JLabel buatLabelNilai(String teksAwal) {
        JLabel lbl = new JLabel(teksAwal);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lbl.setForeground(WARNA_TEKS_UTAMA);
        return lbl;
    }

    private JPanel buatKartuRingkasan(String judul, JLabel lblNilai, String subTeks) {
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBorder(new LineBorder(WARNA_BORDER_KARTU, 1, true));

        JLabel lblJudulKartu = new JLabel(judul);
        lblJudulKartu.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblJudulKartu.setForeground(WARNA_TEKS_REDUP);

        JLabel lblSub = new JLabel(subTeks);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblSub.setForeground(WARNA_TEKS_REDUP);

        GroupLayout layout = new GroupLayout(card);
        card.setLayout(layout);
        layout.setHorizontalGroup(
                layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                                .addGap(16, 16, 16)
                                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                                        .addComponent(lblJudulKartu)
                                        .addComponent(lblNilai)
                                        .addComponent(lblSub))
                                .addContainerGap(24, Short.MAX_VALUE)));
        layout.setVerticalGroup(
                layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                                .addGap(14, 14, 14)
                                .addComponent(lblJudulKartu)
                                .addGap(4, 4, 4)
                                .addComponent(lblNilai)
                                .addGap(4, 4, 4)
                                .addComponent(lblSub)
                                .addContainerGap(14, Short.MAX_VALUE)));
        return card;
    }

    private JLabel buatBadge(String teks) {
        JLabel badge = new JLabel(teks);
        badge.setOpaque(true);
        badge.setBackground(WARNA_BIRU_LEMBUT);
        badge.setForeground(WARNA_BIRU);
        badge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        badge.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        return badge;
    }

    private JPanel buatKartuTabel(String judul, String subjudul, JLabel badge, JScrollPane scroll) {
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBorder(new LineBorder(WARNA_BORDER_KARTU, 1, true));

        JLabel lblJudulKartu = new JLabel(judul);
        lblJudulKartu.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblJudulKartu.setForeground(WARNA_TEKS_UTAMA);

        JLabel lblSub = new JLabel(subjudul);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(WARNA_TEKS_REDUP);

        GroupLayout layout = new GroupLayout(card);
        card.setLayout(layout);
        layout.setHorizontalGroup(
                layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                                .addGap(16, 16, 16)
                                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                                        .addGroup(layout.createSequentialGroup()
                                                .addComponent(lblJudulKartu)
                                                .addGap(10, 10, 10)
                                                .addComponent(lblSub)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED,
                                                        GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                .addComponent(badge))
                                        .addComponent(scroll, GroupLayout.DEFAULT_SIZE,
                                                GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addGap(16, 16, 16)));
        layout.setVerticalGroup(
                layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                                .addGap(14, 14, 14)
                                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                                        .addComponent(lblJudulKartu)
                                        .addComponent(lblSub)
                                        .addComponent(badge))
                                .addGap(12, 12, 12)
                                .addComponent(scroll, GroupLayout.DEFAULT_SIZE,
                                        260, Short.MAX_VALUE)
                                .addGap(16, 16, 16)));
        return card;
    }

    public void pilihTab(String tab) {
        String target = tab;
        if (!TAB_PENDAPATAN.equals(target) && !TAB_STOK.equals(target) && !TAB_NOTA.equals(target)) {
            target = TAB_PENDAPATAN;
        }
        tabAktif = target;

        styleTabButton(btnTabPendapatan, TAB_PENDAPATAN.equals(target));
        styleTabButton(btnTabStok, TAB_STOK.equals(target));
        styleTabButton(btnTabNota, TAB_NOTA.equals(target));

        tabCardLayout.show(panelTabContent, target);

        if (TAB_PENDAPATAN.equals(target)) {
            muatRekapPendapatan(filterDari, filterSampai);
        } else if (TAB_NOTA.equals(target)) {
            muatSemuaTransaksi();
        } else if (TAB_STOK.equals(target)) {
            muatRiwayatStokMasuk();
        }
    }

    private void pasangAksiLaporan() {
        btnHariIni.addActionListener(e -> {
            LocalDate hariIni = LocalDate.now();
            terapkanRentang(hariIni, hariIni, btnHariIni);
        });
        btn7Hari.addActionListener(e -> {
            LocalDate hariIni = LocalDate.now();
            terapkanRentang(hariIni.minusDays(6), hariIni, btn7Hari);
        });
        btnBulanIni.addActionListener(e -> {
            LocalDate hariIni = LocalDate.now();
            terapkanRentang(hariIni.withDayOfMonth(1), hariIni, btnBulanIni);
        });
        btnTampilkan.addActionListener(e -> terapkanFilterManual());
        txtDariTanggal.addActionListener(e -> terapkanFilterManual());
        txtSampaiTanggal.addActionListener(e -> terapkanFilterManual());
        btnEksporPdf.addActionListener(e -> eksporTabelAktif());
    }

    private void terapkanFilterManual() {
        LocalDate dari = parseTanggal(txtDariTanggal.getText());
        LocalDate sampai = parseTanggal(txtSampaiTanggal.getText());
        if (dari == null || sampai == null) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Format tanggal tidak valid. Gunakan format dd MMM yyyy (contoh: 01 Des 2026).",
                    "Validasi Tanggal", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (dari.isAfter(sampai)) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Tanggal awal tidak boleh lebih besar dari tanggal akhir.",
                    "Validasi Tanggal", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDate hariIni = LocalDate.now();
        JButton preset = null;
        if (dari.equals(hariIni) && sampai.equals(hariIni)) {
            preset = btnHariIni;
        } else if (dari.equals(hariIni.minusDays(6)) && sampai.equals(hariIni)) {
            preset = btn7Hari;
        } else if (dari.equals(hariIni.withDayOfMonth(1)) && sampai.equals(hariIni)) {
            preset = btnBulanIni;
        }
        terapkanRentang(dari, sampai, preset);
    }

    private void terapkanRentang(LocalDate dari, LocalDate sampai, JButton tombolAktif) {
        this.filterDari = dari;
        this.filterSampai = sampai;
        this.filterTombolAktif = tombolAktif;
        isiFieldTanggal(dari, sampai);
        setFilterAktif(tombolAktif);
        muatRekapPendapatan(dari, sampai);
    }

    private void isiFieldTanggal(LocalDate dari, LocalDate sampai) {
        txtDariTanggal.setForeground(WARNA_TEKS_UTAMA);
        txtDariTanggal.setText(util.tanggalHelper.formatTanggal(dari, "dd MMM yyyy"));
        txtSampaiTanggal.setForeground(WARNA_TEKS_UTAMA);
        txtSampaiTanggal.setText(util.tanggalHelper.formatTanggal(sampai, "dd MMM yyyy"));
    }

    private void setFilterAktif(JButton tombolAktif) {
        JButton[] tombolFilter = { btnHariIni, btn7Hari, btnBulanIni };
        for (JButton btn : tombolFilter) {
            boolean aktif = btn == tombolAktif;
            btn.setOpaque(true);
            btn.setContentAreaFilled(true);
            if (aktif) {
                btn.setBackground(new java.awt.Color(30, 28, 25));
                btn.setForeground(new java.awt.Color(243, 239, 231));
                btn.setBorderPainted(false);
                btn.setBorder(null);
            } else {
                btn.setBackground(new java.awt.Color(251, 249, 244));
                btn.setForeground(new java.awt.Color(30, 28, 25));
                btn.setBorderPainted(true);
                btn.setBorder(new LineBorder(new java.awt.Color(30, 28, 25), 1, false));
            }
        }
    }

    private LocalDate parseTanggal(String teks) {
        if (teks == null) {
            return null;
        }
        String s = teks.trim();
        if (s.isEmpty() || "dd MMM yyyy".equalsIgnoreCase(s)) {
            return null;
        }
        DateTimeFormatter[] formatters = {
            new DateTimeFormatterBuilder().parseCaseInsensitive().appendPattern("dd MMM yyyy")
                .toFormatter(Locale.of("id", "ID")),
            new DateTimeFormatterBuilder().parseCaseInsensitive().appendPattern("d MMM yyyy")
                .toFormatter(Locale.of("id", "ID")),
            new DateTimeFormatterBuilder().parseCaseInsensitive().appendPattern("dd MMMM yyyy")
                .toFormatter(Locale.of("id", "ID")),
            new DateTimeFormatterBuilder().parseCaseInsensitive().appendPattern("d MMMM yyyy")
                .toFormatter(Locale.of("id", "ID")),
            new DateTimeFormatterBuilder().parseCaseInsensitive().appendPattern("dd MMM yyyy")
                .toFormatter(Locale.ENGLISH),
            DateTimeFormatter.ofPattern("yyyy-MM-dd"),
            DateTimeFormatter.ofPattern("dd-MM-yyyy"),
            DateTimeFormatter.ofPattern("dd/MM/yyyy")
        };
        for (DateTimeFormatter fmt : formatters) {
            try {
                return LocalDate.parse(s, fmt);
            } catch (DateTimeParseException ignored) {
                // Coba format berikutnya
            }
        }
        return null;
    }

    private void muatRekapPendapatan(LocalDate dari, LocalDate sampai) {
        DefaultTableModel model = (DefaultTableModel) tblRincian.getModel();
        model.setRowCount(0);
        try {
            List<transaksiDAO.RekapHarian> daftar = new transaksiDAO().getRekapByRentang(dari, sampai);
            BigDecimal totalPendapatan = BigDecimal.ZERO;
            BigDecimal totalServis = BigDecimal.ZERO;
            BigDecimal totalSparepart = BigDecimal.ZERO;
            int totalTransaksi = 0;

            for (transaksiDAO.RekapHarian r : daftar) {
                BigDecimal srv = r.getPendapatanServis() == null ? BigDecimal.ZERO : r.getPendapatanServis();
                BigDecimal sp = r.getPendapatanSparepart() == null ? BigDecimal.ZERO : r.getPendapatanSparepart();
                BigDecimal tot = r.getTotalPendapatan() == null ? BigDecimal.ZERO : r.getTotalPendapatan();

                totalServis = totalServis.add(srv);
                totalSparepart = totalSparepart.add(sp);
                totalPendapatan = totalPendapatan.add(tot);
                totalTransaksi += r.getJumlahTransaksi();

                model.addRow(new Object[] {
                        util.tanggalHelper.formatTanggal(r.getTanggal(), "dd MMM yyyy"),
                        r.getJumlahTransaksi(),
                        util.formatHelper.rupiah(srv),
                        util.formatHelper.rupiah(sp),
                        util.formatHelper.rupiah(tot)
                });
            }

            lblTotalValue.setText(util.formatHelper.rupiah(totalPendapatan));
            String dariStr = util.tanggalHelper.formatTanggal(dari, "dd MMM yyyy");
            String sampaiStr = util.tanggalHelper.formatTanggal(sampai, "dd MMM yyyy");
            lblTotalSub.setText(dari.equals(sampai) ? dariStr : dariStr + " - " + sampaiStr);
            lblServisValue.setText(util.formatHelper.rupiah(totalServis));
            lblSparepartValue.setText(util.formatHelper.rupiah(totalSparepart));
            lblTransaksiValue.setText(String.valueOf(totalTransaksi));

            if (grafikPendapatan != null) {
                grafikPendapatan.setData(daftar);
            }
        } catch (SQLException e) {
            if (grafikPendapatan != null) {
                grafikPendapatan.setData(Collections.emptyList());
            }
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Gagal memuat rekap pendapatan: " + e.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eksporTabelAktif() {
        String tglCetak = util.tanggalHelper.formatTanggal(LocalDate.now(), "dd MMM yyyy");
        String pencetak = util.reportHelper.namaPenggunaAktif();
        Map<String, Object> params = new HashMap<>();
        params.put("TANGGAL_CETAK", tglCetak);
        params.put("DICETAK_OLEH", pencetak);

        if (TAB_STOK.equals(tabAktif)) {
            if (tblLaporanStok == null || tblLaporanStok.getRowCount() == 0) {
                tampilkanInfoKosong();
                return;
            }
            List<Map<String, ?>> rows = ambilBarisTabel(tblLaporanStok,
                    new String[] { "tanggal", "namaSparepart", "jumlah", "keterangan", "dicatatOleh" });
            params.put("TOTAL_RIWAYAT", lblStokTotalValue.getText());
            params.put("TOTAL_UNIT", lblStokUnitValue.getText());
            params.put("MASUK_HARI_INI", lblStokHariIniValue.getText());
            params.put("JENIS_SPAREPART", lblStokJenisValue.getText());
            util.reportHelper.tampilkanPilihanLaporan(getWindowAktif(), "laporan_stok_masuk.jrxml",
                    params, rows, "Laporan Riwayat Stok Masuk - SITRANS", "Laporan_Stok_Masuk_SITRANS.pdf");
        } else if (TAB_NOTA.equals(tabAktif)) {
            if (tblNota == null || tblNota.getRowCount() == 0) {
                tampilkanInfoKosong();
                return;
            }
            List<Map<String, ?>> rows = ambilBarisTabel(tblNota,
                    new String[] { "noTransaksi", "tanggal", "pelanggan", "kendaraan",
                            "mekanik", "kasir", "jumlahItem", "total" });
            params.put("TOTAL_TRANSAKSI", lblNotaTotalTrxValue.getText());
            params.put("TOTAL_NOMINAL", lblNotaTotalNominalValue.getText());
            params.put("TRX_HARI_INI", lblNotaHariIniValue.getText());
            params.put("TOTAL_ITEM", lblNotaTotalItemValue.getText());
            util.reportHelper.tampilkanPilihanLaporan(getWindowAktif(), "laporan_nota.jrxml",
                    params, rows, "Daftar Nota Transaksi - SITRANS", "Daftar_Nota_SITRANS.pdf");
        } else {
            if (tblRincian == null || tblRincian.getRowCount() == 0) {
                tampilkanInfoKosong();
                return;
            }
            List<Map<String, ?>> rows = ambilBarisTabel(tblRincian,
                    new String[] { "tanggal", "jumlahTransaksi", "servis", "sparepart", "total" });
            params.put("PERIODE", lblTotalSub.getText());
            params.put("TOTAL_PENDAPATAN", lblTotalValue.getText());
            params.put("TOTAL_SERVIS", lblServisValue.getText());
            params.put("TOTAL_SPAREPART", lblSparepartValue.getText());
            params.put("TOTAL_TRANSAKSI", lblTransaksiValue.getText());
            util.reportHelper.tampilkanPilihanLaporan(getWindowAktif(), "laporan_pendapatan.jrxml",
                    params, rows, "Laporan Rekap Pendapatan - SITRANS", "Laporan_Pendapatan_SITRANS.pdf");
        }
    }

    private void tampilkanInfoKosong() {
        JOptionPane.showMessageDialog(getWindowAktif(),
                "Tidak ada data pada tab aktif untuk diekspor.",
                "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    private List<Map<String, ?>> ambilBarisTabel(JTable tabel, String[] keys) {
        List<Map<String, ?>> rows = new ArrayList<>();
        for (int r = 0; r < tabel.getRowCount(); r++) {
            Map<String, Object> row = new HashMap<>();
            for (int c = 0; c < keys.length; c++) {
                Object val = tabel.getValueAt(r, c);
                row.put(keys[c], val == null ? "-" : val.toString());
            }
            rows.add(row);
        }
        return rows;
    }

    private static class GrafikPendapatanPanel extends JPanel {
        private List<transaksiDAO.RekapHarian> data = Collections.emptyList();

        GrafikPendapatanPanel() {
            setBackground(Color.WHITE);
        }

        void setData(List<transaksiDAO.RekapHarian> data) {
            this.data = data == null ? Collections.emptyList() : data;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                if (data.isEmpty()) {
                    g2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                    g2.setColor(new Color(148, 163, 184));
                    String pesan = "Belum ada data grafik";
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(pesan, (w - fm.stringWidth(pesan)) / 2, (h + fm.getAscent()) / 2);
                    return;
                }

                long maxVal = 0;
                for (transaksiDAO.RekapHarian r : data) {
                    long v = r.getTotalPendapatan() == null ? 0 : r.getTotalPendapatan().longValue();
                    if (v > maxVal) {
                        maxVal = v;
                    }
                }
                if (maxVal <= 0) {
                    maxVal = 1;
                }

                int padLeft = 56;
                int padRight = 14;
                int padTop = 24;
                int padBottom = 34;
                int plotW = Math.max(40, w - padLeft - padRight);
                int plotH = Math.max(40, h - padTop - padBottom);

                // Garis grid horizontal & label sumbu Y
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                FontMetrics fm = g2.getFontMetrics();
                int steps = 4;
                for (int i = 0; i <= steps; i++) {
                    int y = padTop + plotH - (int) Math.round((plotH * (double) i) / steps);
                    g2.setColor(new Color(241, 245, 249));
                    g2.drawLine(padLeft, y, padLeft + plotW, y);
                    long tickVal = Math.round((maxVal * (double) i) / steps);
                    String labelY = formatRingkas(tickVal);
                    g2.setColor(new Color(100, 116, 139));
                    g2.drawString(labelY, padLeft - fm.stringWidth(labelY) - 6, y + 4);
                }

                // Garis dasar sumbu X
                g2.setColor(new Color(203, 213, 225));
                g2.drawLine(padLeft, padTop + plotH, padLeft + plotW, padTop + plotH);

                int n = data.size();
                int slotW = Math.max(12, plotW / n);
                int barW = Math.max(8, Math.min(44, (int) (slotW * 0.56)));
                int langkahLabel = n > 10 ? (int) Math.ceil(n / 8.0) : 1;

                for (int i = 0; i < n; i++) {
                    transaksiDAO.RekapHarian r = data.get(i);
                    long val = r.getTotalPendapatan() == null ? 0 : r.getTotalPendapatan().longValue();
                    int barH = (int) Math.round((val / (double) maxVal) * plotH);
                    if (val > 0 && barH < 3) {
                        barH = 3;
                    }
                    int x = padLeft + i * slotW + (slotW - barW) / 2;
                    int y = padTop + plotH - barH;

                    g2.setColor(new Color(30, 28, 25));
                    g2.fillRect(x, y, barW, barH);

                    if (n <= 10 && val > 0) {
                        g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                        String vStr = formatRingkas(val);
                        FontMetrics fmVal = g2.getFontMetrics();
                        g2.setColor(new Color(30, 28, 25));
                        g2.drawString(vStr, x + (barW - fmVal.stringWidth(vStr)) / 2, Math.max(12, y - 5));
                    }

                    if (i % langkahLabel == 0) {
                        g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                        String tglStr = util.tanggalHelper.formatTanggal(r.getTanggal(), "dd MMM");
                        FontMetrics fmX = g2.getFontMetrics();
                        g2.setColor(new Color(100, 116, 139));
                        g2.drawString(tglStr, x + (barW - fmX.stringWidth(tglStr)) / 2, padTop + plotH + 16);
                    }
                }
            } finally {
                g2.dispose();
            }
        }

        private String formatRingkas(long nilai) {
            if (nilai >= 1_000_000L) {
                double jt = nilai / 1_000_000.0;
                return (jt % 1 == 0 ? String.format(Locale.US, "%.0fjt", jt) : String.format(Locale.US, "%.1fjt", jt));
            }
            if (nilai >= 1_000L) {
                return (nilai / 1_000L) + "rb";
            }
            return String.valueOf(nilai);
        }
    }

    private void styleTabButton(JButton btn, boolean aktif) {
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        if (aktif) {
            btn.setBackground(new java.awt.Color(251, 249, 244));
            btn.setForeground(new java.awt.Color(30, 28, 25));
            btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
            btn.setBorderPainted(true);
            btn.setBorder(new LineBorder(new java.awt.Color(216, 209, 194), 1, false));
        } else {
            btn.setBackground(new java.awt.Color(233, 227, 214));
            btn.setForeground(new java.awt.Color(98, 92, 81));
            btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            btn.setBorderPainted(false);
            btn.setBorder(null);
        }
    }

    private void muatSemuaTransaksi() {
        modelNota.setRowCount(0);
        try {
            daftarNota = new transaksiDAO().getSemua();
            BigDecimal totalNominal = BigDecimal.ZERO;
            int trxHariIni = 0;
            int totalItem = 0;
            LocalDate hariIni = LocalDate.now();

            for (transaksiRingkas t : daftarNota) {
                BigDecimal nilai = t.getTotal() == null ? BigDecimal.ZERO : t.getTotal();
                totalNominal = totalNominal.add(nilai);
                totalItem += t.getJumlahItem();
                if (hariIni.equals(t.getTanggal())) {
                    trxHariIni++;
                }

                modelNota.addRow(new Object[] {
                        t.getNoTransaksi(),
                        util.tanggalHelper.formatTanggal(t.getTanggal(), "dd MMM yyyy"),
                        t.getNamaPelanggan(),
                        t.getPlatNomor(),
                        t.getNamaMekanik(),
                        t.getNamaKasir(),
                        t.getJumlahItem(),
                        util.formatHelper.rupiah(nilai),
                        "Nota"
                });
            }

            lblNotaTotalTrxValue.setText(String.valueOf(daftarNota.size()));
            lblNotaTotalNominalValue.setText(util.formatHelper.rupiah(totalNominal));
            lblNotaHariIniValue.setText(String.valueOf(trxHariIni));
            lblNotaTotalItemValue.setText(String.valueOf(totalItem));
            lblBadgeNota.setText(daftarNota.size() + " transaksi");
        } catch (SQLException e) {
            daftarNota = Collections.emptyList();
            lblBadgeNota.setText("0 transaksi");
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Gagal memuat data transaksi: " + e.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void muatRiwayatStokMasuk() {
        modelLaporanStok.setRowCount(0);
        try {
            List<stokMasuk> daftar = new stokMasukDAO().getAll();
            int totalUnit = 0;
            int masukHariIni = 0;
            Set<Integer> jenisSparepart = new HashSet<>();
            LocalDate hariIni = LocalDate.now();

            for (stokMasuk r : daftar) {
                totalUnit += r.getJumlah();
                if (hariIni.equals(r.getTanggal())) {
                    masukHariIni += r.getJumlah();
                }
                jenisSparepart.add(r.getIdSparepart());

                String ket = (r.getKeterangan() == null || r.getKeterangan().isBlank()) ? "-" : r.getKeterangan();
                modelLaporanStok.addRow(new Object[] {
                        util.tanggalHelper.formatTanggal(r.getTanggal(), "dd MMM yyyy"),
                        r.getNamaSparepart(),
                        "+" + r.getJumlah(),
                        ket,
                        r.getNamaPengguna()
                });
            }

            lblStokTotalValue.setText(String.valueOf(daftar.size()));
            lblStokUnitValue.setText(String.valueOf(totalUnit));
            lblStokHariIniValue.setText(String.valueOf(masukHariIni));
            lblStokJenisValue.setText(String.valueOf(jenisSparepart.size()));
            lblBadgeLaporanStok.setText(daftar.size() + " riwayat");
        } catch (SQLException e) {
            lblBadgeLaporanStok.setText("0 riwayat");
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Gagal memuat riwayat stok masuk: " + e.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void bukaDetailNota(int row) {
        if (row < 0 || row >= daftarNota.size()) {
            return;
        }
        util.notaDialogHelper.tampilkan(getWindowAktif(), daftarNota.get(row));
    }

    private Window getWindowAktif() {
        Window w = SwingUtilities.getWindowAncestor(panelKonten);
        return w != null ? w : this;
    }

    private interface HeaderAlignmentResolver {
        int alignForColumn(int column);
    }

    private void styleTable(JTable table, JScrollPane scrollPane, HeaderAlignmentResolver headerAlign) {
        scrollPane.setBorder(new LineBorder(WARNA_BORDER_TABEL, 1, true));
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBackground(Color.WHITE);

        table.setBackground(Color.WHITE);
        table.setForeground(WARNA_TEKS_UTAMA);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(38);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(WARNA_GRID_TABEL);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(WARNA_HEADER_TABEL);
        table.setSelectionForeground(WARNA_TEKS_UTAMA);
        table.setFocusable(false);

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setResizingAllowed(false);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 34));
        header.setDefaultRenderer((tbl, value, isSelected, hasFocus, row, column) -> {
            JLabel lbl = new JLabel(value == null ? "" : value.toString());
            lbl.setOpaque(true);
            lbl.setBackground(WARNA_HEADER_TABEL);
            lbl.setForeground(WARNA_TEKS_REDUP);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lbl.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, WARNA_BORDER_TABEL),
                    BorderFactory.createEmptyBorder(0, 10, 0, 10)));
            lbl.setHorizontalAlignment(headerAlign.alignForColumn(column));
            return lbl;
        });
    }

    private void setupPlaceholder(javax.swing.JTextField field, String placeholder) {
        java.awt.Color placeholderColor = new java.awt.Color(148, 163, 184);
        java.awt.Color textColor = new java.awt.Color(15, 23, 42);
        field.setText(placeholder);
        field.setForeground(placeholderColor);
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (field.getText().equals(placeholder) && field.getForeground().equals(placeholderColor)) {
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

    private javax.swing.table.TableCellRenderer createTextRenderer(int alignment, java.awt.Color color) {
        return (table, value, isSelected, hasFocus, row, column) -> {
            javax.swing.JLabel lbl = new javax.swing.JLabel(value == null ? "" : value.toString());
            lbl.setOpaque(true);
            lbl.setBackground(isSelected ? table.getSelectionBackground() : java.awt.Color.WHITE);
            lbl.setForeground(color);
            lbl.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
            lbl.setHorizontalAlignment(alignment);
            lbl.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 10, 0, 10));
            return lbl;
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
        btnEksporPdf = new javax.swing.JButton();
        btnCetak = new javax.swing.JButton();
        panelTabs = new javax.swing.JPanel();
        btnTabPendapatan = new javax.swing.JButton();
        btnTabStok = new javax.swing.JButton();
        btnTabNota = new javax.swing.JButton();
        panelFilter = new javax.swing.JPanel();
        lblDariTanggal = new javax.swing.JLabel();
        txtDariTanggal = new javax.swing.JTextField();
        lblSampaiTanggal = new javax.swing.JLabel();
        txtSampaiTanggal = new javax.swing.JTextField();
        btnHariIni = new javax.swing.JButton();
        btn7Hari = new javax.swing.JButton();
        btnBulanIni = new javax.swing.JButton();
        btnTampilkan = new javax.swing.JButton();
        panelSummary = new javax.swing.JPanel();
        cardTotal = new javax.swing.JPanel();
        lblTotalTitle = new javax.swing.JLabel();
        lblTotalValue = new javax.swing.JLabel();
        lblTotalSub = new javax.swing.JLabel();
        cardServis = new javax.swing.JPanel();
        lblServisTitle = new javax.swing.JLabel();
        lblServisValue = new javax.swing.JLabel();
        cardSparepart = new javax.swing.JPanel();
        lblSparepartTitle = new javax.swing.JLabel();
        lblSparepartValue = new javax.swing.JLabel();
        cardTransaksi = new javax.swing.JPanel();
        lblTransaksiTitle = new javax.swing.JLabel();
        lblTransaksiValue = new javax.swing.JLabel();
        panelBawah = new javax.swing.JPanel();
        panelGrafik = new javax.swing.JPanel();
        lblGrafikTitle = new javax.swing.JLabel();
        panelChart = new javax.swing.JPanel();
        lblGrafikKosong = new javax.swing.JLabel();
        panelRincian = new javax.swing.JPanel();
        lblRincianTitle = new javax.swing.JLabel();
        scrollRincian = new javax.swing.JScrollPane();
        tblRincian = new javax.swing.JTable();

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
        lblHeaderTitle.setText("Laporan");

        lblHeaderSubtitle.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblHeaderSubtitle.setForeground(new java.awt.Color(100, 116, 139));
        lblHeaderSubtitle.setText("Rekap dan cetak laporan bengkel");

        btnEksporPdf.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnEksporPdf.setForeground(new java.awt.Color(51, 65, 85));
        btnEksporPdf.setText("Ekspor PDF");

        btnCetak.setBackground(new java.awt.Color(37, 99, 235));
        btnCetak.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnCetak.setForeground(new java.awt.Color(255, 255, 255));
        btnCetak.setText("Cetak  Ctrl+P");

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
                                .addComponent(btnEksporPdf, javax.swing.GroupLayout.PREFERRED_SIZE, 108,
                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(10, 10, 10)
                                .addComponent(btnCetak, javax.swing.GroupLayout.PREFERRED_SIZE, 128,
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
                                                        .createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                                        .addComponent(btnEksporPdf,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE, 38,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                                        .addComponent(btnCetak, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                                38, javax.swing.GroupLayout.PREFERRED_SIZE))))
                                .addGap(0, 0, Short.MAX_VALUE)));

        panelTabs.setBackground(new java.awt.Color(241, 245, 249));
        panelTabs.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(226, 232, 240), 1, true));

        btnTabPendapatan.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnTabPendapatan.setForeground(new java.awt.Color(15, 23, 42));
        btnTabPendapatan.setText("Rekap Pendapatan");

        btnTabStok.setBackground(new java.awt.Color(241, 245, 249));
        btnTabStok.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnTabStok.setForeground(new java.awt.Color(71, 85, 105));
        btnTabStok.setText("Riwayat Stok Masuk");

        btnTabNota.setBackground(new java.awt.Color(241, 245, 249));
        btnTabNota.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnTabNota.setForeground(new java.awt.Color(71, 85, 105));
        btnTabNota.setText("Nota");

        javax.swing.GroupLayout panelTabsLayout = new javax.swing.GroupLayout(panelTabs);
        panelTabs.setLayout(panelTabsLayout);
        panelTabsLayout.setHorizontalGroup(
                panelTabsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(panelTabsLayout.createSequentialGroup()
                                .addGap(4, 4, 4)
                                .addComponent(btnTabPendapatan, javax.swing.GroupLayout.PREFERRED_SIZE, 145,
                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(4, 4, 4)
                                .addComponent(btnTabStok, javax.swing.GroupLayout.PREFERRED_SIZE, 155,
                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnTabNota, javax.swing.GroupLayout.PREFERRED_SIZE, 115,
                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addContainerGap(13, Short.MAX_VALUE)));
        panelTabsLayout.setVerticalGroup(
                panelTabsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(panelTabsLayout.createSequentialGroup()
                                .addGap(4, 4, 4)
                                .addGroup(
                                        panelTabsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                                .addComponent(btnTabPendapatan, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                        30, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addComponent(btnTabStok, javax.swing.GroupLayout.PREFERRED_SIZE, 30,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addComponent(btnTabNota, javax.swing.GroupLayout.PREFERRED_SIZE, 30,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addContainerGap()));

        panelFilter.setBackground(new java.awt.Color(255, 255, 255));
        panelFilter.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(203, 213, 225), 1, true));

        lblDariTanggal.setForeground(new java.awt.Color(71, 85, 105));
        lblDariTanggal.setText("Dari tanggal");

        txtDariTanggal.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtDariTanggal.setForeground(new java.awt.Color(148, 163, 184));
        txtDariTanggal.setText("dd MMM yyyy");

        lblSampaiTanggal.setForeground(new java.awt.Color(71, 85, 105));
        lblSampaiTanggal.setText("Sampai tanggal");

        txtSampaiTanggal.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtSampaiTanggal.setForeground(new java.awt.Color(148, 163, 184));
        txtSampaiTanggal.setText("dd MMM yyyy");

        btnHariIni.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnHariIni.setForeground(new java.awt.Color(51, 65, 85));
        btnHariIni.setText("Hari ini");

        btn7Hari.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btn7Hari.setForeground(new java.awt.Color(51, 65, 85));
        btn7Hari.setText("7 hari");

        btnBulanIni.setBackground(new java.awt.Color(219, 234, 254));
        btnBulanIni.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnBulanIni.setForeground(new java.awt.Color(37, 99, 235));
        btnBulanIni.setText("Bulan ini");

        btnTampilkan.setBackground(new java.awt.Color(37, 99, 235));
        btnTampilkan.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnTampilkan.setForeground(new java.awt.Color(255, 255, 255));
        btnTampilkan.setText("Tampilkan");

        javax.swing.GroupLayout panelFilterLayout = new javax.swing.GroupLayout(panelFilter);
        panelFilter.setLayout(panelFilterLayout);
        panelFilterLayout.setHorizontalGroup(
                panelFilterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(panelFilterLayout.createSequentialGroup()
                                .addGap(16, 16, 16)
                                .addGroup(
                                        panelFilterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                .addComponent(lblDariTanggal)
                                                .addComponent(txtDariTanggal, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                        145, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(14, 14, 14)
                                .addGroup(panelFilterLayout
                                        .createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(lblSampaiTanggal)
                                        .addGroup(panelFilterLayout.createSequentialGroup()
                                                .addComponent(txtSampaiTanggal, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                        145, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addGap(14, 14, 14)
                                                .addComponent(btnHariIni, javax.swing.GroupLayout.PREFERRED_SIZE, 74,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addGap(8, 8, 8)
                                                .addComponent(btn7Hari, javax.swing.GroupLayout.PREFERRED_SIZE, 68,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addGap(8, 8, 8)
                                                .addComponent(btnBulanIni, javax.swing.GroupLayout.PREFERRED_SIZE, 82,
                                                        javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED,
                                        javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(btnTampilkan, javax.swing.GroupLayout.PREFERRED_SIZE, 108,
                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(16, 16, 16)));
        panelFilterLayout.setVerticalGroup(
                panelFilterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(panelFilterLayout.createSequentialGroup()
                                .addGap(12, 12, 12)
                                .addGroup(panelFilterLayout
                                        .createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(lblDariTanggal)
                                        .addComponent(lblSampaiTanggal))
                                .addGap(6, 6, 6)
                                .addGroup(panelFilterLayout
                                        .createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(txtDariTanggal, javax.swing.GroupLayout.PREFERRED_SIZE, 36,
                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(txtSampaiTanggal, javax.swing.GroupLayout.PREFERRED_SIZE, 36,
                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(btnHariIni, javax.swing.GroupLayout.PREFERRED_SIZE, 32,
                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(btn7Hari, javax.swing.GroupLayout.PREFERRED_SIZE, 32,
                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(btnBulanIni, javax.swing.GroupLayout.PREFERRED_SIZE, 32,
                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(btnTampilkan, javax.swing.GroupLayout.PREFERRED_SIZE, 36,
                                                javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(14, 14, 14)));

        panelSummary.setBackground(new java.awt.Color(255, 255, 255));
        panelSummary.setLayout(new java.awt.GridLayout(1, 4, 14, 0));

        cardTotal.setBackground(new java.awt.Color(255, 255, 255));
        cardTotal.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(203, 213, 225), 1, true));

        lblTotalTitle.setForeground(new java.awt.Color(100, 116, 139));
        lblTotalTitle.setText("Total Pendapatan");

        lblTotalValue.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblTotalValue.setForeground(new java.awt.Color(15, 23, 42));
        lblTotalValue.setText("Rp 0");

        lblTotalSub.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        lblTotalSub.setForeground(new java.awt.Color(100, 116, 139));
        lblTotalSub.setText("-");

        javax.swing.GroupLayout cardTotalLayout = new javax.swing.GroupLayout(cardTotal);
        cardTotal.setLayout(cardTotalLayout);
        cardTotalLayout.setHorizontalGroup(
                cardTotalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(cardTotalLayout.createSequentialGroup()
                                .addGap(16, 16, 16)
                                .addGroup(cardTotalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(lblTotalSub)
                                        .addComponent(lblTotalValue)
                                        .addComponent(lblTotalTitle))
                                .addContainerGap(68, Short.MAX_VALUE)));
        cardTotalLayout.setVerticalGroup(
                cardTotalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(cardTotalLayout.createSequentialGroup()
                                .addGap(14, 14, 14)
                                .addComponent(lblTotalTitle)
                                .addGap(4, 4, 4)
                                .addComponent(lblTotalValue)
                                .addGap(4, 4, 4)
                                .addComponent(lblTotalSub)
                                .addContainerGap(14, Short.MAX_VALUE)));

        panelSummary.add(cardTotal);

        cardServis.setBackground(new java.awt.Color(255, 255, 255));
        cardServis.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(203, 213, 225), 1, true));

        lblServisTitle.setForeground(new java.awt.Color(100, 116, 139));
        lblServisTitle.setText("Pendapatan Servis");

        lblServisValue.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblServisValue.setForeground(new java.awt.Color(15, 23, 42));
        lblServisValue.setText("Rp 0");

        javax.swing.GroupLayout cardServisLayout = new javax.swing.GroupLayout(cardServis);
        cardServis.setLayout(cardServisLayout);
        cardServisLayout.setHorizontalGroup(
                cardServisLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(cardServisLayout.createSequentialGroup()
                                .addGap(16, 16, 16)
                                .addGroup(
                                        cardServisLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                .addComponent(lblServisValue)
                                                .addComponent(lblServisTitle))
                                .addContainerGap(68, Short.MAX_VALUE)));
        cardServisLayout.setVerticalGroup(
                cardServisLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(cardServisLayout.createSequentialGroup()
                                .addGap(14, 14, 14)
                                .addComponent(lblServisTitle)
                                .addGap(4, 4, 4)
                                .addComponent(lblServisValue)
                                .addContainerGap(33, Short.MAX_VALUE)));

        panelSummary.add(cardServis);

        cardSparepart.setBackground(new java.awt.Color(255, 255, 255));
        cardSparepart.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(203, 213, 225), 1, true));

        lblSparepartTitle.setForeground(new java.awt.Color(100, 116, 139));
        lblSparepartTitle.setText("Penjualan Sparepart");

        lblSparepartValue.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblSparepartValue.setForeground(new java.awt.Color(15, 23, 42));
        lblSparepartValue.setText("Rp 0");

        javax.swing.GroupLayout cardSparepartLayout = new javax.swing.GroupLayout(cardSparepart);
        cardSparepart.setLayout(cardSparepartLayout);
        cardSparepartLayout.setHorizontalGroup(
                cardSparepartLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(cardSparepartLayout.createSequentialGroup()
                                .addGap(16, 16, 16)
                                .addGroup(cardSparepartLayout
                                        .createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(lblSparepartValue)
                                        .addComponent(lblSparepartTitle))
                                .addContainerGap(68, Short.MAX_VALUE)));
        cardSparepartLayout.setVerticalGroup(
                cardSparepartLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(cardSparepartLayout.createSequentialGroup()
                                .addGap(14, 14, 14)
                                .addComponent(lblSparepartTitle)
                                .addGap(4, 4, 4)
                                .addComponent(lblSparepartValue)
                                .addContainerGap(33, Short.MAX_VALUE)));

        panelSummary.add(cardSparepart);

        cardTransaksi.setBackground(new java.awt.Color(255, 255, 255));
        cardTransaksi.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(203, 213, 225), 1, true));

        lblTransaksiTitle.setForeground(new java.awt.Color(100, 116, 139));
        lblTransaksiTitle.setText("Jumlah Transaksi");

        lblTransaksiValue.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblTransaksiValue.setForeground(new java.awt.Color(15, 23, 42));
        lblTransaksiValue.setText("0");

        javax.swing.GroupLayout cardTransaksiLayout = new javax.swing.GroupLayout(cardTransaksi);
        cardTransaksi.setLayout(cardTransaksiLayout);
        cardTransaksiLayout.setHorizontalGroup(
                cardTransaksiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(cardTransaksiLayout.createSequentialGroup()
                                .addGap(16, 16, 16)
                                .addGroup(cardTransaksiLayout
                                        .createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(lblTransaksiValue)
                                        .addComponent(lblTransaksiTitle))
                                .addContainerGap(115, Short.MAX_VALUE)));
        cardTransaksiLayout.setVerticalGroup(
                cardTransaksiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(cardTransaksiLayout.createSequentialGroup()
                                .addGap(14, 14, 14)
                                .addComponent(lblTransaksiTitle)
                                .addGap(4, 4, 4)
                                .addComponent(lblTransaksiValue)
                                .addContainerGap(33, Short.MAX_VALUE)));

        panelSummary.add(cardTransaksi);

        panelBawah.setBackground(new java.awt.Color(255, 255, 255));
        panelBawah.setLayout(new java.awt.GridLayout(1, 2, 16, 0));

        panelGrafik.setBackground(new java.awt.Color(255, 255, 255));
        panelGrafik.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(203, 213, 225), 1, true));

        lblGrafikTitle.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblGrafikTitle.setForeground(new java.awt.Color(15, 23, 42));
        lblGrafikTitle.setText("Pendapatan per Hari");

        panelChart.setBackground(new java.awt.Color(255, 255, 255));
        panelChart.setLayout(new java.awt.BorderLayout());

        lblGrafikKosong.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblGrafikKosong.setForeground(new java.awt.Color(148, 163, 184));
        lblGrafikKosong.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblGrafikKosong.setText("Belum ada data grafik");
        panelChart.add(lblGrafikKosong, java.awt.BorderLayout.CENTER);

        javax.swing.GroupLayout panelGrafikLayout = new javax.swing.GroupLayout(panelGrafik);
        panelGrafik.setLayout(panelGrafikLayout);
        panelGrafikLayout.setHorizontalGroup(
                panelGrafikLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(panelGrafikLayout.createSequentialGroup()
                                .addGap(16, 16, 16)
                                .addGroup(
                                        panelGrafikLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                .addComponent(panelChart, javax.swing.GroupLayout.DEFAULT_SIZE, 420,
                                                        Short.MAX_VALUE)
                                                .addGroup(panelGrafikLayout.createSequentialGroup()
                                                        .addComponent(lblGrafikTitle)
                                                        .addGap(0, 0, Short.MAX_VALUE)))
                                .addGap(16, 16, 16)));
        panelGrafikLayout.setVerticalGroup(
                panelGrafikLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(panelGrafikLayout.createSequentialGroup()
                                .addGap(14, 14, 14)
                                .addComponent(lblGrafikTitle)
                                .addGap(12, 12, 12)
                                .addComponent(panelChart, javax.swing.GroupLayout.DEFAULT_SIZE,
                                        javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGap(14, 14, 14)));

        panelBawah.add(panelGrafik);

        panelRincian.setBackground(new java.awt.Color(255, 255, 255));
        panelRincian.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(203, 213, 225), 1, true));

        lblRincianTitle.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblRincianTitle.setForeground(new java.awt.Color(15, 23, 42));
        lblRincianTitle.setText("Rincian");

        tblRincian.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][] {

                },
                new String[] {
                        "Tanggal", "Trx", "Servis", "Sparepart", "Total"
                }) {
            boolean[] canEdit = new boolean[] {
                    false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit[columnIndex];
            }
        });
        tblRincian.setRowHeight(38);
        scrollRincian.setViewportView(tblRincian);

        javax.swing.GroupLayout panelRincianLayout = new javax.swing.GroupLayout(panelRincian);
        panelRincian.setLayout(panelRincianLayout);
        panelRincianLayout.setHorizontalGroup(
                panelRincianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(panelRincianLayout.createSequentialGroup()
                                .addGap(16, 16, 16)
                                .addGroup(panelRincianLayout
                                        .createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(scrollRincian, javax.swing.GroupLayout.PREFERRED_SIZE, 0,
                                                Short.MAX_VALUE)
                                        .addGroup(panelRincianLayout.createSequentialGroup()
                                                .addComponent(lblRincianTitle)
                                                .addGap(0, 0, Short.MAX_VALUE)))
                                .addGap(16, 16, 16)));
        panelRincianLayout.setVerticalGroup(
                panelRincianLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(panelRincianLayout.createSequentialGroup()
                                .addGap(14, 14, 14)
                                .addComponent(lblRincianTitle)
                                .addGap(12, 12, 12)
                                .addComponent(scrollRincian, javax.swing.GroupLayout.PREFERRED_SIZE, 190,
                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addContainerGap(14, Short.MAX_VALUE)));

        panelBawah.add(panelRincian);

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
                                                .addComponent(panelFilter, javax.swing.GroupLayout.DEFAULT_SIZE,
                                                        javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                .addComponent(panelSummary, javax.swing.GroupLayout.DEFAULT_SIZE, 940,
                                                        Short.MAX_VALUE)
                                                .addComponent(panelBawah, javax.swing.GroupLayout.DEFAULT_SIZE,
                                                        javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                .addGroup(panelKontenLayout.createSequentialGroup()
                                                        .addComponent(panelTabs, javax.swing.GroupLayout.PREFERRED_SIZE,
                                                                javax.swing.GroupLayout.DEFAULT_SIZE,
                                                                javax.swing.GroupLayout.PREFERRED_SIZE)
                                                        .addGap(0, 0, Short.MAX_VALUE)))
                                .addGap(20, 20, 20)));
        panelKontenLayout.setVerticalGroup(
                panelKontenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(panelKontenLayout.createSequentialGroup()
                                .addGap(20, 20, 20)
                                .addComponent(panelHeader, javax.swing.GroupLayout.PREFERRED_SIZE,
                                        javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(14, 14, 14)
                                .addComponent(panelTabs, javax.swing.GroupLayout.PREFERRED_SIZE,
                                        javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(14, 14, 14)
                                .addComponent(panelFilter, javax.swing.GroupLayout.PREFERRED_SIZE,
                                        javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(14, 14, 14)
                                .addComponent(panelSummary, javax.swing.GroupLayout.PREFERRED_SIZE, 102,
                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(14, 14, 14)
                                .addComponent(panelBawah, javax.swing.GroupLayout.PREFERRED_SIZE, 252,
                                        javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addContainerGap(64, Short.MAX_VALUE)));

        getContentPane().add(panelKonten, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new laporanForm().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn7Hari;
    private javax.swing.JButton btnBulanIni;
    private javax.swing.JButton btnCetak;
    private javax.swing.JButton btnEksporPdf;
    private javax.swing.JButton btnHariIni;
    private javax.swing.JButton btnKeluar;
    private javax.swing.JButton btnNavDashboard;
    private javax.swing.JButton btnNavKasir;
    private javax.swing.JButton btnNavLaporan;
    private javax.swing.JButton btnNavLayanan;
    private javax.swing.JButton btnNavMekanik;
    private javax.swing.JButton btnNavSparepart;
    private javax.swing.JButton btnNavStok;
    private javax.swing.JButton btnTabNota;
    private javax.swing.JButton btnTabPendapatan;
    private javax.swing.JButton btnTabStok;
    private javax.swing.JButton btnTampilkan;
    private javax.swing.JPanel cardServis;
    private javax.swing.JPanel cardSparepart;
    private javax.swing.JPanel cardTotal;
    private javax.swing.JPanel cardTransaksi;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel lblAdmin;
    private javax.swing.JLabel lblDariTanggal;
    private javax.swing.JLabel lblData;
    private javax.swing.JLabel lblGrafikKosong;
    private javax.swing.JLabel lblGrafikTitle;
    private javax.swing.JLabel lblHeaderSubtitle;
    private javax.swing.JLabel lblHeaderTitle;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblMenu;
    private javax.swing.JLabel lblRincianTitle;
    private javax.swing.JLabel lblSampaiTanggal;
    private javax.swing.JLabel lblServisTitle;
    private javax.swing.JLabel lblServisValue;
    private javax.swing.JLabel lblSparepartTitle;
    private javax.swing.JLabel lblSparepartValue;
    private javax.swing.JLabel lblSubJudul;
    private javax.swing.JLabel lblTotalSub;
    private javax.swing.JLabel lblTotalTitle;
    private javax.swing.JLabel lblTotalValue;
    private javax.swing.JLabel lblTransaksiTitle;
    private javax.swing.JLabel lblTransaksiValue;
    private javax.swing.JPanel panelBawah;
    private javax.swing.JPanel panelChart;
    private javax.swing.JPanel panelFilter;
    private javax.swing.JPanel panelGrafik;
    private javax.swing.JPanel panelHeader;
    private javax.swing.JPanel panelKonten;
    private javax.swing.JPanel panelRincian;
    private javax.swing.JPanel panelSummary;
    private javax.swing.JPanel panelTabs;
    private javax.swing.JScrollPane scrollRincian;
    private javax.swing.JPanel sideBar;
    private javax.swing.JTable tblRincian;
    private javax.swing.JTextField txtDariTanggal;
    private javax.swing.JTextField txtSampaiTanggal;
    // End of variables declaration//GEN-END:variables
}
