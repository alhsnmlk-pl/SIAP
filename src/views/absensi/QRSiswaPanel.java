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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.imageio.IIOImage;
import javax.imageio.ImageTypeSpecifier;
import javax.imageio.ImageWriter;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.metadata.IIOMetadataNode;
import javax.imageio.stream.ImageOutputStream;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.SwingWorker;
import models.modelKelas;
import models.modelQrSiswa;
import models.modelSiswa;
import views.util.UiStyles;
import views.util.PanelRefreshable;


/**
 *
 * @author Al
 */
public class QRSiswaPanel extends javax.swing.JPanel implements PanelRefreshable {
    
    // ukuran qr code dalam pixel untuk ditampilkan di kartu
    private static final int UKURAN_QR_PRATINJAU_PIXEL = 136;
    private static final int UKURAN_QR_CETAK_PIXEL = 420;
    // ukuran kartu cetak dalam pixel (85.6 x 53.98 mm pada 300 dpi)
    private static final int LEBAR_KARTU_PIXEL = 1011; // lebar kartu standar id card dalam pixel
    private static final int TINGGI_KARTU_PIXEL = 638; // tinggi kartu standar id card dalam pixel
    private static final int JARAK_KARTU_PIXEL = 24;
    private static final int RESOLUSI_CETAK_DPI = 300;
    // direktori output untuk menyimpan qr code permanen setiap siswa
    private static final File DIREKTORI_OUTPUT_QR = new File("output", "qr"); // folder penyimpanan qr permanen
    // flag untuk mencegah event handler dipanggil saat loading data
    private boolean sedangMemuatPilihan; // flag mencegah event saat memuat data combo box
    // list untuk menyimpan objek model kelas dan siswa dari database
    private final List<modelKelas> daftarKelas = new ArrayList<>(); // list cache data kelas
    private final List<modelSiswa> daftarSiswa = new ArrayList<>(); // list cache data siswa
    private SwingWorker<List<modelKelas>, Void> pemuatKelas;
    private SwingWorker<List<modelSiswa>, Void> pemuatSiswa;
    private boolean kelasTertunda;
    private boolean siswaTertunda;

    /**
     * Creates new form FormDataQR
     */
    public QRSiswaPanel() {
        initComponents();
        UiStyles.setSvgIconPutih(btnGnerateQR, "IconQr.svg");
        UiStyles.setSvgIconBerwarna(lblKartuQR, "IconQr.svg", new java.awt.Color(13, 59, 38));
        UiStyles.setSvgIcon(btnUnduhPNG, "IconDownload.svg"); 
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
        //UiStyles.setRoundedPanel(kartuDepan,  0, 0, 0, 0, 16, "#ECEDEB", 2f); 
        //UiStyles.setRoundedPanel(kartuBelakang,  0, 0, 0, 0, 16, "#ECEDEB", 2f); 
        buttonGroup1.add(tglPerKelas); 
        buttonGroup1.add(tglPerSiswa); 
        tglPerKelas.setSelected(true);
        refreshData();
        aturModePerKelas(); // atur ui sesuai mode per kelas
    }

    @Override
    public void refreshData() {
        muatDaftarKelas();
    }
    
