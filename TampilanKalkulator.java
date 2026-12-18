package tubeskalkulator;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class TampilanKalkulator extends JFrame {

    // ====== WARNA (ganti di sini kalau mau ubah tema) ======
    private final Color LATAR = new Color(24, 26, 36);
    private final Color LAYAR = new Color(36, 39, 54);
    private final Color ANGKA = new Color(62, 66, 86);
    private final Color FUNGSI = new Color(37, 62, 100);
    private final Color OPERATOR = new Color(232, 145, 45);
    private final Color HAPUS = new Color(214, 76, 76);
    private final Color SAMA = new Color(30, 132, 255);

    private final JLabel lblEkspresi = new JLabel(" ", SwingConstants.RIGHT);
    private final JLabel lblHasil = new JLabel("0", SwingConstants.RIGHT);
    private final KalkulatorLogic logika = new KalkulatorLogic();

    private String ekspresi = "";
    private boolean selesaiHitung = false;

    public TampilanKalkulator() {
        setTitle("Kalkulator Scientific");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel utama = new JPanel(new BorderLayout(0, 12));
        utama.setBackground(LATAR);
        utama.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        utama.setPreferredSize(new Dimension(420, 680)); // ukuran jendela
        utama.add(buatLayar(), BorderLayout.NORTH);
        utama.add(buatTombol(), BorderLayout.CENTER);

        setContentPane(utama);
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel buatLayar() {
        JPanel layar = new JPanel(new GridLayout(2, 1));
        layar.setBackground(LAYAR);
        layar.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        layar.setPreferredSize(new Dimension(388, 110));

        lblEkspresi.setForeground(new Color(165, 170, 195));
        lblEkspresi.setFont(new Font("SansSerif", Font.PLAIN, 18));
        lblHasil.setForeground(Color.WHITE);
        lblHasil.setFont(new Font("SansSerif", Font.BOLD, 34));

        layar.add(lblEkspresi);
        layar.add(lblHasil);
        return layar;
    }

    private JPanel buatTombol() {
        String[] tombol = {
            "DEG", "sin", "cos", "tan", "Ans",
            "asin", "acos", "atan", "log", "ln",
            "x²", "x³", "x^y", "√", "3√",
            "1/x", "n!", "|x|", "π", "e",
            "(", ")", "mod", "DEL", "AC",
            "7", "8", "9", "÷", "%",
            "4", "5", "6", "×", "10^x",
            "1", "2", "3", "−", "e^x",
            "0", ".", "±", "+", "="
        };

        JPanel panel = new JPanel(new GridLayout(9, 5, 7, 7));
        panel.setBackground(LATAR);
        for (String teks : tombol) {
            Tombol b = new Tombol(teks, pilihWarna(teks));
            b.addActionListener(e -> tekan(b));
            panel.add(b);
        }
        return panel;
    }

    private Color pilihWarna(String t) {
        if (t.equals("=")) return SAMA;
        if (t.equals("AC") || t.equals("DEL")) return HAPUS;
        if ("÷×−+".contains(t)) return OPERATOR;
        if (t.matches("[0-9.±]")) return ANGKA;
        return FUNGSI;
    }

    // ====== AKSI TOMBOL ======
    private void tekan(JButton tombol) {
        String t = tombol.getText();

        if (t.equals("DEG") || t.equals("RAD")) {
            logika.setDerajat(t.equals("RAD"));
            tombol.setText(t.equals("DEG") ? "RAD" : "DEG");
            return;
        }
        if (t.equals("=")) {
            if (ekspresi.isEmpty()) return;
            lblEkspresi.setText(ekspresi + " =");
            lblHasil.setText(logika.hitung(ekspresi));
            selesaiHitung = true;
            return;
        }

        // lanjutkan dari hasil sebelumnya, atau mulai baru
        if (selesaiHitung) {
            boolean lanjut = "÷×−+mod x²x³x^yn!%".contains(t) || t.equals("±") || t.equals("1/x");
            ekspresi = lanjut && !lblHasil.getText().equals("Error") ? "Ans" : "";
            selesaiHitung = false;
        }

        switch (t) {
            case "AC": ekspresi = ""; break;
            case "DEL": hapus(); break;
            case "sin": case "cos": case "tan":
            case "asin": case "acos": case "atan":
            case "log": case "ln": case "√": ekspresi += t + "("; break;
            case "3√": ekspresi += "cbrt("; break;
            case "|x|": ekspresi += "abs("; break;
            case "x²": ekspresi += "²"; break;
            case "x³": ekspresi += "³"; break;
            case "x^y": ekspresi += "^"; break;
            case "n!": ekspresi += "!"; break;
            case "10^x": ekspresi += "10^("; break;
            case "e^x": ekspresi += "e^("; break;
            case "1/x": if (!ekspresi.isEmpty()) ekspresi = "1÷(" + ekspresi + ")"; break;
            case "±":
                if (ekspresi.startsWith("−(") && ekspresi.endsWith(")")) {
                    ekspresi = ekspresi.substring(2, ekspresi.length() - 1);
                } else if (!ekspresi.isEmpty()) {
                    ekspresi = "−(" + ekspresi + ")";
                }
                break;
            default: ekspresi += t;
        }

        lblEkspresi.setText(ekspresi.isEmpty() ? " " : ekspresi);
        lblHasil.setText("0");
    }

    private void hapus() {
        if (ekspresi.isEmpty()) return;
        String[] kata = {"asin(", "acos(", "atan(", "cbrt(", "abs(", "sin(", "cos(",
                         "tan(", "log(", "ln(", "√(", "mod", "Ans"};
        int jumlah = 1;
        for (String k : kata) {
            if (ekspresi.endsWith(k)) {
                jumlah = k.length();
                break;
            }
        }
        ekspresi = ekspresi.substring(0, ekspresi.length() - jumlah);
    }

    // ====== TOMBOL SUDUT MELENGKUNG ======
    private static class Tombol extends JButton {
        private final Color warna;

        Tombol(String teks, Color warna) {
            super(teks);
            this.warna = warna;
            setFont(new Font("SansSerif", Font.BOLD, 16));
            setForeground(Color.WHITE);
            setMargin(new Insets(0, 0, 0, 0));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (getModel().isPressed()) g2.setColor(warna.darker());
            else if (getModel().isRollover()) g2.setColor(warna.brighter());
            else g2.setColor(warna);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}