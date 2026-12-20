/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package views;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Color;
import java.text.SimpleDateFormat; // format tanggal dan jam
import java.util.Date; // waktu yang ditampilkan pada header
import java.util.Locale; // format tanggal bahasa indonesia
import javax.swing.JScrollBar;
import javax.swing.Timer; // pembaruan jam pada header
import javax.swing.UIManager; 
import javax.swing.UnsupportedLookAndFeelException;
import views.util.UiStyles;
import views.util.SidebarController;
import models.session;
import models.modelPengguna;
import views.component.PanelGradient;

/**
 *
 * @author Al
 */
public class MainFrame extends javax.swing.JFrame {

    private SidebarController sidebarController;
    private SidebarGeser sidebarGeser;
    private Timer timerSidebar;
    private boolean sidebarTerbuka = true;
    private java.awt.CardLayout cardLayout;
    private final java.util.Map<String, javax.swing.JPanel> panelTerdaftar
            = new java.util.HashMap<>();
    private views.ppdb.DataPendaftarPanel panelDataPendaftar;
    private views.ppdb.DetailVerifikasiPanel panelDetailVerifikasi;
    private views.master.SiswaPanel panelSiswa;
    private views.master.KelasPanel panelKelas;
    private views.absensi.ScanQRPanel panelScanQR;
    

