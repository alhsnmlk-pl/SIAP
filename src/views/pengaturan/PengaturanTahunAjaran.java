/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package views.pengaturan;
import java.util.ArrayList;
import java.util.List;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import models.modelSemester;
import models.modelTahunPelajaran;
import views.util.StyleTabel;
import views.util.UiStyles;
import views.util.PanelRefreshable;

/**
 *
 * @author Al
 */
public class PengaturanTahunAjaran extends javax.swing.JPanel implements PanelRefreshable {

    private List<modelTahunPelajaran> daftarTahunPelajaran = new ArrayList<>();
    private List<modelSemester> daftarSemester = new ArrayList<>();
    private List<modelSemester> semuaSemester = new ArrayList<>();
    private SwingWorker<DataTahunAjaran, Void> pemuatData;
    private boolean pemuatanTertunda;

    private static class DataTahunAjaran {
        private List<modelTahunPelajaran> tahun;
        private List<modelSemester> semester;

        private DataTahunAjaran(List<modelTahunPelajaran> tahun, List<modelSemester> semester) {
            this.tahun = tahun;
            this.semester = semester;
        }
    }

    /**
     * Creates new form PenggunaPanel
     */
    public PengaturanTahunAjaran() {
        
        initComponents();
        UiStyles.setSvgIconPutih(btnTambahTahunPelajaran, "IconPlus.svg");
        UiStyles.setSvgIcon(btnHapus, "IconHapusNonaktif.svg", "IconTrash.svg");
        UiStyles.setSvgIcon(btnEdit, "IconEditNonaktif.svg", "IconEditAktif.svg");
        UiStyles.setSvgIcon(btnAktifkan, "IconCheckNonaktif.svg", "IconCheck.svg");
        UiStyles.setRoundedPanel(jPanel10, 0, 0, 0, 0, 32, "#ECEDEB", 1f);
        UiStyles.setPrimaryButton(btnTambahTahunPelajaran);

        UiStyles.setSecondaryButton(btnEdit);
        UiStyles.setSecondaryButton(btnAktifkan);
        UiStyles.setDangerButton(btnHapus);
        UiStyles.setRoundedPanel(jPanel5, 8, 16, 8, 16, 32, "#ECEDEB", 1f);

        
        buttonAktif(false);
        refreshData();
        StyleTabel.pasang(jPanel8, tblTahunPelajar, 180, 240, 140);
        StyleTabel.pasang(jPanel12, tblSemester, 180, 150, 150, 150, 120);

    }

    void buttonAktif(boolean aktif) {
        btnEdit.setEnabled(aktif);
        btnEdit.setVisible(aktif);
        btnHapus.setEnabled(false);
        btnHapus.setVisible(false);
        btnAktifkan.setEnabled(false);
        btnAktifkan.setVisible(false);
    }

    private void pilihTahun(modelTahunPelajaran tahun) {
        tIdTahunPelajaran.setText(tahun.getIdTahun());
        tIdSemester.setText("");
        String status = tahun.getStatusTampilan();
        lblInfo.setText("Terpilih: " + tahun.getNamaTahun()
                + " (" + status + ")");
        lblSemester.setText("Semester " + tahun.getNamaTahun());
        daftarSemester = new ArrayList<>();
        for (int i = 0; i < semuaSemester.size(); i++) {
            if (tahun.getIdTahun().equals(semuaSemester.get(i).getIdTahun())) {
                daftarSemester.add(semuaSemester.get(i));
            }
        }
        loadTableSemester();
        aturTombolTahun(tahun, null);
    }

