package util;

import java.awt.Color;
import java.awt.Cursor;
import javax.swing.JButton;

public class sidebarHelper {
    private static final Color WARNA_AKTIF_BG = new Color(233, 227, 214);
    private static final Color WARNA_AKTIF_FG = new Color(30, 28, 25);

    private sidebarHelper() {
    }

    public static void setMenuAktif(JButton tombolAktif, JButton... semuaTombol) {
        Cursor handCursor = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR);
        for (JButton btn : semuaTombol) {
            if (btn == null) {
                continue;
            }
            btn.setOpaque(true);
            btn.setContentAreaFilled(true);
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setCursor(handCursor);
            btn.setBackground(new Color(255, 255, 255));
            btn.setForeground(new Color(30, 28, 25));
        }

        if (tombolAktif != null) {
            tombolAktif.setOpaque(true);
            tombolAktif.setContentAreaFilled(true);
            tombolAktif.setBackground(WARNA_AKTIF_BG);
            tombolAktif.setForeground(WARNA_AKTIF_FG);
        }
    }
}
