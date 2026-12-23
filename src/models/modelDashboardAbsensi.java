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

    // Mengambil ringkasan harian dan statistik status dari view
    // Menggunakan view: view_dashboard_absensi_harian
    //
    // CREATE OR REPLACE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `view_dashboard_absensi_harian` AS select `k`.`id_kelas` AS `id_kelas`,`k`.`nama_kelas` AS `nama_kelas`,count(distinct case when `s`.`status_siswa` = 'Aktif' then `s`.`id_siswa` end) AS `total_siswa`,sum(case when `a`.`status` = 'Hadir' and cast(`a`.`berangkat_pada` as date) = curdate() then 1 else 0 end) AS `jumlah_hadir`,sum(case when `a`.`status` = 'Terlambat' and cast(`a`.`berangkat_pada` as date) = curdate() then 1 else 0 end) AS `jumlah_terlambat`,sum(case when `a`.`pulang_pada` is not null and cast(`a`.`pulang_pada` as date) = curdate() then 1 else 0 end) AS `jumlah_pulang`,sum(case when `a`.`berangkat_pada` is not null and `a`.`pulang_pada` is null and cast(`a`.`berangkat_pada` as date) = curdate() then 1 else 0 end) AS `belum_pulang`,sum(case when `a`.`status` = 'Sakit' and `a`.`tanggal` = curdate() then 1 else 0 end) AS `jumlah_sakit`,sum(case when `a`.`status` = 'Izin' and `a`.`tanggal` = curdate() then 1 else 0 end) AS `jumlah_izin`,sum(case when `a`.`status` = 'Alpa' and `a`.`tanggal` = curdate() then 1 else 0 end) AS `jumlah_alpa` from (((`db_siap`.`kelas` `k` left join `db_siap`.`riwayat_kelas` `rk` on(`rk`.`id_kelas` = `k`.`id_kelas` and `rk`.`id_semester` = (select `db_siap`.`semester`.`id_semester` from `db_siap`.`semester` where `db_siap`.`semester`.`status` = 'Aktif' limit 1))) left join `db_siap`.`siswa` `s` on(`s`.`id_siswa` = `rk`.`id_siswa`)) left join `db_siap`.`absensi` `a` on(`a`.`id_riwayat` = `rk`.`id_riwayat` and `a`.`tanggal` = curdate() and `s`.`status_siswa` = 'Aktif')) group by `k`.`id_kelas`,`k`.`nama_kelas`
    public modelDashboardAbsensi tampilRingkasanHariIni() {
        String sql = "SELECT " +
                "COALESCE(SUM(total_siswa), 0) AS total_siswa, " +
                "COUNT(DISTINCT CASE WHEN total_siswa > 0 THEN id_kelas END) AS jumlah_kelas, " +
                "COALESCE(SUM(jumlah_hadir), 0) AS jumlah_hadir, " +
                "COALESCE(SUM(jumlah_terlambat), 0) AS jumlah_terlambat, " +
                "COALESCE(SUM(jumlah_pulang), 0) AS jumlah_pulang, " +
                "COALESCE(SUM(belum_pulang), 0) AS belum_pulang, " +
                "COALESCE(SUM(jumlah_sakit), 0) AS jumlah_sakit, " +
                "COALESCE(SUM(jumlah_izin), 0) AS jumlah_izin, " +
                "COALESCE(SUM(jumlah_alpa), 0) AS jumlah_alpa " +
                "FROM view_dashboard_absensi_harian";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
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
                    "Gagal menampilkan ringkasan dashboard absensi: " + models.DatabaseErrorLogger.pesanAman(e));
        }
        return new modelDashboardAbsensi();
    }

    // Mengambil data kehadiran tiap kelas hari ini dari view
    // Menggunakan view: view_dashboard_absensi_harian (definisi sama seperti di atas)
    public List<modelDashboardAbsensi> tampilKehadiranPerKelas() {
        List<modelDashboardAbsensi> daftar = new ArrayList<>();
        String sql = "SELECT nama_kelas, total_siswa, jumlah_hadir, jumlah_terlambat, " +
                "jumlah_pulang, belum_pulang, jumlah_sakit, jumlah_izin, jumlah_alpa " +
                "FROM view_dashboard_absensi_harian " +
                "ORDER BY nama_kelas ASC";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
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
                    "Gagal menampilkan kehadiran per kelas: " + models.DatabaseErrorLogger.pesanAman(e));
        }
        return daftar;
    }

    // Mengambil statistik hari aktif pada minggu berjalan dari view
    // Menggunakan view: view_dashboard_absensi_mingguan
    //
    // CREATE OR REPLACE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `view_dashboard_absensi_mingguan` AS select weekday(`la`.`waktu_scan`) + 1 AS `hari`,count(distinct `la`.`id_siswa`) AS `jumlah_scan` from `db_siap`.`log_absensi` `la` join `db_siap`.`siswa` `s` on `s`.`id_siswa` = `la`.`id_siswa` and `s`.`status_siswa` = 'Aktif' where `la`.`waktu_scan` >= curdate() - interval weekday(curdate()) day and `la`.`waktu_scan` < curdate() + interval 1 day and `la`.`jenis_scan` = 'Berangkat' group by weekday(`la`.`waktu_scan`) order by weekday(`la`.`waktu_scan`)
    public List<modelDashboardAbsensi> tampilKehadiranMingguan() {
        List<modelDashboardAbsensi> daftar = new ArrayList<>();
        String sql = "SELECT hari, jumlah_scan " +
                "FROM view_dashboard_absensi_mingguan " +
                "ORDER BY hari ASC";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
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
                    "Gagal menampilkan analitik mingguan: " + models.DatabaseErrorLogger.pesanAman(e));
        }
        return daftar;
    }

    // Mengambil log absensi terbaru (scan terbaru)
    // Menggunakan model log yang otomatis terisi oleh database trigger
    public List<modelDashboardAbsensi> tampilLogAbsensiTerbaru() {
        List<modelDashboardAbsensi> daftar = new ArrayList<>();
        
        // Gunakan modelLogAbsensi untuk ambil data dari trigger
        modelLogAbsensi logModel = new modelLogAbsensi();
        List<modelLogAbsensi> logList = logModel.tampilLogTerbaru(2);
        
        // Convert ke modelDashboardAbsensi
        for (modelLogAbsensi log : logList) {
            modelDashboardAbsensi data = new modelDashboardAbsensi();
            data.setNis(log.getNis());
            data.setNamaSiswa(log.getNamaLengkap());
            data.setNamaKelas(log.getNamaKelas());
            data.setJenisScan(log.getJenisScan());
            data.setWaktuScan(log.getWaktuScan());
            data.setMetodeScan(log.getMetodeScan());
            data.setStatus(log.getStatus());
            daftar.add(data); // FIXED: add data, not log
        }
        
        return daftar;
    }
}