    private void aturTombolTahun(modelTahunPelajaran tahun, modelSemester semesterDipilih) {
        String status = tahun.getStatusTampilan();
        btnEdit.setVisible(true);
        btnEdit.setEnabled(true);
        btnHapus.setVisible(false);
        btnHapus.setEnabled(false);
        btnAktifkan.setVisible(false);
        btnAktifkan.setEnabled(false);

        if ("Draft".equals(status)) {
            btnEdit.setText("Edit");
            btnHapus.setText("Hapus");
            UiStyles.setSvgIcon(btnHapus, "IconHapusNonaktif.svg", "IconTrash.svg");
            UiStyles.setSvgIcon(btnAktifkan, "IconCheckNonaktif.svg", "IconCheck.svg");
            UiStyles.setDangerButton(btnHapus);
            btnHapus.setPreferredSize(new java.awt.Dimension(103, 39));
            btnAktifkan.setPreferredSize(new java.awt.Dimension(114, 39));
            btnHapus.setVisible(true);
            btnHapus.setEnabled(true);
            btnAktifkan.setText("Aktifkan");
            UiStyles.setSecondaryButton(btnAktifkan);
            btnAktifkan.setVisible(true);
            btnAktifkan.setEnabled(adaDuaSemester(tahun.getIdTahun()));
        } else if ("Aktif".equals(status)) {
            btnEdit.setText("Edit");
            btnHapus.setText("Batalkan Aktivasi");
            btnHapus.setIcon(null);
            btnAktifkan.setIcon(null);
            btnHapus.setPreferredSize(new java.awt.Dimension(170, 39));
            btnAktifkan.setPreferredSize(new java.awt.Dimension(150, 39));
            UiStyles.setSecondaryButton(btnHapus);
            btnHapus.setVisible(tahun.isBisaBatalkanAktivasi());
            btnHapus.setEnabled(tahun.isBisaBatalkanAktivasi());
            btnAktifkan.setText("Ganti Semester");
            UiStyles.setSecondaryButton(btnAktifkan);
            btnAktifkan.setVisible(true);
            if (semesterDipilih != null && !"Aktif".equals(semesterDipilih.getStatus())) {
                btnAktifkan.setEnabled(true);
            }
        } else {
            btnEdit.setText("Lihat");
            btnEdit.setEnabled(true);
        }
    }

    private boolean adaDuaSemester(String idTahun) {
        boolean adaGanjil = false;
        boolean adaGenap = false;
        for (int i = 0; i < semuaSemester.size(); i++) {
            modelSemester semester = semuaSemester.get(i);
            if (idTahun.equals(semester.getIdTahun())) {
                if ("Ganjil".equals(semester.getNamaSemester())) {
                    adaGanjil = true;
                } else if ("Genap".equals(semester.getNamaSemester())) {
                    adaGenap = true;
                }
            }
        }
        return adaGanjil && adaGenap;
    }

    private String ambilPeriodeTahun(String idTahun) {
        String[] jadwal = ambilJadwal(idTahun);
        if (jadwal[0].isEmpty() || jadwal[3].isEmpty()) {
            return "Belum diatur";
        }
        return jadwal[0] + " - " + jadwal[3];
    }

    private String ambilSemesterAktif(String idTahun) {
        for (int i = 0; i < semuaSemester.size(); i++) {
            modelSemester semester = semuaSemester.get(i);
            if (idTahun.equals(semester.getIdTahun()) && "Aktif".equals(semester.getStatus())) {
                return semester.getNamaSemester();
            }
        }
        return "-";
    }

    @Override
    public void refreshData() {
        loadTable();
    }

    void loadTable() {
        if (pemuatData != null && !pemuatData.isDone()) {
            pemuatanTertunda = true;
            return;
        }
        pemuatanTertunda = false;
        SwingWorker<DataTahunAjaran, Void> worker = new SwingWorker<DataTahunAjaran, Void>() {
            @Override
            protected DataTahunAjaran doInBackground() {
                return new DataTahunAjaran(new modelTahunPelajaran().tampilSemua(),
                        new modelSemester().tampilSemua());
            }

            @Override
            protected void done() {
                if (this != pemuatData) {
                    return;
                }
                try {
                    DataTahunAjaran data = get();
                    daftarTahunPelajaran = data.tahun;
                    semuaSemester = data.semester;
                    tampilkanTahun();
                } catch (Exception ex) {
                    views.dialog.info.ModalGagal.showGagal(PengaturanTahunAjaran.this,
                            "Gagal", "Data tahun ajaran gagal dimuat.");
                }
                if (pemuatanTertunda) {
                    loadTable();
                }
            }
        };
        pemuatData = worker;
        views.util.PanelStartupTracker.lacak(worker);
        worker.execute();
    }

