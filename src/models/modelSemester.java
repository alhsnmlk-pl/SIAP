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
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Al
 */
public class modelSemester {

    private static final Logger LOGGER = Logger.getLogger(modelSemester.class.getName());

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
        java.time.LocalDate mulai;
        java.time.LocalDate selesai;
        try {
            mulai = java.time.LocalDate.parse(tanggalMulai);
            selesai = java.time.LocalDate.parse(tanggalSelesai);
        } catch (java.time.format.DateTimeParseException e) {
            views.dialog.info.ModalWarning.showWarning(null, "Validasi", "Tanggal semester belum valid.");
            return false;
        } catch (NullPointerException e) {
            views.dialog.info.ModalWarning.showWarning(null, "Validasi", "Tanggal mulai dan selesai wajib diisi.");
            return false;
        }
        if (mulai.isAfter(selesai)) {
            views.dialog.info.ModalWarning.showWarning(null, "Validasi",
                    "Tanggal selesai tidak boleh sebelum tanggal mulai.");
            return false;
        }
        if (idTahun == null || idTahun.isEmpty()
                || (!"Ganjil".equals(namaSemester) && !"Genap".equals(namaSemester))
                || (!"Aktif".equals(status) && !"Tidak Aktif".equals(status))) {
            views.dialog.info.ModalWarning.showWarning(null, "Validasi", "Data semester belum lengkap atau tidak valid.");
            return false;
        }
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("database connection unavailable");
            }
            conn.setAutoCommit(false);
            boolean transaksiSelesai = false;
            try {
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT id_tahun FROM tahun_pelajaran ORDER BY id_tahun FOR UPDATE");
                        ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        rs.getString("id_tahun");
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT status FROM tahun_pelajaran WHERE id_tahun = ?")) {
                    ps.setString(1, idTahun);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Tahun pelajaran tidak ditemukan");
                        }
                        if ("Aktif".equals(status) && !"Aktif".equals(rs.getString("status"))) {
                            throw new SQLException("Aktifkan tahun pelajaran sebelum mengaktifkan semester");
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
                        "SELECT id_semester FROM semester WHERE id_tahun = ? "
                        + "AND (? IS NULL OR id_semester <> ?) "
                        + "AND (nama_semester = ? OR (tanggal_mulai <= ? AND tanggal_selesai >= ?)) FOR UPDATE")) {
                    ps.setString(1, idTahun);
                    ps.setString(2, idSemester);
                    ps.setString(3, idSemester);
                    ps.setString(4, namaSemester);
                    ps.setString(5, tanggalSelesai);
                    ps.setString(6, tanggalMulai);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            throw new SQLException("Nama semester sudah ada atau tanggal bertumpang tindih");
                        }
                    }
                }
                if ("Aktif".equals(status)) {
                    // CREATE DEFINER=`root`@`localhost` TRIGGER `check_single_active_semester_before_update` BEFORE UPDATE ON `semester` FOR EACH ROW BEGIN
                    //     IF NEW.status = 'Aktif' AND OLD.status != 'Aktif' THEN
                    //         IF (SELECT COUNT(*) FROM semester WHERE status = 'Aktif' AND id_semester != NEW.id_semester) > 0 THEN
                    //             SIGNAL SQLSTATE '45000'
                    //             SET MESSAGE_TEXT = 'Hanya boleh ada 1 semester aktif. Nonaktifkan semester lain terlebih dahulu.';
                    //         END IF;
                    //     END IF;
                    // END
                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE semester SET status = 'Tidak Aktif' "
                            + "WHERE (? IS NULL OR id_semester <> ?) AND status = 'Aktif'")) {
                        ps.setString(1, idSemester);
                        ps.setString(2, idSemester);
                        ps.executeUpdate();
                    }
                }
                if (baru) {
                    // CREATE DEFINER=`root`@`localhost` TRIGGER `check_single_active_semester_before_insert` BEFORE INSERT ON `semester` FOR EACH ROW BEGIN
                    //     IF NEW.status = 'Aktif' THEN
                    //         IF (SELECT COUNT(*) FROM semester WHERE status = 'Aktif') > 0 THEN
                    //             SIGNAL SQLSTATE '45000'
                    //             SET MESSAGE_TEXT = 'Hanya boleh ada 1 semester aktif. Nonaktifkan semester lain terlebih dahulu.';
                    //         END IF;
                    //     END IF;
                    // END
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
                    // CREATE DEFINER=`root`@`localhost` TRIGGER `check_single_active_semester_before_update` BEFORE UPDATE ON `semester` FOR EACH ROW BEGIN
                    //     IF NEW.status = 'Aktif' AND OLD.status != 'Aktif' THEN
                    //         IF (SELECT COUNT(*) FROM semester WHERE status = 'Aktif' AND id_semester != NEW.id_semester) > 0 THEN
                    //             SIGNAL SQLSTATE '45000'
                    //             SET MESSAGE_TEXT = 'Hanya boleh ada 1 semester aktif. Nonaktifkan semester lain terlebih dahulu.';
                    //         END IF;
                    //     END IF;
                    // END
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
                transaksiSelesai = true;
                return true;
            } finally {
                if (!transaksiSelesai) {
                    conn.rollback();
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "gagal menyimpan semester", e);
            views.dialog.info.ModalGagal.showGagal(null, "Gagal",
                    pesanGagalSimpanSemester(e));
            return false;
        }
    }

    private String pesanGagalSimpanSemester(SQLException error) {
        String detail = error.getMessage();
        if (detail == null) {
            return "Semester tidak dapat disimpan. Periksa tanggal, urutan, dan status tahun pelajaran.";
        } else if (detail.contains("Aktifkan tahun pelajaran sebelum mengaktifkan semester")) {
            return "Aktifkan tahun pelajaran ini sebelum mengaktifkan semesternya.";
        } else if (detail.contains("Nama semester sudah ada atau tanggal bertumpang tindih")) {
            return "Semester dengan nama tersebut sudah ada atau tanggalnya bertumpang tindih.";
        } else if (detail.contains("Tahun pelajaran tidak ditemukan")) {
            return "Tahun pelajaran yang dipilih sudah tidak tersedia. Muat ulang daftar tahun pelajaran.";
        } else {
            return "Semester tidak dapat disimpan. Periksa tanggal, urutan, dan status tahun pelajaran.";
        }
    }

    // Hapus
    public boolean hapus() {
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("database connection unavailable");
            }
            conn.setAutoCommit(false);
            boolean selesai = false;
            try {
                boolean semesterAda = false;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT id_semester FROM semester WHERE id_semester = ? FOR UPDATE")) {
                    ps.setString(1, idSemester);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            semesterAda = true;
                        }
                    }
                }
                if (!semesterAda) {
                    views.dialog.info.ModalWarning.showWarning(null, "Validasi", "Semester tidak ditemukan.");
                    return false;
                }
                int jumlahTerkait;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT (SELECT COUNT(*) FROM riwayat_kelas WHERE id_semester = ?) "
                        + "+ (SELECT COUNT(*) FROM aturan_absensi WHERE id_semester = ?)")) {
                    ps.setString(1, idSemester);
                    ps.setString(2, idSemester);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        jumlahTerkait = rs.getInt(1);
                    }
                }
                if (jumlahTerkait > 0) {
                    views.dialog.info.ModalWarning.showWarning(null, "Validasi",
                            "Semester sudah memiliki riwayat siswa atau pengaturan absensi, sehingga tidak dapat dihapus.");
                    return false;
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "DELETE FROM semester WHERE id_semester = ?")) {
                    ps.setString(1, idSemester);
                    if (ps.executeUpdate() != 1) {
                        throw new SQLException("semester deletion did not affect one row");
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
            LOGGER.log(Level.SEVERE, "gagal menghapus semester", e);
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Semester gagal dihapus. Coba lagi.");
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
            LOGGER.log(Level.SEVERE, "gagal memuat daftar semester", e);
            javax.swing.SwingUtilities.invokeLater(() ->
                    views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Data semester gagal dimuat."));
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
            LOGGER.log(Level.SEVERE, "gagal mengambil semester aktif", e);
            javax.swing.SwingUtilities.invokeLater(() ->
                    views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Semester aktif gagal dimuat."));
        }

        return semester;
    }
}
