/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package views.ppdb;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import models.modelPendaftar;
import models.modelPeriodePPDB;
import views.util.UiStyles;

/**
 *
 * @author Al
 */
public class DetailVerifikasiPanel extends javax.swing.JPanel {

    private String[] dataPendaftarTerpilih;

    /**
     * Creates new form DetailVerifikasiPanel
     */
    public DetailVerifikasiPanel() {
        // siapin tampilan panel detail verifikasi
        initComponents();
        UiStyles.setSecondaryButton(btnKembaliKeDaftar);
        UiStyles.setSecondaryButton(btnUbah);
        UiStyles.setPrimaryButton(btnSimpan);
         
        UiStyles.setComboBoxStyle(cStatus);
         
        UiStyles.setSvgIcon(btnKembaliKeDaftar, "iconKembali.svg");
        perbaruiBadgeStatus();
    }

    // Menampilkan data pendaftar dan mengatur tombol berdasarkan kondisi penyimpanan.
    public void tampilkanDataPendaftar(String[] dataPendaftar) {
        dataPendaftarTerpilih = dataPendaftar;

        tTanggalDaftar.setText(dataPendaftar[2]);
        tNamaLengkap.setText(dataPendaftar[3]);
        tNisn.setText(dataPendaftar[4]);
        tJenisKelamin.setText(dataPendaftar[5]);
        tTempatLahir.setText(dataPendaftar[6]);
        tTanggalLahir.setText(dataPendaftar[7]);
        tAnakKe.setText(dataPendaftar[8]);
        tJumlahSaudara.setText(dataPendaftar[9]);
        tAlamat.setText(dataPendaftar[10]);
        tNamaIbu.setText(dataPendaftar[11]);
        tNamaBapak.setText(dataPendaftar[12]);
        tAgama.setText(dataPendaftar[13]);
        tPendidikanIbu.setText(dataPendaftar[14]);
        tPendidikanBapak.setText(dataPendaftar[15]);
        tPenghasilanOrangTua.setText(dataPendaftar[16]);
        tPekerjaanIbu.setText(dataPendaftar[17]);
        tPekerjaanBapak.setText(dataPendaftar[18]);
        tNoTelepon.setText(dataPendaftar[19]);
        tAlamatOrangTua.setText(dataPendaftar[20]);
        tDariSD.setText(dataPendaftar[21]);
        tAlamatSekolah.setText(dataPendaftar[22]);
        lblHeader1.setText(dataPendaftar[0] + " — " + dataPendaftar[4]);
        if (dataPendaftar.length > 23) {
            tCatatan.setText(dataPendaftar[23]);
        } else {
            tCatatan.setText("");
        }
        cStatus.setSelectedItem(ubahStatusMenjadiLabel(dataPendaftar[0]));
        boolean sudahTersimpan = false;
        if (dataPendaftar.length > 24) {
            sudahTersimpan = "TERSIMPAN".equals(dataPendaftar[24]);
        }
        btnSimpan.setEnabled(!sudahTersimpan);
        btnUbah.setEnabled(sudahTersimpan);
        perbaruiBadgeStatus();
    }

    // memperbarui tulisan dan warna badge sesuai pilihan status
    private void perbaruiBadgeStatus() {
        String statusDipilih = "Menunggu";
        if (cStatus.getSelectedItem() != null) {
            statusDipilih = cStatus.getSelectedItem().toString();
        }
        txtBadgeStatus.setText(statusDipilih);

        if (statusDipilih.equals("Diterima")) {
            badgeStatus.setBackground(java.awt.Color.decode("#D9EEE1"));
            txtBadgeStatus.setForeground(java.awt.Color.decode("#144D32"));
        } else if (statusDipilih.equals("Ditolak")) {
            badgeStatus.setBackground(java.awt.Color.decode("#FEF2F2"));
            txtBadgeStatus.setForeground(java.awt.Color.decode("#B91C1C"));
        } else if (statusDipilih.equals("Terverifikasi")) {
            badgeStatus.setBackground(java.awt.Color.decode("#EFF6FF"));
            txtBadgeStatus.setForeground(java.awt.Color.decode("#1D4ED8"));
        } else {
            badgeStatus.setBackground(java.awt.Color.decode("#F3F4F6"));
            txtBadgeStatus.setForeground(java.awt.Color.decode("#52525B"));
        }
    }

    // mengubah nilai status database menjadi tulisan untuk tampilan
    private String ubahStatusMenjadiLabel(String statusDatabase) {
        if ("Diterima".equals(statusDatabase)
                || "Ditolak".equals(statusDatabase)
                || "Terverifikasi".equals(statusDatabase)) {
            return statusDatabase;
        }
        return "Menunggu";
    }

    // Memindahkan data yang tampil di panel ke objek model untuk disimpan.
    private modelPendaftar ambilDataPendaftar() {
        modelPendaftar data = new modelPendaftar();
        data.setIdPendaftar(UUID.randomUUID().toString());
        data.setIdPeriode(dataPendaftarTerpilih[1]);
        String tanggaldaftar = dataPendaftarTerpilih[2];

        DateTimeFormatter asal = DateTimeFormatter.ofPattern("dd/MM/yyyy H:mm:ss");
        String tanggalSql = LocalDate.parse(tanggaldaftar, asal).toString();

        data.setTanggalDaftar(tanggalSql);
        data.setNamaLengkap(tNamaLengkap.getText().trim());
        data.setNisn(tNisn.getText().trim());
        String jk = tJenisKelamin.getText().trim();

        if (jk.equalsIgnoreCase("Perempuan")) {
            data.setJenisKelamin("P");
        } else if (jk.equalsIgnoreCase("Laki-laki")) {
            data.setJenisKelamin("L");
        }
        data.setTempatLahir(tTempatLahir.getText().trim());
        String tgl = tTanggalLahir.getText().trim();
        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        data.setTanggalLahir(LocalDate.parse(tgl, format).toString());
        data.setAnakKe(tAnakKe.getText().trim());
        data.setJumlahSaudara(tJumlahSaudara.getText().trim());
        data.setAlamat(tAlamat.getText().trim());
        data.setAgama(tAgama.getText().trim());
        data.setNamaIbu(tNamaIbu.getText().trim());
        data.setNamaBapak(tNamaBapak.getText().trim());
        data.setPendidikanIbu(tPendidikanIbu.getText().trim());
        data.setPendidikanBapak(tPendidikanBapak.getText().trim());
        data.setPenghasilan(tPenghasilanOrangTua.getText().trim());
        data.setPekerjaanIbu(tPekerjaanIbu.getText().trim());
        data.setPekerjaanBapak(tPekerjaanBapak.getText().trim());
        data.setNoTeleponOrangTua(tNoTelepon.getText().trim());
        data.setAlamatOrangTua(tAlamatOrangTua.getText().trim());
        data.setNamaSekolah(tDariSD.getText().trim());
        data.setAlamatSekolah(tAlamatSekolah.getText().trim());
        data.setStatus(cStatus.getSelectedItem().toString());
        data.setCatatanVerifikasi(tCatatan.getText().trim());
        return data;
    }

