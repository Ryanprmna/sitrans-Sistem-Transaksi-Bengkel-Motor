package util;

import java.awt.Component;
import java.awt.Window;
import java.awt.event.ActionEvent;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class navigasiHelper {
    private navigasiHelper() { }

    public static void pindah(ActionEvent evt, JFrame tujuan) {
        Window w = SwingUtilities.getWindowAncestor((Component) evt.getSource());
        if (!(w instanceof JFrame)) {         
            tujuan.setVisible(true);
            return;
        }
        JFrame host = (JFrame) w;
        host.setContentPane(tujuan.getContentPane());
        host.setTitle(tujuan.getTitle());
        host.revalidate();
        host.repaint();
        tujuan.dispose();                      
    }
    
    public static void pindah(Component sumber, JFrame tujuan) {
        pindah(new ActionEvent(sumber, ActionEvent.ACTION_PERFORMED, ""), tujuan);
    }
}
