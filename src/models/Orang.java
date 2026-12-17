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
    
    // constructor kosong
    public Orang() {
    }
    
    // constructor dengan parameter
    public Orang(String id, String nama, String jenisKelamin, String noTelepon) {
        this.id = id;
        this.nama = nama;
        this.jenisKelamin = jenisKelamin;
        this.noTelepon = noTelepon;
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
    
    // method untuk polymorphism
    // class turunan bisa override method ini
    public String getInfoLengkap() {
        return "orang " + nama;
    }
    
    // method untuk validasi data
    // class turunan bisa override method ini
    public boolean validasiData() {
        return nama != null && !nama.isEmpty();
    }
    
    // method yang bisa digunakan semua turunan
    public String getJenisKelaminSingkat() {
        if (jenisKelamin == null) {
            return "";
        }
        return jenisKelamin.equalsIgnoreCase("laki-laki") ? "L" : "P";
    }
}
