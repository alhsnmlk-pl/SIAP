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

    // Laporan daftar pendaftar berdasarkan periode dan filter status
    // Menggunakan stored procedure: sp_laporan_ppdb_daftar_pendaftar
    // CALL sp_laporan_ppdb_daftar_pendaftar(id_periode, filter_status)
    // Parameter: id_periode (VARCHAR), filter_status (VARCHAR nullable - 'Semua'/'Menunggu'/'Terverifikasi'/'Diterima'/'Ditolak')
    // Return: id_pendaftar, nisn, nama_lengkap, jenis_kelamin, nama_sekolah, status, tanggal_daftar
    public List<modelLaporanPPDB> laporanDaftarPendaftar(String idPeriode, String filterStatus) {
        List<modelLaporanPPDB> daftar = new ArrayList<>();
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            CallableStatement cs = conn.prepareCall("{CALL sp_laporan_ppdb_daftar_pendaftar(?, ?)}");
            cs.setString(1, idPeriode);
            cs.setString(2, filterStatus);
            ResultSet rs = cs.executeQuery();
            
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
                "Gagal mengambil laporan pendaftar: " + models.DatabaseErrorLogger.pesanAman(e));
        }
        return daftar;
    }

    // Laporan rekap status pendaftar per periode
    // Menggunakan stored procedure: sp_laporan_ppdb_rekap_status
    // CALL sp_laporan_ppdb_rekap_status(id_periode)
    // Parameter: id_periode (VARCHAR)
    // Return: status, jumlah (INT)
    public List<modelLaporanPPDB> laporanRekapStatus(String idPeriode) {
        List<modelLaporanPPDB> daftar = new ArrayList<>();
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            CallableStatement cs = conn.prepareCall("{CALL sp_laporan_ppdb_rekap_status(?)}");
            cs.setString(1, idPeriode);
            ResultSet rs = cs.executeQuery();
            
            while (rs.next()) {
                modelLaporanPPDB lap = new modelLaporanPPDB(
                    rs.getString("status"),
                    rs.getInt("jumlah")
                );
                daftar.add(lap);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", 
                "Gagal mengambil rekap status: " + models.DatabaseErrorLogger.pesanAman(e));
        }
        return daftar;
    }
    
    // method untuk ambil nama tahun ajaran berdasarkan id periode
    public String ambilNamaTahunByTahun(String idTahun) {
        String namaTahun = null;
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(
                "SELECT nama_tahun FROM tahun_pelajaran WHERE id_tahun = ?");
            ps.setString(1, idTahun);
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
    
    // method untuk ambil semua tahun pelajaran (tidak tergantung periode_ppdb)
    public List<Object[]> ambilSemuaPeriode() {
        List<Object[]> daftar = new ArrayList<>();
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            
            // Langsung ambil dari tahun_pelajaran
            PreparedStatement ps = conn.prepareStatement(
                "SELECT id_tahun, nama_tahun, status FROM tahun_pelajaran ORDER BY nama_tahun DESC");
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                Object[] periode = {
                    rs.getString("id_tahun"),
                    rs.getString("nama_tahun") + " (" + rs.getString("status") + ")"
                };
                daftar.add(periode);
            }
            
            // Jika tahun pelajaran juga kosong
            if (daftar.isEmpty()) {
                Object[] periode = {null, "Belum ada data tahun pelajaran"};
                daftar.add(periode);
            }
            
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", 
                "Gagal mengambil tahun pelajaran: " + models.DatabaseErrorLogger.pesanAman(e));
        }
        return daftar;
    }
}
