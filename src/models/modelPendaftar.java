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
public class modelPendaftar extends Orang {

    private String idPendaftar, tanggalDaftar, nisn, namaLengkap,
            tempatLahir, tanggalLahir, agama, anakKe, jumlahSaudara,
            alamat, status, catatanVerifikasi, idPeriode, namaSekolah,
            alamatSekolah, namaIbu, namaBapak, pendidikanIbu, pendidikanBapak,
            pekerjaanIbu, pekerjaanBapak, penghasilan, noTeleponOrangTua, alamatOrangTua;

    public modelPendaftar() {
        super();
    }

    public modelPendaftar(String idPendaftar, String tanggalDaftar, String nisn, String namaLengkap,
            String jenisKelamin, String tempatLahir, String tanggalLahir, String agama,
            String anakKe, String jumlahSaudara, String alamat, String status,
            String catatanVerifikasi, String idPeriode, String namaSekolah, String alamatSekolah,
            String namaIbu, String namaBapak, String pendidikanIbu, String pendidikanBapak,
            String pekerjaanIbu, String pekerjaanBapak, String penghasilan, String noTeleponOrangTua,
            String alamatOrangTua) {
        super(idPendaftar, namaLengkap, jenisKelamin, noTeleponOrangTua);
        this.idPendaftar = idPendaftar;
        this.tanggalDaftar = tanggalDaftar;
        this.nisn = nisn;
        this.namaLengkap = namaLengkap;
        this.tempatLahir = tempatLahir;
        this.tanggalLahir = tanggalLahir;
        this.agama = agama;
        this.anakKe = anakKe;
        this.jumlahSaudara = jumlahSaudara;
        this.alamat = alamat;
        this.status = status;
        this.catatanVerifikasi = catatanVerifikasi;
        this.idPeriode = idPeriode;
        this.namaSekolah = namaSekolah;
        this.alamatSekolah = alamatSekolah;
        this.namaIbu = namaIbu;
        this.namaBapak = namaBapak;
        this.pendidikanIbu = pendidikanIbu;
        this.pendidikanBapak = pendidikanBapak;
        this.pekerjaanIbu = pekerjaanIbu;
        this.pekerjaanBapak = pekerjaanBapak;
        this.penghasilan = penghasilan;
        this.noTeleponOrangTua = noTeleponOrangTua;
        this.alamatOrangTua = alamatOrangTua;
    }

    // membuat id baru secara acak
    public void setIdPendaftar() {
        this.idPendaftar = UUID.randomUUID().toString();
        this.id = this.idPendaftar;
    }

    public String getIdPendaftar() {
        return idPendaftar;
    }

    public void setIdPendaftar(String idPendaftar) {
        this.idPendaftar = idPendaftar;
    }

    public String getTanggalDaftar() {
        return tanggalDaftar;
    }

    public void setTanggalDaftar(String tanggalDaftar) {
        this.tanggalDaftar = tanggalDaftar;
    }

    public String getNisn() {
        return nisn;
    }

