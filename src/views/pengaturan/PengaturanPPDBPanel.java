/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package views.pengaturan;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.SwingWorker;
import models.modelJadwalPpdb;
import models.modelPeriodePPDB;
import models.modelTahunPelajaran;
import views.util.PanelRefreshable;
import views.util.UiStyles;
/**
 *
 * @author Al
 */
public class PengaturanPPDBPanel extends javax.swing.JPanel implements PanelRefreshable {
    private final List<modelTahunPelajaran> daftarTahunPelajaran = new ArrayList<>();
    private final List<modelPeriodePPDB> daftarPeriode = new ArrayList<>();
    private final List<modelJadwalPpdb> daftarJadwalPeriode = new ArrayList<>();
    private final List<modelJadwalPpdb> semuaJadwal = new ArrayList<>();
    private boolean sedangMemuat;
    private SwingWorker<DataPengaturanPPDB, Void> pemuatPengaturan;
    private boolean pemuatanTertunda;

    private static class DataPengaturanPPDB {
        private List<modelTahunPelajaran> tahun;
        private List<modelPeriodePPDB> periode;
        private List<modelJadwalPpdb> jadwal;

        private DataPengaturanPPDB(List<modelTahunPelajaran> tahun,
                List<modelPeriodePPDB> periode, List<modelJadwalPpdb> jadwal) {
            this.tahun = tahun;
            this.periode = periode;
            this.jadwal = jadwal;
        }
    }
    /**
     * Creates new form PengaturanPPDBPanel
     */
    public PengaturanPPDBPanel() {
        // siapin tampilan panel pengaturan PPDB
        initComponents();
        UiStyles.setSvgIcon(btnTambahTahap, "IconPlusHijau.svg");
        UiStyles.setSvgIconBerwarna(btnUjiKoneksi, "IconVerifyNonaktif.svg", new java.awt.Color(13, 59, 38));
        UiStyles.setSvgIconPutih(btnSimpanPengaturan, "IconCheck.svg");
        
        UiStyles.setComboBoxStyle(cTahunPelajaran);
        UiStyles.setPrimaryButton(btnSimpanPengaturan);
       UiStyles.setSecondaryButton(btnUjiKoneksi);
        UiStyles.setSecondaryButton(btnTambahTahap);
        UiStyles.setRoundedPanel(jPanel3, 0, 0, 0, 0, 32, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel2, 0, 0, 0, 0, 32, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel4, 0, 0, 0, 0, 32, "#ECEDEB", 1f);
        UiStyles.setSvgIcon(tglBukaTutupPPDB, "ToggleNonaktif.svg", "ToggleAktif.svg");
        loadPengaturanPPDB();
    }
    
    @Override
    public void refreshData() {
        loadPengaturanPPDB();
    }

    public void loadPengaturanPPDB() {
        if (pemuatPengaturan != null && !pemuatPengaturan.isDone()) {
            pemuatanTertunda = true;
            return;
        }
        pemuatanTertunda = false;
        SwingWorker<DataPengaturanPPDB, Void> worker = new SwingWorker<DataPengaturanPPDB, Void>() {
            @Override
            protected DataPengaturanPPDB doInBackground() {
                return new DataPengaturanPPDB(new modelTahunPelajaran().tampilSemua(),
                        new modelPeriodePPDB().tampilsemua(), new modelJadwalPpdb().tampilsemua());
            }

            @Override
            protected void done() {
                if (this != pemuatPengaturan) {
                    return;
                }
                try {
                    DataPengaturanPPDB data = get();
                    tampilkanPengaturan(data);
                } catch (Exception ex) {
                    views.dialog.info.ModalGagal.showGagal(PengaturanPPDBPanel.this,
                            "Gagal", "Pengaturan PPDB gagal dimuat.");
                }
                if (pemuatanTertunda) {
                    loadPengaturanPPDB();
                }
            }
        };
        pemuatPengaturan = worker;
        views.util.PanelStartupTracker.lacak(worker);
        worker.execute();
    }

