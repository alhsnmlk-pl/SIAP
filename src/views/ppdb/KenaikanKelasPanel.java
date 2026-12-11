/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package views.ppdb;

import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultListSelectionModel;
import javax.swing.table.DefaultTableModel;
import models.modelKelas;
import models.modelSiswa;
import views.util.UiStyles;

/**
 *
 * @author Al
 */
public class KenaikanKelasPanel extends javax.swing.JPanel {

    private final List<modelKelas> daftarKelas = new ArrayList<>();
    private final List<modelKelas> daftarKelasTujuan = new ArrayList<>();
    private List<modelSiswa> daftarSiswa = new ArrayList<>();
    private boolean memuatKelas;

    /**
     * Creates new form PenempatanKelaspanel
     */
    public KenaikanKelasPanel() {
        initComponents();
        UiStyles.setSvgIcon(jLabel3, "search.svg");
        UiStyles.setRoundedPanel(jPanel3, 0, 0, 0, 0, 32, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel7, 8, 16, 8, 16, 32, "#ECEDEB", 1f);
        UiStyles.setSecondaryButton(btnPilihSemua);
        UiStyles.setPrimaryButton(btnNaikkanKeKelas);
        UiStyles.setComboBoxStyle(cKelasAsal);
        UiStyles.setComboBoxStyle(cKelasTujuan);
        UiStyles.setRoundedPanel(jPanel14, 8, 0, 8, 16, 32, "#ECEDEB", 1f);
        UiStyles.setSearchField(tCariSiswa, "Cari nama siswa baru…");

        // Izinkan pemilihan beberapa siswa sekaligus sebelum memuat data kelas.
        tblSiswa.setSelectionMode(DefaultListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        btnNaikkanKeKelas.setEnabled(false);
        loadKelas();
    }

    // Memuat kelas asal yang tersedia lalu menyiapkan ulang daftar siswa.
    private void loadKelas() {
        // Kosongkan cache lama agar pilihan kelas selalu menggunakan data terbaru.
        daftarKelas.clear();
        daftarKelas.addAll(new modelKelas().tampilSemua());

        // Tandai pengisian combo box agar perubahan item tidak memicu aksi berulang.
        memuatKelas = true;
        cKelasAsal.removeAllItems();
        cKelasAsal.addItem("-");
        for (modelKelas kelas : daftarKelas) {
            if ("VII".equals(kelas.getTingkat())
                    || "VIII".equals(kelas.getTingkat())
                    || "IX".equals(kelas.getTingkat())) {
                cKelasAsal.addItem(kelas.getNamaKelas());
            }
        }
        cKelasAsal.setSelectedIndex(0);
        perbaruiKelasTujuan();
        memuatKelas = false;
        tampilkanDaftarSiswa(new ArrayList<>());
        perbaruiInfoPilihan();
    }

    // Mengubah pilihan kelas asal pada tampilan menjadi objek data kelas.
    private modelKelas ambilKelasAsal() {
        int indexKelas = cKelasAsal.getSelectedIndex();
        if (indexKelas <= 0) {
            return null;
        }

        String namaKelas = cKelasAsal.getSelectedItem().toString();
        for (modelKelas kelas : daftarKelas) {
            if (kelas.getNamaKelas().equals(namaKelas)) {
                return kelas;
            }
        }
        return null;
    }

    // Mengambil objek kelas tujuan berdasarkan posisi pilihan pada daftar.
    private modelKelas ambilKelasTujuan() {
        int indexKelas = cKelasTujuan.getSelectedIndex();
        if (indexKelas <= 0 || indexKelas > daftarKelasTujuan.size()) {
            return null;
        }
        return daftarKelasTujuan.get(indexKelas - 1);
    }

    // Mengenali pilihan lulus khusus untuk siswa kelas sembilan.
    private boolean tujuanKelulusanDipilih() {
        modelKelas kelasAsal = ambilKelasAsal();
        return kelasAsal != null && "IX".equals(kelasAsal.getTingkat())
                && "Lulus".equals(cKelasTujuan.getSelectedItem());
    }

    // Memastikan tujuan berupa kelas berikutnya atau pilihan kelulusan.
    private boolean tujuanValidDipilih() {
        return ambilKelasTujuan() != null || tujuanKelulusanDipilih();
    }

    // Menyesuaikan tujuan berdasarkan tingkat kelas asal yang dipilih.
    private void perbaruiKelasTujuan() {
        // Ambil kelas asal lalu bersihkan tujuan lama sebelum membuat pilihan baru.
        modelKelas kelasAsal = ambilKelasAsal();
        daftarKelasTujuan.clear();
        memuatKelas = true;
        cKelasTujuan.removeAllItems();
        cKelasTujuan.addItem("-");

        if (kelasAsal != null) {
            if ("IX".equals(kelasAsal.getTingkat())) {
                // Siswa kelas sembilan diarahkan ke proses kelulusan.
                cKelasTujuan.addItem("Lulus");
                cKelasTujuan.setSelectedIndex(1);
            } else {
                // Tentukan tingkat berikutnya lalu tampilkan hanya kelas pada tingkat itu.
                String tingkatTujuan = "IX";
                if ("VII".equals(kelasAsal.getTingkat())) {
                    tingkatTujuan = "VIII";
                }
                for (modelKelas kelas : daftarKelas) {
                    if (tingkatTujuan.equals(kelas.getTingkat())) {
                        daftarKelasTujuan.add(kelas);
                        cKelasTujuan.addItem(kelas.getNamaKelas());
                    }
                }
                cKelasTujuan.setSelectedIndex(0);
            }
        }

        memuatKelas = false;
        muatSiswaKelasAsal();
        perbaruiInfoKelas();
    }

    // Mengambil siswa dari kelas asal lalu menerapkan kata pencarian saat ini.
    private void muatSiswaKelasAsal() {
        modelKelas kelasAsal = ambilKelasAsal();
        if (kelasAsal == null) {
            daftarSiswa = new ArrayList<>();
        } else {
            daftarSiswa = new modelSiswa().tampilBerdasarkanKelas(kelasAsal.getIdKelas());
        }

        cariSiswa(tCariSiswa.getText());
    }

    // Menyusun kolom tabel dan menampilkan seluruh siswa yang cocok.
    private void tampilkanDaftarSiswa(List<modelSiswa> daftar) {
        // Buat ulang model tabel agar kolom dan isi selalu sesuai data terbaru.
        DefaultTableModel model = new DefaultTableModel();
        model.addColumn("Id Siswa");
        model.addColumn("NIS");
        model.addColumn("Nama Siswa");
        model.addColumn("L/P");
        model.addColumn("Kelas");
        model.addColumn("Alamat");

        for (modelSiswa siswa : daftar) {
            model.addRow(new Object[]{
                siswa.getIdSiswa(),
                siswa.getNis(),
                siswa.getNamaLengkap(),
                siswa.getJenisKelamin(),
                siswa.getNamaKelas(),
                siswa.getAlamat()
            });
        }

        tblSiswa.setModel(model);
        tblSiswa.removeColumn(tblSiswa.getColumnModel().getColumn(0));
        tblSiswa.setSelectionMode(DefaultListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        String namaKelasAsal = "-";
        if (cKelasAsal.getSelectedItem() != null
                && !"-".equals(cKelasAsal.getSelectedItem())) {
            namaKelasAsal = cKelasAsal.getSelectedItem().toString();
        }
        lblInfoJumlahSiswaPerKelas.setText(
                "Siswa Kelas " + namaKelasAsal + " (" + daftar.size() + ")");
        perbaruiInfoPilihan();
    }

    // Menyaring siswa berdasarkan kecocokan nis atau nama.
    private void cariSiswa(String keyword) {
        // Normalisasi kata kunci agar pencarian tidak membedakan huruf besar dan kecil.
        String kataKunci = "";
        if (keyword != null) {
            kataKunci = keyword.trim().toLowerCase();
        }
        List<modelSiswa> hasilCari = new ArrayList<>();
        for (modelSiswa siswa : daftarSiswa) {
            String nis = "";
            if (siswa.getNis() != null) {
                nis = siswa.getNis().toLowerCase();
            }
            String nama = "";
            if (siswa.getNamaLengkap() != null) {
                nama = siswa.getNamaLengkap().toLowerCase();
            }
            if (nis.contains(kataKunci) || nama.contains(kataKunci)) {
                hasilCari.add(siswa);
            }
        }
        tampilkanDaftarSiswa(hasilCari);
    }

    // Memperbarui teks tombol sesuai tujuan kenaikan atau kelulusan.
    private void perbaruiInfoKelas() {
        modelKelas kelasTujuan = ambilKelasTujuan();
        modelKelas kelasAsal = ambilKelasAsal();
        if (kelasTujuan == null || kelasAsal == null) {
            if (tujuanKelulusanDipilih()) {
                btnNaikkanKeKelas.setText("Luluskan Siswa");
            } else {
                btnNaikkanKeKelas.setText("Naikkan ke Kelas");
            }
        } else {
            btnNaikkanKeKelas.setText("Naikkan ke " + kelasTujuan.getNamaKelas());
        }
        perbaruiInfoPilihan();
    }

    // Menampilkan jumlah pilihan dan mengaktifkan tombol hanya saat data lengkap.
    private void perbaruiInfoPilihan() {
        int jumlahDipilih = tblSiswa.getSelectedRowCount();
        if (jumlahDipilih == 0) {
            lblInfoTbl.setText("Pilih baris pada tabel untuk mengaktifkan aksi.");
        } else {
            lblInfoTbl.setText(jumlahDipilih + " siswa dipilih.");
        }
        btnNaikkanKeKelas.setEnabled(
                jumlahDipilih > 0 && ambilKelasAsal() != null && tujuanValidDipilih());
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
        jPanel5 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        cKelasAsal = new javax.swing.JComboBox<>();
        jPanel6 = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        cKelasTujuan = new javax.swing.JComboBox<>();
        jPanel3 = new javax.swing.JPanel();
        jPanel8 = new javax.swing.JPanel();
        lblInfoJumlahSiswaPerKelas = new javax.swing.JLabel();
        jPanel9 = new javax.swing.JPanel();
        btnPilihSemua = new javax.swing.JButton();
        jPanel14 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        tCariSiswa = new javax.swing.JTextField();
        jPanel15 = new javax.swing.JPanel();
        jPanel7 = new javax.swing.JPanel();
        lblInfoTbl = new javax.swing.JLabel();
        jPanel10 = new javax.swing.JPanel();
        btnNaikkanKeKelas = new javax.swing.JButton();
        jPanel11 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblSiswa = new javax.swing.JTable();

        setLayout(new java.awt.BorderLayout());

        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 16, 0));
        pnlHeader.setMinimumSize(new java.awt.Dimension(958, 69));
        pnlHeader.setOpaque(false);

        lblHeader.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 20)); // NOI18N
        lblHeader.setForeground(new java.awt.Color(22, 32, 27));
        lblHeader.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHeader.setText("Kenaikan Kelas Siswa");
        lblHeader.setMaximumSize(new java.awt.Dimension(627, 25));
        lblHeader.setMinimumSize(new java.awt.Dimension(627, 25));
        lblHeader.setPreferredSize(new java.awt.Dimension(627, 25));

        lblHeader1.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        lblHeader1.setForeground(new java.awt.Color(102, 112, 107));
        lblHeader1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHeader1.setText("Atur kenaikan siswa ke tingkat kelas berikutnya");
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
        jPanel2.setLayout(new java.awt.GridLayout(1, 2, 16, 16));

        jPanel5.setLayout(new java.awt.BorderLayout(8, 8));

        jLabel7.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 14)); // NOI18N
        jLabel7.setText("Kelas Asal");
        jLabel7.setPreferredSize(new java.awt.Dimension(37, 24));
        jPanel5.add(jLabel7, java.awt.BorderLayout.PAGE_START);

        cKelasAsal.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        cKelasAsal.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cKelasAsal.setPreferredSize(new java.awt.Dimension(400, 22));
        cKelasAsal.addActionListener(this::cKelasAsalActionPerformed);
        jPanel5.add(cKelasAsal, java.awt.BorderLayout.CENTER);

        jPanel2.add(jPanel5);

        jPanel6.setLayout(new java.awt.BorderLayout(8, 8));

        jLabel8.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 14)); // NOI18N
        jLabel8.setText("Kelas tujuan");
        jLabel8.setPreferredSize(new java.awt.Dimension(37, 24));
        jPanel6.add(jLabel8, java.awt.BorderLayout.PAGE_START);

        cKelasTujuan.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        cKelasTujuan.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cKelasTujuan.setPreferredSize(new java.awt.Dimension(400, 22));
        cKelasTujuan.addActionListener(this::cKelasTujuanActionPerformed);
        jPanel6.add(cKelasTujuan, java.awt.BorderLayout.CENTER);

        jPanel2.add(jPanel6);

        jPanel1.add(jPanel2, java.awt.BorderLayout.PAGE_START);

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setLayout(new java.awt.BorderLayout());

        jPanel8.setBackground(new java.awt.Color(255, 255, 255));
        jPanel8.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 0, 24));
        jPanel8.setOpaque(false);
        jPanel8.setPreferredSize(new java.awt.Dimension(954, 56));
        jPanel8.setLayout(new java.awt.BorderLayout());

        lblInfoJumlahSiswaPerKelas.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        lblInfoJumlahSiswaPerKelas.setForeground(new java.awt.Color(22, 32, 27));
        lblInfoJumlahSiswaPerKelas.setText("Siswa Kelas 7A (28)");
        jPanel8.add(lblInfoJumlahSiswaPerKelas, java.awt.BorderLayout.LINE_START);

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
        jPanel14.add(tCariSiswa, java.awt.BorderLayout.CENTER);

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
        jPanel10.setPreferredSize(new java.awt.Dimension(182, 39));
        jPanel10.setLayout(new java.awt.CardLayout());

        btnNaikkanKeKelas.setBackground(new java.awt.Color(20, 77, 50));
        btnNaikkanKeKelas.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnNaikkanKeKelas.setForeground(new java.awt.Color(255, 255, 255));
        btnNaikkanKeKelas.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/IconCheckPutih.png"))); // NOI18N
        btnNaikkanKeKelas.setText("Naikkan ke Kelas 8");
        btnNaikkanKeKelas.setIconTextGap(8);
        btnNaikkanKeKelas.setMargin(new java.awt.Insets(0, 0, 0, 0));
        btnNaikkanKeKelas.setPreferredSize(new java.awt.Dimension(211, 21));
        btnNaikkanKeKelas.addActionListener(this::btnNaikkanKeKelasActionPerformed);
        jPanel10.add(btnNaikkanKeKelas, "card2");

        jPanel7.add(jPanel10, java.awt.BorderLayout.LINE_END);

        jPanel15.add(jPanel7, java.awt.BorderLayout.PAGE_START);

        jPanel11.setBackground(new java.awt.Color(255, 255, 255));
        jPanel11.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 0, 0, 0));
        jPanel11.setOpaque(false);
        jPanel11.setLayout(new java.awt.BorderLayout());

        jScrollPane1.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 12)); // NOI18N

        tblSiswa.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tblSiswa.setForeground(new java.awt.Color(22, 32, 27));
        tblSiswa.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {"202557201002", "Achmad Risyad", "L", "7A", "Nganjuk"},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "NIS", "Nama Siswa", "L/P", "Kelas", "Alamat"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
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

        jPanel15.add(jPanel11, java.awt.BorderLayout.CENTER);

        jPanel3.add(jPanel15, java.awt.BorderLayout.CENTER);

        jPanel1.add(jPanel3, java.awt.BorderLayout.CENTER);

        add(jPanel1, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void btnNaikkanKeKelasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNaikkanKeKelasActionPerformed
        modelKelas kelasAsal = null;
        modelKelas kelasTujuan = null;
        String namaKelasAsal = "";
        if (cKelasAsal.getSelectedItem() != null) {
            namaKelasAsal = cKelasAsal.getSelectedItem().toString();
        }
        for (modelKelas kelas : daftarKelas) {
            if (kelas.getNamaKelas().equals(namaKelasAsal)) {
                kelasAsal = kelas;
                break;
            }
        }

        boolean prosesKelulusan = false;
        if (kelasAsal != null && "IX".equals(kelasAsal.getTingkat())
                && "Lulus".equals(cKelasTujuan.getSelectedItem())) {
            prosesKelulusan = true;
        }

        int indexKelasTujuan = cKelasTujuan.getSelectedIndex();
        if (!prosesKelulusan && indexKelasTujuan > 0
                && indexKelasTujuan <= daftarKelasTujuan.size()) {
            kelasTujuan = daftarKelasTujuan.get(indexKelasTujuan - 1);
        }
        int[] barisDipilih = tblSiswa.getSelectedRows();

        if (kelasAsal == null || (kelasTujuan == null && !prosesKelulusan)
                || barisDipilih.length == 0) {
            views.dialog.info.ModalWarning.showWarning(
                    this, "Validasi", "Pilih kelas asal, tujuan, dan siswa terlebih dahulu.");
            return;
        }

        List<String> daftarIdSiswa = new ArrayList<>();
        for (int baris : barisDipilih) {
            int barisModel = tblSiswa.convertRowIndexToModel(baris);
            daftarIdSiswa.add(tblSiswa.getModel().getValueAt(barisModel, 0).toString());
        }

        String namaTujuan = "Lulus";
        if (!prosesKelulusan && kelasTujuan != null) {
            namaTujuan = kelasTujuan.getNamaKelas();
        }

        String judulKonfirmasi = "Konfirmasi Kenaikan Kelas";
        String isiKonfirmasi = "Naikkan " + daftarIdSiswa.size() + " siswa dari "
                + kelasAsal.getNamaKelas() + " ke " + namaTujuan + "?";
        if (prosesKelulusan) {
            judulKonfirmasi = "Konfirmasi Kelulusan";
            isiKonfirmasi = "Luluskan " + daftarIdSiswa.size() + " siswa dari "
                    + kelasAsal.getNamaKelas() + "? Status siswa menjadi Tidak Aktif.";
        }

        boolean konfirmasi = views.dialog.info.ModalDeletee.showConfirmation(
                this, judulKonfirmasi, isiKonfirmasi);
        if (!konfirmasi) {
            return;
        }

        boolean berhasil;
        if (prosesKelulusan) {
            berhasil = new modelSiswa().luluskanSiswa(
                    daftarIdSiswa, kelasAsal.getIdKelas());
        } else {
            berhasil = new modelSiswa().naikkanKelas(
                    daftarIdSiswa, kelasAsal.getIdKelas(), kelasTujuan.getIdKelas());
        }

        if (!berhasil) {
            if (prosesKelulusan) {
                views.dialog.info.ModalGagal.showGagal(
                        this, "Gagal", "Kelulusan siswa tidak berhasil diproses.");
            } else {
                views.dialog.info.ModalGagal.showGagal(
                        this, "Gagal", "Kenaikan kelas tidak berhasil diproses.");
            }
            return;
        }

        if (prosesKelulusan) {
            views.dialog.info.ModalInformasi.showMessage(
                    this, "Sukses", daftarIdSiswa.size() + " siswa berhasil diluluskan.");
        } else {
            views.dialog.info.ModalInformasi.showMessage(
                    this, "Sukses", daftarIdSiswa.size()
                    + " siswa berhasil dinaikkan ke " + namaTujuan + ".");
        }
        loadKelas();
    }//GEN-LAST:event_btnNaikkanKeKelasActionPerformed

    private void cKelasTujuanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cKelasTujuanActionPerformed
        if (!memuatKelas) {
            perbaruiInfoKelas();
        }
    }//GEN-LAST:event_cKelasTujuanActionPerformed

    private void btnPilihSemuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPilihSemuaActionPerformed
        int jumlahBaris = tblSiswa.getRowCount();
        if (jumlahBaris > 0) {
            tblSiswa.setRowSelectionInterval(0, jumlahBaris - 1);
        }
    }//GEN-LAST:event_btnPilihSemuaActionPerformed

    private void cKelasAsalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cKelasAsalActionPerformed
        // Abaikan perubahan otomatis saat daftar kelas sedang diisi.
        if (!memuatKelas) {
            perbaruiKelasTujuan();
        }
    }//GEN-LAST:event_cKelasAsalActionPerformed

    private void tCariSiswaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tCariSiswaKeyReleased
        String kataKunci = tCariSiswa.getText().trim().toLowerCase();
        List<modelSiswa> hasilCari = new ArrayList<>();
        for (modelSiswa siswa : daftarSiswa) {
            String nis = "";
            if (siswa.getNis() != null) {
                nis = siswa.getNis().toLowerCase();
            }

            String nama = "";
            if (siswa.getNamaLengkap() != null) {
                nama = siswa.getNamaLengkap().toLowerCase();
            }

            if (nis.contains(kataKunci) || nama.contains(kataKunci)) {
                hasilCari.add(siswa);
            }
        }
        tampilkanDaftarSiswa(hasilCari);
    }//GEN-LAST:event_tCariSiswaKeyReleased

    private void tblSiswaMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblSiswaMouseClicked
        int jumlahDipilih = tblSiswa.getSelectedRowCount();
        if (jumlahDipilih == 0) {
            lblInfoTbl.setText("Pilih baris pada tabel untuk mengaktifkan aksi.");
        } else {
            lblInfoTbl.setText(jumlahDipilih + " siswa dipilih.");
        }
        btnNaikkanKeKelas.setEnabled(
                jumlahDipilih > 0 && ambilKelasAsal() != null && tujuanValidDipilih());
    }//GEN-LAST:event_tblSiswaMouseClicked


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnNaikkanKeKelas;
    private javax.swing.JButton btnPilihSemua;
    private javax.swing.JComboBox<String> cKelasAsal;
    private javax.swing.JComboBox<String> cKelasTujuan;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel14;
    private javax.swing.JPanel jPanel15;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblHeader;
    private javax.swing.JLabel lblHeader1;
    private javax.swing.JLabel lblInfoJumlahSiswaPerKelas;
    private javax.swing.JLabel lblInfoTbl;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JTextField tCariSiswa;
    private javax.swing.JTable tblSiswa;
    // End of variables declaration//GEN-END:variables
}
