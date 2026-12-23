/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package views.absensi;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import models.modelKelas;
import models.modelRekapAbsensi;
import views.util.PanelRefreshable;
import views.util.StyleTabel;
import views.util.UiStyles;

/**
 *
 * @author Al
 */
public class RekapAbsensiPanel extends javax.swing.JPanel implements PanelRefreshable {

    private List<modelKelas> daftarKelas = new ArrayList<>();
    private List<modelRekapAbsensi> daftarRekapAbsensi = new ArrayList<>();
    private boolean memuatFilter;
    private SwingWorker<DataRekap, Void> pemuatRekap;
    private boolean pemuatanTertunda;
    private boolean kelasPerluDiperbarui;

    private static class DataRekap {
        private List<modelKelas> kelas;
        private List<modelRekapAbsensi> rekap;

        private DataRekap(List<modelKelas> kelas, List<modelRekapAbsensi> rekap) {
            this.kelas = kelas;
            this.rekap = rekap;
        }
    }

    /**
     * Creates new form RekapPPDBPanel
     */
    public RekapAbsensiPanel() {
        // siapin tampilan panel rekap PPDB
        initComponents();
        UiStyles.setSvgIcon(btnEkspor, "IconDownload.svg");
        UiStyles.setSvgIcon(jLabel8, "IconCheck.svg");
        UiStyles.setSvgIcon(jLabel14, "IconClock.svg");
        UiStyles.setSvgIcon(jLabel17, "IconCheck.svg");
        UiStyles.setSvgIcon(jLabel20, "IconX.svg");

        UiStyles.setRoundedPanel(jPanel11, 16, 16, 16, 16, 32, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel4, 0, 0, 0, 0, 32, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel15, 16, 16, 16, 16, 32, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel16, 16, 16, 16, 16, 32, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel17, 16, 16, 16, 16, 32, "#ECEDEB", 1f);

        UiStyles.setComboBoxStyle(cKelas);
        UiStyles.setSecondaryButton(btnEkspor);

        tTanggal.setDate(new Date());
        tTanggal.addPropertyChangeListener("date", this::tTanggalPropertyChange);
        refreshData();
    }

    @Override
    public void refreshData() {
        mulaiPemuatan(true);
    }

    private String ambilIdKelasTerpilih() {
        int index = cKelas.getSelectedIndex();
        if (index > 0 && index <= daftarKelas.size()) {
            return daftarKelas.get(index - 1).getIdKelas();
        }
        return "";
    }

    private void loadTable() {
        Date tanggalTerpilih = tTanggal.getDate();
        if (tanggalTerpilih == null) {
            return;
        }
        mulaiPemuatan(false);
    }

    private void mulaiPemuatan(boolean perbaruiKelas) {
        if (pemuatRekap != null && !pemuatRekap.isDone()) {
            pemuatanTertunda = true;
            kelasPerluDiperbarui = kelasPerluDiperbarui || perbaruiKelas;
            return;
        }
        pemuatanTertunda = false;
        kelasPerluDiperbarui = false;
        Date tanggalTerpilih = tTanggal.getDate();
        if (tanggalTerpilih == null) {
            return;
        }
        btnEkspor.setEnabled(false);
        String tanggal = new SimpleDateFormat("yyyy-MM-dd").format(tanggalTerpilih);
        String namaKelasDipilih = "Semua";
        if (cKelas.getSelectedItem() != null) {
            namaKelasDipilih = cKelas.getSelectedItem().toString();
        }
        String namaFilter = namaKelasDipilih;
        boolean ambilKelas = perbaruiKelas || daftarKelas.isEmpty();
        List<modelKelas> kelasSaatIni = new ArrayList<>(daftarKelas);
        SwingWorker<DataRekap, Void> worker = new SwingWorker<DataRekap, Void>() {
            @Override
            protected DataRekap doInBackground() {
                List<modelKelas> kelasTersedia = kelasSaatIni;
                if (ambilKelas) {
                    kelasTersedia = new modelKelas().tampilSemua();
                }
                String idKelas = "";
                if (!namaFilter.equals("Semua")) {
                    for (modelKelas kelas : kelasTersedia) {
                        if (kelas.getNamaKelas().equals(namaFilter)) {
                            idKelas = kelas.getIdKelas();
                            break;
                        }
                    }
                }
                List<modelRekapAbsensi> rekap = new modelRekapAbsensi()
                        .tampilBerdasarkanTanggal(tanggal, idKelas);
                return new DataRekap(kelasTersedia, rekap);
            }

            @Override
            protected void done() {
                if (this != pemuatRekap) {
                    return;
                }
                btnEkspor.setEnabled(true);
                try {
                    DataRekap data = get();
                    daftarKelas = data.kelas;
                    daftarRekapAbsensi = data.rekap;
                    if (ambilKelas) {
                        perbaruiComboKelas(namaFilter);
                    }
                    tampilkanTable();
                    loadRingkasan();
                } catch (Exception ex) {
                    views.dialog.info.ModalGagal.showGagal(RekapAbsensiPanel.this,
                            "Gagal", "Data rekap absensi gagal dimuat.");
                }
                if (pemuatanTertunda) {
                    boolean perbarui = kelasPerluDiperbarui;
                    mulaiPemuatan(perbarui);
                }
            }
        };
        pemuatRekap = worker;
        views.util.PanelStartupTracker.lacak(worker);
        worker.execute();
    }