    private void tampilkanPengaturan(DataPengaturanPPDB data) {
        sedangMemuat = true;
        daftarTahunPelajaran.clear();
        daftarTahunPelajaran.addAll(data.tahun);
        daftarPeriode.clear();
        daftarPeriode.addAll(data.periode);
        semuaJadwal.clear();
        semuaJadwal.addAll(data.jadwal);

        cTahunPelajaran.removeAllItems();
        int indexPeriodeBuka = -1;
        
        for (int i = 0; i < daftarTahunPelajaran.size(); i++) {
            String namaTahun = daftarTahunPelajaran.get(i).getNamaTahun();
            cTahunPelajaran.addItem(namaTahun);
            
            // Cek apakah tahun ini punya periode PPDB yang statusnya "Buka"
            String idTahun = daftarTahunPelajaran.get(i).getIdTahun();
            for (modelPeriodePPDB p : daftarPeriode) {
                if (idTahun.equals(p.getIdTahun()) && "Buka".equalsIgnoreCase(p.getStatus())) {
                    indexPeriodeBuka = i;
                    break;
                }
            }
        }
        
        sedangMemuat = false;
        
        if (!daftarTahunPelajaran.isEmpty()) {
            // Prioritas: select tahun yang periodenya dibuka, jika tidak ada select index 0
            int indexTerpilih = indexPeriodeBuka >= 0 ? indexPeriodeBuka : 0;
            cTahunPelajaran.setSelectedIndex(indexTerpilih);
            tampilkanPengaturanPeriode(indexTerpilih);
        } else {
            tKuotaSiswa.setText("");
            tLinkSpreadsheetJawaban.setText("");
            tglBukaTutupPPDB.setSelected(false);
            bersihkanJadwal();
        }
    }

    private void tampilkanPengaturanPeriode(int index) {
        if (index < 0 || index >= daftarTahunPelajaran.size()) {
            return;
        }
        
        modelTahunPelajaran tahunPelajaran = daftarTahunPelajaran.get(index);
        String idTahun = tahunPelajaran.getIdTahun();
        
        // Cari periode PPDB untuk tahun ini
        modelPeriodePPDB periode = null;
        for (modelPeriodePPDB p : daftarPeriode) {
            if (idTahun.equals(p.getIdTahun())) {
                periode = p;
                break;
            }
        }
        
        // Jika belum ada periode, tampilkan default
        if (periode == null) {
            tKuotaSiswa.setText("0");
            tLinkSpreadsheetJawaban.setText("");
            tglBukaTutupPPDB.setSelected(false);
            jLabel17.setText("Ditutup");
            bersihkanJadwal();
        } else {
            tKuotaSiswa.setText(String.valueOf(periode.getKuota()));
            tLinkSpreadsheetJawaban.setText(periode.getLinkSpreadsheet() == null ? "" : periode.getLinkSpreadsheet());
            tglBukaTutupPPDB.setSelected("dibuka".equalsIgnoreCase(periode.getStatus())
                    || "buka".equalsIgnoreCase(periode.getStatus()));
            jLabel17.setText(tglBukaTutupPPDB.isSelected() ? "Dibuka" : "Ditutup");
            muatJadwal(periode.getIdPeriode());
        }
    }

    private void bersihkanJadwal() {
        jPanel27.removeAll();
        daftarJadwalPeriode.clear();
        jPanel27.revalidate();
        jPanel27.repaint();
    }

    private void muatJadwal(String idPeriode) {
        bersihkanJadwal();
        for (int i = 0; i < semuaJadwal.size(); i++) {
            modelJadwalPpdb jadwal = semuaJadwal.get(i);
            if (idPeriode == null || !idPeriode.equals(jadwal.getIdPeriode())) {
                continue;
            }
            daftarJadwalPeriode.add(jadwal);
            views.component.jadwalPPDDB baris = new views.component.jadwalPPDDB();
            baris.setIdJadwal(jadwal.getIdJadwal());
            baris.setKegiatan(jadwal.getKegiatan());
            baris.setTanggalMulai(parseTanggal(jadwal.getMulai()));
            baris.setTanggalSelesai(parseTanggal(jadwal.getSelesai()));
            jPanel27.add(baris);
        }
        jPanel27.revalidate();
        jPanel27.repaint();
    }

