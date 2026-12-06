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
public class modelPengguna {
    private String idPengguna, username, password, namaLengkap, email, noTelepon, role, aktif, dibuatPada, terakhirLogin ;

    public modelPengguna() {
    }
    
    

    public modelPengguna(String idPengguna, String username, String password, String namaLengkap, String email, String noTelepon, String role, String aktif, String dibuatPada, String terakhirLogin) {
        this.idPengguna = idPengguna;
        this.username = username;
        this.password = password;
        this.namaLengkap = namaLengkap;
        this.email = email;
        this.noTelepon = noTelepon;
        this.role = role;
        this.aktif = aktif;
        this.dibuatPada = dibuatPada;
        this.terakhirLogin = terakhirLogin;
    }
    
    

    public String getIdPengguna() {
        return idPengguna;
    }

    public void setIdPengguna() {
        this.idPengguna =  UUID.randomUUID().toString();
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public void setNamaLengkap(String namaLengkap) {
        this.namaLengkap = namaLengkap;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNoTelepon() {
        return noTelepon;
    }

    public void setNoTelepon(String noTelepon) {
        this.noTelepon = noTelepon;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getAktif() {
        return aktif;
    }

    public void setAktif(String aktif) {
        this.aktif = aktif;
    }

    public String getDibuatPada() {
        return dibuatPada;
    }

    public void setDibuatPada(String dibuatPada) {
        this.dibuatPada = dibuatPada;
    }

    public String getTerakhirLogin() {
        return terakhirLogin;
    }

    public void setTerakhirLogin(String terakhirLogin) {
        this.terakhirLogin = terakhirLogin;
    }

    
    
    
}
