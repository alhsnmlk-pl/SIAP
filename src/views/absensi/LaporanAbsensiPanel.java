/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */

package views.absensi;

import views.util.UiStyles;
import views.util.StyleTabel;

import config.koneksi;
import models.modelLaporanAbsensi;

import java.awt.Font;
import java.io.File;
import java.io.FileOutputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.sql.Date;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;


/**
 *
 * @author Al
 */
public class LaporanAbsensiPanel extends javax.swing.JPanel {

       
    private final modelLaporanAbsensi model =
            new modelLaporanAbsensi();

    private List<modelLaporanAbsensi> dataLaporan =
            new ArrayList<>();

    private DefaultTableModel tabelModel;

    private final SimpleDateFormat formatTanggal =
            new SimpleDateFormat("dd-MM-yyyy");

    private final SimpleDateFormat formatWaktu =
            new SimpleDateFormat("HH:mm:ss");

    /**
     * Creates new form LaporanAbsensi
     */
    public LaporanAbsensiPanel() {
        // siapin tampilan panel laporan absensi
        
    initComponents();

    StyleTabel.lebar(
            tblLaporanAbsensi,
            100, 220, 150, 160
    );

    UiStyles.setRoundedPanel(
            jPanel2, 0, 0, 0, 0, 32, "#ECEDEB", 1f
    );

    UiStyles.setRoundedPanel(
            jPanel3, 0, 0, 0, 0, 32, "#ECEDEB", 1f
    );

    UiStyles.setComboBoxStyle(cJenisLaporan);
    UiStyles.setComboBoxStyle(cSiswa);
    UiStyles.setComboBoxStyle(cKelas);

    UiStyles.setPrimaryButton(btnTampilPritinjau);
    UiStyles.setSecondaryButton(btnCetakPDF);

    // Pilihan sesi absensi
    cSiswa.setModel(new DefaultComboBoxModel<>(
            new String[]{
                "Berangkat & Pulang",
                "Berangkat Saja",
                "Pulang Saja"
            }
    ));

    aturTabel();
    loadDataKelas();

    btnCetakPDF.setEnabled(false);
}


    
    private void aturTabel() {
        tabelModel = new DefaultTableModel();

        tblLaporanAbsensi.setModel(tabelModel);

        tblLaporanAbsensi.setRowHeight(30);

        tblLaporanAbsensi.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 12)
        );
    }

private void loadDataKelas() {

    DefaultComboBoxModel<String> comboModel =
            new DefaultComboBoxModel<>();

    comboModel.addElement("Semua Kelas");

    cKelas.setModel(comboModel);
         
}

private void tampilkanLaporan() {

    java.util.Date tanggalAwal = tgglDariTanggal.getDate();
    java.util.Date tanggalAkhir = tgglSampai.getDate();

    if (tanggalAwal == null || tanggalAkhir == null) {
        JOptionPane.showMessageDialog(
                this,
                "Silakan pilih tanggal awal dan tanggal akhir."
        );
        return;
    }

    if (tanggalAwal.after(tanggalAkhir)) {
        JOptionPane.showMessageDialog(
                this,
                "Tanggal awal tidak boleh melebihi tanggal akhir."
        );
        return;
    }

    Date dari = new Date(tanggalAwal.getTime());
    Date sampai = new Date(tanggalAkhir.getTime());

    dataLaporan = model.tampilSemua(
            dari,
            sampai,
            null,
            null
    );

    isiTabelLaporan();

    btnCetakPDF.setEnabled(!dataLaporan.isEmpty());

    if (dataLaporan.isEmpty()) {
        JOptionPane.showMessageDialog(
                this,
                "Data absensi tidak ditemukan."
        );
    }

}

    


