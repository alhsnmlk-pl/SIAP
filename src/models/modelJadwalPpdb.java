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
    private String jadwalId, kegiatan, mulai, selesai, periodeId ;

    public modelJadwalPpdb() {
    }
    
    

    public modelJadwalPpdb(String jadwalId, String kegiatan, String mulai, String selesai, String periodeId) {
        this.jadwalId = jadwalId;
        this.kegiatan = kegiatan;
        this.mulai = mulai;
        this.selesai = selesai;
        this.periodeId = periodeId;
    }
    
    

    public String getJadwalId() {
        return jadwalId;
    }

    public void setJadwalId() {
        this.jadwalId =  UUID.randomUUID().toString();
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

    public String getPeriodeId() {
        return periodeId;
    }

    public void setPeriodeId(String periodeId) {
        this.periodeId = periodeId;
    }

    
    
    
}
