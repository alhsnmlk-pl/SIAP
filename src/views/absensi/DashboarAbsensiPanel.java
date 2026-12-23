/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package views.absensi;


import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import models.modelAturanAbsensi;
import models.modelDashboardAbsensi;
import models.session;
import views.component.PanelGradient;
import views.component.RecentComponent;
import views.component.cardKehadiranPerKelas;
import views.util.UiStyles;

/**
 *
 * @author Al
 */
public class DashboarAbsensiPanel extends javax.swing.JPanel implements views.util.PanelRefreshable {

    private List<modelDashboardAbsensi> daftarKehadiranPerKelas = new ArrayList<>();
    private List<modelDashboardAbsensi> daftarKehadiranMingguan = new ArrayList<>();
    private List<modelDashboardAbsensi> daftarLogAbsensi = new ArrayList<>();
    private modelDashboardAbsensi ringkasanDashboard = new modelDashboardAbsensi();
    private modelAturanAbsensi aturanDashboard;
    private javax.swing.SwingWorker<DataDashboard, Void> pemuatDashboard;
    private long nomorPermintaanDashboard;
    private boolean pemuatanTertunda;

    private static class DataDashboard {
        modelDashboardAbsensi ringkasan;
        modelAturanAbsensi aturan;
        List<modelDashboardAbsensi> mingguan;
        List<modelDashboardAbsensi> log;
        List<modelDashboardAbsensi> perKelas;
    }

    /**
     * Creates new form DashboarAbsensiPanel
     */
    public DashboarAbsensiPanel() {
        initComponents();
        // gunakan satu jarak antarkartu dari layout induk
        jPanel2.setBorder(null);
        views.util.DashboardLayout.lepasScroll(this, scrolldashab);
        views.util.DashboardLayout.bagi(jPanel1, jPanel2, jPanel8, false, 0.22, 16);
        views.util.DashboardLayout.bagi(jPanel8, pnlBarisAtas, jPanel35, false, 0.58, 16);
        views.util.DashboardLayout.bagi(pnlBarisAtas, jPanel13, jPanel14, true, 0.67, 16);
        views.util.DashboardLayout.bagi(pnlBarisBawah, jPanel15, jPanel16, true, 0.413, 16);
        views.util.DashboardLayout.rentangkanBar(jPanel21);
        views.util.DashboardLayout.rentangkanBar(jPanel22);
        views.util.DashboardLayout.rentangkanBar(jPanel23);
        views.util.DashboardLayout.rentangkanBar(jPanel24);
        views.util.DashboardLayout.rentangkanBar(jPanel25);
        views.util.DashboardLayout.rentangkanBar(jPanel26);
        UiStyles.setSvgIcon(btnMulaiScan, "IconScan.svg");
        UiStyles.setSvgIcon(jLabel1, "IconStudents.svg");
        UiStyles.setSvgIcon(jLabel4, "IconCheck.svg");
        UiStyles.setSvgIcon(jLabel7, "IconClock.svg");
        UiStyles.setSvgIcon(jLabel10, "IconCheckBlue.svg");
        UiStyles.setSvgIcon(jLabel13, "IconX.svg");
        stylebBar();
        stylePanel();
        UiStyles.setSecondaryButton(jButton1);
        UiStyles.setPrimaryButton(btnMulaiScan);
        containerCArdKehadiranPerKelas.setLayout(new views.util.DashboardLayout.GridKartu(8));
        jPanel34.remove(containerCArdKehadiranPerKelas);
        jPanel34.add(containerCArdKehadiranPerKelas, java.awt.BorderLayout.CENTER);
        if (session.isLogin()) {
            if ("Kepala Madrasah".equals(session.role)) {
                btnMulaiScan.setVisible(false);
                
            }
          
        }
        PanelGradient.terapkan(jPanel3);
        refreshData();

    }

