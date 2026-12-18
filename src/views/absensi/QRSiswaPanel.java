/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package views.absensi;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import models.modelKelas;
import models.modelQrSiswa;
import models.modelSiswa;
import views.util.UiStyles;


/**
 *
 * @author Al
 */
public class QRSiswaPanel extends javax.swing.JPanel {
    
    // ukuran qr code dalam pixel untuk ditampilkan di kartu
    private static final int UKURAN_QR_PIXEL = 136;

    // ukuran kartu cetak dalam pixel (85.6 x 53.98 mm pada 300 dpi)
    private static final int LEBAR_KARTU_PIXEL = 1011;
    private static final int TINGGI_KARTU_PIXEL = 638;

    // direktori output untuk menyimpan qr code permanen setiap siswa
    private static final File DIREKTORI_OUTPUT_QR = new File("output", "qr");

    // gambar qr yang sedang ditampilkan pada kartu pratinjau
    private BufferedImage gambarQrYangSedangDitampilkan;
    
    // file qr terakhir yang disimpan untuk keperluan preview atau export
    private File fileQrYangTerakhirDisimpan;
    
    // flag untuk mencegah event handler dipanggil saat loading data
    private boolean sedangMemuatPilihan;

    // list untuk menyimpan objek model kelas dan siswa dari database
    private final List<modelKelas> daftarKelas = new ArrayList<>();
    private final List<modelSiswa> daftarSiswa = new ArrayList<>();

    /**
     * Creates new form FormDataQR
     */
    public QRSiswaPanel() {
        initComponents();
        
        // set default mode per kelas saat panel dibuka
        tglPerKelas.setSelected(true);
        
        // styling komponen ui dengan rounded panel dan custom style
        UiStyles.setRoundedPanel(jPanel14, 4, 4, 4, 4, 100, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel3, 16, 24, 16, 24, 32, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel2, 16, 24, 16, 24, 32, "#ECEDEB", 1f);
        UiStyles.setGreenTextToggle(tglPerKelas);
        UiStyles.setGreenTextToggle(tglPerSiswa);
        
        UiStyles.setComboBoxStyle(cKelas);
        UiStyles.setComboBoxStyle(cSiswa);
        
        UiStyles.setPrimaryButton(btnGnerateQR);
        UiStyles.setSecondaryButton(btnUnduhPNG);
        
        UiStyles.setRoundedPanel(kartuDepan,  0, 0, 0, 0, 16, "#ECEDEB", 2f);
        UiStyles.setRoundedPanel(kartuBelakang,  0, 0, 0, 0, 16, "#ECEDEB", 2f);
        
        tglPerKelas.setSelected(true);
        
        // load data kelas dari database dan atur mode per kelas
        muatDaftarKelas();
        aturModePerKelas();
    }
    
    // load semua data kelas dari database ke list dan tampilkan di combobox
    private void muatDaftarKelas() {
        // set flag agar tidak trigger event handler saat loading
        sedangMemuatPilihan = true;
        
        // reset combobox kelas dan list
        cKelas.removeAllItems();
        daftarKelas.clear();
        cKelas.addItem("-- Pilih Kelas --");

        // ambil data kelas dari database menggunakan model
        modelKelas modelKelas = new modelKelas();
        List<modelKelas> hasilPencarianKelas = modelKelas.tampilSemua();

        // tambahkan setiap kelas ke list dan combobox
        for (modelKelas dataKelas : hasilPencarianKelas) {
            daftarKelas.add(dataKelas);
            cKelas.addItem(dataKelas.getNamaKelas());
        }

        // reset flag dan load siswa berdasarkan kelas yang dipilih
        sedangMemuatPilihan = false;
        muatDaftarSiswaBerdasarkanKelas();
    }

    // load data siswa aktif berdasarkan kelas yang dipilih dari combobox
    private void muatDaftarSiswaBerdasarkanKelas() {
        // set flag agar tidak trigger event handler saat loading
        sedangMemuatPilihan = true;
        
        // reset list siswa dan combobox siswa
        daftarSiswa.clear();
        cSiswa.removeAllItems();
        cSiswa.addItem("-- Pilih Siswa --");

        // cek apakah ada kelas yang dipilih
        int indeksPilihanComboKelas = cKelas.getSelectedIndex();
        if (indeksPilihanComboKelas <= 0
                || indeksPilihanComboKelas > daftarKelas.size()) {
            sedangMemuatPilihan = false;
            perbaruiPratinjauSiswa(null);
            return;
        }

        // ambil kelas yang dipilih dari list berdasarkan index combobox
        int indeksDaftarKelas = indeksPilihanComboKelas - 1;
        modelKelas kelasTerpilih = daftarKelas.get(indeksDaftarKelas);
        
        // load siswa berdasarkan id kelas yang dipilih
        modelSiswa modelSiswa = new modelSiswa();
        List<modelSiswa> hasilPencarianSiswa
                = modelSiswa.tampilBerdasarkanKelas(kelasTerpilih.getIdKelas());

        // tambahkan setiap siswa ke list dan combobox dengan format nama (nis)
        for (modelSiswa dataSiswa : hasilPencarianSiswa) {
            daftarSiswa.add(dataSiswa);
            String teksSiswa = dataSiswa.getNamaLengkap()
                    + " (" + dataSiswa.getNis() + ")";
            cSiswa.addItem(teksSiswa);
        }

        // reset flag dan perbarui pratinjau kartu
        sedangMemuatPilihan = false;
        perbaruiPratinjauSiswa(null);
    }

    // atur tampilan untuk mode per kelas: generate qr untuk seluruh siswa di kelas
    private void aturModePerKelas() {
        if (!tglPerKelas.isSelected()) {
            return;
        }

        // aktifkan combobox siswa untuk pilih siswa yang akan ditampilkan pratinjau
        cSiswa.setEnabled(true);
        jLabel3.setText("Siswa Untuk Pratinjau");
        perbaruiPratinjauSiswa(ambilSiswaTerpilih());
    }

