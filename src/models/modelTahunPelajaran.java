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
public class modelTahunPelajaran {

    private static final Logger LOGGER = Logger.getLogger(modelTahunPelajaran.class.getName());

    private String idTahun, namaTahun, aktif;
    private boolean draft;
    private boolean bisaBatalkanAktivasi;

    public modelTahunPelajaran() {
    }

    public modelTahunPelajaran(String idTahun, String namaTahun, String aktif) {
        this.idTahun = idTahun;
        this.namaTahun = namaTahun;
        this.aktif = aktif;
    }

    public String getIdTahun() {
        return idTahun;
    }

    public void setIdTahun() {
        this.idTahun = UUID.randomUUID().toString();
    }

    public String getNamaTahun() {
        return namaTahun;
    }

    public void setNamaTahun(String namaTahun) {
        this.namaTahun = namaTahun;
    }

    public String getAktif() {
        return aktif;
    }

    public void setAktif(String aktif) {
        this.aktif = aktif;
    }

    public boolean isDraft() {
        return draft;
    }

    public void setDraft(boolean draft) {
        this.draft = draft;
    }

    public String getStatusTampilan() {
        if (draft) {
            return "Draft";
        } else if ("Aktif".equals(aktif)) {
            return "Aktif";
        } else {
            return "Arsip";
        }
    }

    public boolean isBisaBatalkanAktivasi() {
        return bisaBatalkanAktivasi;
    }

    public void setBisaBatalkanAktivasi(boolean bisaBatalkanAktivasi) {
        this.bisaBatalkanAktivasi = bisaBatalkanAktivasi;
    }

