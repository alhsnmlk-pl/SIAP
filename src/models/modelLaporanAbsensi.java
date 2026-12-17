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
 * @author Al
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

    // method untuk panggil stored procedure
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
}

