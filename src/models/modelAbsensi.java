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
public class modelAbsensi {
    private String idAbsensi, tanggal, status, berangkatPada, pulangPada, metodeBerangkat, metodePulang, catatan, idRiwayat, idAturan, dicatatOleh ;

    public modelAbsensi() {
    }
    
    

    public modelAbsensi(String idAbsensi, String tanggal, String status, String berangkatPada, String pulangPada, String metodeBerangkat, String metodePulang, String catatan, String idRiwayat, String idAturan, String dicatatOleh) {
        this.idAbsensi = idAbsensi;
        this.tanggal = tanggal;
        this.status = status;
        this.berangkatPada = berangkatPada;
        this.pulangPada = pulangPada;
        this.metodeBerangkat = metodeBerangkat;
        this.metodePulang = metodePulang;
        this.catatan = catatan;
        this.idRiwayat = idRiwayat;
        this.idAturan = idAturan;
        this.dicatatOleh = dicatatOleh;
    }
    
    

    public String getIdAbsensi() {
        return idAbsensi;
    }

    public void setIdAbsensi() {
        this.idAbsensi =  UUID.randomUUID().toString();
    }

    public String getTanggal() {
        return tanggal;
    }

    public void setTanggal(String tanggal) {
        this.tanggal = tanggal;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getBerangkatPada() {
        return berangkatPada;
    }

    public void setBerangkatPada(String berangkatPada) {
        this.berangkatPada = berangkatPada;
    }

    public String getPulangPada() {
        return pulangPada;
    }

    public void setPulangPada(String pulangPada) {
        this.pulangPada = pulangPada;
    }

    public String getMetodeBerangkat() {
        return metodeBerangkat;
    }

    public void setMetodeBerangkat(String metodeBerangkat) {
        this.metodeBerangkat = metodeBerangkat;
    }

    public String getMetodePulang() {
        return metodePulang;
    }

    public void setMetodePulang(String metodePulang) {
        this.metodePulang = metodePulang;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }

    public String getIdRiwayat() {
        return idRiwayat;
    }

    public void setIdRiwayat(String idRiwayat) {
        this.idRiwayat = idRiwayat;
    }

    public String getIdAturan() {
        return idAturan;
    }

    public void setIdAturan(String idAturan) {
        this.idAturan = idAturan;
    }

    public String getDicatatOleh() {
        return dicatatOleh;
    }

    public void setDicatatOleh(String dicatatOleh) {
        this.dicatatOleh = dicatatOleh;
    }

    
    
    
}
