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
public class modelAsalSekolah {
    private String sekolahId, namaSekolah, alamatSekolah ;

    public modelAsalSekolah() {
    }
    
    

    public modelAsalSekolah(String sekolahId, String namaSekolah, String alamatSekolah) {
        this.sekolahId = sekolahId;
        this.namaSekolah = namaSekolah;
        this.alamatSekolah = alamatSekolah;
    }
    
    

    public String getSekolahId() {
        return sekolahId;
    }

    public void setSekolahId() {
        this.sekolahId =  UUID.randomUUID().toString();
    }

    public String getNamaSekolah() {
        return namaSekolah;
    }

    public void setNamaSekolah(String namaSekolah) {
        this.namaSekolah = namaSekolah;
    }

    public String getAlamatSekolah() {
        return alamatSekolah;
    }

    public void setAlamatSekolah(String alamatSekolah) {
        this.alamatSekolah = alamatSekolah;
    }

    
    
    
}
