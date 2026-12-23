/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package views.pengaturan;

import java.util.List;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;
import models.modelPengguna;
import java.util.ArrayList;
import java.util.UUID;
import views.util.StyleTabel;
import views.util.UiStyles;

/**
 *
 * @author Al
 */
public class PenggunaPanel extends javax.swing.JPanel implements views.util.PanelRefreshable {

    private List<modelPengguna> daftarPengguna = new ArrayList<>();
    private final Timer timerPencarian = new Timer(250, event -> loadTable());
    private SwingWorker<List<modelPengguna>, Void> pemuatPengguna;
    private long nomorPermintaanPengguna;
    private boolean pemuatanPenggunaTertunda;

    /**
     * Creates new form PenggunaPanel
     */
    public PenggunaPanel() {
        // siapin tampilan panel pengguna
        initComponents();
        UiStyles.setSvgIconPutih(btnTambahPengguna, "IconPlus.svg");
        UiStyles.setSvgIcon(btnResetSandi, "IconResetSandiNonaktif.svg", "IconResetSandiAktif.svg");
        UiStyles.setSvgIcon(btnHapusPengguna, "IconHapusNonaktif.svg", "IconTrash.svg");
        UiStyles.setSvgIcon(btnEditPengguna, "IconEditNonaktif.svg", "IconEditAktif.svg");
        UiStyles.setSvgIcon(jLabel3, "search.svg");
        timerPencarian.setRepeats(false);
        loadTable();
        buttonAktif(false);
        UiStyles.setRoundedPanel(jPanel10, 0, 0, 0, 0, 32, "#ECEDEB", 1f);
        UiStyles.setPrimaryButton(btnTambahPengguna);

        UiStyles.setSecondaryButton(btnEditPengguna);
        UiStyles.setSecondaryButton(btnResetSandi);
        UiStyles.setDangerButton(btnHapusPengguna);
        UiStyles.setRoundedPanel(jPanel6, 4, 0, 4, 16, 32, "#ECEDEB", 1f);
        UiStyles.setSearchField(tCariPengguna, "Cari nama pengguna…");
        UiStyles.setRoundedPanel(jPanel5, 8, 16, 8, 16, 32, "#ECEDEB", 1f);

        StyleTabel.pasang(jPanel3, tblPengguna, 230, 170, 150, 120);

    }

    void reset() {
        tIdPengguna.setText("");
        tCariPengguna.setText("");
        buttonAktif(false);
        tblPengguna.clearSelection();
    }

    void buttonAktif(boolean enabled) {
        btnEditPengguna.setEnabled(enabled);
        btnHapusPengguna.setEnabled(enabled);
        btnResetSandi.setEnabled(enabled);
    }

    @Override
    public void refreshData() {
        loadTable();
    }