    private void perbaruiComboKelas(String namaKelasDipilih) {
        memuatFilter = true;
        try {
            cKelas.removeAllItems();
            cKelas.addItem("Semua");
            for (modelKelas kelas : daftarKelas) {
                cKelas.addItem(kelas.getNamaKelas());
            }
            cKelas.setSelectedItem(namaKelasDipilih);
            if (cKelas.getSelectedIndex() < 0) {
                cKelas.setSelectedIndex(0);
            }
        } finally {
            memuatFilter = false;
        }
    }

    private void tampilkanTable() {

        DefaultTableModel tabel = new DefaultTableModel();
        tabel.addColumn("Kelas");
        tabel.addColumn("Absen Berangkat");
        tabel.addColumn("Terlambat");
        tabel.addColumn("Absen Pulang");
        tabel.addColumn("Tidak Absen Pulang");

        for (int i = 0; i < daftarRekapAbsensi.size(); i++) {
            String namaKelas = daftarRekapAbsensi.get(i).getNamaKelas();
            int jumlahBerangkat = daftarRekapAbsensi.get(i).getJumlahBerangkat();
            int jumlahTerlambat = daftarRekapAbsensi.get(i).getJumlahTerlambat();
            int jumlahPulang = daftarRekapAbsensi.get(i).getJumlahPulang();
            int tidakAbsenPulang = daftarRekapAbsensi.get(i).getTidakAbsenPulang();

            Object[] baris = {namaKelas, jumlahBerangkat, jumlahTerlambat,
                jumlahPulang, tidakAbsenPulang};
            tabel.addRow(baris);
        }

        tblRekapAbsensi.setModel(tabel);
        StyleTabel.pasang(jPanel13, tblRekapAbsensi, 180, 160, 120, 150, 170);
        tblRekapAbsensi.clearSelection();
    }

