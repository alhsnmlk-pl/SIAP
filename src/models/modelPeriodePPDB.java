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
import java.util.UUID;

/**
 *
 * @author Al
 */
public class modelPeriodePPDB {

    private String idPeriode;
    private int kuota;
    private String status;
    private String linkSpreadsheet;
    private String idTahun;
    private String namaTahun;

    public modelPeriodePPDB() {
    }

    public modelPeriodePPDB(
            String idPeriode, int kuota, String status, String linkSpreadsheet, String idTahun) {
        this.idPeriode = idPeriode;
        this.kuota = kuota;
        this.status = status;
        this.linkSpreadsheet = linkSpreadsheet;
        this.idTahun = idTahun;
    }

    public String getIdPeriode() {
        return idPeriode;
    }

    public void setIdPeriode() {
        this.idPeriode = UUID.randomUUID().toString();
    }
    
    public void setIdPeriode(String idPeriode) {
        this.idPeriode = idPeriode;
    }

    public int getKuota() {
        return kuota;
    }

    public void setKuota(int kuota) {
        this.kuota = kuota;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getLinkSpreadsheet() {
        return linkSpreadsheet;
    }

    public void setLinkSpreadsheet(String linkSpreadsheet) {
        this.linkSpreadsheet = linkSpreadsheet;
    }

    public String getIdTahun() {
        return idTahun;
    }

    public void setIdTahun(String idTahun) {
        this.idTahun = idTahun;
    }

    public String getNamaTahun() {
        return namaTahun;
    }

    public void setNamaTahun(String namaTahun) {
        this.namaTahun = namaTahun;
    }


    public List<modelPeriodePPDB> tampilsemua() {
        List<modelPeriodePPDB> daftarPeriode = new ArrayList<>();
        String sql = "SELECT * FROM view_periode_ppdb";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                modelPeriodePPDB periode = new modelPeriodePPDB(
                        rs.getString("id_periode"),
                        rs.getInt("kuota"),
                        rs.getString("status"),
                        rs.getString("link_spreadsheet"),
                        rs.getString("id_tahun"));
                periode.setNamaTahun(rs.getString("nama_tahun"));
                daftarPeriode.add(periode);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menampilkan periode PPDB: " + e.getMessage());
        }
        return daftarPeriode;
    }

    public List<modelPeriodePPDB> tampilPeriodeAktif() {
        List<modelPeriodePPDB> daftarPeriode = new ArrayList<>();
        String sql = "SELECT pp.id_periode, pp.kuota, pp.status, pp.link_spreadsheet, "
                + "pp.id_tahun, tp.nama_tahun FROM periode_ppdb pp "
                + "JOIN tahun_pelajaran tp ON tp.id_tahun = pp.id_tahun "
                + "WHERE pp.status = 'Buka' AND tp.status = 'Aktif'";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                modelPeriodePPDB periode = new modelPeriodePPDB(
                        rs.getString("id_periode"), rs.getInt("kuota"),
                        rs.getString("status"), rs.getString("link_spreadsheet"),
                        rs.getString("id_tahun"));
                periode.setNamaTahun(rs.getString("nama_tahun"));
                daftarPeriode.add(periode);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal",
                    "Gagal mencari periode PPDB aktif: " + e.getMessage());
        }
        return daftarPeriode;
    }

    // Menambahkan periode PPDB baru.
    public boolean tambah() {
        String sql = "INSERT INTO periode_ppdb (id_periode, kuota, status, link_spreadsheet, id_tahun) "
                + "VALUES (?, ?, ?, ?, ?)";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            
            ps.setString(1, idPeriode);
            ps.setInt(2, kuota);
            ps.setString(3, status);
            ps.setString(4, linkSpreadsheet);
            ps.setString(5, idTahun);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menambah periode PPDB: " + e.getMessage());
            return false;
        }
    }

    // Mengubah pengaturan periode PPDB.
    public boolean ubah() {
        String sql = "UPDATE periode_ppdb SET kuota = ?, status = ?, link_spreadsheet = ? "
                + "WHERE id_periode = ?";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            
            ps.setInt(1, kuota);
            ps.setString(2, status);
            ps.setString(3, linkSpreadsheet);
            ps.setString(4, idPeriode);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal mengubah pengaturan PPDB: " + e.getMessage());
            return false;
        }
    }
    
    // Mengambil data periode berdasarkan ID
    public modelPeriodePPDB ambilPeriodeById(String idPeriode) {
        modelPeriodePPDB periode = null;
        String sql = "SELECT pp.id_periode, pp.kuota, pp.status, pp.link_spreadsheet, "
                + "pp.id_tahun, tp.nama_tahun FROM periode_ppdb pp "
                + "JOIN tahun_pelajaran tp ON tp.id_tahun = pp.id_tahun "
                + "WHERE pp.id_periode = ?";
        
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idPeriode);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                periode = new modelPeriodePPDB(
                        rs.getString("id_periode"),
                        rs.getInt("kuota"),
                        rs.getString("status"),
                        rs.getString("link_spreadsheet"),
                        rs.getString("id_tahun"));
                periode.setNamaTahun(rs.getString("nama_tahun"));
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal",
                    "Gagal mengambil data periode PPDB: " + e.getMessage());
        }
        
        return periode;
    }
}
