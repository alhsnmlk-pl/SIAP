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

/**
 *
 * @author Al
 */
public class modelRekapAbsensi {

    private String idKelas, namaKelas;
    private int jumlahBerangkat, jumlahTerlambat, jumlahPulang, tidakAbsenPulang;

    public modelRekapAbsensi() {
    }

    public modelRekapAbsensi(String idKelas, String namaKelas, int jumlahBerangkat,
            int jumlahTerlambat, int jumlahPulang, int tidakAbsenPulang) {
        this.idKelas = idKelas;
        this.namaKelas = namaKelas;
        this.jumlahBerangkat = jumlahBerangkat;
        this.jumlahTerlambat = jumlahTerlambat;
        this.jumlahPulang = jumlahPulang;
        this.tidakAbsenPulang = tidakAbsenPulang;
    }

    public String getIdKelas() {
        return idKelas;
    }

    public void setIdKelas(String idKelas) {
        this.idKelas = idKelas;
    }

    public String getNamaKelas() {
        return namaKelas;
    }

    public void setNamaKelas(String namaKelas) {
        this.namaKelas = namaKelas;
    }

    public int getJumlahBerangkat() {
        return jumlahBerangkat;
    }

    public void setJumlahBerangkat(int jumlahBerangkat) {
        this.jumlahBerangkat = jumlahBerangkat;
    }

    public int getJumlahTerlambat() {
        return jumlahTerlambat;
    }

    public void setJumlahTerlambat(int jumlahTerlambat) {
        this.jumlahTerlambat = jumlahTerlambat;
    }

    public int getJumlahPulang() {
        return jumlahPulang;
    }

    public void setJumlahPulang(int jumlahPulang) {
        this.jumlahPulang = jumlahPulang;
    }

    public int getTidakAbsenPulang() {
        return tidakAbsenPulang;
    }

    public void setTidakAbsenPulang(int tidakAbsenPulang) {
        this.tidakAbsenPulang = tidakAbsenPulang;
    }

    // Menggunakan view: view_data_rekap_absensi
    //
    // CREATE OR REPLACE VIEW view_data_rekap_absensi AS
    // SELECT a.tanggal, rk.id_kelas, k.nama_kelas,
    //        COUNT(a.id_absensi) AS jumlah_tercatat,
    //        SUM(CASE WHEN a.berangkat_pada IS NOT NULL THEN 1 ELSE 0 END) AS jumlah_berangkat,
    //        SUM(CASE WHEN a.status = 'Terlambat' THEN 1 ELSE 0 END) AS jumlah_terlambat,
    //        SUM(CASE WHEN a.pulang_pada IS NOT NULL THEN 1 ELSE 0 END) AS jumlah_pulang,
    //        SUM(CASE WHEN a.berangkat_pada IS NOT NULL AND a.pulang_pada IS NULL
    //                 THEN 1 ELSE 0 END) AS tidak_absen_pulang
    // FROM absensi a
    // JOIN riwayat_kelas rk ON rk.id_riwayat = a.id_riwayat
    // JOIN kelas k ON k.id_kelas = rk.id_kelas
    // GROUP BY a.tanggal, rk.id_kelas, k.nama_kelas;
    public List<modelRekapAbsensi> tampilBerdasarkanTanggal(String tanggal, String idKelas) {
        List<modelRekapAbsensi> daftar = new ArrayList<>();

        String sql = "SELECT id_kelas, nama_kelas, jumlah_berangkat, jumlah_terlambat, "
                + "jumlah_pulang, tidak_absen_pulang "
                + "FROM view_data_rekap_absensi WHERE tanggal = ? ";
        if (idKelas != null && !idKelas.isEmpty()) {
            sql += "AND id_kelas = ? ";
        }
        sql += "ORDER BY nama_kelas ASC";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, tanggal);
            if (idKelas != null && !idKelas.isEmpty()) {
                ps.setString(2, idKelas);
            }
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                modelRekapAbsensi rekap = new modelRekapAbsensi(
                        rs.getString("id_kelas"),
                        rs.getString("nama_kelas"),
                        rs.getInt("jumlah_berangkat"),
                        rs.getInt("jumlah_terlambat"),
                        rs.getInt("jumlah_pulang"),
                        rs.getInt("tidak_absen_pulang"));
                daftar.add(rekap);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal",
                    "Gagal menampilkan rekap absensi: " + models.DatabaseErrorLogger.pesanAman(e));
        }

        return daftar;
    }
}
