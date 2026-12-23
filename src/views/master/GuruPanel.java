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
import models.modelGuru;
import views.util.StyleTabel;
import views.util.UiStyles;
import views.dialog.ModalFormGuru;

/**
 *
 * @author Al
 */
public class GuruPanel extends javax.swing.JPanel implements views.util.PanelRefreshable {

    // Menampung data guru dari database
    private List<modelGuru> daftarGuru = new ArrayList<>();
    private final Timer timerPencarian = new Timer(250, event -> loadTable());
    private SwingWorker<List<modelGuru>, Void> pemuatGuru;
    private long nomorPermintaanGuru;
    private boolean pemuatanGuruTertunda;

    /**
     * Creates new form FormDataGuru
     */
    public GuruPanel() {
        initComponents();
        UiStyles.setSvgIconPutih(btnTambahGuru, "IconPlus.svg");
        UiStyles.setSvgIcon(btnHapusGuru, "IconHapusNonaktif.svg", "IconTrash.svg");
        UiStyles.setSvgIcon(btnEditGuru, "IconEditNonaktif.svg", "IconEditAktif.svg");
        UiStyles.setSvgIcon(lblIconCari, "search.svg");
        StyleTabel.pasang(jPanel3, tblGuru, 160, 270, 63, 150, 100, 150);

        UiStyles.setPrimaryButton(btnTambahGuru);
        UiStyles.setRoundedPanel(jPanel6, 4, 0, 4, 16, 32, "#ECEDEB", 1f);
        UiStyles.setSearchField(tCariGuru, "Cari nama guru…");
        UiStyles.setSecondaryButton(btnEditGuru);
        UiStyles.setDangerButton(btnHapusGuru);
        UiStyles.setRoundedPanel(jPanel8, 0, 0, 0, 0, 32, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel5, 8, 16, 8, 16, 32, "#ECEDEB", 1f);

        timerPencarian.setRepeats(false);
        loadTable();
        // Menonaktifkan tombol Edit dan Hapus
        reset();
    }

    // METHOD SET BUTTON
    private void buttonAktif(boolean status) {
        btnEditGuru.setEnabled(status);
        btnHapusGuru.setEnabled(status);
    }

    @Override
    public void refreshData() {
        loadTable();
    }