    private void loadRingkasan() {
        int totalBerangkat = 0;
        int totalTerlambat = 0;
        int totalPulang = 0;
        int totalBelumPulang = 0;

        for (int i = 0; i < daftarRekapAbsensi.size(); i++) {
            totalBerangkat += daftarRekapAbsensi.get(i).getJumlahBerangkat();
            totalTerlambat += daftarRekapAbsensi.get(i).getJumlahTerlambat();
            totalPulang += daftarRekapAbsensi.get(i).getJumlahPulang();
            totalBelumPulang += daftarRekapAbsensi.get(i).getTidakAbsenPulang();
        }

        lblAbsenBerangkat.setText(String.valueOf(totalBerangkat));
        lblTerlmabat.setText(String.valueOf(totalTerlambat));
        lblPulang.setText(String.valueOf(totalPulang));
        lblTidakAbsenPulang.setText(String.valueOf(totalBelumPulang));
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel8 = new javax.swing.JPanel();
        jPanel12 = new javax.swing.JPanel();
        jPanel6 = new javax.swing.JPanel();
        jPanel14 = new javax.swing.JPanel();
        pnlHeader = new javax.swing.JPanel();
        lblHeader = new javax.swing.JLabel();
        lblHeader1 = new javax.swing.JLabel();
        jPanel18 = new javax.swing.JPanel();
        tTanggal = new views.component.DateChooserCustom();
        cKelas = new javax.swing.JComboBox<>();
        btnEkspor = new javax.swing.JButton();
        jPanel9 = new javax.swing.JPanel();
        jPanel10 = new javax.swing.JPanel();
        jPanel11 = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        lblAbsenBerangkat = new javax.swing.JLabel();
        lblBatasMasuk = new javax.swing.JLabel();
        jPanel15 = new javax.swing.JPanel();
        jLabel14 = new javax.swing.JLabel();
        lblTerlmabat = new javax.swing.JLabel();
        lblScanLewatJam = new javax.swing.JLabel();
        jPanel16 = new javax.swing.JPanel();
        jLabel17 = new javax.swing.JLabel();
        lblPulang = new javax.swing.JLabel();
        lblMulaiPUlang = new javax.swing.JLabel();
        jPanel17 = new javax.swing.JPanel();
        jLabel20 = new javax.swing.JLabel();
        lblTidakAbsenPulang = new javax.swing.JLabel();
        jLabel22 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jPanel7 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jPanel13 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblRekapAbsensi = new javax.swing.JTable();

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout jPanel12Layout = new javax.swing.GroupLayout(jPanel12);
        jPanel12.setLayout(jPanel12Layout);
        jPanel12Layout.setHorizontalGroup(
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );
        jPanel12Layout.setVerticalGroup(
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );

        jPanel6.setLayout(new java.awt.BorderLayout());

        javax.swing.GroupLayout jPanel14Layout = new javax.swing.GroupLayout(jPanel14);
        jPanel14.setLayout(jPanel14Layout);
        jPanel14Layout.setHorizontalGroup(
            jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );
        jPanel14Layout.setVerticalGroup(
            jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );

        setLayout(new java.awt.BorderLayout());

        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 16, 0));
        pnlHeader.setMinimumSize(new java.awt.Dimension(958, 69));
        pnlHeader.setOpaque(false);
        pnlHeader.setPreferredSize(new java.awt.Dimension(957, 69));

        lblHeader.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 20)); // NOI18N
        lblHeader.setForeground(new java.awt.Color(22, 32, 27));
        lblHeader.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHeader.setText("Rekap Absensi");
        lblHeader.setMaximumSize(new java.awt.Dimension(627, 25));
        lblHeader.setMinimumSize(new java.awt.Dimension(627, 25));
        lblHeader.setPreferredSize(new java.awt.Dimension(627, 25));

        lblHeader1.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        lblHeader1.setForeground(new java.awt.Color(102, 112, 107));
        lblHeader1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHeader1.setText("Rekapitulasi absen berangkat & pulang per kelas");
        lblHeader1.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 0, 0));
        lblHeader1.setMaximumSize(new java.awt.Dimension(627, 28));
        lblHeader1.setMinimumSize(new java.awt.Dimension(627, 28));
        lblHeader1.setPreferredSize(new java.awt.Dimension(627, 28));

        jPanel18.setOpaque(false);
        jPanel18.setLayout(new java.awt.GridLayout(1, 0, 8, 8));
        jPanel18.add(tTanggal);

        cKelas.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        cKelas.setForeground(new java.awt.Color(22, 32, 27));
        cKelas.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua", "Item 2", "Item 3", "Item 4" }));
        cKelas.setPreferredSize(new java.awt.Dimension(116, 40));
        cKelas.addActionListener(this::cKelasActionPerformed);
        jPanel18.add(cKelas);

        btnEkspor.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnEkspor.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/imgNajwa_IconDownload.png"))); // NOI18N
        btnEkspor.setText("Ekspor Excel");
        btnEkspor.setIconTextGap(8);
        btnEkspor.setMargin(new java.awt.Insets(0, 16, 0, 16));
        btnEkspor.setMaximumSize(new java.awt.Dimension(130, 40));
        btnEkspor.setMinimumSize(new java.awt.Dimension(130, 40));
        btnEkspor.setPreferredSize(new java.awt.Dimension(144, 39));
        btnEkspor.addActionListener(this::btnEksporActionPerformed);
        jPanel18.add(btnEkspor);

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lblHeader, javax.swing.GroupLayout.PREFERRED_SIZE, 357, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblHeader1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 153, Short.MAX_VALUE)
                .addComponent(jPanel18, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jPanel18, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlHeaderLayout.createSequentialGroup()
                        .addComponent(lblHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, 0)
                        .addComponent(lblHeader1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(0, 0, Short.MAX_VALUE))
        );

        add(pnlHeader, java.awt.BorderLayout.PAGE_START);

        jPanel9.setLayout(new java.awt.BorderLayout());

        jPanel10.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 16, 0));
        jPanel10.setPreferredSize(new java.awt.Dimension(956, 135));
        jPanel10.setLayout(new java.awt.GridLayout(1, 4, 16, 0));

        jPanel11.setBackground(new java.awt.Color(255, 255, 255));
        jPanel11.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        jPanel11.setPreferredSize(new java.awt.Dimension(227, 118));
        jPanel11.setLayout(new java.awt.BorderLayout());

        jLabel8.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 14)); // NOI18N
        jLabel8.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/IconCheck.png"))); // NOI18N
        jLabel8.setText("Absen Berangkat");
        jLabel8.setPreferredSize(new java.awt.Dimension(60, 24));
        jPanel11.add(jLabel8, java.awt.BorderLayout.PAGE_START);

        lblAbsenBerangkat.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 1, 28)); // NOI18N
        lblAbsenBerangkat.setText("158");
        lblAbsenBerangkat.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM);
        jPanel11.add(lblAbsenBerangkat, java.awt.BorderLayout.CENTER);

        lblBatasMasuk.setForeground(new java.awt.Color(34, 118, 75));
        lblBatasMasuk.setText("Batas masuk 07:00");
        lblBatasMasuk.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM);
        lblBatasMasuk.setPreferredSize(new java.awt.Dimension(109, 24));
        jPanel11.add(lblBatasMasuk, java.awt.BorderLayout.PAGE_END);

        jPanel10.add(jPanel11);

        jPanel15.setBackground(new java.awt.Color(255, 255, 255));
        jPanel15.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        jPanel15.setPreferredSize(new java.awt.Dimension(227, 118));
        jPanel15.setLayout(new java.awt.BorderLayout());

        jLabel14.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 14)); // NOI18N
        jLabel14.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/IconClock.png"))); // NOI18N
        jLabel14.setText("Terlambat");
        jLabel14.setPreferredSize(new java.awt.Dimension(60, 24));
        jPanel15.add(jLabel14, java.awt.BorderLayout.PAGE_START);

        lblTerlmabat.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 1, 28)); // NOI18N
        lblTerlmabat.setText("9");
        lblTerlmabat.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM);
        jPanel15.add(lblTerlmabat, java.awt.BorderLayout.CENTER);

        lblScanLewatJam.setForeground(new java.awt.Color(34, 118, 75));
        lblScanLewatJam.setText("Scan lewat 07:00");
        lblScanLewatJam.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM);
        lblScanLewatJam.setPreferredSize(new java.awt.Dimension(109, 24));
        jPanel15.add(lblScanLewatJam, java.awt.BorderLayout.PAGE_END);

        jPanel10.add(jPanel15);

        jPanel16.setBackground(new java.awt.Color(255, 255, 255));
        jPanel16.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        jPanel16.setPreferredSize(new java.awt.Dimension(227, 118));
        jPanel16.setLayout(new java.awt.BorderLayout());

        jLabel17.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 14)); // NOI18N
        jLabel17.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/IconDiterima.png"))); // NOI18N
        jLabel17.setText("Absen Pulang");
        jLabel17.setPreferredSize(new java.awt.Dimension(60, 24));
        jPanel16.add(jLabel17, java.awt.BorderLayout.PAGE_START);

        lblPulang.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 1, 28)); // NOI18N
        lblPulang.setText("155");
        lblPulang.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM);
        jPanel16.add(lblPulang, java.awt.BorderLayout.CENTER);

        lblMulaiPUlang.setForeground(new java.awt.Color(34, 118, 75));
        lblMulaiPUlang.setText("Mulai 13:00");
        lblMulaiPUlang.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM);
        lblMulaiPUlang.setPreferredSize(new java.awt.Dimension(109, 24));
        jPanel16.add(lblMulaiPUlang, java.awt.BorderLayout.PAGE_END);

        jPanel10.add(jPanel16);

        jPanel17.setBackground(new java.awt.Color(255, 255, 255));
        jPanel17.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        jPanel17.setPreferredSize(new java.awt.Dimension(227, 118));
        jPanel17.setLayout(new java.awt.BorderLayout());

        jLabel20.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 14)); // NOI18N
        jLabel20.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/iconAudi_IconX.png"))); // NOI18N
        jLabel20.setText("Tidak Absen Pulang");
        jLabel20.setPreferredSize(new java.awt.Dimension(60, 24));
        jPanel17.add(jLabel20, java.awt.BorderLayout.PAGE_START);

        lblTidakAbsenPulang.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 1, 28)); // NOI18N
        lblTidakAbsenPulang.setText("3");
        lblTidakAbsenPulang.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM);
        jPanel17.add(lblTidakAbsenPulang, java.awt.BorderLayout.CENTER);

        jLabel22.setForeground(new java.awt.Color(34, 118, 75));
        jLabel22.setText("Hadir tanpa scan pulang");
        jLabel22.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM);
        jLabel22.setPreferredSize(new java.awt.Dimension(109, 24));
        jPanel17.add(jLabel22, java.awt.BorderLayout.PAGE_END);

        jPanel10.add(jPanel17);

        jPanel9.add(jPanel10, java.awt.BorderLayout.PAGE_START);

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.setLayout(new java.awt.BorderLayout());

        jPanel7.setBackground(new java.awt.Color(255, 255, 255));
        jPanel7.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 0, 24));
        jPanel7.setOpaque(false);
        jPanel7.setPreferredSize(new java.awt.Dimension(954, 40));
        jPanel7.setLayout(new java.awt.CardLayout());

        jLabel2.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        jLabel2.setText("Rekapitulasi per Kelas");
        jPanel7.add(jLabel2, "card2");

        jPanel4.add(jPanel7, java.awt.BorderLayout.PAGE_START);

        jPanel13.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 24, 24));
        jPanel13.setOpaque(false);
        jPanel13.setLayout(new java.awt.BorderLayout());

        tblRekapAbsensi.setModel(new javax.swing.table.DefaultTableModel(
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
        tblRekapAbsensi.setPreferredSize(new java.awt.Dimension(954, 335));
        jScrollPane2.setViewportView(tblRekapAbsensi);

        jPanel13.add(jScrollPane2, java.awt.BorderLayout.CENTER);

        jPanel4.add(jPanel13, java.awt.BorderLayout.CENTER);

        jPanel9.add(jPanel4, java.awt.BorderLayout.CENTER);

        add(jPanel9, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void cKelasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cKelasActionPerformed
        if (!memuatFilter) {
            loadTable();
        }
    }//GEN-LAST:event_cKelasActionPerformed

    private void btnEksporActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEksporActionPerformed
        Date tanggalDipilih = tTanggal.getDate();

        if (tanggalDipilih == null) {
            views.dialog.info.ModalWarning.showWarning(this, "Peringatan",
                    "Pilih tanggal terlebih dahulu.");
        } else if (tblRekapAbsensi.getRowCount() == 0) {
            views.dialog.info.ModalWarning.showWarning(this, "Peringatan",
                    "Tidak ada data untuk diekspor.");
        } else {
            String kelasInfo;
            if (cKelas.getSelectedItem() != null) {
                kelasInfo = cKelas.getSelectedItem().toString();
            } else {
                kelasInfo = "Semua";
            }

            // nama file sesuai tanggal dan kelas
            String namaFile = "Rekap_Absensi_"
                    + new SimpleDateFormat("yyyy-MM-dd").format(tanggalDipilih)
                    + "_" + kelasInfo;
            namaFile = namaFile.replaceAll("[\\\\/:*?\"<>|]", "-").replace(" ", "_") + ".xlsx";

            javax.swing.JFileChooser fileChooser = new javax.swing.JFileChooser();
            fileChooser.setDialogTitle("Simpan Rekap Absensi");
            fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Excel Files", "xlsx"));
            fileChooser.setSelectedFile(new java.io.File(namaFile));

            if (fileChooser.showSaveDialog(this) == javax.swing.JFileChooser.APPROVE_OPTION) {
                String filePath = fileChooser.getSelectedFile().getAbsolutePath();
                if (!filePath.toLowerCase().endsWith(".xlsx")) {
                    filePath += ".xlsx";
                }

                // info header
                java.util.Map<String, String> infoLaporan = new java.util.LinkedHashMap<>();
                infoLaporan.put("Tanggal", new SimpleDateFormat("dd MMMM yyyy",
                        new java.util.Locale("id", "ID")).format(tanggalDipilih));
                infoLaporan.put("Kelas", kelasInfo);

                // ringkasan di bawah tabel
                java.util.Map<String, String> footerInfo = new java.util.LinkedHashMap<>();
                footerInfo.put("Absen Berangkat", lblAbsenBerangkat.getText());
                footerInfo.put("Terlambat", lblTerlmabat.getText());
                footerInfo.put("Absen Pulang", lblPulang.getText());
                footerInfo.put("Tidak Absen Pulang", lblTidakAbsenPulang.getText());

                javax.swing.JTable tabelEkspor = salinTabel(tblRekapAbsensi);
                java.util.Map<String, String> infoEkspor = new java.util.LinkedHashMap<>(infoLaporan);
                java.util.Map<String, String> footerEkspor = new java.util.LinkedHashMap<>(footerInfo);
                String tujuanEkspor = filePath;
                btnEkspor.setEnabled(false);
                new SwingWorker<Boolean, Void>() {
                    @Override
                    protected Boolean doInBackground() {
                        return views.util.CetakExcel.exportToExcel(
                                tabelEkspor, tujuanEkspor, "Laporan Rekap Absensi",
                                infoEkspor, footerEkspor);
                    }

                    @Override
                    protected void done() {
                        btnEkspor.setEnabled(true);
                        try {
                            if (get()) {
                                views.dialog.info.ModalInformasi.showMessage(RekapAbsensiPanel.this,
                                        "Berhasil", "Rekap absensi berhasil disimpan ke:\n" + tujuanEkspor);
                            }
                        } catch (Exception ex) {
                            views.dialog.info.ModalGagal.showGagal(RekapAbsensiPanel.this,
                                    "Gagal", "Rekap absensi gagal diekspor.");
                        }
                    }
                }.execute();
            }
        }
    }//GEN-LAST:event_btnEksporActionPerformed

    private void tTanggalPropertyChange(java.beans.PropertyChangeEvent evt) {
        loadTable();
    }

    private javax.swing.JTable salinTabel(javax.swing.JTable sumber) {
        DefaultTableModel modelSumber = (DefaultTableModel) sumber.getModel();
        DefaultTableModel modelSalinan = new DefaultTableModel();
        Object[] namaKolom = new Object[modelSumber.getColumnCount()];
        for (int kolom = 0; kolom < modelSumber.getColumnCount(); kolom++) {
            namaKolom[kolom] = modelSumber.getColumnName(kolom);
        }
        modelSalinan.setColumnIdentifiers(namaKolom);
        for (int baris = 0; baris < modelSumber.getRowCount(); baris++) {
            Object[] nilai = new Object[modelSumber.getColumnCount()];
            for (int kolom = 0; kolom < modelSumber.getColumnCount(); kolom++) {
                nilai[kolom] = modelSumber.getValueAt(baris, kolom);
            }
            modelSalinan.addRow(nilai);
        }
        return new javax.swing.JTable(modelSalinan);
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnEkspor;
    private javax.swing.JComboBox<String> cKelas;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel13;
    private javax.swing.JPanel jPanel14;
    private javax.swing.JPanel jPanel15;
    private javax.swing.JPanel jPanel16;
    private javax.swing.JPanel jPanel17;
    private javax.swing.JPanel jPanel18;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblAbsenBerangkat;
    private javax.swing.JLabel lblBatasMasuk;
    private javax.swing.JLabel lblHeader;
    private javax.swing.JLabel lblHeader1;
    private javax.swing.JLabel lblMulaiPUlang;
    private javax.swing.JLabel lblPulang;
    private javax.swing.JLabel lblScanLewatJam;
    private javax.swing.JLabel lblTerlmabat;
    private javax.swing.JLabel lblTidakAbsenPulang;
    private javax.swing.JPanel pnlHeader;
    private views.component.DateChooserCustom tTanggal;
    private javax.swing.JTable tblRekapAbsensi;
    // End of variables declaration//GEN-END:variables
}
