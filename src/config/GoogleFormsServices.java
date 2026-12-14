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
        // ambil semua periode dari database
        List<modelPeriodePPDB> semuaPeriode = new modelPeriodePPDB().tampilsemua();
        
        // looping semua periode
        for (int i = 0; i < semuaPeriode.size(); i++) {
            modelPeriodePPDB periode = semuaPeriode.get(i);
            
            // cek apakah status periode buka
            String status = periode.getStatus();
            if (status.equalsIgnoreCase("Buka") == false) {
                continue;
            }
            
            // cek apakah link spreadsheet ada
            String link = periode.getLinkSpreadsheet();
            if (link == null) {
                continue;
            }
            
            // cek apakah link spreadsheet tidak kosong
            if (link.trim().isEmpty() == true) {
                continue;
            }
            
            // cek apakah nama tahun ada
            if (periode.getNamaTahun() == null) {
                continue;
            }
            
            // kalau semua validasi lolos return periode ini
            return periode;
        }
        
        // kalau tidak ada periode yang buka return null
        return null;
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
            
            // variable untuk hitung nomor urut pendaftar
            int nomorUrut = 0;
            
            // baca csv baris per baris
            String[] baris = csvReader.readNext();
            while (baris != null) {
                // cek apakah baris punya minimal 21 kolom
                if (baris.length < 21) {
                    baris = csvReader.readNext();
                    continue;
                }
                
                // cek apakah kolom ke 2 tidak kosong
                String kolom2 = baris[1].trim();
                if (kolom2.isEmpty() == true) {
                    baris = csvReader.readNext();
                    continue;
                }
                
                // tambah nomor urut
                nomorUrut = nomorUrut + 1;
                
                // ubah baris csv jadi array data pendaftar
                String[] dataPendaftar = buatDataPendaftar(baris, nomorUrut, periodeAktif);
                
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
    private String[] buatDataPendaftar(String[] barisCsv, int nomorUrut, modelPeriodePPDB periodeAktif) {
        // buat array dengan 26 elemen
        String[] dataPendaftar = new String[26];
        
        // index 0 untuk nomor pendaftaran
        String tahun = periodeAktif.getNamaTahun();
        String nomorDaftar = String.format("PPDB-%s-%03d", tahun, nomorUrut);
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
        // looping semua data pendaftar baru
        for (int i = 0; i < daftarPendaftar.size(); i++) {
            String[] pendaftar = daftarPendaftar.get(i);
            
            // ambil nomor daftar dari array
            String nomorDaftar = pendaftar[0];
            
            // looping status yang tersimpan di database
            for (int j = 0; j < statusTersimpan.size(); j++) {
                modelPendaftar tersimpan = statusTersimpan.get(j);
                
                // bandingkan nomor daftar
                if (tersimpan.getNoDaftar().equals(nomorDaftar) == true) {
                    // update status dari database
                    pendaftar[1] = tersimpan.getStatus();
                    
                    // update catatan verifikasi dari database
                    pendaftar[24] = tersimpan.getCatatanVerifikasi();
                    
                    // ubah penanda jadi tersimpan
                    pendaftar[25] = "TERSIMPAN";
                    
                    // keluar dari loop karena sudah ketemu
                    break;
                }
            }
        }
    }
}
