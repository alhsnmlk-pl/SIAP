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
import models.modelPendaftar;
import models.modelSiswa;
import views.util.StyleTabel;
import views.util.UiStyles;

/**
 *
 * @author Al
 */
public class PenempatanKelaspanel extends javax.swing.JPanel {

    private List<modelPendaftar> daftarPendaftar = new ArrayList<>();
    private List<modelKelas> daftarKelasTujuan = new ArrayList<>();
    private boolean memuatKelas;

    /**
     * Creates new form PenempatanKelaspanel
     */
    public PenempatanKelaspanel() {
        initComponents();
        UiStyles.setSvgIcon(jLabel3, "search.svg");
        StyleTabel.pasang(jPanel11, tblSiswaBaru, 120, 145, 240, 75, 180, 100);

        UiStyles.setComboBoxStyle(cKelastujuan);
        UiStyles.setSecondaryButton(btnPilihSemua);
        UiStyles.setPrimaryButton(btnTempatkan);
        UiStyles.setRoundedPanel(jPanel3, 0, 0, 0, 0, 32, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel7, 8, 16, 8, 16, 32, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel14, 8, 0, 8, 16, 32, "#ECEDEB", 1f);
        UiStyles.setSearchField(tCariSiswaBaru, "Cari nama siswa baru…");

        // Izinkan pengguna memilih beberapa pendaftar untuk ditempatkan sekaligus.
        tblSiswaBaru.setSelectionMode(DefaultListSelectionModel.MULTIPLE_INTERVAL_SELECTION);

        loadKelasTujuan();
        loadPendaftar();
    }

    // Memuat pilihan kelas tingkat tujuh yang dapat menerima siswa baru.
    private void loadKelasTujuan() {
        // Tandai proses pengisian agar perubahan pilihan tidak menjalankan aksi pengguna.
        memuatKelas = true;
        cKelastujuan.removeAllItems();
        cKelastujuan.addItem("-");
        daftarKelasTujuan.clear();

        for (modelKelas kelas : new modelKelas().tampilSemua()) {
            if ("VII".equals(kelas.getTingkat())) {
                daftarKelasTujuan.add(kelas);
                cKelastujuan.addItem(kelas.getNamaKelas());
            }
        }

        cKelastujuan.setSelectedIndex(0);
        memuatKelas = false;
        perbaruiInfoKelas();
    }

    // Mengambil pendaftar diterima yang belum memiliki data sebagai siswa.
    private void loadPendaftar() {
        daftarPendaftar = new modelPendaftar().tampilDiterimaBelumDitempatkan();
        tampilkanDaftarPendaftar(daftarPendaftar);
        perbaruiInfoPilihan();
    }

