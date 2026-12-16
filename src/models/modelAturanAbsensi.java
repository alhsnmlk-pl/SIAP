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
public class modelAturanAbsensi {

    private String idAturan, hariAktif, mulaiBerangkat, batasMasuk, tutupBerangkat, jamPulang, tutupPulang;

    public modelAturanAbsensi() {
    }

    public modelAturanAbsensi(String idAturan, String hariAktif, String mulaiBerangkat, String batasMasuk, String tutupBerangkat, String jamPulang, String tutupPulang) {
        this.idAturan = idAturan;
        this.hariAktif = hariAktif;
        this.mulaiBerangkat = mulaiBerangkat;
        this.batasMasuk = batasMasuk;
        this.tutupBerangkat = tutupBerangkat;
        this.jamPulang = jamPulang;
        this.tutupPulang = tutupPulang;
    }

    public String getIdAturan() {
        return idAturan;
    }

    public void setIdAturan() {
        this.idAturan = UUID.randomUUID().toString();
    }

    public String getHariAktif() {
        return hariAktif;
    }

    public void setHariAktif(String hariAktif) {
        this.hariAktif = hariAktif;
    }

    public String getMulaiBerangkat() {
        return mulaiBerangkat;
    }

    public void setMulaiBerangkat(String mulaiBerangkat) {
        this.mulaiBerangkat = mulaiBerangkat;
    }

    public String getBatasMasuk() {
        return batasMasuk;
    }

    public void setBatasMasuk(String batasMasuk) {
        this.batasMasuk = batasMasuk;
    }

    public String getTutupBerangkat() {
        return tutupBerangkat;
    }

    public void setTutupBerangkat(String tutupBerangkat) {
        this.tutupBerangkat = tutupBerangkat;
    }

    public String getJamPulang() {
        return jamPulang;
    }

    public void setJamPulang(String jamPulang) {
        this.jamPulang = jamPulang;
    }

    public String getTutupPulang() {
        return tutupPulang;
    }

    public void setTutupPulang(String tutupPulang) {
        this.tutupPulang = tutupPulang;
    }

    public boolean ubah() {
        String sql = "UPDATE aturan_absensi SET hari_aktif = ?, mulai_berangkat = ?, "
                + "batas_masuk = ?, tutup_berangkat = ?, jam_pulang = ?, tutup_pulang = ? "
                + "WHERE id_aturan = ?";

        try {
            Connection conn = koneksi.getConnection();

            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, hariAktif);
            System.out.println(hariAktif);
            ps.setString(2, mulaiBerangkat);
            ps.setString(3, batasMasuk);
            ps.setString(4, tutupBerangkat);
            ps.setString(5, jamPulang);
            ps.setString(6, tutupPulang);
            ps.setString(7, idAturan);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal",
                    "Gagal mengubah pengaturan absensi: " + e.getMessage());
            return false;
        }
    }

    public List<modelAturanAbsensi> tampilSemua() {
        List<modelAturanAbsensi> daftarAturan = new ArrayList<>();
        String sql = "SELECT id_aturan, hari_aktif, mulai_berangkat, batas_masuk, "
                + "tutup_berangkat, jam_pulang, tutup_pulang FROM aturan_absensi";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                modelAturanAbsensi aturan = new modelAturanAbsensi(
                        rs.getString("id_aturan"),
                        rs.getString("hari_aktif"),
                        rs.getString("mulai_berangkat"),
                        rs.getString("batas_masuk"),
                        rs.getString("tutup_berangkat"),
                        rs.getString("jam_pulang"),
                        rs.getString("tutup_pulang"));
                daftarAturan.add(aturan);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal",
                    "Gagal menampilkan pengaturan absensi: " + e.getMessage());
        }
        return daftarAturan;
    }
}
