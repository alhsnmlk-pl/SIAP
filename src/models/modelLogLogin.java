package models;

import config.koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 
 * @author Al
 */
public class modelLogLogin {
    
    private String idLogLogin;
    private String idPengguna;
    private String waktuLogin;
    
    // Data tambahan dari join
    private String username;
    private String namaLengkap;
    private String role;

    public modelLogLogin() {
    }

    public modelLogLogin(String idLogLogin, String idPengguna, String waktuLogin) {
        this.idLogLogin = idLogLogin;
        this.idPengguna = idPengguna;
        this.waktuLogin = waktuLogin;
    }

    // Getters and Setters
    public String getIdLogLogin() {
        return idLogLogin;
    }

    public void setIdLogLogin(String idLogLogin) {
        this.idLogLogin = idLogLogin;
    }

    public String getIdPengguna() {
        return idPengguna;
    }

    public void setIdPengguna(String idPengguna) {
        this.idPengguna = idPengguna;
    }

    public String getWaktuLogin() {
        return waktuLogin;
    }

    public void setWaktuLogin(String waktuLogin) {
        this.waktuLogin = waktuLogin;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public void setNamaLengkap(String namaLengkap) {
        this.namaLengkap = namaLengkap;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }


    public List<modelLogLogin> tampilSemua() {
        List<modelLogLogin> daftar = new ArrayList<>();
        String sql = "SELECT l.*, p.username, p.nama_lengkap, p.role " +
                     "FROM log_login l " +
                     "JOIN pengguna p ON l.id_pengguna = p.id_pengguna " +
                     "ORDER BY l.waktu_login DESC";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                modelLogLogin log = new modelLogLogin();
                log.setIdLogLogin(rs.getString("id_log_login"));
                log.setIdPengguna(rs.getString("id_pengguna"));
                log.setWaktuLogin(rs.getString("waktu_login"));
                log.setUsername(rs.getString("username"));
                log.setNamaLengkap(rs.getString("nama_lengkap"));
                log.setRole(rs.getString("role"));
                daftar.add(log);
            }
        } catch (SQLException e) {
            System.err.println("Gagal mengambil log login: " + e.getMessage());
        }

        return daftar;
    }


    public List<modelLogLogin> tampilBerdasarkanPengguna(String idPengguna) {
        List<modelLogLogin> daftar = new ArrayList<>();
        String sql = "SELECT l.*, p.username, p.nama_lengkap, p.role " +
                     "FROM log_login l " +
                     "JOIN pengguna p ON l.id_pengguna = p.id_pengguna " +
                     "WHERE l.id_pengguna = ? " +
                     "ORDER BY l.waktu_login DESC";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idPengguna);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                modelLogLogin log = new modelLogLogin();
                log.setIdLogLogin(rs.getString("id_log_login"));
                log.setIdPengguna(rs.getString("id_pengguna"));
                log.setWaktuLogin(rs.getString("waktu_login"));
                log.setUsername(rs.getString("username"));
                log.setNamaLengkap(rs.getString("nama_lengkap"));
                log.setRole(rs.getString("role"));
                daftar.add(log);
            }
        } catch (SQLException e) {
            System.err.println("Gagal mengambil log login pengguna: " + e.getMessage());
        }

        return daftar;
    }


    public String ambilWaktuLoginTerakhir(String idPengguna) {
        String sql = "SELECT MAX(waktu_login) as terakhir_login " +
                     "FROM log_login WHERE id_pengguna = ?";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idPengguna);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getString("terakhir_login");
            }
        } catch (SQLException e) {
            System.err.println("Gagal mengambil waktu login terakhir: " + e.getMessage());
        }

        return null;
    }


    public int hitungLoginPengguna(String idPengguna, String tanggalMulai, String tanggalAkhir) {
        String sql = "SELECT COUNT(*) as jumlah FROM log_login " +
                     "WHERE id_pengguna = ? " +
                     "AND DATE(waktu_login) BETWEEN ? AND ?";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idPengguna);
            ps.setString(2, tanggalMulai);
            ps.setString(3, tanggalAkhir);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt("jumlah");
            }
        } catch (SQLException e) {
            System.err.println("Gagal menghitung login: " + e.getMessage());
        }

        return 0;
    }
}