    // Menyusun tabel pendaftar dan memperbarui jumlah data yang ditampilkan.
    private void tampilkanDaftarPendaftar(List<modelPendaftar> daftar) {
        // Siapkan ulang kolom tabel sebelum mengisi baris pendaftar.
        DefaultTableModel model = new DefaultTableModel();
        model.addColumn("Id Pendaftar");
        model.addColumn("No. Daftar");
        model.addColumn("NISN");
        model.addColumn("Nama Siswa");
        model.addColumn("L/P");
        model.addColumn("Asal Sekolah");
        model.addColumn("Status");

        for (modelPendaftar pendaftar : daftar) {
            model.addRow(new Object[]{
                pendaftar.getIdPendaftar(),
                pendaftar.getNoDaftar(),
                pendaftar.getNisn(),
                pendaftar.getNamaLengkap(),
                pendaftar.getJenisKelamin(),
                pendaftar.getNamaSekolah(),
                pendaftar.getStatus()
            });
        }

        tblSiswaBaru.setModel(model);
        tblSiswaBaru.removeColumn(tblSiswaBaru.getColumnModel().getColumn(0));
        tblSiswaBaru.setSelectionMode(DefaultListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        lblInfoJumlah.setText("Siswa diterima belum ditempatkan (" + daftar.size() + ")");
        perbaruiInfoPilihan();
    }

    // Menampilkan informasi kelas terpilih dan memperbarui label tombol.
    private void perbaruiInfoKelas() {
        int indexKelas = cKelastujuan.getSelectedIndex();
        if (indexKelas <= 0) {
            lblInfoKelas.setText("Pilih kelas tujuan");
            btnTempatkan.setText("Tempatkan ke Kelas");
            perbaruiInfoPilihan();
            return;
        }

        modelKelas kelas = daftarKelasTujuan.get(indexKelas - 1);
        String ruang = kelas.getRuang();
        if (ruang == null) {
            ruang = "-";
        }
        String namaWali = kelas.getNamaWali();
        if (namaWali == null) {
            namaWali = "-";
        }
        lblInfoKelas.setText(
                ruang + " · " + namaWali + " · " + kelas.getJumlahSiswa() + " siswa");
        btnTempatkan.setText("Tempatkan ke " + kelas.getNamaKelas());
        perbaruiInfoPilihan();
    }

    // Menampilkan jumlah pendaftar terpilih dan mengatur kesiapan tombol aksi.
    private void perbaruiInfoPilihan() {
        int jumlahDipilih = tblSiswaBaru.getSelectedRowCount();
        if (jumlahDipilih == 0) {
            lblInfoTbl.setText("Pilih baris pada tabel untuk mengaktifkan aksi.");
        } else {
            lblInfoTbl.setText(jumlahDipilih + " siswa dipilih.");
        }
        btnTempatkan.setEnabled(jumlahDipilih > 0 && cKelastujuan.getSelectedIndex() > 0);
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
        int indexKelas = cKelastujuan.getSelectedIndex();
        int[] barisDipilih = tblSiswaBaru.getSelectedRows();
        if (indexKelas <= 0 || barisDipilih.length == 0) {
            views.dialog.info.ModalWarning.showWarning(
                    this, "Validasi", "Pilih kelas tujuan dan siswa terlebih dahulu.");
            return;
        }

        modelKelas kelas = daftarKelasTujuan.get(indexKelas - 1);
        int berhasil = 0;
        for (int baris : barisDipilih) {
            int barisModel = tblSiswaBaru.convertRowIndexToModel(baris);
            String idPendaftar = tblSiswaBaru.getModel()
                    .getValueAt(barisModel, 0).toString();
            modelPendaftar pendaftar = null;
            for (modelPendaftar dataPendaftar : daftarPendaftar) {
                if (dataPendaftar.getIdPendaftar().equals(idPendaftar)) {
                    pendaftar = dataPendaftar;
                    break;
                }
            }
            if (pendaftar == null) {
                continue;
            }

            modelSiswa siswa = new modelSiswa();
            siswa.setIdSiswa();
            siswa.setNis(pendaftar.getNisn());
            siswa.setNamaLengkap(pendaftar.getNamaLengkap());
            siswa.setJenisKelamin(pendaftar.getJenisKelamin());
            siswa.setNamaWali(pendaftar.getNamaIbu());
            siswa.setAlamat(pendaftar.getAlamat());
            siswa.setStatusSiswa("Aktif");
            siswa.setIdPendaftar(pendaftar.getIdPendaftar());
            siswa.setKelas(kelas.getIdKelas());
            if (siswa.tambah()) {
                berhasil++;
            }
        }

        if (berhasil == 0) {
            views.dialog.info.ModalGagal.showGagal(
                    this, "Gagal", "Tidak ada siswa yang berhasil ditempatkan.");
            return;
        }

        views.dialog.info.ModalInformasi.showMessage(
                this, "Sukses", berhasil + " siswa berhasil ditempatkan ke "
                + kelas.getNamaKelas() + ".");
        loadKelasTujuan();
        loadPendaftar();
    }//GEN-LAST:event_btnTempatkanActionPerformed

    private void btnPilihSemuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPilihSemuaActionPerformed
        int jumlahBaris = tblSiswaBaru.getRowCount();
        if (jumlahBaris > 0) {
            tblSiswaBaru.setRowSelectionInterval(0, jumlahBaris - 1);
        }
    }//GEN-LAST:event_btnPilihSemuaActionPerformed

    private void tCariSiswaBaruKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tCariSiswaBaruKeyTyped
        // TODO add your handling code here:
        
    }//GEN-LAST:event_tCariSiswaBaruKeyTyped

    private void tCariSiswaBaruKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tCariSiswaBaruKeyReleased
        String kataKunci = tCariSiswaBaru.getText().trim().toLowerCase();
        List<modelPendaftar> hasilCari = new ArrayList<>();
        for (modelPendaftar pendaftar : daftarPendaftar) {
            String nama = "";
            if (pendaftar.getNamaLengkap() != null) {
                nama = pendaftar.getNamaLengkap().toLowerCase();
            }
            String nomor = "";
            if (pendaftar.getNoDaftar() != null) {
                nomor = pendaftar.getNoDaftar().toLowerCase();
            }
            String nisn = "";
            if (pendaftar.getNisn() != null) {
                nisn = pendaftar.getNisn().toLowerCase();
            }
            if (nama.contains(kataKunci)
                    || nomor.contains(kataKunci)
                    || nisn.contains(kataKunci)) {
                hasilCari.add(pendaftar);
            }
        }
        tampilkanDaftarPendaftar(hasilCari);
    }//GEN-LAST:event_tCariSiswaBaruKeyReleased

    private void cKelastujuanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cKelastujuanActionPerformed
        // Perbarui informasi hanya setelah pengisian pilihan kelas selesai.
        if (!memuatKelas) {
            perbaruiInfoKelas();
        }
    }//GEN-LAST:event_cKelastujuanActionPerformed

    private void tblSiswaBaruMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblSiswaBaruMouseClicked
        int jumlahDipilih = tblSiswaBaru.getSelectedRowCount();
        if (jumlahDipilih == 0) {
            lblInfoTbl.setText("Pilih baris pada tabel untuk mengaktifkan aksi.");
        } else {
            lblInfoTbl.setText(jumlahDipilih + " siswa dipilih.");
        }
        btnTempatkan.setEnabled(jumlahDipilih > 0 && cKelastujuan.getSelectedIndex() > 0);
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
    private javax.swing.JTextField tCariSiswaBaru;
    private javax.swing.JTable tblSiswaBaru;
    // End of variables declaration//GEN-END:variables
}