private void isiTabelLaporan() {

    String sesi = String.valueOf(cSiswa.getSelectedItem());

    tabelModel = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    tabelModel.addColumn("No");
    tabelModel.addColumn("Tanggal");
    tabelModel.addColumn("NIS");
    tabelModel.addColumn("Nama Siswa");
    tabelModel.addColumn("Kelas");
    tabelModel.addColumn("Status");

    if (sesi.equals("Berangkat & Pulang")
            || sesi.equals("Berangkat Saja")) {
        tabelModel.addColumn("Berangkat");
    }

    if (sesi.equals("Berangkat & Pulang")
            || sesi.equals("Pulang Saja")) {
        tabelModel.addColumn("Pulang");
    }

    int no = 1;

    for (modelLaporanAbsensi data : dataLaporan) {

        List<Object> baris = new ArrayList<>();

        baris.add(no++);

        baris.add(
                data.getTanggal() == null
                ? "-"
                : formatTanggal.format(data.getTanggal())
        );

        baris.add(data.getNis());
        baris.add(data.getNamaLengkap());
        baris.add(data.getNamaKelas());
        baris.add(data.getStatus());

        if (sesi.equals("Berangkat & Pulang")
                || sesi.equals("Berangkat Saja")) {

            baris.add(
                    data.getBerangkatPada() == null
                    ? "-"
                    : formatWaktu.format(data.getBerangkatPada())
            );
        }

        if (sesi.equals("Berangkat & Pulang")
                || sesi.equals("Pulang Saja")) {

            baris.add(
                    data.getPulangPada() == null
                    ? "-"
                    : formatWaktu.format(data.getPulangPada())
            );
        }

        tabelModel.addRow(baris.toArray());
    }

    tblLaporanAbsensi.setModel(tabelModel);

    tblLaporanAbsensi.setRowHeight(30);

    tblLaporanAbsensi.getTableHeader().setFont(
            new Font("Segoe UI", Font.BOLD, 12)
    );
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
        cJenisLaporan = new javax.swing.JComboBox<>();
        jLabel2 = new javax.swing.JLabel();
        jPanel15 = new javax.swing.JPanel();
        cSiswa = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        jPanel20 = new javax.swing.JPanel();
        cKelas = new javax.swing.JComboBox<>();
        jLabel11 = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        jPanel16 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        tgglDariTanggal = new com.toedter.calendar.JDateChooser();
        jPanel21 = new javax.swing.JPanel();
        jLabel12 = new javax.swing.JLabel();
        tgglSampai = new com.toedter.calendar.JDateChooser();
        jPanel17 = new javax.swing.JPanel();
        btnTampilPritinjau = new javax.swing.JButton();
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
        tblLaporanAbsensi = new javax.swing.JTable();
        jPanel11 = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        lblKepalaSekolah = new javax.swing.JLabel();

        setLayout(new java.awt.BorderLayout());

        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 16, 0));
        pnlHeader.setMinimumSize(new java.awt.Dimension(958, 69));
        pnlHeader.setOpaque(false);
        pnlHeader.setPreferredSize(new java.awt.Dimension(1124, 69));

        lblHeader.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 20)); // NOI18N
        lblHeader.setForeground(new java.awt.Color(22, 32, 27));
        lblHeader.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHeader.setText("Laporan Absensi");
        lblHeader.setMaximumSize(new java.awt.Dimension(627, 25));
        lblHeader.setMinimumSize(new java.awt.Dimension(627, 25));
        lblHeader.setPreferredSize(new java.awt.Dimension(627, 25));

        lblHeader1.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        lblHeader1.setForeground(new java.awt.Color(102, 112, 107));
        lblHeader1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHeader1.setText("Susun dan cetak laporan kehadiran berangkat & pulang");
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
                .addContainerGap(580, Short.MAX_VALUE))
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
        jPanel18.setPreferredSize(new java.awt.Dimension(170, 351));
        jPanel18.setLayout(new java.awt.GridLayout(4, 0, 16, 16));

        jPanel14.setOpaque(false);
        jPanel14.setLayout(new java.awt.BorderLayout(8, 8));

        cJenisLaporan.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        cJenisLaporan.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Rekap Bulanan", "Rekap Harian", "Per Kelas", "Per Siswa" }));
        cJenisLaporan.addActionListener(this::cJenisLaporanActionPerformed);
        jPanel14.add(cJenisLaporan, java.awt.BorderLayout.CENTER);

        jLabel2.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(102, 112, 107));
        jLabel2.setText("Jenis Laporan");
        jLabel2.setPreferredSize(new java.awt.Dimension(71, 24));
        jPanel14.add(jLabel2, java.awt.BorderLayout.PAGE_START);

        jPanel18.add(jPanel14);

        jPanel15.setOpaque(false);
        jPanel15.setLayout(new java.awt.BorderLayout(8, 8));

        cSiswa.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        cSiswa.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Berangkat & Pulang", "Berangkat Saja", "pulang Saja", " " }));
        cSiswa.addActionListener(this::cSiswaActionPerformed);
        jPanel15.add(cSiswa, java.awt.BorderLayout.CENTER);

        jLabel3.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(102, 112, 107));
        jLabel3.setText("Sesi Absensi");
        jLabel3.setPreferredSize(new java.awt.Dimension(32, 24));
        jPanel15.add(jLabel3, java.awt.BorderLayout.PAGE_START);

        jPanel18.add(jPanel15);

        jPanel20.setOpaque(false);
        jPanel20.setLayout(new java.awt.BorderLayout(8, 8));

        cKelas.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        cKelas.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua Kelas", "7A", "7B", "8A", "8B", "9A", " " }));
        cKelas.addActionListener(this::cKelasActionPerformed);
        jPanel20.add(cKelas, java.awt.BorderLayout.CENTER);

        jLabel11.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(102, 112, 107));
        jLabel11.setText("Kelas");
        jLabel11.setPreferredSize(new java.awt.Dimension(32, 24));
        jPanel20.add(jLabel11, java.awt.BorderLayout.PAGE_START);

        jPanel18.add(jPanel20);

        jPanel7.setOpaque(false);
        jPanel7.setLayout(new java.awt.GridLayout(1, 2, 16, 16));

        jPanel16.setOpaque(false);
        jPanel16.setLayout(new java.awt.BorderLayout(8, 8));

        jLabel4.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(102, 112, 107));
        jLabel4.setText("Dari Tanggal");
        jLabel4.setPreferredSize(new java.awt.Dimension(85, 24));
        jPanel16.add(jLabel4, java.awt.BorderLayout.PAGE_START);
        jPanel16.add(tgglDariTanggal, java.awt.BorderLayout.CENTER);

        jPanel7.add(jPanel16);

        jPanel21.setOpaque(false);
        jPanel21.setLayout(new java.awt.BorderLayout(8, 8));

        jLabel12.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(102, 112, 107));
        jLabel12.setText("Sampai");
        jLabel12.setPreferredSize(new java.awt.Dimension(85, 24));
        jPanel21.add(jLabel12, java.awt.BorderLayout.PAGE_START);
        jPanel21.add(tgglSampai, java.awt.BorderLayout.CENTER);

        jPanel7.add(jPanel21);

        jPanel18.add(jPanel7);

        jPanel13.add(jPanel18, java.awt.BorderLayout.PAGE_START);

        jPanel17.setOpaque(false);
        jPanel17.setLayout(new java.awt.BorderLayout());

        btnTampilPritinjau.setBackground(new java.awt.Color(20, 77, 50));
        btnTampilPritinjau.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnTampilPritinjau.setForeground(new java.awt.Color(255, 255, 255));
        btnTampilPritinjau.setText("Tampilkan Pritinjau");
        btnTampilPritinjau.setPreferredSize(new java.awt.Dimension(133, 40));
        btnTampilPritinjau.addActionListener(this::btnTampilPritinjauActionPerformed);
        jPanel17.add(btnTampilPritinjau, java.awt.BorderLayout.PAGE_END);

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
        jLabel7.setText("Laporan Kehadiran Siswa (Berangkat & Pulang) · September 2026");
        jPanel19.add(jLabel7);

        jPanel9.add(jPanel19, "card2");

        jPanel8.add(jPanel9, java.awt.BorderLayout.PAGE_START);

        jPanel10.setOpaque(false);
        jPanel10.setLayout(new java.awt.CardLayout());

        tblLaporanAbsensi.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(tblLaporanAbsensi);

        jPanel10.add(jScrollPane1, "card2");

        jPanel8.add(jPanel10, java.awt.BorderLayout.CENTER);

        jPanel11.setOpaque(false);
        jPanel11.setPreferredSize(new java.awt.Dimension(586, 88));

        jLabel8.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(102, 112, 107));
        jLabel8.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel8.setText("Kepala Madrasah");

        lblKepalaSekolah.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 1, 14)); // NOI18N
        lblKepalaSekolah.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblKepalaSekolah.setText("Bu Zumar");

        javax.swing.GroupLayout jPanel11Layout = new javax.swing.GroupLayout(jPanel11);
        jPanel11.setLayout(jPanel11Layout);
        jPanel11Layout.setHorizontalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel11Layout.createSequentialGroup()
                .addContainerGap(433, Short.MAX_VALUE)
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblKepalaSekolah, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(48, 48, 48))
        );
        jPanel11Layout.setVerticalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel11Layout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(jLabel8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 41, Short.MAX_VALUE)
                .addComponent(lblKepalaSekolah))
        );

        jPanel8.add(jPanel11, java.awt.BorderLayout.PAGE_END);

        jPanel3.add(jPanel8, java.awt.BorderLayout.CENTER);

        jPanel1.add(jPanel3, java.awt.BorderLayout.CENTER);

        add(jPanel1, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void cJenisLaporanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cJenisLaporanActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cJenisLaporanActionPerformed

    private void cSiswaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cSiswaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cSiswaActionPerformed

    private void btnTampilPritinjauActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTampilPritinjauActionPerformed
        // TODO add your handling code here:
        tampilkanLaporan();
    }//GEN-LAST:event_btnTampilPritinjauActionPerformed

    private void btnCetakPDFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCetakPDFActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnCetakPDFActionPerformed

    private void cKelasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cKelasActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cKelasActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCetakPDF;
    private javax.swing.JButton btnTampilPritinjau;
    private javax.swing.JComboBox<String> cJenisLaporan;
    private javax.swing.JComboBox<String> cKelas;
    private javax.swing.JComboBox<String> cSiswa;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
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
    private javax.swing.JPanel jPanel20;
    private javax.swing.JPanel jPanel21;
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
    private javax.swing.JLabel lblKepalaSekolah;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JTable tblLaporanAbsensi;
    private com.toedter.calendar.JDateChooser tgglDariTanggal;
    private com.toedter.calendar.JDateChooser tgglSampai;
    // End of variables declaration//GEN-END:variables
}