    // load semua data kelas dari database ke list dan tampilkan di combobox
    private void muatDaftarKelas() {
        if (pemuatKelas != null && !pemuatKelas.isDone()) {
            kelasTertunda = true;
            return;
        }
        kelasTertunda = false;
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
                    daftarKelas.clear();
                    daftarKelas.addAll(get());
                    sedangMemuatPilihan = true;
                    try {
                        cKelas.removeAllItems();
                        cKelas.addItem("Pilih Kelas");
                        for (modelKelas kelas : daftarKelas) {
                            cKelas.addItem(kelas.getNamaKelas());
                        }
                    } finally {
                        sedangMemuatPilihan = false;
                    }
                    muatDaftarSiswaBerdasarkanKelas();
                } catch (Exception ex) {
                    views.dialog.info.ModalGagal.showGagal(QRSiswaPanel.this,
                            "Gagal", "Data kelas gagal dimuat.");
                }
                if (kelasTertunda) {
                    muatDaftarKelas();
                }
            }
        };
        pemuatKelas = worker;
        views.util.PanelStartupTracker.lacak(worker);
        worker.execute();
    }

    // load data siswa aktif berdasarkan kelas yang dipilih dari combobox
    private void muatDaftarSiswaBerdasarkanKelas() {
        if (pemuatSiswa != null && !pemuatSiswa.isDone()) {
            siswaTertunda = true;
            return;
        }
        siswaTertunda = false;
        int indeksPilihan = cKelas.getSelectedIndex();
        if (indeksPilihan <= 0 || indeksPilihan > daftarKelas.size()) {
            sedangMemuatPilihan = true;
            try {
                daftarSiswa.clear();
                cSiswa.removeAllItems();
                cSiswa.addItem("Pilih Siswa");
            } finally {
                sedangMemuatPilihan = false;
            }
            perbaruiPratinjauSiswa(null);
            return;
        }
        String idKelas = daftarKelas.get(indeksPilihan - 1).getIdKelas();
        SwingWorker<List<modelSiswa>, Void> worker = new SwingWorker<List<modelSiswa>, Void>() {
            @Override
            protected List<modelSiswa> doInBackground() {
                return new modelSiswa().tampilBerdasarkanKelas(idKelas);
            }

            @Override
            protected void done() {
                if (this != pemuatSiswa) {
                    return;
                }
                try {
                    sedangMemuatPilihan = true;
                    try {
                        daftarSiswa.clear();
                        daftarSiswa.addAll(get());
                        cSiswa.removeAllItems();
                        cSiswa.addItem("Pilih Siswa");
                        for (modelSiswa siswa : daftarSiswa) {
                            cSiswa.addItem(siswa.getNamaLengkap() + " (" + siswa.getNis() + ")");
                        }
                    } finally {
                        sedangMemuatPilihan = false;
                    }
                    perbaruiPratinjauSiswa(null);
                } catch (Exception ex) {
                    views.dialog.info.ModalGagal.showGagal(QRSiswaPanel.this,
                            "Gagal", "Data siswa gagal dimuat.");
                }
                if (siswaTertunda) {
                    muatDaftarSiswaBerdasarkanKelas();
                }
            }
        };
        pemuatSiswa = worker;
        views.util.PanelStartupTracker.lacak(worker);
        worker.execute();
    }

    // atur tampilan untuk mode per kelas: generate qr untuk seluruh siswa di kelas
    private void aturModePerKelas() {
        if (!tglPerKelas.isSelected()) { // cek apakah toggle per kelas aktif
            return; // keluar jika tidak aktif
        }
        // aktifkan combobox siswa untuk pilih siswa yang akan ditampilkan pratinjau
        cSiswa.setEnabled(true); // enable combo box siswa
        jLabel3.setText("Siswa Untuk Pratinjau"); // ubah label menjadi untuk pratinjau
        perbaruiPratinjauSiswa(ambilSiswaTerpilih()); // update pratinjau dengan siswa yang dipilih
    }

    // atur tampilan untuk mode per siswa: generate qr hanya untuk satu siswa
    private void aturModePerSiswa() {
        if (!tglPerSiswa.isSelected()) { // cek apakah toggle per siswa aktif
            return; // keluar jika tidak aktif
        }
        // aktifkan combobox siswa untuk pilih siswa yang akan dicetak
        cSiswa.setEnabled(true); // enable combo box siswa
        jLabel3.setText("Pilih Siswa yang Akan Dicetak"); // ubah label untuk mode per siswa
        perbaruiPratinjauSiswa(ambilSiswaTerpilih()); // update pratinjau dengan siswa yang dipilih
    }

    // ambil objek siswa berdasarkan pilihan di combobox siswa
    private modelSiswa ambilSiswaTerpilih() {
        // cek apakah ada siswa yang dipilih
        int indeksPilihanComboSiswa = cSiswa.getSelectedIndex(); // ambil index siswa yang dipilih
        if (indeksPilihanComboSiswa <= 0) { // validasi apakah index valid
            return null; // return null jika tidak ada dipilih
        }
        // ambil siswa dari list berdasarkan index combobox
        int indeksDaftarSiswa = indeksPilihanComboSiswa - 1; // kurangi 1 karena index 0 adalah "-- pilih siswa --"
        if (indeksDaftarSiswa >= daftarSiswa.size()) { // pastikan index tidak melebihi ukuran list
            return null; // return null jika index tidak valid
        }
        return daftarSiswa.get(indeksDaftarSiswa); // return objek siswa dari list cache
    }

    // tampilkan identitas siswa pada kartu depan dan hapus qr pratinjau sebelumnya
    private void perbaruiPratinjauSiswa(modelSiswa siswa) {
        lblKartuQR.setIcon(null); // hapus icon qr dari label
        if (siswa == null) { // cek apakah siswa ada
            lblKartuNamaSiswa.setText("Nama Siswa"); // set default text untuk nama
            lblKartuKelas.setText("-"); // set default text untuk kelas
            lblKartuNisSiswa.setText("-"); // set default text untuk nis pada kartu depan
            jLabel17.setText("-"); // set default text untuk nis pada kartu belakang
            return; // keluar jika siswa null
        }
        lblKartuNamaSiswa.setText(siswa.getNamaLengkap()); // tampilkan nama lengkap siswa
        String namaKelasSiswa = siswa.getNamaKelas(); // ambil nama kelas siswa
        if (namaKelasSiswa == null || namaKelasSiswa.trim().isEmpty()) { // validasi nama kelas
            namaKelasSiswa = "-"; // set default jika kelas kosong
        }
        lblKartuKelas.setText(namaKelasSiswa); // tampilkan nama kelas
        lblKartuNisSiswa.setText(siswa.getNis()); // tampilkan nis pada kartu depan
        jLabel17.setText(siswa.getNis()); // tampilkan nis pada kartu belakang
    }

    // Mengambil QR siswa dari database atau menyimpannya satu kali jika belum tersedia.
    private BufferedImage buatGambarQrSiswa(modelSiswa siswa) throws WriterException {
        modelQrSiswa qrSiswa = new modelQrSiswa(); // buat instance model qr siswa
        qrSiswa.setIdSiswa(siswa.getIdSiswa()); // set id siswa untuk query
        boolean qrSudahTersimpan = qrSiswa.cariBerdasarkanIdSiswa(); // cek apakah qr sudah ada di database
        if (!qrSudahTersimpan) { // jika qr belum ada
            boolean qrBerhasilDitambahkan = qrSiswa.tambah(); // insert qr baru ke database
            if (!qrBerhasilDitambahkan) { // validasi insert berhasil
                throw new WriterException("Gagal menyimpan token QR ke database"); // throw exception jika gagal
            }
            // setelah tambah, ambil lagi untuk dapat token yang baru dibuat
            qrSiswa.cariBerdasarkanIdSiswa(); // query ulang untuk dapat token yang di generate database
        }
        // pastikan token QR tidak null
        if (qrSiswa.getTokenQr() == null || qrSiswa.getTokenQr().trim().isEmpty()) { // validasi token qr
            throw new WriterException("Token QR tidak valid"); // throw exception jika token kosong
        }
        // cek apakah file QR sudah ada
        File folderQr = new File("output", "qr"); // referensi folder qr
        File fileQrPermanen = new File(folderQr, qrSiswa.getTokenQr() + ".png"); // path file qr dengan nama token
        if (fileQrPermanen.isFile()) { // cek apakah file sudah ada
            try {
                BufferedImage gambarQrTersimpan = ImageIO.read(fileQrPermanen); // baca file qr yang sudah ada
                if (gambarQrTersimpan != null
                        && gambarQrTersimpan.getWidth() >= UKURAN_QR_CETAK_PIXEL
                        && gambarQrTersimpan.getHeight() >= UKURAN_QR_CETAK_PIXEL) { // validasi gambar beresolusi cetak
                    return gambarQrTersimpan; // return gambar yang sudah ada
                }
            } catch (IOException e) {
                // Jika gambar lama rusak, gambar dibuat ulang dengan token database yang sama.
            }
        }
        // buat QR code baru
        Map<EncodeHintType, Object> pengaturanQr = new HashMap<>(); // map untuk konfigurasi qr
        pengaturanQr.put(EncodeHintType.MARGIN, 1); // set margin qr menjadi 1
        BitMatrix matriksQr = new MultiFormatWriter().encode( // encode token menjadi matrix qr
                qrSiswa.getTokenQr(), // data yang akan di encode
                BarcodeFormat.QR_CODE, // format barcode qr code
                UKURAN_QR_CETAK_PIXEL, // lebar qr untuk cetak
                UKURAN_QR_CETAK_PIXEL, // tinggi qr untuk cetak
                pengaturanQr // konfigurasi tambahan
        );
        return MatrixToImageWriter.toBufferedImage(matriksQr); // convert matrix ke buffered image
    }

    private ImageIcon buatIkonQr(BufferedImage gambarQr) {
        return new ImageIcon(gambarQr) {
            @Override
            public int getIconWidth() {
                return UKURAN_QR_PRATINJAU_PIXEL;
            }

            @Override
            public int getIconHeight() {
                return UKURAN_QR_PRATINJAU_PIXEL;
            }

            @Override
            public void paintIcon(java.awt.Component komponen, java.awt.Graphics grafik, int x, int y) {
                Graphics2D konteks = (Graphics2D) grafik.create();
                konteks.setRenderingHint(
                        RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
                konteks.drawImage(gambarQr, x, y,
                        UKURAN_QR_PRATINJAU_PIXEL, UKURAN_QR_PRATINJAU_PIXEL, null);
                konteks.dispose();
            }
        };
    }

    // Menyimpan file QR permanen di output/qr tanpa menimpa file yang sudah ada.
    private File simpanQrPermanen(modelSiswa siswa, BufferedImage gambarQr)
            throws IOException {
        if (!DIREKTORI_OUTPUT_QR.exists() && !DIREKTORI_OUTPUT_QR.mkdirs()) { // cek folder exists, buat jika belum
            throw new IOException("Folder output/qr tidak dapat dibuat."); // throw jika gagal buat folder
        }
        if (!DIREKTORI_OUTPUT_QR.isDirectory()) { // validasi path adalah directory
            throw new IOException("Lokasi output/qr bukan folder."); // throw jika bukan folder
        }
        // ambil token QR dari database
        modelQrSiswa qrSiswa = new modelQrSiswa(); // buat instance model qr siswa
        qrSiswa.setIdSiswa(siswa.getIdSiswa()); // set id siswa untuk query
        boolean tokenDitemukan = qrSiswa.cariBerdasarkanIdSiswa(); // query token dari database
        if (!tokenDitemukan || qrSiswa.getTokenQr() == null) { // validasi token ditemukan
            throw new IOException("Token QR tidak ditemukan untuk siswa: " + siswa.getNamaLengkap()); // throw jika token tidak ada
        }
        // nama file menggunakan token QR
        File fileQr = new File(DIREKTORI_OUTPUT_QR, qrSiswa.getTokenQr() + ".png"); // path file qr dengan nama token
        // cek apakah file sudah valid
        boolean fileQrSudahValid = false; // flag untuk cek file valid
        if (fileQr.isFile()) { // cek apakah file sudah ada
            try {
                BufferedImage gambarQrTersimpan = ImageIO.read(fileQr); // baca file qr yang sudah ada
                fileQrSudahValid = gambarQrTersimpan != null
                        && gambarQrTersimpan.getWidth() >= UKURAN_QR_CETAK_PIXEL
                        && gambarQrTersimpan.getHeight() >= UKURAN_QR_CETAK_PIXEL; // set flag jika gambar memenuhi resolusi cetak
            } catch (IOException e) {
                // File QR yang rusak akan diganti dengan gambar dari token database yang sama.
            }
        }
        if (!fileQrSudahValid) { // jika file belum ada atau rusak
            boolean fileBerhasilDitulis = ImageIO.write(gambarQr, "png", fileQr); // tulis gambar qr ke file
            if (!fileBerhasilDitulis) { // validasi write berhasil
                throw new IOException("File QR tidak berhasil disimpan."); // throw jika gagal tulis
            }
        }
        return fileQr; // return file qr yang sudah disimpan
    }

    // Membuat dan menyimpan QR untuk satu siswa yang dipilih.
    private void buatDanSimpanQrSatuSiswa(modelSiswa siswa) {
        BufferedImage gambarQr = null; // variabel untuk menyimpan gambar qr
        File fileQr = null; // variabel untuk menyimpan file qr
        boolean qrSudahAda = false; // flag untuk cek qr sudah ada
        try {
            // Step 1: Cek apakah QR sudah ada dan valid
            modelQrSiswa qrSiswa = new modelQrSiswa(); // buat instance model qr siswa
            qrSiswa.setIdSiswa(siswa.getIdSiswa()); // set id siswa untuk query
            boolean qrDitemukan = qrSiswa.cariBerdasarkanIdSiswa(); // query token dari database
            if (qrDitemukan && qrSiswa.getTokenQr() != null) { // cek token ditemukan dan tidak null
                File fileQrPermanen = new File(DIREKTORI_OUTPUT_QR, qrSiswa.getTokenQr() + ".png"); // path file qr dengan nama token
                if (fileQrPermanen.isFile()) { // cek apakah file sudah ada
                    try {
                        BufferedImage gambarTest = ImageIO.read(fileQrPermanen); // baca file qr yang sudah ada
                        if (gambarTest != null
                                && gambarTest.getWidth() >= UKURAN_QR_CETAK_PIXEL
                                && gambarTest.getHeight() >= UKURAN_QR_CETAK_PIXEL) { // validasi gambar beresolusi cetak
                            qrSudahAda = true; // set flag qr sudah ada
                            fileQr = fileQrPermanen; // simpan reference file qr
                            gambarQr = gambarTest; // simpan gambar qr
                        }
                    } catch (IOException e) {
                        // File rusak, akan dibuat ulang
                    }
                }
            }
            // Step 2: Buat gambar QR baru jika belum ada
            if (!qrSudahAda) { // jika qr belum ada atau rusak
                gambarQr = buatGambarQrSiswa(siswa); // generate gambar qr baru
                if (gambarQr == null) { // validasi gambar berhasil dibuat
                    views.dialog.info.ModalGagal.showGagal(
                            this, "Gagal Membuat QR", "QR tidak dapat dibuat. Pastikan data siswa valid."); // tampilkan dialog gagal
                    return; // keluar dari method
                }
                // Step 3: Simpan ke file
                fileQr = simpanQrPermanen(siswa, gambarQr); // simpan gambar qr ke file
                if (fileQr == null) { // validasi file berhasil disimpan
                    views.dialog.info.ModalGagal.showGagal(
                            this, "Gagal Menyimpan QR", "File QR tidak dapat disimpan."); // tampilkan dialog gagal
                    return; // keluar dari method
                }
            }
            // Step 4: Notifikasi sukses
            if (qrSudahAda) { // jika qr sudah ada sebelumnya
                views.dialog.info.ModalInformasi.showMessage(
                        this,
                        "QR Sudah Tersedia",
                        "QR siswa sudah tersimpan sebelumnya di:\n" + fileQr.getPath() // tampilkan dialog info qr sudah ada
                );
            } else { // jika qr baru dibuat
                views.dialog.info.ModalInformasi.showMessage(
                        this,
                        "QR Berhasil Dibuat",
                        "QR siswa berhasil dibuat dan disimpan di:\n" + fileQr.getPath() // tampilkan dialog sukses
                );
            }
            // Step 5: Update UI - load gambar QR yang sudah disimpan untuk pratinjau
            perbaruiPratinjauSiswa(siswa); // update identitas siswa di kartu
            BufferedImage gambarQrDariFile = ImageIO.read(fileQr); // baca file qr untuk pratinjau
            if (gambarQrDariFile != null) { // validasi gambar berhasil dibaca
                lblKartuQR.setIcon(buatIkonQr(gambarQrDariFile)); // set icon qr pada label
                lblKartuQR.setText(null); // hapus text pada label
            }
        } catch (WriterException e) { // catch error saat generate qr
            views.dialog.info.ModalGagal.showGagal(
                    this, "Gagal Generate QR", 
                    "Gagal membuat QR Code:\n" + e.getMessage()); // tampilkan dialog gagal
        } catch (IOException e) { // catch error saat io operation
            views.dialog.info.ModalGagal.showGagal(
                    this, "Gagal Menyimpan File", 
                    "Gagal menyimpan file QR:\n" + e.getMessage()); // tampilkan dialog gagal
        } catch (Exception e) { // catch error umum lainnya
            e.printStackTrace(); // untuk debugging
            views.dialog.info.ModalGagal.showGagal(
                    this, "Error", 
                    "Terjadi kesalahan:\n" + e.getClass().getSimpleName() + "\n" + e.getMessage()); // tampilkan dialog error
        }
    }

    // Membuat QR untuk seluruh siswa di kelas; setiap siswa tetap memakai token permanennya.
    private void buatDanSimpanQrSatuKelas() {
        // Validasi: pastikan ada siswa
        if (daftarSiswa.isEmpty()) { // cek apakah list siswa kosong
            views.dialog.info.ModalWarning.showWarning(
                    this, "Tidak Ada Siswa", "Kelas yang dipilih belum memiliki siswa aktif."); // tampilkan warning
            return; // keluar dari method
        }
        int jumlahQrBerhasilDibuat = 0; // counter qr yang baru dibuat
        int jumlahQrSudahAda = 0; // counter qr yang sudah ada
        try {
            for (modelSiswa siswaDalamKelas : daftarSiswa) { // loop setiap siswa dalam kelas
                // Cek apakah QR sudah ada di file
                modelQrSiswa qrSiswa = new modelQrSiswa(); // buat instance model qr siswa
                qrSiswa.setIdSiswa(siswaDalamKelas.getIdSiswa()); // set id siswa untuk query
                boolean qrSudahAda = qrSiswa.cariBerdasarkanIdSiswa(); // query token dari database
                if (qrSudahAda && qrSiswa.getTokenQr() != null) { // cek token ditemukan dan tidak null
                    File fileQrPermanen = new File(DIREKTORI_OUTPUT_QR, qrSiswa.getTokenQr() + ".png"); // path file qr dengan nama token
                    if (fileQrPermanen.isFile()) { // cek apakah file sudah ada
                        try {
                            BufferedImage gambarTest = ImageIO.read(fileQrPermanen); // baca file qr yang sudah ada
                            if (gambarTest != null
                                    && gambarTest.getWidth() >= UKURAN_QR_CETAK_PIXEL
                                    && gambarTest.getHeight() >= UKURAN_QR_CETAK_PIXEL) { // validasi gambar beresolusi cetak
                                jumlahQrSudahAda++; // increment counter qr sudah ada
                                continue; // Skip siswa ini, QR sudah valid
                            }
                        } catch (IOException e) {
                            // File rusak, akan dibuat ulang
                        }
                    }
                }
                BufferedImage gambarQr = buatGambarQrSiswa(siswaDalamKelas); // generate gambar qr baru
                if (gambarQr == null) { // validasi gambar berhasil dibuat
                    return; // keluar jika gagal
                }
                simpanQrPermanen(siswaDalamKelas, gambarQr); // simpan gambar qr ke file
                jumlahQrBerhasilDibuat++; // increment counter qr baru dibuat
            }
            // Ambil siswa untuk pratinjau
            modelSiswa siswaPratinjau = ambilSiswaTerpilih(); // ambil siswa yang dipilih di combo box
            if (siswaPratinjau == null && !daftarSiswa.isEmpty()) { // jika tidak ada dipilih ambil siswa pertama
                siswaPratinjau = daftarSiswa.get(0); // ambil siswa pertama dari list
            }
            // Update UI dengan pratinjau
            if (siswaPratinjau != null) { // jika ada siswa untuk pratinjau
                BufferedImage gambarQrPratinjau = buatGambarQrSiswa(siswaPratinjau); // generate gambar qr untuk pratinjau
                if (gambarQrPratinjau != null) { // validasi gambar berhasil dibuat
                    simpanQrPermanen(siswaPratinjau, gambarQrPratinjau); // simpan qr pratinjau
                    perbaruiPratinjauSiswa(siswaPratinjau); // update identitas siswa di kartu
                    lblKartuQR.setIcon(buatIkonQr(gambarQrPratinjau)); // set icon qr pada label
                    lblKartuQR.setText(null); // hapus text pada label
                }
            }
            String pesan = ""; // variabel untuk menyusun pesan notifikasi
            if (jumlahQrBerhasilDibuat > 0) { // jika ada qr baru dibuat
                pesan += jumlahQrBerhasilDibuat + " QR baru dibuat.\n"; // tambahkan info qr baru
            }
            if (jumlahQrSudahAda > 0) { // jika ada qr yang sudah ada
                pesan += jumlahQrSudahAda + " QR sudah tersedia (tidak dibuat ulang).\n"; // tambahkan info qr sudah ada
            }
            pesan += "\nSemua QR tersimpan di folder output/qr."; // tambahkan info lokasi penyimpanan
            views.dialog.info.ModalInformasi.showMessage(
                    this,
                    "QR Kelas Berhasil Diproses",
                    pesan // tampilkan dialog sukses dengan detail
            );
        } catch (WriterException | IOException e) { // catch error saat generate atau io
            views.dialog.info.ModalGagal.showGagal(
                    this, "Gagal Membuat QR Kelas", e.getMessage()); // tampilkan dialog gagal
        }
    }

    // Menghasilkan folder baru dengan nama kelas di dalam lokasi pilihan pengguna.
    private File buatFolderKelas(File folderInduk, modelKelas kelas) throws IOException {
        String namaFolderKelas = bersihkanNamaFile(kelas.getNamaKelas()); // bersihkan nama kelas dari karakter ilegal
        File folderKelas = new File(folderInduk, namaFolderKelas); // buat path folder kelas
        if (!folderKelas.exists() && !folderKelas.mkdirs()) { // cek folder exists, buat jika belum
            throw new IOException("Folder kelas tidak dapat dibuat: " + folderKelas.getPath()); // throw jika gagal buat folder
        }
        if (!folderKelas.isDirectory()) { // validasi path adalah directory
            throw new IOException("Lokasi tujuan bukan folder: " + folderKelas.getPath()); // throw jika bukan folder
        }
        return folderKelas; // return folder kelas yang sudah dibuat
    }

    // mengisi kartu dengan data siswa lalu menyimpan png gabungan sisi depan dan belakang
    private boolean simpanKartuGabungan(modelSiswa siswa, File folderTujuan)
            throws IOException, WriterException {
        BufferedImage gambarQr = buatGambarQrSiswa(siswa); // generate gambar qr siswa
        if (gambarQr == null) { // validasi gambar berhasil dibuat
            return false; // return false jika gagal
        }
        perbaruiPratinjauSiswa(siswa); // update identitas siswa di kartu pratinjau
        lblKartuQR.setIcon(buatIkonQr(gambarQr)); // set icon qr pada label
        lblKartuQR.setText(null); // hapus text pada label
        BufferedImage gambarKartuDepan = ambilGambarPanel(kartuDepan); // capture panel kartu depan menjadi gambar
        BufferedImage gambarKartuBelakang = ambilGambarPanel(kartuBelakang); // capture panel kartu belakang menjadi gambar
        BufferedImage gambarKartuGabungan = new BufferedImage(
                LEBAR_KARTU_PIXEL,
                TINGGI_KARTU_PIXEL * 2 + JARAK_KARTU_PIXEL,
                BufferedImage.TYPE_INT_RGB);
        Graphics2D konteksGabungan = gambarKartuGabungan.createGraphics();
        try {
            konteksGabungan.setColor(Color.WHITE);
            konteksGabungan.fillRect(
                    0,
                    0,
                    LEBAR_KARTU_PIXEL,
                    TINGGI_KARTU_PIXEL * 2 + JARAK_KARTU_PIXEL);
            konteksGabungan.drawImage(gambarKartuDepan, 0, 0, null);
            konteksGabungan.drawImage(
                    gambarKartuBelakang,
                    0,
                    TINGGI_KARTU_PIXEL + JARAK_KARTU_PIXEL,
                    null);
        } finally {
            konteksGabungan.dispose();
        }
        String namaSiswaFile = bersihkanNamaFile(siswa.getNamaLengkap()); // bersihkan nama siswa dari karakter ilegal
        String nisSiswaFile = bersihkanNamaFile(siswa.getNis()); // bersihkan nis siswa dari karakter ilegal
        simpanGambarPng(
                gambarKartuGabungan, // gambar kartu depan dan belakang
                folderTujuan, // folder tujuan
                namaSiswaFile + "_" + nisSiswaFile + ".png" // nama file berdasarkan nama dan nis siswa
        );
        return true; // return true jika berhasil
    }

    // Menggambar sebuah panel ke PNG sesuai ukuran kartu cetak.
    private BufferedImage ambilGambarPanel(javax.swing.JPanel panelKartu) throws IOException {
        int lebarPanel = panelKartu.getWidth(); // ambil lebar panel saat ini
        int tinggiPanel = panelKartu.getHeight(); // ambil tinggi panel saat ini
        if (lebarPanel <= 0 || tinggiPanel <= 0) { // jika ukuran panel 0
            java.awt.Dimension ukuranPanel = panelKartu.getPreferredSize(); // ambil preferred size sebagai fallback
            lebarPanel = ukuranPanel.width; // set lebar dari preferred size
            tinggiPanel = ukuranPanel.height; // set tinggi dari preferred size
        }
        if (lebarPanel <= 0 || tinggiPanel <= 0) { // validasi ulang ukuran
            throw new IOException("Ukuran panel kartu tidak tersedia."); // throw jika ukuran masih 0
        }
        BufferedImage gambarKartu = new BufferedImage( // buat buffered image untuk kartu
                LEBAR_KARTU_PIXEL, // lebar sesuai ukuran kartu cetak
                TINGGI_KARTU_PIXEL, // tinggi sesuai ukuran kartu cetak
                BufferedImage.TYPE_INT_RGB // tipe rgb untuk warna
        );
        Graphics2D konteksGambar = gambarKartu.createGraphics(); // buat graphics context untuk gambar
        try {
            konteksGambar.setColor(Color.WHITE); // set background putih
            konteksGambar.fillRect(0, 0, LEBAR_KARTU_PIXEL, TINGGI_KARTU_PIXEL); // isi background dengan warna putih
            konteksGambar.setRenderingHint( // set rendering hint untuk interpolasi
                    RenderingHints.KEY_INTERPOLATION, // key interpolasi
                    RenderingHints.VALUE_INTERPOLATION_BICUBIC // bicubic untuk kualitas tinggi
            );
            konteksGambar.setRenderingHint( // set rendering hint untuk antialiasing
                    RenderingHints.KEY_ANTIALIASING, // key antialiasing
                    RenderingHints.VALUE_ANTIALIAS_ON // aktifkan antialiasing
            );
            konteksGambar.setRenderingHint(
                    RenderingHints.KEY_RENDERING,
                    RenderingHints.VALUE_RENDER_QUALITY);
            konteksGambar.setRenderingHint(
                    RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            konteksGambar.setRenderingHint(
                    RenderingHints.KEY_FRACTIONALMETRICS,
                    RenderingHints.VALUE_FRACTIONALMETRICS_ON);
            double skalaLebar = (double) LEBAR_KARTU_PIXEL / lebarPanel; // hitung skala lebar
            double skalaTinggi = (double) TINGGI_KARTU_PIXEL / tinggiPanel; // hitung skala tinggi
            double skala = Math.min(skalaLebar, skalaTinggi); // ambil skala terkecil agar panel tidak terpotong
            int posisiX = (int) ((LEBAR_KARTU_PIXEL - lebarPanel * skala) / 2); // hitung posisi x untuk center
            int posisiY = (int) ((TINGGI_KARTU_PIXEL - tinggiPanel * skala) / 2); // hitung posisi y untuk center
            java.awt.Dimension ukuranLama = panelKartu.getSize(); // simpan ukuran panel lama
            panelKartu.setSize(lebarPanel, tinggiPanel); // set ukuran panel untuk render
            konteksGambar.translate(posisiX, posisiY); // geser origin ke posisi center
            konteksGambar.scale(skala, skala); // scale graphics context sesuai skala
            panelKartu.printAll(konteksGambar); // render panel ke graphics context
            panelKartu.setSize(ukuranLama); // kembalikan ukuran panel ke ukuran lama
        } finally {
            konteksGambar.dispose(); // dispose graphics context untuk free resource
        }
        return gambarKartu; // return buffered image hasil capture
    }

    // Menulis PNG sementara dan menyalinnya ke folder tujuan dengan pola file referensi.
    private void simpanGambarPng(
            BufferedImage gambar, File folderTujuan, String namaFileTujuan) throws IOException {
        File fileSumberSementara = File.createTempFile("kartu-siswa-", ".png"); // buat file temporary untuk buffer
        try {
            tulisPngDenganResolusiCetak(gambar, fileSumberSementara);
            if (!folderTujuan.exists() && !folderTujuan.mkdirs()) { // cek folder exists, buat jika belum
                throw new IOException("Folder tujuan tidak dapat dibuat: " + folderTujuan.getPath()); // throw jika gagal buat folder
            }
            File fileTujuan = new File(folderTujuan, namaFileTujuan); // buat path file tujuan
            Files.copy(
                    fileSumberSementara.toPath(),
                    fileTujuan.toPath(),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING); // ganti file lama dengan ekspor terbaru
        } finally {
            if (fileSumberSementara.exists()) { // cek apakah file temporary masih ada
                fileSumberSementara.delete(); // hapus file temporary
            }
        }
    }

    private void tulisPngDenganResolusiCetak(BufferedImage gambar, File fileTujuan)
            throws IOException {
        Iterator<ImageWriter> daftarWriter = ImageIO.getImageWritersByFormatName("png");
        if (!daftarWriter.hasNext()) {
            throw new IOException("Penulis PNG tidak tersedia.");
        }
        ImageWriter writer = daftarWriter.next();
        try (ImageOutputStream keluaran = ImageIO.createImageOutputStream(fileTujuan)) {
            if (keluaran == null) {
                throw new IOException("File sementara PNG tidak dapat dibuka.");
            }
            writer.setOutput(keluaran);
            javax.imageio.ImageWriteParam parameter = writer.getDefaultWriteParam();
            IIOMetadata metadata = writer.getDefaultImageMetadata(
                    ImageTypeSpecifier.createFromRenderedImage(gambar),
                    parameter);
            String formatMetadata = metadata.getNativeMetadataFormatName();
            if (formatMetadata == null) {
                throw new IOException("Metadata resolusi PNG tidak tersedia.");
            }
            IIOMetadataNode akar = (IIOMetadataNode) metadata.getAsTree(formatMetadata);
            IIOMetadataNode nodeResolusi = null;
            for (org.w3c.dom.Node node = akar.getFirstChild(); node != null;
                    node = node.getNextSibling()) {
                if ("pHYs".equals(node.getNodeName())) {
                    nodeResolusi = (IIOMetadataNode) node;
                    break;
                }
            }
            if (nodeResolusi == null) {
                nodeResolusi = new IIOMetadataNode("pHYs");
                akar.appendChild(nodeResolusi);
            }
            int pikselPerMeter = (int) Math.round(RESOLUSI_CETAK_DPI / 0.0254);
            nodeResolusi.setAttribute("pixelsPerUnitXAxis", Integer.toString(pikselPerMeter));
            nodeResolusi.setAttribute("pixelsPerUnitYAxis", Integer.toString(pikselPerMeter));
            nodeResolusi.setAttribute("unitSpecifier", "meter");
            metadata.setFromTree(formatMetadata, akar);
            writer.write(null, new IIOImage(gambar, null, metadata), parameter);
        } finally {
            writer.dispose();
        }
    }

    // Mengembalikan true jika mode Per Kelas sedang dipilih.
    private boolean tglBerangkatModeKelas() {
        return tglPerKelas.isSelected(); // return true jika toggle per kelas aktif
    }
    // Mengganti karakter yang tidak aman untuk digunakan pada nama file atau folder.
    private String bersihkanNamaFile(String nama) {
        if (nama == null || nama.trim().isEmpty()) { // validasi nama tidak null atau kosong
            return "Siswa"; // return default "siswa" jika nama kosong
        }
        return nama.trim().replaceAll("[\\\\/:*?\"<>|]", "_"); // replace karakter ilegal dengan underscore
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
        if (cKelas.getSelectedIndex() <= 0) { // validasi kelas sudah dipilih
            views.dialog.info.ModalWarning.showWarning(
                    this, "Kelas Belum Dipilih", "Pilih kelas terlebih dahulu."); // tampilkan warning
            return; // keluar dari method
        }
        if (tglPerSiswa.isSelected()) { // cek apakah mode per siswa aktif
            modelSiswa siswaTerpilih = ambilSiswaTerpilih(); // ambil siswa yang dipilih
            if (siswaTerpilih == null) { // validasi siswa sudah dipilih
                views.dialog.info.ModalWarning.showWarning(
                        this,
                        "Siswa Belum Dipilih",
                        "Pilih siswa yang akan dibuatkan QR." // tampilkan warning
                );
                return; // keluar dari method
            }
            buatDanSimpanQrSatuSiswa(siswaTerpilih); // proses generate qr untuk satu siswa
            return; // keluar dari method
        }
        if (daftarSiswa.isEmpty()) { // validasi list siswa tidak kosong
            views.dialog.info.ModalWarning.showWarning(
                    this, "Tidak Ada Siswa", "Kelas yang dipilih belum memiliki siswa aktif."); // tampilkan warning
            return; // keluar dari method
        }
        buatDanSimpanQrSatuKelas(); // proses generate qr untuk seluruh siswa di kelas
    }//GEN-LAST:event_btnGnerateQRActionPerformed

    private void tglPerKelasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tglPerKelasActionPerformed
        // TODO add your handling code here:
        aturModePerKelas(); // panggil method untuk atur ui mode per kelas
    }//GEN-LAST:event_tglPerKelasActionPerformed

    private void tglPerSiswaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tglPerSiswaActionPerformed
        // TODO add your handling code here:
        aturModePerSiswa(); // panggil method untuk atur ui mode per siswa
    }//GEN-LAST:event_tglPerSiswaActionPerformed

    private void cKelasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cKelasActionPerformed
        // TODO add your handling code here:
        if (!sedangMemuatPilihan) { // cek flag agar tidak trigger saat loading data
            muatDaftarSiswaBerdasarkanKelas(); // load siswa berdasarkan kelas yang dipilih
        }
    }//GEN-LAST:event_cKelasActionPerformed

    private void cSiswaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cSiswaActionPerformed
        // TODO add your handling code here:
        if (sedangMemuatPilihan) { // cek flag agar tidak trigger saat loading data
            return; // keluar jika sedang loading
        }
        modelSiswa siswaTerpilih = ambilSiswaTerpilih(); // ambil siswa yang dipilih
        perbaruiPratinjauSiswa(siswaTerpilih); // update identitas siswa di kartu pratinjau
        // Coba load QR yang sudah ada untuk pratinjau
        if (siswaTerpilih != null) { // jika ada siswa dipilih
            try {
                modelQrSiswa qrSiswa = new modelQrSiswa(); // buat instance model qr siswa
                qrSiswa.setIdSiswa(siswaTerpilih.getIdSiswa()); // set id siswa untuk query
                boolean qrDitemukan = qrSiswa.cariBerdasarkanIdSiswa(); // query token dari database
                if (qrDitemukan && qrSiswa.getTokenQr() != null) { // cek token ditemukan dan tidak null
                    File fileQr = new File(DIREKTORI_OUTPUT_QR, qrSiswa.getTokenQr() + ".png"); // path file qr dengan nama token
                    if (fileQr.isFile()) { // cek apakah file sudah ada
                        BufferedImage gambarQr = ImageIO.read(fileQr); // baca file qr yang sudah ada
                        if (gambarQr != null) { // validasi gambar valid
                            lblKartuQR.setIcon(buatIkonQr(gambarQr)); // set icon qr pada label
                            lblKartuQR.setText(null); // hapus text pada label
                        }
                    }
                }
            } catch (IOException e) {
                // Jika gagal load, pratinjau tetap kosong (icon default)
            }
        }
    }//GEN-LAST:event_cSiswaActionPerformed

    private void btnUnduhPNGActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUnduhPNGActionPerformed
        // TODO add your handling code here:
        if (cKelas.getSelectedIndex() <= 0) { // validasi kelas sudah dipilih
            views.dialog.info.ModalWarning.showWarning(
                    this, "Kelas Belum Dipilih", "Pilih kelas terlebih dahulu."); // tampilkan warning
            return; // keluar dari method
        }
        modelSiswa siswaTerpilih = ambilSiswaTerpilih(); // ambil siswa yang dipilih
        if (tglPerSiswa.isSelected() && siswaTerpilih == null) { // validasi siswa dipilih untuk mode per siswa
            views.dialog.info.ModalWarning.showWarning(
                    this, "Siswa Belum Dipilih", "Pilih siswa yang akan diunduh kartunya."); // tampilkan warning
            return; // keluar dari method
        }
        if (tglBerangkatModeKelas() && daftarSiswa.isEmpty()) { // validasi list siswa tidak kosong untuk mode per kelas
            views.dialog.info.ModalWarning.showWarning(
                    this, "Tidak Ada Siswa", "Kelas yang dipilih belum memiliki siswa aktif."); // tampilkan warning
            return; // keluar dari method
        }
        // Buka pemilih folder agar pengguna dapat menentukan lokasi penyimpanan.
        JFileChooser pemilihFolder = new JFileChooser(); // buat instance file chooser
        pemilihFolder.setDialogTitle("Pilih Lokasi Penyimpanan Kartu"); // set title dialog
        pemilihFolder.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY); // set mode hanya pilih folder
        pemilihFolder.setAcceptAllFileFilterUsed(false); // nonaktifkan filter all files
        if (pemilihFolder.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) { // tampilkan dialog dan cek user klik approve
            return; // keluar jika user cancel
        }
        File folderIndukTujuan = pemilihFolder.getSelectedFile(); // ambil folder yang dipilih user
        File folderTujuan = folderIndukTujuan; // set folder tujuan default ke folder yang dipilih
        try {
            if (tglBerangkatModeKelas()) { // jika mode per kelas
                int indeksKelasTerpilih = cKelas.getSelectedIndex() - 1; // ambil index kelas dari combo box
                modelKelas kelasTerpilih = daftarKelas.get(indeksKelasTerpilih); // ambil objek kelas dari list cache
                folderTujuan = buatFolderKelas(folderIndukTujuan, kelasTerpilih); // buat subfolder dengan nama kelas
            }
            int jumlahSiswaBerhasilDisimpan = 0; // counter siswa yang berhasil disimpan
            if (tglBerangkatModeKelas()) { // jika mode per kelas
                for (modelSiswa siswaDalamKelas : daftarSiswa) { // loop setiap siswa dalam kelas
                    boolean kartuBerhasilDisimpan
                            = simpanKartuGabungan(siswaDalamKelas, folderTujuan); // simpan kartu gabungan depan dan belakang
                    if (!kartuBerhasilDisimpan) { // validasi simpan berhasil
                        return; // keluar jika gagal
                    }
                    jumlahSiswaBerhasilDisimpan++; // increment counter
                }
            } else { // jika mode per siswa
                boolean kartuBerhasilDisimpan
                        = simpanKartuGabungan(siswaTerpilih, folderTujuan); // simpan kartu gabungan untuk siswa terpilih
                if (!kartuBerhasilDisimpan) { // validasi simpan berhasil
                    return; // keluar jika gagal
                }
                jumlahSiswaBerhasilDisimpan = 1; // set counter menjadi 1
            }
            views.dialog.info.ModalInformasi.showMessage(
                    this,
                    "Unduhan Kartu Berhasil",
                    "Kartu gabungan depan dan belakang untuk " + jumlahSiswaBerhasilDisimpan
                    + " siswa disimpan di:\n" + folderTujuan.getPath() // tampilkan dialog sukses dengan detail
            );
        } catch (IOException | WriterException e) { // catch error saat io atau generate qr
            views.dialog.info.ModalGagal.showGagal(
                    this, "Gagal Menyimpan Kartu", e.getMessage()); // tampilkan dialog gagal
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
