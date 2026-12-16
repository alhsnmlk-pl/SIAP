/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package views.absensi;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.DefaultTableModel;
import models.modelAbsensi;
import models.modelKelas;
import views.util.StyleTabel;
import views.util.UiStyles;

/**
 *
 * @author Al
 */
public class HasilScanPanel extends javax.swing.JPanel {

    private String modeTampilan = "Berangkat";
    private String kelasFilter = "";
    private List<modelKelas> daftarKelas = new ArrayList<>();
    private List<modelAbsensi> daftarAbsensi = new ArrayList<>();
    
    public HasilScanPanel() {
        initComponents();
        UiStyles.setSvgIcon(jLabel1, "IconStudents.svg");
        UiStyles.setSvgIcon(jLabel4, "IconCheck.svg");
        UiStyles.setSvgIcon(jLabel7, "IconClock.svg");
        UiStyles.setSvgIcon(jLabel10, "IconCheckBlue.svg");
        tglBerangkat.setSelected(true);
        UiStyles.setRoundedPanel(jPanel14, 4, 4, 4, 4, 100, "#ECEDEB", 1f);
        UiStyles.setChoiceToggle(tglBerangkat);
        UiStyles.setChoiceToggle(tglPulang);
        UiStyles.setComboBoxStyle(cKelas);
        UiStyles.setSecondaryButton(btnEkspor);
        UiStyles.setPrimaryButton(btnCatatBerangkat);
        UiStyles.setDangerButton(btnHapusAbsensi);
        UiStyles.setRoundedPanel(jPanel3, 16, 16, 16, 16, 48, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel4, 16, 16, 16, 16, 48, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel5, 8, 16, 8, 16, 32, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel6, 16, 16, 16, 16, 48, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel18, 8, 16, 8, 16, 48, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel8, 0, 0, 0, 0, 32, "#ECEDEB", 1f);
        StyleTabel.pasang(jPanel19, tblHasilScan, 160, 270, 63, 150, 100, 150);

        tTanggal.setDate(new Date());
        tTanggal.addPropertyChangeListener("date", this::tTanggalPropertyChange);
        btnHapusAbsensi.setEnabled(false);
        loadKelas();
        loadTable();
        loadStatistik();
    }
    
    private void loadKelas() {
        cKelas.removeAllItems();
        cKelas.addItem("Semua Kelas");
        daftarKelas = new modelKelas().tampilSemua();
        for (int i = 0; i < daftarKelas.size(); i++) {
            cKelas.addItem(daftarKelas.get(i).getNamaKelas());
        }
        cKelas.setSelectedIndex(0);
    }
    
