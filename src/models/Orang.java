/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

/**
 *
 * @author Al
 */
public class Orang {
    
    protected String id;
    protected String nama;
    protected String jenisKelamin;
    protected String noTelepon;
    protected String email;
    protected String alamat;
    
    // constructor kosong
    public Orang() {
    }
    
    // constructor dengan parameter dasar
    public Orang(String id, String nama, String jenisKelamin, String noTelepon) {
        this.id = id;
        this.nama = nama;
        this.jenisKelamin = jenisKelamin;
        this.noTelepon = noTelepon;
    }
    
    // constructor lengkap dengan email dan alamat
    public Orang(String id, String nama, String jenisKelamin, String noTelepon, 
                 String email, String alamat) {
        this.id = id;
        this.nama = nama;
        this.jenisKelamin = jenisKelamin;
        this.noTelepon = noTelepon;
        this.email = email;
        this.alamat = alamat;
    }
    
    // getter dan setter
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getNama() {
        return nama;
    }
    
    public void setNama(String nama) {
        this.nama = nama;
    }
    
    public String getJenisKelamin() {
        return jenisKelamin;
    }
    
    public void setJenisKelamin(String jenisKelamin) {
        this.jenisKelamin = jenisKelamin;
    }
    
    public String getNoTelepon() {
        return noTelepon;
    }
    
    public void setNoTelepon(String noTelepon) {
        this.noTelepon = noTelepon;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getAlamat() {
        return alamat;
    }
    
    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }
    
    // Method utility yang berguna untuk display
    public String getJenisKelaminSingkat() {
        if (jenisKelamin == null || jenisKelamin.isEmpty()) {
            return "-";
        }
        return jenisKelamin.equalsIgnoreCase("Laki-laki") ? "L" : "P";
    }
    
    // Method untuk validasi apakah data minimal lengkap
    public boolean isDataLengkap() {
        return nama != null && !nama.trim().isEmpty() 
                && jenisKelamin != null && !jenisKelamin.trim().isEmpty();
    }
    
    // Method untuk format nomor telepon dengan validasi
    public String getNoTeleponFormatted() {
        if (noTelepon == null || noTelepon.trim().isEmpty()) {
            return "-";
        }
        return noTelepon.trim();
    }
    
    // Method untuk mendapatkan inisial nama
    public String getInisial() {
        if (nama == null || nama.trim().isEmpty()) {
            return "";
        }
        String[] parts = nama.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        }
        return (parts[0].charAt(0) + "" + parts[parts.length - 1].charAt(0)).toUpperCase();
    }
}
