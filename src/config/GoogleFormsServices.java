/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package config;

import com.opencsv.CSVReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import models.modelPendaftar;
import models.modelPeriodePPDB;

/**
 *
 * @author Al
 */
public class GoogleFormsServices {

    // ===================== konstanta =====================

    // jumlah kolom isian google form, dari kolom 0 sampai 20
    private static final int JUMLAH_KOLOM_FORM = 21;

    // jumlah isi array pendaftar setelah diolah
    // 3 kolom tambahan di depan + 21 kolom form + 2 kolom tambahan di belakang
    private static final int JUMLAH_ELEMEN_PENDAFTAR = 26;

    // posisi setiap data di dalam array pendaftar hasil olahan
    private static final int INDEX_NO_DAFTAR = 0;   // contoh ppdb-2026-1234567890
    private static final int INDEX_STATUS = 1;      // menunggu, diterima, dan seterusnya
    private static final int INDEX_ID_PERIODE = 2;  // id periode ppdb
    private static final int INDEX_DATA_FORM = 3;   // data form dimulai dari sini sampai index 23
    private static final int INDEX_NISN = 5;        // nisn berada di kolom form ke 2, jadi 3 + 2
    private static final int INDEX_CATATAN = 24;    // catatan verifikasi
    private static final int INDEX_PENANDA = 25;    // isinya baru atau tersimpan

    // posisi data penting di baris csv sebelum diolah
    private static final int KOLOM_CSV_NAMA = 1;
    private static final int KOLOM_CSV_NISN = 2;

    // ===================== alur utama =====================

    // method ini digunakan untuk mengambil seluruh data pendaftar dari spreadsheet
    // periode ppdb yang sedang dibuka, lalu digabungkan dengan status di database
    // mengembalikan list pendaftar (satu elemen = satu array berisi 26 data) atau null jika ada langkah yang gagal
    // method bantu di bawah ditulis berurutan sesuai langkah di method ini
    public List<String[]> ambilDataPendaftar() {
        HttpURLConnection koneksi = null;

        try {
            // langkah 1 cari periode ppdb yang statusnya buka
            // tanpa periode aktif, sistem tidak tahu spreadsheet mana yang harus dibaca
            modelPeriodePPDB periodeAktif = cariPeriodeAktif();
            if (periodeAktif == null) {
                return null;
            }

            // langkah 2 ambil id spreadsheet dari link milik periode tersebut
            String idSpreadsheet = ambilIdSpreadsheet(periodeAktif.getLinkSpreadsheet());
            if (idSpreadsheet == null) {
                return null;
            }

            // langkah 3 buka koneksi ke spreadsheet
            // batas baca dibuat 30 detik karena data bisa lebih banyak dibanding uji koneksi
            koneksi = bukaKoneksi(buatUrlCsv(idSpreadsheet), 30000);
            if (koneksi.getResponseCode() != HttpURLConnection.HTTP_OK) {
                return null;
            }

            // langkah 4 baca isi csv menjadi list pendaftar
            // pada tahap ini semua pendaftar masih berstatus menunggu dan ditandai baru
            List<String[]> daftarPendaftar = bacaCsvDariSpreadsheet(koneksi, periodeAktif);
            if (daftarPendaftar == null) {
                return null;
            }

            // langkah 5 ambil status pendaftar yang sudah pernah disimpan di database
            List<modelPendaftar> statusTersimpan =
                    new modelPendaftar().tampilStatusPendaftar(periodeAktif.getIdPeriode());
            if (statusTersimpan == null) {
                return null;
            }

            // langkah 6 pendaftar yang sudah ada di database memakai nomor, status
            // dan catatan lamanya agar tidak ter-reset menjadi menunggu lagi
            updateStatusDariDatabase(daftarPendaftar, statusTersimpan);

            // semua langkah berhasil, kembalikan hasilnya
            return daftarPendaftar;

        } catch (Exception e) {
            // jika terjadi error apa pun, kembalikan null
            return null;
        } finally {
            // tutup koneksi jika masih terbuka
            if (koneksi != null) {
                koneksi.disconnect();
            }
        }
    }

    // ===================== method bantu (urut sesuai langkah di ambilDataPendaftar) =====================

    // langkah 1
    // method ini digunakan untuk mencari periode ppdb yang sedang dibuka
    // aturannya harus ada tepat satu periode terbuka dan linknya tidak boleh kosong
    // jika tidak ada, lebih dari satu, atau link kosong, hasilnya null
    // karena sistem tidak dapat memastikan spreadsheet mana yang dimaksud
    private modelPeriodePPDB cariPeriodeAktif() {
        List<modelPeriodePPDB> periodeTerbuka = new modelPeriodePPDB().tampilPeriodeAktif();
        if (periodeTerbuka == null || periodeTerbuka.size() != 1) {
            return null;
        }

        modelPeriodePPDB periode = periodeTerbuka.get(0);
        String link = periode.getLinkSpreadsheet();

        // link kosong berarti periode ini belum memiliki spreadsheet
        if (link == null || link.trim().isEmpty()) {
            return null;
        }
        return periode;
    }

