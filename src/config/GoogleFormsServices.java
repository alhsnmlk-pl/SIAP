package config;

import com.opencsv.CSVReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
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
    private static final String[] JUDUL_KOLOM = {
        "Cap waktu", "Nama Lengkap", "NISN", "Jenis Kelamin", "Tempat Lahir",
        "Tanggal Lahir", "Anak ke", "Jumlah Saudara", "Alamat", "Nama Ibu",
        "Nama Bapak", "Agama", "Pendidikan Ibu", "Pendidikan Bapak",
        "Penghasilan Orang Tua", "Pekerjaan Ibu", "Pekerjaan Bapak",
        "No. Telepon / HP", "Alamat Orang Tua", "Dari SD/MI", "Alamat Sekolah"
    };

    private String normalisasiJudul(String judul) {
        if (judul == null) {
            return "";
        }
        return judul.replace("\uFEFF", "").trim().replaceAll("\\s+", " ")
                .toLowerCase(java.util.Locale.ROOT);
    }

    private String periksaJudul(String[] judul) {
        if (judul == null) {
            return "Spreadsheet kosong atau tidak memiliki baris judul.";
        }
        StringBuilder pesan = new StringBuilder();
        if (judul.length != JUDUL_KOLOM.length) {
            pesan.append("Jumlah kolom ").append(judul.length)
                    .append(", seharusnya ").append(JUDUL_KOLOM.length).append(".\n");
        }
        int batas = Math.min(judul.length, JUDUL_KOLOM.length);
        for (int i = 0; i < batas; i++) {
            if (!normalisasiJudul(judul[i]).equals(normalisasiJudul(JUDUL_KOLOM[i]))) {
                pesan.append("Kolom ").append(i + 1).append(" seharusnya \"")
                        .append(JUDUL_KOLOM[i]).append("\", ditemukan \"")
                        .append(judul[i]).append("\".\n");
            }
        }
        if (pesan.length() > 0) {
            return pesan.toString().trim();
        }
        return null;
    }

    // 2 kolom tambahan di depan + 21 kolom form + 2 kolom tambahan di belakang
    private static final int JUMLAH_ELEMEN_PENDAFTAR = 25;

    // posisi setiap data di dalam array pendaftar hasil olahan
    private static final int INDEX_STATUS = 0;      // menunggu, diterima, dan seterusnya //tambahan
    private static final int INDEX_ID_PERIODE = 1;  // id periode ppdb //tambahan
    private static final int INDEX_DATA_FORM = 2;   // data form dimulai dari sini sampai index 22
    private static final int INDEX_NISN = 4;        // nisn berada di kolom form ke 2, jadi 2 + 2
    private static final int INDEX_CATATAN = 23;    // catatan verifikasi //tambahan
    private static final int INDEX_PENANDA = 24;    // isinya baru atau tersimpan //tambahan

    // posisi data penting di baris csv sebelum diolah
    private static final int KOLOM_CSV_NAMA = 1;
    private static final int KOLOM_CSV_NISN = 2;

    private int jumlahImpor;
    private int jumlahTidakValid;
    private int jumlahDuplikat;

    public int getJumlahImpor() {
        return jumlahImpor;
    }

    public int getJumlahTidakValid() {
        return jumlahTidakValid;
    }

    public int getJumlahDuplikat() {
        return jumlahDuplikat;
    }

    // ===================== alur utama =====================

    // method ini digunakan untuk mengambil seluruh data pendaftar dari spreadsheet
    // periode ppdb yang sedang dibuka, lalu digabungkan dengan status di database
    // mengembalikan list pendaftar (satu elemen = satu array berisi 25 data) atau null jika ada langkah yang gagal
    // method bantu di bawah ditulis berurutan sesuai langkah di method ini
    public List<String[]> ambilDataPendaftar() {
        jumlahImpor = 0;
        jumlahTidakValid = 0;
        jumlahDuplikat = 0;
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

            List<modelPendaftar> statusTersimpan =
                    new modelPendaftar().tampilStatusPendaftar(periodeAktif.getIdPeriode(), true);
            if (statusTersimpan == null) {
                return null;
            }
            Set<String> sudahAda = new HashSet<>();
            for (modelPendaftar data : statusTersimpan) {
                sudahAda.add(data.getNisn());
            }
            List<modelPendaftar> baru = new ArrayList<>();
            for (String[] baris : daftarPendaftar) {
                if (!sudahAda.contains(baris[INDEX_NISN])) {
                    modelPendaftar data = buatModel(baris);
                    if (data != null) {
                        baru.add(data);
                    } else {
                        jumlahTidakValid++;
                    }
                }
            }
            jumlahImpor = modelPendaftar.imporBaru(periodeAktif.getIdPeriode(), baru);
            statusTersimpan = new modelPendaftar().tampilStatusPendaftar(periodeAktif.getIdPeriode(), true);
            if (statusTersimpan == null) {
                return null;
            }
            daftarPendaftar.clear();
            gabungkanDatabase(daftarPendaftar, statusTersimpan, periodeAktif.getIdPeriode());

            // semua langkah berhasil, kembalikan hasilnya
            return daftarPendaftar;

        } catch (Exception e) {
            throw new IllegalStateException("Sinkronisasi gagal", e);
        } finally {
            // tutup koneksi jika masih terbuka
            if (koneksi != null) {
                koneksi.disconnect();
            }
        }
    }

    public List<String[]> ambilDataTersimpan() {
        List<modelPeriodePPDB> periode = new modelPeriodePPDB().tampilPeriodeAktif(true);
        if (periode == null || periode.size() != 1) {
            return null;
        }
        String idPeriode = periode.get(0).getIdPeriode();
        List<modelPendaftar> data = new modelPendaftar().tampilStatusPendaftar(idPeriode, true);
        if (data == null) {
            return null;
        }
        List<String[]> daftar = new ArrayList<>();
        for (modelPendaftar pendaftar : data) {
            daftar.add(dariDatabase(pendaftar, idPeriode));
        }
        return daftar;
    }

    // ===================== method bantu (urut sesuai langkah di ambilDataPendaftar) =====================

    // langkah 1
    // method ini digunakan untuk mencari periode ppdb yang sedang dibuka
    // aturannya harus ada tepat satu periode terbuka dan linknya tidak boleh kosong
    // jika tidak ada, lebih dari satu, atau link kosong, hasilnya null
    // karena sistem tidak dapat memastikan spreadsheet mana yang dimaksud
    private modelPeriodePPDB cariPeriodeAktif() {
        List<modelPeriodePPDB> periodeTerbuka = new modelPeriodePPDB().tampilPeriodeAktif(true);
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
            String[] judul = csvReader.readNext();
            String kesalahanJudul = periksaJudul(judul);
            if (kesalahanJudul != null) {
                throw new IllegalArgumentException(kesalahanJudul);
            }

            String[] baris;
            while ((baris = csvReader.readNext()) != null) {

                // baris dengan kolom yang kurang dianggap tidak lengkap
                if (baris.length < JUMLAH_KOLOM_FORM) {
                    jumlahTidakValid++;
                    continue;
                }

                String nama = baris[KOLOM_CSV_NAMA].trim();
                String nisn = baris[KOLOM_CSV_NISN].trim();

                // syarat data valid nama terisi, nisn tepat 10 digit angka
                // dan nisn belum pernah dipakai oleh baris sebelumnya
                // set add akan mengembalikan false jika nisn sudah ada (ganda)
                if (nama.isEmpty() || !nisn.matches("[0-9]{10}")) {
                    jumlahTidakValid++;
                    continue;
                }
                if (!nisnSudahDiproses.add(nisn)) {
                    jumlahDuplikat++;
                    continue;
                }

                // data lolos semua pemeriksaan, ubah menjadi array pendaftar lalu masukkan ke list
                daftarPendaftar.add(buatDataPendaftar(baris, periodeAktif));
            }

            return daftarPendaftar;

        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("Gagal membaca spreadsheet", e);
        }
    }

    // langkah 4 (bagian b, dipanggil oleh bacaCsvDariSpreadsheet)
    // method ini digunakan untuk mengubah satu baris csv (21 kolom) menjadi array pendaftar (25 data)
    // susunan array hasilnya
    // [0] status awal yaitu menunggu
    // [1] id periode ppdb
    // [2 sampai 22] 21 kolom data dari google form
    // [23] catatan verifikasi (awalnya kosong)
    // [24] penanda baru (belum ada di database)
    private String[] buatDataPendaftar(String[] barisCsv, modelPeriodePPDB periodeAktif) {
        String[] dataPendaftar = new String[JUMLAH_ELEMEN_PENDAFTAR];

        // pendaftar baru selalu dimulai dari status menunggu verifikasi
        dataPendaftar[INDEX_STATUS] = "Menunggu";
        dataPendaftar[INDEX_ID_PERIODE] = periodeAktif.getIdPeriode();

        // salin 21 kolom google form apa adanya mulai dari index 2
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
    // sehingga status dan catatan verifikasinya diambil dari database
    // (bukan nilai awal menunggu) lalu ditandai tersimpan
    // pendaftar yang tidak cocok dibiarkan tetap baru
    private String tanggalSql(String nilai, boolean waktu) {
        if (nilai == null || nilai.trim().isEmpty()) {
            return null;
        }
        String[] bagian = nilai.trim().split("\\s+", 2);
        java.time.LocalDate tanggal;
        if (bagian[0].contains("-")) {
            tanggal = java.time.LocalDate.parse(bagian[0]);
        } else {
            tanggal = java.time.LocalDate.parse(bagian[0],
                    java.time.format.DateTimeFormatter.ofPattern("d/M/uuuu")
                            .withResolverStyle(java.time.format.ResolverStyle.STRICT));
        }
        if (waktu && bagian.length == 2) {
            java.time.LocalTime jam;
            try {
                jam = java.time.LocalTime.parse(bagian[1],
                        java.time.format.DateTimeFormatter.ofPattern("H:mm[:ss]"));
            } catch (java.time.format.DateTimeParseException e) {
                jam = java.time.LocalTime.parse(bagian[1],
                        new java.time.format.DateTimeFormatterBuilder().parseCaseInsensitive()
                                .appendPattern("h:mm[:ss] a").toFormatter(java.util.Locale.US));
            }
            return tanggal + " " + jam.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"));
        }
        return tanggal.toString();
    }

    private modelPendaftar buatModel(String[] baris) {
        try {
            modelPendaftar data = new modelPendaftar();
            String jk = baris[5].trim();
            if ("Laki-laki".equalsIgnoreCase(jk) || "L".equalsIgnoreCase(jk)) {
                data.setJenisKelamin("L");
            } else if ("Perempuan".equalsIgnoreCase(jk) || "P".equalsIgnoreCase(jk)) {
                data.setJenisKelamin("P");
            } else {
                return null;
            }
            if (tanggalSql(baris[2], true) == null || baris[3].trim().isEmpty()) {
                return null;
            }
            data.setTanggalDaftar(tanggalSql(baris[2], true));
            data.setNamaLengkap(baris[3].trim());
            data.setNisn(baris[4].trim());
            data.setTempatLahir(baris[6].trim());
            data.setTanggalLahir(tanggalSql(baris[7], false));
            data.setAnakKe(baris[8].trim());
            data.setJumlahSaudara(baris[9].trim());
            data.setAlamat(baris[10].trim());
            data.setNamaIbu(baris[11].trim());
            data.setNamaBapak(baris[12].trim());
            data.setAgama(baris[13].trim());
            data.setPendidikanIbu(baris[14].trim());
            data.setPendidikanBapak(baris[15].trim());
            data.setPenghasilan(baris[16].trim());
            data.setPekerjaanIbu(baris[17].trim());
            data.setPekerjaanBapak(baris[18].trim());
            data.setNoTeleponOrangTua(baris[19].trim());
            data.setAlamatOrangTua(baris[20].trim());
            data.setNamaSekolah(baris[21].trim());
            data.setAlamatSekolah(baris[22].trim());
            for (String angka : new String[]{data.getAnakKe(), data.getJumlahSaudara()}) {
                if (angka != null && !angka.isEmpty() && Integer.parseInt(angka) < 0) {
                    return null;
                }
            }
            int[][] batas = {{3, 120}, {6, 100}, {11, 120}, {12, 120}, {13, 30},
                {14, 30}, {15, 30}, {16, 100}, {17, 80}, {18, 80}, {19, 20}, {21, 150}};
            for (int[] kolom : batas) {
                if (baris[kolom[0]].trim().length() > kolom[1]) {
                    return null;
                }
            }
            return data;
        } catch (RuntimeException e) {
            return null;
        }
    }

    private void gabungkanDatabase(List<String[]> daftar, List<modelPendaftar> tersimpan, String idPeriode) {
        for (modelPendaftar data : tersimpan) {
            daftar.add(dariDatabase(data, idPeriode));
        }
    }

    private String[] dariDatabase(modelPendaftar data, String idPeriode) {
        String[] baris = new String[JUMLAH_ELEMEN_PENDAFTAR];
        baris[0] = data.getStatus();
        baris[1] = idPeriode;
        baris[23] = data.getCatatanVerifikasi();
        baris[24] = "TERSIMPAN";
        baris[2] = data.getTanggalDaftar();
        baris[3] = data.getNamaLengkap();
        baris[4] = "";
        if (data.getNisn() != null) {
            baris[4] = data.getNisn();
        }
        baris[5] = data.getJenisKelamin();
        baris[6] = data.getTempatLahir();
        baris[7] = data.getTanggalLahir();
        baris[8] = data.getAnakKe();
        baris[9] = data.getJumlahSaudara();
        baris[10] = data.getAlamat();
        baris[11] = data.getNamaIbu();
        baris[12] = data.getNamaBapak();
        baris[13] = data.getAgama();
        baris[14] = data.getPendidikanIbu();
        baris[15] = data.getPendidikanBapak();
        baris[16] = data.getPenghasilan();
        baris[17] = data.getPekerjaanIbu();
        baris[18] = data.getPekerjaanBapak();
        baris[19] = data.getNoTeleponOrangTua();
        baris[20] = data.getAlamatOrangTua();
        baris[21] = data.getNamaSekolah();
        baris[22] = data.getAlamatSekolah();
        return baris;
    }

    // ===================== method public tambahan =====================

    public String periksaSpreadsheet(String linkSpreadsheet) {
        HttpURLConnection koneksi = null;
        try {
            String idSpreadsheet = ambilIdSpreadsheet(linkSpreadsheet);
            if (idSpreadsheet == null) {
                return "Format tautan Google Spreadsheet tidak valid.";
            }
            koneksi = bukaKoneksi(buatUrlCsv(idSpreadsheet), 15000);
            if (koneksi.getResponseCode() != HttpURLConnection.HTTP_OK) {
                return "Spreadsheet tidak dapat diakses. Periksa tautan dan izin akses.";
            }
            try (CSVReader pembaca = new CSVReader(new InputStreamReader(
                    koneksi.getInputStream(), StandardCharsets.UTF_8))) {
                return periksaJudul(pembaca.readNext());
            }
        } catch (Exception e) {
            return "Gagal membaca spreadsheet. Periksa koneksi internet dan izin akses.";
        } finally {
            if (koneksi != null) {
                koneksi.disconnect();
            }
        }
    }

    public boolean ujiKoneksiSpreadsheet(String linkSpreadsheet) {
        return periksaSpreadsheet(linkSpreadsheet) == null;
    }
}
