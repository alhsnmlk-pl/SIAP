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

public class GoogleFormsServices {

    // method untuk test apakah link spreadsheet bisa dibuka atau tidak
    public boolean ujiKoneksiSpreadsheet(String linkSpreadsheet) {
        HttpURLConnection koneksi = null;
        
        try {
            // validasi link spreadsheet apakah format nya benar
            boolean linkValid = cekFormatLinkSpreadsheet(linkSpreadsheet);
            if (linkValid == false) {
                return false;
            }
            
            // ambil id spreadsheet dari link
            String idSpreadsheet = ambilIdSpreadsheet(linkSpreadsheet);
            if (idSpreadsheet == null) {
                return false;
            }
            
            // buat url untuk download csv
            String urlCsv = buatUrlCsv(idSpreadsheet);
            URL alamatCsv = new URL(urlCsv);
            
            // coba buka koneksi ke url csv
            koneksi = (HttpURLConnection) alamatCsv.openConnection();
            koneksi.setRequestMethod("GET");
            koneksi.setConnectTimeout(15000);
            koneksi.setReadTimeout(15000);
            koneksi.setRequestProperty("Accept", "text/csv");
            
            // ambil response code dari server
            int kodeResponse = koneksi.getResponseCode();
            
            // kalau response code 200 berarti berhasil
            if (kodeResponse == HttpURLConnection.HTTP_OK) {
                return true;
            } else {
                return false;
            }
            
        } catch (Exception e) {
            // kalau ada error return false
            return false;
        } finally {
            // tutup koneksi kalau masih terbuka
            if (koneksi != null) {
                koneksi.disconnect();
            }
        }
    }

    // method untuk ambil data pendaftar dari google spreadsheet
    public List<String[]> ambilDataPendaftar() {
        HttpURLConnection koneksi = null;

        try {
            // cari periode ppdb yang statusnya buka
            modelPeriodePPDB periodeAktif = cariPeriodeAktif();
            if (periodeAktif == null) {
                return null;
            }
            
            // ambil id spreadsheet dari link periode aktif
            String idSpreadsheet = ambilIdSpreadsheet(periodeAktif.getLinkSpreadsheet());
            if (idSpreadsheet == null) {
                return null;
            }

            // buat url untuk download csv
            String urlCsv = buatUrlCsv(idSpreadsheet);
            URL alamatCsv = new URL(urlCsv);

            // buka koneksi ke google spreadsheet
            koneksi = (HttpURLConnection) alamatCsv.openConnection();
            koneksi.setRequestMethod("GET");
            koneksi.setConnectTimeout(15000);
            koneksi.setReadTimeout(30000);
            koneksi.setRequestProperty("Accept", "text/csv");

            // cek apakah koneksi berhasil
            int kodeResponse = koneksi.getResponseCode();
            if (kodeResponse != HttpURLConnection.HTTP_OK) {
                return null;
            }

            // baca file csv dari spreadsheet
            List<String[]> daftarPendaftar = bacaCsvDariSpreadsheet(koneksi, periodeAktif);
            if (daftarPendaftar == null) {
                return null;
            }

            // ambil status pendaftar yang sudah tersimpan di database
            List<modelPendaftar> statusTersimpan = new modelPendaftar().tampilStatusPendaftar(periodeAktif.getIdPeriode());
            if (statusTersimpan == null) {
                return null;
            }

            // update status pendaftar dari database ke list yang baru
            updateStatusDariDatabase(daftarPendaftar, statusTersimpan);

            // return list data pendaftar
            return daftarPendaftar;
            
        } catch (Exception e) {
            // kalau ada error return null
            return null;
        } finally {
            // tutup koneksi kalau masih terbuka
            if (koneksi != null) {
                koneksi.disconnect();
            }
        }
    }

    // method untuk cari periode ppdb yang statusnya buka
    private modelPeriodePPDB cariPeriodeAktif() {
        List<modelPeriodePPDB> periodeTerbuka = new modelPeriodePPDB().tampilPeriodeAktif();
        if (periodeTerbuka.size() != 1) {
            return null;
        }
        modelPeriodePPDB periode = periodeTerbuka.get(0);
        String link = periode.getLinkSpreadsheet();
        return link == null || link.trim().isEmpty() ? null : periode;
    }

    // method untuk validasi format link spreadsheet
    private boolean cekFormatLinkSpreadsheet(String linkSpreadsheet) {
        try {
            // ubah link jadi uri
            URI uri = new URI(linkSpreadsheet);
            
            // cek apakah protokol nya https
            String protokol = uri.getScheme();
            if (protokol.equalsIgnoreCase("https") == false) {
                return false;
            }
            
            // cek apakah host nya docs.google.com
            String host = uri.getHost();
            if (host.equalsIgnoreCase("docs.google.com") == false) {
                return false;
            }
            
            // cek apakah path nya valid
            String path = uri.getPath();
            String[] bagianPath = path.split("/");
            
            // path harus punya minimal 4 bagian
            if (bagianPath.length < 4) {
                return false;
            }
            
            // bagian 1 harus spreadsheets
            if (bagianPath[1].equals("spreadsheets") == false) {
                return false;
            }
            
            // bagian 2 harus d
            if (bagianPath[2].equals("d") == false) {
                return false;
            }
            
            // kalau semua validasi lolos return true
            return true;
            
        } catch (Exception e) {
            // kalau ada error return false
            return false;
        }
    }

