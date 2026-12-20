/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package views.component;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/**
 *
 * @author Al
 */
public class searchMenuPanel extends javax.swing.JPanel {

    public static final class MenuItem {

        public final String id;
        public final String nama;
        public final String iconSvg;
        public final String kataKunci;

        public MenuItem(String id, String nama, String iconSvg) {
            this(id, nama, iconSvg, "");
        }

        public MenuItem(String id, String nama, String iconSvg, String kataKunci) {
            this.id = id;
            this.nama = nama;
            this.iconSvg = iconSvg;
            this.kataKunci = kataKunci;
        }
    }

    private final List<MenuItem> daftarMenu = new ArrayList<>();
    private Consumer<String> aksiMenu;
    private String kataKunci = "";
    private int indeksPilihan = -1;

    public searchMenuPanel() {
        initComponents();
        setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 18, 18, 18));
        scrollMenu.getViewport().setOpaque(false);
        scrollMenu.setViewportBorder(null);
        scrollMenu.getVerticalScrollBar().putClientProperty("FlatLaf.style",
                "width:8; showButtons:false; track:#FFFFFF;"
                + " thumb:#C9D8D0; thumbInsets:4,1,4,1; thumbArc:999;");
        for (java.awt.Component komponen : panelDaftarMenu.getComponents()) {
            if (komponen instanceof searchMenuItem) {
                searchMenuItem menu = (searchMenuItem) komponen;
                daftarMenu.add(new MenuItem(menu.getIdMenu(), menu.getNamaMenu(), menu.getIconSvg()));
            }
        }
        pasangAksi();
    }

    // terima seluruh menu saat dihubungkan ke navigasi utama
    public void setMenuItems(Collection<MenuItem> menu) {
        daftarMenu.clear();
        if (menu != null) {
            daftarMenu.addAll(menu);
        }
        tampilkanMenu();
    }

    // saring nama menu tanpa membatasi jumlah hasil
    public void setKataKunci(String kataKunci) {
        if (kataKunci == null) {
            this.kataKunci = "";
        } else {
            this.kataKunci = kataKunci.trim().toLowerCase(Locale.ROOT);
        }
        tampilkanMenu();
    }

    public void setOnMenuDipilih(Consumer<String> aksiMenu) {
        this.aksiMenu = aksiMenu;
    }

    // pindahkan pilihan tanpa memindahkan fokus dari kolom pencarian
    public void pilihBerikutnya(int arah) {
        int jumlah = panelDaftarMenu.getComponentCount();
        if (jumlah == 0 || !(panelDaftarMenu.getComponent(0) instanceof searchMenuItem)) {
            return;
        }
        if (indeksPilihan < 0) {
            if (arah > 0) {
                indeksPilihan = 0;
            } else {
                indeksPilihan = jumlah - 1;
            }
        } else {
            indeksPilihan = Math.floorMod(indeksPilihan + arah, jumlah);
        }
        for (int i = 0; i < jumlah; i++) {
            java.awt.Component komponen = panelDaftarMenu.getComponent(i);
            if (komponen instanceof searchMenuItem) {
                ((searchMenuItem) komponen).setDipilih(i == indeksPilihan);
            }
        }
        java.awt.Component pilihan = panelDaftarMenu.getComponent(indeksPilihan);
        panelDaftarMenu.scrollRectToVisible(pilihan.getBounds());
    }

    public boolean jalankanPilihan() {
        if (panelDaftarMenu.getComponentCount() == 0
                || !(panelDaftarMenu.getComponent(0) instanceof searchMenuItem)) {
            return false;
        }
        if (indeksPilihan < 0) {
            pilihBerikutnya(1);
        }
        java.awt.Component pilihan = panelDaftarMenu.getComponent(indeksPilihan);
        if (pilihan instanceof searchMenuItem) {
            ((searchMenuItem) pilihan).jalankanPilihan();
            return true;
        }
        return false;
    }

    private void tampilkanMenu() {
        indeksPilihan = -1;
        panelDaftarMenu.removeAll();
        for (MenuItem data : daftarMenu) {
            if (data == null || data.nama == null || data.id == null) {
                continue;
            }
            String teksCari = (data.nama + " " + data.kataKunci).toLowerCase(Locale.ROOT);
            boolean cocok = true;
            for (String kata : kataKunci.split("\\s+")) {
                if (!teksCari.contains(kata)) {
                    cocok = false;
                    break;
                }
            }
            if (!cocok) {
                continue;
            }
            searchMenuItem menu = new searchMenuItem();
            menu.setIdMenu(data.id);
            menu.setNamaMenu(data.nama);
            menu.setIconSvg(data.iconSvg);
            panelDaftarMenu.add(menu);
        }
        if (panelDaftarMenu.getComponentCount() == 0) {
            javax.swing.JLabel kosong = new javax.swing.JLabel("Menu tidak ditemukan");
            kosong.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 16));
            kosong.setForeground(java.awt.Color.decode("#66706B"));
            kosong.setPreferredSize(new java.awt.Dimension(312, 40));
            kosong.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 40));
            panelDaftarMenu.add(kosong);
        }
        pasangAksi();
        int jumlah = Math.min(5, panelDaftarMenu.getComponentCount());
        setPreferredSize(new java.awt.Dimension(348, Math.max(40, jumlah * 40) + 26));
        panelDaftarMenu.revalidate();
        panelDaftarMenu.repaint();
        revalidate();
        repaint();
    }

    private void pasangAksi() {
        for (java.awt.Component komponen : panelDaftarMenu.getComponents()) {
            if (komponen instanceof searchMenuItem) {
                searchMenuItem menu = (searchMenuItem) komponen;
                menu.setOnMenuDipilih(() -> {
                    if (aksiMenu != null) {
                        aksiMenu.accept(menu.getIdMenu());
                    }
                });
            }
        }
    }

    @Override
    protected void paintComponent(Graphics grafik) {
        super.paintComponent(grafik);
        Graphics2D g = (Graphics2D) grafik.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        for (int lapisan = 14; lapisan > 0; lapisan--) {
            int alpha = 2 + (14 - lapisan) * 2 / 13;
            g.setColor(new Color(20, 35, 28, alpha));
            g.fillRoundRect(14 - lapisan, 4,
                    Math.max(0, getWidth() - 28 + lapisan * 2),
                    Math.max(0, getHeight() - 18 + lapisan),
                    32 + lapisan * 2, 32 + lapisan * 2);
        }
        g.setColor(Color.WHITE);
        g.fillRoundRect(14, 4, Math.max(0, getWidth() - 28),
                Math.max(0, getHeight() - 18), 32, 32);
        g.dispose();
    }

    @Override
    protected void paintBorder(Graphics grafik) {
        Graphics2D g = (Graphics2D) grafik.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Color.decode("#ECEDEB"));
        g.draw(new java.awt.geom.RoundRectangle2D.Double(
                14.5, 4.5, Math.max(0, getWidth() - 29), Math.max(0, getHeight() - 19), 32, 32));
        g.dispose();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        scrollMenu = new javax.swing.JScrollPane();
        panelDaftarMenu = new javax.swing.JPanel();
        menuItem1 = new views.component.searchMenuItem();
        menuItem2 = new views.component.searchMenuItem();
        menuItem3 = new views.component.searchMenuItem();
        menuItem4 = new views.component.searchMenuItem();
        menuItem5 = new views.component.searchMenuItem();

        setOpaque(false);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 4, 8, 4));
        setPreferredSize(new java.awt.Dimension(320, 216));
        setLayout(new java.awt.BorderLayout());

        scrollMenu.setBorder(null);
        scrollMenu.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollMenu.setOpaque(false);

        panelDaftarMenu.setOpaque(false);
        panelDaftarMenu.setLayout(new javax.swing.BoxLayout(panelDaftarMenu, javax.swing.BoxLayout.Y_AXIS));

        menuItem1.setIdMenu("siswa");
        menuItem1.setIconSvg("IconStudents.svg");
        menuItem1.setNamaMenu("Data Siswa");
        panelDaftarMenu.add(menuItem1);
        menuItem2.setIdMenu("kelas");
        menuItem2.setIconSvg("IconStudents.svg");
        menuItem2.setNamaMenu("Data Kelas");
        panelDaftarMenu.add(menuItem2);
        menuItem3.setIdMenu("guru");
        menuItem3.setIconSvg("IconStudents.svg");
        menuItem3.setNamaMenu("Data Guru / Wali Kelas");
        panelDaftarMenu.add(menuItem3);
        menuItem4.setIdMenu("dataPendaftar");
        menuItem4.setIconSvg("dataPendaftarNonaktif.svg");
        menuItem4.setNamaMenu("Data Pendaftar");
        panelDaftarMenu.add(menuItem4);
        menuItem5.setIdMenu("pengguna");
        menuItem5.setIconSvg("IconKey.svg");
        menuItem5.setNamaMenu("Data Pengguna");
        panelDaftarMenu.add(menuItem5);

        scrollMenu.setViewportView(panelDaftarMenu);
        add(scrollMenu, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-LAST:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private views.component.searchMenuItem menuItem1;
    private views.component.searchMenuItem menuItem2;
    private views.component.searchMenuItem menuItem3;
    private views.component.searchMenuItem menuItem4;
    private views.component.searchMenuItem menuItem5;
    private javax.swing.JPanel panelDaftarMenu;
    private javax.swing.JScrollPane scrollMenu;
    // End of variables declaration//GEN-END:variables
}