    private void loadTable() {
        SimpleDateFormat formatTanggal = new SimpleDateFormat("yyyy-MM-dd");
        Date tanggalDipilih = tTanggal.getDate();
        if (tanggalDipilih == null) {
            tanggalDipilih = new Date();
            tTanggal.setDate(tanggalDipilih);
        }
        String tanggalHariIni = formatTanggal.format(tanggalDipilih);
        lblInfoHariIni.setText("Kehadiran berangkat dan pulang "
                + new SimpleDateFormat("dd MMMM yyyy", new java.util.Locale("id", "ID"))
                        .format(tanggalDipilih));
        modelAbsensi dataModel = new modelAbsensi();
        if (kelasFilter.isEmpty()) {
            daftarAbsensi = dataModel.tampilBerdasarkanTanggal(tanggalHariIni);
        } else {
            daftarAbsensi = dataModel.tampilBerdasarkanTanggalDanKelas(tanggalHariIni, kelasFilter);
        }
        DefaultTableModel model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        model.addColumn("Id Absensi");
        model.addColumn("NIS");
        model.addColumn("Nama Siswa");
        model.addColumn("Kelas");
        model.addColumn("Berangkat");
        model.addColumn("Pulang");
        model.addColumn("Status");
        model.addColumn("Keterangan");
        btnCatatBerangkat.setEnabled(false);
        clearDetail();
        
        for (int i = 0; i < daftarAbsensi.size(); i++) {
            modelAbsensi absensi = daftarAbsensi.get(i);
            
            String nis = absensi.getNis();
            String nama = absensi.getNamaSiswa();
            String kelas = absensi.getNamaKelas();
            String berangkat = "-";
            String pulang = "-";
            String status = absensi.getStatus();
            String keterangan = "";
            
            if (absensi.getBerangkatPada() != null && absensi.getBerangkatPada().isEmpty() == false) {
                berangkat = tampilkanWaktu(absensi.getBerangkatPada());
            }
            
            if (absensi.getPulangPada() != null && absensi.getPulangPada().isEmpty() == false) {
                pulang = tampilkanWaktu(absensi.getPulangPada());
            }
            
            if (berangkat.equals("-") == false && pulang.equals("-") == false) {
                keterangan = "Lengkap";
            } else if (berangkat.equals("-") == false && pulang.equals("-")) {
                keterangan = "Belum Pulang";
            } else if (berangkat.equals("-") && pulang.equals("-") == false) {
                keterangan = "Belum Berangkat";
            } else {
                keterangan = "Belum Absen";
            }
            
            Object[] row = {absensi.getIdAbsensi(), nis, nama, kelas,
                berangkat, pulang, status, keterangan};
            model.addRow(row);
        }
        tblHasilScan.setModel(model);
        tblHasilScan.removeColumn(tblHasilScan.getColumnModel().getColumn(0));
        StyleTabel.pasang(jPanel19, tblHasilScan, 100, 210, 100, 120, 120, 110, 220);
    }
    
    private void loadStatistik() {
        int totalSiswa = 0;
        int hitungHadir = 0;
        int hitungTerlambat = 0;
        int hitungSudahPulang = 0;
        int hitungSudahBerangkat = 0;
        
        for (int i = 0; i < daftarAbsensi.size(); i++) {
            modelAbsensi absensi = daftarAbsensi.get(i);
            
            totalSiswa = totalSiswa + 1;
            
            // Hitung jumlah hadir (status Hadir)
            if (absensi.getStatus() != null && absensi.getStatus().equals("Hadir")) {
                hitungHadir = hitungHadir + 1;
            }
            
            // Hitung jumlah terlambat (status Terlambat)
            if (absensi.getStatus() != null && absensi.getStatus().equals("Terlambat")) {
                hitungTerlambat = hitungTerlambat + 1;
            }
            
            // Hitung yang sudah berangkat (Hadir atau Terlambat yang sudah scan berangkat)
            if (absensi.getBerangkatPada() != null && absensi.getBerangkatPada().isEmpty() == false) {
                hitungSudahBerangkat = hitungSudahBerangkat + 1;
            }
            
            // Hitung yang sudah pulang (sudah scan pulang)
            if (absensi.getPulangPada() != null && absensi.getPulangPada().isEmpty() == false) {
                hitungSudahPulang = hitungSudahPulang + 1;
            }
        }
        
        // Hitung total kehadiran (Hadir + Terlambat)
        int totalKehadiran = hitungHadir + hitungTerlambat;
        
        // Hitung persentase kehadiran berdasarkan total siswa
        double persenHadir = 0.0;
        if (totalSiswa > 0) {
            persenHadir = (double) totalKehadiran / (double) totalSiswa * 100.0;
        }
        
        // Hitung yang belum pulang (sudah berangkat tapi belum pulang)
        int belumPulang = hitungSudahBerangkat - hitungSudahPulang;
        if (belumPulang < 0) {
            belumPulang = 0;
        }
        
        // Update UI
        jumlahSIswa.setText(String.valueOf(totalSiswa));
        jumlahHadir.setText(String.valueOf(totalKehadiran));
        persenKehadiran.setText(String.format("%.1f%% kehadiran", persenHadir));
        jumlahTerlambat.setText(String.valueOf(hitungTerlambat));
        jumlahSudahPulang.setText(String.valueOf(hitungSudahPulang));
        jumlahBelumScan.setText(belumPulang + " belum scan pulang");
    }

