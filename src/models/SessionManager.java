/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Properties;

/**
 *
 * @author Al
 */
public class SessionManager {
    
    private static final String SESSION_FILE = "siap_session.dat";
    private static final String KEY_ID = "id";
    private static final String KEY_USERNAME = "u";
    private static final String KEY_NAMA = "n";
    private static final String KEY_EMAIL = "e";
    private static final String KEY_TELEPON = "t";
    private static final String KEY_ROLE = "r";
    private static final String KEY_TOKEN = "token";
    
    // simpan session ke file lokal
    public static boolean simpanSession(String idPengguna, String username, String nama, 
                                       String email, String telepon, String role) {
        Properties prop = new Properties();
        
        try {
            // encode data session
            prop.setProperty(KEY_ID, encode(idPengguna));
            prop.setProperty(KEY_USERNAME, encode(username));
            prop.setProperty(KEY_NAMA, encode(nama));
            prop.setProperty(KEY_EMAIL, encode(email != null ? email : ""));
            prop.setProperty(KEY_TELEPON, encode(telepon != null ? telepon : ""));
            prop.setProperty(KEY_ROLE, encode(role));
            
            // buat token validasi sederhana
            String token = generateToken(idPengguna, username, role);
            prop.setProperty(KEY_TOKEN, token);
            
            // simpan ke file
            File sessionFile = new File(SESSION_FILE);
            try (FileOutputStream out = new FileOutputStream(sessionFile)) {
                prop.store(out, "SIAP Session");
            }
            
            return true;
        } catch (Exception e) {
            System.err.println("gagal simpan session: " + e.getMessage());
            return false;
        }
    }
    
    // load session dari file lokal
    public static boolean loadSession() {
        File sessionFile = new File(SESSION_FILE);
        
        if (!sessionFile.exists()) {
            return false;
        }
        
        Properties prop = new Properties();
        
        try (FileInputStream in = new FileInputStream(sessionFile)) {
            prop.load(in);
            
            // decode data
            String idPengguna = decode(prop.getProperty(KEY_ID));
            String username = decode(prop.getProperty(KEY_USERNAME));
            String nama = decode(prop.getProperty(KEY_NAMA));
            String email = decode(prop.getProperty(KEY_EMAIL));
            String telepon = decode(prop.getProperty(KEY_TELEPON));
            String role = decode(prop.getProperty(KEY_ROLE));
            String token = prop.getProperty(KEY_TOKEN);
            
            // validasi token
            String expectedToken = generateToken(idPengguna, username, role);
            if (!expectedToken.equals(token)) {
                // token tidak valid, hapus session
                hapusSession();
                return false;
            }
            
            // set session global
            session.idPengguna = idPengguna;
            session.username = username;
            session.namalengkap = nama;
            session.email = email.isEmpty() ? null : email;
            session.noTelepon = telepon.isEmpty() ? null : telepon;
            session.role = role;
            
            return true;
        } catch (Exception e) {
            System.err.println("gagal load session: " + e.getMessage());
            return false;
        }
    }
    
    // hapus session file
    public static void hapusSession() {
        File sessionFile = new File(SESSION_FILE);
        if (sessionFile.exists()) {
            sessionFile.delete();
        }
        
        // clear session global
        session.idPengguna = null;
        session.username = null;
        session.namalengkap = null;
        session.email = null;
        session.noTelepon = null;
        session.role = null;
        session.status = null;
        session.dibuatPada = null;
    }
    
    // encode string ke base64
    private static String encode(String data) {
        if (data == null) {
            return "";
        }
        return Base64.getEncoder().encodeToString(data.getBytes(StandardCharsets.UTF_8));
    }
    
    // decode base64 ke string
    private static String decode(String encoded) {
        if (encoded == null || encoded.isEmpty()) {
            return "";
        }
        return new String(Base64.getDecoder().decode(encoded), StandardCharsets.UTF_8);
    }
    
    // generate token validasi sederhana menggunakan sha-256
    private static String generateToken(String idPengguna, String username, String role) {
        try {
            String data = idPengguna + username + role + "SIAP_SECRET_KEY";
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(data.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            return "";
        }
    }
}