    /**
     * Creates new form FrameMain
     */
    public MainFrame() {
        views.util.AppFonts.install();
        initComponents();
        views.util.AppFonts.apply(this);
        lblAvatar.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lblAvatarMouseClicked(evt);
            }
        });
        // ikuti lebar teks profil tanpa ruang tetap
        pnlProfileText.setPreferredSize(null);
        pnlProfile.setPreferredSize(null);
        pnlProfile.setBorder(null);
        pnlHeaderRight.setPreferredSize(null);
        lblDateTime.setPreferredSize(null);
        UiStyles.setSvgIcon(btnSidebar, "PanelLeft.svg");
        UiStyles.setSecondaryButton3(btnSidebar);
        pasangAnimasiSidebar();
        UiStyles.setSvgIcon(lblSearch, "search.svg");
        UiStyles.setSvgIcon(chevronDataMaster, "IconChevronRight.svg");
        UiStyles.setSvgIcon(dotsSiswa, "dotsNonaktif.svg");
        UiStyles.setSvgIcon(dotsKelas, "dotsNonaktif.svg");
        UiStyles.setSvgIcon(dotsGuru, "dotsNonaktif.svg");
        UiStyles.setSvgIcon(chevronAbsensiQR, "IconChevronRight.svg");
        UiStyles.setSvgIcon(dotsScanQR, "dotsNonaktif.svg");
        UiStyles.setSvgIcon(dotsManual, "dotsNonaktif.svg");
        UiStyles.setSvgIcon(dotsQRSiswa, "dotsNonaktif.svg");
        UiStyles.setSvgIcon(dotsHasilScan, "dotsNonaktif.svg");
        UiStyles.setSvgIcon(chevronRekaplaporanAbs, "IconChevronRight.svg");
        UiStyles.setSvgIcon(dotsRekap, "dotsNonaktif.svg");
        UiStyles.setSvgIcon(jLabel78, "dotsNonaktif.svg");
        UiStyles.setSvgIcon(jLabel88, "IconChevronRight.svg");
        UiStyles.setSvgIcon(dotsRekapPPDB, "dotsNonaktif.svg");
        UiStyles.setSvgIcon(dotsLaporanPPDB, "dotsNonaktif.svg");
        UiStyles.setSvgIcon(chevronPengaturan, "IconChevronRight.svg");
        UiStyles.setSvgIcon(dotsTahunAjaran, "dotsNonaktif.svg");
        UiStyles.setSvgIcon(dotsJamAbsensi, "dotsNonaktif.svg");
        UiStyles.setSvgIcon(dotsPPDB, "dotsNonaktif.svg");
        UiStyles.setSvgIcon(dotsPengguna, "dotsNonaktif.svg");
        styleHeaderSearchField();
        inisiasiPanel();
        sidebarController = new SidebarController();
        styleMain();
        pasangKlikMenuSidebar();
        pasangKlikSubmenu();
        pasangPencarianMenu();
        sidebarController.setActiveMenu(btnDashboardAbsensi1);
        tampilkanPanel("dashboardAbsensi");
        tampilkanRolePengguna(); //hamdan
        tampilkanProfilLogin(); //athoil

        if (session.isLogin()) {
            // sinkronkan sekali setelah login tanpa dialog
            views.util.SinkronGoogleForms.mulai(hasil -> {
                if (isDisplayable() && hasil.berhasil) {
                    perbaruiDashboardPPDB();
                }
            });
        }
        
        if (session.isLogin()) {
            if ("Kepala Madrasah".equals(session.role)) {
                btnSubDataMaster1.setVisible(false);
                btnSubAbsensiQR1.setVisible(false);
                btnChildSiswa1.setVisible(false);
                btnSubAbsensiQR1.setVisible(false);
                btnDataPendaftar1.setVisible(false);
                btnSubPengaturan1.setVisible(false);
                btnPenempatan1.setVisible(false);
                btnKenaikan.setVisible(false);
               
                
            }
            
        }
    }
    
    private final views.component.searchMenuPanel hasilPencarianMenu = new views.component.searchMenuPanel();
    private final java.util.List<MenuPencarian> daftarPencarianMenu = new java.util.ArrayList<>();
    private boolean pencarianTerbuka;
    private boolean mengosongkanPencarian;
    private java.awt.event.AWTEventListener klikDiLuarPencarian;

    private static class MenuPencarian {
        final String id;
        final String nama;
        final String ikon;
        final javax.swing.JPanel tombol;
        final javax.swing.JPanel grup;
        final javax.swing.JPanel submenu;

        MenuPencarian(String id, String nama, String ikon, javax.swing.JPanel tombol,
                javax.swing.JPanel grup, javax.swing.JPanel submenu) {
            this.id = id;
            this.nama = nama;
            this.ikon = ikon;
            this.tombol = tombol;
            this.grup = grup;
            this.submenu = submenu;
        }
    }

    private void daftarMenuCari(String id, String nama, String ikon, javax.swing.JPanel tombol,
            javax.swing.JPanel grup, javax.swing.JPanel submenu) {
        daftarPencarianMenu.add(new MenuPencarian(id, nama, ikon, tombol, grup, submenu));
    }

    private void pasangPencarianMenu() {
        // gunakan tujuan dan ikon yang sama dengan sidebar
        daftarMenuCari("dashboardAbsensi", "Dashboard Absensi", "dashboardNonaktif.svg", btnDashboardAbsensi1, null, null);
        daftarMenuCari("siswa", "Data Siswa", "IconStudents.svg", btnChildSiswa1, btnSubDataMaster1, pnlChildMaster);
        daftarMenuCari("kelas", "Data Kelas", "IconStudents.svg", btnChildKelas1, btnSubDataMaster1, pnlChildMaster);
        daftarMenuCari("guru", "Data Guru / Wali Kelas", "IconStudents.svg", btnChildGuru1, btnSubDataMaster1, pnlChildMaster);
        daftarMenuCari("scanQR", "Scan QR", "IconScan.svg", btnChildScanQR1, btnSubAbsensiQR1, pnlChildAbsensiQR);
        daftarMenuCari("manual", "Absensi Manual", "absensiQrNonaktif.svg", btnChildAbsensiManual, btnSubAbsensiQR1, pnlChildAbsensiQR);
        daftarMenuCari("qrSiswa", "QR Siswa", "IconQr.svg", btnChildQRSiswa1, btnSubAbsensiQR1, pnlChildAbsensiQR);
        daftarMenuCari("hasilScan", "Hasil Scan", "IconScan.svg", btnChildHasilScan1, btnSubAbsensiQR1, pnlChildAbsensiQR);
        daftarMenuCari("rekapAbsensi", "Rekap Absensi", "rekapLaporanNonaktif.svg", btnchildRekapAbsensi1, btnSubRekapLaporanAbsensi1, pnlChildRekapLaporanAbsensi);
        daftarMenuCari("laporanAbsensi", "Laporan Absensi", "rekapLaporanNonaktif.svg", btnChildLaporanAbsensi1, btnSubRekapLaporanAbsensi1, pnlChildRekapLaporanAbsensi);
        daftarMenuCari("dashboardPPDB", "Dashboard PPDB", "dashboardNonaktif.svg", btnDashboardPPDB1, null, null);
        daftarMenuCari("dataPendaftar", "Data Pendaftar", "dataPendaftarNonaktif.svg", btnDataPendaftar1, null, null);
        daftarMenuCari("penempatanKelas", "Penempatan Kelas 7", "penempatanKelasNonaktif.svg", btnPenempatan1, null, null);
        daftarMenuCari("kenaikanKelas", "Kenaikan Kelas", "KenaikanKelasNonaktif.svg", btnKenaikan, null, null);
        daftarMenuCari("rekapPPDB", "Rekap PPDB", "rekapLaporanNonaktif.svg", btnchildRekapPPDB1, btnSubRekapLaporanPPDB1, pnlChildRekapLaporanPPDB);
        daftarMenuCari("laporanPPDB", "Laporan PPDB", "rekapLaporanNonaktif.svg", btnChildLaporanLaporan1, btnSubRekapLaporanPPDB1, pnlChildRekapLaporanPPDB);
        daftarMenuCari("pengaturanTahunAjaran", "Tahun Ajaran", "pengaturanNonaktif.svg", btnchildTahunAjaran, btnSubPengaturan1, pnlChildPengaturan);
        daftarMenuCari("pengaturanAbsensi", "Jam Absensi", "pengaturanNonaktif.svg", btnchildJamAbsensi1, btnSubPengaturan1, pnlChildPengaturan);
        daftarMenuCari("pengaturanPPDB", "Pengaturan PPDB", "pengaturanNonaktif.svg", btnChildPPDB1, btnSubPengaturan1, pnlChildPengaturan);
        daftarMenuCari("pengguna", "Pengguna", "IconKey.svg", btnChildPengguna1, btnSubPengaturan1, pnlChildPengaturan);
        daftarMenuCari("profil", "Profil", "profilNonaktif.svg", btnProfil1, null, null);

        hasilPencarianMenu.setOnMenuDipilih(this::bukaHasilPencarian);
        tField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                perbaruiPencarianMenu();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                perbaruiPencarianMenu();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                perbaruiPencarianMenu();
            }
        });
        tField.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                bukaPencarianMenu();
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                javax.swing.SwingUtilities.invokeLater(() -> {
                    java.awt.Component fokus = java.awt.KeyboardFocusManager
                            .getCurrentKeyboardFocusManager().getFocusOwner();
                    boolean fokusDiHasil = fokus != null
                            && javax.swing.SwingUtilities.isDescendingFrom(fokus, hasilPencarianMenu);
                    if (!tField.hasFocus() && !fokusDiHasil) {
                        tutupPencarianMenu();
                    }
                });
            }
        });
        tField.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                bukaPencarianMenu();
            }
        });
        pasangTombolPencarian("DOWN", "hasilBerikutnya", () -> {
            if (!pencarianTerbuka) {
                bukaPencarianMenu();
            }
            hasilPencarianMenu.pilihBerikutnya(1);
        });
        pasangTombolPencarian("UP", "hasilSebelumnya", () -> {
            if (!pencarianTerbuka) {
                bukaPencarianMenu();
            }
            hasilPencarianMenu.pilihBerikutnya(-1);
        });
        pasangTombolPencarian("ENTER", "bukaHasil", () -> {
            if (pencarianTerbuka) {
                hasilPencarianMenu.jalankanPilihan();
            }
        });
        pasangTombolPencarian("ESCAPE", "tutupHasil", this::tutupPencarianMenu);
        int tombolMenu = java.awt.Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
        getRootPane().getInputMap(javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_F, tombolMenu), "fokusCariMenu");
        getRootPane().getActionMap().put("fokusCariMenu", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                tField.requestFocusInWindow();
                tField.selectAll();
                bukaPencarianMenu();
            }
        });
        java.awt.event.ComponentAdapter perubahanUkuran = new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                if (pencarianTerbuka) {
                    posisikanPencarianMenu();
                }
            }
        };
        getLayeredPane().addComponentListener(perubahanUkuran);
        addWindowFocusListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowLostFocus(java.awt.event.WindowEvent e) {
                tutupPencarianMenu();
            }
        });
    }

    private void pasangTombolPencarian(String tombol, String namaAksi, Runnable aksi) {
        tField.getInputMap().put(javax.swing.KeyStroke.getKeyStroke(tombol), namaAksi);
        tField.getActionMap().put(namaAksi, new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                aksi.run();
            }
        });
    }

    private void perbaruiPencarianMenu() {
        if (mengosongkanPencarian) {
            return;
        }
        if (tField.hasFocus()) {
            if (!pencarianTerbuka) {
                bukaPencarianMenu();
            } else {
                hasilPencarianMenu.setKataKunci(tField.getText());
                posisikanPencarianMenu();
            }
        }
    }

    private void bukaPencarianMenu() {
        if (!isShowing()) {
            return;
        }
        java.util.List<views.component.searchMenuPanel.MenuItem> menuTersedia = new java.util.ArrayList<>();
        for (MenuPencarian menu : daftarPencarianMenu) {
            if (!menuPencarianTerlihat(menu)) {
                continue;
            }
            menuTersedia.add(new views.component.searchMenuPanel.MenuItem(
                    menu.id, menu.nama, menu.ikon, kataKunciGrupMenu(menu)));
        }
        hasilPencarianMenu.setMenuItems(menuTersedia);
        hasilPencarianMenu.setKataKunci(tField.getText());
        views.util.AppFonts.apply(hasilPencarianMenu);
        if (!pencarianTerbuka) {
            pencarianTerbuka = true;
            getLayeredPane().add(hasilPencarianMenu, javax.swing.JLayeredPane.POPUP_LAYER);
            klikDiLuarPencarian = event -> {
                if (event instanceof java.awt.event.MouseEvent) {
                    java.awt.event.MouseEvent klik = (java.awt.event.MouseEvent) event;
                    if (klik.getID() == java.awt.event.MouseEvent.MOUSE_PRESSED
                            && klik.getSource() instanceof java.awt.Component) {
                        java.awt.Component asal = (java.awt.Component) klik.getSource();
                        if (!javax.swing.SwingUtilities.isDescendingFrom(asal, hasilPencarianMenu)
                                && !javax.swing.SwingUtilities.isDescendingFrom(asal, pnlSearchBar)) {
                            tutupPencarianMenu();
                            java.awt.KeyboardFocusManager pengelolaFokus =
                                    java.awt.KeyboardFocusManager.getCurrentKeyboardFocusManager();
                            java.awt.Component fokus = pengelolaFokus.getFocusOwner();
                            if (fokus == tField || (fokus != null
                                    && javax.swing.SwingUtilities.isDescendingFrom(fokus, hasilPencarianMenu))) {
                                pengelolaFokus.clearGlobalFocusOwner();
                            }
                        }
                    }
                }
            };
            java.awt.Toolkit.getDefaultToolkit().addAWTEventListener(klikDiLuarPencarian, java.awt.AWTEvent.MOUSE_EVENT_MASK);
        }
        posisikanPencarianMenu();
        hasilPencarianMenu.setVisible(true);
        getLayeredPane().repaint();
    }

    // ikuti visibilitas menu dan grup sesuai role pada sidebar
    private boolean menuPencarianTerlihat(MenuPencarian menu) {
        if (menu == null || menu.tombol == null || !menu.tombol.isVisible()) {
            return false;
        }
        if (menu.grup != null && !menu.grup.isVisible()) {
            return false;
        }
        return true;
    }

    // sertakan nama bagian agar menu dapat dicari melalui konteks sidebar
    private String kataKunciGrupMenu(MenuPencarian menu) {
        if (menu.grup == btnSubDataMaster1) {
            return "Data Master";
        }
        if (menu.grup == btnSubAbsensiQR1) {
            return "Absensi QR";
        }
        if (menu.grup == btnSubRekapLaporanAbsensi1) {
            return "Rekap Laporan Absensi";
        }
        if (menu.grup == btnSubRekapLaporanPPDB1) {
            return "Rekap Laporan PPDB";
        }
        if (menu.grup == btnSubPengaturan1) {
            return "Pengaturan";
        }
        return "";
    }

    private void posisikanPencarianMenu() {
        java.awt.Rectangle posisi = javax.swing.SwingUtilities.convertRectangle(
                pnlSearchBar.getParent(), pnlSearchBar.getBounds(), getLayeredPane());
        int lebar = Math.min(posisi.width + 28, getLayeredPane().getWidth());
        int x = Math.max(0, Math.min(posisi.x - 14, getLayeredPane().getWidth() - lebar));
        int y = posisi.y + posisi.height;
        int tinggi = Math.max(0, Math.min(hasilPencarianMenu.getPreferredSize().height,
                getLayeredPane().getHeight() - y));
        hasilPencarianMenu.setBounds(x, y, lebar, tinggi);
        hasilPencarianMenu.revalidate();
        hasilPencarianMenu.repaint();
    }

    private void tutupPencarianMenu() {
        if (!pencarianTerbuka) {
            return;
        }
        pencarianTerbuka = false;
        if (klikDiLuarPencarian != null) {
            java.awt.Toolkit.getDefaultToolkit().removeAWTEventListener(klikDiLuarPencarian);
            klikDiLuarPencarian = null;
        }
        getLayeredPane().remove(hasilPencarianMenu);
        getLayeredPane().repaint();
    }

    private void bukaHasilPencarian(String id) {
        for (MenuPencarian menu : daftarPencarianMenu) {
            if (!menu.id.equals(id) || !menuPencarianTerlihat(menu)) {
                continue;
            }
            tutupPencarianMenu();
            mengosongkanPencarian = true;
            try {
                tField.setText("");
            } finally {
                mengosongkanPencarian = false;
            }
            if (menu.submenu != null && !menu.submenu.isVisible()) {
                javax.swing.JPanel[] submenu = {pnlChildMaster, pnlChildAbsensiQR, pnlChildRekapLaporanAbsensi,
                    pnlChildRekapLaporanPPDB, pnlChildPengaturan};
                javax.swing.JLabel[] panah = {chevronDataMaster, chevronAbsensiQR, chevronRekaplaporanAbs, jLabel88, chevronPengaturan};
                for (int i = 0; i < submenu.length; i++) {
                    if (submenu[i] == menu.submenu) {
                        sidebarController.toggleSatuSubmenu(menu.submenu, panah[i], submenu, panah);
                        break;
                    }
                }
                aturTinggiIsiNavigasi();
            }
            sidebarController.setActiveMenu(menu.tombol);
            tampilkanPanel(menu.id);
            panelContent.requestFocusInWindow();
            return;
        }
    }

    private void styleHeaderSearchField() {
        tField.putClientProperty("JTextField.placeholderText", "Cari menu…");
        tField.putClientProperty("FlatLaf.style", "background:#FFFFFF00;"
                + " foreground:#66706B; placeholderForeground:#66706B;"
                + " caretColor:#66706B;");
        tField.setBorder(javax.swing.BorderFactory.createEmptyBorder());
        tField.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent event) {
                updateHeaderSearchBorder();
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent event) {
                updateHeaderSearchBorder();
            }
        });
        updateHeaderSearchBorder();
    }

    private void updateHeaderSearchBorder() {
        java.awt.Color color = tField.hasFocus()
                ? java.awt.Color.decode("#337253") : new java.awt.Color(51, 114, 83, 0);
        pnlSearchBar.setBorder(new com.formdev.flatlaf.ui.FlatLineBorder(
                new java.awt.Insets(0, 12, 0, 12), color, 1.5f, 999));
    }
    
   

    // bungkus sidebar agar dapat bergeser tanpa mengubah ukuran menu
    private void pasangAnimasiSidebar() {
        int lebarMenu = panelSidebar.getPreferredSize().width;
        mainPanel.remove(panelSidebar);
        mainPanel.remove(panelMain);
        mainPanel.setLayout(new java.awt.BorderLayout());
        sidebarGeser = new SidebarGeser(panelSidebar, lebarMenu, 16);
        mainPanel.add(sidebarGeser, java.awt.BorderLayout.LINE_START);
        mainPanel.add(panelMain, java.awt.BorderLayout.CENTER);
        btnSidebar.setToolTipText("Tutup sidebar");
    }

    private static class SidebarGeser extends javax.swing.JPanel {

        private final javax.swing.JPanel menu;
        private final int lebarMenu;
        private final int lebarPenuh;
        private int lebarTampil;

        SidebarGeser(javax.swing.JPanel menu, int lebarMenu, int jarak) {
            this.menu = menu;
            this.lebarMenu = lebarMenu;
            this.lebarPenuh = lebarMenu + jarak;
            this.lebarTampil = lebarPenuh;
            setOpaque(false);
            setLayout(null);
            add(menu);
        }

        int getLebarPenuh() {
            return lebarPenuh;
        }

        int getLebarTampil() {
            return lebarTampil;
        }

        void setLebarTampil(int lebar) {
            lebarTampil = Math.max(0, Math.min(lebarPenuh, lebar));
            doLayout();
            revalidate();
            if (getParent() != null) {
                getParent().revalidate();
                getParent().repaint();
            }
        }

        @Override
        public java.awt.Dimension getPreferredSize() {
            return new java.awt.Dimension(lebarTampil, 0);
        }

        @Override
        public void doLayout() {
            menu.setBounds(lebarTampil - lebarPenuh, 0, lebarMenu, getHeight());
        }
    }

    // geser sidebar dari posisi sekarang agar arah bisa dibalik saat animasi
    private void geserSidebar() {
        sidebarTerbuka = !sidebarTerbuka;
        if (timerSidebar != null) {
            timerSidebar.stop();
        }
        if (sidebarTerbuka) {
            panelSidebar.setVisible(true);
            btnSidebar.setToolTipText("Tutup sidebar");
        } else {
            btnSidebar.setToolTipText("Buka sidebar");
        }
        int awal = sidebarGeser.getLebarTampil();
        int akhir = 0;
        if (sidebarTerbuka) {
            akhir = sidebarGeser.getLebarPenuh();
        }
        final int tujuan = akhir;
        final long mulai = System.nanoTime();
        timerSidebar = new Timer(16, e -> {
            double waktu = Math.min(1.0, (System.nanoTime() - mulai) / 300_000_000.0);
            double gerak = 1.0 - Math.pow(1.0 - waktu, 3);
            sidebarGeser.setLebarTampil((int) Math.round(awal + (tujuan - awal) * gerak));
            if (waktu >= 1.0) {
                ((Timer) e.getSource()).stop();
                if (!sidebarTerbuka) {
                    panelSidebar.setVisible(false);
                }
            }
        });
        timerSidebar.start();
    }

    private void startClock() {
        // perbarui tanggal dan jam di header tiap detik
        SimpleDateFormat fmt = new SimpleDateFormat("EEEE, d MMM yyyy · HH.mm 'WIB'", new Locale("id", "ID"));
        Timer t = new Timer(1000, e -> lblDateTime.setText(fmt.format(new Date())));
        t.setInitialDelay(0);
        t.start();
    }
    
    private void styleScrollBar() { // atur tampilan scroll bar
        JScrollBar scrollBar = scrollBarr.getVerticalScrollBar(); // ambil scroll bar vertikal
        scrollBar.setBackground(new Color(20, 77, 50)); // atur warna latar scroll bar
        scrollBar.putClientProperty("FlatLaf.style", // atur style pakai flatlaf
                "width: 8; showButtons: false;"
                + "track: #144D32; hoverTrackColor: #144D32;"
                + "thumb: #7A9D89; hoverThumbColor: #A8C0B2; pressedThumbColor: #C9D8D0;"
                + "trackInsets: 0,2,0,2; thumbInsets: 1,2,1,2;"
                + "trackArc: 999; thumbArc: 999");
    }


    private void styleMain() {
        UiStyles.setSvgIcon(lblNamaSekolah, "siapV2Sidebar.svg");
        UiStyles.setRoundedPanel(panelMainHeader, 8, 12, 8, 16, 48, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(panelContent, 16, 16, 16, 16, 48, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(pnlAvatar, 0, 0, 0, 0, 999, "#404040", 0f);
        UiStyles.setRoundedPanel(panelSidebar, 0, 0, 0, 0, 48, "#ECEDEB", 0f);
        pnlNavigation.setOpaque(false);
        scrollBarr.setOpaque(false);
        scrollBarr.getViewport().setOpaque(false);
        PanelGradient.terapkan(panelSidebar);
        UiStyles.setRoundedPanel(panelIsisfooter, 16, 16, 16, 16, 24, "#ECEDEB", 0f);
        UiStyles.setButton(btnLogout, "#FFFFFF", "#0D3B26", "#E5E5E5", "#CCCCCC", null, 0);
        UiStyles.setSvgIcon(btnLogout, "logout.svg");
        startClock();
        styleScrollBar();
    }



    private final java.util.Map<String, java.util.function.Supplier<javax.swing.JPanel>> pabrikPanel
            = new java.util.HashMap<>();

    private void inisiasiPanel() {
        cardLayout = (java.awt.CardLayout) panelContent.getLayout();
        pabrikPanel.put("dashboardAbsensi", views.absensi.DashboarAbsensiPanel::new);
        pabrikPanel.put("siswa", views.master.SiswaPanel::new);
        pabrikPanel.put("kelas", views.master.KelasPanel::new);
        pabrikPanel.put("guru", views.master.GuruPanel::new);
        pabrikPanel.put("scanQR", views.absensi.ScanQRPanel::new);
        pabrikPanel.put("manual", views.absensi.ManualAbsensiPanel::new);
        pabrikPanel.put("qrSiswa", views.absensi.QRSiswaPanel::new);
        pabrikPanel.put("hasilScan", views.absensi.HasilScanPanel::new);
        pabrikPanel.put("rekapAbsensi", views.absensi.RekapAbsensiPanel::new);
        pabrikPanel.put("laporanAbsensi", views.absensi.LaporanAbsensiPanel::new);
        pabrikPanel.put("dashboardPPDB", views.ppdb.DashboardPPDBPanel::new);
        pabrikPanel.put("dataPendaftar", views.ppdb.DataPendaftarPanel::new);
        pabrikPanel.put("detailVerifikasi", views.ppdb.DetailVerifikasiPanel::new);
        pabrikPanel.put("penempatanKelas", views.ppdb.PenempatanKelaspanel::new);
        pabrikPanel.put("kenaikanKelas", views.ppdb.KenaikanKelasPanel::new);
        pabrikPanel.put("rekapPPDB", views.ppdb.RekapPPDBPanel::new);
        pabrikPanel.put("laporanPPDB", views.ppdb.LaporanPPDBPanel::new);
        pabrikPanel.put("pengaturanTahunAjaran", views.pengaturan.PengaturanTahunAjaran::new);
        pabrikPanel.put("pengaturanAbsensi", views.pengaturan.PengaturanAbsensiPanel::new);
        pabrikPanel.put("pengaturanPPDB", views.pengaturan.PengaturanPPDBPanel::new);
        pabrikPanel.put("pengguna", views.pengaturan.PenggunaPanel::new);
        pabrikPanel.put("profil", views.pengaturan.ProfilPanel::new);

    }

    private javax.swing.JPanel ambilPanel(String nama) {
        javax.swing.JPanel panel = panelTerdaftar.get(nama);
        if (panel == null && pabrikPanel.containsKey(nama)) {
            panel = pabrikPanel.get(nama).get();
            views.util.AppFonts.apply(panel);
            UiStyles.aturMarginInput(panel);
            panelTerdaftar.put(nama, panel);
            if ("dashboardAbsensi".equals(nama) || "dashboardPPDB".equals(nama)
                    || "dataPendaftar".equals(nama)) {
                panelContent.add(panel, nama);
            } else {
                JScrollPaneHalaman halaman;
                if ("pengaturanAbsensi".equals(nama)) {
                    halaman = new JScrollPaneHalaman(panel, true);
                } else {
                    halaman = new JScrollPaneHalaman(panel);
                }
                panelContent.add(halaman, nama);
            }
        }
        return panel;
    }

    private static class JScrollPaneHalaman extends javax.swing.JScrollPane {
        JScrollPaneHalaman(javax.swing.JPanel panel) {
            this(panel, false);
        }

        JScrollPaneHalaman(javax.swing.JPanel panel, boolean ikutiLebarViewport) {
            super(new IsiHalaman(panel, ikutiLebarViewport));
            setBorder(javax.swing.BorderFactory.createEmptyBorder());
            setOpaque(false);
            getViewport().setOpaque(false);
            getVerticalScrollBar().setUnitIncrement(16);
            if (ikutiLebarViewport) {
                setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
            }
        }
    }

    private static class IsiHalaman extends javax.swing.JPanel implements javax.swing.Scrollable {
        private final boolean ikutiLebarViewport;

        IsiHalaman(javax.swing.JPanel panel) {
            this(panel, false);
        }

        IsiHalaman(javax.swing.JPanel panel, boolean ikutiLebarViewport) {
            super(new java.awt.BorderLayout());
            this.ikutiLebarViewport = ikutiLebarViewport;
            setOpaque(false);
            add(panel, java.awt.BorderLayout.CENTER);
        }

        @Override
        public java.awt.Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(java.awt.Rectangle area, int arah, int posisi) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(java.awt.Rectangle area, int arah, int posisi) {
            return Math.max(16, arah == javax.swing.SwingConstants.VERTICAL ? area.height - 16 : area.width - 16);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            if (ikutiLebarViewport) {
                return true;
            }
            if (getParent() instanceof javax.swing.JViewport) {
                return ((javax.swing.JViewport) getParent()).getWidth() >= getMinimumSize().width;
            }
            return false;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            if (getParent() instanceof javax.swing.JViewport) {
                return ((javax.swing.JViewport) getParent()).getHeight() >= getMinimumSize().height;
            }
            return false;
        }
    }

    public void perbaruiDashboardPPDB() {
        javax.swing.JPanel panel = panelTerdaftar.get("dashboardPPDB");
        if (panel instanceof views.ppdb.DashboardPPDBPanel && panel.isShowing()) {
            ((views.ppdb.DashboardPPDBPanel) panel).refreshData();
        }
    }

    private void tampilkanPanel(String nama) {
        javax.swing.JPanel panel = ambilPanel(nama);
        if (panel == null) {
            return;
        }

        cardLayout.show(panelContent, nama);
        java.util.Map<String, Object> pilihanCombo = new java.util.HashMap<>();
        for (java.lang.reflect.Field field : panel.getClass().getDeclaredFields()) {
            if (javax.swing.JComboBox.class.isAssignableFrom(field.getType())) {
                try {
                    field.setAccessible(true);
                    javax.swing.JComboBox combo = (javax.swing.JComboBox) field.get(panel);
                    if (combo != null && combo.getSelectedItem() != null) {
                        pilihanCombo.put(field.getName(), combo.getSelectedItem());
                    }
                } catch (IllegalAccessException e) {
                    // Lewati komponen yang tidak dapat diakses.
                }
            }
        }
        

        String[] metodePemuatan = {
            "loadKelas", "loadFilterKelas", "muatDaftarKelas", "refreshData",
            "loadTable", "loadRingkasan",
            "loadStatistik", "loadAnalitikMingguan", "loadStatusKehadiran",
            "loadLogAbsensi", "loadKehadiranPerKelas", "loadDataSiswa",
            "tampilkanDataPendaftar", "muatDataProfil", "loadPengaturanPPDB"
        };
        for (String namaMetode : metodePemuatan) {
            try {
                java.lang.reflect.Method metode = panel.getClass().getDeclaredMethod(namaMetode);
                metode.setAccessible(true);
                metode.invoke(panel);
            } catch (NoSuchMethodException e) {
                // Panel tidak memiliki metode pemuatan dengan nama ini.
            } catch (ReflectiveOperationException e) {
                System.err.println("Gagal memuat ulang panel " + nama + ": " + e.getMessage());
            }
        }

        for (java.util.Map.Entry<String, Object> pilihan : pilihanCombo.entrySet()) {
            try {
                java.lang.reflect.Field field = panel.getClass().getDeclaredField(pilihan.getKey());
                field.setAccessible(true);
                javax.swing.JComboBox combo = (javax.swing.JComboBox) field.get(panel);
                combo.setSelectedItem(pilihan.getValue());
            } catch (ReflectiveOperationException e) {
                // Lewati filter yang sudah tidak tersedia.
            }
        }

        if (pilihanCombo.size() > 0) {
            try {
                java.lang.reflect.Method metode = panel.getClass().getDeclaredMethod("loadTable");
                metode.setAccessible(true);
                metode.invoke(panel);
            } catch (NoSuchMethodException e) {
                // Panel tidak memiliki tabel untuk dimuat ulang.
            } catch (ReflectiveOperationException e) {
                System.err.println("Gagal memuat ulang tabel panel " + nama + ": " + e.getMessage());
            }
        }
    }

    public void tampilkanSiswaKelas(String idKelas, String namaKelas) {
        panelSiswa = (views.master.SiswaPanel) ambilPanel("siswa");
        panelSiswa.tampilkanSiswaKelas(idKelas, namaKelas);
        sidebarController.setActiveMenu(btnChildSiswa1);
        tampilkanPanel("siswa");
    }
    


    
     //menampilkan panel detail & verifikasi pendaftar pada CardLayout
    public void tampilkanDetailVerifikasi() {
        tampilkanPanel("detailVerifikasi");
    }

    public void tampilkanScanQRPanel() {
        // buka submenu cuma kalau masih tertutup
        if (!pnlChildAbsensiQR.isVisible()) {
            sidebarController.toggleSatuSubmenu(pnlChildAbsensiQR, chevronAbsensiQR,
                    new javax.swing.JPanel[]{pnlChildMaster, pnlChildAbsensiQR, pnlChildRekapLaporanAbsensi, pnlChildRekapLaporanPPDB, pnlChildPengaturan},
                    new javax.swing.JLabel[]{chevronDataMaster, chevronAbsensiQR, chevronRekaplaporanAbs, jLabel88, chevronPengaturan});
        }
        sidebarController.setActiveMenu(btnChildScanQR1);
        tampilkanPanel("scanQR");
        aturTinggiIsiNavigasi();
    }
    
    public void tampilkanHasilScan(){
        if (!pnlChildAbsensiQR.isVisible()) {
            sidebarController.toggleSatuSubmenu(pnlChildAbsensiQR, chevronAbsensiQR,
                    new javax.swing.JPanel[]{pnlChildMaster, pnlChildAbsensiQR, pnlChildRekapLaporanAbsensi, pnlChildRekapLaporanPPDB, pnlChildPengaturan},
                    new javax.swing.JLabel[]{chevronDataMaster, chevronAbsensiQR, chevronRekaplaporanAbs, jLabel88, chevronPengaturan});
        }
        sidebarController.setActiveMenu(btnChildHasilScan1);
        tampilkanPanel("hasilScan");
        aturTinggiIsiNavigasi();
        
    }

    public void tampilkanDetailVerifikasi(String[] dataPendaftar) {
        panelDetailVerifikasi = (views.ppdb.DetailVerifikasiPanel) ambilPanel("detailVerifikasi");
        panelDetailVerifikasi.tampilkanDataPendaftar(dataPendaftar);
        tampilkanPanel("detailVerifikasi");
    }

    public void perbaruiStatusPendaftar(
            String statusPendaftar, String catatanVerifikasi) {
        panelDataPendaftar = (views.ppdb.DataPendaftarPanel) ambilPanel("dataPendaftar");
        panelDataPendaftar.perbaruiStatusPendaftar(
                statusPendaftar, catatanVerifikasi);
    }

    //Menampilkan kembali panel daftar pendaftar pada CardLayout.
    
    public void tampilkanDataPendaftar() {
        tampilkanPanel("dataPendaftar");
    }

    private void pasangKlikMenuSidebar() {
        // pasang panel, teks, ikon normal, dan ikon aktif untuk setiap menu
        pasangKlikMenu(btnDashboardAbsensi1, txtDashboardAbsensi, iconDashboardAbsensi, "dashboardNonaktif.svg", "dashboardAktif.svg");
        pasangKlikMenu(btnSubDataMaster1, txtDataMaster, iconDataMaster, "dataMasterNonaktif.svg", "dataMasterAktif.svg");
        pasangKlikMenu(btnChildSiswa1, txtSiswa, dotsSiswa, "dotsNonaktif.svg", "dotsAktif.svg");
        pasangKlikMenu(btnChildKelas1, txtKelas, dotsKelas, "dotsNonaktif.svg", "dotsAktif.svg");
        pasangKlikMenu(btnChildGuru1, txtGuru, dotsGuru, "dotsNonaktif.svg", "dotsAktif.svg");
        pasangKlikMenu(btnSubAbsensiQR1, txtAbsensiQR, iconAbsensiQR, "absensiQrNonaktif.svg", "absensiQrAktif.svg");
        pasangKlikMenu(btnChildQRSiswa1, txtQRSiswa, dotsQRSiswa, "dotsNonaktif.svg", "dotsAktif.svg");
        pasangKlikMenu(btnChildScanQR1, txtScanQR, dotsScanQR, "dotsNonaktif.svg", "dotsAktif.svg");
        pasangKlikMenu(btnChildAbsensiManual, txtAbsensiManual, dotsManual, "dotsNonaktif.svg", "dotsAktif.svg");
        pasangKlikMenu(btnChildHasilScan1, txtHasilScan, dotsHasilScan, "dotsNonaktif.svg", "dotsAktif.svg");
        pasangKlikMenu(btnSubRekapLaporanAbsensi1, txtRekapLaporanAbs, iconRekapLaporanAbs, "rekapLaporanNonaktif.svg", "rekapLaporanAktif.svg");
        pasangKlikMenu(btnchildRekapAbsensi1, txtRekap, dotsRekap, "dotsNonaktif.svg", "dotsAktif.svg");
        pasangKlikMenu(btnChildLaporanAbsensi1, jLabel79, jLabel78, "dotsNonaktif.svg", "dotsAktif.svg");
        pasangKlikMenu(btnDashboardPPDB1, txtDashboardPPDB, iconDashboarfPPDB, "dashboardNonaktif.svg", "dashboardAktif.svg");
        pasangKlikMenu(btnDataPendaftar1, txtDataPendaftar, iconDataPendaftar, "dataPendaftarNonaktif.svg", "dataPendaftarAktif.svg");
        pasangKlikMenu(btnPenempatan1, txtPenempatanKelas, iconPenempatanKelas, "penempatanKelasNonaktif.svg", "penempatanKelasAktif.svg");
        pasangKlikMenu(btnKenaikan, txtKenaikan, iconKenaikan, "KenaikanKelasNonaktif.svg", "KenaikanKelasAktif.svg");
        pasangKlikMenu(btnSubRekapLaporanPPDB1, txtRekapLaporanPPDB, iconRekapLaporanPPDB, "rekapLaporanNonaktif.svg", "rekapLaporanAktif.svg");
        pasangKlikMenu(btnchildRekapPPDB1, txtRekapPPDB, dotsRekapPPDB, "dotsNonaktif.svg", "dotsAktif.svg");
        pasangKlikMenu(btnChildLaporanLaporan1, txtLaporanPPDB, dotsLaporanPPDB, "dotsNonaktif.svg", "dotsAktif.svg");
        pasangKlikMenu(btnSubPengaturan1, txtPengaturan, iconPengaturan, "pengaturanNonaktif.svg", "pengaturanAktif.svg");
        pasangKlikMenu(btnchildTahunAjaran, txtTahunAjaran, dotsTahunAjaran, "dotsNonaktif.svg", "dotsAktif.svg");
        pasangKlikMenu(btnchildJamAbsensi1, txtJamAbsensi, dotsJamAbsensi, "dotsNonaktif.svg", "dotsAktif.svg");
        pasangKlikMenu(btnChildPPDB1, txtPPDB, dotsPPDB, "dotsNonaktif.svg", "dotsAktif.svg");
        pasangKlikMenu(btnChildPengguna1, txtPengguna, dotsPengguna, "dotsNonaktif.svg", "dotsAktif.svg");
        pasangKlikMenu(btnProfil1, txtProfil, iconProfil, "profilNonaktif.svg", "profilAktif.svg");

    }

    private void pasangKlikMenu(javax.swing.JPanel panelMenu, javax.swing.JLabel labelMenu, javax.swing.JLabel ikonMenu, String ikonNormal, String ikonAktif) {
        sidebarController.daftarkanMenu(panelMenu, labelMenu, ikonMenu, ikonNormal, ikonAktif);

        for (java.awt.Component komponen : panelMenu.getComponents()) {
            komponen.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        }
    }

    private void pasangKlikSubmenu() {
        ubahStatusSubmenu(btnSubDataMaster1, pnlChildMaster, chevronDataMaster);
        ubahStatusSubmenu(btnSubAbsensiQR1, pnlChildAbsensiQR, chevronAbsensiQR);
        ubahStatusSubmenu(btnSubRekapLaporanAbsensi1, pnlChildRekapLaporanAbsensi, chevronRekaplaporanAbs);
        ubahStatusSubmenu(btnSubRekapLaporanPPDB1, pnlChildRekapLaporanPPDB, jLabel88);
        ubahStatusSubmenu(btnSubPengaturan1, pnlChildPengaturan, chevronPengaturan);
        aturTinggiIsiNavigasi();
    }

    private void ubahStatusSubmenu(javax.swing.JPanel panelMenu, javax.swing.JPanel panelChild, javax.swing.JLabel ikonPanah) {
        // sembunyikan child saat aplikasi pertama dibuka
        panelChild.setVisible(false);

        // tampilkan panah kanan saat submenu masih tertutup
        UiStyles.setSvgIcon(ikonPanah, "IconChevronRight.svg");
        panelMenu.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        ikonPanah.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

    }

    private void aturTinggiIsiNavigasi() {
        int tinggiIsi = pnlNavigation.getInsets().top + pnlNavigation.getInsets().bottom;
        int jumlahKomponenTerlihat = 0;

        for (java.awt.Component komponen : pnlNavigation.getComponents()) {
            if (komponen.isVisible()) {
                tinggiIsi += komponen.getPreferredSize().height;
                jumlahKomponenTerlihat++;
            }
        }

        java.awt.FlowLayout tataLetak = (java.awt.FlowLayout) pnlNavigation.getLayout();
        tinggiIsi += tataLetak.getVgap() * (jumlahKomponenTerlihat + 1);

        java.awt.Dimension ukuranIsi =  new java.awt.Dimension(240, tinggiIsi);
        pnlNavigation.setPreferredSize(ukuranIsi);
        scrollBarr.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollBarr.setWheelScrollingEnabled(true);
        scrollBarr.getVerticalScrollBar().setUnitIncrement(16);
        scrollBarr.getViewport().setViewSize(ukuranIsi);

        pnlNavigation.revalidate();
        scrollBarr.getViewport().revalidate();
        scrollBarr.revalidate();
        pnlNavigation.repaint();
    }
    

    //NEW

    //Hamdan
    private void tampilkanRolePengguna() {
         String role = models.session.role;

        if (role == null || role.trim().isEmpty()) {
            lblRole.setText("-");
        } else {
            lblRole.setText(role);
        }
        
    }


    
    //Atho'il
    private void tampilkanProfilLogin() {

        // Mengambil nama pengguna dari session
        String nama = models.session.namalengkap;
        String email = models.session.email;

        // Jika nama kosong, gunakan username
        if (nama == null || nama.trim().isEmpty()) {
            nama = models.session.username;
        }

        // Jika keduanya kosong
        if (nama == null || nama.trim().isEmpty()) {
            nama = "Pengguna";
        }
        
        if (email == null) {
            email = "-";
        }
        
        lblUserEmail.setText(email);

        // Menampilkan nama lengkap
        lblUserName.setText(nama);

        // Menampilkan inisial pada avatar
        lblAvatar.setText(buatInisial(nama));
    }

    public void perbaruiProfilHeader() {
        tampilkanProfilLogin();
        pnlProfileText.revalidate();
        pnlProfile.revalidate();
        pnlHeaderRight.revalidate();
        panelMainHeader.revalidate();
        panelMainHeader.repaint();
    }

// Membuat inisial nama untuk avatar
    private String buatInisial(String nama) {

        if (nama == null || nama.trim().isEmpty()) {
            return "U";
        }

        String[] kata = nama.trim().split("\\s+");

        if (kata.length == 1) {
            return kata[0].substring(0, 1).toUpperCase();
        }

        String inisial
                = kata[0].substring(0, 1)
                + kata[kata.length - 1].substring(0, 1);

        return inisial.toUpperCase();
    } 

        



    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        mainPanel = new javax.swing.JPanel();
        panelSidebar = new javax.swing.JPanel();
        panelHeaderSidebar = new javax.swing.JPanel();
        lblNamaSekolah = new javax.swing.JLabel();
        panelCenterSidebar = new javax.swing.JPanel();
        scrollBarr = new javax.swing.JScrollPane();
        pnlNavigation = new javax.swing.JPanel();
        lblAbsensi = new javax.swing.JLabel();
        btnDashboardAbsensi1 = new javax.swing.JPanel();
        iconDashboardAbsensi = new javax.swing.JLabel();
        txtDashboardAbsensi = new javax.swing.JLabel();
        btnSubDataMaster1 = new javax.swing.JPanel();
        iconDataMaster = new javax.swing.JLabel();
        txtDataMaster = new javax.swing.JLabel();
        chevronDataMaster = new javax.swing.JLabel();
        pnlChildMaster = new javax.swing.JPanel();
        btnChildSiswa1 = new javax.swing.JPanel();
        dotsSiswa = new javax.swing.JLabel();
        txtSiswa = new javax.swing.JLabel();
        btnChildKelas1 = new javax.swing.JPanel();
        dotsKelas = new javax.swing.JLabel();
        txtKelas = new javax.swing.JLabel();
        btnChildGuru1 = new javax.swing.JPanel();
        dotsGuru = new javax.swing.JLabel();
        txtGuru = new javax.swing.JLabel();
        btnSubAbsensiQR1 = new javax.swing.JPanel();
        iconAbsensiQR = new javax.swing.JLabel();
        txtAbsensiQR = new javax.swing.JLabel();
        chevronAbsensiQR = new javax.swing.JLabel();
        pnlChildAbsensiQR = new javax.swing.JPanel();
        btnChildScanQR1 = new javax.swing.JPanel();
        dotsScanQR = new javax.swing.JLabel();
        txtScanQR = new javax.swing.JLabel();
        btnChildAbsensiManual = new javax.swing.JPanel();
        dotsManual = new javax.swing.JLabel();
        txtAbsensiManual = new javax.swing.JLabel();
        btnChildQRSiswa1 = new javax.swing.JPanel();
        dotsQRSiswa = new javax.swing.JLabel();
        txtQRSiswa = new javax.swing.JLabel();
        btnChildHasilScan1 = new javax.swing.JPanel();
        dotsHasilScan = new javax.swing.JLabel();
        txtHasilScan = new javax.swing.JLabel();
        btnSubRekapLaporanAbsensi1 = new javax.swing.JPanel();
        iconRekapLaporanAbs = new javax.swing.JLabel();
        txtRekapLaporanAbs = new javax.swing.JLabel();
        chevronRekaplaporanAbs = new javax.swing.JLabel();
        pnlChildRekapLaporanAbsensi = new javax.swing.JPanel();
        btnchildRekapAbsensi1 = new javax.swing.JPanel();
        dotsRekap = new javax.swing.JLabel();
        txtRekap = new javax.swing.JLabel();
        btnChildLaporanAbsensi1 = new javax.swing.JPanel();
        jLabel78 = new javax.swing.JLabel();
        jLabel79 = new javax.swing.JLabel();
        lblPPDB1 = new javax.swing.JLabel();
        btnDashboardPPDB1 = new javax.swing.JPanel();
        iconDashboarfPPDB = new javax.swing.JLabel();
        txtDashboardPPDB = new javax.swing.JLabel();
        btnDataPendaftar1 = new javax.swing.JPanel();
        iconDataPendaftar = new javax.swing.JLabel();
        txtDataPendaftar = new javax.swing.JLabel();
        btnPenempatan1 = new javax.swing.JPanel();
        iconPenempatanKelas = new javax.swing.JLabel();
        txtPenempatanKelas = new javax.swing.JLabel();
        btnKenaikan = new javax.swing.JPanel();
        iconKenaikan = new javax.swing.JLabel();
        txtKenaikan = new javax.swing.JLabel();
        btnSubRekapLaporanPPDB1 = new javax.swing.JPanel();
        iconRekapLaporanPPDB = new javax.swing.JLabel();
        txtRekapLaporanPPDB = new javax.swing.JLabel();
        jLabel88 = new javax.swing.JLabel();
        pnlChildRekapLaporanPPDB = new javax.swing.JPanel();
        btnchildRekapPPDB1 = new javax.swing.JPanel();
        dotsRekapPPDB = new javax.swing.JLabel();
        txtRekapPPDB = new javax.swing.JLabel();
        btnChildLaporanLaporan1 = new javax.swing.JPanel();
        dotsLaporanPPDB = new javax.swing.JLabel();
        txtLaporanPPDB = new javax.swing.JLabel();
        lblSistem1 = new javax.swing.JLabel();
        btnSubPengaturan1 = new javax.swing.JPanel();
        iconPengaturan = new javax.swing.JLabel();
        txtPengaturan = new javax.swing.JLabel();
        chevronPengaturan = new javax.swing.JLabel();
        pnlChildPengaturan = new javax.swing.JPanel();
        btnchildTahunAjaran = new javax.swing.JPanel();
        dotsTahunAjaran = new javax.swing.JLabel();
        txtTahunAjaran = new javax.swing.JLabel();
        btnchildJamAbsensi1 = new javax.swing.JPanel();
        dotsJamAbsensi = new javax.swing.JLabel();
        txtJamAbsensi = new javax.swing.JLabel();
        btnChildPPDB1 = new javax.swing.JPanel();
        dotsPPDB = new javax.swing.JLabel();
        txtPPDB = new javax.swing.JLabel();
        btnChildPengguna1 = new javax.swing.JPanel();
        dotsPengguna = new javax.swing.JLabel();
        txtPengguna = new javax.swing.JLabel();
        btnProfil1 = new javax.swing.JPanel();
        iconProfil = new javax.swing.JLabel();
        txtProfil = new javax.swing.JLabel();
        panelFooterSidebar = new javax.swing.JPanel();
        panelIsisfooter = new javax.swing.JPanel();
        jPanel7 = new javax.swing.JPanel();
        btnLogout = new javax.swing.JButton();
        jPanel8 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        lblRole = new javax.swing.JLabel();
        panelMain = new javax.swing.JPanel();
        panelMainHeader = new javax.swing.JPanel();
        pnlHeaderRight = new javax.swing.JPanel();
        lblDateTime = new javax.swing.JLabel();
        pnlProfile = new javax.swing.JPanel();
        pnlAvatar = new javax.swing.JPanel();
        lblAvatar = new javax.swing.JLabel();
        pnlProfileText = new javax.swing.JPanel();
        lblUserName = new javax.swing.JLabel();
        lblUserEmail = new javax.swing.JLabel();
        btnSidebar = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        pnlSearchBar = new javax.swing.JPanel();
        lblSearch = new javax.swing.JLabel();
        tField = new javax.swing.JTextField();
        panelContent = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new java.awt.CardLayout());

        mainPanel.setBackground(new java.awt.Color(255, 255, 255));
        mainPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        mainPanel.setPreferredSize(new java.awt.Dimension(1280, 720));
        mainPanel.setLayout(new java.awt.BorderLayout(16, 0));

        panelSidebar.setBackground(new java.awt.Color(20, 77, 50));
        panelSidebar.setForeground(new java.awt.Color(20, 77, 50));
        panelSidebar.setMinimumSize(new java.awt.Dimension(240, 668));
        panelSidebar.setPreferredSize(new java.awt.Dimension(240, 688));
        panelSidebar.setLayout(new java.awt.BorderLayout());

        panelHeaderSidebar.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 8, 24));
        panelHeaderSidebar.setMinimumSize(new java.awt.Dimension(240, 64));
        panelHeaderSidebar.setOpaque(false);
        panelHeaderSidebar.setPreferredSize(new java.awt.Dimension(240, 64));
        panelHeaderSidebar.setLayout(new java.awt.CardLayout());

        lblNamaSekolah.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 13)); // NOI18N
        lblNamaSekolah.setForeground(new java.awt.Color(255, 255, 255));
        lblNamaSekolah.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/siapV2Sidebar.png"))); // NOI18N
        lblNamaSekolah.setText("MTs Darul Ulum Kepel");
        lblNamaSekolah.setIconTextGap(8);
        panelHeaderSidebar.add(lblNamaSekolah, "dashboardAbsensi");

        panelSidebar.add(panelHeaderSidebar, java.awt.BorderLayout.PAGE_START);

        panelCenterSidebar.setMinimumSize(new java.awt.Dimension(240, 528));
        panelCenterSidebar.setOpaque(false);
        panelCenterSidebar.setPreferredSize(new java.awt.Dimension(240, 512));
        panelCenterSidebar.setLayout(new java.awt.BorderLayout());

        scrollBarr.setBackground(new java.awt.Color(20, 77, 50));
        scrollBarr.setBorder(null);
        scrollBarr.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollBarr.setMinimumSize(new java.awt.Dimension(240, 528));
        scrollBarr.setOpaque(false);
        scrollBarr.setPreferredSize(new java.awt.Dimension(240, 512));

        pnlNavigation.setBackground(new java.awt.Color(20, 77, 50));
        pnlNavigation.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 8, 0));
        pnlNavigation.setPreferredSize(new java.awt.Dimension(240, 840));
        pnlNavigation.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 0, 0));

        lblAbsensi.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 12)); // NOI18N
        lblAbsensi.setForeground(new java.awt.Color(255, 255, 255));
        lblAbsensi.setText("Absensi");
        lblAbsensi.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 24, 8, 24));
        lblAbsensi.setPreferredSize(new java.awt.Dimension(240, 32));
        pnlNavigation.add(lblAbsensi);

        btnDashboardAbsensi1.setBackground(new java.awt.Color(20, 77, 50));
        btnDashboardAbsensi1.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 0, 24));
        btnDashboardAbsensi1.setOpaque(false);
        btnDashboardAbsensi1.setPreferredSize(new java.awt.Dimension(240, 32));
        btnDashboardAbsensi1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnDashboardAbsensi1MouseClicked(evt);
            }
        });
        btnDashboardAbsensi1.setLayout(new java.awt.BorderLayout(16, 16));

        iconDashboardAbsensi.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/dashboardNonaktif.png"))); // NOI18N
        iconDashboardAbsensi.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        iconDashboardAbsensi.setIconTextGap(0);
        btnDashboardAbsensi1.add(iconDashboardAbsensi, java.awt.BorderLayout.LINE_START);

        txtDashboardAbsensi.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        txtDashboardAbsensi.setForeground(new java.awt.Color(199, 219, 209));
        txtDashboardAbsensi.setText("Dashboard Absensi");
        btnDashboardAbsensi1.add(txtDashboardAbsensi, java.awt.BorderLayout.CENTER);

        pnlNavigation.add(btnDashboardAbsensi1);

        btnSubDataMaster1.setBackground(new java.awt.Color(20, 77, 50));
        btnSubDataMaster1.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 0, 24));
        btnSubDataMaster1.setPreferredSize(new java.awt.Dimension(240, 32));
        btnSubDataMaster1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnSubDataMaster1MouseClicked(evt);
            }
        });
        btnSubDataMaster1.setLayout(new java.awt.BorderLayout(16, 16));

        iconDataMaster.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/dataMasterNonaktif.png"))); // NOI18N
        iconDataMaster.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        iconDataMaster.setIconTextGap(0);
        btnSubDataMaster1.add(iconDataMaster, java.awt.BorderLayout.LINE_START);

        txtDataMaster.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        txtDataMaster.setForeground(new java.awt.Color(199, 219, 209));
        txtDataMaster.setText("Data Master");
        btnSubDataMaster1.add(txtDataMaster, java.awt.BorderLayout.CENTER);

        chevronDataMaster.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        chevronDataMaster.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/IconChevronRight.png"))); // NOI18N
        chevronDataMaster.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnSubDataMaster1.add(chevronDataMaster, java.awt.BorderLayout.LINE_END);

        pnlNavigation.add(btnSubDataMaster1);

        pnlChildMaster.setOpaque(false);
        pnlChildMaster.setLayout(new java.awt.GridLayout(3, 0));

        btnChildSiswa1.setBackground(new java.awt.Color(20, 77, 50));
        btnChildSiswa1.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 0, 24));
        btnChildSiswa1.setPreferredSize(new java.awt.Dimension(240, 32));
        btnChildSiswa1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnChildSiswa1MouseClicked(evt);
            }
        });
        btnChildSiswa1.setLayout(new java.awt.BorderLayout(16, 16));

        dotsSiswa.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/dotsNonaktif.png"))); // NOI18N
        dotsSiswa.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        dotsSiswa.setIconTextGap(0);
        btnChildSiswa1.add(dotsSiswa, java.awt.BorderLayout.LINE_START);

        txtSiswa.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        txtSiswa.setForeground(new java.awt.Color(199, 219, 209));
        txtSiswa.setText("Siswa");
        btnChildSiswa1.add(txtSiswa, java.awt.BorderLayout.CENTER);

        pnlChildMaster.add(btnChildSiswa1);

        btnChildKelas1.setBackground(new java.awt.Color(20, 77, 50));
        btnChildKelas1.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 0, 24));
        btnChildKelas1.setPreferredSize(new java.awt.Dimension(240, 32));
        btnChildKelas1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnChildKelas1MouseClicked(evt);
            }
        });
        btnChildKelas1.setLayout(new java.awt.BorderLayout(16, 16));

        dotsKelas.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/dotsNonaktif.png"))); // NOI18N
        dotsKelas.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        dotsKelas.setIconTextGap(0);
        btnChildKelas1.add(dotsKelas, java.awt.BorderLayout.LINE_START);

        txtKelas.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        txtKelas.setForeground(new java.awt.Color(199, 219, 209));
        txtKelas.setText("Kelas");
        btnChildKelas1.add(txtKelas, java.awt.BorderLayout.CENTER);

        pnlChildMaster.add(btnChildKelas1);

        btnChildGuru1.setBackground(new java.awt.Color(20, 77, 50));
        btnChildGuru1.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 0, 24));
        btnChildGuru1.setPreferredSize(new java.awt.Dimension(240, 32));
        btnChildGuru1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnChildGuru1MouseClicked(evt);
            }
        });
        btnChildGuru1.setLayout(new java.awt.BorderLayout(16, 16));

        dotsGuru.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/dotsNonaktif.png"))); // NOI18N
        dotsGuru.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        dotsGuru.setIconTextGap(0);
        btnChildGuru1.add(dotsGuru, java.awt.BorderLayout.LINE_START);

        txtGuru.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        txtGuru.setForeground(new java.awt.Color(199, 219, 209));
        txtGuru.setText("Guru");
        btnChildGuru1.add(txtGuru, java.awt.BorderLayout.CENTER);

        pnlChildMaster.add(btnChildGuru1);

        pnlNavigation.add(pnlChildMaster);

        btnSubAbsensiQR1.setBackground(new java.awt.Color(20, 77, 50));
        btnSubAbsensiQR1.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 0, 24));
        btnSubAbsensiQR1.setPreferredSize(new java.awt.Dimension(240, 32));
        btnSubAbsensiQR1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnSubAbsensiQR1MouseClicked(evt);
            }
        });
        btnSubAbsensiQR1.setLayout(new java.awt.BorderLayout(16, 16));

        iconAbsensiQR.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/absensiQrNonaktif.png"))); // NOI18N
        iconAbsensiQR.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        iconAbsensiQR.setIconTextGap(0);
        btnSubAbsensiQR1.add(iconAbsensiQR, java.awt.BorderLayout.LINE_START);

        txtAbsensiQR.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        txtAbsensiQR.setForeground(new java.awt.Color(199, 219, 209));
        txtAbsensiQR.setText("Absensi QR");
        btnSubAbsensiQR1.add(txtAbsensiQR, java.awt.BorderLayout.CENTER);

        chevronAbsensiQR.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        chevronAbsensiQR.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/IconChevronRight.png"))); // NOI18N
        chevronAbsensiQR.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnSubAbsensiQR1.add(chevronAbsensiQR, java.awt.BorderLayout.LINE_END);

        pnlNavigation.add(btnSubAbsensiQR1);

        pnlChildAbsensiQR.setOpaque(false);
        pnlChildAbsensiQR.setLayout(new java.awt.GridLayout(4, 0));

        btnChildScanQR1.setBackground(new java.awt.Color(20, 77, 50));
        btnChildScanQR1.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 0, 24));
        btnChildScanQR1.setPreferredSize(new java.awt.Dimension(240, 32));
        btnChildScanQR1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnChildScanQR1MouseClicked(evt);
            }
        });
        btnChildScanQR1.setLayout(new java.awt.BorderLayout(16, 16));

        dotsScanQR.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/dotsNonaktif.png"))); // NOI18N
        dotsScanQR.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        dotsScanQR.setIconTextGap(0);
        btnChildScanQR1.add(dotsScanQR, java.awt.BorderLayout.LINE_START);

        txtScanQR.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        txtScanQR.setForeground(new java.awt.Color(199, 219, 209));
        txtScanQR.setText("Scan QR");
        btnChildScanQR1.add(txtScanQR, java.awt.BorderLayout.CENTER);

        pnlChildAbsensiQR.add(btnChildScanQR1);

        btnChildAbsensiManual.setBackground(new java.awt.Color(20, 77, 50));
        btnChildAbsensiManual.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 0, 24));
        btnChildAbsensiManual.setPreferredSize(new java.awt.Dimension(240, 32));
        btnChildAbsensiManual.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnChildAbsensiManualMouseClicked(evt);
            }
        });
        btnChildAbsensiManual.setLayout(new java.awt.BorderLayout(16, 16));

        dotsManual.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/dotsNonaktif.png"))); // NOI18N
        dotsManual.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        dotsManual.setIconTextGap(0);
        btnChildAbsensiManual.add(dotsManual, java.awt.BorderLayout.LINE_START);

        txtAbsensiManual.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        txtAbsensiManual.setForeground(new java.awt.Color(199, 219, 209));
        txtAbsensiManual.setText("Manual");
        btnChildAbsensiManual.add(txtAbsensiManual, java.awt.BorderLayout.CENTER);

        pnlChildAbsensiQR.add(btnChildAbsensiManual);

        btnChildQRSiswa1.setBackground(new java.awt.Color(20, 77, 50));
        btnChildQRSiswa1.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 0, 24));
        btnChildQRSiswa1.setPreferredSize(new java.awt.Dimension(240, 32));
        btnChildQRSiswa1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnChildQRSiswa1MouseClicked(evt);
            }
        });
        btnChildQRSiswa1.setLayout(new java.awt.BorderLayout(16, 16));

        dotsQRSiswa.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/dotsNonaktif.png"))); // NOI18N
        dotsQRSiswa.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        dotsQRSiswa.setIconTextGap(0);
        btnChildQRSiswa1.add(dotsQRSiswa, java.awt.BorderLayout.LINE_START);

        txtQRSiswa.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        txtQRSiswa.setForeground(new java.awt.Color(199, 219, 209));
        txtQRSiswa.setText("QR Siswa");
        btnChildQRSiswa1.add(txtQRSiswa, java.awt.BorderLayout.CENTER);

        pnlChildAbsensiQR.add(btnChildQRSiswa1);

        btnChildHasilScan1.setBackground(new java.awt.Color(20, 77, 50));
        btnChildHasilScan1.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 0, 24));
        btnChildHasilScan1.setPreferredSize(new java.awt.Dimension(240, 32));
        btnChildHasilScan1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnChildHasilScan1MouseClicked(evt);
            }
        });
        btnChildHasilScan1.setLayout(new java.awt.BorderLayout(16, 16));

        dotsHasilScan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/dotsNonaktif.png"))); // NOI18N
        dotsHasilScan.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        dotsHasilScan.setIconTextGap(0);
        btnChildHasilScan1.add(dotsHasilScan, java.awt.BorderLayout.LINE_START);

        txtHasilScan.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        txtHasilScan.setForeground(new java.awt.Color(199, 219, 209));
        txtHasilScan.setText("Hasil Scan");
        btnChildHasilScan1.add(txtHasilScan, java.awt.BorderLayout.CENTER);

        pnlChildAbsensiQR.add(btnChildHasilScan1);

        pnlNavigation.add(pnlChildAbsensiQR);

        btnSubRekapLaporanAbsensi1.setBackground(new java.awt.Color(20, 77, 50));
        btnSubRekapLaporanAbsensi1.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 0, 24));
        btnSubRekapLaporanAbsensi1.setPreferredSize(new java.awt.Dimension(240, 32));
        btnSubRekapLaporanAbsensi1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnSubRekapLaporanAbsensi1MouseClicked(evt);
            }
        });
        btnSubRekapLaporanAbsensi1.setLayout(new java.awt.BorderLayout(16, 16));

        iconRekapLaporanAbs.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        iconRekapLaporanAbs.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/rekapLaporanNonaktif.png"))); // NOI18N
        iconRekapLaporanAbs.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        iconRekapLaporanAbs.setIconTextGap(0);
        btnSubRekapLaporanAbsensi1.add(iconRekapLaporanAbs, java.awt.BorderLayout.LINE_START);

        txtRekapLaporanAbs.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        txtRekapLaporanAbs.setForeground(new java.awt.Color(199, 219, 209));
        txtRekapLaporanAbs.setText("Rekap & Laporan");
        btnSubRekapLaporanAbsensi1.add(txtRekapLaporanAbs, java.awt.BorderLayout.CENTER);

        chevronRekaplaporanAbs.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        chevronRekaplaporanAbs.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/IconChevronRight.png"))); // NOI18N
        chevronRekaplaporanAbs.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnSubRekapLaporanAbsensi1.add(chevronRekaplaporanAbs, java.awt.BorderLayout.LINE_END);

        pnlNavigation.add(btnSubRekapLaporanAbsensi1);

        pnlChildRekapLaporanAbsensi.setOpaque(false);
        pnlChildRekapLaporanAbsensi.setLayout(new java.awt.GridLayout(2, 0));

        btnchildRekapAbsensi1.setBackground(new java.awt.Color(20, 77, 50));
        btnchildRekapAbsensi1.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 0, 24));
        btnchildRekapAbsensi1.setPreferredSize(new java.awt.Dimension(240, 32));
        btnchildRekapAbsensi1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnchildRekapAbsensi1MouseClicked(evt);
            }
        });
        btnchildRekapAbsensi1.setLayout(new java.awt.BorderLayout(16, 16));

        dotsRekap.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/dotsNonaktif.png"))); // NOI18N
        dotsRekap.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        dotsRekap.setIconTextGap(0);
        btnchildRekapAbsensi1.add(dotsRekap, java.awt.BorderLayout.LINE_START);

        txtRekap.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        txtRekap.setForeground(new java.awt.Color(199, 219, 209));
        txtRekap.setText("Rekap");
        btnchildRekapAbsensi1.add(txtRekap, java.awt.BorderLayout.CENTER);

        pnlChildRekapLaporanAbsensi.add(btnchildRekapAbsensi1);

        btnChildLaporanAbsensi1.setBackground(new java.awt.Color(20, 77, 50));
        btnChildLaporanAbsensi1.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 0, 24));
        btnChildLaporanAbsensi1.setPreferredSize(new java.awt.Dimension(240, 32));
        btnChildLaporanAbsensi1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnChildLaporanAbsensi1MouseClicked(evt);
            }
        });
        btnChildLaporanAbsensi1.setLayout(new java.awt.BorderLayout(16, 16));

        jLabel78.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/dotsNonaktif.png"))); // NOI18N
        jLabel78.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jLabel78.setIconTextGap(0);
        btnChildLaporanAbsensi1.add(jLabel78, java.awt.BorderLayout.LINE_START);

        jLabel79.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        jLabel79.setForeground(new java.awt.Color(199, 219, 209));
        jLabel79.setText("Laporan");
        btnChildLaporanAbsensi1.add(jLabel79, java.awt.BorderLayout.CENTER);

        pnlChildRekapLaporanAbsensi.add(btnChildLaporanAbsensi1);

        pnlNavigation.add(pnlChildRekapLaporanAbsensi);

        lblPPDB1.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 12)); // NOI18N
        lblPPDB1.setForeground(new java.awt.Color(255, 255, 255));
        lblPPDB1.setText("PPDB");
        lblPPDB1.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 24, 8, 24));
        lblPPDB1.setPreferredSize(new java.awt.Dimension(240, 32));
        pnlNavigation.add(lblPPDB1);

        btnDashboardPPDB1.setBackground(new java.awt.Color(20, 77, 50));
        btnDashboardPPDB1.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 0, 24));
        btnDashboardPPDB1.setOpaque(false);
        btnDashboardPPDB1.setPreferredSize(new java.awt.Dimension(240, 32));
        btnDashboardPPDB1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnDashboardPPDB1MouseClicked(evt);
            }
        });
        btnDashboardPPDB1.setLayout(new java.awt.BorderLayout(16, 16));

        iconDashboarfPPDB.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/dashboardNonaktif.png"))); // NOI18N
        iconDashboarfPPDB.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        iconDashboarfPPDB.setIconTextGap(0);
        btnDashboardPPDB1.add(iconDashboarfPPDB, java.awt.BorderLayout.LINE_START);

        txtDashboardPPDB.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        txtDashboardPPDB.setForeground(new java.awt.Color(199, 219, 209));
        txtDashboardPPDB.setText("Dashboard PPDB");
        btnDashboardPPDB1.add(txtDashboardPPDB, java.awt.BorderLayout.CENTER);

        pnlNavigation.add(btnDashboardPPDB1);

        btnDataPendaftar1.setBackground(new java.awt.Color(20, 77, 50));
        btnDataPendaftar1.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 0, 24));
        btnDataPendaftar1.setOpaque(false);
        btnDataPendaftar1.setPreferredSize(new java.awt.Dimension(240, 32));
        btnDataPendaftar1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnDataPendaftar1MouseClicked(evt);
            }
        });
        btnDataPendaftar1.setLayout(new java.awt.BorderLayout(16, 16));

        iconDataPendaftar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/dataPendaftarNonaktif.png"))); // NOI18N
        iconDataPendaftar.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        iconDataPendaftar.setIconTextGap(0);
        btnDataPendaftar1.add(iconDataPendaftar, java.awt.BorderLayout.LINE_START);

        txtDataPendaftar.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        txtDataPendaftar.setForeground(new java.awt.Color(199, 219, 209));
        txtDataPendaftar.setText("Data Pendaftar");
        btnDataPendaftar1.add(txtDataPendaftar, java.awt.BorderLayout.CENTER);

        pnlNavigation.add(btnDataPendaftar1);

        btnPenempatan1.setBackground(new java.awt.Color(20, 77, 50));
        btnPenempatan1.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 0, 24));
        btnPenempatan1.setOpaque(false);
        btnPenempatan1.setPreferredSize(new java.awt.Dimension(240, 32));
        btnPenempatan1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnPenempatan1MouseClicked(evt);
            }
        });
        btnPenempatan1.setLayout(new java.awt.BorderLayout(16, 16));

        iconPenempatanKelas.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        iconPenempatanKelas.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/penempatanKelasNonaktif.png"))); // NOI18N
        iconPenempatanKelas.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        iconPenempatanKelas.setIconTextGap(0);
        btnPenempatan1.add(iconPenempatanKelas, java.awt.BorderLayout.LINE_START);

        txtPenempatanKelas.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        txtPenempatanKelas.setForeground(new java.awt.Color(199, 219, 209));
        txtPenempatanKelas.setText("Penempatan Kelas 7");
        btnPenempatan1.add(txtPenempatanKelas, java.awt.BorderLayout.CENTER);

        pnlNavigation.add(btnPenempatan1);

        btnKenaikan.setBackground(new java.awt.Color(20, 77, 50));
        btnKenaikan.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 0, 24));
        btnKenaikan.setOpaque(false);
        btnKenaikan.setPreferredSize(new java.awt.Dimension(240, 32));
        btnKenaikan.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnKenaikanMouseClicked(evt);
            }
        });
        btnKenaikan.setLayout(new java.awt.BorderLayout(16, 16));

        iconKenaikan.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        iconKenaikan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/penempatanKelasNonaktif.png"))); // NOI18N
        iconKenaikan.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        iconKenaikan.setIconTextGap(0);
        btnKenaikan.add(iconKenaikan, java.awt.BorderLayout.LINE_START);

        txtKenaikan.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        txtKenaikan.setForeground(new java.awt.Color(199, 219, 209));
        txtKenaikan.setText("Kenaikan Kelas");
        btnKenaikan.add(txtKenaikan, java.awt.BorderLayout.CENTER);

        pnlNavigation.add(btnKenaikan);

        btnSubRekapLaporanPPDB1.setBackground(new java.awt.Color(20, 77, 50));
        btnSubRekapLaporanPPDB1.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 0, 24));
        btnSubRekapLaporanPPDB1.setPreferredSize(new java.awt.Dimension(240, 32));
        btnSubRekapLaporanPPDB1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnSubRekapLaporanPPDB1MouseClicked(evt);
            }
        });
        btnSubRekapLaporanPPDB1.setLayout(new java.awt.BorderLayout(16, 16));

        iconRekapLaporanPPDB.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        iconRekapLaporanPPDB.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/rekapLaporanNonaktif.png"))); // NOI18N
        iconRekapLaporanPPDB.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        iconRekapLaporanPPDB.setIconTextGap(0);
        btnSubRekapLaporanPPDB1.add(iconRekapLaporanPPDB, java.awt.BorderLayout.LINE_START);

        txtRekapLaporanPPDB.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        txtRekapLaporanPPDB.setForeground(new java.awt.Color(199, 219, 209));
        txtRekapLaporanPPDB.setText("Rekap & Laporan");
        btnSubRekapLaporanPPDB1.add(txtRekapLaporanPPDB, java.awt.BorderLayout.CENTER);

        jLabel88.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel88.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/IconChevronRight.png"))); // NOI18N
        jLabel88.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnSubRekapLaporanPPDB1.add(jLabel88, java.awt.BorderLayout.LINE_END);

        pnlNavigation.add(btnSubRekapLaporanPPDB1);

        pnlChildRekapLaporanPPDB.setOpaque(false);
        pnlChildRekapLaporanPPDB.setLayout(new java.awt.GridLayout(2, 0));

        btnchildRekapPPDB1.setBackground(new java.awt.Color(20, 77, 50));
        btnchildRekapPPDB1.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 0, 24));
        btnchildRekapPPDB1.setPreferredSize(new java.awt.Dimension(240, 32));
        btnchildRekapPPDB1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnchildRekapPPDB1MouseClicked(evt);
            }
        });
        btnchildRekapPPDB1.setLayout(new java.awt.BorderLayout(16, 16));

        dotsRekapPPDB.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/dotsNonaktif.png"))); // NOI18N
        dotsRekapPPDB.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        dotsRekapPPDB.setIconTextGap(0);
        btnchildRekapPPDB1.add(dotsRekapPPDB, java.awt.BorderLayout.LINE_START);

        txtRekapPPDB.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        txtRekapPPDB.setForeground(new java.awt.Color(199, 219, 209));
        txtRekapPPDB.setText("Rekap");
        btnchildRekapPPDB1.add(txtRekapPPDB, java.awt.BorderLayout.CENTER);

        pnlChildRekapLaporanPPDB.add(btnchildRekapPPDB1);

        btnChildLaporanLaporan1.setBackground(new java.awt.Color(20, 77, 50));
        btnChildLaporanLaporan1.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 0, 24));
        btnChildLaporanLaporan1.setPreferredSize(new java.awt.Dimension(240, 32));
        btnChildLaporanLaporan1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnChildLaporanLaporan1MouseClicked(evt);
            }
        });
        btnChildLaporanLaporan1.setLayout(new java.awt.BorderLayout(16, 16));

        dotsLaporanPPDB.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/dotsNonaktif.png"))); // NOI18N
        dotsLaporanPPDB.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        dotsLaporanPPDB.setIconTextGap(0);
        btnChildLaporanLaporan1.add(dotsLaporanPPDB, java.awt.BorderLayout.LINE_START);

        txtLaporanPPDB.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        txtLaporanPPDB.setForeground(new java.awt.Color(199, 219, 209));
        txtLaporanPPDB.setText("Laporan");
        btnChildLaporanLaporan1.add(txtLaporanPPDB, java.awt.BorderLayout.CENTER);

        pnlChildRekapLaporanPPDB.add(btnChildLaporanLaporan1);

        pnlNavigation.add(pnlChildRekapLaporanPPDB);

        lblSistem1.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 12)); // NOI18N
        lblSistem1.setForeground(new java.awt.Color(255, 255, 255));
        lblSistem1.setText("Sistem");
        lblSistem1.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 24, 8, 24));
        lblSistem1.setPreferredSize(new java.awt.Dimension(240, 32));
        pnlNavigation.add(lblSistem1);

        btnSubPengaturan1.setBackground(new java.awt.Color(20, 77, 50));
        btnSubPengaturan1.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 0, 24));
        btnSubPengaturan1.setPreferredSize(new java.awt.Dimension(240, 32));
        btnSubPengaturan1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnSubPengaturan1MouseClicked(evt);
            }
        });
        btnSubPengaturan1.setLayout(new java.awt.BorderLayout(16, 16));

        iconPengaturan.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        iconPengaturan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/pengaturanNonaktif.png"))); // NOI18N
        iconPengaturan.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        iconPengaturan.setIconTextGap(0);
        btnSubPengaturan1.add(iconPengaturan, java.awt.BorderLayout.LINE_START);

        txtPengaturan.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        txtPengaturan.setForeground(new java.awt.Color(199, 219, 209));
        txtPengaturan.setText("Pengaturan");
        btnSubPengaturan1.add(txtPengaturan, java.awt.BorderLayout.CENTER);

        chevronPengaturan.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        chevronPengaturan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/IconChevronRight.png"))); // NOI18N
        chevronPengaturan.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnSubPengaturan1.add(chevronPengaturan, java.awt.BorderLayout.LINE_END);

        pnlNavigation.add(btnSubPengaturan1);

        pnlChildPengaturan.setOpaque(false);
        pnlChildPengaturan.setLayout(new java.awt.GridLayout(4, 0));

        btnchildTahunAjaran.setBackground(new java.awt.Color(20, 77, 50));
        btnchildTahunAjaran.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 0, 24));
        btnchildTahunAjaran.setPreferredSize(new java.awt.Dimension(240, 32));
        btnchildTahunAjaran.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnchildTahunAjaranMouseClicked(evt);
            }
        });
        btnchildTahunAjaran.setLayout(new java.awt.BorderLayout(16, 16));

        dotsTahunAjaran.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/dotsNonaktif.png"))); // NOI18N
        dotsTahunAjaran.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        dotsTahunAjaran.setIconTextGap(0);
        btnchildTahunAjaran.add(dotsTahunAjaran, java.awt.BorderLayout.LINE_START);

        txtTahunAjaran.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        txtTahunAjaran.setForeground(new java.awt.Color(199, 219, 209));
        txtTahunAjaran.setText("Tahun Ajaran");
        btnchildTahunAjaran.add(txtTahunAjaran, java.awt.BorderLayout.CENTER);

        pnlChildPengaturan.add(btnchildTahunAjaran);

        btnchildJamAbsensi1.setBackground(new java.awt.Color(20, 77, 50));
        btnchildJamAbsensi1.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 0, 24));
        btnchildJamAbsensi1.setPreferredSize(new java.awt.Dimension(240, 32));
        btnchildJamAbsensi1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnchildJamAbsensi1MouseClicked(evt);
            }
        });
        btnchildJamAbsensi1.setLayout(new java.awt.BorderLayout(16, 16));

        dotsJamAbsensi.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/dotsNonaktif.png"))); // NOI18N
        dotsJamAbsensi.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        dotsJamAbsensi.setIconTextGap(0);
        btnchildJamAbsensi1.add(dotsJamAbsensi, java.awt.BorderLayout.LINE_START);

        txtJamAbsensi.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        txtJamAbsensi.setForeground(new java.awt.Color(199, 219, 209));
        txtJamAbsensi.setText("Jam Absensi");
        btnchildJamAbsensi1.add(txtJamAbsensi, java.awt.BorderLayout.CENTER);

        pnlChildPengaturan.add(btnchildJamAbsensi1);

        btnChildPPDB1.setBackground(new java.awt.Color(20, 77, 50));
        btnChildPPDB1.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 0, 24));
        btnChildPPDB1.setPreferredSize(new java.awt.Dimension(240, 32));
        btnChildPPDB1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnChildPPDB1MouseClicked(evt);
            }
        });
        btnChildPPDB1.setLayout(new java.awt.BorderLayout(16, 16));

        dotsPPDB.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/dotsNonaktif.png"))); // NOI18N
        dotsPPDB.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        dotsPPDB.setIconTextGap(0);
        btnChildPPDB1.add(dotsPPDB, java.awt.BorderLayout.LINE_START);

        txtPPDB.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        txtPPDB.setForeground(new java.awt.Color(199, 219, 209));
        txtPPDB.setText("PPDB");
        btnChildPPDB1.add(txtPPDB, java.awt.BorderLayout.CENTER);

        pnlChildPengaturan.add(btnChildPPDB1);

        btnChildPengguna1.setBackground(new java.awt.Color(20, 77, 50));
        btnChildPengguna1.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 0, 24));
        btnChildPengguna1.setPreferredSize(new java.awt.Dimension(240, 32));
        btnChildPengguna1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnChildPengguna1MouseClicked(evt);
            }
        });
        btnChildPengguna1.setLayout(new java.awt.BorderLayout(16, 16));

        dotsPengguna.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/dotsNonaktif.png"))); // NOI18N
        dotsPengguna.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        dotsPengguna.setIconTextGap(0);
        btnChildPengguna1.add(dotsPengguna, java.awt.BorderLayout.LINE_START);

        txtPengguna.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        txtPengguna.setForeground(new java.awt.Color(199, 219, 209));
        txtPengguna.setText("Pengguna");
        btnChildPengguna1.add(txtPengguna, java.awt.BorderLayout.CENTER);

        pnlChildPengaturan.add(btnChildPengguna1);

        pnlNavigation.add(pnlChildPengaturan);

        btnProfil1.setBackground(new java.awt.Color(20, 77, 50));
        btnProfil1.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 0, 24));
        btnProfil1.setOpaque(false);
        btnProfil1.setPreferredSize(new java.awt.Dimension(240, 32));
        btnProfil1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnProfil1MouseClicked(evt);
            }
        });
        btnProfil1.setLayout(new java.awt.BorderLayout(16, 16));

        iconProfil.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        iconProfil.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/profilNonaktif.png"))); // NOI18N
        iconProfil.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        iconProfil.setIconTextGap(0);
        btnProfil1.add(iconProfil, java.awt.BorderLayout.LINE_START);

        txtProfil.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        txtProfil.setForeground(new java.awt.Color(199, 219, 209));
        txtProfil.setText("Profil");
        btnProfil1.add(txtProfil, java.awt.BorderLayout.CENTER);

        pnlNavigation.add(btnProfil1);

        scrollBarr.setViewportView(pnlNavigation);

        panelCenterSidebar.add(scrollBarr, java.awt.BorderLayout.CENTER);

        panelSidebar.add(panelCenterSidebar, java.awt.BorderLayout.CENTER);

        panelFooterSidebar.setBackground(new java.awt.Color(20, 77, 50));
        panelFooterSidebar.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 16, 16, 16));
        panelFooterSidebar.setMinimumSize(new java.awt.Dimension(240, 96));
        panelFooterSidebar.setOpaque(false);
        panelFooterSidebar.setPreferredSize(new java.awt.Dimension(240, 96));
        panelFooterSidebar.setLayout(new java.awt.CardLayout());

        panelIsisfooter.setBackground(new java.awt.Color(42, 90, 67));
        panelIsisfooter.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        panelIsisfooter.setOpaque(false);
        panelIsisfooter.setLayout(new java.awt.BorderLayout(8, 8));

        jPanel7.setOpaque(false);
        jPanel7.setPreferredSize(new java.awt.Dimension(82, 40));

        btnLogout.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnLogout.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/logout.png"))); // NOI18N
        btnLogout.setText("Keluar");
        btnLogout.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnLogout.setMargin(new java.awt.Insets(0, 8, 0, 8));
        btnLogout.setPreferredSize(new java.awt.Dimension(82, 40));
        btnLogout.addActionListener(this::btnLogoutActionPerformed);

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel7Layout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addComponent(btnLogout, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(btnLogout, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        panelIsisfooter.add(jPanel7, java.awt.BorderLayout.LINE_END);

        jPanel8.setOpaque(false);
        jPanel8.setLayout(new java.awt.BorderLayout());

        jLabel2.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 11)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Masuk Sebagai");
        jPanel8.add(jLabel2, java.awt.BorderLayout.PAGE_START);

        lblRole.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        lblRole.setForeground(new java.awt.Color(255, 255, 255));
        lblRole.setText("Operator");
        jPanel8.add(lblRole, java.awt.BorderLayout.CENTER);

        panelIsisfooter.add(jPanel8, java.awt.BorderLayout.CENTER);

        panelFooterSidebar.add(panelIsisfooter, "card2");

        panelSidebar.add(panelFooterSidebar, java.awt.BorderLayout.PAGE_END);

        mainPanel.add(panelSidebar, java.awt.BorderLayout.LINE_START);

        panelMain.setOpaque(false);
        panelMain.setLayout(new java.awt.BorderLayout(16, 16));

        panelMainHeader.setBackground(new java.awt.Color(246, 247, 245));
        panelMainHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 16, 8, 16));
        panelMainHeader.setPreferredSize(new java.awt.Dimension(992, 56));
        panelMainHeader.setLayout(new java.awt.BorderLayout(8, 8));

        pnlHeaderRight.setOpaque(false);
        pnlHeaderRight.setPreferredSize(new java.awt.Dimension(488, 40));
        pnlHeaderRight.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 16, 0));

        lblDateTime.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        lblDateTime.setForeground(new java.awt.Color(102, 112, 107));
        lblDateTime.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblDateTime.setText("Minggu, 18 Okt 2026 · 16.58 WIB");
        lblDateTime.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        lblDateTime.setPreferredSize(new java.awt.Dimension(222, 24));
        pnlHeaderRight.add(lblDateTime);

        pnlProfile.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 8, 0, 0));
        pnlProfile.setOpaque(false);
        pnlProfile.setPreferredSize(new java.awt.Dimension(218, 40));
        pnlProfile.setLayout(new java.awt.BorderLayout(8, 0));

        pnlAvatar.setBackground(new java.awt.Color(245, 201, 168));
        pnlAvatar.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        pnlAvatar.setMaximumSize(new java.awt.Dimension(40, 40));
        pnlAvatar.setMinimumSize(new java.awt.Dimension(40, 40));
        pnlAvatar.setPreferredSize(new java.awt.Dimension(40, 40));
        pnlAvatar.setLayout(new java.awt.BorderLayout());

        lblAvatar.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        lblAvatar.setForeground(new java.awt.Color(13, 59, 38));
        lblAvatar.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblAvatar.setText("FA");
        lblAvatar.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        lblAvatar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        pnlAvatar.add(lblAvatar, java.awt.BorderLayout.CENTER);

        pnlProfile.add(pnlAvatar, java.awt.BorderLayout.LINE_START);

        pnlProfileText.setOpaque(false);
        pnlProfileText.setPreferredSize(new java.awt.Dimension(158, 40));
        pnlProfileText.setLayout(new java.awt.GridLayout(2, 1));

        lblUserName.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 14)); // NOI18N
        lblUserName.setForeground(new java.awt.Color(22, 32, 27));
        lblUserName.setText("Fajar Anhari");
        lblUserName.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM);
        lblUserName.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        pnlProfileText.add(lblUserName);

        lblUserEmail.setForeground(new java.awt.Color(102, 112, 107));
        lblUserEmail.setText("operator@darululum.sch.id");
        lblUserEmail.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        lblUserEmail.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        pnlProfileText.add(lblUserEmail);

        pnlProfile.add(pnlProfileText, java.awt.BorderLayout.CENTER);

        pnlHeaderRight.add(pnlProfile);

        panelMainHeader.add(pnlHeaderRight, java.awt.BorderLayout.LINE_END);

        btnSidebar.setPreferredSize(new java.awt.Dimension(40, 7));
        btnSidebar.addActionListener(this::btnSidebarActionPerformed);
        panelMainHeader.add(btnSidebar, java.awt.BorderLayout.LINE_START);

        jPanel1.setOpaque(false);
        jPanel1.setLayout(new java.awt.BorderLayout());

        pnlSearchBar.setBackground(new java.awt.Color(255, 255, 255));
        pnlSearchBar.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 12, 0, 12));
        pnlSearchBar.setPreferredSize(new java.awt.Dimension(320, 40));
        pnlSearchBar.putClientProperty("FlatLaf.style", "arc:999");
        pnlSearchBar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                pnlSearchBarsearchMousePressed(evt);
            }
        });
        pnlSearchBar.setLayout(new java.awt.BorderLayout(8, 8));

        lblSearch.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/IconCari.png"))); // NOI18N
        lblSearch.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                lblSearchsearchMousePressed(evt);
            }
        });
        pnlSearchBar.add(lblSearch, java.awt.BorderLayout.LINE_START);

        tField.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tField.setForeground(new java.awt.Color(22, 32, 27));
        tField.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 8, 0, 8));
        tField.setCaretColor(new java.awt.Color(22, 32, 27));
        tField.setMargin(new java.awt.Insets(0, 16, 0, 0));
        tField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                tFieldsearchFocusChanged(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                tFieldsearchFocusChanged1(evt);
            }
        });
        pnlSearchBar.add(tField, java.awt.BorderLayout.CENTER);

        jPanel1.add(pnlSearchBar, java.awt.BorderLayout.LINE_START);

        panelMainHeader.add(jPanel1, java.awt.BorderLayout.CENTER);

        panelMain.add(panelMainHeader, java.awt.BorderLayout.PAGE_START);

        panelContent.setBackground(new java.awt.Color(246, 247, 245));
        panelContent.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        panelContent.setLayout(new java.awt.CardLayout());
        panelMain.add(panelContent, java.awt.BorderLayout.CENTER);

        mainPanel.add(panelMain, java.awt.BorderLayout.CENTER);

        getContentPane().add(mainPanel, "card2");

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        // tutup halaman utama lalu balik ke halaman login
        // Hamdan
        modelPengguna pengguna = new modelPengguna();
        pengguna.logout();
        
        LoginFrame login = new LoginFrame();
        login.setExtendedState(this.getExtendedState());
        login.setVisible(true);
        dispose(); 
    }//GEN-LAST:event_btnLogoutActionPerformed

    private void btnDashboardAbsensi1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnDashboardAbsensi1MouseClicked
        // TODO add your handling code here:
        sidebarController.setActiveMenu(btnDashboardAbsensi1);
        tampilkanPanel("dashboardAbsensi");
    }//GEN-LAST:event_btnDashboardAbsensi1MouseClicked

    private void btnSubDataMaster1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnSubDataMaster1MouseClicked
        // TODO add your handling code here:
        if (sidebarController.toggleSatuSubmenu(pnlChildMaster, chevronDataMaster,
                new javax.swing.JPanel[]{pnlChildMaster, pnlChildAbsensiQR, pnlChildRekapLaporanAbsensi, pnlChildRekapLaporanPPDB, pnlChildPengaturan},
                new javax.swing.JLabel[]{chevronDataMaster, chevronAbsensiQR, chevronRekaplaporanAbs, jLabel88, chevronPengaturan})) {
            sidebarController.setActiveMenu(btnChildSiswa1);
            tampilkanPanel("siswa");
        } else {
            sidebarController.setActiveMenu(btnSubDataMaster1);
        }
        aturTinggiIsiNavigasi();
    }//GEN-LAST:event_btnSubDataMaster1MouseClicked

    private void btnChildSiswa1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnChildSiswa1MouseClicked
        // TODO add your handling code here:
        sidebarController.setActiveMenu(btnChildSiswa1);
        tampilkanPanel("siswa");
    }//GEN-LAST:event_btnChildSiswa1MouseClicked

    private void btnChildKelas1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnChildKelas1MouseClicked
        // TODO add your handling code here:
        sidebarController.setActiveMenu(btnChildKelas1);
        tampilkanPanel("kelas");
    }//GEN-LAST:event_btnChildKelas1MouseClicked

    private void btnChildGuru1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnChildGuru1MouseClicked
        // TODO add your handling code here:
        sidebarController.setActiveMenu(btnChildGuru1);
        tampilkanPanel("guru");
    }//GEN-LAST:event_btnChildGuru1MouseClicked

    private void btnSubAbsensiQR1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnSubAbsensiQR1MouseClicked
        // TODO add your handling code here:
        if (sidebarController.toggleSatuSubmenu(pnlChildAbsensiQR, chevronAbsensiQR,
                new javax.swing.JPanel[]{pnlChildMaster, pnlChildAbsensiQR, pnlChildRekapLaporanAbsensi, pnlChildRekapLaporanPPDB, pnlChildPengaturan},
                new javax.swing.JLabel[]{chevronDataMaster, chevronAbsensiQR, chevronRekaplaporanAbs, jLabel88, chevronPengaturan})) {
            sidebarController.setActiveMenu(btnChildScanQR1);
            tampilkanPanel("scanQR");
        } else {
            sidebarController.setActiveMenu(btnSubAbsensiQR1);
        }
        aturTinggiIsiNavigasi();
    }//GEN-LAST:event_btnSubAbsensiQR1MouseClicked

    private void btnChildQRSiswa1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnChildQRSiswa1MouseClicked
        // TODO add your handling code here:
        sidebarController.setActiveMenu(btnChildQRSiswa1);
        tampilkanPanel("qrSiswa");
    }//GEN-LAST:event_btnChildQRSiswa1MouseClicked

    private void btnChildScanQR1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnChildScanQR1MouseClicked
        // TODO add your handling code here:
        sidebarController.setActiveMenu(btnChildScanQR1);
        tampilkanPanel("scanQR");
    }//GEN-LAST:event_btnChildScanQR1MouseClicked

    private void btnChildHasilScan1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnChildHasilScan1MouseClicked
        // TODO add your handling code here:
        sidebarController.setActiveMenu(btnChildHasilScan1);
        tampilkanPanel("hasilScan");
    }//GEN-LAST:event_btnChildHasilScan1MouseClicked

    private void btnSubRekapLaporanAbsensi1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnSubRekapLaporanAbsensi1MouseClicked
        // TODO add your handling code here:
        if (sidebarController.toggleSatuSubmenu(pnlChildRekapLaporanAbsensi, chevronRekaplaporanAbs,
                new javax.swing.JPanel[]{pnlChildMaster, pnlChildAbsensiQR, pnlChildRekapLaporanAbsensi, pnlChildRekapLaporanPPDB, pnlChildPengaturan},
                new javax.swing.JLabel[]{chevronDataMaster, chevronAbsensiQR, chevronRekaplaporanAbs, jLabel88, chevronPengaturan})) {
            sidebarController.setActiveMenu(btnchildRekapAbsensi1);
            tampilkanPanel("rekapAbsensi");
        } else {
            sidebarController.setActiveMenu(btnSubRekapLaporanAbsensi1);
        }
        aturTinggiIsiNavigasi();
    }//GEN-LAST:event_btnSubRekapLaporanAbsensi1MouseClicked

    private void btnchildRekapAbsensi1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnchildRekapAbsensi1MouseClicked
        // TODO add your handling code here:
        sidebarController.setActiveMenu(btnchildRekapAbsensi1);
        tampilkanPanel("rekapAbsensi");
    }//GEN-LAST:event_btnchildRekapAbsensi1MouseClicked

    private void btnChildLaporanAbsensi1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnChildLaporanAbsensi1MouseClicked
        // TODO add your handling code here:
        sidebarController.setActiveMenu(btnChildLaporanAbsensi1);
        tampilkanPanel("laporanAbsensi");
    }//GEN-LAST:event_btnChildLaporanAbsensi1MouseClicked

    private void btnDashboardPPDB1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnDashboardPPDB1MouseClicked
        // TODO add your handling code here:
        sidebarController.setActiveMenu(btnDashboardPPDB1);
        tampilkanPanel("dashboardPPDB");
    }//GEN-LAST:event_btnDashboardPPDB1MouseClicked

    private void btnDataPendaftar1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnDataPendaftar1MouseClicked
        // TODO add your handling code here:
        sidebarController.setActiveMenu(btnDataPendaftar1);
        tampilkanPanel("dataPendaftar");
    }//GEN-LAST:event_btnDataPendaftar1MouseClicked

    private void btnPenempatan1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnPenempatan1MouseClicked
        // TODO add your handling code here:
        sidebarController.setActiveMenu(btnPenempatan1);
        tampilkanPanel("penempatanKelas");
    }//GEN-LAST:event_btnPenempatan1MouseClicked

    private void btnSubRekapLaporanPPDB1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnSubRekapLaporanPPDB1MouseClicked
        // TODO add your handling code here:
        if (sidebarController.toggleSatuSubmenu(pnlChildRekapLaporanPPDB, jLabel88,
                new javax.swing.JPanel[]{pnlChildMaster, pnlChildAbsensiQR, pnlChildRekapLaporanAbsensi, pnlChildRekapLaporanPPDB, pnlChildPengaturan},
                new javax.swing.JLabel[]{chevronDataMaster, chevronAbsensiQR, chevronRekaplaporanAbs, jLabel88, chevronPengaturan})) {
            sidebarController.setActiveMenu(btnchildRekapPPDB1);
            tampilkanPanel("rekapPPDB");
        } else {
            sidebarController.setActiveMenu(btnSubRekapLaporanPPDB1);
        }
        aturTinggiIsiNavigasi();
    }//GEN-LAST:event_btnSubRekapLaporanPPDB1MouseClicked

    private void btnchildRekapPPDB1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnchildRekapPPDB1MouseClicked
        // TODO add your handling code here:
        sidebarController.setActiveMenu(btnchildRekapPPDB1);
        tampilkanPanel("rekapPPDB");
    }//GEN-LAST:event_btnchildRekapPPDB1MouseClicked

    private void btnChildLaporanLaporan1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnChildLaporanLaporan1MouseClicked
        // TODO add your handling code here:
        sidebarController.setActiveMenu(btnChildLaporanLaporan1);
        tampilkanPanel("laporanPPDB");
    }//GEN-LAST:event_btnChildLaporanLaporan1MouseClicked

    private void btnSubPengaturan1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnSubPengaturan1MouseClicked
        // TODO add your handling code here:
        if (sidebarController.toggleSatuSubmenu(pnlChildPengaturan, chevronPengaturan,
                new javax.swing.JPanel[]{pnlChildMaster, pnlChildAbsensiQR, pnlChildRekapLaporanAbsensi, pnlChildRekapLaporanPPDB, pnlChildPengaturan},
                new javax.swing.JLabel[]{chevronDataMaster, chevronAbsensiQR, chevronRekaplaporanAbs, jLabel88, chevronPengaturan})) {
            sidebarController.setActiveMenu(btnchildTahunAjaran);
            tampilkanPanel("pengaturanTahunAjaran");
        } else {
            sidebarController.setActiveMenu(btnSubPengaturan1);
        }
        aturTinggiIsiNavigasi();
    }//GEN-LAST:event_btnSubPengaturan1MouseClicked

    private void btnchildJamAbsensi1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnchildJamAbsensi1MouseClicked
        // TODO add your handling code here:
        sidebarController.setActiveMenu(btnchildJamAbsensi1);
        tampilkanPanel("pengaturanAbsensi");
    }//GEN-LAST:event_btnchildJamAbsensi1MouseClicked

    private void btnChildPPDB1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnChildPPDB1MouseClicked
        // TODO add your handling code here:
        sidebarController.setActiveMenu(btnChildPPDB1);
        tampilkanPanel("pengaturanPPDB");
    }//GEN-LAST:event_btnChildPPDB1MouseClicked

    private void btnChildPengguna1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnChildPengguna1MouseClicked
        // TODO add your handling code here:
        sidebarController.setActiveMenu(btnChildPengguna1);
        tampilkanPanel("pengguna");
    }//GEN-LAST:event_btnChildPengguna1MouseClicked

    private void lblAvatarMouseClicked(java.awt.event.MouseEvent evt) {
        sidebarController.setActiveMenu(btnProfil1);
        tampilkanPanel("profil");
    }

    private void btnProfil1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnProfil1MouseClicked
        // TODO add your handling code here:
        sidebarController.setActiveMenu(btnProfil1);
        tampilkanPanel("profil");
    }//GEN-LAST:event_btnProfil1MouseClicked

    private void btnKenaikanMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnKenaikanMouseClicked
        // TODO add your handling code here:
        sidebarController.setActiveMenu(btnKenaikan);
         tampilkanPanel("kenaikanKelas");
    }//GEN-LAST:event_btnKenaikanMouseClicked

    private void btnchildTahunAjaranMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnchildTahunAjaranMouseClicked
        // TODO add your handling code here:
        sidebarController.setActiveMenu(btnchildTahunAjaran);
        tampilkanPanel("pengaturanTahunAjaran");
    }//GEN-LAST:event_btnchildTahunAjaranMouseClicked

    private void btnChildAbsensiManualMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnChildAbsensiManualMouseClicked
        // TODO add your handling code here:
        sidebarController.setActiveMenu(btnChildAbsensiManual);
        tampilkanPanel("manual");
    }//GEN-LAST:event_btnChildAbsensiManualMouseClicked

    private void btnSidebarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSidebarActionPerformed
        geserSidebar();
    }//GEN-LAST:event_btnSidebarActionPerformed

    private void lblSearchsearchMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lblSearchsearchMousePressed
        // TODO add your handling code here:
    }//GEN-LAST:event_lblSearchsearchMousePressed

    private void tFieldsearchFocusChanged(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_tFieldsearchFocusChanged
        // TODO add your handling code here:
    }//GEN-LAST:event_tFieldsearchFocusChanged

    private void tFieldsearchFocusChanged1(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_tFieldsearchFocusChanged1
        // TODO add your handling code here:
    }//GEN-LAST:event_tFieldsearchFocusChanged1

    private void pnlSearchBarsearchMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_pnlSearchBarsearchMousePressed
        // TODO add your handling code here:
    }//GEN-LAST:event_pnlSearchBarsearchMousePressed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        // pakai tampilan FlatLaf lalu buka halaman utama
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
               System.setProperty("sun.java2d.uiScale", "1.25");

        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
            UiStyles.pasangDefaultInputStyle();
            UIManager.put("Component.focusColor", Color.decode("#337253"));
            UIManager.put("Component.accentColor", Color.decode("#337253"));
            UIManager.put("ComboBox.selectionBackground", Color.decode("#D9EEE1"));
            UIManager.put("ComboBox.selectionForeground", Color.decode("#16201B"));

            // Default style tabel dipakai bersama oleh seluruh frame.
            UIManager.put("Table.intercellSpacing", new java.awt.Dimension(1, 1));
            UIManager.put("Table.cellMargins", new java.awt.Insets(0, 16, 0, 16));
            UIManager.put("Table.showCellFocusIndicator", false);
            UIManager.put("Table.selectionBackground", Color.decode("#D9EEE1"));
            UIManager.put("Table.selectionInactiveBackground", Color.decode("#D9EEE1"));
            UIManager.put("Table.selectionForeground", Color.decode("#66706B"));
            UIManager.put("Table.selectionInactiveForeground", Color.decode("#66706B"));
            UIManager.put("Table.rowHeight", 41);
            UIManager.put("Table.background", Color.WHITE);
            UIManager.put("Table.foreground", Color.decode("#66706B"));
            UIManager.put("Table.scrollPaneBorder",
                    javax.swing.BorderFactory.createEmptyBorder());

            UIManager.put("TableHeader.height", 32);
            UIManager.put("TableHeader.background", Color.decode("#F6F7F5"));
            UIManager.put("TableHeader.foreground", Color.decode("#66706B"));
            UIManager.put("TableHeader.hoverBackground", Color.decode("#F6F7F5"));
            UIManager.put("TableHeader.hoverForeground", Color.decode("#66706B"));
            UIManager.put("TableHeader.pressedBackground", Color.decode("#F6F7F5"));
            UIManager.put("TableHeader.pressedForeground", Color.decode("#66706B"));
            UIManager.put("TableHeader.separatorColor", Color.decode("#F6F7F5"));
            UIManager.put("TableHeader.bottomSeparatorColor", Color.decode("#ECEDEB"));
            UIManager.put("TableHeader.cellMargins", new java.awt.Insets(0, 16, 0, 16));
            String[] fonts = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment()
                    .getAvailableFontFamilyNames();
            boolean hasHeaderFont = java.util.Arrays.asList(fonts)
                    .contains("Plus Jakarta Sans SemiBold");
            UIManager.put("TableHeader.font", hasHeaderFont
                    ? new java.awt.Font("Plus Jakarta Sans SemiBold", java.awt.Font.PLAIN, 12)
                    : UIManager.getFont("TableHeader.font").deriveFont(java.awt.Font.BOLD, 12f));
        } catch (UnsupportedLookAndFeelException e) {
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new MainFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel btnChildAbsensiManual;
    private javax.swing.JPanel btnChildGuru1;
    private javax.swing.JPanel btnChildHasilScan1;
    private javax.swing.JPanel btnChildKelas1;
    private javax.swing.JPanel btnChildLaporanAbsensi1;
    private javax.swing.JPanel btnChildLaporanLaporan1;
    private javax.swing.JPanel btnChildPPDB1;
    private javax.swing.JPanel btnChildPengguna1;
    private javax.swing.JPanel btnChildQRSiswa1;
    private javax.swing.JPanel btnChildScanQR1;
    private javax.swing.JPanel btnChildSiswa1;
    private javax.swing.JPanel btnDashboardAbsensi1;
    private javax.swing.JPanel btnDashboardPPDB1;
    private javax.swing.JPanel btnDataPendaftar1;
    private javax.swing.JPanel btnKenaikan;
    private javax.swing.JButton btnLogout;
    private javax.swing.JPanel btnPenempatan1;
    private javax.swing.JPanel btnProfil1;
    private javax.swing.JButton btnSidebar;
    private javax.swing.JPanel btnSubAbsensiQR1;
    private javax.swing.JPanel btnSubDataMaster1;
    private javax.swing.JPanel btnSubPengaturan1;
    private javax.swing.JPanel btnSubRekapLaporanAbsensi1;
    private javax.swing.JPanel btnSubRekapLaporanPPDB1;
    private javax.swing.JPanel btnchildJamAbsensi1;
    private javax.swing.JPanel btnchildRekapAbsensi1;
    private javax.swing.JPanel btnchildRekapPPDB1;
    private javax.swing.JPanel btnchildTahunAjaran;
    private javax.swing.JLabel chevronAbsensiQR;
    private javax.swing.JLabel chevronDataMaster;
    private javax.swing.JLabel chevronPengaturan;
    private javax.swing.JLabel chevronRekaplaporanAbs;
    private javax.swing.JLabel dotsGuru;
    private javax.swing.JLabel dotsHasilScan;
    private javax.swing.JLabel dotsJamAbsensi;
    private javax.swing.JLabel dotsKelas;
    private javax.swing.JLabel dotsLaporanPPDB;
    private javax.swing.JLabel dotsManual;
    private javax.swing.JLabel dotsPPDB;
    private javax.swing.JLabel dotsPengguna;
    private javax.swing.JLabel dotsQRSiswa;
    private javax.swing.JLabel dotsRekap;
    private javax.swing.JLabel dotsRekapPPDB;
    private javax.swing.JLabel dotsScanQR;
    private javax.swing.JLabel dotsSiswa;
    private javax.swing.JLabel dotsTahunAjaran;
    private javax.swing.JLabel iconAbsensiQR;
    private javax.swing.JLabel iconDashboardAbsensi;
    private javax.swing.JLabel iconDashboarfPPDB;
    private javax.swing.JLabel iconDataMaster;
    private javax.swing.JLabel iconDataPendaftar;
    private javax.swing.JLabel iconKenaikan;
    private javax.swing.JLabel iconPenempatanKelas;
    private javax.swing.JLabel iconPengaturan;
    private javax.swing.JLabel iconProfil;
    private javax.swing.JLabel iconRekapLaporanAbs;
    private javax.swing.JLabel iconRekapLaporanPPDB;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel78;
    private javax.swing.JLabel jLabel79;
    private javax.swing.JLabel jLabel88;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JLabel lblAbsensi;
    private javax.swing.JLabel lblAvatar;
    private javax.swing.JLabel lblDateTime;
    private javax.swing.JLabel lblNamaSekolah;
    private javax.swing.JLabel lblPPDB1;
    private javax.swing.JLabel lblRole;
    private javax.swing.JLabel lblSearch;
    private javax.swing.JLabel lblSistem1;
    private javax.swing.JLabel lblUserEmail;
    private javax.swing.JLabel lblUserName;
    private javax.swing.JPanel mainPanel;
    private javax.swing.JPanel panelCenterSidebar;
    private javax.swing.JPanel panelContent;
    private javax.swing.JPanel panelFooterSidebar;
    private javax.swing.JPanel panelHeaderSidebar;
    private javax.swing.JPanel panelIsisfooter;
    private javax.swing.JPanel panelMain;
    private javax.swing.JPanel panelMainHeader;
    private javax.swing.JPanel panelSidebar;
    private javax.swing.JPanel pnlAvatar;
    private javax.swing.JPanel pnlChildAbsensiQR;
    private javax.swing.JPanel pnlChildMaster;
    private javax.swing.JPanel pnlChildPengaturan;
    private javax.swing.JPanel pnlChildRekapLaporanAbsensi;
    private javax.swing.JPanel pnlChildRekapLaporanPPDB;
    private javax.swing.JPanel pnlHeaderRight;
    private javax.swing.JPanel pnlNavigation;
    private javax.swing.JPanel pnlProfile;
    private javax.swing.JPanel pnlProfileText;
    private javax.swing.JPanel pnlSearchBar;
    private javax.swing.JScrollPane scrollBarr;
    private javax.swing.JTextField tField;
    private javax.swing.JLabel txtAbsensiManual;
    private javax.swing.JLabel txtAbsensiQR;
    private javax.swing.JLabel txtDashboardAbsensi;
    private javax.swing.JLabel txtDashboardPPDB;
    private javax.swing.JLabel txtDataMaster;
    private javax.swing.JLabel txtDataPendaftar;
    private javax.swing.JLabel txtGuru;
    private javax.swing.JLabel txtHasilScan;
    private javax.swing.JLabel txtJamAbsensi;
    private javax.swing.JLabel txtKelas;
    private javax.swing.JLabel txtKenaikan;
    private javax.swing.JLabel txtLaporanPPDB;
    private javax.swing.JLabel txtPPDB;
    private javax.swing.JLabel txtPenempatanKelas;
    private javax.swing.JLabel txtPengaturan;
    private javax.swing.JLabel txtPengguna;
    private javax.swing.JLabel txtProfil;
    private javax.swing.JLabel txtQRSiswa;
    private javax.swing.JLabel txtRekap;
    private javax.swing.JLabel txtRekapLaporanAbs;
    private javax.swing.JLabel txtRekapLaporanPPDB;
    private javax.swing.JLabel txtRekapPPDB;
    private javax.swing.JLabel txtScanQR;
    private javax.swing.JLabel txtSiswa;
    private javax.swing.JLabel txtTahunAjaran;
    // End of variables declaration//GEN-END:variables
}
