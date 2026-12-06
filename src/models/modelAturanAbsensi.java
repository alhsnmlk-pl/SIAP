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
public class modelAturanAbsensi {
    private String idAturan, berlakuMulai, berlakuSelesai, hariAktif, mulaiBerangkat, batasMasuk, tutupBerangkat, jamPulang, tutupPulang ;

    public modelAturanAbsensi() {
    }
    
    

    public modelAturanAbsensi(String idAturan, String berlakuMulai, String berlakuSelesai, String hariAktif, String mulaiBerangkat, String batasMasuk, String tutupBerangkat, String jamPulang, String tutupPulang) {
        this.idAturan = idAturan;
        this.berlakuMulai = berlakuMulai;
        this.berlakuSelesai = berlakuSelesai;
        this.hariAktif = hariAktif;
        this.mulaiBerangkat = mulaiBerangkat;
        this.batasMasuk = batasMasuk;
        this.tutupBerangkat = tutupBerangkat;
        this.jamPulang = jamPulang;
        this.tutupPulang = tutupPulang;
    }
    
    

    public String getIdAturan() {
        return idAturan;
    }

    public void setIdAturan() {
        this.idAturan =  UUID.randomUUID().toString();
    }

    public String getBerlakuMulai() {
        return berlakuMulai;
    }

    public void setBerlakuMulai(String berlakuMulai) {
        this.berlakuMulai = berlakuMulai;
    }

    public String getBerlakuSelesai() {
        return berlakuSelesai;
    }

    public void setBerlakuSelesai(String berlakuSelesai) {
        this.berlakuSelesai = berlakuSelesai;
    }

    public String getHariAktif() {
        return hariAktif;
    }

    public void setHariAktif(String hariAktif) {
        this.hariAktif = hariAktif;
    }

    public String getMulaiBerangkat() {
        return mulaiBerangkat;
    }

    public void setMulaiBerangkat(String mulaiBerangkat) {
        this.mulaiBerangkat = mulaiBerangkat;
    }

    public String getBatasMasuk() {
        return batasMasuk;
    }

    public void setBatasMasuk(String batasMasuk) {
        this.batasMasuk = batasMasuk;
    }

    public String getTutupBerangkat() {
        return tutupBerangkat;
    }

    public void setTutupBerangkat(String tutupBerangkat) {
        this.tutupBerangkat = tutupBerangkat;
    }

    public String getJamPulang() {
        return jamPulang;
    }

    public void setJamPulang(String jamPulang) {
        this.jamPulang = jamPulang;
    }

    public String getTutupPulang() {
        return tutupPulang;
    }

    public void setTutupPulang(String tutupPulang) {
        this.tutupPulang = tutupPulang;
    }

    
    
    
}
