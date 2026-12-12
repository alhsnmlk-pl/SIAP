/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import config.koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 *
 * @author Al
 */
public class modelPendaftar {

    private String idPendaftar, noDaftar, tanggalDaftar, nisn, namaLengkap, jenisKelamin,
            tempatLahir, tanggalLahir, agama, anakKe, jumlahSaudara, alamat, status,
            catatanVerifikasi, diverifikasiPada, idPeriode, namaSekolah, alamatSekolah,
            namaIbu, namaBapak, pendidikanIbu, pendidikanBapak, pekerjaanIbu, pekerjaanBapak,
            penghasilan, noTeleponOrangTua, alamatOrangTua, diverifikasiOleh;

    public modelPendaftar() {
    }

    public modelPendaftar(String idPendaftar, String noDaftar, String tanggalDaftar, String nisn, String namaLengkap, String jenisKelamin,
            String tempatLahir, String tanggalLahir, String agama, String anakKe, String jumlahSaudara, String alamat, String status,
            String catatanVerifikasi, String diverifikasiPada, String idPeriode, String namaSekolah, String alamatSekolah,
            String namaIbu, String namaBapak, String pendidikanIbu, String pendidikanBapak, String pekerjaanIbu, String pekerjaanBapak,
            String penghasilan, String noTeleponOrangTua, String alamatOrangTua, String diverifikasiOleh) {
        this.idPendaftar = idPendaftar;
        this.noDaftar = noDaftar;
        this.tanggalDaftar = tanggalDaftar;
        this.nisn = nisn;
        this.namaLengkap = namaLengkap;
        this.jenisKelamin = jenisKelamin;
        this.tempatLahir = tempatLahir;
        this.tanggalLahir = tanggalLahir;
        this.agama = agama;
        this.anakKe = anakKe;
        this.jumlahSaudara = jumlahSaudara;
        this.alamat = alamat;
        this.status = status;
        this.catatanVerifikasi = catatanVerifikasi;
        this.diverifikasiPada = diverifikasiPada;
        this.idPeriode = idPeriode;
        this.namaSekolah = namaSekolah;
        this.alamatSekolah = alamatSekolah;
        this.namaIbu = namaIbu;
        this.namaBapak = namaBapak;
        this.pendidikanIbu = pendidikanIbu;
        this.pendidikanBapak = pendidikanBapak;
        this.pekerjaanIbu = pekerjaanIbu;
        this.pekerjaanBapak = pekerjaanBapak;
        this.penghasilan = penghasilan;
        this.noTeleponOrangTua = noTeleponOrangTua;
        this.alamatOrangTua = alamatOrangTua;
        this.diverifikasiOleh = diverifikasiOleh;
    }
    
    

    public String getIdPendaftar() {
        return idPendaftar;
    }

    public void setIdPendaftar() {
        this.idPendaftar =  UUID.randomUUID().toString();
    }

    public void setIdPendaftar(String idPendaftar) {
        this.idPendaftar = idPendaftar;
    }

    public String getNoDaftar() {
        return noDaftar;
    }

    public void setNoDaftar(String noDaftar) {
        this.noDaftar = noDaftar;
    }

    public String getTanggalDaftar() {
        return tanggalDaftar;
    }

    public void setTanggalDaftar(String tanggalDaftar) {
        this.tanggalDaftar = tanggalDaftar;
    }

    public String getNisn() {
        return nisn;
    }

