/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package views.absensi;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import javax.swing.table.DefaultTableModel;
import models.modelAbsensi;
import models.modelKelas;
import views.util.StyleTabel;
import views.util.UiStyles;
import views.dialog.info.ModalWarning;

/**
 *
 * @author Al
 */
public class HasilScanPanel extends javax.swing.JPanel {

    // mode tampilan berangkat atau pulang
    private String modeTampilan = "BERANGKAT";
    // filter kelas dipilih
    private String kelasFilter = "SEMUA";
    
    public HasilScanPanel() {
        initComponents();
        setupStyle();
        loadKelas();
        loadTable();
        loadStatistik();
    }
    
    // atur style dan konfigurasi komponen
    void setupStyle() {
        // atur icon
        UiStyles.setSvgIcon(jLabel1, "IconStudents.svg");
        UiStyles.setSvgIcon(jLabel4, "IconCheck.svg");
        UiStyles.setSvgIcon(jLabel7, "IconClock.svg");
        UiStyles.setSvgIcon(jLabel10, "IconCheckBlue.svg");
        
        // atur toggle berangkat pulang
        tglBerangkat.setSelected(true);
        UiStyles.setRoundedPanel(jPanel14, 4, 4, 4, 4, 100, "#ECEDEB", 1f);
        UiStyles.setChoiceToggle(tglBerangkat);
        UiStyles.setChoiceToggle(tglPulang);
        
        // atur combo box dan button
        UiStyles.setComboBoxStyle(cKelas);
        UiStyles.setSecondaryButton(btnEkspor);
        UiStyles.setPrimaryButton(btnCatatBerangkat);
        
        // atur panel
        javax.swing.JPanel[] panels = {jPanel3, jPanel4, jPanel5, jPanel6};
        for (int i = 0; i < panels.length; i++) {
            UiStyles.setRoundedPanel(panels[i], 16, 16, 16, 16, 48, "#ECEDEB", 1f);
        }
        
        UiStyles.setRoundedPanel(jPanel18, 8, 16, 8, 16, 48, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel5, 8, 16, 8, 16, 32, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel8, 0, 0, 0, 0, 32, "#ECEDEB", 1f);
        
        // atur tabel
        StyleTabel.pasang(jPanel19, tblHasilScan, 160, 270, 63, 150, 100, 150);
    }
    
    // muat daftar kelas ke combo box
    void loadKelas() {
        cKelas.removeAllItems();
        cKelas.addItem("Semua Kelas");
        
        // ambil semua kelas dari database
        List<modelKelas> daftarKelas = new modelKelas().tampilSemua();
        
        // looping semua kelas
        for (int i = 0; i < daftarKelas.size(); i++) {
            modelKelas kelas = daftarKelas.get(i);
            cKelas.addItem(kelas.getNamaKelas());
        }
        
        cKelas.setSelectedIndex(0);
    }
    
