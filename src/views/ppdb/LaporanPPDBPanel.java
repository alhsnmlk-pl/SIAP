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
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import views.util.PanelRefreshable;
/**
 *
 * @author Al
 */
public class LaporanPPDBPanel extends javax.swing.JPanel implements PanelRefreshable {

    private List<modelLaporanPPDB> daftarLaporan = new ArrayList<>();
    private List<Object[]> daftarPeriode = new ArrayList<>();
    private boolean memuatFilter;
    private String idPeriodeTerpilih;
    private SwingWorker<List<Object[]>, Void> pemuatPeriode;
    private SwingWorker<DataLaporanPPDB, Void> pemuatLaporan;
    private boolean pemuatanPeriodeTertunda;
    private boolean pemuatanLaporanTertunda;
    private long revisiFilterLaporan;

    private static class DataLaporanPPDB {
        private List<modelLaporanPPDB> daftar;
        private DefaultTableModel tabel;
        private String judul;
        private String info;

        private DataLaporanPPDB(List<modelLaporanPPDB> daftar, DefaultTableModel tabel,
                String judul, String info) {
            this.daftar = daftar;
            this.tabel = tabel;
            this.judul = judul;
            this.info = info;
        }
    }

    /**
     * Creates new form LaporanPPDB
     */
    public LaporanPPDBPanel() {
        // siapin tampilan panel laporan PPDB
        initComponents();
        UiStyles.setSvgIcon(btnCetakPDF,"IconPrintDisable.svg", "IconPrint.svg");
        StyleTabel.pasang(jPanel10,tblLaporanPPDB, 100, 220, 150, 160);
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
        // set default jenis laporan
        cDaftarSiswa.setSelectedIndex(0);
        aturKomponen();
        refreshData();
    }

    @Override
    public void refreshData() {
        muatDaftarPeriode();
    }

