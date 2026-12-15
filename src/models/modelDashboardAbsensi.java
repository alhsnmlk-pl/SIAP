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
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Al
 */
public class modelDashboardAbsensi {

    private String namaKelas, namaSiswa, nis, waktuScan, jenisScan, status, metodeScan;
    private int totalSiswa, jumlahKelas, jumlahHadir, jumlahTerlambat, jumlahPulang,
            belumPulang, jumlahSakit, jumlahIzin, jumlahAlpa, hari, jumlahScan;

    public modelDashboardAbsensi() {
    }

    public modelDashboardAbsensi(String namaKelas, int totalSiswa, int jumlahHadir,
            int jumlahTerlambat, int jumlahPulang, int belumPulang,
            int jumlahSakit, int jumlahIzin, int jumlahAlpa) {
        this.namaKelas = namaKelas;
        this.totalSiswa = totalSiswa;
        this.jumlahHadir = jumlahHadir;
        this.jumlahTerlambat = jumlahTerlambat;
        this.jumlahPulang = jumlahPulang;
        this.belumPulang = belumPulang;
        this.jumlahSakit = jumlahSakit;
        this.jumlahIzin = jumlahIzin;
        this.jumlahAlpa = jumlahAlpa;
    }

    public String getNamaKelas() {
        return namaKelas;
    }

    public void setNamaKelas(String namaKelas) {
        this.namaKelas = namaKelas;
    }

    public String getNamaSiswa() {
        return namaSiswa;
    }

    public void setNamaSiswa(String namaSiswa) {
        this.namaSiswa = namaSiswa;
    }

    public String getNis() {
        return nis;
    }

    public void setNis(String nis) {
        this.nis = nis;
    }

    public String getWaktuScan() {
        return waktuScan;
    }

    public void setWaktuScan(String waktuScan) {
        this.waktuScan = waktuScan;
    }

    public String getJenisScan() {
        return jenisScan;
    }

