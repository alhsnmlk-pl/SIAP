/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package views.ppdb;

import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.SwingUtilities;
import models.modelDashboardPPDB;
import views.component.RecentComponent;
import views.util.UiStyles;

/**
 *
 * @author Al
 */
public class DashboardPPDBPanel extends javax.swing.JPanel {

    private modelDashboardPPDB model;
    //private DecimalFormat df = new DecimalFormat("#,###");
    private DecimalFormat dfPersen = new DecimalFormat("#0.0");

    /**
     * Creates new form DashboardPPDB
     */
    public DashboardPPDBPanel() {
        initComponents();
        model = new modelDashboardPPDB();

        UiStyles.setSvgIcon(btnVerifPendaftar, "IconVerify.svg");
        UiStyles.setSvgIcon(jLabel1, "IconVerify.svg");
        UiStyles.setSvgIcon(jLabel4, "IconResult.svg");
        UiStyles.setSvgIcon(jLabel7, "IconCheck.svg");
        UiStyles.setSvgIcon(jLabel10, "IconX.svg");
        stylePanel();
        stylebBar();
        UiStyles.setPrimaryButton(btnVerifPendaftar);
        UiStyles.setSecondaryButton(btnUnduhLapPPDB);
        UiStyles.setSecondaryButton(btnLhtsemua);

        // load data dashboard
        loadDashboardData();
    }

    private void loadDashboardData() {
        SwingUtilities.invokeLater(() -> {
            tampilRingkasan();
            tampilKeterisian();
            tampilAsalSekolah();
            tampilPendaftarMingguan();
            tampilDistribusiStatus();
            tampilPendaftarTerbaru();
            tampilJadwalPPDB();
        });
    }

    private void tampilRingkasan() {
        modelDashboardPPDB ringkasan = model.tampilRingkasanPPDB();

        // total pendaftar
        lblTotalPendaftar.setText(String.valueOf(ringkasan.getTotalPendaftar()));

        // perbandingan minggu lalu
        int perbandingan = ringkasan.getPerbandinganMingguLalu();
        String prefix = perbandingan >= 0 ? "+" : "";
        lblPerbandinganMingguLalu.setText(prefix + perbandingan + " dari minggu lalu");

        // info periode
        if (ringkasan.getNamaTahun() != null) {
            infoPPDB.setText("Penerimaan Peserta Didik Baru — " + ringkasan.getNamaTahun());
        }

        // menunggu
        lblMenunggu.setText(String.valueOf(ringkasan.getMenunggu()));

        // diterima
        lblDiterima.setText(String.valueOf(ringkasan.getDiterima()));
        lblSIsaKuota.setText("Sisa kuota " + ringkasan.getSisaKuota() + " kursi");

        // ditolak
        lblDitolak.setText(String.valueOf(ringkasan.getDitolak()));
    }

    private void tampilKeterisian() {
        modelDashboardPPDB ringkasan = model.tampilRingkasanPPDB();

        // progress bar keterisian
        int persentase = (int) ringkasan.getPresentaseTerisi();
        progressTerisi.setValue(persentase);
        lblPersenTerisi.setText(dfPersen.format(ringkasan.getPresentaseTerisi()) + "%");

        // label keterangan
        lblJumalhDiterima.setText("Diterima " + ringkasan.getDiterima());
        lblSisaKuota.setText("Sisa " + ringkasan.getSisaKuota());
    }

    private void tampilAsalSekolah() {
        List<modelDashboardPPDB> daftarSekolah = model.tampilAsalSekolah();

        // reset tampilan
        asalSekolah1.setText("-");
        lblJumlahAsal1.setText("0");
        asalSekolah2.setText("-");
        lblJumlahAsal2.setText("0");
        asalSekolah3.setText("-");
        lblJumlahAsal3.setText("0");

        // isi data
        if (daftarSekolah.size() > 0) {
            asalSekolah1.setText(daftarSekolah.get(0).getNamaSekolah());
            lblJumlahAsal1.setText(String.valueOf(daftarSekolah.get(0).getJumlahPendaftar()));
        }
        if (daftarSekolah.size() > 1) {
            asalSekolah2.setText(daftarSekolah.get(1).getNamaSekolah());
            lblJumlahAsal2.setText(String.valueOf(daftarSekolah.get(1).getJumlahPendaftar()));
        }
        if (daftarSekolah.size() > 2) {
            asalSekolah3.setText(daftarSekolah.get(2).getNamaSekolah());
            lblJumlahAsal3.setText(String.valueOf(daftarSekolah.get(2).getJumlahPendaftar()));
        }
    }

    private void tampilPendaftarMingguan() {
        List<modelDashboardPPDB> daftarMingguan = model.tampilPendaftarMingguan();

        // array bar dan label
        javax.swing.JProgressBar[] bars = {
            barPendaftarHari1, barPendaftarHari2, barPendaftarHAri3,
            barPendaftarHari4, barPendaftarHari5, barPendaftarHari6
        };
        javax.swing.JLabel[] labels = {
            lblHari1, lblHari2, lblHari3, lblHari4, lblHari5, lblHari6
        };

        // cari nilai maksimum untuk normalisasi bar
        int maxValue = 1;
        for (modelDashboardPPDB data : daftarMingguan) {
            if (data.getJumlahPendaftar() > maxValue) {
                maxValue = data.getJumlahPendaftar();
            }
        }

        // reset semua bar
        for (int i = 0; i < bars.length; i++) {
            bars[i].setValue(0);

            // hitung tanggal untuk label
            LocalDate tanggal = LocalDate.now().minusDays(5 - i);
            labels[i].setText(tanggal.format(DateTimeFormatter.ofPattern("dd/MM")));
        }

        // isi data
        for (modelDashboardPPDB data : daftarMingguan) {
            int hari = data.getHari();
            int idx = hari - 1; // weekday dimulai dari 1 (senin)

            if (idx >= 0 && idx < bars.length) {
                int percentage = (int) ((data.getJumlahPendaftar() * 100.0) / maxValue);
                bars[idx].setValue(percentage);
            }
        }
    }

    private void tampilDistribusiStatus() {
        List<modelDashboardPPDB> distribusi = model.tampilDistribusiStatus();

        if (distribusi.isEmpty()) {
            return;
        }

        modelDashboardPPDB data = distribusi.get(0);

        int total = data.getTotalPendaftar();
        int kuota = data.getKuota();
        int sisaKuota = data.getSisaKuota();
        int menunggu = data.getMenunggu();
        int terverifikasi = data.getTerverifikasi();
        int diterima = data.getDiterima();
        int ditolak = data.getDitolak();

        // label jumlah
        lblJumlahMenunggu.setText(String.valueOf(menunggu));
        lblJumlahTerverifikasi.setText(String.valueOf(terverifikasi));
        lblJumlahDiterima.setText(String.valueOf(diterima));
        lblJumlahDitolak.setText(String.valueOf(ditolak));
        lblSisaKuota.setText(String.valueOf(sisaKuota)); // sesuaikan nama label

        // bar status: proporsi dari total pendaftar (0-100)
        setBar(progressMenunggu, menunggu, total);
        setBar(progresTerverifikasi, terverifikasi, total);
        setBar(progressDitolak, ditolak, total);

        // bar diterima: terhadap kuota
        progressDiterima.setMinimum(0);
        progressDiterima.setMaximum(Math.max(kuota, 1)); // hindari max = 0
        progressDiterima.setValue(Math.min(diterima, Math.max(kuota, 1)));

    }

// helper: hitung persen dengan aman
    private void setBar(javax.swing.JProgressBar bar, int nilai, int total) {
        bar.setMinimum(0);
        bar.setMaximum(100);
        int persen = (total == 0) ? 0 : (int) Math.round((nilai * 100.0) / total);
        bar.setValue(Math.min(persen, 100));
    }