    // langkah 2
    // method ini digunakan untuk memeriksa link sekaligus mengambil id spreadsheet nya
    // bentuk link yang benar https://docs.google.com/spreadsheets/d/(id spreadsheet)/edit
    // jika path nya dipecah dengan garis miring, hasilnya seperti berikut
    // [0] kosong, [1] spreadsheets, [2] d, [3] id spreadsheet
    // mengembalikan id spreadsheet atau null jika format link salah
    private String ambilIdSpreadsheet(String linkSpreadsheet) {
        try {
            // ubah link menjadi uri agar mudah dipecah per bagian
            URI uri = new URI(linkSpreadsheet);

            // protokol harus https dan host harus docs.google.com
            // agar link dari situs lain atau http yang tidak aman tidak bisa dipakai
            if (!"https".equalsIgnoreCase(uri.getScheme())
                    || !"docs.google.com".equalsIgnoreCase(uri.getHost())) {
                return null;
            }

            // path harus memiliki minimal 4 bagian dengan pola /spreadsheets/d/id
            String[] bagianPath = uri.getPath().split("/");
            if (bagianPath.length < 4
                    || !bagianPath[1].equals("spreadsheets")
                    || !bagianPath[2].equals("d")) {
                return null;
            }

            // bagian ke 3 adalah id spreadsheet
            return bagianPath[3];

        } catch (Exception e) {
            // link null atau tidak dapat dibaca berarti tidak valid
            return null;
        }
    }

    // langkah 3 (bagian a)
    // method ini digunakan untuk membuat alamat unduhan spreadsheet dalam format csv
    // spreadsheet harus dibagikan ke siapa saja yang memiliki link
    // agar dapat diunduh tanpa login
    private String buatUrlCsv(String idSpreadsheet) {
        return "https://docs.google.com/spreadsheets/d/" + idSpreadsheet + "/export?format=csv";
    }

    // langkah 3 (bagian b)
    // method ini digunakan untuk membuka koneksi get ke url csv
    // dipakai bersama oleh ambilDataPendaftar dan ujiKoneksiSpreadsheet
    // koneksi harus ditutup oleh method yang memanggilnya
    // batasBacaMs adalah batas waktu menunggu data dalam milidetik
    private HttpURLConnection bukaKoneksi(String urlCsv, int batasBacaMs) throws Exception {
        HttpURLConnection koneksi = (HttpURLConnection) new URL(urlCsv).openConnection();
        koneksi.setRequestMethod("GET");
        koneksi.setConnectTimeout(15000);    // batas waktu untuk menyambung ke server
        koneksi.setReadTimeout(batasBacaMs); // batas waktu untuk menunggu data
        koneksi.setRequestProperty("Accept", "text/csv");
        return koneksi;
    }

    // langkah 4 (bagian a)
    // method ini digunakan untuk membaca csv baris per baris menjadi list pendaftar
    // baris dilewati jika
    // 1 jumlah kolom kurang dari 21 (baris rusak atau kosong)
    // 2 nama kosong
    // 3 nisn bukan 10 digit angka
    // 4 nisn sudah pernah muncul (yang dipakai hanya data pertama)
    private List<String[]> bacaCsvDariSpreadsheet(HttpURLConnection koneksi,
                                                  modelPeriodePPDB periodeAktif) {
        // memakai try with resources agar csv reader otomatis tertutup walau terjadi error
        try (CSVReader csvReader = new CSVReader(
                new InputStreamReader(koneksi.getInputStream(), StandardCharsets.UTF_8))) {

            // list untuk menyimpan data pendaftar
            List<String[]> daftarPendaftar = new ArrayList<>();

            // set untuk menyimpan nisn yang sudah diproses, dipakai untuk mendeteksi data ganda
            Set<String> nisnSudahDiproses = new HashSet<>();

            // baris pertama adalah header (judul kolom), jadi dilewati
            csvReader.readNext();

            String[] baris;
            while ((baris = csvReader.readNext()) != null) {

                // baris dengan kolom yang kurang dianggap tidak lengkap
                if (baris.length < JUMLAH_KOLOM_FORM) {
                    continue;
                }

                String nama = baris[KOLOM_CSV_NAMA].trim();
                String nisn = baris[KOLOM_CSV_NISN].trim();

                // syarat data valid nama terisi, nisn tepat 10 digit angka
                // dan nisn belum pernah dipakai oleh baris sebelumnya
                // set add akan mengembalikan false jika nisn sudah ada (ganda)
                boolean namaKosong = nama.isEmpty();
                boolean nisnTidakValid = !nisn.matches("\\d{10}");
                boolean nisnGanda = !nisnSudahDiproses.add(nisn);

                if (namaKosong || nisnTidakValid || nisnGanda) {
                    continue;
                }

                // data lolos semua pemeriksaan, ubah menjadi array pendaftar lalu masukkan ke list
                daftarPendaftar.add(buatDataPendaftar(baris, periodeAktif));
            }

            return daftarPendaftar;

        } catch (Exception e) {
            // jika terjadi error saat membaca csv, kembalikan null
            return null;
        }
    }

