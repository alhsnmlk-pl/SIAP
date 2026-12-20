/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package views.util;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;

/**
 *
 * @author Al
 */
public class SidebarController {

    private JPanel menuAktif;
    private JLabel teksMenuAktif;
    private JLabel ikonMenuAktif;
    private String fileIkonNormalMenuAktif;
    private String fileIkonAktifMenuAktif;
    private final Map<JPanel, MenuSidebar> daftarMenu = new HashMap<>();

    public SidebarController() {
    }

    private final Color warnaNormal = new Color(20, 77, 50);
    private final Color warnaAktif = new Color(255, 255, 255, 38);
    private final Color teksNormal = new Color(199, 219, 209);
    private final Color teksAktif = Color.WHITE;

    private class MenuSidebar {
        private JLabel labelMenu;
        private JLabel ikonMenu;
        private String ikonNormal;
        private String ikonAktif;
        private Border borderAsli;

        public MenuSidebar(JLabel labelMenu, JLabel ikonMenu, String ikonNormal,
                String ikonAktif, Border borderAsli) {
            this.labelMenu = labelMenu;
            this.ikonMenu = ikonMenu;
            this.ikonNormal = ikonNormal;
            this.ikonAktif = ikonAktif;
            this.borderAsli = borderAsli;
        }
    }

    public void daftarkanMenu(JPanel panelMenu, JLabel labelMenu, JLabel ikonMenu, String ikonNormal, String ikonAktif) {
        daftarMenu.put(panelMenu, new MenuSidebar(labelMenu, ikonMenu,
                ikonNormal, ikonAktif, panelMenu.getBorder()));
        panelMenu.setBackground(warnaNormal);
        panelMenu.setOpaque(false);
        panelMenu.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        labelMenu.setForeground(teksNormal);
        labelMenu.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        ikonMenu.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        UiStyles.setSvgIcon(ikonMenu, ikonNormal);
    }

    public void setActiveMenu(JPanel panelMenu) {
        MenuSidebar menuYangDipilih = daftarMenu.get(panelMenu);

        if (menuYangDipilih == null) {
            return;
        }

        if (menuAktif != null) {
            MenuSidebar menuSebelumnya = daftarMenu.get(menuAktif);
            if (menuSebelumnya != null) {
                menuAktif.setBorder(menuSebelumnya.borderAsli);
            }
            menuAktif.setBackground(warnaNormal);
            menuAktif.setOpaque(false);
            menuAktif.repaint();
            teksMenuAktif.setForeground(teksNormal);
            UiStyles.setSvgIcon(ikonMenuAktif, fileIkonNormalMenuAktif);
        }

        menuAktif = panelMenu;
        teksMenuAktif = menuYangDipilih.labelMenu;
        ikonMenuAktif = menuYangDipilih.ikonMenu;
        fileIkonNormalMenuAktif = menuYangDipilih.ikonNormal;
        fileIkonAktifMenuAktif = menuYangDipilih.ikonAktif;

        menuAktif.setBackground(warnaAktif);
        menuAktif.setOpaque(false);
        menuAktif.setBorder(new BorderSorotAktif(warnaAktif, menuYangDipilih.borderAsli));
        teksMenuAktif.setForeground(teksAktif);
        UiStyles.setSvgIcon(ikonMenuAktif, fileIkonAktifMenuAktif);
        menuAktif.repaint();
    }

    private static class BorderSorotAktif extends AbstractBorder {

        private final Color warnaSorot;
        private final Border borderAsli;

        BorderSorotAktif(Color warnaSorot, Border borderAsli) {
            this.warnaSorot = warnaSorot;
            this.borderAsli = borderAsli;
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

        @Override
        public void paintBorder(Component komponen, Graphics grafik,
                int x, int y, int lebar, int tinggi) {
            Graphics2D g = (Graphics2D) grafik.create();
            g.setColor(warnaSorot);
            g.fillRect(x, y, lebar, tinggi);
            g.dispose();
            if (borderAsli != null) {
                borderAsli.paintBorder(komponen, grafik, x, y, lebar, tinggi);
            }
        }
    }

    public boolean toggleSatuSubmenu(JPanel panelYangDibuka, JLabel ikonPanahYangDibuka,
            JPanel[] semuaPanelSubmenu, JLabel[] semuaIkonPanah) {
        boolean submenuSudahTerbuka = panelYangDibuka.isVisible();

        for (int i = 0; i < semuaPanelSubmenu.length; i++) {
            semuaPanelSubmenu[i].setVisible(false);
            UiStyles.setSvgIcon(semuaIkonPanah[i], "IconChevronRight.svg");
        }

        if (submenuSudahTerbuka) {
            return false;
        }

        panelYangDibuka.setVisible(true);
        UiStyles.setSvgIcon(ikonPanahYangDibuka, "IconChevronDown.svg");
        return true;
    }
}
