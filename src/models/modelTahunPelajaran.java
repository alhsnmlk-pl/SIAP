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
        Connection conn = null;
        try {
            conn = koneksi.getConnection();
            conn.setAutoCommit(false); // Start transaction
            
            idTahun = UUID.randomUUID().toString();
            
            // Jika tahun pelajaran baru berstatus Aktif, nonaktifkan semua tahun pelajaran lainnya
            if ("Aktif".equals(aktif)) {
                String sqlNonaktifkan = "UPDATE tahun_pelajaran SET status = 'Tidak Aktif'";
                PreparedStatement psNonaktifkan = conn.prepareStatement(sqlNonaktifkan);
                psNonaktifkan.executeUpdate();
                psNonaktifkan.close();
                
                // Nonaktifkan semua semester
                String sqlNonaktifkanSemester = "UPDATE semester SET status = 'Tidak Aktif'";
                PreparedStatement psNonaktifkanSemester = conn.prepareStatement(sqlNonaktifkanSemester);
                psNonaktifkanSemester.executeUpdate();
                psNonaktifkanSemester.close();
            }
            
            // Tambahkan tahun pelajaran baru
            String sql = "INSERT INTO tahun_pelajaran (id_tahun, nama_tahun, status) VALUES (?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idTahun);
            ps.setString(2, namaTahun);
            ps.setString(3, aktif);

            int result = ps.executeUpdate();
            ps.close();
            
            conn.commit(); // Commit transaction
            return result > 0;
            
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback(); // Rollback on error
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menambah tahun pelajaran: " + e.getMessage());
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true); // Restore auto-commit
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    // Ubah
    public boolean ubah() {
        Connection conn = null;
        try {
            conn = koneksi.getConnection();
            conn.setAutoCommit(false); // Start transaction
            
            // Jika diubah menjadi Aktif, nonaktifkan semua tahun pelajaran lainnya
            if ("Aktif".equals(aktif)) {
                String sqlNonaktifkan = "UPDATE tahun_pelajaran SET status = 'Tidak Aktif' WHERE id_tahun <> ?";
                PreparedStatement psNonaktifkan = conn.prepareStatement(sqlNonaktifkan);
                psNonaktifkan.setString(1, idTahun);
                psNonaktifkan.executeUpdate();
                psNonaktifkan.close();
                
                // Nonaktifkan semua semester dari tahun pelajaran lain
                String sqlNonaktifkanSemester = "UPDATE semester SET status = 'Tidak Aktif' WHERE id_tahun <> ?";
                PreparedStatement psNonaktifkanSemester = conn.prepareStatement(sqlNonaktifkanSemester);
                psNonaktifkanSemester.setString(1, idTahun);
                psNonaktifkanSemester.executeUpdate();
                psNonaktifkanSemester.close();
            }
            
            // Ubah tahun pelajaran
            String sql = "UPDATE tahun_pelajaran SET nama_tahun = ?, status = ? WHERE id_tahun = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, namaTahun);
            ps.setString(2, aktif);
            ps.setString(3, idTahun);

            int result = ps.executeUpdate();
            ps.close();
            
            conn.commit(); // Commit transaction
            return result > 0;
            
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback(); // Rollback on error
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal mengubah tahun pelajaran: " + e.getMessage());
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true); // Restore auto-commit
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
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
