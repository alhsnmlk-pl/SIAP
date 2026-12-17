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
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Al
 */
public class modelLaporanPPDB {

    private String idPendaftar;
    private String nisn;
    private String namaLengkap;
    private String jenisKelamin;
    private String namaSekolah;
    private String status;
    private Timestamp tanggalDaftar;
    
    // untuk rekap status
    private int jumlah;

    public modelLaporanPPDB() {
    }

    // constructor untuk daftar pendaftar
    public modelLaporanPPDB(String idPendaftar, String nisn, String namaLengkap, 
            String jenisKelamin, String namaSekolah, String status, Timestamp tanggalDaftar) {
        this.idPendaftar = idPendaftar;
        this.nisn = nisn;
        this.namaLengkap = namaLengkap;
        this.jenisKelamin = jenisKelamin;
        this.namaSekolah = namaSekolah;
        this.status = status;
        this.tanggalDaftar = tanggalDaftar;
    }
    
    // constructor untuk rekap status
    public modelLaporanPPDB(String status, int jumlah) {
        this.status = status;
        this.jumlah = jumlah;
    }

    public String getIdPendaftar() {
        return idPendaftar;
    }

    public String getNisn() {
        return nisn;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public String getJenisKelamin() {
        return jenisKelamin;
    }

    public String getNamaSekolah() {
        return namaSekolah;
    }

    public String getStatus() {
        return status;
    }

    public Timestamp getTanggalDaftar() {
        return tanggalDaftar;
    }
    
    public int getJumlah() {
        return jumlah;
    }

    // method untuk laporan daftar pendaftar (semua/diterima dengan filter status)
    public List<modelLaporanPPDB> laporanDaftarPendaftar(String idPeriode, String filterStatus) {
        List<modelLaporanPPDB> daftar = new ArrayList<>();
        StringBuilder sql = new StringBuilder();
        
        sql.append("SELECT p.id_pendaftar, p.nisn, p.nama_lengkap, p.jenis_kelamin, ");
        sql.append("p.nama_sekolah, p.status, p.tanggal_daftar ");
        sql.append("FROM pendaftar p ");
        sql.append("WHERE p.id_periode = ? ");
        
        // filter status jika bukan "Semua Status"
        if (!"Semua Status".equals(filterStatus)) {
            sql.append("AND p.status = ? ");
        }
        
        sql.append("ORDER BY p.tanggal_daftar DESC");
        
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql.toString());
            ps.setString(1, idPeriode);
            
            if (!"Semua Status".equals(filterStatus)) {
                ps.setString(2, filterStatus);
            }
            
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                modelLaporanPPDB lap = new modelLaporanPPDB(
                    rs.getString("id_pendaftar"),
                    rs.getString("nisn"),
                    rs.getString("nama_lengkap"),
                    rs.getString("jenis_kelamin"),
                    rs.getString("nama_sekolah"),
                    rs.getString("status"),
                    rs.getTimestamp("tanggal_daftar")
                );
                daftar.add(lap);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", 
                "Gagal mengambil laporan pendaftar: " + e.getMessage());
        }
        return daftar;
    }

    // method untuk laporan rekap status per periode
    public List<modelLaporanPPDB> laporanRekapStatus(String idPeriode) {
        List<modelLaporanPPDB> daftar = new ArrayList<>();
        
        String sql = "SELECT status, COUNT(*) as jumlah " +
                     "FROM pendaftar " +
                     "WHERE id_periode = ? " +
                     "GROUP BY status " +
                     "ORDER BY status";
        
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idPeriode);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                modelLaporanPPDB lap = new modelLaporanPPDB(
                    rs.getString("status"),
                    rs.getInt("jumlah")
                );
                daftar.add(lap);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", 
                "Gagal mengambil rekap status: " + e.getMessage());
        }
        return daftar;
    }
    
    // method untuk ambil nama tahun ajaran berdasarkan id periode
    public String ambilNamaTahunByPeriode(String idPeriode) {
        String namaTahun = null;
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT tp.nama_tahun FROM periode_ppdb pp " +
                "JOIN tahun_pelajaran tp ON pp.id_tahun = tp.id_tahun " +
                "WHERE pp.id_periode = ?");
            ps.setString(1, idPeriode);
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
    
    // method untuk ambil semua periode PPDB
    public List<Object[]> ambilSemuaPeriode() {
        List<Object[]> daftar = new ArrayList<>();
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT pp.id_periode, tp.nama_tahun, pp.status " +
                "FROM periode_ppdb pp " +
                "JOIN tahun_pelajaran tp ON pp.id_tahun = tp.id_tahun " +
                "ORDER BY tp.nama_tahun DESC");
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                Object[] periode = {
                    rs.getString("id_periode"),
                    "PPDB " + rs.getString("nama_tahun") + " (" + rs.getString("status") + ")"
                };
                daftar.add(periode);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", 
                "Gagal mengambil periode PPDB: " + e.getMessage());
        }
        return daftar;
    }
}