    // atur tampilan untuk mode per siswa: generate qr hanya untuk satu siswa
    private void aturModePerSiswa() {
        if (!tglPerSiswa.isSelected()) {
            return;
        }

        // aktifkan combobox siswa untuk pilih siswa yang akan dicetak
        cSiswa.setEnabled(true);
        jLabel3.setText("Pilih Siswa yang Akan Dicetak");
        perbaruiPratinjauSiswa(ambilSiswaTerpilih());
    }

    // ambil objek siswa berdasarkan pilihan di combobox siswa
    private modelSiswa ambilSiswaTerpilih() {
        // cek apakah ada siswa yang dipilih
        int indeksPilihanComboSiswa = cSiswa.getSelectedIndex();
        if (indeksPilihanComboSiswa <= 0) {
            return null;
        }

        // ambil siswa dari list berdasarkan index combobox
        int indeksDaftarSiswa = indeksPilihanComboSiswa - 1;
        if (indeksDaftarSiswa >= daftarSiswa.size()) {
            return null;
        }

        return daftarSiswa.get(indeksDaftarSiswa);
    }

    // tampilkan identitas siswa pada kartu depan dan hapus qr pratinjau sebelumnya
    private void perbaruiPratinjauSiswa(modelSiswa siswa) {
        gambarQrYangSedangDitampilkan = null;
        fileQrYangTerakhirDisimpan = null;
        lblKartuQR.setIcon(null);

        if (siswa == null) {
            lblKartuNamaSiswa.setText("Nama Siswa");
            lblKartuKelas.setText("-");
            lblKartuNisSiswa.setText("-");
            jLabel17.setText("-");
            return;
        }

        lblKartuNamaSiswa.setText(siswa.getNamaLengkap());
        String namaKelasSiswa = siswa.getNamaKelas();
        if (namaKelasSiswa == null || namaKelasSiswa.trim().isEmpty()) {
            namaKelasSiswa = "-";
        }

        lblKartuKelas.setText(namaKelasSiswa);
        lblKartuNisSiswa.setText(siswa.getNis());
        jLabel17.setText(siswa.getNis());
    }

    // Mengambil QR siswa dari database atau menyimpannya satu kali jika belum tersedia.
    private BufferedImage buatGambarQrSiswa(modelSiswa siswa) throws WriterException {
        modelQrSiswa qrSiswa = new modelQrSiswa();
        qrSiswa.setIdSiswa(siswa.getIdSiswa());

        boolean qrSudahTersimpan = qrSiswa.cariBerdasarkanIdSiswa();
        if (!qrSudahTersimpan) {
            boolean qrBerhasilDitambahkan = qrSiswa.tambah();
            if (!qrBerhasilDitambahkan) {
                throw new WriterException("Gagal menyimpan token QR ke database");
            }
            // setelah tambah, ambil lagi untuk dapat token yang baru dibuat
            qrSiswa.cariBerdasarkanIdSiswa();
        }

        // pastikan token QR tidak null
        if (qrSiswa.getTokenQr() == null || qrSiswa.getTokenQr().trim().isEmpty()) {
            throw new WriterException("Token QR tidak valid");
        }

        // cek apakah file QR sudah ada
        File folderQr = new File("output", "qr");
        File fileQrPermanen = new File(folderQr, qrSiswa.getTokenQr() + ".png");
        
        if (fileQrPermanen.isFile()) {
            try {
                BufferedImage gambarQrTersimpan = ImageIO.read(fileQrPermanen);
                if (gambarQrTersimpan != null) {
                    return gambarQrTersimpan;
                }
            } catch (IOException e) {
                // Jika gambar lama rusak, gambar dibuat ulang dengan token database yang sama.
            }
        }

        // buat QR code baru
        Map<EncodeHintType, Object> pengaturanQr = new HashMap<>();
        pengaturanQr.put(EncodeHintType.MARGIN, 1);
        BitMatrix matriksQr = new MultiFormatWriter().encode(
                qrSiswa.getTokenQr(),
                BarcodeFormat.QR_CODE,
                UKURAN_QR_PIXEL,
                UKURAN_QR_PIXEL,
                pengaturanQr
        );

        return MatrixToImageWriter.toBufferedImage(matriksQr);
    }

    // Menyimpan file QR permanen di output/qr tanpa menimpa file yang sudah ada.
    private File simpanQrPermanen(modelSiswa siswa, BufferedImage gambarQr)
            throws IOException {
        if (!DIREKTORI_OUTPUT_QR.exists() && !DIREKTORI_OUTPUT_QR.mkdirs()) {
            throw new IOException("Folder output/qr tidak dapat dibuat.");
        }

        if (!DIREKTORI_OUTPUT_QR.isDirectory()) {
            throw new IOException("Lokasi output/qr bukan folder.");
        }

        // ambil token QR dari database
        modelQrSiswa qrSiswa = new modelQrSiswa();
        qrSiswa.setIdSiswa(siswa.getIdSiswa());
        boolean tokenDitemukan = qrSiswa.cariBerdasarkanIdSiswa();
        
        if (!tokenDitemukan || qrSiswa.getTokenQr() == null) {
            throw new IOException("Token QR tidak ditemukan untuk siswa: " + siswa.getNamaLengkap());
        }
        
        // nama file menggunakan token QR
        File fileQr = new File(DIREKTORI_OUTPUT_QR, qrSiswa.getTokenQr() + ".png");
        
        // cek apakah file sudah valid
        boolean fileQrSudahValid = false;
        if (fileQr.isFile()) {
            try {
                BufferedImage gambarQrTersimpan = ImageIO.read(fileQr);
                fileQrSudahValid = gambarQrTersimpan != null;
            } catch (IOException e) {
                // File QR yang rusak akan diganti dengan gambar dari token database yang sama.
            }
        }

        if (!fileQrSudahValid) {
            boolean fileBerhasilDitulis = ImageIO.write(gambarQr, "png", fileQr);
            if (!fileBerhasilDitulis) {
                throw new IOException("File QR tidak berhasil disimpan.");
            }
        }

        return fileQr;
    }

