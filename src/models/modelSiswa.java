/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import java.util.UUID;
import config.koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class modelSiswa {


/**
 *
 * @author Al
 */
private String idSiswa;
    private String nis;
    private String namaLengkap;
    private String jenisKelamin;
    private String namaWali;
    private String alamat;
    private String statusSiswa;
    private String tanggalMasuk;
    private String tanggalKeluar;
    private String idPendaftar;
    private String kelas;

    // Constructor kosong
    public modelSiswa() {
    }

    // Constructor lengkap
    public modelSiswa(String idSiswa, String nis,
            String namaLengkap, String jenisKelamin,
            String namaWali, String alamat,
            String statusSiswa, String tanggalMasuk,
            String tanggalKeluar, String idPendaftar) {

        this.idSiswa = idSiswa;
        this.nis = nis;
        this.namaLengkap = namaLengkap;
        this.jenisKelamin = jenisKelamin;
        this.namaWali = namaWali;
        this.alamat = alamat;
        this.statusSiswa = statusSiswa;
        this.tanggalMasuk = tanggalMasuk;
        this.tanggalKeluar = tanggalKeluar;
        this.idPendaftar = idPendaftar;
    }

    // ==============================
    // GETTER DAN SETTER
    // ==============================

    public String getIdSiswa() {
        return idSiswa;
    }

    public void setIdSiswa() {
        this.idSiswa = UUID.randomUUID().toString();
    }

    public void setIdSiswa(String idSiswa) {
        this.idSiswa = idSiswa;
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
    }

    public String getJenisKelamin() {
        return jenisKelamin;
    }

    public void setJenisKelamin(String jenisKelamin) {
        this.jenisKelamin = jenisKelamin;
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

    public String getTanggalMasuk() {
        return tanggalMasuk;
    }

    public void setTanggalMasuk(String tanggalMasuk) {
        this.tanggalMasuk = tanggalMasuk;
    }

    public String getTanggalKeluar() {
        return tanggalKeluar;
    }

    public void setTanggalKeluar(String tanggalKeluar) {
        this.tanggalKeluar = tanggalKeluar;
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

    // ==============================
    // TAMBAH SISWA
    // ==============================
    
    public boolean tambah() {

        String sqlSiswa = "INSERT INTO siswa "
                + "(id_siswa, nis, nama_lengkap, jenis_kelamin, "
                + "nama_wali, alamat) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        String sqlRiwayat = "INSERT INTO riwayat_kelas "
                + "(id_riwayat, mulai, id_siswa, id_kelas) "
                + "VALUES (?, ?, ?, ?)";

        if (idSiswa == null || idSiswa.isEmpty()) {
            setIdSiswa();
        }

        if (kelas == null || kelas.isEmpty()
                || tanggalMasuk == null || tanggalMasuk.isEmpty()) {

            views.dialog.info.ModalGagal.showGagal(
                    null, "Validasi",
                    "Kelas dan tanggal masuk wajib diisi."
            );

            return false;
        }

        Connection conn = null;

        try {

            conn = koneksi.getConnection();

            if (conn == null) {
                return false;
            }

            conn.setAutoCommit(false);

            // Simpan data siswa
            try (PreparedStatement ps =
                    conn.prepareStatement(sqlSiswa)) {

                ps.setString(1, idSiswa);
                ps.setString(2, nis);
                ps.setString(3, namaLengkap);
                ps.setString(4, jenisKelamin);
                ps.setString(5, namaWali);
                ps.setString(6, alamat);

                ps.executeUpdate();
            }

            // Simpan riwayat kelas
            try (PreparedStatement ps =
                    conn.prepareStatement(sqlRiwayat)) {

                ps.setString(1, UUID.randomUUID().toString());
                ps.setDate(2,
                        java.sql.Date.valueOf(tanggalMasuk));
                ps.setString(3, idSiswa);
                ps.setString(4, kelas);

                ps.executeUpdate();
            }

            conn.commit();

            return true;

        } catch (SQLException e) {

            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }

            views.dialog.info.ModalGagal.showGagal(
                    null, "Gagal",
                    "Gagal menambah siswa: " + e.getMessage()
            );

            return false;

        } finally {

            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // ==============================
    // UBAH SISWA
    // ==============================

    public boolean ubah() {

        String sql = "UPDATE siswa SET "
                + "nis = ?, "
                + "nama_lengkap = ?, "
                + "jenis_kelamin = ?, "
                + "nama_wali = ?, "
                + "alamat = ?, "
                + "status_siswa = ? "
                + "WHERE id_siswa = ?";

        try (Connection conn = koneksi.getConnection()) {

            if (conn == null) {
                return false;
            }

            try (PreparedStatement ps =
                    conn.prepareStatement(sql)) {

                ps.setString(1, nis);
                ps.setString(2, namaLengkap);
                ps.setString(3, jenisKelamin);
                ps.setString(4, namaWali);
                ps.setString(5, alamat);
                ps.setString(6, statusSiswa);
                ps.setString(7, idSiswa);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {

            views.dialog.info.ModalGagal.showGagal(
                    null, "Gagal",
                    "Gagal mengubah siswa: " + e.getMessage()
            );

            return false;
        }
    }

    // ==============================
    // HAPUS SISWA
    // ==============================

    public boolean hapus() {

        String sql = "DELETE FROM siswa "
                + "WHERE id_siswa = ?";

        try (Connection conn = koneksi.getConnection()) {

            if (conn == null) {
                return false;
            }

            try (PreparedStatement ps =
                    conn.prepareStatement(sql)) {

                ps.setString(1, idSiswa);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {

            views.dialog.info.ModalGagal.showGagal(
                    null, "Gagal",
                    "Gagal menghapus siswa: " + e.getMessage()
            );

            return false;
        }
    }

    // ==============================
    // TAMPILKAN SEMUA SISWA
    // ==============================

    public List<modelSiswa> tampilsemua() {

        List<modelSiswa> daftar = new ArrayList<>();

        String sql = "SELECT "
                + "s.id_siswa, "
                + "s.nis, "
                + "s.nama_lengkap, "
                + "s.jenis_kelamin, "
                + "s.nama_wali, "
                + "s.alamat, "
                + "s.status_siswa, "
                + "s.id_pendaftar, "
                + "rk.mulai, "
                + "rk.selesai, "
                + "k.id_kelas "
                + "FROM siswa s "
                + "LEFT JOIN riwayat_kelas rk "
                + "ON s.id_siswa = rk.id_siswa "
                + "AND rk.selesai IS NULL "
                + "LEFT JOIN kelas k "
                + "ON rk.id_kelas = k.id_kelas "
                + "ORDER BY s.nama_lengkap ASC";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                modelSiswa siswa = new modelSiswa();

                siswa.setIdSiswa(rs.getString("id_siswa"));
                siswa.setNis(rs.getString("nis"));
                siswa.setNamaLengkap(
                        rs.getString("nama_lengkap"));
                siswa.setJenisKelamin(
                        rs.getString("jenis_kelamin"));
                siswa.setNamaWali(rs.getString("nama_wali"));
                siswa.setAlamat(rs.getString("alamat"));
                siswa.setStatusSiswa(
                        rs.getString("status_siswa"));
                siswa.setIdPendaftar(
                        rs.getString("id_pendaftar"));

                siswa.setTanggalMasuk(
                        rs.getString("mulai"));

                siswa.setTanggalKeluar(
                        rs.getString("selesai"));

                siswa.setKelas(rs.getString("id_kelas"));

                daftar.add(siswa);
            }

        } catch (SQLException e) {

            views.dialog.info.ModalGagal.showGagal(
                    null, "Gagal",
                    "Gagal menampilkan siswa: " + e.getMessage()
            );
        }

        return daftar;
    }


    // ==============================
    // CARI SISWA
    // ==============================

    public ResultSet cariSiswa(String keyword) {

        String sql = "SELECT * FROM siswa "
                + "WHERE nama_lengkap LIKE ? "
                + "OR nis LIKE ?";

        try {

            Connection conn = koneksi.getConnection();

            if (conn == null) {
                return null;
            }

            PreparedStatement ps =
                    conn.prepareStatement(sql);

            ps.setString(1, "%" + keyword.trim() + "%");
            ps.setString(2, "%" + keyword.trim() + "%");

            return ps.executeQuery();

        } catch (SQLException e) {

            views.dialog.info.ModalGagal.showGagal(
                    null, "Gagal",
                    "Gagal mencari siswa: " + e.getMessage()
            );

            return null;
        }
    }
}
