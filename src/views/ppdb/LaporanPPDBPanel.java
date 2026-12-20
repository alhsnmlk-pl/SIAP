/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package views.ppdb;

import views.util.UiStyles;
import views.util.StyleTabel;
import models.modelLaporanPPDB;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.DefaultTableModel;
/**
 *
 * @author Al
 */
public class LaporanPPDBPanel extends javax.swing.JPanel {

    private List<modelLaporanPPDB> daftarLaporan = new ArrayList<>();
    private boolean memuatFilter;
    private String idPeriodeTerpilih;

    /**
     * Creates new form LaporanPPDB
     */
    public LaporanPPDBPanel() {
        // siapin tampilan panel laporan PPDB
        initComponents();
        UiStyles.setSvgIcon(btnCetakPDF, "IconPrint.svg");
        StyleTabel.pasang(jPanel7,tblLaporanPPDB, 100, 220, 150, 160);
        UiStyles.setRoundedPanel(jPanel2, 0, 0, 0, 0, 32, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel3, 0, 0, 0, 0, 32, "#ECEDEB", 1f);

        UiStyles.setComboBoxStyle(cDaftarSiswa);
        UiStyles.setComboBoxStyle(cStatus);
        UiStyles.setComboBoxStyle(cTahunAjaran);
        UiStyles.setPrimaryButton(btnTampilanPritinjau);
        UiStyles.setSecondaryButton(btnCetakPDF);

        btnCetakPDF.setEnabled(false);

        // Pilihan jenis laporan
        cDaftarSiswa.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{
            "Daftar Siswa Diterima",
            "Seluruh Pendaftar",
            "Rekap Status"})
        );

        // Pilihan status
        cStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{
            "Semua Status",
            "Diterima",
            "Ditolak",
            "Menunggu",
            "Terverifikasi"})
        );

        // load periode PPDB
        muatDaftarPeriode();

        // set default jenis laporan
        cDaftarSiswa.setSelectedIndex(0);
        aturKomponen();
    }

    private void muatDaftarPeriode() {
        memuatFilter = true;
        try {
            cTahunAjaran.removeAllItems();
            List<Object[]> periode = new modelLaporanPPDB().ambilSemuaPeriode();
            for (Object[] p : periode) {
                cTahunAjaran.addItem(p[1].toString()); // tampilkan nama tahun + periode
            }
            if (!periode.isEmpty()) {
                idPeriodeTerpilih = periode.get(0)[0].toString(); // simpan id periode pertama
            }
        } finally {
            memuatFilter = false;
        }
    }

    private void aturKomponen() {
        String jenisLaporan = (String) cDaftarSiswa.getSelectedItem();
        
        if ("Rekap Status".equals(jenisLaporan)) {
            cStatus.setEnabled(false);
        } else if ("Daftar Siswa Diterima".equals(jenisLaporan)) {
            cStatus.setEnabled(false);
        } else {
            cStatus.setEnabled(true);
        }
    }

    private void tampilkanLaporan() {
        String jenisLaporan = (String) cDaftarSiswa.getSelectedItem();
        String status = (String) cStatus.getSelectedItem();
        
        if (idPeriodeTerpilih == null) {
            views.dialog.info.ModalGagal.showGagal(this, "Gagal", "Pilih periode PPDB terlebih dahulu");
            return;
        }

        DefaultTableModel model = (DefaultTableModel) tblLaporanPPDB.getModel();
        model.setRowCount(0);
        daftarLaporan.clear();

        if ("Rekap Status".equals(jenisLaporan)) {
            // tampilkan rekap status
            model.setColumnIdentifiers(new Object[]{"Status", "Jumlah"});
            daftarLaporan = new modelLaporanPPDB().laporanRekapStatus(idPeriodeTerpilih);
            
            for (modelLaporanPPDB lap : daftarLaporan) {
                model.addRow(new Object[]{
                    lap.getStatus(),
                    lap.getJumlah()
                });
            }
            
            jLabel10.setText("Menampilkan rekap status PPDB");
            
        } else {
            // tampilkan daftar pendaftar
            model.setColumnIdentifiers(new Object[]{
                "No", "NISN", "Nama Lengkap", "JK", "Sekolah Asal", "Status", "Tanggal Daftar"
            });
            
            String filterStatus = "Daftar Siswa Diterima".equals(jenisLaporan) ? "Diterima" : status;
            daftarLaporan = new modelLaporanPPDB().laporanDaftarPendaftar(idPeriodeTerpilih, filterStatus);
            
            SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm");
            int no = 1;
            for (modelLaporanPPDB lap : daftarLaporan) {
                model.addRow(new Object[]{
                    no++,
                    lap.getNisn() != null ? lap.getNisn() : "-",
                    lap.getNamaLengkap(),
                    lap.getJenisKelamin(),
                    lap.getNamaSekolah() != null ? lap.getNamaSekolah() : "-",
                    lap.getStatus(),
                    sdf.format(lap.getTanggalDaftar())
                });
            }
            
            jLabel10.setText("Menampilkan " + daftarLaporan.size() + " pendaftar");
        }

        // update judul laporan
        String namaTahun = new modelLaporanPPDB().ambilNamaTahunByTahun(idPeriodeTerpilih);
        jLabel7.setText("Laporan " + jenisLaporan + " PPDB · TP " + (namaTahun != null ? namaTahun : "-"));
        
        btnCetakPDF.setEnabled(!daftarLaporan.isEmpty());
    }
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        lblHeader = new javax.swing.JLabel();
        lblHeader1 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        jPanel13 = new javax.swing.JPanel();
        jPanel18 = new javax.swing.JPanel();
        jPanel14 = new javax.swing.JPanel();
        cDaftarSiswa = new javax.swing.JComboBox<>();
        jLabel2 = new javax.swing.JLabel();
        jPanel15 = new javax.swing.JPanel();
        cStatus = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        jPanel16 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        cTahunAjaran = new javax.swing.JComboBox<>();
        jPanel17 = new javax.swing.JPanel();
        btnTampilanPritinjau = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        btnCetakPDF = new javax.swing.JButton();
        jPanel8 = new javax.swing.JPanel();
        jPanel9 = new javax.swing.JPanel();
        jPanel19 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jPanel10 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jPanel7 = new javax.swing.JPanel();
        tblLaporanPPDB = new javax.swing.JTable();
        jPanel11 = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();

        setPreferredSize(new java.awt.Dimension(0, 0));
        setLayout(new java.awt.BorderLayout());

        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 16, 0));
        pnlHeader.setMinimumSize(new java.awt.Dimension(958, 69));
        pnlHeader.setOpaque(false);
        pnlHeader.setPreferredSize(new java.awt.Dimension(1124, 69));

        lblHeader.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 20)); // NOI18N
        lblHeader.setForeground(new java.awt.Color(22, 32, 27));
        lblHeader.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHeader.setText("Laporan PPDB");
        lblHeader.setMaximumSize(new java.awt.Dimension(627, 25));
        lblHeader.setMinimumSize(new java.awt.Dimension(627, 25));
        lblHeader.setPreferredSize(new java.awt.Dimension(627, 25));

        lblHeader1.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        lblHeader1.setForeground(new java.awt.Color(102, 112, 107));
        lblHeader1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHeader1.setText("Susun dan cetak laporan penerimaan peserta didik baru");
        lblHeader1.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 0, 0));
        lblHeader1.setMaximumSize(new java.awt.Dimension(627, 28));
        lblHeader1.setMinimumSize(new java.awt.Dimension(627, 28));
        lblHeader1.setPreferredSize(new java.awt.Dimension(627, 28));

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lblHeader1, javax.swing.GroupLayout.PREFERRED_SIZE, 378, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblHeader, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addContainerGap(601, Short.MAX_VALUE))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addComponent(lblHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(lblHeader1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        add(pnlHeader, java.awt.BorderLayout.PAGE_START);

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setOpaque(false);
        jPanel1.setLayout(new java.awt.BorderLayout(16, 16));

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setPreferredSize(new java.awt.Dimension(308, 512));
        jPanel2.setLayout(new java.awt.BorderLayout());

        jPanel4.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 0, 24));
        jPanel4.setOpaque(false);
        jPanel4.setPreferredSize(new java.awt.Dimension(305, 40));
        jPanel4.setLayout(new java.awt.CardLayout());

        jLabel1.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        jLabel1.setText("Parameter Laporan");
        jPanel4.add(jLabel1, "card2");

        jPanel2.add(jPanel4, java.awt.BorderLayout.PAGE_START);

        jPanel6.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 24, 24));
        jPanel6.setOpaque(false);
        jPanel6.setLayout(new java.awt.CardLayout());

        jPanel13.setOpaque(false);
        jPanel13.setLayout(new java.awt.BorderLayout());

        jPanel18.setOpaque(false);
        jPanel18.setPreferredSize(new java.awt.Dimension(170, 264));
        jPanel18.setLayout(new java.awt.GridLayout(3, 0, 16, 16));

        jPanel14.setOpaque(false);
        jPanel14.setLayout(new java.awt.BorderLayout(8, 8));

        cDaftarSiswa.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        cDaftarSiswa.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Daftar Siswa Diterima", "Seluruh Pendaftar", "Rekap Status" }));
        cDaftarSiswa.addActionListener(this::cDaftarSiswaActionPerformed);
        jPanel14.add(cDaftarSiswa, java.awt.BorderLayout.CENTER);

        jLabel2.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(102, 112, 107));
        jLabel2.setText("Jenis Laporan");
        jLabel2.setPreferredSize(new java.awt.Dimension(71, 24));
        jPanel14.add(jLabel2, java.awt.BorderLayout.PAGE_START);

        jPanel18.add(jPanel14);

        jPanel15.setOpaque(false);
        jPanel15.setLayout(new java.awt.BorderLayout(8, 8));

        cStatus.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        cStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Diterima", "Ditolak" }));
        cStatus.addActionListener(this::cStatusActionPerformed);
        jPanel15.add(cStatus, java.awt.BorderLayout.CENTER);

        jLabel3.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(102, 112, 107));
        jLabel3.setText("Status");
        jLabel3.setPreferredSize(new java.awt.Dimension(32, 24));
        jPanel15.add(jLabel3, java.awt.BorderLayout.PAGE_START);

        jPanel18.add(jPanel15);

        jPanel16.setOpaque(false);
        jPanel16.setLayout(new java.awt.BorderLayout(8, 8));

        jLabel4.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(102, 112, 107));
        jLabel4.setText("Tahun Pelajaran");
        jLabel4.setPreferredSize(new java.awt.Dimension(85, 24));
        jPanel16.add(jLabel4, java.awt.BorderLayout.PAGE_START);

        cTahunAjaran.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        cTahunAjaran.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cTahunAjaran.addActionListener(this::cTahunAjaranActionPerformed);
        jPanel16.add(cTahunAjaran, java.awt.BorderLayout.CENTER);

        jPanel18.add(jPanel16);

        jPanel13.add(jPanel18, java.awt.BorderLayout.PAGE_START);

        jPanel17.setOpaque(false);
        jPanel17.setLayout(new java.awt.BorderLayout());

        btnTampilanPritinjau.setBackground(new java.awt.Color(20, 77, 50));
        btnTampilanPritinjau.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnTampilanPritinjau.setForeground(new java.awt.Color(255, 255, 255));
        btnTampilanPritinjau.setText("Tampilkan Pritinjau");
        btnTampilanPritinjau.setPreferredSize(new java.awt.Dimension(133, 40));
        btnTampilanPritinjau.addActionListener(this::btnTampilanPritinjauActionPerformed);
        jPanel17.add(btnTampilanPritinjau, java.awt.BorderLayout.PAGE_END);

        jPanel13.add(jPanel17, java.awt.BorderLayout.CENTER);

        jPanel6.add(jPanel13, "card2");

        jPanel2.add(jPanel6, java.awt.BorderLayout.CENTER);

        jPanel1.add(jPanel2, java.awt.BorderLayout.LINE_START);

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setLayout(new java.awt.BorderLayout());

        jPanel5.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 0, 24));
        jPanel5.setOpaque(false);
        jPanel5.setPreferredSize(new java.awt.Dimension(630, 55));
        jPanel5.setLayout(new java.awt.BorderLayout());

        jLabel5.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        jLabel5.setText("Pratinjau Laporan ");
        jPanel5.add(jLabel5, java.awt.BorderLayout.LINE_START);

        btnCetakPDF.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/IconPrint.png"))); // NOI18N
        btnCetakPDF.setText("Cetak PDF");
        btnCetakPDF.setPreferredSize(new java.awt.Dimension(130, 23));
        btnCetakPDF.addActionListener(this::btnCetakPDFActionPerformed);
        jPanel5.add(btnCetakPDF, java.awt.BorderLayout.LINE_END);

        jPanel3.add(jPanel5, java.awt.BorderLayout.PAGE_START);

        jPanel8.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));
        jPanel8.setOpaque(false);
        jPanel8.setLayout(new java.awt.BorderLayout(16, 16));

        jPanel9.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0, 0, 0)), javax.swing.BorderFactory.createEmptyBorder(0, 0, 16, 0)));
        jPanel9.setOpaque(false);
        jPanel9.setPreferredSize(new java.awt.Dimension(607, 65));
        jPanel9.setLayout(new java.awt.CardLayout());

        jPanel19.setOpaque(false);
        jPanel19.setLayout(new java.awt.GridLayout(2, 0));

        jLabel6.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        jLabel6.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel6.setText("MTs DARUL ULUM KEPEL");
        jPanel19.add(jLabel6);

        jLabel7.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        jLabel7.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel7.setText("Laporan Siswa Diterima PPDB · TP 2026/2027");
        jPanel19.add(jLabel7);

        jPanel9.add(jPanel19, "card2");

        jPanel8.add(jPanel9, java.awt.BorderLayout.PAGE_START);

        jPanel10.setOpaque(false);
        jPanel10.setLayout(new java.awt.CardLayout());

        jScrollPane1.setBackground(new java.awt.Color(255, 255, 255));
        jScrollPane1.setBorder(null);
        jScrollPane1.setOpaque(false);

        jPanel7.setBackground(new java.awt.Color(255, 255, 255));
        jPanel7.setLayout(new java.awt.CardLayout());

        tblLaporanPPDB.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        tblLaporanPPDB.setShowGrid(true);
        jPanel7.add(tblLaporanPPDB, "card3");

        jScrollPane1.setViewportView(jPanel7);

        jPanel10.add(jScrollPane1, "card2");

        jPanel8.add(jPanel10, java.awt.BorderLayout.CENTER);

        jPanel11.setOpaque(false);

        jLabel8.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(102, 112, 107));
        jLabel8.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel8.setText("Panitia PPDB");

        jLabel9.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 1, 14)); // NOI18N
        jLabel9.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel9.setText("Fajar Anhari");

        jLabel10.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(102, 112, 107));
        jLabel10.setText("Menampilkan 2 dari 27 siswa diterima (pritinjau)");

        javax.swing.GroupLayout jPanel11Layout = new javax.swing.GroupLayout(jPanel11);
        jPanel11.setLayout(jPanel11Layout);
        jPanel11Layout.setHorizontalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel11Layout.createSequentialGroup()
                .addContainerGap(478, Short.MAX_VALUE)
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(48, 48, 48))
            .addGroup(jPanel11Layout.createSequentialGroup()
                .addComponent(jLabel10)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel11Layout.setVerticalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel11Layout.createSequentialGroup()
                .addComponent(jLabel10)
                .addGap(15, 15, 15)
                .addComponent(jLabel8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 37, Short.MAX_VALUE)
                .addComponent(jLabel9))
        );

        jPanel8.add(jPanel11, java.awt.BorderLayout.PAGE_END);

        jPanel3.add(jPanel8, java.awt.BorderLayout.CENTER);

        jPanel1.add(jPanel3, java.awt.BorderLayout.CENTER);

        add(jPanel1, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void cStatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cStatusActionPerformed
        if (!memuatFilter) {
            aturKomponen();
            btnCetakPDF.setEnabled(false);
        }
    }//GEN-LAST:event_cStatusActionPerformed

    private void cDaftarSiswaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cDaftarSiswaActionPerformed
        if (!memuatFilter) {
            aturKomponen();
            btnCetakPDF.setEnabled(false);
        }
    }//GEN-LAST:event_cDaftarSiswaActionPerformed

    private void btnTampilanPritinjauActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTampilanPritinjauActionPerformed
        tampilkanLaporan();
    }//GEN-LAST:event_btnTampilanPritinjauActionPerformed

    private void btnCetakPDFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCetakPDFActionPerformed
        if (daftarLaporan.isEmpty()) {
            views.dialog.info.ModalGagal.showGagal(this, "Gagal", "Tidak ada data untuk dicetak");
            return;
        }
        
        String jenisLaporan = (String) cDaftarSiswa.getSelectedItem();
        String status = (String) cStatus.getSelectedItem();
        
        // info header
        java.util.Map<String, String> infoLaporan = new java.util.LinkedHashMap<>();
        String namaTahun = new modelLaporanPPDB().ambilNamaTahunByTahun(idPeriodeTerpilih);
        infoLaporan.put("Tahun Pelajaran", namaTahun != null ? namaTahun : "-");
        infoLaporan.put("Jenis Laporan", jenisLaporan);
        
        if (!"Rekap Status".equals(jenisLaporan) && cStatus.isEnabled()) {
            infoLaporan.put("Status", status);
        }
        
        // susun nama file
        String detailFile = jenisLaporan.replace(" ", "_");
        if (!"Rekap Status".equals(jenisLaporan) && cStatus.isEnabled() && !"Semua Status".equals(status)) {
            detailFile += "_" + status;
        }
        
        String namaFile = "Laporan_PPDB_" + detailFile + "_" + 
                         (namaTahun != null ? namaTahun.replace("/", "-") : "");
        namaFile = namaFile.replaceAll("[\\\\/:*?\"<>|]", "-").replace(" ", "_") + ".pdf";
        
        javax.swing.JFileChooser fileChooser = new javax.swing.JFileChooser();
        fileChooser.setDialogTitle("Simpan Laporan PDF");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PDF Files", "pdf"));
        fileChooser.setSelectedFile(new java.io.File(namaFile));
        
        if (fileChooser.showSaveDialog(this) == javax.swing.JFileChooser.APPROVE_OPTION) {
            String filePath = fileChooser.getSelectedFile().getAbsolutePath();
            if (!filePath.toLowerCase().endsWith(".pdf")) {
                filePath += ".pdf";
            }
            
            // footer info
            java.util.Map<String, String> footerInfo = new java.util.LinkedHashMap<>();
            if ("Rekap Status".equals(jenisLaporan)) {
                int totalPendaftar = 0;
                for (modelLaporanPPDB lap : daftarLaporan) {
                    totalPendaftar += lap.getJumlah();
                }
                footerInfo.put("Total Pendaftar", String.valueOf(totalPendaftar));
            } else {
                footerInfo.put("Total Data", tblLaporanPPDB.getRowCount() + " pendaftar");
            }
            
            boolean sukses = views.util.CetakPDF.exportToPDF(
                    tblLaporanPPDB, filePath, "Laporan PPDB",
                    infoLaporan, footerInfo);
            
            if (sukses) {
                views.dialog.info.ModalInformasi.showMessage(this, "Berhasil",
                        "Laporan PDF berhasil disimpan ke:\n" + filePath);
            }
        }
    }//GEN-LAST:event_btnCetakPDFActionPerformed

    private void cTahunAjaranActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cTahunAjaranActionPerformed
        if (!memuatFilter && cTahunAjaran.getSelectedIndex() >= 0) {
            btnCetakPDF.setEnabled(false);
            // update id periode terpilih
            List<Object[]> periode = new modelLaporanPPDB().ambilSemuaPeriode();
            if (!periode.isEmpty() && cTahunAjaran.getSelectedIndex() < periode.size()) {
                idPeriodeTerpilih = periode.get(cTahunAjaran.getSelectedIndex())[0].toString();
            }
        }
    }//GEN-LAST:event_cTahunAjaranActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCetakPDF;
    private javax.swing.JButton btnTampilanPritinjau;
    private javax.swing.JComboBox<String> cDaftarSiswa;
    private javax.swing.JComboBox<String> cStatus;
    private javax.swing.JComboBox<String> cTahunAjaran;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel13;
    private javax.swing.JPanel jPanel14;
    private javax.swing.JPanel jPanel15;
    private javax.swing.JPanel jPanel16;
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
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblHeader;
    private javax.swing.JLabel lblHeader1;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JTable tblLaporanPPDB;
    // End of variables declaration//GEN-END:variables
}