    // muat data ke tabel
    void loadTable() {
        // ambil tanggal hari ini
        SimpleDateFormat formatTanggal = new SimpleDateFormat("yyyy-MM-dd");
        String tanggalHariIni = formatTanggal.format(new Date());
        
        // ambil data absensi dari database
        List<modelAbsensi> daftarAbsensi = new modelAbsensi().tampilBerdasarkanTanggal(tanggalHariIni);
        
        // kosongkan tabel
        DefaultTableModel model = (DefaultTableModel) tblHasilScan.getModel();
        model.setRowCount(0);
        
        // filter berdasarkan mode dan kelas
        for (int i = 0; i < daftarAbsensi.size(); i++) {
            modelAbsensi absensi = daftarAbsensi.get(i);
            
            // filter kelas jika bukan semua kelas
            if (kelasFilter.equals("SEMUA") == false) {
                if (absensi.getNamaKelas().equals(kelasFilter) == false) {
                    continue;
                }
            }
            
            // ambil data
            String nis = absensi.getNis();
            String nama = absensi.getNamaSiswa();
            String kelas = absensi.getNamaKelas();
            String berangkat = "-";
            String pulang = "-";
            String status = absensi.getStatus();
            String keterangan = "";
            
            // format waktu berangkat
            if (absensi.getBerangkatPada() != null && absensi.getBerangkatPada().isEmpty() == false) {
                try {
                    String[] parts = absensi.getBerangkatPada().split(" ");
                    if (parts.length > 1) {
                        String[] waktu = parts[1].split(":");
                        berangkat = waktu[0] + ":" + waktu[1];
                    }
                } catch (Exception e) {
                    berangkat = "-";
                }
            }
            
            // format waktu pulang
            if (absensi.getPulangPada() != null && absensi.getPulangPada().isEmpty() == false) {
                try {
                    String[] parts = absensi.getPulangPada().split(" ");
                    if (parts.length > 1) {
                        String[] waktu = parts[1].split(":");
                        pulang = waktu[0] + ":" + waktu[1];
                    }
                } catch (Exception e) {
                    pulang = "-";
                }
            }
            
            // tentukan keterangan
            if (berangkat.equals("-") == false && pulang.equals("-") == false) {
                keterangan = "Lengkap";
            } else if (berangkat.equals("-") == false && pulang.equals("-")) {
                keterangan = "Belum Pulang";
            } else if (berangkat.equals("-") && pulang.equals("-") == false) {
                keterangan = "Belum Berangkat";
            } else {
                keterangan = "Belum Absen";
            }
            
            // tambahkan ke tabel
            Object[] row = {nis, nama, kelas, berangkat, pulang, status, keterangan};
            model.addRow(row);
        }
    }
    
    // muat statistik kehadiran
    void loadStatistik() {
        // ambil tanggal hari ini
        SimpleDateFormat formatTanggal = new SimpleDateFormat("yyyy-MM-dd");
        String tanggalHariIni = formatTanggal.format(new Date());
        
        // ambil data absensi dari database
        List<modelAbsensi> daftarAbsensi = new modelAbsensi().tampilBerdasarkanTanggal(tanggalHariIni);
        
        // hitung statistik
        int totalSiswa = 0;
        int jumlahHadir = 0;
        int jumlahTerlambat = 0;
        int jumlahSudahPulang = 0;
        
        for (int i = 0; i < daftarAbsensi.size(); i++) {
            modelAbsensi absensi = daftarAbsensi.get(i);
            
            // filter kelas jika bukan semua kelas
            if (kelasFilter.equals("SEMUA") == false) {
                if (absensi.getNamaKelas().equals(kelasFilter) == false) {
                    continue;
                }
            }
            
            totalSiswa = totalSiswa + 1;
            
            // hitung hadir
            if (absensi.getStatus().equals("Hadir")) {
                jumlahHadir = jumlahHadir + 1;
            }
            
            // hitung sudah pulang
            if (absensi.getPulangPada() != null && absensi.getPulangPada().isEmpty() == false) {
                jumlahSudahPulang = jumlahSudahPulang + 1;
            }
        }
        
        // hitung persentase
        double persenHadir = 0.0;
        if (totalSiswa > 0) {
            persenHadir = (double) jumlahHadir / (double) totalSiswa * 100.0;
        }
        
        int belumPulang = jumlahHadir - jumlahSudahPulang;
        if (belumPulang < 0) {
            belumPulang = 0;
        }
        
        // update label
        jLabel3.setText(String.valueOf(totalSiswa));
        jLabel5.setText(String.valueOf(jumlahHadir));
        jLabel6.setText(String.format("%.1f%% kehadiran", persenHadir));
        jLabel8.setText(String.valueOf(jumlahTerlambat));
        jLabel11.setText(String.valueOf(jumlahSudahPulang));
        jLabel12.setText(belumPulang + " belum scan pulang");
    }
    
