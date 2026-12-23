/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package views.ppdb;

import java.util.ArrayList;
import java.util.List;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.DefaultListSelectionModel;
import javax.swing.table.DefaultTableModel;
import models.modelKelas;
import models.modelPendaftar;
import models.modelSiswa;
import views.util.StyleTabel;
import views.util.UiStyles;
import views.util.PanelRefreshable;

/**
 *
 * @author Al
 */
public class PenempatanKelaspanel extends javax.swing.JPanel implements PanelRefreshable {

    private List<modelPendaftar> daftarPendaftar = new ArrayList<>();
    private List<modelKelas> daftarKelas = new ArrayList<>();
    private SwingWorker<List<modelKelas>, Void> pemuatKelas;
    private SwingWorker<List<modelPendaftar>, Void> pemuatPendaftar;
    private boolean kelasTertunda;
    private boolean pendaftarTertunda;
    private boolean memuatFilter;
    private final Timer timerPencarian = new Timer(250, event -> loadTable());

    /**
     * Creates new form PenempatanKelaspanel
     */
    public PenempatanKelaspanel() {
        initComponents();
        UiStyles.setSvgIcon(btnTempatkan,  "IconCheckNonaktif.svg","IconCheck.svg");
        
        // atur icon dan style ui komponen
        UiStyles.setSvgIcon(jLabel3, "search.svg");
        StyleTabel.pasang(jPanel11, tblSiswaBaru, 120, 145, 240, 75, 180, 100);
        UiStyles.setComboBoxStyle(cKelastujuan);
        UiStyles.setSecondaryButton(btnPilihSemua);
        UiStyles.setPrimaryButton(btnTempatkan);
        UiStyles.setRoundedPanel(jPanel3, 0, 0, 0, 0, 32, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel7, 8, 16, 8, 16, 32, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel14, 8, 0, 8, 16, 32, "#ECEDEB", 1f);
        UiStyles.setSearchField(tCariSiswaBaru, "Cari nama siswa baru…");

        // izinkan pilih banyak baris sekaligus
        tblSiswaBaru.setSelectionMode(DefaultListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        
        timerPencarian.setRepeats(false);
        refreshData();
        buttonAktif();
    }

    @Override
    public void refreshData() {
        loadKelas();
        loadTable();
    }

    void loadKelas() {
        if (pemuatKelas != null && !pemuatKelas.isDone()) {
            kelasTertunda = true;
            return;
        }
        kelasTertunda = false;
        SwingWorker<List<modelKelas>, Void> worker = new SwingWorker<List<modelKelas>, Void>() {
            @Override
            protected List<modelKelas> doInBackground() {
                return new modelKelas().tampilSemua();
            }

            @Override
            protected void done() {
                if (this != pemuatKelas) {
                    return;
                }
                try {
                    List<modelKelas> kelasTersedia = get();
                    daftarKelas = kelasTersedia;
                    Object pilihan = cKelastujuan.getSelectedItem();
                    memuatFilter = true;
                    try {
                        cKelastujuan.removeAllItems();
                        cKelastujuan.addItem("-");
                        for (modelKelas kelas : kelasTersedia) {
                            if ("VII".equals(kelas.getTingkat())) {
                                cKelastujuan.addItem(kelas.getNamaKelas());
                            }
                        }
                        cKelastujuan.setSelectedItem(pilihan);
                        if (cKelastujuan.getSelectedIndex() < 0) {
                            cKelastujuan.setSelectedIndex(0);
                        }
                    } finally {
                        memuatFilter = false;
                    }
                } catch (Exception ex) {
                    views.dialog.info.ModalGagal.showGagal(PenempatanKelaspanel.this,
                            "Gagal", "Data kelas gagal dimuat.");
                }
                if (kelasTertunda) {
                    loadKelas();
                }
            }
        };
        pemuatKelas = worker;
        views.util.PanelStartupTracker.lacak(worker);
        worker.execute();
    }
    
    void loadTable() {
        if (pemuatPendaftar != null && !pemuatPendaftar.isDone()) {
            pendaftarTertunda = true;
            return;
        }
        pendaftarTertunda = false;
        String kataKunci = tCariSiswaBaru.getText().trim().toLowerCase();
        String pencarian = kataKunci;
        SwingWorker<List<modelPendaftar>, Void> worker = new SwingWorker<List<modelPendaftar>, Void>() {
            @Override
            protected List<modelPendaftar> doInBackground() {
                List<modelPendaftar> semuaPendaftar = new modelPendaftar().tampilDiterimaBelumDitempatkan();
                if (pencarian.isEmpty()) {
                    return semuaPendaftar;
                }
                List<modelPendaftar> hasil = new ArrayList<>();
                for (modelPendaftar pendaftar : semuaPendaftar) {
                    String nama = "";
                    if (pendaftar.getNamaLengkap() != null) {
                        nama = pendaftar.getNamaLengkap().toLowerCase();
                    }
                    String nisn = "";
                    if (pendaftar.getNisn() != null) {
                        nisn = pendaftar.getNisn().toLowerCase();
                    }
                    if (nama.contains(pencarian) || nisn.contains(pencarian)) {
                        hasil.add(pendaftar);
                    }
                }
                return hasil;
            }

            @Override
            protected void done() {
                if (this != pemuatPendaftar) {
                    return;
                }
                try {
                    tampilkanPendaftar(get());
                } catch (Exception ex) {
                    views.dialog.info.ModalGagal.showGagal(PenempatanKelaspanel.this,
                            "Gagal", "Data pendaftar gagal dimuat.");
                }
                if (pendaftarTertunda) {
                    loadTable();
                }
            }
        };
        pemuatPendaftar = worker;
        views.util.PanelStartupTracker.lacak(worker);
        worker.execute();
    }

    private void tampilkanPendaftar(List<modelPendaftar> hasil) {
        daftarPendaftar = hasil;

        // buat model tabel baru
        DefaultTableModel tabel = new DefaultTableModel();
        tabel.addColumn("Id Pendaftar");
        tabel.addColumn("NISN");
        tabel.addColumn("Nama Siswa");
        tabel.addColumn("L/P");
        tabel.addColumn("Asal Sekolah");
        tabel.addColumn("Status");

        // isi tabel dengan data pendaftar
        for (int i = 0; i < daftarPendaftar.size(); i++) {
            String idPendaftar = daftarPendaftar.get(i).getIdPendaftar();
            String nisn = daftarPendaftar.get(i).getNisn();
            String namaLengkap = daftarPendaftar.get(i).getNamaLengkap();
            String jenisKelamin = daftarPendaftar.get(i).getJenisKelamin();
            String namaSekolah = daftarPendaftar.get(i).getNamaSekolah();
            String status = daftarPendaftar.get(i).getStatus();
            
            Object[] baris = {idPendaftar, nisn, namaLengkap, jenisKelamin, namaSekolah, status};
            tabel.addRow(baris);
        }

        // set model tabel dan hapus kolom id
        tblSiswaBaru.setModel(tabel);
        tblSiswaBaru.removeColumn(tblSiswaBaru.getColumnModel().getColumn(0));
        tblSiswaBaru.setSelectionMode(DefaultListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        StyleTabel.lebar(tblSiswaBaru, 130, 130, 230, 80, 220, 120);
        
        // update label info jumlah pendaftar
        lblInfoJumlah.setText("Siswa diterima belum ditempatkan (" + daftarPendaftar.size() + ")");
        tblSiswaBaru.clearSelection();
        lblInfoTbl.setText("Pilih baris pada tabel untuk mengaktifkan aksi.");
        buttonAktif();
    }

    private modelKelas ambilKelasTujuan() {
        // validasi index combo box
        if (cKelastujuan.getSelectedIndex() <= 0) {
            return null;
        }

        // cari objek kelas berdasarkan nama kelas terpilih
        String namaKelas = cKelastujuan.getSelectedItem().toString();
        for (modelKelas kelas : daftarKelas) {
            if (kelas.getNamaKelas().equals(namaKelas)) {
                return kelas;
            }
        }
        return null;
    }

    void buttonAktif() {
        modelKelas kelasTujuan = ambilKelasTujuan();
        int jumlahDipilih = tblSiswaBaru.getSelectedRowCount();
        
        // update text tombol sesuai kondisi
        if (kelasTujuan == null) {
            btnTempatkan.setText("Tempatkan ke Kelas");
        } else {
            btnTempatkan.setText("Tempatkan ke " + kelasTujuan.getNamaKelas());
        }
        
        // update label info jumlah pendaftar dipilih
        if (jumlahDipilih == 0) {
            lblInfoTbl.setText("Pilih baris pada tabel untuk mengaktifkan aksi.");
        } else {
            lblInfoTbl.setText(jumlahDipilih + " siswa dipilih.");
        }
        
        // update info kelas tujuan
        if (kelasTujuan != null) {
            String ruang = kelasTujuan.getRuang();
            if (ruang == null) {
                ruang = "-";
            }
            String namaWali = kelasTujuan.getNamaWali();
            if (namaWali == null) {
                namaWali = "-";
            }
            lblInfoKelas.setText(ruang + " · " + namaWali + " · " + kelasTujuan.getJumlahSiswa() + " siswa");
        } else {
            lblInfoKelas.setText("Pilih kelas tujuan");
        }
        
        // aktifkan tombol hanya jika semua valid
        btnTempatkan.setEnabled(jumlahDipilih > 0 && kelasTujuan != null);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        tIdpendaftar = new javax.swing.JLabel();
        tNoDaftar = new javax.swing.JLabel();
        tNisn = new javax.swing.JLabel();
        tNamaSiswa = new javax.swing.JLabel();
        tJk = new javax.swing.JLabel();
        tAsalSekolah = new javax.swing.JLabel();
        tStatus = new javax.swing.JLabel();
        pnlHeader = new javax.swing.JPanel();
        lblHeader = new javax.swing.JLabel();
        lblHeader1 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        cKelastujuan = new javax.swing.JComboBox<>();
        lblInfoKelas = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jPanel8 = new javax.swing.JPanel();
        lblInfoJumlah = new javax.swing.JLabel();
        jPanel9 = new javax.swing.JPanel();
        btnPilihSemua = new javax.swing.JButton();
        jPanel14 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        tCariSiswaBaru = new javax.swing.JTextField();
        jPanel15 = new javax.swing.JPanel();
        jPanel7 = new javax.swing.JPanel();
        lblInfoTbl = new javax.swing.JLabel();
        jPanel10 = new javax.swing.JPanel();
        btnTempatkan = new javax.swing.JButton();
        jPanel11 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblSiswaBaru = new javax.swing.JTable();

        tIdpendaftar.setText("jLabel1");

        tNoDaftar.setText("jLabel1");

        tNisn.setText("jLabel1");

        tNamaSiswa.setText("jLabel1");

        tJk.setText("jLabel1");

        tAsalSekolah.setText("jLabel1");

        tStatus.setText("jLabel1");

        setLayout(new java.awt.BorderLayout());

        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 16, 0));
        pnlHeader.setMinimumSize(new java.awt.Dimension(958, 69));
        pnlHeader.setOpaque(false);

        lblHeader.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 20)); // NOI18N
        lblHeader.setForeground(new java.awt.Color(22, 32, 27));
        lblHeader.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHeader.setText("Penempatan Siswa Baru ke Kelas 7");
        lblHeader.setMaximumSize(new java.awt.Dimension(627, 25));
        lblHeader.setMinimumSize(new java.awt.Dimension(627, 25));
        lblHeader.setPreferredSize(new java.awt.Dimension(627, 25));

        lblHeader1.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        lblHeader1.setForeground(new java.awt.Color(102, 112, 107));
        lblHeader1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHeader1.setText("Atur pembagian siswa baru yang diterima ke kelas 7");
        lblHeader1.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 0, 0));
        lblHeader1.setMaximumSize(new java.awt.Dimension(627, 28));
        lblHeader1.setMinimumSize(new java.awt.Dimension(627, 28));
        lblHeader1.setPreferredSize(new java.awt.Dimension(627, 28));

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblHeader1, javax.swing.GroupLayout.DEFAULT_SIZE, 828, Short.MAX_VALUE)
                    .addComponent(lblHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(130, 130, 130))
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

        jPanel1.setLayout(new java.awt.BorderLayout());

        jPanel2.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 16, 0));
        jPanel2.setPreferredSize(new java.awt.Dimension(957, 88));
        jPanel2.setLayout(new java.awt.BorderLayout(8, 8));

        jLabel7.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 14)); // NOI18N
        jLabel7.setText("Kelas tujuan");
        jLabel7.setPreferredSize(new java.awt.Dimension(37, 24));
        jPanel2.add(jLabel7, java.awt.BorderLayout.PAGE_START);

        jPanel4.setOpaque(false);
        jPanel4.setLayout(new java.awt.BorderLayout(16, 16));

        cKelastujuan.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        cKelastujuan.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cKelastujuan.setPreferredSize(new java.awt.Dimension(400, 22));
        cKelastujuan.addActionListener(this::cKelastujuanActionPerformed);
        jPanel4.add(cKelastujuan, java.awt.BorderLayout.LINE_START);

        lblInfoKelas.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        lblInfoKelas.setForeground(new java.awt.Color(102, 112, 107));
        lblInfoKelas.setText("R.101 · Nur Hidayati, S.Pd · 7 siswa");
        jPanel4.add(lblInfoKelas, java.awt.BorderLayout.CENTER);

        jPanel2.add(jPanel4, java.awt.BorderLayout.CENTER);

        jPanel1.add(jPanel2, java.awt.BorderLayout.PAGE_START);

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setLayout(new java.awt.BorderLayout());

        jPanel8.setBackground(new java.awt.Color(255, 255, 255));
        jPanel8.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 0, 24));
        jPanel8.setOpaque(false);
        jPanel8.setPreferredSize(new java.awt.Dimension(954, 56));
        jPanel8.setLayout(new java.awt.BorderLayout());

        lblInfoJumlah.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        lblInfoJumlah.setForeground(new java.awt.Color(22, 32, 27));
        lblInfoJumlah.setText("Siswa tersedia (2)");
        jPanel8.add(lblInfoJumlah, java.awt.BorderLayout.LINE_START);

        jPanel9.setOpaque(false);
        jPanel9.setPreferredSize(new java.awt.Dimension(408, 38));
        jPanel9.setLayout(new java.awt.BorderLayout(8, 8));

        btnPilihSemua.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnPilihSemua.setText("Pilih Semua");
        btnPilihSemua.setPreferredSize(new java.awt.Dimension(120, 23));
        btnPilihSemua.addActionListener(this::btnPilihSemuaActionPerformed);
        jPanel9.add(btnPilihSemua, java.awt.BorderLayout.LINE_END);

        jPanel14.setBackground(new java.awt.Color(246, 247, 245));
        jPanel14.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 16));
        jPanel14.setPreferredSize(new java.awt.Dimension(256, 32));
        jPanel14.setLayout(new java.awt.BorderLayout());

        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/IconSearchbaru.png"))); // NOI18N
        jLabel3.setPreferredSize(new java.awt.Dimension(36, 16));
        jPanel14.add(jLabel3, java.awt.BorderLayout.LINE_START);

        tCariSiswaBaru.setBackground(new java.awt.Color(246, 247, 245));
        tCariSiswaBaru.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tCariSiswaBaru.setForeground(new java.awt.Color(102, 112, 107));
        tCariSiswaBaru.setHorizontalAlignment(javax.swing.JTextField.LEFT);
        tCariSiswaBaru.setMargin(new java.awt.Insets(0, 0, 0, 0));
        tCariSiswaBaru.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                tCariSiswaBaruKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                tCariSiswaBaruKeyTyped(evt);
            }
        });
        jPanel14.add(tCariSiswaBaru, java.awt.BorderLayout.CENTER);

        jPanel9.add(jPanel14, java.awt.BorderLayout.CENTER);

        jPanel8.add(jPanel9, java.awt.BorderLayout.LINE_END);

        jPanel3.add(jPanel8, java.awt.BorderLayout.PAGE_START);

        jPanel15.setBackground(new java.awt.Color(255, 255, 255));
        jPanel15.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 24, 24));
        jPanel15.setOpaque(false);
        jPanel15.setPreferredSize(new java.awt.Dimension(906, 74));
        jPanel15.setLayout(new java.awt.BorderLayout());

        jPanel7.setBackground(new java.awt.Color(248, 250, 252));
        jPanel7.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 16, 8, 16));
        jPanel7.setPreferredSize(new java.awt.Dimension(907, 59));
        jPanel7.setLayout(new java.awt.BorderLayout());

        lblInfoTbl.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        lblInfoTbl.setForeground(new java.awt.Color(102, 112, 107));
        lblInfoTbl.setText("Pilih baris pada tabel untuk mengaktifkan aksi.");
        lblInfoTbl.setPreferredSize(new java.awt.Dimension(500, 19));
        jPanel7.add(lblInfoTbl, java.awt.BorderLayout.LINE_START);

        jPanel10.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 4, 0));
        jPanel10.setOpaque(false);
        jPanel10.setPreferredSize(new java.awt.Dimension(211, 39));
        jPanel10.setLayout(new java.awt.CardLayout());

        btnTempatkan.setBackground(new java.awt.Color(20, 77, 50));
        btnTempatkan.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnTempatkan.setForeground(new java.awt.Color(255, 255, 255));
        btnTempatkan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/IconCheckPutih.png"))); // NOI18N
        btnTempatkan.setText("Tempatkan ke Kelas 7A");
        btnTempatkan.setIconTextGap(8);
        btnTempatkan.setMargin(new java.awt.Insets(0, 0, 0, 0));
        btnTempatkan.setPreferredSize(new java.awt.Dimension(211, 21));
        btnTempatkan.addActionListener(this::btnTempatkanActionPerformed);
        jPanel10.add(btnTempatkan, "card2");

        jPanel7.add(jPanel10, java.awt.BorderLayout.LINE_END);

        jPanel15.add(jPanel7, java.awt.BorderLayout.PAGE_START);

        jPanel11.setBackground(new java.awt.Color(255, 255, 255));
        jPanel11.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 0, 0, 0));
        jPanel11.setOpaque(false);
        jPanel11.setLayout(new java.awt.BorderLayout());

        jScrollPane1.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 12)); // NOI18N

        tblSiswaBaru.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tblSiswaBaru.setForeground(new java.awt.Color(22, 32, 27));
        tblSiswaBaru.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {"202557201002", "Achmad Risyad", "L", "7A", "Nganjuk"},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "No. Daftar", "Nama Siswa", "L/P", "Asal Sekolah", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblSiswaBaru.setFocusable(false);
        tblSiswaBaru.setGridColor(new java.awt.Color(236, 237, 235));
        tblSiswaBaru.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblSiswaBaru.setShowGrid(false);
        tblSiswaBaru.setShowHorizontalLines(true);
        tblSiswaBaru.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblSiswaBaruMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblSiswaBaru);

        jPanel11.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        jPanel15.add(jPanel11, java.awt.BorderLayout.CENTER);

        jPanel3.add(jPanel15, java.awt.BorderLayout.CENTER);

        jPanel1.add(jPanel3, java.awt.BorderLayout.CENTER);

        add(jPanel1, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void btnTempatkanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTempatkanActionPerformed
        // ambil kelas tujuan
        modelKelas kelasTujuan = ambilKelasTujuan();
        
        int[] barisDipilih = tblSiswaBaru.getSelectedRows();

        // validasi kelas tujuan dan pendaftar dipilih
        if (kelasTujuan == null || barisDipilih.length == 0) {
            views.dialog.info.ModalWarning.showWarning(this, "Validasi", "Pilih kelas tujuan dan siswa terlebih dahulu.");
            return;
        }

        // kumpulkan id pendaftar yang dipilih
        List<String> daftarIdPendaftar = new ArrayList<>();
        for (int i = 0; i < barisDipilih.length; i++) {
            int barisModel = tblSiswaBaru.convertRowIndexToModel(barisDipilih[i]);
            String idPendaftar = tblSiswaBaru.getModel().getValueAt(barisModel, 0).toString();
            daftarIdPendaftar.add(idPendaftar);
        }

        // siapkan pesan konfirmasi
        String judulKonfirmasi = "Konfirmasi Penempatan";
        String isiKonfirmasi = "Tempatkan " + daftarIdPendaftar.size() + " siswa ke " + kelasTujuan.getNamaKelas() + "?";

        // tampilkan dialog konfirmasi
        boolean konfirmasi = views.dialog.info.ModalKonfirmasii.showConfirmation(this, judulKonfirmasi, isiKonfirmasi, "");
        if (!konfirmasi) {
            return;
        }

        // proses penempatan siswa
        int berhasil = 0;
        for (int i = 0; i < daftarIdPendaftar.size(); i++) {
            String idPendaftar = daftarIdPendaftar.get(i);
            modelPendaftar pendaftar = null;
            
            for (int j = 0; j < daftarPendaftar.size(); j++) {
                if (daftarPendaftar.get(j).getIdPendaftar().equals(idPendaftar)) {
                    pendaftar = daftarPendaftar.get(j);
                    break;
                }
            }
            
            if (pendaftar == null) {
                continue;
            }

            // buat data siswa baru dari pendaftar
            modelSiswa siswa = new modelSiswa();
            siswa.setIdSiswa();
            siswa.setNis(pendaftar.getNisn());
            siswa.setNamaLengkap(pendaftar.getNamaLengkap());
            siswa.setJenisKelamin(pendaftar.getJenisKelamin());
            siswa.setNamaWali(pendaftar.getNamaIbu());
            siswa.setAlamat(pendaftar.getAlamat());
            siswa.setStatusSiswa("Aktif");
            siswa.setIdPendaftar(pendaftar.getIdPendaftar());
            siswa.setKelas(kelasTujuan.getIdKelas());
            
            if (siswa.tambah()) {
                berhasil++;
            }
        }

        // tampilkan pesan error jika gagal
        if (berhasil == 0) {
            views.dialog.info.ModalGagal.showGagal(this, "Gagal", "Tidak ada siswa yang berhasil ditempatkan.");
            return;
        }

        // tampilkan pesan sukses
        views.dialog.info.ModalInformasi.showMessage(this, "Sukses", berhasil + " siswa berhasil ditempatkan ke " + kelasTujuan.getNamaKelas() + ".");
        
        loadKelas();
        loadTable();
    }//GEN-LAST:event_btnTempatkanActionPerformed

    private void btnPilihSemuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPilihSemuaActionPerformed
        // ambil jumlah baris di tabel
        int jumlahBaris = tblSiswaBaru.getRowCount();
        // pilih semua baris jika tabel tidak kosong
        if (jumlahBaris > 0) {
            tblSiswaBaru.setRowSelectionInterval(0, jumlahBaris - 1);
        }
    }//GEN-LAST:event_btnPilihSemuaActionPerformed

    private void tCariSiswaBaruKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tCariSiswaBaruKeyTyped
        // event tidak digunakan
    }//GEN-LAST:event_tCariSiswaBaruKeyTyped

    private void tCariSiswaBaruKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tCariSiswaBaruKeyReleased
        // muat ulang tabel dengan hasil filter pencarian
        timerPencarian.restart();
    }//GEN-LAST:event_tCariSiswaBaruKeyReleased

    private void cKelastujuanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cKelastujuanActionPerformed
        // update status tombol saat kelas tujuan berubah
        if (!memuatFilter) {
            buttonAktif();
        }
    }//GEN-LAST:event_cKelastujuanActionPerformed

    private void tblSiswaBaruMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblSiswaBaruMouseClicked
        // update status tombol saat baris dipilih
        buttonAktif();
    }//GEN-LAST:event_tblSiswaBaruMouseClicked


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnPilihSemua;
    private javax.swing.JButton btnTempatkan;
    private javax.swing.JComboBox<String> cKelastujuan;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel14;
    private javax.swing.JPanel jPanel15;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblHeader;
    private javax.swing.JLabel lblHeader1;
    private javax.swing.JLabel lblInfoJumlah;
    private javax.swing.JLabel lblInfoKelas;
    private javax.swing.JLabel lblInfoTbl;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JLabel tAsalSekolah;
    private javax.swing.JTextField tCariSiswaBaru;
    private javax.swing.JLabel tIdpendaftar;
    private javax.swing.JLabel tJk;
    private javax.swing.JLabel tNamaSiswa;
    private javax.swing.JLabel tNisn;
    private javax.swing.JLabel tNoDaftar;
    private javax.swing.JLabel tStatus;
    private javax.swing.JTable tblSiswaBaru;
    // End of variables declaration//GEN-END:variables
}
