/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

/**
 *
 * @author Al
 */
public class modelQrSiswa {
    private String tokenQr, dibuatPada, dirotasiPada, aktif, idSiswa ;

    public modelQrSiswa() {
    }
    
    

    public modelQrSiswa(String tokenQr, String dibuatPada, String dirotasiPada, String aktif, String idSiswa) {
        this.tokenQr = tokenQr;
        this.dibuatPada = dibuatPada;
        this.dirotasiPada = dirotasiPada;
        this.aktif = aktif;
        this.idSiswa = idSiswa;
    }
    
    

    public String getTokenQr() {
        return tokenQr;
    }

    public void setTokenQr(String tokenQr) {
        this.tokenQr = tokenQr;
    }

    public String getDibuatPada() {
        return dibuatPada;
    }

    public void setDibuatPada(String dibuatPada) {
        this.dibuatPada = dibuatPada;
    }

    public String getDirotasiPada() {
        return dirotasiPada;
    }

    public void setDirotasiPada(String dirotasiPada) {
        this.dirotasiPada = dirotasiPada;
    }

    public String getAktif() {
        return aktif;
    }

    public void setAktif(String aktif) {
        this.aktif = aktif;
    }

    public String getIdSiswa() {
        return idSiswa;
    }

    public void setIdSiswa(String idSiswa) {
        this.idSiswa = idSiswa;
    }

    
    
    
}
