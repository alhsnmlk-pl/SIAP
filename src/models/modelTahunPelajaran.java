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
public class modelTahunPelajaran {
    private String idTahun, namaTahun, tanggalMulai, tanggalSelesai, aktif ;

    public modelTahunPelajaran() {
    }
    
    

    public modelTahunPelajaran(String idTahun, String namaTahun, String tanggalMulai, String tanggalSelesai, String aktif) {
        this.idTahun = idTahun;
        this.namaTahun = namaTahun;
        this.tanggalMulai = tanggalMulai;
        this.tanggalSelesai = tanggalSelesai;
        this.aktif = aktif;
    }
    
    

    public String getIdTahun() {
        return idTahun;
    }

    public void setIdTahun() {
        this.idTahun =  UUID.randomUUID().toString();
    }

    public String getNamaTahun() {
        return namaTahun;
    }

    public void setNamaTahun(String namaTahun) {
        this.namaTahun = namaTahun;
    }

    public String getTanggalMulai() {
        return tanggalMulai;
    }

    public void setTanggalMulai(String tanggalMulai) {
        this.tanggalMulai = tanggalMulai;
    }

    public String getTanggalSelesai() {
        return tanggalSelesai;
    }

    public void setTanggalSelesai(String tanggalSelesai) {
        this.tanggalSelesai = tanggalSelesai;
    }

    public String getAktif() {
        return aktif;
    }

    public void setAktif(String aktif) {
        this.aktif = aktif;
    }

    
    
    
}
