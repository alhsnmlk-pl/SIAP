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
public class modelSiswa {
    private String siswaId, nis, namaLengkap, jenisKelamin, namaWali, alamat, statusSiswa, tanggalMasuk, tanggalKeluar, pendaftarId ;

    public modelSiswa() {
    }
    
    

    public modelSiswa(String siswaId, String nis, String namaLengkap, String jenisKelamin, String namaWali, String alamat, String statusSiswa, String tanggalMasuk, String tanggalKeluar, String pendaftarId) {
        this.siswaId = siswaId;
        this.nis = nis;
        this.namaLengkap = namaLengkap;
        this.jenisKelamin = jenisKelamin;
        this.namaWali = namaWali;
        this.alamat = alamat;
        this.statusSiswa = statusSiswa;
        this.tanggalMasuk = tanggalMasuk;
        this.tanggalKeluar = tanggalKeluar;
        this.pendaftarId = pendaftarId;
    }
    
    

    public String getSiswaId() {
        return siswaId;
    }

    public void setSiswaId() {
        this.siswaId =  UUID.randomUUID().toString();
    }

    public String getNis() {
        return nis;
    }

    public void setNis(String nis) {
        this.nis = nis;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public void setNamaLengkap(String namaLengkap) {
        this.namaLengkap = namaLengkap;
    }

    public String getJenisKelamin() {
        return jenisKelamin;
    }

    public void setJenisKelamin(String jenisKelamin) {
        this.jenisKelamin = jenisKelamin;
    }

    public String getNamaWali() {
        return namaWali;
    }

    public void setNamaWali(String namaWali) {
        this.namaWali = namaWali;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public String getStatusSiswa() {
        return statusSiswa;
    }

    public void setStatusSiswa(String statusSiswa) {
        this.statusSiswa = statusSiswa;
    }

    public String getTanggalMasuk() {
        return tanggalMasuk;
    }

    public void setTanggalMasuk(String tanggalMasuk) {
        this.tanggalMasuk = tanggalMasuk;
    }

    public String getTanggalKeluar() {
        return tanggalKeluar;
    }

    public void setTanggalKeluar(String tanggalKeluar) {
        this.tanggalKeluar = tanggalKeluar;
    }

    public String getPendaftarId() {
        return pendaftarId;
    }

    public void setPendaftarId(String pendaftarId) {
        this.pendaftarId = pendaftarId;
    }

    
    
    
}
