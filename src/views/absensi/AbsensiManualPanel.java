/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package views.absensi;

import com.formdev.flatlaf.ui.FlatLineBorder;
import java.awt.Color;
import java.awt.Insets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.Timer;
import models.modelAbsensi;
import models.modelAturanAbsensi;
import models.modelKelas;
import models.modelSiswa;
import models.session;
import views.component.CardSiswaManual;
import views.util.UiStyles;
import views.dialog.info.ModalInformasi;
import views.dialog.info.ModalKonfirmasii;
import views.dialog.info.ModalWarning;

/**
 *
 * @author asus4
 */
public class AbsensiManualPanel extends javax.swing.JPanel {

    // list untuk nyimpen data siswa
    private List<modelSiswa> daftarSiswa = new ArrayList<>();
    // list untuk nyimpen card siswa
    private List<CardSiswaManual> daftarCard = new ArrayList<>();
    // card yang lagi dipilih
    private CardSiswaManual cardTerpilih = null;
    
    // mode absensi berangkat atau pulang
    private String modeAbsensi = "BERANGKAT";
    
    // aturan absensi dari database
    private modelAturanAbsensi aturanAbsensi = null;
    
    // warna untuk tiap status
    private String warnaHadir = "#CCFFCC";
    private String warnaSakit = "#FFE5CC";
    private String warnaIzin = "#CCEBFF";
    private String warnaAlpa = "#FFCCCC";
    
    // timer untuk update waktu otomatis
    private Timer timerWaktu = null;

    public AbsensiManualPanel() {
        initComponents();
        setupStyle();
        loadAturanAbsensi();
        loadKelas();
        setWaktuOtomatis();
        updateStatusOtomatis();
        startTimerWaktu();
    }
    
    // load aturan absensi dari database
    void loadAturanAbsensi() {
        List<modelAturanAbsensi> daftarAturan = new modelAturanAbsensi().tampilSemua();
        if (daftarAturan.isEmpty() == false) {
            aturanAbsensi = daftarAturan.get(0);
        }
    }
    
    // atur style dan konfigurasi komponen
    void setupStyle() {
        // atur icon dan style
        UiStyles.setSvgIcon(jLabel21, "search.svg");
        UiStyles.setRoundedPanel(jPanel45, 0, 0, 0, 0, 32, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel58, 0, 0, 0, 0, 32, "#ECEDEB", 1f);
        UiStyles.setComboBoxStyle(cKelas);
        UiStyles.setComboBoxStyle(cStatus);
        UiStyles.setRoundedPanel(jPanel49, 8, 0, 8, 16, 32, "#ECEDEB", 1f);
        UiStyles.setSearchField(tCariAbsensiManual, "Cari nama siswa…");
        UiStyles.setPrimaryButton(bSimpanAbsensi);
        UiStyles.setRoundedPanel(jPanel63, 0, 0, 0, 0, 999, "#1B5E3D", 1f);
        UiStyles.setRoundedPanel(jPanel61, 16, 16, 16, 16, 24, "#F4FAF6", 1f);
        UiStyles.setRoundedPanel(jPanel69, 16, 16, 16, 16, 24, "#F4FAF6", 2f);
        UiStyles.setRoundedPanel(jPanel72, 16, 16, 16, 16, 24, "#F4FAF6", 2f);
        UiStyles.setRoundedPanel(jPanel71, 16, 16, 16, 16, 24, "#F4FAF6", 2f);
        UiStyles.setRoundedPanel(jPanel2, 0, 0, 0, 0, 8, warnaHadir, 1f);
        
        // atur field waktu agar tidak bisa diedit
        tWaktu.setBackground(new Color(246, 247, 245));
        tWaktu.setForeground(new Color(102, 112, 107));
        
        setupScrollPane();
        resetPreview();
    }
    
    // atur scroll pane untuk container siswa
    void setupScrollPane() {
        jScrollPane1.setBorder(new FlatLineBorder(new Insets(2, 2, 2, 2), Color.decode("#ECEDEB"), 2f, 24));
        jScrollPane1.setBackground(Color.WHITE);
        
        // hapus semua card dulu
        containerSiswa.removeAll();
        UiStyles.setRoundedPanel(containerSiswa, 0, 0, 0, 0, 24, "#FFFFFF", 0f);
    }
    
    // isi waktu otomatis dengan waktu sekarang
    void setWaktuOtomatis() {
        SimpleDateFormat formatWaktu = new SimpleDateFormat("HH:mm");
        String waktuSekarang = formatWaktu.format(new Date());
        tWaktu.setText(waktuSekarang);
    }
    
