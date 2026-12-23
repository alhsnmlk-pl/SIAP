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


    public boolean tambahBerangkat(String idSiswa, String tanggal, String status, 
            String waktu, String metode, String catatan, String dicatatOleh) {
        
        String sql = "INSERT INTO absensi "
                + "(id_absensi, tanggal, status, berangkat_pada, metode_berangkat, "
                + "catatan, id_riwayat, id_aturan, dicatat_oleh) "
                + "SELECT ?, ?, ?, ?, ?, ?, rk.id_riwayat, aa.id_aturan, ? "
                + "FROM riwayat_kelas rk "
                + "JOIN siswa s ON s.id_siswa = rk.id_siswa "
                + "JOIN aturan_absensi aa ON aa.id_semester = rk.id_semester "
                + "WHERE rk.id_siswa = ? AND s.status_siswa = 'Aktif' "
                + "AND rk.id_semester = (SELECT id_semester FROM semester WHERE status='Aktif' LIMIT 1) "
                + "LIMIT 1";
        
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);
            
            ps.setString(1, UUID.randomUUID().toString());
            ps.setString(2, tanggal);
            ps.setString(3, status);
            ps.setString(4, tanggal + " " + waktu);
            ps.setString(5, metode);
            ps.setString(6, catatan);
            ps.setString(7, dicatatOleh);
            ps.setString(8, idSiswa);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", 
                    "Gagal menyimpan absensi berangkat: " + models.DatabaseErrorLogger.pesanAman(e));
            return false;
        }
    }

    // Tambah absensi manual untuk status Sakit, Izin, Alpa (tanpa waktu scan)
    // berangkat_pada dan pulang_pada akan NULL sehingga trigger log tidak jalan
    public boolean tambahManual(String idSiswa, String tanggal, String status, String catatan, String dicatatOleh) {
        // Validasi status harus Sakit, Izin, atau Alpa
        if (!status.equals("Sakit") && !status.equals("Izin") && !status.equals("Alpa")) {
            views.dialog.info.ModalGagal.showGagal(null, "Validasi Gagal", 
                    "Status manual hanya untuk Sakit, Izin, atau Alpa");
            return false;
        }
        
        String sql = "INSERT INTO absensi "
                + "(id_absensi, tanggal, status, berangkat_pada, pulang_pada, "
                + "metode_berangkat, metode_pulang, catatan, id_riwayat, id_aturan, dicatat_oleh) "
                + "SELECT ?, ?, ?, NULL, NULL, 'Manual', NULL, ?, rk.id_riwayat, aa.id_aturan, ? "
                + "FROM riwayat_kelas rk "
                + "JOIN siswa s ON s.id_siswa = rk.id_siswa "
                + "JOIN aturan_absensi aa ON aa.id_semester = rk.id_semester "
                + "WHERE rk.id_siswa = ? AND s.status_siswa = 'Aktif' "
                + "AND rk.id_semester = (SELECT id_semester FROM semester WHERE status='Aktif' LIMIT 1) "
                + "LIMIT 1";
        
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);
            
            ps.setString(1, UUID.randomUUID().toString());
            ps.setString(2, tanggal);
            ps.setString(3, status);
            ps.setString(4, catatan);
            ps.setString(5, dicatatOleh);
            ps.setString(6, idSiswa);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", 
                    "Gagal menyimpan absensi manual: " + models.DatabaseErrorLogger.pesanAman(e));
            return false;
        }
    }
    
    // Validasi apakah tanggal boleh untuk absen berdasarkan aturan absensi
    // Return: null jika boleh, pesan error jika tidak boleh
    public String validasiTanggalAbsensi(String tanggal) {
        try {
            // Parse tanggal untuk mendapatkan hari
            java.time.LocalDate localDate = java.time.LocalDate.parse(tanggal);
            int dayOfWeek = localDate.getDayOfWeek().getValue(); // 1=Monday, 7=Sunday
            
            // Ambil aturan absensi aktif
            modelAturanAbsensi aturan = new modelAturanAbsensi().ambilAturanSemesterAktif();
            if (aturan == null) {
                return "Tidak ada aturan absensi aktif. Hubungi administrator.";
            }
            
            modelSemester semester = new modelSemester().ambilSemesterAktif();
            if (semester == null || localDate.isBefore(java.time.LocalDate.parse(semester.getTanggalMulai()))
                    || localDate.isAfter(java.time.LocalDate.parse(semester.getTanggalSelesai()))) {
                return "Tanggal berada di luar semester aktif";
            }
            
            // Cek apakah hari ini termasuk hari aktif
            if (!aturan.isHariAktif(dayOfWeek)) {
                String[] namaHari = {"", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu"};
                return "Hari " + namaHari[dayOfWeek] + " bukan hari aktif absensi sesuai aturan yang berlaku.";
            }
            
            return null; // Validasi lolos
        } catch (Exception e) {
            return "Format tanggal absensi tidak valid.";
        }
    }
    
    // Update Absensi Pulang
    public boolean updatePulang(String idSiswa, String tanggal, String waktu, String metode) {
        
        String sql = "UPDATE absensi a "
                + "JOIN riwayat_kelas rk ON rk.id_riwayat = a.id_riwayat "
                + "JOIN siswa s ON s.id_siswa = rk.id_siswa "
                + "SET a.pulang_pada = ?, a.metode_pulang = ? "
                + "WHERE rk.id_siswa = ? AND s.status_siswa = 'Aktif' "
                + "AND a.tanggal = ? AND a.berangkat_pada IS NOT NULL AND a.pulang_pada IS NULL";
        
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);
            
            ps.setString(1, tanggal + " " + waktu);
            ps.setString(2, metode);
            ps.setString(3, idSiswa);
            ps.setString(4, tanggal);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", 
                    "Gagal menyimpan absensi pulang: " + models.DatabaseErrorLogger.pesanAman(e));
            return false;
        }
    }

    // Cek apakah siswa sudah absen berangkat pada tanggal tertentu
    public boolean cekSudahAbsen(String idSiswa, String tanggal) {
        String sql = "SELECT COUNT(*) AS jumlah "
                + "FROM absensi a "
                + "JOIN riwayat_kelas rk ON rk.id_riwayat = a.id_riwayat "
                + "WHERE rk.id_siswa = ? AND a.tanggal = ?";
        
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idSiswa);
            ps.setString(2, tanggal);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("jumlah") > 0;
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", 
                    "Gagal mengecek absensi: " + models.DatabaseErrorLogger.pesanAman(e));
        }
        return false;
    }

    // Hapus data absensi berdasarkan id_absensi.
    // Log absensi akan otomatis dihapus oleh database trigger
    public boolean hapus() {
        String sqlHapusAbsensi = "DELETE FROM absensi WHERE id_absensi = ?";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                return false;
            }

            try (PreparedStatement psAbsensi = conn.prepareStatement(sqlHapusAbsensi)) {
                psAbsensi.setString(1, idAbsensi);
                int jumlahDihapus = psAbsensi.executeUpdate();
                return jumlahDihapus > 0;
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal",
                    "Gagal menghapus data absensi: " + models.DatabaseErrorLogger.pesanAman(e));
            return false;
        }
    }

    // Menggunakan view: view_data_absensi
    //
    // CREATE OR REPLACE VIEW view_data_absensi AS
    // SELECT a.id_absensi, a.tanggal, a.status, a.berangkat_pada, a.pulang_pada,
    //        a.metode_berangkat, a.metode_pulang, a.catatan, a.id_riwayat, a.id_aturan, a.dicatat_oleh,
    //        s.id_siswa, s.nis, s.nama_lengkap, s.jenis_kelamin,
    //        k.id_kelas, k.nama_kelas, rk.id_semester, sm.nama_semester, aa.batas_masuk
    // FROM absensi a
    // JOIN riwayat_kelas rk ON a.id_riwayat = rk.id_riwayat
    // JOIN siswa s ON rk.id_siswa = s.id_siswa
    // LEFT JOIN kelas k ON rk.id_kelas = k.id_kelas
    // LEFT JOIN semester sm ON rk.id_semester = sm.id_semester
    // LEFT JOIN aturan_absensi aa ON a.id_aturan = aa.id_aturan;
    //
    // Tampil Semua Absensi
    public List<modelAbsensi> tampilsemua() {
        List<modelAbsensi> daftar = new ArrayList<>();

        String sql = "SELECT * FROM view_data_absensi "
                + "ORDER BY tanggal DESC, berangkat_pada DESC";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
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
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menampilkan absensi: " + models.DatabaseErrorLogger.pesanAman(e));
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

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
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
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menampilkan absensi: " + models.DatabaseErrorLogger.pesanAman(e));
        }

        return daftar;
    }

}
