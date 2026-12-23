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
public class modelPengguna extends Orang {

    private String idPengguna, username, password, namaLengkap, email, role, status, dibuatPada;
    private String terakhirMasuk;

    public modelPengguna() {
        super();
    }

    public modelPengguna(String idPengguna, String username, String password, String namaLengkap, String email, String noTelepon, String role, String status, String dibuatPada) {
        super(idPengguna, namaLengkap, null, noTelepon);
        this.idPengguna = idPengguna;
        this.username = username;
        this.password = password;
        this.namaLengkap = namaLengkap;
        this.email = email;
        this.role = role;
        this.status = status;
        this.dibuatPada = dibuatPada;
    }

    public String getIdPengguna() {
        return idPengguna;
    }

    public void setIdPengguna() {
        this.idPengguna = UUID.randomUUID().toString();
        this.id = this.idPengguna;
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
        this.nama = namaLengkap;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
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

    public String getTerakhirMasuk() {
        return terakhirMasuk;
    }

    public void setTerakhirMasuk(String terakhirMasuk) {
        this.terakhirMasuk = terakhirMasuk;
    }
    
    // getter dan setter untuk atribut dari parent yang digunakan langsung
    public String getNoTelepon() {
        return noTelepon;
    }
    
    public void setNoTelepon(String noTelepon) {
        this.noTelepon = noTelepon;
        super.setNoTelepon(noTelepon);
    }

    // CRUD
    // Tambah
    public boolean tambah() {
        String sql = "INSERT INTO pengguna "
                + "(id_pengguna, username, password, nama_lengkap, email, no_telepon, role, status) "
                + "VALUES (?, ?, MD5(?), ?, ?, ?, ?, ?)";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idPengguna);
            ps.setString(2, username);
            ps.setString(3, password);
            ps.setString(4, namaLengkap);
            ps.setString(5, email);
            ps.setString(6, noTelepon);
            ps.setString(7, role);
            ps.setString(8, status);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menambah pengguna: " + models.DatabaseErrorLogger.pesanAman(e));
            return false;
        }
    }

    // Ubah
    public boolean ubah() {
        String sql;
        if (password == null || password.isEmpty()) {
            sql = "UPDATE pengguna SET "
                    + "username = ?, nama_lengkap = ?, email = ?, no_telepon = ?, role = ?, status = ? "
                    + "WHERE id_pengguna = ?";
        } else {
            sql = "UPDATE pengguna SET "
                    + "username = ?, password = MD5(?), nama_lengkap = ?, email = ?, no_telepon = ?, role = ?, status = ? "
                    + "WHERE id_pengguna = ?";
        }

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);

            if (password == null || password.isEmpty()) {
                ps.setString(1, username);
                ps.setString(2, namaLengkap);
                ps.setString(3, email);
                ps.setString(4, noTelepon);
                ps.setString(5, role);
                ps.setString(6, status);
                ps.setString(7, idPengguna);
            } else {
                ps.setString(1, username);
                ps.setString(2, password);
                ps.setString(3, namaLengkap);
                ps.setString(4, email);
                ps.setString(5, noTelepon);
                ps.setString(6, role);
                ps.setString(7, status);
                ps.setString(8, idPengguna);
            }

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal mengubah pengguna: " + models.DatabaseErrorLogger.pesanAman(e));
            return false;
        }
    }

    // Hapus
    public boolean hapus() {
        String sql = "DELETE FROM pengguna WHERE id_pengguna = ?";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idPengguna);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menghapus pengguna: " + models.DatabaseErrorLogger.pesanAman(e));
            return false;
        }
    }

    // Untuk menampilkan semua
    public List<modelPengguna> tampilsemua() {
        List<modelPengguna> daftar = new ArrayList<>();

        String sql = "SELECT * FROM pengguna ORDER BY nama_lengkap ASC";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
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
                        rs.getString("status"),
                        rs.getString("dibuat_pada")
                );

                daftar.add(pengguna);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menampilkan pengguna: " + models.DatabaseErrorLogger.pesanAman(e));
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

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);
            String pola = "%" + keyword.trim() + "%";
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
                        rs.getString("status"),
                        rs.getString("dibuat_pada")
                );
                daftar.add(pengguna);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal mencari pengguna: " + models.DatabaseErrorLogger.pesanAman(e));
        }
        return daftar;
    }

    // ==================================================================================
    // LOGIN - Log otomatis via Database Trigger (100% Automatic)
    // ==================================================================================
    // Proses:
    // 1. Java: UPDATE pengguna SET last_login = NOW()
    // 2. Trigger: trg_after_update_pengguna_login (AFTER UPDATE pengguna)
    // 3. Trigger otomatis: INSERT INTO log_login (id_log_login, id_pengguna, waktu_login)
    //    - id_log_login: Auto UUID() oleh trigger
    //    - id_pengguna: Dari NEW.id_pengguna
    //    - waktu_login: Dari NEW.last_login
    // 
    // TIDAK ADA INSERT MANUAL KE log_login!
    // Semua logging 100% otomatis oleh database trigger.
    // ==================================================================================
    // login tanpa remember me
    public boolean login() {
        return login(false);
    }
    
    // login dengan opsi remember me
    public boolean login(boolean rememberMe) {
        String sql = "SELECT * FROM pengguna WHERE username = ? AND password = md5(?) AND role = ? AND status = 'aktif'";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, role);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                session.idPengguna = (rs.getString("id_pengguna"));
                session.username = (rs.getString("username"));
                session.password = (rs.getString("password"));
                session.namalengkap = (rs.getString("nama_lengkap"));
                session.email = (rs.getString("email"));
                session.noTelepon = (rs.getString("no_telepon"));
                session.role = (rs.getString("role"));
                session.status = (rs.getString("status"));
                session.dibuatPada = (rs.getString("dibuat_pada"));

                // UPDATE last_login → Trigger OTOMATIS catat log_login
                // Trigger: trg_after_update_pengguna_login
                // TIDAK ADA INSERT manual ke log_login!
                String sqlUpdateLogin = "UPDATE pengguna SET last_login = NOW() WHERE id_pengguna = ?";
                try (PreparedStatement psUpdate = conn.prepareStatement(sqlUpdateLogin)) {
                    psUpdate.setString(1, session.idPengguna);
                    psUpdate.executeUpdate();
                    // Setelah UPDATE ini, trigger otomatis INSERT ke log_login
                } catch (SQLException e) {
                    System.err.println("Warning: Gagal update last_login: " + models.DatabaseErrorLogger.pesanAman(e));
                }
                
                // simpan session jika remember me dicentang
                if (rememberMe) {
                    SessionManager.simpanSession(
                        session.idPengguna,
                        session.username,
                        session.namalengkap,
                        session.email,
                        session.noTelepon,
                        session.role
                    );
                }

                return true;
            } else {
                return false;
            }
        } catch (SQLException e) {
            System.out.println("Username dan Password Salahhh: " + models.DatabaseErrorLogger.pesanAman(e));
        }
        return false;
    }

    // hamdan
    public void logout() {
        // hapus session file
        SessionManager.hapusSession();
    }

    // Mengambil data profil pengguna
    public modelPengguna ambilProfil(String idPengguna) {

        String sql = "SELECT p.*, (SELECT MAX(l.waktu_login) FROM log_login l "
                + "WHERE l.id_pengguna = p.id_pengguna) AS terakhir_masuk "
                + "FROM pengguna p WHERE p.id_pengguna = ?";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idPengguna);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                modelPengguna pengguna = new modelPengguna(
                        rs.getString("id_pengguna"),
                        rs.getString("username"),
                        null,
                        rs.getString("nama_lengkap"),
                        rs.getString("email"),
                        rs.getString("no_telepon"),
                        rs.getString("role"),
                        rs.getString("status"),
                        rs.getString("dibuat_pada")
                );
                pengguna.setTerakhirMasuk(rs.getString("terakhir_masuk"));
                return pengguna;
            }

        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(
                    null,
                    "Gagal",
                    "Gagal mengambil profil: " + models.DatabaseErrorLogger.pesanAman(e)
            );
        }

        return null;
    }

    // Mengubah data profil pengguna
    public boolean ubahProfil(
            String idPengguna,
            String sandiLama,
            String sandiBaru) {

        boolean ubahPassword = sandiLama != null
                && !sandiLama.isEmpty();

        String sql;

        if (ubahPassword) {
            sql = "UPDATE pengguna SET "
                    + "nama_lengkap = ?, "
                    + "username = ?, "
                    + "email = ?, "
                    + "no_telepon = ?, "
                    + "password = MD5(?) "
                    + "WHERE id_pengguna = ? "
                    + "AND password = MD5(?)";
        } else {
            sql = "UPDATE pengguna SET "
                    + "nama_lengkap = ?, "
                    + "username = ?, "
                    + "email = ?, "
                    + "no_telepon = ? "
                    + "WHERE id_pengguna = ?";
        }

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, namaLengkap);
            ps.setString(2, username);
            ps.setString(3, email);
            ps.setString(4, noTelepon);

            if (ubahPassword) {
                ps.setString(5, sandiBaru);
                ps.setString(6, idPengguna);
                ps.setString(7, sandiLama);
            } else {
                ps.setString(5, idPengguna);
            }

            int hasil = ps.executeUpdate();

            if (hasil > 0) {
                session.namalengkap = namaLengkap;
                session.username = username;
                session.email = email;
                session.noTelepon = noTelepon;

                return true;
            }

        } catch (SQLException e) {
            System.err.println("Gagal mengubah profil: " + models.DatabaseErrorLogger.pesanAman(e));
        }

        return false;
    }
}