    private String tampilkanWaktu(String tanggalWaktu) {
        String[] bagian = tanggalWaktu.split(" ");
        if (bagian.length > 1) {
            String[] waktu = bagian[1].split(":");
            if (waktu.length > 1) {
                return waktu[0] + ":" + waktu[1];
            }
        }
        return "-";
    }

    private void clearDetail() {
        tIdAbsensi.setText("");
        tNis.setText("-");
        tNamaSiswa.setText("-");
        tKelas.setText("-");
        tBerangkat.setText("-");
        tPulang.setText("-");
        tStatus.setText("-");
        tketerangan.setText("-");
        btnHapusAbsensi.setEnabled(false);
    }
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        tglBerangkatPulang = new javax.swing.ButtonGroup();
        tNis = new javax.swing.JLabel();
        tNamaSiswa = new javax.swing.JLabel();
        tIdAbsensi = new javax.swing.JLabel();
        tKelas = new javax.swing.JLabel();
        tBerangkat = new javax.swing.JLabel();
        tPulang = new javax.swing.JLabel();
        tStatus = new javax.swing.JLabel();
        tketerangan = new javax.swing.JLabel();
        pnlHeader = new javax.swing.JPanel();
        lblHeader = new javax.swing.JLabel();
        lblInfoHariIni = new javax.swing.JLabel();
        jPanel13 = new javax.swing.JPanel();
        btnEkspor = new javax.swing.JButton();
        cKelas = new javax.swing.JComboBox<>();
        tTanggal = new com.toedter.calendar.JDateChooser();
        jPanel14 = new javax.swing.JPanel();
        tglBerangkat = new javax.swing.JToggleButton();
        tglPulang = new javax.swing.JToggleButton();
        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jumlaRombelKelas = new javax.swing.JLabel();
        jumlahSIswa = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        jumlahHadir = new javax.swing.JLabel();
        persenKehadiran = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        jumlahTerlambat = new javax.swing.JLabel();
        jamLewat = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();
        jumlahSudahPulang = new javax.swing.JLabel();
        jumlahBelumScan = new javax.swing.JLabel();
        jPanel8 = new javax.swing.JPanel();
        jPanel15 = new javax.swing.JPanel();
        jLabel15 = new javax.swing.JLabel();
        jPanel17 = new javax.swing.JPanel();
        jPanel18 = new javax.swing.JPanel();
        jLabel17 = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        btnCatatBerangkat = new javax.swing.JButton();
        btnHapusAbsensi = new javax.swing.JButton();
        jPanel19 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblHasilScan = new javax.swing.JTable();

        tNis.setText("jLabel13");

        tNamaSiswa.setText("jLabel13");

        tIdAbsensi.setText("jLabel13");

        tKelas.setText("jLabel13");

        tBerangkat.setText("jLabel13");

        tPulang.setText("jLabel13");

        tStatus.setText("jLabel13");

        tketerangan.setText("jLabel13");