    // Memperbarui tampilan dan daftar pendaftar setelah model berhasil menyimpan data.
    private void perbaruiSetelahSimpan(modelPendaftar data) {
        dataPendaftarTerpilih[0] = data.getStatus();
        dataPendaftarTerpilih[23] = data.getCatatanVerifikasi();
        dataPendaftarTerpilih[24] = "TERSIMPAN";
        btnSimpan.setEnabled(false);
        btnUbah.setEnabled(true);
        cStatus.setSelectedItem(ubahStatusMenjadiLabel(data.getStatus()));
        perbaruiBadgeStatus();

        java.awt.Window window = javax.swing.SwingUtilities.getWindowAncestor(this);
        if (window instanceof views.MainFrame) {
            ((views.MainFrame) window).perbaruiStatusPendaftar(
                    data.getStatus(), data.getCatatanVerifikasi());
        }

        views.dialog.info.ModalInformasi.showMessage(
                this, "Berhasil", "Data pendaftar berhasil disimpan");
    }

    // Menyimpan data lengkap jika pendaftar belum ada di database.
    private void tambahPendaftar() {
        if (dataPendaftarTerpilih == null) {
            views.dialog.info.ModalWarning.showWarning(
                    this, "Peringatan", "Pilih data pendaftar terlebih dahulu");
            return;
        }

        modelPendaftar data = ambilDataPendaftar();
        
        // Validasi kuota jika status adalah "Diterima"
        if ("Diterima".equals(data.getStatus())) {
            // Ambil data periode PPDB
            modelPeriodePPDB periode = new modelPeriodePPDB().ambilPeriodeById(data.getIdPeriode());
            if (periode == null) {
                views.dialog.info.ModalWarning.showWarning(
                        this, "Peringatan", "Data periode PPDB tidak ditemukan");
                return;
            }
            
            // Hitung jumlah pendaftar yang sudah diterima
            int jumlahDiterima = new modelPendaftar().hitungJumlahDiterima(data.getIdPeriode());
            int kuota = periode.getKuota();
            
            // Cek apakah kuota sudah penuh
            if (jumlahDiterima >= kuota) {
                views.dialog.info.ModalWarning.showWarning(
                        this, "Kuota Penuh", 
                        "Kuota PPDB sudah penuh (" + jumlahDiterima + "/" + kuota + "). " +
                        "Tidak dapat menerima pendaftar baru.");
                return;
            }
            
            // Peringatan jika mendekati kuota penuh
            if (jumlahDiterima >= kuota - 5) {
                int sisa = kuota - jumlahDiterima;
                views.dialog.info.ModalWarning.showWarning(
                        this, "Peringatan Kuota", 
                        "Kuota hampir penuh! Sisa kuota: " + sisa + " dari " + kuota);
            }
        }
        
        if (data.tambah()) {
            perbaruiSetelahSimpan(data);
        }
    }

