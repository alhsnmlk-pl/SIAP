/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package views.absensi;

import views.util.UiStyles;
import models.modelScanQR;
import models.modelAbsensi;
import models.session;
import java.awt.CardLayout;
import java.awt.Color;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.Timer;
import javax.swing.SwingWorker;
import views.util.PanelRefreshable;

/**
 *
 * @author Al
 */
public class ScanQRPanel extends javax.swing.JPanel implements PanelRefreshable {

    private static final java.util.logging.Logger LOGGER
            = java.util.logging.Logger.getLogger(ScanQRPanel.class.getName());

    // variabel untuk status scanning aktif atau tidak
    private boolean scanningActive = false;
    
    // timer untuk timeout otomatis jika input scanner berhenti
    private Timer scanTimeout;
    private Timer clockTimer;
    private java.awt.KeyEventDispatcher keyboardDispatcher;
    private final java.util.ArrayDeque<String[]> antreanScan = new java.util.ArrayDeque<>();
    private boolean sedangMemproses;
    private int sesiScanner;
    private SwingWorker<modelScanQR.AturanAbsensi, Void> pemuatAturan;
    private boolean aturanTertunda;
    
    // model data siswa hasil scan qr
    private modelScanQR dataSiswa;
    
    // mode absensi saat ini: berangkat atau pulang
    private String modeAbsensi = "Berangkat";