    @Override
    public void refreshData() {
        if (pemuatDashboard != null && !pemuatDashboard.isDone()) {
            pemuatanTertunda = true;
            return;
        }
        pemuatanTertunda = false;
        long nomorPermintaan = ++nomorPermintaanDashboard;
        pemuatDashboard = new javax.swing.SwingWorker<DataDashboard, Void>() {
            @Override
            protected DataDashboard doInBackground() {
                DataDashboard data = new DataDashboard();
                modelDashboardAbsensi model = new modelDashboardAbsensi();
                data.ringkasan = model.tampilRingkasanHariIni();
                data.aturan = new modelAturanAbsensi().ambilAturanSemesterAktif();
                data.mingguan = model.tampilKehadiranMingguan();
                data.log = model.tampilLogAbsensiTerbaru();
                data.perKelas = model.tampilKehadiranPerKelas();
                return data;
            }

            @Override
            protected void done() {
                if (isCancelled() || nomorPermintaan != nomorPermintaanDashboard) {
                    return;
                }
                try {
                    DataDashboard data = get();
                    ringkasanDashboard = data.ringkasan;
                    aturanDashboard = data.aturan;
                    daftarKehadiranMingguan = data.mingguan;
                    daftarLogAbsensi = data.log;
                    daftarKehadiranPerKelas = data.perKelas;
                    loadRingkasan();
                    loadAnalitikMingguan();
                    loadStatusKehadiran();
                    loadLogAbsensi();
                    loadKehadiranPerKelas();
                } catch (java.util.concurrent.CancellationException e) {
                    return;
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (java.util.concurrent.ExecutionException e) {
                    System.err.println("Gagal memuat dashboard absensi: " + e.getCause());
                }
                pemuatDashboard = null;
                if (pemuatanTertunda) {
                    pemuatanTertunda = false;
                    refreshData();
                }
            }
        };
        views.util.PanelStartupTracker.lacak(pemuatDashboard);
        pemuatDashboard.execute();
    }

    private void loadRingkasan() {
        modelDashboardAbsensi ringkasan = ringkasanDashboard;
        int jumlahHadir = ringkasan.getJumlahHadir();
        int jumlahTerlambat = ringkasan.getJumlahTerlambat();
        
        // PERBAIKAN: Tidak hadir = sakit + izin + alpa (bukan totalSiswa - hadir - terlambat)
        int jumlahTidakHadir = ringkasan.getJumlahSakit() + ringkasan.getJumlahIzin() + ringkasan.getJumlahAlpa();
        
        int jumlahHadirTotal = jumlahHadir + jumlahTerlambat;
        double persenHadir = ringkasan.getTotalSiswa() > 0
                ? jumlahHadirTotal * 100.0 / ringkasan.getTotalSiswa() : 0;

        lblJumlahSiswa.setText(String.valueOf(ringkasan.getTotalSiswa()));
        lblRombelAtauKelas.setText(ringkasan.getJumlahKelas() + " rombel aktif");
        lblhadir.setText(String.valueOf(jumlahHadir));
        lblPersenHadir.setText(String.format(java.util.Locale.US, "%.1f%% kehadiran", persenHadir));
        lblterlambat.setText(String.valueOf(jumlahTerlambat));
        lblSudahPulang.setText(String.valueOf(ringkasan.getJumlahPulang()));
        lblBelumPulang.setText(ringkasan.getBelumPulang() + " belum scan pulang");
        lblGakhadir.setText(String.valueOf(jumlahTidakHadir));
        lblRekapStatusAbsen.setText(ringkasan.getJumlahSakit() + " sakit · "
                + ringkasan.getJumlahIzin() + " izin · "
                + ringkasan.getJumlahAlpa() + " alpa");

        String keteranganWaktu = "";
        if (aturanDashboard != null) {
            lblJamTerlambat.setText("Lewat " + tampilkanJam(aturanDashboard.getBatasMasuk()));
            keteranganWaktu = " · Berangkat " + tampilkanJam(aturanDashboard.getMulaiBerangkat())
                    + "–" + tampilkanJam(aturanDashboard.getTutupBerangkat())
                    + " · Pulang " + tampilkanJam(aturanDashboard.getJamPulang())
                    + "–" + tampilkanJam(aturanDashboard.getTutupPulang());
        }
        String tanggalHariIni = new SimpleDateFormat("EEEE, dd MMMM yyyy",
                new java.util.Locale("id", "ID")).format(new Date());
        infoDashboard.setText("Kehadiran hari ini — " + tanggalHariIni + keteranganWaktu);
    }

    private void loadAnalitikMingguan() {
        javax.swing.JProgressBar[] progressBars = {
            barSenin, barSelasa, barRabu, barKamis, barJumat, barSabtu
        };
        int totalSiswa = ringkasanDashboard.getTotalSiswa();
        for (javax.swing.JProgressBar bar : progressBars) {
            bar.setMinimum(0);
            bar.setMaximum(100);
            bar.setValue(0);
        }
        for (int i = 0; i < daftarKehadiranMingguan.size(); i++) {
            modelDashboardAbsensi data = daftarKehadiranMingguan.get(i);
            int hari = data.getHari();
            if (hari >= 1 && hari <= progressBars.length) {
                int persen = totalSiswa > 0
                        ? (int) Math.round(data.getJumlahScan() * 100.0 / totalSiswa) : 0;
                progressBars[hari - 1].setValue(Math.min(100, persen));
            }
        }
    }

    private void loadStatusKehadiran() {
        modelDashboardAbsensi ringkasan = ringkasanDashboard;
        int totalSiswa = ringkasan.getTotalSiswa();
        int hadir = ringkasan.getJumlahHadir();
        int terlambat = ringkasan.getJumlahTerlambat();
        int sakit = ringkasan.getJumlahSakit();
        int izin = ringkasan.getJumlahIzin();
        int alpa = ringkasan.getJumlahAlpa();
        int totalHadir = hadir + terlambat;
        
        // PERBAIKAN: Tidak hadir = sakit + izin + alpa (bukan totalSiswa - totalHadir)
        int tidakHadir = sakit + izin + alpa;

        lblJumlahHadir.setText(String.valueOf(hadir));
        lblJumlahSakit.setText(String.valueOf(sakit));
        lblJumlahIzin.setText(String.valueOf(izin));
        lblJUmlahAlpa.setText(String.valueOf(alpa));
        persenHadir.setText(persen(totalSiswa, hadir));
        lblPersenSakit.setText(persen(totalSiswa, sakit));
        lblPersenIzin.setText(persen(totalSiswa, izin));
        lblPersenAlpa.setText(persen(totalSiswa, alpa));
        jLabel25.setText(persen(totalSiswa, totalHadir));
        jLabel24.setText("Hadir termasuk terlambat");
        lblGakhadir.setText(String.valueOf(tidakHadir));

        int totalStatus = hadir + terlambat + sakit + izin + alpa;
        refreshBar(
                nilaiPersen(totalStatus, hadir + terlambat),
                nilaiPersen(totalStatus, sakit),
                nilaiPersen(totalStatus, izin),
                nilaiPersen(totalStatus, alpa));
    }

    private void loadLogAbsensi() {
        List<RecentComponent.Item> daftarScan = new ArrayList<>();
        for (int i = 0; i < daftarLogAbsensi.size(); i++) {
            modelDashboardAbsensi log = daftarLogAbsensi.get(i);
            String jenisScan = log.getJenisScan();
            String status = "Pulang".equalsIgnoreCase(jenisScan)
                    ? "Pulang" : log.getStatus();
            String waktu = tampilkanWaktu(log.getWaktuScan());
            String deskripsi = "Kelas " + log.getNamaKelas() + " · "
                    + jenisScan + " " + waktu + " · " + log.getMetodeScan();
            daftarScan.add(new RecentComponent.Item(
                    inisial(log.getNamaSiswa()),
                    log.getNamaSiswa(),
                    deskripsi,
                    status));
        }
        RecentComponent.populate(jPanel40, daftarScan);
        jPanel40.setLayout(new java.awt.GridLayout(Math.max(1, jPanel40.getComponentCount()), 1));
    }

    private void loadKehadiranPerKelas() {
        containerCArdKehadiranPerKelas.removeAll();
        for (int i = 0; i < daftarKehadiranPerKelas.size(); i++) {
            modelDashboardAbsensi data = daftarKehadiranPerKelas.get(i);
            cardKehadiranPerKelas kartu = new cardKehadiranPerKelas();
            kartu.setData(data.getNamaKelas(),
                    data.getJumlahHadir() + data.getJumlahTerlambat(),
                    data.getTotalSiswa());
            containerCArdKehadiranPerKelas.add(kartu);
        }
        containerCArdKehadiranPerKelas.revalidate();
        containerCArdKehadiranPerKelas.repaint();
    }

    private String persen(int total, int bagian) {
        return total > 0
                ? String.format(java.util.Locale.US, "%.0f%%", bagian * 100.0 / total)
                : "0%";
    }

    private int nilaiPersen(int total, int bagian) {
        return total > 0 ? (int) Math.round(bagian * 100.0 / total) : 0;
    }

    private String tampilkanJam(String waktu) {
        if (waktu == null || waktu.isEmpty()) {
            return "-";
        }
        return waktu.length() >= 5 ? waktu.substring(0, 5) : waktu;
    }

    private String tampilkanWaktu(String tanggalWaktu) {
        if (tanggalWaktu == null) {
            return "-";
        }
        String[] bagian = tanggalWaktu.split(" ");
        return bagian.length > 1 ? tampilkanJam(bagian[1]) : tampilkanJam(bagian[0]);
    }

    private String inisial(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            return "-";
        }
        String[] bagian = nama.trim().split("\\s+");
        if (bagian.length == 1) {
            return bagian[0].substring(0, 1).toUpperCase();
        }
        return (bagian[0].substring(0, 1) + bagian[1].substring(0, 1)).toUpperCase();
    }

    private void stylebBar() {
        // atur bentuk bar di dashboard
        javax.swing.JProgressBar[] progressBars = {barSenin, barSelasa, barRabu, barKamis, barJumat, barSabtu};

        for (javax.swing.JProgressBar bar : progressBars) {
            bar.putClientProperty("FlatLaf.style", "arc: 100");
        }

        javax.swing.JProgressBar[] progressBars2 = {hadirBar, sakitBar, izinBar, alphaBar};

        for (javax.swing.JProgressBar bar : progressBars2) {
            bar.putClientProperty("FlatLaf.style", "arc: 16");
        }
    }

    private void refreshBar(int hadir, int sakit, int izin, int alpa) {
        javax.swing.JProgressBar[] bars = {hadirBar, izinBar, sakitBar, alphaBar};
        int[] nilai = {hadir, izin, sakit, alpa};
        int total = hadir + sakit + izin + alpa;
        java.awt.GridBagLayout layout = (java.awt.GridBagLayout) barKehadiran.getLayout();
        boolean adaBar = false;
        hadirBar.setForeground(new java.awt.Color(20, 77, 50));
        for (int i = 0; i < bars.length; i++) {
            javax.swing.JProgressBar bar = bars[i];
            java.awt.GridBagConstraints c = layout.getConstraints(bar);
            c.weightx = nilai[i];
            c.fill = java.awt.GridBagConstraints.BOTH;
            c.insets = new java.awt.Insets(0, 0, 0, 0);
            bar.setMinimumSize(new java.awt.Dimension(0, 24));
            bar.setPreferredSize(new java.awt.Dimension(0, 24));
            bar.setVisible(nilai[i] > 0);
            bar.setValue(100);
            if (nilai[i] > 0) {
                if (adaBar) {
                    c.insets = new java.awt.Insets(0, 4, 0, 0);
                }
                adaBar = true;
            }
            layout.setConstraints(bar, c);
        }
        if (total == 0) {
            java.awt.GridBagConstraints c = layout.getConstraints(hadirBar);
            c.weightx = 1;
            layout.setConstraints(hadirBar, c);
            hadirBar.setForeground(new java.awt.Color(236, 237, 235));
            hadirBar.setVisible(true);
        }
        barKehadiran.revalidate();
        barKehadiran.repaint();
    }

