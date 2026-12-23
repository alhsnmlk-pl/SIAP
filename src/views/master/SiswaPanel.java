/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package views.master;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;
import models.modelKelas;
import models.modelSiswa;
import views.util.StyleTabel;
import views.util.UiStyles;

/**
 *
 * @author Al
 */
public class SiswaPanel extends javax.swing.JPanel implements views.util.PanelRefreshable {

    private List<modelSiswa> daftarSiswa = new ArrayList<>();
    private List<modelKelas> daftarKelas = new ArrayList<>();
    private final Timer timerPencarian = new Timer(250, event -> loadTable());
    private SwingWorker<List<modelKelas>, Void> pemuatKelas;
    private SwingWorker<List<modelSiswa>, Void> pemuatSiswa;
    private long nomorPermintaanKelas;
    private long nomorPermintaanSiswa;
    private boolean memuatFilter;
    private boolean pemuatanKelasTertunda;
    private boolean pemuatanSiswaTertunda;

    /**
     * Creates new form FormDataSiswa
     */
    public SiswaPanel() {
        initComponents();
        UiStyles.setSvgIconPutih(btnTambahSiswa, "IconPlus.svg");
        UiStyles.setSvgIcon(btnHapusSiswa, "IconHapusNonaktif.svg", "IconTrash.svg");
        UiStyles.setSvgIcon(btnEditSiswa, "IconEditNonaktif.svg", "IconEditAktif.svg");
        btnHapusSiswa.setToolTipText("Nonaktifkan siswa dan simpan riwayat absensi");
        UiStyles.setSvgIcon(jLabel3, "search.svg");

        UiStyles.setPrimaryButton(btnTambahSiswa);
        UiStyles.setRoundedPanel(jPanel9, 0, 0, 0, 16, 32, "#ECEDEB", 1f);
        UiStyles.setSearchField(tCariSiswa, "Cari nama siswa…");
        UiStyles.setSecondaryButton(btnEditSiswa);
        UiStyles.setDangerButton(btnHapusSiswa);
        UiStyles.setRoundedPanel(jPanel1, 0, 0, 0, 0, 32, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel7, 8, 16, 8, 16, 32, "#ECEDEB", 1f);
        UiStyles.setComboBoxStyle(cSiswa);
        timerPencarian.setRepeats(false);
        refreshData();
    }

