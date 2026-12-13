package view.kasir;

import dao.kategoriSparepartDAO;
import dao.kendaraanDAO;
import dao.layananDAO;
import dao.mekanikDAO;
import dao.sparepartDAO;
import dao.transaksiDAO;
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
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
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
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import model.detailTransaksi;
import model.layanan;
import model.mekanik;
import model.sparepart;

public class transaksiForm extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(transaksiForm.class.getName());
    private static final String PLACEHOLDER_CARI_ITEM = "Cari sparepart atau layanan... (Ctrl+F)";
    private static final String PLACEHOLDER_PLAT = "Cari plat nomor (cth: E 1234 YAF)...";
    private static final String TAB_SEMUA = "SEMUA";
    private static final String TAB_LAYANAN = "LAYANAN";
    private static final String TAB_SPAREPART = "SPAREPART";
    private static final String PILIH_MEKANIK = "Pilih mekanik";
    private static final String SEMUA_KATEGORI = "Semua Kategori";
    private static final Color COLOR_PLACEHOLDER = new Color(148, 163, 184);
    private static final Color COLOR_TEXT = new Color(15, 23, 42);
    private static final Color COLOR_MUTED = new Color(100, 116, 139);

    private static class KatalogItem {
        final boolean isLayanan;
        final int id;
        final String nama;
        final String kategori;
        final BigDecimal harga;
        final int stok;
        final int stokMinimum;

        KatalogItem(boolean isLayanan, int id, String nama, String kategori,
                    BigDecimal harga, int stok, int stokMinimum) {
            this.isLayanan = isLayanan;
            this.id = id;
            this.nama = nama;
            this.kategori = kategori;
            this.harga = harga == null ? BigDecimal.ZERO : harga;
            this.stok = stok;
            this.stokMinimum = stokMinimum;
        }
    }

    private static class PesananItem {
        final KatalogItem item;
        int qty;

        PesananItem(KatalogItem item, int qty) {
            this.item = item;
            this.qty = qty;
        }

        BigDecimal getSubtotal() {
            return item.harga.multiply(BigDecimal.valueOf(qty));
        }
    }

    private final List<KatalogItem> daftarKatalog = new ArrayList<>();
    private final List<KatalogItem> daftarKatalogTampil = new ArrayList<>();
    private final List<PesananItem> daftarPesanan = new ArrayList<>();
    private final Map<String, Integer> mekanikMap = new LinkedHashMap<>();
    private String tabFilterAktif = TAB_SEMUA;
    private kendaraanDAO.InfoKendaraan kendaraanTerpilih;
    private boolean sedangMemuatFilter = false;


    public transaksiForm() {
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
        util.sidebarHelper.setMenuAktif(btnNavTransaksi, navButtons);
        styleTransaksiUI();
        muatDataAwal();
        pasangListener();
        renderPesanan();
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

    private void styleTransaksiUI() {
        btnKeluar.setBackground(new java.awt.Color(251, 249, 244));
        btnKeluar.setForeground(new java.awt.Color(163, 40, 24));
        btnKeluar.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(163, 40, 24), 1, false));
        btnKeluar.setBorderPainted(true);
        btnKeluar.setFocusPainted(false);
        btnKeluar.setOpaque(true);
        btnKeluar.setContentAreaFilled(true);
        btnKeluar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        styleComboBox(cmbKategori, cmbMekanik);

        javax.swing.JButton[] plainButtons = {
            btnReset, btnCariItem, btnCariKendaraan, btnTabSemua, btnTabLayanan, btnTabSparepart, btnBayar
        };
        for (javax.swing.JButton btn : plainButtons) {
            btn.setFocusPainted(false);
            btn.setOpaque(true);
            btn.setContentAreaFilled(true);
        }

        javax.swing.JButton[] biasaButtons = { btnReset, btnCariItem, btnCariKendaraan };
        for (javax.swing.JButton btn : biasaButtons) {
            btn.setBackground(new java.awt.Color(251, 249, 244));
            btn.setForeground(new java.awt.Color(30, 28, 25));
            btn.setBorderPainted(true);
            btn.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(30, 28, 25), 1, false));
        }

        btnTabSemua.setBackground(new java.awt.Color(251, 249, 244));
        btnTabSemua.setForeground(new java.awt.Color(30, 28, 25));
        btnTabSemua.setBorderPainted(true);
        btnTabSemua.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(216, 209, 194), 1, false));

        btnTabLayanan.setBackground(new java.awt.Color(233, 227, 214));
        btnTabLayanan.setForeground(new java.awt.Color(98, 92, 81));
        btnTabLayanan.setBorderPainted(false);
        btnTabLayanan.setBorder(null);

        btnTabSparepart.setBackground(new java.awt.Color(233, 227, 214));
        btnTabSparepart.setForeground(new java.awt.Color(98, 92, 81));
        btnTabSparepart.setBorderPainted(false);
        btnTabSparepart.setBorder(null);

        btnBayar.setBackground(new java.awt.Color(30, 28, 25));
        btnBayar.setForeground(new java.awt.Color(243, 239, 231));
        btnBayar.setBorderPainted(false);

        lblBadgeOpsional.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 8, 3, 8));
        lblBadgeItem.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 8, 3, 8));

        java.awt.Cursor handCursor = java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR);
        lblDaftarKendaraan.setCursor(handCursor);

        attachPlaceholder(txtCariItem, PLACEHOLDER_CARI_ITEM);
        attachPlaceholder(txtPlatNomor, PLACEHOLDER_PLAT);

        txtCariItem.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createLineBorder(new java.awt.Color(203, 213, 225), 1, true),
            javax.swing.BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        txtPlatNomor.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createLineBorder(new java.awt.Color(203, 213, 225), 1, true),
            javax.swing.BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));

        styleCatalogTable();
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

    private void styleCatalogTable() {
        scrollKatalog.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240), 1, true));
        scrollKatalog.getViewport().setBackground(java.awt.Color.WHITE);
        scrollKatalog.setBackground(java.awt.Color.WHITE);

        scrollPesanan.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 0, 1, 0, new java.awt.Color(241, 245, 249)));
        scrollPesanan.getViewport().setBackground(java.awt.Color.WHITE);
        scrollPesanan.setBackground(java.awt.Color.WHITE);

        tblKatalog.setBackground(java.awt.Color.WHITE);
        tblKatalog.setForeground(new java.awt.Color(15, 23, 42));
        tblKatalog.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
        tblKatalog.setRowHeight(42);
        tblKatalog.setShowHorizontalLines(true);
        tblKatalog.setShowVerticalLines(false);
        tblKatalog.setGridColor(new java.awt.Color(241, 245, 249));
        tblKatalog.setIntercellSpacing(new java.awt.Dimension(0, 1));
        tblKatalog.setFillsViewportHeight(true);
        tblKatalog.setSelectionBackground(new java.awt.Color(248, 250, 252));
        tblKatalog.setSelectionForeground(new java.awt.Color(15, 23, 42));
        tblKatalog.setFocusable(true);

        javax.swing.table.JTableHeader header = tblKatalog.getTableHeader();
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
            int align = (column == 2 || column == 3) ? javax.swing.SwingConstants.RIGHT : javax.swing.SwingConstants.LEFT;
            lbl.setHorizontalAlignment(align);
            return lbl;
        });

        javax.swing.table.TableColumnModel cols = tblKatalog.getColumnModel();
        cols.getColumn(0).setPreferredWidth(185);
        cols.getColumn(1).setPreferredWidth(100);
        cols.getColumn(2).setPreferredWidth(95);
        cols.getColumn(3).setPreferredWidth(85);
        cols.getColumn(4).setPreferredWidth(105);
        cols.getColumn(4).setMaxWidth(120);

        cols.getColumn(0).setCellRenderer(createTextRenderer(javax.swing.SwingConstants.LEFT, new java.awt.Color(15, 23, 42)));
        cols.getColumn(1).setCellRenderer(createJenisBadgeRenderer());
        cols.getColumn(2).setCellRenderer(createTextRenderer(javax.swing.SwingConstants.RIGHT, new java.awt.Color(15, 23, 42)));
        cols.getColumn(3).setCellRenderer(createTextRenderer(javax.swing.SwingConstants.RIGHT, new java.awt.Color(15, 23, 42)));
        cols.getColumn(4).setCellRenderer(createTambahButtonRenderer());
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

    private javax.swing.table.TableCellRenderer createJenisBadgeRenderer() {
        return (table, value, isSelected, hasFocus, row, column) -> {
            String text = value == null ? "" : value.toString();
            javax.swing.JPanel wrapper = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 12, 8));
            wrapper.setOpaque(true);
            wrapper.setBackground(isSelected ? table.getSelectionBackground() : java.awt.Color.WHITE);

            if ("Layanan".equalsIgnoreCase(text)) {
                javax.swing.JLabel badge = new javax.swing.JLabel(text);
                badge.setOpaque(true);
                badge.setBackground(new java.awt.Color(241, 245, 249));
                badge.setForeground(new java.awt.Color(71, 85, 105));
                badge.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 11));
                badge.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 8, 3, 8));
                wrapper.add(badge);
            } else {
                javax.swing.JLabel lbl = new javax.swing.JLabel(text);
                lbl.setForeground(new java.awt.Color(51, 65, 85));
                lbl.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
                wrapper.add(lbl);
            }
            return wrapper;
        };
    }

    private javax.swing.table.TableCellRenderer createTambahButtonRenderer() {
        return (table, value, isSelected, hasFocus, row, column) -> {
            javax.swing.JPanel wrapper = new javax.swing.JPanel(new java.awt.GridBagLayout());
            wrapper.setOpaque(true);
            wrapper.setBackground(isSelected ? table.getSelectionBackground() : java.awt.Color.WHITE);

            javax.swing.JButton btn = new javax.swing.JButton("+ Tambah");
            btn.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 12));
            btn.setBackground(new java.awt.Color(251, 249, 244));
            btn.setForeground(new java.awt.Color(30, 28, 25));
            btn.setOpaque(true);
            btn.setContentAreaFilled(true);
            btn.setBorderPainted(true);
            btn.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(new java.awt.Color(30, 28, 25), 1, false),
                javax.swing.BorderFactory.createEmptyBorder(4, 10, 4, 10)
            ));
            btn.setFocusPainted(false);
            wrapper.add(btn);
            return wrapper;
        };
    }

    private void muatDataAwal() {
        muatNoTransaksi();
        muatKategori();
        muatMekanik();
        muatKatalog();
    }

    private void muatNoTransaksi() {
        String tgl = util.tanggalHelper.formatTanggal(LocalDate.now(), "dd MMM yyyy");
        try {
            String nextNo = new transaksiDAO().generateNoTransaksi();
            lblNoTransaksi.setText("No. " + nextNo + " (otomatis) · " + tgl);
        } catch (SQLException e) {
            lblNoTransaksi.setText("No. - (otomatis) · " + tgl);
        }
    }

    private void muatKategori() {
        sedangMemuatFilter = true;
        try {
            DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
            model.addElement(SEMUA_KATEGORI);
            model.addElement("Layanan");
            for (model.kategoriSparepart kat : new kategoriSparepartDAO().getAll()) {
                if (kat.getNamaKategori() != null && !kat.getNamaKategori().isBlank()) {
                    model.addElement(kat.getNamaKategori());
                }
            }
            cmbKategori.setModel(model);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Gagal memuat kategori: " + e.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        } finally {
            sedangMemuatFilter = false;
        }
    }

    private void muatMekanik() {
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
        model.addElement(PILIH_MEKANIK);
        mekanikMap.clear();
        try {
            for (mekanik m : new mekanikDAO().getAll()) {
                if (m.getNamaMekanik() != null && !m.getNamaMekanik().isBlank()) {
                    model.addElement(m.getNamaMekanik());
                    mekanikMap.put(m.getNamaMekanik(), m.getIdMekanik());
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Gagal memuat daftar mekanik: " + e.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
        cmbMekanik.setModel(model);
    }

    private void muatKatalog() {
        daftarKatalog.clear();
        try {
            for (layanan l : new layananDAO().getAll()) {
                daftarKatalog.add(new KatalogItem(
                        true,
                        l.getIdLayanan(),
                        l.getNamaLayanan(),
                        "Layanan",
                        l.getHarga(),
                        Integer.MAX_VALUE,
                        0));
            }
            for (sparepart sp : new sparepartDAO().getAllWithKategori()) {
                String kat = (sp.getNamaKategori() == null || sp.getNamaKategori().isBlank())
                        ? "Sparepart"
                        : sp.getNamaKategori();
                daftarKatalog.add(new KatalogItem(
                        false,
                        sp.getIdSparepart(),
                        sp.getNamaSparepart(),
                        kat,
                        sp.getHargaJual(),
                        sp.getStok(),
                        sp.getStokMinimum()));
            }
            terapkanFilterKatalog();
        } catch (SQLException e) {
            ((DefaultTableModel) tblKatalog.getModel()).setRowCount(0);
            lblInfoKatalog.setText("Gagal memuat katalog item.");
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Gagal memuat katalog layanan & sparepart: " + e.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void pasangListener() {
        Cursor handCursor = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR);
        btnReset.setCursor(handCursor);
        btnCariItem.setCursor(handCursor);
        btnTabSemua.setCursor(handCursor);
        btnTabLayanan.setCursor(handCursor);
        btnTabSparepart.setCursor(handCursor);
        btnCariKendaraan.setCursor(handCursor);
        btnBayar.setCursor(handCursor);

        btnTabSemua.addActionListener(e -> pilihTabFilter(TAB_SEMUA));
        btnTabLayanan.addActionListener(e -> pilihTabFilter(TAB_LAYANAN));
        btnTabSparepart.addActionListener(e -> pilihTabFilter(TAB_SPAREPART));

        cmbKategori.addActionListener(e -> {
            if (!sedangMemuatFilter) {
                terapkanFilterKatalog();
            }
        });

        btnCariItem.addActionListener(e -> terapkanFilterKatalog());
        txtCariItem.addActionListener(e -> terapkanFilterKatalog());
        txtCariItem.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { terapkanFilterKatalog(); }
            @Override
            public void removeUpdate(DocumentEvent e) { terapkanFilterKatalog(); }
            @Override
            public void changedUpdate(DocumentEvent e) { terapkanFilterKatalog(); }
        });

        tblKatalog.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblKatalog.rowAtPoint(e.getPoint());
                if (row >= 0 && row < daftarKatalogTampil.size()) {
                    tambahKePesanan(daftarKatalogTampil.get(row));
                }
            }
        });
        tblKatalog.getInputMap(JComponent.WHEN_FOCUSED).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "tambahItem");
        tblKatalog.getActionMap().put("tambahItem", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                int row = tblKatalog.getSelectedRow();
                if (row >= 0 && row < daftarKatalogTampil.size()) {
                    tambahKePesanan(daftarKatalogTampil.get(row));
                }
            }
        });

        btnCariKendaraan.addActionListener(e -> cariKendaraan());
        txtPlatNomor.addActionListener(e -> cariKendaraan());

        lblDaftarKendaraan.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    tampilkanDialogDaftarKendaraan();
                }
            }
        });

        btnReset.addActionListener(e -> resetTransaksi(true));
        btnBayar.addActionListener(e -> bayarDanSimpan());

        getRootPane().registerKeyboardAction(e -> {
            txtCariItem.requestFocusInWindow();
            txtCariItem.selectAll();
        }, KeyStroke.getKeyStroke(KeyEvent.VK_F, KeyEvent.CTRL_DOWN_MASK), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private void pilihTabFilter(String tab) {
        tabFilterAktif = tab;
        sedangMemuatFilter = true;
        try {
            Object selected = cmbKategori.getSelectedItem();
            String katStr = selected == null ? SEMUA_KATEGORI : selected.toString();
            if (TAB_LAYANAN.equals(tab) && !SEMUA_KATEGORI.equals(katStr) && !"Layanan".equals(katStr)) {
                cmbKategori.setSelectedItem(SEMUA_KATEGORI);
            } else if (TAB_SPAREPART.equals(tab) && "Layanan".equals(katStr)) {
                cmbKategori.setSelectedItem(SEMUA_KATEGORI);
            }
        } finally {
            sedangMemuatFilter = false;
        }

        styleTabFilter(btnTabSemua, TAB_SEMUA.equals(tab));
        styleTabFilter(btnTabLayanan, TAB_LAYANAN.equals(tab));
        styleTabFilter(btnTabSparepart, TAB_SPAREPART.equals(tab));
        terapkanFilterKatalog();
    }

    private void styleTabFilter(JButton btn, boolean aktif) {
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

    private void terapkanFilterKatalog() {
        String keyword = getFieldValue(txtCariItem, PLACEHOLDER_CARI_ITEM).toLowerCase(Locale.ROOT);
        Object selectedKat = cmbKategori.getSelectedItem();
        String kategoriDipilih = selectedKat == null ? SEMUA_KATEGORI : selectedKat.toString();

        DefaultTableModel model = (DefaultTableModel) tblKatalog.getModel();
        model.setRowCount(0);
        daftarKatalogTampil.clear();

        for (KatalogItem item : daftarKatalog) {
            if (TAB_LAYANAN.equals(tabFilterAktif) && !item.isLayanan) {
                continue;
            }
            if (TAB_SPAREPART.equals(tabFilterAktif) && item.isLayanan) {
                continue;
            }
            if (!SEMUA_KATEGORI.equalsIgnoreCase(kategoriDipilih)
                    && !item.kategori.equalsIgnoreCase(kategoriDipilih)) {
                continue;
            }
            if (!keyword.isEmpty()) {
                String idStr = String.valueOf(item.id);
                String namaLower = item.nama == null ? "" : item.nama.toLowerCase(Locale.ROOT);
                String katLower = item.kategori == null ? "" : item.kategori.toLowerCase(Locale.ROOT);
                if (!namaLower.contains(keyword) && !katLower.contains(keyword) && !idStr.contains(keyword)) {
                    continue;
                }
            }

            daftarKatalogTampil.add(item);
            String stokLabel = item.isLayanan ? "-" : String.valueOf(item.stok);

            model.addRow(new Object[] {
                    item.nama,
                    item.kategori,
                    util.formatHelper.rupiah(item.harga),
                    stokLabel,
                    "+ Tambah"
            });
        }

        lblInfoKatalog.setText("Menampilkan " + daftarKatalogTampil.size()
                + " item · klik baris atau tekan Enter untuk menambah");
    }

    private void tambahKePesanan(KatalogItem item) {
        if (!item.isLayanan && item.stok <= 0) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Stok sparepart \"" + item.nama + "\" sedang habis.",
                    "Stok Habis", JOptionPane.WARNING_MESSAGE);
            return;
        }

        for (PesananItem p : daftarPesanan) {
            if (p.item.isLayanan == item.isLayanan && p.item.id == item.id) {
                if (!item.isLayanan && p.qty + 1 > item.stok) {
                    JOptionPane.showMessageDialog(getWindowAktif(),
                            "Jumlah melebihi stok tersedia (" + item.stok + ").",
                            "Stok Terbatas", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                p.qty++;
                renderPesanan();
                return;
            }
        }

        daftarPesanan.add(new PesananItem(item, 1));
        renderPesanan();
    }

    private void renderPesanan() {
        panelDaftarPesanan.removeAll();
        int totalQty = 0;
        BigDecimal totalHarga = BigDecimal.ZERO;

        if (daftarPesanan.isEmpty()) {
            panelDaftarPesanan.setLayout(new BorderLayout());
            lblPesananKosong.setHorizontalAlignment(SwingConstants.CENTER);
            panelDaftarPesanan.add(lblPesananKosong, BorderLayout.CENTER);
        } else {
            panelDaftarPesanan.setLayout(new BoxLayout(panelDaftarPesanan, BoxLayout.Y_AXIS));
            for (int i = 0; i < daftarPesanan.size(); i++) {
                final PesananItem p = daftarPesanan.get(i);
                totalQty += p.qty;
                totalHarga = totalHarga.add(p.getSubtotal());
                panelDaftarPesanan.add(buatKartuPesanan(p));
                if (i < daftarPesanan.size() - 1) {
                    panelDaftarPesanan.add(Box.createVerticalStrut(6));
                }
            }
        }

        lblBadgeItem.setText(totalQty + " item");
        lblJumlahItemValue.setText(String.valueOf(totalQty));
        lblTotalValue.setText(util.formatHelper.rupiah(totalHarga));

        panelDaftarPesanan.revalidate();
        panelDaftarPesanan.repaint();
        scrollPesanan.revalidate();
        scrollPesanan.repaint();
    }

    private JPanel buatKartuPesanan(final PesananItem p) {
        JPanel kartu = new JPanel(new BorderLayout(8, 4));
        kartu.setBackground(new Color(248, 250, 252));
        kartu.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(226, 232, 240), 1, false),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        kartu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        kartu.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel kiri = new JPanel();
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));
        kiri.setOpaque(false);

        JLabel lblNama = new JLabel(p.item.nama);
        lblNama.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblNama.setForeground(COLOR_TEXT);
        JLabel lblDetail = new JLabel(p.item.kategori + " · " + util.formatHelper.rupiah(p.item.harga));
        lblDetail.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblDetail.setForeground(COLOR_MUTED);
        kiri.add(lblNama);
        kiri.add(lblDetail);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 2));
        kanan.setOpaque(false);

        JButton btnKurang = buatTombolMini("-", false);
        JLabel lblQty = new JLabel(String.valueOf(p.qty), SwingConstants.CENTER);
        lblQty.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblQty.setForeground(COLOR_TEXT);
        lblQty.setPreferredSize(new Dimension(24, 24));
        JButton btnTambahQty = buatTombolMini("+", false);

        JLabel lblSub = new JLabel(util.formatHelper.rupiah(p.getSubtotal()));
        lblSub.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblSub.setForeground(COLOR_TEXT);
        lblSub.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 4));

        JButton btnHapusItem = buatTombolMini("\u00D7", true);

        btnKurang.addActionListener(e -> {
            if (p.qty > 1) {
                p.qty--;
            } else {
                daftarPesanan.remove(p);
            }
            renderPesanan();
        });
        btnTambahQty.addActionListener(e -> {
            if (!p.item.isLayanan && p.qty + 1 > p.item.stok) {
                JOptionPane.showMessageDialog(getWindowAktif(),
                        "Jumlah melebihi stok tersedia (" + p.item.stok + ").",
                        "Stok Terbatas", JOptionPane.WARNING_MESSAGE);
                return;
            }
            p.qty++;
            renderPesanan();
        });
        btnHapusItem.addActionListener(e -> {
            daftarPesanan.remove(p);
            renderPesanan();
        });

        kanan.add(btnKurang);
        kanan.add(lblQty);
        kanan.add(btnTambahQty);
        kanan.add(lblSub);
        kanan.add(btnHapusItem);

        kartu.add(kiri, BorderLayout.CENTER);
        kartu.add(kanan, BorderLayout.EAST);
        return kartu;
    }

    private JButton buatTombolMini(String teks, boolean bahaya) {
        JButton btn = new JButton(teks);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorderPainted(true);
        btn.setPreferredSize(new Dimension(26, 24));
        btn.setMargin(new java.awt.Insets(0, 0, 0, 0));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (bahaya) {
            btn.setBackground(new Color(251, 249, 244));
            btn.setForeground(new Color(163, 40, 24));
            btn.setBorder(new LineBorder(new Color(163, 40, 24), 1, false));
        } else {
            btn.setBackground(new Color(251, 249, 244));
            btn.setForeground(new Color(30, 28, 25));
            btn.setBorder(new LineBorder(new Color(30, 28, 25), 1, false));
        }
        return btn;
    }

    private void cariKendaraan() {
        String keyword = getFieldValue(txtPlatNomor, PLACEHOLDER_PLAT);
        try {
            List<kendaraanDAO.InfoKendaraan> hasil = new kendaraanDAO().cariByPlat(keyword);
            if (hasil.isEmpty()) {
                JOptionPane.showMessageDialog(getWindowAktif(),
                        "Kendaraan dengan plat \"" + (keyword.isEmpty() ? "-" : keyword) + "\" tidak ditemukan.\n"
                        + "Klik \"Plat tidak ditemukan? Daftarkan kendaraan baru\" untuk mendaftar.",
                        "Informasi", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            kendaraanDAO.InfoKendaraan dipilih;
            if (hasil.size() == 1) {
                dipilih = hasil.get(0);
            } else {
                String[] opsi = new String[hasil.size()];
                for (int i = 0; i < hasil.size(); i++) {
                    kendaraanDAO.InfoKendaraan k = hasil.get(i);
                    opsi[i] = k.getPlatNomor() + " · " + k.getMerek() + " " + k.getTipe()
                            + " (" + k.getNamaPelanggan() + ")";
                }
                Object pilih = JOptionPane.showInputDialog(getWindowAktif(),
                        "Ditemukan beberapa kendaraan. Pilih salah satu:",
                        "Pilih Kendaraan", JOptionPane.PLAIN_MESSAGE, null, opsi, opsi[0]);
                if (pilih == null) {
                    return;
                }
                int idx = java.util.Arrays.asList(opsi).indexOf(pilih.toString());
                dipilih = idx >= 0 ? hasil.get(idx) : hasil.get(0);
            }
            setKendaraanTerpilih(dipilih);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Gagal mencari kendaraan: " + e.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void setKendaraanTerpilih(kendaraanDAO.InfoKendaraan k) {
        this.kendaraanTerpilih = k;
        if (k == null) {
            lblNamaKendaraan.setForeground(COLOR_MUTED);
            lblNamaKendaraan.setText("Belum ada kendaraan dipilih");
            lblPemilikKendaraan.setText("Pemilik: - · -");
            lblServisTerakhir.setText("Servis terakhir: -");
            return;
        }
        String tahunStr = k.getTahun() == null ? "-" : String.valueOf(k.getTahun());
        String hpStr = (k.getNoHp() == null || k.getNoHp().isBlank()) ? "-" : k.getNoHp();
        String servisStr = k.getServisTerakhir() == null
                ? "Belum pernah"
                : util.tanggalHelper.formatTanggal(k.getServisTerakhir(), "dd MMM yyyy");
        lblNamaKendaraan.setForeground(COLOR_TEXT);
        lblNamaKendaraan.setText(k.getPlatNomor() + " · " + k.getMerek() + " " + k.getTipe() + " (" + tahunStr + ")");
        lblPemilikKendaraan.setText("Pemilik: " + k.getNamaPelanggan() + " · " + hpStr);
        lblServisTerakhir.setText("Servis terakhir: " + servisStr);
        txtPlatNomor.setForeground(COLOR_TEXT);
        txtPlatNomor.setText(k.getPlatNomor());
    }

    private void tampilkanDialogDaftarKendaraan() {
        final JDialog dialog = new JDialog(getWindowAktif(), "Daftarkan Kendaraan Baru",
                JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel konten = new JPanel(new BorderLayout(0, 14));
        konten.setBackground(Color.WHITE);
        konten.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel lblJudulDialog = new JLabel("Daftarkan Kendaraan Baru");
        lblJudulDialog.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblJudulDialog.setForeground(COLOR_TEXT);
        JButton btnTutup = new JButton("\u00D7");
        btnTutup.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        btnTutup.setBackground(new Color(251, 249, 244));
        btnTutup.setForeground(new Color(30, 28, 25));
        btnTutup.setOpaque(true);
        btnTutup.setContentAreaFilled(true);
        btnTutup.setBorderPainted(true);
        btnTutup.setBorder(new LineBorder(new Color(30, 28, 25), 1, false));
        btnTutup.setFocusPainted(false);
        btnTutup.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        header.add(lblJudulDialog, BorderLayout.WEST);
        header.add(btnTutup, BorderLayout.EAST);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);

        final JTextField fPlat = buatFieldDialog("Contoh: E 1234 YAF");
        String platKetik = getFieldValue(txtPlatNomor, PLACEHOLDER_PLAT);
        if (!platKetik.isEmpty()) {
            fPlat.setForeground(COLOR_TEXT);
            fPlat.setText(platKetik.toUpperCase(Locale.ROOT));
        }
        final JTextField fMerek = buatFieldDialog("Contoh: Honda");
        final JTextField fTipe = buatFieldDialog("Contoh: Beat");
        final JTextField fTahun = buatFieldDialog("Contoh: 2021");
        final JTextField fNama = buatFieldDialog("Masukkan nama pelanggan");
        final JTextField fNoHp = buatFieldDialog("Contoh: 0812xxxxxxxx");
        final JTextField fAlamat = buatFieldDialog("Masukkan alamat (opsional)");

        form.add(buatBlokField("Plat nomor *", fPlat));
        form.add(Box.createVerticalStrut(8));
        form.add(buatBlokField("Merek *", fMerek));
        form.add(Box.createVerticalStrut(8));
        form.add(buatBlokField("Tipe *", fTipe));
        form.add(Box.createVerticalStrut(8));
        form.add(buatBlokField("Tahun", fTahun));
        form.add(Box.createVerticalStrut(8));
        form.add(buatBlokField("Nama pelanggan *", fNama));
        form.add(Box.createVerticalStrut(8));
        form.add(buatBlokField("No. HP", fNoHp));
        form.add(Box.createVerticalStrut(8));
        form.add(buatBlokField("Alamat", fAlamat));

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        footer.setOpaque(false);

        JButton btnBatalDialog = new JButton("Batal");
        btnBatalDialog.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnBatalDialog.setForeground(new Color(30, 28, 25));
        btnBatalDialog.setBackground(new Color(251, 249, 244));
        btnBatalDialog.setFocusPainted(false);
        btnBatalDialog.setOpaque(true);
        btnBatalDialog.setContentAreaFilled(true);
        btnBatalDialog.setBorderPainted(true);
        btnBatalDialog.setBorder(new LineBorder(new Color(30, 28, 25), 1, false));
        btnBatalDialog.setPreferredSize(new Dimension(90, 34));
        btnBatalDialog.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JButton btnSimpanDialog = new JButton("Simpan");
        btnSimpanDialog.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnSimpanDialog.setForeground(new Color(243, 239, 231));
        btnSimpanDialog.setBackground(new Color(30, 28, 25));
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
            String plat = getFieldValue(fPlat, "Contoh: E 1234 YAF");
            String merek = getFieldValue(fMerek, "Contoh: Honda");
            String tipe = getFieldValue(fTipe, "Contoh: Beat");
            String tahunStr = getFieldValue(fTahun, "Contoh: 2021");
            String nama = getFieldValue(fNama, "Masukkan nama pelanggan");
            String hp = getFieldValue(fNoHp, "Contoh: 0812xxxxxxxx");
            String alamat = getFieldValue(fAlamat, "Masukkan alamat (opsional)");

            if (plat.isEmpty() || merek.isEmpty() || tipe.isEmpty() || nama.isEmpty()) {
                JOptionPane.showMessageDialog(dialog,
                        "Plat nomor, merek, tipe, dan nama pelanggan wajib diisi.",
                        "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Integer tahun = null;
            if (!tahunStr.isEmpty()) {
                try {
                    tahun = Integer.valueOf(tahunStr);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(dialog,
                            "Tahun harus berupa angka.",
                            "Validasi", JOptionPane.WARNING_MESSAGE);
                    fTahun.requestFocusInWindow();
                    return;
                }
            }

            try {
                kendaraanDAO.InfoKendaraan baru = new kendaraanDAO().simpanBaru(
                        plat, merek, tipe, tahun, nama, hp, alamat);
                dialog.dispose();
                setKendaraanTerpilih(baru);
                JOptionPane.showMessageDialog(getWindowAktif(),
                        "Kendaraan " + baru.getPlatNomor() + " berhasil didaftarkan.",
                        "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Gagal mendaftarkan kendaraan: " + ex.getMessage(),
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
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        field.setPreferredSize(new Dimension(320, 32));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        attachPlaceholder(field, placeholder);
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
        blok.add(Box.createVerticalStrut(3));
        blok.add(field);
        blok.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
        return blok;
    }

    private void resetTransaksi(boolean resetFilter) {
        daftarPesanan.clear();
        renderPesanan();
        setKendaraanTerpilih(null);
        txtPlatNomor.setForeground(COLOR_PLACEHOLDER);
        txtPlatNomor.setText(PLACEHOLDER_PLAT);
        if (cmbMekanik.getItemCount() > 0) {
            cmbMekanik.setSelectedIndex(0);
        }
        if (resetFilter) {
            txtCariItem.setForeground(COLOR_PLACEHOLDER);
            txtCariItem.setText(PLACEHOLDER_CARI_ITEM);
            sedangMemuatFilter = true;
            try {
                if (cmbKategori.getItemCount() > 0) {
                    cmbKategori.setSelectedIndex(0);
                }
            } finally {
                sedangMemuatFilter = false;
            }
            pilihTabFilter(TAB_SEMUA);
        }
        muatNoTransaksi();
        muatKatalog();
    }

    private void bayarDanSimpan() {
        if (daftarPesanan.isEmpty()) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Pilih minimal satu layanan atau sparepart terlebih dahulu.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean adaLayanan = false;
        BigDecimal total = BigDecimal.ZERO;
        int totalItem = 0;
        for (PesananItem p : daftarPesanan) {
            if (p.item.isLayanan) {
                adaLayanan = true;
            }
            total = total.add(p.getSubtotal());
            totalItem += p.qty;
        }

        Object mekObj = cmbMekanik.getSelectedItem();
        String namaMek = mekObj == null ? "" : mekObj.toString();
        Integer idMekanik = mekanikMap.get(namaMek);
        if (adaLayanan && idMekanik == null) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Pilih mekanik terlebih dahulu karena terdapat item layanan.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            cmbMekanik.requestFocusInWindow();
            return;
        }

        Integer idKasir = util.session.getIdPenggunaAktif();
        if (idKasir == null) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Sesi kasir tidak ditemukan. Silakan login terlebih dahulu.",
                    "Sesi Tidak Valid", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(getWindowAktif(),
                "Simpan transaksi dengan " + totalItem + " item sebesar "
                + util.formatHelper.rupiah(total) + "?",
                "Konfirmasi Pembayaran", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        List<detailTransaksi> detailList = new ArrayList<>();
        for (PesananItem p : daftarPesanan) {
            detailTransaksi d = new detailTransaksi();
            d.setIdLayanan(p.item.isLayanan ? p.item.id : null);
            d.setIdSparepart(p.item.isLayanan ? null : p.item.id);
            d.setNamaItem(p.item.nama);
            d.setJumlah(p.qty);
            d.setHargaSatuan(p.item.harga);
            d.setSubtotal(p.getSubtotal());
            detailList.add(d);
        }

        Integer idKendaraan = kendaraanTerpilih == null ? null : kendaraanTerpilih.getIdKendaraan();
        try {
            String noBaru = new transaksiDAO().simpanTransaksi(
                    LocalDate.now(), idKasir, idKendaraan, idMekanik, detailList);
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Transaksi " + noBaru + " berhasil disimpan.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            boolean cetakNota = chkCetakNota.isSelected();
            resetTransaksi(false);
            if (cetakNota) {
                util.notaDialogHelper.tampilkan(getWindowAktif(), noBaru);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(getWindowAktif(),
                    "Gagal menyimpan transaksi: " + e.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Window getWindowAktif() {
        Window w = SwingUtilities.getWindowAncestor(panelKonten);
        return w != null ? w : this;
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
        lblNoTransaksi = new javax.swing.JLabel();
        btnReset = new javax.swing.JButton();
        panelMainGrid = new javax.swing.JPanel();
        panelKatalog = new javax.swing.JPanel();
        txtCariItem = new javax.swing.JTextField();
        cmbKategori = new javax.swing.JComboBox<>();
        btnCariItem = new javax.swing.JButton();
        panelTabs = new javax.swing.JPanel();
        btnTabSemua = new javax.swing.JButton();
        btnTabLayanan = new javax.swing.JButton();
        btnTabSparepart = new javax.swing.JButton();
        scrollKatalog = new javax.swing.JScrollPane();
        tblKatalog = new javax.swing.JTable();
        lblInfoKatalog = new javax.swing.JLabel();
        panelRingkasan = new javax.swing.JPanel();
        lblKendaraan = new javax.swing.JLabel();
        lblBadgeOpsional = new javax.swing.JLabel();
        txtPlatNomor = new javax.swing.JTextField();
        btnCariKendaraan = new javax.swing.JButton();
        panelInfoKendaraan = new javax.swing.JPanel();
        lblNamaKendaraan = new javax.swing.JLabel();
        lblPemilikKendaraan = new javax.swing.JLabel();
        lblServisTerakhir = new javax.swing.JLabel();
        lblDaftarKendaraan = new javax.swing.JLabel();
        lblMekanik = new javax.swing.JLabel();
        cmbMekanik = new javax.swing.JComboBox<>();
        lblHintMekanik = new javax.swing.JLabel();
        lblRincianPesanan = new javax.swing.JLabel();
        lblBadgeItem = new javax.swing.JLabel();
        scrollPesanan = new javax.swing.JScrollPane();
        panelDaftarPesanan = new javax.swing.JPanel();
        lblPesananKosong = new javax.swing.JLabel();
        panelTotalBox = new javax.swing.JPanel();
        lblJumlahItemLabel = new javax.swing.JLabel();
        lblJumlahItemValue = new javax.swing.JLabel();
        lblTotalLabel = new javax.swing.JLabel();
        lblTotalValue = new javax.swing.JLabel();
        chkCetakNota = new javax.swing.JCheckBox();
        btnBayar = new javax.swing.JButton();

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
        btnNavSparepart.addActionListener(this::btnNavSparepartActionPerformed);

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
        lblHeaderTitle.setText("Transaksi Baru");

        lblNoTransaksi.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblNoTransaksi.setForeground(new java.awt.Color(100, 116, 139));
        lblNoTransaksi.setText("No. - (otomatis) · -");

        btnReset.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnReset.setForeground(new java.awt.Color(15, 23, 42));
        btnReset.setText("Reset");
        btnReset.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(203, 213, 225), 1, true));

        javax.swing.GroupLayout panelHeaderLayout = new javax.swing.GroupLayout(panelHeader);
        panelHeader.setLayout(panelHeaderLayout);
        panelHeaderLayout.setHorizontalGroup(
            panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelHeaderLayout.createSequentialGroup()
                .addGroup(panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblHeaderTitle)
                    .addComponent(lblNoTransaksi))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnReset, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        panelHeaderLayout.setVerticalGroup(
            panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelHeaderLayout.createSequentialGroup()
                .addGroup(panelHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelHeaderLayout.createSequentialGroup()
                        .addComponent(lblHeaderTitle)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblNoTransaksi))
                    .addGroup(panelHeaderLayout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(btnReset, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(0, 0, Short.MAX_VALUE))
        );

        panelMainGrid.setBackground(new java.awt.Color(255, 255, 255));

        panelKatalog.setBackground(new java.awt.Color(255, 255, 255));
        panelKatalog.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(203, 213, 225), 1, true));

        txtCariItem.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtCariItem.setForeground(new java.awt.Color(148, 163, 184));
        txtCariItem.setText("Cari sparepart atau layanan... (Ctrl+F)");

        cmbKategori.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cmbKategori.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Kategori", "Semua Kategori", "Layanan", "Pelumasan", "Kelistrikan", "Pengereman" }));

        btnCariItem.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnCariItem.setForeground(new java.awt.Color(15, 23, 42));
        btnCariItem.setText("Cari");
        btnCariItem.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(203, 213, 225), 1, true));

        panelTabs.setBackground(new java.awt.Color(241, 245, 249));
        panelTabs.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(226, 232, 240), 1, true));

        btnTabSemua.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnTabSemua.setForeground(new java.awt.Color(15, 23, 42));
        btnTabSemua.setText("Semua");

        btnTabLayanan.setBackground(new java.awt.Color(241, 245, 249));
        btnTabLayanan.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnTabLayanan.setForeground(new java.awt.Color(71, 85, 105));
        btnTabLayanan.setText("Layanan");

        btnTabSparepart.setBackground(new java.awt.Color(241, 245, 249));
        btnTabSparepart.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnTabSparepart.setForeground(new java.awt.Color(71, 85, 105));
        btnTabSparepart.setText("Sparepart");

        javax.swing.GroupLayout panelTabsLayout = new javax.swing.GroupLayout(panelTabs);
        panelTabs.setLayout(panelTabsLayout);
        panelTabsLayout.setHorizontalGroup(
            panelTabsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTabsLayout.createSequentialGroup()
                .addGap(4, 4, 4)
                .addComponent(btnTabSemua, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(btnTabLayanan, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(btnTabSparepart, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelTabsLayout.setVerticalGroup(
            panelTabsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTabsLayout.createSequentialGroup()
                .addGap(4, 4, 4)
                .addGroup(panelTabsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnTabSemua, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTabLayanan, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTabSparepart, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(4, 4, 4))
        );

        tblKatalog.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Nama", "Jenis", "Harga", "Stok", ""
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollKatalog.setViewportView(tblKatalog);

        lblInfoKatalog.setForeground(new java.awt.Color(100, 116, 139));
        lblInfoKatalog.setText("Menampilkan 0 item · klik baris atau tekan Enter untuk menambah");

        javax.swing.GroupLayout panelKatalogLayout = new javax.swing.GroupLayout(panelKatalog);
        panelKatalog.setLayout(panelKatalogLayout);
        panelKatalogLayout.setHorizontalGroup(
            panelKatalogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelKatalogLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(panelKatalogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelKatalogLayout.createSequentialGroup()
                        .addComponent(txtCariItem, javax.swing.GroupLayout.DEFAULT_SIZE, 320, Short.MAX_VALUE)
                        .addGap(8, 8, 8)
                        .addComponent(cmbKategori, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(btnCariItem, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(panelKatalogLayout.createSequentialGroup()
                        .addComponent(panelTabs, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(scrollKatalog, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addComponent(lblInfoKatalog, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(16, 16, 16))
        );
        panelKatalogLayout.setVerticalGroup(
            panelKatalogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelKatalogLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(panelKatalogLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtCariItem, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbKategori, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCariItem, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addComponent(panelTabs, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(scrollKatalog, javax.swing.GroupLayout.DEFAULT_SIZE, 380, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(lblInfoKatalog)
                .addGap(16, 16, 16))
        );

        panelRingkasan.setBackground(new java.awt.Color(255, 255, 255));
        panelRingkasan.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(203, 213, 225), 1, true));
        panelRingkasan.setPreferredSize(new java.awt.Dimension(356, 540));

        lblKendaraan.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblKendaraan.setForeground(new java.awt.Color(15, 23, 42));
        lblKendaraan.setText("Kendaraan");

        lblBadgeOpsional.setBackground(new java.awt.Color(241, 245, 249));
        lblBadgeOpsional.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        lblBadgeOpsional.setForeground(new java.awt.Color(100, 116, 139));
        lblBadgeOpsional.setText("Opsional untuk jual sparepart");
        lblBadgeOpsional.setOpaque(true);

        txtPlatNomor.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtPlatNomor.setForeground(new java.awt.Color(148, 163, 184));
        txtPlatNomor.setText("Cari plat nomor (cth: E 1234 YAF)...");

        btnCariKendaraan.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnCariKendaraan.setForeground(new java.awt.Color(15, 23, 42));
        btnCariKendaraan.setText("Cari");
        btnCariKendaraan.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(203, 213, 225), 1, true));

        panelInfoKendaraan.setBackground(new java.awt.Color(248, 250, 252));
        panelInfoKendaraan.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(226, 232, 240), 1, true));

        lblNamaKendaraan.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblNamaKendaraan.setForeground(new java.awt.Color(100, 116, 139));
        lblNamaKendaraan.setText("Belum ada kendaraan dipilih");

        lblPemilikKendaraan.setForeground(new java.awt.Color(100, 116, 139));
        lblPemilikKendaraan.setText("Pemilik: - · -");

        lblServisTerakhir.setForeground(new java.awt.Color(100, 116, 139));
        lblServisTerakhir.setText("Servis terakhir: -");

        javax.swing.GroupLayout panelInfoKendaraanLayout = new javax.swing.GroupLayout(panelInfoKendaraan);
        panelInfoKendaraan.setLayout(panelInfoKendaraanLayout);
        panelInfoKendaraanLayout.setHorizontalGroup(
            panelInfoKendaraanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelInfoKendaraanLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelInfoKendaraanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblNamaKendaraan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblPemilikKendaraan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblServisTerakhir, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(12, 12, 12))
        );
        panelInfoKendaraanLayout.setVerticalGroup(
            panelInfoKendaraanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelInfoKendaraanLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(lblNamaKendaraan)
                .addGap(3, 3, 3)
                .addComponent(lblPemilikKendaraan)
                .addGap(2, 2, 2)
                .addComponent(lblServisTerakhir)
                .addGap(10, 10, 10))
        );

        lblDaftarKendaraan.setForeground(new java.awt.Color(37, 99, 235));
        lblDaftarKendaraan.setText("Plat tidak ditemukan? Daftarkan kendaraan baru");

        lblMekanik.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblMekanik.setForeground(new java.awt.Color(51, 65, 85));
        lblMekanik.setText("Mekanik *");

        cmbMekanik.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        cmbMekanik.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Pilih mekanik" }));

        lblHintMekanik.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        lblHintMekanik.setForeground(new java.awt.Color(100, 116, 139));
        lblHintMekanik.setText("Wajib bila ada layanan servis");

        lblRincianPesanan.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblRincianPesanan.setForeground(new java.awt.Color(15, 23, 42));
        lblRincianPesanan.setText("Rincian Pesanan");

        lblBadgeItem.setBackground(new java.awt.Color(219, 234, 254));
        lblBadgeItem.setFont(new java.awt.Font("Segoe UI", 1, 11)); // NOI18N
        lblBadgeItem.setForeground(new java.awt.Color(29, 78, 216));
        lblBadgeItem.setText("0 item");
        lblBadgeItem.setOpaque(true);

        panelDaftarPesanan.setBackground(new java.awt.Color(255, 255, 255));

        lblPesananKosong.setForeground(new java.awt.Color(148, 163, 184));
        lblPesananKosong.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblPesananKosong.setText("Belum ada item dipilih");

        javax.swing.GroupLayout panelDaftarPesananLayout = new javax.swing.GroupLayout(panelDaftarPesanan);
        panelDaftarPesanan.setLayout(panelDaftarPesananLayout);
        panelDaftarPesananLayout.setHorizontalGroup(
            panelDaftarPesananLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelDaftarPesananLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(lblPesananKosong, javax.swing.GroupLayout.DEFAULT_SIZE, 286, Short.MAX_VALUE)
                .addGap(12, 12, 12))
        );
        panelDaftarPesananLayout.setVerticalGroup(
            panelDaftarPesananLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelDaftarPesananLayout.createSequentialGroup()
                .addGap(32, 32, 32)
                .addComponent(lblPesananKosong)
                .addContainerGap(36, Short.MAX_VALUE))
        );

        scrollPesanan.setViewportView(panelDaftarPesanan);

        panelTotalBox.setBackground(new java.awt.Color(248, 250, 252));
        panelTotalBox.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(226, 232, 240), 1, true));

        lblJumlahItemLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblJumlahItemLabel.setForeground(new java.awt.Color(100, 116, 139));
        lblJumlahItemLabel.setText("Jumlah item");

        lblJumlahItemValue.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblJumlahItemValue.setForeground(new java.awt.Color(15, 23, 42));
        lblJumlahItemValue.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblJumlahItemValue.setText("0");

        lblTotalLabel.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTotalLabel.setForeground(new java.awt.Color(15, 23, 42));
        lblTotalLabel.setText("Total");

        lblTotalValue.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblTotalValue.setForeground(new java.awt.Color(15, 23, 42));
        lblTotalValue.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblTotalValue.setText("Rp 0");

        javax.swing.GroupLayout panelTotalBoxLayout = new javax.swing.GroupLayout(panelTotalBox);
        panelTotalBox.setLayout(panelTotalBoxLayout);
        panelTotalBoxLayout.setHorizontalGroup(
            panelTotalBoxLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTotalBoxLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelTotalBoxLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelTotalBoxLayout.createSequentialGroup()
                        .addComponent(lblJumlahItemLabel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblJumlahItemValue))
                    .addGroup(panelTotalBoxLayout.createSequentialGroup()
                        .addComponent(lblTotalLabel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblTotalValue)))
                .addGap(12, 12, 12))
        );
        panelTotalBoxLayout.setVerticalGroup(
            panelTotalBoxLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelTotalBoxLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(panelTotalBoxLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblJumlahItemLabel)
                    .addComponent(lblJumlahItemValue))
                .addGap(6, 6, 6)
                .addGroup(panelTotalBoxLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTotalLabel)
                    .addComponent(lblTotalValue))
                .addGap(10, 10, 10))
        );

        chkCetakNota.setBackground(new java.awt.Color(255, 255, 255));
        chkCetakNota.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        chkCetakNota.setForeground(new java.awt.Color(51, 65, 85));
        chkCetakNota.setSelected(true);
        chkCetakNota.setText("Cetak nota setelah bayar");

        btnBayar.setBackground(new java.awt.Color(37, 99, 235));
        btnBayar.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnBayar.setForeground(new java.awt.Color(255, 255, 255));
        btnBayar.setText("Bayar & Simpan");

        javax.swing.GroupLayout panelRingkasanLayout = new javax.swing.GroupLayout(panelRingkasan);
        panelRingkasan.setLayout(panelRingkasanLayout);
        panelRingkasanLayout.setHorizontalGroup(
            panelRingkasanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelRingkasanLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(panelRingkasanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelRingkasanLayout.createSequentialGroup()
                        .addComponent(txtPlatNomor)
                        .addGap(8, 8, 8)
                        .addComponent(btnCariKendaraan, javax.swing.GroupLayout.PREFERRED_SIZE, 64, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(panelInfoKendaraan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblDaftarKendaraan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cmbMekanik, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(scrollPesanan, javax.swing.GroupLayout.DEFAULT_SIZE, 322, Short.MAX_VALUE)
                    .addComponent(panelTotalBox, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnBayar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(panelRingkasanLayout.createSequentialGroup()
                        .addGroup(panelRingkasanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(panelRingkasanLayout.createSequentialGroup()
                                .addComponent(lblKendaraan)
                                .addGap(8, 8, 8)
                                .addComponent(lblBadgeOpsional))
                            .addComponent(lblMekanik)
                            .addComponent(lblHintMekanik)
                            .addGroup(panelRingkasanLayout.createSequentialGroup()
                                .addComponent(lblRincianPesanan)
                                .addGap(8, 8, 8)
                                .addComponent(lblBadgeItem))
                            .addComponent(chkCetakNota))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(16, 16, 16))
        );
        panelRingkasanLayout.setVerticalGroup(
            panelRingkasanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelRingkasanLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(panelRingkasanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblKendaraan)
                    .addComponent(lblBadgeOpsional))
                .addGap(10, 10, 10)
                .addGroup(panelRingkasanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtPlatNomor, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCariKendaraan, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addComponent(panelInfoKendaraan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(lblDaftarKendaraan)
                .addGap(12, 12, 12)
                .addComponent(lblMekanik)
                .addGap(6, 6, 6)
                .addComponent(cmbMekanik, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(lblHintMekanik)
                .addGap(14, 14, 14)
                .addGroup(panelRingkasanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblRincianPesanan)
                    .addComponent(lblBadgeItem))
                .addGap(8, 8, 8)
                .addComponent(scrollPesanan, javax.swing.GroupLayout.DEFAULT_SIZE, 53, Short.MAX_VALUE)
                .addGap(10, 10, 10)
                .addComponent(panelTotalBox, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(chkCetakNota)
                .addGap(10, 10, 10)
                .addComponent(btnBayar, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16))
        );

        javax.swing.GroupLayout panelMainGridLayout = new javax.swing.GroupLayout(panelMainGrid);
        panelMainGrid.setLayout(panelMainGridLayout);
        panelMainGridLayout.setHorizontalGroup(
            panelMainGridLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelMainGridLayout.createSequentialGroup()
                .addComponent(panelKatalog, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(16, 16, 16)
                .addComponent(panelRingkasan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        panelMainGridLayout.setVerticalGroup(
            panelMainGridLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(panelKatalog, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(panelRingkasan, javax.swing.GroupLayout.DEFAULT_SIZE, 564, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout panelKontenLayout = new javax.swing.GroupLayout(panelKonten);
        panelKonten.setLayout(panelKontenLayout);
        panelKontenLayout.setHorizontalGroup(
            panelKontenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelKontenLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(panelKontenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(panelHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelMainGrid, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(24, 24, 24))
        );
        panelKontenLayout.setVerticalGroup(
            panelKontenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelKontenLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(panelHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(panelMainGrid, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(40, 40, 40))
        );

        getContentPane().add(panelKonten, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnNavSparepartActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNavSparepartActionPerformed
        
    }//GEN-LAST:event_btnNavSparepartActionPerformed


    public static void main(String args[]) {

        java.awt.EventQueue.invokeLater(() -> new transaksiForm().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBayar;
    private javax.swing.JButton btnCariItem;
    private javax.swing.JButton btnCariKendaraan;
    private javax.swing.JButton btnKeluar;
    private javax.swing.JButton btnNavDashboard;
    private javax.swing.JButton btnNavKendaraan;
    private javax.swing.JButton btnNavRiwayat;
    private javax.swing.JButton btnNavSparepart;
    private javax.swing.JButton btnNavTransaksi;
    private javax.swing.JButton btnReset;
    private javax.swing.JButton btnTabLayanan;
    private javax.swing.JButton btnTabSemua;
    private javax.swing.JButton btnTabSparepart;
    private javax.swing.JCheckBox chkCetakNota;
    private javax.swing.JComboBox<String> cmbKategori;
    private javax.swing.JComboBox<String> cmbMekanik;
    private javax.swing.JLabel lblBadgeItem;
    private javax.swing.JLabel lblBadgeOpsional;
    private javax.swing.JLabel lblDaftarKendaraan;
    private javax.swing.JLabel lblData;
    private javax.swing.JLabel lblHeaderTitle;
    private javax.swing.JLabel lblHintMekanik;
    private javax.swing.JLabel lblInfoKatalog;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblJumlahItemLabel;
    private javax.swing.JLabel lblJumlahItemValue;
    private javax.swing.JLabel lblKendaraan;
    private javax.swing.JLabel lblMekanik;
    private javax.swing.JLabel lblNamaKendaraan;
    private javax.swing.JLabel lblNamaPengguna;
    private javax.swing.JLabel lblNoTransaksi;
    private javax.swing.JLabel lblPemilikKendaraan;
    private javax.swing.JLabel lblPeranPengguna;
    private javax.swing.JLabel lblPesananKosong;
    private javax.swing.JLabel lblRincianPesanan;
    private javax.swing.JLabel lblServisTerakhir;
    private javax.swing.JLabel lblSubJudul;
    private javax.swing.JLabel lblTotalLabel;
    private javax.swing.JLabel lblTotalValue;
    private javax.swing.JLabel lblUtama;
    private javax.swing.JPanel panelDaftarPesanan;
    private javax.swing.JPanel panelHeader;
    private javax.swing.JPanel panelInfoKendaraan;
    private javax.swing.JPanel panelKatalog;
    private javax.swing.JPanel panelKonten;
    private javax.swing.JPanel panelMainGrid;
    private javax.swing.JPanel panelRingkasan;
    private javax.swing.JPanel panelTabs;
    private javax.swing.JPanel panelTotalBox;
    private javax.swing.JScrollPane scrollKatalog;
    private javax.swing.JScrollPane scrollPesanan;
    private javax.swing.JPanel sideBar;
    private javax.swing.JTable tblKatalog;
    private javax.swing.JTextField txtCariItem;
    private javax.swing.JTextField txtPlatNomor;
    // End of variables declaration//GEN-END:variables
}
