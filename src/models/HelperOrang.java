/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import java.util.List;

/**
 *
 * @author Al
 */
public class HelperOrang {
    
    // contoh penggunaan polymorphism
    // method ini bisa menerima semua turunan class Orang
    public static String tampilkanInfo(Orang orang) {
        if (orang == null) {
            return "data kosong";
        }
        return orang.getInfoLengkap();
    }
    
    // validasi multiple orang sekaligus menggunakan polymorphism
    public static boolean validasiSemuaData(List<Orang> daftarOrang) {
        if (daftarOrang == null || daftarOrang.isEmpty()) {
            return false;
        }
        
        for (Orang orang : daftarOrang) {
            if (!orang.validasiData()) {
                return false;
            }
        }
        return true;
    }
    
    // method untuk menampilkan ringkasan data orang
    public static String buatRingkasan(Orang orang) {
        if (orang == null) {
            return "tidak ada data";
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("nama: ").append(orang.getNama()).append("\n");
        sb.append("jenis kelamin: ").append(orang.getJenisKelamin()).append("\n");
        sb.append("info: ").append(orang.getInfoLengkap());
        
        return sb.toString();
    }
    
    // method untuk filter berdasarkan jenis kelamin
    public static int hitungBerdasarkanJenisKelamin(List<Orang> daftarOrang, String jenisKelamin) {
        if (daftarOrang == null || jenisKelamin == null) {
            return 0;
        }
        
        int jumlah = 0;
        for (Orang orang : daftarOrang) {
            if (jenisKelamin.equalsIgnoreCase(orang.getJenisKelamin())) {
                jumlah++;
            }
        }
        return jumlah;
    }
}