    private void muatDaftarPeriode() {
        if (pemuatPeriode != null && !pemuatPeriode.isDone()) {
            pemuatanPeriodeTertunda = true;
            return;
        }
        pemuatanPeriodeTertunda = false;
        SwingWorker<List<Object[]>, Void> worker = new SwingWorker<List<Object[]>, Void>() {
            @Override
            protected List<Object[]> doInBackground() {
                return new modelLaporanPPDB().ambilSemuaPeriode();
            }

            @Override
            protected void done() {
                if (this != pemuatPeriode) {
                    return;
                }
                try {
                    daftarPeriode = get();
                    memuatFilter = true;
                    try {
                        cTahunAjaran.removeAllItems();
                        int indeksAktif = -1;
                        for (int i = 0; i < daftarPeriode.size(); i++) {
                            Object[] periode = daftarPeriode.get(i);
                            cTahunAjaran.addItem(periode[1].toString());
                            if (periode[0] != null
                                    && periode[0].toString().equals(idPeriodeTerpilih)) {
                                indeksAktif = i;
                            }
                        }
                        if (!daftarPeriode.isEmpty()) {
                            if (indeksAktif < 0) {
                                indeksAktif = 0;
                            }
                            cTahunAjaran.setSelectedIndex(indeksAktif);
                            Object idPeriode = daftarPeriode.get(indeksAktif)[0];
                            if (idPeriode == null) {
                                idPeriodeTerpilih = null;
                            } else {
                                idPeriodeTerpilih = idPeriode.toString();
                            }
                        } else {
                            idPeriodeTerpilih = null;
                        }
                    } finally {
                        memuatFilter = false;
                    }
                } catch (Exception ex) {
                    views.dialog.info.ModalGagal.showGagal(LaporanPPDBPanel.this,
                            "Gagal", "Daftar periode PPDB gagal dimuat.");
                }
                if (idPeriodeTerpilih != null) {
                    tampilkanLaporan();
                } else {
                    btnTampilanPritinjau.setEnabled(false);
                    btnCetakPDF.setEnabled(false);
                }
                if (pemuatanPeriodeTertunda) {
                    muatDaftarPeriode();
                }
            }
        };
        pemuatPeriode = worker;
        views.util.PanelStartupTracker.lacak(worker);
        worker.execute();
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
        if (pemuatLaporan != null && !pemuatLaporan.isDone()) {
            pemuatanLaporanTertunda = true;
            return;
        }
        pemuatanLaporanTertunda = false;
        String periode = idPeriodeTerpilih;
        String filterStatus = status;
        long revisi = revisiFilterLaporan;
        SwingWorker<DataLaporanPPDB, Void> worker = new SwingWorker<DataLaporanPPDB, Void>() {
            @Override
            protected DataLaporanPPDB doInBackground() {
                modelLaporanPPDB model = new modelLaporanPPDB();
                List<modelLaporanPPDB> hasil = new ArrayList<>();
                DefaultTableModel tabel = new DefaultTableModel();
                String info;
                if ("Rekap Status".equals(jenisLaporan)) {
                    tabel.setColumnIdentifiers(new Object[]{"Status", "Jumlah"});
                    hasil = model.laporanRekapStatus(periode);
                    for (modelLaporanPPDB lap : hasil) {
                        tabel.addRow(new Object[]{lap.getStatus(), lap.getJumlah()});
                    }
                    info = "Menampilkan rekap status PPDB";
                } else {
                    tabel.setColumnIdentifiers(new Object[]{"No", "NISN", "Nama Lengkap", "JK",
                        "Sekolah Asal", "Status", "Tanggal Daftar"});
                    String statusTerpilih = filterStatus;
                    if ("Daftar Siswa Diterima".equals(jenisLaporan)) {
                        statusTerpilih = "Diterima";
                    }
                    hasil = model.laporanDaftarPendaftar(periode, statusTerpilih);
                    SimpleDateFormat format = new SimpleDateFormat("dd-MM-yyyy HH:mm");
                    int nomor = 1;
                    for (modelLaporanPPDB lap : hasil) {
                        String nisn = lap.getNisn();
                        if (nisn == null) {
                            nisn = "-";
                        }
                        String sekolah = lap.getNamaSekolah();
                        if (sekolah == null) {
                            sekolah = "-";
                        }
                        tabel.addRow(new Object[]{nomor, nisn, lap.getNamaLengkap(),
                            lap.getJenisKelamin(), sekolah, lap.getStatus(), format.format(lap.getTanggalDaftar())});
                        nomor++;
                    }
                    info = "Menampilkan " + hasil.size() + " pendaftar";
                }
                String namaTahun = model.ambilNamaTahunByTahun(periode);
                if (namaTahun == null) {
                    namaTahun = "-";
                }
                return new DataLaporanPPDB(hasil, tabel,
                        "Laporan " + jenisLaporan + " PPDB · TP " + namaTahun, info);
            }

            @Override
            protected void done() {
                if (this != pemuatLaporan) {
                    return;
                }
                btnTampilanPritinjau.setEnabled(true);
                if (pemuatanLaporanTertunda) {
                    pemuatanLaporanTertunda = false;
                    tampilkanLaporan();
                    return;
                }
                if (revisi != revisiFilterLaporan) {
                    return;
                }
                try {
                    DataLaporanPPDB data = get();
                    daftarLaporan = data.daftar;
                    tblLaporanPPDB.setModel(data.tabel);
                    StyleTabel.pasang(jPanel10, tblLaporanPPDB, 100, 220, 150, 160);
                    jLabel10.setText(data.info);
                    jLabel7.setText(data.judul);
                    btnCetakPDF.setEnabled(!daftarLaporan.isEmpty());
                } catch (Exception ex) {
                    btnCetakPDF.setEnabled(false);
                    views.dialog.info.ModalGagal.showGagal(LaporanPPDBPanel.this,
                            "Gagal", "Laporan PPDB gagal dimuat.");
                }
            }
        };
        pemuatLaporan = worker;
        btnTampilanPritinjau.setEnabled(false);
        views.util.PanelStartupTracker.lacak(worker);
        worker.execute();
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
        jScrollPane2 = new javax.swing.JScrollPane();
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
        jScrollPane2.setViewportView(tblLaporanPPDB);

        jPanel10.add(jScrollPane2, "card4");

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
            revisiFilterLaporan++;
            btnCetakPDF.setEnabled(false);
        }
    }//GEN-LAST:event_cStatusActionPerformed

    private void cDaftarSiswaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cDaftarSiswaActionPerformed
        if (!memuatFilter) {
            aturKomponen();
            revisiFilterLaporan++;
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
        String namaTahun = "-";
        if (cTahunAjaran.getSelectedItem() != null) {
            namaTahun = cTahunAjaran.getSelectedItem().toString();
        }
        infoLaporan.put("Tahun Pelajaran", namaTahun);
        infoLaporan.put("Jenis Laporan", jenisLaporan);
        
        if (!"Rekap Status".equals(jenisLaporan) && cStatus.isEnabled()) {
            infoLaporan.put("Status", status);
        }
        
        // susun nama file
        String detailFile = jenisLaporan.replace(" ", "_");
        if (!"Rekap Status".equals(jenisLaporan) && cStatus.isEnabled() && !"Semua Status".equals(status)) {
            detailFile += "_" + status;
        }
        
        String namaFile = "Laporan_PPDB_" + detailFile + "_" + namaTahun.replace("/", "-");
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
            
            javax.swing.table.DefaultTableModel modelTabel
                    = (javax.swing.table.DefaultTableModel) tblLaporanPPDB.getModel();
            javax.swing.table.DefaultTableModel salinanModel
                    = new javax.swing.table.DefaultTableModel(ambilNamaKolom(modelTabel), 0);
            for (int baris = 0; baris < modelTabel.getRowCount(); baris++) {
                Object[] nilai = new Object[modelTabel.getColumnCount()];
                for (int kolom = 0; kolom < modelTabel.getColumnCount(); kolom++) {
                    nilai[kolom] = modelTabel.getValueAt(baris, kolom);
                }
                salinanModel.addRow(nilai);
            }
            javax.swing.JTable tabelEkspor = new javax.swing.JTable(salinanModel);
            java.util.Map<String, String> infoEkspor = new java.util.LinkedHashMap<>(infoLaporan);
            java.util.Map<String, String> footerEkspor = new java.util.LinkedHashMap<>(footerInfo);
            String tujuanEkspor = filePath;
            btnCetakPDF.setEnabled(false);
            new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() {
                    return views.util.CetakPDF.exportToPDF(tabelEkspor, tujuanEkspor,
                            "Laporan PPDB", infoEkspor, footerEkspor);
                }

                @Override
                protected void done() {
                    btnCetakPDF.setEnabled(!daftarLaporan.isEmpty());
                    try {
                        if (get()) {
                            views.dialog.info.ModalInformasi.showMessage(LaporanPPDBPanel.this,
                                    "Berhasil", "Laporan PDF berhasil disimpan ke:\n" + tujuanEkspor);
                        }
                    } catch (Exception ex) {
                        views.dialog.info.ModalGagal.showGagal(LaporanPPDBPanel.this,
                                "Gagal", "Laporan PDF gagal disimpan.");
                    }
                }
            }.execute();
        }
    }//GEN-LAST:event_btnCetakPDFActionPerformed

    private void cTahunAjaranActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cTahunAjaranActionPerformed
        if (!memuatFilter && cTahunAjaran.getSelectedIndex() >= 0) {
            revisiFilterLaporan++;
            btnCetakPDF.setEnabled(false);
            int index = cTahunAjaran.getSelectedIndex();
            if (index < daftarPeriode.size()) {
                idPeriodeTerpilih = daftarPeriode.get(index)[0].toString();
            }
        }
    }//GEN-LAST:event_cTahunAjaranActionPerformed

    private Object[] ambilNamaKolom(DefaultTableModel model) {
        Object[] namaKolom = new Object[model.getColumnCount()];
        for (int kolom = 0; kolom < model.getColumnCount(); kolom++) {
            namaKolom[kolom] = model.getColumnName(kolom);
        }
        return namaKolom;
    }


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
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblHeader;
    private javax.swing.JLabel lblHeader1;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JTable tblLaporanPPDB;
    // End of variables declaration//GEN-END:variables
}