    public void setNisn(String nisn) {
        this.nisn = nisn;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public void setNamaLengkap(String namaLengkap) {
        this.namaLengkap = namaLengkap;
    }

    public String getJenisKelamin() {
        return jenisKelamin;
    }

    public void setJenisKelamin(String jenisKelamin) {
        this.jenisKelamin = jenisKelamin;
    }

    public String getTempatLahir() {
        return tempatLahir;
    }

    public void setTempatLahir(String tempatLahir) {
        this.tempatLahir = tempatLahir;
    }

    public String getTanggalLahir() {
        return tanggalLahir;
    }

    public void setTanggalLahir(String tanggalLahir) {
        this.tanggalLahir = tanggalLahir;
    }

    public String getAgama() {
        return agama;
    }

    public void setAgama(String agama) {
        this.agama = agama;
    }

    public String getAnakKe() {
        return anakKe;
    }

    public void setAnakKe(String anakKe) {
        this.anakKe = anakKe;
    }

    public String getJumlahSaudara() {
        return jumlahSaudara;
    }

    public void setJumlahSaudara(String jumlahSaudara) {
        this.jumlahSaudara = jumlahSaudara;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCatatanVerifikasi() {
        return catatanVerifikasi;
    }

    public void setCatatanVerifikasi(String catatanVerifikasi) {
        this.catatanVerifikasi = catatanVerifikasi;
    }

    public String getDiverifikasiPada() {
        return diverifikasiPada;
    }

    public void setDiverifikasiPada(String diverifikasiPada) {
        this.diverifikasiPada = diverifikasiPada;
    }

    public String getIdPeriode() {
        return idPeriode;
    }

    public void setIdPeriode(String idPeriode) {
        this.idPeriode = idPeriode;
    }

    public String getNamaSekolah() {
        return namaSekolah;
    }

    public void setNamaSekolah(String namaSekolah) {
        this.namaSekolah = namaSekolah;
    }

    public String getAlamatSekolah() {
        return alamatSekolah;
    }

    public void setAlamatSekolah(String alamatSekolah) {
        this.alamatSekolah = alamatSekolah;
    }

    public String getNamaIbu() {
        return namaIbu;
    }

    public void setNamaIbu(String namaIbu) {
        this.namaIbu = namaIbu;
    }

    public String getNamaBapak() {
        return namaBapak;
    }

    public void setNamaBapak(String namaBapak) {
        this.namaBapak = namaBapak;
    }

    public String getPendidikanIbu() {
        return pendidikanIbu;
    }

    public void setPendidikanIbu(String pendidikanIbu) {
        this.pendidikanIbu = pendidikanIbu;
    }

    public String getPendidikanBapak() {
        return pendidikanBapak;
    }

    public void setPendidikanBapak(String pendidikanBapak) {
        this.pendidikanBapak = pendidikanBapak;
    }

    public String getPekerjaanIbu() {
        return pekerjaanIbu;
    }

    public void setPekerjaanIbu(String pekerjaanIbu) {
        this.pekerjaanIbu = pekerjaanIbu;
    }

    public String getPekerjaanBapak() {
        return pekerjaanBapak;
    }

    public void setPekerjaanBapak(String pekerjaanBapak) {
        this.pekerjaanBapak = pekerjaanBapak;
    }

    public String getPenghasilan() {
        return penghasilan;
    }

    public void setPenghasilan(String penghasilan) {
        this.penghasilan = penghasilan;
    }

    public String getNoTeleponOrangTua() {
        return noTeleponOrangTua;
    }

    public void setNoTeleponOrangTua(String noTeleponOrangTua) {
        this.noTeleponOrangTua = noTeleponOrangTua;
    }

    public String getAlamatOrangTua() {
        return alamatOrangTua;
    }

    public void setAlamatOrangTua(String alamatOrangTua) {
        this.alamatOrangTua = alamatOrangTua;
    }

    public String getDiverifikasiOleh() {
        return diverifikasiOleh;
    }

    public void setDiverifikasiOleh(String diverifikasiOleh) {
        this.diverifikasiOleh = diverifikasiOleh;
    }
    
    // Menyimpan seluruh data pendaftar baru ke database.
    public boolean tambah() {
        try {
            // Ubah format tanggal dari Google Forms ke format tanggal database.
            SimpleDateFormat formatGoogle = new SimpleDateFormat("M/d/yyyy h:mm:ss", Locale.US);
            Date tanggal = formatGoogle.parse(tanggalDaftar);
            String tanggalDatabase = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(tanggal);

            String tanggalLahirDatabase = null;
            if (tanggalLahir != null && !tanggalLahir.trim().isEmpty()) {
                Date tanggalLahirGoogle= new SimpleDateFormat("M/d/yyyy", Locale.US).parse(tanggalLahir);
                tanggalLahirDatabase = new SimpleDateFormat("yyyy-MM-dd").format(tanggalLahirGoogle);
            }

            // Ubah jenis kelamin menjadi nilai enum yang digunakan database.
            if ("Laki-laki".equalsIgnoreCase(jenisKelamin)) {
                jenisKelamin = "L";
            } else if ("Perempuan".equalsIgnoreCase(jenisKelamin)) {
                jenisKelamin = "P";
            }

            // Buat ID baru sebelum menjalankan INSERT.
            setIdPendaftar();

            // Masukkan data formulir, orang tua, sekolah, status, dan catatan.
            String sql = "INSERT INTO pendaftar "
                    + "(id_pendaftar, no_daftar, tanggal_daftar, nisn, nama_lengkap, "
                    + "jenis_kelamin, tempat_lahir, tanggal_lahir, agama, anak_ke, "
                    + "jumlah_saudara, alamat, status, catatan_verifikasi, "
                    + "diverifikasi_pada, id_periode, nama_sekolah, alamat_sekolah, "
                    + "nama_ibu, nama_bapak, pendidikan_ibu, pendidikan_bapak, "
                    + "pekerjaan_ibu, pekerjaan_bapak, penghasilan, "
                    + "no_telepon_orang_tua, alamat_orang_tua) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, "
                    + "CURRENT_TIMESTAMP, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            // Isi parameter sesuai urutan kolom pada query INSERT.
            ps.setString(1, idPendaftar);
            ps.setString(2, noDaftar);
            ps.setString(3, tanggalDatabase);
            ps.setString(4, nisn);
            ps.setString(5, namaLengkap);
            ps.setString(6, jenisKelamin);
            ps.setString(7, tempatLahir);
            ps.setString(8, tanggalLahirDatabase);
            ps.setString(9, agama);
            if (anakKe == null || anakKe.trim().isEmpty()) {
                ps.setString(10, null);
            } else {
                ps.setString(10, anakKe);
            }
            if (jumlahSaudara == null || jumlahSaudara.trim().isEmpty()) {
                ps.setString(11, null);
            } else {
                ps.setString(11, jumlahSaudara);
            }
            ps.setString(12, alamat);
            ps.setString(13, status);
            ps.setString(14, catatanVerifikasi);
            ps.setString(15, idPeriode);
            ps.setString(16, namaSekolah);
            ps.setString(17, alamatSekolah);
            ps.setString(18, namaIbu);
            ps.setString(19, namaBapak);
            ps.setString(20, pendidikanIbu);
            ps.setString(21, pendidikanBapak);
            ps.setString(22, pekerjaanIbu);
            ps.setString(23, pekerjaanBapak);
            ps.setString(24, penghasilan);
            ps.setString(25, noTeleponOrangTua);
            ps.setString(26, alamatOrangTua);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menambah data pendaftar: " + e.getMessage());
            return false;
        }
    }

    // Memperbarui hanya status dan catatan verifikasi pendaftar.
    public boolean ubah() {
        String sql = "UPDATE pendaftar SET status = ?, catatan_verifikasi = ?, "
                + "diverifikasi_pada = CURRENT_TIMESTAMP "
                + "WHERE no_daftar = ? AND id_periode = ?";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            // Data formulir lainnya tidak diubah setelah pendaftar disimpan.
            // Cocokkan data menggunakan nomor pendaftaran dan periode.
            ps.setString(1, status);
            ps.setString(2, catatanVerifikasi);
            ps.setString(3, noDaftar);
            ps.setString(4, idPeriode);
            if (ps.executeUpdate() == 0) {
                views.dialog.info.ModalWarning.showWarning(
                        null, "Peringatan", "Data pendaftar belum tersimpan");
                return false;
            }
            return true;
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal mengubah data pendaftar: " + e.getMessage());
            return false;
        }
    }

    // Query view:
    // CREATE OR REPLACE VIEW view_data_pendaftar AS
    // SELECT id_pendaftar, no_daftar, tanggal_daftar, nisn, nama_lengkap,
    //        jenis_kelamin, tempat_lahir, tanggal_lahir, agama, anak_ke,
    //        jumlah_saudara, alamat, status, catatan_verifikasi, diverifikasi_pada,
    //        id_periode, diverifikasi_oleh, nama_sekolah, alamat_sekolah,
    //        nama_ibu, nama_bapak, pendidikan_ibu, pendidikan_bapak,
    //        pekerjaan_ibu, pekerjaan_bapak, penghasilan, no_telepon_orang_tua,
    //        alamat_orang_tua
    // FROM pendaftar;
    // Mengambil status dan catatan untuk semua pendaftar pada satu periode.
    public List<modelPendaftar> tampilStatusPendaftar(String idPeriode) {
        List<modelPendaftar> statusPendaftar = new ArrayList<>();
        
        String sql
                = "SELECT no_daftar, status, catatan_verifikasi "
                + "FROM view_data_pendaftar WHERE id_periode = ?";

        try {
            Connection conn = koneksi.getConnection();


            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idPeriode);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                modelPendaftar pendaftar = new modelPendaftar();
                pendaftar.setNoDaftar(rs.getString("no_daftar"));
                pendaftar.setStatus(rs.getString("status"));
                String catatan = rs.getString("catatan_verifikasi");
                if (catatan == null) {
                    catatan = "";
                }
                pendaftar.setCatatanVerifikasi(catatan);
                statusPendaftar.add(pendaftar);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal mengambil status pendaftar: " + e.getMessage());
            return null;
        }

        return statusPendaftar;
    }