    // mulai timer untuk update waktu setiap menit
    void startTimerWaktu() {
        if (timerWaktu != null) {
            timerWaktu.stop();
        }
        
        // timer update setiap 1 detik untuk memastikan waktu selalu akurat
        timerWaktu = new Timer(1000, (e) -> {
            setWaktuOtomatis();
        });
        timerWaktu.start();
    }
    
    // stop timer waktu
    void stopTimerWaktu() {
        if (timerWaktu != null) {
            timerWaktu.stop();
        }
    }
    
    // update status otomatis berdasarkan waktu dan aturan absensi
    void updateStatusOtomatis() {
        if (aturanAbsensi == null) {
            return;
        }
        
        String waktu = tWaktu.getText().trim();
        if (waktu.isEmpty()) {
            return;
        }
        
        String statusOtomatis = tentukanStatus(waktu);
        
        // set combo box ke status otomatis
        for (int i = 0; i < cStatus.getItemCount(); i++) {
            String item = cStatus.getItemAt(i);
            if (item.equalsIgnoreCase(statusOtomatis)) {
                cStatus.setSelectedIndex(i);
                break;
            }
        }
    }
    
    // tentukan status berdasarkan waktu dan mode absensi
    String tentukanStatus(String waktu) {
        if (aturanAbsensi == null) {
            return "Hadir";
        }
        
        try {
            // convert waktu ke integer untuk perbandingan hhmm
            int waktuInt = Integer.parseInt(waktu.replace(":", ""));
            
            if (modeAbsensi.equals("BERANGKAT")) {
                // cek waktu berangkat
                String mulai = aturanAbsensi.getMulaiBerangkat();
                String tutup = aturanAbsensi.getTutupBerangkat();
                
                if (mulai != null && tutup != null) {
                    int mulaiInt = Integer.parseInt(mulai.replace(":", ""));
                    int tutupInt = Integer.parseInt(tutup.replace(":", ""));
                    
                    // jika sebelum mulai atau setelah tutup tidak bisa absen berangkat
                    if (waktuInt < mulaiInt || waktuInt > tutupInt) {
                        return "Alpa";
                    }
                }
                
                // default hadir untuk berangkat
                return "Hadir";
                
            } else if (modeAbsensi.equals("PULANG")) {
                // cek waktu pulang
                String jamPulang = aturanAbsensi.getJamPulang();
                String tutupPulang = aturanAbsensi.getTutupPulang();
                
                if (jamPulang != null && tutupPulang != null) {
                    int jamPulangInt = Integer.parseInt(jamPulang.replace(":", ""));
                    int tutupPulangInt = Integer.parseInt(tutupPulang.replace(":", ""));
                    
                    // jika sebelum jam pulang atau setelah tutup pulang
                    if (waktuInt < jamPulangInt || waktuInt > tutupPulangInt) {
                        return "Alpa";
                    }
                }
                
                // default hadir untuk pulang
                return "Hadir";
            }
            
        } catch (NumberFormatException e) {
            // jika error parsing waktu default hadir
            return "Hadir";
        }
        
        return "Hadir";
    }
    
    // muat daftar kelas ke combo box
    void loadKelas() {
        cKelas.removeAllItems();
        cKelas.addItem("Pilih Kelas");
        
        // ambil semua kelas dari database
        List<modelKelas> daftarKelas = new modelKelas().tampilSemua();
        
        // looping semua kelas
        for (int i = 0; i < daftarKelas.size(); i++) {
            modelKelas kelas = daftarKelas.get(i);
            cKelas.addItem(kelas.getNamaKelas());
        }
        
        cKelas.setSelectedIndex(0);
    }
    
    void loadDataSiswa() {
        Object pilihanKelas = cKelas.getSelectedItem();
        
        if (pilihanKelas == null || pilihanKelas.toString().equals("Pilih Kelas")) {
            containerSiswa.removeAll();
            daftarCard.clear();
            jLabel24.setText("Pilih Siswa (0)");
            containerSiswa.revalidate();
            containerSiswa.repaint();
            return;
        }
        
        String namaKelas = pilihanKelas.toString();
        String kataKunci = tCariAbsensiManual.getText().trim();
        
        modelKelas kelasFilter = null;
        List<modelKelas> daftarKelas = new modelKelas().tampilSemua();
        for (modelKelas kelas : daftarKelas) {
            if (kelas.getNamaKelas().equals(namaKelas)) {
                kelasFilter = kelas;
                break;
            }
        }
        
        if (kelasFilter == null) {
            return;
        }
        
        modelSiswa siswaModel = new modelSiswa();
        if (kataKunci.isEmpty()) {
            daftarSiswa = siswaModel.tampilBerdasarkanKelas(kelasFilter.getIdKelas());
        } else {
            daftarSiswa = siswaModel.cariSiswa(kataKunci, kelasFilter.getIdKelas());
        }
        
        updateCardSiswa();
    }
    