    // method untuk ambil id spreadsheet dari link
    private String ambilIdSpreadsheet(String linkSpreadsheet) {
        try {
            // ubah link jadi uri
            URI uri = new URI(linkSpreadsheet);
            
            // ambil path dari uri
            String path = uri.getPath();
            
            // pecah path jadi array berdasarkan /
            String[] bagianPath = path.split("/");
            
            // cek apakah punya minimal 4 bagian
            if (bagianPath.length < 4) {
                return null;
            }
            
            // id spreadsheet ada di bagian ke 3
            String idSpreadsheet = bagianPath[3];
            
            // return id spreadsheet
            return idSpreadsheet;
            
        } catch (Exception e) {
            // kalau ada error return null
            return null;
        }
    }

    // method untuk buat url csv dari id spreadsheet
    private String buatUrlCsv(String idSpreadsheet) {
        // format url untuk download csv dari google spreadsheet
        String urlCsv = "https://docs.google.com/spreadsheets/d/" + idSpreadsheet + "/export?format=csv";
        return urlCsv;
    }

    // method untuk baca csv dari koneksi spreadsheet
    private List<String[]> bacaCsvDariSpreadsheet(HttpURLConnection koneksi, modelPeriodePPDB periodeAktif) {
        try {
            // buat list untuk nyimpen data pendaftar
            List<String[]> daftarPendaftar = new ArrayList<>();
            
            // buat csv reader untuk baca file csv
            InputStreamReader streamReader = new InputStreamReader(koneksi.getInputStream(), StandardCharsets.UTF_8);
            CSVReader csvReader = new CSVReader(streamReader);
            
            // skip baris pertama karena itu header
            csvReader.readNext();
            
            Set<String> nisnSudahDiproses = new HashSet<>();
            
            // baca csv baris per baris
            String[] baris = csvReader.readNext();
            while (baris != null) {
                // cek apakah baris punya minimal 21 kolom
                if (baris.length < 21) {
                    baris = csvReader.readNext();
                    continue;
                }
                
                String nama = baris[1].trim();
                String nisn = baris[2].trim();
                if (nama.isEmpty() || !nisn.matches("\\d{10}") || !nisnSudahDiproses.add(nisn)) {
                    baris = csvReader.readNext();
                    continue;
                }
                // ubah baris csv jadi array data pendaftar
                String[] dataPendaftar = buatDataPendaftar(baris, periodeAktif);
                
                // tambahin ke list
                daftarPendaftar.add(dataPendaftar);
                
                // baca baris selanjutnya
                baris = csvReader.readNext();
            }
            
            // tutup csv reader
            csvReader.close();
            
            // return list data pendaftar
            return daftarPendaftar;
            
        } catch (Exception e) {
            // kalau ada error return null
            return null;
        }
    }

    // method untuk buat array data pendaftar dari baris csv
    private String[] buatDataPendaftar(String[] barisCsv, modelPeriodePPDB periodeAktif) {
        // buat array dengan 26 elemen
        String[] dataPendaftar = new String[26];
        
        // index 0 untuk nomor pendaftaran
        String tahun = periodeAktif.getNamaTahun();
        String nomorDaftar = String.format("PPDB-%s-%s", tahun, barisCsv[2].trim());
        dataPendaftar[0] = nomorDaftar;
        
        // index 1 untuk status awal
        dataPendaftar[1] = "Menunggu";
        
        // index 2 untuk id periode
        dataPendaftar[2] = periodeAktif.getIdPeriode();
        
        // index 3 sampai 23 untuk data dari google form
        for (int i = 0; i < 21; i++) {
            dataPendaftar[i + 3] = barisCsv[i];
        }
        
        // index 24 untuk catatan verifikasi
        dataPendaftar[24] = "";
        
        // index 25 untuk penanda data baru
        dataPendaftar[25] = "BARU";
        
        // return array data pendaftar
        return dataPendaftar;
    }

    // method untuk update status dari database ke data pendaftar baru
    private void updateStatusDariDatabase(List<String[]> daftarPendaftar, List<modelPendaftar> statusTersimpan) {
        Map<String, modelPendaftar> statusPerNisn = new HashMap<>();
        for (modelPendaftar tersimpan : statusTersimpan) {
            if (tersimpan.getNisn() != null) {
                statusPerNisn.put(tersimpan.getNisn().trim(), tersimpan);
            }
        }
        for (String[] pendaftar : daftarPendaftar) {
            modelPendaftar tersimpan = statusPerNisn.get(pendaftar[5].trim());
            if (tersimpan != null) {
                // Pertahankan nomor lama untuk pendaftar yang sudah tercatat.
                pendaftar[0] = tersimpan.getNoDaftar();
                pendaftar[1] = tersimpan.getStatus();
                pendaftar[24] = tersimpan.getCatatanVerifikasi() == null
                        ? "" : tersimpan.getCatatanVerifikasi();
                pendaftar[25] = "TERSIMPAN";
            }
        }
    }
}
