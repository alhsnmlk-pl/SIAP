/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package views.absensi;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import models.modelAbsensi;
import models.modelKelas;
import models.modelSiswa;
import models.session;
import views.component.CardSiswaManual;
import views.util.PanelRefreshable;
import views.util.UiStyles;

/**
 *
 * @author Al
 */
public class ManualAbsensiPanel extends javax.swing.JPanel implements PanelRefreshable {

    private List<modelSiswa> daftarSiswa = new ArrayList<>();
    private List<modelKelas> daftarKelas = new ArrayList<>();
    private CardSiswaManual cardTerpilih = null;
    private String modeAbsensi = "Berangkat";
    private Timer timerWaktu = null;
    private Timer timerAlamat;
    private long mulaiAnimasiAlamat;
    private int jarakAnimasiAlamat;
    private SwingWorker<DataSiswaManual, Void> pemuatData;
    private boolean pemuatanTertunda;
    private boolean kelasPerluDiperbarui;
    private boolean memuatFilter;
    private final Timer timerPencarian = new Timer(250, event -> loadDataSiswa());

    private static class DataSiswaManual {
        private List<modelKelas> kelas;
        private List<modelSiswa> siswa;

        private DataSiswaManual(List<modelKelas> kelas, List<modelSiswa> siswa) {
            this.kelas = kelas;
            this.siswa = siswa;
        }
    }