    public boolean simpanDenganSemester(boolean baru, String mulaiGanjil, String selesaiGanjil,
            String mulaiGenap, String selesaiGenap) {
        java.time.LocalDate ganjilMulai;
        java.time.LocalDate ganjilSelesai;
        java.time.LocalDate genapMulai;
        java.time.LocalDate genapSelesai;
        try {
            ambilTahunAwal(namaTahun);
            ganjilMulai = java.time.LocalDate.parse(mulaiGanjil);
            ganjilSelesai = java.time.LocalDate.parse(selesaiGanjil);
            genapMulai = java.time.LocalDate.parse(mulaiGenap);
            genapSelesai = java.time.LocalDate.parse(selesaiGenap);
        } catch (Exception e) {
            views.dialog.info.ModalWarning.showWarning(null, "Validasi",
                    "Tahun pelajaran harus berformat 2027/2028 dan seluruh tanggal semester harus diisi dengan benar.");
            return false;
        }
        if (ganjilMulai.isAfter(ganjilSelesai) || genapMulai.isAfter(genapSelesai)) {
            views.dialog.info.ModalWarning.showWarning(null, "Validasi",
                    "Tanggal selesai tidak boleh sebelum tanggal mulai.");
            return false;
        }
        if (!ganjilSelesai.isBefore(genapMulai)) {
            views.dialog.info.ModalWarning.showWarning(null, "Validasi",
                    "Tanggal Semester Ganjil harus berakhir sebelum Semester Genap dimulai.");
            return false;
        }
        if (!baru && (idTahun == null || idTahun.isEmpty())) {
            views.dialog.info.ModalWarning.showWarning(null, "Validasi",
                    "Tahun pelajaran yang dipilih tidak valid. Muat ulang daftar tahun pelajaran.");
            return false;
        }
        if (baru) {
            idTahun = UUID.randomUUID().toString();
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
                        rs.getString(1);
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT id_semester FROM semester ORDER BY id_semester FOR UPDATE");
                        ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        rs.getString(1);
                    }
                }
                String statusTahun = "Tidak Aktif";
                if (!baru) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "SELECT status FROM tahun_pelajaran WHERE id_tahun = ? FOR UPDATE")) {
                        ps.setString(1, idTahun);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (!rs.next()) {
                                throw new SQLException("Tahun pelajaran tidak ditemukan");
                            }
                            statusTahun = rs.getString("status");
                        }
                    }
                    boolean draftTahun = isDraftDalamTransaksi(conn);
                    if (!"Aktif".equals(statusTahun) && !draftTahun) {
                        throw new SQLException("Tahun arsip hanya dapat dilihat");
                    }
                    if ("Aktif".equals(statusTahun) && draftTahun) {
                        // CREATE DEFINER=`root`@`localhost` TRIGGER `check_single_active_tahun_before_update` BEFORE UPDATE ON `tahun_pelajaran` FOR EACH ROW BEGIN
                        //     IF NEW.status = 'Aktif' AND OLD.status != 'Aktif' THEN
                        //         IF (SELECT COUNT(*) FROM tahun_pelajaran WHERE status = 'Aktif' AND id_tahun != NEW.id_tahun) > 0 THEN
                        //             SIGNAL SQLSTATE '45000'
                        //             SET MESSAGE_TEXT = 'Hanya boleh ada 1 tahun pelajaran aktif. Nonaktifkan tahun lain terlebih dahulu.';
                        //         END IF;
                        //     END IF;
                        // END
                        try (PreparedStatement ps = conn.prepareStatement(
                                "UPDATE tahun_pelajaran SET status = 'Tidak Aktif' WHERE id_tahun = ?")) {
                            ps.setString(1, idTahun);
                            if (ps.executeUpdate() != 1) {
                                throw new SQLException("Tahun kosong gagal dikembalikan ke Draft");
                            }
                        }
                        statusTahun = "Tidak Aktif";
                    } else if ("Aktif".equals(statusTahun)) {
                        String namaLama;
                        try (PreparedStatement ps = conn.prepareStatement(
                                "SELECT nama_tahun FROM tahun_pelajaran WHERE id_tahun = ?")) {
                            ps.setString(1, idTahun);
                            try (ResultSet rs = ps.executeQuery()) {
                                if (!rs.next()) {
                                    throw new SQLException("Tahun pelajaran tidak ditemukan");
                                }
                                namaLama = rs.getString("nama_tahun");
                            }
                        }
                        if (!namaLama.equals(namaTahun)) {
                            throw new SQLException("Tahun aktif tidak dapat mengganti nama");
                        }
                    }
                } else {
                    // CREATE DEFINER=`root`@`localhost` TRIGGER `check_single_active_tahun_before_insert` BEFORE INSERT ON `tahun_pelajaran` FOR EACH ROW BEGIN
                    //     IF NEW.status = 'Aktif' THEN
                    //         IF (SELECT COUNT(*) FROM tahun_pelajaran WHERE status = 'Aktif') > 0 THEN
                    //             SIGNAL SQLSTATE '45000'
                    //             SET MESSAGE_TEXT = 'Hanya boleh ada 1 tahun pelajaran aktif. Nonaktifkan tahun lain terlebih dahulu.';
                    //         END IF;
                    //     END IF;
                    // END
                    try (PreparedStatement ps = conn.prepareStatement(
                            "INSERT INTO tahun_pelajaran (id_tahun, nama_tahun, status) VALUES (?, ?, 'Tidak Aktif')")) {
                        ps.setString(1, idTahun);
                        ps.setString(2, namaTahun);
                        if (ps.executeUpdate() != 1) {
                            throw new SQLException("Tahun pelajaran gagal disimpan");
                        }
                    }
                }
                cekTanggalTidakBentrok(conn, mulaiGanjil, selesaiGanjil);
                cekTanggalTidakBentrok(conn, mulaiGenap, selesaiGenap);
                if ("Aktif".equals(statusTahun)) {
                    cekAbsensiMasihDalamPeriode(conn, "Ganjil", mulaiGanjil, selesaiGanjil);
                    cekAbsensiMasihDalamPeriode(conn, "Genap", mulaiGenap, selesaiGenap);
                }
                if (!baru && "Tidak Aktif".equals(statusTahun)) {
                    // CREATE DEFINER=`root`@`localhost` TRIGGER `check_single_active_tahun_before_update` BEFORE UPDATE ON `tahun_pelajaran` FOR EACH ROW BEGIN
                    //     IF NEW.status = 'Aktif' AND OLD.status != 'Aktif' THEN
                    //         IF (SELECT COUNT(*) FROM tahun_pelajaran WHERE status = 'Aktif' AND id_tahun != NEW.id_tahun) > 0 THEN
                    //             SIGNAL SQLSTATE '45000'
                    //             SET MESSAGE_TEXT = 'Hanya boleh ada 1 tahun pelajaran aktif. Nonaktifkan tahun lain terlebih dahulu.';
                    //         END IF;
                    //     END IF;
                    // END
                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE tahun_pelajaran SET nama_tahun = ? WHERE id_tahun = ?")) {
                        ps.setString(1, namaTahun);
                        ps.setString(2, idTahun);
                        if (ps.executeUpdate() != 1) {
                            throw new SQLException("Tahun pelajaran gagal diperbarui");
                        }
                    }
                }
                simpanSemester(conn, "Ganjil", mulaiGanjil, selesaiGanjil);
                simpanSemester(conn, "Genap", mulaiGenap, selesaiGenap);
                conn.commit();
                transaksiSelesai = true;
                return true;
            } finally {
                if (!transaksiSelesai) {
                    conn.rollback();
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "gagal menyimpan tahun pelajaran dan semester", e);
            String pesan = "Tahun pelajaran dan semester gagal disimpan. Periksa nama dan tanggal.";
            if (e.getMessage() != null && e.getMessage().contains("Duplicate entry")) {
                pesan = "Nama tahun pelajaran tersebut sudah digunakan.";
            } else if (e.getMessage() != null && e.getMessage().contains("Tahun pelajaran tidak ditemukan")) {
                pesan = "Tahun pelajaran tidak ditemukan. Muat ulang daftar tahun pelajaran.";
            } else if (e.getMessage() != null && e.getMessage().contains("tanggal bertumpang tindih")) {
                pesan = "Periode semester bertumpang tindih dengan semester pada tahun pelajaran lain.";
            } else if (e.getMessage() != null && e.getMessage().contains("absensi berada di luar periode")) {
                pesan = "Tanggal tidak dapat diubah karena ada absensi di luar rentang semester yang baru.";
            } else if (e.getMessage() != null && e.getMessage().contains("arsip hanya dapat dilihat")) {
                pesan = "Tahun pelajaran Arsip hanya dapat dilihat.";
            } else if (e.getMessage() != null && e.getMessage().contains("aktif tidak dapat mengganti nama")) {
                pesan = "Nama tahun pelajaran aktif tidak dapat diubah.";
            }
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", pesan);
            return false;
        }
    }

    private boolean isDraftDalamTransaksi(Connection conn) throws SQLException {
        String sql = "SELECT ((t.status = 'Tidak Aktif' "
                + "OR NOT EXISTS (SELECT 1 FROM semester s WHERE s.id_tahun = t.id_tahun)) "
                + "AND NOT EXISTS (SELECT 1 FROM periode_ppdb p WHERE p.id_tahun = t.id_tahun) "
                + "AND NOT EXISTS (SELECT 1 FROM riwayat_kelas r JOIN semester s ON s.id_semester = r.id_semester WHERE s.id_tahun = t.id_tahun) "
                + "AND NOT EXISTS (SELECT 1 FROM semester s WHERE s.id_tahun = t.id_tahun AND s.status = 'Aktif') "
                + "AND NOT EXISTS (SELECT 1 FROM log_aktivasi_tahun_pelajaran l "
                + "WHERE (l.id_tahun_baru = t.id_tahun OR l.id_tahun_sebelumnya = t.id_tahun) "
                + "AND l.dibatalkan_pada IS NULL)) AS is_draft "
                + "FROM tahun_pelajaran t WHERE t.id_tahun = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idTahun);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Tahun pelajaran tidak ditemukan");
                }
                return rs.getBoolean("is_draft");
            }
        }
    }

    private void cekTanggalTidakBentrok(Connection conn, String mulai, String selesai) throws SQLException {
        String sql = "SELECT id_semester FROM semester WHERE id_tahun <> ? "
                + "AND tanggal_mulai <= ? AND tanggal_selesai >= ? LIMIT 1 FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idTahun);
            ps.setString(2, selesai);
            ps.setString(3, mulai);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    throw new SQLException("Periode semester memiliki tanggal bertumpang tindih");
                }
            }
        }
    }

    private void cekAbsensiMasihDalamPeriode(Connection conn, String namaSemester,
            String mulai, String selesai) throws SQLException {
        String sql = "SELECT COUNT(*) FROM absensi a "
                + "JOIN riwayat_kelas r ON r.id_riwayat = a.id_riwayat "
                + "JOIN semester s ON s.id_semester = r.id_semester "
                + "WHERE s.id_tahun = ? AND s.nama_semester = ? "
                + "AND (a.tanggal < ? OR a.tanggal > ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idTahun);
            ps.setString(2, namaSemester);
            ps.setString(3, mulai);
            ps.setString(4, selesai);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                if (rs.getInt(1) > 0) {
                    throw new SQLException("Terdapat absensi berada di luar periode semester");
                }
            }
        }
    }

    private void simpanSemester(Connection conn, String namaSemester,
            String tanggalMulai, String tanggalSelesai) throws SQLException {
        String idSemester = null;
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT id_semester FROM semester WHERE id_tahun = ? AND nama_semester = ? FOR UPDATE")) {
            ps.setString(1, idTahun);
            ps.setString(2, namaSemester);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    idSemester = rs.getString("id_semester");
                }
            }
        }
        if (idSemester == null) {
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
                    + "VALUES (?, ?, ?, ?, ?, 'Tidak Aktif')")) {
                ps.setString(1, UUID.randomUUID().toString());
                ps.setString(2, idTahun);
                ps.setString(3, namaSemester);
                ps.setString(4, tanggalMulai);
                ps.setString(5, tanggalSelesai);
                if (ps.executeUpdate() != 1) {
                    throw new SQLException("Semester gagal disimpan");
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
                    "UPDATE semester SET tanggal_mulai = ?, tanggal_selesai = ? WHERE id_semester = ?")) {
                ps.setString(1, tanggalMulai);
                ps.setString(2, tanggalSelesai);
                ps.setString(3, idSemester);
                if (ps.executeUpdate() != 1) {
                    throw new SQLException("Semester gagal diperbarui");
                }
            }
        }
    }

    private int ambilTahunAwal(String nama) throws SQLException {
        if (nama == null || !nama.matches("[0-9]{4}/[0-9]{4}")) {
            throw new SQLException("Format tahun pelajaran harus seperti 2026/2027");
        }
        int awal = Integer.parseInt(nama.substring(0, 4));
        int akhir = Integer.parseInt(nama.substring(5));
        if (akhir != awal + 1) {
            throw new SQLException("Tahun akhir harus satu tahun setelah tahun awal");
        }
        return awal;
    }

    public boolean aktifkanDenganLog() {
        if (idTahun == null || idTahun.trim().isEmpty()) {
            views.dialog.info.ModalWarning.showWarning(null, "Validasi",
                    "Pilih tahun pelajaran yang akan diaktifkan.");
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
                        rs.getString(1);
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT id_semester FROM semester ORDER BY id_semester FOR UPDATE");
                        ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        rs.getString(1);
                    }
                }
                if (!isDraftDalamTransaksi(conn)) {
                    throw new SQLException("Tahun hanya dapat diaktifkan dari status Draft");
                }

                String idSemesterGanjil = null;
                String idSemesterGenap = null;
                String mulaiGanjil = null;
                String selesaiGanjil = null;
                String mulaiGenap = null;
                String selesaiGenap = null;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT id_semester,nama_semester,tanggal_mulai,tanggal_selesai "
                        + "FROM semester WHERE id_tahun = ? ORDER BY FIELD(nama_semester,'Ganjil','Genap') FOR UPDATE")) {
                    ps.setString(1, idTahun);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            if ("Ganjil".equals(rs.getString("nama_semester"))) {
                                idSemesterGanjil = rs.getString("id_semester");
                                mulaiGanjil = rs.getString("tanggal_mulai");
                                selesaiGanjil = rs.getString("tanggal_selesai");
                            } else if ("Genap".equals(rs.getString("nama_semester"))) {
                                idSemesterGenap = rs.getString("id_semester");
                                mulaiGenap = rs.getString("tanggal_mulai");
                                selesaiGenap = rs.getString("tanggal_selesai");
                            }
                        }
                    }
                }
                if (idSemesterGanjil == null || idSemesterGenap == null) {
                    throw new SQLException("Tahun harus memiliki semester Ganjil dan Genap");
                }
                java.time.LocalDate tanggalMulaiGanjil = java.time.LocalDate.parse(mulaiGanjil);
                java.time.LocalDate tanggalSelesaiGanjil = java.time.LocalDate.parse(selesaiGanjil);
                java.time.LocalDate tanggalMulaiGenap = java.time.LocalDate.parse(mulaiGenap);
                java.time.LocalDate tanggalSelesaiGenap = java.time.LocalDate.parse(selesaiGenap);
                if (tanggalMulaiGanjil.isAfter(tanggalSelesaiGanjil)
                        || tanggalMulaiGenap.isAfter(tanggalSelesaiGenap)
                        || !tanggalSelesaiGanjil.isBefore(tanggalMulaiGenap)) {
                    throw new SQLException("Rentang Semester Ganjil dan Genap tidak valid");
                }
                cekTanggalTidakBentrok(conn, mulaiGanjil, selesaiGanjil);
                cekTanggalTidakBentrok(conn, mulaiGenap, selesaiGenap);

                String idTahunSebelumnya = null;
                String idSemesterSebelumnya = null;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT id_tahun FROM tahun_pelajaran WHERE status = 'Aktif' FOR UPDATE");
                        ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        idTahunSebelumnya = rs.getString("id_tahun");
                        if (rs.next()) {
                            throw new SQLException("Terdapat lebih dari satu tahun pelajaran aktif");
                        }
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT id_semester,id_tahun FROM semester WHERE status = 'Aktif' FOR UPDATE");
                        ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        idSemesterSebelumnya = rs.getString("id_semester");
                        String idTahunSemesterAktif = rs.getString("id_tahun");
                        if (rs.next()) {
                            throw new SQLException("Terdapat lebih dari satu semester aktif");
                        }
                        if (idTahunSebelumnya == null || !idTahunSebelumnya.equals(idTahunSemesterAktif)) {
                            throw new SQLException("Tahun dan semester aktif tidak cocok");
                        }
                    } else if (idTahunSebelumnya != null) {
                        throw new SQLException("Tahun aktif tidak memiliki semester aktif");
                    }
                }

                int jumlahRiwayatAwal = jumlahRiwayat(conn, idTahun);
                int jumlahAbsensiAwal = jumlahAbsensi(conn, idTahun);
                // CREATE DEFINER=`root`@`localhost` TRIGGER `check_single_active_semester_before_update` BEFORE UPDATE ON `semester` FOR EACH ROW BEGIN
                //     IF NEW.status = 'Aktif' AND OLD.status != 'Aktif' THEN
                //         IF (SELECT COUNT(*) FROM semester WHERE status = 'Aktif' AND id_semester != NEW.id_semester) > 0 THEN
                //             SIGNAL SQLSTATE '45000'
                //             SET MESSAGE_TEXT = 'Hanya boleh ada 1 semester aktif. Nonaktifkan semester lain terlebih dahulu.';
                //         END IF;
                //     END IF;
                // END
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE semester SET status = 'Tidak Aktif' WHERE status = 'Aktif'")) {
                    ps.executeUpdate();
                }
                // CREATE DEFINER=`root`@`localhost` TRIGGER `check_single_active_tahun_before_update` BEFORE UPDATE ON `tahun_pelajaran` FOR EACH ROW BEGIN
                //     IF NEW.status = 'Aktif' AND OLD.status != 'Aktif' THEN
                //         IF (SELECT COUNT(*) FROM tahun_pelajaran WHERE status = 'Aktif' AND id_tahun != NEW.id_tahun) > 0 THEN
                //             SIGNAL SQLSTATE '45000'
                //             SET MESSAGE_TEXT = 'Hanya boleh ada 1 tahun pelajaran aktif. Nonaktifkan tahun lain terlebih dahulu.';
                //         END IF;
                //     END IF;
                // END
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE tahun_pelajaran SET status = 'Tidak Aktif' WHERE status = 'Aktif'")) {
                    ps.executeUpdate();
                }
                // CREATE DEFINER=`root`@`localhost` TRIGGER `check_single_active_tahun_before_update` BEFORE UPDATE ON `tahun_pelajaran` FOR EACH ROW BEGIN
                //     IF NEW.status = 'Aktif' AND OLD.status != 'Aktif' THEN
                //         IF (SELECT COUNT(*) FROM tahun_pelajaran WHERE status = 'Aktif' AND id_tahun != NEW.id_tahun) > 0 THEN
                //             SIGNAL SQLSTATE '45000'
                //             SET MESSAGE_TEXT = 'Hanya boleh ada 1 tahun pelajaran aktif. Nonaktifkan tahun lain terlebih dahulu.';
                //         END IF;
                //     END IF;
                // END
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE tahun_pelajaran SET status = 'Aktif' WHERE id_tahun = ?")) {
                    ps.setString(1, idTahun);
                    if (ps.executeUpdate() != 1) {
                        throw new SQLException("Tahun pelajaran gagal diaktifkan");
                    }
                }
                // CREATE DEFINER=`root`@`localhost` TRIGGER `check_single_active_semester_before_update` BEFORE UPDATE ON `semester` FOR EACH ROW BEGIN
                //     IF NEW.status = 'Aktif' AND OLD.status != 'Aktif' THEN
                //         IF (SELECT COUNT(*) FROM semester WHERE status = 'Aktif' AND id_semester != NEW.id_semester) > 0 THEN
                //             SIGNAL SQLSTATE '45000'
                //             SET MESSAGE_TEXT = 'Hanya boleh ada 1 semester aktif. Nonaktifkan semester lain terlebih dahulu.';
                //         END IF;
                //     END IF;
                // END
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE semester SET status = 'Aktif' WHERE id_semester = ?")) {
                    ps.setString(1, idSemesterGanjil);
                    if (ps.executeUpdate() != 1) {
                        throw new SQLException("Semester Ganjil gagal diaktifkan");
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO log_aktivasi_tahun_pelajaran "
                        + "(id_aktivasi,id_tahun_baru,id_semester_baru,id_tahun_sebelumnya,id_semester_sebelumnya,"
                        + "id_pengguna_aktifkan,jumlah_riwayat_awal,jumlah_absensi_awal) "
                        + "VALUES (?,?,?,?,?,?,?,?)")) {
                    ps.setString(1, UUID.randomUUID().toString());
                    ps.setString(2, idTahun);
                    ps.setString(3, idSemesterGanjil);
                    ps.setString(4, idTahunSebelumnya);
                    ps.setString(5, idSemesterSebelumnya);
                    ps.setString(6, idPenggunaValid(conn));
                    ps.setInt(7, jumlahRiwayatAwal);
                    ps.setInt(8, jumlahAbsensiAwal);
                    if (ps.executeUpdate() != 1) {
                        throw new SQLException("Log aktivasi gagal disimpan");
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
            LOGGER.log(Level.SEVERE, "gagal mengaktifkan tahun pelajaran", e);
            String pesan = "Tahun pelajaran gagal diaktifkan. Periksa semester dan status tahun.";
            if (e.getMessage() != null && e.getMessage().contains("Tahun harus memiliki")) {
                pesan = "Tambahkan Semester Ganjil dan Genap terlebih dahulu.";
            } else if (e.getMessage() != null && e.getMessage().contains("tanggal bertumpang tindih")) {
                pesan = "Tanggal semester tahun ini bertumpang tindih dengan periode lain.";
            } else if (e.getMessage() != null && e.getMessage().contains("Pengguna yang sedang masuk")) {
                pesan = "Sesi pengguna tidak valid. Masuk kembali sebelum mengaktifkan tahun pelajaran.";
            }
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", pesan);
            return false;
        }
    }

    private int jumlahRiwayat(Connection conn, String idTahun) throws SQLException {
        String sql = "SELECT COUNT(*) FROM riwayat_kelas r JOIN semester s ON s.id_semester = r.id_semester "
                + "WHERE s.id_tahun = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idTahun);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private int jumlahAbsensi(Connection conn, String idTahun) throws SQLException {
        String sql = "SELECT COUNT(*) FROM absensi a "
                + "JOIN riwayat_kelas r ON r.id_riwayat = a.id_riwayat "
                + "JOIN semester s ON s.id_semester = r.id_semester WHERE s.id_tahun = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idTahun);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private String idPenggunaValid(Connection conn) throws SQLException {
        String idPengguna = models.session.idPengguna;
        if (idPengguna == null || idPengguna.trim().isEmpty()) {
            throw new SQLException("Pengguna yang sedang masuk tidak valid");
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT id_pengguna FROM pengguna WHERE id_pengguna = ?")) {
            ps.setString(1, idPengguna);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return idPengguna;
                }
            }
        }
        throw new SQLException("Pengguna yang sedang masuk tidak ditemukan");
    }

    public boolean dapatBatalkanAktivasi() {
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("database connection unavailable");
            }
            return dapatBatalkanDalamTransaksi(conn, idTahun, false);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "gagal memeriksa pembatalan aktivasi tahun pelajaran", e);
            return false;
        }
    }

    private boolean dapatBatalkanDalamTransaksi(Connection conn, String idTahunCek,
            boolean kunciLog) throws SQLException {
        String statusTahun = null;
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT status FROM tahun_pelajaran WHERE id_tahun = ?")) {
            ps.setString(1, idTahunCek);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    statusTahun = rs.getString("status");
                }
            }
        }
        if (!"Aktif".equals(statusTahun)) {
            return false;
        }
        String sql = "SELECT jumlah_riwayat_awal,jumlah_absensi_awal "
                + "FROM log_aktivasi_tahun_pelajaran WHERE id_tahun_baru = ? "
                + "AND dibatalkan_pada IS NULL ORDER BY diaktifkan_pada DESC,id_aktivasi DESC LIMIT 1";
        if (kunciLog) {
            sql += " FOR UPDATE";
        }
        int jumlahRiwayatAwal;
        int jumlahAbsensiAwal;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idTahunCek);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return false;
                }
                jumlahRiwayatAwal = rs.getInt("jumlah_riwayat_awal");
                jumlahAbsensiAwal = rs.getInt("jumlah_absensi_awal");
            }
        }
        return jumlahRiwayat(conn, idTahunCek) == jumlahRiwayatAwal
                && jumlahAbsensi(conn, idTahunCek) == jumlahAbsensiAwal;
    }

    public boolean batalkanAktivasi() {
        if (idTahun == null || idTahun.trim().isEmpty()) {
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
                        rs.getString(1);
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT id_semester FROM semester ORDER BY id_semester FOR UPDATE");
                        ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        rs.getString(1);
                    }
                }
                if (!dapatBatalkanDalamTransaksi(conn, idTahun, true)) {
                    throw new SQLException("Absensi atau kenaikan kelas sudah diproses setelah aktivasi");
                }
                String idTahunSebelumnya;
                String idSemesterSebelumnya;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT id_tahun_sebelumnya,id_semester_sebelumnya "
                        + "FROM log_aktivasi_tahun_pelajaran WHERE id_tahun_baru = ? "
                        + "AND dibatalkan_pada IS NULL ORDER BY diaktifkan_pada DESC,id_aktivasi DESC LIMIT 1 FOR UPDATE")) {
                    ps.setString(1, idTahun);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Log aktivasi tahun tidak ditemukan");
                        }
                        idTahunSebelumnya = rs.getString("id_tahun_sebelumnya");
                        idSemesterSebelumnya = rs.getString("id_semester_sebelumnya");
                    }
                }
                if (idTahunSebelumnya != null && idSemesterSebelumnya == null) {
                    throw new SQLException("Tahun sebelumnya tidak memiliki semester aktif yang tercatat");
                }
                // CREATE DEFINER=`root`@`localhost` TRIGGER `check_single_active_semester_before_update` BEFORE UPDATE ON `semester` FOR EACH ROW BEGIN
                //     IF NEW.status = 'Aktif' AND OLD.status != 'Aktif' THEN
                //         IF (SELECT COUNT(*) FROM semester WHERE status = 'Aktif' AND id_semester != NEW.id_semester) > 0 THEN
                //             SIGNAL SQLSTATE '45000'
                //             SET MESSAGE_TEXT = 'Hanya boleh ada 1 semester aktif. Nonaktifkan semester lain terlebih dahulu.';
                //         END IF;
                //     END IF;
                // END
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE semester SET status = 'Tidak Aktif' WHERE id_tahun = ? AND status = 'Aktif'")) {
                    ps.setString(1, idTahun);
                    ps.executeUpdate();
                }
                // CREATE DEFINER=`root`@`localhost` TRIGGER `check_single_active_tahun_before_update` BEFORE UPDATE ON `tahun_pelajaran` FOR EACH ROW BEGIN
                //     IF NEW.status = 'Aktif' AND OLD.status != 'Aktif' THEN
                //         IF (SELECT COUNT(*) FROM tahun_pelajaran WHERE status = 'Aktif' AND id_tahun != NEW.id_tahun) > 0 THEN
                //             SIGNAL SQLSTATE '45000'
                //             SET MESSAGE_TEXT = 'Hanya boleh ada 1 tahun pelajaran aktif. Nonaktifkan tahun lain terlebih dahulu.';
                //         END IF;
                //     END IF;
                // END
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE tahun_pelajaran SET status = 'Tidak Aktif' WHERE id_tahun = ? AND status = 'Aktif'")) {
                    ps.setString(1, idTahun);
                    if (ps.executeUpdate() != 1) {
                        throw new SQLException("Tahun aktif tidak dapat dikembalikan ke Draft");
                    }
                }
                if (idTahunSebelumnya != null) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "SELECT id_tahun FROM tahun_pelajaran WHERE id_tahun = ? FOR UPDATE")) {
                        ps.setString(1, idTahunSebelumnya);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (!rs.next()) {
                                throw new SQLException("Tahun pelajaran sebelumnya tidak ditemukan");
                            }
                        }
                    }
                    try (PreparedStatement ps = conn.prepareStatement(
                            "SELECT id_semester FROM semester WHERE id_semester = ? AND id_tahun = ? FOR UPDATE")) {
                        ps.setString(1, idSemesterSebelumnya);
                        ps.setString(2, idTahunSebelumnya);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (!rs.next()) {
                                throw new SQLException("Semester sebelumnya tidak ditemukan");
                            }
                        }
                    }
                    // CREATE DEFINER=`root`@`localhost` TRIGGER `check_single_active_tahun_before_update` BEFORE UPDATE ON `tahun_pelajaran` FOR EACH ROW BEGIN
                    //     IF NEW.status = 'Aktif' AND OLD.status != 'Aktif' THEN
                    //         IF (SELECT COUNT(*) FROM tahun_pelajaran WHERE status = 'Aktif' AND id_tahun != NEW.id_tahun) > 0 THEN
                    //             SIGNAL SQLSTATE '45000'
                    //             SET MESSAGE_TEXT = 'Hanya boleh ada 1 tahun pelajaran aktif. Nonaktifkan tahun lain terlebih dahulu.';
                    //         END IF;
                    //     END IF;
                    // END
                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE tahun_pelajaran SET status = 'Aktif' WHERE id_tahun = ?")) {
                        ps.setString(1, idTahunSebelumnya);
                        if (ps.executeUpdate() != 1) {
                            throw new SQLException("Tahun pelajaran sebelumnya gagal dipulihkan");
                        }
                    }
                    // CREATE DEFINER=`root`@`localhost` TRIGGER `check_single_active_semester_before_update` BEFORE UPDATE ON `semester` FOR EACH ROW BEGIN
                    //     IF NEW.status = 'Aktif' AND OLD.status != 'Aktif' THEN
                    //         IF (SELECT COUNT(*) FROM semester WHERE status = 'Aktif' AND id_semester != NEW.id_semester) > 0 THEN
                    //             SIGNAL SQLSTATE '45000'
                    //             SET MESSAGE_TEXT = 'Hanya boleh ada 1 semester aktif. Nonaktifkan semester lain terlebih dahulu.';
                    //         END IF;
                    //     END IF;
                    // END
                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE semester SET status = 'Aktif' WHERE id_semester = ?")) {
                        ps.setString(1, idSemesterSebelumnya);
                        if (ps.executeUpdate() != 1) {
                            throw new SQLException("Semester sebelumnya gagal dipulihkan");
                        }
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE log_aktivasi_tahun_pelajaran SET dibatalkan_pada = CURRENT_TIMESTAMP, "
                        + "id_pengguna_batal = ? WHERE id_tahun_baru = ? AND dibatalkan_pada IS NULL "
                        + "ORDER BY diaktifkan_pada DESC,id_aktivasi DESC LIMIT 1")) {
                    ps.setString(1, idPenggunaValid(conn));
                    ps.setString(2, idTahun);
                    if (ps.executeUpdate() != 1) {
                        throw new SQLException("Log aktivasi gagal diperbarui");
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
            LOGGER.log(Level.SEVERE, "gagal membatalkan aktivasi tahun pelajaran", e);
            String pesan = "Aktivasi tahun pelajaran gagal dibatalkan.";
            if (e.getMessage() != null && e.getMessage().contains("Absensi atau kenaikan kelas")) {
                pesan = "Aktivasi tidak dapat dibatalkan karena absensi atau kenaikan kelas sudah diproses.";
            } else if (e.getMessage() != null && e.getMessage().contains("Pengguna yang sedang masuk")) {
                pesan = "Sesi pengguna tidak valid. Masuk kembali sebelum membatalkan aktivasi.";
            }
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", pesan);
            return false;
        }
    }
    // Hapus
    public boolean hapus() {
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            conn.setAutoCommit(false);
            boolean transaksiSelesai = false;
            try {
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT id_tahun FROM tahun_pelajaran ORDER BY id_tahun FOR UPDATE");
                        ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        rs.getString(1);
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT id_semester FROM semester ORDER BY id_semester FOR UPDATE");
                        ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        rs.getString(1);
                    }
                }
                String statusTahun;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT status FROM tahun_pelajaran WHERE id_tahun = ? FOR UPDATE")) {
                    ps.setString(1, idTahun);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            views.dialog.info.ModalWarning.showWarning(null, "Validasi",
                                    "Tahun pelajaran tidak ditemukan.");
                            return false;
                        }
                        statusTahun = rs.getString("status");
                    }
                }
                if (!isDraftDalamTransaksi(conn)) {
                    views.dialog.info.ModalWarning.showWarning(null, "Validasi",
                            "Hanya tahun pelajaran berstatus Draft yang dapat dihapus.");
                    return false;
                }
                if ("Aktif".equals(statusTahun)) {
                    // CREATE DEFINER=`root`@`localhost` TRIGGER `check_single_active_tahun_before_update` BEFORE UPDATE ON `tahun_pelajaran` FOR EACH ROW BEGIN
                    //     IF NEW.status = 'Aktif' AND OLD.status != 'Aktif' THEN
                    //         IF (SELECT COUNT(*) FROM tahun_pelajaran WHERE status = 'Aktif' AND id_tahun != NEW.id_tahun) > 0 THEN
                    //             SIGNAL SQLSTATE '45000'
                    //             SET MESSAGE_TEXT = 'Hanya boleh ada 1 tahun pelajaran aktif. Nonaktifkan tahun lain terlebih dahulu.';
                    //         END IF;
                    //     END IF;
                    // END
                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE tahun_pelajaran SET status = 'Tidak Aktif' WHERE id_tahun = ?")) {
                        ps.setString(1, idTahun);
                        ps.executeUpdate();
                    }
                }
                int jumlahTerkait;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT (SELECT COUNT(*) FROM periode_ppdb WHERE id_tahun = ?) "
                        + "+ (SELECT COUNT(*) FROM semester s JOIN riwayat_kelas r ON r.id_semester = s.id_semester WHERE s.id_tahun = ?)")) {
                    ps.setString(1, idTahun);
                    ps.setString(2, idTahun);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        jumlahTerkait = rs.getInt(1);
                    }
                }
                if (jumlahTerkait > 0) {
                    views.dialog.info.ModalWarning.showWarning(null, "Validasi",
                            "Tahun pelajaran ini sudah dipakai oleh PPDB atau rombel sehingga tidak dapat dihapus.");
                    return false;
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "DELETE a FROM aturan_absensi a JOIN semester s ON s.id_semester = a.id_semester "
                        + "WHERE s.id_tahun = ?")) {
                    ps.setString(1, idTahun);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "DELETE FROM semester WHERE id_tahun = ?")) {
                    ps.setString(1, idTahun);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "DELETE FROM tahun_pelajaran WHERE id_tahun = ?")) {
                    ps.setString(1, idTahun);
                    if (ps.executeUpdate() != 1) {
                        throw new SQLException("year deletion did not affect one row");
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
            LOGGER.log(Level.SEVERE, "gagal menghapus tahun pelajaran", e);
            views.dialog.info.ModalGagal.showGagal(null, "Gagal",
                    "Tahun pelajaran gagal dihapus. Periksa relasi data yang masih digunakan.");
            return false;
        }
    }

    // Untuk menampilkan semua
    public List<modelTahunPelajaran> tampilSemua() {
        List<modelTahunPelajaran> daftar = new ArrayList<>();
        String sql = "SELECT t.id_tahun, t.nama_tahun, t.status, "
                + "((t.status = 'Tidak Aktif' OR NOT EXISTS (SELECT 1 FROM semester s WHERE s.id_tahun = t.id_tahun)) "
                + "AND NOT EXISTS (SELECT 1 FROM periode_ppdb p WHERE p.id_tahun = t.id_tahun) "
                + "AND NOT EXISTS (SELECT 1 FROM riwayat_kelas r JOIN semester s ON s.id_semester = r.id_semester WHERE s.id_tahun = t.id_tahun) "
                + "AND NOT EXISTS (SELECT 1 FROM semester s WHERE s.id_tahun = t.id_tahun AND s.status = 'Aktif') "
                + "AND NOT EXISTS (SELECT 1 FROM log_aktivasi_tahun_pelajaran l "
                + "WHERE (l.id_tahun_baru = t.id_tahun OR l.id_tahun_sebelumnya = t.id_tahun) "
                + "AND l.dibatalkan_pada IS NULL)) AS is_draft "
                + "FROM tahun_pelajaran t ORDER BY CAST(SUBSTRING_INDEX(t.nama_tahun, '/', 1) AS UNSIGNED) DESC, t.nama_tahun DESC";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        modelTahunPelajaran tahun = new modelTahunPelajaran(
                                rs.getString("id_tahun"),
                                rs.getString("nama_tahun"),
                                rs.getString("status"));
                        tahun.setDraft(rs.getBoolean("is_draft"));
                        daftar.add(tahun);
                    }
                }
                for (int i = 0; i < daftar.size(); i++) {
                    modelTahunPelajaran tahun = daftar.get(i);
                    if ("Aktif".equals(tahun.getAktif())) {
                        tahun.setBisaBatalkanAktivasi(dapatBatalkanDalamTransaksi(
                                conn, tahun.getIdTahun(), false));
                    }
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "gagal memuat tahun pelajaran", e);
            javax.swing.SwingUtilities.invokeLater(() ->
                    views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Data tahun pelajaran gagal dimuat."));
        }
        return daftar;
    }
}
