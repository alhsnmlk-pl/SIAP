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
import java.util.List;
import models.modelPendaftar;
import models.modelPeriodePPDB;

/**
 *
 * @author Al
 */
public class GoogleFormsServices {

    // Mengambil data spreadsheet, lalu melengkapi status dari database.
    public List<String[]> ambilDataPendaftar() {
        HttpURLConnection koneksiSpreadsheet = null;

        try {
            // 1. Cari periode yang sedang dibuka dan memiliki link spreadsheet.
            modelPeriodePPDB periodeAktif = null;
            for (modelPeriodePPDB periode : new modelPeriodePPDB().tampilsemua()) {
                // lanjutkan sinkronisasi hanya jika periode sedang berstatus buka
                if ("Buka".equalsIgnoreCase(periode.getStatus())
                        && periode.getLinkSpreadsheet() != null
                        && !periode.getLinkSpreadsheet().trim().isEmpty()) {
                    periodeAktif = periode;
                    break;
                }
            }

            if (periodeAktif == null || periodeAktif.getIdTahun() == null) {
                return null;
            }

            // 2. Ambil ID spreadsheet dari link dan buat alamat unduh CSV tab pertama.
            URI alamatSpreadsheet = new URI(periodeAktif.getLinkSpreadsheet());
            String[] bagianAlamat = alamatSpreadsheet.getPath().split("/");
            if (bagianAlamat.length < 4
                    || !"spreadsheets".equals(bagianAlamat[1])
                    || !"d".equals(bagianAlamat[2])) {
                return null;
            }

            URL alamatCsv = new URL(
                    "https://docs.google.com/spreadsheets/d/" + bagianAlamat[3]
                    + "/export?format=csv");

            // 3. Unduh isi spreadsheet sebagai CSV.
            koneksiSpreadsheet = (HttpURLConnection) alamatCsv.openConnection();
            koneksiSpreadsheet.setRequestMethod("GET");
            koneksiSpreadsheet.setConnectTimeout(15000);
            koneksiSpreadsheet.setReadTimeout(30000);
            koneksiSpreadsheet.setRequestProperty("Accept", "text/csv");

            if (koneksiSpreadsheet.getResponseCode() != HttpURLConnection.HTTP_OK) {
                return null;
            }

            // 4. Lewati judul kolom dan ubah setiap baris respons menjadi data pendaftar.
            List<String[]> daftarPendaftar = new ArrayList<>();
            try (CSVReader pembacaCsv = new CSVReader(
                    new InputStreamReader(
                            koneksiSpreadsheet.getInputStream(),
                            StandardCharsets.UTF_8))) {
                pembacaCsv.readNext();

                String[] baris;
                int nomorUrut = 0;
                while ((baris = pembacaCsv.readNext()) != null) {
                    if (baris.length < 21 || baris[1].trim().isEmpty()) {
                        continue;
                    }

                    nomorUrut++;
                    daftarPendaftar.add(ubahBarisMenjadiData(
                            baris, nomorUrut, periodeAktif));
                }
            }

            // 5. Ambil keputusan yang sudah tersimpan supaya status lama tetap digunakan.
            List<modelPendaftar> statusTersimpan
                    = new modelPendaftar().tampilStatusPendaftar(
                            periodeAktif.getIdPeriode());
            if (statusTersimpan == null) {
                return null;
            }

            for (String[] dataPendaftar : daftarPendaftar) {
                for (modelPendaftar pendaftar : statusTersimpan) {
                    if (pendaftar.getNoDaftar().equals(dataPendaftar[0])) {
                        dataPendaftar[1] = pendaftar.getStatus();
                        dataPendaftar[24] = pendaftar.getCatatanVerifikasi();
                        dataPendaftar[25] = "TERSIMPAN";
                        break;
                    }
                }
            }

            // 6. Kembalikan data yang siap ditampilkan oleh panel.
            return daftarPendaftar;
        } catch (Exception e) {
            // Panel menampilkan pesan gagal jika proses sinkronisasi mengembalikan null.
            return null;
        } finally {
            if (koneksiSpreadsheet != null) {
                koneksiSpreadsheet.disconnect();
            }
        }
    }

    // Membuat susunan data yang dipakai bersama oleh tabel dan panel detail.
    private String[] ubahBarisMenjadiData(
            String[] baris, int nomorUrut, modelPeriodePPDB periodeAktif) {
        String[] dataPendaftar = new String[26];
        // Indeks 0-2 berisi nomor pendaftaran, status awal, dan ID periode.
        dataPendaftar[0] = String.format(
                "PPDB-%s-%03d", periodeAktif.getIdTahun(), nomorUrut);
        dataPendaftar[1] = "Menunggu";
        dataPendaftar[2] = periodeAktif.getIdPeriode();

        // Indeks 3-23 menyalin 21 kolom respons Google Forms sesuai urutannya.
        System.arraycopy(baris, 0, dataPendaftar, 3, 21);
        // Indeks 24 menyimpan catatan; indeks 25 menandai data belum tersimpan.
        dataPendaftar[24] = "";
        dataPendaftar[25] = "BARU";
        return dataPendaftar;
    }
}