    private void stylePanel() {
        javax.swing.JPanel[] jPanels = {jPanel3, jPanel4, jPanel5, jPanel6, jPanel7};
        for (javax.swing.JPanel pnl : jPanels) {
            UiStyles.setRoundedPanel(pnl, 16, 16, 16, 16, 48, "#ECEDEB", 1f);
        }

        javax.swing.JPanel[] jPanels2 = {jPanel13, jPanel14, jPanel15, jPanel16};
        for (javax.swing.JPanel pnl : jPanels2) {
            UiStyles.setRoundedPanel(pnl, 0, 0, 0, 0, 48, "#ECEDEB", 1f);
        }

//        javax.swing.JPanel[] jPanels3 = {jPanel29, jPanel41, jPanel42, jPanel43, jPanel44, jPanel45};
//        for (javax.swing.JPanel pnl : jPanels3) {
//            UiStyles.setRoundedPanel(pnl, 8, 16, 8, 16, 32, "#ECEDEB", 0f);
//        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        scrolldashab = new javax.swing.JScrollPane();
        jPanel36 = new javax.swing.JPanel();
        pnlHeader = new javax.swing.JPanel();
        lblHeader = new javax.swing.JLabel();
        infoDashboard = new javax.swing.JLabel();
        btnMulaiScan = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        lblRombelAtauKelas = new javax.swing.JLabel();
        lblJumlahSiswa = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        lblhadir = new javax.swing.JLabel();
        lblPersenHadir = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        lblterlambat = new javax.swing.JLabel();
        lblJamTerlambat = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();
        lblSudahPulang = new javax.swing.JLabel();
        lblBelumPulang = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        jLabel13 = new javax.swing.JLabel();
        lblGakhadir = new javax.swing.JLabel();
        lblRekapStatusAbsen = new javax.swing.JLabel();
        jPanel8 = new javax.swing.JPanel();
        pnlBarisAtas = new javax.swing.JPanel();
        jPanel13 = new javax.swing.JPanel();
        jLabel16 = new javax.swing.JLabel();
        jPanel9 = new javax.swing.JPanel();
        jPanel10 = new javax.swing.JPanel();
        jPanel11 = new javax.swing.JPanel();
        jLabel17 = new javax.swing.JLabel();
        jPanel21 = new javax.swing.JPanel();
        barSenin = new javax.swing.JProgressBar();
        jPanel12 = new javax.swing.JPanel();
        jLabel18 = new javax.swing.JLabel();
        jPanel22 = new javax.swing.JPanel();
        barSelasa = new javax.swing.JProgressBar();
        jPanel17 = new javax.swing.JPanel();
        jLabel19 = new javax.swing.JLabel();
        jPanel23 = new javax.swing.JPanel();
        barRabu = new javax.swing.JProgressBar();
        jPanel18 = new javax.swing.JPanel();
        jLabel20 = new javax.swing.JLabel();
        jPanel24 = new javax.swing.JPanel();
        barKamis = new javax.swing.JProgressBar();
        jPanel19 = new javax.swing.JPanel();
        jLabel21 = new javax.swing.JLabel();
        jPanel25 = new javax.swing.JPanel();
        barJumat = new javax.swing.JProgressBar();
        jPanel20 = new javax.swing.JPanel();
        jLabel22 = new javax.swing.JLabel();
        jPanel26 = new javax.swing.JPanel();
        barSabtu = new javax.swing.JProgressBar();
        jPanel14 = new javax.swing.JPanel();
        jLabel23 = new javax.swing.JLabel();
        jPanel27 = new javax.swing.JPanel();
        jPanel28 = new javax.swing.JPanel();
        jPanel30 = new javax.swing.JPanel();
        jLabel25 = new javax.swing.JLabel();
        jLabel24 = new javax.swing.JLabel();
        jPanel33 = new javax.swing.JPanel();
        barKehadiran = new javax.swing.JPanel();
        hadirBar = new javax.swing.JProgressBar();
        izinBar = new javax.swing.JProgressBar();
        sakitBar = new javax.swing.JProgressBar();
        alphaBar = new javax.swing.JProgressBar();
        pnlPresKehadiran = new javax.swing.JPanel();
        jPanel32 = new javax.swing.JPanel();
        jPanel38 = new javax.swing.JPanel();
        jLabel45 = new javax.swing.JLabel();
        jLabel46 = new javax.swing.JLabel();
        lblJumlahHadir = new javax.swing.JLabel();
        persenHadir = new javax.swing.JLabel();
        jPanel57 = new javax.swing.JPanel();
        jPanel58 = new javax.swing.JPanel();
        jLabel62 = new javax.swing.JLabel();
        Sakit = new javax.swing.JLabel();
        lblJumlahSakit = new javax.swing.JLabel();
        lblPersenSakit = new javax.swing.JLabel();
        jPanel59 = new javax.swing.JPanel();
        jPanel60 = new javax.swing.JPanel();
        jLabel66 = new javax.swing.JLabel();
        jLabel67 = new javax.swing.JLabel();
        lblJumlahIzin = new javax.swing.JLabel();
        lblPersenIzin = new javax.swing.JLabel();
        jPanel61 = new javax.swing.JPanel();
        jPanel62 = new javax.swing.JPanel();
        jLabel70 = new javax.swing.JLabel();
        jLabel71 = new javax.swing.JLabel();
        lblJUmlahAlpa = new javax.swing.JLabel();
        lblPersenAlpa = new javax.swing.JLabel();
        jPanel35 = new javax.swing.JPanel();
        pnlBarisBawah = new javax.swing.JPanel();
        jPanel15 = new javax.swing.JPanel();
        jPanel37 = new javax.swing.JPanel();
        scanTerbaru = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        jPanel39 = new javax.swing.JPanel();
        jPanel40 = new javax.swing.JPanel();
        container2scanterbaru = new javax.swing.JPanel();
        jPanel16 = new javax.swing.JPanel();
        jLabel26 = new javax.swing.JLabel();
        jPanel34 = new javax.swing.JPanel();
        containerCArdKehadiranPerKelas = new javax.swing.JPanel();

        setMinimumSize(new java.awt.Dimension(958, 582));
        setOpaque(false);
        setLayout(new java.awt.CardLayout());

        scrolldashab.setBackground(new java.awt.Color(0, 0, 0));
        scrolldashab.setBorder(null);
        scrolldashab.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        jPanel36.setBackground(new java.awt.Color(246, 247, 245));
        jPanel36.setLayout(new java.awt.BorderLayout());

        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 16, 0));
        pnlHeader.setMinimumSize(new java.awt.Dimension(958, 69));
        pnlHeader.setOpaque(false);
        pnlHeader.setPreferredSize(new java.awt.Dimension(958, 69));

        lblHeader.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 20)); // NOI18N
        lblHeader.setForeground(new java.awt.Color(22, 32, 27));
        lblHeader.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHeader.setText("Dashboard Absensi");
        lblHeader.setMaximumSize(new java.awt.Dimension(627, 25));
        lblHeader.setMinimumSize(new java.awt.Dimension(627, 25));
        lblHeader.setPreferredSize(new java.awt.Dimension(627, 25));

        infoDashboard.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        infoDashboard.setForeground(new java.awt.Color(102, 112, 107));
        infoDashboard.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        infoDashboard.setText("Kehadiran hari ini — Senin, 28 September 2026 · Berangkat 06:00–07:00 · Pulang 13:00–15:00");
        infoDashboard.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 0, 0));
        infoDashboard.setMaximumSize(new java.awt.Dimension(627, 28));
        infoDashboard.setMinimumSize(new java.awt.Dimension(627, 28));
        infoDashboard.setPreferredSize(new java.awt.Dimension(627, 28));

        btnMulaiScan.setBackground(new java.awt.Color(20, 77, 50));
        btnMulaiScan.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnMulaiScan.setForeground(new java.awt.Color(255, 255, 255));
        btnMulaiScan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/IconScan.png"))); // NOI18N
        btnMulaiScan.setText("Mulai Scan");
        btnMulaiScan.setIconTextGap(8);
        btnMulaiScan.setMargin(new java.awt.Insets(0, 16, 0, 16));
        btnMulaiScan.setMaximumSize(new java.awt.Dimension(130, 40));
        btnMulaiScan.setMinimumSize(new java.awt.Dimension(130, 40));
        btnMulaiScan.setPreferredSize(new java.awt.Dimension(147, 40));
        btnMulaiScan.addActionListener(this::btnMulaiScanActionPerformed);

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lblHeader, javax.swing.GroupLayout.DEFAULT_SIZE, 638, Short.MAX_VALUE)
                    .addComponent(infoDashboard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 296, Short.MAX_VALUE)
                .addComponent(btnMulaiScan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(btnMulaiScan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlHeaderLayout.createSequentialGroup()
                        .addComponent(lblHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, 0)
                        .addComponent(infoDashboard, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(0, 0, Short.MAX_VALUE))
        );

        jPanel36.add(pnlHeader, java.awt.BorderLayout.PAGE_START);

        jPanel1.setOpaque(false);
        jPanel1.setLayout(new java.awt.BorderLayout());

        jPanel2.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 16, 0));
        jPanel2.setMinimumSize(new java.awt.Dimension(958, 135));
        jPanel2.setOpaque(false);
        jPanel2.setPreferredSize(new java.awt.Dimension(958, 155));
        jPanel2.setLayout(new java.awt.GridLayout(1, 5, 16, 16));

        jPanel3.setBackground(new java.awt.Color(20, 77, 50));
        jPanel3.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        jPanel3.setLayout(new java.awt.BorderLayout());

        jLabel1.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 14)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/IconStudents.png"))); // NOI18N
        jLabel1.setText("Siswa");
        jLabel1.setIconTextGap(8);
        jLabel1.setMinimumSize(new java.awt.Dimension(37, 24));
        jLabel1.setPreferredSize(new java.awt.Dimension(37, 24));
        jPanel3.add(jLabel1, java.awt.BorderLayout.PAGE_START);

        lblRombelAtauKelas.setForeground(new java.awt.Color(255, 255, 255));
        lblRombelAtauKelas.setText("6 rombel aktif");
        lblRombelAtauKelas.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));
        jPanel3.add(lblRombelAtauKelas, java.awt.BorderLayout.PAGE_END);

        lblJumlahSiswa.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 28)); // NOI18N
        lblJumlahSiswa.setForeground(new java.awt.Color(255, 255, 255));
        lblJumlahSiswa.setText("180");
        lblJumlahSiswa.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));
        jPanel3.add(lblJumlahSiswa, java.awt.BorderLayout.CENTER);

        jPanel2.add(jPanel3);

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        jPanel4.setLayout(new java.awt.BorderLayout());

        jLabel4.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 14)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(22, 32, 27));
        jLabel4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/IconCheck.png"))); // NOI18N
        jLabel4.setText("Hadir");
        jLabel4.setIconTextGap(8);
        jLabel4.setMinimumSize(new java.awt.Dimension(37, 24));
        jLabel4.setPreferredSize(new java.awt.Dimension(37, 24));
        jPanel4.add(jLabel4, java.awt.BorderLayout.PAGE_START);

        lblhadir.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 28)); // NOI18N
        lblhadir.setForeground(new java.awt.Color(22, 32, 27));
        lblhadir.setText("158");
        lblhadir.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));
        jPanel4.add(lblhadir, java.awt.BorderLayout.CENTER);

        lblPersenHadir.setForeground(new java.awt.Color(34, 118, 75));
        lblPersenHadir.setText("87.8% kehadiran");
        lblPersenHadir.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));
        jPanel4.add(lblPersenHadir, java.awt.BorderLayout.PAGE_END);

        jPanel2.add(jPanel4);

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));
        jPanel5.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        jPanel5.setLayout(new java.awt.BorderLayout());

        jLabel7.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 14)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(22, 32, 27));
        jLabel7.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/IconClock.png"))); // NOI18N
        jLabel7.setText("Terlambat");
        jLabel7.setIconTextGap(8);
        jLabel7.setMinimumSize(new java.awt.Dimension(37, 24));
        jLabel7.setPreferredSize(new java.awt.Dimension(37, 24));
        jPanel5.add(jLabel7, java.awt.BorderLayout.PAGE_START);

        lblterlambat.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 28)); // NOI18N
        lblterlambat.setForeground(new java.awt.Color(22, 32, 27));
        lblterlambat.setText("7");
        lblterlambat.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));
        jPanel5.add(lblterlambat, java.awt.BorderLayout.CENTER);

        lblJamTerlambat.setForeground(new java.awt.Color(34, 118, 75));
        lblJamTerlambat.setText("Lewat 07:00");
        lblJamTerlambat.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));
        jPanel5.add(lblJamTerlambat, java.awt.BorderLayout.PAGE_END);

        jPanel2.add(jPanel5);

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));
        jPanel6.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        jPanel6.setLayout(new java.awt.BorderLayout());

        jLabel10.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 14)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(22, 32, 27));
        jLabel10.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/IconCheckBlue.png"))); // NOI18N
        jLabel10.setText("Sudah Pulang");
        jLabel10.setIconTextGap(8);
        jLabel10.setMinimumSize(new java.awt.Dimension(37, 24));
        jLabel10.setPreferredSize(new java.awt.Dimension(37, 24));
        jPanel6.add(jLabel10, java.awt.BorderLayout.PAGE_START);

        lblSudahPulang.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 28)); // NOI18N
        lblSudahPulang.setForeground(new java.awt.Color(22, 32, 27));
        lblSudahPulang.setText("121");
        lblSudahPulang.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));
        jPanel6.add(lblSudahPulang, java.awt.BorderLayout.CENTER);

        lblBelumPulang.setForeground(new java.awt.Color(34, 118, 75));
        lblBelumPulang.setText("37 belum scan pulang");
        lblBelumPulang.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));
        jPanel6.add(lblBelumPulang, java.awt.BorderLayout.PAGE_END);

        jPanel2.add(jPanel6);

        jPanel7.setBackground(new java.awt.Color(255, 255, 255));
        jPanel7.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        jPanel7.setLayout(new java.awt.BorderLayout());

        jLabel13.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 14)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(22, 32, 27));
        jLabel13.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/IconX.png"))); // NOI18N
        jLabel13.setText("Tidak Hadir");
        jLabel13.setIconTextGap(8);
        jLabel13.setMinimumSize(new java.awt.Dimension(37, 24));
        jLabel13.setPreferredSize(new java.awt.Dimension(37, 24));
        jPanel7.add(jLabel13, java.awt.BorderLayout.PAGE_START);

        lblGakhadir.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 28)); // NOI18N
        lblGakhadir.setForeground(new java.awt.Color(22, 32, 27));
        lblGakhadir.setText("158");
        lblGakhadir.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));
        jPanel7.add(lblGakhadir, java.awt.BorderLayout.CENTER);

        lblRekapStatusAbsen.setForeground(new java.awt.Color(34, 118, 75));
        lblRekapStatusAbsen.setText("5 sakit · 3 izin · 2 alpa");
        lblRekapStatusAbsen.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));
        jPanel7.add(lblRekapStatusAbsen, java.awt.BorderLayout.PAGE_END);

        jPanel2.add(jPanel7);

        jPanel1.add(jPanel2, java.awt.BorderLayout.PAGE_START);

        jPanel8.setOpaque(false);
        jPanel8.setLayout(new java.awt.BorderLayout(16, 16));

        pnlBarisAtas.setOpaque(false);
        pnlBarisAtas.setPreferredSize(new java.awt.Dimension(957, 250));
        pnlBarisAtas.setLayout(new java.awt.GridBagLayout());

        jPanel13.setBackground(new java.awt.Color(255, 255, 255));
        jPanel13.setPreferredSize(new java.awt.Dimension(633, 199));
        jPanel13.setLayout(new java.awt.BorderLayout());

        jLabel16.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        jLabel16.setForeground(new java.awt.Color(22, 32, 27));
        jLabel16.setText("Analitik Kehadiran Mingguan");
        jLabel16.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 0, 24));
        jLabel16.setPreferredSize(new java.awt.Dimension(91, 40));
        jPanel13.add(jLabel16, java.awt.BorderLayout.PAGE_START);

        jPanel9.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 16, 24));
        jPanel9.setOpaque(false);
        jPanel9.setPreferredSize(new java.awt.Dimension(630, 156));
        jPanel9.setLayout(new java.awt.CardLayout());

        jPanel10.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        jPanel10.setOpaque(false);
        jPanel10.setLayout(new java.awt.GridLayout(1, 6, 8, 8));

        jPanel11.setOpaque(false);
        jPanel11.setLayout(new java.awt.BorderLayout(0, 8));

        jLabel17.setForeground(new java.awt.Color(102, 112, 107));
        jLabel17.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel17.setText("Senin");
        jPanel11.add(jLabel17, java.awt.BorderLayout.PAGE_END);

        jPanel21.setBackground(new java.awt.Color(20, 77, 50));
        jPanel21.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 20, 0, 20));
        jPanel21.setOpaque(false);

        barSenin.setBackground(new java.awt.Color(255, 255, 255));
        barSenin.setForeground(new java.awt.Color(20, 77, 50));
        barSenin.setOrientation(1);
        barSenin.setValue(100);

        javax.swing.GroupLayout jPanel21Layout = new javax.swing.GroupLayout(jPanel21);
        jPanel21.setLayout(jPanel21Layout);
        jPanel21Layout.setHorizontalGroup(
            jPanel21Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel21Layout.createSequentialGroup()
                .addGap(0, 12, Short.MAX_VALUE)
                .addComponent(barSenin, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 12, Short.MAX_VALUE))
        );
        jPanel21Layout.setVerticalGroup(
            jPanel21Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel21Layout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addComponent(barSenin, javax.swing.GroupLayout.DEFAULT_SIZE, 154, Short.MAX_VALUE)
                .addGap(0, 0, 0))
        );

        jPanel11.add(jPanel21, java.awt.BorderLayout.CENTER);

        jPanel10.add(jPanel11);

        jPanel12.setOpaque(false);
        jPanel12.setLayout(new java.awt.BorderLayout(0, 8));

        jLabel18.setForeground(new java.awt.Color(102, 112, 107));
        jLabel18.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel18.setText("Selasa");
        jPanel12.add(jLabel18, java.awt.BorderLayout.PAGE_END);

        jPanel22.setBackground(new java.awt.Color(20, 77, 50));
        jPanel22.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 20, 0, 20));
        jPanel22.setOpaque(false);

        barSelasa.setBackground(new java.awt.Color(255, 255, 255));
        barSelasa.setForeground(new java.awt.Color(20, 77, 50));
        barSelasa.setOrientation(1);
        barSelasa.setValue(20);

        javax.swing.GroupLayout jPanel22Layout = new javax.swing.GroupLayout(jPanel22);
        jPanel22.setLayout(jPanel22Layout);
        jPanel22Layout.setHorizontalGroup(
            jPanel22Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel22Layout.createSequentialGroup()
                .addGap(0, 12, Short.MAX_VALUE)
                .addComponent(barSelasa, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 12, Short.MAX_VALUE))
        );
        jPanel22Layout.setVerticalGroup(
            jPanel22Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(barSelasa, javax.swing.GroupLayout.DEFAULT_SIZE, 154, Short.MAX_VALUE)
        );

        jPanel12.add(jPanel22, java.awt.BorderLayout.CENTER);

        jPanel10.add(jPanel12);

        jPanel17.setOpaque(false);
        jPanel17.setLayout(new java.awt.BorderLayout(0, 8));

        jLabel19.setForeground(new java.awt.Color(102, 112, 107));
        jLabel19.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel19.setText("Rabu");
        jPanel17.add(jLabel19, java.awt.BorderLayout.PAGE_END);

        jPanel23.setBackground(new java.awt.Color(20, 77, 50));
        jPanel23.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 20, 0, 20));
        jPanel23.setOpaque(false);

        barRabu.setBackground(new java.awt.Color(255, 255, 255));
        barRabu.setForeground(new java.awt.Color(20, 77, 50));
        barRabu.setOrientation(1);
        barRabu.setValue(50);

        javax.swing.GroupLayout jPanel23Layout = new javax.swing.GroupLayout(jPanel23);
        jPanel23.setLayout(jPanel23Layout);
        jPanel23Layout.setHorizontalGroup(
            jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel23Layout.createSequentialGroup()
                .addGap(0, 12, Short.MAX_VALUE)
                .addComponent(barRabu, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 12, Short.MAX_VALUE))
        );
        jPanel23Layout.setVerticalGroup(
            jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(barRabu, javax.swing.GroupLayout.DEFAULT_SIZE, 154, Short.MAX_VALUE)
        );

        jPanel17.add(jPanel23, java.awt.BorderLayout.CENTER);

        jPanel10.add(jPanel17);

        jPanel18.setOpaque(false);
        jPanel18.setLayout(new java.awt.BorderLayout(0, 8));

        jLabel20.setForeground(new java.awt.Color(102, 112, 107));
        jLabel20.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel20.setText("Kamis");
        jPanel18.add(jLabel20, java.awt.BorderLayout.PAGE_END);

        jPanel24.setBackground(new java.awt.Color(20, 77, 50));
        jPanel24.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 20, 0, 20));
        jPanel24.setOpaque(false);

        barKamis.setBackground(new java.awt.Color(255, 255, 255));
        barKamis.setForeground(new java.awt.Color(20, 77, 50));
        barKamis.setOrientation(1);
        barKamis.setValue(50);

        javax.swing.GroupLayout jPanel24Layout = new javax.swing.GroupLayout(jPanel24);
        jPanel24.setLayout(jPanel24Layout);
        jPanel24Layout.setHorizontalGroup(
            jPanel24Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel24Layout.createSequentialGroup()
                .addGap(0, 12, Short.MAX_VALUE)
                .addComponent(barKamis, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 12, Short.MAX_VALUE))
        );
        jPanel24Layout.setVerticalGroup(
            jPanel24Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(barKamis, javax.swing.GroupLayout.DEFAULT_SIZE, 154, Short.MAX_VALUE)
        );

        jPanel18.add(jPanel24, java.awt.BorderLayout.CENTER);

        jPanel10.add(jPanel18);

        jPanel19.setOpaque(false);
        jPanel19.setLayout(new java.awt.BorderLayout(0, 8));

        jLabel21.setForeground(new java.awt.Color(102, 112, 107));
        jLabel21.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel21.setText("Jumat");
        jPanel19.add(jLabel21, java.awt.BorderLayout.PAGE_END);

        jPanel25.setBackground(new java.awt.Color(20, 77, 50));
        jPanel25.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 20, 0, 20));
        jPanel25.setOpaque(false);

        barJumat.setBackground(new java.awt.Color(255, 255, 255));
        barJumat.setForeground(new java.awt.Color(20, 77, 50));
        barJumat.setOrientation(1);
        barJumat.setValue(50);

        javax.swing.GroupLayout jPanel25Layout = new javax.swing.GroupLayout(jPanel25);
        jPanel25.setLayout(jPanel25Layout);
        jPanel25Layout.setHorizontalGroup(
            jPanel25Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel25Layout.createSequentialGroup()
                .addGap(0, 12, Short.MAX_VALUE)
                .addComponent(barJumat, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 12, Short.MAX_VALUE))
        );
        jPanel25Layout.setVerticalGroup(
            jPanel25Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(barJumat, javax.swing.GroupLayout.DEFAULT_SIZE, 154, Short.MAX_VALUE)
        );

        jPanel19.add(jPanel25, java.awt.BorderLayout.CENTER);

        jPanel10.add(jPanel19);

        jPanel20.setOpaque(false);
        jPanel20.setLayout(new java.awt.BorderLayout(0, 8));

        jLabel22.setForeground(new java.awt.Color(102, 112, 107));
        jLabel22.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel22.setText("Sabtu");
        jPanel20.add(jLabel22, java.awt.BorderLayout.PAGE_END);

        jPanel26.setBackground(new java.awt.Color(20, 77, 50));
        jPanel26.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 20, 0, 20));
        jPanel26.setOpaque(false);

        barSabtu.setBackground(new java.awt.Color(255, 255, 255));
        barSabtu.setForeground(new java.awt.Color(20, 77, 50));
        barSabtu.setOrientation(1);
        barSabtu.setValue(50);

        javax.swing.GroupLayout jPanel26Layout = new javax.swing.GroupLayout(jPanel26);
        jPanel26.setLayout(jPanel26Layout);
        jPanel26Layout.setHorizontalGroup(
            jPanel26Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel26Layout.createSequentialGroup()
                .addGap(0, 12, Short.MAX_VALUE)
                .addComponent(barSabtu, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 12, Short.MAX_VALUE))
        );
        jPanel26Layout.setVerticalGroup(
            jPanel26Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(barSabtu, javax.swing.GroupLayout.DEFAULT_SIZE, 154, Short.MAX_VALUE)
        );

        jPanel20.add(jPanel26, java.awt.BorderLayout.CENTER);

        jPanel10.add(jPanel20);

        jPanel9.add(jPanel10, "card2");

        jPanel13.add(jPanel9, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 0.672;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 8);
        pnlBarisAtas.add(jPanel13, gridBagConstraints);

        jPanel14.setBackground(new java.awt.Color(255, 255, 255));
        jPanel14.setPreferredSize(new java.awt.Dimension(308, 199));
        jPanel14.setLayout(new java.awt.BorderLayout());

        jLabel23.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        jLabel23.setForeground(new java.awt.Color(22, 32, 27));
        jLabel23.setText("Presentase Kehadiran");
        jLabel23.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 0, 24));
        jLabel23.setPreferredSize(new java.awt.Dimension(91, 40));
        jPanel14.add(jLabel23, java.awt.BorderLayout.PAGE_START);

        jPanel27.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 12, 24));
        jPanel27.setOpaque(false);
        jPanel27.setLayout(new java.awt.BorderLayout());

        jPanel28.setOpaque(false);
        jPanel28.setLayout(new java.awt.BorderLayout());

        jPanel30.setOpaque(false);
        jPanel30.setPreferredSize(new java.awt.Dimension(260, 32));
        jPanel30.setLayout(new java.awt.BorderLayout(8, 16));

        jLabel25.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 28)); // NOI18N
        jLabel25.setText("100%");
        jPanel30.add(jLabel25, java.awt.BorderLayout.LINE_START);

        jLabel24.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        jLabel24.setForeground(new java.awt.Color(102, 112, 107));
        jLabel24.setText("Siswa Hadir");
        jLabel24.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM);
        jPanel30.add(jLabel24, java.awt.BorderLayout.CENTER);

        jPanel28.add(jPanel30, java.awt.BorderLayout.PAGE_START);

        jPanel33.setOpaque(false);

        barKehadiran.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));
        barKehadiran.setOpaque(false);
        barKehadiran.setLayout(new java.awt.GridBagLayout());

        hadirBar.setBackground(new java.awt.Color(255, 255, 255));
        hadirBar.setForeground(new java.awt.Color(20, 77, 50));
        hadirBar.setValue(100);
        hadirBar.setBorderPainted(false);
        hadirBar.setPreferredSize(new java.awt.Dimension(146, 24));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 158.0;
        gridBagConstraints.weighty = 1.0;
        barKehadiran.add(hadirBar, gridBagConstraints);

        izinBar.setBackground(new java.awt.Color(255, 255, 255));
        izinBar.setForeground(new java.awt.Color(34, 118, 75));
        izinBar.setValue(100);
        izinBar.setBorderPainted(false);
        izinBar.setPreferredSize(new java.awt.Dimension(146, 24));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 5.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 4, 0, 0);
        barKehadiran.add(izinBar, gridBagConstraints);

        sakitBar.setBackground(new java.awt.Color(255, 255, 255));
        sakitBar.setForeground(new java.awt.Color(58, 155, 104));
        sakitBar.setValue(100);
        sakitBar.setBorderPainted(false);
        sakitBar.setPreferredSize(new java.awt.Dimension(146, 24));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 3.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 4, 0, 0);
        barKehadiran.add(sakitBar, gridBagConstraints);

        alphaBar.setBackground(new java.awt.Color(255, 255, 255));
        alphaBar.setForeground(new java.awt.Color(159, 211, 180));
        alphaBar.setValue(100);
        alphaBar.setBorderPainted(false);
        alphaBar.setPreferredSize(new java.awt.Dimension(146, 24));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 2.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 4, 0, 0);
        barKehadiran.add(alphaBar, gridBagConstraints);

        javax.swing.GroupLayout jPanel33Layout = new javax.swing.GroupLayout(jPanel33);
        jPanel33.setLayout(jPanel33Layout);
        jPanel33Layout.setHorizontalGroup(
            jPanel33Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
            .addGroup(jPanel33Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel33Layout.createSequentialGroup()
                    .addGap(0, 0, 0)
                    .addComponent(barKehadiran, javax.swing.GroupLayout.DEFAULT_SIZE, 300, Short.MAX_VALUE)
                    .addGap(0, 0, 0)))
        );
        jPanel33Layout.setVerticalGroup(
            jPanel33Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 31, Short.MAX_VALUE)
            .addGroup(jPanel33Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel33Layout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(barKehadiran, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );

        jPanel28.add(jPanel33, java.awt.BorderLayout.CENTER);

        jPanel27.add(jPanel28, java.awt.BorderLayout.PAGE_START);

        pnlPresKehadiran.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 0, 0, 0));
        pnlPresKehadiran.setOpaque(false);
        pnlPresKehadiran.setLayout(new java.awt.GridLayout(2, 2, 8, 0));

        jPanel32.setOpaque(false);
        jPanel32.setLayout(new java.awt.BorderLayout());

        jPanel38.setOpaque(false);
        jPanel38.setPreferredSize(new java.awt.Dimension(55, 26));
        jPanel38.setLayout(new java.awt.BorderLayout(4, 0));

        jLabel45.setFont(new java.awt.Font("Plus Jakarta Sans ExtraBold", 1, 18)); // NOI18N
        jLabel45.setText("•");
        jLabel45.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 4, 0));
        jPanel38.add(jLabel45, java.awt.BorderLayout.LINE_START);

        jLabel46.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        jLabel46.setForeground(new java.awt.Color(102, 112, 107));
        jLabel46.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel46.setText("Hadir");
        jPanel38.add(jLabel46, java.awt.BorderLayout.CENTER);

        jPanel32.add(jPanel38, java.awt.BorderLayout.LINE_START);

        lblJumlahHadir.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 14)); // NOI18N
        lblJumlahHadir.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblJumlahHadir.setText("999");
        lblJumlahHadir.setPreferredSize(new java.awt.Dimension(28, 19));
        jPanel32.add(lblJumlahHadir, java.awt.BorderLayout.CENTER);

        persenHadir.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        persenHadir.setForeground(new java.awt.Color(102, 112, 107));
        persenHadir.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        persenHadir.setText("100%");
        persenHadir.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        persenHadir.setPreferredSize(new java.awt.Dimension(55, 19));
        jPanel32.add(persenHadir, java.awt.BorderLayout.LINE_END);

        pnlPresKehadiran.add(jPanel32);

        jPanel57.setOpaque(false);
        jPanel57.setLayout(new java.awt.BorderLayout());

        jPanel58.setOpaque(false);
        jPanel58.setPreferredSize(new java.awt.Dimension(55, 26));
        jPanel58.setLayout(new java.awt.BorderLayout(4, 0));

        jLabel62.setFont(new java.awt.Font("Plus Jakarta Sans ExtraBold", 1, 18)); // NOI18N
        jLabel62.setForeground(new java.awt.Color(58, 155, 104));
        jLabel62.setText("•");
        jLabel62.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 4, 0));
        jPanel58.add(jLabel62, java.awt.BorderLayout.LINE_START);

        Sakit.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        Sakit.setForeground(new java.awt.Color(102, 112, 107));
        Sakit.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        Sakit.setText("Sakit");
        jPanel58.add(Sakit, java.awt.BorderLayout.CENTER);

        jPanel57.add(jPanel58, java.awt.BorderLayout.LINE_START);

        lblJumlahSakit.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 14)); // NOI18N
        lblJumlahSakit.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblJumlahSakit.setText("999");
        lblJumlahSakit.setPreferredSize(new java.awt.Dimension(28, 19));
        jPanel57.add(lblJumlahSakit, java.awt.BorderLayout.CENTER);

        lblPersenSakit.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        lblPersenSakit.setForeground(new java.awt.Color(102, 112, 107));
        lblPersenSakit.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblPersenSakit.setText("100%");
        lblPersenSakit.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        lblPersenSakit.setPreferredSize(new java.awt.Dimension(55, 19));
        jPanel57.add(lblPersenSakit, java.awt.BorderLayout.LINE_END);

        pnlPresKehadiran.add(jPanel57);

        jPanel59.setOpaque(false);
        jPanel59.setLayout(new java.awt.BorderLayout());

        jPanel60.setOpaque(false);
        jPanel60.setPreferredSize(new java.awt.Dimension(55, 26));
        jPanel60.setLayout(new java.awt.BorderLayout(4, 0));

        jLabel66.setFont(new java.awt.Font("Plus Jakarta Sans ExtraBold", 1, 18)); // NOI18N
        jLabel66.setForeground(new java.awt.Color(34, 118, 75));
        jLabel66.setText("•");
        jLabel66.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 4, 0));
        jPanel60.add(jLabel66, java.awt.BorderLayout.LINE_START);

        jLabel67.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        jLabel67.setForeground(new java.awt.Color(102, 112, 107));
        jLabel67.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel67.setText("Izin");
        jPanel60.add(jLabel67, java.awt.BorderLayout.CENTER);

        jPanel59.add(jPanel60, java.awt.BorderLayout.LINE_START);

        lblJumlahIzin.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 14)); // NOI18N
        lblJumlahIzin.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblJumlahIzin.setText("999");
        lblJumlahIzin.setPreferredSize(new java.awt.Dimension(28, 19));
        jPanel59.add(lblJumlahIzin, java.awt.BorderLayout.CENTER);

        lblPersenIzin.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        lblPersenIzin.setForeground(new java.awt.Color(102, 112, 107));
        lblPersenIzin.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblPersenIzin.setText("100%");
        lblPersenIzin.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        lblPersenIzin.setPreferredSize(new java.awt.Dimension(55, 19));
        jPanel59.add(lblPersenIzin, java.awt.BorderLayout.LINE_END);

        pnlPresKehadiran.add(jPanel59);

        jPanel61.setOpaque(false);
        jPanel61.setLayout(new java.awt.BorderLayout());

        jPanel62.setOpaque(false);
        jPanel62.setPreferredSize(new java.awt.Dimension(55, 26));
        jPanel62.setLayout(new java.awt.BorderLayout(4, 0));

        jLabel70.setFont(new java.awt.Font("Plus Jakarta Sans ExtraBold", 1, 18)); // NOI18N
        jLabel70.setForeground(new java.awt.Color(159, 211, 180));
        jLabel70.setText("•");
        jLabel70.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 4, 0));
        jPanel62.add(jLabel70, java.awt.BorderLayout.LINE_START);

        jLabel71.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        jLabel71.setForeground(new java.awt.Color(102, 112, 107));
        jLabel71.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel71.setText("Alpa");
        jPanel62.add(jLabel71, java.awt.BorderLayout.CENTER);

        jPanel61.add(jPanel62, java.awt.BorderLayout.LINE_START);

        lblJUmlahAlpa.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 14)); // NOI18N
        lblJUmlahAlpa.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblJUmlahAlpa.setText("999");
        lblJUmlahAlpa.setPreferredSize(new java.awt.Dimension(28, 19));
        jPanel61.add(lblJUmlahAlpa, java.awt.BorderLayout.CENTER);

        lblPersenAlpa.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        lblPersenAlpa.setForeground(new java.awt.Color(102, 112, 107));
        lblPersenAlpa.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblPersenAlpa.setText("100%");
        lblPersenAlpa.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        lblPersenAlpa.setPreferredSize(new java.awt.Dimension(55, 19));
        jPanel61.add(lblPersenAlpa, java.awt.BorderLayout.LINE_END);

        pnlPresKehadiran.add(jPanel61);

        jPanel27.add(pnlPresKehadiran, java.awt.BorderLayout.CENTER);

        jPanel14.add(jPanel27, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 0.328;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 8, 0, 0);
        pnlBarisAtas.add(jPanel14, gridBagConstraints);

        jPanel8.add(pnlBarisAtas, java.awt.BorderLayout.PAGE_START);

        jPanel35.setOpaque(false);
        jPanel35.setLayout(new java.awt.BorderLayout());

        pnlBarisBawah.setOpaque(false);
        pnlBarisBawah.setPreferredSize(new java.awt.Dimension(958, 163));
        pnlBarisBawah.setLayout(new java.awt.GridBagLayout());

        jPanel15.setBackground(new java.awt.Color(255, 255, 255));
        jPanel15.setMinimumSize(new java.awt.Dimension(390, 0));
        jPanel15.setPreferredSize(new java.awt.Dimension(390, 162));
        jPanel15.setLayout(new java.awt.BorderLayout());

        jPanel37.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 0, 24));
        jPanel37.setOpaque(false);
        jPanel37.setPreferredSize(new java.awt.Dimension(91, 40));
        jPanel37.setLayout(new java.awt.BorderLayout());

        scanTerbaru.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        scanTerbaru.setForeground(new java.awt.Color(22, 32, 27));
        scanTerbaru.setText("Kehadiran Per Kelas");
        scanTerbaru.setPreferredSize(new java.awt.Dimension(159, 40));
        jPanel37.add(scanTerbaru, java.awt.BorderLayout.LINE_START);

        jButton1.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        jButton1.setForeground(new java.awt.Color(13, 59, 38));
        jButton1.setText("Lihat Semua");
        jButton1.setMargin(new java.awt.Insets(0, 8, 0, 8));
        jButton1.setPreferredSize(new java.awt.Dimension(114, 23));
        jButton1.addActionListener(this::jButton1ActionPerformed);
        jPanel37.add(jButton1, java.awt.BorderLayout.LINE_END);

        jPanel15.add(jPanel37, java.awt.BorderLayout.PAGE_START);

        jPanel39.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 24, 16, 24));
        jPanel39.setOpaque(false);
        jPanel39.setLayout(new java.awt.BorderLayout());

        jPanel40.setBackground(new java.awt.Color(255, 255, 255));
        jPanel40.setLayout(new java.awt.BorderLayout());

        container2scanterbaru.setOpaque(false);
        container2scanterbaru.setPreferredSize(new java.awt.Dimension(342, 128));
        container2scanterbaru.setLayout(new java.awt.GridLayout(2, 8));
        jPanel40.add(container2scanterbaru, java.awt.BorderLayout.PAGE_START);

        jPanel39.add(jPanel40, java.awt.BorderLayout.CENTER);

        jPanel15.add(jPanel39, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 0.413;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 8);
        pnlBarisBawah.add(jPanel15, gridBagConstraints);

        jPanel16.setBackground(new java.awt.Color(255, 255, 255));
        jPanel16.setMinimumSize(new java.awt.Dimension(552, 162));
        jPanel16.setPreferredSize(new java.awt.Dimension(552, 162));
        jPanel16.setLayout(new java.awt.BorderLayout());

        jLabel26.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        jLabel26.setForeground(new java.awt.Color(22, 32, 27));
        jLabel26.setText("Kehadiran Per Kelas");
        jLabel26.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 0, 24));
        jLabel26.setPreferredSize(new java.awt.Dimension(91, 40));
        jPanel16.add(jLabel26, java.awt.BorderLayout.PAGE_START);

        jPanel34.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 16, 24));
        jPanel34.setOpaque(false);
        jPanel34.setLayout(new java.awt.BorderLayout());

        containerCArdKehadiranPerKelas.setOpaque(false);
        containerCArdKehadiranPerKelas.setLayout(new java.awt.GridLayout(2, 3, 8, 8));
        jPanel34.add(containerCArdKehadiranPerKelas, java.awt.BorderLayout.CENTER);

        jPanel16.add(jPanel34, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 0.587;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 8, 0, 0);
        pnlBarisBawah.add(jPanel16, gridBagConstraints);

        jPanel35.add(pnlBarisBawah, java.awt.BorderLayout.CENTER);

        jPanel8.add(jPanel35, java.awt.BorderLayout.CENTER);

        jPanel1.add(jPanel8, java.awt.BorderLayout.CENTER);

        jPanel36.add(jPanel1, java.awt.BorderLayout.CENTER);

        scrolldashab.setViewportView(jPanel36);

        add(scrolldashab, "card2");
    }// </editor-fold>//GEN-END:initComponents

    private void btnMulaiScanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMulaiScanActionPerformed
        java.awt.Window window = javax.swing.SwingUtilities.getWindowAncestor(this);
        if (window instanceof views.MainFrame) {
            ((views.MainFrame) window).tampilkanScanQRPanel();
        }
    }//GEN-LAST:event_btnMulaiScanActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
          java.awt.Window window = javax.swing.SwingUtilities.getWindowAncestor(this);
        if (window instanceof views.MainFrame) {
            ((views.MainFrame) window).tampilkanHasilScan();
        }
    }//GEN-LAST:event_jButton1ActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel Sakit;
    private javax.swing.JProgressBar alphaBar;
    private javax.swing.JProgressBar barJumat;
    private javax.swing.JProgressBar barKamis;
    private javax.swing.JPanel barKehadiran;
    private javax.swing.JProgressBar barRabu;
    private javax.swing.JProgressBar barSabtu;
    private javax.swing.JProgressBar barSelasa;
    private javax.swing.JProgressBar barSenin;
    private javax.swing.JButton btnMulaiScan;
    private javax.swing.JPanel container2scanterbaru;
    private javax.swing.JPanel containerCArdKehadiranPerKelas;
    private javax.swing.JProgressBar hadirBar;
    private javax.swing.JLabel infoDashboard;
    private javax.swing.JProgressBar izinBar;
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel45;
    private javax.swing.JLabel jLabel46;
    private javax.swing.JLabel jLabel62;
    private javax.swing.JLabel jLabel66;
    private javax.swing.JLabel jLabel67;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel70;
    private javax.swing.JLabel jLabel71;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel13;
    private javax.swing.JPanel jPanel14;
    private javax.swing.JPanel jPanel15;
    private javax.swing.JPanel jPanel16;
    private javax.swing.JPanel jPanel17;
    private javax.swing.JPanel jPanel18;
    private javax.swing.JPanel jPanel19;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel20;
    private javax.swing.JPanel jPanel21;
    private javax.swing.JPanel jPanel22;
    private javax.swing.JPanel jPanel23;
    private javax.swing.JPanel jPanel24;
    private javax.swing.JPanel jPanel25;
    private javax.swing.JPanel jPanel26;
    private javax.swing.JPanel jPanel27;
    private javax.swing.JPanel jPanel28;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel30;
    private javax.swing.JPanel jPanel32;
    private javax.swing.JPanel jPanel33;
    private javax.swing.JPanel jPanel34;
    private javax.swing.JPanel jPanel35;
    private javax.swing.JPanel jPanel36;
    private javax.swing.JPanel jPanel37;
    private javax.swing.JPanel jPanel38;
    private javax.swing.JPanel jPanel39;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel40;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel57;
    private javax.swing.JPanel jPanel58;
    private javax.swing.JPanel jPanel59;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel60;
    private javax.swing.JPanel jPanel61;
    private javax.swing.JPanel jPanel62;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JLabel lblBelumPulang;
    private javax.swing.JLabel lblGakhadir;
    private javax.swing.JLabel lblHeader;
    private javax.swing.JLabel lblJUmlahAlpa;
    private javax.swing.JLabel lblJamTerlambat;
    private javax.swing.JLabel lblJumlahHadir;
    private javax.swing.JLabel lblJumlahIzin;
    private javax.swing.JLabel lblJumlahSakit;
    private javax.swing.JLabel lblJumlahSiswa;
    private javax.swing.JLabel lblPersenAlpa;
    private javax.swing.JLabel lblPersenHadir;
    private javax.swing.JLabel lblPersenIzin;
    private javax.swing.JLabel lblPersenSakit;
    private javax.swing.JLabel lblRekapStatusAbsen;
    private javax.swing.JLabel lblRombelAtauKelas;
    private javax.swing.JLabel lblSudahPulang;
    private javax.swing.JLabel lblhadir;
    private javax.swing.JLabel lblterlambat;
    private javax.swing.JLabel persenHadir;
    private javax.swing.JPanel pnlBarisAtas;
    private javax.swing.JPanel pnlBarisBawah;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlPresKehadiran;
    private javax.swing.JProgressBar sakitBar;
    private javax.swing.JLabel scanTerbaru;
    private javax.swing.JScrollPane scrolldashab;
    // End of variables declaration//GEN-END:variables
}
