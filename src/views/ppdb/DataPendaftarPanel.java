/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package views.ppdb;

import views.util.SinkronGoogleForms;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.DefaultTableModel;
import views.util.StyleTabel;
import views.util.UiStyles;

/**
 *
 * @author Al
 */
public class DataPendaftarPanel extends javax.swing.JPanel implements views.util.PanelRefreshable {

    private List<String[]> dataPendaftarGoogleForms = new ArrayList<>();
    private boolean sudahMuat = false;

    /**
     * Creates new form DataPendaftarPanel
     */
    public DataPendaftarPanel() {
        initComponents();
        UiStyles.setSvgIcon(btnSinkronGoogleForms, "IconDownload.svg");
        UiStyles.setSvgIcon(btnDetailVerifikasi, "IconVerifyNonaktif.svg", "IconVerifyAktif.svg");

        UiStyles.setSecondaryButton(btnSinkronGoogleForms);
        UiStyles.setPrimaryButton(btnDetailVerifikasi);
        UiStyles.setComboBoxStyle(cStatus);

        StyleTabel.pasang(jPanel11, tblPendaftar, 130, 270, 170, 90, 110);
        UiStyles.setRoundedPanel(jPanel1, 0, 0, 0, 0, 32, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel7, 8, 16, 8, 16, 32, "#ECEDEB", 1f);

        // tampilkan hasil terakhir tanpa menyinkronkan ulang
        addHierarchyListener(e -> {
            boolean berubahTampil = (e.getChangeFlags() & java.awt.event.HierarchyEvent.SHOWING_CHANGED) != 0;
            if (berubahTampil && isShowing() && !sudahMuat) {
                siapkanDataAwal();
            }
        });
    }

    public void siapkanDataAwal() {
        if (sudahMuat) {
            return;
        }
        sudahMuat = true;
        SinkronGoogleForms.ikutiAtauMuat(this::terapkanHasilSinkron);
    }