    private void tampilkanTahun() {

        DefaultTableModel tabel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int baris, int kolom) {
                return false;
            }
        };
        tabel.addColumn("ID Tahun");
        tabel.addColumn("Nama Tahun Pelajaran");
        tabel.addColumn("Periode");
        tabel.addColumn("Status");
        tabel.addColumn("Semester Aktif");

        for (int i = 0; i < daftarTahunPelajaran.size(); i++) {
            modelTahunPelajaran tahun = daftarTahunPelajaran.get(i);
            Object[] baris = {
                tahun.getIdTahun(),
                tahun.getNamaTahun(),
                ambilPeriodeTahun(tahun.getIdTahun()),
                tahun.getStatusTampilan(),
                ambilSemesterAktif(tahun.getIdTahun())
            };
            tabel.addRow(baris);
        }

        tblTahunPelajar.setModel(tabel);
        tblTahunPelajar.removeColumn(tblTahunPelajar.getColumnModel().getColumn(0));
        StyleTabel.lebar(tblTahunPelajar, 230, 300, 140, 180);
        lblInfoJumlahTahunPelajaran.setText("Daftar Tahun Pelajaran (" + daftarTahunPelajaran.size() + ")");

        tIdTahunPelajaran.setText("");
        tIdSemester.setText("");
        daftarSemester.clear();
        loadTableSemester();
        lblInfo.setText("Pilih baris untuk menampilkan tindakan yang tersedia.");
        lblSemester.setText("Semester Tahun Pelajaran");
        buttonAktif(false);
    }

    void loadTableSemester() {
        DefaultTableModel tabel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int baris, int kolom) {
                return false;
            }
        };
        tabel.addColumn("ID Semester");
        tabel.addColumn("Semester");
        tabel.addColumn("Tanggal Mulai");
        tabel.addColumn("Tanggal Selesai");
        tabel.addColumn("Status");

        for (int i = 0; i < daftarSemester.size(); i++) {
            String idSemester = daftarSemester.get(i).getIdSemester();
            String namaSemester = daftarSemester.get(i).getNamaSemester();
            String tanggalMulai = daftarSemester.get(i).getTanggalMulai();
            String tanggalSelesai = daftarSemester.get(i).getTanggalSelesai();
            String status = daftarSemester.get(i).getStatus();

            Object[] baris = {idSemester, namaSemester, tanggalMulai, tanggalSelesai, status};
            tabel.addRow(baris);
        }

        tblSemester.setModel(tabel);
        tblSemester.removeColumn(tblSemester.getColumnModel().getColumn(0));
        StyleTabel.lebar(tblSemester, 150, 160, 160, 120);
        tblSemester.clearSelection();
        tIdSemester.setText("");
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        tIdTahunPelajaran = new javax.swing.JLabel();
        tIdSemester = new javax.swing.JLabel();
        pnlHeader = new javax.swing.JPanel();
        lblHeader = new javax.swing.JLabel();
        lblHeader1 = new javax.swing.JLabel();
        btnTambahTahunPelajaran = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        jPanel10 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        lblInfoJumlahTahunPelajaran = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        lblInfo = new javax.swing.JLabel();
        jPanel11 = new javax.swing.JPanel();
        btnHapus = new javax.swing.JButton();
        btnEdit = new javax.swing.JButton();
        btnAktifkan = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jPanel8 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblTahunPelajar = new javax.swing.JTable();
        jPanel7 = new javax.swing.JPanel();
        jPanel9 = new javax.swing.JPanel();
        lblSemester = new javax.swing.JLabel();
        jPanel12 = new javax.swing.JPanel();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblSemester = new javax.swing.JTable();

        tIdTahunPelajaran.setText("jLabel1");

        tIdSemester.setText("jLabel1");

        setMinimumSize(new java.awt.Dimension(954, 55));
        setPreferredSize(new java.awt.Dimension(958, 582));
        setLayout(new java.awt.BorderLayout());

        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 16, 0));
        pnlHeader.setMinimumSize(new java.awt.Dimension(958, 69));
        pnlHeader.setOpaque(false);
        pnlHeader.setPreferredSize(new java.awt.Dimension(957, 53));

        lblHeader.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 20)); // NOI18N
        lblHeader.setForeground(new java.awt.Color(22, 32, 27));
        lblHeader.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHeader.setText("Tahun Pelajaran");
        lblHeader.setMaximumSize(new java.awt.Dimension(627, 25));
        lblHeader.setMinimumSize(new java.awt.Dimension(627, 25));
        lblHeader.setPreferredSize(new java.awt.Dimension(327, 25));

        lblHeader1.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        lblHeader1.setForeground(new java.awt.Color(102, 112, 107));
        lblHeader1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHeader1.setText("Kelola tahun pelajaran dan semester yang dipakai di Absensi dan PPDB");
        lblHeader1.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 0, 0));
        lblHeader1.setMaximumSize(new java.awt.Dimension(627, 28));
        lblHeader1.setMinimumSize(new java.awt.Dimension(627, 28));
        lblHeader1.setPreferredSize(new java.awt.Dimension(327, 28));

        btnTambahTahunPelajaran.setBackground(new java.awt.Color(20, 77, 50));
        btnTambahTahunPelajaran.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnTambahTahunPelajaran.setForeground(new java.awt.Color(255, 255, 255));
        btnTambahTahunPelajaran.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/Vector.png"))); // NOI18N
        btnTambahTahunPelajaran.setText("Tambah Tahun Pelajaran");
        btnTambahTahunPelajaran.setIconTextGap(8);
        btnTambahTahunPelajaran.setMargin(new java.awt.Insets(0, 8, 0, 8));
        btnTambahTahunPelajaran.setMaximumSize(new java.awt.Dimension(130, 40));
        btnTambahTahunPelajaran.setMinimumSize(new java.awt.Dimension(130, 40));
        btnTambahTahunPelajaran.setPreferredSize(new java.awt.Dimension(147, 40));
        btnTambahTahunPelajaran.addActionListener(this::btnTambahTahunPelajaranActionPerformed);

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lblHeader, javax.swing.GroupLayout.DEFAULT_SIZE, 688, Short.MAX_VALUE)
                    .addComponent(lblHeader1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 50, Short.MAX_VALUE)
                .addComponent(btnTambahTahunPelajaran, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addComponent(lblHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(lblHeader1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlHeaderLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnTambahTahunPelajaran, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        add(pnlHeader, java.awt.BorderLayout.PAGE_START);

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 0, 0, 0));
        jPanel1.setForeground(new java.awt.Color(255, 255, 255));
        jPanel1.setOpaque(false);
        jPanel1.setLayout(new java.awt.CardLayout());

        jPanel10.setBackground(new java.awt.Color(255, 255, 255));
        jPanel10.setLayout(new java.awt.BorderLayout());

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 0, 24));
        jPanel2.setOpaque(false);
        jPanel2.setPreferredSize(new java.awt.Dimension(954, 56));

        lblInfoJumlahTahunPelajaran.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        lblInfoJumlahTahunPelajaran.setForeground(new java.awt.Color(22, 32, 27));
        lblInfoJumlahTahunPelajaran.setText("Daftar Tahun Pelajaran (3)");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(lblInfoJumlahTahunPelajaran)
                .addContainerGap(739, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblInfoJumlahTahunPelajaran, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        jPanel10.add(jPanel2, java.awt.BorderLayout.PAGE_START);

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 24, 24));
        jPanel4.setOpaque(false);
        jPanel4.setLayout(new java.awt.BorderLayout());

        jPanel5.setBackground(new java.awt.Color(248, 250, 252));
        jPanel5.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 16, 8, 16));
        jPanel5.setPreferredSize(new java.awt.Dimension(907, 59));
        jPanel5.setLayout(new java.awt.BorderLayout());

        lblInfo.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        lblInfo.setForeground(new java.awt.Color(102, 112, 107));
        lblInfo.setText("Terpilih :2026/2027(Aktif)");
        lblInfo.setPreferredSize(new java.awt.Dimension(370, 19));
        jPanel5.add(lblInfo, java.awt.BorderLayout.LINE_START);

        jPanel11.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 4, 0));
        jPanel11.setOpaque(false);
        jPanel11.setPreferredSize(new java.awt.Dimension(543, 39));

        btnHapus.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnHapus.setForeground(new java.awt.Color(231, 0, 11));
        btnHapus.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/Vectorbaru.png"))); // NOI18N
        btnHapus.setText("Hapus");
        btnHapus.setIconTextGap(8);
        btnHapus.setMargin(new java.awt.Insets(0, 0, 0, 0));
        btnHapus.setPreferredSize(new java.awt.Dimension(103, 21));
        btnHapus.addActionListener(this::btnHapusActionPerformed);

        btnEdit.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnEdit.setForeground(new java.awt.Color(13, 59, 38));
        btnEdit.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/imagedhea_IconEdit.png"))); // NOI18N
        btnEdit.setText("Edit");
        btnEdit.setIconTextGap(8);
        btnEdit.setMargin(new java.awt.Insets(0, 0, 0, 0));
        btnEdit.setPreferredSize(new java.awt.Dimension(85, 39));
        btnEdit.addActionListener(this::btnEditActionPerformed);

        btnAktifkan.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnAktifkan.setForeground(new java.awt.Color(13, 59, 38));
        btnAktifkan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/Frame.png"))); // NOI18N
        btnAktifkan.setText("Aktifkan");
        btnAktifkan.setIconTextGap(8);
        btnAktifkan.setMargin(new java.awt.Insets(0, 0, 0, 0));
        btnAktifkan.setPreferredSize(new java.awt.Dimension(114, 39));
        btnAktifkan.addActionListener(this::btnAktifkanActionPerformed);


        javax.swing.GroupLayout jPanel11Layout = new javax.swing.GroupLayout(jPanel11);
        jPanel11.setLayout(jPanel11Layout);
        jPanel11Layout.setHorizontalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel11Layout.createSequentialGroup()
                .addContainerGap(37, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnEdit, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnAktifkan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnHapus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel11Layout.setVerticalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel11Layout.createSequentialGroup()
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnHapus, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAktifkan, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnEdit, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14))
        );

        jPanel5.add(jPanel11, java.awt.BorderLayout.LINE_END);

        jPanel4.add(jPanel5, java.awt.BorderLayout.PAGE_START);

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 0, 0, 0));
        jPanel3.setOpaque(false);
        jPanel3.setLayout(new java.awt.GridLayout(2, 0));

        jPanel8.setPreferredSize(new java.awt.Dimension(906, 167));
        jPanel8.setLayout(new java.awt.BorderLayout());

        tblTahunPelajar.setModel(new javax.swing.table.DefaultTableModel(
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
        tblTahunPelajar.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_ALL_COLUMNS);
        tblTahunPelajar.setFocusable(false);
        tblTahunPelajar.setGridColor(new java.awt.Color(236, 237, 235));
        tblTahunPelajar.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblTahunPelajar.setShowGrid(false);
        tblTahunPelajar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblTahunPelajarMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(tblTahunPelajar);

        jPanel8.add(jScrollPane2, java.awt.BorderLayout.CENTER);

        jPanel3.add(jPanel8);

        jPanel7.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 0, 0, 0));
        jPanel7.setOpaque(false);
        jPanel7.setPreferredSize(new java.awt.Dimension(906, 167));
        jPanel7.setLayout(new java.awt.BorderLayout(16, 16));

        jPanel9.setBackground(new java.awt.Color(255, 255, 255));
        jPanel9.setPreferredSize(new java.awt.Dimension(906, 24));
        jPanel9.setLayout(new java.awt.CardLayout());

        lblSemester.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        lblSemester.setText("Semester 2026/2027");
        jPanel9.add(lblSemester, "card2");

        jPanel7.add(jPanel9, java.awt.BorderLayout.PAGE_START);

        jPanel12.setLayout(new java.awt.BorderLayout());

        tblSemester.setModel(new javax.swing.table.DefaultTableModel(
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
        tblSemester.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_ALL_COLUMNS);
        tblSemester.setFocusable(false);
        tblSemester.setGridColor(new java.awt.Color(236, 237, 235));
        tblSemester.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblSemester.setShowGrid(false);
        tblSemester.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblSemesterMouseClicked(evt);
            }
        });
        jScrollPane3.setViewportView(tblSemester);

        jPanel12.add(jScrollPane3, java.awt.BorderLayout.CENTER);

        jPanel7.add(jPanel12, java.awt.BorderLayout.CENTER);

        jPanel3.add(jPanel7);

        jPanel4.add(jPanel3, java.awt.BorderLayout.CENTER);

        jPanel10.add(jPanel4, java.awt.BorderLayout.CENTER);

        jPanel1.add(jPanel10, "card2");

        add(jPanel1, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void tblTahunPelajarMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblTahunPelajarMouseClicked
        int baris = tblTahunPelajar.getSelectedRow();

        if (baris == -1) {
            return;
        }

        if (baris < 0 || baris >= daftarTahunPelajaran.size()) {
            return;
        }

        tblSemester.clearSelection();
        pilihTahun(daftarTahunPelajaran.get(baris));
    }//GEN-LAST:event_tblTahunPelajarMouseClicked

    private void tblSemesterMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblSemesterMouseClicked
        int baris = tblSemester.getSelectedRow();

        if (baris == -1) {
            return;
        }

        if (baris < 0 || baris >= daftarSemester.size()) {
            return;
        }

        modelSemester semesterTerpilih = daftarSemester.get(baris);

        modelTahunPelajaran tahun = cariTahun(semesterTerpilih.getIdTahun());
        if (tahun != null) {
            int barisTahun = daftarTahunPelajaran.indexOf(tahun);
            tblTahunPelajar.setRowSelectionInterval(barisTahun, barisTahun);
            tIdTahunPelajaran.setText(tahun.getIdTahun());
            tIdSemester.setText(semesterTerpilih.getIdSemester());
            lblInfo.setText("Terpilih: " + tahun.getNamaTahun()
                    + " (" + tahun.getStatusTampilan() + ")");
            aturTombolTahun(tahun, semesterTerpilih);
        }

    }//GEN-LAST:event_tblSemesterMouseClicked

    private void btnTambahTahunPelajaranActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahTahunPelajaranActionPerformed
        java.awt.Frame parent = (java.awt.Frame) javax.swing.SwingUtilities.getWindowAncestor(this);
        views.dialog.ModalFormTahunPelajaran dialog = new views.dialog.ModalFormTahunPelajaran(parent, true);
        dialog.setJudul("Tambah Tahun Pelajaran");
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
        if (dialog.getReturnStatus() != views.dialog.ModalFormTahunPelajaran.RET_OK) {
            return;
        }

        String nama = dialog.getNamaTahunPelajaran();
        if (nama.isEmpty()) {
            views.dialog.info.ModalWarning.showWarning(this, "Validasi", "Nama tahun pelajaran wajib diisi.");
            return;
        }
        
        modelTahunPelajaran baru = new modelTahunPelajaran(null, nama, "Tidak Aktif");
        if (baru.simpanDenganSemester(true,
                dialog.getTanggalMulaiGanjil(), dialog.getTanggalSelesaiGanjil(),
                dialog.getTanggalMulaiGenap(), dialog.getTanggalSelesaiGenap())) {
            views.dialog.info.ModalInformasi.showMessage(this, "Sukses",
                    "Tahun pelajaran dan kedua semester berhasil ditambahkan sebagai Draft.");
            loadTable();
        }
    }//GEN-LAST:event_btnTambahTahunPelajaranActionPerformed

    private void btnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditActionPerformed
        if (!tIdTahunPelajaran.getText().isEmpty()) {
            editTahunPelajaran();
        } else {
            views.dialog.info.ModalWarning.showWarning(
                    this, "Peringatan", "Pilih tahun pelajaran atau semester terlebih dahulu.");
        }
    }//GEN-LAST:event_btnEditActionPerformed

    private void editTahunPelajaran() {
        int baris = tblTahunPelajar.getSelectedRow();
        if (baris < 0 || baris >= daftarTahunPelajaran.size()) {
            return;
        }

        modelTahunPelajaran tahun = daftarTahunPelajaran.get(baris);
        java.awt.Frame parent = (java.awt.Frame) javax.swing.SwingUtilities.getWindowAncestor(this);
        views.dialog.ModalFormTahunPelajaran dialog
                = new views.dialog.ModalFormTahunPelajaran(parent, true);
        String statusTahun = tahun.getStatusTampilan();
        if ("Arsip".equals(statusTahun)) {
            dialog.setJudul("Lihat Tahun Pelajaran");
        } else {
            dialog.setJudul("Edit Tahun Pelajaran");
        }
        dialog.setNamaTahunPelajaran(tahun.getNamaTahun());
        dialog.setStatusTahunPelajaran(statusTahun);
        String[] jadwal = ambilJadwal(tahun.getIdTahun());
        dialog.setJadwal(jadwal[0], jadwal[1], jadwal[2], jadwal[3]);
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);

        if ("Arsip".equals(statusTahun)) {
            return;
        }
        if (dialog.getReturnStatus() != views.dialog.ModalFormTahunPelajaran.RET_OK) {
            return;
        }
        if (dialog.getNamaTahunPelajaran().isEmpty()) {
            views.dialog.info.ModalWarning.showWarning(
                    this, "Validasi", "Nama tahun pelajaran wajib diisi.");
            return;
        }

        String namaTahun = dialog.getNamaTahunPelajaran();
        if ("Aktif".equals(statusTahun)) {
            namaTahun = tahun.getNamaTahun();
        }
        modelTahunPelajaran ubah = new modelTahunPelajaran(
                tahun.getIdTahun(),
                namaTahun,
                tahun.getAktif());
        
        if (ubah.simpanDenganSemester(false,
                dialog.getTanggalMulaiGanjil(), dialog.getTanggalSelesaiGanjil(),
                dialog.getTanggalMulaiGenap(), dialog.getTanggalSelesaiGenap())) {
            views.dialog.info.ModalInformasi.showMessage(
                    this, "Sukses", "Tahun pelajaran dan jadwal semester berhasil diperbarui.");
            loadTable();
        }
    }

    private modelTahunPelajaran cariTahun(String idTahun) {
        for (int i = 0; i < daftarTahunPelajaran.size(); i++) {
            if (idTahun.equals(daftarTahunPelajaran.get(i).getIdTahun())) {
                return daftarTahunPelajaran.get(i);
            }
        }
        return null;
    }

    private String[] ambilJadwal(String idTahun) {
        String[] jadwal = {"", "", "", ""};
        for (int i = 0; i < semuaSemester.size(); i++) {
            modelSemester semester = semuaSemester.get(i);
            if (idTahun.equals(semester.getIdTahun())) {
                if ("Ganjil".equals(semester.getNamaSemester())) {
                    jadwal[0] = semester.getTanggalMulai();
                    jadwal[1] = semester.getTanggalSelesai();
                } else if ("Genap".equals(semester.getNamaSemester())) {
                    jadwal[2] = semester.getTanggalMulai();
                    jadwal[3] = semester.getTanggalSelesai();
                }
            }
        }
        return jadwal;
    }

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusActionPerformed
        int baris = tblTahunPelajar.getSelectedRow();
        if (baris < 0 || baris >= daftarTahunPelajaran.size()) {
            views.dialog.info.ModalWarning.showWarning(this, "Peringatan", 
                    "Pilih tahun pelajaran atau semester terlebih dahulu.");
            return;
        }
        modelTahunPelajaran terpilih = daftarTahunPelajaran.get(baris);
        if ("Aktif".equals(terpilih.getStatusTampilan())) {
            batalkanAktivasiTahun(terpilih);
        } else if (terpilih.isDraft()) {
            hapusTahunPelajaran();
        }
    }//GEN-LAST:event_btnHapusActionPerformed
    
    private void hapusTahunPelajaran() {
        int baris = tblTahunPelajar.getSelectedRow();
        if (baris == -1) {
            return;
        }

        String namaTahun = daftarTahunPelajaran.get(baris).getNamaTahun();
        modelTahunPelajaran terpilih = daftarTahunPelajaran.get(baris);
        if (!terpilih.isDraft()) {
            views.dialog.info.ModalWarning.showWarning(this, "Validasi",
                    "Hanya tahun pelajaran berstatus Draft yang dapat dihapus.");
            return;
        }

        boolean konfirmasi = views.dialog.info.ModalDeletee.showConfirmation(
                this, "Konfirmasi Hapus",
                "Yakin ingin menghapus draft tahun pelajaran " + namaTahun + " beserta jadwal dan aturan semesternya?");
        
        if (konfirmasi && terpilih.hapus()) {
            views.dialog.info.ModalInformasi.showMessage(this, "Sukses", 
                    "Tahun pelajaran berhasil dihapus.");
            loadTable();
        }
    }
    
    private void btnAktifkanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAktifkanActionPerformed
        int baris = tblTahunPelajar.getSelectedRow();
        if (baris < 0 || baris >= daftarTahunPelajaran.size()) {
            views.dialog.info.ModalWarning.showWarning(this, "Peringatan", 
                    "Pilih tahun pelajaran atau semester terlebih dahulu.");
            return;
        }
        modelTahunPelajaran tahun = daftarTahunPelajaran.get(baris);
        if (tahun.isDraft()) {
            aktifkanTahunPelajaran(tahun);
        } else if ("Aktif".equals(tahun.getStatusTampilan())) {
            gantiSemesterAktif(tahun);
        }
    }//GEN-LAST:event_btnAktifkanActionPerformed
    
    private void aktifkanTahunPelajaran(modelTahunPelajaran tahun) {
        if (!adaDuaSemester(tahun.getIdTahun())) {
            views.dialog.info.ModalWarning.showWarning(this, "Validasi",
                    "Tahun pelajaran harus memiliki Semester Ganjil dan Genap sebelum diaktifkan.");
            return;
        }
        String statusTahunSebelumnya = "Belum ada tahun pelajaran aktif sebelumnya.";
        for (int i = 0; i < daftarTahunPelajaran.size(); i++) {
            modelTahunPelajaran tahunLama = daftarTahunPelajaran.get(i);
            if (!tahun.getIdTahun().equals(tahunLama.getIdTahun())
                    && "Aktif".equals(tahunLama.getStatusTampilan())) {
                statusTahunSebelumnya = "Tahun aktif sebelumnya akan menjadi Arsip.";
                break;
            }
        }
        boolean konfirmasi = views.dialog.info.ModalKonfirmasii.showConfirmation(this,
                "Aktifkan Tahun Pelajaran",
                "Aktifkan tahun pelajaran " + tahun.getNamaTahun()
                + " dengan Semester Ganjil? " + statusTahunSebelumnya, "");
        if (!konfirmasi) {
            return;
        }
        modelTahunPelajaran aktifkan = new modelTahunPelajaran(
                tahun.getIdTahun(), tahun.getNamaTahun(), "Aktif");
        if (aktifkan.aktifkanDenganLog()) {
            views.dialog.info.ModalInformasi.showMessage(this, "Sukses",
                    "Tahun pelajaran " + tahun.getNamaTahun() + " berhasil diaktifkan.");
            loadTable();
        }
    }

    private void gantiSemesterAktif(modelTahunPelajaran tahun) {
        int baris = tblSemester.getSelectedRow();
        if (baris < 0 || baris >= daftarSemester.size()) {
            views.dialog.info.ModalWarning.showWarning(this, "Validasi",
                    "Pilih semester yang akan diaktifkan.");
            return;
        }
        modelSemester semester = daftarSemester.get(baris);
        if (!tahun.getIdTahun().equals(semester.getIdTahun())) {
            views.dialog.info.ModalWarning.showWarning(this, "Validasi",
                    "Semester yang dipilih bukan bagian dari tahun pelajaran aktif.");
            return;
        }
        if ("Aktif".equals(semester.getStatus())) {
            views.dialog.info.ModalWarning.showWarning(this, "Validasi",
                    "Semester ini sudah aktif.");
            return;
        }
        boolean konfirmasi = views.dialog.info.ModalKonfirmasii.showConfirmation(this,
                "Ganti Semester Aktif",
                "Aktifkan Semester " + semester.getNamaSemester() + " pada tahun "
                + tahun.getNamaTahun() + "? Semester lain akan dinonaktifkan.", "");
        if (!konfirmasi) {
            return;
        }
        modelSemester aktifkan = new modelSemester(semester.getIdSemester(), semester.getIdTahun(),
                semester.getNamaSemester(), semester.getTanggalMulai(), semester.getTanggalSelesai(), "Aktif");
        if (aktifkan.ubah()) {
            views.dialog.info.ModalInformasi.showMessage(this, "Sukses",
                    "Semester " + semester.getNamaSemester() + " berhasil diaktifkan.");
            loadTable();
        }
    }

    private void batalkanAktivasiTahun(modelTahunPelajaran tahun) {
        if (!tahun.isBisaBatalkanAktivasi()) {
            views.dialog.info.ModalWarning.showWarning(this, "Validasi",
                    "Aktivasi tidak dapat dibatalkan setelah absensi atau kenaikan kelas diproses.");
            return;
        }
        boolean konfirmasi = views.dialog.info.ModalKonfirmasii.showConfirmation(this,
                "Batalkan Aktivasi",
                "Kembalikan " + tahun.getNamaTahun() + " menjadi Draft dan pulihkan tahun serta semester sebelumnya?", "");
        if (!konfirmasi) {
            return;
        }
        modelTahunPelajaran batal = new modelTahunPelajaran(
                tahun.getIdTahun(), tahun.getNamaTahun(), tahun.getAktif());
        if (batal.batalkanAktivasi()) {
            views.dialog.info.ModalInformasi.showMessage(this, "Sukses",
                    "Aktivasi tahun pelajaran berhasil dibatalkan.");
            loadTable();
        }
    }
    


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAktifkan;
    private javax.swing.JButton btnEdit;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnTambahTahunPelajaran;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JLabel lblHeader;
    private javax.swing.JLabel lblHeader1;
    private javax.swing.JLabel lblInfo;
    private javax.swing.JLabel lblInfoJumlahTahunPelajaran;
    private javax.swing.JLabel lblSemester;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JLabel tIdSemester;
    private javax.swing.JLabel tIdTahunPelajaran;
    private javax.swing.JTable tblSemester;
    private javax.swing.JTable tblTahunPelajar;
    // End of variables declaration//GEN-END:variables
}
