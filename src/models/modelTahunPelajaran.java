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
public class modelTahunPelajaran {

    private String idTahun, namaTahun, aktif;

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

    public boolean tambah() {
        idTahun = UUID.randomUUID().toString();
        return simpanTahun(true);
    }

    public boolean ubah() {
        return simpanTahun(false);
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

    private boolean aktifkanTahun() {
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                return false;
            }
            // CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_aktifkan_tahun_pelajaran`(IN p_id_tahun VARCHAR(36), IN p_nama_tahun VARCHAR(20))
            // proc: BEGIN
            // DECLARE v_jumlah INT DEFAULT 0;
            // DECLARE v_id_lama VARCHAR(36) DEFAULT NULL;
            // DECLARE v_nama_lama VARCHAR(20) DEFAULT NULL;
            // DECLARE v_nama_tujuan VARCHAR(20) DEFAULT NULL;
            // DECLARE v_sem_lama VARCHAR(36) DEFAULT NULL;
            // DECLARE v_sem_baru VARCHAR(36) DEFAULT NULL;
            // DECLARE v_akhir DATE DEFAULT NULL;
            // DECLARE v_mulai DATE DEFAULT NULL;
            // DECLARE EXIT HANDLER FOR SQLEXCEPTION
            // BEGIN
            // ROLLBACK;
            // RESIGNAL;
            // END;
            // START TRANSACTION;
            // SELECT COUNT(*) INTO v_jumlah FROM tahun_pelajaran FOR UPDATE;
            // SELECT COUNT(*), MAX(nama_tahun) INTO v_jumlah, v_nama_tujuan
            // FROM tahun_pelajaran WHERE id_tahun = p_id_tahun;
            // IF v_jumlah <> 1 OR v_nama_tujuan <> p_nama_tahun THEN
            // SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Simpan nama tahun terlebih dahulu sebelum mengaktifkan';
            // END IF;
            // SELECT COUNT(*), MAX(id_tahun), MAX(nama_tahun) INTO v_jumlah, v_id_lama, v_nama_lama
            // FROM tahun_pelajaran WHERE status = 'Aktif';
            // IF v_jumlah > 1 THEN
            // SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Terdapat lebih dari satu tahun aktif';
            // END IF;
            // IF v_id_lama = p_id_tahun THEN
            // COMMIT;
            // LEAVE proc;
            // END IF;
            // IF v_nama_tujuan NOT REGEXP '^[0-9]{4}/[0-9]{4}$'
            // OR CAST(RIGHT(v_nama_tujuan, 4) AS UNSIGNED) <> CAST(LEFT(v_nama_tujuan, 4) AS UNSIGNED) + 1 THEN
            // SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Format tahun tujuan tidak valid';
            // END IF;
            // IF v_id_lama IS NOT NULL THEN
            // IF v_nama_lama NOT REGEXP '^[0-9]{4}/[0-9]{4}$'
            // OR CAST(LEFT(v_nama_tujuan, 4) AS UNSIGNED) <> CAST(LEFT(v_nama_lama, 4) AS UNSIGNED) + 1 THEN
            // SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Aktifkan tahun tepat setelah tahun aktif';
            // END IF;
            // SELECT COUNT(*) INTO v_jumlah FROM periode_ppdb WHERE id_tahun = v_id_lama FOR UPDATE;
            // SELECT id_semester, tanggal_selesai INTO v_sem_lama, v_akhir
            // FROM semester WHERE id_tahun = v_id_lama AND nama_semester = 'Genap' AND status = 'Aktif' FOR UPDATE;
            // IF v_sem_lama IS NULL OR DATE(UTC_TIMESTAMP() + INTERVAL 7 HOUR) <= v_akhir THEN
            // SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Pergantian dilakukan setelah semester genap berakhir';
            // END IF;
            // SELECT id_semester, tanggal_mulai INTO v_sem_baru, v_mulai
            // FROM semester WHERE id_tahun = p_id_tahun AND nama_semester = 'Ganjil' FOR UPDATE;
            // IF v_sem_baru IS NULL OR v_mulai <= v_akhir THEN
            // SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Siapkan semester ganjil setelah semester lama';
            // END IF;
            // SELECT COUNT(*) INTO v_jumlah FROM riwayat_kelas asal
            // JOIN siswa s ON s.id_siswa = asal.id_siswa
            // JOIN kelas ka ON ka.id_kelas = asal.id_kelas
            // WHERE asal.id_semester = v_sem_lama AND s.status_siswa = 'Aktif'
            // AND NOT EXISTS (
            // SELECT 1 FROM riwayat_kelas tujuan JOIN kelas kt ON kt.id_kelas = tujuan.id_kelas
            // WHERE tujuan.id_siswa = asal.id_siswa AND tujuan.id_semester = v_sem_baru
            // AND ((ka.tingkat = 'VII' AND kt.tingkat = 'VIII') OR (ka.tingkat = 'VIII' AND kt.tingkat = 'IX'))
            // );
            // IF v_jumlah > 0 THEN
            // SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Selesaikan kenaikan kelas atau kelulusan siswa';
            // END IF;
            // SELECT COUNT(*) INTO v_jumlah FROM pendaftar p
            // JOIN periode_ppdb pp ON pp.id_periode = p.id_periode
            // WHERE pp.id_tahun = v_id_lama AND (
            // p.status IN ('Menunggu', 'Terverifikasi') OR
            // (p.status = 'Diterima' AND NOT EXISTS (
            // SELECT 1 FROM siswa s JOIN riwayat_kelas rk ON rk.id_siswa = s.id_siswa
            // JOIN semester sem ON sem.id_semester = rk.id_semester
            // WHERE s.id_pendaftar = p.id_pendaftar AND sem.id_tahun = v_id_lama
            // ))
            // );
            // IF v_jumlah > 0 THEN
            // SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Selesaikan verifikasi dan penempatan PPDB tahun lama';
            // END IF;
            // UPDATE periode_ppdb SET status = 'Tutup' WHERE id_tahun = v_id_lama AND status = 'Buka';
            // ELSE
            // SELECT id_semester INTO v_sem_baru FROM semester
            // WHERE id_tahun = p_id_tahun AND nama_semester = 'Ganjil' FOR UPDATE;
            // END IF;
            // UPDATE semester SET status = 'Tidak Aktif' WHERE status = 'Aktif';
            // UPDATE tahun_pelajaran SET status = 'Tidak Aktif' WHERE status = 'Aktif';
            // UPDATE tahun_pelajaran SET status = 'Aktif' WHERE id_tahun = p_id_tahun;
            // IF v_sem_baru IS NOT NULL THEN
            // UPDATE semester SET status = 'Aktif' WHERE id_semester = v_sem_baru;
            // END IF;
            // COMMIT;
            // END
            try (java.sql.CallableStatement ps = conn.prepareCall("{CALL sp_aktifkan_tahun_pelajaran(?, ?)}")) {
                ps.setString(1, idTahun);
                ps.setString(2, namaTahun);
                ps.execute();
            }
            return true;
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal mengaktifkan tahun pelajaran: " + e.getMessage());
            return false;
        }
    }

    private boolean simpanTahun(boolean baru) {
        try {
            ambilTahunAwal(namaTahun);
            if (!"Aktif".equals(aktif) && !"Tidak Aktif".equals(aktif)) {
                throw new SQLException("Status tahun pelajaran tidak valid");
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", e.getMessage());
            return false;
        }
        if (!baru && "Aktif".equals(aktif)) {
            return aktifkanTahun();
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
                        rs.getString(1);
                    }
                }
                if (baru && "Aktif".equals(aktif)) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "SELECT COUNT(*) FROM tahun_pelajaran WHERE status = 'Aktif'");
                            ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        if (rs.getInt(1) > 0) {
                            throw new SQLException("Buat tahun baru dengan status Tidak Aktif dan siapkan semesternya dahulu");
                        }
                    }
                }
                if (!baru) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "SELECT nama_tahun, status FROM tahun_pelajaran WHERE id_tahun = ? FOR UPDATE")) {
                        ps.setString(1, idTahun);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (!rs.next()) {
                                throw new SQLException("Tahun pelajaran tidak ditemukan");
                            }
                            if ("Aktif".equals(rs.getString("status"))) {
                                throw new SQLException("Aktifkan tahun berikutnya untuk mengganti tahun aktif");
                            }
                            if (!namaTahun.equals(rs.getString("nama_tahun"))) {
                                try (PreparedStatement cek = conn.prepareStatement(
                                        "SELECT (SELECT COUNT(*) FROM semester WHERE id_tahun = ?) "
                                        + "+ (SELECT COUNT(*) FROM periode_ppdb WHERE id_tahun = ?)")) {
                                    cek.setString(1, idTahun);
                                    cek.setString(2, idTahun);
                                    try (ResultSet terkait = cek.executeQuery()) {
                                        terkait.next();
                                        if (terkait.getInt(1) > 0) {
                                            throw new SQLException("Nama tahun yang sudah memiliki semester atau PPDB tidak dapat diubah");
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                if (baru) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "INSERT INTO tahun_pelajaran (id_tahun, nama_tahun, status) VALUES (?, ?, ?)")) {
                        ps.setString(1, idTahun);
                        ps.setString(2, namaTahun);
                        ps.setString(3, aktif);
                        if (ps.executeUpdate() != 1) {
                            throw new SQLException("Tahun pelajaran gagal disimpan");
                        }
                    }
                } else {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE tahun_pelajaran SET nama_tahun = ?, status = ? WHERE id_tahun = ?")) {
                        ps.setString(1, namaTahun);
                        ps.setString(2, aktif);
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
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menyimpan tahun pelajaran: " + e.getMessage());
            return false;
        }
    }

    // Hapus
    public boolean hapus() {
        String sql = "DELETE FROM tahun_pelajaran WHERE id_tahun = ? AND status = 'Tidak Aktif'";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idTahun);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Tahun pelajaran tidak dapat dihapus. Pastikan tidak dipakai oleh semester atau data lain.");
            return false;
        }
    }

    // Untuk menampilkan semua
    public List<modelTahunPelajaran> tampilSemua() {
        List<modelTahunPelajaran> daftar = new ArrayList<>();
        String sql = "SELECT id_tahun, nama_tahun, status FROM tahun_pelajaran ORDER BY nama_tahun DESC";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                daftar.add(new modelTahunPelajaran(
                        rs.getString("id_tahun"),
                        rs.getString("nama_tahun"),
                        rs.getString("status")));
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menampilkan tahun pelajaran: " + e.getMessage());
        }
        return daftar;
    }
}
