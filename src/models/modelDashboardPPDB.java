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
    
    // sp_get_dashboard_ringkasan
    // CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_get_dashboard_ringkasan`()
    // begin
    // select pp.id_periode, tp.nama_tahun, pp.kuota,
    // count(p.id_pendaftar) as total_pendaftar,
    // sum(case when p.status = 'Menunggu' then 1 else 0 end) as menunggu,
    // sum(case when p.status = 'Terverifikasi' then 1 else 0 end) as terverifikasi,
    // sum(case when p.status = 'Diterima' then 1 else 0 end) as diterima,
    // sum(case when p.status = 'Ditolak' then 1 else 0 end) as ditolak,
    // round(ifnull((sum(case when p.status = 'Diterima' then 1 else 0 end) / nullif(pp.kuota, 0)) * 100, 0), 2) as persentase_terisi,
    // greatest(pp.kuota - sum(case when p.status = 'Diterima' then 1 else 0 end), 0) as sisa_kuota,
    // fn_get_perbandingan_minggu_lalu() as perbandingan_minggu_lalu
    // from periode_ppdb pp
    // join tahun_pelajaran tp on tp.id_tahun = pp.id_tahun
    // left join pendaftar p on p.id_periode = pp.id_periode
    // where pp.status = 'Buka'
    // group by pp.id_periode, tp.nama_tahun, pp.kuota
    // limit 1;
    // end
    public modelDashboardPPDB tampilRingkasanPPDB() {
        String sql = "{CALL sp_get_dashboard_ringkasan()}";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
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
                    "Gagal menampilkan ringkasan dashboard ppdb: " + models.DatabaseErrorLogger.pesanAman(e));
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
            + " WHERE pp.status = 'Buka'"
            + " AND p.tanggal_daftar >= DATE_SUB(CURDATE(), INTERVAL WEEKDAY(CURDATE()) DAY)"
            + " AND p.tanggal_daftar < CURDATE() + INTERVAL 1 DAY"
            + " GROUP BY DATE(p.tanggal_daftar)"
            + " ORDER BY tanggal DESC LIMIT 6"
            + ") x ORDER BY tanggal ASC";

    try (Connection conn = koneksi.getConnection()) {
        if (conn == null) {
            throw new SQLException("Koneksi database gagal");
        }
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
                "Gagal menampilkan pendaftar mingguan: " + models.DatabaseErrorLogger.pesanAman(e));
    }
    return daftar;
}

    // view_dashboard_ppdb_asal_sekolah
    // CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `view_dashboard_ppdb_asal_sekolah` AS select `p`.`nama_sekolah` AS `nama_sekolah`,count(0) AS `jumlah_pendaftar`,sum(case when `p`.`status` = 'Diterima' then 1 else 0 end) AS `diterima`,sum(case when `p`.`status` = 'Ditolak' then 1 else 0 end) AS `ditolak`,sum(case when `p`.`status` = 'Menunggu' then 1 else 0 end) AS `menunggu`,sum(case when `p`.`status` = 'Terverifikasi' then 1 else 0 end) AS `terverifikasi` from ((`pendaftar` `p` join `periode_ppdb` `pp` on(`pp`.`id_periode` = `p`.`id_periode`)) join `tahun_pelajaran` `tp` on(`tp`.`id_tahun` = `pp`.`id_tahun`)) where `pp`.`status` = 'Buka' group by `p`.`nama_sekolah` order by count(0) desc
    public List<modelDashboardPPDB> tampilAsalSekolah() {
        List<modelDashboardPPDB> daftar = new ArrayList<>();
        String sql = "SELECT nama_sekolah, jumlah_pendaftar " +
                "FROM view_dashboard_ppdb_asal_sekolah " +
                "ORDER BY jumlah_pendaftar DESC " +
                "LIMIT 4";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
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
                    "Gagal menampilkan asal sekolah: " + models.DatabaseErrorLogger.pesanAman(e));

        }
        return daftar;
    }

    // view_dashboard_ppdb_ringkasan
    // CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `view_dashboard_ppdb_ringkasan` AS select `pp`.`id_periode` AS `id_periode`,`tp`.`nama_tahun` AS `nama_tahun`,`pp`.`kuota` AS `kuota`,count(`p`.`id_pendaftar`) AS `total_pendaftar`,sum(case when `p`.`status` = 'Menunggu' then 1 else 0 end) AS `menunggu`,sum(case when `p`.`status` = 'Terverifikasi' then 1 else 0 end) AS `terverifikasi`,sum(case when `p`.`status` = 'Diterima' then 1 else 0 end) AS `diterima`,sum(case when `p`.`status` = 'Ditolak' then 1 else 0 end) AS `ditolak`,round(ifnull(sum(case when `p`.`status` = 'Diterima' then 1 else 0 end) / nullif(`pp`.`kuota`,0) * 100,0),2) AS `persentase_terisi`,greatest(`pp`.`kuota` - sum(case when `p`.`status` = 'Diterima' then 1 else 0 end),0) AS `sisa_kuota` from ((`periode_ppdb` `pp` join `tahun_pelajaran` `tp` on(`tp`.`id_tahun` = `pp`.`id_tahun`)) left join `pendaftar` `p` on(`p`.`id_periode` = `pp`.`id_periode`)) where `pp`.`status` = 'Buka' group by `pp`.`id_periode`,`tp`.`nama_tahun`,`pp`.`kuota`
    public List<modelDashboardPPDB> tampilDistribusiStatus() {
    List<modelDashboardPPDB> daftar = new ArrayList<>();
    String sql = "SELECT menunggu, terverifikasi, diterima, ditolak, "
            + "total_pendaftar, kuota, sisa_kuota "
            + "FROM view_dashboard_ppdb_ringkasan LIMIT 1";

    try (Connection conn = koneksi.getConnection()) {
        if (conn == null) {
            throw new SQLException("Koneksi database gagal");
        }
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
                "Gagal menampilkan distribusi status: " + models.DatabaseErrorLogger.pesanAman(e));
    }
    return daftar;
}

    // Mengambil log PPDB terbaru
    // Menggunakan model log yang otomatis terisi oleh database trigger
    public List<modelDashboardPPDB> tampilLogPPDBTerbaru() {
        List<modelDashboardPPDB> daftar = new ArrayList<>();
        String sql = "SELECT l.nama_lengkap, l.nama_sekolah, l.tanggal_daftar, l.status, l.tanggal_update "
                + "FROM log_ppdb l JOIN pendaftar p ON p.id_pendaftar = l.id_pendaftar "
                + "JOIN periode_ppdb pp ON pp.id_periode = p.id_periode "
                + "WHERE pp.status = 'Buka' ORDER BY l.tanggal_update DESC, l.id_log DESC LIMIT 3";
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            try (PreparedStatement ps = conn.prepareStatement(sql);
                    ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelDashboardPPDB data = new modelDashboardPPDB();
                    data.setNamaPendaftar(rs.getString("nama_lengkap"));
                    data.setNamaSekolah(rs.getString("nama_sekolah"));
                    data.setTanggalDaftar(rs.getString("tanggal_daftar"));
                    data.setStatus(rs.getString("status"));
                    data.setWaktuUpdate(rs.getString("tanggal_update"));
                    daftar.add(data);
                }
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menampilkan log PPDB: " + models.DatabaseErrorLogger.pesanAman(e));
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
                + "WHERE pp.status = 'Buka' "
                + "ORDER BY jp.mulai ASC";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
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
                    "Gagal menampilkan jadwal ppdb : " + models.DatabaseErrorLogger.pesanAman(e));

        }
        return daftar;
    }
}
