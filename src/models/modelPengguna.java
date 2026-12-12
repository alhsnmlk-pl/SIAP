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
public class modelPengguna {

    private String idPengguna, username, password, namaLengkap, email, noTelepon, role, status, dibuatPada;

    public modelPengguna() {
    }

    public modelPengguna(String idPengguna, String username, String password, String namaLengkap, String email, String noTelepon, String role, String status, String dibuatPada) {
        this.idPengguna = idPengguna;
        this.username = username;
        this.password = password;
        this.namaLengkap = namaLengkap;
        this.email = email;
        this.noTelepon = noTelepon;
        this.role = role;
        this.status = status;
        this.dibuatPada = dibuatPada;
    }

    public String getIdPengguna() {
        return idPengguna;
    }

    public void setIdPengguna() {
        this.idPengguna = UUID.randomUUID().toString();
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDibuatPada() {
        return dibuatPada;
    }

    public void setDibuatPada(String dibuatPada) {
        this.dibuatPada = dibuatPada;
    }
    
    //NEW hamdan
    // KONVERSI STATUS

    private int nilaiAktif() {
        return "Aktif".equalsIgnoreCase(status) ? 1 : 0;
    }

    private String labelAktif(int aktif) {
        return aktif == 1 ? "Aktif" : "Tidak Aktif";
    }

    // CRUD
    // Tambah
    public boolean tambah() {
        String sql = "INSERT INTO pengguna "
                + "(id_pengguna, username, password, nama_lengkap, email, no_telepon, role, aktif) "
                + "VALUES (?, ?, MD5(?), ?, ?, ?, ?, ?)";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idPengguna);
            ps.setString(2, username);
            ps.setString(3, password);
            ps.setString(4, namaLengkap);
            ps.setString(5, email);
            ps.setString(6, noTelepon);
            ps.setString(7, role);
            ps.setInt(8, "aktif".equalsIgnoreCase(status) ? 1 : 0);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menambah pengguna: " + e.getMessage());
            return false;
        }
    }
    // Ubah
    public boolean ubah() {
        String sql;
        if (password == null || password.isEmpty()) {
            sql = "UPDATE pengguna SET "
                    + "username = ?, nama_lengkap = ?, email = ?, no_telepon = ?, role = ?, aktif = ? "
                    + "WHERE id_pengguna = ?";
        } else {
            sql = "UPDATE pengguna SET "
                    + "username = ?, password = MD5(?), nama_lengkap = ?, email = ?, no_telepon = ?, role = ?, status = ? "
                    + "WHERE id_pengguna = ?";
        }

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            if (password == null || password.isEmpty()) {
                ps.setString(1, username);
                ps.setString(2, namaLengkap);
                ps.setString(3, email);
                ps.setString(4, noTelepon);
                ps.setString(5, role);
                ps.setInt(6, nilaiAktif());
                ps.setString(7, idPengguna);
            } else {
                ps.setString(1, username);
                ps.setString(2, password);
                ps.setString(3, namaLengkap);
                ps.setString(4, email);
                ps.setString(5, noTelepon);
                ps.setString(6, role);
                ps.setInt(7, nilaiAktif());
                ps.setString(8, idPengguna);
            }

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal mengubah pengguna: " + e.getMessage());
            return false;
        }
    }

    // Reset Password
    public boolean resetPassword(String passwordBaru) {
        String sql = "UPDATE pengguna SET password = MD5(?) WHERE id_pengguna = ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, passwordBaru);
            ps.setString(2, idPengguna);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal reset password: " + e.getMessage());
            return false;
        }
    }

    // Hapus
    public boolean hapus() {
        String sql = "DELETE FROM pengguna WHERE id_pengguna = ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idPengguna);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menghapus pengguna: " + e.getMessage());
            return false;
        }
    }

    // Untuk menampilkan semua
    public List<modelPengguna> tampilsemua() {
        List<modelPengguna> daftar = new ArrayList<>();

        String sql = "SELECT * FROM pengguna ORDER BY nama_lengkap ASC";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                modelPengguna pengguna = new modelPengguna(
                        rs.getString("id_pengguna"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("nama_lengkap"),
                        rs.getString("email"),
                        rs.getString("no_telepon"),
                        rs.getString("role"),
                        //rs.getString("status"),
                        rs.getInt("aktif") == 1 ? "aktif" : "tidak aktif",
                        rs.getString("dibuat_pada")
                );

                daftar.add(pengguna);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menampilkan pengguna: " + e.getMessage());
        }

        return daftar;
    }
    
   

    //Index untuk pencarian nama:
    //CREATE INDEX idx_pengguna_nama_lengkap ON pengguna (nama_lengkap);
    // Method cari pengguna
    public List<modelPengguna> cariPengguna(String keyword) {
        List<modelPengguna> daftar = new ArrayList<>();
        String sql = "SELECT * FROM pengguna "
                + "WHERE nama_lengkap LIKE ? OR username LIKE ? "
                + "ORDER BY nama_lengkap ASC";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            String pola = keyword.trim() + "%";
            ps.setString(1, pola);
            ps.setString(2, pola);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                modelPengguna pengguna = new modelPengguna(
                        rs.getString("id_pengguna"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("nama_lengkap"),
                        rs.getString("email"),
                        rs.getString("no_telepon"),
                        rs.getString("role"),
                        //rs.getString("status"),
                        labelAktif(rs.getInt("aktif")),
                        rs.getString("dibuat_pada")
                );
                daftar.add(pengguna);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal mencari pengguna: " + e.getMessage());
        }
        return daftar;
    }

    public boolean login() {
        String sql = "SELECT * FROM pengguna WHERE username = ? AND password = md5(?) AND role = ? AND aktif = 1";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, role); // tambahan by hamdan
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                session.idPengguna = (rs.getString("id_pengguna"));
                session.username = (rs.getString("username"));
                session.password = (rs.getString("password"));
                session.namalengkap = (rs.getString("nama_lengkap"));
                session.email = (rs.getString("email"));
                session.noTelepon = (rs.getString("no_telepon"));
                session.role = (rs.getString("role"));
                session.status = rs.getInt("aktif") == 1 ? "aktif" : "tidak aktif";
                session.dibuatPada = (rs.getString("dibuat_pada"));

                return true;
            } else {
                return false;
            }
        } catch (SQLException e) {
            System.out.println("Username dan Password Salah: " + e.getMessage());
        }
        return false;
    }
    //hamdan
    public void logout() {
        session.idPengguna = null;
        session.username = null;
        session.password = null;
        session.namalengkap = null;
        session.email = null;
        session.noTelepon = null;
        session.role = null;
        session.status = null;
        session.dibuatPada = null;
    }
}