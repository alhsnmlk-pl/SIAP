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
    private String sinkronTerakhir;
    private String idTahun;

    public modelPeriodePPDB() {
    }

    public modelPeriodePPDB(String idPeriode, int kuota, String status, String linkSpreadsheet, String sinkronTerakhir, String idTahun) {
        this.idPeriode = idPeriode;
        this.kuota = kuota;
        this.status = status;
        this.linkSpreadsheet = linkSpreadsheet;
        this.sinkronTerakhir = sinkronTerakhir;
        this.idTahun = idTahun;
    }

    public String getIdPeriode() {
        return idPeriode;
    }

    public void setIdPeriode() {
        this.idPeriode = UUID.randomUUID().toString();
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


    public String getSinkronTerakhir() {
        return sinkronTerakhir;
    }

    public void setSinkronTerakhir(String sinkronTerakhir) {
        this.sinkronTerakhir = sinkronTerakhir;
    }

    public String getIdTahun() {
        return idTahun;
    }

    public void setIdTahun(String idTahun) {
        this.idTahun = idTahun;
    }

    // query pembuatan view
    // CREATE VIEW view_periode_ppdb AS
    // SELECT periode_ppdb.id_periode, periode_ppdb.kuota,
    //        periode_ppdb.status, periode_ppdb.link_spreadsheet,
    //        periode_ppdb.sinkron_terakhir, periode_ppdb.id_tahun,
    //        tahun_pelajaran.nama_tahun
    // FROM periode_ppdb
    // JOIN tahun_pelajaran
    //   ON periode_ppdb.id_tahun = tahun_pelajaran.id_tahun
    // ORDER BY periode_ppdb.sinkron_terakhir DESC
    
    // menampilkan semua periode ppdb
    public List<modelPeriodePPDB> tampilsemua() {
        List<modelPeriodePPDB> daftarPeriode = new ArrayList<>();
        String sql
                = "SELECT * FROM view_periode_ppdb";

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
                        rs.getString("sinkron_terakhir"),
                        rs.getString("nama_tahun"));
                daftarPeriode.add(periode);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menampilkan periode PPDB: " + e.getMessage());
        }

        return daftarPeriode;
    }

}