    @Override
    public void refreshData() {
        if (pemuatKelas != null && !pemuatKelas.isDone()) {
            pemuatanKelasTertunda = true;
            return;
        }
        pemuatanKelasTertunda = false;
        long nomorPermintaan = ++nomorPermintaanKelas;
        pemuatKelas = new SwingWorker<List<modelKelas>, Void>() {
            @Override
            protected List<modelKelas> doInBackground() {
                return new modelKelas().tampilSemua();
            }

            @Override
            protected void done() {
                if (isCancelled() || nomorPermintaan != nomorPermintaanKelas) {
                    return;
                }
                if (pemuatanKelasTertunda) {
                    pemuatanKelasTertunda = false;
                    refreshData();
                    return;
                }
                try {
                    daftarKelas = get();
                    String pilihanSebelumnya = "Semua Siswa";
                    if (cSiswa.getSelectedItem() != null) {
                        pilihanSebelumnya = cSiswa.getSelectedItem().toString();
                    }
                    memuatFilter = true;
                    cSiswa.removeAllItems();
                    cSiswa.addItem("Semua Siswa");
                    for (modelKelas kelas : daftarKelas) {
                        cSiswa.addItem(kelas.getNamaKelas());
                    }
                    if ("Semua Siswa".equals(pilihanSebelumnya)) {
                        cSiswa.setSelectedIndex(0);
                    } else {
                        cSiswa.setSelectedItem(pilihanSebelumnya);
                        if (cSiswa.getSelectedIndex() < 0) {
                            cSiswa.setSelectedIndex(0);
                        }
                    }
                    memuatFilter = false;
                    loadTable();
                } catch (java.util.concurrent.CancellationException e) {
                    return;
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (java.util.concurrent.ExecutionException e) {
                    java.util.logging.Logger.getLogger(SiswaPanel.class.getName()).log(
                            java.util.logging.Level.SEVERE, "gagal memuat kelas siswa", e.getCause());
                    views.dialog.info.ModalGagal.showGagal(SiswaPanel.this, "Gagal",
                            "Daftar kelas gagal dimuat. Silakan coba lagi.");
                } finally {
                    memuatFilter = false;
                }
            }
        };
        views.util.PanelStartupTracker.lacak(pemuatKelas);
        pemuatKelas.execute();
    }

    // METHOD RESET
    void reset() {
        tIdSiswa.setText("");
        tCariSiswa.setText("");
        timerPencarian.stop();
        tblSiswa.clearSelection();
        buttonAktif(false);
    }

    // METHOD SET BUTTON
    void buttonAktif(boolean enabled) {
        btnEditSiswa.setEnabled(enabled);
        btnHapusSiswa.setEnabled(enabled);
    }

    // METHOD LOAD TABLE
    void loadTable() {
        if (pemuatSiswa != null && !pemuatSiswa.isDone()) {
            pemuatanSiswaTertunda = true;
            return;
        }
        pemuatanSiswaTertunda = false;
        String kataKunci = tCariSiswa.getText().trim();
        Object pilihanKelas = cSiswa.getSelectedItem();
        String idKelasFilter = null;
        String namaKelasFilter = null;
        if (pilihanKelas != null && !"Semua Siswa".equals(pilihanKelas.toString())) {
            for (modelKelas kelas : daftarKelas) {
                if (kelas.getNamaKelas().equals(pilihanKelas.toString())) {
                    idKelasFilter = kelas.getIdKelas();
                    namaKelasFilter = kelas.getNamaKelas();
                    break;
                }
            }
        }
        long nomorPermintaan = ++nomorPermintaanSiswa;
        String idKelas = idKelasFilter;
        String namaKelas = namaKelasFilter;
        pemuatSiswa = new SwingWorker<List<modelSiswa>, Void>() {
            @Override
            protected List<modelSiswa> doInBackground() {
                modelSiswa siswa = new modelSiswa();
                if (kataKunci.isEmpty() && idKelas == null) {
                    return siswa.tampilsemua();
                } else if (kataKunci.isEmpty()) {
                    return siswa.tampilBerdasarkanKelas(idKelas);
                } else if (idKelas == null) {
                    return siswa.cariSiswa(kataKunci);
                } else {
                    return siswa.cariSiswa(kataKunci, idKelas);
                }
            }

            @Override
            protected void done() {
                if (isCancelled() || nomorPermintaan != nomorPermintaanSiswa) {
                    return;
                }
                if (pemuatanSiswaTertunda) {
                    pemuatanSiswaTertunda = false;
                    loadTable();
                    return;
                }
                try {
                    daftarSiswa = get();
                    DefaultTableModel tabel = new DefaultTableModel();
                    tabel.addColumn("Id Siswa");
                    tabel.addColumn("NIS");
                    tabel.addColumn("Nama Siswa");
                    tabel.addColumn("L/P");
                    tabel.addColumn("Kelas");
                    tabel.addColumn("Alamat");
                    tabel.addColumn("Nama Wali");
                    for (modelSiswa siswa : daftarSiswa) {
                        Object[] baris = {siswa.getIdSiswa(), siswa.getNis(),
                            siswa.getNamaLengkap(), siswa.getJenisKelamin(),
                            siswa.getNamaKelas(), siswa.getAlamat(), siswa.getNamaWali()};
                        tabel.addRow(baris);
                    }
                    tblSiswa.setModel(tabel);
                    tblSiswa.removeColumn(tblSiswa.getColumnModel().getColumn(0));
                    StyleTabel.pasang(jPanel11, tblSiswa, 110, 220, 70, 110, 230, 180);
                    if (namaKelas == null) {
                        lblInfoJumlahSiswa.setText("Daftar Siswa (" + daftarSiswa.size() + ")");
                    } else {
                        lblInfoJumlahSiswa.setText("Daftar Siswa Kelas " + namaKelas
                                + " (" + daftarSiswa.size() + ")");
                    }
                    tblSiswa.clearSelection();
                    tIdSiswa.setText("");
                    lblInfo.setText("Pilih baris pada tabel untuk mengaktifkan aksi.");
                    buttonAktif(false);
                } catch (java.util.concurrent.CancellationException e) {
                    return;
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (java.util.concurrent.ExecutionException e) {
                    java.util.logging.Logger.getLogger(SiswaPanel.class.getName()).log(
                            java.util.logging.Level.SEVERE, "gagal memuat daftar siswa", e.getCause());
                    views.dialog.info.ModalGagal.showGagal(SiswaPanel.this, "Gagal",
                            "Daftar siswa gagal dimuat. Silakan coba lagi.");
                }
            }
        };
        views.util.PanelStartupTracker.lacak(pemuatSiswa);
        pemuatSiswa.execute();
    }

    public void tampilkanSiswaKelas(String idKelas, String namaKelas) {
        memuatFilter = true;
        cSiswa.setSelectedItem(namaKelas);
        tCariSiswa.setText("");
        memuatFilter = false;
        timerPencarian.stop();
        loadTable();
    }

    public void tampilkanSemuaSiswa() {
        memuatFilter = true;
        cSiswa.setSelectedIndex(0);
        tCariSiswa.setText("");
        memuatFilter = false;
        timerPencarian.stop();
        loadTable();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        tIdSiswa = new javax.swing.JLabel();
        tNis = new javax.swing.JLabel();
        tNamaSiswa = new javax.swing.JLabel();
        tJk = new javax.swing.JLabel();
        tKelas = new javax.swing.JLabel();
        tAlamat = new javax.swing.JLabel();
        tNamaWali = new javax.swing.JLabel();
        pnlHeader = new javax.swing.JPanel();
        lblHeader = new javax.swing.JLabel();
        lblHeader1 = new javax.swing.JLabel();
        btnTambahSiswa = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        lblInfoJumlahSiswa = new javax.swing.JLabel();
        jPanel8 = new javax.swing.JPanel();
        cSiswa = new javax.swing.JComboBox<>();
        jPanel9 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        tCariSiswa = new javax.swing.JTextField();
        jPanel3 = new javax.swing.JPanel();
        jPanel7 = new javax.swing.JPanel();
        lblInfo = new javax.swing.JLabel();
        jPanel10 = new javax.swing.JPanel();
        btnHapusSiswa = new javax.swing.JButton();
        btnEditSiswa = new javax.swing.JButton();
        jPanel11 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblSiswa = new javax.swing.JTable();

        tIdSiswa.setText("jLabel1");

        tNis.setText("jLabel1");

        tNamaSiswa.setText("jLabel1");

        tJk.setText("jLabel1");

        tKelas.setText("jLabel1");

        tAlamat.setText("jLabel1");

        tNamaWali.setText("jLabel1");

        setLayout(new java.awt.BorderLayout());

        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 16, 0));
        pnlHeader.setMinimumSize(new java.awt.Dimension(958, 69));
        pnlHeader.setOpaque(false);

        lblHeader.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 20)); // NOI18N
        lblHeader.setForeground(new java.awt.Color(22, 32, 27));
        lblHeader.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHeader.setText("Data Siswa");
        lblHeader.setMaximumSize(new java.awt.Dimension(627, 25));
        lblHeader.setMinimumSize(new java.awt.Dimension(627, 25));
        lblHeader.setPreferredSize(new java.awt.Dimension(627, 25));

        lblHeader1.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        lblHeader1.setForeground(new java.awt.Color(102, 112, 107));
        lblHeader1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHeader1.setText("Kelola data induk peserta didik");
        lblHeader1.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 0, 0));
        lblHeader1.setMaximumSize(new java.awt.Dimension(627, 28));
        lblHeader1.setMinimumSize(new java.awt.Dimension(627, 28));
        lblHeader1.setPreferredSize(new java.awt.Dimension(627, 28));

        btnTambahSiswa.setBackground(new java.awt.Color(20, 77, 50));
        btnTambahSiswa.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnTambahSiswa.setForeground(new java.awt.Color(255, 255, 255));
        btnTambahSiswa.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/iconAudi_IconPlus.png"))); // NOI18N
        btnTambahSiswa.setText("Tambah Siswa");
        btnTambahSiswa.setIconTextGap(8);
        btnTambahSiswa.setMargin(new java.awt.Insets(0, 8, 0, 8));
        btnTambahSiswa.setMaximumSize(new java.awt.Dimension(130, 40));
        btnTambahSiswa.setMinimumSize(new java.awt.Dimension(130, 40));
        btnTambahSiswa.setPreferredSize(new java.awt.Dimension(147, 40));
        btnTambahSiswa.addActionListener(this::btnTambahSiswaActionPerformed);

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblHeader1, javax.swing.GroupLayout.DEFAULT_SIZE, 817, Short.MAX_VALUE)
                    .addComponent(lblHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnTambahSiswa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(btnTambahSiswa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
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

        lblInfoJumlahSiswa.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        lblInfoJumlahSiswa.setForeground(new java.awt.Color(22, 32, 27));
        lblInfoJumlahSiswa.setText("Daftar Siswa (41)");
        jPanel2.add(lblInfoJumlahSiswa, java.awt.BorderLayout.LINE_START);

        jPanel8.setOpaque(false);
        jPanel8.setPreferredSize(new java.awt.Dimension(408, 38));
        jPanel8.setLayout(new java.awt.BorderLayout(8, 8));

        cSiswa.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        cSiswa.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua Siswa", "Semua Kelas", "Semua Kelas", "Semua Kelas" }));
        cSiswa.setPreferredSize(new java.awt.Dimension(154, 22));
        cSiswa.addActionListener(this::cSiswaActionPerformed);
        jPanel8.add(cSiswa, java.awt.BorderLayout.LINE_START);

        jPanel9.setBackground(new java.awt.Color(246, 247, 245));
        jPanel9.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 16));
        jPanel9.setPreferredSize(new java.awt.Dimension(256, 32));
        jPanel9.setLayout(new java.awt.BorderLayout());

        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/IconSearchbaru.png"))); // NOI18N
        jLabel3.setPreferredSize(new java.awt.Dimension(36, 16));
        jPanel9.add(jLabel3, java.awt.BorderLayout.LINE_START);

        tCariSiswa.setBackground(new java.awt.Color(246, 247, 245));
        tCariSiswa.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tCariSiswa.setForeground(new java.awt.Color(102, 112, 107));
        tCariSiswa.setHorizontalAlignment(javax.swing.JTextField.LEFT);
        tCariSiswa.setMargin(new java.awt.Insets(0, 0, 0, 0));
        tCariSiswa.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                tCariSiswaKeyReleased(evt);
            }
        });
        jPanel9.add(tCariSiswa, java.awt.BorderLayout.CENTER);

        jPanel8.add(jPanel9, java.awt.BorderLayout.CENTER);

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

        lblInfo.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        lblInfo.setForeground(new java.awt.Color(102, 112, 107));
        lblInfo.setText("Pilih baris pada tabel untuk mengaktifkan aksi.");
        lblInfo.setPreferredSize(new java.awt.Dimension(500, 19));
        jPanel7.add(lblInfo, java.awt.BorderLayout.LINE_START);

        jPanel10.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 4, 0));
        jPanel10.setOpaque(false);
        jPanel10.setPreferredSize(new java.awt.Dimension(196, 39));

        btnHapusSiswa.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnHapusSiswa.setForeground(new java.awt.Color(231, 0, 11));
        btnHapusSiswa.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/Vectorbaru.png"))); // NOI18N
        btnHapusSiswa.setText("Hapus");
        btnHapusSiswa.setIconTextGap(8);
        btnHapusSiswa.setMargin(new java.awt.Insets(0, 0, 0, 0));
        btnHapusSiswa.addActionListener(this::btnHapusSiswaActionPerformed);

        btnEditSiswa.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnEditSiswa.setForeground(new java.awt.Color(13, 59, 38));
        btnEditSiswa.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/imagedhea_IconEdit.png"))); // NOI18N
        btnEditSiswa.setText("Edit");
        btnEditSiswa.setIconTextGap(8);
        btnEditSiswa.setMargin(new java.awt.Insets(0, 0, 0, 0));
        btnEditSiswa.addActionListener(this::btnEditSiswaActionPerformed);

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addComponent(btnEditSiswa, javax.swing.GroupLayout.DEFAULT_SIZE, 87, Short.MAX_VALUE)
                .addGap(8, 8, 8)
                .addComponent(btnHapusSiswa, javax.swing.GroupLayout.DEFAULT_SIZE, 101, Short.MAX_VALUE))
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel10Layout.createSequentialGroup()
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnHapusSiswa, javax.swing.GroupLayout.DEFAULT_SIZE, 35, Short.MAX_VALUE)
                    .addComponent(btnEditSiswa, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(0, 0, 0))
        );

        jPanel7.add(jPanel10, java.awt.BorderLayout.LINE_END);

        jPanel3.add(jPanel7, java.awt.BorderLayout.PAGE_START);

        jPanel11.setBackground(new java.awt.Color(255, 255, 255));
        jPanel11.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 0, 0, 0));
        jPanel11.setOpaque(false);
        jPanel11.setLayout(new java.awt.BorderLayout());

        jScrollPane1.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 12)); // NOI18N

        tblSiswa.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tblSiswa.setForeground(new java.awt.Color(22, 32, 27));
        tblSiswa.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {"202557201002", "Achmad Risyad", "L", "7A", "Nganjuk", "Bpk Risyad"},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "NIM", "Nama Siswa", "L/P", "Kelas", "Alamat", "Nama Wali"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblSiswa.setFocusable(false);
        tblSiswa.setGridColor(new java.awt.Color(236, 237, 235));
        tblSiswa.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblSiswa.setShowGrid(false);
        tblSiswa.setShowHorizontalLines(true);
        tblSiswa.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblSiswaMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblSiswa);

        jPanel11.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        jPanel3.add(jPanel11, java.awt.BorderLayout.CENTER);

        jPanel1.add(jPanel3, java.awt.BorderLayout.CENTER);

        add(jPanel1, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void btnTambahSiswaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahSiswaActionPerformed
        java.awt.Frame parentFrame = (java.awt.Frame) javax.swing.SwingUtilities.getWindowAncestor(this);
        views.dialog.ModalFormSiswa dialog = new views.dialog.ModalFormSiswa(parentFrame, true);
        dialog.setJudul("Tambah Data Siswa");
        dialog.setVisible(true);

        if (dialog.getReturnStatus() != views.dialog.ModalFormSiswa.RET_OK) {
            return;
        }

        String nis = dialog.getNis();
        String nama = dialog.getNamaLengkap();
        String jenisKelamin = dialog.getJenisKelamin();
        String idKelas = dialog.getIdKelas();
        String namaWali = dialog.getNamaWali();
        String alamat = dialog.getAlamat();
        
        if (nis.isEmpty() || nama.isEmpty() || jenisKelamin == null || idKelas == null) {
            views.dialog.info.ModalWarning.showWarning(this, "Validasi", "NIS, nama, jenis kelamin, dan kelas wajib diisi.");
            return;
        }

        // Set namaWali dan alamat jadi null jika kosong
        if (namaWali.isEmpty()) {
            namaWali = null;
        }
        if (alamat.isEmpty()) {
            alamat = null;
        }

        modelSiswa baru = new modelSiswa(
                UUID.randomUUID().toString(),
                nis,
                nama,
                jenisKelamin,
                namaWali,
                alamat,
                "Aktif",
                null,
                idKelas,
                null
        );

        if (!baru.tambah()) {
            views.dialog.info.ModalGagal.showGagal(this, "Gagal",
                    "Siswa gagal ditambahkan. Periksa NIS, pendaftar, kelas, dan semester aktif.");
            return;
        }

        views.dialog.info.ModalInformasi.showMessage(this, "Sukses", "Data siswa berhasil ditambahkan\nNIS: " + nis);
        reset();
        refreshData();
    }//GEN-LAST:event_btnTambahSiswaActionPerformed

    private void cSiswaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cSiswaActionPerformed
        if (memuatFilter) {
            return;
        }
        tCariSiswa.setText("");
        timerPencarian.stop();
        loadTable();
    }//GEN-LAST:event_cSiswaActionPerformed

    private void tblSiswaMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblSiswaMouseClicked
        int baris = tblSiswa.getSelectedRow();
        if (baris < 0) {
            return;
        }

        int barisModel = tblSiswa.convertRowIndexToModel(baris);
        javax.swing.table.TableModel model = tblSiswa.getModel();
        String id = nilaiTabel(model, barisModel, 0);
        String nis = nilaiTabel(model, barisModel, 1);
        String nama = nilaiTabel(model, barisModel, 2);
        String jenisKelamin = nilaiTabel(model, barisModel, 3);
        String namaKelas = nilaiTabel(model, barisModel, 4);
        String alamat = nilaiTabel(model, barisModel, 5);
        String namaWali = nilaiTabel(model, barisModel, 6);

        tIdSiswa.setText(id);
        tNis.setText(nis);
        tNamaSiswa.setText(nama);
        tJk.setText(jenisKelamin);
        tKelas.setText(namaKelas);
        tAlamat.setText(alamat);
        tNamaWali.setText(namaWali);
        
        lblInfo.setText("Terpilih: " + nama);
        buttonAktif(true);
    }//GEN-LAST:event_tblSiswaMouseClicked

    private String nilaiTabel(javax.swing.table.TableModel model, int baris, int kolom) {
        Object nilai = model.getValueAt(baris, kolom);
        return nilai == null ? "" : nilai.toString();
    }

    private void btnEditSiswaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditSiswaActionPerformed
        if (tIdSiswa.getText().isEmpty()) {
            views.dialog.info.ModalWarning.showWarning(this, "Peringatan", "Pilih siswa terlebih dahulu dari tabel.");
            return;
        }

        java.awt.Frame parentFrame = (java.awt.Frame) javax.swing.SwingUtilities.getWindowAncestor(this);
        
        modelSiswa lama = daftarSiswa.get(tblSiswa.convertRowIndexToModel(tblSiswa.getSelectedRow()));
        
        views.dialog.ModalFormSiswa dialog = new views.dialog.ModalFormSiswa(parentFrame, true);
        dialog.setJudul("Edit Data Siswa");
        dialog.setNis(tNis.getText());
        dialog.setNamaLengkap(tNamaSiswa.getText());
        dialog.setJenisKelamin(tJk.getText());
        dialog.setNamaWali(tNamaWali.getText());
        dialog.setAlamat(tAlamat.getText());
        dialog.setIdKelas(lama.getKelas());
        dialog.setVisible(true);

        if (dialog.getReturnStatus() != views.dialog.ModalFormSiswa.RET_OK) {
            return;
        }

        String nis = dialog.getNis();
        String nama = dialog.getNamaLengkap();
        String jenisKelamin = dialog.getJenisKelamin();
        String idKelas = dialog.getIdKelas();
        
        if (nis.isEmpty() || nama.isEmpty() || jenisKelamin == null || idKelas == null) {
            views.dialog.info.ModalWarning.showWarning(this, "Validasi", "NIS, nama, jenis kelamin, dan kelas wajib diisi.");
            return;
        }

        String namaWali = dialog.getNamaWali();
        String alamat = dialog.getAlamat();
        
        // Set namaWali dan alamat jadi null jika kosong
        if (namaWali.isEmpty()) {
            namaWali = null;
        }
        if (alamat.isEmpty()) {
            alamat = null;
        }
        
        modelSiswa ubah = new modelSiswa(
                tIdSiswa.getText(),
                nis,
                nama,
                jenisKelamin,
                namaWali,
                alamat,
                lama.getStatusSiswa(),
                lama.getIdPendaftar(),
                idKelas,
                null
        );

        if (!ubah.ubah()) {
            views.dialog.info.ModalGagal.showGagal(this, "Gagal",
                    "Data siswa gagal diperbarui. Periksa NIS, kelas, dan data absensi semester aktif.");
            return;
        }

        views.dialog.info.ModalInformasi.showMessage(this, "Sukses", "Data siswa berhasil diperbarui\nNIS: " + nis);
        reset();
        refreshData();
    }//GEN-LAST:event_btnEditSiswaActionPerformed

    private void btnHapusSiswaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusSiswaActionPerformed
        if (tIdSiswa.getText().isEmpty()) {
            views.dialog.info.ModalWarning.showWarning(this, "Peringatan", "Pilih siswa terlebih dahulu dari tabel.");
            return;
        }

        boolean konfirmasi = views.dialog.info.ModalDeletee.showConfirmation(
                this,
                "Konfirmasi Nonaktifkan Siswa",
                "Nonaktifkan siswa " + tNamaSiswa.getText() + " (NIS: " + tNis.getText()
                + ")? Riwayat kelas dan absensinya tetap disimpan.");
        
        if (!konfirmasi) {
            return;
        }

        modelSiswa siswaHapus = new modelSiswa(
                tIdSiswa.getText(),
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null);
        
        if (!siswaHapus.nonaktifkan()) {
            views.dialog.info.ModalGagal.showGagal(this, "Gagal", "Siswa gagal dinonaktifkan. Silakan coba lagi.");
            return;
        }

        views.dialog.info.ModalInformasi.showMessage(this, "Sukses",
                "Siswa berhasil dinonaktifkan. Riwayat kelas dan absensinya tetap disimpan.");
        reset();
        loadTable();
    }//GEN-LAST:event_btnHapusSiswaActionPerformed

    private void tCariSiswaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tCariSiswaKeyReleased
        if (!memuatFilter) {
            timerPencarian.restart();
        }
    }//GEN-LAST:event_tCariSiswaKeyReleased


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnEditSiswa;
    private javax.swing.JButton btnHapusSiswa;
    private javax.swing.JButton btnTambahSiswa;
    private javax.swing.JComboBox<String> cSiswa;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblHeader;
    private javax.swing.JLabel lblHeader1;
    private javax.swing.JLabel lblInfo;
    private javax.swing.JLabel lblInfoJumlahSiswa;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JLabel tAlamat;
    private javax.swing.JTextField tCariSiswa;
    private javax.swing.JLabel tIdSiswa;
    private javax.swing.JLabel tJk;
    private javax.swing.JLabel tKelas;
    private javax.swing.JLabel tNamaSiswa;
    private javax.swing.JLabel tNamaWali;
    private javax.swing.JLabel tNis;
    private javax.swing.JTable tblSiswa;
    // End of variables declaration//GEN-END:variables
}
