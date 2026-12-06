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
public class modelRiwayatKelas {
    private String riwayatId, mulai, selesai, hasilAkhir, siswaId, kelasId ;

    public modelRiwayatKelas() {
    }
    
    

    public modelRiwayatKelas(String riwayatId, String mulai, String selesai, String hasilAkhir, String siswaId, String kelasId) {
        this.riwayatId = riwayatId;
        this.mulai = mulai;
        this.selesai = selesai;
        this.hasilAkhir = hasilAkhir;
        this.siswaId = siswaId;
        this.kelasId = kelasId;
    }
    
    

    public String getRiwayatId() {
        return riwayatId;
    }

    public void setRiwayatId() {
        this.riwayatId =  UUID.randomUUID().toString();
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

    public String getHasilAkhir() {
        return hasilAkhir;
    }

    public void setHasilAkhir(String hasilAkhir) {
        this.hasilAkhir = hasilAkhir;
    }

    public String getSiswaId() {
        return siswaId;
    }

    public void setSiswaId(String siswaId) {
        this.siswaId = siswaId;
    }

    public String getKelasId() {
        return kelasId;
    }

    public void setKelasId(String kelasId) {
        this.kelasId = kelasId;
    }

    
    
    
}
