/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import config.koneksi;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;

import java.util.ArrayList;
import java.util.List;

/**
 *
 */
public class modelLaporanAbsensi {
    
    private String nis;
    private String namaLengkap;
    private String namaKelas;
    
    // untuk rekap harian
    private Time berangkat;
    private Time pulang;
    
    // untuk rekap bulanan & per kelas
    private int hadir;
    private int terlambat;
    private int sakit;
    private int izin;
    private int alpa;
    
    // untuk per siswa
    private Date tanggal;
    private String keterangan;

    public modelLaporanAbsensi() {
    }
    
    // constructor rekap harian
    public modelLaporanAbsensi(String nis, String namaLengkap, String namaKelas, Time berangkat, Time pulang) {
        this.nis = nis;
        this.namaLengkap = namaLengkap;
        this.namaKelas = namaKelas;
        this.berangkat = berangkat;
        this.pulang = pulang;
    }
    
    // constructor rekap bulanan & per kelas
    public modelLaporanAbsensi(String nis, String namaLengkap, String namaKelas, 
            int hadir, int terlambat, int sakit, int izin, int alpa) {
        this.nis = nis;
        this.namaLengkap = namaLengkap;
        this.namaKelas = namaKelas;
        this.hadir = hadir;
        this.terlambat = terlambat;
        this.sakit = sakit;
        this.izin = izin;
        this.alpa = alpa;
    }
    
    // constructor per siswa
    public modelLaporanAbsensi(Date tanggal, Time berangkat, Time pulang, String keterangan) {
        this.tanggal = tanggal;
        this.berangkat = berangkat;
        this.pulang = pulang;
        this.keterangan = keterangan;
    }