    // Menggunakan token QR sebagai nama file untuk memudahkan pencarian
    private File ambilFileQrSiswa(modelSiswa siswa) {
        // Ambil token QR dari database
        modelQrSiswa qrSiswa = new modelQrSiswa();
        qrSiswa.setIdSiswa(siswa.getIdSiswa());
        boolean tokenDitemukan = qrSiswa.cariBerdasarkanIdSiswa();
        
        String namaFile;
        if (tokenDitemukan && qrSiswa.getTokenQr() != null) {
            // Gunakan token QR sebagai nama file (lebih sederhana)
            namaFile = qrSiswa.getTokenQr() + ".png";
        } else {
            // Fallback ke NIS jika token belum ada
            String nisUntukNamaFile = bersihkanNamaFile(siswa.getNis());
            namaFile = nisUntukNamaFile + ".png";
        }
        
        return new File(DIREKTORI_OUTPUT_QR, namaFile);
    }

    // Membuat dan menyimpan QR untuk satu siswa yang dipilih.
    private void buatDanSimpanQrSatuSiswa(modelSiswa siswa) {
        BufferedImage gambarQr = null;
        File fileQr = null;
        
        try {
            // Step 1: Buat gambar QR
            gambarQr = buatGambarQrSiswa(siswa);
            if (gambarQr == null) {
                views.dialog.info.ModalGagal.showGagal(
                        this, "Gagal Membuat QR", "QR tidak dapat dibuat. Pastikan data siswa valid.");
                return;
            }

            // Step 2: Simpan ke file
            fileQr = simpanQrPermanen(siswa, gambarQr);
            
            if (fileQr == null) {
                views.dialog.info.ModalGagal.showGagal(
                        this, "Gagal Menyimpan QR", "File QR tidak dapat disimpan.");
                return;
            }
            
            // Step 3: Update UI
            fileQrYangTerakhirDisimpan = fileQr;
            gambarQrYangSedangDitampilkan = gambarQr;
            perbaruiPratinjauSiswa(siswa);
            lblKartuQR.setIcon(new ImageIcon(gambarQr));
            lblKartuQR.setText(null);

            // Step 4: Notifikasi sukses
            views.dialog.info.ModalInformasi.showMessage(
                    this,
                    "QR Berhasil Dibuat",
                    "QR siswa berhasil dibuat dan disimpan di:\n" + fileQr.getPath()
            );
            
        } catch (WriterException e) {
            views.dialog.info.ModalGagal.showGagal(
                    this, "Gagal Generate QR", 
                    "Gagal membuat QR Code:\n" + e.getMessage());
        } catch (IOException e) {
            views.dialog.info.ModalGagal.showGagal(
                    this, "Gagal Menyimpan File", 
                    "Gagal menyimpan file QR:\n" + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace(); // untuk debugging
            views.dialog.info.ModalGagal.showGagal(
                    this, "Error", 
                    "Terjadi kesalahan:\n" + e.getClass().getSimpleName() + "\n" + e.getMessage());
        }
    }

    // Membuat QR untuk seluruh siswa di kelas; setiap siswa tetap memakai token permanennya.
    private void buatDanSimpanQrSatuKelas() {
        int jumlahQrBerhasilDibuat = 0;
        int jumlahQrSudahAda = 0;

        try {
            for (modelSiswa siswaDalamKelas : daftarSiswa) {
                // Cek apakah QR sudah ada di file
                modelQrSiswa qrSiswa = new modelQrSiswa();
                qrSiswa.setIdSiswa(siswaDalamKelas.getIdSiswa());
                boolean qrSudahAda = qrSiswa.cariBerdasarkanIdSiswa();
                
                if (qrSudahAda && qrSiswa.getTokenQr() != null) {
                    File fileQrPermanen = new File(DIREKTORI_OUTPUT_QR, qrSiswa.getTokenQr() + ".png");
                    if (fileQrPermanen.isFile()) {
                        try {
                            BufferedImage gambarTest = ImageIO.read(fileQrPermanen);
                            if (gambarTest != null) {
                                jumlahQrSudahAda++;
                                continue; // Skip siswa ini, QR sudah valid
                            }
                        } catch (IOException e) {
                            // File rusak, akan dibuat ulang
                        }
                    }
                }
                
                BufferedImage gambarQr = buatGambarQrSiswa(siswaDalamKelas);
                if (gambarQr == null) {
                    return;
                }

                simpanQrPermanen(siswaDalamKelas, gambarQr);
                jumlahQrBerhasilDibuat++;
            }

            modelSiswa siswaPratinjau = ambilSiswaTerpilih();
            if (siswaPratinjau == null) {
                siswaPratinjau = daftarSiswa.get(0);
            }

            BufferedImage gambarQrPratinjau = buatGambarQrSiswa(siswaPratinjau);
            if (gambarQrPratinjau == null) {
                return;
            }

            fileQrYangTerakhirDisimpan = simpanQrPermanen(siswaPratinjau, gambarQrPratinjau);
            gambarQrYangSedangDitampilkan = gambarQrPratinjau;
            perbaruiPratinjauSiswa(siswaPratinjau);
            lblKartuQR.setIcon(new ImageIcon(gambarQrPratinjau));
            lblKartuQR.setText(null);

            String pesan = "";
            if (jumlahQrBerhasilDibuat > 0) {
                pesan += jumlahQrBerhasilDibuat + " QR baru dibuat.\n";
            }
            if (jumlahQrSudahAda > 0) {
                pesan += jumlahQrSudahAda + " QR sudah tersedia (tidak dibuat ulang).\n";
            }
            pesan += "\nSemua QR tersimpan di folder output/qr.";
            
            views.dialog.info.ModalInformasi.showMessage(
                    this,
                    "QR Kelas Berhasil Diproses",
                    pesan
            );
        } catch (WriterException | IOException e) {
            views.dialog.info.ModalGagal.showGagal(
                    this, "Gagal Membuat QR Kelas", e.getMessage());
        }
    }

    // Menghasilkan folder baru dengan nama kelas di dalam lokasi pilihan pengguna.
    private File buatFolderKelas(File folderInduk, modelKelas kelas) throws IOException {
        String namaFolderKelas = bersihkanNamaFile(kelas.getNamaKelas());
        File folderKelas = new File(folderInduk, namaFolderKelas);

        if (!folderKelas.exists() && !folderKelas.mkdirs()) {
            throw new IOException("Folder kelas tidak dapat dibuat: " + folderKelas.getPath());
        }
        if (!folderKelas.isDirectory()) {
            throw new IOException("Lokasi tujuan bukan folder: " + folderKelas.getPath());
        }

        return folderKelas;
    }

    // Mengisi kartu dengan data siswa, lalu menyimpan PNG sisi depan dan belakang.
    private boolean simpanKartuDepanDanBelakang(modelSiswa siswa, File folderTujuan)
            throws IOException, WriterException {
        BufferedImage gambarQr = buatGambarQrSiswa(siswa);
        if (gambarQr == null) {
            return false;
        }

        perbaruiPratinjauSiswa(siswa);
        gambarQrYangSedangDitampilkan = gambarQr;
        lblKartuQR.setIcon(new ImageIcon(gambarQr));
        lblKartuQR.setText(null);

        BufferedImage gambarKartuDepan = ambilGambarPanel(kartuDepan);
        BufferedImage gambarKartuBelakang = ambilGambarPanel(kartuBelakang);
        String namaSiswaFile = bersihkanNamaFile(siswa.getNamaLengkap());
        String waktuSimpan = new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date());

        simpanGambarPng(
                gambarKartuDepan,
                folderTujuan,
                namaSiswaFile + "_Depan_" + waktuSimpan + ".png"
        );
        simpanGambarPng(
                gambarKartuBelakang,
                folderTujuan,
                namaSiswaFile + "_Belakang_" + waktuSimpan + ".png"
        );
        return true;
    }

