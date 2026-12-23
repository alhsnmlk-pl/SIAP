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
public class modelKelas {

    private String idKelas, namaKelas, tingkat, ruang, idWaliGuru;

    private String namaWali = "-";
    private int jumlahSiswa = 0;

    public modelKelas() {
    }

    public modelKelas(String idKelas, String namaKelas, String tingkat, String ruang, String idWaliGuru) {
        this.idKelas = idKelas;
        this.namaKelas = namaKelas;
        this.tingkat = tingkat;
        this.ruang = ruang;
        this.idWaliGuru = idWaliGuru;
    }

    public String getIdKelas() {
        return idKelas;
    }

    public void setIdKelas() {
        this.idKelas = UUID.randomUUID().toString();
    }

    public String getNamaKelas() {
        return namaKelas;
    }

    public void setNamaKelas(String namaKelas) {
        this.namaKelas = namaKelas;
    }

    public String getTingkat() {
        return tingkat;
    }

    public void setTingkat(String tingkat) {
        this.tingkat = tingkat;
    }

    public String getRuang() {
        return ruang;
    }

    public void setRuang(String ruang) {
        this.ruang = ruang;
    }

    public String getIdWaliGuru() {
        return idWaliGuru;
    }

    public void setIdWaliGuru(String idWaliGuru) {
        this.idWaliGuru = idWaliGuru;
    }

    public String getNamaWali() {
        return namaWali;
    }

    public void setNamaWali(String namaWali) {
        this.namaWali = namaWali;
    }

    public int getJumlahSiswa() {
        return jumlahSiswa;
    }

    public void setJumlahSiswa(int jumlahSiswa) {
        this.jumlahSiswa = jumlahSiswa;
    }

    public boolean tambah() {
        String sql = "INSERT INTO kelas "
                + "(id_kelas, nama_kelas, tingkat, ruang, id_wali_guru) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idKelas);
            ps.setString(2, namaKelas);
            ps.setString(3, tingkat);
            ps.setString(4, ruang);
            ps.setString(5, idWaliGuru);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menambah kelas: " + models.DatabaseErrorLogger.pesanAman(e));
            return false;
        }
    }

    public boolean ubah() {
        String sql = "UPDATE kelas SET "
                + "nama_kelas = ?, tingkat = ?, ruang = ?, id_wali_guru = ? "
                + "WHERE id_kelas = ?";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, namaKelas);
            ps.setString(2, tingkat);
            ps.setString(3, ruang);
            ps.setString(4, idWaliGuru);
            ps.setString(5, idKelas);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal mengubah kelas: " + models.DatabaseErrorLogger.pesanAman(e));
            return false;
        }
    }

    // Menggunakan view: view_data_kelas
    //
    // CREATE OR REPLACE VIEW view_data_kelas AS
    // SELECT k.id_kelas, k.nama_kelas, k.tingkat, k.ruang, k.id_wali_guru, g.nama_guru,
    //        COUNT(DISTINCT CASE WHEN s.status_siswa = 'Aktif' AND sm.status = 'Aktif' THEN s.id_siswa END) AS jumlah_siswa
    // FROM kelas k
    // LEFT JOIN guru g ON g.id_guru = k.id_wali_guru
    // LEFT JOIN riwayat_kelas rk ON rk.id_kelas = k.id_kelas
    // LEFT JOIN siswa s ON s.id_siswa = rk.id_siswa
    // LEFT JOIN semester sm ON sm.id_semester = rk.id_semester
    // GROUP BY k.id_kelas, k.nama_kelas, k.tingkat, k.ruang, k.id_wali_guru, g.nama_guru;
    public List<modelKelas> tampilSemua() {

        List<modelKelas> daftar = new ArrayList<>();

        String sql = "SELECT * FROM view_data_kelas "
                + "ORDER BY tingkat ASC, nama_kelas ASC";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                modelKelas k = new modelKelas(
                        rs.getString("id_kelas"),
                        rs.getString("nama_kelas"),
                        rs.getString("tingkat"),
                        rs.getString("ruang"),
                        rs.getString("id_wali_guru")
                );

                String wali = rs.getString("nama_guru");
                if (wali != null) {
                    k.setNamaWali(wali);
                }

                k.setJumlahSiswa(rs.getInt("jumlah_siswa"));
                daftar.add(k);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menampilkan kelas: " + models.DatabaseErrorLogger.pesanAman(e));
        }

        return daftar;
    }

}
