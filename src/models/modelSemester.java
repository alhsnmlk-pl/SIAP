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
public class modelSemester {

    private String idSemester, idTahun, namaSemester, tanggalMulai, tanggalSelesai, status;

    public modelSemester() {
    }

    public modelSemester(String idSemester, String idTahun, String namaSemester,
            String tanggalMulai, String tanggalSelesai, String status) {
        this.idSemester = idSemester;
        this.idTahun = idTahun;
        this.namaSemester = namaSemester;
        this.tanggalMulai = tanggalMulai;
        this.tanggalSelesai = tanggalSelesai;
        this.status = status;
    }

    public String getIdSemester() {
        return idSemester;
    }

    public void setIdSemester() {
        this.idSemester = UUID.randomUUID().toString();
    }

    public String getIdTahun() {
        return idTahun;
    }

    public void setIdTahun(String idTahun) {
        this.idTahun = idTahun;
    }

    public String getNamaSemester() {
        return namaSemester;
    }

    public void setNamaSemester(String namaSemester) {
        this.namaSemester = namaSemester;
    }

    public String getTanggalMulai() {
        return tanggalMulai;
    }

    public void setTanggalMulai(String tanggalMulai) {
        this.tanggalMulai = tanggalMulai;
    }

    public String getTanggalSelesai() {
        return tanggalSelesai;
    }

