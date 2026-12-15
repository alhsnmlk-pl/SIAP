/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import config.koneksi;
import java.sql.CallableStatement;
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
public class modelAbsensi {

    private String idAbsensi, tanggal, status, berangkatPada, pulangPada;
    private String metodeBerangkat, metodePulang, catatan, idRiwayat;
    private String idAturan, dicatatOleh, idSiswa;
    private String nis, namaSiswa, namaKelas;

    public modelAbsensi() {
    }

    public modelAbsensi(String idAbsensi, String tanggal, String status, String berangkatPada, String pulangPada, String metodeBerangkat, String metodePulang, String catatan, String idRiwayat, String idAturan, String dicatatOleh, String idSiswa) {
        this.idAbsensi = idAbsensi;
        this.tanggal = tanggal;
        this.status = status;
        this.berangkatPada = berangkatPada;
        this.pulangPada = pulangPada;
        this.metodeBerangkat = metodeBerangkat;
        this.metodePulang = metodePulang;
        this.catatan = catatan;
        this.idRiwayat = idRiwayat;
        this.idAturan = idAturan;
        this.dicatatOleh = dicatatOleh;
        this.idSiswa = idSiswa;
    }

    public String getIdAbsensi() {
        return idAbsensi;
    }

    public void setIdAbsensi(String idAbsensi) {
        this.idAbsensi = idAbsensi;
    }

    // Hapus data absensi berdasarkan id_absensi.
    public boolean hapus() {
        String sqlHapusLog = "DELETE FROM log_absensi WHERE id_absensi = ?";
        String sqlHapusAbsensi = "DELETE FROM absensi WHERE id_absensi = ?";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                return false;
            }