    // Menyimpan status dan catatan saja jika pendaftar sudah ada di database.
    private void ubahVerifikasi() {
        if (dataPendaftarTerpilih == null) {
            views.dialog.info.ModalWarning.showWarning(
                    this, "Peringatan", "Pilih data pendaftar terlebih dahulu");
            return;
        }

        modelPendaftar data = ambilDataPendaftar();
        String statusLama = dataPendaftarTerpilih[0];
        String statusBaru = data.getStatus();
        
        // Validasi kuota jika status diubah menjadi "Diterima" (dari status lain)
        if ("Diterima".equals(statusBaru) && !"Diterima".equals(statusLama)) {
            // Ambil data periode PPDB
            modelPeriodePPDB periode = new modelPeriodePPDB().ambilPeriodeById(data.getIdPeriode());
            if (periode == null) {
                views.dialog.info.ModalWarning.showWarning(
                        this, "Peringatan", "Data periode PPDB tidak ditemukan");
                return;
            }
            
            // Hitung jumlah pendaftar yang sudah diterima
            int jumlahDiterima = new modelPendaftar().hitungJumlahDiterima(data.getIdPeriode());
            int kuota = periode.getKuota();
            
            // Cek apakah kuota sudah penuh
            if (jumlahDiterima >= kuota) {
                views.dialog.info.ModalWarning.showWarning(
                        this, "Kuota Penuh", 
                        "Kuota PPDB sudah penuh (" + jumlahDiterima + "/" + kuota + "). " +
                        "Tidak dapat menerima pendaftar baru.");
                return;
            }
            
            // Peringatan jika mendekati kuota penuh
            if (jumlahDiterima >= kuota - 5) {
                int sisa = kuota - jumlahDiterima;
                views.dialog.info.ModalWarning.showWarning(
                        this, "Peringatan Kuota", 
                        "Kuota hampir penuh! Sisa kuota: " + sisa + " dari " + kuota);
            }
        }
        
        if (data.ubah()) {
            perbaruiSetelahSimpan(data);
        }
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
        btnKembaliKeDaftar = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        btnSimpan = new javax.swing.JButton();
        btnUbah = new javax.swing.JButton();
        jPanel5 = new javax.swing.JPanel();
        jPanel6 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        jPanel8 = new javax.swing.JPanel();
        badgeStatus = new javax.swing.JPanel();
        txtBadgeStatus = new javax.swing.JLabel();
        jPanel9 = new javax.swing.JPanel();
        jPanel10 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        cStatus = new javax.swing.JComboBox<>();
        jPanel11 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tCatatan = new javax.swing.JTextArea();
        jPanel3 = new javax.swing.JPanel();
        jPanel13 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        jPanel14 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jPanel15 = new javax.swing.JPanel();
        jPanel16 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        jPanel19 = new javax.swing.JPanel();
        jPanel20 = new javax.swing.JPanel();
        jPanel24 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        tNamaLengkap = new javax.swing.JTextField();
        jPanel27 = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        tNisn = new javax.swing.JTextField();
        jPanel28 = new javax.swing.JPanel();
        jLabel9 = new javax.swing.JLabel();
        tJenisKelamin = new javax.swing.JTextField();
        jPanel29 = new javax.swing.JPanel();
        jPanel30 = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();
        tTempatLahir = new javax.swing.JTextField();
        jPanel31 = new javax.swing.JPanel();
        jLabel11 = new javax.swing.JLabel();
        tTanggalLahir = new javax.swing.JTextField();
        jPanel32 = new javax.swing.JPanel();
        jLabel12 = new javax.swing.JLabel();
        tAnakKe = new javax.swing.JTextField();
        jPanel33 = new javax.swing.JPanel();
        jPanel34 = new javax.swing.JPanel();
        jLabel13 = new javax.swing.JLabel();
        tJumlahSaudara = new javax.swing.JTextField();
        jPanel36 = new javax.swing.JPanel();
        jLabel15 = new javax.swing.JLabel();
        tTanggalDaftar = new javax.swing.JTextField();
        jPanel37 = new javax.swing.JPanel();
        jPanel38 = new javax.swing.JPanel();
        jLabel16 = new javax.swing.JLabel();
        tAlamat = new javax.swing.JTextField();
        jPanel18 = new javax.swing.JPanel();
        jLabel17 = new javax.swing.JLabel();
        jPanel21 = new javax.swing.JPanel();
        jPanel22 = new javax.swing.JPanel();
        jPanel25 = new javax.swing.JPanel();
        jLabel18 = new javax.swing.JLabel();
        tNamaIbu = new javax.swing.JTextField();
        jPanel39 = new javax.swing.JPanel();
        jLabel19 = new javax.swing.JLabel();
        tNamaBapak = new javax.swing.JTextField();
        jPanel40 = new javax.swing.JPanel();
        jLabel20 = new javax.swing.JLabel();
        tAgama = new javax.swing.JTextField();
        jPanel41 = new javax.swing.JPanel();
        jPanel42 = new javax.swing.JPanel();
        jLabel21 = new javax.swing.JLabel();
        tPendidikanIbu = new javax.swing.JTextField();
        jPanel43 = new javax.swing.JPanel();
        jLabel22 = new javax.swing.JLabel();
        tPendidikanBapak = new javax.swing.JTextField();
        jPanel44 = new javax.swing.JPanel();
        jLabel23 = new javax.swing.JLabel();
        tPenghasilanOrangTua = new javax.swing.JTextField();
        jPanel45 = new javax.swing.JPanel();
        jPanel46 = new javax.swing.JPanel();
        jLabel24 = new javax.swing.JLabel();
        tPekerjaanIbu = new javax.swing.JTextField();
        jPanel47 = new javax.swing.JPanel();
        jLabel25 = new javax.swing.JLabel();
        tPekerjaanBapak = new javax.swing.JTextField();
        jPanel48 = new javax.swing.JPanel();
        jLabel26 = new javax.swing.JLabel();
        tNoTelepon = new javax.swing.JTextField();
        jPanel49 = new javax.swing.JPanel();
        jPanel50 = new javax.swing.JPanel();
        jLabel27 = new javax.swing.JLabel();
        tAlamatOrangTua = new javax.swing.JTextField();
        jPanel17 = new javax.swing.JPanel();
        jPanel23 = new javax.swing.JPanel();
        jLabel28 = new javax.swing.JLabel();
        jPanel51 = new javax.swing.JPanel();
        jLabel29 = new javax.swing.JLabel();
        tDariSD = new javax.swing.JTextField();
        jPanel52 = new javax.swing.JPanel();
        jLabel30 = new javax.swing.JLabel();
        tAlamatSekolah = new javax.swing.JTextField();

        setLayout(new java.awt.BorderLayout());

        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 16, 0));
        pnlHeader.setMinimumSize(new java.awt.Dimension(958, 69));
        pnlHeader.setOpaque(false);

        lblHeader.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 20)); // NOI18N
        lblHeader.setForeground(new java.awt.Color(22, 32, 27));
        lblHeader.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHeader.setText("Detail & Verifikasi Pendaftar");
        lblHeader.setMaximumSize(new java.awt.Dimension(627, 25));
        lblHeader.setMinimumSize(new java.awt.Dimension(627, 25));
        lblHeader.setPreferredSize(new java.awt.Dimension(627, 25));

        lblHeader1.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        lblHeader1.setForeground(new java.awt.Color(102, 112, 107));
        lblHeader1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHeader1.setText("PPDB-0001 — Rifqi Maulana Yusuf");
        lblHeader1.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 0, 0));
        lblHeader1.setMaximumSize(new java.awt.Dimension(627, 28));
        lblHeader1.setMinimumSize(new java.awt.Dimension(627, 28));
        lblHeader1.setPreferredSize(new java.awt.Dimension(627, 28));

        btnKembaliKeDaftar.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnKembaliKeDaftar.setForeground(new java.awt.Color(20, 77, 50));
        btnKembaliKeDaftar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/downloadIcon.png"))); // NOI18N
        btnKembaliKeDaftar.setText("Kembali ke Daftar");
        btnKembaliKeDaftar.setIconTextGap(8);
        btnKembaliKeDaftar.setMargin(new java.awt.Insets(0, 8, 0, 8));
        btnKembaliKeDaftar.setMaximumSize(new java.awt.Dimension(130, 40));
        btnKembaliKeDaftar.setMinimumSize(new java.awt.Dimension(130, 40));
        btnKembaliKeDaftar.setPreferredSize(new java.awt.Dimension(147, 40));
        btnKembaliKeDaftar.addActionListener(this::btnKembaliKeDaftarActionPerformed);

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lblHeader, javax.swing.GroupLayout.DEFAULT_SIZE, 727, Short.MAX_VALUE)
                    .addComponent(lblHeader1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnKembaliKeDaftar, javax.swing.GroupLayout.PREFERRED_SIZE, 166, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(btnKembaliKeDaftar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlHeaderLayout.createSequentialGroup()
                        .addComponent(lblHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, 0)
                        .addComponent(lblHeader1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(0, 0, Short.MAX_VALUE))
        );

        add(pnlHeader, java.awt.BorderLayout.PAGE_START);

        jPanel1.setOpaque(false);
        jPanel1.setLayout(new java.awt.BorderLayout(16, 16));

        jPanel2.setOpaque(false);
        jPanel2.setPreferredSize(new java.awt.Dimension(308, 513));
        jPanel2.setLayout(new java.awt.BorderLayout(16, 16));

        jPanel4.setPreferredSize(new java.awt.Dimension(308, 40));
        jPanel4.setLayout(new java.awt.GridLayout(1, 2, 8, 8));

        btnSimpan.setBackground(new java.awt.Color(20, 77, 50));
        btnSimpan.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnSimpan.setForeground(new java.awt.Color(255, 255, 255));
        btnSimpan.setText("Simpan");
        btnSimpan.addActionListener(this::btnSimpanActionPerformed);
        jPanel4.add(btnSimpan);

        btnUbah.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnUbah.setForeground(new java.awt.Color(20, 77, 50));
        btnUbah.setText("Ubah");
        btnUbah.addActionListener(this::btnUbahActionPerformed);
        jPanel4.add(btnUbah);

        jPanel2.add(jPanel4, java.awt.BorderLayout.PAGE_END);

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));
        jPanel5.setLayout(new java.awt.BorderLayout());

        jPanel6.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 0, 24));
        jPanel6.setOpaque(false);
        jPanel6.setPreferredSize(new java.awt.Dimension(308, 40));
        jPanel6.setLayout(new java.awt.CardLayout());

        jLabel1.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        jLabel1.setText("Status Saat Ini");
        jPanel6.add(jLabel1, "card2");

        jPanel5.add(jPanel6, java.awt.BorderLayout.PAGE_START);

        jPanel7.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 16, 24));
        jPanel7.setOpaque(false);
        jPanel7.setLayout(new java.awt.BorderLayout());

        jPanel8.setOpaque(false);
        jPanel8.setPreferredSize(new java.awt.Dimension(260, 27));
        jPanel8.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 0, 0));

        badgeStatus.setBackground(new java.awt.Color(217, 238, 225));
        badgeStatus.setPreferredSize(new java.awt.Dimension(82, 26));
        badgeStatus.setLayout(new java.awt.CardLayout());

        txtBadgeStatus.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        txtBadgeStatus.setText("Diterima");
        badgeStatus.add(txtBadgeStatus, "card2");

        jPanel8.add(badgeStatus);

        jPanel7.add(jPanel8, java.awt.BorderLayout.PAGE_START);

        jPanel9.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 0, 0, 0));
        jPanel9.setOpaque(false);
        jPanel9.setLayout(new java.awt.BorderLayout(8, 8));

        jPanel10.setOpaque(false);
        jPanel10.setPreferredSize(new java.awt.Dimension(260, 72));
        jPanel10.setLayout(new java.awt.BorderLayout(8, 8));

        jLabel2.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel2.setText("Ubah Status");
        jPanel10.add(jLabel2, java.awt.BorderLayout.PAGE_START);

        cStatus.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        cStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Menunggu", "Terverifikasi", "Diterima", "Ditolak" }));
        cStatus.addHierarchyListener(this::cStatusHierarchyChanged);
        cStatus.addPropertyChangeListener(this::cStatusPropertyChange);
        jPanel10.add(cStatus, java.awt.BorderLayout.CENTER);

        jPanel9.add(jPanel10, java.awt.BorderLayout.PAGE_START);

        jPanel11.setOpaque(false);
        jPanel11.setLayout(new java.awt.BorderLayout(8, 8));

        jLabel4.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel4.setText("Catatan Verifikasi");
        jLabel4.setPreferredSize(new java.awt.Dimension(91, 24));
        jPanel11.add(jLabel4, java.awt.BorderLayout.PAGE_START);

        tCatatan.setColumns(20);
        tCatatan.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tCatatan.setLineWrap(true);
        tCatatan.setRows(5);
        tCatatan.setText("Tambahkan Catatan...");
        tCatatan.setMargin(new java.awt.Insets(8, 8, 8, 8));
        jScrollPane1.setViewportView(tCatatan);

        jPanel11.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        jPanel9.add(jPanel11, java.awt.BorderLayout.CENTER);

        jPanel7.add(jPanel9, java.awt.BorderLayout.CENTER);

        jPanel5.add(jPanel7, java.awt.BorderLayout.CENTER);

        jPanel2.add(jPanel5, java.awt.BorderLayout.CENTER);

        jPanel1.add(jPanel2, java.awt.BorderLayout.LINE_END);

        jPanel3.setOpaque(false);
        jPanel3.setLayout(new java.awt.BorderLayout());

        jPanel13.setBackground(new java.awt.Color(255, 255, 255));
        jPanel13.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 0, 24));
        jPanel13.setPreferredSize(new java.awt.Dimension(634, 40));
        jPanel13.setLayout(new java.awt.CardLayout());

        jLabel5.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        jLabel5.setText("Data Pendaftar");
        jPanel13.add(jLabel5, "card2");

        jPanel3.add(jPanel13, java.awt.BorderLayout.PAGE_START);

        jPanel14.setBackground(new java.awt.Color(255, 255, 255));
        jPanel14.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 24, 16));
        jPanel14.setLayout(new java.awt.CardLayout());

        jScrollPane2.setBackground(new java.awt.Color(255, 255, 255));
        jScrollPane2.setBorder(null);
        jScrollPane2.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        jScrollPane2.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);

        jPanel15.setBackground(new java.awt.Color(255, 255, 255));
        jPanel15.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 4, 8));
        jPanel15.setMaximumSize(new java.awt.Dimension(32767, 912));
        jPanel15.setMinimumSize(new java.awt.Dimension(100, 912));
        jPanel15.setPreferredSize(new java.awt.Dimension(583, 912));
        jPanel15.setLayout(new java.awt.BorderLayout(24, 24));

        jPanel16.setOpaque(false);
        jPanel16.setPreferredSize(new java.awt.Dimension(583, 376));
        jPanel16.setLayout(new java.awt.BorderLayout(8, 16));

        jLabel6.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 14)); // NOI18N
        jLabel6.setText("DATA SISWA");
        jPanel16.add(jLabel6, java.awt.BorderLayout.PAGE_START);

        jPanel19.setOpaque(false);
        jPanel19.setLayout(new java.awt.GridLayout(4, 0, 16, 16));

        jPanel20.setBackground(new java.awt.Color(255, 255, 255));
        jPanel20.setOpaque(false);
        jPanel20.setLayout(new java.awt.GridLayout(1, 3, 16, 16));

        jPanel24.setBackground(new java.awt.Color(255, 255, 255));
        jPanel24.setLayout(new java.awt.BorderLayout(8, 8));

        jLabel7.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel7.setText("Nama Lengkap");
        jLabel7.setPreferredSize(new java.awt.Dimension(37, 24));
        jPanel24.add(jLabel7, java.awt.BorderLayout.PAGE_START);

        tNamaLengkap.setEditable(false);
        tNamaLengkap.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tNamaLengkap.setMargin(new java.awt.Insets(0, 16, 0, 16));
        jPanel24.add(tNamaLengkap, java.awt.BorderLayout.CENTER);

        jPanel20.add(jPanel24);

        jPanel27.setBackground(new java.awt.Color(255, 255, 255));
        jPanel27.setLayout(new java.awt.BorderLayout(8, 8));

        jLabel8.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel8.setText("NISN");
        jLabel8.setPreferredSize(new java.awt.Dimension(37, 24));
        jPanel27.add(jLabel8, java.awt.BorderLayout.PAGE_START);

        tNisn.setEditable(false);
        tNisn.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tNisn.setMargin(new java.awt.Insets(0, 16, 0, 16));
        jPanel27.add(tNisn, java.awt.BorderLayout.CENTER);

        jPanel20.add(jPanel27);

        jPanel28.setBackground(new java.awt.Color(255, 255, 255));
        jPanel28.setLayout(new java.awt.BorderLayout(8, 8));

        jLabel9.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel9.setText("Jenis Kelamin");
        jLabel9.setPreferredSize(new java.awt.Dimension(37, 24));
        jPanel28.add(jLabel9, java.awt.BorderLayout.PAGE_START);

        tJenisKelamin.setEditable(false);
        tJenisKelamin.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tJenisKelamin.setMargin(new java.awt.Insets(0, 16, 0, 16));
        jPanel28.add(tJenisKelamin, java.awt.BorderLayout.CENTER);

        jPanel20.add(jPanel28);

        jPanel19.add(jPanel20);

        jPanel29.setBackground(new java.awt.Color(255, 255, 255));
        jPanel29.setOpaque(false);
        jPanel29.setLayout(new java.awt.GridLayout(1, 3, 16, 16));

        jPanel30.setBackground(new java.awt.Color(255, 255, 255));
        jPanel30.setLayout(new java.awt.BorderLayout(8, 8));

        jLabel10.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel10.setText("Tempat Lahir");
        jLabel10.setPreferredSize(new java.awt.Dimension(37, 24));
        jPanel30.add(jLabel10, java.awt.BorderLayout.PAGE_START);

        tTempatLahir.setEditable(false);
        tTempatLahir.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tTempatLahir.setMargin(new java.awt.Insets(0, 16, 0, 16));
        jPanel30.add(tTempatLahir, java.awt.BorderLayout.CENTER);

        jPanel29.add(jPanel30);

        jPanel31.setBackground(new java.awt.Color(255, 255, 255));
        jPanel31.setLayout(new java.awt.BorderLayout(8, 8));

        jLabel11.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel11.setText("Tanggal Lahir");
        jLabel11.setPreferredSize(new java.awt.Dimension(37, 24));
        jPanel31.add(jLabel11, java.awt.BorderLayout.PAGE_START);

        tTanggalLahir.setEditable(false);
        tTanggalLahir.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tTanggalLahir.setMargin(new java.awt.Insets(0, 16, 0, 16));
        jPanel31.add(tTanggalLahir, java.awt.BorderLayout.CENTER);

        jPanel29.add(jPanel31);

        jPanel32.setBackground(new java.awt.Color(255, 255, 255));
        jPanel32.setLayout(new java.awt.BorderLayout(8, 8));

        jLabel12.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel12.setText("Anak ke");
        jLabel12.setPreferredSize(new java.awt.Dimension(37, 24));
        jPanel32.add(jLabel12, java.awt.BorderLayout.PAGE_START);

        tAnakKe.setEditable(false);
        tAnakKe.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tAnakKe.setMargin(new java.awt.Insets(0, 16, 0, 16));
        jPanel32.add(tAnakKe, java.awt.BorderLayout.CENTER);

        jPanel29.add(jPanel32);

        jPanel19.add(jPanel29);

        jPanel33.setBackground(new java.awt.Color(255, 255, 255));
        jPanel33.setOpaque(false);
        jPanel33.setLayout(new java.awt.GridLayout(1, 3, 16, 16));

        jPanel34.setBackground(new java.awt.Color(255, 255, 255));
        jPanel34.setLayout(new java.awt.BorderLayout(8, 8));

        jLabel13.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel13.setText("Jumlah Saudara");
        jLabel13.setPreferredSize(new java.awt.Dimension(37, 24));
        jPanel34.add(jLabel13, java.awt.BorderLayout.PAGE_START);

        tJumlahSaudara.setEditable(false);
        tJumlahSaudara.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tJumlahSaudara.setMargin(new java.awt.Insets(0, 16, 0, 16));
        jPanel34.add(tJumlahSaudara, java.awt.BorderLayout.CENTER);

        jPanel33.add(jPanel34);

        jPanel36.setBackground(new java.awt.Color(255, 255, 255));
        jPanel36.setLayout(new java.awt.BorderLayout(8, 8));

        jLabel15.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel15.setText("Tanggal Daftar");
        jLabel15.setPreferredSize(new java.awt.Dimension(37, 24));
        jPanel36.add(jLabel15, java.awt.BorderLayout.PAGE_START);

        tTanggalDaftar.setEditable(false);
        tTanggalDaftar.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tTanggalDaftar.setMargin(new java.awt.Insets(0, 16, 0, 16));
        jPanel36.add(tTanggalDaftar, java.awt.BorderLayout.CENTER);

        jPanel33.add(jPanel36);

        jPanel19.add(jPanel33);

        jPanel37.setBackground(new java.awt.Color(255, 255, 255));
        jPanel37.setOpaque(false);
        jPanel37.setLayout(new java.awt.GridLayout(1, 3, 16, 16));

        jPanel38.setOpaque(false);
        jPanel38.setLayout(new java.awt.BorderLayout(8, 8));

        jLabel16.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel16.setText("Alamat");
        jLabel16.setPreferredSize(new java.awt.Dimension(37, 24));
        jPanel38.add(jLabel16, java.awt.BorderLayout.PAGE_START);

        tAlamat.setEditable(false);
        tAlamat.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tAlamat.setMargin(new java.awt.Insets(0, 16, 0, 16));
        jPanel38.add(tAlamat, java.awt.BorderLayout.CENTER);

        jPanel37.add(jPanel38);

        jPanel19.add(jPanel37);

        jPanel16.add(jPanel19, java.awt.BorderLayout.CENTER);

        jPanel15.add(jPanel16, java.awt.BorderLayout.PAGE_START);

        jPanel18.setOpaque(false);
        jPanel18.setLayout(new java.awt.BorderLayout(16, 16));

        jLabel17.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 14)); // NOI18N
        jLabel17.setText("DATA ORANG TUA / WALI");
        jPanel18.add(jLabel17, java.awt.BorderLayout.PAGE_START);

        jPanel21.setOpaque(false);
        jPanel21.setLayout(new java.awt.GridLayout(4, 0, 16, 16));

        jPanel22.setBackground(new java.awt.Color(255, 255, 255));
        jPanel22.setOpaque(false);
        jPanel22.setLayout(new java.awt.GridLayout(1, 3, 16, 16));

        jPanel25.setOpaque(false);
        jPanel25.setLayout(new java.awt.BorderLayout(8, 8));

        jLabel18.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel18.setText("Nama Ibu");
        jLabel18.setPreferredSize(new java.awt.Dimension(37, 24));
        jPanel25.add(jLabel18, java.awt.BorderLayout.PAGE_START);

        tNamaIbu.setEditable(false);
        tNamaIbu.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tNamaIbu.setMargin(new java.awt.Insets(0, 16, 0, 16));
        jPanel25.add(tNamaIbu, java.awt.BorderLayout.CENTER);

        jPanel22.add(jPanel25);

        jPanel39.setOpaque(false);
        jPanel39.setLayout(new java.awt.BorderLayout(8, 8));

        jLabel19.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel19.setText("Nama Bapak");
        jLabel19.setPreferredSize(new java.awt.Dimension(37, 24));
        jPanel39.add(jLabel19, java.awt.BorderLayout.PAGE_START);

        tNamaBapak.setEditable(false);
        tNamaBapak.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tNamaBapak.setMargin(new java.awt.Insets(0, 16, 0, 16));
        jPanel39.add(tNamaBapak, java.awt.BorderLayout.CENTER);

        jPanel22.add(jPanel39);

        jPanel40.setOpaque(false);
        jPanel40.setLayout(new java.awt.BorderLayout(8, 8));

        jLabel20.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel20.setText("Agama");
        jLabel20.setPreferredSize(new java.awt.Dimension(37, 24));
        jPanel40.add(jLabel20, java.awt.BorderLayout.PAGE_START);

        tAgama.setEditable(false);
        tAgama.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tAgama.setMargin(new java.awt.Insets(0, 16, 0, 16));
        jPanel40.add(tAgama, java.awt.BorderLayout.CENTER);

        jPanel22.add(jPanel40);

        jPanel21.add(jPanel22);

        jPanel41.setBackground(new java.awt.Color(255, 255, 255));
        jPanel41.setOpaque(false);
        jPanel41.setLayout(new java.awt.GridLayout(1, 3, 16, 16));

        jPanel42.setOpaque(false);
        jPanel42.setLayout(new java.awt.BorderLayout(8, 8));

        jLabel21.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel21.setText("Pendidikan Ibu");
        jLabel21.setPreferredSize(new java.awt.Dimension(37, 24));
        jPanel42.add(jLabel21, java.awt.BorderLayout.PAGE_START);

        tPendidikanIbu.setEditable(false);
        tPendidikanIbu.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tPendidikanIbu.setMargin(new java.awt.Insets(0, 16, 0, 16));
        jPanel42.add(tPendidikanIbu, java.awt.BorderLayout.CENTER);

        jPanel41.add(jPanel42);

        jPanel43.setOpaque(false);
        jPanel43.setLayout(new java.awt.BorderLayout(8, 8));

        jLabel22.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel22.setText("Pendidikan Bapak");
        jLabel22.setPreferredSize(new java.awt.Dimension(37, 24));
        jPanel43.add(jLabel22, java.awt.BorderLayout.PAGE_START);

        tPendidikanBapak.setEditable(false);
        tPendidikanBapak.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tPendidikanBapak.setMargin(new java.awt.Insets(0, 16, 0, 16));
        jPanel43.add(tPendidikanBapak, java.awt.BorderLayout.CENTER);

        jPanel41.add(jPanel43);

        jPanel44.setOpaque(false);
        jPanel44.setLayout(new java.awt.BorderLayout(8, 8));

        jLabel23.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel23.setText("Penghasilan  Orang Tua");
        jLabel23.setPreferredSize(new java.awt.Dimension(37, 24));
        jPanel44.add(jLabel23, java.awt.BorderLayout.PAGE_START);

        tPenghasilanOrangTua.setEditable(false);
        tPenghasilanOrangTua.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tPenghasilanOrangTua.setMargin(new java.awt.Insets(0, 16, 0, 16));
        jPanel44.add(tPenghasilanOrangTua, java.awt.BorderLayout.CENTER);

        jPanel41.add(jPanel44);

        jPanel21.add(jPanel41);

        jPanel45.setBackground(new java.awt.Color(255, 255, 255));
        jPanel45.setOpaque(false);
        jPanel45.setLayout(new java.awt.GridLayout(1, 3, 16, 16));

        jPanel46.setOpaque(false);
        jPanel46.setLayout(new java.awt.BorderLayout(8, 8));

        jLabel24.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel24.setText("Pekerjaan Ibu");
        jLabel24.setPreferredSize(new java.awt.Dimension(37, 24));
        jPanel46.add(jLabel24, java.awt.BorderLayout.PAGE_START);

        tPekerjaanIbu.setEditable(false);
        tPekerjaanIbu.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tPekerjaanIbu.setMargin(new java.awt.Insets(0, 16, 0, 16));
        jPanel46.add(tPekerjaanIbu, java.awt.BorderLayout.CENTER);

        jPanel45.add(jPanel46);

        jPanel47.setOpaque(false);
        jPanel47.setLayout(new java.awt.BorderLayout(8, 8));

        jLabel25.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel25.setText("Pekerjaan Bapak");
        jLabel25.setPreferredSize(new java.awt.Dimension(37, 24));
        jPanel47.add(jLabel25, java.awt.BorderLayout.PAGE_START);

        tPekerjaanBapak.setEditable(false);
        tPekerjaanBapak.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tPekerjaanBapak.setMargin(new java.awt.Insets(0, 16, 0, 16));
        jPanel47.add(tPekerjaanBapak, java.awt.BorderLayout.CENTER);

        jPanel45.add(jPanel47);

        jPanel48.setOpaque(false);
        jPanel48.setLayout(new java.awt.BorderLayout(8, 8));

        jLabel26.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel26.setText("No. Telepon / HP");
        jLabel26.setPreferredSize(new java.awt.Dimension(37, 24));
        jPanel48.add(jLabel26, java.awt.BorderLayout.PAGE_START);

        tNoTelepon.setEditable(false);
        tNoTelepon.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tNoTelepon.setMargin(new java.awt.Insets(0, 16, 0, 16));
        jPanel48.add(tNoTelepon, java.awt.BorderLayout.CENTER);

        jPanel45.add(jPanel48);

        jPanel21.add(jPanel45);

        jPanel49.setBackground(new java.awt.Color(255, 255, 255));
        jPanel49.setOpaque(false);
        jPanel49.setLayout(new java.awt.GridLayout(1, 3, 16, 16));

        jPanel50.setOpaque(false);
        jPanel50.setLayout(new java.awt.BorderLayout(8, 8));

        jLabel27.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel27.setText("Alamat Orang Tua");
        jLabel27.setPreferredSize(new java.awt.Dimension(37, 24));
        jPanel50.add(jLabel27, java.awt.BorderLayout.PAGE_START);

        tAlamatOrangTua.setEditable(false);
        tAlamatOrangTua.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tAlamatOrangTua.setMargin(new java.awt.Insets(0, 16, 0, 16));
        jPanel50.add(tAlamatOrangTua, java.awt.BorderLayout.CENTER);

        jPanel49.add(jPanel50);

        jPanel21.add(jPanel49);

        jPanel18.add(jPanel21, java.awt.BorderLayout.CENTER);

        jPanel15.add(jPanel18, java.awt.BorderLayout.CENTER);

        jPanel17.setOpaque(false);
        jPanel17.setPreferredSize(new java.awt.Dimension(583, 112));
        jPanel17.setLayout(new java.awt.BorderLayout(16, 16));

        jPanel23.setOpaque(false);
        jPanel23.setLayout(new java.awt.BorderLayout(16, 16));

        jLabel28.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 14)); // NOI18N
        jLabel28.setText("ASAL SEKOLAH");
        jPanel23.add(jLabel28, java.awt.BorderLayout.PAGE_START);

        jPanel51.setOpaque(false);
        jPanel51.setPreferredSize(new java.awt.Dimension(187, 53));
        jPanel51.setLayout(new java.awt.BorderLayout(8, 8));

        jLabel29.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel29.setText("Dari SD / MI");
        jLabel29.setPreferredSize(new java.awt.Dimension(37, 24));
        jPanel51.add(jLabel29, java.awt.BorderLayout.PAGE_START);

        tDariSD.setEditable(false);
        tDariSD.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tDariSD.setMargin(new java.awt.Insets(0, 16, 0, 16));
        jPanel51.add(tDariSD, java.awt.BorderLayout.CENTER);

        jPanel23.add(jPanel51, java.awt.BorderLayout.LINE_START);

        jPanel52.setOpaque(false);
        jPanel52.setPreferredSize(new java.awt.Dimension(187, 53));
        jPanel52.setLayout(new java.awt.BorderLayout(8, 8));

        jLabel30.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel30.setText("Alamat Sekolah");
        jLabel30.setPreferredSize(new java.awt.Dimension(37, 24));
        jPanel52.add(jLabel30, java.awt.BorderLayout.PAGE_START);

        tAlamatSekolah.setEditable(false);
        tAlamatSekolah.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tAlamatSekolah.setMargin(new java.awt.Insets(0, 16, 0, 16));
        tAlamatSekolah.addActionListener(this::tAlamatSekolahActionPerformed);
        jPanel52.add(tAlamatSekolah, java.awt.BorderLayout.CENTER);

        jPanel23.add(jPanel52, java.awt.BorderLayout.CENTER);

        jPanel17.add(jPanel23, java.awt.BorderLayout.CENTER);

        jPanel15.add(jPanel17, java.awt.BorderLayout.PAGE_END);

        jScrollPane2.setViewportView(jPanel15);

        jPanel14.add(jScrollPane2, "card2");

        jPanel3.add(jPanel14, java.awt.BorderLayout.CENTER);

        jPanel1.add(jPanel3, java.awt.BorderLayout.CENTER);

        add(jPanel1, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void btnKembaliKeDaftarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnKembaliKeDaftarActionPerformed
        // kembali ke panel daftar pendaftar lewat CardLayout milik MainFrame
        java.awt.Window window = javax.swing.SwingUtilities.getWindowAncestor(this);
        if (window instanceof views.MainFrame) {
            ((views.MainFrame) window).tampilkanDataPendaftar();
        }
    }//GEN-LAST:event_btnKembaliKeDaftarActionPerformed

    private void tAlamatSekolahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tAlamatSekolahActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_tAlamatSekolahActionPerformed

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanActionPerformed
        tambahPendaftar();
    }//GEN-LAST:event_btnSimpanActionPerformed

    private void btnUbahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUbahActionPerformed
        ubahVerifikasi();
    }//GEN-LAST:event_btnUbahActionPerformed

    private void cStatusHierarchyChanged(java.awt.event.HierarchyEvent evt) {//GEN-FIRST:event_cStatusHierarchyChanged
        // TODO add your handling code here:

    }//GEN-LAST:event_cStatusHierarchyChanged

    private void cStatusPropertyChange(java.beans.PropertyChangeEvent evt) {//GEN-FIRST:event_cStatusPropertyChange
        // TODO add your handling code here:
        perbaruiBadgeStatus();

    }//GEN-LAST:event_cStatusPropertyChange



    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel badgeStatus;
    private javax.swing.JButton btnKembaliKeDaftar;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JButton btnUbah;
    private javax.swing.JComboBox<String> cStatus;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel30;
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
    private javax.swing.JPanel jPanel20;
    private javax.swing.JPanel jPanel21;
    private javax.swing.JPanel jPanel22;
    private javax.swing.JPanel jPanel23;
    private javax.swing.JPanel jPanel24;
    private javax.swing.JPanel jPanel25;
    private javax.swing.JPanel jPanel27;
    private javax.swing.JPanel jPanel28;
    private javax.swing.JPanel jPanel29;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel30;
    private javax.swing.JPanel jPanel31;
    private javax.swing.JPanel jPanel32;
    private javax.swing.JPanel jPanel33;
    private javax.swing.JPanel jPanel34;
    private javax.swing.JPanel jPanel36;
    private javax.swing.JPanel jPanel37;
    private javax.swing.JPanel jPanel38;
    private javax.swing.JPanel jPanel39;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel40;
    private javax.swing.JPanel jPanel41;
    private javax.swing.JPanel jPanel42;
    private javax.swing.JPanel jPanel43;
    private javax.swing.JPanel jPanel44;
    private javax.swing.JPanel jPanel45;
    private javax.swing.JPanel jPanel46;
    private javax.swing.JPanel jPanel47;
    private javax.swing.JPanel jPanel48;
    private javax.swing.JPanel jPanel49;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel50;
    private javax.swing.JPanel jPanel51;
    private javax.swing.JPanel jPanel52;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblHeader;
    private javax.swing.JLabel lblHeader1;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JTextField tAgama;
    private javax.swing.JTextField tAlamat;
    private javax.swing.JTextField tAlamatOrangTua;
    private javax.swing.JTextField tAlamatSekolah;
    private javax.swing.JTextField tAnakKe;
    private javax.swing.JTextArea tCatatan;
    private javax.swing.JTextField tDariSD;
    private javax.swing.JTextField tJenisKelamin;
    private javax.swing.JTextField tJumlahSaudara;
    private javax.swing.JTextField tNamaBapak;
    private javax.swing.JTextField tNamaIbu;
    private javax.swing.JTextField tNamaLengkap;
    private javax.swing.JTextField tNisn;
    private javax.swing.JTextField tNoTelepon;
    private javax.swing.JTextField tPekerjaanBapak;
    private javax.swing.JTextField tPekerjaanIbu;
    private javax.swing.JTextField tPendidikanBapak;
    private javax.swing.JTextField tPendidikanIbu;
    private javax.swing.JTextField tPenghasilanOrangTua;
    private javax.swing.JTextField tTanggalDaftar;
    private javax.swing.JTextField tTanggalLahir;
    private javax.swing.JTextField tTempatLahir;
    private javax.swing.JLabel txtBadgeStatus;
    // End of variables declaration//GEN-END:variables
}
