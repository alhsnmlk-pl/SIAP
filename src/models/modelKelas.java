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

    private String idKelas, namaKelas, tingkat, ruang, idTahun, idWaliGuru;
    private String namaWali = "-";
    private int jumlahSiswa = 0;

    public modelKelas() {
    }

    public modelKelas(String idKelas, String namaKelas, String tingkat, String ruang, String idTahun, String idWaliGuru) {
        this.idKelas = idKelas;
        this.namaKelas = namaKelas;
        this.tingkat = tingkat;
        this.ruang = ruang;
        this.idTahun = idTahun;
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

    public String getIdTahun() {
        return idTahun;
    }

    public void setIdTahun(String idTahun) {
        this.idTahun = idTahun;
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
                + "(id_kelas, nama_kelas, tingkat, ruang, id_tahun, id_wali_guru) "
                + "VALUES (?, ?,?, ?, ?, ?)";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idKelas);
            ps.setString(2, namaKelas);
            ps.setString(3, tingkat);
            ps.setString(4, ruang);
            ps.setString(5, idTahun);
            ps.setString(6, idWaliGuru);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menambah kelas: " + e.getMessage());
            return false;
        }
    }

    public boolean ubah() {
        String sql = "UPDATE kelas SET "
                + "(id_kelas, nama_kelas, tingkat, ruang, id_tahun, id_wali_guru) "
                + "VALUES (?, ?,?, ?, ?, ?)";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idKelas);
            ps.setString(2, namaKelas);
            ps.setString(3, tingkat);
            ps.setString(4, ruang);
            ps.setString(5, idTahun);
            ps.setString(6, idWaliGuru);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menambah kelas: " + e.getMessage());
            return false;
        }
    }

    public List<modelKelas> tampilSemua() {
        List<modelKelas> daftar = new ArrayList<>();

        String sql = "SELECT k.id_kelas, k.nama_kelas, k.tingkat, k.ruang, "
                + "k.id_tahun, k.id_wali_guru, g.nama_guru, "
                + "(SELECT COUNT(*) FROM riwayat_kelas rk "
                + "JOIN siswa s ON s.id_siswa = rk.id_siswa "
                + "WHERE rk.id_kelas = k.id_kelas "
                + "AND rk.selesai IS NULL "
                + "AND s.status_siswa = 'Aktif') AS jumlah_siswa "
                + "FROM kelas k "
                + "LEFT JOIN guru g ON g.id_guru = k.id_wali_guru "
                + "ORDER BY k.tingkat ASC, k.nama_kelas ASC";

        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            Connection conn = koneksi.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();

            while (rs.next()) {
                modelKelas k = new modelKelas(
                        rs.getString("id_kelas"),
                        rs.getString("nama_kelas"),
                        rs.getString("tingkat"),
                        rs.getString("ruang"),
                        rs.getString("id_tahun"),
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
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menampilkan kelas: " + e.getMessage());
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
                if (ps != null) {
                    ps.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        return daftar;
    }

}
