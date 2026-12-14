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
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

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

    // CREATE DEFINER=`root`@`localhost` PROCEDURE `simpan_absensi_berangkat`(
    //     IN p_id_siswa VARCHAR(50),
    //     IN p_tanggal DATE,
    //     IN p_status VARCHAR(20),
    //     IN p_waktu TIME,
    //     IN p_metode VARCHAR(10),
    //     IN p_catatan VARCHAR(255),
    //     IN p_dicatat_oleh VARCHAR(50),
    //     OUT p_hasil VARCHAR(10),
    //     OUT p_pesan VARCHAR(255)
    // )
    // BEGIN
    //     DECLARE v_id_absensi VARCHAR(50);
    //     DECLARE v_id_riwayat VARCHAR(50);
    //     DECLARE v_id_aturan VARCHAR(50);
    //     DECLARE v_sudah_ada INT;
    //
    //     -- Cek sudah absen hari ini
    //     SELECT COUNT(*) INTO v_sudah_ada
    //     FROM absensi a
    //     INNER JOIN riwayat_kelas rk ON rk.id_riwayat = a.id_riwayat
    //     WHERE rk.id_siswa = p_id_siswa AND a.tanggal = p_tanggal;
    //
    //     IF v_sudah_ada > 0 THEN
    //         SET p_hasil = 'GAGAL';
    //         SET p_pesan = 'Siswa sudah absen berangkat hari ini';
    //     ELSE
    //         -- Ambil id_riwayat siswa aktif
    //         SELECT id_riwayat INTO v_id_riwayat
    //         FROM riwayat_kelas
    //         WHERE id_siswa = p_id_siswa AND status = 'Aktif'
    //         LIMIT 1;
    //
    //         IF v_id_riwayat IS NULL THEN
    //             SET p_hasil = 'GAGAL';
    //             SET p_pesan = 'Siswa tidak terdaftar di kelas aktif';
    //         ELSE
    //             -- Ambil id_aturan aktif
    //             SELECT id_aturan INTO v_id_aturan
    //             FROM aturan_absensi
    //             WHERE status = 'Aktif'
    //             LIMIT 1;
    //
    //             -- Generate ID baru
    //             SET v_id_absensi = CONCAT('ABS', DATE_FORMAT(NOW(), '%Y%m%d%H%i%s'), LPAD(FLOOR(RAND() * 1000), 3, '0'));
    //
    //             -- Insert absensi
    //             INSERT INTO absensi (
    //                 id_absensi,
    //                 tanggal,
    //                 status,
    //                 berangkat_pada,
    //                 metode_berangkat,
    //                 catatan,
    //                 id_riwayat,
    //                 id_aturan,
    //                 dicatat_oleh
    //             ) VALUES (
    //                 v_id_absensi,
    //                 p_tanggal,
    //                 p_status,
    //                 CONCAT(p_tanggal, ' ', p_waktu),
    //                 p_metode,
    //                 p_catatan,
    //                 v_id_riwayat,
    //                 v_id_aturan,
    //                 p_dicatat_oleh
    //             );
    //
    //             SET p_hasil = 'BERHASIL';
    //             SET p_pesan = 'Absensi berangkat berhasil dicatat';
    //         END IF;
    //     END IF;
    // END
    // Simpan Absensi Berangkat (dengan TRANSACTION)
    public boolean simpanBerangkat(String idSiswa, String tanggal, String status, String waktu, String metode, String catatan, String dicatatOleh) {
        modelAturanAbsensi aturan = aturanAktif();
        LocalDate tanggalAbsen;
        try {
            tanggalAbsen = LocalDate.parse(tanggal);
        } catch (RuntimeException e) {
            views.dialog.info.ModalWarning.showWarning(null, "Peringatan", "Format tanggal absensi tidak valid.");
            return false;
        }
        if (aturan == null || !hariAktif(aturan, tanggalAbsen)) {
            views.dialog.info.ModalWarning.showWarning(null, "Peringatan", "Absensi tidak tersedia pada hari ini.");
            return false;
        }
        LocalTime jam;
        try {
            jam = LocalTime.parse(waktu);
            if (jam.isBefore(LocalTime.parse(aturan.getMulaiBerangkat()))
                    || jam.isAfter(LocalTime.parse(aturan.getTutupBerangkat()))) {
                views.dialog.info.ModalWarning.showWarning(null, "Peringatan", "Waktu absensi berangkat di luar rentang yang diizinkan.");
                return false;
            }
            if ("Hadir".equalsIgnoreCase(status) && jam.isAfter(LocalTime.parse(aturan.getBatasMasuk()))) {
                status = "Terlambat";
            }
        } catch (RuntimeException e) {
            views.dialog.info.ModalWarning.showWarning(null, "Peringatan", "Format waktu absensi tidak valid.");
            return false;
        }
        Connection conn = null;
        PreparedStatement ps = null;

        try {
            conn = koneksi.getConnection();
            if (conn == null) {
                return false;
            }
            conn.setAutoCommit(false);
            String idRiwayat;
            String sqlRiwayat = "SELECT id_riwayat FROM riwayat_kelas WHERE id_siswa = ? LIMIT 1";
            try (PreparedStatement psRiwayat = conn.prepareStatement(sqlRiwayat)) {
                psRiwayat.setString(1, idSiswa);
                try (ResultSet rs = psRiwayat.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        views.dialog.info.ModalWarning.showWarning(null, "Peringatan", "Siswa belum ditempatkan di kelas.");
                        return false;
                    }
                    idRiwayat = rs.getString("id_riwayat");
                }
            }
            if ("Alpha".equalsIgnoreCase(status)) {
                status = "Alpa";
            }
            String sql = "INSERT INTO absensi (id_absensi, tanggal, status, berangkat_pada, "
                    + "metode_berangkat, catatan, id_riwayat, id_aturan, dicatat_oleh) "
                    + "VALUES (?, ?, ?, CONCAT(?, ' ', ?), ?, ?, ?, ?, ?)";
            try (PreparedStatement psAturan = conn.prepareStatement(
                    "SELECT id_aturan FROM aturan_absensi ORDER BY id_aturan LIMIT 1");
                    ResultSet rsAturan = psAturan.executeQuery()) {
                if (!rsAturan.next()) {
                    conn.rollback();
                    views.dialog.info.ModalWarning.showWarning(null, "Peringatan", "Aturan absensi belum tersedia.");
                    return false;
                }
                ps = conn.prepareStatement(sql);
                ps.setString(1, UUID.randomUUID().toString());
                ps.setString(2, tanggal);
                ps.setString(3, status);
                ps.setString(4, tanggal);
                ps.setString(5, waktu);
                ps.setString(6, metode);
                ps.setString(7, catatan);
                ps.setString(8, idRiwayat);
                ps.setString(9, rsAturan.getString("id_aturan"));
                ps.setString(10, dicatatOleh);
                ps.executeUpdate();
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
            if ("23000".equals(e.getSQLState())) {
                views.dialog.info.ModalWarning.showWarning(null, "Peringatan", "Absensi berangkat siswa ini sudah tercatat.");
                return false;
            }
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Error database: " + e.getMessage());
            return false;
        } finally {
            try {
                if (ps != null) {
                    ps.close();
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

    // CREATE DEFINER=`root`@`localhost` PROCEDURE `simpan_absensi_pulang`(
    //     IN p_id_siswa VARCHAR(50),
    //     IN p_tanggal DATE,
    //     IN p_waktu TIME,
    //     IN p_metode VARCHAR(10),
    //     OUT p_hasil VARCHAR(10),
    //     OUT p_pesan VARCHAR(255)
    // )
    // BEGIN
    //     DECLARE v_id_absensi VARCHAR(50);
    //
    //     -- Cari absensi berangkat hari ini
    //     SELECT a.id_absensi INTO v_id_absensi
    //     FROM absensi a
    //     INNER JOIN riwayat_kelas rk ON rk.id_riwayat = a.id_riwayat
    //     WHERE rk.id_siswa = p_id_siswa AND a.tanggal = p_tanggal
    //     LIMIT 1;
    //
    //     IF v_id_absensi IS NULL THEN
    //         SET p_hasil = 'GAGAL';
    //         SET p_pesan = 'Siswa belum absen berangkat hari ini';
    //     ELSE
    //         -- Update pulang
    //         UPDATE absensi
    //         SET pulang_pada = CONCAT(p_tanggal, ' ', p_waktu),
    //             metode_pulang = p_metode
    //         WHERE id_absensi = v_id_absensi;
    //
    //         SET p_hasil = 'BERHASIL';
    //         SET p_pesan = 'Absensi pulang berhasil dicatat';
    //     END IF;
    // END
    // Simpan Absensi Pulang (dengan TRANSACTION)
    public boolean simpanPulang(String idSiswa, String tanggal, String waktu, String metode) {
        Connection conn = null;
        PreparedStatement ps = null;

        try {
            conn = koneksi.getConnection();
            if (conn == null) {
                return false;
            }
            conn.setAutoCommit(false);
            LocalDate tanggalAbsen;
            try {
                tanggalAbsen = LocalDate.parse(tanggal);
            } catch (RuntimeException e) {
                conn.rollback();
                views.dialog.info.ModalWarning.showWarning(null, "Peringatan", "Format tanggal absensi tidak valid.");
                return false;
            }
            modelAturanAbsensi aturan = aturanAktif();
            if (aturan == null || !hariAktif(aturan, tanggalAbsen)) {
                conn.rollback();
                views.dialog.info.ModalWarning.showWarning(null, "Peringatan", "Absensi tidak tersedia pada hari ini.");
                return false;
            }
            LocalTime jam;
            try {
                jam = LocalTime.parse(waktu);
                if (jam.isBefore(LocalTime.parse(aturan.getJamPulang()))
                        || jam.isAfter(LocalTime.parse(aturan.getTutupPulang()))) {
                    conn.rollback();
                    views.dialog.info.ModalWarning.showWarning(null, "Peringatan", "Waktu absensi pulang di luar rentang yang diizinkan.");
                    return false;
                }
            } catch (RuntimeException e) {
                conn.rollback();
                views.dialog.info.ModalWarning.showWarning(null, "Peringatan", "Format waktu absensi tidak valid.");
                return false;
            }
            String sql = "UPDATE absensi a JOIN riwayat_kelas rk ON rk.id_riwayat = a.id_riwayat "
                    + "SET a.pulang_pada = CONCAT(?, ' ', ?), a.metode_pulang = ? "
                    + "WHERE rk.id_siswa = ? AND a.tanggal = ? "
                    + "AND a.berangkat_pada IS NOT NULL AND a.pulang_pada IS NULL";
            ps = conn.prepareStatement(sql);
            ps.setString(1, tanggal);
            ps.setString(2, waktu);
            ps.setString(3, metode);
            ps.setString(4, idSiswa);
            ps.setString(5, tanggal);
            if (ps.executeUpdate() == 0) {
                conn.rollback();
                views.dialog.info.ModalWarning.showWarning(null, "Peringatan", "Absensi belum berangkat atau absensi pulang sudah tercatat.");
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
                if (ps != null) {
                    ps.close();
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

    private modelAturanAbsensi aturanAktif() {
        List<modelAturanAbsensi> daftar = new modelAturanAbsensi().tampilSemua();
        return daftar.isEmpty() ? null : daftar.get(0);
    }

    private boolean hariAktif(modelAturanAbsensi aturan, LocalDate tanggal) {
        return aturan.getHariAktif() != null && java.util.Arrays.stream(aturan.getHariAktif().split(","))
                .map(String::trim).anyMatch(h -> h.equals(String.valueOf(tanggal.getDayOfWeek().getValue())));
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
