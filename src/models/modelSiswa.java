/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import config.koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Al
 */
public class modelSiswa extends Orang {

    private static final Logger LOGGER = Logger.getLogger(modelSiswa.class.getName());

    private String idSiswa, nis, namaLengkap, namaWali, alamat, statusSiswa, idPendaftar, kelas, namaKelas;

    public modelSiswa() {
        super();
    }

    public modelSiswa(String idSiswa, String nis, String namaLengkap,
            String jenisKelamin, String namaWali, String alamat,
            String statusSiswa, String idPendaftar, String kelas,
            String namaKelas) {
        super(idSiswa, namaLengkap, jenisKelamin, null);
        this.idSiswa = idSiswa;
        this.nis = nis;
        this.namaLengkap = namaLengkap;
        this.namaWali = namaWali;
        this.alamat = alamat;
        this.statusSiswa = statusSiswa;
        this.idPendaftar = idPendaftar;
        this.kelas = kelas;
        this.namaKelas = namaKelas;
    }

    private static void catatKesalahanDatabase(String operasi, SQLException e) {
        LOGGER.log(Level.SEVERE, operasi, e);
    }

    private static void tampilkanGagalMemuat(String operasi, SQLException e) {
        catatKesalahanDatabase(operasi, e);
        javax.swing.SwingUtilities.invokeLater(() ->
                views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Data siswa gagal dimuat. Silakan coba lagi."));
    }

    public String getIdSiswa() {
        return idSiswa;
    }

    public void setIdSiswa() {
        this.idSiswa = UUID.randomUUID().toString();
        this.id = this.idSiswa;
    }

    public String getNis() {
        return nis;
    }

    public void setNis(String nis) {
        this.nis = nis;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public void setNamaLengkap(String namaLengkap) {
        this.namaLengkap = namaLengkap;
        this.nama = namaLengkap;
    }

    public String getNamaWali() {
        return namaWali;
    }

    public void setNamaWali(String namaWali) {
        this.namaWali = namaWali;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public String getStatusSiswa() {
        return statusSiswa;
    }

    public void setStatusSiswa(String statusSiswa) {
        this.statusSiswa = statusSiswa;
    }

    public String getIdPendaftar() {
        return idPendaftar;
    }

    public void setIdPendaftar(String idPendaftar) {
        this.idPendaftar = idPendaftar;
    }

    public String getKelas() {
        return kelas;
    }

    public void setKelas(String kelas) {
        this.kelas = kelas;
    }

    public String getNamaKelas() {
        return namaKelas;
    }

    public void setNamaKelas(String namaKelas) {
        this.namaKelas = namaKelas;
    }
    
    // getter dan setter untuk atribut dari parent yang digunakan langsung
    public String getJenisKelamin() {
        return jenisKelamin;
    }
    
    public void setNoTelepon(String noTelepon) {
        this.noTelepon = noTelepon;
        super.setNoTelepon(noTelepon);
    }

    // CRUD 
    private String ambilIdSemesterAktif(Connection conn) throws SQLException {
        String sql = "SELECT sem.id_semester FROM semester sem "
                + "JOIN tahun_pelajaran tp ON tp.id_tahun = sem.id_tahun "
                + "WHERE sem.status = 'Aktif' AND tp.status = 'Aktif' FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) {
                throw new SQLException("Semester aktif belum tersedia");
            }
            String idSemester = rs.getString("id_semester");
            if (rs.next()) {
                throw new SQLException("Terdapat lebih dari satu semester aktif");
            }
            return idSemester;
        }
    }

    private String ambilIdSemesterPendaftar(Connection conn) throws SQLException {
        String sql = "SELECT sem.id_semester FROM pendaftar p "
                + "JOIN periode_ppdb pp ON pp.id_periode = p.id_periode "
                + "JOIN semester sem ON sem.id_tahun = pp.id_tahun "
                + "WHERE p.id_pendaftar = ? AND p.status = 'Diterima' "
                + "AND (sem.status = 'Aktif' OR (sem.nama_semester = 'Ganjil' AND NOT EXISTS "
                + "(SELECT 1 FROM semester aktif WHERE aktif.id_tahun = pp.id_tahun AND aktif.status = 'Aktif'))) "
                + "FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idPendaftar);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Pendaftar diterima dan semester ganjil tujuan harus tersedia");
                }
                String idSemester = rs.getString(1);
                if (rs.next()) {
                    throw new SQLException("Terdapat lebih dari satu semester ganjil tujuan");
                }
                return idSemester;
            }
        }
    }

    // Tambah Siswa
    public boolean tambah() {
        String sqlSiswa = "INSERT INTO siswa "
                + "(id_siswa, nis, nama_lengkap, jenis_kelamin, nama_wali, alamat, "
                + "status_siswa, id_pendaftar) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        String sqlKelas = "INSERT INTO riwayat_kelas (id_riwayat, id_siswa, id_kelas, id_semester) "
                + "VALUES (?, ?, ?, ?)";
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("database connection unavailable");
            }
            conn.setAutoCommit(false);
            boolean selesai = false;
            try {
                String idSemester;
                if (idPendaftar != null && !idPendaftar.isEmpty()) {
                    idSemester = ambilIdSemesterPendaftar(conn);
                } else {
                    idSemester = ambilIdSemesterAktif(conn);
                }
                try (PreparedStatement psSiswa = conn.prepareStatement(sqlSiswa);
                        PreparedStatement psKelas = conn.prepareStatement(sqlKelas)) {
                    psSiswa.setString(1, idSiswa);
                    psSiswa.setString(2, nis);
                    psSiswa.setString(3, namaLengkap);
                    psSiswa.setString(4, jenisKelamin);
                    psSiswa.setString(5, namaWali);
                    psSiswa.setString(6, alamat);
                    psSiswa.setString(7, statusSiswa);
                    psSiswa.setString(8, idPendaftar);
                    if (psSiswa.executeUpdate() != 1) {
                        throw new SQLException("Data siswa gagal ditambahkan");
                    }
                    psKelas.setString(1, UUID.randomUUID().toString());
                    psKelas.setString(2, idSiswa);
                    psKelas.setString(3, kelas);
                    psKelas.setString(4, idSemester);
                    if (psKelas.executeUpdate() != 1) {
                        throw new SQLException("Riwayat kelas gagal ditambahkan");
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
            catatKesalahanDatabase("gagal menambah siswa", e);
            return false;
        }
    }

    // Ubah Siswa
    public boolean ubah() {
        String sqlSiswa = "UPDATE siswa SET nis = ?, nama_lengkap = ?, jenis_kelamin = ?, "
                + "nama_wali = ?, alamat = ? WHERE id_siswa = ?";
        String sqlCekSiswa = "SELECT id_siswa FROM siswa WHERE id_siswa = ? FOR UPDATE";
        String sqlCariRiwayat = "SELECT id_riwayat, id_kelas FROM riwayat_kelas "
                + "WHERE id_siswa = ? AND id_semester = ? FOR UPDATE";
        String sqlUbahRiwayat = "UPDATE riwayat_kelas SET id_kelas = ? WHERE id_riwayat = ?";
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("database connection unavailable");
            }
            conn.setAutoCommit(false);
            boolean selesai = false;
            try {
                String idSemester = ambilIdSemesterAktif(conn);
                try (PreparedStatement ps = conn.prepareStatement(sqlCekSiswa)) {
                    ps.setString(1, idSiswa);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Siswa tidak ditemukan");
                        }
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(sqlSiswa)) {
                    ps.setString(1, nis);
                    ps.setString(2, namaLengkap);
                    ps.setString(3, jenisKelamin);
                    ps.setString(4, namaWali);
                    ps.setString(5, alamat);
                    ps.setString(6, idSiswa);
                    ps.executeUpdate();
                }
                String idRiwayat = null;
                String idKelasLama = null;
                try (PreparedStatement ps = conn.prepareStatement(sqlCariRiwayat)) {
                    ps.setString(1, idSiswa);
                    ps.setString(2, idSemester);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            idRiwayat = rs.getString("id_riwayat");
                            idKelasLama = rs.getString("id_kelas");
                        }
                    }
                }
                if (idRiwayat != null && kelas != null && !kelas.equals(idKelasLama)) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "SELECT id_absensi FROM absensi WHERE id_riwayat = ? LIMIT 1 FOR UPDATE")) {
                        ps.setString(1, idRiwayat);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (rs.next()) {
                                throw new SQLException("Kelas tidak dapat diubah karena absensi semester sudah tercatat");
                            }
                        }
                    }
                    try (PreparedStatement ps = conn.prepareStatement(sqlUbahRiwayat)) {
                        ps.setString(1, kelas);
                        ps.setString(2, idRiwayat);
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
            catatKesalahanDatabase("gagal mengubah siswa", e);
            return false;
        }
    }

    // Hapus Siswa
    public boolean nonaktifkan() {
        String sql = "UPDATE siswa SET status_siswa = 'Tidak Aktif' "
                + "WHERE id_siswa = ? AND status_siswa = 'Aktif'";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("database connection unavailable");
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, idSiswa);
                if (ps.executeUpdate() > 0) {
                    return true;
                }
            }
            views.dialog.info.ModalWarning.showWarning(null, "Validasi",
                    "Siswa tidak ditemukan atau sudah tidak aktif.");
            return false;
        } catch (SQLException e) {
            catatKesalahanDatabase("gagal menonaktifkan siswa", e);
            return false;
        }
    }

    // Menggunakan view: view_data_siswa
    //
    // CREATE OR REPLACE VIEW view_data_siswa AS
    // SELECT s.id_siswa, s.nis, s.nama_lengkap, s.jenis_kelamin, s.nama_wali, s.alamat,
    //        s.status_siswa, s.id_pendaftar, rk.id_kelas, k.nama_kelas, rk.id_semester
    // FROM siswa s
    // LEFT JOIN riwayat_kelas rk ON rk.id_siswa = s.id_siswa
    //   AND rk.id_semester = (SELECT id_semester FROM semester WHERE status = 'Aktif' LIMIT 1)
    // LEFT JOIN kelas k ON k.id_kelas = rk.id_kelas;
    //
    // Tampil Semua Siswa
    public List<modelSiswa> tampilsemua() {
        List<modelSiswa> daftar = new ArrayList<>();
        String sql = "SELECT * FROM view_data_siswa WHERE status_siswa = 'Aktif' ORDER BY nama_lengkap ASC";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                modelSiswa siswa = new modelSiswa(
                        rs.getString("id_siswa"),
                        rs.getString("nis"),
                        rs.getString("nama_lengkap"),
                        rs.getString("jenis_kelamin"),
                        rs.getString("nama_wali"),
                        rs.getString("alamat"),
                        rs.getString("status_siswa"),
                        rs.getString("id_pendaftar"),
                        rs.getString("id_kelas"),
                        rs.getString("nama_kelas")
                );
                daftar.add(siswa);
            }
        } catch (SQLException e) {
            tampilkanGagalMemuat("gagal menampilkan siswa", e);
        }
        return daftar;
    }

    // Tampil Semua Siswa yang memiliki kelas di semester aktif
    public List<modelSiswa> tampilSemuaSiswaYangMemilikiKelas() {
        List<modelSiswa> daftar = new ArrayList<>();
        String sql = "SELECT * FROM view_data_siswa "
                + "WHERE id_kelas IS NOT NULL "
                + "AND status_siswa = 'Aktif' "
                + "AND id_semester = (SELECT id_semester FROM semester WHERE status = 'Aktif' LIMIT 1) "
                + "ORDER BY nama_lengkap ASC";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                modelSiswa siswa = new modelSiswa(
                        rs.getString("id_siswa"),
                        rs.getString("nis"),
                        rs.getString("nama_lengkap"),
                        rs.getString("jenis_kelamin"),
                        rs.getString("nama_wali"),
                        rs.getString("alamat"),
                        rs.getString("status_siswa"),
                        rs.getString("id_pendaftar"),
                        rs.getString("id_kelas"),
                        rs.getString("nama_kelas")
                );
                daftar.add(siswa);
            }
        } catch (SQLException e) {
            tampilkanGagalMemuat("gagal menampilkan siswa berdasarkan kelas", e);
        }
        return daftar;
    }

    // Menampilkan siswa berdasarkan kelas tertentu di semester aktif
    // Menggunakan view: view_data_siswa
    public List<modelSiswa> tampilBerdasarkanKelas(String idKelas) {
        List<modelSiswa> daftar = new ArrayList<>();
        String sql = "SELECT * FROM view_data_siswa "
                + "WHERE id_kelas = ? AND status_siswa = 'Aktif' "
                + "AND id_semester = (SELECT id_semester FROM semester WHERE status = 'Aktif' LIMIT 1) "
                + "ORDER BY nama_lengkap ASC";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idKelas);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                modelSiswa siswa = new modelSiswa(
                        rs.getString("id_siswa"),
                        rs.getString("nis"),
                        rs.getString("nama_lengkap"),
                        rs.getString("jenis_kelamin"),
                        rs.getString("nama_wali"),
                        rs.getString("alamat"),
                        rs.getString("status_siswa"),
                        rs.getString("id_pendaftar"),
                        rs.getString("id_kelas"),
                        rs.getString("nama_kelas")
                );
                daftar.add(siswa);
            }
        } catch (SQLException e) {
            tampilkanGagalMemuat("gagal menampilkan siswa berdasarkan kelas", e);
        }
        return daftar;
    }

    //Index untuk pencarian nama:
    //CREATE INDEX idx_siswa_nama_lengkap ON siswa (nama_lengkap);
    //CREATE INDEX idx_siswa_nis ON siswa (nis);
    // Method cari siswa
    public List<modelSiswa> cariSiswa(String keyword) {
        return cariSiswa(keyword, null);
    }

    public List<modelSiswa> cariSiswa(String keyword, String idKelas) {
        List<modelSiswa> daftar = new ArrayList<>();
        String sql = "SELECT * FROM view_data_siswa "
                + "WHERE (nis LIKE ? OR nama_lengkap LIKE ?) "
                + "AND status_siswa = 'Aktif' "
                + "AND id_semester = (SELECT id_semester FROM semester WHERE status = 'Aktif' LIMIT 1) ";
        if (idKelas != null) {
            sql += "AND id_kelas = ? ";
        }
        sql += "ORDER BY nama_lengkap ASC";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);
            String pola = "%" + keyword.trim() + "%";
            ps.setString(1, pola);
            ps.setString(2, pola);
            if (idKelas != null) {
                ps.setString(3, idKelas);
            }

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                modelSiswa siswa = new modelSiswa(
                        rs.getString("id_siswa"),
                        rs.getString("nis"),
                        rs.getString("nama_lengkap"),
                        rs.getString("jenis_kelamin"),
                        rs.getString("nama_wali"),
                        rs.getString("alamat"),
                        rs.getString("status_siswa"),
                        rs.getString("id_pendaftar"),
                        rs.getString("id_kelas"),
                        rs.getString("nama_kelas")
                );
                daftar.add(siswa);
            }
        } catch (SQLException e) {
            tampilkanGagalMemuat("gagal mencari siswa", e);
        }
        return daftar;
    }

    // Method cari siswa yang memiliki kelas (untuk filter "Semua Kelas")
    public List<modelSiswa> cariSiswaYangMemilikiKelas(String keyword) {
        List<modelSiswa> daftar = new ArrayList<>();
        String sql = "SELECT * FROM view_data_siswa "
                + "WHERE (nis LIKE ? OR nama_lengkap LIKE ?) "
                + "AND id_kelas IS NOT NULL "
                + "AND status_siswa = 'Aktif' "
                + "AND id_semester = (SELECT id_semester FROM semester WHERE status = 'Aktif' LIMIT 1) "
                + "ORDER BY nama_lengkap ASC";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);
            String pola = "%" + keyword.trim() + "%";
            ps.setString(1, pola);
            ps.setString(2, pola);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                modelSiswa siswa = new modelSiswa(
                        rs.getString("id_siswa"),
                        rs.getString("nis"),
                        rs.getString("nama_lengkap"),
                        rs.getString("jenis_kelamin"),
                        rs.getString("nama_wali"),
                        rs.getString("alamat"),
                        rs.getString("status_siswa"),
                        rs.getString("id_pendaftar"),
                        rs.getString("id_kelas"),
                        rs.getString("nama_kelas")
                );
                daftar.add(siswa);
            }
        } catch (SQLException e) {
            tampilkanGagalMemuat("gagal mencari siswa dengan kelas", e);
        }
        return daftar;
    }

    public List<modelSemester> daftarSemesterTujuanKenaikan() {
        List<modelSemester> daftar = new ArrayList<>();
        String sql = "SELECT t.id_semester, t.id_tahun, t.nama_semester, "
                + "t.tanggal_mulai, t.tanggal_selesai, t.status "
                + "FROM semester t JOIN tahun_pelajaran tujuan ON tujuan.id_tahun = t.id_tahun "
                + "JOIN semester a ON a.status = 'Aktif' AND a.nama_semester = 'Genap' "
                + "JOIN tahun_pelajaran asal ON asal.id_tahun = a.id_tahun "
                + "WHERE asal.status = 'Aktif' AND tujuan.status = 'Tidak Aktif' "
                + "AND asal.nama_tahun REGEXP '^[0-9]{4}/[0-9]{4}$' "
                + "AND tujuan.nama_tahun = CONCAT(CAST(LEFT(asal.nama_tahun, 4) AS UNSIGNED) + 1, '/', "
                + "CAST(LEFT(asal.nama_tahun, 4) AS UNSIGNED) + 2) "
                + "AND t.nama_semester = 'Ganjil' AND t.tanggal_mulai > a.tanggal_selesai "
                + "AND a.tanggal_selesai < DATE(UTC_TIMESTAMP() + INTERVAL 7 HOUR) ORDER BY t.tanggal_mulai";
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("database connection unavailable");
            }
            try (PreparedStatement ps = conn.prepareStatement(sql);
                    ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(new modelSemester(rs.getString("id_semester"), rs.getString("id_tahun"),
                            rs.getString("nama_semester"), rs.getString("tanggal_mulai"),
                            rs.getString("tanggal_selesai"), rs.getString("status")));
                }
            }
        } catch (SQLException e) {
            tampilkanGagalMemuat("gagal mengambil semester tujuan", e);
        }
        return daftar;
    }

    public boolean naikkanKelas(List<String> daftarIdSiswa, String idKelasAsal,
            String idKelasTujuan, String idSemesterTujuan) {
        String sqlSemester = "SELECT a.id_semester FROM semester a JOIN semester t ON t.id_semester = ? "
                + "JOIN tahun_pelajaran asal ON asal.id_tahun = a.id_tahun "
                + "JOIN tahun_pelajaran tujuan ON tujuan.id_tahun = t.id_tahun "
                + "JOIN kelas ka ON ka.id_kelas = ? JOIN kelas kt ON kt.id_kelas = ? "
                + "WHERE a.status = 'Aktif' AND a.nama_semester = 'Genap' AND asal.status = 'Aktif' "
                + "AND tujuan.status = 'Tidak Aktif' AND asal.nama_tahun REGEXP '^[0-9]{4}/[0-9]{4}$' "
                + "AND tujuan.nama_tahun = CONCAT(CAST(LEFT(asal.nama_tahun, 4) AS UNSIGNED) + 1, '/', "
                + "CAST(LEFT(asal.nama_tahun, 4) AS UNSIGNED) + 2) "
                + "AND t.nama_semester = 'Ganjil' AND t.tanggal_mulai > a.tanggal_selesai "
                + "AND a.tanggal_selesai < DATE(UTC_TIMESTAMP() + INTERVAL 7 HOUR) "
                + "AND ((ka.tingkat = 'VII' AND kt.tingkat = 'VIII') "
                + "OR (ka.tingkat = 'VIII' AND kt.tingkat = 'IX')) FOR UPDATE";
        String sqlAsal = "SELECT rk.id_riwayat FROM riwayat_kelas rk "
                + "JOIN siswa s ON s.id_siswa = rk.id_siswa "
                + "WHERE rk.id_siswa = ? AND rk.id_kelas = ? AND rk.id_semester = ? "
                + "AND s.status_siswa = 'Aktif' FOR UPDATE";
        String sqlTambah = "INSERT INTO riwayat_kelas (id_riwayat, id_siswa, id_kelas, id_semester) "
                + "VALUES (?, ?, ?, ?)";
        if (daftarIdSiswa == null || daftarIdSiswa.isEmpty() || idKelasAsal.equals(idKelasTujuan)) {
            return false;
        }
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("database connection unavailable");
            }
            conn.setAutoCommit(false);
            boolean selesai = false;
            try {
                String idSemesterAsal;
                try (PreparedStatement ps = conn.prepareStatement(sqlSemester)) {
                    ps.setString(1, idSemesterTujuan);
                    ps.setString(2, idKelasAsal);
                    ps.setString(3, idKelasTujuan);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Kenaikan hanya setelah genap berakhir ke tahun ajaran berikutnya");
                        }
                        idSemesterAsal = rs.getString("id_semester");
                        if (rs.next()) {
                            throw new SQLException("Terdapat lebih dari satu semester aktif");
                        }
                    }
                }
                List<String> idTerurut = new ArrayList<>(daftarIdSiswa);
                java.util.Collections.sort(idTerurut);
                try (PreparedStatement psAsal = conn.prepareStatement(sqlAsal);
                        PreparedStatement psTambah = conn.prepareStatement(sqlTambah)) {
                    for (String idSiswa : idTerurut) {
                        psAsal.setString(1, idSiswa);
                        psAsal.setString(2, idKelasAsal);
                        psAsal.setString(3, idSemesterAsal);
                        try (ResultSet rs = psAsal.executeQuery()) {
                            if (!rs.next()) {
                                throw new SQLException("Siswa tidak aktif atau kelas asal sudah berubah");
                            }
                        }
                        try (PreparedStatement cek = conn.prepareStatement(
                                "SELECT id_riwayat, id_kelas FROM riwayat_kelas WHERE id_siswa = ? AND id_semester = ? FOR UPDATE")) {
                            cek.setString(1, idSiswa);
                            cek.setString(2, idSemesterTujuan);
                            try (ResultSet rs = cek.executeQuery()) {
                                if (rs.next()) {
                                    if (idKelasTujuan.equals(rs.getString("id_kelas"))) {
                                        continue;
                                    }
                                    throw new SQLException("Siswa sudah memiliki kelas lain pada semester tujuan");
                                }
                            }
                        }
                        psTambah.setString(1, UUID.randomUUID().toString());
                        psTambah.setString(2, idSiswa);
                        psTambah.setString(3, idKelasTujuan);
                        psTambah.setString(4, idSemesterTujuan);
                        if (psTambah.executeUpdate() != 1) {
                            throw new SQLException("Riwayat kelas tujuan gagal ditambahkan");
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
        } catch (SQLException e) {
            catatKesalahanDatabase("gagal menaikkan kelas siswa", e);
            return false;
        }
    }

    // Meluluskan siswa kelas IX dengan set status menjadi Tidak Aktif
    public boolean luluskanSiswa(List<String> daftarIdSiswa, String idKelasAsal) {
        if (daftarIdSiswa == null || daftarIdSiswa.isEmpty()) {
            return false;
        }
        String sqlCek = "SELECT s.id_siswa FROM siswa s "
                + "JOIN riwayat_kelas rk ON rk.id_siswa = s.id_siswa "
                + "JOIN semester sem ON sem.id_semester = rk.id_semester "
                + "JOIN kelas k ON k.id_kelas = rk.id_kelas "
                + "WHERE s.id_siswa = ? AND s.status_siswa = 'Aktif' AND rk.id_kelas = ? "
                + "AND sem.status = 'Aktif' AND sem.nama_semester = 'Genap' AND k.tingkat = 'IX' FOR UPDATE";
        modelSemester semester = new modelSemester().ambilSemesterAktif();
        if (semester == null || !"Genap".equals(semester.getNamaSemester())
                || !java.time.LocalDate.now(java.time.ZoneId.of("Asia/Jakarta"))
                        .isAfter(java.time.LocalDate.parse(semester.getTanggalSelesai()))) {
            views.dialog.info.ModalGagal.showGagal(null, "Validasi", "Kelulusan diproses setelah semester genap berakhir");
            return false;
        }
        String sqlNonaktifkan = "UPDATE siswa SET status_siswa = 'Tidak Aktif' WHERE id_siswa = ? AND status_siswa = 'Aktif'";
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("database connection unavailable");
            }
            conn.setAutoCommit(false);
            boolean selesai = false;
            try {
                List<String> idTerurut = new ArrayList<>(daftarIdSiswa);
                java.util.Collections.sort(idTerurut);
                try (PreparedStatement cek = conn.prepareStatement(sqlCek);
                        PreparedStatement ubah = conn.prepareStatement(sqlNonaktifkan)) {
                    for (String idSiswa : idTerurut) {
                        cek.setString(1, idSiswa);
                        cek.setString(2, idKelasAsal);
                        try (ResultSet rs = cek.executeQuery()) {
                            if (!rs.next()) {
                                throw new SQLException("Siswa harus aktif di kelas IX pada semester genap");
                            }
                        }
                        ubah.setString(1, idSiswa);
                        if (ubah.executeUpdate() != 1) {
                            throw new SQLException("Status siswa gagal diubah");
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
        } catch (SQLException e) {
            catatKesalahanDatabase("gagal memproses kelulusan siswa", e);
            return false;
        }
    }
}
