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
public class modelLogPPDB {
    
    // Sesuai dengan struktur tabel log_ppdb di database
    private String idLog;
    private String idPendaftar;
    private String namaLengkap;
    private String namaSekolah;
    private String tanggalDaftar;
    private String status;
    private String tanggalUpdate;
    private String keterangan;

    public modelLogPPDB() {
    }

    public modelLogPPDB(String idLog, String idPendaftar, String namaLengkap,
                        String namaSekolah, String tanggalDaftar, String status,
                        String tanggalUpdate, String keterangan) {
        this.idLog = idLog;
        this.idPendaftar = idPendaftar;
        this.namaLengkap = namaLengkap;
        this.namaSekolah = namaSekolah;
        this.tanggalDaftar = tanggalDaftar;
        this.status = status;
        this.tanggalUpdate = tanggalUpdate;
        this.keterangan = keterangan;
    }

    // Getters and Setters
    public String getIdLog() {
        return idLog;
    }

    public void setIdLog(String idLog) {
        this.idLog = idLog;
    }

    public String getIdPendaftar() {
        return idPendaftar;
    }

    public void setIdPendaftar(String idPendaftar) {
        this.idPendaftar = idPendaftar;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public void setNamaLengkap(String namaLengkap) {
        this.namaLengkap = namaLengkap;
    }

    public String getNamaSekolah() {
        return namaSekolah;
    }

    public void setNamaSekolah(String namaSekolah) {
        this.namaSekolah = namaSekolah;
    }

    public String getTanggalDaftar() {
        return tanggalDaftar;
    }

    public void setTanggalDaftar(String tanggalDaftar) {
        this.tanggalDaftar = tanggalDaftar;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getTanggalUpdate() {
        return tanggalUpdate;
    }

    public void setTanggalUpdate(String tanggalUpdate) {
        this.tanggalUpdate = tanggalUpdate;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }


    public List<modelLogPPDB> tampilLogTerbaru(int limit) {
        List<modelLogPPDB> daftar = new ArrayList<>();
        String sql = "SELECT * FROM log_ppdb " +
                     "ORDER BY tanggal_update DESC " +
                     "LIMIT ?";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                modelLogPPDB log = new modelLogPPDB();
                log.setIdLog(rs.getString("id_log"));
                log.setIdPendaftar(rs.getString("id_pendaftar"));
                log.setNamaLengkap(rs.getString("nama_lengkap"));
                log.setNamaSekolah(rs.getString("nama_sekolah"));
                log.setTanggalDaftar(rs.getString("tanggal_daftar"));
                log.setStatus(rs.getString("status"));
                log.setTanggalUpdate(rs.getString("tanggal_update"));
                log.setKeterangan(rs.getString("keterangan"));
                daftar.add(log);
            }
        } catch (SQLException e) {
            System.err.println("Gagal mengambil log PPDB terbaru: " + e.getMessage());
        }

        return daftar;
    }
}
