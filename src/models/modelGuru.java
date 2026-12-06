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
public class modelGuru {
    private String idGuru, nip, namaGuru, jenisKelamin, mataPelajaran, noTelepon, aktif ;

    public modelGuru() {
    }
    
    

    public modelGuru(String idGuru, String nip, String namaGuru, String jenisKelamin, String mataPelajaran, String noTelepon, String aktif) {
        this.idGuru = idGuru;
        this.nip = nip;
        this.namaGuru = namaGuru;
        this.jenisKelamin = jenisKelamin;
        this.mataPelajaran = mataPelajaran;
        this.noTelepon = noTelepon;
        this.aktif = aktif;
    }
    
    

    public String getIdGuru() {
        return idGuru;
    }

    public void setIdGuru() {
        this.idGuru =  UUID.randomUUID().toString();
    }

    public String getNip() {
        return nip;
    }

    public void setNip(String nip) {
        this.nip = nip;
    }

    public String getNamaGuru() {
        return namaGuru;
    }

    public void setNamaGuru(String namaGuru) {
        this.namaGuru = namaGuru;
    }

    public String getJenisKelamin() {
        return jenisKelamin;
    }

    public void setJenisKelamin(String jenisKelamin) {
        this.jenisKelamin = jenisKelamin;
    }

    public String getMataPelajaran() {
        return mataPelajaran;
    }

    public void setMataPelajaran(String mataPelajaran) {
        this.mataPelajaran = mataPelajaran;
    }

    public String getNoTelepon() {
        return noTelepon;
    }

    public void setNoTelepon(String noTelepon) {
        this.noTelepon = noTelepon;
    }

    public String getAktif() {
        return aktif;
    }

    public void setAktif(String aktif) {
        this.aktif = aktif;
    }

    
    
    
}
