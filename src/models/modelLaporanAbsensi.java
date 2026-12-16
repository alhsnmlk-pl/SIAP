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
import java.sql.Date;
import java.sql.Timestamp;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Al
 */
public class modelLaporanAbsensi {
    
    private String idAbsensi;
    private Date tanggal;
    private String status;

    private Timestamp berangkatPada;
    private Timestamp pulangPada;

    private String metodeBerangkat;
    private String metodePulang;
    private String catatan;

    private String idRiwayat;
    private String idSiswa;
    private String nis;
    private String namaLengkap;

    private String idKelas;
    private String namaKelas;

    public modelLaporanAbsensi() {
    }
    public modelLaporanAbsensi(
            String idAbsensi, Date tanggal,String status, Timestamp berangkatPada, Timestamp pulangPada, String metodeBerangkat, String metodePulang, String catatan,String idRiwayat, String idSiswa, String nis, 
            String namaLengkap, String idKelas, String namaKelas) {
 
        this.idAbsensi = idAbsensi;
        this.tanggal = tanggal;
        this.status = status;
        this.berangkatPada = berangkatPada;
        this.pulangPada = pulangPada;
        this.metodeBerangkat = metodeBerangkat;
        this.metodePulang = metodePulang;
        this.catatan = catatan;
        this.idRiwayat = idRiwayat;
        this.idSiswa = idSiswa;
        this.nis = nis;
        this.namaLengkap = namaLengkap;
        this.idKelas = idKelas;
        this.namaKelas = namaKelas;
    }


    public String getIdAbsensi() {
        return idAbsensi;
    }

    public void setIdAbsensi(String idAbsensi) {
        this.idAbsensi = idAbsensi;
    }

    public Date getTanggal() {
        return tanggal;
    }

    public void setTanggal(Date tanggal) {
        this.tanggal = tanggal;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getBerangkatPada() {
        return berangkatPada;
    }

    public void setBerangkatPada(Timestamp berangkatPada) {
        this.berangkatPada = berangkatPada;
    }

    public Timestamp getPulangPada() {
        return pulangPada;
    }

    public void setPulangPada(Timestamp pulangPada) {
        this.pulangPada = pulangPada;
    }

    public String getMetodeBerangkat() {
        return metodeBerangkat;
    }

    public void setMetodeBerangkat(String metodeBerangkat) {
        this.metodeBerangkat = metodeBerangkat;
    }

    public String getMetodePulang() {
        return metodePulang;
    }

    public void setMetodePulang(String metodePulang) {
        this.metodePulang = metodePulang;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }

    public String getIdRiwayat() {
        return idRiwayat;
    }

    public void setIdRiwayat(String idRiwayat) {
        this.idRiwayat = idRiwayat;
    }

    public String getIdSiswa() {
        return idSiswa;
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

    public List<modelLaporanAbsensi> tampilSemua(
            Date tanggalDari,
            Date tanggalSampai,
            String idKelas,
            String idSiswa) {

        List<modelLaporanAbsensi> daftar = new ArrayList<>();

        StringBuilder sql = new StringBuilder();

        sql.append(
                "SELECT "
                + "a.id_absensi, "
                + "a.tanggal, "
                + "a.status, "
                + "a.berangkat_pada, "
                + "a.pulang_pada, "
                + "a.metode_berangkat, "
                + "a.metode_pulang, "
                + "a.catatan, "
                + "a.id_riwayat, "
                + "s.id_siswa, "
                + "s.nis, "
                + "s.nama_lengkap, "
                + "k.id_kelas, "
                + "k.nama_kelas "
                + "FROM absensi a "
                + "JOIN riwayat_kelas rk "
                + "ON rk.id_riwayat = a.id_riwayat "
                + "JOIN siswa s "
                + "ON s.id_siswa = rk.id_siswa "
                + "LEFT JOIN kelas k "
                + "ON k.id_kelas = rk.id_kelas "
                + "WHERE 1=1 "
        );

        if (tanggalDari != null && tanggalSampai != null) {
            sql.append("AND a.tanggal BETWEEN ? AND ? ");
        }

        if (idKelas != null && !idKelas.isEmpty()) {
            sql.append("AND k.id_kelas = ? ");
        }

        if (idSiswa != null && !idSiswa.isEmpty()) {
            sql.append("AND s.id_siswa = ? ");
        }

        sql.append("ORDER BY a.tanggal DESC, s.nama_lengkap ASC"
        );
        
    
        try (Connection conn = koneksi.getConnection()) {
             if (conn == null) {
                throw new SQLException(
                        "Koneksi database tidak tersedia."
                );
            }
            try (PreparedStatement ps =
                    conn.prepareStatement(sql.toString())) {

            int parameter = 1;

            if (tanggalDari != null && tanggalSampai != null) {
                ps.setDate(parameter++, tanggalDari);
                ps.setDate(parameter++, tanggalSampai);
            }

            if (idKelas != null && !idKelas.isEmpty()) {
                ps.setString(parameter++, idKelas);
            }

            if (idSiswa != null && !idSiswa.isEmpty()) {
                ps.setString(parameter++, idSiswa);
            }

            try (ResultSet rs = ps.executeQuery()) {
                
            

            while (rs.next()) {

                modelLaporanAbsensi a = new modelLaporanAbsensi(
                        rs.getString("id_absensi"),
                        rs.getDate("tanggal"),
                        rs.getString("status"),
                        rs.getTimestamp("berangkat_pada"),
                        rs.getTimestamp("pulang_pada"),
                        rs.getString("metode_berangkat"),
                        rs.getString("metode_pulang"),
                        rs.getString("catatan"),
                        rs.getString("id_riwayat"),
                        rs.getString("id_siswa"),
                        rs.getString("nis"),
                        rs.getString("nama_lengkap"),
                        rs.getString("id_kelas"),
                        rs.getString("nama_kelas")
                );

                daftar.add(a);
            }
            }
            }

        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(
                    null,
                    "Gagal",
                    "Gagal menampilkan laporan absensi: " + e.getMessage()
            );
        }

        return daftar;               
    }
}