    void updateCardSiswa() {
        containerSiswa.removeAll();
        daftarCard.clear();
        
        for (modelSiswa siswa : daftarSiswa) {
            CardSiswaManual card = new CardSiswaManual();
            card.isiDataSiswa(
                siswa.getIdSiswa(),
                siswa.getNis(),
                siswa.getNamaLengkap(),
                siswa.getNamaKelas(),
                siswa.getJenisKelamin(),
                siswa.getAlamat(),
                siswa.getNamaWali()
            );
            
            card.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent evt) {
                    handleCardClick(card);
                }
            });
            
            containerSiswa.add(card);
            daftarCard.add(card);
        }
        
        jLabel24.setText("Pilih Siswa (" + daftarSiswa.size() + ")");
        containerSiswa.revalidate();
        containerSiswa.repaint();
        resetPreview();
    }
    
    void handleCardClick(CardSiswaManual card) {
        if (cardTerpilih != null && cardTerpilih != card) {
            cardTerpilih.setTerpilih(false);
        }
        
        cardTerpilih = card;
        
        if (card.isTerpilih()) {
            updatePreview(card);
        } else {
            resetPreview();
            cardTerpilih = null;
        }
    }
    
    void updatePreview(CardSiswaManual card) {
        String inisial = buatInisial(card.getNamaSiswa());
        lblHurufDepan.setText(inisial);
        
        tNama.setText(card.getNamaSiswa());
        tNisKelas.setText("NIS " + card.getNis() + " · Kelas " + card.getKelas());
        tWali.setText("Wali: " + card.getNamaWali());
        
        String jenisKelamin = card.getJenisKelamin().equalsIgnoreCase("P") ? "Perempuan" : "Laki-laki";
        tJenisKelamin.setText(jenisKelamin);
        
        tAlamat.setText(card.getAlamat());
        
        updateStatusPreview();
        
        jPanel61.setVisible(true);
        jPanel66.setVisible(true);
    }
    
    void resetPreview() {
        lblHurufDepan.setText("-");
        tNama.setText("Belum ada siswa dipilih");
        tNisKelas.setText("-");
        tWali.setText("-");
        tJenisKelamin.setText("-");
        tAlamat.setText("-");
        tStatusAbsensi.setText("-");
        
        UiStyles.setRoundedPanel(jPanel2, 0, 0, 0, 0, 8, "#ECEDEB", 1f);
        
        jPanel61.setVisible(false);
        jPanel66.setVisible(false);
    }
    
    String buatInisial(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            return "?";
        }
        return nama.trim().substring(0, 1).toUpperCase();
    }
    
    void updateStatusPreview() {
        Object statusObj = cStatus.getSelectedItem();
        
        if (statusObj == null || statusObj.toString().equals("Pilih Status")) {
            tStatusAbsensi.setText("-");
            UiStyles.setRoundedPanel(jPanel2, 0, 0, 0, 0, 8, "#ECEDEB", 1f);
            return;
        }
        
        String status = statusObj.toString();
        tStatusAbsensi.setText(status);
        
        String warna = getWarnaStatus(status);
        UiStyles.setRoundedPanel(jPanel2, 0, 0, 0, 0, 8, warna, 1f);
        
        tStatusAbsensi.setForeground(Color.decode("#1B5E3D"));
    }
    
    String getWarnaStatus(String status) {
        if (status == null) {
            return "#ECEDEB";
        }
        
        if (status.equals("Hadir")) {
            return warnaHadir;
        } else if (status.equals("Sakit")) {
            return warnaSakit;
        } else if (status.equals("Izin")) {
            return warnaIzin;
        } else if (status.equals("Alpa")) {
            return warnaAlpa;
        } else {
            return "#ECEDEB";
        }
    }
    
    boolean validasiInput() {
        if (cardTerpilih == null || !cardTerpilih.isTerpilih()) {
            ModalWarning.showWarning(this, "Peringatan", "Silakan pilih siswa terlebih dahulu!");
            return false;
        }
        
        Object statusObj = cStatus.getSelectedItem();
        if (statusObj == null || statusObj.toString().equals("Pilih Status")) {
            ModalWarning.showWarning(this, "Peringatan", "Silakan pilih status kehadiran!");
            return false;
        }
        
        return true;
    }
    
    void simpanAbsensi() {
        if (!validasiInput()) {
            return;
        }
        
        String idSiswa = cardTerpilih.getIdSiswa();
        String namaSiswa = cardTerpilih.getNamaSiswa();
        String status = cStatus.getSelectedItem().toString();
        String waktu = tWaktu.getText().trim();
        
        boolean konfirmasi = ModalKonfirmasii.showConfirmation(this, 
            "Konfirmasi Absensi", 
            "Yakin simpan absensi untuk " + namaSiswa + "?",
            "Status: " + status + " · Waktu: " + waktu);
        
        if (!konfirmasi) {
            return;
        }
        
        SimpleDateFormat formatTanggal = new SimpleDateFormat("yyyy-MM-dd");
        String tanggalHariIni = formatTanggal.format(new Date());
        
        modelAbsensi absensiCek = new modelAbsensi();
        boolean sudahAbsen = absensiCek.cekSudahAbsen(idSiswa, tanggalHariIni);
        
        // jika mode pulang dan sudah ada absensi hari ini update saja
        if (modeAbsensi.equals("PULANG") && sudahAbsen) {
            // ambil data absensi yang sudah ada
            modelAbsensi absensiLama = absensiCek.ambilAbsensiHariIni(idSiswa, tanggalHariIni);
            
            if (absensiLama == null) {
                ModalWarning.showWarning(this, "Gagal", "Data absensi tidak ditemukan");
                return;
            }
            
            // update dengan data pulang
            absensiLama.setPulangPada(tanggalHariIni + " " + waktu + ":00");
            absensiLama.setMetodePulang("Manual");
            
            if (absensiLama.ubah()) {
                ModalInformasi.showMessage(this, 
                    "Berhasil Disimpan", 
                    "Absensi pulang untuk " + namaSiswa + " berhasil dicatat pada waktu " + waktu);
                reset();
            } else {
                ModalWarning.showWarning(this, "Gagal", "Gagal menyimpan absensi pulang. Silakan coba lagi.");
            }
            return;
        }
        
        // jika mode berangkat dan sudah absen warning
        if (modeAbsensi.equals("BERANGKAT") && sudahAbsen) {
            ModalWarning.showWarning(this, "Peringatan", "Siswa " + namaSiswa + " sudah tercatat absen berangkat hari ini!");
            return;
        }
        
        // buat absensi baru
        modelAbsensi absensi = new modelAbsensi();
        absensi.setIdAbsensi();
        absensi.setTanggal(tanggalHariIni);
        absensi.setStatus(status);
        
        // cek mode absensi berangkat atau pulang
        if (modeAbsensi.equals("BERANGKAT")) {
            absensi.setBerangkatPada(tanggalHariIni + " " + waktu + ":00");
            absensi.setMetodeBerangkat("Manual");
        } else if (modeAbsensi.equals("PULANG")) {
            absensi.setPulangPada(tanggalHariIni + " " + waktu + ":00");
            absensi.setMetodePulang("Manual");
        }
        
        absensi.setCatatan("Absensi manual oleh operator");
        
        String idRiwayat = absensi.ambilIdRiwayat(idSiswa);
        if (idRiwayat == null) {
            ModalWarning.showWarning(this, "Gagal", "Siswa belum memiliki kelas. Silakan hubungi administrator.");
            return;
        }
        absensi.setIdRiwayat(idRiwayat);
        
        String idAturan = absensi.ambilIdAturan();
        if (idAturan == null) {
            ModalWarning.showWarning(this, "Gagal", "Aturan absensi belum dikonfigurasi. Silakan hubungi administrator.");
            return;
        }
        absensi.setIdAturan(idAturan);
        
        String dicatatOleh = session.idPengguna;
        if (dicatatOleh == null) {
            dicatatOleh = "SYSTEM";
        }
        absensi.setDicatatOleh(dicatatOleh);
        
        if (absensi.tambah()) {
            String pesanMode = modeAbsensi.equals("BERANGKAT") ? "berangkat" : "pulang";
            ModalInformasi.showMessage(this, 
                "Berhasil Disimpan", 
                "Absensi " + pesanMode + " untuk " + namaSiswa + " berhasil disimpan dengan status " + status + " pada waktu " + waktu);
            reset();
        } else {
            ModalWarning.showWarning(this, "Gagal", "Gagal menyimpan absensi. Silakan coba lagi.");
        }
    }
    
    void reset() {
        if (cardTerpilih != null) {
            cardTerpilih.setTerpilih(false);
            cardTerpilih = null;
        }
        cStatus.setSelectedIndex(0);
        setWaktuOtomatis();
        updateStatusOtomatis();
        resetPreview();
    }
    
    // set mode absensi dari luar berangkat atau pulang
    public void setModeAbsensi(String mode) {
        if (mode == null) {
            return;
        }
        
        String modeUpper = mode.toUpperCase();
        if (modeUpper.equals("BERANGKAT") || modeUpper.equals("PULANG")) {
            this.modeAbsensi = modeUpper;
            updateStatusOtomatis();
        }
    }
    
    // pilih siswa otomatis berdasarkan nis dan kelas
    public void pilihSiswaOtomatis(String nis, String namaKelas) {
        if (nis == null || nis.isEmpty()) {
            return;
        }
        
        // set combo kelas terlebih dahulu
        if (namaKelas != null && namaKelas.isEmpty() == false) {
            for (int i = 0; i < cKelas.getItemCount(); i++) {
                String item = cKelas.getItemAt(i);
                if (item.equals(namaKelas)) {
                    cKelas.setSelectedIndex(i);
                    break;
                }
            }
        }
        
        // tunggu sebentar agar loadDataSiswa selesai
        javax.swing.SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                // cari dan pilih card siswa berdasarkan nis
                for (int i = 0; i < daftarCard.size(); i++) {
                    CardSiswaManual card = daftarCard.get(i);
                    if (card.getNis().equals(nis)) {
                        // set selected dan trigger event
                        card.setTerpilih(true);
                        handleCardClick(card);
                        
                        // scroll ke card yang dipilih
                        card.scrollRectToVisible(card.getBounds());
                        break;
                    }
                }
            }
        });
    }
    
    // ambil mode absensi saat ini
    public String getModeAbsensi() {
        return this.modeAbsensi;
    }
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel45 = new javax.swing.JPanel();
        jPanel46 = new javax.swing.JPanel();
        jLabel20 = new javax.swing.JLabel();
        jPanel47 = new javax.swing.JPanel();
        jPanel48 = new javax.swing.JPanel();
        cKelas = new javax.swing.JComboBox<>();
        jPanel49 = new javax.swing.JPanel();
        jLabel21 = new javax.swing.JLabel();
        tCariAbsensiManual = new javax.swing.JTextField();
        jPanel50 = new javax.swing.JPanel();
        jPanel51 = new javax.swing.JPanel();
        bSimpanAbsensi = new javax.swing.JButton();
        jPanel52 = new javax.swing.JPanel();
        jPanel53 = new javax.swing.JPanel();
        jLabel22 = new javax.swing.JLabel();
        cStatus = new javax.swing.JComboBox<>();
        jPanel54 = new javax.swing.JPanel();
        jLabel23 = new javax.swing.JLabel();
        tWaktu = new javax.swing.JTextField();
        jPanel55 = new javax.swing.JPanel();
        jLabel24 = new javax.swing.JLabel();
        jPanel56 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        containerSiswa = new javax.swing.JPanel();
        cardSiswaManual1 = new views.component.CardSiswaManual();
        jPanel58 = new javax.swing.JPanel();
        jPanel59 = new javax.swing.JPanel();
        jLabel25 = new javax.swing.JLabel();
        jPanel60 = new javax.swing.JPanel();
        jPanel61 = new javax.swing.JPanel();
        jPanel62 = new javax.swing.JPanel();
        jPanel63 = new javax.swing.JPanel();
        lblHurufDepan = new javax.swing.JLabel();
        jPanel64 = new javax.swing.JPanel();
        jPanel65 = new javax.swing.JPanel();
        tNama = new javax.swing.JLabel();
        tNisKelas = new javax.swing.JLabel();
        tWali = new javax.swing.JLabel();
        jPanel66 = new javax.swing.JPanel();
        jPanel67 = new javax.swing.JPanel();
        jPanel68 = new javax.swing.JPanel();
        jPanel69 = new javax.swing.JPanel();
        lblll = new javax.swing.JLabel();
        tJenisKelamin = new javax.swing.JLabel();
        jPanel72 = new javax.swing.JPanel();
        lbll = new javax.swing.JLabel();
        tAlamat = new javax.swing.JLabel();
        jPanel71 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        tStatusAbsensi = new javax.swing.JLabel();

        setLayout(new java.awt.GridLayout(1, 2, 16, 16));

        jPanel45.setBackground(new java.awt.Color(255, 255, 255));
        jPanel45.setLayout(new java.awt.BorderLayout());

        jPanel46.setBackground(new java.awt.Color(255, 255, 255));
        jPanel46.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 0, 24));
        jPanel46.setOpaque(false);
        jPanel46.setPreferredSize(new java.awt.Dimension(554, 40));
        jPanel46.setLayout(new java.awt.CardLayout());

        jLabel20.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        jLabel20.setForeground(new java.awt.Color(22, 32, 27));
        jLabel20.setText("Absensi Manual");
        jPanel46.add(jLabel20, "card2");

        jPanel45.add(jPanel46, java.awt.BorderLayout.PAGE_START);

        jPanel47.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 24, 24));
        jPanel47.setOpaque(false);
        jPanel47.setLayout(new java.awt.BorderLayout());

        jPanel48.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 16, 0));
        jPanel48.setOpaque(false);
        jPanel48.setPreferredSize(new java.awt.Dimension(465, 56));
        jPanel48.setLayout(new java.awt.BorderLayout(8, 8));

        cKelas.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cKelas.setPreferredSize(new java.awt.Dimension(156, 22));
        cKelas.addActionListener(this::cKelasActionPerformed);
        jPanel48.add(cKelas, java.awt.BorderLayout.LINE_START);

        jPanel49.setBackground(new java.awt.Color(246, 247, 245));
        jPanel49.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 4, 16));
        jPanel49.setPreferredSize(new java.awt.Dimension(256, 32));
        jPanel49.setLayout(new java.awt.BorderLayout());

        jLabel21.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel21.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/IconSearchbaru.png"))); // NOI18N
        jLabel21.setPreferredSize(new java.awt.Dimension(36, 16));
        jPanel49.add(jLabel21, java.awt.BorderLayout.LINE_START);

        tCariAbsensiManual.setBackground(new java.awt.Color(246, 247, 245));
        tCariAbsensiManual.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tCariAbsensiManual.setForeground(new java.awt.Color(102, 112, 107));
        tCariAbsensiManual.setHorizontalAlignment(javax.swing.JTextField.LEFT);
        tCariAbsensiManual.setMargin(new java.awt.Insets(0, 0, 0, 0));
        tCariAbsensiManual.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                tCariAbsensiManualKeyReleased(evt);
            }
        });
        jPanel49.add(tCariAbsensiManual, java.awt.BorderLayout.CENTER);

        jPanel48.add(jPanel49, java.awt.BorderLayout.CENTER);

        jPanel47.add(jPanel48, java.awt.BorderLayout.PAGE_START);

        jPanel50.setOpaque(false);
        jPanel50.setPreferredSize(new java.awt.Dimension(465, 144));
        jPanel50.setLayout(new java.awt.BorderLayout());

        jPanel51.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 0, 0, 0));
        jPanel51.setOpaque(false);
        jPanel51.setPreferredSize(new java.awt.Dimension(465, 56));
        jPanel51.setLayout(new java.awt.CardLayout());

        bSimpanAbsensi.setBackground(new java.awt.Color(20, 77, 50));
        bSimpanAbsensi.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        bSimpanAbsensi.setForeground(new java.awt.Color(255, 255, 255));
        bSimpanAbsensi.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/IconCheckPutih.png"))); // NOI18N
        bSimpanAbsensi.setText("Simpan Absensi Manual");
        bSimpanAbsensi.addActionListener(this::bSimpanAbsensiActionPerformed);
        jPanel51.add(bSimpanAbsensi, "card2");

        jPanel50.add(jPanel51, java.awt.BorderLayout.PAGE_END);

        jPanel52.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 0, 0, 0));
        jPanel52.setOpaque(false);
        jPanel52.setLayout(new java.awt.GridLayout(1, 2, 16, 16));

        jPanel53.setOpaque(false);
        jPanel53.setLayout(new java.awt.BorderLayout(8, 8));

        jLabel22.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        jLabel22.setText("Status Kehadiran");
        jLabel22.setPreferredSize(new java.awt.Dimension(37, 24));
        jPanel53.add(jLabel22, java.awt.BorderLayout.PAGE_START);

        cStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Hadir", "Sakit", "Izin", "Alpha", "Terlambat" }));
        cStatus.addActionListener(this::cStatusActionPerformed);
        jPanel53.add(cStatus, java.awt.BorderLayout.CENTER);

        jPanel52.add(jPanel53);

        jPanel54.setOpaque(false);
        jPanel54.setLayout(new java.awt.BorderLayout(8, 8));

        jLabel23.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        jLabel23.setText("Waktu");
        jLabel23.setPreferredSize(new java.awt.Dimension(37, 24));
        jPanel54.add(jLabel23, java.awt.BorderLayout.PAGE_START);

        tWaktu.setText("jTextField1");
        jPanel54.add(tWaktu, java.awt.BorderLayout.CENTER);

        jPanel52.add(jPanel54);

        jPanel50.add(jPanel52, java.awt.BorderLayout.CENTER);

        jPanel47.add(jPanel50, java.awt.BorderLayout.PAGE_END);

        jPanel55.setOpaque(false);
        jPanel55.setLayout(new java.awt.BorderLayout(8, 8));

        jLabel24.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel24.setText("Pilih Siswa (41)");
        jLabel24.setPreferredSize(new java.awt.Dimension(37, 24));
        jPanel55.add(jLabel24, java.awt.BorderLayout.PAGE_START);

        jPanel56.setOpaque(false);
        jPanel56.setLayout(new java.awt.CardLayout());

        jScrollPane1.setBackground(new java.awt.Color(255, 255, 255));
        jScrollPane1.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        jScrollPane1.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);

        containerSiswa.setBackground(new java.awt.Color(255, 255, 255));
        containerSiswa.setLayout(new javax.swing.BoxLayout(containerSiswa, javax.swing.BoxLayout.PAGE_AXIS));
        containerSiswa.add(cardSiswaManual1);

        jScrollPane1.setViewportView(containerSiswa);

        jPanel56.add(jScrollPane1, "card2");

        jPanel55.add(jPanel56, java.awt.BorderLayout.CENTER);

        jPanel47.add(jPanel55, java.awt.BorderLayout.CENTER);

        jPanel45.add(jPanel47, java.awt.BorderLayout.CENTER);

        add(jPanel45);

        jPanel58.setBackground(new java.awt.Color(255, 255, 255));
        jPanel58.setLayout(new java.awt.BorderLayout());

        jPanel59.setBackground(new java.awt.Color(255, 255, 255));
        jPanel59.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 0, 24));
        jPanel59.setOpaque(false);
        jPanel59.setPreferredSize(new java.awt.Dimension(554, 40));
        jPanel59.setLayout(new java.awt.CardLayout());

        jLabel25.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        jLabel25.setForeground(new java.awt.Color(22, 32, 27));
        jLabel25.setText("Pratinjau Data Siswa");
        jPanel59.add(jLabel25, "card2");

        jPanel58.add(jPanel59, java.awt.BorderLayout.PAGE_START);

        jPanel60.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 24, 24));
        jPanel60.setOpaque(false);
        jPanel60.setLayout(new java.awt.BorderLayout());

        jPanel61.setBackground(new java.awt.Color(244, 250, 246));
        jPanel61.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        jPanel61.setPreferredSize(new java.awt.Dimension(465, 126));
        jPanel61.setLayout(new java.awt.BorderLayout(16, 16));

        jPanel62.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 8, 0));
        jPanel62.setPreferredSize(new java.awt.Dimension(77, 79));
        jPanel62.setLayout(new java.awt.CardLayout());

        jPanel63.setBackground(new java.awt.Color(27, 94, 61));
        jPanel63.setPreferredSize(new java.awt.Dimension(20, 31));
        jPanel63.setLayout(new java.awt.CardLayout());

        lblHurufDepan.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 24)); // NOI18N
        lblHurufDepan.setForeground(new java.awt.Color(255, 255, 255));
        lblHurufDepan.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblHurufDepan.setText("A");
        jPanel63.add(lblHurufDepan, "card2");

        jPanel62.add(jPanel63, "card2");

        jPanel61.add(jPanel62, java.awt.BorderLayout.LINE_START);

        jPanel64.setOpaque(false);
        jPanel64.setLayout(new java.awt.BorderLayout());

        jPanel65.setOpaque(false);
        jPanel65.setPreferredSize(new java.awt.Dimension(353, 62));
        jPanel65.setLayout(new java.awt.GridLayout(2, 0));

        tNama.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 18)); // NOI18N
        tNama.setText("Achmad Risyad");
        jPanel65.add(tNama);

        tNisKelas.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tNisKelas.setForeground(new java.awt.Color(102, 112, 107));
        tNisKelas.setText("NIS 202557201002 · Kelas 7A");
        jPanel65.add(tNisKelas);

        jPanel64.add(jPanel65, java.awt.BorderLayout.PAGE_START);

        tWali.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tWali.setForeground(new java.awt.Color(102, 112, 107));
        tWali.setText("Wali: Bpk -");
        tWali.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 0, 0));
        jPanel64.add(tWali, java.awt.BorderLayout.CENTER);

        jPanel61.add(jPanel64, java.awt.BorderLayout.CENTER);

        jPanel60.add(jPanel61, java.awt.BorderLayout.PAGE_START);

        jPanel66.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 0, 0, 0));
        jPanel66.setOpaque(false);
        jPanel66.setLayout(new java.awt.BorderLayout());

        jPanel67.setOpaque(false);
        jPanel67.setPreferredSize(new java.awt.Dimension(465, 192));
        jPanel67.setLayout(new java.awt.GridLayout(2, 0, 16, 16));

        jPanel68.setOpaque(false);
        jPanel68.setLayout(new java.awt.GridLayout(1, 2, 16, 16));

        jPanel69.setBackground(new java.awt.Color(255, 255, 255));
        jPanel69.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        jPanel69.setLayout(new java.awt.GridLayout(2, 0, 4, 4));

        lblll.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        lblll.setForeground(new java.awt.Color(102, 112, 107));
        lblll.setText("Jenis Kelamin");
        jPanel69.add(lblll);

        tJenisKelamin.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        tJenisKelamin.setText("Laki  - laki");
        jPanel69.add(tJenisKelamin);

        jPanel68.add(jPanel69);

        jPanel72.setBackground(new java.awt.Color(255, 255, 255));
        jPanel72.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        jPanel72.setLayout(new java.awt.GridLayout(2, 0, 4, 4));

        lbll.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        lbll.setForeground(new java.awt.Color(102, 112, 107));
        lbll.setText("Alamat");
        jPanel72.add(lbll);

        tAlamat.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        tAlamat.setText("Nganjuk");
        jPanel72.add(tAlamat);

        jPanel68.add(jPanel72);

        jPanel67.add(jPanel68);

        jPanel71.setBackground(new java.awt.Color(255, 255, 255));
        jPanel71.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        jPanel71.setLayout(new java.awt.BorderLayout(4, 4));

        jLabel1.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        jLabel1.setText("Status yang akan dicatat");
        jLabel1.setPreferredSize(new java.awt.Dimension(37, 24));
        jPanel71.add(jLabel1, java.awt.BorderLayout.PAGE_START);

        jPanel1.setOpaque(false);
        jPanel1.setLayout(new java.awt.BorderLayout());
        jPanel71.add(jPanel1, java.awt.BorderLayout.CENTER);

        jPanel2.setBackground(new java.awt.Color(255, 255, 204));
        jPanel2.setPreferredSize(new java.awt.Dimension(50, 28));
        jPanel2.setLayout(new java.awt.CardLayout());

        tStatusAbsensi.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 12)); // NOI18N
        tStatusAbsensi.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        tStatusAbsensi.setText("HADIR");
        jPanel2.add(tStatusAbsensi, "card2");

        jPanel71.add(jPanel2, java.awt.BorderLayout.LINE_START);

        jPanel67.add(jPanel71);

        jPanel66.add(jPanel67, java.awt.BorderLayout.PAGE_START);

        jPanel60.add(jPanel66, java.awt.BorderLayout.CENTER);

        jPanel58.add(jPanel60, java.awt.BorderLayout.CENTER);

        add(jPanel58);
    }// </editor-fold>//GEN-END:initComponents

    private void cKelasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cKelasActionPerformed
        loadDataSiswa();
    }//GEN-LAST:event_cKelasActionPerformed

    private void tCariAbsensiManualKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tCariAbsensiManualKeyReleased
        loadDataSiswa();
    }//GEN-LAST:event_tCariAbsensiManualKeyReleased

    private void bSimpanAbsensiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bSimpanAbsensiActionPerformed
        simpanAbsensi();
    }//GEN-LAST:event_bSimpanAbsensiActionPerformed

    private void cStatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cStatusActionPerformed
        updateStatusPreview();
    }//GEN-LAST:event_cStatusActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton bSimpanAbsensi;
    private javax.swing.JComboBox<String> cKelas;
    private javax.swing.JComboBox<String> cStatus;
    private views.component.CardSiswaManual cardSiswaManual1;
    private javax.swing.JPanel containerSiswa;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel45;
    private javax.swing.JPanel jPanel46;
    private javax.swing.JPanel jPanel47;
    private javax.swing.JPanel jPanel48;
    private javax.swing.JPanel jPanel49;
    private javax.swing.JPanel jPanel50;
    private javax.swing.JPanel jPanel51;
    private javax.swing.JPanel jPanel52;
    private javax.swing.JPanel jPanel53;
    private javax.swing.JPanel jPanel54;
    private javax.swing.JPanel jPanel55;
    private javax.swing.JPanel jPanel56;
    private javax.swing.JPanel jPanel58;
    private javax.swing.JPanel jPanel59;
    private javax.swing.JPanel jPanel60;
    private javax.swing.JPanel jPanel61;
    private javax.swing.JPanel jPanel62;
    private javax.swing.JPanel jPanel63;
    private javax.swing.JPanel jPanel64;
    private javax.swing.JPanel jPanel65;
    private javax.swing.JPanel jPanel66;
    private javax.swing.JPanel jPanel67;
    private javax.swing.JPanel jPanel68;
    private javax.swing.JPanel jPanel69;
    private javax.swing.JPanel jPanel71;
    private javax.swing.JPanel jPanel72;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblHurufDepan;
    private javax.swing.JLabel lbll;
    private javax.swing.JLabel lblll;
    private javax.swing.JLabel tAlamat;
    private javax.swing.JTextField tCariAbsensiManual;
    private javax.swing.JLabel tJenisKelamin;
    private javax.swing.JLabel tNama;
    private javax.swing.JLabel tNisKelas;
    private javax.swing.JLabel tStatusAbsensi;
    private javax.swing.JTextField tWaktu;
    private javax.swing.JLabel tWali;
    // End of variables declaration//GEN-END:variables
}
