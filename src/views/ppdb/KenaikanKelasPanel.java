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
import models.modelSiswa;
import views.util.UiStyles;
import views.util.StyleTabel;
import views.util.PanelRefreshable;

/**
 *
 * @author Al
 */
public class KenaikanKelasPanel extends javax.swing.JPanel implements PanelRefreshable {

    private List<modelSiswa> daftarSiswa = new ArrayList<>();
    private List<modelKelas> daftarKelas = new ArrayList<>();
    private SwingWorker<List<modelKelas>, Void> pemuatKelas;
    private SwingWorker<List<modelSiswa>, Void> pemuatSiswa;
    private boolean kelasTertunda;
    private boolean siswaTertunda;
    private boolean memuatFilter;
    private final Timer timerPencarian = new Timer(250, event -> loadTable());
    private SwingWorker<DataPraKenaikan, Void> pemuatPraKenaikan;
    private SwingWorker<Boolean, Void> pemrosesKenaikan;

    private static class DataPraKenaikan {
        private models.modelSemester semesterAktif;
        private List<models.modelSemester> semesterTujuan;

        private DataPraKenaikan(models.modelSemester semesterAktif,
                List<models.modelSemester> semesterTujuan) {
            this.semesterAktif = semesterAktif;
            this.semesterTujuan = semesterTujuan;
        }
    }

    /**
     * Creates new form PenempatanKelaspanel
     */
    public KenaikanKelasPanel() {
        initComponents();
        UiStyles.setSvgIcon(btnNaikkanKeKelas,  "IconCheckNonaktif.svg","IconCheck.svg");
        
        // atur icon dan style ui komponen
        UiStyles.setSvgIcon(jLabel3, "search.svg");
        UiStyles.setRoundedPanel(jPanel3, 0, 0, 0, 0, 32, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel7, 8, 16, 8, 16, 32, "#ECEDEB", 1f);
        UiStyles.setSecondaryButton(btnPilihSemua);
        UiStyles.setPrimaryButton(btnNaikkanKeKelas);
        UiStyles.setComboBoxStyle(cKelasAsal);
        UiStyles.setComboBoxStyle(cKelasTujuan);
        UiStyles.setRoundedPanel(jPanel14, 8, 0, 8, 16, 32, "#ECEDEB", 1f);
        UiStyles.setSearchField(tCariSiswa, "Cari nama siswa baru…");

        
        timerPencarian.setRepeats(false);
        refreshData();
        buttonAktif();
    }

    @Override
    public void refreshData() {
        loadKelas();
    }

    private models.modelSemester pilihSemesterTujuan(List<models.modelSemester> daftar) {
        if (daftar.isEmpty()) {
            views.dialog.info.ModalWarning.showWarning(this, "Validasi",
                    "Buat semester pada tahun ajaran berikutnya sebelum menaikkan kelas.");
            return null;
        }
        String[] pilihan = new String[daftar.size()];
        for (int i = 0; i < daftar.size(); i++) {
            models.modelSemester semester = daftar.get(i);
            pilihan[i] = semester.getNamaSemester() + " · " + semester.getTanggalMulai()
                    + " sampai " + semester.getTanggalSelesai();
        }
        int indeksDipilih = views.dialog.info.ModalKonfirmasii.showSelection(
                this, "Semester Tujuan", "Pilih semester tujuan kenaikan kelas", pilihan);
        if (indeksDipilih < 0) {
            return null;
        }
        return daftar.get(indeksDipilih);
    }

