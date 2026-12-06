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
public class modelPendaftar {
    private String pendaftarId, noDaftar, tanggalDaftar, nisn, namaLengkap, jenisKelamin, tempatLahir, tanggalLahir, agama, anakKe, jumlahSaudara, alamat, status, catatanVerifikasi, diverifikasiPada, sumberId, periodeId, sekolahId, diverifikasiOleh ;

    public modelPendaftar() {
    }
    
    

    public modelPendaftar(String pendaftarId, String noDaftar, String tanggalDaftar, String nisn, String namaLengkap, String jenisKelamin, String tempatLahir, String tanggalLahir, String agama, String anakKe, String jumlahSaudara, String alamat, String status, String catatanVerifikasi, String diverifikasiPada, String sumberId, String periodeId, String sekolahId, String diverifikasiOleh) {
        this.pendaftarId = pendaftarId;
        this.noDaftar = noDaftar;
        this.tanggalDaftar = tanggalDaftar;
        this.nisn = nisn;
        this.namaLengkap = namaLengkap;
        this.jenisKelamin = jenisKelamin;
        this.tempatLahir = tempatLahir;
        this.tanggalLahir = tanggalLahir;
        this.agama = agama;
        this.anakKe = anakKe;
        this.jumlahSaudara = jumlahSaudara;
        this.alamat = alamat;
        this.status = status;
        this.catatanVerifikasi = catatanVerifikasi;
        this.diverifikasiPada = diverifikasiPada;
        this.sumberId = sumberId;
        this.periodeId = periodeId;
        this.sekolahId = sekolahId;
        this.diverifikasiOleh = diverifikasiOleh;
    }
    
    

    public String getPendaftarId() {
        return pendaftarId;
    }

    public void setPendaftarId() {
        this.pendaftarId =  UUID.randomUUID().toString();
    }

    public String getNoDaftar() {
        return noDaftar;
    }

    public void setNoDaftar(String noDaftar) {
        this.noDaftar = noDaftar;
    }

    public String getTanggalDaftar() {
        return tanggalDaftar;
    }

    public void setTanggalDaftar(String tanggalDaftar) {
        this.tanggalDaftar = tanggalDaftar;
    }

    public String getNisn() {
        return nisn;
    }

    public void setNisn(String nisn) {
        this.nisn = nisn;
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

    public String getTempatLahir() {
        return tempatLahir;
    }

    public void setTempatLahir(String tempatLahir) {
        this.tempatLahir = tempatLahir;
    }

    public String getTanggalLahir() {
        return tanggalLahir;
    }

    public void setTanggalLahir(String tanggalLahir) {
        this.tanggalLahir = tanggalLahir;
    }

    public String getAgama() {
        return agama;
    }

    public void setAgama(String agama) {
        this.agama = agama;
    }

    public String getAnakKe() {
        return anakKe;
    }

    public void setAnakKe(String anakKe) {
        this.anakKe = anakKe;
    }

    public String getJumlahSaudara() {
        return jumlahSaudara;
    }

    public void setJumlahSaudara(String jumlahSaudara) {
        this.jumlahSaudara = jumlahSaudara;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCatatanVerifikasi() {
        return catatanVerifikasi;
    }

    public void setCatatanVerifikasi(String catatanVerifikasi) {
        this.catatanVerifikasi = catatanVerifikasi;
    }

    public String getDiverifikasiPada() {
        return diverifikasiPada;
    }

    public void setDiverifikasiPada(String diverifikasiPada) {
        this.diverifikasiPada = diverifikasiPada;
    }

    public String getSumberId() {
        return sumberId;
    }

    public void setSumberId(String sumberId) {
        this.sumberId = sumberId;
    }

    public String getPeriodeId() {
        return periodeId;
    }

    public void setPeriodeId(String periodeId) {
        this.periodeId = periodeId;
    }

    public String getSekolahId() {
        return sekolahId;
    }

    public void setSekolahId(String sekolahId) {
        this.sekolahId = sekolahId;
    }

    public String getDiverifikasiOleh() {
        return diverifikasiOleh;
    }

    public void setDiverifikasiOleh(String diverifikasiOleh) {
        this.diverifikasiOleh = diverifikasiOleh;
    }

    
    
    
}