    private Date parseTanggal(String tanggal) {
        if (tanggal == null || tanggal.trim().isEmpty()) {
            return null;
        }
        for (String pola : new String[]{"yyyy-MM-dd", "yyyy-MM-dd HH:mm:ss", "dd-MM-yyyy"}) {
            try {
                return new SimpleDateFormat(pola).parse(tanggal);
            } catch (ParseException ignored) {
                // Coba format tanggal berikutnya.
            }
        }
        return null;
    }

    private String formatTanggal(Date tanggal) {
        return new SimpleDateFormat("yyyy-MM-dd").format(tanggal);
    }

    private List<modelJadwalPpdb> kumpulkanJadwal() {
        List<modelJadwalPpdb> jadwalBaru = new ArrayList<>();
        for (int i = 0; i < jPanel27.getComponentCount(); i++) {
            if (!(jPanel27.getComponent(i) instanceof views.component.jadwalPPDDB)) {
                continue;
            }
            views.component.jadwalPPDDB baris
                    = (views.component.jadwalPPDDB) jPanel27.getComponent(i);
            if (baris.getKegiatan().trim().isEmpty()
                    || baris.getKegiatan().trim().length() > 150
                    || baris.getTanggalMulai() == null
                    || baris.getTanggalSelesai() == null) {
                views.dialog.info.ModalWarning.showWarning(this, "Peringatan",
                        "Lengkapi kegiatan (maksimal 150 karakter), tanggal mulai, dan tanggal selesai pada setiap tahap.");
                return null;
            }
            if (baris.getTanggalSelesai().before(baris.getTanggalMulai())) {
                views.dialog.info.ModalWarning.showWarning(this, "Peringatan",
                        "Tanggal selesai tahap tidak boleh mendahului tanggal mulai.");
                return null;
            }

            modelJadwalPpdb jadwal = new modelJadwalPpdb();
            jadwal.setIdJadwal(baris.getIdJadwal());
            jadwal.setKegiatan(baris.getKegiatan().trim());
            jadwal.setMulai(formatTanggal(baris.getTanggalMulai()));
            jadwal.setSelesai(formatTanggal(baris.getTanggalSelesai()));
            jadwalBaru.add(jadwal);
        }
        return jadwalBaru;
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
        btnSimpanPengaturan = new javax.swing.JButton();
        jPanel15 = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jPanel10 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel11 = new javax.swing.JPanel();
        jLabel17 = new javax.swing.JLabel();
        tglBukaTutupPPDB = new javax.swing.JToggleButton();
        jPanel9 = new javax.swing.JPanel();
        jPanel12 = new javax.swing.JPanel();
        jPanel13 = new javax.swing.JPanel();
        cTahunPelajaran = new javax.swing.JComboBox<>();
        jLabel2 = new javax.swing.JLabel();
        jPanel14 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        tKuotaSiswa = new javax.swing.JTextField();
        jPanel3 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        jPanel16 = new javax.swing.JPanel();
        jPanel20 = new javax.swing.JPanel();
        jPanel17 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        tLinkSpreadsheetJawaban = new javax.swing.JTextField();
        jPanel21 = new javax.swing.JPanel();
        jPanel22 = new javax.swing.JPanel();
        lblTerakhirSinkron = new javax.swing.JLabel();
        btnUjiKoneksi = new javax.swing.JButton();
        jPanel4 = new javax.swing.JPanel();
        jPanel23 = new javax.swing.JPanel();
        btnTambahTahap = new javax.swing.JButton();
        jLabel11 = new javax.swing.JLabel();
        jPanel24 = new javax.swing.JPanel();
        jPanel25 = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();
        jPanel26 = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jPanel27 = new javax.swing.JPanel();
        jLabel12 = new javax.swing.JLabel();

        setLayout(new java.awt.BorderLayout());

        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 16, 0));
        pnlHeader.setMinimumSize(new java.awt.Dimension(958, 69));
        pnlHeader.setOpaque(false);

        lblHeader.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 20)); // NOI18N
        lblHeader.setForeground(new java.awt.Color(22, 32, 27));
        lblHeader.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHeader.setText("Pengaturan PPDB");
        lblHeader.setMaximumSize(new java.awt.Dimension(627, 25));
        lblHeader.setMinimumSize(new java.awt.Dimension(627, 25));
        lblHeader.setPreferredSize(new java.awt.Dimension(627, 25));

        lblHeader1.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        lblHeader1.setForeground(new java.awt.Color(102, 112, 107));
        lblHeader1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHeader1.setText("Atur tahun pelajaran, kuota, jadwal, dan tautan Google Forms pendaftaran");
        lblHeader1.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 0, 0));
        lblHeader1.setMaximumSize(new java.awt.Dimension(627, 28));
        lblHeader1.setMinimumSize(new java.awt.Dimension(627, 28));
        lblHeader1.setPreferredSize(new java.awt.Dimension(627, 28));

        btnSimpanPengaturan.setBackground(new java.awt.Color(20, 77, 50));
        btnSimpanPengaturan.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnSimpanPengaturan.setForeground(new java.awt.Color(255, 255, 255));
        btnSimpanPengaturan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/IconCheckPutih.png"))); // NOI18N
        btnSimpanPengaturan.setText("Simpan Pengaturan");
        btnSimpanPengaturan.setIconTextGap(8);
        btnSimpanPengaturan.setMargin(new java.awt.Insets(0, 16, 0, 16));
        btnSimpanPengaturan.setMaximumSize(new java.awt.Dimension(130, 40));
        btnSimpanPengaturan.setMinimumSize(new java.awt.Dimension(130, 40));
        btnSimpanPengaturan.setPreferredSize(new java.awt.Dimension(130, 40));
        btnSimpanPengaturan.addActionListener(this::btnSimpanPengaturanActionPerformed);

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lblHeader1, javax.swing.GroupLayout.PREFERRED_SIZE, 490, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblHeader, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 344, Short.MAX_VALUE)
                .addComponent(btnSimpanPengaturan, javax.swing.GroupLayout.PREFERRED_SIZE, 198, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(btnSimpanPengaturan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlHeaderLayout.createSequentialGroup()
                        .addComponent(lblHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, 0)
                        .addComponent(lblHeader1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(0, 0, Short.MAX_VALUE))
        );

        add(pnlHeader, java.awt.BorderLayout.PAGE_START);

        jPanel15.setLayout(new java.awt.BorderLayout(16, 16));

        jPanel1.setPreferredSize(new java.awt.Dimension(307, 156));
        jPanel1.setLayout(new java.awt.BorderLayout(16, 16));

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setPreferredSize(new java.awt.Dimension(307, 155));
        jPanel2.setLayout(new java.awt.BorderLayout());

        jPanel10.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 0, 24));
        jPanel10.setOpaque(false);
        jPanel10.setPreferredSize(new java.awt.Dimension(319, 40));
        jPanel10.setLayout(new java.awt.BorderLayout());

        jLabel1.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        jLabel1.setText("Periode & Kuota");
        jPanel10.add(jLabel1, java.awt.BorderLayout.LINE_START);

        jPanel11.setOpaque(false);
        jPanel11.setPreferredSize(new java.awt.Dimension(114, 24));
        jPanel11.setLayout(new java.awt.GridLayout(1, 2, 8, 8));

        jLabel17.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        jLabel17.setText("Dibuka");
        jPanel11.add(jLabel17);

        tglBukaTutupPPDB.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/ToggleIcon.png"))); // NOI18N
        tglBukaTutupPPDB.setBorder(null);
        tglBukaTutupPPDB.setContentAreaFilled(false);
        tglBukaTutupPPDB.setFocusPainted(false);
        tglBukaTutupPPDB.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        tglBukaTutupPPDB.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        tglBukaTutupPPDB.addActionListener(this::tglBukaTutupPPDBActionPerformed);
        jPanel11.add(tglBukaTutupPPDB);

        jPanel10.add(jPanel11, java.awt.BorderLayout.LINE_END);

        jPanel2.add(jPanel10, java.awt.BorderLayout.PAGE_START);

        jPanel9.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 24, 24));
        jPanel9.setOpaque(false);
        jPanel9.setLayout(new java.awt.BorderLayout(8, 8));

        jPanel12.setOpaque(false);
        jPanel12.setLayout(new java.awt.BorderLayout(16, 16));

        jPanel13.setOpaque(false);
        jPanel13.setLayout(new java.awt.BorderLayout(8, 8));

        cTahunPelajaran.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        cTahunPelajaran.addActionListener(this::cTahunPelajaranActionPerformed);
        jPanel13.add(cTahunPelajaran, java.awt.BorderLayout.CENTER);

        jLabel2.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel2.setText("Tahun Pelajaran");
        jLabel2.setPreferredSize(new java.awt.Dimension(97, 24));
        jPanel13.add(jLabel2, java.awt.BorderLayout.PAGE_START);

        jPanel12.add(jPanel13, java.awt.BorderLayout.CENTER);

        jPanel14.setOpaque(false);
        jPanel14.setPreferredSize(new java.awt.Dimension(96, 57));
        jPanel14.setLayout(new java.awt.BorderLayout(8, 8));

        jLabel3.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel3.setText("Kuota Siswa");
        jLabel3.setPreferredSize(new java.awt.Dimension(73, 24));
        jPanel14.add(jLabel3, java.awt.BorderLayout.PAGE_START);

        tKuotaSiswa.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tKuotaSiswa.setText("120");
        tKuotaSiswa.setMargin(new java.awt.Insets(2, 8, 2, 8));
        tKuotaSiswa.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                tKuotaSiswaKeyTyped(evt);
            }
        });
        jPanel14.add(tKuotaSiswa, java.awt.BorderLayout.CENTER);

        jPanel12.add(jPanel14, java.awt.BorderLayout.LINE_END);

        jPanel9.add(jPanel12, java.awt.BorderLayout.CENTER);

        jPanel2.add(jPanel9, java.awt.BorderLayout.CENTER);

        jPanel1.add(jPanel2, java.awt.BorderLayout.PAGE_START);

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setPreferredSize(new java.awt.Dimension(307, 338));
        jPanel3.setLayout(new java.awt.BorderLayout());

        jLabel4.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        jLabel4.setText("Tautan Google Forms ");
        jLabel4.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 0, 24));
        jLabel4.setPreferredSize(new java.awt.Dimension(147, 40));
        jPanel3.add(jLabel4, java.awt.BorderLayout.PAGE_START);

        jPanel16.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 24, 24));
        jPanel16.setOpaque(false);
        jPanel16.setLayout(new java.awt.BorderLayout());

        jPanel20.setOpaque(false);
        jPanel20.setPreferredSize(new java.awt.Dimension(319, 160));
        jPanel20.setLayout(new java.awt.BorderLayout());

        jPanel17.setOpaque(false);
        jPanel17.setPreferredSize(new java.awt.Dimension(319, 72));
        jPanel17.setLayout(new java.awt.BorderLayout());

        jLabel6.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel6.setText("Link Spreadsheet Jawaban");
        jLabel6.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 8, 0));
        jLabel6.setPreferredSize(new java.awt.Dimension(137, 32));
        jPanel17.add(jLabel6, java.awt.BorderLayout.PAGE_START);

        tLinkSpreadsheetJawaban.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tLinkSpreadsheetJawaban.setText("https://docs.google.com/spreadsheets/d/1Ppdb-DU-Kepel/edit");
        jPanel17.add(tLinkSpreadsheetJawaban, java.awt.BorderLayout.CENTER);

        jPanel20.add(jPanel17, java.awt.BorderLayout.PAGE_START);

        jPanel16.add(jPanel20, java.awt.BorderLayout.PAGE_START);

        jPanel21.setOpaque(false);
        jPanel21.setLayout(new java.awt.BorderLayout());

        jPanel22.setOpaque(false);
        jPanel22.setPreferredSize(new java.awt.Dimension(259, 40));
        jPanel22.setLayout(new java.awt.BorderLayout());

        lblTerakhirSinkron.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        lblTerakhirSinkron.setText("Sinkron 10:24");
        jPanel22.add(lblTerakhirSinkron, java.awt.BorderLayout.CENTER);

        btnUjiKoneksi.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnUjiKoneksi.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/iconAudi_IconDownload.png"))); // NOI18N
        btnUjiKoneksi.setText("Uji Koneksi");
        btnUjiKoneksi.setPreferredSize(new java.awt.Dimension(133, 23));
        btnUjiKoneksi.addActionListener(this::btnUjiKoneksiActionPerformed);
        jPanel22.add(btnUjiKoneksi, java.awt.BorderLayout.LINE_END);

        jPanel21.add(jPanel22, java.awt.BorderLayout.PAGE_END);

        jPanel16.add(jPanel21, java.awt.BorderLayout.CENTER);

        jPanel3.add(jPanel16, java.awt.BorderLayout.CENTER);

        jPanel1.add(jPanel3, java.awt.BorderLayout.CENTER);

        jPanel15.add(jPanel1, java.awt.BorderLayout.LINE_START);

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.setLayout(new java.awt.BorderLayout());

        jPanel23.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 0, 24));
        jPanel23.setOpaque(false);
        jPanel23.setPreferredSize(new java.awt.Dimension(664, 56));
        jPanel23.setLayout(new java.awt.BorderLayout());

        btnTambahTahap.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnTambahTahap.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/IconPlusHijau.png"))); // NOI18N
        btnTambahTahap.setText("Tambah Tahap");
        btnTambahTahap.setPreferredSize(new java.awt.Dimension(156, 23));
        btnTambahTahap.addActionListener(this::btnTambahTahapActionPerformed);
        jPanel23.add(btnTambahTahap, java.awt.BorderLayout.LINE_END);

        jLabel11.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        jLabel11.setText("Jadwal PPDB  (Maksimal 4 Tahap)");
        jPanel23.add(jLabel11, java.awt.BorderLayout.LINE_START);

        jPanel4.add(jPanel23, java.awt.BorderLayout.PAGE_START);

        jPanel24.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 24, 24));
        jPanel24.setOpaque(false);
        jPanel24.setLayout(new java.awt.BorderLayout());

        jPanel25.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 8, 0));
        jPanel25.setOpaque(false);
        jPanel25.setPreferredSize(new java.awt.Dimension(348, 24));
        jPanel25.setLayout(new java.awt.BorderLayout(8, 8));

        jLabel10.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 12)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(102, 112, 107));
        jLabel10.setText("KEGIATAN");
        jPanel25.add(jLabel10, java.awt.BorderLayout.CENTER);

        jPanel26.setOpaque(false);
        jPanel26.setPreferredSize(new java.awt.Dimension(248, 28));
        jPanel26.setLayout(new java.awt.GridLayout(1, 0, 8, 8));

        jLabel8.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 12)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(102, 112, 107));
        jLabel8.setText("MULAI");
        jPanel26.add(jLabel8);

        jLabel9.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 12)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(102, 112, 107));
        jLabel9.setText("SELESAI");
        jPanel26.add(jLabel9);

        jPanel25.add(jPanel26, java.awt.BorderLayout.LINE_START);

        jPanel24.add(jPanel25, java.awt.BorderLayout.PAGE_START);

        jPanel27.setOpaque(false);
        jPanel27.setLayout(new javax.swing.BoxLayout(jPanel27, javax.swing.BoxLayout.Y_AXIS));
        jPanel24.add(jPanel27, java.awt.BorderLayout.CENTER);

        jLabel12.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        jLabel12.setText("Jadwal dan kuota ini otomatis tampil di Dashboard PPDB");
        jPanel24.add(jLabel12, java.awt.BorderLayout.PAGE_END);

        jPanel4.add(jPanel24, java.awt.BorderLayout.CENTER);

        jPanel15.add(jPanel4, java.awt.BorderLayout.CENTER);

        add(jPanel15, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void btnSimpanPengaturanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanPengaturanActionPerformed
        int indexTahun = cTahunPelajaran.getSelectedIndex();
        if (indexTahun < 0 || indexTahun >= daftarTahunPelajaran.size()) {
            views.dialog.info.ModalWarning.showWarning(this, "Peringatan",
                    "Pilih tahun pelajaran yang akan disimpan.");
            return;
        }

        int kuota;
        try {
            kuota = Integer.parseInt(tKuotaSiswa.getText().trim());
            if (kuota < 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            views.dialog.info.ModalWarning.showWarning(this, "Kuota Tidak Valid",
                    "Kuota harus berupa bilangan bulat positif atau nol.");
            return;
        }
        
        List<modelJadwalPpdb> jadwalBaru = kumpulkanJadwal();
        if (jadwalBaru == null) {
            return;
        }
        
        modelTahunPelajaran tahunPelajaran = daftarTahunPelajaran.get(indexTahun);
        String idTahun = tahunPelajaran.getIdTahun();
        
        // Cari periode PPDB untuk tahun ini
        modelPeriodePPDB periode = null;
        for (modelPeriodePPDB p : daftarPeriode) {
            if (idTahun.equals(p.getIdTahun())) {
                periode = p;
                break;
            }
        }
        
        // Validasi: Jika user mau membuka periode ini, cek apakah ada periode lain yang sudah dibuka
        if (tglBukaTutupPPDB.isSelected()) {
            // Cek apakah ada periode lain yang dibuka
            boolean adaPeriodeLainDibuka = false;
            String namaTahunDibuka = "";
            for (modelPeriodePPDB p : daftarPeriode) {
                if ((periode == null || !p.getIdPeriode().equals(periode.getIdPeriode())) 
                        && "Buka".equalsIgnoreCase(p.getStatus())) {
                    adaPeriodeLainDibuka = true;
                    namaTahunDibuka = p.getNamaTahun();
                    break;
                }
            }
            
            if (adaPeriodeLainDibuka) {
                views.dialog.info.ModalWarning.showWarning(this, "Tidak Bisa Membuka Periode",
                        "Hanya boleh ada 1 periode PPDB yang dibuka.\n"
                        + "Periode " + namaTahunDibuka + " sedang dibuka.\n"
                        + "Tutup periode tersebut terlebih dahulu.");
                return;
            }
        }
        
        boolean baru = periode == null;
        if (baru) {
            periode = new modelPeriodePPDB();
            periode.setIdPeriode();
            periode.setIdTahun(idTahun);
        }
        periode.setKuota(kuota);
        if (tglBukaTutupPPDB.isSelected()) {
            periode.setStatus("Buka");
        } else {
            periode.setStatus("Tutup");
        }
        periode.setLinkSpreadsheet(tLinkSpreadsheetJawaban.getText().trim());
        if (!periode.simpanDenganJadwal(jadwalBaru, baru)) {
            return;
        }

        views.dialog.info.ModalInformasi.showMessage(this, "Berhasil",
                "Pengaturan PPDB berhasil disimpan.");
        loadPengaturanPPDB();
    }//GEN-LAST:event_btnSimpanPengaturanActionPerformed

    private void tglBukaTutupPPDBActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tglBukaTutupPPDBActionPerformed
        jLabel17.setText(tglBukaTutupPPDB.isSelected() ? "Dibuka" : "Ditutup");
    }//GEN-LAST:event_tglBukaTutupPPDBActionPerformed

    private void cTahunPelajaranActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cTahunPelajaranActionPerformed
        // TODO add your handling code here:
        if (!sedangMemuat) {
            tampilkanPengaturanPeriode(cTahunPelajaran.getSelectedIndex());
        }
    }//GEN-LAST:event_cTahunPelajaranActionPerformed

    private void tKuotaSiswaKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tKuotaSiswaKeyTyped
        if (!Character.isDigit(evt.getKeyChar()) && !Character.isISOControl(evt.getKeyChar())) {
            evt.consume();
        }
    }//GEN-LAST:event_tKuotaSiswaKeyTyped

    private void btnTambahTahapActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahTahapActionPerformed
        views.component.jadwalPPDDB baris = new views.component.jadwalPPDDB();
        baris.setKegiatan("");
        jPanel27.add(baris);
        jPanel27.revalidate();
        jPanel27.repaint();
    }//GEN-LAST:event_btnTambahTahapActionPerformed

    private void btnUjiKoneksiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUjiKoneksiActionPerformed
        String link = tLinkSpreadsheetJawaban.getText().trim();
        btnUjiKoneksi.setEnabled(false);
        btnUjiKoneksi.setText("Menguji...");
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() {
                return new config.GoogleFormsServices().periksaSpreadsheet(link);
            }

            @Override
            protected void done() {
                btnUjiKoneksi.setEnabled(true);
                btnUjiKoneksi.setText("Uji Koneksi");
                try {
                    String kesalahan = get();
                    if (kesalahan == null) {
                        lblTerakhirSinkron.setText("Koneksi berhasil");
                        views.dialog.info.ModalInformasi.showMessage(PengaturanPPDBPanel.this,
                                "Berhasil", "Spreadsheet dapat diakses dan susunan 21 kolom sesuai.");
                    } else {
                        lblTerakhirSinkron.setText("Spreadsheet belum sesuai");
                        views.dialog.info.ModalGagal.showGagal(PengaturanPPDBPanel.this,
                                "Validasi spreadsheet", kesalahan);
                    }
                } catch (Exception e) {
                    lblTerakhirSinkron.setText("Koneksi gagal");
                    views.dialog.info.ModalGagal.showGagal(PengaturanPPDBPanel.this,
                            "Gagal", "Gagal menguji koneksi.");
                }
            }
        }.execute();
    }//GEN-LAST:event_btnUjiKoneksiActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnSimpanPengaturan;
    private javax.swing.JButton btnTambahTahap;
    private javax.swing.JButton btnUjiKoneksi;
    private javax.swing.JComboBox<String> cTahunPelajaran;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel13;
    private javax.swing.JPanel jPanel14;
    private javax.swing.JPanel jPanel15;
    private javax.swing.JPanel jPanel16;
    private javax.swing.JPanel jPanel17;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel20;
    private javax.swing.JPanel jPanel21;
    private javax.swing.JPanel jPanel22;
    private javax.swing.JPanel jPanel23;
    private javax.swing.JPanel jPanel24;
    private javax.swing.JPanel jPanel25;
    private javax.swing.JPanel jPanel26;
    private javax.swing.JPanel jPanel27;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JLabel lblHeader;
    private javax.swing.JLabel lblHeader1;
    private javax.swing.JLabel lblTerakhirSinkron;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JTextField tKuotaSiswa;
    private javax.swing.JTextField tLinkSpreadsheetJawaban;
    private javax.swing.JToggleButton tglBukaTutupPPDB;
    // End of variables declaration//GEN-END:variables
}