    public void setNisn(String nisn) {
        this.nisn = nisn;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public void setNamaLengkap(String namaLengkap) {
        this.namaLengkap = namaLengkap;
        this.nama = namaLengkap;
    }

    // getter dan setter untuk atribut dari parent yang digunakan langsung
    public String getJenisKelamin() {
        return jenisKelamin;
    }

    public void setJenisKelamin(String jenisKelamin) {
        this.jenisKelamin = jenisKelamin;
        super.setJenisKelamin(jenisKelamin);
    }

    public String getTempatLahir() {
        return tempatLahir;
    }

    public void setTempatLahir(String tempatLahir) {
        this.tempatLahir = tempatLahir;
    }

    public String getTanggalLahir() {
        return tanggalLahir;
    }

    public void setTanggalLahir(String tanggalLahir) {
        this.tanggalLahir = tanggalLahir;
    }

    public String getAgama() {
        return agama;
    }

    public void setAgama(String agama) {
        this.agama = agama;
    }

    public String getAnakKe() {
        return anakKe;
    }

    public void setAnakKe(String anakKe) {
        this.anakKe = anakKe;
    }

    public String getJumlahSaudara() {
        return jumlahSaudara;
    }

    public void setJumlahSaudara(String jumlahSaudara) {
        this.jumlahSaudara = jumlahSaudara;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCatatanVerifikasi() {
        return catatanVerifikasi;
    }

    public void setCatatanVerifikasi(String catatanVerifikasi) {
        this.catatanVerifikasi = catatanVerifikasi;
    }

    public String getIdPeriode() {
        return idPeriode;
    }

    public void setIdPeriode(String idPeriode) {
        this.idPeriode = idPeriode;
    }

    public String getNamaSekolah() {
        return namaSekolah;
    }

    public void setNamaSekolah(String namaSekolah) {
        this.namaSekolah = namaSekolah;
    }

    public String getAlamatSekolah() {
        return alamatSekolah;
    }

    public void setAlamatSekolah(String alamatSekolah) {
        this.alamatSekolah = alamatSekolah;
    }

    public String getNamaIbu() {
        return namaIbu;
    }

    public void setNamaIbu(String namaIbu) {
        this.namaIbu = namaIbu;
    }

    public String getNamaBapak() {
        return namaBapak;
    }

    public void setNamaBapak(String namaBapak) {
        this.namaBapak = namaBapak;
    }

    public String getPendidikanIbu() {
        return pendidikanIbu;
    }

    public void setPendidikanIbu(String pendidikanIbu) {
        this.pendidikanIbu = pendidikanIbu;
    }

    public String getPendidikanBapak() {
        return pendidikanBapak;
    }

    public void setPendidikanBapak(String pendidikanBapak) {
        this.pendidikanBapak = pendidikanBapak;
    }

    public String getPekerjaanIbu() {
        return pekerjaanIbu;
    }

    public void setPekerjaanIbu(String pekerjaanIbu) {
        this.pekerjaanIbu = pekerjaanIbu;
    }

    public String getPekerjaanBapak() {
        return pekerjaanBapak;
    }

    public void setPekerjaanBapak(String pekerjaanBapak) {
        this.pekerjaanBapak = pekerjaanBapak;
    }

    public String getPenghasilan() {
        return penghasilan;
    }

    public void setPenghasilan(String penghasilan) {
        this.penghasilan = penghasilan;
    }

    public String getNoTeleponOrangTua() {
        return noTeleponOrangTua;
    }

    public void setNoTeleponOrangTua(String noTeleponOrangTua) {
        this.noTeleponOrangTua = noTeleponOrangTua;
    }

    public String getAlamatOrangTua() {
        return alamatOrangTua;
    }

    public void setAlamatOrangTua(String alamatOrangTua) {
        this.alamatOrangTua = alamatOrangTua;
    }

    // CRUD
    // Tambah
    public boolean tambah() {
        String sql = "INSERT INTO pendaftar ("
                + "id_pendaftar, tanggal_daftar, nisn, nama_lengkap, jenis_kelamin, "
                + "tempat_lahir, tanggal_lahir, agama, anak_ke, jumlah_saudara, "
                + "alamat, status, catatan_verifikasi, id_periode, nama_sekolah, "
                + "alamat_sekolah, nama_ibu, nama_bapak, pendidikan_ibu, pendidikan_bapak, "
                + "pekerjaan_ibu, pekerjaan_bapak, penghasilan, no_telepon_orang_tua, alamat_orang_tua) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idPendaftar);
            ps.setString(2, tanggalDaftar);
            ps.setString(3, nisn);
            ps.setString(4, namaLengkap);
            ps.setString(5, jenisKelamin);
            ps.setString(6, tempatLahir);
            ps.setString(7, tanggalLahir);
            ps.setString(8, agama);
            ps.setString(9, anakKe);
            ps.setString(10, jumlahSaudara);
            ps.setString(11, alamat);
            ps.setString(12, status);
            ps.setString(13, catatanVerifikasi);
            ps.setString(14, idPeriode);
            ps.setString(15, namaSekolah);
            ps.setString(16, alamatSekolah);
            ps.setString(17, namaIbu);
            ps.setString(18, namaBapak);
            ps.setString(19, pendidikanIbu);
            ps.setString(20, pendidikanBapak);
            ps.setString(21, pekerjaanIbu);
            ps.setString(22, pekerjaanBapak);
            ps.setString(23, penghasilan);
            ps.setString(24, noTeleponOrangTua);
            ps.setString(25, alamatOrangTua);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menambah data pendaftar: " + e.getMessage());
            return false;
        }
    }

    // Ubah (pendaftar dicari memakai nisn dan id periode)
    public boolean ubah() {
        try {
            Connection conn = koneksi.getConnection();
            
            // Jika status diubah menjadi 'Diterima', cek kuota terlebih dahulu
            if ("Diterima".equals(status)) {
                // Ambil status lama pendaftar
                String sqlCekStatus = "SELECT status FROM pendaftar WHERE nisn = ? AND id_periode = ?";
                PreparedStatement psCek = conn.prepareStatement(sqlCekStatus);
                psCek.setString(1, nisn);
                psCek.setString(2, idPeriode);
                ResultSet rsCek = psCek.executeQuery();
                
                String statusLama = null;
                if (rsCek.next()) {
                    statusLama = rsCek.getString("status");
                }
                
                // Hanya cek kuota jika status lama bukan 'Diterima' (mencegah double count)
                if (statusLama != null && !"Diterima".equals(statusLama)) {
                    // Ambil kuota periode
                    String sqlKuota = "SELECT kuota FROM periode_ppdb WHERE id_periode = ?";
                    PreparedStatement psKuota = conn.prepareStatement(sqlKuota);
                    psKuota.setString(1, idPeriode);
                    ResultSet rsKuota = psKuota.executeQuery();
                    
                    int kuota = 0;
                    if (rsKuota.next()) {
                        kuota = rsKuota.getInt("kuota");
                    }
                    
                    // Hitung jumlah yang sudah diterima
                    int jumlahDiterima = hitungJumlahDiterima(idPeriode);
                    
                    // Validasi kuota
                    if (jumlahDiterima >= kuota) {
                        views.dialog.info.ModalWarning.showWarning(null, "Kuota Penuh", 
                                "Kuota penerimaan periode ini sudah penuh (" + jumlahDiterima + "/" + kuota + ").");
                        return false;
                    }
                }
            }
            
            // Lakukan update jika validasi lolos
            String sql = "UPDATE pendaftar "
                    + "SET status = ?, catatan_verifikasi = ? "
                    + "WHERE nisn = ? AND id_periode = ?";
            
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, status);
            ps.setString(2, catatanVerifikasi);
            ps.setString(3, nisn);
            ps.setString(4, idPeriode);

            if (ps.executeUpdate() > 0) {
                return true;
            } else {
                views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Data pendaftar tidak ditemukan");
                return false;
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal mengubah data pendaftar: " + e.getMessage());
            return false;
        }
    }

    // Untuk menampilkan status pendaftar, mengembalikan null jika gagal
    // Menggunakan view: view_data_pendaftar
    // CREATE OR REPLACE VIEW view_data_pendaftar AS
    // SELECT p.*, pp.nama_periode, pp.tahun_ajaran
    // FROM pendaftar p
    // LEFT JOIN periode_ppdb pp ON p.id_periode = pp.id_periode;
    public List<modelPendaftar> tampilStatusPendaftar(String idPeriode) {
        List<modelPendaftar> daftar = new ArrayList<>();
        String sql = "SELECT nisn, status, catatan_verifikasi "
                + "FROM view_data_pendaftar WHERE id_periode = ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idPeriode);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                modelPendaftar pendaftar = new modelPendaftar();
                pendaftar.setNisn(rs.getString("nisn"));
                pendaftar.setStatus(rs.getString("status"));
                pendaftar.setCatatanVerifikasi(rs.getString("catatan_verifikasi"));
                daftar.add(pendaftar);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal mengambil status pendaftar: " + e.getMessage());
            return null;
        }

        return daftar;
    }