    /**
     * Creates new form ScanQRPanel
     */
    public ScanQRPanel() {
        initComponents();
        UiStyles.setSvgIconBerwarna(lblQrCode, "IconQr.svg", new java.awt.Color(13, 59, 38));
        UiStyles.setSvgIcon(jLabel5, "IconScanKosong.svg");

        // set default mode berangkat saat panel dibuka
        tglBerangkat.setSelected(true);
        
        // styling komponen ui menggunakan rounded panel dan custom style
        UiStyles.setRoundedPanel(jPanel14, 4, 4, 4, 4, 100, "#ECEDEB", 1f);
        UiStyles.setGreenTextToggle(tglBerangkat);
        UiStyles.setGreenTextToggle(tglPulang);

        UiStyles.setRoundedPanel(jPanel2, 0, 0, 0, 0, 32, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel6, 0, 0, 0, 0, 24, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel24, 0, 0, 0, 0, 24, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel36, 0, 0, 0, 0, 999, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel3, 0, 0, 0, 0, 32, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel12, 4, 4, 4, 4, 32, "#ECEDEB", 1f);


        UiStyles.setRoundedPanel(jPanel15, 16, 16, 16, 16, 32, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel24, 8, 16, 8, 16, 32, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel30, 0, 0, 0, 0, 32, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(pnlInformasiStatus, 0, 0, 0, 0, 32, "#ECEDEB", 0f);
        pnlInformasiStatus.setPreferredSize(null);
        pnlInformasiStatus.setMinimumSize(new java.awt.Dimension(0, 32));
        lblInformasiStatus.setPreferredSize(null);
        lblInformasiStatus.setBorder(
                javax.swing.BorderFactory.createEmptyBorder(6, 12, 6, 12));
        lblInformasiStatus.setOpaque(false);
        UiStyles.setComboBoxStyle(cStatus);
        UiStyles.setSvgIcon(jLabel17, "IconQrScannerDuduk.svg");

        // setup keyboard scanner listener untuk menangkap input dari scanner
        setupKeyboardScanner();
        cStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"Hadir", "Terlambat"}));
        cStatus.setEnabled(false);
        
        // jalankan timer untuk update jam setiap detik
        clockTimer = new Timer(1000, e -> updateClock());
        updateClock();
        
        // tampilkan panel konfirmasi kosong di awal sebelum scan
        CardLayout cl = (CardLayout) jPanel11.getLayout();
        cl.show(jPanel11, "card2");
        
        // update info sesi absensi sesuai aturan dari database
        updateInfoSesi();
    }

    // siapkan field untuk menerima input scanner
    private void setupKeyboardScanner() {
        hideTextFieldScanner.setText("");
        hideTextFieldScanner.setBorder(javax.swing.BorderFactory.createEmptyBorder());
        hideTextFieldScanner.setOpaque(false);
        hideTextFieldScanner.setPreferredSize(new java.awt.Dimension(1, 1));
        hideTextFieldScanner.setMinimumSize(new java.awt.Dimension(1, 1));
        hideTextFieldScanner.setCaretColor(new Color(0, 0, 0, 0));
        hideTextFieldScanner.setFocusTraversalKeysEnabled(false);
        hideTextFieldScanner.setEditable(false);
        hideTextFieldScanner.setFocusable(false);
        add(hideTextFieldScanner, java.awt.BorderLayout.SOUTH);

        scanTimeout = new Timer(300, e -> processScan());
        scanTimeout.setRepeats(false);
        hideTextFieldScanner.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void jadwalkanScan() {
                if (!scanningActive) {
                    return;
                }
                scanTimeout.stop();
                if (!hideTextFieldScanner.getText().isEmpty()) {
                    scanTimeout.restart();
                }
            }

            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                jadwalkanScan();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                jadwalkanScan();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                jadwalkanScan();
            }
        });

        hideTextFieldScanner.addActionListener(e -> {
            if (scanningActive) {
                processScan();
            }
        });

        hideTextFieldScanner.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                java.awt.Component target = e.getOppositeComponent();
                if (scanningActive && isShowing()
                        && target instanceof javax.swing.AbstractButton) {
                    javax.swing.SwingUtilities.invokeLater(() -> fokusScanner());
                }
            }
        });

        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & java.awt.event.HierarchyEvent.SHOWING_CHANGED) != 0) {
                if (isShowing()) {
                    mulaiScanning();
                } else if (scanningActive) {
                    hentikanScanning();
                }
            }
        });
    }

    private void mulaiScanning() {
        scanningActive = true;
        if (clockTimer != null) {
            clockTimer.start();
        }
        hideTextFieldScanner.setEditable(true);
        hideTextFieldScanner.setFocusable(true);
        lblScannerInput.setText("Menunggu hasil scan...");
        jLabel7.setText("Scanner aktif - siap menerima input");
        pasangKeyboardDispatcher();
        javax.swing.SwingUtilities.invokeLater(() -> fokusScanner());
    }

    private void pasangKeyboardDispatcher() {
        if (keyboardDispatcher != null) {
            return;
        }
        keyboardDispatcher = event -> {
            if (!scanningActive || !isShowing()) {
                return false;
            }
            int id = event.getID();
            if (id != java.awt.event.KeyEvent.KEY_PRESSED
                    && id != java.awt.event.KeyEvent.KEY_TYPED) {
                return false;
            }
            java.awt.Component fokus = java.awt.KeyboardFocusManager
                    .getCurrentKeyboardFocusManager().getFocusOwner();
            if (fokus == hideTextFieldScanner) {
                if (id == java.awt.event.KeyEvent.KEY_PRESSED
                        && event.getKeyCode() == java.awt.event.KeyEvent.VK_TAB) {
                    processScan();
                    return true;
                }
                return false;
            }
            if (fokus instanceof javax.swing.text.JTextComponent
                    || fokus instanceof javax.swing.JComboBox<?>) {
                return false;
            }
            if (id == java.awt.event.KeyEvent.KEY_PRESSED
                    && (event.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER
                    || event.getKeyCode() == java.awt.event.KeyEvent.VK_TAB)) {
                processScan();
                return true;
            }
            if (id == java.awt.event.KeyEvent.KEY_TYPED) {
                char karakter = event.getKeyChar();
                if (karakter == '\n' || karakter == '\r' || karakter == '\t') {
                    return true;
                }
                if (Character.isISOControl(karakter)
                        || event.isAltDown() || event.isControlDown() || event.isMetaDown()) {
                    return false;
                }
                try {
                    javax.swing.text.Document dokumen = hideTextFieldScanner.getDocument();
                    dokumen.insertString(dokumen.getLength(), String.valueOf(karakter), null);
                    return true;
                } catch (javax.swing.text.BadLocationException ex) {
                    LOGGER.log(java.util.logging.Level.SEVERE, "gagal menerima input scanner qr", ex);
                    return true;
                }
            }
            return false;
        };
        java.awt.KeyboardFocusManager.getCurrentKeyboardFocusManager()
                .addKeyEventDispatcher(keyboardDispatcher);
    }

    private void fokusScanner() {
        if (scanningActive && isShowing()) {
            hideTextFieldScanner.requestFocusInWindow();
        }
    }

    // update tampilan jam setiap detik dengan format HH:mm:ss WIB
    private void updateClock() {
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
        sdf.setTimeZone(java.util.TimeZone.getTimeZone("Asia/Jakarta"));
        tWaktu.setText(sdf.format(new Date()) + " WIB");
    }

    @Override
    public void refreshData() {
        updateInfoSesi();
    }

    private void updateInfoSesi() {
        if (pemuatAturan != null && !pemuatAturan.isDone()) {
            aturanTertunda = true;
            return;
        }
        aturanTertunda = false;
        SwingWorker<modelScanQR.AturanAbsensi, Void> worker
                = new SwingWorker<modelScanQR.AturanAbsensi, Void>() {
            @Override
            protected modelScanQR.AturanAbsensi doInBackground() {
                return new modelScanQR().getAturanAbsensiAktif();
            }

            @Override
            protected void done() {
                if (this != pemuatAturan) {
                    return;
                }
                try {
                    modelScanQR.AturanAbsensi aturan = get();
                    if (aturan != null) {
                        if (tglBerangkat.isSelected()) {
                            lblInformasiSesi.setText("Sesi Berangkat ("
                                    + aturan.mulaiBerangkat + "–" + aturan.tutupBerangkat + ")");
                        } else {
                            lblInformasiSesi.setText("Sesi Pulang ("
                                    + aturan.jamPulang + "–" + aturan.tutupPulang + ")");
                        }
                    } else {
                        lblInformasiSesi.setText("Sesi " + modeAbsensi);
                    }
                } catch (Exception ex) {
                    lblInformasiSesi.setText("Sesi " + modeAbsensi);
                }
                if (aturanTertunda) {
                    updateInfoSesi();
                }
            }
        };
        pemuatAturan = worker;
        views.util.PanelStartupTracker.lacak(worker);
        worker.execute();
    }

    // proses scan qr setelah input selesai atau timeout
    // cari siswa berdasarkan token qr yang di-scan
    private void processScan() {
        if (scanTimeout != null) {
            scanTimeout.stop();
        }
        String token = hideTextFieldScanner.getText().trim();
        hideTextFieldScanner.setText("");
        if (token.isEmpty() || !scanningActive) {
            return;
        }
        antreanScan.add(new String[]{token, modeAbsensi, session.idPengguna});
        prosesAntrean();
    }

    private void prosesAntrean() {
        if (sedangMemproses || !scanningActive || antreanScan.isEmpty()) {
            return;
        }
        String[] scan = antreanScan.remove();
        int sesi = sesiScanner;
        sedangMemproses = true;
        tglBerangkat.setEnabled(false);
        tglPulang.setEnabled(false);
        lblScannerInput.setText("Memproses hasil scan");
        new javax.swing.SwingWorker<Object[], Void>() {
            @Override
            protected Object[] doInBackground() {
                modelScanQR model = new modelScanQR();
                modelScanQR siswa = model.cariSiswaByToken(scan[0]);
                if (siswa == null) {
                    return new Object[]{null, null, "QR tidak ditemukan atau siswa tidak aktif"};
                }
                modelScanQR.AturanAbsensi aturan = model.getAturanAbsensiAktif();
                String pesan = model.simpanAbsensiOtomatis(scan[0], siswa.getIdSiswa(), scan[1], scan[2]);
                return new Object[]{siswa, aturan, pesan};
            }

            @Override
            protected void done() {
                sedangMemproses = false;
                tglBerangkat.setEnabled(true);
                tglPulang.setEnabled(true);
                try {
                    Object[] hasil = get();
                    if (scanningActive && sesi == sesiScanner) {
                        if (hasil[2] != null) {
                            resetPanel();
                            lblScannerInput.setText(hasil[2].toString());
                            updateStatusLabel(hasil[2].toString(), new Color(160, 45, 35));
                        } else {
                            dataSiswa = (modelScanQR) hasil[0];
                            tampilkanDataSiswa((modelScanQR.AturanAbsensi) hasil[1]);
                            lblScannerInput.setText("Berhasil disimpan, siap scan berikutnya");
                        }
                        fokusScanner();
                    }
                } catch (Exception e) {
                    if (scanningActive && sesi == sesiScanner) {
                        resetPanel();
                        lblScannerInput.setText("Gagal memproses hasil scan");
                        updateStatusLabel("Gagal memproses scan", new Color(160, 45, 35));
                    }
                }
                prosesAntrean();
            }
        }.execute();
    }

    // tampilkan data siswa hasil scan ke panel konfirmasi
    // set otomatis status absensi berdasarkan jam dan aturan
    private void tampilkanDataSiswa(modelScanQR.AturanAbsensi aturan) {
        if (dataSiswa == null) return;
        
        // isi data siswa ke label-label di panel konfirmasi
        lblNama.setText(dataSiswa.getNamaLengkap());
        lblNisKelas.setText("NIS " + dataSiswa.getNis() + " · Kelas " + dataSiswa.getNamaKelas());
        lblNamaWali.setText("Wali: " + (dataSiswa.getNamaWali() != null ? dataSiswa.getNamaWali() : "-"));
        
        // tampilkan gambar qr siswa jika ada
        tampilkanGambarQR();
        
        // set label jenis absen sesuai mode
        lblJenisAbsen.setText("Absensi " + modeAbsensi);
        
        // tentukan status absensi otomatis berdasarkan jam dan aturan
        tentukanStatusAbsensi(aturan);
        
        // switch ke panel konfirmasi untuk tampilkan data siswa
        CardLayout cl = (CardLayout) jPanel11.getLayout();
        cl.show(jPanel11, "card3");
        
        // reset scanner text untuk scan berikutnya
        lblScannerInput.setText("Menunggu hasil scan...");
        
        // fokus tetap di panel untuk scan siswa berikutnya
        if (scanningActive) {
            fokusScanner();
        }
    }

    // load dan tampilkan gambar qr siswa dari file
    // resize otomatis sesuai ukuran label agar tidak terpotong
    private void tampilkanGambarQR() {
        try {
            // coba load gambar QR dari file
            File folderQr = new File("output", "qr");
            File fileQr = new File(folderQr, dataSiswa.getTokenQr() + ".png");
            
            if (fileQr.exists() && fileQr.isFile()) {
                java.awt.image.BufferedImage gambarQr = javax.imageio.ImageIO.read(fileQr);
                if (gambarQr != null) {
                    // ambil ukuran label
                    int labelWidth = lblQrCode.getWidth();
                    int labelHeight = lblQrCode.getHeight();
                    
                    // jika label belum di-render, gunakan preferred size
                    if (labelWidth <= 0 || labelHeight <= 0) {
                        java.awt.Dimension preferred = lblQrCode.getPreferredSize();
                        labelWidth = preferred.width > 0 ? preferred.width : 100;
                        labelHeight = preferred.height > 0 ? preferred.height : 100;
                    }
                    
                    // hitung scale agar fit tanpa terpotong (maintain aspect ratio)
                    int qrWidth = gambarQr.getWidth();
                    int qrHeight = gambarQr.getHeight();
                    double scaleX = (double) labelWidth / qrWidth;
                    double scaleY = (double) labelHeight / qrHeight;
                    double scale = Math.min(scaleX, scaleY);
                    
                    // hitung ukuran final
                    int finalWidth = (int) (qrWidth * scale);
                    int finalHeight = (int) (qrHeight * scale);
                    
                    // resize gambar QR
                    java.awt.Image scaledImage = gambarQr.getScaledInstance(
                            finalWidth, finalHeight, java.awt.Image.SCALE_SMOOTH);
                    lblQrCode.setIcon(new javax.swing.ImageIcon(scaledImage));
                    lblQrCode.setText(null);
                    return;
                }
            }
            
            // jika file tidak ada, tampilkan icon default
            UiStyles.setSvgIconBerwarna(lblQrCode, "IconQr.svg", new java.awt.Color(13, 59, 38));
            lblQrCode.setText(null);
        } catch (Exception e) {
            // jika error, tampilkan icon default
            UiStyles.setSvgIconBerwarna(lblQrCode, "IconQr.svg", new java.awt.Color(13, 59, 38));
            lblQrCode.setText(null);
        }
    }

    private void tentukanStatusAbsensi(modelScanQR.AturanAbsensi aturan) {
        cStatus.setEnabled(false);
        if (aturan == null) {
            updateStatusLabel("Tidak ada aturan absensi", new Color(102, 112, 107));
            return;
        }

        java.time.LocalTime waktu = java.time.LocalTime.now(java.time.ZoneId.of("Asia/Jakarta"));
        if (modeAbsensi.equals("Berangkat")) {
            String status = modelScanQR.hitungStatusBerangkat(waktu,
                    aturan.mulaiBerangkat.toLocalTime(), aturan.batasMasuk.toLocalTime(),
                    aturan.tutupBerangkat.toLocalTime());
            if (status == null) {
                cStatus.setSelectedItem(null);
                updateStatusLabel("Di luar jam berangkat", new Color(102, 112, 107));
            } else {
                cStatus.setSelectedItem(status);
                if (status.equals("Hadir")) {
                    updateStatusLabel("Tepat Waktu", new Color(20, 77, 50));
                } else {
                    updateStatusLabel("Terlambat", new Color(187, 77, 0));
                }
            }
        } else {
            if (waktu.isBefore(aturan.jamPulang.toLocalTime())
                    || waktu.isAfter(aturan.tutupPulang.toLocalTime())) {
                updateStatusLabel("Di luar jam pulang", new Color(102, 112, 107));
            } else {
                updateStatusLabel("Absen Pulang", new Color(20, 77, 50));
            }
        }
    }

    // update label status dan background panel sesuai warna yang ditentukan
    // warna background lebih terang dari warna text
    private void updateStatusLabel(String text, Color color) {
        if (text == null || text.trim().isEmpty()) {
            text = "Status belum tersedia";
        }
        lblInformasiStatus.setText(text);
        java.awt.FontMetrics ukuranTeks = lblInformasiStatus.getFontMetrics(lblInformasiStatus.getFont());
        int lebarTeks = ukuranTeks.stringWidth(text);
        int lebarPanel = lebarTeks + 24;
        int tinggiPanel = Math.max(32, ukuranTeks.getHeight() + 12);
        java.awt.Dimension ukuranPanel = new java.awt.Dimension(lebarPanel, tinggiPanel);
        lblInformasiStatus.setPreferredSize(ukuranPanel);
        pnlInformasiStatus.setPreferredSize(ukuranPanel);
        Color bgColor = campurDenganPutih(color, 0.1);
        Color borderColor = campurDenganPutih(color, 0.35);
        pnlInformasiStatus.setBackground(bgColor);
        pnlInformasiStatus.setBorder(new com.formdev.flatlaf.ui.FlatLineBorder(
                new java.awt.Insets(0, 0, 0, 0), borderColor, 1f, 100));
        lblInformasiStatus.setBackground(bgColor);
        lblInformasiStatus.setForeground(color);
        pnlInformasiStatus.revalidate();
        pnlInformasiStatus.repaint();
    }

    private Color campurDenganPutih(Color warna, double intensitas) {
        int merah = (int) Math.round(255 * (1 - intensitas) + warna.getRed() * intensitas);
        int hijau = (int) Math.round(255 * (1 - intensitas) + warna.getGreen() * intensitas);
        int biru = (int) Math.round(255 * (1 - intensitas) + warna.getBlue() * intensitas);
        return new Color(merah, hijau, biru);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        groupTglScanManual = new javax.swing.ButtonGroup();
        groupTglberangkatPulang = new javax.swing.ButtonGroup();
        hideTextFieldScanner = new javax.swing.JTextField();
        pnlHeader = new javax.swing.JPanel();
        lblHeader = new javax.swing.JLabel();
        lblHeader1 = new javax.swing.JLabel();
        jPanel9 = new javax.swing.JPanel();
        jPanel14 = new javax.swing.JPanel();
        tglBerangkat = new javax.swing.JToggleButton();
        tglPulang = new javax.swing.JToggleButton();
        jPanel32 = new javax.swing.JPanel();
        pnlScanQR = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        jPanel8 = new javax.swing.JPanel();
        jPanel10 = new javax.swing.JPanel();
        jPanel12 = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        jPanel13 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        jPanel35 = new javax.swing.JPanel();
        jPanel36 = new javax.swing.JPanel();
        jLabel17 = new javax.swing.JLabel();
        jPanel33 = new javax.swing.JPanel();
        lblInformasiSesi = new javax.swing.JLabel();
        jPanel34 = new javax.swing.JPanel();
        jLabel19 = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        lblScannerInput = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jPanel16 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jPanel11 = new javax.swing.JPanel();
        pnlKonfirmasi = new javax.swing.JPanel();
        jPanel15 = new javax.swing.JPanel();
        lblQrCode = new javax.swing.JLabel();
        jPanel18 = new javax.swing.JPanel();
        jPanel19 = new javax.swing.JPanel();
        lblNama = new javax.swing.JLabel();
        lblNisKelas = new javax.swing.JLabel();
        lblNamaWali = new javax.swing.JLabel();
        jPanel20 = new javax.swing.JPanel();
        jPanel21 = new javax.swing.JPanel();
        jPanel23 = new javax.swing.JPanel();
        jPanel24 = new javax.swing.JPanel();
        jLabel11 = new javax.swing.JLabel();
        pnlInformasiStatus = new javax.swing.JPanel();
        lblInformasiStatus = new javax.swing.JLabel();
        lblJenisAbsen = new javax.swing.JLabel();
        jPanel25 = new javax.swing.JPanel();
        jPanel27 = new javax.swing.JPanel();
        cStatus = new javax.swing.JComboBox<>();
        jLabel14 = new javax.swing.JLabel();
        jPanel29 = new javax.swing.JPanel();
        jLabel15 = new javax.swing.JLabel();
        jPanel30 = new javax.swing.JPanel();
        tWaktu = new javax.swing.JLabel();
        jPanel22 = new javax.swing.JPanel();
        jPanel31 = new javax.swing.JPanel();
        pnlKonfirmasiKosong = new javax.swing.JPanel();
        jPanel17 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();

        hideTextFieldScanner.setText("jTextField1");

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
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 583, Short.MAX_VALUE)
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

        jPanel32.setLayout(new java.awt.CardLayout());

        pnlScanQR.setLayout(new java.awt.GridLayout(1, 2, 16, 16));

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setLayout(new java.awt.BorderLayout());

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 0, 24));
        jPanel4.setOpaque(false);
        jPanel4.setPreferredSize(new java.awt.Dimension(554, 40));
        jPanel4.setLayout(new java.awt.CardLayout());

        jLabel1.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(22, 32, 27));
        jLabel1.setText("QR Scanner");
        jPanel4.add(jLabel1, "card2");

        jPanel2.add(jPanel4, java.awt.BorderLayout.PAGE_START);

        jPanel5.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 24, 24));
        jPanel5.setOpaque(false);
        jPanel5.setLayout(new java.awt.BorderLayout());

        jPanel8.setBackground(new java.awt.Color(255, 255, 255));
        jPanel8.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 0, 0, 0));
        jPanel8.setOpaque(false);
        jPanel8.setLayout(new java.awt.CardLayout());

        jPanel10.setBackground(new java.awt.Color(20, 77, 50));
        jPanel10.setOpaque(false);
        jPanel10.setLayout(new java.awt.CardLayout());

        jPanel12.setBackground(new java.awt.Color(255, 255, 255));
        jPanel12.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));

        jPanel1.setMaximumSize(new java.awt.Dimension(375, 241));
        jPanel1.setMinimumSize(new java.awt.Dimension(375, 241));
        jPanel1.setOpaque(false);
        jPanel1.setPreferredSize(new java.awt.Dimension(375, 245));
        jPanel1.setLayout(new java.awt.BorderLayout(8, 8));

        jPanel13.setOpaque(false);
        jPanel13.setPreferredSize(new java.awt.Dimension(375, 128));
        jPanel13.setLayout(new java.awt.BorderLayout(8, 8));

        jLabel7.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        jLabel7.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel7.setText("Scanner siap digunakan");
        jPanel13.add(jLabel7, java.awt.BorderLayout.PAGE_END);

        jPanel35.setOpaque(false);
        jPanel35.setLayout(new java.awt.GridBagLayout());

        jPanel36.setBackground(new java.awt.Color(238, 247, 241));
        jPanel36.setMaximumSize(new java.awt.Dimension(96, 96));
        jPanel36.setMinimumSize(new java.awt.Dimension(96, 96));
        jPanel36.setPreferredSize(new java.awt.Dimension(96, 96));
        jPanel36.setLayout(new java.awt.CardLayout());

        jLabel17.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jPanel36.add(jLabel17, "card2");

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 144, 0, 144);
        jPanel35.add(jPanel36, gridBagConstraints);

        jPanel13.add(jPanel35, java.awt.BorderLayout.CENTER);

        jPanel1.add(jPanel13, java.awt.BorderLayout.PAGE_START);

        jPanel33.setOpaque(false);
        jPanel33.setPreferredSize(new java.awt.Dimension(375, 24));
        jPanel33.setLayout(new java.awt.CardLayout());

        lblInformasiSesi.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        lblInformasiSesi.setForeground(new java.awt.Color(20, 77, 50));
        lblInformasiSesi.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblInformasiSesi.setText("Sesi Berangkat (06:30–07:00)");
        jPanel33.add(lblInformasiSesi, "card2");

        jPanel1.add(jPanel33, java.awt.BorderLayout.PAGE_END);

        jPanel34.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 32, 0, 32));
        jPanel34.setOpaque(false);
        jPanel34.setLayout(new java.awt.BorderLayout(8, 8));

        jLabel19.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        jLabel19.setForeground(new java.awt.Color(102, 112, 107));
        jLabel19.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel19.setText("Arahkan QR kartu siswa ke scanner");
        jPanel34.add(jLabel19, java.awt.BorderLayout.PAGE_START);

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));
        jPanel6.setLayout(new java.awt.CardLayout());

        lblScannerInput.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        lblScannerInput.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblScannerInput.setText("jLabel2");
        jPanel6.add(lblScannerInput, "card2");

        jPanel34.add(jPanel6, java.awt.BorderLayout.CENTER);

        jPanel1.add(jPanel34, java.awt.BorderLayout.CENTER);

        javax.swing.GroupLayout jPanel12Layout = new javax.swing.GroupLayout(jPanel12);
        jPanel12.setLayout(jPanel12Layout);
        jPanel12Layout.setHorizontalGroup(
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 458, Short.MAX_VALUE)
        );
        jPanel12Layout.setVerticalGroup(
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel12Layout.createSequentialGroup()
                .addGap(0, 87, Short.MAX_VALUE)
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 86, Short.MAX_VALUE))
        );

        jPanel10.add(jPanel12, "card2");

        jPanel8.add(jPanel10, "card2");

        jPanel5.add(jPanel8, java.awt.BorderLayout.CENTER);

        jPanel2.add(jPanel5, java.awt.BorderLayout.CENTER);

        pnlScanQR.add(jPanel2);

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setLayout(new java.awt.BorderLayout());

        jPanel16.setBackground(new java.awt.Color(255, 255, 255));
        jPanel16.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 0, 24));
        jPanel16.setOpaque(false);
        jPanel16.setPreferredSize(new java.awt.Dimension(554, 40));
        jPanel16.setLayout(new java.awt.CardLayout());

        jLabel3.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(22, 32, 27));
        jLabel3.setText("Identitas & Konfirmasi");
        jPanel16.add(jLabel3, "card2");

        jPanel3.add(jPanel16, java.awt.BorderLayout.PAGE_START);

        jPanel11.setOpaque(false);
        jPanel11.setLayout(new java.awt.CardLayout());

        pnlKonfirmasi.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 24, 24));
        pnlKonfirmasi.setOpaque(false);
        pnlKonfirmasi.setLayout(new java.awt.BorderLayout());

        jPanel15.setBackground(new java.awt.Color(238, 247, 241));
        jPanel15.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        jPanel15.setMinimumSize(new java.awt.Dimension(100, 115));
        jPanel15.setPreferredSize(new java.awt.Dimension(506, 126));
        jPanel15.setLayout(new java.awt.BorderLayout(16, 0));

        lblQrCode.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblQrCode.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/QrGlyph.png"))); // NOI18N
        lblQrCode.setPreferredSize(new java.awt.Dimension(100, 100));
        jPanel15.add(lblQrCode, java.awt.BorderLayout.LINE_START);

        jPanel18.setOpaque(false);
        jPanel18.setLayout(new java.awt.BorderLayout());

        jPanel19.setOpaque(false);
        jPanel19.setLayout(new java.awt.GridLayout(2, 0));

        lblNama.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 18)); // NOI18N
        lblNama.setText("Audi Luqman");
        jPanel19.add(lblNama);

        lblNisKelas.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        lblNisKelas.setForeground(new java.awt.Color(102, 112, 107));
        lblNisKelas.setText("NIS 202557201002 · Kelas 7A");
        jPanel19.add(lblNisKelas);

        jPanel18.add(jPanel19, java.awt.BorderLayout.CENTER);

        lblNamaWali.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        lblNamaWali.setForeground(new java.awt.Color(102, 112, 107));
        lblNamaWali.setText("Wali: Bpk -");
        lblNamaWali.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 0, 0));
        lblNamaWali.setPreferredSize(new java.awt.Dimension(37, 34));
        jPanel18.add(lblNamaWali, java.awt.BorderLayout.PAGE_END);

        jPanel15.add(jPanel18, java.awt.BorderLayout.CENTER);

        pnlKonfirmasi.add(jPanel15, java.awt.BorderLayout.PAGE_START);

        jPanel20.setOpaque(false);
        jPanel20.setLayout(new java.awt.BorderLayout());

        jPanel21.setMinimumSize(new java.awt.Dimension(100, 137));
        jPanel21.setOpaque(false);
        jPanel21.setPreferredSize(new java.awt.Dimension(506, 148));
        jPanel21.setLayout(new java.awt.BorderLayout());

        jPanel23.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 0, 0, 0));
        jPanel23.setOpaque(false);
        jPanel23.setPreferredSize(new java.awt.Dimension(506, 59));
        jPanel23.setLayout(new java.awt.CardLayout());

        jPanel24.setBackground(new java.awt.Color(255, 255, 255));
        jPanel24.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 16, 8, 16));
        jPanel24.setLayout(new java.awt.BorderLayout(8, 0));

        jLabel11.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 13)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(102, 112, 107));
        jLabel11.setText("Jam Absen");
        jPanel24.add(jLabel11, java.awt.BorderLayout.LINE_START);

        pnlInformasiStatus.setBackground(new java.awt.Color(254, 243, 198));
        pnlInformasiStatus.setPreferredSize(new java.awt.Dimension(200, 27));
        pnlInformasiStatus.setLayout(new java.awt.CardLayout());

        lblInformasiStatus.setBackground(new java.awt.Color(254, 243, 198));
        lblInformasiStatus.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 12)); // NOI18N
        lblInformasiStatus.setForeground(new java.awt.Color(187, 77, 0));
        lblInformasiStatus.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblInformasiStatus.setText("Terlambat (lewat 07:00)");
        lblInformasiStatus.setPreferredSize(new java.awt.Dimension(134, 16));
        pnlInformasiStatus.add(lblInformasiStatus, "card2");

        jPanel24.add(pnlInformasiStatus, java.awt.BorderLayout.LINE_END);

        lblJenisAbsen.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 13)); // NOI18N
        lblJenisAbsen.setForeground(new java.awt.Color(22, 32, 27));
        lblJenisAbsen.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblJenisAbsen.setText("Absensi Berangkat");
        jPanel24.add(lblJenisAbsen, java.awt.BorderLayout.CENTER);

        jPanel23.add(jPanel24, "card2");

        jPanel21.add(jPanel23, java.awt.BorderLayout.PAGE_START);

        jPanel25.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 0, 0, 0));
        jPanel25.setOpaque(false);
        jPanel25.setLayout(new java.awt.GridLayout(1, 2, 16, 16));

        jPanel27.setOpaque(false);
        jPanel27.setLayout(new java.awt.BorderLayout());

        cStatus.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        cStatus.setForeground(new java.awt.Color(22, 32, 27));
        cStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Hadir", "Sakit", "Izin", "Alpa", "Terlambat" }));
        cStatus.addActionListener(this::cStatusActionPerformed);
        jPanel27.add(cStatus, java.awt.BorderLayout.CENTER);

        jLabel14.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(102, 112, 107));
        jLabel14.setText("Status Kehadiran");
        jLabel14.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 8, 0));
        jLabel14.setPreferredSize(new java.awt.Dimension(43, 32));
        jPanel27.add(jLabel14, java.awt.BorderLayout.PAGE_START);

        jPanel25.add(jPanel27);

        jPanel29.setOpaque(false);
        jPanel29.setLayout(new java.awt.BorderLayout());

        jLabel15.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel15.setForeground(new java.awt.Color(102, 112, 107));
        jLabel15.setText("Waktu");
        jLabel15.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 8, 0));
        jLabel15.setPreferredSize(new java.awt.Dimension(43, 32));
        jPanel29.add(jLabel15, java.awt.BorderLayout.PAGE_START);

        jPanel30.setBackground(new java.awt.Color(248, 250, 252));
        jPanel30.setLayout(new java.awt.CardLayout());

        tWaktu.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tWaktu.setForeground(new java.awt.Color(102, 112, 107));
        tWaktu.setText("10:53 WIB");
        tWaktu.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 16, 1, 1));
        jPanel30.add(tWaktu, "card2");

        jPanel29.add(jPanel30, java.awt.BorderLayout.CENTER);

        jPanel25.add(jPanel29);

        jPanel21.add(jPanel25, java.awt.BorderLayout.CENTER);

        jPanel20.add(jPanel21, java.awt.BorderLayout.PAGE_START);

        jPanel22.setOpaque(false);
        jPanel22.setLayout(new java.awt.BorderLayout());

        jPanel31.setOpaque(false);

        javax.swing.GroupLayout jPanel31Layout = new javax.swing.GroupLayout(jPanel31);
        jPanel31.setLayout(jPanel31Layout);
        jPanel31Layout.setHorizontalGroup(
            jPanel31Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 506, Short.MAX_VALUE)
        );
        jPanel31Layout.setVerticalGroup(
            jPanel31Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 208, Short.MAX_VALUE)
        );

        jPanel22.add(jPanel31, java.awt.BorderLayout.CENTER);

        jPanel20.add(jPanel22, java.awt.BorderLayout.CENTER);

        pnlKonfirmasi.add(jPanel20, java.awt.BorderLayout.CENTER);

        jPanel11.add(pnlKonfirmasi, "card3");

        pnlKonfirmasiKosong.setOpaque(false);
        pnlKonfirmasiKosong.setLayout(new java.awt.GridBagLayout());

        jPanel17.setOpaque(false);
        jPanel17.setPreferredSize(new java.awt.Dimension(200, 78));
        jPanel17.setLayout(new java.awt.BorderLayout());

        jLabel5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/ImgTony_IconResult.png"))); // NOI18N
        jPanel17.add(jLabel5, java.awt.BorderLayout.PAGE_START);

        jLabel6.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(102, 112, 107));
        jLabel6.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel6.setText("Belum ada QR terdeteksi.");
        jLabel6.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));
        jPanel17.add(jLabel6, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        pnlKonfirmasiKosong.add(jPanel17, gridBagConstraints);

        jPanel11.add(pnlKonfirmasiKosong, "card2");

        jPanel3.add(jPanel11, java.awt.BorderLayout.CENTER);

        pnlScanQR.add(jPanel3);

        jPanel32.add(pnlScanQR, "card2");

        add(jPanel32, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void cStatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cStatusActionPerformed
        // update label status jika user ubah manual
        if (cStatus.getSelectedItem() != null) {
            String status = cStatus.getSelectedItem().toString();
            Color color = new Color(20, 77, 50); // default hijau
            
            if (status.equals("Terlambat")) {
                color = new Color(187, 77, 0);
                updateStatusLabel("Terlambat", color);
            } else if (status.equals("Sakit")) {
                color = new Color(255, 165, 0);
                updateStatusLabel("Sakit", color);
            } else if (status.equals("Izin")) {
                color = new Color(0, 150, 255);
                updateStatusLabel("Izin", color);
            } else if (status.equals("Alpa")) {
                color = new Color(220, 38, 38);
                updateStatusLabel("Alpa", color);
            } else {
                updateStatusLabel("Hadir", color);
            }
        }
    }//GEN-LAST:event_cStatusActionPerformed

    private void tglBerangkatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tglBerangkatActionPerformed
        if (tglBerangkat.isSelected()) {
            modeAbsensi = "Berangkat";
            cStatus.setEnabled(false);
            updateInfoSesi();
            javax.swing.SwingUtilities.invokeLater(() -> fokusScanner());
        }
    }//GEN-LAST:event_tglBerangkatActionPerformed

    private void tglPulangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tglPulangActionPerformed
        if (tglPulang.isSelected()) {
            modeAbsensi = "Pulang";
            cStatus.setEnabled(false);
            updateInfoSesi();
            javax.swing.SwingUtilities.invokeLater(() -> fokusScanner());
        }
    }//GEN-LAST:event_tglPulangActionPerformed

    private void hentikanScanning() {
        scanningActive = false;
        sesiScanner++;
        antreanScan.clear();
        if (keyboardDispatcher != null) {
            java.awt.KeyboardFocusManager.getCurrentKeyboardFocusManager()
                    .removeKeyEventDispatcher(keyboardDispatcher);
            keyboardDispatcher = null;
        }
        if (clockTimer != null) {
            clockTimer.stop();
        }
        lblScannerInput.setText("Menunggu hasil scan...");
        jLabel7.setText("Scanner siap digunakan");
        hideTextFieldScanner.setEditable(false);
        hideTextFieldScanner.setFocusable(false);
        hideTextFieldScanner.setText("");
        if (scanTimeout != null) {
            scanTimeout.stop();
        }
    }

    private void resetPanel() {
        // kembali ke panel konfirmasi kosong
        CardLayout cl = (CardLayout) jPanel11.getLayout();
        cl.show(jPanel11, "card2");
        
        // reset data
        dataSiswa = null;
        lblScannerInput.setText("Menunggu hasil scan...");
        cStatus.setEnabled(false);
        
        // fokus ke panel jika scanning masih aktif
        if (scanningActive) {
            fokusScanner();
        }
    }



    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<String> cStatus;
    private javax.swing.ButtonGroup groupTglScanManual;
    private javax.swing.ButtonGroup groupTglberangkatPulang;
    private javax.swing.JTextField hideTextFieldScanner;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel12;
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
    private javax.swing.JPanel jPanel29;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel30;
    private javax.swing.JPanel jPanel31;
    private javax.swing.JPanel jPanel32;
    private javax.swing.JPanel jPanel33;
    private javax.swing.JPanel jPanel34;
    private javax.swing.JPanel jPanel35;
    private javax.swing.JPanel jPanel36;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JLabel lblHeader;
    private javax.swing.JLabel lblHeader1;
    private javax.swing.JLabel lblInformasiSesi;
    private javax.swing.JLabel lblInformasiStatus;
    private javax.swing.JLabel lblJenisAbsen;
    private javax.swing.JLabel lblNama;
    private javax.swing.JLabel lblNamaWali;
    private javax.swing.JLabel lblNisKelas;
    private javax.swing.JLabel lblQrCode;
    private javax.swing.JLabel lblScannerInput;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlInformasiStatus;
    private javax.swing.JPanel pnlKonfirmasi;
    private javax.swing.JPanel pnlKonfirmasiKosong;
    private javax.swing.JPanel pnlScanQR;
    private javax.swing.JLabel tWaktu;
    private javax.swing.JToggleButton tglBerangkat;
    private javax.swing.JToggleButton tglPulang;
    // End of variables declaration//GEN-END:variables
}