        setOpaque(false);
        setLayout(new java.awt.BorderLayout());

        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 16, 0));
        pnlHeader.setMinimumSize(new java.awt.Dimension(958, 69));
        pnlHeader.setOpaque(false);
        pnlHeader.setPreferredSize(new java.awt.Dimension(970, 69));

        lblHeader.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 20)); // NOI18N
        lblHeader.setForeground(new java.awt.Color(22, 32, 27));
        lblHeader.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHeader.setText("Hasil Scan");
        lblHeader.setMaximumSize(new java.awt.Dimension(627, 25));
        lblHeader.setMinimumSize(new java.awt.Dimension(627, 25));
        lblHeader.setPreferredSize(new java.awt.Dimension(627, 25));

        lblInfoHariIni.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        lblInfoHariIni.setForeground(new java.awt.Color(102, 112, 107));
        lblInfoHariIni.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblInfoHariIni.setText("Kehadiran berangkat dan pulang hari ini");
        lblInfoHariIni.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 0, 0));
        lblInfoHariIni.setMaximumSize(new java.awt.Dimension(627, 28));
        lblInfoHariIni.setMinimumSize(new java.awt.Dimension(627, 28));
        lblInfoHariIni.setPreferredSize(new java.awt.Dimension(627, 28));

        jPanel13.setPreferredSize(new java.awt.Dimension(417, 44));
        jPanel13.setLayout(new java.awt.BorderLayout(8, 8));

        btnEkspor.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnEkspor.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/IconDownload.png"))); // NOI18N
        btnEkspor.setText("Ekspor");
        btnEkspor.setMargin(new java.awt.Insets(0, 16, 0, 16));
        btnEkspor.setPreferredSize(new java.awt.Dimension(107, 21));
        btnEkspor.addActionListener(this::btnEksporActionPerformed);
        jPanel13.add(btnEkspor, java.awt.BorderLayout.LINE_END);

        cKelas.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        cKelas.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua Kelas", "Kelas 8A", "Kelas 9A", "Kelas 9B" }));
        cKelas.setPreferredSize(new java.awt.Dimension(150, 22));
        cKelas.addActionListener(this::cKelasActionPerformed);
        jPanel13.add(cKelas, java.awt.BorderLayout.CENTER);

        tTanggal.setPreferredSize(new java.awt.Dimension(125, 22));
        jPanel13.add(tTanggal, java.awt.BorderLayout.LINE_START);

        jPanel14.setBackground(new java.awt.Color(241, 245, 249));
        jPanel14.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 4, 4, 4));
        jPanel14.setPreferredSize(new java.awt.Dimension(196, 40));
        jPanel14.setLayout(new java.awt.GridLayout(1, 2, 4, 4));

        tglBerangkat.setBackground(new java.awt.Color(241, 245, 249));
        tglBerangkatPulang.add(tglBerangkat);
        tglBerangkat.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tglBerangkat.setText("Berangkat");
        tglBerangkat.setFocusPainted(false);
        tglBerangkat.setMargin(new java.awt.Insets(0, 0, 0, 0));
        tglBerangkat.addActionListener(this::tglBerangkatActionPerformed);
        jPanel14.add(tglBerangkat);

        tglPulang.setBackground(new java.awt.Color(241, 245, 249));
        tglBerangkatPulang.add(tglPulang);
        tglPulang.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tglPulang.setText("Pulang");
        tglPulang.setFocusPainted(false);
        tglPulang.setMargin(new java.awt.Insets(0, 0, 0, 0));
        tglPulang.addActionListener(this::tglPulangActionPerformed);
        jPanel14.add(tglPulang);

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlHeaderLayout.createSequentialGroup()
                        .addComponent(lblHeader, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 239, Short.MAX_VALUE))
                    .addComponent(lblInfoHariIni, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel14, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel13, javax.swing.GroupLayout.PREFERRED_SIZE, 407, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlHeaderLayout.createSequentialGroup()
                        .addComponent(lblHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, 0)
                        .addComponent(lblInfoHariIni, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jPanel13, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel14, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );

        add(pnlHeader, java.awt.BorderLayout.PAGE_START);

        jPanel1.setOpaque(false);
        jPanel1.setLayout(new java.awt.BorderLayout());

        jPanel2.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 16, 0));
        jPanel2.setOpaque(false);
        jPanel2.setPreferredSize(new java.awt.Dimension(958, 150));
        jPanel2.setLayout(new java.awt.GridLayout(1, 4, 16, 16));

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

        jumlaRombelKelas.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        jumlaRombelKelas.setForeground(new java.awt.Color(255, 255, 255));
        jumlaRombelKelas.setText("6 rombel aktif");
        jumlaRombelKelas.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));
        jPanel3.add(jumlaRombelKelas, java.awt.BorderLayout.PAGE_END);

        jumlahSIswa.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 28)); // NOI18N
        jumlahSIswa.setForeground(new java.awt.Color(255, 255, 255));
        jumlahSIswa.setText("180");
        jumlahSIswa.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));
        jPanel3.add(jumlahSIswa, java.awt.BorderLayout.CENTER);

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

        jumlahHadir.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 28)); // NOI18N
        jumlahHadir.setForeground(new java.awt.Color(22, 32, 27));
        jumlahHadir.setText("158");
        jumlahHadir.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));
        jPanel4.add(jumlahHadir, java.awt.BorderLayout.CENTER);

        persenKehadiran.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        persenKehadiran.setForeground(new java.awt.Color(34, 118, 75));
        persenKehadiran.setText("87.8% kehadiran");
        persenKehadiran.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));
        jPanel4.add(persenKehadiran, java.awt.BorderLayout.PAGE_END);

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

        jumlahTerlambat.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 28)); // NOI18N
        jumlahTerlambat.setForeground(new java.awt.Color(22, 32, 27));
        jumlahTerlambat.setText("7");
        jumlahTerlambat.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));
        jPanel5.add(jumlahTerlambat, java.awt.BorderLayout.CENTER);

        jamLewat.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        jamLewat.setForeground(new java.awt.Color(34, 118, 75));
        jamLewat.setText("Lewat 07:00");
        jamLewat.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));
        jPanel5.add(jamLewat, java.awt.BorderLayout.PAGE_END);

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

        jumlahSudahPulang.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 28)); // NOI18N
        jumlahSudahPulang.setForeground(new java.awt.Color(22, 32, 27));
        jumlahSudahPulang.setText("121");
        jumlahSudahPulang.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));
        jPanel6.add(jumlahSudahPulang, java.awt.BorderLayout.CENTER);

        jumlahBelumScan.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        jumlahBelumScan.setForeground(new java.awt.Color(34, 118, 75));
        jumlahBelumScan.setText("37 belum scan pulang");
        jumlahBelumScan.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));
        jPanel6.add(jumlahBelumScan, java.awt.BorderLayout.PAGE_END);

        jPanel2.add(jPanel6);

        jPanel1.add(jPanel2, java.awt.BorderLayout.PAGE_START);

        jPanel8.setBackground(new java.awt.Color(255, 255, 255));
        jPanel8.setLayout(new java.awt.BorderLayout());

        jPanel15.setBackground(new java.awt.Color(255, 255, 255));
        jPanel15.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 0, 24));
        jPanel15.setOpaque(false);
        jPanel15.setPreferredSize(new java.awt.Dimension(954, 40));
        jPanel15.setLayout(new java.awt.BorderLayout());

        jLabel15.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        jLabel15.setForeground(new java.awt.Color(22, 32, 27));
        jLabel15.setText("Daftar Kehadiran");
        jPanel15.add(jLabel15, java.awt.BorderLayout.CENTER);

        jPanel8.add(jPanel15, java.awt.BorderLayout.PAGE_START);

        jPanel17.setBackground(new java.awt.Color(255, 255, 255));
        jPanel17.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 24, 24));
        jPanel17.setOpaque(false);
        jPanel17.setLayout(new java.awt.BorderLayout());

        jPanel18.setBackground(new java.awt.Color(248, 250, 252));
        jPanel18.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 16, 8, 16));
        jPanel18.setPreferredSize(new java.awt.Dimension(907, 58));
        jPanel18.setLayout(new java.awt.BorderLayout());

        jLabel17.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        jLabel17.setForeground(new java.awt.Color(102, 112, 107));
        jLabel17.setText("Pilih baris pada tabel untuk mengaktifkan aksi.");
        jLabel17.setPreferredSize(new java.awt.Dimension(500, 19));
        jPanel18.add(jLabel17, java.awt.BorderLayout.LINE_START);

        jPanel7.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 8));
        jPanel7.setOpaque(false);
        jPanel7.setLayout(new java.awt.BorderLayout());

        btnCatatBerangkat.setBackground(new java.awt.Color(20, 77, 50));
        btnCatatBerangkat.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnCatatBerangkat.setForeground(new java.awt.Color(255, 255, 255));
        btnCatatBerangkat.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/IconCheckPutih.png"))); // NOI18N
        btnCatatBerangkat.setText("Catat Berangkat");
        btnCatatBerangkat.setIconTextGap(8);
        btnCatatBerangkat.setMargin(new java.awt.Insets(0, 0, 0, 0));
        btnCatatBerangkat.setPreferredSize(new java.awt.Dimension(170, 21));
        btnCatatBerangkat.addActionListener(this::btnCatatBerangkatActionPerformed);
        jPanel7.add(btnCatatBerangkat, java.awt.BorderLayout.LINE_END);

        jPanel18.add(jPanel7, java.awt.BorderLayout.CENTER);

        btnHapusAbsensi.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnHapusAbsensi.setForeground(new java.awt.Color(231, 0, 11));
        btnHapusAbsensi.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/Vectorbaru.png"))); // NOI18N
        btnHapusAbsensi.setText("Hapus");
        btnHapusAbsensi.setIconTextGap(8);
        btnHapusAbsensi.setMargin(new java.awt.Insets(0, 0, 0, 0));
        btnHapusAbsensi.setPreferredSize(new java.awt.Dimension(90, 21));
        btnHapusAbsensi.addActionListener(this::btnHapusAbsensiActionPerformed);
        jPanel18.add(btnHapusAbsensi, java.awt.BorderLayout.LINE_END);

        jPanel17.add(jPanel18, java.awt.BorderLayout.PAGE_START);

        jPanel19.setBackground(new java.awt.Color(255, 255, 255));
        jPanel19.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 0, 0, 0));
        jPanel19.setOpaque(false);
        jPanel19.setLayout(new java.awt.BorderLayout());

        jScrollPane1.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 12)); // NOI18N

        tblHasilScan.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tblHasilScan.setForeground(new java.awt.Color(22, 32, 27));
        tblHasilScan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {"2025572201029", "Muhammad Husnil Malak", "9", "07.00", "12.00", "Hadir", "Lengkap"},
                {"2025572201028", "Muhammad Audi Luqman", "9", "08.00", "-", "Hadir", "Terlambat - Belum Pulang"},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "NIS", "Nama Siswa", "Kelas", "Berangkat", "Pulang", "Status", "Keterangan"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblHasilScan.setFocusable(false);
        tblHasilScan.setGridColor(new java.awt.Color(255, 255, 255));
        tblHasilScan.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblHasilScan.setShowGrid(false);
        tblHasilScan.setShowHorizontalLines(true);
        tblHasilScan.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblHasilScanMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblHasilScan);

        jPanel19.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        jPanel17.add(jPanel19, java.awt.BorderLayout.CENTER);

        jPanel8.add(jPanel17, java.awt.BorderLayout.CENTER);

        jPanel1.add(jPanel8, java.awt.BorderLayout.CENTER);

        add(jPanel1, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void btnEksporActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEksporActionPerformed
        views.dialog.info.ModalWarning.showWarning(this, "Belum Tersedia", "Fitur ekspor belum tersedia");
    }//GEN-LAST:event_btnEksporActionPerformed

    private void cKelasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cKelasActionPerformed
        Object pilihanKelas = cKelas.getSelectedItem();
        if (pilihanKelas == null) {
            kelasFilter = "";
        } else if (pilihanKelas.toString().equals("Semua Kelas")) {
            kelasFilter = "";
        } else {
            kelasFilter = "";
            for (int i = 0; i < daftarKelas.size(); i++) {
                if (daftarKelas.get(i).getNamaKelas().equals(pilihanKelas.toString())) {
                    kelasFilter = daftarKelas.get(i).getIdKelas();
                    break;
                }
            }
        }
        loadTable();
        loadStatistik();
    }//GEN-LAST:event_cKelasActionPerformed

    private void tTanggalPropertyChange(java.beans.PropertyChangeEvent evt) {
        loadTable();
        loadStatistik();
    }

    private void tglBerangkatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tglBerangkatActionPerformed
        if (tglBerangkat.isSelected()) {
            modeTampilan = "Berangkat";
            btnCatatBerangkat.setText("Catat Berangkat");
            loadTable();
            loadStatistik();
        }
    }//GEN-LAST:event_tglBerangkatActionPerformed

    private void tglPulangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tglPulangActionPerformed
        if (tglPulang.isSelected()) {
            modeTampilan = "Pulang";
            btnCatatBerangkat.setText("Catat Pulang");
            loadTable();
            loadStatistik();
        }
    }//GEN-LAST:event_tglPulangActionPerformed

    private void btnCatatBerangkatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCatatBerangkatActionPerformed
        if (!tanggalDipilihHariIni()) {
            views.dialog.info.ModalWarning.showWarning(this, "Peringatan",
                    "Pencatatan pulang hanya tersedia untuk tanggal hari ini.");
            return;
        }

        int baris = tblHasilScan.getSelectedRow();
        if (baris < 0) {
            views.dialog.info.ModalWarning.showWarning(this, "Peringatan", "Pilih siswa terlebih dahulu.");
            return;
        }

        int barisModel = tblHasilScan.convertRowIndexToModel(baris);
        String idAbsensi = tblHasilScan.getModel().getValueAt(barisModel, 0).toString();
        modelAbsensi absensiTerpilih = null;
        for (int i = 0; i < daftarAbsensi.size(); i++) {
            if (daftarAbsensi.get(i).getIdAbsensi() != null
                    && daftarAbsensi.get(i).getIdAbsensi().equals(idAbsensi)) {
                absensiTerpilih = daftarAbsensi.get(i);
                break;
            }
        }

        if (absensiTerpilih == null) {
            views.dialog.info.ModalWarning.showWarning(this, "Peringatan", "Data absensi siswa tidak ditemukan.");
            return;
        }

        if (modeTampilan.equals("Berangkat")) {
            views.dialog.info.ModalWarning.showWarning(this, "Peringatan", "Absensi berangkat siswa ini sudah tercatat.");
            return;
        }

        if (absensiTerpilih.getPulangPada() != null && absensiTerpilih.getPulangPada().isEmpty() == false) {
            views.dialog.info.ModalWarning.showWarning(this, "Peringatan", "Absensi pulang siswa ini sudah tercatat.");
            return;
        }

        boolean konfirmasi = views.dialog.info.ModalKonfirmasii.showConfirmation(this,
                "Konfirmasi Absensi Pulang",
                "Catat absensi pulang untuk " + absensiTerpilih.getNamaSiswa() + "?",
                "NIS " + absensiTerpilih.getNis());
        if (konfirmasi == false) {
            return;
        }

        SimpleDateFormat formatTanggal = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat formatWaktu = new SimpleDateFormat("HH:mm:ss");
        Date sekarang = new Date();
        String tanggal = formatTanggal.format(sekarang);
        String waktu = formatWaktu.format(sekarang);
        boolean berhasil = new modelAbsensi().simpanPulang(
                absensiTerpilih.getIdSiswa(), tanggal, waktu, "Manual");

        if (berhasil) {
            views.dialog.info.ModalInformasi.showMessage(this, "Berhasil Disimpan",
                    "Absensi pulang berhasil dicatat untuk " + absensiTerpilih.getNamaSiswa() + ".");
            loadTable();
            loadStatistik();
        }
    }//GEN-LAST:event_btnCatatBerangkatActionPerformed

    private void tblHasilScanMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblHasilScanMouseClicked
        int baris = tblHasilScan.getSelectedRow();
        if (baris < 0) {
            return;
        }
        
        int barisModel = tblHasilScan.convertRowIndexToModel(baris);
        javax.swing.table.TableModel model = tblHasilScan.getModel();
        String idAbsensi = model.getValueAt(barisModel, 0).toString();
        modelAbsensi absensiTerpilih = null;
        for (int i = 0; i < daftarAbsensi.size(); i++) {
            if (daftarAbsensi.get(i).getIdAbsensi().equals(idAbsensi)) {
                absensiTerpilih = daftarAbsensi.get(i);
                break;
            }
        }
        if (absensiTerpilih == null) {
            return;
        }

        String nis = model.getValueAt(barisModel, 1).toString();
        String nama = model.getValueAt(barisModel, 2).toString();
        String kelas = model.getValueAt(barisModel, 3).toString();
        String berangkat = model.getValueAt(barisModel, 4).toString();
        String pulang = model.getValueAt(barisModel, 5).toString();

        tIdAbsensi.setText(idAbsensi);
        tNis.setText(nis);
        tNamaSiswa.setText(nama);
        tKelas.setText(kelas);
        tBerangkat.setText(berangkat);
        tPulang.setText(pulang);
        tStatus.setText(model.getValueAt(barisModel, 5).toString());
        tketerangan.setText(model.getValueAt(barisModel, 6).toString());
        btnHapusAbsensi.setEnabled(true);
        btnCatatBerangkat.setEnabled(modeTampilan.equals("Pulang")
                && tanggalDipilihHariIni());
    }//GEN-LAST:event_tblHasilScanMouseClicked

    private void btnHapusAbsensiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusAbsensiActionPerformed
        String idAbsensi = tIdAbsensi.getText().trim();
        if (idAbsensi.isEmpty()) {
            views.dialog.info.ModalWarning.showWarning(this, "Peringatan",
                    "Pilih data absensi terlebih dahulu.");
            return;
        }

        boolean konfirmasiHapus = views.dialog.info.ModalDeletee.showConfirmation(
                this,
                "Konfirmasi Hapus",
                "Yakin ingin menghapus data absensi " + tNamaSiswa.getText()
                + "?\nTindakan ini tidak dapat dibatalkan.");
        if (!konfirmasiHapus) {
            return;
        }

        modelAbsensi absensiHapus = new modelAbsensi();
        absensiHapus.setIdAbsensi(idAbsensi);
        if (!absensiHapus.hapus()) {
            views.dialog.info.ModalGagal.showGagal(this, "Gagal",
                    "Gagal menghapus data absensi.");
            return;
        }

        views.dialog.info.ModalInformasi.showMessage(this, "Sukses",
                "Data absensi berhasil dihapus.");
        loadTable();
        loadStatistik();
    }//GEN-LAST:event_btnHapusAbsensiActionPerformed

    private boolean tanggalDipilihHariIni() {
        Date tanggalDipilih = tTanggal.getDate();
        if (tanggalDipilih == null) {
            return false;
        }
        SimpleDateFormat formatTanggal = new SimpleDateFormat("yyyy-MM-dd");
        return formatTanggal.format(tanggalDipilih).equals(formatTanggal.format(new Date()));
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCatatBerangkat;
    private javax.swing.JButton btnEkspor;
    private javax.swing.JButton btnHapusAbsensi;
    private javax.swing.JComboBox<String> cKelas;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel13;
    private javax.swing.JPanel jPanel14;
    private javax.swing.JPanel jPanel15;
    private javax.swing.JPanel jPanel17;
    private javax.swing.JPanel jPanel18;
    private javax.swing.JPanel jPanel19;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel jamLewat;
    private javax.swing.JLabel jumlaRombelKelas;
    private javax.swing.JLabel jumlahBelumScan;
    private javax.swing.JLabel jumlahHadir;
    private javax.swing.JLabel jumlahSIswa;
    private javax.swing.JLabel jumlahSudahPulang;
    private javax.swing.JLabel jumlahTerlambat;
    private javax.swing.JLabel lblHeader;
    private javax.swing.JLabel lblInfoHariIni;
    private javax.swing.JLabel persenKehadiran;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JLabel tBerangkat;
    private javax.swing.JLabel tIdAbsensi;
    private javax.swing.JLabel tKelas;
    private javax.swing.JLabel tNamaSiswa;
    private javax.swing.JLabel tNis;
    private javax.swing.JLabel tPulang;
    private javax.swing.JLabel tStatus;
    private com.toedter.calendar.JDateChooser tTanggal;
    private javax.swing.JTable tblHasilScan;
    private javax.swing.JToggleButton tglBerangkat;
    private javax.swing.ButtonGroup tglBerangkatPulang;
    private javax.swing.JToggleButton tglPulang;
    private javax.swing.JLabel tketerangan;
    // End of variables declaration//GEN-END:variables
}
