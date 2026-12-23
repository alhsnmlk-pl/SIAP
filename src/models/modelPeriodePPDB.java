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
public class modelPeriodePPDB {

    private String idPeriode;
    private int kuota;
    private String status;
    private String linkSpreadsheet;
    private String idTahun;
    private String namaTahun;

    public modelPeriodePPDB() {
    }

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
    
    public void setIdPeriode(String idPeriode) {
        this.idPeriode = idPeriode;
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


    public List<modelPeriodePPDB> tampilsemua() {
        List<modelPeriodePPDB> daftarPeriode = new ArrayList<>();
        String sql = "SELECT * FROM view_periode_ppdb";
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            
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
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menampilkan periode PPDB: " + models.DatabaseErrorLogger.pesanAman(e));
        }
        return daftarPeriode;
    }

    public List<modelPeriodePPDB> tampilPeriodeAktif() {
        return tampilPeriodeAktif(false);
    }

    // ambil periode tanpa dialog bila dipanggil dari sinkronisasi
    public List<modelPeriodePPDB> tampilPeriodeAktif(boolean senyap) {
        List<modelPeriodePPDB> daftarPeriode = new ArrayList<>();
        String sql = "SELECT pp.id_periode, pp.kuota, pp.status, pp.link_spreadsheet, "
                + "pp.id_tahun, tp.nama_tahun FROM periode_ppdb pp "
                + "JOIN tahun_pelajaran tp ON tp.id_tahun = pp.id_tahun "
                + "WHERE pp.status = 'Buka'";
        try (Connection conn = koneksi.getConnectionSenyap()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                modelPeriodePPDB periode = new modelPeriodePPDB(
                        rs.getString("id_periode"), rs.getInt("kuota"),
                        rs.getString("status"), rs.getString("link_spreadsheet"),
                        rs.getString("id_tahun"));
                periode.setNamaTahun(rs.getString("nama_tahun"));
                daftarPeriode.add(periode);
            }
        } catch (SQLException e) {
            if (senyap) {
                models.DatabaseErrorLogger.catat("gagal mencari periode ppdb aktif", e);
                throw new IllegalStateException("Gagal mencari periode PPDB aktif", e);
            }
            views.dialog.info.ModalGagal.showGagal(null, "Gagal",
                    "Gagal mencari periode PPDB aktif: " + models.DatabaseErrorLogger.pesanAman(e));
        }
        return daftarPeriode;
    }

    // Menambahkan periode PPDB baru.
    public boolean simpanDenganJadwal(List<modelJadwalPpdb> jadwalBaru, boolean baru) {
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            conn.setAutoCommit(false);
            boolean selesai = false;
            try {
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT id_tahun FROM tahun_pelajaran ORDER BY id_tahun FOR UPDATE");
                        ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        rs.getString(1);
                    }
                }
                if ("Buka".equals(status)) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "SELECT nama_tahun FROM tahun_pelajaran WHERE id_tahun = ?")) {
                        ps.setString(1, idTahun);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (!rs.next()) {
                                throw new SQLException("Tahun pelajaran tidak ditemukan");
                            }
                            String tujuan = rs.getString(1);
                            try (PreparedStatement aktif = conn.prepareStatement(
                                    "SELECT nama_tahun FROM tahun_pelajaran WHERE status = 'Aktif'")) {
                                try (ResultSet tahun = aktif.executeQuery()) {
                                    if (!tahun.next() || !tujuan.matches("[0-9]{4}/[0-9]{4}")
                                            || !tahun.getString(1).matches("[0-9]{4}/[0-9]{4}")) {
                                        throw new SQLException("Tahun pelajaran aktif harus valid");
                                    }
                                    int awalTujuan = Integer.parseInt(tujuan.substring(0, 4));
                                    int awalAktif = Integer.parseInt(tahun.getString(1).substring(0, 4));
                                    if (awalTujuan < awalAktif || awalTujuan > awalAktif + 1 || tahun.next()) {
                                        throw new SQLException("PPDB hanya dapat dibuka untuk tahun aktif atau tahun berikutnya");
                                    }
                                }
                            }
                        }
                    }
                    try (PreparedStatement ps = conn.prepareStatement(
                            "SELECT id_periode FROM periode_ppdb WHERE status = 'Buka' AND id_periode <> ? FOR UPDATE")) {
                        ps.setString(1, idPeriode);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (rs.next()) {
                                throw new SQLException("Tutup periode PPDB lain terlebih dahulu");
                            }
                        }
                    }
                }
                if (!baru) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "SELECT id_periode FROM periode_ppdb WHERE id_periode = ? AND id_tahun = ? FOR UPDATE")) {
                        ps.setString(1, idPeriode);
                        ps.setString(2, idTahun);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (!rs.next()) {
                                throw new SQLException("Periode PPDB tidak ditemukan");
                            }
                        }
                    }
                    try (PreparedStatement ps = conn.prepareStatement(
                            "SELECT COUNT(*) FROM pendaftar WHERE id_periode = ? AND status = 'Diterima'")) {
                        ps.setString(1, idPeriode);
                        try (ResultSet rs = ps.executeQuery()) {
                            rs.next();
                            if (rs.getInt(1) > kuota) {
                                throw new SQLException("Kuota lebih kecil dari jumlah pendaftar diterima");
                            }
                        }
                    }
                }
                String sql = "INSERT INTO periode_ppdb (kuota, status, link_spreadsheet, id_periode, id_tahun) VALUES (?, ?, ?, ?, ?)";
                if (!baru) {
                    sql = "UPDATE periode_ppdb SET kuota = ?, status = ?, link_spreadsheet = ? WHERE id_periode = ? AND id_tahun = ?";
                }
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, kuota);
                    ps.setString(2, status);
                    ps.setString(3, linkSpreadsheet);
                    ps.setString(4, idPeriode);
                    ps.setString(5, idTahun);
                    ps.executeUpdate();
                }
                java.util.Set<String> lama = new java.util.HashSet<>();
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT id_jadwal FROM jadwal_ppdb WHERE id_periode = ? FOR UPDATE")) {
                    ps.setString(1, idPeriode);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            lama.add(rs.getString(1));
                        }
                    }
                }
                java.util.Set<String> dipakai = new java.util.HashSet<>();
                for (modelJadwalPpdb jadwal : jadwalBaru) {
                    java.time.LocalDate mulai = java.time.LocalDate.parse(jadwal.getMulai());
                    java.time.LocalDate akhir = java.time.LocalDate.parse(jadwal.getSelesai());
                    if (mulai.isAfter(akhir)) {
                        throw new SQLException("Tanggal jadwal tidak valid");
                    }
                    String id = jadwal.getIdJadwal();
                    boolean tambah = id == null || id.isEmpty();
                    if (tambah) {
                        jadwal.setIdJadwal();
                        id = jadwal.getIdJadwal();
                    } else if (!lama.contains(id)) {
                        throw new SQLException("Jadwal tidak ditemukan pada periode ini");
                    }
                    if (!dipakai.add(id)) {
                        throw new SQLException("Jadwal tercatat dua kali");
                    }
                    String query = "INSERT INTO jadwal_ppdb (kegiatan, mulai, selesai, id_jadwal, id_periode) VALUES (?, ?, ?, ?, ?)";
                    if (!tambah) {
                        query = "UPDATE jadwal_ppdb SET kegiatan = ?, mulai = ?, selesai = ? WHERE id_jadwal = ? AND id_periode = ?";
                    }
                    try (PreparedStatement ps = conn.prepareStatement(query)) {
                        ps.setString(1, jadwal.getKegiatan());
                        ps.setString(2, jadwal.getMulai());
                        ps.setString(3, jadwal.getSelesai());
                        ps.setString(4, id);
                        ps.setString(5, idPeriode);
                        ps.executeUpdate();
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "DELETE FROM jadwal_ppdb WHERE id_jadwal = ? AND id_periode = ?")) {
                    for (String id : lama) {
                        if (!dipakai.contains(id)) {
                            ps.setString(1, id);
                            ps.setString(2, idPeriode);
                            ps.executeUpdate();
                        }
                    }
                }
                conn.commit();
                selesai = true;
                return true;
            } finally {
                if (!selesai) {
                    conn.rollback();
                }
            }
        } catch (SQLException | java.time.format.DateTimeParseException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menyimpan pengaturan PPDB: " + models.DatabaseErrorLogger.pesanAman(e));
            return false;
        }
    }

    public boolean tambah() {
        String sql = "INSERT INTO periode_ppdb (id_periode, kuota, status, link_spreadsheet, id_tahun) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);
            
            ps.setString(1, idPeriode);
            ps.setInt(2, kuota);
            ps.setString(3, status);
            ps.setString(4, linkSpreadsheet);
            ps.setString(5, idTahun);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menambah periode PPDB: " + models.DatabaseErrorLogger.pesanAman(e));
            return false;
        }
    }

    // Mengubah pengaturan periode PPDB.
    public boolean ubah() {
        String sql = "UPDATE periode_ppdb SET kuota = ?, status = ?, link_spreadsheet = ? "
                + "WHERE id_periode = ?";
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);
            
            ps.setInt(1, kuota);
            ps.setString(2, status);
            ps.setString(3, linkSpreadsheet);
            ps.setString(4, idPeriode);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal mengubah pengaturan PPDB: " + models.DatabaseErrorLogger.pesanAman(e));
            return false;
        }
    }
    
    // Mengambil data periode berdasarkan ID
    public modelPeriodePPDB ambilPeriodeById(String idPeriode) {
        modelPeriodePPDB periode = null;
        String sql = "SELECT pp.id_periode, pp.kuota, pp.status, pp.link_spreadsheet, "
                + "pp.id_tahun, tp.nama_tahun FROM periode_ppdb pp "
                + "JOIN tahun_pelajaran tp ON tp.id_tahun = pp.id_tahun "
                + "WHERE pp.id_periode = ?";
        
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idPeriode);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                periode = new modelPeriodePPDB(
                        rs.getString("id_periode"),
                        rs.getInt("kuota"),
                        rs.getString("status"),
                        rs.getString("link_spreadsheet"),
                        rs.getString("id_tahun"));
                periode.setNamaTahun(rs.getString("nama_tahun"));
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal",
                    "Gagal mengambil data periode PPDB: " + models.DatabaseErrorLogger.pesanAman(e));
        }
        
        return periode;
    }
}
