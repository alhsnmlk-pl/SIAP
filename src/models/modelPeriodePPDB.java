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
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 *
 * @author Al
 */
public class modelPeriodePPDB {

    private String idPeriode;
    private int kuota;
    private String status;
    private String linkSpreadsheet;
    private String idTahun;
    private String namaTahun;

    public modelPeriodePPDB() {
    }

    // isi data periode tanpa menyimpan waktu sinkronisasi yang tidak lagi digunakan
    public modelPeriodePPDB(
            String idPeriode, int kuota, String status, String linkSpreadsheet, String idTahun) {
        this.idPeriode = idPeriode;
        this.kuota = kuota;
        this.status = status;
        this.linkSpreadsheet = linkSpreadsheet;
        this.idTahun = idTahun;
    }

    public String getIdPeriode() {
        return idPeriode;
    }

    public void setIdPeriode() {
        this.idPeriode = UUID.randomUUID().toString();
    }

    public int getKuota() {
        return kuota;
    }

    public void setKuota(int kuota) {
        this.kuota = kuota;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getLinkSpreadsheet() {
        return linkSpreadsheet;
    }

    public void setLinkSpreadsheet(String linkSpreadsheet) {
        this.linkSpreadsheet = linkSpreadsheet;
    }

    public String getIdTahun() {
        return idTahun;
    }

    public void setIdTahun(String idTahun) {
        this.idTahun = idTahun;
    }

    public String getNamaTahun() {
        return namaTahun;
    }

    public void setNamaTahun(String namaTahun) {
        this.namaTahun = namaTahun;
    }

    // Query pembuatan view:
    // CREATE OR REPLACE VIEW view_periode_ppdb AS
    // SELECT p.id_periode, p.kuota, p.status, p.link_spreadsheet,
    //        p.id_tahun, t.nama_tahun
    // FROM periode_ppdb p
    // JOIN tahun_pelajaran t ON p.id_tahun = t.id_tahun
    // ORDER BY t.nama_tahun DESC;
    // menampilkan semua periode ppdb
    public List<modelPeriodePPDB> tampilsemua() {
        List<modelPeriodePPDB> daftarPeriode = new ArrayList<>();
        String sql = "SELECT * FROM view_periode_ppdb";
        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                modelPeriodePPDB periode = new modelPeriodePPDB(
                        rs.getString("id_periode"),
                        rs.getInt("kuota"),
                        rs.getString("status"),
                        rs.getString("link_spreadsheet"),
                        rs.getString("id_tahun"));
                periode.setNamaTahun(rs.getString("nama_tahun"));
                daftarPeriode.add(periode);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menampilkan periode PPDB: " + e.getMessage());
        }
        return daftarPeriode;
    }