    // Menggambar sebuah panel ke PNG sesuai ukuran kartu cetak.
    private BufferedImage ambilGambarPanel(javax.swing.JPanel panelKartu) throws IOException {
        int lebarPanel = panelKartu.getWidth();
        int tinggiPanel = panelKartu.getHeight();

        if (lebarPanel <= 0 || tinggiPanel <= 0) {
            java.awt.Dimension ukuranPanel = panelKartu.getPreferredSize();
            lebarPanel = ukuranPanel.width;
            tinggiPanel = ukuranPanel.height;
        }
        if (lebarPanel <= 0 || tinggiPanel <= 0) {
            throw new IOException("Ukuran panel kartu tidak tersedia.");
        }

        BufferedImage gambarKartu = new BufferedImage(
                LEBAR_KARTU_PIXEL,
                TINGGI_KARTU_PIXEL,
                BufferedImage.TYPE_INT_RGB
        );
        Graphics2D konteksGambar = gambarKartu.createGraphics();

        try {
            konteksGambar.setColor(Color.WHITE);
            konteksGambar.fillRect(0, 0, LEBAR_KARTU_PIXEL, TINGGI_KARTU_PIXEL);
            konteksGambar.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BICUBIC
            );
            konteksGambar.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            double skalaLebar = (double) LEBAR_KARTU_PIXEL / lebarPanel;
            double skalaTinggi = (double) TINGGI_KARTU_PIXEL / tinggiPanel;
            double skala = Math.min(skalaLebar, skalaTinggi);
            int posisiX = (int) ((LEBAR_KARTU_PIXEL - lebarPanel * skala) / 2);
            int posisiY = (int) ((TINGGI_KARTU_PIXEL - tinggiPanel * skala) / 2);

            java.awt.Dimension ukuranLama = panelKartu.getSize();
            panelKartu.setSize(lebarPanel, tinggiPanel);
            konteksGambar.translate(posisiX, posisiY);
            konteksGambar.scale(skala, skala);
            panelKartu.printAll(konteksGambar);
            panelKartu.setSize(ukuranLama);
        } finally {
            konteksGambar.dispose();
        }