    // langkah 4 (bagian b, dipanggil oleh bacaCsvDariSpreadsheet)
    // method ini digunakan untuk mengubah satu baris csv (21 kolom) menjadi array pendaftar (26 data)
    // susunan array hasilnya
    // [0] nomor pendaftaran, contoh ppdb-2026-1234567890
    // [1] status awal yaitu menunggu
    // [2] id periode ppdb
    // [3 sampai 23] 21 kolom data dari google form
    // [24] catatan verifikasi (awalnya kosong)
    // [25] penanda baru (belum ada di database)
    private String[] buatDataPendaftar(String[] barisCsv, modelPeriodePPDB periodeAktif) {
        String[] dataPendaftar = new String[JUMLAH_ELEMEN_PENDAFTAR];

        // nomor pendaftaran dibuat dari tahun periode digabung dengan nisn
        dataPendaftar[INDEX_NO_DAFTAR] = String.format(
                "PPDB-%s-%s", periodeAktif.getNamaTahun(), barisCsv[KOLOM_CSV_NISN].trim());

        // pendaftar baru selalu dimulai dari status menunggu verifikasi
        dataPendaftar[INDEX_STATUS] = "Menunggu";
        dataPendaftar[INDEX_ID_PERIODE] = periodeAktif.getIdPeriode();

        // salin 21 kolom google form apa adanya mulai dari index 3
        for (int i = 0; i < JUMLAH_KOLOM_FORM; i++) {
            dataPendaftar[INDEX_DATA_FORM + i] = barisCsv[i];
        }

        dataPendaftar[INDEX_CATATAN] = "";      // belum ada catatan verifikasi
        dataPendaftar[INDEX_PENANDA] = "BARU";  // belum tersimpan di database

        return dataPendaftar;
    }

    // langkah 6
    // method ini digunakan untuk mencocokkan pendaftar dari spreadsheet dengan data di database
    // pencocokan memakai nisn, jika cocok berarti pendaftar tersebut sudah pernah tercatat
    // sehingga nomor, status, dan catatan verifikasinya diambil dari database
    // (bukan nilai awal menunggu) lalu ditandai tersimpan
    // pendaftar yang tidak cocok dibiarkan tetap baru
    private void updateStatusDariDatabase(List<String[]> daftarPendaftar,
                                          List<modelPendaftar> statusTersimpan) {
        // buat kamus nisn ke data database agar pencarian cepat tanpa loop di dalam loop
        Map<String, modelPendaftar> statusPerNisn = new HashMap<>();
        for (modelPendaftar tersimpan : statusTersimpan) {
            if (tersimpan.getNisn() != null) {
                statusPerNisn.put(tersimpan.getNisn().trim(), tersimpan);
            }
        }

        // periksa satu per satu pendaftar dari spreadsheet, apakah sudah ada di database
        for (String[] pendaftar : daftarPendaftar) {
            modelPendaftar tersimpan = statusPerNisn.get(pendaftar[INDEX_NISN].trim());
            if (tersimpan == null) {
                continue; // pendaftar baru, biarkan nilai awalnya
            }

            // pertahankan nomor lama agar nomor pendaftaran tidak berubah
            pendaftar[INDEX_NO_DAFTAR] = tersimpan.getNoDaftar();
            pendaftar[INDEX_STATUS] = tersimpan.getStatus();
            pendaftar[INDEX_CATATAN] = tersimpan.getCatatanVerifikasi() == null
                    ? "" : tersimpan.getCatatanVerifikasi();
            pendaftar[INDEX_PENANDA] = "TERSIMPAN";
        }
    }

    // ===================== method public tambahan =====================

    // method ini digunakan untuk memeriksa apakah link spreadsheet valid dan dapat dibuka
    // dipakai saat admin menyimpan link spreadsheet pada periode ppdb
    // mengembalikan true jika link benar dan google menjawab dengan kode 200 (ok)
    // ditaruh paling bawah karena hanya memakai method bantu yang sudah ada di atas
    public boolean ujiKoneksiSpreadsheet(String linkSpreadsheet) {
        HttpURLConnection koneksi = null;

        try {
            // langkah 1 periksa format link sekaligus ambil id nya
            // jika format salah, id bernilai null sehingga link tidak dapat dipakai
            String idSpreadsheet = ambilIdSpreadsheet(linkSpreadsheet);
            if (idSpreadsheet == null) {
                return false;
            }

            // langkah 2 coba buka koneksi ke versi csv dari spreadsheet tersebut
            koneksi = bukaKoneksi(buatUrlCsv(idSpreadsheet), 15000);

            // langkah 3 kode 200 berarti spreadsheet berhasil dibuka
            // jika spreadsheet bersifat privat, google akan memberi kode lain
            return koneksi.getResponseCode() == HttpURLConnection.HTTP_OK;

        } catch (Exception e) {
            // jika terjadi error apa pun (timeout, internet terputus) dianggap gagal
            return false;
        } finally {
            // koneksi selalu ditutup, baik berhasil maupun gagal
            if (koneksi != null) {
                koneksi.disconnect();
            }
        }
    }
}