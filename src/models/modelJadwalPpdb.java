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
public class modelJadwalPpdb {
    private String idJadwal, kegiatan, mulai, selesai, idPeriode ;
    private String namaTahun;
    public modelJadwalPpdb() {
    }
    
    

    public modelJadwalPpdb(String idJadwal, String kegiatan, String mulai, String selesai, String idPeriode) {
        this.idJadwal = idJadwal;
        this.kegiatan = kegiatan;
        this.mulai = mulai;
        this.selesai = selesai;
        this.idPeriode = idPeriode;
    }
    
    

    public String getIdJadwal() {
        return idJadwal;
    }

    public void setIdJadwal() {
        this.idJadwal =  UUID.randomUUID().toString();
    }

    public String getKegiatan() {
        return kegiatan;
    }

    public void setKegiatan(String kegiatan) {
        this.kegiatan = kegiatan;
    }

    public String getMulai() {
        return mulai;
    }

    public void setMulai(String mulai) {
        this.mulai = mulai;
    }

    public String getSelesai() {
        return selesai;
    }

    public void setSelesai(String selesai) {
        this.selesai = selesai;
    }

    public String getIdPeriode() {
        return idPeriode;
    }

    public void setIdPeriode(String idPeriode) {
        this.idPeriode = idPeriode;
    }
    
    public String getNamaTahun(){
        return namaTahun;
    }
    
    public void setNamaTahun(String namaTahun){
        this.namaTahun = namaTahun;
    }
    
    
    public List<modelPeriodePPDB> tampilsemua() {
        List<modelPeriodePPDB> daftarPeriode = new ArrayList<>();
        String sql = "SELECT * FROM view_jadwal_ppdb";
        
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                modelPeriodePPDB periode = new modelPeriodePPDB(
                        rs.getString("id_jadwal"),
                        rs.getInt("kegiatan"),
                        rs.getString("muali"),
                        rs.getString("selesai"),
                        rs.getString("id_periode")
                );
                setNamaTahun(rs.getString("nama_Tahun"));
                daftarPeriode.add(periode);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menampilkan jadwal PPDB : " + e.getMessage());
        }
        
        return daftarPeriode;
    }

    
    
    
}
