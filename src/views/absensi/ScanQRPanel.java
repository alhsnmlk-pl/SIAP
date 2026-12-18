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
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.Timer;

/**
 *
 * @author Al
 */
public class ScanQRPanel extends javax.swing.JPanel {

    // variabel untuk status scanning aktif atau tidak
    private boolean scanningActive = false;
    
    // buffer untuk menampung karakter yang di-scan sementara
    private StringBuilder scannedData = new StringBuilder();
    
    // timer untuk timeout otomatis jika input scanner berhenti
    private Timer scanTimeout;
    
    // model data siswa hasil scan qr
    private modelScanQR dataSiswa;
    
    // mode absensi saat ini: berangkat atau pulang
    private String modeAbsensi = "Berangkat";

    /**
     * Creates new form ScanQRPanel
     */
    public ScanQRPanel() {
        initComponents();

        // set default mode berangkat saat panel dibuka
        tglBerangkat.setSelected(true);
        
        // styling komponen ui menggunakan rounded panel dan custom style
        UiStyles.setRoundedPanel(jPanel14, 4, 4, 4, 4, 100, "#ECEDEB", 1f);
        UiStyles.setGreenTextToggle(tglBerangkat);
        UiStyles.setGreenTextToggle(tglPulang);
        UiStyles.setSvgIcon(btnMulaiScan, "IconScan.svg");

        UiStyles.setRoundedPanel(jPanel2, 0, 0, 0, 0, 32, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel6, 0, 0, 0, 0, 24, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel24, 0, 0, 0, 0, 24, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel36, 0, 0, 0, 0, 999, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel3, 0, 0, 0, 0, 32, "#ECEDEB", 1f);
        UiStyles.setPrimaryButton(btnMulaiScan);
        UiStyles.setRoundedPanel(jPanel12, 4, 4, 4, 4, 32, "#ECEDEB", 1f);


        UiStyles.setRoundedPanel(jPanel15, 16, 16, 16, 16, 32, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel24, 8, 16, 8, 16, 32, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel30, 0, 0, 0, 0, 32, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(pnlInformasiStatus, 0, 0, 0, 0, 32, "#ECEDEB", 0f);
        UiStyles.setComboBoxStyle(cStatus);
        UiStyles.setPrimaryButton(btnKonfirSimpan);
        UiStyles.setSecondaryButton(btnbatal);
        UiStyles.setSvgIcon(jLabel17, "iconQrScannerDuduk.svg");

        // setup keyboard scanner listener untuk menangkap input dari scanner
        setupKeyboardScanner();
        
        // jalankan timer untuk update jam setiap detik
        Timer clockTimer = new Timer(1000, e -> updateClock());
        clockTimer.start();
        updateClock();
        
        // tampilkan panel konfirmasi kosong di awal sebelum scan
        CardLayout cl = (CardLayout) jPanel11.getLayout();
        cl.show(jPanel11, "card2");
        
        // update info sesi absensi sesuai aturan dari database
        updateInfoSesi();
    }

    // setup keylistener global untuk menangkap input scanner keyboard
    private void setupKeyboardScanner() {
        // keyboard scanner bekerja seperti keyboard biasa
        // scanner akan mengirim karakter per karakter dengan cepat
        // lalu diakhiri dengan enter atau timeout 300ms
        
        KeyAdapter scannerKeyListener = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                // hanya proses jika scanning sedang aktif
                if (!scanningActive) return;
                
                // Consume event untuk mencegah propagasi ke komponen lain
                // Ini mencegah shortcut tidak disengaja (seperti Ctrl+Q untuk logout)
                if (e.isControlDown() || e.isAltDown() || e.isMetaDown()) {
                    e.consume();
                    return;
                }
                
                // Block tombol-tombol khusus yang bisa memicu action tidak diinginkan
                int keyCode = e.getKeyCode();
                if (keyCode == KeyEvent.VK_ESCAPE || 
                    keyCode == KeyEvent.VK_F1 || keyCode == KeyEvent.VK_F2 || 
                    keyCode == KeyEvent.VK_F3 || keyCode == KeyEvent.VK_F4 ||
                    keyCode == KeyEvent.VK_F5 || keyCode == KeyEvent.VK_F6 ||
                    keyCode == KeyEvent.VK_F7 || keyCode == KeyEvent.VK_F8 ||
                    keyCode == KeyEvent.VK_F9 || keyCode == KeyEvent.VK_F10 ||
                    keyCode == KeyEvent.VK_F11 || keyCode == KeyEvent.VK_F12) {
                    e.consume();
                    return;
                }
            }
            
            @Override
            public void keyTyped(KeyEvent e) {
                // hanya proses jika scanning sedang aktif
                if (!scanningActive) {
                    e.consume();
                    return;
                }
                
                char keyChar = e.getKeyChar();
                
                // jika enter berarti scan selesai proses langsung
                if (keyChar == KeyEvent.VK_ENTER || keyChar == '\n' || keyChar == '\r') {
                    e.consume();
                    processScan();
                } else if (!Character.isISOControl(keyChar)) {
                    // tambahkan karakter ke buffer scannedData
                    scannedData.append(keyChar);
                    
                    // tampilkan real-time di label agar user tau ada input
                    lblScannerInput.setText(scannedData.toString());
                    
                    // reset timeout setiap ada input baru
                    // jika 300ms tidak ada input lagi dianggap scan selesai
                    if (scanTimeout != null) {
                        scanTimeout.stop();
                    }
                    scanTimeout = new Timer(300, evt -> processScan());
                    scanTimeout.setRepeats(false);
                    scanTimeout.start();
                    
                    e.consume(); // Consume event agar tidak diproses komponen lain
                } else {
                    // Block semua control character lain
                    e.consume();
                }
            }
        };
        