    public void setTanggalSelesai(String tanggalSelesai) {
        this.tanggalSelesai = tanggalSelesai;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean tambah() {
        if (idSemester == null || idSemester.isEmpty()) {
            setIdSemester();
        }
        return simpanSemester(true);
    }

    public boolean ubah() {
        return simpanSemester(false);
    }

    private boolean simpanSemester(boolean baru) {
        try {
            if (tanggalMulai == null || tanggalSelesai == null
                    || java.time.LocalDate.parse(tanggalMulai).isAfter(java.time.LocalDate.parse(tanggalSelesai))) {
                throw new SQLException("Rentang tanggal semester tidak valid");
            }
        } catch (java.time.format.DateTimeParseException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Format tanggal semester tidak valid");
            return false;
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", e.getMessage());
            return false;
        }
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                return false;
            }
            conn.setAutoCommit(false);
            boolean selesai = false;
            try {
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT id_tahun FROM tahun_pelajaran ORDER BY id_tahun FOR UPDATE");
                        ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        rs.getString("id_tahun");
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT status, nama_tahun FROM tahun_pelajaran WHERE id_tahun = ?")) {
                    ps.setString(1, idTahun);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Tahun pelajaran tidak ditemukan");
                        }
                        if ("Aktif".equals(status) && !"Aktif".equals(rs.getString("status"))) {
                            throw new SQLException("Aktifkan tahun pelajaran sebelum mengaktifkan semester");
                        }
                        String namaTahun = rs.getString("nama_tahun");
                        if (namaTahun == null || !namaTahun.matches("[0-9]{4}/[0-9]{4}")) {
                            throw new SQLException("Format tahun pelajaran tidak valid");
                        }
                        int tahunSemester;
                        if ("Ganjil".equals(namaSemester)) {
                            tahunSemester = Integer.parseInt(namaTahun.substring(0, 4));
                        } else if ("Genap".equals(namaSemester)) {
                            tahunSemester = Integer.parseInt(namaTahun.substring(5));
                        } else {
                            throw new SQLException("Nama semester tidak valid");
                        }
                        if (java.time.LocalDate.parse(tanggalMulai).getYear() != tahunSemester
                                || java.time.LocalDate.parse(tanggalSelesai).getYear() != tahunSemester) {
                            throw new SQLException("Tanggal semester harus sesuai tahun pelajaran");
                        }
                    }
                }
                if (!baru) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "SELECT id_semester, nama_semester, status FROM semester "
                            + "WHERE id_semester = ? AND id_tahun = ? FOR UPDATE")) {
                        ps.setString(1, idSemester);
                        ps.setString(2, idTahun);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (!rs.next()) {
                                throw new SQLException("Semester tidak ditemukan pada tahun pelajaran ini");
                            }
                            if ("Aktif".equals(rs.getString("status")) && !"Aktif".equals(status)) {
                                throw new SQLException("Aktifkan semester pengganti untuk mengakhiri semester aktif");
                            }
                            if (!namaSemester.equals(rs.getString("nama_semester"))) {
                                try (PreparedStatement cek = conn.prepareStatement(
                                        "SELECT COUNT(*) FROM riwayat_kelas WHERE id_semester = ?")) {
                                    cek.setString(1, idSemester);
                                    try (ResultSet riwayat = cek.executeQuery()) {
                                        riwayat.next();
                                        if (riwayat.getInt(1) > 0) {
                                            throw new SQLException("Nama semester dengan riwayat kelas tidak dapat diubah");
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT id_semester FROM semester WHERE id_tahun = ? AND id_semester <> ? "
                        + "AND (nama_semester = ? OR (tanggal_mulai <= ? AND tanggal_selesai >= ?)) FOR UPDATE")) {
                    ps.setString(1, idTahun);
                    ps.setString(2, idSemester);
                    ps.setString(3, namaSemester);
                    ps.setString(4, tanggalSelesai);
                    ps.setString(5, tanggalMulai);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            throw new SQLException("Nama semester sudah ada atau tanggal bertumpang tindih");
                        }
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT nama_semester, tanggal_mulai, tanggal_selesai FROM semester "
                        + "WHERE id_tahun = ? AND id_semester <> ? FOR UPDATE")) {
                    ps.setString(1, idTahun);
                    ps.setString(2, idSemester);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            if ("Ganjil".equals(namaSemester)
                                    && !java.time.LocalDate.parse(tanggalSelesai).isBefore(rs.getDate("tanggal_mulai").toLocalDate())) {
                                throw new SQLException("Semester ganjil harus selesai sebelum semester genap");
                            }
                            if ("Genap".equals(namaSemester)
                                    && !java.time.LocalDate.parse(tanggalMulai).isAfter(rs.getDate("tanggal_selesai").toLocalDate())) {
                                throw new SQLException("Semester genap harus dimulai setelah semester ganjil");
                            }
                        }
                    }
                }
                if ("Aktif".equals(status)) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "SELECT id_semester, id_tahun, nama_semester, tanggal_selesai FROM semester "
                            + "WHERE status = 'Aktif' AND id_semester <> ? FOR UPDATE")) {
                        ps.setString(1, idSemester);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (rs.next()) {
                                if (!idTahun.equals(rs.getString("id_tahun"))
                                        || !"Ganjil".equals(rs.getString("nama_semester"))
                                        || !"Genap".equals(namaSemester)) {
                                    throw new SQLException("Pergantian tahun dilakukan melalui pengaturan tahun pelajaran");
                                }
                                if (!java.time.LocalDate.now(java.time.ZoneId.of("Asia/Jakarta"))
                                        .isAfter(rs.getDate("tanggal_selesai").toLocalDate())) {
                                    throw new SQLException("Aktifkan semester genap setelah semester ganjil berakhir");
                                }
                                if (rs.next()) {
                                    throw new SQLException("Terdapat lebih dari satu semester aktif");
                                }
                            }
                        }
                    }
                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE semester SET status = 'Tidak Aktif' WHERE id_semester <> ? AND status = 'Aktif'")) {
                        ps.setString(1, idSemester);
                        ps.executeUpdate();
                    }
                }
                if (baru) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "INSERT INTO semester (id_semester, id_tahun, nama_semester, tanggal_mulai, tanggal_selesai, status) "
                            + "VALUES (?, ?, ?, ?, ?, ?)")) {
                        ps.setString(1, idSemester);
                        ps.setString(2, idTahun);
                        ps.setString(3, namaSemester);
                        ps.setString(4, tanggalMulai);
                        ps.setString(5, tanggalSelesai);
                        ps.setString(6, status);
                        if (ps.executeUpdate() != 1) {
                            throw new SQLException("Semester gagal ditambahkan");
                        }
                    }
                } else {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE semester SET nama_semester = ?, tanggal_mulai = ?, tanggal_selesai = ?, status = ? "
                            + "WHERE id_semester = ?")) {
                        ps.setString(1, namaSemester);
                        ps.setString(2, tanggalMulai);
                        ps.setString(3, tanggalSelesai);
                        ps.setString(4, status);
                        ps.setString(5, idSemester);
                        ps.executeUpdate();
                    }
                }
                if ("Aktif".equals(status) && "Genap".equals(namaSemester)) {
                    String sql = "INSERT INTO riwayat_kelas (id_riwayat, id_siswa, id_kelas, id_semester) "
                            + "SELECT UUID(), rk.id_siswa, rk.id_kelas, ? FROM riwayat_kelas rk "
                            + "JOIN semester asal ON asal.id_semester = rk.id_semester "
                            + "JOIN siswa s ON s.id_siswa = rk.id_siswa "
                            + "LEFT JOIN riwayat_kelas tujuan ON tujuan.id_siswa = rk.id_siswa AND tujuan.id_semester = ? "
                            + "WHERE asal.id_tahun = ? AND asal.nama_semester = 'Ganjil' "
                            + "AND s.status_siswa = 'Aktif' AND tujuan.id_riwayat IS NULL";
                    try (PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setString(1, idSemester);
                        ps.setString(2, idSemester);
                        ps.setString(3, idTahun);
                        ps.executeUpdate();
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
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menyimpan semester: " + e.getMessage());
            return false;
        }
    }

    // Hapus
    public boolean hapus() {
        String sql = "DELETE FROM semester WHERE id_semester = ?";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idSemester);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menghapus semester: " + e.getMessage());
            return false;
        }
    }

    // Untuk menampilkan semua
    public List<modelSemester> tampilSemua() {
        List<modelSemester> daftar = new ArrayList<>();
        String sql = "SELECT id_semester, id_tahun, nama_semester, tanggal_mulai, "
                + "tanggal_selesai, status FROM semester "
                + "ORDER BY id_tahun, FIELD(nama_semester, 'Ganjil', 'Genap')";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                modelSemester semester = new modelSemester(
                        rs.getString("id_semester"),
                        rs.getString("id_tahun"),
                        rs.getString("nama_semester"),
                        rs.getString("tanggal_mulai"),
                        rs.getString("tanggal_selesai"),
                        rs.getString("status"));
                daftar.add(semester);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menampilkan semester: " + e.getMessage());
        }

        return daftar;
    }
    
    // Untuk mengambil semester aktif
    public modelSemester ambilSemesterAktif() {
        modelSemester semester = null;
        String sql = "SELECT id_semester, id_tahun, nama_semester, tanggal_mulai, "
                + "tanggal_selesai, status FROM semester WHERE status = 'Aktif' "
                + "AND id_tahun IN (SELECT id_tahun FROM tahun_pelajaran WHERE status = 'Aktif') LIMIT 1";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                semester = new modelSemester(
                        rs.getString("id_semester"),
                        rs.getString("id_tahun"),
                        rs.getString("nama_semester"),
                        rs.getString("tanggal_mulai"),
                        rs.getString("tanggal_selesai"),
                        rs.getString("status"));
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal mengambil semester aktif: " + e.getMessage());
        }

        return semester;
    }
}
