/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package views.util;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JLabel;
import javax.swing.JPanel;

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
    private final Color warnaAktif = new Color(76, 123, 100);
    private final Color teksNormal = new Color(199, 219, 209);
    private final Color teksAktif = Color.WHITE;

    private class MenuSidebar {
        private JLabel labelMenu;
        private JLabel ikonMenu;
        private String ikonNormal;
        private String ikonAktif;

        public MenuSidebar(JLabel labelMenu, JLabel ikonMenu, String ikonNormal, String ikonAktif) {
            this.labelMenu = labelMenu;
            this.ikonMenu = ikonMenu;
            this.ikonNormal = ikonNormal;
            this.ikonAktif = ikonAktif;
        }
    }

    public void daftarkanMenu(JPanel panelMenu, JLabel labelMenu, JLabel ikonMenu, String ikonNormal, String ikonAktif) {
        daftarMenu.put(panelMenu, new MenuSidebar(labelMenu, ikonMenu, ikonNormal, ikonAktif));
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
        menuAktif.setOpaque(true);
        teksMenuAktif.setForeground(teksAktif);
        UiStyles.setSvgIcon(ikonMenuAktif, fileIkonAktifMenuAktif);
        menuAktif.repaint();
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