    public void setJenisScan(String jenisScan) {
        this.jenisScan = jenisScan;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMetodeScan() {
        return metodeScan;
    }

    public void setMetodeScan(String metodeScan) {
        this.metodeScan = metodeScan;
    }

    public int getTotalSiswa() {
        return totalSiswa;
    }

    public void setTotalSiswa(int totalSiswa) {
        this.totalSiswa = totalSiswa;
    }

    public int getJumlahKelas() {
        return jumlahKelas;
    }

    public void setJumlahKelas(int jumlahKelas) {
        this.jumlahKelas = jumlahKelas;
    }

    public int getJumlahHadir() {
        return jumlahHadir;
    }

    public void setJumlahHadir(int jumlahHadir) {
        this.jumlahHadir = jumlahHadir;
    }

    public int getJumlahTerlambat() {
        return jumlahTerlambat;
    }

    public void setJumlahTerlambat(int jumlahTerlambat) {
        this.jumlahTerlambat = jumlahTerlambat;
    }

    public int getJumlahPulang() {
        return jumlahPulang;
    }

    public void setJumlahPulang(int jumlahPulang) {
        this.jumlahPulang = jumlahPulang;
    }

    public int getBelumPulang() {
        return belumPulang;
    }

    public void setBelumPulang(int belumPulang) {
        this.belumPulang = belumPulang;
    }

    public int getJumlahSakit() {
        return jumlahSakit;
    }

    public void setJumlahSakit(int jumlahSakit) {
        this.jumlahSakit = jumlahSakit;
    }

    public int getJumlahIzin() {
        return jumlahIzin;
    }

    public void setJumlahIzin(int jumlahIzin) {
        this.jumlahIzin = jumlahIzin;
    }

    public int getJumlahAlpa() {
        return jumlahAlpa;
    }

    public void setJumlahAlpa(int jumlahAlpa) {
        this.jumlahAlpa = jumlahAlpa;
    }

    public int getHari() {
        return hari;
    }

    public void setHari(int hari) {
        this.hari = hari;
    }

    public int getJumlahScan() {
        return jumlahScan;
    }

    public void setJumlahScan(int jumlahScan) {
        this.jumlahScan = jumlahScan;
    }

    // Tabel log_absensi menyimpan snapshot siswa, kelas, jenis scan, waktu, metode,
    // dan status. Trigger trg_log_absensi_berangkat membuat log saat berangkat;
    // trg_log_absensi_pulang membuat log ketika pulang pertama kali dicatat.
    //
    // Query pembuatan view mingguan:
    // CREATE OR REPLACE VIEW view_dashboard_absensi_mingguan AS
    // SELECT a.tanggal, WEEKDAY(a.tanggal) + 1 AS hari,
    //        COUNT(DISTINCT CASE WHEN a.status IN ('Hadir','Terlambat')
    //             THEN rk.id_siswa END) AS jumlah_scan
    // FROM absensi a
    // JOIN riwayat_kelas rk ON rk.id_riwayat = a.id_riwayat
    // WHERE a.tanggal BETWEEN DATE_SUB(CURDATE(), INTERVAL WEEKDAY(CURDATE()) DAY)
    //                     AND CURDATE()
    // GROUP BY a.tanggal;
    // Query view di database:
    // CREATE OR REPLACE VIEW view_dashboard_absensi_harian AS
    // SELECT CURDATE() AS tanggal, k.id_kelas, k.nama_kelas,
    //        COUNT(DISTINCT s.id_siswa) AS total_siswa,
    //        COUNT(DISTINCT CASE WHEN a.status = 'Hadir' THEN s.id_siswa END) AS jumlah_hadir,
    //        COUNT(DISTINCT CASE WHEN a.status = 'Terlambat' THEN s.id_siswa END) AS jumlah_terlambat,
    //        COUNT(DISTINCT CASE WHEN a.pulang_pada IS NOT NULL THEN s.id_siswa END) AS jumlah_pulang,
    //        COUNT(DISTINCT CASE WHEN a.status IN ('Hadir','Terlambat')
    //             AND a.pulang_pada IS NULL THEN s.id_siswa END) AS belum_pulang,
    //        COUNT(DISTINCT CASE WHEN a.status = 'Sakit' THEN s.id_siswa END) AS jumlah_sakit,
    //        COUNT(DISTINCT CASE WHEN a.status = 'Izin' THEN s.id_siswa END) AS jumlah_izin,
    //        COUNT(DISTINCT CASE WHEN a.status = 'Alpa' THEN s.id_siswa END) AS jumlah_alpa
    // FROM kelas k
    // LEFT JOIN riwayat_kelas rk ON rk.id_kelas = k.id_kelas
    // LEFT JOIN siswa s ON s.id_siswa = rk.id_siswa AND s.status_siswa = 'Aktif'
    // LEFT JOIN absensi a ON a.id_riwayat = rk.id_riwayat AND a.tanggal = CURDATE()
    // GROUP BY k.id_kelas, k.nama_kelas;
    // Mengambil ringkasan harian dan statistik status.
    public modelDashboardAbsensi tampilRingkasanHariIni() {
        String sql = "SELECT COALESCE(SUM(total_siswa), 0) AS total_siswa, "
                + "COUNT(DISTINCT CASE WHEN total_siswa > 0 THEN id_kelas END) AS jumlah_kelas, "
                + "COALESCE(SUM(jumlah_hadir), 0) AS jumlah_hadir, "
                + "COALESCE(SUM(jumlah_terlambat), 0) AS jumlah_terlambat, "
                + "COALESCE(SUM(jumlah_pulang), 0) AS jumlah_pulang, "
                + "COALESCE(SUM(belum_pulang), 0) AS belum_pulang, "
                + "COALESCE(SUM(jumlah_sakit), 0) AS jumlah_sakit, "
                + "COALESCE(SUM(jumlah_izin), 0) AS jumlah_izin, "
                + "COALESCE(SUM(jumlah_alpa), 0) AS jumlah_alpa "
                + "FROM view_dashboard_absensi_harian";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                modelDashboardAbsensi ringkasan = new modelDashboardAbsensi();
                ringkasan.setTotalSiswa(rs.getInt("total_siswa"));
                ringkasan.setJumlahKelas(rs.getInt("jumlah_kelas"));
                ringkasan.setJumlahHadir(rs.getInt("jumlah_hadir"));
                ringkasan.setJumlahTerlambat(rs.getInt("jumlah_terlambat"));
                ringkasan.setJumlahPulang(rs.getInt("jumlah_pulang"));
                ringkasan.setBelumPulang(rs.getInt("belum_pulang"));
                ringkasan.setJumlahSakit(rs.getInt("jumlah_sakit"));
                ringkasan.setJumlahIzin(rs.getInt("jumlah_izin"));
                ringkasan.setJumlahAlpa(rs.getInt("jumlah_alpa"));
                return ringkasan;
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal",
                    "Gagal menampilkan ringkasan dashboard absensi: " + e.getMessage());
        }
        return new modelDashboardAbsensi();
    }

    // Mengambil data kehadiran tiap kelas hari ini.
    public List<modelDashboardAbsensi> tampilKehadiranPerKelas() {
        List<modelDashboardAbsensi> daftar = new ArrayList<>();
        String sql = "SELECT nama_kelas, total_siswa, jumlah_hadir, jumlah_terlambat, "
                + "jumlah_pulang, belum_pulang, jumlah_sakit, jumlah_izin, jumlah_alpa "
                + "FROM view_dashboard_absensi_harian ORDER BY nama_kelas ASC";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                modelDashboardAbsensi data = new modelDashboardAbsensi(
                        rs.getString("nama_kelas"),
                        rs.getInt("total_siswa"),
                        rs.getInt("jumlah_hadir"),
                        rs.getInt("jumlah_terlambat"),
                        rs.getInt("jumlah_pulang"),
                        rs.getInt("belum_pulang"),
                        rs.getInt("jumlah_sakit"),
                        rs.getInt("jumlah_izin"),
                        rs.getInt("jumlah_alpa"));
                daftar.add(data);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal",
                    "Gagal menampilkan kehadiran per kelas: " + e.getMessage());
        }
        return daftar;
    }

    // Mengambil statistik hari aktif pada minggu berjalan.
    public List<modelDashboardAbsensi> tampilKehadiranMingguan() {
        List<modelDashboardAbsensi> daftar = new ArrayList<>();
        String sql = "SELECT hari, jumlah_scan FROM view_dashboard_absensi_mingguan "
                + "ORDER BY hari ASC";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                modelDashboardAbsensi data = new modelDashboardAbsensi();
                data.setHari(rs.getInt("hari"));
                data.setJumlahScan(rs.getInt("jumlah_scan"));
                daftar.add(data);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal",
                    "Gagal menampilkan analitik mingguan: " + e.getMessage());
        }
        return daftar;
    }

    // Mengambil scan terbaru dari log_absensi
    public List<modelDashboardAbsensi> tampilLogAbsensiTerbaru() {
        List<modelDashboardAbsensi> daftar = new ArrayList<>();
        String sql = "SELECT nis, nama_lengkap, nama_kelas, jenis_scan, waktu_scan, "
                + "metode_scan, status FROM log_absensi "
                + "ORDER BY waktu_scan DESC LIMIT 2";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                modelDashboardAbsensi data = new modelDashboardAbsensi();
                data.setNis(rs.getString("nis"));
                data.setNamaSiswa(rs.getString("nama_lengkap"));
                data.setNamaKelas(rs.getString("nama_kelas"));
                data.setJenisScan(rs.getString("jenis_scan"));
                data.setWaktuScan(rs.getString("waktu_scan"));
                data.setMetodeScan(rs.getString("metode_scan"));
                data.setStatus(rs.getString("status"));
                daftar.add(data);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal",
                    "Gagal menampilkan log absensi terbaru: " + e.getMessage());
        }
        return daftar;
    }
}