    private void tampilPendaftarTerbaru() {
        List<modelDashboardPPDB> daftarLog = model.tampilLogPPDBTerbaru();
        List<RecentComponent.Item> items = new ArrayList<>();

        for (modelDashboardPPDB log : daftarLog) {
            // ambil inisial nama
            String nama = log.getNamaPendaftar();
            String inisial = getInisial(nama);

            // format detail
            String detail = log.getNamaSekolah() + " · " + formatTanggal(log.getTanggalDaftar());

            // konversi status
            RecentComponent.Status status = konversiStatus(log.getStatus());

            items.add(new RecentComponent.Item(inisial, nama, detail, status));
        }

        RecentComponent.populate(containerPendaftarTerbaru, items);
    }

    private void tampilJadwalPPDB() {
        List<modelDashboardPPDB> jadwal = model.tampilJadwalPPDB();

        // reset tampilan
        namaTahap1.setText("-");
        tglTahap1.setText("-");
        namaTahap2.setText("-");
        tglTahap2.setText("-");
        namaTahap3.setText("-");
        tglTahap3.setText("-");
        namaTahap4.setText("-");
        tglTahap4.setText("-");

        // isi data (maksimal 4 tahap)
        if (jadwal.size() > 0) {
            namaTahap1.setText(jadwal.get(0).getKegiatan());
            tglTahap1.setText(jadwal.get(0).getMulai() + " - " + jadwal.get(0).getSelesai());
        }
        if (jadwal.size() > 1) {
            namaTahap2.setText(jadwal.get(1).getNamaSekolah());
            tglTahap2.setText(jadwal.get(1).getTanggalDaftar() + " - " + jadwal.get(1).getWaktuUpdate());
        }
        if (jadwal.size() > 2) {
            namaTahap3.setText(jadwal.get(2).getNamaSekolah());
            tglTahap3.setText(jadwal.get(2).getTanggalDaftar() + " - " + jadwal.get(2).getWaktuUpdate());
        }
        if (jadwal.size() > 3) {
            namaTahap4.setText(jadwal.get(3).getNamaSekolah());
            tglTahap4.setText(jadwal.get(3).getTanggalDaftar() + " - " + jadwal.get(3).getWaktuUpdate());
        }
    }

