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

    // laporan rekap absensi harian
    // menggunakan stored procedure: sp_laporan_absensi_rekap_harian
    // call sp_laporan_absensi_rekap_harian(tanggal, sesi)
    // parameter: tanggal (DATE), sesi (VARCHAR 'Berangkat'/'Pulang')
    // return: nis, nama_lengkap, nama_kelas, berangkat, pulang
    public List<modelLaporanAbsensi> laporanRekapHarian(Date tanggal, String sesi) {
        List<modelLaporanAbsensi> daftar = new ArrayList<>();
        try {
            Connection conn = koneksi.getConnection();
            CallableStatement cs = conn.prepareCall("{CALL sp_laporan_absensi_rekap_harian(?, ?)}");
            cs.setDate(1, tanggal);
            cs.setString(2, sesi);
            ResultSet rs = cs.executeQuery();
            
            while (rs.next()) {
                modelLaporanAbsensi lap = new modelLaporanAbsensi(
                    rs.getString("nis"),
                    rs.getString("nama_lengkap"),
                    rs.getString("nama_kelas"),
                    rs.getTime("berangkat"),
                    rs.getTime("pulang")
                );
                daftar.add(lap);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", 
                "Gagal mengambil laporan harian: " + e.getMessage());
        }
        return daftar;
    }

    // laporan rekap absensi bulanan
    // menggunakan stored procedure: sp_laporan_absensi_rekap_bulanan
    // call sp_laporan_absensi_rekap_bulanan(bulan, tahun, sesi)
    // parameter: bulan (INT 1-12), tahun (INT), sesi (VARCHAR 'Berangkat'/'Pulang')
    // return: nis, nama_lengkap, nama_kelas, hadir, terlambat, sakit, izin, alpa
    public List<modelLaporanAbsensi> laporanRekapBulanan(int bulan, int tahun, String sesi) {
        List<modelLaporanAbsensi> daftar = new ArrayList<>();
        try {
            Connection conn = koneksi.getConnection();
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
                "Gagal mengambil laporan bulanan: " + e.getMessage());
        }
        return daftar;
    }

    // laporan absensi per kelas dalam rentang tanggal
    // menggunakan stored procedure: sp_laporan_absensi_per_kelas
    // call sp_laporan_absensi_per_kelas(id_kelas, tanggal_dari, tanggal_sampai, sesi)
    // parameter: id_kelas (VARCHAR), tanggal_dari (DATE), tanggal_sampai (DATE), sesi (VARCHAR)
    // return: nis, nama_lengkap, nama_kelas, hadir, terlambat, sakit, izin, alpa
    public List<modelLaporanAbsensi> laporanPerKelas(String idKelas, Date tanggalDari, 
            Date tanggalSampai, String sesi) {
        List<modelLaporanAbsensi> daftar = new ArrayList<>();
        try {
            Connection conn = koneksi.getConnection();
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
                "Gagal mengambil laporan per kelas: " + e.getMessage());
        }
        return daftar;
    }

    // laporan absensi per siswa dalam rentang tanggal
    // menggunakan stored procedure: sp_laporan_absensi_per_siswa
    // call sp_laporan_absensi_per_siswa(id_siswa, tanggal_dari, tanggal_sampai, sesi)
    // parameter: id_siswa (VARCHAR), tanggal_dari (DATE), tanggal_sampai (DATE), sesi (VARCHAR)
    // return: tanggal, berangkat, pulang, keterangan
    public List<modelLaporanAbsensi> laporanPerSiswa(String idSiswa, Date tanggalDari, 
            Date tanggalSampai, String sesi) {
        List<modelLaporanAbsensi> daftar = new ArrayList<>();
        try {
            Connection conn = koneksi.getConnection();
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
                "Gagal mengambil laporan per siswa: " + e.getMessage());
        }
        return daftar;
    }
    
    public String ambilNamaTahunAktif() {
        String namaTahun = null;
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT nama_tahun FROM tahun_pelajaran WHERE status = 'Aktif' LIMIT 1");
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                namaTahun = rs.getString("nama_tahun");
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", 
                "Gagal mengambil tahun ajaran: " + e.getMessage());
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

        try {
            Connection conn = koneksi.getConnection();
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
                    "Gagal mengambil daftar semester: " + e.getMessage());
        }
        return daftar;
    }
    
    // laporan absensi per siswa dalam satu semester
    // menggunakan stored procedure: sp_laporan_absensi_per_siswa_semester
    // call sp_laporan_absensi_per_siswa_semester(id_semester, id_kelas)
    // parameter: id_semester (VARCHAR), id_kelas (VARCHAR nullable - NULL untuk semua kelas)
    public List<Object[]> laporanPerSemester(String idSemester) {
        List<Object[]> daftar = new ArrayList<>();
        String sql = "{CALL sp_laporan_absensi_per_siswa_semester(?, ?)}";

        try {
            Connection conn = koneksi.getConnection();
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
                absensi[12] = rs.getDouble("persentase_hadir");
                daftar.add(absensi);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal",
                    "Gagal mengambil laporan per semester: " + e.getMessage());
        }
        return daftar;
    }
}

