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
public class modelGuru extends Orang {

    private String idGuru, nip, namaGuru, mataPelajaran;

    public modelGuru() {
        super();
    }

    public modelGuru(String idGuru, String nip, String namaGuru, String jenisKelamin, String mataPelajaran, String noTelepon) {
        super(idGuru, namaGuru, jenisKelamin, noTelepon);
        this.idGuru = idGuru;
        this.nip = nip;
        this.namaGuru = namaGuru;
        this.mataPelajaran = mataPelajaran;
    }

    public String getIdGuru() {
        return idGuru;
    }

    public void setIdGuru() {
        this.idGuru = UUID.randomUUID().toString();
        this.id = this.idGuru;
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
        this.nama = namaGuru;
    }

    public String getMataPelajaran() {
        return mataPelajaran;
    }

    public void setMataPelajaran(String mataPelajaran) {
        this.mataPelajaran = mataPelajaran;
    }
    
    // getter dan setter untuk atribut dari parent yang digunakan langsung
    public String getJenisKelamin() {
        return jenisKelamin;
    }
    
    public void setJenisKelamin(String jenisKelamin) {
        this.jenisKelamin = jenisKelamin;
        super.setJenisKelamin(jenisKelamin);
    }
    
    public String getNoTelepon() {
        return noTelepon;
    }
    
    public void setNoTelepon(String noTelepon) {
        this.noTelepon = noTelepon;
        super.setNoTelepon(noTelepon);
    }

    // CRUD 
    // Tambah Guru
    public boolean tambah() {
        String sql = "INSERT INTO guru "
                + "(id_guru, nip, nama_guru, jenis_kelamin, "
                + "mata_pelajaran, no_telepon) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idGuru);
            ps.setString(2, nip);
            ps.setString(3, namaGuru);
            ps.setString(4, jenisKelamin);
            ps.setString(5, mataPelajaran);
            ps.setString(6, noTelepon);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menambah guru: " + models.DatabaseErrorLogger.pesanAman(e));
            return false;
        }
    }

    // Ubah Guru
    public boolean ubah() {

        String sql = "UPDATE guru SET "
                + "nip = ?, nama_guru = ?, jenis_kelamin = ?, "
                + "mata_pelajaran = ?, no_telepon = ? "
                + "WHERE id_guru = ?";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, nip);
            ps.setString(2, namaGuru);
            ps.setString(3, jenisKelamin);
            ps.setString(4, mataPelajaran);
            ps.setString(5, noTelepon);
            ps.setString(6, idGuru);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal mengubah guru: " + models.DatabaseErrorLogger.pesanAman(e));
            return false;
        }
    }

    // Hapus Guru
    public boolean hapus() {

        String sql = "DELETE FROM guru WHERE id_guru = ?";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idGuru);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menghapus guru: " + models.DatabaseErrorLogger.pesanAman(e));
            return false;
        }
    }

    // TAMPIL SEMUA DATA GURU
    public List<modelGuru> tampilSemua() {
        List<modelGuru> daftar = new ArrayList<>();

        String sql = "SELECT * FROM guru ORDER BY nama_guru ASC";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                modelGuru guru = new modelGuru(
                        rs.getString("id_guru"),
                        rs.getString("nip"),
                        rs.getString("nama_guru"),
                        rs.getString("jenis_kelamin"),
                        rs.getString("mata_pelajaran"),
                        rs.getString("no_telepon")
                );

                daftar.add(guru);
            }

        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menampilkan data guru: " + models.DatabaseErrorLogger.pesanAman(e));
        }

        return daftar;
    }

    //Index untuk pencarian nama:
    //CREATE INDEX idx_guru_nama_guru ON guru (nama_guru);
    // Method cari guru
    public List<modelGuru> cariGuru(String keyword) {
        List<modelGuru> daftar = new ArrayList<>();
        String sql = "SELECT * FROM guru "
                + "WHERE nama_guru LIKE ? OR nip LIKE ? "
                + "ORDER BY nama_guru ASC";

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
                modelGuru guru = new modelGuru(
                        rs.getString("id_guru"),
                        rs.getString("nip"),
                        rs.getString("nama_guru"),
                        rs.getString("jenis_kelamin"),
                        rs.getString("mata_pelajaran"),
                        rs.getString("no_telepon")
                );
                daftar.add(guru);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal mencari guru: " + models.DatabaseErrorLogger.pesanAman(e));
        }
        return daftar;
    }

}
