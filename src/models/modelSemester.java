/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import config.koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 *
 * @author Al
 */
public class modelSemester {

    private String idSemester, idTahun, namaSemester, tanggalMulai, tanggalSelesai, status;

    public modelSemester() {
    }

    public modelSemester(String idSemester, String idTahun, String namaSemester,
            String tanggalMulai, String tanggalSelesai, String status) {
        this.idSemester = idSemester;
        this.idTahun = idTahun;
        this.namaSemester = namaSemester;
        this.tanggalMulai = tanggalMulai;
        this.tanggalSelesai = tanggalSelesai;
        this.status = status;
    }

    public String getIdSemester() {
        return idSemester;
    }

    public void setIdSemester() {
        this.idSemester = UUID.randomUUID().toString();
    }

    public String getIdTahun() {
        return idTahun;
    }

    public void setIdTahun(String idTahun) {
        this.idTahun = idTahun;
    }

    public String getNamaSemester() {
        return namaSemester;
    }

    public void setNamaSemester(String namaSemester) {
        this.namaSemester = namaSemester;
    }

    public String getTanggalMulai() {
        return tanggalMulai;
    }

    public void setTanggalMulai(String tanggalMulai) {
        this.tanggalMulai = tanggalMulai;
    }

    public String getTanggalSelesai() {
        return tanggalSelesai;
    }

    public void setTanggalSelesai(String tanggalSelesai) {
        this.tanggalSelesai = tanggalSelesai;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    // Tambah
    public boolean tambah() {
        if (idSemester == null || idSemester.isEmpty()) {
            setIdSemester();
        }

        String sql = "INSERT INTO semester "
                + "(id_semester, id_tahun, nama_semester, tanggal_mulai, tanggal_selesai, status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idSemester);
            ps.setString(2, idTahun);
            ps.setString(3, namaSemester);
            ps.setString(4, tanggalMulai);
            ps.setString(5, tanggalSelesai);
            ps.setString(6, status);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menambah semester: " + e.getMessage());
            return false;
        }
    }

    // Ubah
    public boolean ubah() {
        String sql = "UPDATE semester SET id_tahun = ?, nama_semester = ?, tanggal_mulai = ?, "
                + "tanggal_selesai = ?, status = ? WHERE id_semester = ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idTahun);
            ps.setString(2, namaSemester);
            ps.setString(3, tanggalMulai);
            ps.setString(4, tanggalSelesai);
            ps.setString(5, status);
            ps.setString(6, idSemester);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal mengubah semester: " + e.getMessage());
            return false;
        }
    }

    // Nonaktifkan semester lainnya
    public boolean nonaktifkanLainnya() {
        String sql = "UPDATE semester SET status = 'Tidak Aktif' WHERE id_semester <> ?";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idSemester);
            return ps.executeUpdate() >= 0;
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menonaktifkan semester lain: " + e.getMessage());
            return false;
        }
    }
    
    // Method untuk memastikan hanya ada 1 semester aktif sebelum aktivasi
    private boolean validasiSemesterAktif() {
        String sql = "SELECT COUNT(*) AS jumlah FROM semester WHERE status = 'Aktif' AND id_semester <> ?";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idSemester);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("jumlah") == 0;
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal validasi semester: " + e.getMessage());
        }
        return false;
    }

    // Hapus
    public boolean hapus() {
        String sql = "DELETE FROM semester WHERE id_semester = ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idSemester);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menghapus semester: " + e.getMessage());
            return false;
        }
    }

    // Untuk menampilkan semua
    public List<modelSemester> tampilSemua() {
        List<modelSemester> daftar = new ArrayList<>();
        String sql = "SELECT id_semester, id_tahun, nama_semester, tanggal_mulai, "
                + "tanggal_selesai, status FROM semester "
                + "ORDER BY id_tahun, FIELD(nama_semester, 'Ganjil', 'Genap')";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                modelSemester semester = new modelSemester(
                        rs.getString("id_semester"),
                        rs.getString("id_tahun"),
                        rs.getString("nama_semester"),
                        rs.getString("tanggal_mulai"),
                        rs.getString("tanggal_selesai"),
                        rs.getString("status"));
                daftar.add(semester);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menampilkan semester: " + e.getMessage());
        }

        return daftar;
    }
}
