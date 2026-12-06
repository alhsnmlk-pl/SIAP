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
public class modelKelas {
    private String kelasId, namaKelas, tingkat, ruang, tahunId, waliGuruId ;

    public modelKelas() {
    }
    
    

    public modelKelas(String kelasId, String namaKelas, String tingkat, String ruang, String tahunId, String waliGuruId) {
        this.kelasId = kelasId;
        this.namaKelas = namaKelas;
        this.tingkat = tingkat;
        this.ruang = ruang;
        this.tahunId = tahunId;
        this.waliGuruId = waliGuruId;
    }
    
    

    public String getKelasId() {
        return kelasId;
    }

    public void setKelasId() {
        this.kelasId =  UUID.randomUUID().toString();
    }

    public String getNamaKelas() {
        return namaKelas;
    }

    public void setNamaKelas(String namaKelas) {
        this.namaKelas = namaKelas;
    }

    public String getTingkat() {
        return tingkat;
    }

    public void setTingkat(String tingkat) {
        this.tingkat = tingkat;
    }

    public String getRuang() {
        return ruang;
    }

    public void setRuang(String ruang) {
        this.ruang = ruang;
    }

    public String getTahunId() {
        return tahunId;
    }

    public void setTahunId(String tahunId) {
        this.tahunId = tahunId;
    }

    public String getWaliGuruId() {
        return waliGuruId;
    }

    public void setWaliGuruId(String waliGuruId) {
        this.waliGuruId = waliGuruId;
    }

    
    
    
}
