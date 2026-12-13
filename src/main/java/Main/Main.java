package Main;

import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.border.LineBorder;
import view.loginForm;

public class Main {

    public static void terapkanTema() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException
                | UnsupportedLookAndFeelException ignored) {
            // Gunakan LAF aktif bila gagal mengganti LAF
        }

        Color utama = new Color(30, 28, 25);
        Color biasaBg = new Color(251, 249, 244);
        Color hoverBg = new Color(233, 227, 214);
        Color garis = new Color(216, 209, 194);
        Color nonaktif = new Color(138, 132, 120);

        UIManager.put("Button.gradient", null);
        UIManager.put("Button.background", biasaBg);
        UIManager.put("Button.foreground", utama);
        UIManager.put("Button.select", hoverBg);
        UIManager.put("Button.focus", new Color(0, 0, 0, 0));
        UIManager.put("Button.disabledText", nonaktif);
        UIManager.put("Button.font", new Font("Segoe UI", Font.BOLD, 12));
        UIManager.put("Button.border", BorderFactory.createCompoundBorder(
                new LineBorder(utama, 1, false),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)));

        UIManager.put("ComboBox.background", biasaBg);
        UIManager.put("ComboBox.foreground", utama);
        UIManager.put("ComboBox.selectionBackground", hoverBg);
        UIManager.put("ComboBox.selectionForeground", utama);
        UIManager.put("ComboBox.buttonBackground", biasaBg);
        UIManager.put("ComboBox.buttonHighlight", hoverBg);
        UIManager.put("ComboBox.buttonShadow", garis);
        UIManager.put("ComboBox.buttonDarkShadow", utama);
        UIManager.put("ComboBox.font", new Font("Segoe UI", Font.PLAIN, 13));

        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("Panel.background", Color.WHITE);
        UIManager.put("OptionPane.messageForeground", utama);
        UIManager.put("CheckBox.background", Color.WHITE);
        UIManager.put("CheckBox.focus", new Color(0, 0, 0, 0));
    }

    public static void main(String[] args) {
        terapkanTema();
        java.awt.EventQueue.invokeLater(() -> new loginForm().setVisible(true));
    }
}
