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
public class modelTahunPelajaran {

    private String idTahun, namaTahun, aktif;

    public modelTahunPelajaran() {
    }

    public modelTahunPelajaran(String idTahun, String namaTahun, String aktif) {
        this.idTahun = idTahun;
        this.namaTahun = namaTahun;
        this.aktif = aktif;
    }

    public String getIdTahun() {
        return idTahun;
    }

    public void setIdTahun() {
        this.idTahun = UUID.randomUUID().toString();
    }

    public String getNamaTahun() {
        return namaTahun;
    }

    public void setNamaTahun(String namaTahun) {
        this.namaTahun = namaTahun;
    }

    public String getAktif() {
        return aktif;
    }

    public void setAktif(String aktif) {
        this.aktif = aktif;
    }

    // Tambah
    public boolean tambah() {
        String sql = "INSERT INTO tahun_pelajaran (id_tahun, nama_tahun, status) VALUES (?, ?, ?)";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            idTahun = UUID.randomUUID().toString();
            ps.setString(1, idTahun);
            ps.setString(2, namaTahun);
            ps.setString(3, aktif);

            boolean berhasil = ps.executeUpdate() > 0;
            if (berhasil && "Aktif".equals(aktif)) {
                siapkanTahunAktif();
            }
            return berhasil;
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menambah tahun pelajaran: " + e.getMessage());
            return false;
        }
    }

// Ubah
    public boolean ubah() {
        String sql = "UPDATE tahun_pelajaran SET nama_tahun = ?, status = ? WHERE id_tahun = ?";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, namaTahun);
            ps.setString(2, aktif);
            ps.setString(3, idTahun);

            boolean berhasil = ps.executeUpdate() > 0;
            if (berhasil && "Aktif".equals(aktif)) {
                siapkanTahunAktif();
            }
            return berhasil;
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal mengubah tahun pelajaran: " + e.getMessage());
            return false;
        }
    }

// Khusus saat tahun pelajaran diaktifkan
    private void siapkanTahunAktif() {
        String[] daftarSql = {
            "UPDATE tahun_pelajaran SET status = 'Tidak Aktif' WHERE id_tahun <> ?",
            "UPDATE periode_ppdb SET status = 'Tutup' WHERE id_tahun <> ?",
            "INSERT INTO periode_ppdb (id_periode, kuota, status, id_tahun) "
            + "SELECT UUID(), 0, 'Tutup', t.id_tahun FROM tahun_pelajaran t "
            + "WHERE t.id_tahun = ? AND NOT EXISTS "
            + "(SELECT 1 FROM periode_ppdb p WHERE p.id_tahun = t.id_tahun)"
        };

        try {
            Connection conn = koneksi.getConnection();
            for (String sql : daftarSql) {
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, idTahun);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal",
                    "Gagal menyiapkan periode PPDB: " + e.getMessage());
        }
    }

    // Hapus
    public boolean hapus() {
        String sql = "DELETE FROM tahun_pelajaran WHERE id_tahun = ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idTahun);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Tahun pelajaran tidak dapat dihapus. Pastikan tidak dipakai oleh semester atau data lain.");
            return false;
        }
    }

    // Untuk menampilkan semua
    public List<modelTahunPelajaran> tampilSemua() {
        List<modelTahunPelajaran> daftar = new ArrayList<>();
        String sql = "SELECT id_tahun, nama_tahun, status FROM tahun_pelajaran ORDER BY nama_tahun DESC";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                daftar.add(new modelTahunPelajaran(
                        rs.getString("id_tahun"),
                        rs.getString("nama_tahun"),
                        rs.getString("status")));
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menampilkan tahun pelajaran: " + e.getMessage());
        }
        return daftar;
    }
}
