package view.kasir;

import java.util.List;
import java.util.function.Supplier;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import model.pengguna;
import util.session;

public class navigasiKasir {
    private navigasiKasir() { }

    private static final List<Supplier<JFrame>> TUJUAN = List.of(
        dashboardForm::new, transaksiForm::new, dataPelangganForm::new,
        riwayatForm::new, sparepartForm::new
    );

    public static void pasang(JButton[] tombol) {
        if (tombol.length != TUJUAN.size()) {
            throw new IllegalArgumentException("Jumlah tombol sidebar tidak sesuai");
        }
        for (int i = 0; i < tombol.length; i++) {
            Supplier<JFrame> tujuan = TUJUAN.get(i);
            tombol[i].addActionListener(e -> util.navigasiHelper.pindah(e, tujuan.get()));
        }
    }
    
    public static void tampilkanNamaPengguna(JLabel lblNamaPengguna) {
        pengguna p = session.getPengguna();
        if (lblNamaPengguna != null && p != null && p.getNamaLengkap() != null && !p.getNamaLengkap().isBlank()) {
            lblNamaPengguna.setText(p.getNamaLengkap());
        }
    }

    public static void pasang(JButton[] tombol, JButton btnKeluar) {
        pasang(tombol);
        btnKeluar.addActionListener(e -> keluar(e));
    }

    private static void keluar(ActionEvent evt) {
        Window jendela = SwingUtilities.getWindowAncestor((Component) evt.getSource());

        int pilihan = JOptionPane.showConfirmDialog(jendela,
                "Yakin ingin keluar?", "Konfirmasi Keluar",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }

        new controller.authController().logout();   // menghapus pengguna dari session
        new view.loginForm().setVisible(true);
        if (jendela != null) {
            jendela.dispose();
        }
    }

    public static void pasangLink(JLabel label, Supplier<JFrame> tujuan) {
        label.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        label.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    util.navigasiHelper.pindah(label, tujuan.get());
                }
            }
        });
    }
}
