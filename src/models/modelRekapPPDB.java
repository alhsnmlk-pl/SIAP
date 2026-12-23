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

/**
 *
 * @author Al
 */
public class modelRekapPPDB {

    private String idPeriode, namaTahun, namaSekolah;
    private int kuota, jumlahPendaftar, menunggu, terverifikasi, diterima, ditolak;
    private int lakiLaki, perempuan;

    public modelRekapPPDB() {
    }

    public modelRekapPPDB(String idPeriode, String namaTahun, String namaSekolah,
            int kuota, int jumlahPendaftar, int menunggu, int terverifikasi,
            int diterima, int ditolak, int lakiLaki, int perempuan) {
        this.idPeriode = idPeriode;
        this.namaTahun = namaTahun;
        this.namaSekolah = namaSekolah;
        this.kuota = kuota;
        this.jumlahPendaftar = jumlahPendaftar;
        this.menunggu = menunggu;
        this.terverifikasi = terverifikasi;
        this.diterima = diterima;
        this.ditolak = ditolak;
        this.lakiLaki = lakiLaki;
        this.perempuan = perempuan;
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

    public String getNamaSekolah() {
        return namaSekolah;
    }

    public void setNamaSekolah(String namaSekolah) {
        this.namaSekolah = namaSekolah;
    }

    public int getKuota() {
        return kuota;
    }

    public void setKuota(int kuota) {
        this.kuota = kuota;
    }

    public int getJumlahPendaftar() {
        return jumlahPendaftar;
    }

    public void setJumlahPendaftar(int jumlahPendaftar) {
        this.jumlahPendaftar = jumlahPendaftar;
    }

    public int getMenunggu() {
        return menunggu;
    }

    public void setMenunggu(int menunggu) {
        this.menunggu = menunggu;
    }

    public int getTerverifikasi() {
        return terverifikasi;
    }

    public void setTerverifikasi(int terverifikasi) {
        this.terverifikasi = terverifikasi;
    }

    public int getDiterima() {
        return diterima;
    }

    public void setDiterima(int diterima) {
        this.diterima = diterima;
    }

    public int getDitolak() {
        return ditolak;
    }

    public void setDitolak(int ditolak) {
        this.ditolak = ditolak;
    }

    public int getLakiLaki() {
        return lakiLaki;
    }

    public void setLakiLaki(int lakiLaki) {
        this.lakiLaki = lakiLaki;
    }

    public int getPerempuan() {
        return perempuan;
    }

    public void setPerempuan(int perempuan) {
        this.perempuan = perempuan;
    }

    // Query pembuatan view di database:
    // CREATE OR REPLACE VIEW view_data_rekap_ppdb AS
    // SELECT pp.id_periode, tp.nama_tahun, pp.kuota,
    //        COALESCE(NULLIF(TRIM(p.nama_sekolah), ''), 'Tidak diketahui') AS nama_sekolah,
    //        COUNT(p.id_pendaftar) AS jumlah_pendaftar,
    //        SUM(CASE WHEN p.status = 'Menunggu' THEN 1 ELSE 0 END) AS menunggu,
    //        SUM(CASE WHEN p.status = 'Terverifikasi' THEN 1 ELSE 0 END) AS terverifikasi,
    //        SUM(CASE WHEN p.status = 'Diterima' THEN 1 ELSE 0 END) AS diterima,
    //        SUM(CASE WHEN p.status = 'Ditolak' THEN 1 ELSE 0 END) AS ditolak,
    //        SUM(CASE WHEN p.jenis_kelamin = 'L' THEN 1 ELSE 0 END) AS laki_laki,
    //        SUM(CASE WHEN p.jenis_kelamin = 'P' THEN 1 ELSE 0 END) AS perempuan
    // FROM periode_ppdb pp
    // JOIN tahun_pelajaran tp ON tp.id_tahun = pp.id_tahun
    // JOIN pendaftar p ON p.id_periode = pp.id_periode
    // GROUP BY pp.id_periode, tp.nama_tahun, pp.kuota,
    //          COALESCE(NULLIF(TRIM(p.nama_sekolah), ''), 'Tidak diketahui');
    // Mengambil rekap asal sekolah hanya dari periode yang sedang dibuka yang sedang dibuka.
    public List<modelRekapPPDB> tampilRekapPeriodeAktif() {
        List<modelRekapPPDB> daftarRekap = new ArrayList<>();
        String sql = "SELECT * FROM view_data_rekap_ppdb v "
                + "JOIN periode_ppdb pp ON pp.id_periode = v.id_periode "
                + "JOIN tahun_pelajaran tp ON tp.id_tahun = pp.id_tahun "
                + "WHERE pp.status = 'Buka' "
                + "ORDER BY v.nama_sekolah ASC";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                modelRekapPPDB rekap = new modelRekapPPDB(
                        rs.getString("id_periode"),
                        rs.getString("nama_tahun"),
                        rs.getString("nama_sekolah"),
                        rs.getInt("kuota"),
                        rs.getInt("jumlah_pendaftar"),
                        rs.getInt("menunggu"),
                        rs.getInt("terverifikasi"),
                        rs.getInt("diterima"),
                        rs.getInt("ditolak"),
                        rs.getInt("laki_laki"),
                        rs.getInt("perempuan"));
                daftarRekap.add(rekap);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal",
                    "Gagal menampilkan rekap PPDB: " + models.DatabaseErrorLogger.pesanAman(e));
        }

        return daftarRekap;
    }

    // Mengambil ringkasan satu periode PPDB yang sedang dibuka yang sedang dibuka.
    public modelRekapPPDB tampilRingkasanPeriodeAktif() {
        String sql = "SELECT pp.id_periode, tp.nama_tahun, pp.kuota, "
                + "COUNT(p.id_pendaftar) AS jumlah_pendaftar, "
                + "SUM(CASE WHEN p.status = 'Menunggu' THEN 1 ELSE 0 END) AS menunggu, "
                + "SUM(CASE WHEN p.status = 'Terverifikasi' THEN 1 ELSE 0 END) AS terverifikasi, "
                + "SUM(CASE WHEN p.status = 'Diterima' THEN 1 ELSE 0 END) AS diterima, "
                + "SUM(CASE WHEN p.status = 'Ditolak' THEN 1 ELSE 0 END) AS ditolak, "
                + "SUM(CASE WHEN p.jenis_kelamin = 'L' THEN 1 ELSE 0 END) AS laki_laki, "
                + "SUM(CASE WHEN p.jenis_kelamin = 'P' THEN 1 ELSE 0 END) AS perempuan "
                + "FROM periode_ppdb pp "
                + "JOIN tahun_pelajaran tp ON tp.id_tahun = pp.id_tahun "
                + "LEFT JOIN pendaftar p ON p.id_periode = pp.id_periode "
                + "WHERE pp.status = 'Buka' "
                + "GROUP BY pp.id_periode, tp.nama_tahun, pp.kuota "
                + "ORDER BY tp.nama_tahun DESC LIMIT 1";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new modelRekapPPDB(
                        rs.getString("id_periode"),
                        rs.getString("nama_tahun"),
                        null,
                        rs.getInt("kuota"),
                        rs.getInt("jumlah_pendaftar"),
                        rs.getInt("menunggu"),
                        rs.getInt("terverifikasi"),
                        rs.getInt("diterima"),
                        rs.getInt("ditolak"),
                        rs.getInt("laki_laki"),
                        rs.getInt("perempuan"));
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal",
                    "Gagal menampilkan ringkasan PPDB: " + models.DatabaseErrorLogger.pesanAman(e));
        }

        return null;
    }
}
