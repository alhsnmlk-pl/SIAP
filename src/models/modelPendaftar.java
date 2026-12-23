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
    private void validasiKuotaDalamTransaksi(Connection conn, boolean ubah) throws SQLException {
        int kuota;
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT kuota FROM periode_ppdb WHERE id_periode = ? FOR UPDATE")) {
            ps.setString(1, idPeriode);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Periode PPDB tidak ditemukan");
                }
                kuota = rs.getInt("kuota");
            }
        }

        String statusLama = null;
        if (ubah) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT status FROM pendaftar WHERE nisn = ? AND id_periode = ? FOR UPDATE")) {
                ps.setString(1, nisn);
                ps.setString(2, idPeriode);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Data pendaftar tidak ditemukan");
                    }
                    statusLama = rs.getString("status");
                }
            }
        }

        if (ubah && !"Diterima".equals(status) && "Diterima".equals(statusLama)) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT s.id_siswa FROM siswa s JOIN pendaftar p ON p.id_pendaftar = s.id_pendaftar "
                    + "WHERE p.nisn = ? AND p.id_periode = ? FOR UPDATE")) {
                ps.setString(1, nisn);
                ps.setString(2, idPeriode);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        throw new SQLException("Status tidak dapat diubah karena siswa sudah ditempatkan");
                    }
                }
            }
        }
        if ("Diterima".equals(status) && !"Diterima".equals(statusLama)) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) AS jumlah FROM pendaftar WHERE id_periode = ? AND status = 'Diterima'")) {
                ps.setString(1, idPeriode);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Jumlah penerimaan gagal diperiksa");
                    }
                    int jumlah = rs.getInt("jumlah");
                    if (jumlah >= kuota) {
                        throw new SQLException("Kuota PPDB sudah penuh (" + jumlah + "/" + kuota + ")");
                    }
                }
            }
        }
    }

    private void isiBilanganOpsional(PreparedStatement ps, int posisi, String nilai) throws SQLException {
        if (nilai == null || nilai.trim().isEmpty()) {
            ps.setNull(posisi, java.sql.Types.INTEGER);
        } else {
            try {
                int angka = Integer.parseInt(nilai.trim());
                if (angka < 0) {
                    throw new NumberFormatException();
                }
                ps.setInt(posisi, angka);
            } catch (NumberFormatException e) {
                throw new SQLException("Nilai anak ke atau jumlah saudara tidak valid", e);
            }
        }
    }

    private void insertDalamTransaksi(Connection conn) throws SQLException {
        String sql = "INSERT INTO pendaftar ("
                + "id_pendaftar, tanggal_daftar, nisn, nama_lengkap, jenis_kelamin, "
                + "tempat_lahir, tanggal_lahir, agama, anak_ke, jumlah_saudara, "
                + "alamat, status, catatan_verifikasi, id_periode, nama_sekolah, "
                + "alamat_sekolah, nama_ibu, nama_bapak, pendidikan_ibu, pendidikan_bapak, "
                + "pekerjaan_ibu, pekerjaan_bapak, penghasilan, no_telepon_orang_tua, alamat_orang_tua) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idPendaftar);
            ps.setString(2, tanggalDaftar);
            ps.setString(3, nisn);
            ps.setString(4, namaLengkap);
            ps.setString(5, jenisKelamin);
            ps.setString(6, tempatLahir);
            ps.setString(7, tanggalLahir);
            ps.setString(8, agama);
            isiBilanganOpsional(ps, 9, anakKe);
            isiBilanganOpsional(ps, 10, jumlahSaudara);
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
            if (ps.executeUpdate() != 1) {
                throw new SQLException("Data pendaftar gagal ditambahkan");
            }
        }
    }

    public static int imporBaru(String idPeriode, List<modelPendaftar> daftar) throws SQLException {
        try (Connection conn = koneksi.getConnectionSenyap()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            conn.setAutoCommit(false);
            boolean selesai = false;
            try {
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT id_periode FROM periode_ppdb "
                        + "WHERE id_periode = ? AND status = 'Buka' FOR UPDATE")) {
                    ps.setString(1, idPeriode);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Periode PPDB sudah ditutup atau tidak aktif");
                        }
                    }
                }
                java.util.Set<String> ada = new java.util.HashSet<>();
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT nisn FROM pendaftar WHERE id_periode = ?")) {
                    ps.setString(1, idPeriode);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            ada.add(rs.getString(1));
                        }
                    }
                }
                int jumlah = 0;
                for (modelPendaftar data : daftar) {
                    if (ada.add(data.nisn)) {
                        data.idPeriode = idPeriode;
                        data.status = "Menunggu";
                        data.setIdPendaftar();
                        data.insertDalamTransaksi(conn);
                        jumlah++;
                    }
                }
                conn.commit();
                selesai = true;
                return jumlah;
            } finally {
                if (!selesai) {
                    conn.rollback();
                }
            }
        }
    }

    public boolean tambah() {
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            conn.setAutoCommit(false);
            boolean selesai = false;
            try {
                validasiKuotaDalamTransaksi(conn, false);
                insertDalamTransaksi(conn);
                conn.commit();
                selesai = true;
                return true;
            } finally {
                if (!selesai) {
                    conn.rollback();
                }
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menambah data pendaftar: " + models.DatabaseErrorLogger.pesanAman(e));
            return false;
        }
    }

    // Ubah status dan catatan pendaftar
    public boolean ubah() {
        String sql = "UPDATE pendaftar SET status = ?, catatan_verifikasi = ? "
                + "WHERE nisn = ? AND id_periode = ?";
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            conn.setAutoCommit(false);
            boolean selesai = false;
            try {
                validasiKuotaDalamTransaksi(conn, true);
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, status);
                    ps.setString(2, catatanVerifikasi);
                    ps.setString(3, nisn);
                    ps.setString(4, idPeriode);
                    ps.executeUpdate();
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
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal mengubah data pendaftar: " + models.DatabaseErrorLogger.pesanAman(e));
            return false;
        }
    }

    // mengambil data pendaftar dari database
    // CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `view_data_pendaftar` AS
    // select `pendaftar`.`id_pendaftar` AS `id_pendaftar`,
    // `pendaftar`.`tanggal_daftar` AS `tanggal_daftar`,
    // `pendaftar`.`nisn` AS `nisn`,
    // `pendaftar`.`nama_lengkap` AS `nama_lengkap`,
    // `pendaftar`.`jenis_kelamin` AS `jenis_kelamin`,
    // `pendaftar`.`tempat_lahir` AS `tempat_lahir`,
    // `pendaftar`.`tanggal_lahir` AS `tanggal_lahir`,
    // `pendaftar`.`agama` AS `agama`,
    // `pendaftar`.`anak_ke` AS `anak_ke`,
    // `pendaftar`.`jumlah_saudara` AS `jumlah_saudara`,
    // `pendaftar`.`alamat` AS `alamat`,
    // `pendaftar`.`status` AS `status`,
    // `pendaftar`.`catatan_verifikasi` AS `catatan_verifikasi`,
    // `pendaftar`.`id_periode` AS `id_periode`,
    // `pendaftar`.`nama_sekolah` AS `nama_sekolah`,
    // `pendaftar`.`alamat_sekolah` AS `alamat_sekolah`,
    // `pendaftar`.`nama_ibu` AS `nama_ibu`,
    // `pendaftar`.`nama_bapak` AS `nama_bapak`,
    // `pendaftar`.`pendidikan_ibu` AS `pendidikan_ibu`,
    // `pendaftar`.`pendidikan_bapak` AS `pendidikan_bapak`,
    // `pendaftar`.`pekerjaan_ibu` AS `pekerjaan_ibu`,
    // `pendaftar`.`pekerjaan_bapak` AS `pekerjaan_bapak`,
    // `pendaftar`.`penghasilan` AS `penghasilan`,
    // `pendaftar`.`no_telepon_orang_tua` AS `no_telepon_orang_tua`,
    // `pendaftar`.`alamat_orang_tua` AS `alamat_orang_tua`
    // from `pendaftar`
    public List<modelPendaftar> tampilStatusPendaftar(String idPeriode) {
        return tampilStatusPendaftar(idPeriode, false);
    }

    // ambil status tanpa dialog bila dipanggil dari sinkronisasi
    public List<modelPendaftar> tampilStatusPendaftar(String idPeriode, boolean senyap) {
        List<modelPendaftar> daftar = new ArrayList<>();
        String sql = "SELECT * "
                + "FROM view_data_pendaftar WHERE id_periode = ? "
                + "ORDER BY tanggal_daftar DESC, id_pendaftar";

        try (Connection conn = koneksi.getConnectionSenyap()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idPeriode);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                modelPendaftar pendaftar = new modelPendaftar();
                pendaftar.setTanggalDaftar(rs.getString("tanggal_daftar"));
                pendaftar.setNamaLengkap(rs.getString("nama_lengkap"));
                pendaftar.setNisn(rs.getString("nisn"));
                pendaftar.setJenisKelamin(rs.getString("jenis_kelamin"));
                pendaftar.setTempatLahir(rs.getString("tempat_lahir"));
                pendaftar.setTanggalLahir(rs.getString("tanggal_lahir"));
                pendaftar.setAnakKe(rs.getString("anak_ke"));
                pendaftar.setJumlahSaudara(rs.getString("jumlah_saudara"));
                pendaftar.setAlamat(rs.getString("alamat"));
                pendaftar.setNamaIbu(rs.getString("nama_ibu"));
                pendaftar.setNamaBapak(rs.getString("nama_bapak"));
                pendaftar.setAgama(rs.getString("agama"));
                pendaftar.setPendidikanIbu(rs.getString("pendidikan_ibu"));
                pendaftar.setPendidikanBapak(rs.getString("pendidikan_bapak"));
                pendaftar.setPenghasilan(rs.getString("penghasilan"));
                pendaftar.setPekerjaanIbu(rs.getString("pekerjaan_ibu"));
                pendaftar.setPekerjaanBapak(rs.getString("pekerjaan_bapak"));
                pendaftar.setNoTeleponOrangTua(rs.getString("no_telepon_orang_tua"));
                pendaftar.setAlamatOrangTua(rs.getString("alamat_orang_tua"));
                pendaftar.setNamaSekolah(rs.getString("nama_sekolah"));
                pendaftar.setAlamatSekolah(rs.getString("alamat_sekolah"));
                pendaftar.setStatus(rs.getString("status"));
                pendaftar.setCatatanVerifikasi(rs.getString("catatan_verifikasi"));
                daftar.add(pendaftar);
            }
        } catch (SQLException e) {
            if (senyap) {
                models.DatabaseErrorLogger.catat("gagal mengambil status pendaftar untuk sinkronisasi", e);
                throw new IllegalStateException("Gagal mengambil status pendaftar", e);
            }
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal mengambil status pendaftar: " + models.DatabaseErrorLogger.pesanAman(e));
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
        String sql = "SELECT v.* FROM view_pendaftar_belum_ditempatkan v "
                + "JOIN pendaftar p ON p.id_pendaftar = v.id_pendaftar "
                + "JOIN periode_ppdb pp ON pp.id_periode = p.id_periode "
                + "JOIN tahun_pelajaran tp ON tp.id_tahun = pp.id_tahun "
                + "WHERE tp.status = 'Aktif' OR pp.status = 'Buka' ORDER BY v.nama_lengkap ASC";

        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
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
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", "Gagal menampilkan pendaftar diterima: " + models.DatabaseErrorLogger.pesanAman(e));
        }

        return daftar;
    }
    
    // Menghitung jumlah pendaftar dengan status "Diterima" pada periode tertentu
    public int hitungJumlahDiterima(String idPeriode) {
        String sql = "SELECT COUNT(*) as jumlah FROM pendaftar "
                + "WHERE id_periode = ? AND status = 'Diterima'";
        
        try (Connection conn = koneksi.getConnection()) {
            if (conn == null) {
                throw new SQLException("Koneksi database gagal");
            }
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idPeriode);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("jumlah");
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal", 
                    "Gagal menghitung jumlah pendaftar diterima: " + models.DatabaseErrorLogger.pesanAman(e));
        }
        
        return 0;
    }
}
