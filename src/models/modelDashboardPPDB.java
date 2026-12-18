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
 * @author X1 Carbon
 */
public class modelDashboardPPDB {

    private String namaTahun, namaPendaftar, namaSekolah, tanggalDaftar, status, waktuUpdate, kegiatan, mulai, selesai;
    private int totalPendaftar, kuota, menunggu, terverifikasi, diterima, ditolak, jumlahPendaftar, perbandinganMingguLalu, hari, sisaKuota;
    private double presentaseTerisi;

    public modelDashboardPPDB() {

    }

    public modelDashboardPPDB(String namaTahun, int totalPendaftar, int kuota,
            int menunggu, int terverifikasi, int diterima, int ditolak,
            int perbandinganMingguLalu, double presentaseTerisi) {
        this.namaTahun = namaTahun;
        this.totalPendaftar = totalPendaftar;
        this.kuota = kuota;
        this.menunggu = menunggu;
        this.terverifikasi = terverifikasi;
        this.diterima = diterima;
        this.ditolak = ditolak;
        this.perbandinganMingguLalu = perbandinganMingguLalu;
        this.presentaseTerisi = presentaseTerisi;
    }

    public String getNamaTahun() {
        return namaTahun;
    }

    public void setNamaTahun(String namaTahun) {
        this.namaTahun = namaTahun;
    }

    public String getNamaPendaftar() {
        return namaPendaftar;
    }

    public void setNamaPendaftar(String namaPendaftar) {
        this.namaPendaftar = namaPendaftar;
    }


    public String getNamaSekolah() {
        return namaSekolah;
    }

    public void setNamaSekolah(String namaSekolah) {
        this.namaSekolah = namaSekolah;
    }

    public String getTanggalDaftar() {
        return tanggalDaftar;
    }

    public void setTanggalDaftar(String tanggalDaftar) {
        this.tanggalDaftar = tanggalDaftar;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getWaktuUpdate() {
        return waktuUpdate;
    }

    public void setWaktuUpdate(String waktuUpdate) {
        this.waktuUpdate = waktuUpdate;
    }

    public int getTotalPendaftar() {
        return totalPendaftar;
    }

    public void setTotalPendaftar(int totalPendaftar) {
        this.totalPendaftar = totalPendaftar;
    }

    public int getKuota() {
        return kuota;
    }

    public void setKuota(int kuota) {
        this.kuota = kuota;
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

    public int getJumlahPendaftar() {
        return jumlahPendaftar;
    }

    public void setJumlahPendaftar(int jumlahPendaftar) {
        this.jumlahPendaftar = jumlahPendaftar;
    }

    public int getPerbandinganMingguLalu() {
        return perbandinganMingguLalu;
    }

    public void setPerbandinganMingguLalu(int perbandinganMingguLalu) {
        this.perbandinganMingguLalu = perbandinganMingguLalu;
    }

    public int getHari() {
        return hari;
    }

    public void setHari(int hari) {
        this.hari = hari;
    }

    public int getSisaKuota() {
        return sisaKuota;
    }

    public void setSisaKuota(int sisaKuota) {
        this.sisaKuota = sisaKuota;
    }

    public double getPresentaseTerisi() {
        return presentaseTerisi;
    }

    public void setPresentaseTerisi(double presentaseTerisi) {
        this.presentaseTerisi = presentaseTerisi;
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
    
    // Mengambil ringkasan dashboard PPDB
    // Menggunakan stored procedure: sp_get_dashboard_ringkasan
    // CALL sp_get_dashboard_ringkasan()
    // Parameter: tidak ada
    // Return: nama_tahun, total_pendaftar, kuota, menunggu, terverifikasi, diterima, ditolak,
    //         persentase_terisi, Sisa_kuota, perbandingan_minggu_lalu
    public modelDashboardPPDB tampilRingkasanPPDB() {
        String sql = "{CALL sp_get_dashboard_ringkasan()}";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                modelDashboardPPDB ringkasan = new modelDashboardPPDB();
                ringkasan.setNamaTahun(rs.getString("nama_tahun"));
                ringkasan.setTotalPendaftar(rs.getInt("total_pendaftar"));
                ringkasan.setKuota(rs.getInt("kuota"));
                ringkasan.setMenunggu(rs.getInt("menunggu"));
                ringkasan.setTerverifikasi(rs.getInt("terverifikasi"));
                ringkasan.setDiterima(rs.getInt("diterima"));
                ringkasan.setDitolak(rs.getInt("ditolak"));
                ringkasan.setPresentaseTerisi(rs.getDouble("persentase_terisi"));
                ringkasan.setSisaKuota(rs.getInt("Sisa_kuota"));
                ringkasan.setPerbandinganMingguLalu(rs.getInt("perbandingan_minggu_lalu"));

                return ringkasan;

            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal",
                    "Gagal menampilkan ringkasan dashboard ppdb: " + e.getMessage());
        }
        return new modelDashboardPPDB();
    }

   public List<modelDashboardPPDB> tampilPendaftarMingguan() {
    List<modelDashboardPPDB> daftar = new ArrayList<>();
    String sql = "SELECT tanggal, jumlah FROM ("
            + " SELECT DATE(p.tanggal_daftar) AS tanggal, COUNT(*) AS jumlah"
            + " FROM pendaftar p"
            + " JOIN periode_ppdb pp ON pp.id_periode = p.id_periode"
            + " JOIN tahun_pelajaran tp ON tp.id_tahun = pp.id_tahun"
            + " WHERE pp.status = 'Buka' AND tp.status = 'Aktif'"
            + " GROUP BY DATE(p.tanggal_daftar)"
            + " ORDER BY tanggal DESC LIMIT 6"
            + ") x ORDER BY tanggal ASC";

    try {
        Connection conn = koneksi.getConnection();
        PreparedStatement ps = conn.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            modelDashboardPPDB data = new modelDashboardPPDB();
            data.setTanggalDaftar(rs.getString("tanggal"));
            data.setJumlahPendaftar(rs.getInt("jumlah"));
            daftar.add(data);
        }
    } catch (SQLException e) {
        views.dialog.info.ModalGagal.showGagal(null, "Gagal",
                "Gagal menampilkan pendaftar mingguan: " + e.getMessage());
    }
    return daftar;
}

