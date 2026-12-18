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
import java.sql.Time;

/**
 *
 * @author Al
 */
public class modelScanQR {

    private String tokenQr;
    private String idSiswa;
    private String nis;
    private String namaLengkap;
    private String jenisKelamin;
    private String namaWali;
    private String namaKelas;
    private String statusSiswa;

    public modelScanQR() {
    }

    public modelScanQR(String tokenQr, String idSiswa, String nis, String namaLengkap, 
            String jenisKelamin, String namaWali, String namaKelas, String statusSiswa) {
        this.tokenQr = tokenQr;
        this.idSiswa = idSiswa;
        this.nis = nis;
        this.namaLengkap = namaLengkap;
        this.jenisKelamin = jenisKelamin;
        this.namaWali = namaWali;
        this.namaKelas = namaKelas;
        this.statusSiswa = statusSiswa;
    }

    public String getTokenQr() {
        return tokenQr;
    }

    public String getIdSiswa() {
        return idSiswa;
    }

    public String getNis() {
        return nis;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public String getJenisKelamin() {
        return jenisKelamin;
    }

    public String getNamaWali() {
        return namaWali;
    }

    public String getNamaKelas() {
        return namaKelas;
    }

    public String getStatusSiswa() {
        return statusSiswa;
    }

    // method untuk cari siswa berdasarkan token QR
    public modelScanQR cariSiswaByToken(String token) {
        String sql = "SELECT qr.token_qr, qr.id_siswa, s.nis, s.nama_lengkap, "
                   + "s.jenis_kelamin, s.nama_wali, s.status_siswa, "
                   + "IFNULL(k.nama_kelas, '-') AS nama_kelas "
                   + "FROM qr_siswa qr "
                   + "JOIN siswa s ON s.id_siswa = qr.id_siswa "
                   + "LEFT JOIN riwayat_kelas rk ON rk.id_siswa = s.id_siswa "
                   + "    AND rk.id_semester = (SELECT id_semester FROM semester WHERE status = 'Aktif' LIMIT 1) "
                   + "LEFT JOIN kelas k ON k.id_kelas = rk.id_kelas "
                   + "WHERE qr.token_qr = ? AND s.status_siswa = 'Aktif'";
        
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, token);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return new modelScanQR(
                    rs.getString("token_qr"),
                    rs.getString("id_siswa"),
                    rs.getString("nis"),
                    rs.getString("nama_lengkap"),
                    rs.getString("jenis_kelamin"),
                    rs.getString("nama_wali"),
                    rs.getString("nama_kelas"),
                    rs.getString("status_siswa")
                );
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", 
                    "Gagal mencari siswa: " + e.getMessage());
        }
        return null;
    }

    // method untuk ambil aturan absensi aktif
    public AturanAbsensi getAturanAbsensiAktif() {
        String sql = "SELECT aa.* FROM aturan_absensi aa "
                   + "JOIN semester s ON s.id_semester = aa.id_semester "
                   + "WHERE s.status = 'Aktif' LIMIT 1";
        
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                AturanAbsensi aturan = new AturanAbsensi();
                aturan.idAturan = rs.getString("id_aturan");
                aturan.mulaiBerangkat = rs.getTime("mulai_berangkat");
                aturan.batasMasuk = rs.getTime("batas_masuk");
                aturan.tutupBerangkat = rs.getTime("tutup_berangkat");
                aturan.jamPulang = rs.getTime("jam_pulang");
                aturan.tutupPulang = rs.getTime("tutup_pulang");
                return aturan;
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", 
                    "Gagal mengambil aturan absensi: " + e.getMessage());
        }
        return null;
    }

    // inner class untuk aturan absensi
    public static class AturanAbsensi {
        public String idAturan;
        public Time mulaiBerangkat;
        public Time batasMasuk;
        public Time tutupBerangkat;
        public Time jamPulang;
        public Time tutupPulang;
    }
}