    // Untuk menampilkan pendaftar yang belum ditempatkan
    // Menggunakan view: view_pendaftar_belum_ditempatkan
    // CREATE OR REPLACE VIEW view_pendaftar_belum_ditempatkan AS
    // SELECT p.id_pendaftar, p.nisn, p.nama_lengkap, p.jenis_kelamin,
    //        p.alamat, p.nama_ibu, p.nama_bapak, p.nama_sekolah, p.status
    // FROM pendaftar p
    // WHERE p.status = 'Diterima'
    // AND NOT EXISTS (
    //     SELECT 1 FROM siswa s WHERE s.id_pendaftar = p.id_pendaftar
    // );
    public List<modelPendaftar> tampilDiterimaBelumDitempatkan() {
        List<modelPendaftar> daftar = new ArrayList<>();
        String sql = "SELECT * FROM view_pendaftar_belum_ditempatkan "
                + "ORDER BY nama_lengkap ASC";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                modelPendaftar pendaftar = new modelPendaftar();
                pendaftar.setIdPendaftar(rs.getString("id_pendaftar"));
                pendaftar.setNisn(rs.getString("nisn"));
                pendaftar.setNamaLengkap(rs.getString("nama_lengkap"));
                pendaftar.setJenisKelamin(rs.getString("jenis_kelamin"));
                pendaftar.setAlamat(rs.getString("alamat"));
                pendaftar.setNamaIbu(rs.getString("nama_ibu"));
                pendaftar.setNamaBapak(rs.getString("nama_bapak"));
                pendaftar.setNamaSekolah(rs.getString("nama_sekolah"));
                pendaftar.setStatus(rs.getString("status"));
                daftar.add(pendaftar);
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menampilkan pendaftar diterima: " + e.getMessage());
        }

        return daftar;
    }
    
    // Menghitung jumlah pendaftar dengan status "Diterima" pada periode tertentu
    public int hitungJumlahDiterima(String idPeriode) {
        String sql = "SELECT COUNT(*) as jumlah FROM pendaftar "
                + "WHERE id_periode = ? AND status = 'Diterima'";
        
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idPeriode);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("jumlah");
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", 
                    "Gagal menghitung jumlah pendaftar diterima: " + e.getMessage());
        }
        
        return 0;
    }
}