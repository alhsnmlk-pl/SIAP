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
    private String idRiwayat, mulai, selesai, hasilAkhir, idSiswa, idKelas ;

    public modelRiwayatKelas() {
    }
    
    

    public modelRiwayatKelas(String idRiwayat, String mulai, String selesai, String hasilAkhir, String idSiswa, String idKelas) {
        this.idRiwayat = idRiwayat;
        this.mulai = mulai;
        this.selesai = selesai;
        this.hasilAkhir = hasilAkhir;
        this.idSiswa = idSiswa;
        this.idKelas = idKelas;
    }
    
    

    public String getIdRiwayat() {
        return idRiwayat;
    }

    public void setIdRiwayat() {
        this.idRiwayat =  UUID.randomUUID().toString();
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

    public String getIdSiswa() {
        return idSiswa;
    }

    public void setIdSiswa(String idSiswa) {
        this.idSiswa = idSiswa;
    }

    public String getIdKelas() {
        return idKelas;
    }

    public void setIdKelas(String idKelas) {
        this.idKelas = idKelas;
    }

    
    
    
}