    void loadTable() {
        if (pemuatPengguna != null && !pemuatPengguna.isDone()) {
            pemuatanPenggunaTertunda = true;
            return;
        }
        pemuatanPenggunaTertunda = false;
        String kataKunci = tCariPengguna.getText().trim();
        long nomorPermintaan = ++nomorPermintaanPengguna;
        pemuatPengguna = new SwingWorker<List<modelPengguna>, Void>() {
            @Override
            protected List<modelPengguna> doInBackground() {
                modelPengguna model = new modelPengguna();
                if (kataKunci.isEmpty()) {
                    return model.tampilsemua();
                } else {
                    return model.cariPengguna(kataKunci);
                }
            }

            @Override
            protected void done() {
                if (isCancelled() || nomorPermintaan != nomorPermintaanPengguna) {
                    return;
                }
                if (pemuatanPenggunaTertunda) {
                    pemuatanPenggunaTertunda = false;
                    loadTable();
                    return;
                }
                try {
                    daftarPengguna = get();
                    DefaultTableModel tabel = new DefaultTableModel();
                    tabel.addColumn("Id Pengguna");
                    tabel.addColumn("Nama Lengkap");
                    tabel.addColumn("Username");
                    tabel.addColumn("Role");
                    tabel.addColumn("Status");
                    for (modelPengguna pengguna : daftarPengguna) {
                        Object[] baris = {pengguna.getIdPengguna(), pengguna.getNamaLengkap(),
                            pengguna.getUsername(), pengguna.getRole(), pengguna.getStatus()};
                        tabel.addRow(baris);
                    }
                    tblPengguna.setModel(tabel);
                    tblPengguna.removeColumn(tblPengguna.getColumnModel().getColumn(0));
                    StyleTabel.pasang(jPanel3, tblPengguna, 230, 170, 150, 120);
                    lblInfoJumlahPengguna.setText("Daftar Pengguna (" + daftarPengguna.size() + ")");
                    tblPengguna.clearSelection();
                    tIdPengguna.setText("");
                    tNamaLengkap.setText("");
                    tUsername.setText("");
                    tRole.setText("");
                    tStatus.setText("");
                    lblInfo.setText("Pilih baris pada tabel untuk mengaktifkan aksi.");
                    buttonAktif(false);
                } catch (java.util.concurrent.CancellationException e) {
                    return;
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (java.util.concurrent.ExecutionException e) {
                    models.DatabaseErrorLogger.catat("gagal memuat daftar pengguna", e.getCause());
                    views.dialog.info.ModalGagal.showGagal(PenggunaPanel.this, "Gagal",
                            "Daftar pengguna belum dapat dimuat. Silakan coba lagi.");
                }
            }
        };
        views.util.PanelStartupTracker.lacak(pemuatPengguna);
        pemuatPengguna.execute();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        tIdPengguna = new javax.swing.JLabel();
        tUsername = new javax.swing.JLabel();
        tNamaLengkap = new javax.swing.JLabel();
        tRole = new javax.swing.JLabel();
        tStatus = new javax.swing.JLabel();
        pnlHeader = new javax.swing.JPanel();
        lblHeader = new javax.swing.JLabel();
        lblHeader1 = new javax.swing.JLabel();
        btnTambahPengguna = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        jPanel10 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        lblInfoJumlahPengguna = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        tCariPengguna = new javax.swing.JTextField();
        jPanel4 = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        lblInfo = new javax.swing.JLabel();
        jPanel11 = new javax.swing.JPanel();
        btnHapusPengguna = new javax.swing.JButton();
        btnEditPengguna = new javax.swing.JButton();
        btnResetSandi = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblPengguna = new javax.swing.JTable();

        tIdPengguna.setText("jLabel1");

        tUsername.setText("jLabel1");

        tNamaLengkap.setText("jLabel1");

        tRole.setText("jLabel1");

        tStatus.setText("jLabel1");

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
        lblHeader.setText("Data Pengguna");
        lblHeader.setMaximumSize(new java.awt.Dimension(627, 25));
        lblHeader.setMinimumSize(new java.awt.Dimension(627, 25));
        lblHeader.setPreferredSize(new java.awt.Dimension(627, 25));

        lblHeader1.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        lblHeader1.setForeground(new java.awt.Color(102, 112, 107));
        lblHeader1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHeader1.setText("Kelola akun dan hak akses pengguna aplikasi");
        lblHeader1.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 0, 0));
        lblHeader1.setMaximumSize(new java.awt.Dimension(627, 28));
        lblHeader1.setMinimumSize(new java.awt.Dimension(627, 28));
        lblHeader1.setPreferredSize(new java.awt.Dimension(627, 28));