    public List<modelDashboardPPDB> tampilAsalSekolah() {
        List<modelDashboardPPDB> daftar = new ArrayList<>();
        String sql = "SELECT nama_sekolah, jumlah_pendaftar " +
                "FROM view_dashboard_ppdb_asal_sekolah " +
                "ORDER BY jumlah_pendaftar DESC " +
                "LIMIT 10";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                modelDashboardPPDB data = new modelDashboardPPDB();
                data.setNamaSekolah(rs.getString("nama_sekolah"));
                data.setJumlahPendaftar(rs.getInt("jumlah_pendaftar"));
                daftar.add(data);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal",
                    "Gagal menampilkan asal sekolah: " + e.getMessage());

        }
        return daftar;
    }

    public List<modelDashboardPPDB> tampilDistribusiStatus() {
    List<modelDashboardPPDB> daftar = new ArrayList<>();
    String sql = "SELECT menunggu, terverifikasi, diterima, ditolak, "
            + "total_pendaftar, kuota, sisa_kuota "
            + "FROM view_dashboard_ppdb_ringkasan LIMIT 1";

    try {
        Connection conn = koneksi.getConnection();
        PreparedStatement ps = conn.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            modelDashboardPPDB data = new modelDashboardPPDB();
            data.setMenunggu(rs.getInt("menunggu"));
            data.setTerverifikasi(rs.getInt("terverifikasi"));
            data.setDiterima(rs.getInt("diterima"));
            data.setDitolak(rs.getInt("ditolak"));
            data.setTotalPendaftar(rs.getInt("total_pendaftar"));
            data.setKuota(rs.getInt("kuota"));
            data.setSisaKuota(rs.getInt("sisa_kuota"));
            daftar.add(data);
        }
    } catch (SQLException e) {
        views.dialog.info.ModalGagal.showGagal(null, "Gagal",
                "Gagal menampilkan distribusi status: " + e.getMessage());
    }
    return daftar;
}

    public List<modelDashboardPPDB> tampilLogPPDBTerbaru() {
        List<modelDashboardPPDB> daftar = new ArrayList<>();
        String sql = "SELECT * FROM log_ppdb";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                modelDashboardPPDB data = new modelDashboardPPDB();
                data.setNamaPendaftar(rs.getString("nama_lengkap"));
                data.setNamaSekolah(rs.getString("nama_sekolah"));
                data.setTanggalDaftar(rs.getString("tanggal_daftar"));
                data.setStatus(rs.getString("status"));
                data.setWaktuUpdate(rs.getString("tanggal_update"));
                daftar.add(data);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal",
                    "Gagal menampilkan log ppdb terbaru: " + e.getMessage());

        }
        return daftar;
    }

    public List<modelDashboardPPDB> tampilJadwalPPDB() {
        List<modelDashboardPPDB> daftar = new ArrayList<>();
        String sql = "SELECT jp.kegiatan, DATE_FORMAT(jp.mulai, '%d %b %Y') AS mulai,"
                + "DATE_FORMAT(jp.selesai, '%d %b %Y') AS selesai "
                + "FROM jadwal_ppdb jp "
                + "JOIN periode_ppdb pp ON pp.id_periode = jp.id_periode "
                + "JOIN tahun_pelajaran tp ON tp.id_tahun = pp.id_tahun "
                + "WHERE pp.status = 'Buka' AND tp.status = 'Aktif' "
                + "ORDER BY jp.mulai ASC";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                modelDashboardPPDB data = new modelDashboardPPDB();
                data.setKegiatan(rs.getString("kegiatan"));
                data.setMulai(rs.getString("mulai"));
                data.setSelesai(rs.getString("selesai"));
                daftar.add(data);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal",
                    "Gagal menampilkan jadwal ppdb : " + e.getMessage());

        }
        return daftar;
    }
}
