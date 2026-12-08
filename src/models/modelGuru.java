/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import config.koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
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
  
    
    // CRUD 
    // Tambah Guru
    public boolean tambah() {
        String sql = "INSERT INTO guru "
                + "(id_guru, nip, nama_guru, jenis_kelamin, "
                + "mata_pelajaran, no_telepon, aktif) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idGuru);
            ps.setString(2, nip);
            ps.setString(3, namaGuru);
            ps.setString(4, jenisKelamin);
            ps.setString(5, mataPelajaran);
            ps.setString(6, noTelepon);
            ps.setInt(7, "Aktif".equalsIgnoreCase(aktif) ? 1 : 0);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(
                    null, "Gagal",
                    "Gagal menambah guru: " + e.getMessage());
            return false;
        }
    }

    // Ubah Guru
    public boolean ubah() {

        String sql = "UPDATE guru SET "
                + "nip = ?, nama_guru = ?, jenis_kelamin = ?, "
                + "mata_pelajaran = ?, no_telepon = ?, aktif = ? "
                + "WHERE id_guru = ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, nip);
            ps.setString(2, namaGuru);
            ps.setString(3, jenisKelamin);
            ps.setString(4, mataPelajaran);
            ps.setString(5, noTelepon);
            ps.setInt(6, "Aktif".equalsIgnoreCase(aktif) ? 1 : 0);
            ps.setString(7, idGuru);
            
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(
                    null, "Gagal",
                    "Gagal mengubah guru: " + e.getMessage());
            return false;
        }
    }

    // Hapus Guru
    public boolean hapus() {

        String sql = "DELETE FROM guru WHERE id_guru = ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idGuru);
            

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(
                    null, "Gagal",
                    "Gagal menghapus guru: " + e.getMessage());
            return false;
        }
    }

   // TAMPIL SEMUA DATA GURU
    public List<modelGuru> tampilSemua() {
        List<modelGuru> daftar = new ArrayList<>();

        String sql = "SELECT * FROM guru ORDER BY nama_guru ASC";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                modelGuru guru = new modelGuru(
                        rs.getString("id_guru"),
                        rs.getString("nip"),
                        rs.getString("nama_guru"),
                        rs.getString("jenis_kelamin"),
                        rs.getString("mata_pelajaran"),
                        rs.getString("no_telepon"),
                        rs.getInt("aktif") == 1 ? "Aktif" : "Tidak Aktif"
                );

                daftar.add(guru);
            }

        } catch (SQLException e) {
            System.out.println("Gagal menampilkan data guru: " + e.getMessage());
        }

        return daftar;
    }

}