            conn.setAutoCommit(false);
            try (PreparedStatement psLog = conn.prepareStatement(sqlHapusLog);
                    PreparedStatement psAbsensi = conn.prepareStatement(sqlHapusAbsensi)) {
                psLog.setString(1, idAbsensi);
                psLog.executeUpdate();

                psAbsensi.setString(1, idAbsensi);
                int jumlahDihapus = psAbsensi.executeUpdate();
                if (jumlahDihapus == 0) {
                    conn.rollback();
                    return false;
                }

                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal",
                    "Gagal menghapus data absensi: " + e.getMessage());
            return false;
        }
    }

    public String getTanggal() {
        return tanggal;
    }

    public void setTanggal(String tanggal) {
        this.tanggal = tanggal;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getBerangkatPada() {
        return berangkatPada;
    }

    public void setBerangkatPada(String berangkatPada) {
        this.berangkatPada = berangkatPada;
    }

    public String getPulangPada() {
        return pulangPada;
    }

    public void setPulangPada(String pulangPada) {
        this.pulangPada = pulangPada;
    }

    public String getMetodeBerangkat() {
        return metodeBerangkat;
    }

    public void setMetodeBerangkat(String metodeBerangkat) {
        this.metodeBerangkat = metodeBerangkat;
    }

    public String getMetodePulang() {
        return metodePulang;
    }

    public void setMetodePulang(String metodePulang) {
        this.metodePulang = metodePulang;
    }

    public String getCatatan() {
        return catatan;
    }

    public String getIdRiwayat() {
        return idRiwayat;
    }

    public String getIdAturan() {
        return idAturan;
    }

    public String getDicatatOleh() {
        return dicatatOleh;
    }

    public String getIdSiswa() {
        return idSiswa;
    }

    public String getNis() {
        return nis;
    }

    public void setNis(String nis) {
        this.nis = nis;
    }

    public String getNamaSiswa() {
        return namaSiswa;
    }

    public void setNamaSiswa(String namaSiswa) {
        this.namaSiswa = namaSiswa;
    }

    public String getNamaKelas() {
        return namaKelas;
    }

    public void setNamaKelas(String namaKelas) {
        this.namaKelas = namaKelas;
    }

    // Query pembuatan procedure di database:
    // CREATE OR REPLACE PROCEDURE simpan_absensi_berangkat(
    //     IN p_id_siswa VARCHAR(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
    //     IN p_tanggal DATE,
    //     IN p_status VARCHAR(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
    //     IN p_waktu TIME,
    //     IN p_metode VARCHAR(10),
    //     IN p_catatan VARCHAR(255),
    //     IN p_dicatat_oleh VARCHAR(50),
    //     OUT p_hasil VARCHAR(10),
    //     OUT p_pesan VARCHAR(255)
    // )
    // BEGIN
    //     DECLARE v_id_riwayat VARCHAR(50);
    //     DECLARE v_id_aturan VARCHAR(50);
    //     DECLARE v_hari_aktif VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
    //     DECLARE v_mulai TIME;
    //     DECLARE v_batas TIME;
    //     DECLARE v_tutup TIME;
    //     DECLARE v_status VARCHAR(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
    //     DECLARE v_hari_iso INT;
    //     DECLARE v_sudah_ada INT DEFAULT 0;
    //     DECLARE EXIT HANDLER FOR 1062
    //     BEGIN
    //         SET p_hasil = 'GAGAL';
    //         SET p_pesan = 'Absensi berangkat siswa ini sudah tercatat';
    //     END;
    //
    //     SET p_hasil = 'GAGAL';
    //     SET p_pesan = 'Data absensi tidak valid';
    //     IF p_id_siswa IS NULL OR p_tanggal IS NULL OR p_waktu IS NULL
    //        OR p_status IS NULL OR p_metode IS NULL THEN
    //         SET p_pesan = 'Data absensi belum lengkap';
    //     ELSEIF NOT (BINARY p_status = BINARY 'Hadir'
    //              OR BINARY p_status = BINARY 'Terlambat'
    //              OR BINARY p_status = BINARY 'Sakit'
    //              OR BINARY p_status = BINARY 'Izin'
    //              OR BINARY p_status = BINARY 'Alpa'
    //              OR BINARY p_status = BINARY 'Alpha') THEN
    //         SET p_pesan = 'Status kehadiran tidak valid';
    //     ELSEIF NOT (BINARY p_metode = BINARY 'QR' OR BINARY p_metode = BINARY 'Manual') THEN
    //         SET p_pesan = 'Metode absensi tidak valid';
    //     ELSE
    //         SET v_hari_iso = IF(DAYOFWEEK(p_tanggal) = 1, 7, DAYOFWEEK(p_tanggal) - 1);
    //         SELECT id_aturan, hari_aktif, mulai_berangkat, batas_masuk, tutup_berangkat
    //           INTO v_id_aturan, v_hari_aktif, v_mulai, v_batas, v_tutup
    //           FROM aturan_absensi ORDER BY id_aturan LIMIT 1;
    //         IF BINARY p_metode = BINARY 'QR'
    //            AND (v_id_aturan IS NULL OR v_mulai IS NULL OR v_batas IS NULL OR v_tutup IS NULL
    //            OR FIND_IN_SET(CAST(v_hari_iso AS CHAR), v_hari_aktif) = 0) THEN
    //             SET p_pesan = 'Absensi tidak tersedia pada hari ini';
    //         ELSEIF BINARY p_metode = BINARY 'QR'
    //                AND (p_waktu < v_mulai OR p_waktu > v_tutup) THEN
    //             SET p_pesan = 'Waktu absensi berangkat di luar rentang yang diizinkan';
    //         ELSE
    //             SELECT rk.id_riwayat INTO v_id_riwayat
    //               FROM riwayat_kelas rk
    //               JOIN siswa s ON s.id_siswa = rk.id_siswa
    //              WHERE rk.id_siswa = p_id_siswa
    //                AND BINARY s.status_siswa = BINARY 'Aktif'
    //              LIMIT 1;
    //             IF v_id_riwayat IS NULL THEN
    //                 SET p_pesan = 'Siswa belum ditempatkan di kelas aktif';
    //             ELSE
    //                 SELECT COUNT(*) INTO v_sudah_ada
    //                   FROM absensi a
    //                   JOIN riwayat_kelas rk ON rk.id_riwayat = a.id_riwayat
    //                  WHERE rk.id_siswa = p_id_siswa AND a.tanggal = p_tanggal;
    //                 IF v_sudah_ada > 0 THEN
    //                     SET p_pesan = 'Absensi berangkat siswa ini sudah tercatat';
    //                 ELSE
    //                     SET v_status = p_status;
    //                     IF BINARY p_metode = BINARY 'QR'
    //                        AND BINARY v_status = BINARY 'Hadir' AND p_waktu > v_batas THEN
    //                         SET v_status = 'Terlambat';
    //                     ELSEIF BINARY v_status = BINARY 'Alpha' THEN
    //                         SET v_status = 'Alpa';
    //                     END IF;
    //                     INSERT INTO absensi (
    //                         id_absensi, tanggal, status, berangkat_pada, metode_berangkat,
    //                         catatan, id_riwayat, id_aturan, dicatat_oleh
    //                     ) VALUES (
    //                         UUID(), p_tanggal, v_status, CONCAT(p_tanggal, ' ', p_waktu),
    //                         p_metode, p_catatan, v_id_riwayat, v_id_aturan, p_dicatat_oleh
    //                     );
    //                     SET p_hasil = 'BERHASIL';
    //                     SET p_pesan = 'Absensi berangkat berhasil dicatat';
    //                 END IF;
    //             END IF;
    //         END IF;
    //     END IF;
    // END
    // Simpan Absensi Berangkat; aturan bisnis dipusatkan pada stored procedure.
    public boolean simpanBerangkat(String idSiswa, String tanggal, String status, String waktu, String metode, String catatan, String dicatatOleh) {
        Connection conn = null;
        CallableStatement cs = null;

        try {
            conn = koneksi.getConnection();
            if (conn == null) {
                return false;
            }
            conn.setAutoCommit(false);
            cs = conn.prepareCall("{CALL simpan_absensi_berangkat(?, ?, ?, ?, ?, ?, ?, ?, ?)}");
            cs.setString(1, idSiswa);
            cs.setString(2, tanggal);
            cs.setString(3, status);
            cs.setString(4, waktu);
            cs.setString(5, metode);
            cs.setString(6, catatan);
            cs.setString(7, dicatatOleh);
            cs.registerOutParameter(8, java.sql.Types.VARCHAR);
            cs.registerOutParameter(9, java.sql.Types.VARCHAR);
            cs.execute();
            if (!laporkanHasilProcedure(conn, cs, 8, 9)) {
                return false;
            }
            conn.commit();
            return true;
        } catch (SQLException e) {
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ex) {
                System.out.println("Gagal rollback: " + ex.getMessage());
            }
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Error database: " + e.getMessage());
            return false;
        } finally {
            try {
                if (cs != null) {
                    cs.close();
                }
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (SQLException e) {
                System.out.println("Gagal menutup koneksi: " + e.getMessage());
            }
        }
    }

    // Query pembuatan procedure di database:
    // CREATE OR REPLACE PROCEDURE simpan_absensi_pulang(
    //     IN p_id_siswa VARCHAR(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
    //     IN p_tanggal DATE,
    //     IN p_waktu TIME,
    //     IN p_metode VARCHAR(10),
    //     OUT p_hasil VARCHAR(10),
    //     OUT p_pesan VARCHAR(255)
    // )
    // BEGIN
    //     DECLARE v_id_aturan VARCHAR(50);
    //     DECLARE v_hari_aktif VARCHAR(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
    //     DECLARE v_mulai TIME;
    //     DECLARE v_tutup TIME;
    //     DECLARE v_hari_iso INT;
    //
    //     SET p_hasil = 'GAGAL';
    //     SET p_pesan = 'Data absensi tidak valid';
    //     IF p_id_siswa IS NULL OR p_tanggal IS NULL OR p_waktu IS NULL OR p_metode IS NULL THEN
    //         SET p_pesan = 'Data absensi belum lengkap';
    //     ELSEIF NOT (BINARY p_metode = BINARY 'QR' OR BINARY p_metode = BINARY 'Manual') THEN
    //         SET p_pesan = 'Metode absensi tidak valid';
    //     ELSE
    //         SET v_hari_iso = IF(DAYOFWEEK(p_tanggal) = 1, 7, DAYOFWEEK(p_tanggal) - 1);
    //         SELECT id_aturan, hari_aktif, jam_pulang, tutup_pulang
    //           INTO v_id_aturan, v_hari_aktif, v_mulai, v_tutup
    //           FROM aturan_absensi ORDER BY id_aturan LIMIT 1;
    //         IF BINARY p_metode = BINARY 'QR'
    //            AND (v_id_aturan IS NULL OR v_mulai IS NULL OR v_tutup IS NULL
    //            OR FIND_IN_SET(CAST(v_hari_iso AS CHAR), v_hari_aktif) = 0) THEN
    //             SET p_pesan = 'Absensi tidak tersedia pada hari ini';
    //         ELSEIF BINARY p_metode = BINARY 'QR'
    //                AND (p_waktu < v_mulai OR p_waktu > v_tutup) THEN
    //             SET p_pesan = 'Waktu absensi pulang di luar rentang yang diizinkan';
    //         ELSE
    //             UPDATE absensi a
    //             JOIN riwayat_kelas rk ON rk.id_riwayat = a.id_riwayat
    //             JOIN siswa s ON s.id_siswa = rk.id_siswa
    //                SET a.pulang_pada = CONCAT(p_tanggal, ' ', p_waktu),
    //                    a.metode_pulang = p_metode
    //              WHERE rk.id_siswa = p_id_siswa
    //                AND BINARY s.status_siswa = BINARY 'Aktif'
    //                AND a.tanggal = p_tanggal
    //                AND a.berangkat_pada IS NOT NULL
    //                AND a.pulang_pada IS NULL;
    //             IF ROW_COUNT() = 0 THEN
    //                 SET p_pesan = 'Absensi berangkat tidak ada atau absensi pulang sudah tercatat';
    //             ELSE
    //                 SET p_hasil = 'BERHASIL';
    //                 SET p_pesan = 'Absensi pulang berhasil dicatat';
    //             END IF;
    //         END IF;
    //     END IF;
    // END
    // Simpan Absensi Pulang; aturan bisnis dipusatkan pada stored procedure.
    public boolean simpanPulang(String idSiswa, String tanggal, String waktu, String metode) {
        Connection conn = null;
        CallableStatement cs = null;

        try {
            conn = koneksi.getConnection();
            if (conn == null) {
                return false;
            }
            conn.setAutoCommit(false);
            cs = conn.prepareCall("{CALL simpan_absensi_pulang(?, ?, ?, ?, ?, ?)}");
            cs.setString(1, idSiswa);
            cs.setString(2, tanggal);
            cs.setString(3, waktu);
            cs.setString(4, metode);
            cs.registerOutParameter(5, java.sql.Types.VARCHAR);
            cs.registerOutParameter(6, java.sql.Types.VARCHAR);
            cs.execute();
            if (!laporkanHasilProcedure(conn, cs, 5, 6)) {
                return false;
            }
            conn.commit();
            return true;

        } catch (SQLException e) {
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ex) {
                System.out.println("Gagal rollback: " + ex.getMessage());
            }
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Error database: " + e.getMessage());
            return false;
        } finally {
            try {
                if (cs != null) {
                    cs.close();
                }
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (SQLException e) {
                System.out.println("Gagal menutup koneksi: " + e.getMessage());
            }
        }
    }

    private boolean laporkanHasilProcedure(Connection conn, CallableStatement cs,
            int indexHasil, int indexPesan) throws SQLException {
        String hasil = cs.getString(indexHasil);
        String pesan = cs.getString(indexPesan);
        if (!"BERHASIL".equals(hasil)) {
            conn.rollback();
            views.dialog.info.ModalWarning.showWarning(null, "Peringatan",
                    pesan == null || pesan.trim().isEmpty()
                            ? "Absensi tidak berhasil dicatat." : pesan);
            return false;
        }
        return true;
    }

    // Query pembuatan view di database:
    // CREATE OR REPLACE VIEW view_data_absensi AS
    // SELECT a.id_absensi, a.tanggal, a.status, a.berangkat_pada,
    //        a.pulang_pada, a.metode_berangkat, a.metode_pulang,
    //        a.catatan, a.id_riwayat, a.id_aturan, a.dicatat_oleh,
    //        rk.id_siswa, s.nis, s.nama_lengkap, rk.id_kelas, k.nama_kelas
    // FROM absensi a
    // INNER JOIN riwayat_kelas rk ON rk.id_riwayat = a.id_riwayat
    // INNER JOIN siswa s ON s.id_siswa = rk.id_siswa
    // INNER JOIN kelas k ON k.id_kelas = rk.id_kelas;
    //
    // Tampil Semua Absensi
    public List<modelAbsensi> tampilsemua() {
        List<modelAbsensi> daftar = new ArrayList<>();

        String sql = "SELECT * FROM view_data_absensi "
                + "ORDER BY tanggal DESC, berangkat_pada DESC";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                modelAbsensi absensi = new modelAbsensi(
                        rs.getString("id_absensi"),
                        rs.getString("tanggal"),
                        rs.getString("status"),
                        rs.getString("berangkat_pada"),
                        rs.getString("pulang_pada"),
                        rs.getString("metode_berangkat"),
                        rs.getString("metode_pulang"),
                        rs.getString("catatan"),
                        rs.getString("id_riwayat"),
                        rs.getString("id_aturan"),
                        rs.getString("dicatat_oleh"),
                        rs.getString("id_siswa")
                );
                daftar.add(absensi);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menampilkan absensi: " + e.getMessage());
        }

        return daftar;
    }

    // Tampil Berdasarkan Tanggal
    public List<modelAbsensi> tampilBerdasarkanTanggal(String tanggalCari) {
        return tampilBerdasarkanTanggalDanKelas(tanggalCari, "");
    }

    // Tampil Berdasarkan Tanggal dan Kelas
    public List<modelAbsensi> tampilBerdasarkanTanggalDanKelas(String tanggalCari, String idKelas) {
        List<modelAbsensi> daftar = new ArrayList<>();

        String sql = "SELECT * FROM view_data_absensi "
                + "WHERE tanggal = ? ";
        if (idKelas.isEmpty() == false) {
            sql = sql + "AND id_kelas = ? ";
        }
        sql = sql + "ORDER BY berangkat_pada ASC";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, tanggalCari);
            if (idKelas.isEmpty() == false) {
                ps.setString(2, idKelas);
            }
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                modelAbsensi absensi = new modelAbsensi(
                        rs.getString("id_absensi"),
                        rs.getString("tanggal"),
                        rs.getString("status"),
                        rs.getString("berangkat_pada"),
                        rs.getString("pulang_pada"),
                        rs.getString("metode_berangkat"),
                        rs.getString("metode_pulang"),
                        rs.getString("catatan"),
                        rs.getString("id_riwayat"),
                        rs.getString("id_aturan"),
                        rs.getString("dicatat_oleh"),
                        rs.getString("id_siswa")
                );
                absensi.setNis(rs.getString("nis"));
                absensi.setNamaSiswa(rs.getString("nama_lengkap"));
                absensi.setNamaKelas(rs.getString("nama_kelas"));
                daftar.add(absensi);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menampilkan absensi: " + e.getMessage());
        }

        return daftar;
    }

}