    // ekspor data ke csv
    void eksporData() {
        ModalWarning.showWarning(this, "Belum Tersedia", "Fitur ekspor belum tersedia");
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
        lblHeader1 = new javax.swing.JLabel();
        jPanel13 = new javax.swing.JPanel();
        btnEkspor = new javax.swing.JButton();
        cKelas = new javax.swing.JComboBox<>();
        jPanel14 = new javax.swing.JPanel();
        tglBerangkat = new javax.swing.JToggleButton();
        tglPulang = new javax.swing.JToggleButton();
        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jPanel8 = new javax.swing.JPanel();
        jPanel15 = new javax.swing.JPanel();
        jLabel15 = new javax.swing.JLabel();
        jPanel17 = new javax.swing.JPanel();
        jPanel18 = new javax.swing.JPanel();
        jLabel17 = new javax.swing.JLabel();
        btnCatatBerangkat = new javax.swing.JButton();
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

        lblHeader1.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        lblHeader1.setForeground(new java.awt.Color(102, 112, 107));
        lblHeader1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHeader1.setText("Kehadiran berangkat dan pulang hari ini");
        lblHeader1.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 0, 0));
        lblHeader1.setMaximumSize(new java.awt.Dimension(627, 28));
        lblHeader1.setMinimumSize(new java.awt.Dimension(627, 28));
        lblHeader1.setPreferredSize(new java.awt.Dimension(627, 28));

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

        jPanel13.add(jPanel14, java.awt.BorderLayout.LINE_START);

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblHeader, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblHeader1, javax.swing.GroupLayout.PREFERRED_SIZE, 262, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 253, Short.MAX_VALUE)
                .addComponent(jPanel13, javax.swing.GroupLayout.PREFERRED_SIZE, 455, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(pnlHeaderLayout.createSequentialGroup()
                        .addComponent(lblHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, 0)
                        .addComponent(lblHeader1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jPanel13, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 0, 0))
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

        jLabel2.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("6 rombel aktif");
        jLabel2.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));
        jPanel3.add(jLabel2, java.awt.BorderLayout.PAGE_END);

        jLabel3.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 28)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("180");
        jLabel3.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));
        jPanel3.add(jLabel3, java.awt.BorderLayout.CENTER);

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

        jLabel5.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 28)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(22, 32, 27));
        jLabel5.setText("158");
        jLabel5.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));
        jPanel4.add(jLabel5, java.awt.BorderLayout.CENTER);

        jLabel6.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(34, 118, 75));
        jLabel6.setText("87.8% kehadiran");
        jLabel6.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));
        jPanel4.add(jLabel6, java.awt.BorderLayout.PAGE_END);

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

        jLabel8.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 28)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(22, 32, 27));
        jLabel8.setText("7");
        jLabel8.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));
        jPanel5.add(jLabel8, java.awt.BorderLayout.CENTER);

        jLabel9.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(34, 118, 75));
        jLabel9.setText("Lewat 07:00");
        jLabel9.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));
        jPanel5.add(jLabel9, java.awt.BorderLayout.PAGE_END);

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

        jLabel11.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 28)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(22, 32, 27));
        jLabel11.setText("121");
        jLabel11.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));
        jPanel6.add(jLabel11, java.awt.BorderLayout.CENTER);

        jLabel12.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(34, 118, 75));
        jLabel12.setText("37 belum scan pulang");
        jLabel12.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));
        jPanel6.add(jLabel12, java.awt.BorderLayout.PAGE_END);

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

        btnCatatBerangkat.setBackground(new java.awt.Color(20, 77, 50));
        btnCatatBerangkat.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnCatatBerangkat.setForeground(new java.awt.Color(255, 255, 255));
        btnCatatBerangkat.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/IconCheckPutih.png"))); // NOI18N
        btnCatatBerangkat.setText("Catat Berangkat");
        btnCatatBerangkat.setIconTextGap(8);
        btnCatatBerangkat.setMargin(new java.awt.Insets(0, 0, 0, 0));
        btnCatatBerangkat.setPreferredSize(new java.awt.Dimension(170, 21));
        btnCatatBerangkat.addActionListener(this::btnCatatBerangkatActionPerformed);
        jPanel18.add(btnCatatBerangkat, java.awt.BorderLayout.LINE_END);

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
        eksporData();
    }//GEN-LAST:event_btnEksporActionPerformed

    private void cKelasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cKelasActionPerformed
        // update filter kelas
        Object pilihanKelas = cKelas.getSelectedItem();
        
        if (pilihanKelas == null) {
            kelasFilter = "SEMUA";
        } else if (pilihanKelas.toString().equals("Semua Kelas")) {
            kelasFilter = "SEMUA";
        } else {
            kelasFilter = pilihanKelas.toString();
        }
        
        // refresh tabel dan statistik
        loadTable();
        loadStatistik();
    }//GEN-LAST:event_cKelasActionPerformed

    private void tglBerangkatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tglBerangkatActionPerformed
        // set mode berangkat
        if (tglBerangkat.isSelected()) {
            modeTampilan = "BERANGKAT";
            btnCatatBerangkat.setText("Catat Berangkat");
            loadTable();
            loadStatistik();
        }
    }//GEN-LAST:event_tglBerangkatActionPerformed

    private void tglPulangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tglPulangActionPerformed
        // set mode pulang
        if (tglPulang.isSelected()) {
            modeTampilan = "PULANG";
            btnCatatBerangkat.setText("Catat Pulang");
            loadTable();
            loadStatistik();
        }
    }//GEN-LAST:event_tglPulangActionPerformed

    private void btnCatatBerangkatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCatatBerangkatActionPerformed
        int barisTerpilih = tblHasilScan.getSelectedRow();
        
        if (barisTerpilih == -1) {
            ModalWarning.showWarning(this, "Peringatan", "Pilih siswa di tabel terlebih dahulu");
            return;
        }
        
        // ambil data siswa dari baris terpilih
        int barisModel = tblHasilScan.convertRowIndexToModel(barisTerpilih);
        javax.swing.table.TableModel model = tblHasilScan.getModel();
        
        String nis = model.getValueAt(barisModel, 0).toString();
        String nama = model.getValueAt(barisModel, 1).toString();
        String kelas = model.getValueAt(barisModel, 2).toString();
        
        // cari mainframe lewat parent hierarchy
        java.awt.Container parent = this.getParent();
        
        while (parent != null) {
            if (parent instanceof views.MainFrame) {
                views.MainFrame mainFrame = (views.MainFrame) parent;
                mainFrame.bukaAbsensiManual(modeTampilan, nis, nama, kelas);
                return;
            }
            parent = parent.getParent();
        }
        
        // jika tidak ketemu mainframe tampilkan pesan manual
        String pesan = "Gunakan menu 'Absensi QR > Scan QR' lalu pilih tab 'Manual' untuk mencatat kehadiran";
        ModalWarning.showWarning(this, "Info", pesan);
    }//GEN-LAST:event_btnCatatBerangkatActionPerformed

    private void tblHasilScanMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblHasilScanMouseClicked
        int baris = tblHasilScan.getSelectedRow();
        if (baris < 0) {
            return;
        }
        
        int barisModel = tblHasilScan.convertRowIndexToModel(baris);
        javax.swing.table.TableModel model = tblHasilScan.getModel();
        
        String nis = model.getValueAt(barisModel, 0).toString();
        String nama = model.getValueAt(barisModel, 1).toString();
        String kelas = model.getValueAt(barisModel, 2).toString();
        String berangkat = model.getValueAt(barisModel, 3).toString();
        String pulang = model.getValueAt(barisModel, 4).toString();
        
        tIdAbsensi.setText(nis);
        tNis.setText(nis);
        tNamaSiswa.setText(nama);
        tKelas.setText(kelas);
        tBerangkat.setText(berangkat);
        tPulang.setText(pulang);
        
        btnCatatBerangkat.setEnabled(true);
    }//GEN-LAST:event_tblHasilScanMouseClicked


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCatatBerangkat;
    private javax.swing.JButton btnEkspor;
    private javax.swing.JComboBox<String> cKelas;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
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
    private javax.swing.JPanel jPanel8;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblHeader;
    private javax.swing.JLabel lblHeader1;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JLabel tBerangkat;
    private javax.swing.JLabel tIdAbsensi;
    private javax.swing.JLabel tKelas;
    private javax.swing.JLabel tNamaSiswa;
    private javax.swing.JLabel tNis;
    private javax.swing.JLabel tPulang;
    private javax.swing.JLabel tStatus;
    private javax.swing.JTable tblHasilScan;
    private javax.swing.JToggleButton tglBerangkat;
    private javax.swing.ButtonGroup tglBerangkatPulang;
    private javax.swing.JToggleButton tglPulang;
    private javax.swing.JLabel tketerangan;
    // End of variables declaration//GEN-END:variables
}