    public List<modelPeriodePPDB> tampilPeriodeAktif() {
        List<modelPeriodePPDB> daftarPeriode = new ArrayList<>();
        String sql = "SELECT pp.id_periode, pp.kuota, pp.status, pp.link_spreadsheet, "
                + "pp.id_tahun, tp.nama_tahun FROM periode_ppdb pp "
                + "JOIN tahun_pelajaran tp ON tp.id_tahun = pp.id_tahun "
                + "WHERE pp.status = 'Buka' AND tp.status = 'Aktif'";
        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                modelPeriodePPDB periode = new modelPeriodePPDB(
                        rs.getString("id_periode"), rs.getInt("kuota"),
                        rs.getString("status"), rs.getString("link_spreadsheet"),
                        rs.getString("id_tahun"));
                periode.setNamaTahun(rs.getString("nama_tahun"));
                daftarPeriode.add(periode);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal",
                    "Gagal mencari periode PPDB aktif: " + e.getMessage());
        }
        return daftarPeriode;
    }

    // Mengubah pengaturan periode PPDB.
    public boolean ubah() {
        String sql = "UPDATE periode_ppdb SET kuota = ?, status = ?, link_spreadsheet = ? "
                + "WHERE id_periode = ?";
        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, kuota);
            ps.setString(2, status);
            ps.setString(3, linkSpreadsheet);
            ps.setString(4, idPeriode);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal mengubah pengaturan PPDB: " + e.getMessage());
            return false;
        }
    }

    public boolean simpanDenganJadwal(List<modelJadwalPpdb> jadwalBaru, List<modelJadwalPpdb> jadwalLama) {
        if (kuota <= 0 || !("Buka".equals(status) || "Tutup".equals(status))) {
            views.dialog.info.ModalWarning.showWarning(null, "Peringatan",
                    "Kuota harus lebih dari nol dan status periode harus valid.");
            return false;
        }
        try (Connection conn = koneksi.getConnection()) {
            conn.setAutoCommit(false);
            String sqlCekPeriode = "SELECT kuota FROM periode_ppdb WHERE id_periode = ? FOR UPDATE";
            try (PreparedStatement ps = conn.prepareStatement(sqlCekPeriode)) {
                ps.setString(1, idPeriode);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        views.dialog.info.ModalWarning.showWarning(null, "Peringatan",
                                "Periode PPDB tidak ditemukan.");
                        return false;
                    }
                }
            }
            int diterima;
            String sqlCekDiterima = "SELECT COUNT(*) FROM pendaftar WHERE id_periode = ? AND status = 'Diterima'";
            try (PreparedStatement ps = conn.prepareStatement(sqlCekDiterima)) {
                ps.setString(1, idPeriode);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    diterima = rs.getInt(1);
                }
            }
            if (kuota < diterima) {
                conn.rollback();
                views.dialog.info.ModalWarning.showWarning(null, "Kuota Tidak Valid",
                        "Kuota tidak boleh lebih kecil dari jumlah pendaftar yang sudah diterima (" + diterima + ").");
                return false;
            }

            Set<String> idJadwalDipertahankan = new HashSet<>();
            String sqlUpdatePeriode = "UPDATE periode_ppdb SET kuota = ?, status = ?, link_spreadsheet = ? WHERE id_periode = ?";
            try (PreparedStatement psUpdatePeriode = conn.prepareStatement(sqlUpdatePeriode)) {
                psUpdatePeriode.setInt(1, kuota);
                psUpdatePeriode.setString(2, status);
                psUpdatePeriode.setString(3, linkSpreadsheet);
                psUpdatePeriode.setString(4, idPeriode);
                psUpdatePeriode.executeUpdate();
            }

            for (modelJadwalPpdb jadwal : jadwalBaru) {
                if (jadwal.getMulai() == null || jadwal.getSelesai() == null
                        || Date.valueOf(jadwal.getSelesai()).before(Date.valueOf(jadwal.getMulai()))) {
                    conn.rollback();
                    views.dialog.info.ModalWarning.showWarning(null, "Jadwal Tidak Valid",
                            "Tanggal selesai tahap tidak boleh mendahului tanggal mulai.");
                    return false;
                }
                if (jadwal.getIdJadwal() == null || jadwal.getIdJadwal().trim().isEmpty()) {
                    jadwal.setIdJadwal();
                    String sqlInsertJadwal = "INSERT INTO jadwal_ppdb (id_jadwal, kegiatan, mulai, selesai, id_periode) VALUES (?, ?, ?, ?, ?)";
                    try (PreparedStatement ps = conn.prepareStatement(sqlInsertJadwal)) {
                        ps.setString(1, jadwal.getIdJadwal());
                        ps.setString(2, jadwal.getKegiatan());
                        ps.setDate(3, Date.valueOf(jadwal.getMulai()));
                        ps.setDate(4, Date.valueOf(jadwal.getSelesai()));
                        ps.setString(5, idPeriode);
                        ps.executeUpdate();
                    }
                } else {
                    String sqlUpdateJadwal = "UPDATE jadwal_ppdb SET kegiatan = ?, mulai = ?, selesai = ? WHERE id_jadwal = ? AND id_periode = ?";
                    try (PreparedStatement ps = conn.prepareStatement(sqlUpdateJadwal)) {
                        ps.setString(1, jadwal.getKegiatan());
                        ps.setDate(2, Date.valueOf(jadwal.getMulai()));
                        ps.setDate(3, Date.valueOf(jadwal.getSelesai()));
                        ps.setString(4, jadwal.getIdJadwal());
                        ps.setString(5, idPeriode);
                        if (ps.executeUpdate() == 0 && !jadwalBaruAdaDiDatabase(conn, jadwal.getIdJadwal())) {
                            throw new SQLException("Tahap jadwal tidak ditemukan pada periode ini.");
                        }
                    }
                }
                idJadwalDipertahankan.add(jadwal.getIdJadwal());
            }

            for (modelJadwalPpdb jadwal : jadwalLama) {
                if (!idJadwalDipertahankan.contains(jadwal.getIdJadwal())) {
                    String sqlDeleteJadwal = "DELETE FROM jadwal_ppdb WHERE id_jadwal = ? AND id_periode = ?";
                    try (PreparedStatement ps = conn.prepareStatement(sqlDeleteJadwal)) {
                        ps.setString(1, jadwal.getIdJadwal());
                        ps.setString(2, idPeriode);
                        ps.executeUpdate();
                    }
                }
            }
            conn.commit();
            return true;
        } catch (SQLException | IllegalArgumentException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal",
                    "Gagal menyimpan pengaturan PPDB: " + e.getMessage());
            return false;
        }
    }

    private boolean jadwalBaruAdaDiDatabase(Connection conn, String idJadwal) {
        String sql = "SELECT 1 FROM jadwal_ppdb WHERE id_jadwal = ? AND id_periode = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idJadwal);
            ps.setString(2, idPeriode);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal",
                    "Gagal memeriksa jadwal: " + e.getMessage());
            return false;
        }
    }

}
