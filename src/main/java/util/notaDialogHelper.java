package util;

import dao.detailTransaksiDAO;
import dao.transaksiDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumnModel;
import model.detailTransaksi;
import model.transaksiRingkas;

public final class notaDialogHelper {

    private static final Color TEKS_UTAMA = new Color(15, 23, 42);
    private static final Color TEKS_SEKUNDER = new Color(51, 65, 85);
    private static final Color TEKS_REDUP = new Color(100, 116, 139);
    private static final Color BORDER_TABEL = new Color(226, 232, 240);
    private static final Color GRID_TABEL = new Color(241, 245, 249);
    private static final Color HEADER_TABEL = new Color(248, 250, 252);

    private notaDialogHelper() {
    }

    private static Window resolveOwner(Window owner) {
        return (owner != null && owner.isDisplayable()) ? owner : null;
    }

    /**
     * Memasang listener hover dan klik kolom "Nota" (atau double-click baris)
     * pada tabel daftar transaksi.
     */
    public static void pasangKlikNota(JTable table, Window owner, int colNoTransaksi, int colNota) {
        table.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int col = table.columnAtPoint(e.getPoint());
                boolean overNota = row >= 0 && col == colNota;
                table.setCursor(overNota
                        ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                        : Cursor.getDefaultCursor());
            }
        });
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int col = table.columnAtPoint(e.getPoint());
                if (row >= 0 && (col == colNota || e.getClickCount() == 2)) {
                    Object val = table.getValueAt(row, colNoTransaksi);
                    if (val != null && !val.toString().isBlank()) {
                        Window aktif = SwingUtilities.getWindowAncestor(table);
                        tampilkan(aktif != null ? aktif : owner, val.toString().trim());
                    }
                }
            }
        });
    }

    /** Memuat header transaksi lalu menampilkan dialog detail_transaksi. */
    public static void tampilkan(Window owner, String noTransaksi) {
        if (noTransaksi == null || noTransaksi.isBlank()) {
            return;
        }
        Window parent = resolveOwner(owner);
        try {
            transaksiRingkas trx = new transaksiDAO().getByNoTransaksi(noTransaksi);
            if (trx == null) {
                JOptionPane.showMessageDialog(parent,
                        "Data transaksi " + noTransaksi + " tidak ditemukan.",
                        "Informasi", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            tampilkan(parent, trx);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(parent,
                    "Gagal memuat data transaksi: " + e.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Menampilkan dialog rincian detail_transaksi untuk satu transaksi. */
    public static void tampilkan(Window owner, transaksiRingkas trx) {
        if (trx == null) {
            return;
        }
        Window parent = resolveOwner(owner);
        if (util.session.isKasir()) {
            Integer idKasir = util.session.getIdPenggunaAktif();
            if (idKasir == null || trx.getIdPengguna() != idKasir) {
                JOptionPane.showMessageDialog(parent,
                        "Anda tidak memiliki akses ke nota transaksi kasir lain.",
                        "Akses Ditolak", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }
        List<detailTransaksi> items;
        try {
            items = new detailTransaksiDAO().getByNoTransaksi(trx.getNoTransaksi());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(parent,
                    "Gagal memuat detail nota: " + e.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog(parent, "Nota Transaksi - " + trx.getNoTransaksi(),
                JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(Color.WHITE);
        root.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JPanel infoPanel = new JPanel(new GridLayout(3, 2, 16, 6));
        infoPanel.setBackground(HEADER_TABEL);
        infoPanel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_TABEL, 1, true),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        infoPanel.add(buatBarisInfo("No. Transaksi: ", trx.getNoTransaksi()));
        infoPanel.add(buatBarisInfo("Tanggal: ", util.tanggalHelper.formatTanggal(trx.getTanggal(), "dd MMM yyyy")));
        infoPanel.add(buatBarisInfo("Pelanggan: ", trx.getNamaPelanggan()));
        infoPanel.add(buatBarisInfo("Kendaraan: ", trx.getPlatNomor()));
        infoPanel.add(buatBarisInfo("Mekanik: ", trx.getNamaMekanik()));
        infoPanel.add(buatBarisInfo("Kasir: ", trx.getNamaKasir()));

        DefaultTableModel detailModel = new DefaultTableModel(
                new String[] { "Jenis", "Nama Item", "Qty", "Harga Satuan", "Subtotal" }, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        for (detailTransaksi item : items) {
            detailModel.addRow(new Object[] {
                    item.getJenis(),
                    item.getNamaItem(),
                    item.getJumlah(),
                    util.formatHelper.rupiah(item.getHargaSatuan()),
                    util.formatHelper.rupiah(item.getSubtotal())
            });
        }

        JTable tblDetail = new JTable(detailModel);
        JScrollPane scrollDetail = new JScrollPane(tblDetail);
        styleDetailTable(tblDetail, scrollDetail);

        TableColumnModel dCols = tblDetail.getColumnModel();
        dCols.getColumn(0).setPreferredWidth(95);
        dCols.getColumn(1).setPreferredWidth(210);
        dCols.getColumn(2).setPreferredWidth(50);
        dCols.getColumn(3).setPreferredWidth(110);
        dCols.getColumn(4).setPreferredWidth(110);
        dCols.getColumn(0).setCellRenderer(createTextRenderer(SwingConstants.LEFT, TEKS_SEKUNDER));
        dCols.getColumn(1).setCellRenderer(createTextRenderer(SwingConstants.LEFT, TEKS_UTAMA));
        dCols.getColumn(2).setCellRenderer(createTextRenderer(SwingConstants.RIGHT, TEKS_SEKUNDER));
        dCols.getColumn(3).setCellRenderer(createTextRenderer(SwingConstants.RIGHT, TEKS_SEKUNDER));
        dCols.getColumn(4).setCellRenderer(createTextRenderer(SwingConstants.RIGHT, TEKS_UTAMA));

        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Color.WHITE);
        JLabel lblKet = new JLabel(
                items.isEmpty() ? "Tidak ada rincian item tercatat." : items.size() + " item tercatat");
        lblKet.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblKet.setForeground(TEKS_REDUP);

        JPanel kananFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        kananFooter.setBackground(Color.WHITE);
        JLabel lblTotalNota = new JLabel("Total: " + util.formatHelper.rupiah(trx.getTotal()));
        lblTotalNota.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTotalNota.setForeground(TEKS_UTAMA);

        JButton btnCetakPdf = new JButton("Cetak / PDF");
        btnCetakPdf.setFocusPainted(false);
        btnCetakPdf.setOpaque(true);
        btnCetakPdf.setContentAreaFilled(true);
        btnCetakPdf.setBackground(new Color(30, 28, 25));
        btnCetakPdf.setForeground(new Color(243, 239, 231));
        btnCetakPdf.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnCetakPdf.setBorderPainted(false);
        btnCetakPdf.setBorder(null);
        btnCetakPdf.setPreferredSize(new Dimension(108, 34));
        btnCetakPdf.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnCetakPdf.addActionListener(ev -> eksporNotaJasper(dialog, trx, items));

        JButton btnTutup = new JButton("Tutup");
        btnTutup.setFocusPainted(false);
        btnTutup.setOpaque(true);
        btnTutup.setContentAreaFilled(true);
        btnTutup.setBackground(new Color(251, 249, 244));
        btnTutup.setForeground(new Color(30, 28, 25));
        btnTutup.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnTutup.setBorderPainted(true);
        btnTutup.setBorder(new LineBorder(new Color(30, 28, 25), 1, false));
        btnTutup.setPreferredSize(new Dimension(84, 34));
        btnTutup.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnTutup.addActionListener(ev -> dialog.dispose());
        kananFooter.add(lblTotalNota);
        kananFooter.add(btnCetakPdf);
        kananFooter.add(btnTutup);

        footer.add(lblKet, BorderLayout.WEST);
        footer.add(kananFooter, BorderLayout.EAST);

        root.add(infoPanel, BorderLayout.NORTH);
        root.add(scrollDetail, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.getRootPane().registerKeyboardAction(ev -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.setSize(700, 440);
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }

    private static void eksporNotaJasper(JDialog owner, transaksiRingkas trx, List<detailTransaksi> items) {
        Map<String, Object> params = new HashMap<>();
        params.put("NO_TRANSAKSI", nilaiAtauStrip(trx.getNoTransaksi()));
        params.put("TANGGAL", util.tanggalHelper.formatTanggal(trx.getTanggal(), "dd MMM yyyy"));
        params.put("PELANGGAN", nilaiAtauStrip(trx.getNamaPelanggan()));
        params.put("KENDARAAN", nilaiAtauStrip(trx.getPlatNomor()));
        params.put("MEKANIK", nilaiAtauStrip(trx.getNamaMekanik()));
        params.put("KASIR", nilaiAtauStrip(trx.getNamaKasir()));
        params.put("TOTAL", util.formatHelper.rupiah(trx.getTotal()));
        params.put("JUMLAH_ITEM", String.valueOf(items == null ? 0 : items.size()));
        params.put("TANGGAL_CETAK", util.tanggalHelper.formatTanggal(LocalDate.now(), "dd MMM yyyy"));

        List<Map<String, ?>> rows = new ArrayList<>();
        if (items != null) {
            for (int i = 0; i < items.size(); i++) {
                detailTransaksi item = items.get(i);
                Map<String, Object> row = new HashMap<>();
                row.put("no", String.valueOf(i + 1));
                row.put("jenis", nilaiAtauStrip(item.getJenis()));
                row.put("namaItem", nilaiAtauStrip(item.getNamaItem()));
                row.put("qty", String.valueOf(item.getJumlah()));
                row.put("hargaSatuan", util.formatHelper.rupiah(item.getHargaSatuan()));
                row.put("subtotal", util.formatHelper.rupiah(item.getSubtotal()));
                rows.add(row);
            }
        }

        String noTrx = nilaiAtauStrip(trx.getNoTransaksi()).replaceAll("[^a-zA-Z0-9_-]", "_");
        util.reportHelper.tampilkanPilihanLaporan(owner, "nota_transaksi.jrxml", params, rows,
                "Nota Transaksi - " + nilaiAtauStrip(trx.getNoTransaksi()),
                "Nota_" + noTrx + ".pdf");
    }

    private static String nilaiAtauStrip(String nilai) {
        return (nilai == null || nilai.isBlank()) ? "-" : nilai;
    }

    private static JLabel buatBarisInfo(String label, String nilai) {
        JLabel lbl = new JLabel(label + (nilai == null || nilai.isBlank() ? "-" : nilai));
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbl.setForeground(TEKS_UTAMA);
        return lbl;
    }

    private static void styleDetailTable(JTable table, JScrollPane scrollPane) {
        scrollPane.setBorder(new LineBorder(BORDER_TABEL, 1, true));
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBackground(Color.WHITE);

        table.setBackground(Color.WHITE);
        table.setForeground(TEKS_UTAMA);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(38);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(GRID_TABEL);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(HEADER_TABEL);
        table.setSelectionForeground(TEKS_UTAMA);
        table.setFocusable(false);

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setResizingAllowed(false);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 34));
        header.setDefaultRenderer((tbl, value, isSelected, hasFocus, row, column) -> {
            JLabel lbl = new JLabel(value == null ? "" : value.toString());
            lbl.setOpaque(true);
            lbl.setBackground(HEADER_TABEL);
            lbl.setForeground(TEKS_REDUP);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lbl.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_TABEL),
                    BorderFactory.createEmptyBorder(0, 12, 0, 12)));
            lbl.setHorizontalAlignment(column >= 2 ? SwingConstants.RIGHT : SwingConstants.LEFT);
            return lbl;
        });
    }

    private static TableCellRenderer createTextRenderer(int alignment, Color color) {
        return (table, value, isSelected, hasFocus, row, column) -> {
            JLabel lbl = new JLabel(value == null ? "" : value.toString());
            lbl.setOpaque(true);
            lbl.setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
            lbl.setForeground(color);
            lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            lbl.setHorizontalAlignment(alignment);
            lbl.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            return lbl;
        };
    }
}
