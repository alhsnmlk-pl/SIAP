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
public class modelLogAbsensi {
    
    // Sesuai dengan struktur tabel log_absensi di database
    private String idLogAbsensi;  // NAMA KOLOM: id_log_absensi
    private String idAbsensi;
    private String idSiswa;
    private String idKelas;
    private String nis;
    private String namaLengkap;
    private String namaKelas;
    private String jenisScan;      // "Berangkat" atau "Pulang"
    private String waktuScan;
    private String metodeScan;     // "QR" atau "Manual"
    private String status;

    public modelLogAbsensi() {
    }

    public modelLogAbsensi(String idLogAbsensi, String idAbsensi, String idSiswa, String idKelas,
                           String nis, String namaLengkap, String namaKelas, String jenisScan,
                           String waktuScan, String metodeScan, String status) {
        this.idLogAbsensi = idLogAbsensi;
        this.idAbsensi = idAbsensi;
        this.idSiswa = idSiswa;
        this.idKelas = idKelas;
        this.nis = nis;
        this.namaLengkap = namaLengkap;
        this.namaKelas = namaKelas;
        this.jenisScan = jenisScan;
        this.waktuScan = waktuScan;
        this.metodeScan = metodeScan;
        this.status = status;
    }

    // Getters and Setters
    public String getIdLogAbsensi() {
        return idLogAbsensi;
    }

    public void setIdLogAbsensi(String idLogAbsensi) {
        this.idLogAbsensi = idLogAbsensi;
    }

    public String getIdAbsensi() {
        return idAbsensi;
    }

    public void setIdAbsensi(String idAbsensi) {
        this.idAbsensi = idAbsensi;
    }

    public String getIdSiswa() {
        return idSiswa;
    }

    public void setIdSiswa(String idSiswa) {
        this.idSiswa = idSiswa;
    }

    public String getIdKelas() {
        return idKelas;
    }

    public void setIdKelas(String idKelas) {
        this.idKelas = idKelas;
    }

    public String getNis() {
        return nis;
    }

    public void setNis(String nis) {
        this.nis = nis;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public void setNamaLengkap(String namaLengkap) {
        this.namaLengkap = namaLengkap;
    }

    public String getNamaKelas() {
        return namaKelas;
    }

    public void setNamaKelas(String namaKelas) {
        this.namaKelas = namaKelas;
    }

    public String getJenisScan() {
        return jenisScan;
    }

    public void setJenisScan(String jenisScan) {
        this.jenisScan = jenisScan;
    }

    public String getWaktuScan() {
        return waktuScan;
    }

    public void setWaktuScan(String waktuScan) {
        this.waktuScan = waktuScan;
    }

    public String getMetodeScan() {
        return metodeScan;
    }

    public void setMetodeScan(String metodeScan) {
        this.metodeScan = metodeScan;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }


    public List<modelLogAbsensi> tampilLogTerbaru(int limit) {
        List<modelLogAbsensi> daftar = new ArrayList<>();
        String sql = "SELECT * FROM log_absensi " +
                     "ORDER BY waktu_scan DESC " +
                     "LIMIT ?";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                modelLogAbsensi log = new modelLogAbsensi();
                log.setIdLogAbsensi(rs.getString("id_log_absensi"));
                log.setIdAbsensi(rs.getString("id_absensi"));
                log.setIdSiswa(rs.getString("id_siswa"));
                log.setIdKelas(rs.getString("id_kelas"));
                log.setNis(rs.getString("nis"));
                log.setNamaLengkap(rs.getString("nama_lengkap"));
                log.setNamaKelas(rs.getString("nama_kelas"));
                log.setJenisScan(rs.getString("jenis_scan"));
                log.setWaktuScan(rs.getString("waktu_scan"));
                log.setMetodeScan(rs.getString("metode_scan"));
                log.setStatus(rs.getString("status"));
                daftar.add(log);
            }
        } catch (SQLException e) {
            System.err.println("Gagal mengambil log absensi terbaru: " + e.getMessage());
        }

        return daftar;
    }


    public List<modelLogAbsensi> tampilBerdasarkanTanggal(String tanggal) {
        List<modelLogAbsensi> daftar = new ArrayList<>();
        String sql = "SELECT * FROM log_absensi " +
                     "WHERE DATE(waktu_scan) = ? " +
                     "ORDER BY waktu_scan DESC";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, tanggal);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                modelLogAbsensi log = new modelLogAbsensi();
                log.setIdLogAbsensi(rs.getString("id_log_absensi"));
                log.setIdAbsensi(rs.getString("id_absensi"));
                log.setIdSiswa(rs.getString("id_siswa"));
                log.setIdKelas(rs.getString("id_kelas"));
                log.setNis(rs.getString("nis"));
                log.setNamaLengkap(rs.getString("nama_lengkap"));
                log.setNamaKelas(rs.getString("nama_kelas"));
                log.setJenisScan(rs.getString("jenis_scan"));
                log.setWaktuScan(rs.getString("waktu_scan"));
                log.setMetodeScan(rs.getString("metode_scan"));
                log.setStatus(rs.getString("status"));
                daftar.add(log);
            }
        } catch (SQLException e) {
            System.err.println("Gagal mengambil log absensi: " + e.getMessage());
        }

        return daftar;
    }
}
