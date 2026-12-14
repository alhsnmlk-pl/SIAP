package models;

import config.koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class modelAbsensi {
    private String idAbsensi;
    private String tanggal;
    private String status;
    private String berangkatPada;
    private String pulangPada;
    private String metodeBerangkat;
    private String metodePulang;
    private String catatan;
    private String idRiwayat;
    private String idAturan;
    private String dicatatOleh;
    private String idSiswa;
    
    // field tambahan untuk join dengan tabel lain
    private String nis;
    private String namaSiswa;
    private String namaKelas;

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

    public void setIdAbsensi() {
        this.idAbsensi = UUID.randomUUID().toString();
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

    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }

    public String getIdRiwayat() {
        return idRiwayat;
    }

    public void setIdRiwayat(String idRiwayat) {
        this.idRiwayat = idRiwayat;
    }

    public String getIdAturan() {
        return idAturan;
    }

    public void setIdAturan(String idAturan) {
        this.idAturan = idAturan;
    }

    public String getDicatatOleh() {
        return dicatatOleh;
    }

    public void setDicatatOleh(String dicatatOleh) {
        this.dicatatOleh = dicatatOleh;
    }

    public String getIdSiswa() {
        return idSiswa;
    }

    public void setIdSiswa(String idSiswa) {
        this.idSiswa = idSiswa;
    }
    
    // getter dan setter untuk field tambahan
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

    // tambah absensi
    public boolean tambah() {
        // query untuk insert absensi
        String sql = "INSERT INTO absensi "
                + "(id_absensi, tanggal, status, berangkat_pada, pulang_pada, "
                + "metode_berangkat, metode_pulang, catatan, id_riwayat, id_aturan, dicatat_oleh) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try {
            // ambil koneksi database
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            
            // set parameter
            ps.setString(1, idAbsensi);
            ps.setString(2, tanggal);
            ps.setString(3, status);
            ps.setString(4, berangkatPada);
            ps.setString(5, pulangPada);
            ps.setString(6, metodeBerangkat);
            ps.setString(7, metodePulang);
            ps.setString(8, catatan);
            ps.setString(9, idRiwayat);
            ps.setString(10, idAturan);
            ps.setString(11, dicatatOleh);

            // eksekusi query
            return ps.executeUpdate() > 0;
            
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menambah absensi: " + e.getMessage());
            return false;
        }
    }

    // ubah absensi
    public boolean ubah() {
        // query untuk update absensi
        String sql = "UPDATE absensi SET "
                + "tanggal = ?, status = ?, berangkat_pada = ?, pulang_pada = ?, "
                + "metode_berangkat = ?, metode_pulang = ?, catatan = ? "
                + "WHERE id_absensi = ?";

        try {
            // ambil koneksi database
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            
            // set parameter
            ps.setString(1, tanggal);
            ps.setString(2, status);
            ps.setString(3, berangkatPada);
            ps.setString(4, pulangPada);
            ps.setString(5, metodeBerangkat);
            ps.setString(6, metodePulang);
            ps.setString(7, catatan);
            ps.setString(8, idAbsensi);

            // eksekusi query
            return ps.executeUpdate() > 0;
            
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal mengubah absensi: " + e.getMessage());
            return false;
        }
    }

    // hapus absensi
    public boolean hapus() {
        // query untuk delete absensi
        String sql = "DELETE FROM absensi WHERE id_absensi = ?";

        try {
            // ambil koneksi database
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            
            // set parameter
            ps.setString(1, idAbsensi);

            // eksekusi query
            return ps.executeUpdate() > 0;
            
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menghapus absensi: " + e.getMessage());
            return false;
        }
    }

    // tampil semua absensi
    public List<modelAbsensi> tampilsemua() {
        // buat list untuk nyimpen hasil
        List<modelAbsensi> daftar = new ArrayList<>();
        
        // query untuk ambil semua absensi
        String sql = "SELECT a.*, rk.id_siswa FROM absensi a "
                + "INNER JOIN riwayat_kelas rk ON rk.id_riwayat = a.id_riwayat "
                + "ORDER BY a.tanggal DESC, a.berangkat_pada DESC";

        try {
            // ambil koneksi database
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            
            // eksekusi query
            ResultSet rs = ps.executeQuery();
            
            // looping hasil query
            while (rs.next()) {
                // buat object absensi dari result set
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
                
                // tambahin ke list
                daftar.add(absensi);
            }
            
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menampilkan absensi: " + e.getMessage());
        }

        // return list
        return daftar;
    }
    
    // tampil absensi berdasarkan tanggal saja
    public List<modelAbsensi> tampilBerdasarkanTanggal(String tanggalCari) {
        // buat list untuk nyimpen hasil
        List<modelAbsensi> daftar = new ArrayList<>();
        
        // query untuk ambil absensi dengan join siswa dan kelas
        String sql = "SELECT a.*, s.nis, s.nama_lengkap, k.nama_kelas, rk.id_siswa "
                + "FROM absensi a "
                + "INNER JOIN riwayat_kelas rk ON rk.id_riwayat = a.id_riwayat "
                + "INNER JOIN siswa s ON s.id_siswa = rk.id_siswa "
                + "INNER JOIN kelas k ON k.id_kelas = rk.id_kelas "
                + "WHERE a.tanggal = ? "
                + "ORDER BY a.berangkat_pada ASC";

        try {
            // ambil koneksi database
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            
            // set parameter
            ps.setString(1, tanggalCari);
            
            // eksekusi query
            ResultSet rs = ps.executeQuery();
            
            // looping hasil query
            while (rs.next()) {
                // buat object absensi dari result set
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
                
                // set data tambahan dari join
                absensi.setNis(rs.getString("nis"));
                absensi.setNamaSiswa(rs.getString("nama_lengkap"));
                absensi.setNamaKelas(rs.getString("nama_kelas"));
                
                // tambahin ke list
                daftar.add(absensi);
            }
            
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menampilkan absensi: " + e.getMessage());
        }

        // return list
        return daftar;
    }

    // tampil absensi berdasarkan tanggal dan kelas
    public List<modelAbsensi> tampilBerdasarkanTanggalDanKelas(String tanggalCari, String idKelas) {
        // buat list untuk nyimpen hasil
        List<modelAbsensi> daftar = new ArrayList<>();
        
        // query untuk ambil absensi dengan filter tanggal dan kelas
        String sql = "SELECT a.*, rk.id_siswa FROM absensi a "
                + "INNER JOIN riwayat_kelas rk ON rk.id_riwayat = a.id_riwayat "
                + "WHERE a.tanggal = ? AND rk.id_kelas = ? "
                + "ORDER BY a.berangkat_pada ASC";

        try {
            // ambil koneksi database
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            
            // set parameter
            ps.setString(1, tanggalCari);
            ps.setString(2, idKelas);
            
            // eksekusi query
            ResultSet rs = ps.executeQuery();
            
            // looping hasil query
            while (rs.next()) {
                // buat object absensi dari result set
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
                
                // tambahin ke list
                daftar.add(absensi);
            }
            
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menampilkan absensi: " + e.getMessage());
        }

        // return list
        return daftar;
    }

    // cek apakah siswa sudah absen hari ini
    public boolean cekSudahAbsen(String idSiswaCari, String tanggalCari) {
        // query untuk cari absensi berdasarkan siswa dan tanggal
        String sql = "SELECT COUNT(*) as jumlah FROM absensi a "
                + "INNER JOIN riwayat_kelas rk ON rk.id_riwayat = a.id_riwayat "
                + "WHERE rk.id_siswa = ? AND a.tanggal = ?";

        try {
            // ambil koneksi database
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            
            // set parameter
            ps.setString(1, idSiswaCari);
            ps.setString(2, tanggalCari);
            
            // eksekusi query
            ResultSet rs = ps.executeQuery();
            
            // kalau ada hasil
            if (rs.next()) {
                // ambil jumlah
                int jumlah = rs.getInt("jumlah");
                
                // kalau jumlah lebih dari 0 berarti sudah absen
                return jumlah > 0;
            }
            
            // return false karena tidak ada hasil
            return false;
            
        } catch (SQLException e) {
            // kalau ada error return false
            return false;
        }
    }
    
    // ambil data absensi hari ini untuk siswa tertentu
    public modelAbsensi ambilAbsensiHariIni(String idSiswaCari, String tanggalCari) {
        // query untuk ambil absensi
        String sql = "SELECT a.*, rk.id_siswa FROM absensi a "
                + "INNER JOIN riwayat_kelas rk ON rk.id_riwayat = a.id_riwayat "
                + "WHERE rk.id_siswa = ? AND a.tanggal = ? "
                + "LIMIT 1";

        try {
            // ambil koneksi database
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            
            // set parameter
            ps.setString(1, idSiswaCari);
            ps.setString(2, tanggalCari);
            
            // eksekusi query
            ResultSet rs = ps.executeQuery();
            
            // kalau ada hasil
            if (rs.next()) {
                // buat object absensi dari result set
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
                
                return absensi;
            }
            
            // return null kalau tidak ada
            return null;
            
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal mengambil data absensi: " + e.getMessage());
            return null;
        }
    }

    // helper method untuk ambil id riwayat dari id siswa
    public String ambilIdRiwayat(String idSiswaCari) {
        // query untuk cari id riwayat
        String sql = "SELECT id_riwayat FROM riwayat_kelas WHERE id_siswa = ? LIMIT 1";

        try {
            // ambil koneksi database
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            
            // set parameter
            ps.setString(1, idSiswaCari);
            
            // eksekusi query
            ResultSet rs = ps.executeQuery();
            
            // kalau ada hasil
            if (rs.next()) {
                // return id riwayat
                return rs.getString("id_riwayat");
            }
            
            // return null kalau tidak ada
            return null;
            
        } catch (SQLException e) {
            // kalau ada error return null
            return null;
        }
    }

    // helper method untuk ambil id aturan absensi aktif
    public String ambilIdAturan() {
        // query untuk cari id aturan
        String sql = "SELECT id_aturan FROM aturan_absensi LIMIT 1";

        try {
            // ambil koneksi database
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            
            // eksekusi query
            ResultSet rs = ps.executeQuery();
            
            // kalau ada hasil
            if (rs.next()) {
                // return id aturan
                return rs.getString("id_aturan");
            }
            
            // return null kalau tidak ada
            return null;
            
        } catch (SQLException e) {
            // kalau ada error return null
            return null;
        }
    }
}
