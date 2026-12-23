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
public class modelJadwalPpdb {

    private String idJadwal, kegiatan, mulai, selesai, idPeriode;
    private String namaTahun;

    public modelJadwalPpdb() {
    }

    public modelJadwalPpdb(String idJadwal, String kegiatan, String mulai, String selesai, String idPeriode) {
        this.idJadwal = idJadwal;
        this.kegiatan = kegiatan;
        this.mulai = mulai;
        this.selesai = selesai;
        this.idPeriode = idPeriode;
    }

    public String getIdJadwal() {
        return idJadwal;
    }

    public void setIdJadwal() {
        this.idJadwal = UUID.randomUUID().toString();
    }

    public void setIdJadwal(String idJadwal) {
        this.idJadwal = idJadwal;
    }

    public String getKegiatan() {
        return kegiatan;
    }

    public void setKegiatan(String kegiatan) {
        this.kegiatan = kegiatan;
    }

    public String getMulai() {
        return mulai;
    }

    public void setMulai(String mulai) {
        this.mulai = mulai;
    }

    public String getSelesai() {
        return selesai;
    }

    public void setSelesai(String selesai) {
        this.selesai = selesai;
    }

    public String getIdPeriode() {
        return idPeriode;
    }

    public void setIdPeriode(String idPeriode) {
        this.idPeriode = idPeriode;
    }

    public String getNamaTahun() {
        return namaTahun;
    }

    public void setNamaTahun(String namaTahun) {
        this.namaTahun = namaTahun;
    }

    public boolean tambah() {
        if (idJadwal == null || idJadwal.isEmpty()) {
            setIdJadwal();
        }
        String sql = "INSERT INTO jadwal_ppdb "
                + "(id_jadwal, kegiatan, mulai, selesai, id_periode) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idJadwal);
            ps.setString(2, kegiatan);
            ps.setString(3, mulai);
            ps.setString(4, selesai);
            ps.setString(5, idPeriode);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menambah jadwal PPDB: " + models.DatabaseErrorLogger.pesanAman(e));
            return false;
        }
    }

    public boolean ubah() {
        String sql = "UPDATE jadwal_ppdb SET kegiatan = ?, mulai = ?, selesai = ? "
                + "WHERE id_jadwal = ?";
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, kegiatan);
            ps.setString(2, mulai);
            ps.setString(3, selesai);
            ps.setString(4, idJadwal);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal mengubah jadwal PPDB: " + models.DatabaseErrorLogger.pesanAman(e));
            return false;
        }
    }

    public boolean hapus() {
        String sql = "DELETE FROM jadwal_ppdb WHERE id_jadwal = ?";
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idJadwal);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menghapus jadwal PPDB: " + models.DatabaseErrorLogger.pesanAman(e));
            return false;
        }
    }

    public List<modelJadwalPpdb> tampilsemua() {
        List<modelJadwalPpdb> daftarJadwal = new ArrayList<>();
        String sql = "SELECT * FROM view_jadwal_ppdb";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                modelJadwalPpdb jadwal = new modelJadwalPpdb(
                        rs.getString("id_jadwal"),
                        rs.getString("kegiatan"),
                        rs.getString("mulai"),
                        rs.getString("selesai"),
                        rs.getString("id_periode")
                );
                jadwal.setNamaTahun(rs.getString("nama_tahun"));
                daftarJadwal.add(jadwal);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menampilkan jadwal PPDB : " + models.DatabaseErrorLogger.pesanAman(e));
        }

        return daftarJadwal;
    }

}