    private void loadTable() {
        if (pemuatGuru != null && !pemuatGuru.isDone()) {
            pemuatanGuruTertunda = true;
            return;
        }
        pemuatanGuruTertunda = false;
        String kataKunci = tCariGuru.getText().trim();
        long nomorPermintaan = ++nomorPermintaanGuru;
        pemuatGuru = new SwingWorker<List<modelGuru>, Void>() {
            @Override
            protected List<modelGuru> doInBackground() {
                modelGuru model = new modelGuru();
                if (kataKunci.isEmpty()) {
                    return model.tampilSemua();
                } else {
                    return model.cariGuru(kataKunci);
                }
            }

            @Override
            protected void done() {
                if (isCancelled() || nomorPermintaan != nomorPermintaanGuru) {
                    return;
                }
                if (pemuatanGuruTertunda) {
                    pemuatanGuruTertunda = false;
                    loadTable();
                    return;
                }
                try {
                    daftarGuru = get();
                    DefaultTableModel tabel = new DefaultTableModel();
                    tabel.addColumn("Id Guru");
                    tabel.addColumn("NIP");
                    tabel.addColumn("Nama Guru");
                    tabel.addColumn("L/P");
                    tabel.addColumn("Mata Pelajaran");
                    tabel.addColumn("No. Telepon");
                    for (modelGuru guru : daftarGuru) {
                        String mapel = guru.getMataPelajaran();
                        if (mapel == null || mapel.isEmpty()) {
                            mapel = "-";
                        }
                        Object[] baris = {guru.getIdGuru(), guru.getNip(), guru.getNamaGuru(),
                            guru.getJenisKelamin(), mapel, guru.getNoTelepon()};
                        tabel.addRow(baris);
                    }
                    tblGuru.setModel(tabel);
                    tblGuru.removeColumn(tblGuru.getColumnModel().getColumn(0));
                    StyleTabel.lebar(tblGuru, 90, 220, 70, 190, 140);
                    lblJumlahGuru.setText("Daftar Guru (" + daftarGuru.size() + ")");
                    tblGuru.clearSelection();
                    tIdGuru.setText("");
                    lblInfoGuru.setText("Pilih baris pada tabel untuk mengaktifkan aksi.");
                    buttonAktif(false);
                } catch (java.util.concurrent.CancellationException e) {
                    return;
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (java.util.concurrent.ExecutionException e) {
                    models.DatabaseErrorLogger.catat("gagal memuat daftar guru", e.getCause());
                    views.dialog.info.ModalGagal.showGagal(GuruPanel.this, "Gagal",
                            "Daftar guru belum dapat dimuat. Silakan coba lagi.");
                }
            }
        };
        views.util.PanelStartupTracker.lacak(pemuatGuru);
        pemuatGuru.execute();
    }

    private void reset() {
        tIdGuru.setText("");
        tCariGuru.setText("");

        tblGuru.clearSelection();
        buttonAktif(false);

        lblInfoGuru.setText("Pilih baris pada tabel untuk mengaktifkan aksi.");
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        tIdGuru = new javax.swing.JLabel();
        tNip = new javax.swing.JLabel();
        tNamaGuru = new javax.swing.JLabel();
        tJk = new javax.swing.JLabel();
        tMapel = new javax.swing.JLabel();
        tNoTelp = new javax.swing.JLabel();
        pnlHeader = new javax.swing.JPanel();
        lblHeader = new javax.swing.JLabel();
        lblHeader1 = new javax.swing.JLabel();
        btnTambahGuru = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        jPanel8 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        lblJumlahGuru = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        lblIconCari = new javax.swing.JLabel();
        tCariGuru = new javax.swing.JTextField();
        jPanel4 = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        lblInfoGuru = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        btnHapusGuru = new javax.swing.JButton();
        btnEditGuru = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblGuru = new javax.swing.JTable();

        tIdGuru.setText("jLabel1");

        tNip.setText("jLabel1");

        tNamaGuru.setText("jLabel1");

        tJk.setText("jLabel1");

        tMapel.setText("jLabel1");

        tNoTelp.setText("jLabel1");

        setMinimumSize(new java.awt.Dimension(958, 582));
        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(958, 582));
        setLayout(new java.awt.BorderLayout());

        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 16, 0));
        pnlHeader.setMinimumSize(new java.awt.Dimension(958, 69));
        pnlHeader.setOpaque(false);
        pnlHeader.setPreferredSize(new java.awt.Dimension(957, 53));

        lblHeader.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 20)); // NOI18N
        lblHeader.setForeground(new java.awt.Color(22, 32, 27));
        lblHeader.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHeader.setText("Data Guru / Wali Kelas");
        lblHeader.setMaximumSize(new java.awt.Dimension(627, 25));
        lblHeader.setMinimumSize(new java.awt.Dimension(627, 25));
        lblHeader.setPreferredSize(new java.awt.Dimension(627, 25));

        lblHeader1.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        lblHeader1.setForeground(new java.awt.Color(102, 112, 107));
        lblHeader1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHeader1.setText("Daftar tenaga pendidik madrasah");
        lblHeader1.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 0, 0));
        lblHeader1.setMaximumSize(new java.awt.Dimension(627, 28));
        lblHeader1.setMinimumSize(new java.awt.Dimension(627, 28));
        lblHeader1.setPreferredSize(new java.awt.Dimension(627, 28));

        btnTambahGuru.setBackground(new java.awt.Color(20, 77, 50));
        btnTambahGuru.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnTambahGuru.setForeground(new java.awt.Color(255, 255, 255));
        btnTambahGuru.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/Vector.png"))); // NOI18N
        btnTambahGuru.setText("Tambah Guru");
        btnTambahGuru.setIconTextGap(8);
        btnTambahGuru.setMargin(new java.awt.Insets(0, 8, 0, 8));
        btnTambahGuru.setMaximumSize(new java.awt.Dimension(130, 40));
        btnTambahGuru.setMinimumSize(new java.awt.Dimension(130, 40));
        btnTambahGuru.setPreferredSize(new java.awt.Dimension(147, 40));
        btnTambahGuru.addActionListener(this::btnTambahGuruActionPerformed);

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblHeader1, javax.swing.GroupLayout.DEFAULT_SIZE, 793, Short.MAX_VALUE)
                    .addComponent(lblHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, Short.MAX_VALUE)
                .addComponent(btnTambahGuru, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(btnTambahGuru, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlHeaderLayout.createSequentialGroup()
                        .addComponent(lblHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, 0)
                        .addComponent(lblHeader1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(0, 0, Short.MAX_VALUE))
        );

        add(pnlHeader, java.awt.BorderLayout.PAGE_START);

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 0, 0, 0));
        jPanel1.setForeground(new java.awt.Color(255, 255, 255));
        jPanel1.setOpaque(false);
        jPanel1.setLayout(new java.awt.CardLayout());

        jPanel8.setBackground(new java.awt.Color(255, 255, 255));
        jPanel8.setLayout(new java.awt.BorderLayout());

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 0, 24));
        jPanel2.setOpaque(false);
        jPanel2.setPreferredSize(new java.awt.Dimension(954, 56));

        lblJumlahGuru.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        lblJumlahGuru.setForeground(new java.awt.Color(22, 32, 27));
        lblJumlahGuru.setText("Daftar Guru(7) ");

        jPanel6.setBackground(new java.awt.Color(246, 247, 245));
        jPanel6.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 4, 16));
        jPanel6.setPreferredSize(new java.awt.Dimension(256, 32));
        jPanel6.setLayout(new java.awt.BorderLayout());

        lblIconCari.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblIconCari.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/IconSearchbaru.png"))); // NOI18N
        lblIconCari.setPreferredSize(new java.awt.Dimension(36, 16));
        jPanel6.add(lblIconCari, java.awt.BorderLayout.LINE_START);

        tCariGuru.setBackground(new java.awt.Color(246, 247, 245));
        tCariGuru.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tCariGuru.setForeground(new java.awt.Color(102, 112, 107));
        tCariGuru.setHorizontalAlignment(javax.swing.JTextField.LEFT);
        tCariGuru.setMargin(new java.awt.Insets(0, 0, 0, 0));
        tCariGuru.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                tCariGuruKeyReleased(evt);
            }
        });
        jPanel6.add(tCariGuru, java.awt.BorderLayout.CENTER);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(lblJumlahGuru)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 557, Short.MAX_VALUE)
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblJumlahGuru, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        jPanel8.add(jPanel2, java.awt.BorderLayout.PAGE_START);

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 24, 24));
        jPanel4.setOpaque(false);
        jPanel4.setLayout(new java.awt.BorderLayout());

        jPanel5.setBackground(new java.awt.Color(248, 250, 252));
        jPanel5.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 16, 8, 16));
        jPanel5.setPreferredSize(new java.awt.Dimension(907, 59));
        jPanel5.setLayout(new java.awt.BorderLayout());

        lblInfoGuru.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        lblInfoGuru.setForeground(new java.awt.Color(102, 112, 107));
        lblInfoGuru.setText("Pilih baris pada tabel untuk mengaktifkan aksi.");
        lblInfoGuru.setPreferredSize(new java.awt.Dimension(500, 19));
        jPanel5.add(lblInfoGuru, java.awt.BorderLayout.LINE_START);

        jPanel7.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 4, 0));
        jPanel7.setOpaque(false);
        jPanel7.setPreferredSize(new java.awt.Dimension(196, 39));

        btnHapusGuru.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnHapusGuru.setForeground(new java.awt.Color(231, 0, 11));
        btnHapusGuru.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/Vectorbaru.png"))); // NOI18N
        btnHapusGuru.setText("Hapus");
        btnHapusGuru.setIconTextGap(8);
        btnHapusGuru.setMargin(new java.awt.Insets(0, 0, 0, 0));
        btnHapusGuru.addActionListener(this::btnHapusGuruActionPerformed);

        btnEditGuru.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnEditGuru.setForeground(new java.awt.Color(13, 59, 38));
        btnEditGuru.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/imagedhea_IconEdit.png"))); // NOI18N
        btnEditGuru.setText("Edit");
        btnEditGuru.setIconTextGap(8);
        btnEditGuru.setMargin(new java.awt.Insets(0, 0, 0, 0));
        btnEditGuru.addActionListener(this::btnEditGuruActionPerformed);

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addComponent(btnEditGuru, javax.swing.GroupLayout.DEFAULT_SIZE, 87, Short.MAX_VALUE)
                .addGap(8, 8, 8)
                .addComponent(btnHapusGuru, javax.swing.GroupLayout.DEFAULT_SIZE, 101, Short.MAX_VALUE))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel7Layout.createSequentialGroup()
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnHapusGuru, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnEditGuru, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(0, 0, 0))
        );

        jPanel5.add(jPanel7, java.awt.BorderLayout.LINE_END);

        jPanel4.add(jPanel5, java.awt.BorderLayout.PAGE_START);

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 0, 0, 0));
        jPanel3.setOpaque(false);
        jPanel3.setLayout(new java.awt.BorderLayout());

        jScrollPane1.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 12)); // NOI18N

        tblGuru.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tblGuru.setForeground(new java.awt.Color(22, 32, 27));
        tblGuru.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {"197805102005011", "Nur Hidayati, S.Pd", "P", "Bahasa Indonesia", "0812-3456-1101"},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "NIP", "Nama Guru", "L/P", "Mata Pelajaran", "No. Telepon"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblGuru.setFocusable(false);
        tblGuru.setGridColor(new java.awt.Color(236, 237, 235));
        tblGuru.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblGuru.setShowGrid(false);
        tblGuru.setShowHorizontalLines(true);
        tblGuru.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblGuruMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblGuru);

        jPanel3.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        jPanel4.add(jPanel3, java.awt.BorderLayout.CENTER);

        jPanel8.add(jPanel4, java.awt.BorderLayout.CENTER);

        jPanel1.add(jPanel8, "card2");

        add(jPanel1, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void tblGuruMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblGuruMouseClicked
        // TODO add your handling code here:

             int baris = tblGuru.getSelectedRow();
        if (baris < 0) {
            return;
        }

        int barisModel = tblGuru.convertRowIndexToModel(baris);
        javax.swing.table.TableModel model = tblGuru.getModel();
        String id = model.getValueAt(barisModel, 0).toString();
        String nip = model.getValueAt(barisModel, 1).toString();
        String nama = model.getValueAt(barisModel, 2).toString();
        String jk = model.getValueAt(barisModel, 3).toString();
        String mapel = model.getValueAt(barisModel, 4).toString();
        String noTelp = model.getValueAt(barisModel, 5).toString();

        tIdGuru.setText(id);
        tNip.setText(nip);
        tNamaGuru.setText(nama);
        tJk.setText(jk);
        tMapel.setText(mapel);
        tNoTelp.setText(noTelp);
        
        lblInfoGuru.setText("Terpilih: " + nama);
        buttonAktif(true);
    }//GEN-LAST:event_tblGuruMouseClicked

    private void tCariGuruKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tCariGuruKeyReleased
        timerPencarian.restart();
    }//GEN-LAST:event_tCariGuruKeyReleased

    private void btnTambahGuruActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahGuruActionPerformed
        java.awt.Frame parentFrame = (java.awt.Frame) javax.swing.SwingUtilities.getWindowAncestor(this);
        ModalFormGuru dialog = new ModalFormGuru(parentFrame, true);
        dialog.setJudul("Tambah Data Guru");
        dialog.setVisible(true);

        if (dialog.getReturnStatus() != ModalFormGuru.RET_OK) {
            return;
        }

        String nip = dialog.getNIP();
        String nama = dialog.getNamaGuru();
        String jenisKelamin;
        String mataPelajaran = dialog.getMataPelajaran();
        String notelp = dialog.getTelepon();

        
        if (nip.isEmpty() || nama.isEmpty()) {
            views.dialog.info.ModalWarning.showWarning(this, "Validasi", "NIP dan nama guru wajib diisi.");
            return;
        }

        if (dialog.getJenisKelamin().equalsIgnoreCase("Laki-Laki")) {
            jenisKelamin = "L";
        } else {
            jenisKelamin = "P";
        }

        modelGuru baru = new modelGuru(
                UUID.randomUUID().toString(),
                nip,
                nama,
                jenisKelamin,
                mataPelajaran,
                notelp
        );

        if (!baru.tambah()) {
            views.dialog.info.ModalGagal.showGagal(this, "Gagal", "Gagal menambahkan guru. NIP mungkin sudah digunakan.");
            return;
        }

        views.dialog.info.ModalInformasi.showMessage(this, "Sukses", "Data guru berhasil ditambahkan\nNIP: " + nip);
        reset();
        loadTable();
    }//GEN-LAST:event_btnTambahGuruActionPerformed

    private void btnEditGuruActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditGuruActionPerformed
        // TODO add your handling code here:
        if (tIdGuru.getText().isEmpty()) {
            views.dialog.info.ModalWarning.showWarning(this, "Peringatan", "Pilih data guru terlebih dahulu.");
            return;
        }


        java.awt.Frame parentFrame = (java.awt.Frame) javax.swing.SwingUtilities.getWindowAncestor(this);
        
        ModalFormGuru dialog = new ModalFormGuru(parentFrame, true);
        dialog.setJudul("Edit Data Guru");
        
        dialog.setNIP(tNip.getText());
        dialog.setNamaGuru(tNamaGuru.getText());
        if (tJk.getText().equalsIgnoreCase("L")) {
            dialog.setJenisKelamin("Laki-Laki");
        } else {
            dialog.setJenisKelamin("Perempuan");
        }
        dialog.setMataPelajaran(tMapel.getText());
        dialog.setTelepon(tNoTelp.getText());
        dialog.setVisible(true);

        if (dialog.getReturnStatus() != ModalFormGuru.RET_OK) {
            return;
        }

        String nip = dialog.getNIP();
        String nama = dialog.getNamaGuru();
        String mataPelajaran = dialog.getMataPelajaran();
        if (nip.isEmpty() || nama.isEmpty()) {
            views.dialog.info.ModalWarning.showWarning(this, "Validasi", "NIP dan nama guru wajib diisi.");
            return;
        }

        String jenisKelamin;
        if (dialog.getJenisKelamin().equalsIgnoreCase("Laki-Laki")) {
            jenisKelamin = "L";
        } else {
            jenisKelamin = "P";
        }
        String NoTelp = dialog.getTelepon();
        modelGuru ubah = new modelGuru(
                tIdGuru.getText(),
                nip,
                nama,
                jenisKelamin,
                mataPelajaran,
                NoTelp
        );

        if (!ubah.ubah()) {
            views.dialog.info.ModalGagal.showGagal(this, "Gagal", "Gagal mengubah data guru. NIP mungkin sudah digunakan.");
            return;
        }

        views.dialog.info.ModalInformasi.showMessage(this, "Sukses", "Data guru berhasil diperbarui\nNIP: " + nip);
        reset();
        loadTable();
        

    }//GEN-LAST:event_btnEditGuruActionPerformed

    private void btnHapusGuruActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusGuruActionPerformed
        // TODO add your handling code here:
       
        boolean konfirmasi = views.dialog.info.ModalDeletee.showConfirmation(
                this,
                "Konfirmasi Hapus",
                "Yakin ingin menghapus data guru " + tNamaGuru.getText() + "?\nTindakan ini tidak dapat dibatalkan.");
        if (!konfirmasi) {
            return;
        }

        modelGuru guruHapus = new modelGuru(
                tIdGuru.getText(),
                null,
                null,
                null,
                null,
                null);
        if (!guruHapus.hapus()) {
            views.dialog.info.ModalGagal.showGagal(this, "Gagal", "Gagal menghapus data guru.");
            return;
        }

        views.dialog.info.ModalInformasi.showMessage(this, "Sukses", "Data guru berhasil dihapus.");
        reset();
        loadTable();
        

    }//GEN-LAST:event_btnHapusGuruActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnEditGuru;
    private javax.swing.JButton btnHapusGuru;
    private javax.swing.JButton btnTambahGuru;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblHeader;
    private javax.swing.JLabel lblHeader1;
    private javax.swing.JLabel lblIconCari;
    private javax.swing.JLabel lblInfoGuru;
    private javax.swing.JLabel lblJumlahGuru;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JTextField tCariGuru;
    private javax.swing.JLabel tIdGuru;
    private javax.swing.JLabel tJk;
    private javax.swing.JLabel tMapel;
    private javax.swing.JLabel tNamaGuru;
    private javax.swing.JLabel tNip;
    private javax.swing.JLabel tNoTelp;
    private javax.swing.JTable tblGuru;
    // End of variables declaration//GEN-END:variables
}