    public ManualAbsensiPanel() {
        initComponents();
        pasangAnimasiAlamat();
        UiStyles.setSvgIcon(jLabel21, "search.svg");
        UiStyles.setSvgIconPutih(bSimpanAbsensi, "IconCheck.svg");
        UiStyles.setComboBoxStyle(cKelas);
        UiStyles.setComboBoxStyle(cStatus);
        UiStyles.setRoundedPanel(jPanel49, 8, 0, 8, 16, 32, "#ECEDEB", 1f);
        UiStyles.setSearchField(tCariAbsensiManual, "Cari nama siswa…");
        UiStyles.setPrimaryButton(bSimpanAbsensi);
        UiStyles.setRoundedPanel(jPanel63, 0, 0, 0, 0, 999, "#1B5E3D", 1f);
        UiStyles.setRoundedPanel(jPanel45, 0, 0, 0, 0, 32, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel58, 0, 0, 0, 0, 32, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel61, 16, 16, 16, 16, 32, "#F4FAF6", 1f);
        UiStyles.setRoundedPanel(jPanel69, 16, 16, 16, 16, 16, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel72, 16, 16, 16, 16, 16, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel71, 16, 16, 16, 16, 16, "#ECEDEB", 1f);
        UiStyles.setGreenTextToggle(tglBerangkat);
        tglBerangkat.setSelected(true);
        UiStyles.setGreenTextToggle(tglPulang);
        UiStyles.setRoundedPanel(jPanel14, 4, 4, 4, 4, 100, "#ECEDEB", 1f);
        tWaktu.setEditable(false);
        tWaktu.setFocusable(false);
        pasangBingkaiDaftarSiswa();
        jScrollPane1.getVerticalScrollBar().setUnitIncrement(16);

        timerWaktu = new Timer(1000, e -> {
            SimpleDateFormat formatWaktu = new SimpleDateFormat("HH:mm:ss");
            formatWaktu.setTimeZone(java.util.TimeZone.getTimeZone("Asia/Jakarta"));
            tWaktu.setText(formatWaktu.format(new Date()));
        });
        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & java.awt.event.HierarchyEvent.SHOWING_CHANGED) != 0) {
                if (isShowing()) {
                    timerWaktu.start();
                } else {
                    timerWaktu.stop();
                }
            }
        });

        timerPencarian.setRepeats(false);
        refreshData();
        reset();
    }

    @Override
    public void refreshData() {
        mulaiPemuatan(true);
    }

    // bungkus daftar siswa agar sudut dan scrollbar tetap rapi
    private void pasangBingkaiDaftarSiswa() {
        jPanel56.remove(jScrollPane1);
        jScrollPane1.setBorder(null);
        jScrollPane1.setViewportBorder(null);
        jScrollPane1.setOpaque(false);
        jScrollPane1.getViewport().setOpaque(false);
        jScrollPane1.getViewport().setScrollMode(javax.swing.JViewport.SIMPLE_SCROLL_MODE);
        jScrollPane1.getVerticalScrollBar().putClientProperty("FlatLaf.style",
                "width:10; showButtons:false; track:#FFFFFF;"
                + " hoverTrackColor:#FFFFFF; thumb:#C9D8D0;"
                + " hoverThumbColor:#A8C0B2; pressedThumbColor:#7A9D89;"
                + " trackInsets:0,0,0,0; thumbInsets:4,2,4,2; thumbArc:999;");
        containerSiswa.setOpaque(false);

        PanelDaftarBulat bingkai = new PanelDaftarBulat();
        bingkai.setLayout(new java.awt.BorderLayout());
        bingkai.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        bingkai.add(jScrollPane1, java.awt.BorderLayout.CENTER);
        jPanel56.add(bingkai, "card2");
    }

    private static class PanelDaftarBulat extends javax.swing.JPanel {

        PanelDaftarBulat() {
            setOpaque(true);
        }

        @Override
        protected boolean isPaintingOrigin() {
            return true;
        }

        @Override
        protected void paintComponent(java.awt.Graphics grafik) {
            java.awt.Graphics2D g = (java.awt.Graphics2D) grafik.create();
            java.awt.Container induk = getParent();
            while (induk instanceof javax.swing.JComponent
                    && !((javax.swing.JComponent) induk).isOpaque()) {
                induk = induk.getParent();
            }
            if (induk != null && induk.getBackground() != null) {
                g.setColor(induk.getBackground());
            } else {
                g.setColor(getBackground());
            }
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                    java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(java.awt.Color.WHITE);
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 32, 32);
            g.dispose();
        }

        @Override
        protected void paintChildren(java.awt.Graphics grafik) {
            java.awt.Graphics2D g = (java.awt.Graphics2D) grafik.create();
            g.clip(new java.awt.geom.RoundRectangle2D.Double(
                    1, 1, Math.max(0, getWidth() - 2), Math.max(0, getHeight() - 2), 32, 32));
            super.paintChildren(g);
            g.dispose();
        }

        @Override
        protected void paintBorder(java.awt.Graphics grafik) {
            java.awt.Graphics2D garis = (java.awt.Graphics2D) grafik.create();
            garis.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                    java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            garis.setColor(java.awt.Color.decode("#ECEDEB"));
            garis.setStroke(new java.awt.BasicStroke(1f));
            garis.draw(new java.awt.geom.RoundRectangle2D.Double(
                    0.5, 0.5, Math.max(0, getWidth() - 1),
                    Math.max(0, getHeight() - 1), 32, 32));
            garis.dispose();
        }
    }

    // gerakkan alamat hanya ketika teks melebihi lebar yang tersedia
    private void pasangAnimasiAlamat() {
        timerAlamat = new Timer(30, e -> {
            long berlalu = (System.nanoTime() - mulaiAnimasiAlamat) / 1_000_000;
            long durasiGerak = (long) Math.ceil(jarakAnimasiAlamat * 1000.0 / 24);
            if (berlalu > 1200 + durasiGerak + 1000) {
                mulaiAnimasiAlamat = System.nanoTime();
                jScrollPane2.getViewport().setViewPosition(new java.awt.Point(0, 0));
                return;
            }
            int posisi = 0;
            if (berlalu > 1200) {
                posisi = (int) Math.min(jarakAnimasiAlamat, (berlalu - 1200) * 24 / 1000);
            }
            jScrollPane2.getViewport().setViewPosition(new java.awt.Point(posisi, 0));
        });
        jScrollPane2.getViewport().addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                perbaruiAnimasiAlamat();
            }
        });
        tAlamat.addPropertyChangeListener(e -> {
            if ("text".equals(e.getPropertyName()) || "font".equals(e.getPropertyName())) {
                perbaruiAnimasiAlamat();
            }
        });
        tAlamat.addHierarchyListener(e -> {
            if ((e.getChangeFlags() & java.awt.event.HierarchyEvent.SHOWING_CHANGED) != 0) {
                perbaruiAnimasiAlamat();
            }
        });
        perbaruiAnimasiAlamat();
    }

    // sesuaikan ukuran tampilan dan mulai ulang gerakan saat alamat berubah
    private void perbaruiAnimasiAlamat() {
        if (timerAlamat == null) {
            return;
        }
        timerAlamat.stop();
        javax.swing.JViewport viewport = jScrollPane2.getViewport();
        java.awt.Dimension ruang = viewport.getExtentSize();
        java.awt.Dimension teks = tAlamat.getPreferredSize();
        jarakAnimasiAlamat = Math.max(0, teks.width - ruang.width);
        viewport.setViewSize(new java.awt.Dimension(
                Math.max(ruang.width, teks.width), Math.max(ruang.height, teks.height)));
        viewport.setViewPosition(new java.awt.Point(0, 0));
        if (tAlamat.isShowing() && ruang.width > 0 && jarakAnimasiAlamat > 0) {
            mulaiAnimasiAlamat = System.nanoTime();
            timerAlamat.start();
        }
    }

    private void loadKelas() {
        refreshData();
    }

    private void loadDataSiswa() {
        Object pilihanKelas = cKelas.getSelectedItem();
        if (pilihanKelas == null) {
            return;
        }
        mulaiPemuatan(false);
    }

    private void mulaiPemuatan(boolean perbaruiKelas) {
        if (pemuatData != null && !pemuatData.isDone()) {
            pemuatanTertunda = true;
            kelasPerluDiperbarui = kelasPerluDiperbarui || perbaruiKelas;
            return;
        }
        pemuatanTertunda = false;
        kelasPerluDiperbarui = false;
        Object pilihan = cKelas.getSelectedItem();
        String namaKelas = "Semua Kelas";
        if (pilihan != null) {
            namaKelas = pilihan.toString();
        }
        String kataKunci = tCariAbsensiManual.getText().trim();
        boolean ambilKelas = perbaruiKelas || daftarKelas.isEmpty();
        String namaKelasDipilih = namaKelas;
        String pencarian = kataKunci;
        SwingWorker<DataSiswaManual, Void> worker = new SwingWorker<DataSiswaManual, Void>() {
            @Override
            protected DataSiswaManual doInBackground() {
                List<modelKelas> kelasTersedia = daftarKelas;
                if (ambilKelas) {
                    kelasTersedia = new modelKelas().tampilSemua();
                }
                modelKelas kelasFilter = null;
                if (namaKelasDipilih.equals("Semua Kelas") == false) {
                    for (modelKelas kelas : kelasTersedia) {
                        if (kelas.getNamaKelas().equals(namaKelasDipilih)) {
                            kelasFilter = kelas;
                            break;
                        }
                    }
                }
                modelSiswa model = new modelSiswa();
                List<modelSiswa> siswa;
                if (kelasFilter == null) {
                    if (pencarian.isEmpty()) {
                        siswa = model.tampilSemuaSiswaYangMemilikiKelas();
                    } else {
                        siswa = model.cariSiswaYangMemilikiKelas(pencarian);
                    }
                } else if (pencarian.isEmpty()) {
                    siswa = model.tampilBerdasarkanKelas(kelasFilter.getIdKelas());
                } else {
                    siswa = model.cariSiswa(pencarian, kelasFilter.getIdKelas());
                }
                return new DataSiswaManual(kelasTersedia, siswa);
            }

            @Override
            protected void done() {
                if (this != pemuatData) {
                    return;
                }
                try {
                    DataSiswaManual data = get();
                    daftarKelas = data.kelas;
                    if (ambilKelas) {
                        perbaruiComboKelas(namaKelasDipilih);
                    }
                    tampilkanSiswa(data.siswa);
                } catch (Exception ex) {
                    views.dialog.info.ModalGagal.showGagal(ManualAbsensiPanel.this,
                            "Gagal", "Data siswa gagal dimuat.");
                }
                if (pemuatanTertunda) {
                    boolean perbarui = kelasPerluDiperbarui;
                    mulaiPemuatan(perbarui);
                }
            }
        };
        pemuatData = worker;
        views.util.PanelStartupTracker.lacak(worker);
        worker.execute();
    }

    private void perbaruiComboKelas(String namaKelasDipilih) {
        memuatFilter = true;
        try {
            cKelas.removeAllItems();
            cKelas.addItem("Semua Kelas");
            for (modelKelas kelas : daftarKelas) {
                cKelas.addItem(kelas.getNamaKelas());
            }
            cKelas.setSelectedItem(namaKelasDipilih);
            if (cKelas.getSelectedIndex() < 0) {
                cKelas.setSelectedIndex(0);
            }
        } finally {
            memuatFilter = false;
        }
    }

    private void tampilkanSiswa(List<modelSiswa> siswaTerpilih) {
        daftarSiswa = siswaTerpilih;
        if (cardTerpilih != null) {
            cardTerpilih.setTerpilih(false);
            cardTerpilih = null;
        }
        containerSiswa.removeAll();
        jLabel24.setText("Pilih Siswa (" + daftarSiswa.size() + ")");
        for (int i = 0; i < daftarSiswa.size(); i++) {
            modelSiswa siswa = daftarSiswa.get(i);
            CardSiswaManual card = new CardSiswaManual();
            card.isiDataSiswa(siswa.getIdSiswa(), siswa.getNis(), siswa.getNamaLengkap(),
                    siswa.getNamaKelas(), siswa.getJenisKelamin(), siswa.getAlamat(), siswa.getNamaWali());
            card.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseClicked(java.awt.event.MouseEvent evt) {
                    if (cardTerpilih != null && cardTerpilih != card) {
                        cardTerpilih.setTerpilih(false);
                    }
                    cardTerpilih = card;
                    cardTerpilih.setTerpilih(true);
                    updatePreview();
                }
            });
            containerSiswa.add(card);
        }
        containerSiswa.revalidate();
        containerSiswa.repaint();
    }

    private void updatePreview() {
        if (cardTerpilih == null) {
            return;
        }
        
        String nama = cardTerpilih.getNamaSiswa();
        String[] kata = nama.trim().split("\\s+");
        String inisial = "";
        if (kata.length == 1) {
            inisial = kata[0].substring(0, 1);
        } else if (kata.length > 1) {
            inisial = kata[0].substring(0, 1) + kata[kata.length - 1].substring(0, 1);
        }
        lblHurufDepan.setText(inisial);
        tNama.setText(nama);
        tNisKelas.setText("NIS " + cardTerpilih.getNis() + " · Kelas " + cardTerpilih.getKelas());
        tWali.setText("Wali: " + cardTerpilih.getNamaWali());
        tJenisKelamin.setText(cardTerpilih.getJenisKelamin());
        tAlamat.setText(cardTerpilih.getAlamat());
        
        if (modeAbsensi.equals("Berangkat")) {
            Object statusObj = cStatus.getSelectedItem();
            if (statusObj != null) {
                String status = statusObj.toString();
                tStatusAbsensi.setText(status);
                String warna = "#ECEDEB";
                if (status.equals("Hadir")) {
                    warna = "#CCFFCC";
                } else if (status.equals("Sakit")) {
                    warna = "#FFE5CC";
                } else if (status.equals("Izin")) {
                    warna = "#CCEBFF";
                } else if (status.equals("Alpa")) {
                    warna = "#FFCCCC";
                }
                UiStyles.setRoundedPanel(jPanel3, 0, 0, 0, 0, 999, warna, 1f);
            }
        } else {
            tStatusAbsensi.setText("Pulang");
            UiStyles.setRoundedPanel(jPanel3, 0, 0, 0, 0, 999, "#CCEBFF", 1f);
        }
    }

    private void simpanAbsensi() {
        if (cardTerpilih == null) {
            views.dialog.info.ModalWarning.showWarning(this, "Peringatan", "Pilih siswa terlebih dahulu!");
            return;
        }
        
        if (modeAbsensi.equals("Berangkat")) {
            Object statusObj = cStatus.getSelectedItem();
            if (statusObj == null || statusObj.toString().equals("Pilih Status")) {
                views.dialog.info.ModalWarning.showWarning(this, "Peringatan", "Silakan pilih status kehadiran!");
                return;
            }
        }
        
        String idSiswa = cardTerpilih.getIdSiswa();
        String namaSiswa = cardTerpilih.getNamaSiswa();
        String status = "Hadir";
        if (modeAbsensi.equals("Berangkat")) {
            status = cStatus.getSelectedItem().toString();
        }
        java.time.ZonedDateTime sekarang = java.time.ZonedDateTime.now(java.time.ZoneId.of("Asia/Jakarta"));
        String waktu = sekarang.toLocalTime().withNano(0).format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"));
        String tanggalHariIni = sekarang.toLocalDate().toString();
        
        // Validasi aturan absensi dan hari libur (hanya untuk berangkat)
        if (modeAbsensi.equals("Berangkat")) {
            modelAbsensi model = new modelAbsensi();
            String pesanValidasi = model.validasiTanggalAbsensi(tanggalHariIni);
            if (pesanValidasi != null) {
                views.dialog.info.ModalWarning.showWarning(this, "Tidak Dapat Absen", pesanValidasi);
                return;
            }
            if (status.equals("Hadir") || status.equals("Terlambat")) {
                models.modelScanQR.AturanAbsensi aturan = new models.modelScanQR().getAturanAbsensiAktif();
                if (aturan == null) {
                    views.dialog.info.ModalWarning.showWarning(this, "Peringatan", "Aturan absensi belum tersedia");
                    return;
                }
                status = models.modelScanQR.hitungStatusBerangkat(sekarang.toLocalTime(),
                        aturan.mulaiBerangkat.toLocalTime(), aturan.batasMasuk.toLocalTime(),
                        aturan.tutupBerangkat.toLocalTime());
                if (status == null) {
                    views.dialog.info.ModalWarning.showWarning(this, "Peringatan", "Di luar jam berangkat");
                    return;
                }
            }
        } else {
            models.modelScanQR.AturanAbsensi aturan = new models.modelScanQR().getAturanAbsensiAktif();
            if (aturan == null) {
                views.dialog.info.ModalWarning.showWarning(this, "Peringatan", "Aturan absensi belum tersedia");
                return;
            }
            if (sekarang.toLocalTime().isBefore(aturan.jamPulang.toLocalTime())
                    || sekarang.toLocalTime().isAfter(aturan.tutupPulang.toLocalTime())) {
                views.dialog.info.ModalWarning.showWarning(this, "Peringatan", "Di luar jam pulang");
                return;
            }
        }
        
        String pesanKonfirmasi = "Waktu: " + waktu;
        if (modeAbsensi.equals("Berangkat")) {
            pesanKonfirmasi = "Status: " + status + " · Waktu: " + waktu;
        }
        
        boolean konfirmasi = views.dialog.info.ModalKonfirmasii.showConfirmation(this, "Konfirmasi Absensi " + modeAbsensi, 
            "Yakin simpan absensi " + modeAbsensi.toLowerCase() + " untuk " + namaSiswa + "?", pesanKonfirmasi);
        
        if (konfirmasi == false) {
            return;
        }
        
        String dicatatOleh = session.idPengguna;
        modelAbsensi model = new modelAbsensi();
        boolean berhasil = false;
        
        if (modeAbsensi.equals("Berangkat")) {
            // Cek duplikasi absensi berangkat
            if (model.cekSudahAbsen(idSiswa, tanggalHariIni)) {
                views.dialog.info.ModalWarning.showWarning(this, "Peringatan", 
                        "Absensi berangkat siswa ini sudah tercatat pada tanggal " + tanggalHariIni);
                return;
            }
            
            // Untuk status Sakit/Izin/Alpa gunakan tambahManual (tanpa waktu scan)
            // Untuk status Hadir/Terlambat gunakan tambahBerangkat (dengan waktu scan)
            if (status.equals("Sakit") || status.equals("Izin") || status.equals("Alpa")) {
                berhasil = model.tambahManual(idSiswa, tanggalHariIni, status, "Absensi manual", dicatatOleh);
            } else {
                berhasil = model.tambahBerangkat(idSiswa, tanggalHariIni, status, waktu, "Manual", "Absensi manual", dicatatOleh);
            }
        } else {
            berhasil = model.updatePulang(idSiswa, tanggalHariIni, waktu, "Manual");
            
            if (!berhasil) {
                views.dialog.info.ModalWarning.showWarning(this, "Peringatan", 
                        "Absensi berangkat tidak ada atau absensi pulang sudah tercatat");
                return;
            }
        }
        
        if (berhasil) {
            String pesanMode = "pulang";
            if (modeAbsensi.equals("Berangkat")) {
                pesanMode = "berangkat";
            }
            views.dialog.info.ModalInformasi.showMessage(this, "Berhasil Disimpan", 
                "Absensi " + pesanMode + " untuk " + namaSiswa + " berhasil dicatat pada waktu " + waktu);
            reset();
        }
    }

    private void reset() {
        timerPencarian.stop();
        if (cardTerpilih != null) {
            cardTerpilih.setTerpilih(false);
            cardTerpilih = null;
        }
        cStatus.setSelectedIndex(0);
        lblHurufDepan.setText("-");
        tNama.setText("-");
        tNisKelas.setText("-");
        tWali.setText("-");
        tJenisKelamin.setText("-");
        tAlamat.setText("-");
        tStatusAbsensi.setText("-");
    }

    public void setModeAbsensi(String mode) {
        if (mode == null) {
            return;
        }
        if (mode.equals("Berangkat") || mode.equals("Pulang")) {
            this.modeAbsensi = mode;
            if (mode.equals("Pulang")) {
                cStatus.setEnabled(false);
                cStatus.setSelectedIndex(0);
            } else {
                cStatus.setEnabled(true);
            }
            updatePreview();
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

        groupTglScanManual = new javax.swing.ButtonGroup();
        groupTglberangkatPulang = new javax.swing.ButtonGroup();
        pnlHeader = new javax.swing.JPanel();
        lblHeader = new javax.swing.JLabel();
        lblHeader1 = new javax.swing.JLabel();
        jPanel9 = new javax.swing.JPanel();
        jPanel14 = new javax.swing.JPanel();
        tglBerangkat = new javax.swing.JToggleButton();
        tglPulang = new javax.swing.JToggleButton();
        jPanel1 = new javax.swing.JPanel();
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
        jScrollPane2 = new javax.swing.JScrollPane();
        tAlamat = new javax.swing.JLabel();
        jPanel71 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        tStatusAbsensi = new javax.swing.JLabel();

        setOpaque(false);
        setLayout(new java.awt.BorderLayout());

        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 16, 0));
        pnlHeader.setMinimumSize(new java.awt.Dimension(958, 69));
        pnlHeader.setOpaque(false);
        pnlHeader.setPreferredSize(new java.awt.Dimension(1124, 69));

        lblHeader.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 20)); // NOI18N
        lblHeader.setForeground(new java.awt.Color(22, 32, 27));
        lblHeader.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHeader.setText("Scan QR Absensi");
        lblHeader.setMaximumSize(new java.awt.Dimension(627, 25));
        lblHeader.setMinimumSize(new java.awt.Dimension(627, 25));
        lblHeader.setPreferredSize(new java.awt.Dimension(627, 25));

        lblHeader1.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        lblHeader1.setForeground(new java.awt.Color(102, 112, 107));
        lblHeader1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHeader1.setText("Pindai QR siswa atau catat kehadiran manual");
        lblHeader1.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 0, 0));
        lblHeader1.setMaximumSize(new java.awt.Dimension(627, 28));
        lblHeader1.setMinimumSize(new java.awt.Dimension(627, 28));
        lblHeader1.setPreferredSize(new java.awt.Dimension(627, 28));

        jPanel9.setOpaque(false);
        jPanel9.setPreferredSize(new java.awt.Dimension(439, 53));
        jPanel9.setLayout(new java.awt.GridLayout(1, 2, 8, 8));

        jPanel14.setBackground(new java.awt.Color(241, 245, 249));
        jPanel14.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 4, 4, 4));
        jPanel14.setPreferredSize(new java.awt.Dimension(394, 71));
        jPanel14.setLayout(new java.awt.GridLayout(1, 2, 4, 4));

        tglBerangkat.setBackground(new java.awt.Color(241, 245, 249));
        groupTglberangkatPulang.add(tglBerangkat);
        tglBerangkat.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tglBerangkat.setText("Berangkat");
        tglBerangkat.setFocusPainted(false);
        tglBerangkat.setMargin(new java.awt.Insets(0, 0, 0, 0));
        tglBerangkat.addActionListener(this::tglBerangkatActionPerformed);
        jPanel14.add(tglBerangkat);

        tglPulang.setBackground(new java.awt.Color(241, 245, 249));
        groupTglberangkatPulang.add(tglPulang);
        tglPulang.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tglPulang.setText("Pulang");
        tglPulang.setFocusPainted(false);
        tglPulang.setMargin(new java.awt.Insets(0, 0, 0, 0));
        tglPulang.addActionListener(this::tglPulangActionPerformed);
        jPanel14.add(tglPulang);

        jPanel9.add(jPanel14);

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lblHeader1, javax.swing.GroupLayout.PREFERRED_SIZE, 301, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblHeader, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 417, Short.MAX_VALUE)
                .addComponent(jPanel9, javax.swing.GroupLayout.PREFERRED_SIZE, 240, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addComponent(lblHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(lblHeader1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlHeaderLayout.createSequentialGroup()
                .addComponent(jPanel9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        add(pnlHeader, java.awt.BorderLayout.PAGE_START);

        jPanel1.setLayout(new java.awt.GridLayout(1, 2, 16, 16));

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

        containerSiswa.setBackground(new java.awt.Color(255, 255, 255));
        containerSiswa.setLayout(new javax.swing.BoxLayout(containerSiswa, javax.swing.BoxLayout.PAGE_AXIS));
        containerSiswa.add(cardSiswaManual1);

        jScrollPane1.setViewportView(containerSiswa);

        jPanel56.add(jScrollPane1, "card2");

        jPanel55.add(jPanel56, java.awt.BorderLayout.CENTER);

        jPanel47.add(jPanel55, java.awt.BorderLayout.CENTER);

        jPanel45.add(jPanel47, java.awt.BorderLayout.CENTER);

        jPanel1.add(jPanel45);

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
        jPanel72.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 12, 16));
        jPanel72.setLayout(new java.awt.GridLayout(2, 0, 4, 4));

        lbll.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        lbll.setForeground(new java.awt.Color(102, 112, 107));
        lbll.setText("Alamat");
        jPanel72.add(lbll);

        jScrollPane2.setBackground(new java.awt.Color(255, 255, 255));
        jScrollPane2.setBorder(null);
        jScrollPane2.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        jScrollPane2.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);

        tAlamat.setBackground(new java.awt.Color(255, 255, 255));
        tAlamat.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        tAlamat.setText("Nganjuk");
        tAlamat.setOpaque(true);
        jScrollPane2.setViewportView(tAlamat);

        jPanel72.add(jScrollPane2);

        jPanel68.add(jPanel72);

        jPanel67.add(jPanel68);

        jPanel71.setBackground(new java.awt.Color(255, 255, 255));
        jPanel71.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        jPanel71.setLayout(new java.awt.BorderLayout(4, 4));

        jLabel1.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        jLabel1.setText("Status yang akan dicatat");
        jLabel1.setPreferredSize(new java.awt.Dimension(37, 24));
        jPanel71.add(jLabel1, java.awt.BorderLayout.PAGE_START);

        jPanel2.setOpaque(false);
        jPanel2.setLayout(new java.awt.BorderLayout());
        jPanel71.add(jPanel2, java.awt.BorderLayout.CENTER);

        jPanel3.setBackground(new java.awt.Color(255, 255, 204));
        jPanel3.setPreferredSize(new java.awt.Dimension(80, 28));
        jPanel3.setLayout(new java.awt.CardLayout());

        tStatusAbsensi.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 12)); // NOI18N
        tStatusAbsensi.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        tStatusAbsensi.setText("Hadir");
        jPanel3.add(tStatusAbsensi, "card2");

        jPanel71.add(jPanel3, java.awt.BorderLayout.LINE_START);

        jPanel67.add(jPanel71);

        jPanel66.add(jPanel67, java.awt.BorderLayout.PAGE_START);

        jPanel60.add(jPanel66, java.awt.BorderLayout.CENTER);

        jPanel58.add(jPanel60, java.awt.BorderLayout.CENTER);

        jPanel1.add(jPanel58);

        add(jPanel1, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents


    private void cKelasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cKelasActionPerformed
        if (!memuatFilter) {
            loadDataSiswa();
        }
    }//GEN-LAST:event_cKelasActionPerformed

    private void tCariAbsensiManualKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tCariAbsensiManualKeyReleased
        timerPencarian.restart();
    }//GEN-LAST:event_tCariAbsensiManualKeyReleased

    private void bSimpanAbsensiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bSimpanAbsensiActionPerformed
        simpanAbsensi();
    }//GEN-LAST:event_bSimpanAbsensiActionPerformed

    private void cStatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cStatusActionPerformed
        if (cardTerpilih != null) {
            updatePreview();
        }
    }//GEN-LAST:event_cStatusActionPerformed

    private void tglBerangkatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tglBerangkatActionPerformed
        setModeAbsensi("Berangkat");
    }//GEN-LAST:event_tglBerangkatActionPerformed

    private void tglPulangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tglPulangActionPerformed
        setModeAbsensi("Pulang");
    }//GEN-LAST:event_tglPulangActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton bSimpanAbsensi;
    private javax.swing.JComboBox<String> cKelas;
    private javax.swing.JComboBox<String> cStatus;
    private views.component.CardSiswaManual cardSiswaManual1;
    private javax.swing.JPanel containerSiswa;
    private javax.swing.ButtonGroup groupTglScanManual;
    private javax.swing.ButtonGroup groupTglberangkatPulang;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel14;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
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
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblHeader;
    private javax.swing.JLabel lblHeader1;
    private javax.swing.JLabel lblHurufDepan;
    private javax.swing.JLabel lbll;
    private javax.swing.JLabel lblll;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JLabel tAlamat;
    private javax.swing.JTextField tCariAbsensiManual;
    private javax.swing.JLabel tJenisKelamin;
    private javax.swing.JLabel tNama;
    private javax.swing.JLabel tNisKelas;
    private javax.swing.JLabel tStatusAbsensi;
    private javax.swing.JTextField tWaktu;
    private javax.swing.JLabel tWali;
    private javax.swing.JToggleButton tglBerangkat;
    private javax.swing.JToggleButton tglPulang;
    // End of variables declaration//GEN-END:variables
}