    // Query view:
    // CREATE OR REPLACE VIEW view_pendaftar_belum_ditempatkan AS
    // SELECT p.id_pendaftar, p.no_daftar, p.nisn, p.nama_lengkap,
    //        p.jenis_kelamin, p.alamat, p.nama_ibu, p.nama_bapak,
    //        p.nama_sekolah, p.status
    // FROM pendaftar p
    // JOIN periode_ppdb pp ON pp.id_periode = p.id_periode
    // LEFT JOIN siswa s ON s.id_pendaftar = p.id_pendaftar
    // WHERE p.status = 'Diterima' AND pp.status = 'Buka'
    //   AND s.id_siswa IS NULL;
    // Mengambil pendaftar diterima pada periode yang masih dibuka dan belum menjadi siswa.
    public List<modelPendaftar> tampilDiterimaBelumDitempatkan() {
        
        // siapkan daftar kosong untuk menampung pendaftar yang ditemukan
        List<modelPendaftar> daftar = new ArrayList<>();
        
        String sql = "SELECT * FROM view_pendaftar_belum_ditempatkan "
                + "ORDER BY nama_lengkap ASC";

        // jalankan query view lalu ubah setiap baris hasil menjadi objek pendaftar
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                modelPendaftar pendaftar = new modelPendaftar();
                pendaftar.setIdPendaftar(rs.getString("id_pendaftar"));
                pendaftar.setNoDaftar(rs.getString("no_daftar"));
                pendaftar.setNisn(rs.getString("nisn"));
                pendaftar.setNamaLengkap(rs.getString("nama_lengkap"));
                pendaftar.setJenisKelamin(rs.getString("jenis_kelamin"));
                pendaftar.setAlamat(rs.getString("alamat"));
                pendaftar.setNamaIbu(rs.getString("nama_ibu"));
                pendaftar.setNamaBapak(rs.getString("nama_bapak"));
                pendaftar.setNamaSekolah(rs.getString("nama_sekolah"));
                pendaftar.setStatus(rs.getString("status"));
                daftar.add(pendaftar);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(
                    null, "Gagal", "Gagal menampilkan pendaftar diterima: " + e.getMessage());
        }

        return daftar;
    }

    

    
    
    
}