        return gambarKartu;
    }

    // Menulis PNG sementara dan menyalinnya ke folder tujuan dengan pola file referensi.
    private void simpanGambarPng(
            BufferedImage gambar, File folderTujuan, String namaFileTujuan) throws IOException {
        File fileSumberSementara = File.createTempFile("kartu-siswa-", ".png");

        try {
            boolean gambarBerhasilDitulis = ImageIO.write(gambar, "png", fileSumberSementara);
            if (!gambarBerhasilDitulis) {
                throw new IOException("Gambar tidak dapat ditulis sebagai PNG.");
            }

            if (!folderTujuan.exists() && !folderTujuan.mkdirs()) {
                throw new IOException("Folder tujuan tidak dapat dibuat: " + folderTujuan.getPath());
            }

            File fileTujuan = new File(folderTujuan, namaFileTujuan);
            Files.copy(fileSumberSementara.toPath(), fileTujuan.toPath());
        } finally {
            if (fileSumberSementara.exists()) {
                fileSumberSementara.delete();
            }
        }
    }

    // Mengembalikan true jika mode Per Kelas sedang dipilih.
    private boolean tglBerangkatModeKelas() {
        return tglPerKelas.isSelected();
    }

    // Mengganti karakter yang tidak aman untuk digunakan pada nama file atau folder.
    private String bersihkanNamaFile(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            return "Siswa";
        }
        return nama.trim().replaceAll("[\\\\/:*?\"<>|]", "_");
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        buttonGroup1 = new javax.swing.ButtonGroup();
        pnlHeader = new javax.swing.JPanel();
        lblHeader = new javax.swing.JLabel();
        lblHeader1 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        jPanel7 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel14 = new javax.swing.JPanel();
        tglPerKelas = new javax.swing.JToggleButton();
        tglPerSiswa = new javax.swing.JToggleButton();
        jPanel8 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        cKelas = new javax.swing.JComboBox<>();
        jPanel6 = new javax.swing.JPanel();
        btnGnerateQR = new javax.swing.JButton();
        jPanel10 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        cSiswa = new javax.swing.JComboBox<>();
        jPanel3 = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        jPanel9 = new javax.swing.JPanel();
        btnUnduhPNG = new javax.swing.JButton();
        jPanel11 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jPanel12 = new javax.swing.JPanel();
        jPanel13 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        kartuDepan = new javax.swing.JPanel();
        jPanel17 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jPanel18 = new javax.swing.JPanel();
        jPanel19 = new javax.swing.JPanel();
        lblKartuNamaSiswa = new javax.swing.JLabel();
        jPanel20 = new javax.swing.JPanel();
        jPanel21 = new javax.swing.JPanel();
        jLabel15 = new javax.swing.JLabel();
        lblKartuKelas = new javax.swing.JLabel();
        jPanel22 = new javax.swing.JPanel();
        jLabel13 = new javax.swing.JLabel();
        lblKartuNisSiswa = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jPanel23 = new javax.swing.JPanel();
        jLabel11 = new javax.swing.JLabel();
        kartuBelakang = new javax.swing.JPanel();
        jPanel26 = new javax.swing.JPanel();
        jPanel27 = new javax.swing.JPanel();
        jLabel12 = new javax.swing.JLabel();
        jPanel15 = new javax.swing.JPanel();
        jLabel17 = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();
        jPanel25 = new javax.swing.JPanel();
        lblKartuQR = new javax.swing.JLabel();

        setLayout(new java.awt.BorderLayout());

        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 16, 0));
        pnlHeader.setMinimumSize(new java.awt.Dimension(958, 69));
        pnlHeader.setOpaque(false);

        lblHeader.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 20)); // NOI18N
        lblHeader.setForeground(new java.awt.Color(22, 32, 27));
        lblHeader.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHeader.setText("Generate QR Siswa");
        lblHeader.setMaximumSize(new java.awt.Dimension(627, 25));
        lblHeader.setMinimumSize(new java.awt.Dimension(627, 25));
        lblHeader.setPreferredSize(new java.awt.Dimension(627, 25));

        lblHeader1.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        lblHeader1.setForeground(new java.awt.Color(102, 112, 107));
        lblHeader1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHeader1.setText("Cetak kartu QR sebagai identitas absensi setiap siswa");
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
                    .addComponent(lblHeader1, javax.swing.GroupLayout.PREFERRED_SIZE, 379, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblHeader, javax.swing.GroupLayout.PREFERRED_SIZE, 288, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(592, Short.MAX_VALUE))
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

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setOpaque(false);
        jPanel1.setLayout(new java.awt.BorderLayout(16, 16));

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 16, 24));
        jPanel2.setPreferredSize(new java.awt.Dimension(958, 96));
        jPanel2.setLayout(new java.awt.BorderLayout(16, 16));

        jPanel4.setOpaque(false);
        jPanel4.setPreferredSize(new java.awt.Dimension(384, 64));
        jPanel4.setLayout(new java.awt.BorderLayout(16, 16));

        jPanel7.setOpaque(false);
        jPanel7.setPreferredSize(new java.awt.Dimension(224, 64));
        jPanel7.setLayout(new java.awt.BorderLayout(8, 8));

        jLabel1.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 12)); // NOI18N
        jLabel1.setText("Mode generate");
        jPanel7.add(jLabel1, java.awt.BorderLayout.PAGE_START);

        jPanel14.setBackground(new java.awt.Color(241, 245, 249));
        jPanel14.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 4, 4, 4));
        jPanel14.setPreferredSize(new java.awt.Dimension(394, 71));
        jPanel14.setLayout(new java.awt.GridLayout(1, 2, 4, 4));

        tglPerKelas.setBackground(new java.awt.Color(241, 245, 249));
        buttonGroup1.add(tglPerKelas);
        tglPerKelas.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tglPerKelas.setText("Per Kelas");
        tglPerKelas.setFocusPainted(false);
        tglPerKelas.setMargin(new java.awt.Insets(0, 0, 0, 0));
        tglPerKelas.addActionListener(this::tglPerKelasActionPerformed);
        jPanel14.add(tglPerKelas);

        tglPerSiswa.setBackground(new java.awt.Color(241, 245, 249));
        buttonGroup1.add(tglPerSiswa);
        tglPerSiswa.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tglPerSiswa.setText("Per Siswa");
        tglPerSiswa.setFocusPainted(false);
        tglPerSiswa.setMargin(new java.awt.Insets(0, 0, 0, 0));
        tglPerSiswa.addActionListener(this::tglPerSiswaActionPerformed);
        jPanel14.add(tglPerSiswa);

        jPanel7.add(jPanel14, java.awt.BorderLayout.CENTER);

        jPanel4.add(jPanel7, java.awt.BorderLayout.LINE_START);

        jPanel8.setOpaque(false);
        jPanel8.setLayout(new java.awt.BorderLayout(8, 8));

        jLabel2.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 12)); // NOI18N
        jLabel2.setText("Kelas");
        jPanel8.add(jLabel2, java.awt.BorderLayout.PAGE_START);

        cKelas.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cKelas.addActionListener(this::cKelasActionPerformed);
        jPanel8.add(cKelas, java.awt.BorderLayout.CENTER);

        jPanel4.add(jPanel8, java.awt.BorderLayout.CENTER);

        jPanel2.add(jPanel4, java.awt.BorderLayout.LINE_START);

        jPanel6.setOpaque(false);
        jPanel6.setPreferredSize(new java.awt.Dimension(200, 64));
        jPanel6.setLayout(new java.awt.BorderLayout());

        btnGnerateQR.setBackground(new java.awt.Color(20, 77, 50));
        btnGnerateQR.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnGnerateQR.setForeground(new java.awt.Color(255, 255, 255));
        btnGnerateQR.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/ImgTony_IconQr.png"))); // NOI18N
        btnGnerateQR.setText("Generate");
        btnGnerateQR.setIconTextGap(8);
        btnGnerateQR.setMargin(new java.awt.Insets(0, 8, 0, 8));
        btnGnerateQR.setMaximumSize(new java.awt.Dimension(130, 40));
        btnGnerateQR.setMinimumSize(new java.awt.Dimension(130, 40));
        btnGnerateQR.setPreferredSize(new java.awt.Dimension(147, 40));
        btnGnerateQR.addActionListener(this::btnGnerateQRActionPerformed);
        jPanel6.add(btnGnerateQR, java.awt.BorderLayout.PAGE_END);

        jPanel2.add(jPanel6, java.awt.BorderLayout.LINE_END);

        jPanel10.setOpaque(false);
        jPanel10.setLayout(new java.awt.BorderLayout(8, 8));

        jLabel3.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 12)); // NOI18N
        jLabel3.setText("Siswa");
        jPanel10.add(jLabel3, java.awt.BorderLayout.PAGE_START);

        cSiswa.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cSiswa.addActionListener(this::cSiswaActionPerformed);
        jPanel10.add(cSiswa, java.awt.BorderLayout.CENTER);

        jPanel2.add(jPanel10, java.awt.BorderLayout.CENTER);

        jPanel1.add(jPanel2, java.awt.BorderLayout.PAGE_START);

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 16, 24));
        jPanel3.setLayout(new java.awt.BorderLayout());

        jPanel5.setOpaque(false);
        jPanel5.setPreferredSize(new java.awt.Dimension(923, 40));
        jPanel5.setLayout(new java.awt.BorderLayout());

        jPanel9.setOpaque(false);
        jPanel9.setPreferredSize(new java.awt.Dimension(150, 40));
        jPanel9.setLayout(new java.awt.GridLayout(1, 2, 16, 16));

        btnUnduhPNG.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnUnduhPNG.setText("Unduh PNG");
        btnUnduhPNG.addActionListener(this::btnUnduhPNGActionPerformed);
        jPanel9.add(btnUnduhPNG);

        jPanel5.add(jPanel9, java.awt.BorderLayout.LINE_END);

        jPanel11.setOpaque(false);
        jPanel11.setLayout(new java.awt.BorderLayout());

        jLabel4.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 18)); // NOI18N
        jLabel4.setText("Pratinjau kartu");
        jLabel4.setPreferredSize(new java.awt.Dimension(37, 24));
        jPanel11.add(jLabel4, java.awt.BorderLayout.PAGE_START);

        jLabel5.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(102, 112, 107));
        jLabel5.setText("Contoh 1 kartu dari 32 kartu Kelas 7A, dicetak 2 sisi.");
        jPanel11.add(jLabel5, java.awt.BorderLayout.CENTER);

        jPanel5.add(jPanel11, java.awt.BorderLayout.CENTER);

        jPanel3.add(jPanel5, java.awt.BorderLayout.PAGE_START);

        jPanel12.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 0, 8, 0));
        jPanel12.setOpaque(false);
        jPanel12.setLayout(new java.awt.GridLayout(1, 2, 24, 24));

        jPanel13.setOpaque(false);
        jPanel13.setLayout(new java.awt.BorderLayout(8, 8));

        jLabel6.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 12)); // NOI18N
        jLabel6.setText("DEPAN");
        jPanel13.add(jLabel6, java.awt.BorderLayout.PAGE_START);

        kartuDepan.setBackground(new java.awt.Color(255, 255, 255));
        kartuDepan.setLayout(new java.awt.BorderLayout());

        jPanel17.setBackground(new java.awt.Color(15, 61, 46));
        jPanel17.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 24, 8, 24));
        jPanel17.setPreferredSize(new java.awt.Dimension(449, 64));
        jPanel17.setLayout(new java.awt.GridLayout(2, 0));

        jLabel7.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setText("MTs Darul Ulum Kepel");
        jPanel17.add(jLabel7);

        jLabel8.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 12)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(255, 255, 255));
        jLabel8.setText("KARTU IDENTITAS SISWA");
        jPanel17.add(jLabel8);

        kartuDepan.add(jPanel17, java.awt.BorderLayout.PAGE_START);

        jPanel18.setBackground(new java.awt.Color(15, 61, 46));
        jPanel18.setPreferredSize(new java.awt.Dimension(449, 16));

        javax.swing.GroupLayout jPanel18Layout = new javax.swing.GroupLayout(jPanel18);
        jPanel18.setLayout(jPanel18Layout);
        jPanel18Layout.setHorizontalGroup(
            jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 449, Short.MAX_VALUE)
        );
        jPanel18Layout.setVerticalGroup(
            jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 16, Short.MAX_VALUE)
        );

        kartuDepan.add(jPanel18, java.awt.BorderLayout.PAGE_END);

        jPanel19.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 16, 24));
        jPanel19.setOpaque(false);
        jPanel19.setLayout(new java.awt.GridLayout(3, 0, 16, 16));

        lblKartuNamaSiswa.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        lblKartuNamaSiswa.setText("Nama Siswa");
        jPanel19.add(lblKartuNamaSiswa);

        jPanel20.setOpaque(false);
        jPanel20.setLayout(new java.awt.BorderLayout());

        jPanel21.setOpaque(false);
        jPanel21.setPreferredSize(new java.awt.Dimension(64, 48));
        jPanel21.setLayout(new java.awt.GridLayout(2, 0));

        jLabel15.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 12)); // NOI18N
        jLabel15.setForeground(new java.awt.Color(102, 112, 107));
        jLabel15.setText("KELAS");
        jPanel21.add(jLabel15);

        lblKartuKelas.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        lblKartuKelas.setText("7A");
        jPanel21.add(lblKartuKelas);

        jPanel20.add(jPanel21, java.awt.BorderLayout.LINE_END);

        jPanel22.setOpaque(false);
        jPanel22.setLayout(new java.awt.GridLayout(2, 0));

        jLabel13.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 12)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(102, 112, 107));
        jLabel13.setText("NIS");
        jPanel22.add(jLabel13);

        lblKartuNisSiswa.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        lblKartuNisSiswa.setText("NIS Siswa");
        jPanel22.add(lblKartuNisSiswa);

        jPanel20.add(jPanel22, java.awt.BorderLayout.CENTER);

        jPanel19.add(jPanel20);

        jLabel10.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(102, 112, 107));
        jLabel10.setText("Identitas absensi siswa");
        jPanel19.add(jLabel10);

        kartuDepan.add(jPanel19, java.awt.BorderLayout.CENTER);

        jPanel13.add(kartuDepan, java.awt.BorderLayout.CENTER);

        jPanel12.add(jPanel13);

        jPanel23.setOpaque(false);
        jPanel23.setLayout(new java.awt.BorderLayout(8, 8));

        jLabel11.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 12)); // NOI18N
        jLabel11.setText("BELAKANG");
        jPanel23.add(jLabel11, java.awt.BorderLayout.PAGE_START);

        kartuBelakang.setBackground(new java.awt.Color(255, 255, 255));
        kartuBelakang.setLayout(new java.awt.BorderLayout());

        jPanel26.setBackground(new java.awt.Color(15, 61, 46));
        jPanel26.setPreferredSize(new java.awt.Dimension(449, 16));

        javax.swing.GroupLayout jPanel26Layout = new javax.swing.GroupLayout(jPanel26);
        jPanel26.setLayout(jPanel26Layout);
        jPanel26Layout.setHorizontalGroup(
            jPanel26Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 449, Short.MAX_VALUE)
        );
        jPanel26Layout.setVerticalGroup(
            jPanel26Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 16, Short.MAX_VALUE)
        );

        kartuBelakang.add(jPanel26, java.awt.BorderLayout.PAGE_START);

        jPanel27.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 16, 24));
        jPanel27.setOpaque(false);
        jPanel27.setLayout(new java.awt.BorderLayout());

        jLabel12.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        jLabel12.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel12.setText("QR ABSENSI SISWA");
        jLabel12.setPreferredSize(new java.awt.Dimension(43, 24));
        jPanel27.add(jLabel12, java.awt.BorderLayout.PAGE_START);

        jPanel15.setOpaque(false);
        jPanel15.setPreferredSize(new java.awt.Dimension(399, 40));
        jPanel15.setLayout(new java.awt.BorderLayout());

        jLabel17.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel17.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel17.setText("NIS Siswa");
        jLabel17.setPreferredSize(new java.awt.Dimension(43, 24));
        jPanel15.add(jLabel17, java.awt.BorderLayout.PAGE_START);

        jLabel18.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        jLabel18.setForeground(new java.awt.Color(102, 112, 107));
        jLabel18.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel18.setText("Pindai QR saat absensi");
        jPanel15.add(jLabel18, java.awt.BorderLayout.PAGE_END);

        jPanel27.add(jPanel15, java.awt.BorderLayout.PAGE_END);

        jPanel25.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 0, 16, 0));
        jPanel25.setOpaque(false);
        jPanel25.setLayout(new java.awt.CardLayout());

        lblKartuQR.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblKartuQR.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/QrGlyph.png"))); // NOI18N
        jPanel25.add(lblKartuQR, "card2");

        jPanel27.add(jPanel25, java.awt.BorderLayout.CENTER);

        kartuBelakang.add(jPanel27, java.awt.BorderLayout.CENTER);

        jPanel23.add(kartuBelakang, java.awt.BorderLayout.CENTER);

        jPanel12.add(jPanel23);

        jPanel3.add(jPanel12, java.awt.BorderLayout.CENTER);

        jPanel1.add(jPanel3, java.awt.BorderLayout.CENTER);

        add(jPanel1, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void btnGnerateQRActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGnerateQRActionPerformed
        // TODO add your handling code here:
        if (cKelas.getSelectedIndex() <= 0) {
            views.dialog.info.ModalWarning.showWarning(
                    this, "Kelas Belum Dipilih", "Pilih kelas terlebih dahulu.");
            return;
        }

        if (tglPerSiswa.isSelected()) {
            modelSiswa siswaTerpilih = ambilSiswaTerpilih();
            if (siswaTerpilih == null) {
                views.dialog.info.ModalWarning.showWarning(
                        this,
                        "Siswa Belum Dipilih",
                        "Pilih siswa yang akan dibuatkan QR."
                );
                return;
            }
            buatDanSimpanQrSatuSiswa(siswaTerpilih);
            return;
        }

        if (daftarSiswa.isEmpty()) {
            views.dialog.info.ModalWarning.showWarning(
                    this, "Tidak Ada Siswa", "Kelas yang dipilih belum memiliki siswa aktif.");
            return;
        }

        buatDanSimpanQrSatuKelas();
    }//GEN-LAST:event_btnGnerateQRActionPerformed

    private void tglPerKelasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tglPerKelasActionPerformed
        // TODO add your handling code here:
        aturModePerKelas();
    }//GEN-LAST:event_tglPerKelasActionPerformed

    private void tglPerSiswaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tglPerSiswaActionPerformed
        // TODO add your handling code here:
        aturModePerSiswa();
    }//GEN-LAST:event_tglPerSiswaActionPerformed

    private void cKelasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cKelasActionPerformed
        // TODO add your handling code here:
        if (!sedangMemuatPilihan) {
            muatDaftarSiswaBerdasarkanKelas();
        }
    }//GEN-LAST:event_cKelasActionPerformed

    private void cSiswaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cSiswaActionPerformed
        // TODO add your handling code here:
        if (sedangMemuatPilihan) {
            return;
        }

        modelSiswa siswaTerpilih = ambilSiswaTerpilih();
        perbaruiPratinjauSiswa(siswaTerpilih);
        // QR tidak langsung dibuat, hanya menampilkan data siswa
        // User harus klik tombol Generate untuk membuat QR
    }//GEN-LAST:event_cSiswaActionPerformed

    private void btnUnduhPNGActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUnduhPNGActionPerformed
        // TODO add your handling code here:
        if (cKelas.getSelectedIndex() <= 0) {
            views.dialog.info.ModalWarning.showWarning(
                    this, "Kelas Belum Dipilih", "Pilih kelas terlebih dahulu.");
            return;
        }

        modelSiswa siswaTerpilih = ambilSiswaTerpilih();
        if (tglPerSiswa.isSelected() && siswaTerpilih == null) {
            views.dialog.info.ModalWarning.showWarning(
                    this, "Siswa Belum Dipilih", "Pilih siswa yang akan diunduh kartunya.");
            return;
        }

        if (tglBerangkatModeKelas() && daftarSiswa.isEmpty()) {
            views.dialog.info.ModalWarning.showWarning(
                    this, "Tidak Ada Siswa", "Kelas yang dipilih belum memiliki siswa aktif.");
            return;
        }

        // Buka pemilih folder agar pengguna dapat menentukan lokasi penyimpanan.
        JFileChooser pemilihFolder = new JFileChooser();
        pemilihFolder.setDialogTitle("Pilih Lokasi Penyimpanan Kartu");
        pemilihFolder.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        pemilihFolder.setAcceptAllFileFilterUsed(false);
        if (pemilihFolder.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File folderIndukTujuan = pemilihFolder.getSelectedFile();
        File folderTujuan = folderIndukTujuan;

        try {
            if (tglBerangkatModeKelas()) {
                int indeksKelasTerpilih = cKelas.getSelectedIndex() - 1;
                modelKelas kelasTerpilih = daftarKelas.get(indeksKelasTerpilih);
                folderTujuan = buatFolderKelas(folderIndukTujuan, kelasTerpilih);
            }

            int jumlahSiswaBerhasilDisimpan = 0;
            if (tglBerangkatModeKelas()) {
                for (modelSiswa siswaDalamKelas : daftarSiswa) {
                    boolean kartuBerhasilDisimpan
                            = simpanKartuDepanDanBelakang(siswaDalamKelas, folderTujuan);
                    if (!kartuBerhasilDisimpan) {
                        return;
                    }
                    jumlahSiswaBerhasilDisimpan++;
                }
            } else {
                boolean kartuBerhasilDisimpan
                        = simpanKartuDepanDanBelakang(siswaTerpilih, folderTujuan);
                if (!kartuBerhasilDisimpan) {
                    return;
                }
                jumlahSiswaBerhasilDisimpan = 1;
            }

            views.dialog.info.ModalInformasi.showMessage(
                    this,
                    "Unduhan Kartu Berhasil",
                    "Kartu depan dan belakang untuk " + jumlahSiswaBerhasilDisimpan
                    + " siswa disimpan di:\n" + folderTujuan.getPath()
            );
        } catch (IOException | WriterException e) {
            views.dialog.info.ModalGagal.showGagal(
                    this, "Gagal Menyimpan Kartu", e.getMessage());
        }
    }//GEN-LAST:event_btnUnduhPNGActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnGnerateQR;
    private javax.swing.JButton btnUnduhPNG;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.JComboBox<String> cKelas;
    private javax.swing.JComboBox<String> cSiswa;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel13;
    private javax.swing.JPanel jPanel14;
    private javax.swing.JPanel jPanel15;
    private javax.swing.JPanel jPanel17;
    private javax.swing.JPanel jPanel18;
    private javax.swing.JPanel jPanel19;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel20;
    private javax.swing.JPanel jPanel21;
    private javax.swing.JPanel jPanel22;
    private javax.swing.JPanel jPanel23;
    private javax.swing.JPanel jPanel25;
    private javax.swing.JPanel jPanel26;
    private javax.swing.JPanel jPanel27;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JPanel kartuBelakang;
    private javax.swing.JPanel kartuDepan;
    private javax.swing.JLabel lblHeader;
    private javax.swing.JLabel lblHeader1;
    private javax.swing.JLabel lblKartuKelas;
    private javax.swing.JLabel lblKartuNamaSiswa;
    private javax.swing.JLabel lblKartuNisSiswa;
    private javax.swing.JLabel lblKartuQR;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JToggleButton tglPerKelas;
    private javax.swing.JToggleButton tglPerSiswa;
    // End of variables declaration//GEN-END:variables
}
