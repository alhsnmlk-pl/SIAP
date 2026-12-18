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
public class modelSiswa extends Orang {

    private String idSiswa, nis, namaLengkap, namaWali, alamat, statusSiswa, idPendaftar, kelas, namaKelas;

    public modelSiswa() {
        super();
    }

    public modelSiswa(String idSiswa, String nis, String namaLengkap,
            String jenisKelamin, String namaWali, String alamat,
            String statusSiswa, String idPendaftar, String kelas,
            String namaKelas) {
        super(idSiswa, namaLengkap, jenisKelamin, null);
        this.idSiswa = idSiswa;
        this.nis = nis;
        this.namaLengkap = namaLengkap;
        this.namaWali = namaWali;
        this.alamat = alamat;
        this.statusSiswa = statusSiswa;
        this.idPendaftar = idPendaftar;
        this.kelas = kelas;
        this.namaKelas = namaKelas;
    }

    public String getIdSiswa() {
        return idSiswa;
    }

    public void setIdSiswa() {
        this.idSiswa = UUID.randomUUID().toString();
        this.id = this.idSiswa;
    }

    public String getNis() {
        return nis;
    }

    public void setNis(String nis) {
        this.nis = nis;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public void setNamaLengkap(String namaLengkap) {
        this.namaLengkap = namaLengkap;
        this.nama = namaLengkap;
    }

    public String getNamaWali() {
        return namaWali;
    }

    public void setNamaWali(String namaWali) {
        this.namaWali = namaWali;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public String getStatusSiswa() {
        return statusSiswa;
    }

    public void setStatusSiswa(String statusSiswa) {
        this.statusSiswa = statusSiswa;
    }

    public String getIdPendaftar() {
        return idPendaftar;
    }

    public void setIdPendaftar(String idPendaftar) {
        this.idPendaftar = idPendaftar;
    }

    public String getKelas() {
        return kelas;
    }

    public void setKelas(String kelas) {
        this.kelas = kelas;
    }

    public String getNamaKelas() {
        return namaKelas;
    }

    public void setNamaKelas(String namaKelas) {
        this.namaKelas = namaKelas;
    }
    
    // getter dan setter untuk atribut dari parent yang digunakan langsung
    public String getJenisKelamin() {
        return jenisKelamin;
    }
    
    public void setNoTelepon(String noTelepon) {
        this.noTelepon = noTelepon;
        super.setNoTelepon(noTelepon);
    }

    // CRUD 
    // Tambah Siswa
    public boolean tambah() {
        String sqlSiswa = "INSERT INTO siswa "
                + "(id_siswa, nis, nama_lengkap, jenis_kelamin, nama_wali, alamat, "
                + "status_siswa, id_pendaftar) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        String sqlKelas = "INSERT INTO riwayat_kelas (id_riwayat, id_siswa, id_kelas, id_semester) "
                + "VALUES (?, ?, ?, (SELECT id_semester FROM semester WHERE status = 'Aktif' LIMIT 1))";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement psSiswa = conn.prepareStatement(sqlSiswa);
            psSiswa.setString(1, idSiswa);
            psSiswa.setString(2, nis);
            psSiswa.setString(3, namaLengkap);
            psSiswa.setString(4, jenisKelamin);
            psSiswa.setString(5, namaWali);
            psSiswa.setString(6, alamat);
            psSiswa.setString(7, statusSiswa);
            psSiswa.setString(8, idPendaftar);
            
            if (psSiswa.executeUpdate() == 0) {
                return false;
            }
            
            PreparedStatement psKelas = conn.prepareStatement(sqlKelas);
            psKelas.setString(1, UUID.randomUUID().toString());
            psKelas.setString(2, idSiswa);
            psKelas.setString(3, kelas);
            
            return psKelas.executeUpdate() > 0;
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menambah siswa: " + e.getMessage());
            return false;
        }
    }

    // Ubah Siswa
    public boolean ubah() {
        String sqlSiswa = "UPDATE siswa SET "
                + "nis = ?, nama_lengkap = ?, jenis_kelamin = ?, "
                + "nama_wali = ?, alamat = ? "
                + "WHERE id_siswa = ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement psSiswa = conn.prepareStatement(sqlSiswa);
            psSiswa.setString(1, nis);
            psSiswa.setString(2, namaLengkap);
            psSiswa.setString(3, jenisKelamin);
            psSiswa.setString(4, namaWali);
            psSiswa.setString(5, alamat);
            psSiswa.setString(6, idSiswa);

            if (psSiswa.executeUpdate() == 0) {
                return false;
            }

            String idRiwayat = null;
            String sqlCariRiwayat = "SELECT id_riwayat FROM riwayat_kelas WHERE id_siswa = ? LIMIT 1";
            PreparedStatement psCariRiwayat = conn.prepareStatement(sqlCariRiwayat);
            psCariRiwayat.setString(1, idSiswa);
            ResultSet rs = psCariRiwayat.executeQuery();

            if (rs.next()) {
                idRiwayat = rs.getString("id_riwayat");
            }

            if (idRiwayat == null) {
                String sqlTambahRiwayat = "INSERT INTO riwayat_kelas (id_riwayat, id_siswa, id_kelas, id_semester) "
                        + "VALUES (?, ?, ?, (SELECT id_semester FROM semester WHERE status = 'Aktif' LIMIT 1))";
                PreparedStatement psTambahRiwayat = conn.prepareStatement(sqlTambahRiwayat);
                psTambahRiwayat.setString(1, UUID.randomUUID().toString());
                psTambahRiwayat.setString(2, idSiswa);
                psTambahRiwayat.setString(3, kelas);
                return psTambahRiwayat.executeUpdate() > 0;
            } else {
                String sqlUbahRiwayat = "UPDATE riwayat_kelas SET id_kelas = ? WHERE id_riwayat = ?";
                PreparedStatement psUbahRiwayat = conn.prepareStatement(sqlUbahRiwayat);
                psUbahRiwayat.setString(1, kelas);
                psUbahRiwayat.setString(2, idRiwayat);
                return psUbahRiwayat.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal mengubah siswa: " + e.getMessage());
            return false;
        }
    }

    // Hapus Siswa
    public boolean hapus() {
        String sql = "DELETE FROM siswa WHERE id_siswa = ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idSiswa);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menghapus siswa: " + e.getMessage());
            return false;
        }
    }

    // Query pembuatan view di database:
    // CREATE OR REPLACE VIEW view_data_siswa AS
    // SELECT s.id_siswa, s.nis, s.nama_lengkap, s.jenis_kelamin,
    //        s.nama_wali, s.alamat, s.status_siswa, s.id_pendaftar,
    //        rk.id_kelas, k.nama_kelas, rk.id_semester
    // FROM siswa s
    // LEFT JOIN riwayat_kelas rk ON rk.id_siswa = s.id_siswa
    // LEFT JOIN kelas k ON k.id_kelas = rk.id_kelas;
    // Tampil Semua Siswa
    public List<modelSiswa> tampilsemua() {
        List<modelSiswa> daftar = new ArrayList<>();
        String sql = "SELECT * FROM view_data_siswa WHERE status_siswa = 'Aktif' ORDER BY nama_lengkap ASC";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                modelSiswa siswa = new modelSiswa(
                        rs.getString("id_siswa"),
                        rs.getString("nis"),
                        rs.getString("nama_lengkap"),
                        rs.getString("jenis_kelamin"),
                        rs.getString("nama_wali"),
                        rs.getString("alamat"),
                        rs.getString("status_siswa"),
                        rs.getString("id_pendaftar"),
                        rs.getString("id_kelas"),
                        rs.getString("nama_kelas")
                );
                daftar.add(siswa);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menampilkan siswa: " + e.getMessage());
        }
        return daftar;
    }

    // Tampil Semua Siswa yang memiliki kelas di semester aktif
    public List<modelSiswa> tampilSemuaSiswaYangMemilikiKelas() {
        List<modelSiswa> daftar = new ArrayList<>();
        String sql = "SELECT * FROM view_data_siswa "
                + "WHERE id_kelas IS NOT NULL "
                + "AND status_siswa = 'Aktif' "
                + "AND id_semester = (SELECT id_semester FROM semester WHERE status = 'Aktif' LIMIT 1) "
                + "ORDER BY nama_lengkap ASC";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                modelSiswa siswa = new modelSiswa(
                        rs.getString("id_siswa"),
                        rs.getString("nis"),
                        rs.getString("nama_lengkap"),
                        rs.getString("jenis_kelamin"),
                        rs.getString("nama_wali"),
                        rs.getString("alamat"),
                        rs.getString("status_siswa"),
                        rs.getString("id_pendaftar"),
                        rs.getString("id_kelas"),
                        rs.getString("nama_kelas")
                );
                daftar.add(siswa);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menampilkan siswa: " + e.getMessage());
        }
        return daftar;
    }

    // Menampilkan siswa berdasarkan kelas tertentu di semester aktif
    // Menggunakan view: view_data_siswa
    public List<modelSiswa> tampilBerdasarkanKelas(String idKelas) {
        List<modelSiswa> daftar = new ArrayList<>();
        String sql = "SELECT * FROM view_data_siswa "
                + "WHERE id_kelas = ? AND status_siswa = 'Aktif' "
                + "AND id_semester = (SELECT id_semester FROM semester WHERE status = 'Aktif' LIMIT 1) "
                + "ORDER BY nama_lengkap ASC";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idKelas);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                modelSiswa siswa = new modelSiswa(
                        rs.getString("id_siswa"),
                        rs.getString("nis"),
                        rs.getString("nama_lengkap"),
                        rs.getString("jenis_kelamin"),
                        rs.getString("nama_wali"),
                        rs.getString("alamat"),
                        rs.getString("status_siswa"),
                        rs.getString("id_pendaftar"),
                        rs.getString("id_kelas"),
                        rs.getString("nama_kelas")
                );
                daftar.add(siswa);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menampilkan siswa berdasarkan kelas: " + e.getMessage());
        }
        return daftar;
    }

    //Index untuk pencarian nama:
    //CREATE INDEX idx_siswa_nama_lengkap ON siswa (nama_lengkap);
    //CREATE INDEX idx_siswa_nis ON siswa (nis);
    // Method cari siswa
    public List<modelSiswa> cariSiswa(String keyword) {
        return cariSiswa(keyword, null);
    }

    public List<modelSiswa> cariSiswa(String keyword, String idKelas) {
        List<modelSiswa> daftar = new ArrayList<>();
        String sql = "SELECT * FROM view_data_siswa "
                + "WHERE (nis LIKE ? OR nama_lengkap LIKE ?) "
                + "AND status_siswa = 'Aktif' "
                + "AND id_semester = (SELECT id_semester FROM semester WHERE status = 'Aktif' LIMIT 1) ";
        if (idKelas != null) {
            sql += "AND id_kelas = ? ";
        }
        sql += "ORDER BY nama_lengkap ASC";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            String pola = "%" + keyword.trim() + "%";
            ps.setString(1, pola);
            ps.setString(2, pola);
            if (idKelas != null) {
                ps.setString(3, idKelas);
            }

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                modelSiswa siswa = new modelSiswa(
                        rs.getString("id_siswa"),
                        rs.getString("nis"),
                        rs.getString("nama_lengkap"),
                        rs.getString("jenis_kelamin"),
                        rs.getString("nama_wali"),
                        rs.getString("alamat"),
                        rs.getString("status_siswa"),
                        rs.getString("id_pendaftar"),
                        rs.getString("id_kelas"),
                        rs.getString("nama_kelas")
                );
                daftar.add(siswa);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal mencari siswa: " + e.getMessage());
        }
        return daftar;
    }

    // Method cari siswa yang memiliki kelas (untuk filter "Semua Kelas")
    public List<modelSiswa> cariSiswaYangMemilikiKelas(String keyword) {
        List<modelSiswa> daftar = new ArrayList<>();
        String sql = "SELECT * FROM view_data_siswa "
                + "WHERE (nis LIKE ? OR nama_lengkap LIKE ?) "
                + "AND id_kelas IS NOT NULL "
                + "AND status_siswa = 'Aktif' "
                + "AND id_semester = (SELECT id_semester FROM semester WHERE status = 'Aktif' LIMIT 1) "
                + "ORDER BY nama_lengkap ASC";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            String pola = "%" + keyword.trim() + "%";
            ps.setString(1, pola);
            ps.setString(2, pola);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                modelSiswa siswa = new modelSiswa(
                        rs.getString("id_siswa"),
                        rs.getString("nis"),
                        rs.getString("nama_lengkap"),
                        rs.getString("jenis_kelamin"),
                        rs.getString("nama_wali"),
                        rs.getString("alamat"),
                        rs.getString("status_siswa"),
                        rs.getString("id_pendaftar"),
                        rs.getString("id_kelas"),
                        rs.getString("nama_kelas")
                );
                daftar.add(siswa);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal mencari siswa: " + e.getMessage());
        }
        return daftar;
    }

    // Memindahkan siswa terpilih ke kelas tujuan di semester yang sama
    public boolean naikkanKelas(List<String> daftarIdSiswa, String idKelasAsal, String idKelasTujuan) {
        String sql = "UPDATE riwayat_kelas SET id_kelas = ? "
                + "WHERE id_siswa = ? AND id_kelas = ? "
                + "AND id_semester = (SELECT id_semester FROM semester WHERE status = 'Aktif' LIMIT 1)";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            for (String idSiswa : daftarIdSiswa) {
                ps.setString(1, idKelasTujuan);
                ps.setString(2, idSiswa);
                ps.setString(3, idKelasAsal);
                if (ps.executeUpdate() != 1) {
                    return false;
                }
            }
            return true;
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menaikkan kelas siswa: " + e.getMessage());
            return false;
        }
    }

    // Meluluskan siswa kelas IX dan menghapus relasi kelasnya di semester aktif.
    public boolean luluskanSiswa(List<String> daftarIdSiswa, String idKelasAsal) {
        String sqlNonaktifkan = "UPDATE siswa SET status_siswa = 'Tidak Aktif' "
                + "WHERE id_siswa = ? AND status_siswa = 'Aktif'";
        String sqlHapusKelas = "DELETE FROM riwayat_kelas "
                + "WHERE id_siswa = ? AND id_kelas = ? "
                + "AND id_semester = (SELECT id_semester FROM semester WHERE status = 'Aktif' LIMIT 1)";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement psNonaktifkan = conn.prepareStatement(sqlNonaktifkan);
            PreparedStatement psHapusKelas = conn.prepareStatement(sqlHapusKelas);

            for (String idSiswa : daftarIdSiswa) {
                psNonaktifkan.setString(1, idSiswa);
                if (psNonaktifkan.executeUpdate() != 1) {
                    return false;
                }

                psHapusKelas.setString(1, idSiswa);
                psHapusKelas.setString(2, idKelasAsal);
                if (psHapusKelas.executeUpdate() != 1) {
                    return false;
                }
            }
            return true;
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal memproses kelulusan siswa: " + e.getMessage());
            return false;
        }
    }
}
