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
import java.sql.Time;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.UUID;

/**
 *
 * @author Al
 */
public class modelScanQR {

    private String tokenQr;
    private String idSiswa;
    private String nis;
    private String namaLengkap;
    private String jenisKelamin;
    private String namaWali;
    private String namaKelas;
    private String statusSiswa;

    public modelScanQR() {
    }

    public modelScanQR(String tokenQr, String idSiswa, String nis, String namaLengkap, 
            String jenisKelamin, String namaWali, String namaKelas, String statusSiswa) {
        this.tokenQr = tokenQr;
        this.idSiswa = idSiswa;
        this.nis = nis;
        this.namaLengkap = namaLengkap;
        this.jenisKelamin = jenisKelamin;
        this.namaWali = namaWali;
        this.namaKelas = namaKelas;
        this.statusSiswa = statusSiswa;
    }

    public String getTokenQr() {
        return tokenQr;
    }

    public String getIdSiswa() {
        return idSiswa;
    }

    public String getNis() {
        return nis;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public String getJenisKelamin() {
        return jenisKelamin;
    }

    public String getNamaWali() {
        return namaWali;
    }

    public String getNamaKelas() {
        return namaKelas;
    }

    public String getStatusSiswa() {
        return statusSiswa;
    }

    // method untuk cari siswa berdasarkan token QR
    public modelScanQR cariSiswaByToken(String token) {
        String sql = "SELECT qr.token_qr, qr.id_siswa, s.nis, s.nama_lengkap, "
                + "s.jenis_kelamin, s.nama_wali, s.status_siswa, "
                + "IFNULL(k.nama_kelas, '-') AS nama_kelas "
                + "FROM qr_siswa qr "
                + "JOIN siswa s ON s.id_siswa = qr.id_siswa "
                + "LEFT JOIN riwayat_kelas rk ON rk.id_siswa = s.id_siswa "
                + "AND rk.id_semester = (SELECT id_semester FROM semester WHERE status = 'Aktif' LIMIT 1) "
                + "LEFT JOIN kelas k ON k.id_kelas = rk.id_kelas "
                + "WHERE qr.token_qr = ? AND s.status_siswa = 'Aktif'";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                return null;
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, token);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return new modelScanQR(
                                rs.getString("token_qr"),
                                rs.getString("id_siswa"),
                                rs.getString("nis"),
                                rs.getString("nama_lengkap"),
                                rs.getString("jenis_kelamin"),
                                rs.getString("nama_wali"),
                                rs.getString("nama_kelas"),
                                rs.getString("status_siswa")
                        );
                    }
                }
            }
        } catch (SQLException e) {
            models.DatabaseErrorLogger.catat("gagal mencari siswa dengan token qr", e);
            throw new IllegalStateException("Gagal mencari siswa", e);
        }
        return null;
    }

    // method untuk ambil aturan absensi aktif
    public AturanAbsensi getAturanAbsensiAktif() {
        String sql = "SELECT aa.* FROM aturan_absensi aa "
                + "JOIN semester s ON s.id_semester = aa.id_semester "
                + "WHERE s.status = 'Aktif' LIMIT 1";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                return null;
            }
            try (PreparedStatement ps = conn.prepareStatement(sql);
                    ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    AturanAbsensi aturan = new AturanAbsensi();
                    aturan.idAturan = rs.getString("id_aturan");
                    aturan.mulaiBerangkat = rs.getTime("mulai_berangkat");
                    aturan.batasMasuk = rs.getTime("batas_masuk");
                    aturan.tutupBerangkat = rs.getTime("tutup_berangkat");
                    aturan.jamPulang = rs.getTime("jam_pulang");
                    aturan.tutupPulang = rs.getTime("tutup_pulang");
                    return aturan;
                }
            }
        } catch (SQLException e) {
            models.DatabaseErrorLogger.catat("gagal mengambil aturan absensi aktif", e);
            return null;
        }
        return null;
    }

    // inner class untuk aturan absensi
    public static class AturanAbsensi {
        public String idAturan;
        public Time mulaiBerangkat;
        public Time batasMasuk;
        public Time tutupBerangkat;
        public Time jamPulang;
        public Time tutupPulang;
    }

    public static String hitungStatusBerangkat(LocalTime waktu, LocalTime mulai,
            LocalTime batas, LocalTime tutup) {
        if (waktu.isBefore(mulai) || waktu.isAfter(tutup)) {
            return null;
        }
        if (waktu.isAfter(batas)) {
            return "Terlambat";
        }
        return "Hadir";
    }

    public String simpanAbsensiOtomatis(String token, String idSiswa, String mode, String dicatatOleh) {
        String sqlData = "SELECT qr.id_siswa, rk.id_riwayat, aa.id_aturan, aa.hari_aktif, "
                + "aa.mulai_berangkat, aa.batas_masuk, aa.tutup_berangkat, aa.jam_pulang, aa.tutup_pulang "
                + "FROM qr_siswa qr "
                + "JOIN siswa s ON s.id_siswa = qr.id_siswa "
                + "JOIN riwayat_kelas rk ON rk.id_siswa = s.id_siswa "
                + "JOIN semester sem ON sem.id_semester = rk.id_semester "
                + "JOIN aturan_absensi aa ON aa.id_semester = sem.id_semester "
                + "WHERE BINARY qr.token_qr = BINARY ? AND qr.id_siswa = ? "
                + "AND s.status_siswa = 'Aktif' AND sem.status = 'Aktif' "
                + "AND ? BETWEEN sem.tanggal_mulai AND sem.tanggal_selesai FOR UPDATE";
        String sqlCek = "SELECT id_absensi, berangkat_pada, pulang_pada FROM absensi "
                + "WHERE id_riwayat = ? AND tanggal = ? FOR UPDATE";
        String sqlTambah = "INSERT INTO absensi (id_absensi, tanggal, status, berangkat_pada, "
                + "metode_berangkat, catatan, id_riwayat, id_aturan, dicatat_oleh) "
                + "VALUES (?, ?, ?, ?, 'QR', ?, ?, ?, ?)";
        String sqlPulang = "UPDATE absensi SET pulang_pada = ?, metode_pulang = 'QR' "
                + "WHERE id_absensi = ? AND pulang_pada IS NULL";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                return "Koneksi database gagal";
            }
            conn.setAutoCommit(false);
            boolean selesai = false;
            try {
                String idRiwayat;
                String idAturan;
                String hariAktif;
                LocalTime mulaiBerangkat;
                LocalTime batasMasuk;
                LocalTime tutupBerangkat;
                LocalTime jamPulang;
                LocalTime tutupPulang;
                LocalDateTime sekarang = LocalDateTime.now(ZoneId.of("Asia/Jakarta")).withNano(0);
                try (PreparedStatement ps = conn.prepareStatement(sqlData)) {
                    ps.setString(1, token);
                    ps.setString(2, idSiswa);
                    ps.setString(3, sekarang.toLocalDate().toString());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            return "QR tidak cocok atau data semester dan aturan belum lengkap";
                        }
                        idRiwayat = rs.getString("id_riwayat");
                        idAturan = rs.getString("id_aturan");
                        hariAktif = rs.getString("hari_aktif");
                        mulaiBerangkat = rs.getTime("mulai_berangkat").toLocalTime();
                        batasMasuk = rs.getTime("batas_masuk").toLocalTime();
                        tutupBerangkat = rs.getTime("tutup_berangkat").toLocalTime();
                        jamPulang = rs.getTime("jam_pulang").toLocalTime();
                        tutupPulang = rs.getTime("tutup_pulang").toLocalTime();
                        if (rs.next()) {
                            return "Terdapat lebih dari satu semester aktif";
                        }
                    }
                }

                LocalTime waktu = sekarang.toLocalTime();
                String hari = String.valueOf(sekarang.getDayOfWeek().getValue());
                if (!Arrays.asList(hariAktif.split(",")).contains(hari)) {
                    return "Hari ini bukan hari aktif absensi";
                }

                String tanggal = sekarang.toLocalDate().toString();
                String waktuSimpan = sekarang.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                String idAbsensi = null;
                boolean sudahBerangkat = false;
                boolean sudahPulang = false;
                try (PreparedStatement ps = conn.prepareStatement(sqlCek)) {
                    ps.setString(1, idRiwayat);
                    ps.setString(2, tanggal);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            idAbsensi = rs.getString("id_absensi");
                            sudahBerangkat = rs.getTimestamp("berangkat_pada") != null;
                            sudahPulang = rs.getTimestamp("pulang_pada") != null;
                        }
                    }
                }

                if (mode.equals("Berangkat")) {
                    if (waktu.isBefore(mulaiBerangkat) || waktu.isAfter(tutupBerangkat)) {
                        return "Di luar jam berangkat " + mulaiBerangkat + " sampai " + tutupBerangkat;
                    }
                    if (idAbsensi != null) {
                        return "Absensi siswa sudah tercatat hari ini";
                    }
                    String status = hitungStatusBerangkat(waktu, mulaiBerangkat, batasMasuk, tutupBerangkat);
                    try (PreparedStatement ps = conn.prepareStatement(sqlTambah)) {
                        ps.setString(1, UUID.randomUUID().toString());
                        ps.setString(2, tanggal);
                        ps.setString(3, status);
                        ps.setString(4, waktuSimpan);
                        ps.setString(5, "Absensi via QR Scanner");
                        ps.setString(6, idRiwayat);
                        ps.setString(7, idAturan);
                        ps.setString(8, dicatatOleh);
                        if (ps.executeUpdate() != 1) {
                            return "Absensi gagal disimpan";
                        }
                    }
                } else if (mode.equals("Pulang")) {
                    if (waktu.isBefore(jamPulang) || waktu.isAfter(tutupPulang)) {
                        return "Di luar jam pulang " + jamPulang + " sampai " + tutupPulang;
                    }
                    if (!sudahBerangkat || sudahPulang) {
                        return "Absensi berangkat belum ada atau absensi pulang sudah tercatat";
                    }
                    try (PreparedStatement ps = conn.prepareStatement(sqlPulang)) {
                        ps.setString(1, waktuSimpan);
                        ps.setString(2, idAbsensi);
                        if (ps.executeUpdate() != 1) {
                            return "Absensi pulang gagal disimpan";
                        }
                    }
                } else {
                    return "Mode absensi tidak valid";
                }
                conn.commit();
                selesai = true;
                return null;
            } finally {
                if (!selesai) {
                    conn.rollback();
                }
            }
        } catch (SQLException e) {
            return "Gagal menyimpan absensi: " + models.DatabaseErrorLogger.pesanAman(e);
        }
    }
}
