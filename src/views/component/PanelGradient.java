/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package views.component;

import com.formdev.flatlaf.ui.FlatLineBorder;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.LinearGradientPaint;
import java.awt.Paint;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JPanel;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;

/**
 *
 * @author Al
 */
public final class PanelGradient {

    private static final Color WARNA_AWAL = new Color(34, 118, 75);
    private static final Color WARNA_TENGAH = new Color(20, 77, 50);
    private static final Color WARNA_AKHIR = new Color(13, 59, 38);
    private static final double SUDUT_DEFAULT = 144.11824758204884;

    private PanelGradient() {
    }

    public static void terapkan(JPanel panel) {
        if (panel == null) {
            return;
        }
        int radius = 0;
        if (panel.getBorder() instanceof FlatLineBorder) {
            int arcBorder = com.formdev.flatlaf.util.UIScale.scale(
                    ((FlatLineBorder) panel.getBorder()).getArc());
            radius = arcBorder / 2;
        }
        terapkan(panel, WARNA_AWAL, WARNA_TENGAH, WARNA_AKHIR, SUDUT_DEFAULT, radius);
    }

    public static void terapkan(JPanel panel, int radiusSudut) {
        terapkan(panel, WARNA_AWAL, WARNA_TENGAH, WARNA_AKHIR,
                SUDUT_DEFAULT, radiusSudut);
    }

    public static void terapkan(JPanel panel, Color warnaAwal, Color warnaTengah,
            Color warnaAkhir, int radiusSudut) {
        terapkan(panel, warnaAwal, warnaTengah, warnaAkhir,
                SUDUT_DEFAULT, radiusSudut);
    }

    public static void terapkan(JPanel panel, Color warnaAwal, Color warnaTengah,
            Color warnaAkhir, double sudutGradient, int radiusSudut) {
        if (panel == null || warnaAwal == null || warnaTengah == null || warnaAkhir == null) {
            return;
        }

        if (panel.getBorder() instanceof BorderGradient) {
            BorderGradient gradient = (BorderGradient) panel.getBorder();
            gradient.aturGradient(warnaAwal, warnaTengah, warnaAkhir,
                    sudutGradient, radiusSudut);
            panel.repaint();
            return;
        }

        Border borderAsli = panel.getBorder();
        BorderGradient gradient = new BorderGradient(borderAsli, panel.isOpaque(),
                warnaAwal, warnaTengah, warnaAkhir, sudutGradient,
                radiusSudut);
        panel.setOpaque(false);
        panel.setBorder(gradient);
        panel.repaint();
    }

    public static void hapus(JPanel panel) {
        if (panel == null || !(panel.getBorder() instanceof BorderGradient)) {
            return;
        }
        BorderGradient gradient = (BorderGradient) panel.getBorder();
        panel.setBorder(gradient.getBorderAsli());
        panel.setOpaque(gradient.isOpaqueAsli());
        panel.repaint();
    }

    private static class BorderGradient extends AbstractBorder {

        private final Border borderAsli;
        private final boolean opaqueAsli;
        private Color warnaAwal;
        private Color warnaTengah;
        private Color warnaAkhir;
        private double sudutGradient;
        private int radiusSudut;
        BorderGradient(Border borderAsli, boolean opaqueAsli, Color warnaAwal,
                Color warnaTengah, Color warnaAkhir, double sudutGradient, int radiusSudut) {
            this.borderAsli = borderAsli;
            this.opaqueAsli = opaqueAsli;
            aturGradient(warnaAwal, warnaTengah, warnaAkhir, sudutGradient, radiusSudut);
        }

        void aturGradient(Color warnaAwal, Color warnaTengah, Color warnaAkhir,
                double sudutGradient, int radiusSudut) {
            this.warnaAwal = warnaAwal;
            this.warnaTengah = warnaTengah;
            this.warnaAkhir = warnaAkhir;
            this.sudutGradient = sudutGradient;
            if (radiusSudut < 0) {
                this.radiusSudut = 0;
            } else {
                this.radiusSudut = radiusSudut;
            }
        }

        Border getBorderAsli() {
            return borderAsli;
        }

        boolean isOpaqueAsli() {
            return opaqueAsli;
        }

        @Override
        public Insets getBorderInsets(Component komponen) {
            if (borderAsli != null) {
                return borderAsli.getBorderInsets(komponen);
            }
            return new Insets(0, 0, 0, 0);
        }

        @Override
        public Insets getBorderInsets(Component komponen, Insets insets) {
            Insets ukuran = getBorderInsets(komponen);
            insets.top = ukuran.top;
            insets.left = ukuran.left;
            insets.bottom = ukuran.bottom;
            insets.right = ukuran.right;
            return insets;
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }

        private RoundRectangle2D bentukPanel(int x, int y, int lebar, int tinggi) {
            double busur = Math.min(radiusSudut * 2.0, Math.min(lebar, tinggi));
            return new RoundRectangle2D.Double(x, y, lebar, tinggi, busur, busur);
        }

        private Paint buatGradientLinear(int x, int y, int lebar, int tinggi) {
            double sudut = Math.toRadians(sudutGradient);
            double arahX = Math.sin(sudut);
            double arahY = -Math.cos(sudut);
            double setengahLebar = lebar / 2.0;
            double setengahTinggi = tinggi / 2.0;
            double rentang = Math.abs(arahX) * setengahLebar
                    + Math.abs(arahY) * setengahTinggi;
            double tengahX = x + setengahLebar;
            double tengahY = y + setengahTinggi;
            Point2D awal = new Point2D.Double(
                    tengahX - arahX * rentang, tengahY - arahY * rentang);
            Point2D akhir = new Point2D.Double(
                    tengahX + arahX * rentang, tengahY + arahY * rentang);
            float[] posisiWarna = {0f, 0.07735f, 0.54226f, 0.92265f, 1f};
            Color[] warna = {warnaAwal, warnaAwal, warnaTengah, warnaAkhir, warnaAkhir};
            return new LinearGradientPaint(awal, akhir, posisiWarna, warna);
        }

        private void gambarSinarHalus(Graphics2D grafik, int x, int y, int lebar, int tinggi) {
            float radius = Math.max(lebar, tinggi) * 0.72f;
            if (radius <= 0) {
                return;
            }
            Point2D pusat = new Point2D.Float(x + lebar, y);
            float[] posisiWarna = {0f, 0.55f, 1f};
            Color[] warna = {
                new Color(255, 255, 255, 36),
                new Color(255, 255, 255, 0),
                new Color(255, 255, 255, 0)
            };
            grafik.setPaint(new RadialGradientPaint(pusat, radius, posisiWarna, warna));
            grafik.fill(bentukPanel(x, y, lebar, tinggi));
        }

        @Override
        public void paintBorder(Component komponen, Graphics grafik,
                int x, int y, int lebar, int tinggi) {
            if (lebar <= 0 || tinggi <= 0) {
                return;
            }
            Graphics2D g = (Graphics2D) grafik.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            RoundRectangle2D bentuk = bentukPanel(x, y, lebar, tinggi);
            g.setPaint(buatGradientLinear(x, y, lebar, tinggi));
            g.fill(bentuk);
            gambarSinarHalus(g, x, y, lebar, tinggi);
            g.dispose();

            if (borderAsli != null) {
                borderAsli.paintBorder(komponen, grafik, x, y, lebar, tinggi);
            }
        }
    }
}