    void loadKelas() {
        if (pemuatKelas != null && !pemuatKelas.isDone()) {
            kelasTertunda = true;
            return;
        }
        kelasTertunda = false;
        Object pilihan = cKelasAsal.getSelectedItem();
        String kelasDipilih = "-";
        if (pilihan != null) {
            kelasDipilih = pilihan.toString();
        }
        String namaKelasDipilih = kelasDipilih;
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
                    daftarKelas = get();
                    memuatFilter = true;
                    try {
                        cKelasAsal.removeAllItems();
                        cKelasAsal.addItem("-");
                        for (modelKelas kelas : daftarKelas) {
                            if ("VII".equals(kelas.getTingkat())
                                    || "VIII".equals(kelas.getTingkat())
                                    || "IX".equals(kelas.getTingkat())) {
                                cKelasAsal.addItem(kelas.getNamaKelas());
                            }
                        }
                        cKelasAsal.setSelectedItem(namaKelasDipilih);
                        if (cKelasAsal.getSelectedIndex() < 0) {
                            cKelasAsal.setSelectedIndex(0);
                        }
                    } finally {
                        memuatFilter = false;
                    }
                    perbaruiKelasTujuan();
                    loadTable();
                } catch (Exception ex) {
                    views.dialog.info.ModalGagal.showGagal(KenaikanKelasPanel.this,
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
        modelKelas kelasAsal = ambilKelasAsal();
        if (pemuatSiswa != null && !pemuatSiswa.isDone()) {
            siswaTertunda = true;
            return;
        }
        siswaTertunda = false;
        String idKelas = null;
        if (kelasAsal != null) {
            idKelas = kelasAsal.getIdKelas();
        }
        String kataKunci = tCariSiswa.getText().trim().toLowerCase();
        String pencarian = kataKunci;
        String idKelasDipilih = idKelas;
        SwingWorker<List<modelSiswa>, Void> worker = new SwingWorker<List<modelSiswa>, Void>() {
            @Override
            protected List<modelSiswa> doInBackground() {
                if (idKelasDipilih == null) {
                    return new ArrayList<>();
                }
                List<modelSiswa> semuaSiswa = new modelSiswa().tampilBerdasarkanKelas(idKelasDipilih);
                if (pencarian.isEmpty()) {
                    return semuaSiswa;
                }
                List<modelSiswa> hasil = new ArrayList<>();
                for (modelSiswa siswa : semuaSiswa) {
                    String nis = "";
                    if (siswa.getNis() != null) {
                        nis = siswa.getNis().toLowerCase();
                    }
                    String nama = "";
                    if (siswa.getNamaLengkap() != null) {
                        nama = siswa.getNamaLengkap().toLowerCase();
                    }
                    if (nis.contains(pencarian) || nama.contains(pencarian)) {
                        hasil.add(siswa);
                    }
                }
                return hasil;
            }

            @Override
            protected void done() {
                if (this != pemuatSiswa) {
                    return;
                }
                try {
                    tampilkanSiswa(get());
                } catch (Exception ex) {
                    views.dialog.info.ModalGagal.showGagal(KenaikanKelasPanel.this,
                            "Gagal", "Data siswa gagal dimuat.");
                }
                if (siswaTertunda) {
                    loadTable();
                }
            }
        };
        pemuatSiswa = worker;
        views.util.PanelStartupTracker.lacak(worker);
        worker.execute();
    }

    private void tampilkanSiswa(List<modelSiswa> siswaTerpilih) {
        daftarSiswa = siswaTerpilih;

        // buat model tabel baru
        DefaultTableModel tabel = new DefaultTableModel();
        tabel.addColumn("Id Siswa");
        tabel.addColumn("NIS");
        tabel.addColumn("Nama Siswa");
        tabel.addColumn("L/P");
        tabel.addColumn("Kelas");
        tabel.addColumn("Alamat");

        // isi tabel dengan data siswa
        for (int i = 0; i < daftarSiswa.size(); i++) {
            String idSiswa = daftarSiswa.get(i).getIdSiswa();
            String nis = daftarSiswa.get(i).getNis();
            String namaSiswa = daftarSiswa.get(i).getNamaLengkap();
            String jenisKelamin = daftarSiswa.get(i).getJenisKelamin();
            String namaKelas = daftarSiswa.get(i).getNamaKelas();
            String alamat = daftarSiswa.get(i).getAlamat();
            
            Object[] baris = {idSiswa, nis, namaSiswa, jenisKelamin, namaKelas, alamat};
            tabel.addRow(baris);
        }

        // set model tabel dan hapus kolom id
        tblSiswa.setModel(tabel);
        tblSiswa.removeColumn(tblSiswa.getColumnModel().getColumn(0));
        tblSiswa.setSelectionMode(DefaultListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        StyleTabel.pasang(jPanel11, tblSiswa, 100, 110, 230, 100, 220);
        
        // update label info jumlah siswa
        String namaKelasAsal = "-";
        if (cKelasAsal.getSelectedItem() != null && !"-".equals(cKelasAsal.getSelectedItem())) {
            namaKelasAsal = cKelasAsal.getSelectedItem().toString();
        }
        
        lblInfoJumlahSiswaPerKelas.setText("Siswa Kelas " + namaKelasAsal + " (" + daftarSiswa.size() + ")");
        tblSiswa.clearSelection();
        lblInfoTbl.setText("Pilih baris pada tabel untuk mengaktifkan aksi.");
        buttonAktif();
    }

    private modelKelas ambilKelasAsal() {
        // validasi index combo box
        if (cKelasAsal.getSelectedIndex() <= 0) {
            return null;
        }

        // cari objek kelas berdasarkan nama kelas terpilih
        String namaKelas = cKelasAsal.getSelectedItem().toString();
        for (modelKelas kelas : daftarKelas) {
            if (kelas.getNamaKelas().equals(namaKelas)) {
                return kelas;
            }
        }
        return null;
    }

    private modelKelas ambilKelasTujuan() {
        if (cKelasTujuan.getSelectedIndex() <= 0) {
            return null;
        }
        
        String namaKelasTujuan = cKelasTujuan.getSelectedItem().toString();
        for (modelKelas kelas : daftarKelas) {
            if (kelas.getNamaKelas().equals(namaKelasTujuan)) {
                return kelas;
            }
        }
        return null;
    }

    private void perbaruiKelasTujuan() {
        modelKelas kelasAsal = ambilKelasAsal();
        
        // reset combo box kelas tujuan
        cKelasTujuan.removeAllItems();
        cKelasTujuan.addItem("-");

        if (kelasAsal != null) {
            // kelas ix hanya bisa lulus
            if ("IX".equals(kelasAsal.getTingkat())) {
                cKelasTujuan.addItem("Lulus");
                cKelasTujuan.setSelectedIndex(1);
                jLabel8.setText("");

            } else {
                // tentukan tingkat tujuan berdasarkan kelas asal
                jLabel8.setText("Kelas Tujuan");
                String tingkatTujuan = "IX";
                if ("VII".equals(kelasAsal.getTingkat())) {
                    tingkatTujuan = "VIII";
                    jLabel8.setText("Kelas Tujuan");
                }
                
                // tampilkan hanya kelas dengan tingkat tujuan
                for (modelKelas kelas : daftarKelas) {
                    if (tingkatTujuan.equals(kelas.getTingkat())) {
                        cKelasTujuan.addItem(kelas.getNamaKelas());
                    }
                }
                cKelasTujuan.setSelectedIndex(0);
            }
        }

        loadTable();
    }

    void buttonAktif() {
        modelKelas kelasAsal = ambilKelasAsal();
        modelKelas kelasTujuan = ambilKelasTujuan();
        int jumlahDipilih = tblSiswa.getSelectedRowCount();
        
        // update text tombol sesuai kondisi
        if (kelasTujuan == null) {
            // cek apakah proses kelulusan
            if (kelasAsal != null && "IX".equals(kelasAsal.getTingkat()) && "Lulus".equals(cKelasTujuan.getSelectedItem())) {
                btnNaikkanKeKelas.setText("Luluskan Siswa");
            } else {
                btnNaikkanKeKelas.setText("Naikkan ke Kelas");
            }
        } else {
            btnNaikkanKeKelas.setText("Naikkan ke " + kelasTujuan.getNamaKelas());
        }
        
        // update label info jumlah siswa dipilih
        if (jumlahDipilih == 0) {
            lblInfoTbl.setText("Pilih baris pada tabel untuk mengaktifkan aksi.");
        } else {
            lblInfoTbl.setText(jumlahDipilih + " siswa dipilih.");
        }
        
        // validasi kelas asal dan tujuan
        boolean validKelasAsal = kelasAsal != null;
        boolean validTujuan = kelasTujuan != null || (kelasAsal != null && "IX".equals(kelasAsal.getTingkat()) && "Lulus".equals(cKelasTujuan.getSelectedItem()));
        
        // aktifkan tombol hanya jika semua valid
        boolean prosesBerjalan = (pemuatPraKenaikan != null && !pemuatPraKenaikan.isDone())
                || (pemrosesKenaikan != null && !pemrosesKenaikan.isDone());
        btnNaikkanKeKelas.setEnabled(!prosesBerjalan && jumlahDipilih > 0
                && validKelasAsal && validTujuan);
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

        tIdSiswa.setText("jLabel1");

        tNis.setText("jLabel1");

        tNamaSiswa.setText("jLabel1");

        tJk.setText("jLabel1");

        tKelas.setText("jLabel1");

        tAlamat.setText("jLabel1");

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
        jLabel8.setText("Kelas Tujuan");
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
        jPanel10.setPreferredSize(new java.awt.Dimension(170, 39));
        jPanel10.setLayout(new java.awt.CardLayout());

        btnNaikkanKeKelas.setBackground(new java.awt.Color(20, 77, 50));
        btnNaikkanKeKelas.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnNaikkanKeKelas.setForeground(new java.awt.Color(255, 255, 255));
        btnNaikkanKeKelas.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/IconCheckPutih.png"))); // NOI18N
        btnNaikkanKeKelas.setText("Naikkan ke Kelas 8");
        btnNaikkanKeKelas.setIconTextGap(8);
        btnNaikkanKeKelas.setMargin(new java.awt.Insets(0, 0, 0, 0));
        btnNaikkanKeKelas.setPreferredSize(new java.awt.Dimension(200, 21));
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
        tblSiswa.setSelectionMode(javax.swing.ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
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
        if (pemuatPraKenaikan != null && !pemuatPraKenaikan.isDone()) {
            return;
        }
        if (pemrosesKenaikan != null && !pemrosesKenaikan.isDone()) {
            return;
        }
        modelKelas kelasAsal = ambilKelasAsal();
        modelKelas kelasTujuan = ambilKelasTujuan();
        int[] barisDipilih = tblSiswa.getSelectedRows();
        if (kelasAsal == null || barisDipilih.length == 0) {
            views.dialog.info.ModalWarning.showWarning(this, "Validasi",
                    "Pilih kelas asal, tujuan, dan siswa terlebih dahulu.");
            return;
        }
        boolean prosesKelulusan = false;
        if ("IX".equals(kelasAsal.getTingkat()) && "Lulus".equals(cKelasTujuan.getSelectedItem())) {
            prosesKelulusan = true;
        }
        if (kelasTujuan == null && !prosesKelulusan) {
            views.dialog.info.ModalWarning.showWarning(this, "Validasi",
                    "Pilih kelas asal, tujuan, dan siswa terlebih dahulu.");
            return;
        }
        List<String> daftarIdSiswa = new ArrayList<>();
        for (int i = 0; i < barisDipilih.length; i++) {
            int barisModel = tblSiswa.convertRowIndexToModel(barisDipilih[i]);
            String idSiswa = tblSiswa.getModel().getValueAt(barisModel, 0).toString();
            daftarIdSiswa.add(idSiswa);
        }
        String idKelasAsal = kelasAsal.getIdKelas();
        String namaKelasAsal = kelasAsal.getNamaKelas();
        String idKelasTujuan = null;
        String namaKelasTujuan = "Lulus";
        if (kelasTujuan != null) {
            idKelasTujuan = kelasTujuan.getIdKelas();
            namaKelasTujuan = kelasTujuan.getNamaKelas();
        }
        String namaKelasTujuanFinal = namaKelasTujuan;
        boolean kelulusan = prosesKelulusan;
        String tujuanKelas = idKelasTujuan;
        List<String> siswaDipilih = new ArrayList<>(daftarIdSiswa);
        btnNaikkanKeKelas.setEnabled(false);
        SwingWorker<DataPraKenaikan, Void> worker = new SwingWorker<DataPraKenaikan, Void>() {
            @Override
            protected DataPraKenaikan doInBackground() {
                models.modelSemester aktif = new models.modelSemester().ambilSemesterAktif();
                List<models.modelSemester> tujuan = new ArrayList<>();
                if (!kelulusan) {
                    tujuan = new modelSiswa().daftarSemesterTujuanKenaikan();
                }
                return new DataPraKenaikan(aktif, tujuan);
            }

            @Override
            protected void done() {
                if (this != pemuatPraKenaikan) {
                    return;
                }
                try {
                    DataPraKenaikan data = get();
                    if (data.semesterAktif == null || !"Genap".equals(data.semesterAktif.getNamaSemester())) {
                        btnNaikkanKeKelas.setEnabled(true);
                        views.dialog.info.ModalWarning.showWarning(KenaikanKelasPanel.this,
                                "Validasi", "Kenaikan kelas dan kelulusan diproses dari semester genap");
                        return;
                    }
                    models.modelSemester semesterTujuan = null;
                    String namaTujuan = namaKelasTujuanFinal;
                    if (!kelulusan) {
                        semesterTujuan = pilihSemesterTujuan(data.semesterTujuan);
                        if (semesterTujuan == null) {
                            btnNaikkanKeKelas.setEnabled(true);
                            return;
                        }
                        namaTujuan = namaKelasTujuanFinal + " · " + semesterTujuan.getNamaSemester();
                    }
                    String judul = "Konfirmasi Kenaikan Kelas";
                    String isi = "Naikkan " + siswaDipilih.size() + " siswa dari "
                            + namaKelasAsal + " ke " + namaKelasTujuanFinal + "?";
                    if (semesterTujuan != null) {
                        isi += "\nSemester tujuan: " + semesterTujuan.getNamaSemester()
                                + " (" + semesterTujuan.getTanggalMulai() + ")";
                    }
                    if (kelulusan) {
                        judul = "Konfirmasi Kelulusan";
                        isi = "Luluskan " + siswaDipilih.size() + " siswa dari "
                                + namaKelasAsal + "? Status siswa menjadi Tidak Aktif.";
                    }
                    boolean konfirmasi = views.dialog.info.ModalKonfirmasii.showConfirmation(
                            KenaikanKelasPanel.this, judul, isi, "");
                    if (!konfirmasi) {
                        btnNaikkanKeKelas.setEnabled(true);
                        return;
                    }
                    String idSemesterTujuan = null;
                    if (semesterTujuan != null) {
                        idSemesterTujuan = semesterTujuan.getIdSemester();
                    }
                    String semesterDipilih = idSemesterTujuan;
                    String namaTarget = namaTujuan;
                    SwingWorker<Boolean, Void> pemroses = new SwingWorker<Boolean, Void>() {
                        @Override
                        protected Boolean doInBackground() {
                            modelSiswa model = new modelSiswa();
                            if (kelulusan) {
                                return model.luluskanSiswa(siswaDipilih, idKelasAsal);
                            }
                            return model.naikkanKelas(siswaDipilih, idKelasAsal,
                                    tujuanKelas, semesterDipilih);
                        }

                        @Override
                        protected void done() {
                            if (this != pemrosesKenaikan) {
                                return;
                            }
                            btnNaikkanKeKelas.setEnabled(true);
                            try {
                                if (!get()) {
                                    if (kelulusan) {
                                        views.dialog.info.ModalGagal.showGagal(KenaikanKelasPanel.this,
                                                "Gagal", "Kelulusan siswa tidak berhasil diproses.");
                                    } else {
                                        views.dialog.info.ModalGagal.showGagal(KenaikanKelasPanel.this,
                                                "Gagal", "Kenaikan kelas tidak berhasil diproses.");
                                    }
                                    return;
                                }
                                String pesan = siswaDipilih.size() + " siswa berhasil dinaikkan ke "
                                        + namaTarget + ".";
                                if (kelulusan) {
                                    pesan = siswaDipilih.size() + " siswa berhasil diluluskan.";
                                }
                                views.dialog.info.ModalInformasi.showMessage(KenaikanKelasPanel.this,
                                        "Sukses", pesan);
                                refreshData();
                            } catch (Exception ex) {
                                views.dialog.info.ModalGagal.showGagal(KenaikanKelasPanel.this,
                                        "Gagal", "Perubahan kelas gagal diproses.");
                            }
                        }
                    };
                    pemrosesKenaikan = pemroses;
                    pemroses.execute();
                } catch (Exception ex) {
                    btnNaikkanKeKelas.setEnabled(true);
                    views.dialog.info.ModalGagal.showGagal(KenaikanKelasPanel.this,
                            "Gagal", "Data semester gagal dimuat.");
                }
            }
        };
        pemuatPraKenaikan = worker;
        worker.execute();
    }//GEN-LAST:event_btnNaikkanKeKelasActionPerformed

    private void cKelasTujuanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cKelasTujuanActionPerformed
        // update status tombol saat kelas tujuan berubah
        buttonAktif();
    }//GEN-LAST:event_cKelasTujuanActionPerformed

    private void btnPilihSemuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPilihSemuaActionPerformed
        // ambil jumlah baris di tabel
        if (tblSiswa.getRowCount() > 0) {
            tblSiswa.setSelectionMode(javax.swing.ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
            tblSiswa.selectAll();
            buttonAktif(); // perbarui label dan tombol
        }
    }//GEN-LAST:event_btnPilihSemuaActionPerformed

    private void cKelasAsalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cKelasAsalActionPerformed
        // perbarui pilihan kelas tujuan saat kelas asal berubah
        if (!memuatFilter) {
            perbaruiKelasTujuan();
            loadTable();
        }
    }//GEN-LAST:event_cKelasAsalActionPerformed

    private void tCariSiswaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tCariSiswaKeyReleased
        // muat ulang tabel dengan hasil filter pencarian
        timerPencarian.restart();
    }//GEN-LAST:event_tCariSiswaKeyReleased

    private void tblSiswaMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblSiswaMouseClicked
        // update status tombol saat baris dipilih
        buttonAktif();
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
    private javax.swing.JLabel tAlamat;
    private javax.swing.JTextField tCariSiswa;
    private javax.swing.JLabel tIdSiswa;
    private javax.swing.JLabel tJk;
    private javax.swing.JLabel tKelas;
    private javax.swing.JLabel tNamaSiswa;
    private javax.swing.JLabel tNis;
    private javax.swing.JTable tblSiswa;
    // End of variables declaration//GEN-END:variables
}
