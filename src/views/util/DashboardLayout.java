/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package views.util;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.LayoutManager;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

/**
 *
 * @author Al
 */
public class DashboardLayout {

    // tampilkan isi scroll langsung pada panel induk
    public static void lepasScroll(JPanel induk, JScrollPane scroll) {
        Component isi = scroll.getViewport().getView();
        if (isi == null) {
            return;
        }
        scroll.setViewportView(null);
        induk.remove(scroll);
        induk.add(isi, "card2");
    }

    // bagi ruang sesuai ukuran panel yang tersedia
    public static void bagi(JPanel panel, Component pertama, Component kedua,
            boolean mendatar, double bagian, int jarak) {
        panel.setLayout(new Pembagian(pertama, kedua, mendatar, bagian, jarak));
    }

    private static class Pembagian implements LayoutManager {

        private final Component pertama;
        private final Component kedua;
        private final boolean mendatar;
        private final double bagian;
        private final int jarak;

        Pembagian(Component pertama, Component kedua, boolean mendatar,
                double bagian, int jarak) {
            this.pertama = pertama;
            this.kedua = kedua;
            this.mendatar = mendatar;
            this.bagian = bagian;
            this.jarak = jarak;
        }

        @Override
        public void addLayoutComponent(String nama, Component komponen) {
        }

        @Override
        public void removeLayoutComponent(Component komponen) {
        }

        @Override
        public Dimension preferredLayoutSize(Container induk) {
            Dimension a = pertama.getPreferredSize();
            Dimension b = kedua.getPreferredSize();
            Insets insets = induk.getInsets();
            int lebar = Math.max(a.width, b.width);
            int tinggi = Math.max(a.height, b.height);
            if (mendatar) {
                lebar = a.width + b.width + jarak;
            } else {
                tinggi = a.height + b.height + jarak;
            }
            return new Dimension(lebar + insets.left + insets.right,
                    tinggi + insets.top + insets.bottom);
        }

        @Override
        public Dimension minimumLayoutSize(Container induk) {
            return new Dimension(0, 0);
        }

        @Override
        public void layoutContainer(Container induk) {
            Insets insets = induk.getInsets();
            int x = insets.left;
            int y = insets.top;
            int lebar = Math.max(0, induk.getWidth() - x - insets.right);
            int tinggi = Math.max(0, induk.getHeight() - y - insets.bottom);
            int panjang;
            if (mendatar) {
                panjang = lebar;
            } else {
                panjang = tinggi;
            }
            int sela = Math.min(jarak, panjang);
            int tersedia = panjang - sela;
            int awal = (int) Math.round(tersedia * bagian);
            int akhir = tersedia - awal;
            if (mendatar) {
                pertama.setBounds(x, y, awal, tinggi);
                kedua.setBounds(x + awal + sela, y, akhir, tinggi);
            } else {
                pertama.setBounds(x, y, lebar, awal);
                kedua.setBounds(x, y + awal + sela, lebar, akhir);
            }
        }
    }

    // rentangkan batang grafik mengikuti lebar sel
    public static void rentangkanBar(javax.swing.JPanel wadah) {
        if (wadah.getComponentCount() != 1) {
            return;
        }
        Component batang = wadah.getComponent(0);
        wadah.removeAll();
        wadah.setLayout(new java.awt.BorderLayout());
        wadah.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 12, 0, 12));
        wadah.add(batang, java.awt.BorderLayout.CENTER);
    }

    // sesuaikan jumlah kolom kartu dengan ruang yang tersedia
    public static class GridKartu extends GridLayout {

        public GridKartu(int jarak) {
            super(0, 1, jarak, jarak);
        }

        @Override
        public void layoutContainer(Container induk) {
            int jumlah = induk.getComponentCount();
            if (jumlah == 0) {
                return;
            }
            Insets insets = induk.getInsets();
            int lebar = Math.max(0, induk.getWidth() - insets.left - insets.right);
            int tinggi = Math.max(0, induk.getHeight() - insets.top - insets.bottom);
            int kolomLebar = Math.max(1, (lebar + getHgap()) / (170 + getHgap()));
            int barisTinggi = Math.max(1, (tinggi + getVgap()) / (44 + getVgap()));
            int kolomPerlu = (jumlah + barisTinggi - 1) / barisTinggi;
            int kolom = Math.min(jumlah, Math.max(kolomLebar, kolomPerlu));
            setColumns(kolom);
            super.layoutContainer(induk);
        }
    }
}