    private String getInisial(String namaLengkap) {
        if (namaLengkap == null || namaLengkap.isEmpty()) {
            return "?";
        }

        String[] parts = namaLengkap.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        } else {
            return (parts[0].charAt(0) + "" + parts[1].charAt(0)).toUpperCase();
        }
    }

    private String formatTanggal(String tanggal) {
        if (tanggal == null) {
            return "";
        }

        try {
            // parsing dari format database (yyyy-mm-dd hh:mm:ss)
            // DateTimeFormatter inputFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            DateTimeFormatter outputFormat = DateTimeFormatter.ofPattern("dd MMM yyyy");
            LocalDate date = LocalDate.parse(tanggal.substring(0, 10), DateTimeFormatter.ISO_LOCAL_DATE);
            return date.format(outputFormat);
        } catch (Exception e) {
            return tanggal;
        }
    }

    private RecentComponent.Status konversiStatus(String status) {
        switch (status) {
            case "Menunggu":
                return RecentComponent.Status.MENUNGGU_VERIFIKASI;
            case "Terverifikasi":
                return RecentComponent.Status.TERVERIFIKASI;
            case "Diterima":
                return RecentComponent.Status.DITERIMA;
            case "Ditolak":
                return RecentComponent.Status.DITOLAK;
            default:
                return RecentComponent.Status.MENUNGGU_VERIFIKASI;
        }
    }

    public void refreshData() {
        loadDashboardData();
    }

    private void stylePanel() {
        javax.swing.JPanel[] jPanels = {jPanel3, jPanel4, jPanel5, jPanel6};
        for (javax.swing.JPanel pnl : jPanels) {
            UiStyles.setRoundedPanel(pnl, 16, 16, 16, 16, 48, "#ECEDEB", 1f);
        }

        javax.swing.JPanel[] jPanels2 = {jPanel12, jPanel13, jPanel14, jPanel15, jPanel9, jPanel10};
        for (javax.swing.JPanel pnl : jPanels2) {
            UiStyles.setRoundedPanel(pnl, 0, 0, 0, 0, 48, "#ECEDEB", 1f);
        }

        javax.swing.JPanel[] jPanels3 = {cardTahap1, cardTahap2, cardTahap3, carTahap4};
        for (javax.swing.JPanel pnl : jPanels3) {
            UiStyles.setRoundedPanel(pnl, 6, 16, 6, 16, 32, "#ECEDEB", 0f);
        }

        UiStyles.setRoundedPanel(jPanel40, 0, 8, 0, 8, 32, "#ECEDEB", 1f);
    }

    private void stylebBar() {
        // atur bentuk bar di dashboard
        javax.swing.JProgressBar[] progressBars = {barPendaftarHari1, barPendaftarHari2, barPendaftarHAri3,
            barPendaftarHari4, barPendaftarHari5, barPendaftarHari6, progressTerisi,
            progressMenunggu, progresTerverifikasi, progressDiterima, progressDitolak};

        for (javax.swing.JProgressBar bar : progressBars) {
            bar.putClientProperty("FlatLaf.style", "arc: 100");
        }

    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        scrolldashab = new javax.swing.JScrollPane();
        jPanel36 = new javax.swing.JPanel();
        pnlHeader = new javax.swing.JPanel();
        lblHeader = new javax.swing.JLabel();
        infoPPDB = new javax.swing.JLabel();
        btnUnduhLapPPDB = new javax.swing.JButton();
        btnVerifPendaftar = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        lblPerbandinganMingguLalu = new javax.swing.JLabel();
        lblTotalPendaftar = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        lblMenunggu = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        lblDiterima = new javax.swing.JLabel();
        lblSIsaKuota = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();
        lblDitolak = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jPanel8 = new javax.swing.JPanel();
        jPanel7 = new javax.swing.JPanel();
        jPanel9 = new javax.swing.JPanel();
        jLabel23 = new javax.swing.JLabel();
        jPanel31 = new javax.swing.JPanel();
        jPanel32 = new javax.swing.JPanel();
        jPanel33 = new javax.swing.JPanel();
        lblPersenTerisi = new javax.swing.JLabel();
        jLabel24 = new javax.swing.JLabel();
        jPanel34 = new javax.swing.JPanel();
        jPanel35 = new javax.swing.JPanel();
        progressTerisi = new javax.swing.JProgressBar();
        pnlPresKehadiran = new javax.swing.JPanel();
        lblJumalhDiterima = new javax.swing.JLabel();
        lblSisaKuota = new javax.swing.JLabel();
        jPanel10 = new javax.swing.JPanel();
        jLabel26 = new javax.swing.JLabel();
        jPanel43 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jPanel48 = new javax.swing.JPanel();
        jPanel44 = new javax.swing.JPanel();
        asalSekolah1 = new javax.swing.JLabel();
        lblJumlahAsal1 = new javax.swing.JLabel();
        jPanel51 = new javax.swing.JPanel();
        asalSekolah2 = new javax.swing.JLabel();
        lblJumlahAsal2 = new javax.swing.JLabel();
        jPanel52 = new javax.swing.JPanel();
        asalSekolah3 = new javax.swing.JLabel();
        lblJumlahAsal3 = new javax.swing.JLabel();
        jPanel11 = new javax.swing.JPanel();
        jPanel12 = new javax.swing.JPanel();
        jLabel16 = new javax.swing.JLabel();
        jPanel16 = new javax.swing.JPanel();
        jPanel17 = new javax.swing.JPanel();
        jPanel18 = new javax.swing.JPanel();
        lblHari1 = new javax.swing.JLabel();
        jPanel21 = new javax.swing.JPanel();
        barPendaftarHari1 = new javax.swing.JProgressBar();
        jPanel19 = new javax.swing.JPanel();
        lblHari2 = new javax.swing.JLabel();
        jPanel22 = new javax.swing.JPanel();
        barPendaftarHari2 = new javax.swing.JProgressBar();
        jPanel20 = new javax.swing.JPanel();
        lblHari3 = new javax.swing.JLabel();
        jPanel23 = new javax.swing.JPanel();
        barPendaftarHAri3 = new javax.swing.JProgressBar();
        jPanel24 = new javax.swing.JPanel();
        lblHari4 = new javax.swing.JLabel();
        jPanel25 = new javax.swing.JPanel();
        barPendaftarHari4 = new javax.swing.JProgressBar();
        jPanel26 = new javax.swing.JPanel();
        lblHari5 = new javax.swing.JLabel();
        jPanel27 = new javax.swing.JPanel();
        barPendaftarHari5 = new javax.swing.JProgressBar();
        jPanel28 = new javax.swing.JPanel();
        lblHari6 = new javax.swing.JLabel();
        jPanel29 = new javax.swing.JPanel();
        barPendaftarHari6 = new javax.swing.JProgressBar();
        jPanel13 = new javax.swing.JPanel();
        jPanel37 = new javax.swing.JPanel();
        jLabel61 = new javax.swing.JLabel();
        btnLhtsemua = new javax.swing.JButton();
        jPanel39 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        containerPendaftarTerbaru = new javax.swing.JPanel();
        recentComponent2 = new views.component.RecentComponent();
        jPanel14 = new javax.swing.JPanel();
        jLabel28 = new javax.swing.JLabel();
        jPanel45 = new javax.swing.JPanel();
        jPanel53 = new javax.swing.JPanel();
        jPanel47 = new javax.swing.JPanel();
        jLabel43 = new javax.swing.JLabel();
        lblJumlahMenunggu = new javax.swing.JLabel();
        jPanel54 = new javax.swing.JPanel();
        progressMenunggu = new javax.swing.JProgressBar();
        jPanel55 = new javax.swing.JPanel();
        jLabel45 = new javax.swing.JLabel();
        lblJumlahTerverifikasi = new javax.swing.JLabel();
        jPanel56 = new javax.swing.JPanel();
        progresTerverifikasi = new javax.swing.JProgressBar();
        jPanel57 = new javax.swing.JPanel();
        jLabel47 = new javax.swing.JLabel();
        lblJumlahDiterima = new javax.swing.JLabel();
        jPanel58 = new javax.swing.JPanel();
        progressDiterima = new javax.swing.JProgressBar();
        jPanel59 = new javax.swing.JPanel();
        jLabel49 = new javax.swing.JLabel();
        lblJumlahDitolak = new javax.swing.JLabel();
        jPanel60 = new javax.swing.JPanel();
        progressDitolak = new javax.swing.JProgressBar();
        jPanel15 = new javax.swing.JPanel();
        jPanel38 = new javax.swing.JPanel();
        jLabel27 = new javax.swing.JLabel();
        jPanel40 = new javax.swing.JPanel();
        jLabel15 = new javax.swing.JLabel();
        jPanel41 = new javax.swing.JPanel();
        cardTahap1 = new javax.swing.JPanel();
        tglTahap1 = new javax.swing.JLabel();
        namaTahap1 = new javax.swing.JLabel();
        cardTahap2 = new javax.swing.JPanel();
        tglTahap2 = new javax.swing.JLabel();
        namaTahap2 = new javax.swing.JLabel();
        cardTahap3 = new javax.swing.JPanel();
        tglTahap3 = new javax.swing.JLabel();
        namaTahap3 = new javax.swing.JLabel();
        carTahap4 = new javax.swing.JPanel();
        tglTahap4 = new javax.swing.JLabel();
        namaTahap4 = new javax.swing.JLabel();

        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(958, 582));
        setLayout(new java.awt.CardLayout());

        scrolldashab.setBackground(new java.awt.Color(0, 0, 0));
        scrolldashab.setBorder(null);
        scrolldashab.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        jPanel36.setBackground(new java.awt.Color(246, 247, 245));
        jPanel36.setLayout(new java.awt.BorderLayout());

        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 16, 0));
        pnlHeader.setMinimumSize(new java.awt.Dimension(958, 69));
        pnlHeader.setOpaque(false);

        lblHeader.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 20)); // NOI18N
        lblHeader.setForeground(new java.awt.Color(22, 32, 27));
        lblHeader.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHeader.setText("Dashboard PPDB");
        lblHeader.setMaximumSize(new java.awt.Dimension(627, 25));
        lblHeader.setMinimumSize(new java.awt.Dimension(627, 25));
        lblHeader.setPreferredSize(new java.awt.Dimension(627, 25));

        infoPPDB.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        infoPPDB.setForeground(new java.awt.Color(102, 112, 107));
        infoPPDB.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        infoPPDB.setText("Penerimaan Peserta Didik Baru — Tahun Pelajaran 2026/2027");
        infoPPDB.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 0, 0));
        infoPPDB.setMaximumSize(new java.awt.Dimension(627, 28));
        infoPPDB.setMinimumSize(new java.awt.Dimension(627, 28));
        infoPPDB.setPreferredSize(new java.awt.Dimension(627, 28));

        btnUnduhLapPPDB.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnUnduhLapPPDB.setForeground(new java.awt.Color(20, 77, 50));
        btnUnduhLapPPDB.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/IconDownload.png"))); // NOI18N
        btnUnduhLapPPDB.setText("Laporan PPDB");
        btnUnduhLapPPDB.setIconTextGap(8);
        btnUnduhLapPPDB.setMargin(new java.awt.Insets(0, 16, 0, 16));
        btnUnduhLapPPDB.setMaximumSize(new java.awt.Dimension(130, 40));
        btnUnduhLapPPDB.setMinimumSize(new java.awt.Dimension(130, 40));
        btnUnduhLapPPDB.setPreferredSize(new java.awt.Dimension(130, 40));
        btnUnduhLapPPDB.addActionListener(this::btnUnduhLapPPDBActionPerformed);

        btnVerifPendaftar.setBackground(new java.awt.Color(20, 77, 50));
        btnVerifPendaftar.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnVerifPendaftar.setForeground(new java.awt.Color(255, 255, 255));
        btnVerifPendaftar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/dataPendaftarAktif.png"))); // NOI18N
        btnVerifPendaftar.setText("Verifikasi Pendaftar");
        btnVerifPendaftar.setIconTextGap(8);
        btnVerifPendaftar.setMargin(new java.awt.Insets(0, 16, 0, 16));
        btnVerifPendaftar.setMaximumSize(new java.awt.Dimension(130, 40));
        btnVerifPendaftar.setMinimumSize(new java.awt.Dimension(130, 40));
        btnVerifPendaftar.setPreferredSize(new java.awt.Dimension(130, 40));
        btnVerifPendaftar.addActionListener(this::btnVerifPendaftarActionPerformed);

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lblHeader, javax.swing.GroupLayout.PREFERRED_SIZE, 465, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(infoPPDB, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 142, Short.MAX_VALUE)
                .addComponent(btnVerifPendaftar, javax.swing.GroupLayout.PREFERRED_SIZE, 188, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(btnUnduhLapPPDB, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnUnduhLapPPDB, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnVerifPendaftar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlHeaderLayout.createSequentialGroup()
                        .addComponent(lblHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, 0)
                        .addComponent(infoPPDB, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(0, 0, Short.MAX_VALUE))
        );

        jPanel36.add(pnlHeader, java.awt.BorderLayout.PAGE_START);

        jPanel1.setOpaque(false);
        jPanel1.setLayout(new java.awt.BorderLayout());

        jPanel2.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 16, 0));
        jPanel2.setMinimumSize(new java.awt.Dimension(958, 135));
        jPanel2.setOpaque(false);
        jPanel2.setPreferredSize(new java.awt.Dimension(958, 135));
        jPanel2.setLayout(new java.awt.GridLayout(1, 4, 16, 16));

        jPanel3.setBackground(new java.awt.Color(20, 77, 50));
        jPanel3.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        jPanel3.setLayout(new java.awt.BorderLayout());

        jLabel1.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 14)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/IconVerify.png"))); // NOI18N
        jLabel1.setText("Total Pendaftar");
        jLabel1.setIconTextGap(8);
        jLabel1.setMinimumSize(new java.awt.Dimension(37, 24));
        jLabel1.setPreferredSize(new java.awt.Dimension(37, 24));
        jPanel3.add(jLabel1, java.awt.BorderLayout.PAGE_START);

        lblPerbandinganMingguLalu.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        lblPerbandinganMingguLalu.setForeground(new java.awt.Color(255, 255, 255));
        lblPerbandinganMingguLalu.setText("+9 dari minggu lalu");
        lblPerbandinganMingguLalu.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));
        jPanel3.add(lblPerbandinganMingguLalu, java.awt.BorderLayout.PAGE_END);

        lblTotalPendaftar.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 28)); // NOI18N
        lblTotalPendaftar.setForeground(new java.awt.Color(255, 255, 255));
        lblTotalPendaftar.setText("72");
        lblTotalPendaftar.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));
        jPanel3.add(lblTotalPendaftar, java.awt.BorderLayout.CENTER);

        jPanel2.add(jPanel3);

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        jPanel4.setLayout(new java.awt.BorderLayout());

        jLabel4.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 14)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(22, 32, 27));
        jLabel4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/IconResult.png"))); // NOI18N
        jLabel4.setText("Menunggu");
        jLabel4.setIconTextGap(8);
        jLabel4.setMinimumSize(new java.awt.Dimension(37, 24));
        jLabel4.setPreferredSize(new java.awt.Dimension(37, 24));
        jPanel4.add(jLabel4, java.awt.BorderLayout.PAGE_START);

        lblMenunggu.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 28)); // NOI18N
        lblMenunggu.setForeground(new java.awt.Color(22, 32, 27));
        lblMenunggu.setText("18");
        lblMenunggu.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));
        jPanel4.add(lblMenunggu, java.awt.BorderLayout.CENTER);

        jLabel6.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(34, 118, 75));
        jLabel6.setText("perlu dicek berkasnya");
        jLabel6.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));
        jPanel4.add(jLabel6, java.awt.BorderLayout.PAGE_END);

        jPanel2.add(jPanel4);

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));
        jPanel5.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        jPanel5.setLayout(new java.awt.BorderLayout());

        jLabel7.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 14)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(22, 32, 27));
        jLabel7.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/IconCheck.png"))); // NOI18N
        jLabel7.setText("Diterima");
        jLabel7.setIconTextGap(8);
        jLabel7.setMinimumSize(new java.awt.Dimension(37, 24));
        jLabel7.setPreferredSize(new java.awt.Dimension(37, 24));
        jPanel5.add(jLabel7, java.awt.BorderLayout.PAGE_START);

        lblDiterima.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 28)); // NOI18N
        lblDiterima.setForeground(new java.awt.Color(22, 32, 27));
        lblDiterima.setText("27");
        lblDiterima.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));
        jPanel5.add(lblDiterima, java.awt.BorderLayout.CENTER);

        lblSIsaKuota.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        lblSIsaKuota.setForeground(new java.awt.Color(34, 118, 75));
        lblSIsaKuota.setText("Sisa kuota 93 kursi");
        lblSIsaKuota.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));
        jPanel5.add(lblSIsaKuota, java.awt.BorderLayout.PAGE_END);

        jPanel2.add(jPanel5);

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));
        jPanel6.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        jPanel6.setLayout(new java.awt.BorderLayout());

        jLabel10.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 14)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(22, 32, 27));
        jLabel10.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/IconX.png"))); // NOI18N
        jLabel10.setText("Ditolak");
        jLabel10.setIconTextGap(8);
        jLabel10.setMinimumSize(new java.awt.Dimension(37, 24));
        jLabel10.setPreferredSize(new java.awt.Dimension(37, 24));
        jPanel6.add(jLabel10, java.awt.BorderLayout.PAGE_START);

        lblDitolak.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 28)); // NOI18N
        lblDitolak.setForeground(new java.awt.Color(22, 32, 27));
        lblDitolak.setText("3");
        lblDitolak.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));
        jPanel6.add(lblDitolak, java.awt.BorderLayout.CENTER);

        jLabel12.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(34, 118, 75));
        jLabel12.setText("Data Tidak Valid");
        jLabel12.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));
        jPanel6.add(jLabel12, java.awt.BorderLayout.PAGE_END);

        jPanel2.add(jPanel6);

        jPanel1.add(jPanel2, java.awt.BorderLayout.PAGE_START);

        jPanel8.setMaximumSize(new java.awt.Dimension(958, 378));
        jPanel8.setOpaque(false);
        jPanel8.setLayout(new java.awt.BorderLayout(16, 16));

        jPanel7.setBackground(new java.awt.Color(255, 255, 255));
        jPanel7.setOpaque(false);
        jPanel7.setPreferredSize(new java.awt.Dimension(227, 378));
        jPanel7.setLayout(new java.awt.GridLayout(2, 0, 16, 16));

        jPanel9.setBackground(new java.awt.Color(255, 255, 255));
        jPanel9.setLayout(new java.awt.BorderLayout());

        jLabel23.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        jLabel23.setForeground(new java.awt.Color(22, 32, 27));
        jLabel23.setText("Keterisian Kuota");
        jLabel23.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 0, 24));
        jLabel23.setPreferredSize(new java.awt.Dimension(91, 40));
        jPanel9.add(jLabel23, java.awt.BorderLayout.PAGE_START);

        jPanel31.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 24, 24, 24));
        jPanel31.setOpaque(false);
        jPanel31.setLayout(new java.awt.BorderLayout());

        jPanel32.setOpaque(false);
        jPanel32.setLayout(new java.awt.BorderLayout());

        jPanel33.setOpaque(false);
        jPanel33.setPreferredSize(new java.awt.Dimension(260, 32));
        jPanel33.setLayout(new java.awt.BorderLayout(8, 16));

        lblPersenTerisi.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 28)); // NOI18N
        lblPersenTerisi.setText("100%");
        jPanel33.add(lblPersenTerisi, java.awt.BorderLayout.LINE_START);

        jLabel24.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        jLabel24.setForeground(new java.awt.Color(102, 112, 107));
        jLabel24.setText("Terisi");
        jLabel24.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM);
        jPanel33.add(jLabel24, java.awt.BorderLayout.CENTER);

        jPanel32.add(jPanel33, java.awt.BorderLayout.PAGE_START);

        jPanel34.setOpaque(false);

        jPanel35.setOpaque(false);
        jPanel35.setPreferredSize(new java.awt.Dimension(146, 16));
        jPanel35.setLayout(new java.awt.CardLayout());

        progressTerisi.setBackground(new java.awt.Color(246, 247, 245));
        progressTerisi.setForeground(new java.awt.Color(20, 77, 50));
        progressTerisi.setValue(50);
        progressTerisi.setBorderPainted(false);
        progressTerisi.setPreferredSize(new java.awt.Dimension(146, 24));
        jPanel35.add(progressTerisi, "card2");

        javax.swing.GroupLayout jPanel34Layout = new javax.swing.GroupLayout(jPanel34);
        jPanel34.setLayout(jPanel34Layout);
        jPanel34Layout.setHorizontalGroup(
            jPanel34Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 179, Short.MAX_VALUE)
            .addGroup(jPanel34Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel34Layout.createSequentialGroup()
                    .addGap(0, 0, 0)
                    .addComponent(jPanel35, javax.swing.GroupLayout.DEFAULT_SIZE, 179, Short.MAX_VALUE)
                    .addGap(0, 0, 0)))
        );
        jPanel34Layout.setVerticalGroup(
            jPanel34Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 48, Short.MAX_VALUE)
            .addGroup(jPanel34Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel34Layout.createSequentialGroup()
                    .addGap(16, 16, 16)
                    .addComponent(jPanel35, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(16, 16, 16)))
        );

        jPanel32.add(jPanel34, java.awt.BorderLayout.CENTER);

        jPanel31.add(jPanel32, java.awt.BorderLayout.PAGE_START);

        pnlPresKehadiran.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        pnlPresKehadiran.setOpaque(false);

        lblJumalhDiterima.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        lblJumalhDiterima.setForeground(new java.awt.Color(22, 32, 27));
        lblJumalhDiterima.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/dotsGreen.png"))); // NOI18N
        lblJumalhDiterima.setText("Diterima 100");
        lblJumalhDiterima.setIconTextGap(8);

        lblSisaKuota.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        lblSisaKuota.setForeground(new java.awt.Color(102, 112, 107));
        lblSisaKuota.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblSisaKuota.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/dotsGrey.png"))); // NOI18N
        lblSisaKuota.setText("sisa 100");
        lblSisaKuota.setToolTipText("");
        lblSisaKuota.setIconTextGap(8);

        javax.swing.GroupLayout pnlPresKehadiranLayout = new javax.swing.GroupLayout(pnlPresKehadiran);
        pnlPresKehadiran.setLayout(pnlPresKehadiranLayout);
        pnlPresKehadiranLayout.setHorizontalGroup(
            pnlPresKehadiranLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPresKehadiranLayout.createSequentialGroup()
                .addComponent(lblJumalhDiterima, javax.swing.GroupLayout.DEFAULT_SIZE, 98, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblSisaKuota, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0))
        );
        pnlPresKehadiranLayout.setVerticalGroup(
            pnlPresKehadiranLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblJumalhDiterima, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addComponent(lblSisaKuota, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        jPanel31.add(pnlPresKehadiran, java.awt.BorderLayout.CENTER);

        jPanel9.add(jPanel31, java.awt.BorderLayout.CENTER);

        jPanel7.add(jPanel9);

        jPanel10.setBackground(new java.awt.Color(255, 255, 255));
        jPanel10.setLayout(new java.awt.BorderLayout());

        jLabel26.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        jLabel26.setForeground(new java.awt.Color(22, 32, 27));
        jLabel26.setText("Asal Sekolah");
        jLabel26.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 0, 24));
        jLabel26.setPreferredSize(new java.awt.Dimension(91, 40));
        jPanel10.add(jLabel26, java.awt.BorderLayout.PAGE_START);

        jPanel43.setBackground(new java.awt.Color(255, 255, 255));
        jPanel43.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 16, 24));
        jPanel43.setOpaque(false);
        jPanel43.setLayout(new java.awt.CardLayout());

        jScrollPane2.setBorder(null);
        jScrollPane2.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        jPanel48.setBackground(new java.awt.Color(255, 255, 255));
        jPanel48.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 16));

        jPanel44.setOpaque(false);
        jPanel44.setLayout(new java.awt.BorderLayout());

        asalSekolah1.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        asalSekolah1.setForeground(new java.awt.Color(102, 112, 107));
        asalSekolah1.setText("SDN Kepel II");
        asalSekolah1.setToolTipText("");
        asalSekolah1.setPreferredSize(new java.awt.Dimension(112, 16));
        jPanel44.add(asalSekolah1, java.awt.BorderLayout.LINE_START);

        lblJumlahAsal1.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 14)); // NOI18N
        lblJumlahAsal1.setText("999");
        lblJumlahAsal1.setToolTipText("");
        jPanel44.add(lblJumlahAsal1, java.awt.BorderLayout.LINE_END);

        jPanel51.setOpaque(false);
        jPanel51.setLayout(new java.awt.BorderLayout());

        asalSekolah2.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        asalSekolah2.setForeground(new java.awt.Color(102, 112, 107));
        asalSekolah2.setText("SDN Kepel II");
        asalSekolah2.setPreferredSize(new java.awt.Dimension(112, 16));
        jPanel51.add(asalSekolah2, java.awt.BorderLayout.LINE_START);

        lblJumlahAsal2.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 14)); // NOI18N
        lblJumlahAsal2.setText("999");
        jPanel51.add(lblJumlahAsal2, java.awt.BorderLayout.LINE_END);

        jPanel52.setOpaque(false);
        jPanel52.setLayout(new java.awt.BorderLayout());

        asalSekolah3.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        asalSekolah3.setForeground(new java.awt.Color(102, 112, 107));
        asalSekolah3.setText("SDN Kepel II");
        asalSekolah3.setPreferredSize(new java.awt.Dimension(112, 16));
        jPanel52.add(asalSekolah3, java.awt.BorderLayout.LINE_START);

        lblJumlahAsal3.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 14)); // NOI18N
        lblJumlahAsal3.setText("999");
        jPanel52.add(lblJumlahAsal3, java.awt.BorderLayout.LINE_END);

        javax.swing.GroupLayout jPanel48Layout = new javax.swing.GroupLayout(jPanel48);
        jPanel48.setLayout(jPanel48Layout);
        jPanel48Layout.setHorizontalGroup(
            jPanel48Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel44, javax.swing.GroupLayout.PREFERRED_SIZE, 163, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addComponent(jPanel51, javax.swing.GroupLayout.PREFERRED_SIZE, 163, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addComponent(jPanel52, javax.swing.GroupLayout.PREFERRED_SIZE, 163, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        jPanel48Layout.setVerticalGroup(
            jPanel48Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel48Layout.createSequentialGroup()
                .addComponent(jPanel44, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(jPanel51, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(jPanel52, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        jScrollPane2.setViewportView(jPanel48);

        jPanel43.add(jScrollPane2, "card2");

        jPanel10.add(jPanel43, java.awt.BorderLayout.CENTER);

        jPanel7.add(jPanel10);

        jPanel8.add(jPanel7, java.awt.BorderLayout.LINE_END);

        jPanel11.setOpaque(false);
        jPanel11.setLayout(new java.awt.GridLayout(2, 2, 16, 16));

        jPanel12.setBackground(new java.awt.Color(255, 255, 255));
        jPanel12.setPreferredSize(new java.awt.Dimension(200, 181));
        jPanel12.setLayout(new java.awt.BorderLayout());

        jLabel16.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        jLabel16.setForeground(new java.awt.Color(22, 32, 27));
        jLabel16.setText("Pendaftar Per Hari");
        jLabel16.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 0, 24));
        jLabel16.setPreferredSize(new java.awt.Dimension(91, 40));
        jPanel12.add(jLabel16, java.awt.BorderLayout.PAGE_START);

        jPanel16.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 16, 24));
        jPanel16.setOpaque(false);
        jPanel16.setPreferredSize(new java.awt.Dimension(630, 156));
        jPanel16.setLayout(new java.awt.CardLayout());

        jPanel17.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        jPanel17.setOpaque(false);
        jPanel17.setLayout(new java.awt.GridLayout(1, 6, 8, 8));

        jPanel18.setOpaque(false);
        jPanel18.setLayout(new java.awt.BorderLayout(0, 8));

        lblHari1.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        lblHari1.setForeground(new java.awt.Color(102, 112, 107));
        lblHari1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblHari1.setText("30/12");
        jPanel18.add(lblHari1, java.awt.BorderLayout.PAGE_END);

        jPanel21.setBackground(new java.awt.Color(20, 77, 50));
        jPanel21.setOpaque(false);

        barPendaftarHari1.setBackground(new java.awt.Color(255, 255, 255));
        barPendaftarHari1.setForeground(new java.awt.Color(20, 77, 50));
        barPendaftarHari1.setOrientation(1);
        barPendaftarHari1.setValue(100);

        javax.swing.GroupLayout jPanel21Layout = new javax.swing.GroupLayout(jPanel21);
        jPanel21.setLayout(jPanel21Layout);
        jPanel21Layout.setHorizontalGroup(
            jPanel21Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel21Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(barPendaftarHari1, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel21Layout.setVerticalGroup(
            jPanel21Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(barPendaftarHari1, javax.swing.GroupLayout.DEFAULT_SIZE, 85, Short.MAX_VALUE)
        );

        jPanel18.add(jPanel21, java.awt.BorderLayout.CENTER);

        jPanel17.add(jPanel18);

        jPanel19.setOpaque(false);
        jPanel19.setLayout(new java.awt.BorderLayout(0, 8));

        lblHari2.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        lblHari2.setForeground(new java.awt.Color(102, 112, 107));
        lblHari2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblHari2.setText("30/12");
        jPanel19.add(lblHari2, java.awt.BorderLayout.PAGE_END);

        jPanel22.setBackground(new java.awt.Color(20, 77, 50));
        jPanel22.setOpaque(false);

        barPendaftarHari2.setBackground(new java.awt.Color(255, 255, 255));
        barPendaftarHari2.setForeground(new java.awt.Color(20, 77, 50));
        barPendaftarHari2.setOrientation(1);
        barPendaftarHari2.setValue(20);

        javax.swing.GroupLayout jPanel22Layout = new javax.swing.GroupLayout(jPanel22);
        jPanel22.setLayout(jPanel22Layout);
        jPanel22Layout.setHorizontalGroup(
            jPanel22Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel22Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(barPendaftarHari2, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel22Layout.setVerticalGroup(
            jPanel22Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(barPendaftarHari2, javax.swing.GroupLayout.DEFAULT_SIZE, 85, Short.MAX_VALUE)
        );

        jPanel19.add(jPanel22, java.awt.BorderLayout.CENTER);

        jPanel17.add(jPanel19);

        jPanel20.setOpaque(false);
        jPanel20.setLayout(new java.awt.BorderLayout(0, 8));

        lblHari3.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        lblHari3.setForeground(new java.awt.Color(102, 112, 107));
        lblHari3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblHari3.setText("30/12");
        jPanel20.add(lblHari3, java.awt.BorderLayout.PAGE_END);

        jPanel23.setBackground(new java.awt.Color(20, 77, 50));
        jPanel23.setOpaque(false);

        barPendaftarHAri3.setBackground(new java.awt.Color(255, 255, 255));
        barPendaftarHAri3.setForeground(new java.awt.Color(20, 77, 50));
        barPendaftarHAri3.setOrientation(1);
        barPendaftarHAri3.setValue(50);

        javax.swing.GroupLayout jPanel23Layout = new javax.swing.GroupLayout(jPanel23);
        jPanel23.setLayout(jPanel23Layout);
        jPanel23Layout.setHorizontalGroup(
            jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel23Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(barPendaftarHAri3, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel23Layout.setVerticalGroup(
            jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(barPendaftarHAri3, javax.swing.GroupLayout.DEFAULT_SIZE, 85, Short.MAX_VALUE)
        );

        jPanel20.add(jPanel23, java.awt.BorderLayout.CENTER);

        jPanel17.add(jPanel20);

        jPanel24.setOpaque(false);
        jPanel24.setLayout(new java.awt.BorderLayout(0, 8));

        lblHari4.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        lblHari4.setForeground(new java.awt.Color(102, 112, 107));
        lblHari4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblHari4.setText("30/12");
        jPanel24.add(lblHari4, java.awt.BorderLayout.PAGE_END);

        jPanel25.setBackground(new java.awt.Color(20, 77, 50));
        jPanel25.setOpaque(false);

        barPendaftarHari4.setBackground(new java.awt.Color(255, 255, 255));
        barPendaftarHari4.setForeground(new java.awt.Color(20, 77, 50));
        barPendaftarHari4.setOrientation(1);
        barPendaftarHari4.setValue(50);

        javax.swing.GroupLayout jPanel25Layout = new javax.swing.GroupLayout(jPanel25);
        jPanel25.setLayout(jPanel25Layout);
        jPanel25Layout.setHorizontalGroup(
            jPanel25Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel25Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(barPendaftarHari4, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel25Layout.setVerticalGroup(
            jPanel25Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(barPendaftarHari4, javax.swing.GroupLayout.DEFAULT_SIZE, 85, Short.MAX_VALUE)
        );

        jPanel24.add(jPanel25, java.awt.BorderLayout.CENTER);

        jPanel17.add(jPanel24);

        jPanel26.setOpaque(false);
        jPanel26.setLayout(new java.awt.BorderLayout(0, 8));

        lblHari5.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        lblHari5.setForeground(new java.awt.Color(102, 112, 107));
        lblHari5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblHari5.setText("30/12");
        jPanel26.add(lblHari5, java.awt.BorderLayout.PAGE_END);

        jPanel27.setBackground(new java.awt.Color(20, 77, 50));
        jPanel27.setOpaque(false);

        barPendaftarHari5.setBackground(new java.awt.Color(255, 255, 255));
        barPendaftarHari5.setForeground(new java.awt.Color(20, 77, 50));
        barPendaftarHari5.setOrientation(1);
        barPendaftarHari5.setValue(50);

        javax.swing.GroupLayout jPanel27Layout = new javax.swing.GroupLayout(jPanel27);
        jPanel27.setLayout(jPanel27Layout);
        jPanel27Layout.setHorizontalGroup(
            jPanel27Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel27Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(barPendaftarHari5, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel27Layout.setVerticalGroup(
            jPanel27Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(barPendaftarHari5, javax.swing.GroupLayout.DEFAULT_SIZE, 85, Short.MAX_VALUE)
        );

        jPanel26.add(jPanel27, java.awt.BorderLayout.CENTER);

        jPanel17.add(jPanel26);

        jPanel28.setOpaque(false);
        jPanel28.setLayout(new java.awt.BorderLayout(0, 8));

        lblHari6.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        lblHari6.setForeground(new java.awt.Color(102, 112, 107));
        lblHari6.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblHari6.setText("30/12");
        jPanel28.add(lblHari6, java.awt.BorderLayout.PAGE_END);

        jPanel29.setBackground(new java.awt.Color(20, 77, 50));
        jPanel29.setOpaque(false);

        barPendaftarHari6.setBackground(new java.awt.Color(255, 255, 255));
        barPendaftarHari6.setForeground(new java.awt.Color(20, 77, 50));
        barPendaftarHari6.setOrientation(1);
        barPendaftarHari6.setValue(50);

        javax.swing.GroupLayout jPanel29Layout = new javax.swing.GroupLayout(jPanel29);
        jPanel29.setLayout(jPanel29Layout);
        jPanel29Layout.setHorizontalGroup(
            jPanel29Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel29Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(barPendaftarHari6, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel29Layout.setVerticalGroup(
            jPanel29Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(barPendaftarHari6, javax.swing.GroupLayout.DEFAULT_SIZE, 85, Short.MAX_VALUE)
        );

        jPanel28.add(jPanel29, java.awt.BorderLayout.CENTER);

        jPanel17.add(jPanel28);

        jPanel16.add(jPanel17, "card2");

        jPanel12.add(jPanel16, java.awt.BorderLayout.CENTER);

        jPanel11.add(jPanel12);

        jPanel13.setBackground(new java.awt.Color(255, 255, 255));
        jPanel13.setPreferredSize(new java.awt.Dimension(200, 181));
        jPanel13.setLayout(new java.awt.BorderLayout());

        jPanel37.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 0, 24));
        jPanel37.setOpaque(false);
        jPanel37.setPreferredSize(new java.awt.Dimension(91, 40));
        jPanel37.setLayout(new java.awt.BorderLayout());

        jLabel61.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        jLabel61.setForeground(new java.awt.Color(22, 32, 27));
        jLabel61.setText("Pendaftar Baru");
        jLabel61.setPreferredSize(new java.awt.Dimension(159, 40));
        jPanel37.add(jLabel61, java.awt.BorderLayout.LINE_START);

        btnLhtsemua.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnLhtsemua.setForeground(new java.awt.Color(13, 59, 38));
        btnLhtsemua.setText("Lihat Semua");
        btnLhtsemua.setMargin(new java.awt.Insets(0, 0, 0, 0));
        btnLhtsemua.setPreferredSize(new java.awt.Dimension(114, 23));
        btnLhtsemua.addActionListener(this::btnLhtsemuaActionPerformed);
        jPanel37.add(btnLhtsemua, java.awt.BorderLayout.LINE_END);

        jPanel13.add(jPanel37, java.awt.BorderLayout.PAGE_START);

        jPanel39.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 24, 16, 24));
        jPanel39.setOpaque(false);
        jPanel39.setLayout(new java.awt.CardLayout());

        jScrollPane1.setBorder(null);
        jScrollPane1.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        containerPendaftarTerbaru.setBackground(new java.awt.Color(255, 255, 255));

        javax.swing.GroupLayout containerPendaftarTerbaruLayout = new javax.swing.GroupLayout(containerPendaftarTerbaru);
        containerPendaftarTerbaru.setLayout(containerPendaftarTerbaruLayout);
        containerPendaftarTerbaruLayout.setHorizontalGroup(
            containerPendaftarTerbaruLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(containerPendaftarTerbaruLayout.createSequentialGroup()
                .addComponent(recentComponent2, javax.swing.GroupLayout.DEFAULT_SIZE, 301, Short.MAX_VALUE)
                .addGap(0, 0, 0))
        );
        containerPendaftarTerbaruLayout.setVerticalGroup(
            containerPendaftarTerbaruLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(containerPendaftarTerbaruLayout.createSequentialGroup()
                .addComponent(recentComponent2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        jScrollPane1.setViewportView(containerPendaftarTerbaru);

        jPanel39.add(jScrollPane1, "card2");

        jPanel13.add(jPanel39, java.awt.BorderLayout.CENTER);

        jPanel11.add(jPanel13);

        jPanel14.setBackground(new java.awt.Color(255, 255, 255));
        jPanel14.setPreferredSize(new java.awt.Dimension(200, 181));
        jPanel14.setLayout(new java.awt.BorderLayout());

        jLabel28.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        jLabel28.setForeground(new java.awt.Color(22, 32, 27));
        jLabel28.setText("Status Pendaftar");
        jLabel28.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 0, 24));
        jLabel28.setPreferredSize(new java.awt.Dimension(91, 40));
        jPanel14.add(jLabel28, java.awt.BorderLayout.PAGE_START);

        jPanel45.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 16, 24));
        jPanel45.setOpaque(false);
        jPanel45.setLayout(new javax.swing.BoxLayout(jPanel45, javax.swing.BoxLayout.Y_AXIS));

        jPanel53.setBackground(new java.awt.Color(255, 255, 255));
        jPanel53.setLayout(new java.awt.GridLayout(4, 0));

        jPanel47.setOpaque(false);
        jPanel47.setLayout(new java.awt.BorderLayout());

        jLabel43.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        jLabel43.setForeground(new java.awt.Color(102, 112, 107));
        jLabel43.setText("Menunggu");
        jLabel43.setPreferredSize(new java.awt.Dimension(112, 16));
        jPanel47.add(jLabel43, java.awt.BorderLayout.LINE_START);

        lblJumlahMenunggu.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 14)); // NOI18N
        lblJumlahMenunggu.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblJumlahMenunggu.setText("999");
        lblJumlahMenunggu.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        lblJumlahMenunggu.setPreferredSize(new java.awt.Dimension(44, 19));
        jPanel47.add(lblJumlahMenunggu, java.awt.BorderLayout.LINE_END);

        jPanel54.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 0, 6, 0));
        jPanel54.setOpaque(false);
        jPanel54.setLayout(new java.awt.CardLayout());

        progressMenunggu.setBackground(new java.awt.Color(246, 247, 245));
        jPanel54.add(progressMenunggu, "card2");

        jPanel47.add(jPanel54, java.awt.BorderLayout.CENTER);

        jPanel53.add(jPanel47);

        jPanel55.setOpaque(false);
        jPanel55.setLayout(new java.awt.BorderLayout());

        jLabel45.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        jLabel45.setForeground(new java.awt.Color(102, 112, 107));
        jLabel45.setText("Terverifikasi");
        jLabel45.setPreferredSize(new java.awt.Dimension(112, 16));
        jPanel55.add(jLabel45, java.awt.BorderLayout.LINE_START);

        lblJumlahTerverifikasi.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 14)); // NOI18N
        lblJumlahTerverifikasi.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblJumlahTerverifikasi.setText("999");
        lblJumlahTerverifikasi.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        lblJumlahTerverifikasi.setPreferredSize(new java.awt.Dimension(44, 19));
        jPanel55.add(lblJumlahTerverifikasi, java.awt.BorderLayout.LINE_END);

        jPanel56.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 0, 6, 0));
        jPanel56.setOpaque(false);
        jPanel56.setLayout(new java.awt.CardLayout());

        progresTerverifikasi.setBackground(new java.awt.Color(246, 247, 245));
        jPanel56.add(progresTerverifikasi, "card2");

        jPanel55.add(jPanel56, java.awt.BorderLayout.CENTER);

        jPanel53.add(jPanel55);

        jPanel57.setOpaque(false);
        jPanel57.setLayout(new java.awt.BorderLayout());

        jLabel47.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        jLabel47.setForeground(new java.awt.Color(102, 112, 107));
        jLabel47.setText("Diterima");
        jLabel47.setPreferredSize(new java.awt.Dimension(112, 16));
        jPanel57.add(jLabel47, java.awt.BorderLayout.LINE_START);

        lblJumlahDiterima.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 14)); // NOI18N
        lblJumlahDiterima.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblJumlahDiterima.setText("999");
        lblJumlahDiterima.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        lblJumlahDiterima.setPreferredSize(new java.awt.Dimension(44, 19));
        jPanel57.add(lblJumlahDiterima, java.awt.BorderLayout.LINE_END);

        jPanel58.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 0, 6, 0));
        jPanel58.setOpaque(false);
        jPanel58.setLayout(new java.awt.CardLayout());

        progressDiterima.setBackground(new java.awt.Color(246, 247, 245));
        jPanel58.add(progressDiterima, "card2");

        jPanel57.add(jPanel58, java.awt.BorderLayout.CENTER);

        jPanel53.add(jPanel57);

        jPanel59.setOpaque(false);
        jPanel59.setLayout(new java.awt.BorderLayout());

        jLabel49.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        jLabel49.setForeground(new java.awt.Color(102, 112, 107));
        jLabel49.setText("Ditolak");
        jLabel49.setPreferredSize(new java.awt.Dimension(112, 16));
        jPanel59.add(jLabel49, java.awt.BorderLayout.LINE_START);

        lblJumlahDitolak.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 14)); // NOI18N
        lblJumlahDitolak.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblJumlahDitolak.setText("999");
        lblJumlahDitolak.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        lblJumlahDitolak.setPreferredSize(new java.awt.Dimension(44, 19));
        jPanel59.add(lblJumlahDitolak, java.awt.BorderLayout.LINE_END);

        jPanel60.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 0, 6, 0));
        jPanel60.setOpaque(false);
        jPanel60.setLayout(new java.awt.CardLayout());

        progressDitolak.setBackground(new java.awt.Color(246, 247, 245));
        jPanel60.add(progressDitolak, "card2");

        jPanel59.add(jPanel60, java.awt.BorderLayout.CENTER);

        jPanel53.add(jPanel59);

        jPanel45.add(jPanel53);

        jPanel14.add(jPanel45, java.awt.BorderLayout.CENTER);

        jPanel11.add(jPanel14);

        jPanel15.setBackground(new java.awt.Color(255, 255, 255));
        jPanel15.setPreferredSize(new java.awt.Dimension(200, 181));
        jPanel15.setLayout(new java.awt.BorderLayout());

        jPanel38.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 0, 24));
        jPanel38.setOpaque(false);
        jPanel38.setPreferredSize(new java.awt.Dimension(91, 40));
        jPanel38.setLayout(new java.awt.BorderLayout());

        jLabel27.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        jLabel27.setForeground(new java.awt.Color(22, 32, 27));
        jLabel27.setText("Jadwal PPDB");
        jLabel27.setPreferredSize(new java.awt.Dimension(91, 40));
        jPanel38.add(jLabel27, java.awt.BorderLayout.LINE_START);

        jPanel40.setBackground(new java.awt.Color(20, 77, 50));
        jPanel40.setPreferredSize(new java.awt.Dimension(150, 24));
        jPanel40.setLayout(new java.awt.CardLayout());

        jLabel15.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 12)); // NOI18N
        jLabel15.setForeground(new java.awt.Color(255, 255, 255));
        jLabel15.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel15.setText("Ditutup 999 hari lagi");
        jPanel40.add(jLabel15, "card2");

        jPanel38.add(jPanel40, java.awt.BorderLayout.LINE_END);

        jPanel15.add(jPanel38, java.awt.BorderLayout.PAGE_START);

        jPanel41.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 24, 20, 24));
        jPanel41.setOpaque(false);
        jPanel41.setLayout(new java.awt.GridLayout(2, 2, 8, 8));

        cardTahap1.setBackground(new java.awt.Color(246, 247, 245));
        cardTahap1.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 16, 6, 16));
        cardTahap1.setLayout(new java.awt.GridLayout(2, 0));

        tglTahap1.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 12)); // NOI18N
        tglTahap1.setForeground(new java.awt.Color(102, 112, 107));
        tglTahap1.setText("1 - 30 Sep");
        cardTahap1.add(tglTahap1);

        namaTahap1.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 12)); // NOI18N
        namaTahap1.setForeground(new java.awt.Color(22, 32, 27));
        namaTahap1.setText("Pendaftaran online");
        cardTahap1.add(namaTahap1);

        jPanel41.add(cardTahap1);

        cardTahap2.setBackground(new java.awt.Color(246, 247, 245));
        cardTahap2.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 16, 6, 16));
        cardTahap2.setLayout(new java.awt.GridLayout(2, 0));

        tglTahap2.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 12)); // NOI18N
        tglTahap2.setForeground(new java.awt.Color(102, 112, 107));
        tglTahap2.setText("1 - 30 Sep");
        cardTahap2.add(tglTahap2);

        namaTahap2.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 12)); // NOI18N
        namaTahap2.setForeground(new java.awt.Color(22, 32, 27));
        namaTahap2.setText("Verifikasi Berkas");
        cardTahap2.add(namaTahap2);

        jPanel41.add(cardTahap2);

        cardTahap3.setBackground(new java.awt.Color(246, 247, 245));
        cardTahap3.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 16, 6, 16));
        cardTahap3.setLayout(new java.awt.GridLayout(2, 0));

        tglTahap3.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 12)); // NOI18N
        tglTahap3.setForeground(new java.awt.Color(102, 112, 107));
        tglTahap3.setText("1 - 30 Sep");
        cardTahap3.add(tglTahap3);

        namaTahap3.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 12)); // NOI18N
        namaTahap3.setForeground(new java.awt.Color(22, 32, 27));
        namaTahap3.setText("Pengumuman");
        cardTahap3.add(namaTahap3);

        jPanel41.add(cardTahap3);

        carTahap4.setBackground(new java.awt.Color(246, 247, 245));
        carTahap4.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 16, 6, 16));
        carTahap4.setLayout(new java.awt.GridLayout(2, 0));

        tglTahap4.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 12)); // NOI18N
        tglTahap4.setForeground(new java.awt.Color(102, 112, 107));
        tglTahap4.setText("1 - 30 Sep");
        carTahap4.add(tglTahap4);

        namaTahap4.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 12)); // NOI18N
        namaTahap4.setForeground(new java.awt.Color(22, 32, 27));
        namaTahap4.setText("Daftar Ulang");
        carTahap4.add(namaTahap4);

        jPanel41.add(carTahap4);

        jPanel15.add(jPanel41, java.awt.BorderLayout.CENTER);

        jPanel11.add(jPanel15);

        jPanel8.add(jPanel11, java.awt.BorderLayout.CENTER);

        jPanel1.add(jPanel8, java.awt.BorderLayout.CENTER);

        jPanel36.add(jPanel1, java.awt.BorderLayout.CENTER);

        scrolldashab.setViewportView(jPanel36);

        add(scrolldashab, "card2");
    }// </editor-fold>//GEN-END:initComponents

    private void btnUnduhLapPPDBActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUnduhLapPPDBActionPerformed
        // aksi tombol mulai scan
    }//GEN-LAST:event_btnUnduhLapPPDBActionPerformed

    private void btnVerifPendaftarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVerifPendaftarActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnVerifPendaftarActionPerformed

    private void btnLhtsemuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLhtsemuaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnLhtsemuaActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel asalSekolah1;
    private javax.swing.JLabel asalSekolah2;
    private javax.swing.JLabel asalSekolah3;
    private javax.swing.JProgressBar barPendaftarHAri3;
    private javax.swing.JProgressBar barPendaftarHari1;
    private javax.swing.JProgressBar barPendaftarHari2;
    private javax.swing.JProgressBar barPendaftarHari4;
    private javax.swing.JProgressBar barPendaftarHari5;
    private javax.swing.JProgressBar barPendaftarHari6;
    private javax.swing.JButton btnLhtsemua;
    private javax.swing.JButton btnUnduhLapPPDB;
    private javax.swing.JButton btnVerifPendaftar;
    private javax.swing.JPanel carTahap4;
    private javax.swing.JPanel cardTahap1;
    private javax.swing.JPanel cardTahap2;
    private javax.swing.JPanel cardTahap3;
    private javax.swing.JPanel containerPendaftarTerbaru;
    private javax.swing.JLabel infoPPDB;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel43;
    private javax.swing.JLabel jLabel45;
    private javax.swing.JLabel jLabel47;
    private javax.swing.JLabel jLabel49;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel61;
    private javax.swing.JLabel jLabel7;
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
    private javax.swing.JPanel jPanel29;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel31;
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
    private javax.swing.JPanel jPanel41;
    private javax.swing.JPanel jPanel43;
    private javax.swing.JPanel jPanel44;
    private javax.swing.JPanel jPanel45;
    private javax.swing.JPanel jPanel47;
    private javax.swing.JPanel jPanel48;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel51;
    private javax.swing.JPanel jPanel52;
    private javax.swing.JPanel jPanel53;
    private javax.swing.JPanel jPanel54;
    private javax.swing.JPanel jPanel55;
    private javax.swing.JPanel jPanel56;
    private javax.swing.JPanel jPanel57;
    private javax.swing.JPanel jPanel58;
    private javax.swing.JPanel jPanel59;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel60;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblDiterima;
    private javax.swing.JLabel lblDitolak;
    private javax.swing.JLabel lblHari1;
    private javax.swing.JLabel lblHari2;
    private javax.swing.JLabel lblHari3;
    private javax.swing.JLabel lblHari4;
    private javax.swing.JLabel lblHari5;
    private javax.swing.JLabel lblHari6;
    private javax.swing.JLabel lblHeader;
    private javax.swing.JLabel lblJumalhDiterima;
    private javax.swing.JLabel lblJumlahAsal1;
    private javax.swing.JLabel lblJumlahAsal2;
    private javax.swing.JLabel lblJumlahAsal3;
    private javax.swing.JLabel lblJumlahDiterima;
    private javax.swing.JLabel lblJumlahDitolak;
    private javax.swing.JLabel lblJumlahMenunggu;
    private javax.swing.JLabel lblJumlahTerverifikasi;
    private javax.swing.JLabel lblMenunggu;
    private javax.swing.JLabel lblPerbandinganMingguLalu;
    private javax.swing.JLabel lblPersenTerisi;
    private javax.swing.JLabel lblSIsaKuota;
    private javax.swing.JLabel lblSisaKuota;
    private javax.swing.JLabel lblTotalPendaftar;
    private javax.swing.JLabel namaTahap1;
    private javax.swing.JLabel namaTahap2;
    private javax.swing.JLabel namaTahap3;
    private javax.swing.JLabel namaTahap4;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlPresKehadiran;
    private javax.swing.JProgressBar progresTerverifikasi;
    private javax.swing.JProgressBar progressDiterima;
    private javax.swing.JProgressBar progressDitolak;
    private javax.swing.JProgressBar progressMenunggu;
    private javax.swing.JProgressBar progressTerisi;
    private views.component.RecentComponent recentComponent2;
    private javax.swing.JScrollPane scrolldashab;
    private javax.swing.JLabel tglTahap1;
    private javax.swing.JLabel tglTahap2;
    private javax.swing.JLabel tglTahap3;
    private javax.swing.JLabel tglTahap4;
    // End of variables declaration//GEN-END:variables
}
