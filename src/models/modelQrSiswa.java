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
import java.util.UUID;

/**
 *
 * @author Al
 */
public class modelQrSiswa {

    private String tokenQr, idSiswa;

    public modelQrSiswa() {
    }

    public modelQrSiswa(String tokenQr, String idSiswa) {
        this.tokenQr = tokenQr;
        this.idSiswa = idSiswa;
    }

    public String getTokenQr() {
        return tokenQr;
    }

    public void setTokenQr(String tokenQr) {
        this.tokenQr = tokenQr;
    }

    public String getIdSiswa() {
        return idSiswa;
    }

    public void setIdSiswa(String idSiswa) {
        this.idSiswa = idSiswa;
    }

    // mencari qr yang sudah tersimpan berdasarkan id siswa
    public boolean cariBerdasarkanIdSiswa() {
        // hentikan pencarian jika identitas siswa tidak tersedia
        if (idSiswa == null || idSiswa.trim().isEmpty()) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal Mencari QR", "ID siswa tidak boleh kosong.");
            return false;
        }

        // ambil token yang sudah ada agar identitas qr siswa tetap konsisten
        String sqlCariQr = "SELECT token_qr, id_siswa FROM qr_siswa "
                + "WHERE id_siswa = ? LIMIT 1";

        try (Connection koneksiDatabase = koneksi.getConnection()) {
            if (koneksiDatabase == null) {
                return false;
            }

            // cari token terlebih dahulu agar qr siswa yang sudah ada tidak berubah
            PreparedStatement pernyataanCari = koneksiDatabase.prepareStatement(sqlCariQr);
            pernyataanCari.setString(1, idSiswa);
            ResultSet hasilPencarian = pernyataanCari.executeQuery();

            if (hasilPencarian.next()) {
                tokenQr = hasilPencarian.getString("token_qr");
                idSiswa = hasilPencarian.getString("id_siswa");
                return true;
            }
        } catch (SQLException e) {
            views.dialog.info.ModalGagal.showGagal(
                    null, "Gagal", "Gagal mencari QR siswa: " + models.DatabaseErrorLogger.pesanAman(e));
        }
        return false;
    }

    // menambahkan qr baru untuk siswa menggunakan token yang sudah dibuat pada objek model
    public boolean tambah() {
        // pastikan qr selalu dikaitkan dengan siswa yang memiliki id
        if (idSiswa == null || idSiswa.trim().isEmpty()) {
            views.dialog.info.ModalGagal.showGagal(null, "Gagal Menyimpan QR", "ID siswa tidak boleh kosong.");
            return false;
        }

        // buat token baru hanya jika objek belum memiliki token
        if (tokenQr == null || tokenQr.trim().isEmpty()) {
            tokenQr = UUID.randomUUID().toString();
        }

        // siapkan perintah untuk menyimpan token qr dan id siswa sebagai pasangan
        String sql = "INSERT INTO qr_siswa (token_qr, id_siswa) VALUES (?, ?)";

        try (Connection koneksiDatabase = koneksi.getConnection()) {
            if (koneksiDatabase == null) {
                return false;
            }

            PreparedStatement pernyataan = koneksiDatabase.prepareStatement(sql);
            pernyataan.setString(1, tokenQr);
            pernyataan.setString(2, idSiswa);
            return pernyataan.executeUpdate() > 0;
        } catch (SQLException e) {
            // Jika QR siswa sudah ditambahkan proses lain, gunakan token yang sudah tersimpan.
            if (cariBerdasarkanIdSiswa()) {
                return true;
            }

            views.dialog.info.ModalGagal.showGagal(
                    null, "Gagal", "Gagal menambahkan QR siswa: " + models.DatabaseErrorLogger.pesanAman(e));
            return false;
        }
    }

}
