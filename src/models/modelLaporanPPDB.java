/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/**
 *
 * @author kazuk
 */
package models;

import config.koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class modelLaporanPPDB {

    private String noDaftar, nisn, namaLengkap, jenisKelamin, namaSekolah, status, tanggalDaftar;

    public modelLaporanPPDB() {
    }

    public modelLaporanPPDB(String noDaftar, String nisn, String namaLengkap, String jenisKelamin,
            String namaSekolah, String status, String tanggalDaftar) {

        this.noDaftar = noDaftar;
        this.nisn = nisn;
        this.namaLengkap = namaLengkap;
        this.jenisKelamin = jenisKelamin;
        this.namaSekolah = namaSekolah;
        this.status = status;
        this.tanggalDaftar = tanggalDaftar;
    }

    public String getNoDaftar() {
        return noDaftar;
    }

    public String getNisn() {
        return nisn;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public String getJenisKelamin() {
        return jenisKelamin;
    }

    public String getNamaSekolah() {
        return namaSekolah;
    }

    public String getStatus() {
        return status;
    }

    public String getTanggalDaftar() {
        return tanggalDaftar;
    }

    // Mengambil nama tahun pelajaran
    public String ambilNamaTahun(int tahun) {

        String sql = "SELECT nama_tahun FROM tahun_pelajaran WHERE nama_tahun LIKE ? "
                + "ORDER BY nama_tahun DESC LIMIT 1";

        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tahun + "/%");

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getString("nama_tahun");
                }
            }

        } catch (SQLException e) {

            throw new RuntimeException(
                    "Gagal mengambil tahun pelajaran: "
                    + e.getMessage(), e
            );
        }

        return null;
    }

    // Mengambil data laporan PPDB
    public List<Object[]> tampilLaporan(String jenisLaporan,String status,int tahun) {
        List<Object[]> daftar = new ArrayList<>();
        StringBuilder sql = new StringBuilder();

        // Laporan rekap berdasarkan status
        if ("Rekap Status".equals(jenisLaporan)) {

            sql.append(
                    "SELECT p.status, COUNT(*) AS jumlah "
                    + "FROM pendaftar p "
                    + "JOIN periode_ppdb pp "
                    + "ON pp.id_periode = p.id_periode "
                    + "JOIN tahun_pelajaran tp "
                    + "ON tp.id_tahun = pp.id_tahun "
                    + "WHERE tp.nama_tahun LIKE ? "
            );

            if (!"Semua Status".equals(status)) {
                sql.append("AND p.status = ? ");
            }

            sql.append("GROUP BY p.status ORDER BY p.status");

        } else {

            sql.append(
                    "SELECT p.no_daftar, p.nisn, "
                    + "p.nama_lengkap, p.jenis_kelamin, "
                    + "p.nama_sekolah, p.status, "
                    + "p.tanggal_daftar "
                    + "FROM pendaftar p "
                    + "JOIN periode_ppdb pp "
                    + "ON pp.id_periode = p.id_periode "
                    + "JOIN tahun_pelajaran tp "
                    + "ON tp.id_tahun = pp.id_tahun "
                    + "WHERE tp.nama_tahun LIKE ? "
            );

            if ("Daftar Siswa Diterima".equals(jenisLaporan)) {
                sql.append("AND p.status = 'Diterima' ");
            } else if (!"Semua Status".equals(status)) {
                sql.append("AND p.status = ? ");
            }

            sql.append("ORDER BY p.nama_lengkap ASC");
        }

        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            if (conn == null) {
                throw new SQLException(
                        "Koneksi database tidak tersedia."
                );
            }

            ps.setString(1, tahun + "/%");

            // Parameter status untuk query yang menggunakan tanda ?
            if (!"Rekap Status".equals(jenisLaporan)
                    && !"Daftar Siswa Diterima".equals(jenisLaporan)
                    && !"Semua Status".equals(status)) {

                ps.setString(2, status);

            } else if ("Rekap Status".equals(jenisLaporan)
                    && !"Semua Status".equals(status)) {

                ps.setString(2, status);
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    if ("Rekap Status".equals(jenisLaporan)) {

                        Object[] data = {
                            rs.getString("status"),
                            rs.getInt("jumlah")
                        };

                        daftar.add(data);

                    } else {

                        Object[] data = {
                            rs.getString("no_daftar"),
                            rs.getString("nisn"),
                            rs.getString("nama_lengkap"),
                            rs.getString("jenis_kelamin"),
                            rs.getString("nama_sekolah"),
                            rs.getString("status"),
                            rs.getTimestamp("tanggal_daftar")
                        };

                        daftar.add(data);
                    }
                }
            }

        } catch (SQLException e) {

            throw new RuntimeException(
                    "Gagal mengambil laporan PPDB: "
                    + e.getMessage(), e
            );
        }

        return daftar;
    }
}