        // attach keylistener ke panel utama dan komponen penting
        // agar bisa terima input keyboard dari mana saja
        this.addKeyListener(scannerKeyListener);
        this.setFocusable(true);
        this.setFocusTraversalKeysEnabled(false); // Disable tab traversal
        
        pnlScanQR.addKeyListener(scannerKeyListener);
        pnlScanQR.setFocusable(true);
        pnlScanQR.setFocusTraversalKeysEnabled(false);
        
        jPanel11.addKeyListener(scannerKeyListener);
        jPanel11.setFocusable(true);
        jPanel11.setFocusTraversalKeysEnabled(false);
        
        // set label initial text sebelum scan dimulai
        lblScannerInput.setText("Menunggu hasil scan...");
    }

    // update tampilan jam setiap detik dengan format HH:mm:ss WIB
    private void updateClock() {
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
        tWaktu.setText(sdf.format(new Date()) + " WIB");
    }

    // update informasi sesi absensi berdasarkan aturan dari database
    // tampilkan range jam berangkat atau pulang sesuai mode yang dipilih
    private void updateInfoSesi() {
        modelScanQR.AturanAbsensi aturan = new modelScanQR().getAturanAbsensiAktif();
        if (aturan != null) {
            if (tglBerangkat.isSelected()) {
                lblInformasiSesi.setText("Sesi Berangkat (" + 
                    aturan.mulaiBerangkat + "–" + aturan.tutupBerangkat + ")");
            } else {
                lblInformasiSesi.setText("Sesi Pulang (" + 
                    aturan.jamPulang + "–" + aturan.tutupPulang + ")");
            }
        } else {
            lblInformasiSesi.setText("Sesi " + modeAbsensi);
        }
    }

    // proses scan qr setelah input selesai atau timeout
    // cari siswa berdasarkan token qr yang di-scan
    private void processScan() {
        // stop timer timeout jika ada
        if (scanTimeout != null) {
            scanTimeout.stop();
        }
        
        // ambil token dari buffer dan trim whitespace
        String token = scannedData.toString().trim();
        scannedData.setLength(0); // clear buffer untuk scan berikutnya
        
        // jika token kosong abaikan
        if (token.isEmpty()) {
            return;
        }
        
        // tampilkan token di label sementara proses pencarian
        lblScannerInput.setText("Memproses: " + token);
        
        // cari siswa berdasarkan token qr di database
        dataSiswa = new modelScanQR().cariSiswaByToken(token);
        
        // jika token tidak ditemukan atau siswa tidak aktif
        if (dataSiswa == null) {
            views.dialog.info.ModalGagal.showGagal(this, "QR Tidak Valid", 
                    "QR Code tidak ditemukan atau siswa tidak aktif");
            lblScannerInput.setText("Menunggu hasil scan...");
            this.requestFocus(); // fokus kembali ke panel
            return;
        }
        
        // tampilkan data siswa di panel konfirmasi
        tampilkanDataSiswa();
    }

    // tampilkan data siswa hasil scan ke panel konfirmasi
    // set otomatis status absensi berdasarkan jam dan aturan
    private void tampilkanDataSiswa() {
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
        tentukanStatusAbsensi();
        
        // switch ke panel konfirmasi untuk tampilkan data siswa
        CardLayout cl = (CardLayout) jPanel11.getLayout();
        cl.show(jPanel11, "card3");
        
        // reset scanner text untuk scan berikutnya
        lblScannerInput.setText("Menunggu hasil scan...");
        
        // fokus tetap di panel untuk scan siswa berikutnya
        if (scanningActive) {
            this.requestFocus();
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
            lblQrCode.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/QrGlyph.png")));
            lblQrCode.setText(null);
        } catch (Exception e) {
            // jika error, tampilkan icon default
            lblQrCode.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/QrGlyph.png")));
            lblQrCode.setText(null);
        }
    }

    private void tentukanStatusAbsensi() {
        modelScanQR.AturanAbsensi aturan = new modelScanQR().getAturanAbsensiAktif();
        if (aturan == null) {
            cStatus.setSelectedItem("Hadir");
            updateStatusLabel("Tidak ada aturan", new Color(102, 112, 107));
            cStatus.setEnabled(true);
            return;
        }
        
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss");
        String waktuSekarang = timeFormat.format(new Date());
        
        if (modeAbsensi.equals("Berangkat")) {
            // validasi apakah masih dalam waktu absensi berangkat
            if (waktuSekarang.compareTo(aturan.mulaiBerangkat.toString()) < 0) {
                cStatus.setSelectedItem("Hadir");
                cStatus.setEnabled(false);
                updateStatusLabel("Belum dimulai (mulai " + aturan.mulaiBerangkat + ")", new Color(102, 112, 107));
            } else if (waktuSekarang.compareTo(aturan.tutupBerangkat.toString()) > 0) {
                cStatus.setSelectedItem("Alpa");
                cStatus.setEnabled(true); // masih bisa diubah manual ke Sakit/Izin
                updateStatusLabel("Melewati batas waktu (" + aturan.tutupBerangkat + ")", new Color(220, 38, 38));
            } else if (waktuSekarang.compareTo(aturan.batasMasuk.toString()) <= 0) {
                // tepat waktu
                cStatus.setSelectedItem("Hadir");
                cStatus.setEnabled(true);
                updateStatusLabel("Tepat Waktu", new Color(20, 77, 50));
            } else {
                // terlambat (setelah batas masuk tapi sebelum tutup berangkat)
                cStatus.setSelectedItem("Terlambat");
                cStatus.setEnabled(true);
                updateStatusLabel("Terlambat (lewat " + aturan.batasMasuk + ")", new Color(187, 77, 0));
            }
        } else {
            // logika pulang lebih fleksibel
            // Untuk pulang, kita tidak gunakan combo box, langsung set status "Pulang"
            cStatus.setEnabled(false); // disable combo box saat mode pulang
            
            if (waktuSekarang.compareTo(aturan.jamPulang.toString()) < 0) {
                // sebelum jam pulang dimulai
                updateStatusLabel("Belum waktunya pulang (mulai " + aturan.jamPulang + ")", new Color(102, 112, 107));
            } else if (waktuSekarang.compareTo(aturan.tutupPulang.toString()) > 0) {
                // setelah jam tutup pulang tapi tetap valid
                updateStatusLabel("Pulang (melewati " + aturan.tutupPulang + ")", new Color(187, 77, 0));
            } else {
                // dalam waktu pulang normal
                updateStatusLabel("Absen Pulang", new Color(20, 77, 50));
            }
        }
    }

    // update label status dan background panel sesuai warna yang ditentukan
    // warna background lebih terang dari warna text
    private void updateStatusLabel(String text, Color color) {
        lblInformasiStatus.setText(text);
        Color bgColor = new Color(
            Math.min(255, color.getRed() + 100),
            Math.min(255, color.getGreen() + 100),
            Math.min(255, color.getBlue() + 100)
        );
        pnlInformasiStatus.setBackground(bgColor);
        lblInformasiStatus.setForeground(color);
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
        jPanel7 = new javax.swing.JPanel();
        btnMulaiScan = new javax.swing.JButton();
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
        jPanel28 = new javax.swing.JPanel();
        btnKonfirSimpan = new javax.swing.JButton();
        btnbatal = new javax.swing.JButton();
        jPanel31 = new javax.swing.JPanel();
        pnlKonfirmasiKosong = new javax.swing.JPanel();
        jPanel17 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();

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
            .addGroup(jPanel12Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel12Layout.setVerticalGroup(
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel12Layout.createSequentialGroup()
                .addGap(0, 59, Short.MAX_VALUE)
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 58, Short.MAX_VALUE))
        );

        jPanel10.add(jPanel12, "card2");

        jPanel8.add(jPanel10, "card2");

        jPanel5.add(jPanel8, java.awt.BorderLayout.CENTER);

        jPanel7.setBackground(new java.awt.Color(255, 255, 255));
        jPanel7.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 0, 0, 0));
        jPanel7.setOpaque(false);
        jPanel7.setPreferredSize(new java.awt.Dimension(506, 56));
        jPanel7.setLayout(new java.awt.BorderLayout(8, 8));

        btnMulaiScan.setBackground(new java.awt.Color(20, 77, 50));
        btnMulaiScan.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnMulaiScan.setForeground(new java.awt.Color(255, 255, 255));
        btnMulaiScan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/ImgTony_IconQr.png"))); // NOI18N
        btnMulaiScan.setText("Mulai Scan");
        btnMulaiScan.setIconTextGap(8);
        btnMulaiScan.addActionListener(this::btnMulaiScanActionPerformed);
        jPanel7.add(btnMulaiScan, java.awt.BorderLayout.CENTER);

        jPanel5.add(jPanel7, java.awt.BorderLayout.PAGE_END);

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
        cStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Hadir", "Sakit", "Izin", "Alpha", "Terlambat" }));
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

        jPanel28.setOpaque(false);
        jPanel28.setPreferredSize(new java.awt.Dimension(506, 40));
        jPanel28.setLayout(new java.awt.GridLayout(1, 2, 8, 8));

        btnKonfirSimpan.setBackground(new java.awt.Color(20, 77, 50));
        btnKonfirSimpan.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnKonfirSimpan.setForeground(new java.awt.Color(255, 255, 255));
        btnKonfirSimpan.setText("Konfirmasi & Simpan");
        btnKonfirSimpan.addActionListener(this::btnKonfirSimpanActionPerformed);
        jPanel28.add(btnKonfirSimpan);

        btnbatal.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnbatal.setText("Batal");
        btnbatal.addActionListener(this::btnbatalActionPerformed);
        jPanel28.add(btnbatal);

        jPanel22.add(jPanel28, java.awt.BorderLayout.PAGE_END);

        jPanel31.setOpaque(false);

        javax.swing.GroupLayout jPanel31Layout = new javax.swing.GroupLayout(jPanel31);
        jPanel31.setLayout(jPanel31Layout);
        jPanel31Layout.setHorizontalGroup(
            jPanel31Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 506, Short.MAX_VALUE)
        );
        jPanel31Layout.setVerticalGroup(
            jPanel31Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 168, Short.MAX_VALUE)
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

    private void btnMulaiScanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMulaiScanActionPerformed
        if (!scanningActive) {
            // mulai scanning
            scanningActive = true;
            btnMulaiScan.setText("Hentikan Scan");
            btnMulaiScan.setBackground(new Color(220, 38, 38));
            lblScannerInput.setText("Menunggu hasil scan...");
            this.requestFocus(); // fokus ke panel agar bisa terima keyboard input
            jLabel7.setText("Scanner aktif - siap menerima input");
        } else {
            // stop scanning
            hentikanScanning();
        }
    }//GEN-LAST:event_btnMulaiScanActionPerformed

    private void btnKonfirSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnKonfirSimpanActionPerformed
        if (dataSiswa == null) {
            views.dialog.info.ModalWarning.showWarning(this, "Peringatan", "Tidak ada data siswa");
            return;
        }
        
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        String tanggal = dateFormat.format(new Date());
        
        // Validasi aturan absensi dan hari libur (hanya untuk berangkat)
        if (modeAbsensi.equals("Berangkat")) {
            modelAbsensi model = new modelAbsensi();
            String pesanValidasi = model.validasiTanggalAbsensi(tanggal);
            if (pesanValidasi != null) {
                views.dialog.info.ModalWarning.showWarning(this, "Tidak Dapat Absen", pesanValidasi);
                return;
            }
        }
        
        // validasi waktu berdasarkan aturan
        modelScanQR.AturanAbsensi aturan = new modelScanQR().getAturanAbsensiAktif();
        if (aturan != null) {
            SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss");
            String waktuSekarang = timeFormat.format(new Date());
            
            if (modeAbsensi.equals("Berangkat")) {
                // validasi berangkat - ketat
                if (waktuSekarang.compareTo(aturan.mulaiBerangkat.toString()) < 0) {
                    views.dialog.info.ModalWarning.showWarning(this, "Peringatan", 
                            "Absensi berangkat belum dimulai. Mulai: " + aturan.mulaiBerangkat);
                    return;
                }
                // catatan: tetap bisa simpan meski sudah melewati tutup berangkat (untuk Alpa/Sakit/Izin)
            } else {
                // validasi pulang - lebih fleksibel, hanya warning tapi tetap bisa simpan
                if (waktuSekarang.compareTo(aturan.jamPulang.toString()) < 0) {
                    // warning tapi masih bisa simpan jika user konfirmasi
                    boolean lanjut = views.dialog.info.ModalKonfirmasii.showConfirmation(this, 
                            "Konfirmasi Waktu", 
                            "Waktu absensi pulang belum dimulai (mulai: " + aturan.jamPulang + ").\nLanjutkan simpan absensi?",
                            "Waktu sekarang: " + waktuSekarang);
                    if (!lanjut) {
                        return;
                    }
                }
            }
        }
        
        // validasi status berangkat
        if (modeAbsensi.equals("Berangkat")) {
            Object statusObj = cStatus.getSelectedItem();
            if (statusObj == null) {
                views.dialog.info.ModalWarning.showWarning(this, "Peringatan", "Silakan pilih status kehadiran!");
                return;
            }
        }
        
        // ambil data dari form
        String idSiswa = dataSiswa.getIdSiswa();
        String namaSiswa = dataSiswa.getNamaLengkap();
        String status;
        
        // Untuk mode pulang, status selalu "Hadir" (tidak ada status khusus pulang)
        // Untuk mode berangkat, ambil dari combo box
        if (modeAbsensi.equals("Pulang")) {
            status = "Hadir"; // Status pulang di database tetap "Hadir"
        } else {
            status = cStatus.getSelectedItem().toString();
        }
        
        String waktu = tWaktu.getText().replace(" WIB", "").trim();
        
        // konfirmasi
        String pesanKonfirmasi = "Waktu: " + waktu;
        if (modeAbsensi.equals("Berangkat")) {
            pesanKonfirmasi = "Status: " + status + " · Waktu: " + waktu;
        }
        
        boolean konfirmasi = views.dialog.info.ModalKonfirmasii.showConfirmation(this, 
                "Konfirmasi Absensi " + modeAbsensi, 
                "Yakin simpan absensi " + modeAbsensi.toLowerCase() + " untuk " + namaSiswa + "?", 
                pesanKonfirmasi);
        
        if (!konfirmasi) {
            return;
        }
        
        // simpan absensi - sama seperti manual
        String dicatatOleh = session.idPengguna;
        modelAbsensi model = new modelAbsensi();
        boolean berhasil = false;
        
        if (modeAbsensi.equals("Berangkat")) {
            // cek duplikasi
            if (model.cekSudahAbsen(idSiswa, tanggal)) {
                views.dialog.info.ModalWarning.showWarning(this, "Peringatan", 
                        "Absensi berangkat siswa ini sudah tercatat pada tanggal " + tanggal);
                resetPanel();
                return;
            }
            
            // simpan absensi berangkat
            berhasil = model.tambahBerangkat(
                    idSiswa,
                    tanggal,
                    status,
                    waktu,
                    "QR",
                    "Absensi via QR Scanner",
                    dicatatOleh
            );
        } else {
            // simpan absensi pulang
            berhasil = model.updatePulang(
                    idSiswa,
                    tanggal,
                    waktu,
                    "QR"
            );
            
            if (!berhasil) {
                views.dialog.info.ModalWarning.showWarning(this, "Peringatan", 
                        "Absensi berangkat siswa ini belum tercatat atau sudah absen pulang");
                resetPanel();
                return;
            }
        }
        
        if (berhasil) {
            views.dialog.info.ModalInformasi.showMessage(this, "Berhasil", 
                    "Absensi " + modeAbsensi.toLowerCase() + " " + namaSiswa + " berhasil disimpan");
            resetPanel();
        } else {
            views.dialog.info.ModalGagal.showGagal(this, "Gagal", 
                    "Gagal menyimpan absensi");
        }
    }//GEN-LAST:event_btnKonfirSimpanActionPerformed

    private void btnbatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnbatalActionPerformed
        resetPanel();
    }//GEN-LAST:event_btnbatalActionPerformed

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
            cStatus.setEnabled(true);
            updateInfoSesi();
        }
    }//GEN-LAST:event_tglBerangkatActionPerformed

    private void tglPulangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tglPulangActionPerformed
        if (tglPulang.isSelected()) {
            modeAbsensi = "Pulang";
            cStatus.setEnabled(false);
            updateInfoSesi();
        }
    }//GEN-LAST:event_tglPulangActionPerformed

    private void hentikanScanning() {
        scanningActive = false;
        btnMulaiScan.setText("Mulai Scan");
        btnMulaiScan.setBackground(new Color(20, 77, 50));
        lblScannerInput.setText("Menunggu hasil scan...");
        jLabel7.setText("Scanner siap digunakan");
        scannedData.setLength(0);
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
        cStatus.setEnabled(modeAbsensi.equals("Berangkat"));
        
        // fokus ke panel jika scanning masih aktif
        if (scanningActive) {
            this.requestFocus();
        }
    }



    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnKonfirSimpan;
    private javax.swing.JButton btnMulaiScan;
    private javax.swing.JButton btnbatal;
    private javax.swing.JComboBox<String> cStatus;
    private javax.swing.ButtonGroup groupTglScanManual;
    private javax.swing.ButtonGroup groupTglberangkatPulang;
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
    private javax.swing.JPanel jPanel28;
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
    private javax.swing.JPanel jPanel7;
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