        btnTambahPengguna.setBackground(new java.awt.Color(20, 77, 50));
        btnTambahPengguna.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnTambahPengguna.setForeground(new java.awt.Color(255, 255, 255));
        btnTambahPengguna.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/Vector.png"))); // NOI18N
        btnTambahPengguna.setText("Tambah Pengguna");
        btnTambahPengguna.setIconTextGap(8);
        btnTambahPengguna.setMargin(new java.awt.Insets(0, 8, 0, 8));
        btnTambahPengguna.setMaximumSize(new java.awt.Dimension(130, 40));
        btnTambahPengguna.setMinimumSize(new java.awt.Dimension(130, 40));
        btnTambahPengguna.setPreferredSize(new java.awt.Dimension(147, 40));
        btnTambahPengguna.addActionListener(this::btnTambahPenggunaActionPerformed);

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lblHeader, javax.swing.GroupLayout.DEFAULT_SIZE, 753, Short.MAX_VALUE)
                    .addComponent(lblHeader1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 28, Short.MAX_VALUE)
                .addComponent(btnTambahPengguna, javax.swing.GroupLayout.PREFERRED_SIZE, 177, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(btnTambahPengguna, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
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

        jPanel10.setBackground(new java.awt.Color(255, 255, 255));
        jPanel10.setLayout(new java.awt.BorderLayout());

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 0, 24));
        jPanel2.setOpaque(false);
        jPanel2.setPreferredSize(new java.awt.Dimension(954, 56));

        lblInfoJumlahPengguna.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        lblInfoJumlahPengguna.setForeground(new java.awt.Color(22, 32, 27));
        lblInfoJumlahPengguna.setText("Daftar Pengguna (6)");

        jPanel6.setBackground(new java.awt.Color(246, 247, 245));
        jPanel6.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 4, 16));
        jPanel6.setPreferredSize(new java.awt.Dimension(256, 32));
        jPanel6.setLayout(new java.awt.BorderLayout());

        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/IconSearchbaru.png"))); // NOI18N
        jLabel3.setPreferredSize(new java.awt.Dimension(36, 16));
        jPanel6.add(jLabel3, java.awt.BorderLayout.LINE_START);

        tCariPengguna.setBackground(new java.awt.Color(246, 247, 245));
        tCariPengguna.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tCariPengguna.setForeground(new java.awt.Color(102, 112, 107));
        tCariPengguna.setHorizontalAlignment(javax.swing.JTextField.LEFT);
        tCariPengguna.setMargin(new java.awt.Insets(0, 0, 0, 0));
        tCariPengguna.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                tCariPenggunaKeyReleased(evt);
            }
        });
        jPanel6.add(tCariPengguna, java.awt.BorderLayout.CENTER);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(lblInfoJumlahPengguna)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 521, Short.MAX_VALUE)
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblInfoJumlahPengguna, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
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
        lblInfo.setText("Pilih baris pada tabel untuk mengaktifkan aksi.");
        lblInfo.setPreferredSize(new java.awt.Dimension(500, 19));
        jPanel5.add(lblInfo, java.awt.BorderLayout.LINE_START);

        jPanel11.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 4, 0));
        jPanel11.setOpaque(false);
        jPanel11.setPreferredSize(new java.awt.Dimension(343, 39));
        jPanel11.setLayout(new java.awt.BorderLayout(8, 8));

        btnHapusPengguna.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnHapusPengguna.setForeground(new java.awt.Color(231, 0, 11));
        btnHapusPengguna.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/Vectorbaru.png"))); // NOI18N
        btnHapusPengguna.setText("Hapus");
        btnHapusPengguna.setIconTextGap(8);
        btnHapusPengguna.setMargin(new java.awt.Insets(0, 0, 0, 0));
        btnHapusPengguna.setPreferredSize(new java.awt.Dimension(103, 21));
        btnHapusPengguna.addActionListener(this::btnHapusPenggunaActionPerformed);
        jPanel11.add(btnHapusPengguna, java.awt.BorderLayout.LINE_END);

        btnEditPengguna.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnEditPengguna.setForeground(new java.awt.Color(13, 59, 38));
        btnEditPengguna.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/imagedhea_IconEdit.png"))); // NOI18N
        btnEditPengguna.setText("Edit");
        btnEditPengguna.setIconTextGap(8);
        btnEditPengguna.setMargin(new java.awt.Insets(0, 0, 0, 0));
        btnEditPengguna.setPreferredSize(new java.awt.Dimension(86, 21));
        btnEditPengguna.addActionListener(this::btnEditPenggunaActionPerformed);
        jPanel11.add(btnEditPengguna, java.awt.BorderLayout.LINE_START);

        btnResetSandi.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnResetSandi.setForeground(new java.awt.Color(13, 59, 38));
        btnResetSandi.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/imagedhea_IconEdit.png"))); // NOI18N
        btnResetSandi.setText("Reset Sandi");
        btnResetSandi.setIconTextGap(8);
        btnResetSandi.setMargin(new java.awt.Insets(0, 0, 0, 0));
        btnResetSandi.setPreferredSize(new java.awt.Dimension(86, 21));
        btnResetSandi.addActionListener(this::btnResetSandiActionPerformed);
        jPanel11.add(btnResetSandi, java.awt.BorderLayout.CENTER);

        jPanel5.add(jPanel11, java.awt.BorderLayout.LINE_END);

        jPanel4.add(jPanel5, java.awt.BorderLayout.PAGE_START);

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 0, 0, 0));
        jPanel3.setOpaque(false);
        jPanel3.setLayout(new java.awt.BorderLayout());

        jScrollPane1.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 12)); // NOI18N

        tblPengguna.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tblPengguna.setForeground(new java.awt.Color(22, 32, 27));
        tblPengguna.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {"197805102005011", "Nur Hidayati, S.Pd", "P", "Bahasa Indonesia", "&A"},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "NIP", "Nama Guru", "L/P", "Mata Pelajaran", "Wali Kelas"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblPengguna.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_ALL_COLUMNS);
        tblPengguna.setFocusable(false);
        tblPengguna.setGridColor(new java.awt.Color(236, 237, 235));
        tblPengguna.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblPengguna.setShowGrid(false);
        tblPengguna.setShowHorizontalLines(true);
        tblPengguna.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblPenggunaMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblPengguna);

        jPanel3.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        jPanel4.add(jPanel3, java.awt.BorderLayout.CENTER);

        jPanel10.add(jPanel4, java.awt.BorderLayout.CENTER);

        jPanel1.add(jPanel10, "card2");

        add(jPanel1, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void tblPenggunaMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblPenggunaMouseClicked
        // TODO add your handling code here:
        int baris = tblPengguna.getSelectedRow();
        if (baris < 0) {
            return;
        }

        int barisModel = tblPengguna.convertRowIndexToModel(baris);
        javax.swing.table.TableModel model = tblPengguna.getModel();
        String id = model.getValueAt(barisModel, 0).toString();
        String nama = model.getValueAt(barisModel, 1).toString();
        String username = model.getValueAt(barisModel, 2).toString();
        String role = model.getValueAt(barisModel, 3).toString();
        String status = model.getValueAt(barisModel, 4).toString();

        tIdPengguna.setText(id);
        tNamaLengkap.setText(nama);
        tUsername.setText(username);
        tRole.setText(role);
        tStatus.setText(status);
        
        lblInfo.setText("Terpilih: " + nama);
        buttonAktif(true);


    }//GEN-LAST:event_tblPenggunaMouseClicked

    private void btnTambahPenggunaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahPenggunaActionPerformed
        // TODO add your handling code here:
        java.awt.Frame parentFrame = (java.awt.Frame) javax.swing.SwingUtilities.getWindowAncestor(this);
        views.dialog.ModalFormPengguna dialog = new views.dialog.ModalFormPengguna(parentFrame, true);
        dialog.setVisible(true);

        if (dialog.getReturnStatus() != views.dialog.ModalFormPengguna.RET_OK) {
            return;
        }

        String nama = dialog.getNamaLengkap();
        String username = dialog.getUsername();
        String password = dialog.getPassword();
        String role = dialog.getRole();
        String status = dialog.getStatus();

        if (nama.isEmpty() || username.isEmpty() || password.isEmpty()) {
            views.dialog.info.ModalWarning.showWarning(this, "Validasi", "Nama, username, dan kata sandi wajib diisi");
            return;
        }

        modelPengguna baru = new modelPengguna(
                UUID.randomUUID().toString(),
                username,
                password,
                nama,
                null,
                null,
                role,
                status,
                null
        );

        if (!baru.tambah()) {
            views.dialog.info.ModalGagal.showGagal(this, "Gagal", "Gagal menambahkan pengguna. Username mungkin sudah digunakan.");
            return;
        }

        views.dialog.info.ModalInformasi.showMessage(this, "Sukses", "Pengguna berhasil ditambahkan\nUsername: " + username);
        reset();
        loadTable();
        


    }//GEN-LAST:event_btnTambahPenggunaActionPerformed

    private void btnEditPenggunaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditPenggunaActionPerformed
        // TODO add your handling code here:
        if (tIdPengguna.getText().isEmpty()) {
            views.dialog.info.ModalWarning.showWarning(this, "Peringatan", "Pilih pengguna terlebih dahulu dari tabel");
            return;
        }

        java.awt.Frame parentFrame = (java.awt.Frame) javax.swing.SwingUtilities.getWindowAncestor(this);


        modelPengguna lama = daftarPengguna.get(tblPengguna.convertRowIndexToModel(tblPengguna.getSelectedRow())); //mengambil daftarPengguna sesuai baris yg dipilih

        views.dialog.ModalFormPengguna dialog = new views.dialog.ModalFormPengguna(parentFrame, true);
        dialog.setModeEdit(true);

        dialog.setNamaLengkap(tNamaLengkap.getText());
        dialog.setUsername(tUsername.getText());
        dialog.setRole(tRole.getText());
        dialog.setStatus(tStatus.getText());
        dialog.setVisible(true);

        if (dialog.getReturnStatus() == views.dialog.ModalFormPengguna.RET_OK) {

            String nama = dialog.getNamaLengkap();
            String username = dialog.getUsername();
            String role = dialog.getRole();
            String status = dialog.getStatus();
            String passwordBaru = dialog.getPassword();

            if (nama.isEmpty() || username.isEmpty()) {
                views.dialog.info.ModalWarning.showWarning(this, "Validasi", "Nama lengkap dan username wajib diisi");
                return;
            }

            modelPengguna ubah = new modelPengguna(
                    tIdPengguna.getText(),
                    username,
                    passwordBaru,
                    nama,
                    lama.getEmail(),
                    lama.getNoTelepon(),
                    role,
                    status,
                    lama.getDibuatPada());

            if (!ubah.ubah()) {
                views.dialog.info.ModalGagal.showGagal(this, "Gagal", "Gagal mengubah pengguna. Username mungkin sudah digunakan.");
                return;
            }

            if (models.session.idPengguna != null
                    && models.session.idPengguna.equals(tIdPengguna.getText())) {
                models.session.username = username;
                models.session.namalengkap = nama;
                models.session.role = role;
                models.session.status = status;
                java.awt.Window window = javax.swing.SwingUtilities.getWindowAncestor(this);
                if (window instanceof views.MainFrame) {
                    ((views.MainFrame) window).perbaruiProfilHeader();
                }
            }

            views.dialog.info.ModalInformasi.showMessage(this, "Sukses", "Pengguna berhasil diubah\nUsername: " + username);
            reset();
            loadTable();
        }
    }//GEN-LAST:event_btnEditPenggunaActionPerformed

    private void btnHapusPenggunaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusPenggunaActionPerformed

        
        boolean konfirmasiHapus = views.dialog.info.ModalDeletee.showConfirmation(
                this,
                "Konfirmasi Hapus",
                "Yakin ingin menghapus data " + tNamaLengkap.getText() + " (@" + tUsername.getText() + ")?\n"
                + "Tindakan ini tidak dapat dibatalkan.");

        if (konfirmasiHapus) {
            modelPengguna penggunaHapus = new modelPengguna(
                    tIdPengguna.getText(),
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null);

            if (!penggunaHapus.hapus()) {
                views.dialog.info.ModalGagal.showGagal(this, "Gagal", "Gagal menghapus data pengguna");
                return;
            }
            views.dialog.info.ModalInformasi.showMessage(this, "Sukses", "Data pengguna berhasil dihapus");
            reset();
            loadTable();
        }
    }//GEN-LAST:event_btnHapusPenggunaActionPerformed

    private void btnResetSandiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetSandiActionPerformed
        // TODO add your handling code here:

        modelPengguna lama = daftarPengguna.get(tblPengguna.convertRowIndexToModel(tblPengguna.getSelectedRow()));

        java.awt.Frame parentFrame = (java.awt.Frame) javax.swing.SwingUtilities.getWindowAncestor(this);
        views.dialog.ModalResetSandi dialog = new views.dialog.ModalResetSandi(parentFrame, true);
        dialog.setLocationRelativeTo(parentFrame);
        dialog.setVisible(true);

        if (dialog.getReturnStatus() != views.dialog.ModalResetSandi.RET_OK) {
            return;
        }

        String passwordBaru = dialog.getSandiBaru();
        if (passwordBaru.isEmpty()) {
            views.dialog.info.ModalWarning.showWarning(this, "Peringatan", "Sandi baru wajib diisi");
            return;
        }

        modelPengguna pengguna = new modelPengguna(
                tIdPengguna.getText(),
                tUsername.getText(),
                passwordBaru,
                tNamaLengkap.getText(),
                lama.getEmail(),
                lama.getNoTelepon(),
                tRole.getText(),
                tStatus.getText(),
                lama.getDibuatPada());

        if (!pengguna.ubah()) {
            views.dialog.info.ModalGagal.showGagal(this, "Gagal", "Gagal mereset password");
            return;
        }

        views.dialog.info.ModalInformasi.showMessage(this, "Sukses", "Password berhasil direset untuk " + tNamaLengkap.getText());
        reset();
        loadTable();
    }//GEN-LAST:event_btnResetSandiActionPerformed

    private void tCariPenggunaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tCariPenggunaKeyReleased
        timerPencarian.restart();
    }//GEN-LAST:event_tCariPenggunaKeyReleased


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnEditPengguna;
    private javax.swing.JButton btnHapusPengguna;
    private javax.swing.JButton btnResetSandi;
    private javax.swing.JButton btnTambahPengguna;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblHeader;
    private javax.swing.JLabel lblHeader1;
    private javax.swing.JLabel lblInfo;
    private javax.swing.JLabel lblInfoJumlahPengguna;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JTextField tCariPengguna;
    private javax.swing.JLabel tIdPengguna;
    private javax.swing.JLabel tNamaLengkap;
    private javax.swing.JLabel tRole;
    private javax.swing.JLabel tStatus;
    private javax.swing.JLabel tUsername;
    private javax.swing.JTable tblPengguna;
    // End of variables declaration//GEN-END:variables
}