    void tampilkanDataPendaftar() {
        if (cStatus.getSelectedItem() == null) {
            return;
        }
        String statusDipilih = cStatus.getSelectedItem().toString();

        DefaultTableModel tabel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int baris, int kolom) {
                return false;
            }
        };
        tabel.addColumn("NISN");
        tabel.addColumn("Nama Lengkap");
        tabel.addColumn("Asal Sekolah");
        tabel.addColumn("Tanggal Daftar");
        tabel.addColumn("Status");

        for (int i = 0; i < dataPendaftarGoogleForms.size(); i++) {
            String[] data = dataPendaftarGoogleForms.get(i);
            String nisn = data[4];

            String nama = data[3];

            String asalSekolah = data[21];
            String tanggaldaftar = tanggalTanpaWaktu(data[2]);
            String status = data[0];

            if (statusDipilih.equals("Semua Status") || statusDipilih.equals(status)) {
                Object[] baris = { nisn, nama, asalSekolah, tanggaldaftar, status};
                tabel.addRow(baris);
            }
        }

        tblPendaftar.setModel(tabel);
        lblJumlahPendaftar.setText("Daftar Pendaftar (" + tabel.getRowCount() + ")");
    }

    @Override
    public void refreshData() {
        tampilkanDataPendaftar();
    }

    private String tanggalTanpaWaktu(String tanggal) {
        if (tanggal == null) {
            return "";
        }
        String hasil = tanggal.trim();
        int pembatas = hasil.indexOf(' ');
        if (pembatas < 0) {
            pembatas = hasil.indexOf('T');
        }
        if (pembatas > 0) {
            hasil = hasil.substring(0, pembatas);
        }
        return hasil;
    }

    // Perbarui data pada daftar lokal setelah status dan catatan tersimpan.
    public void perbaruiStatusPendaftar(String statusPendaftar, String catatanVerifikasi) {
        tampilkanDataPendaftar();
    }

    private void terapkanHasilSinkron(SinkronGoogleForms.Hasil hasil) {
        if (hasil.data != null) {
            dataPendaftarGoogleForms = hasil.data;
            tampilkanDataPendaftar();
        }
    }

    // tampilkan hasil dialog hanya ketika tombol sinkron diklik
    void mulaiSInkron() {
        btnSinkronGoogleForms.setEnabled(false);
        btnSinkronGoogleForms.setText("Menyinkronkan...");
        SinkronGoogleForms.mulai(hasil -> {
            btnSinkronGoogleForms.setEnabled(true);
            btnSinkronGoogleForms.setText("Sinkron google forms");
            terapkanHasilSinkron(hasil);
            java.awt.Window window = javax.swing.SwingUtilities.getWindowAncestor(DataPendaftarPanel.this);
            if (hasil.berhasil && window instanceof views.MainFrame) {
                ((views.MainFrame) window).perbaruiDashboardPPDB();
            }
            if (!isShowing()) {
                return;
            }
            if (!hasil.berhasil) {
                views.dialog.info.ModalWarning.showWarning(DataPendaftarPanel.this, "Sinkronisasi gagal",
                        "Periksa periode, spreadsheet, dan koneksi. Data tersimpan tetap ditampilkan jika tersedia.");
            } else {
                int total = 0;
                if (hasil.data != null) {
                    total = hasil.data.size();
                }
                views.dialog.info.ModalInformasi.showMessage(DataPendaftarPanel.this, "Sinkronisasi selesai",
                        "Data baru: " + hasil.jumlahImpor
                        + "\nBaris tidak valid: " + hasil.jumlahTidakValid
                        + "\nNISN ganda di spreadsheet: " + hasil.jumlahDuplikat
                        + "\nTotal di database: " + total);
            }
        });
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
        btnSinkronGoogleForms = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        lblJumlahPendaftar = new javax.swing.JLabel();
        jPanel8 = new javax.swing.JPanel();
        cStatus = new javax.swing.JComboBox<>();
        jPanel3 = new javax.swing.JPanel();
        jPanel7 = new javax.swing.JPanel();
        lblInfoTabel = new javax.swing.JLabel();
        jPanel10 = new javax.swing.JPanel();
        btnDetailVerifikasi = new javax.swing.JButton();
        jPanel11 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblPendaftar = new javax.swing.JTable();

        setMinimumSize(new java.awt.Dimension(992, 616));
        setLayout(new java.awt.BorderLayout());

        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 16, 0));
        pnlHeader.setMinimumSize(new java.awt.Dimension(958, 69));
        pnlHeader.setOpaque(false);

        lblHeader.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 20)); // NOI18N
        lblHeader.setForeground(new java.awt.Color(22, 32, 27));
        lblHeader.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHeader.setText("Data Pendaftar PPDB");
        lblHeader.setMaximumSize(new java.awt.Dimension(627, 25));
        lblHeader.setMinimumSize(new java.awt.Dimension(627, 25));
        lblHeader.setPreferredSize(new java.awt.Dimension(627, 25));

        lblHeader1.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        lblHeader1.setForeground(new java.awt.Color(102, 112, 107));
        lblHeader1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHeader1.setText("Kelola data pendaftar yang masuk melalui Google Forms");
        lblHeader1.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 0, 0));
        lblHeader1.setMaximumSize(new java.awt.Dimension(627, 28));
        lblHeader1.setMinimumSize(new java.awt.Dimension(627, 28));
        lblHeader1.setPreferredSize(new java.awt.Dimension(627, 28));

        btnSinkronGoogleForms.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnSinkronGoogleForms.setForeground(new java.awt.Color(20, 77, 50));
        btnSinkronGoogleForms.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/downloadIcon.png"))); // NOI18N
        btnSinkronGoogleForms.setText("Sinkron google forms");
        btnSinkronGoogleForms.setIconTextGap(8);
        btnSinkronGoogleForms.setMargin(new java.awt.Insets(0, 8, 0, 8));
        btnSinkronGoogleForms.setMaximumSize(new java.awt.Dimension(130, 40));
        btnSinkronGoogleForms.setMinimumSize(new java.awt.Dimension(130, 40));
        btnSinkronGoogleForms.setPreferredSize(new java.awt.Dimension(147, 40));
        btnSinkronGoogleForms.addActionListener(this::btnSinkronGoogleFormsActionPerformed);

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lblHeader, javax.swing.GroupLayout.DEFAULT_SIZE, 727, Short.MAX_VALUE)
                    .addComponent(lblHeader1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 70, Short.MAX_VALUE)
                .addComponent(btnSinkronGoogleForms, javax.swing.GroupLayout.PREFERRED_SIZE, 195, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(btnSinkronGoogleForms, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlHeaderLayout.createSequentialGroup()
                        .addComponent(lblHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, 0)
                        .addComponent(lblHeader1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(0, 0, Short.MAX_VALUE))
        );

        add(pnlHeader, java.awt.BorderLayout.PAGE_START);

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setLayout(new java.awt.BorderLayout());

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 0, 24));
        jPanel2.setOpaque(false);
        jPanel2.setPreferredSize(new java.awt.Dimension(954, 56));
        jPanel2.setLayout(new java.awt.BorderLayout());

        lblJumlahPendaftar.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        lblJumlahPendaftar.setForeground(new java.awt.Color(22, 32, 27));
        lblJumlahPendaftar.setText("Daftar Pendaftar (8)");
        jPanel2.add(lblJumlahPendaftar, java.awt.BorderLayout.LINE_START);

        jPanel8.setOpaque(false);
        jPanel8.setPreferredSize(new java.awt.Dimension(408, 38));
        jPanel8.setLayout(new java.awt.BorderLayout(8, 8));

        cStatus.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        cStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua Status", "Menunggu", "Terverifikasi", "Diterima", "Ditolak" }));
        cStatus.setPreferredSize(new java.awt.Dimension(144, 22));
        cStatus.addActionListener(this::cStatusActionPerformed);
        jPanel8.add(cStatus, java.awt.BorderLayout.LINE_END);

        jPanel2.add(jPanel8, java.awt.BorderLayout.LINE_END);

        jPanel1.add(jPanel2, java.awt.BorderLayout.PAGE_START);

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 24, 24));
        jPanel3.setOpaque(false);
        jPanel3.setPreferredSize(new java.awt.Dimension(906, 74));
        jPanel3.setLayout(new java.awt.BorderLayout());

        jPanel7.setBackground(new java.awt.Color(248, 250, 252));
        jPanel7.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 16, 8, 16));
        jPanel7.setPreferredSize(new java.awt.Dimension(907, 59));
        jPanel7.setLayout(new java.awt.BorderLayout());

        lblInfoTabel.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        lblInfoTabel.setForeground(new java.awt.Color(102, 112, 107));
        lblInfoTabel.setText("Pilih baris pada tabel untuk mengaktifkan aksi.");
        lblInfoTabel.setPreferredSize(new java.awt.Dimension(500, 19));
        jPanel7.add(lblInfoTabel, java.awt.BorderLayout.LINE_START);

        jPanel10.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 4, 0));
        jPanel10.setOpaque(false);
        jPanel10.setPreferredSize(new java.awt.Dimension(302, 39));

        btnDetailVerifikasi.setBackground(new java.awt.Color(20, 77, 50));
        btnDetailVerifikasi.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnDetailVerifikasi.setForeground(new java.awt.Color(255, 255, 255));
        btnDetailVerifikasi.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/protectionIcon.png"))); // NOI18N
        btnDetailVerifikasi.setText("Detail & verifikasi");
        btnDetailVerifikasi.setIconTextGap(8);
        btnDetailVerifikasi.setMargin(new java.awt.Insets(0, 0, 0, 0));
        btnDetailVerifikasi.addActionListener(this::btnDetailVerifikasiActionPerformed);

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addGap(129, 129, 129)
                .addComponent(btnDetailVerifikasi, javax.swing.GroupLayout.DEFAULT_SIZE, 173, Short.MAX_VALUE))
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel10Layout.createSequentialGroup()
                .addComponent(btnDetailVerifikasi, javax.swing.GroupLayout.DEFAULT_SIZE, 35, Short.MAX_VALUE)
                .addGap(0, 0, 0))
        );

        jPanel7.add(jPanel10, java.awt.BorderLayout.LINE_END);

        jPanel3.add(jPanel7, java.awt.BorderLayout.PAGE_START);

        jPanel11.setBackground(new java.awt.Color(255, 255, 255));
        jPanel11.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 0, 0, 0));
        jPanel11.setOpaque(false);
        jPanel11.setLayout(new java.awt.BorderLayout());

        jScrollPane1.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 12)); // NOI18N

        tblPendaftar.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tblPendaftar.setForeground(new java.awt.Color(22, 32, 27));
        tblPendaftar.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Nama Lengkap", "Asal Sekolah", "Tgl Daftar", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblPendaftar.setFocusable(false);
        tblPendaftar.setGridColor(new java.awt.Color(236, 237, 235));
        tblPendaftar.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblPendaftar.setShowGrid(false);
        tblPendaftar.setShowHorizontalLines(true);
        jScrollPane1.setViewportView(tblPendaftar);

        jPanel11.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        jPanel3.add(jPanel11, java.awt.BorderLayout.CENTER);

        jPanel1.add(jPanel3, java.awt.BorderLayout.CENTER);

        add(jPanel1, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void btnSinkronGoogleFormsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSinkronGoogleFormsActionPerformed
        mulaiSInkron();
    }//GEN-LAST:event_btnSinkronGoogleFormsActionPerformed

    private void cStatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cStatusActionPerformed
        tampilkanDataPendaftar();
    }//GEN-LAST:event_cStatusActionPerformed

    private void btnDetailVerifikasiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDetailVerifikasiActionPerformed
        int barisTerpilih = tblPendaftar.getSelectedRow();
        if (barisTerpilih < 0) {
            views.dialog.info.ModalWarning.showWarning(
                    this, "Peringatan", "Pilih data pendaftar terlebih dahulu");
            return;
        }

        String nisn
                = tblPendaftar.getValueAt(barisTerpilih, 0).toString();
        for (String[] dataPendaftar : dataPendaftarGoogleForms) {
            if (dataPendaftar[4].equals(nisn)) {
                java.awt.Window window = javax.swing.SwingUtilities.getWindowAncestor(this);
                if (window instanceof views.MainFrame) {
                    ((views.MainFrame) window).tampilkanDetailVerifikasi(dataPendaftar);
                }
                return;
            }
        }

        views.dialog.info.ModalGagal.showGagal(
                this, "Gagal", "Data pendaftar yang dipilih tidak ditemukan");
    }//GEN-LAST:event_btnDetailVerifikasiActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDetailVerifikasi;
    private javax.swing.JButton btnSinkronGoogleForms;
    private javax.swing.JComboBox<String> cStatus;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblHeader;
    private javax.swing.JLabel lblHeader1;
    private javax.swing.JLabel lblInfoTabel;
    private javax.swing.JLabel lblJumlahPendaftar;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JTable tblPendaftar;
    // End of variables declaration//GEN-END:variables
}