    public String getNis() {
        return nis;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public String getNamaKelas() {
        return namaKelas;
    }

    public Time getBerangkat() {
        return berangkat;
    }

    public Time getPulang() {
        return pulang;
    }

    public int getHadir() {
        return hadir;
    }

    public int getTerlambat() {
        return terlambat;
    }

    public int getSakit() {
        return sakit;
    }

    public int getIzin() {
        return izin;
    }

    public int getAlpa() {
        return alpa;
    }

    public Date getTanggal() {
        return tanggal;
    }

    public String getKeterangan() {
        return keterangan;
    }

    // Laporan rekap absensi harian
    // Menggunakan stored procedure: sp_laporan_absensi_rekap_harian
    //
    // laporan harian memakai riwayat pada tanggal yang dipilih
    //
    // Parameter: tanggal (DATE), sesi (VARCHAR 'Berangkat & Pulang'/'Berangkat Saja'/'Pulang Saja')
    // Return: nis, nama_lengkap, nama_kelas, berangkat (TIME), pulang (TIME)
    public List<modelLaporanAbsensi> laporanRekapHarian(Date tanggal, String sesi) {
        List<modelLaporanAbsensi> daftar = new ArrayList<>();
        String sql = "SELECT s.nis, s.nama_lengkap, k.nama_kelas, a.berangkat_pada, a.pulang_pada, a.status "
                + "FROM siswa s "
                + "JOIN riwayat_kelas rk ON rk.id_siswa = s.id_siswa "
                + "JOIN semester sem ON sem.id_semester = rk.id_semester "
                + "JOIN kelas k ON k.id_kelas = rk.id_kelas "
                + "LEFT JOIN absensi a ON a.id_riwayat = rk.id_riwayat AND a.tanggal = ? "
                + "WHERE ? BETWEEN sem.tanggal_mulai AND sem.tanggal_selesai "
                + "ORDER BY k.nama_kelas, s.nama_lengkap";
        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, tanggal);
            ps.setDate(2, tanggal);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelLaporanAbsensi lap = new modelLaporanAbsensi();
                    lap.nis = rs.getString("nis");
                    lap.namaLengkap = rs.getString("nama_lengkap");
                    lap.namaKelas = rs.getString("nama_kelas");
                    Timestamp berangkat = rs.getTimestamp("berangkat_pada");
                    Timestamp pulang = rs.getTimestamp("pulang_pada");
                    if (berangkat != null) {
                        lap.berangkat = new Time(berangkat.getTime());
                    }
                    if (pulang != null) {
                        lap.pulang = new Time(pulang.getTime());
                    }
                    lap.keterangan = rs.getString("status");
                    if (lap.keterangan == null) {
                        lap.keterangan = "Belum tercatat";
                    }
                    daftar.add(lap);
                }
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal mengambil laporan harian: " + models.DatabaseErrorLogger.pesanAman(e));
        }
        return daftar;
    }

    // Laporan rekap absensi bulanan
    // Menggunakan stored procedure: sp_laporan_absensi_rekap_bulanan
    //
    // CREATE OR REPLACE DEFINER=`root`@`localhost` PROCEDURE `sp_laporan_absensi_rekap_bulanan`(IN p_bulan int(11), IN p_tahun int(11), IN p_sesi varchar(20))
    // BEGIN
    //     SELECT 
    //         s.nis,
    //         s.nama_lengkap,
    //         IFNULL(k.nama_kelas, '-') AS nama_kelas,
    //         IFNULL(SUM(CASE WHEN a.status = 'Hadir' THEN 1 ELSE 0 END), 0) AS hadir,
    //         IFNULL(SUM(CASE WHEN a.status = 'Terlambat' THEN 1 ELSE 0 END), 0) AS terlambat,
    //         IFNULL(SUM(CASE WHEN a.status = 'Sakit' THEN 1 ELSE 0 END), 0) AS sakit,
    //         IFNULL(SUM(CASE WHEN a.status = 'Izin' THEN 1 ELSE 0 END), 0) AS izin,
    //         IFNULL(SUM(CASE WHEN a.status = 'Alpa' THEN 1 ELSE 0 END), 0) AS alpa
    //     FROM siswa s
    //     JOIN riwayat_kelas rk ON s.id_siswa = rk.id_siswa 
    //         AND rk.id_semester IN (SELECT id_semester FROM semester WHERE tanggal_mulai < DATE_ADD(STR_TO_DATE(CONCAT(p_tahun, '-', LPAD(p_bulan, 2, '0'), '-01'), '%Y-%m-%d'), INTERVAL 1 MONTH) AND tanggal_selesai >= STR_TO_DATE(CONCAT(p_tahun, '-', LPAD(p_bulan, 2, '0'), '-01'), '%Y-%m-%d'))
    //     LEFT JOIN kelas k ON rk.id_kelas = k.id_kelas
    //     LEFT JOIN absensi a ON a.id_riwayat = rk.id_riwayat
    //         AND MONTH(a.tanggal) = p_bulan
    //         AND YEAR(a.tanggal) = p_tahun
    //         AND (
    //             p_sesi IS NULL 
    //             OR p_sesi = ''
    //             OR a.status IN ('Sakit', 'Izin', 'Alpa')
    //             OR (p_sesi = 'Berangkat & Pulang' AND a.berangkat_pada IS NOT NULL AND a.pulang_pada IS NOT NULL)
    //             OR (p_sesi = 'Berangkat Saja' AND a.berangkat_pada IS NOT NULL)
    //             OR (p_sesi = 'Pulang Saja' AND a.pulang_pada IS NOT NULL)
    //         )
    //     
    //     GROUP BY s.id_siswa, s.nis, s.nama_lengkap, k.nama_kelas
    //     ORDER BY k.nama_kelas ASC, s.nama_lengkap ASC;
    // END
    //
    // Parameter: bulan (INT 1-12), tahun (INT), sesi (VARCHAR 'Berangkat & Pulang'/'Berangkat Saja'/'Pulang Saja')
    // Return: nis, nama_lengkap, nama_kelas, hadir, terlambat, sakit, izin, alpa
    public List<modelLaporanAbsensi> laporanRekapBulanan(int bulan, int tahun, String sesi) {
        List<modelLaporanAbsensi> daftar = new ArrayList<>();
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            CallableStatement cs = conn.prepareCall("{CALL sp_laporan_absensi_rekap_bulanan(?, ?, ?)}");
            cs.setInt(1, bulan);
            cs.setInt(2, tahun);
            cs.setString(3, sesi);
            ResultSet rs = cs.executeQuery();
            
            while (rs.next()) {
                modelLaporanAbsensi lap = new modelLaporanAbsensi(
                    rs.getString("nis"),
                    rs.getString("nama_lengkap"),
                    rs.getString("nama_kelas"),
                    rs.getInt("hadir"),
                    rs.getInt("terlambat"),
                    rs.getInt("sakit"),
                    rs.getInt("izin"),
                    rs.getInt("alpa")
                );
                daftar.add(lap);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", 
                "Gagal mengambil laporan bulanan: " + models.DatabaseErrorLogger.pesanAman(e));
        }
        return daftar;
    }

    // Laporan absensi per kelas dalam rentang tanggal
    // Menggunakan stored procedure: sp_laporan_absensi_per_kelas
    //
    // CREATE OR REPLACE DEFINER=`root`@`localhost` PROCEDURE `sp_laporan_absensi_per_kelas`(IN p_id_kelas varchar(36), IN p_tanggal_dari date, IN p_tanggal_sampai date, IN p_sesi varchar(20))
    // BEGIN
    //     SELECT 
    //         s.nis,
    //         s.nama_lengkap,
    //         k.nama_kelas,
    //         IFNULL(SUM(CASE WHEN a.status = 'Hadir' THEN 1 ELSE 0 END), 0) AS hadir,
    //         IFNULL(SUM(CASE WHEN a.status = 'Terlambat' THEN 1 ELSE 0 END), 0) AS terlambat,
    //         IFNULL(SUM(CASE WHEN a.status = 'Sakit' THEN 1 ELSE 0 END), 0) AS sakit,
    //         IFNULL(SUM(CASE WHEN a.status = 'Izin' THEN 1 ELSE 0 END), 0) AS izin,
    //         IFNULL(SUM(CASE WHEN a.status = 'Alpa' THEN 1 ELSE 0 END), 0) AS alpa
    //     FROM siswa s
    //     JOIN riwayat_kelas rk ON s.id_siswa = rk.id_siswa 
    //         AND rk.id_semester IN (SELECT id_semester FROM semester WHERE tanggal_mulai <= p_tanggal_sampai AND tanggal_selesai >= p_tanggal_dari)
    //     JOIN kelas k ON rk.id_kelas = k.id_kelas
    //     LEFT JOIN absensi a ON a.id_riwayat = rk.id_riwayat
    //         AND a.tanggal BETWEEN p_tanggal_dari AND p_tanggal_sampai
    //         AND (
    //             p_sesi IS NULL 
    //             OR p_sesi = ''
    //             OR a.status IN ('Sakit', 'Izin', 'Alpa')
    //             OR (p_sesi = 'Berangkat & Pulang' AND a.berangkat_pada IS NOT NULL AND a.pulang_pada IS NOT NULL)
    //             OR (p_sesi = 'Berangkat Saja' AND a.berangkat_pada IS NOT NULL)
    //             OR (p_sesi = 'Pulang Saja' AND a.pulang_pada IS NOT NULL)
    //         )
    //     WHERE 1 = 1
    //         AND k.id_kelas = p_id_kelas
    //     GROUP BY s.id_siswa, s.nis, s.nama_lengkap, k.nama_kelas
    //     ORDER BY s.nama_lengkap ASC;
    // END
    //
    // Parameter: id_kelas (VARCHAR), tanggal_dari (DATE), tanggal_sampai (DATE), sesi (VARCHAR)
    // Return: nis, nama_lengkap, nama_kelas, hadir, terlambat, sakit, izin, alpa
    public List<modelLaporanAbsensi> laporanPerKelas(String idKelas, Date tanggalDari, 
            Date tanggalSampai, String sesi) {
        List<modelLaporanAbsensi> daftar = new ArrayList<>();
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            CallableStatement cs = conn.prepareCall("{CALL sp_laporan_absensi_per_kelas(?, ?, ?, ?)}");
            cs.setString(1, idKelas);
            cs.setDate(2, tanggalDari);
            cs.setDate(3, tanggalSampai);
            cs.setString(4, sesi);
            ResultSet rs = cs.executeQuery();
            
            while (rs.next()) {
                modelLaporanAbsensi lap = new modelLaporanAbsensi(
                    rs.getString("nis"),
                    rs.getString("nama_lengkap"),
                    rs.getString("nama_kelas"),
                    rs.getInt("hadir"),
                    rs.getInt("terlambat"),
                    rs.getInt("sakit"),
                    rs.getInt("izin"),
                    rs.getInt("alpa")
                );
                daftar.add(lap);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", 
                "Gagal mengambil laporan per kelas: " + models.DatabaseErrorLogger.pesanAman(e));
        }
        return daftar;
    }

    // Laporan absensi per siswa dalam rentang tanggal
    // Menggunakan stored procedure: sp_laporan_absensi_per_siswa
    //
    // CREATE OR REPLACE DEFINER=`root`@`localhost` PROCEDURE `sp_laporan_absensi_per_siswa`(IN p_id_siswa varchar(36), IN p_tanggal_dari date, IN p_tanggal_sampai date, IN p_sesi varchar(20))
    // BEGIN
    //     SELECT 
    //         a.tanggal,
    //         TIME(a.berangkat_pada) AS berangkat,
    //         TIME(a.pulang_pada) AS pulang,
    //         a.status AS keterangan
    //     FROM absensi a
    //     JOIN riwayat_kelas rk ON a.id_riwayat = rk.id_riwayat
    //     WHERE rk.id_siswa = p_id_siswa
    //         AND a.tanggal BETWEEN p_tanggal_dari AND p_tanggal_sampai
    //         AND (
    //             p_sesi IS NULL 
    //             OR p_sesi = ''
    //             OR a.status IN ('Sakit', 'Izin', 'Alpa')
    //             OR (p_sesi = 'Berangkat & Pulang' AND a.berangkat_pada IS NOT NULL AND a.pulang_pada IS NOT NULL)
    //             OR (p_sesi = 'Berangkat Saja' AND a.berangkat_pada IS NOT NULL)
    //             OR (p_sesi = 'Pulang Saja' AND a.pulang_pada IS NOT NULL)
    //         )
    //     ORDER BY a.tanggal DESC;
    // END
    //
    // Parameter: id_siswa (VARCHAR), tanggal_dari (DATE), tanggal_sampai (DATE), sesi (VARCHAR)
    // Return: tanggal, berangkat (TIME), pulang (TIME), keterangan
    public List<modelLaporanAbsensi> laporanPerSiswa(String idSiswa, Date tanggalDari, 
            Date tanggalSampai, String sesi) {
        List<modelLaporanAbsensi> daftar = new ArrayList<>();
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            CallableStatement cs = conn.prepareCall("{CALL sp_laporan_absensi_per_siswa(?, ?, ?, ?)}");
            cs.setString(1, idSiswa);
            cs.setDate(2, tanggalDari);
            cs.setDate(3, tanggalSampai);
            cs.setString(4, sesi);
            ResultSet rs = cs.executeQuery();
            
            while (rs.next()) {
                modelLaporanAbsensi lap = new modelLaporanAbsensi(
                    rs.getDate("tanggal"),
                    rs.getTime("berangkat"),
                    rs.getTime("pulang"),
                    rs.getString("keterangan")
                );
                daftar.add(lap);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", 
                "Gagal mengambil laporan per siswa: " + models.DatabaseErrorLogger.pesanAman(e));
        }
        return daftar;
    }
    
    public Integer ambilTahunBulanAktif(int bulan) {
        String sql = "SELECT MIN(sm.tanggal_mulai) AS mulai, MAX(sm.tanggal_selesai) AS selesai "
                + "FROM semester sm JOIN tahun_pelajaran tp ON tp.id_tahun = sm.id_tahun "
                + "WHERE tp.status = 'Aktif'";
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                return null;
            }
            try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getDate("mulai") != null && rs.getDate("selesai") != null) {
                    java.time.LocalDate mulai = rs.getDate("mulai").toLocalDate();
                    java.time.LocalDate selesai = rs.getDate("selesai").toLocalDate();
                    Integer tahun = null;
                    for (int i = mulai.getYear(); i <= selesai.getYear(); i++) {
                        java.time.YearMonth periode = java.time.YearMonth.of(i, bulan);
                        if (!periode.atEndOfMonth().isBefore(mulai) && !periode.atDay(1).isAfter(selesai)) {
                            if (tahun != null) {
                                return null;
                            }
                            tahun = i;
                        }
                    }
                    return tahun;
                }
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", models.DatabaseErrorLogger.pesanAman(e));
        }
        return null;
    }

    public String ambilNamaTahunAktif() {
        String namaTahun = null;
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(
                "SELECT nama_tahun FROM tahun_pelajaran WHERE status = 'Aktif' LIMIT 1");
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                namaTahun = rs.getString("nama_tahun");
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", 
                "Gagal mengambil tahun ajaran: " + models.DatabaseErrorLogger.pesanAman(e));
        }
        return namaTahun;
    }
    
    public List<Object[]> getDaftarSemester() {
        List<Object[]> daftar = new ArrayList<>();
        String sql = "SELECT s.id_semester, s.id_tahun, s.nama_semester, tp.nama_tahun, "
                   + "s.tanggal_mulai, s.tanggal_selesai, s.status "
                   + "FROM semester s "
                   + "JOIN tahun_pelajaran tp ON s.id_tahun = tp.id_tahun "
                   + "ORDER BY tp.nama_tahun DESC, s.nama_semester";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Object[] semester = new Object[7];
                semester[0] = rs.getString("id_semester");
                semester[1] = rs.getString("id_tahun");
                semester[2] = rs.getString("nama_semester");
                semester[3] = rs.getString("nama_tahun");
                semester[4] = rs.getString("tanggal_mulai");
                semester[5] = rs.getString("tanggal_selesai");
                semester[6] = rs.getString("status");
                daftar.add(semester);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal",
                    "Gagal mengambil daftar semester: " + models.DatabaseErrorLogger.pesanAman(e));
        }
        return daftar;
    }
    
    // Laporan absensi per siswa dalam satu semester
    // Menggunakan stored procedure: sp_laporan_absensi_per_siswa_semester
    //
    // CREATE OR REPLACE DEFINER=`root`@`localhost` PROCEDURE sp_laporan_absensi_per_siswa_semester(IN p_id_semester VARCHAR(36), IN p_id_kelas VARCHAR(36))
    // BEGIN
    //     SELECT 
    //         s.nis,
    //         s.nama_lengkap,
    //         s.jenis_kelamin,
    //         IFNULL(k.nama_kelas, '-') AS nama_kelas,
    //         sem.nama_semester,
    //         tp.nama_tahun,
    //         (SELECT COUNT(DISTINCT a2.tanggal) FROM absensi a2 JOIN riwayat_kelas rk2 ON rk2.id_riwayat = a2.id_riwayat WHERE rk2.id_semester = p_id_semester AND rk2.id_kelas = rk.id_kelas) AS total_hari,
    //         SUM(CASE WHEN a.status = 'Hadir' THEN 1 ELSE 0 END) AS total_hadir,
    //         SUM(CASE WHEN a.status = 'Terlambat' THEN 1 ELSE 0 END) AS total_terlambat,
    //         SUM(CASE WHEN a.status = 'Sakit' THEN 1 ELSE 0 END) AS total_sakit,
    //         SUM(CASE WHEN a.status = 'Izin' THEN 1 ELSE 0 END) AS total_izin,
    //         SUM(CASE WHEN a.status = 'Alpa' THEN 1 ELSE 0 END) AS total_alpa,
    //         ROUND((SUM(CASE WHEN a.status IN ('Hadir', 'Terlambat') THEN 1 ELSE 0 END) * 100.0) / NULLIF((SELECT COUNT(DISTINCT a2.tanggal) FROM absensi a2 JOIN riwayat_kelas rk2 ON rk2.id_riwayat = a2.id_riwayat WHERE rk2.id_semester = p_id_semester AND rk2.id_kelas = rk.id_kelas), 0), 2) AS persentase_hadir
    //     FROM siswa s
    //     JOIN riwayat_kelas rk ON s.id_siswa = rk.id_siswa 
    //         AND rk.id_semester = p_id_semester
    //     LEFT JOIN kelas k ON rk.id_kelas = k.id_kelas
    //     LEFT JOIN absensi a ON a.id_riwayat = rk.id_riwayat
    //     LEFT JOIN semester sem ON rk.id_semester = sem.id_semester
    //     LEFT JOIN tahun_pelajaran tp ON sem.id_tahun = tp.id_tahun
    //     WHERE 1 = 1
    //         AND (p_id_kelas IS NULL OR rk.id_kelas = p_id_kelas)
    //     GROUP BY s.id_siswa, s.nis, s.nama_lengkap, s.jenis_kelamin, k.nama_kelas, sem.nama_semester, tp.nama_tahun
    //     ORDER BY k.nama_kelas ASC, s.nama_lengkap ASC;
    // END
    //
    // Parameter: id_semester (VARCHAR), id_kelas (VARCHAR nullable - NULL untuk semua kelas)
    // Return: nis, nama_lengkap, jenis_kelamin, nama_kelas, nama_semester, nama_tahun,
    //         total_hari, total_hadir, total_terlambat, total_sakit, total_izin, total_alpa, persentase_hadir
    public List<Object[]> laporanPerSemester(String idSemester) {
        List<Object[]> daftar = new ArrayList<>();
        String sql = "{CALL sp_laporan_absensi_per_siswa_semester(?, ?)}";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            CallableStatement cs = conn.prepareCall(sql);
            cs.setString(1, idSemester);
            cs.setNull(2, java.sql.Types.VARCHAR); // id_kelas = NULL (semua kelas)
            ResultSet rs = cs.executeQuery();

            while (rs.next()) {
                Object[] absensi = new Object[13];
                absensi[0] = rs.getString("nis");
                absensi[1] = rs.getString("nama_lengkap");
                absensi[2] = rs.getString("jenis_kelamin");
                absensi[3] = rs.getString("nama_kelas");
                absensi[4] = rs.getString("nama_semester");
                absensi[5] = rs.getString("nama_tahun");
                absensi[6] = rs.getInt("total_hari");
                absensi[7] = rs.getInt("total_hadir");
                absensi[8] = rs.getInt("total_terlambat");
                absensi[9] = rs.getInt("total_sakit");
                absensi[10] = rs.getInt("total_izin");
                absensi[11] = rs.getInt("total_alpa");
                double persentase = rs.getDouble("persentase_hadir");
                if (rs.wasNull()) {
                    absensi[12] = null;
                } else {
                    absensi[12] = persentase;
                }
                daftar.add(absensi);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal",
                    "Gagal mengambil laporan per semester: " + models.DatabaseErrorLogger.pesanAman(e));
        }
        return daftar;
    }
}

