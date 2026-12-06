/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import java.util.UUID;

/**
 *
 * @author Al
 */
public class modelJadwalPpdb {
    private String idJadwal, kegiatan, mulai, selesai, idPeriode ;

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

    
    
    
}
