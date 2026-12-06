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
    private String idKelas, namaKelas, tingkat, ruang, idTahun, idWaliGuru ;

    public modelKelas() {
    }
    
    

    public modelKelas(String idKelas, String namaKelas, String tingkat, String ruang, String idTahun, String idWaliGuru) {
        this.idKelas = idKelas;
        this.namaKelas = namaKelas;
        this.tingkat = tingkat;
        this.ruang = ruang;
        this.idTahun = idTahun;
        this.idWaliGuru = idWaliGuru;
    }
    
    

    public String getIdKelas() {
        return idKelas;
    }

    public void setIdKelas() {
        this.idKelas =  UUID.randomUUID().toString();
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

    public String getIdTahun() {
        return idTahun;
    }

    public void setIdTahun(String idTahun) {
        this.idTahun = idTahun;
    }

    public String getIdWaliGuru() {
        return idWaliGuru;
    }

    public void setIdWaliGuru(String idWaliGuru) {
        this.idWaliGuru = idWaliGuru;
    }

    
    
    
}
