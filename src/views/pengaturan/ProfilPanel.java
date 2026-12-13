/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package views.pengaturan;

import views.util.UiStyles;
import config.koneksi;
import models.session;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Arrays;

import javax.swing.JOptionPane;

/**
 *
 * @author Al
 */
public class ProfilPanel extends javax.swing.JPanel {

    /**
     * Creates new form ProfilPanel
     */
    public ProfilPanel() {
        // siapin tampilan panel profil
        initComponents();
        UiStyles.setRoundedPanel(jPanel4, 0, 0, 0, 0, 32, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel5, 0, 0, 0, 0, 32, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel6, 0, 0, 0, 0, 999, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel28, 0, 0, 0, 0, 32, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel8, 8, 16, 8, 16, 32, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel9, 8, 16, 8, 16, 32, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel10, 8, 16, 8, 16, 32, "#ECEDEB", 1f);
        UiStyles.setPrimaryButton(btnBatal);
        UiStyles.setPrimaryButton(btnSimpanPerubahan);

        // Menghilangkan teks password bawaan NetBeans
        txtSandiLama.setText("");
        txtSandiBaru.setText("");
        txtKonfirmasi.setText("");

        // Memuat data profil
        muatDataProfil();

        // Tombol batal
        btnBatal.addActionListener(e -> {
            muatDataProfil();

            txtSandiLama.setText("");
            txtSandiBaru.setText("");
            txtKonfirmasi.setText("");
        });

        // Tombol simpan
        btnSimpanPerubahan.addActionListener(e -> simpanPerubahan());
    }
    
    private void muatDataProfil() {

        if (session.idPengguna == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Sesi pengguna tidak ditemukan. Silakan login kembali."
            );
            return;
        }

        String sql = "SELECT * FROM pengguna WHERE id_pengguna = ?";

        try (Connection conn = koneksi.getConnection()) {

            if (conn == null) {
                return;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, session.idPengguna);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        String nama = rs.getString("nama_lengkap");
                        String username = rs.getString("username");
                        String email = rs.getString("email");
                        String telepon = rs.getString("no_telepon");
                        String role = rs.getString("role");
                        String status = rs.getString("status");
                        String dibuatPada = rs.getString("dibuat_pada");

                        // Mengisi form informasi akun
                        txtNamaLengkap.setText(nama);
                        txtUsername.setText(username);
                        txtEmail.setText(email == null ? "" : email);
                        txtTelepon.setText(telepon == null ? "" : telepon);

                        // Mengisi informasi profil
                        jLabel4.setText(getInisial(nama));
                        jLabel5.setText(nama);
                        jLabel6.setText(role);

                        // Status akun
                        jLabel7.setText("● " + status);

                        // Informasi username
                        jLabel9.setText(username);

                        // Tanggal bergabung
                        if (dibuatPada != null) {
                            try {
                                Date tanggal = java.sql.Timestamp
                                        .valueOf(dibuatPada);

                                SimpleDateFormat format
                                        = new SimpleDateFormat(
                                                "MMMM yyyy",
                                                new Locale("id", "ID")
                                        );

                                jLabel11.setText(format.format(tanggal));

                            } catch (Exception e) {
                                jLabel11.setText("-");
                            }
                        }

                        // Database belum menyediakan kolom terakhir masuk
                        jLabel13.setText("-");

                        // Memperbarui session
                        session.username = username;
                        session.namalengkap = nama;
                        session.email = email;
                        session.noTelepon = telepon;
                        session.role = role;
                        session.status = status;
                    }
                }
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Gagal mengambil data profil: " + e.getMessage(),
                    "Kesalahan Database",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
    
    // Mengambil 2 huruf naam sebagail inisial pada profil
    private String getInisial(String nama) {

        if (nama == null || nama.trim().isEmpty()) {
            return "??";
        }

        String[] kata = nama.trim().split("\\s+");

        if (kata.length >= 2) {
            return (kata[0].substring(0, 1)
                    + kata[1].substring(0, 1)).toUpperCase();
        }

        return kata[0].substring(0, 1).toUpperCase();
    }
    
    private void simpanPerubahan() {

        String nama = txtNamaLengkap.getText().trim();
        String username = txtUsername.getText().trim();
        String email = txtEmail.getText().trim();
        String telepon = txtTelepon.getText().trim();

        String sandiLama = new String(txtSandiLama.getPassword());
        String sandiBaru = new String(txtSandiBaru.getPassword());
        String konfirmasi = new String(txtKonfirmasi.getPassword());

        // Validasi data
        if (nama.isEmpty() || username.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Nama lengkap dan username wajib diisi!",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // Validasi perubahan password
        boolean ubahPassword = !sandiLama.isEmpty()
                || !sandiBaru.isEmpty()
                || !konfirmasi.isEmpty();

        if (ubahPassword) {

            if (sandiLama.isEmpty()
                    || sandiBaru.isEmpty()
                    || konfirmasi.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Lengkapi semua kolom kata sandi!",
                        "Peringatan",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            if (!sandiBaru.equals(konfirmasi)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Konfirmasi kata sandi baru tidak sesuai!",
                        "Peringatan",
                        JOptionPane.WARNING_MESSAGE
                );

                txtKonfirmasi.requestFocus();
                return;
            }

            if (sandiBaru.length() < 6) {

                JOptionPane.showMessageDialog(
                        this,
                        "Kata sandi baru minimal 6 karakter!",
                        "Peringatan",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }
        }

        String sql;

        if (ubahPassword) {

            sql = "UPDATE pengguna SET "
                    + "nama_lengkap = ?, "
                    + "username = ?, "
                    + "email = ?, "
                    + "no_telepon = ?, "
                    + "password = MD5(?) "
                    + "WHERE id_pengguna = ? "
                    + "AND password = MD5(?)";

        } else {

            sql = "UPDATE pengguna SET "
                    + "nama_lengkap = ?, "
                    + "username = ?, "
                    + "email = ?, "
                    + "no_telepon = ? "
                    + "WHERE id_pengguna = ?";
        }

        try (Connection conn = koneksi.getConnection()) {

            if (conn == null) {
                return;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, nama);
                ps.setString(2, username);
                ps.setString(3, email.isEmpty() ? null : email);
                ps.setString(4, telepon.isEmpty() ? null : telepon);

                if (ubahPassword) {

                    ps.setString(5, sandiBaru);
                    ps.setString(6, session.idPengguna);
                    ps.setString(7, sandiLama);

                } else {

                    ps.setString(5, session.idPengguna);
                }

                int hasil = ps.executeUpdate();

                if (hasil > 0) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Profil berhasil diperbarui!",
                            "Berhasil",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                    // Perbarui data session
                    session.namalengkap = nama;
                    session.username = username;
                    session.email = email;
                    session.noTelepon = telepon;

                    // Kosongkan kolom password
                    txtSandiLama.setText("");
                    txtSandiBaru.setText("");
                    txtKonfirmasi.setText("");

                    // Muat ulang profil
                    muatDataProfil();

                } else {

                    if (ubahPassword) {

                        JOptionPane.showMessageDialog(
                                this,
                                "Kata sandi lama salah atau data akun tidak ditemukan!",
                                "Gagal",
                                JOptionPane.WARNING_MESSAGE
                        );

                    } else {

                        JOptionPane.showMessageDialog(
                                this,
                                "Data profil gagal diperbarui!",
                                "Gagal",
                                JOptionPane.WARNING_MESSAGE
                        );
                    }
                }
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Gagal menyimpan perubahan: " + e.getMessage(),
                    "Kesalahan Database",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel2 = new javax.swing.JPanel();
        jPanel23 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jPanel24 = new javax.swing.JPanel();
        jPanel29 = new javax.swing.JPanel();
        jPanel8 = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jPanel9 = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jPanel10 = new javax.swing.JPanel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jPanel25 = new javax.swing.JPanel();
        jPanel26 = new javax.swing.JPanel();
        jPanel6 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        jPanel27 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        jPanel28 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        jPanel12 = new javax.swing.JPanel();
        jLabel15 = new javax.swing.JLabel();
        jPanel13 = new javax.swing.JPanel();
        jPanel11 = new javax.swing.JPanel();
        jPanel14 = new javax.swing.JPanel();
        jPanel17 = new javax.swing.JPanel();
        jLabel14 = new javax.swing.JLabel();
        txtNamaLengkap = new javax.swing.JTextField();
        jPanel21 = new javax.swing.JPanel();
        jLabel16 = new javax.swing.JLabel();
        txtUsername = new javax.swing.JTextField();
        jPanel22 = new javax.swing.JPanel();
        jLabel17 = new javax.swing.JLabel();
        txtEmail = new javax.swing.JTextField();
        jPanel30 = new javax.swing.JPanel();
        jLabel18 = new javax.swing.JLabel();
        txtTelepon = new javax.swing.JTextField();
        jPanel15 = new javax.swing.JPanel();
        jPanel18 = new javax.swing.JPanel();
        jLabel19 = new javax.swing.JLabel();
        jPanel19 = new javax.swing.JPanel();
        jPanel20 = new javax.swing.JPanel();
        jLabel20 = new javax.swing.JLabel();
        txtSandiLama = new javax.swing.JPasswordField();
        jPanel33 = new javax.swing.JPanel();
        jLabel23 = new javax.swing.JLabel();
        txtSandiBaru = new javax.swing.JPasswordField();
        jPanel34 = new javax.swing.JPanel();
        jLabel24 = new javax.swing.JLabel();
        txtKonfirmasi = new javax.swing.JPasswordField();
        jPanel16 = new javax.swing.JPanel();
        jPanel31 = new javax.swing.JPanel();
        jPanel32 = new javax.swing.JPanel();
        btnBatal = new javax.swing.JButton();
        btnSimpanPerubahan = new javax.swing.JButton();

        setLayout(new java.awt.BorderLayout());

        jPanel2.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 16, 0));
        jPanel2.setPreferredSize(new java.awt.Dimension(957, 69));
        jPanel2.setLayout(new java.awt.CardLayout());

        jPanel23.setLayout(new java.awt.BorderLayout());

        jLabel2.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(13, 59, 38));
        jLabel2.setText("Informasi akun Anda");
        jLabel2.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 0, 0));
        jPanel23.add(jLabel2, java.awt.BorderLayout.CENTER);

        jLabel1.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 20)); // NOI18N
        jLabel1.setText("Profil");
        jPanel23.add(jLabel1, java.awt.BorderLayout.PAGE_START);

        jPanel2.add(jPanel23, "card2");

        add(jPanel2, java.awt.BorderLayout.PAGE_START);

        jPanel3.setLayout(new java.awt.BorderLayout(16, 0));

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.setPreferredSize(new java.awt.Dimension(309, 512));
        jPanel4.setLayout(new java.awt.BorderLayout());

        jLabel3.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        jLabel3.setText("Akun ");
        jLabel3.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 0, 24));
        jLabel3.setPreferredSize(new java.awt.Dimension(38, 40));
        jPanel4.add(jLabel3, java.awt.BorderLayout.PAGE_START);

        jPanel1.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 24, 24));
        jPanel1.setOpaque(false);
        jPanel1.setLayout(new java.awt.BorderLayout());

        jPanel24.setOpaque(false);
        jPanel24.setLayout(new java.awt.BorderLayout());

        jPanel29.setOpaque(false);
        jPanel29.setPreferredSize(new java.awt.Dimension(270, 136));
        jPanel29.setLayout(new java.awt.GridLayout(3, 0, 8, 8));

        jPanel8.setBackground(new java.awt.Color(246, 247, 245));
        jPanel8.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 16, 8, 16));
        jPanel8.setLayout(new java.awt.BorderLayout());

        jLabel8.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(102, 112, 107));
        jLabel8.setText("Username");
        jPanel8.add(jLabel8, java.awt.BorderLayout.LINE_START);

        jLabel9.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 1, 14)); // NOI18N
        jLabel9.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel9.setText("operator");
        jPanel8.add(jLabel9, java.awt.BorderLayout.CENTER);

        jPanel29.add(jPanel8);

        jPanel9.setBackground(new java.awt.Color(246, 247, 245));
        jPanel9.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 16, 8, 16));
        jPanel9.setLayout(new java.awt.BorderLayout());

        jLabel10.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(102, 112, 107));
        jLabel10.setText("Bergabung");
        jPanel9.add(jLabel10, java.awt.BorderLayout.LINE_START);

        jLabel11.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 1, 14)); // NOI18N
        jLabel11.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel11.setText("Juli 2024");
        jPanel9.add(jLabel11, java.awt.BorderLayout.CENTER);

        jPanel29.add(jPanel9);

        jPanel10.setBackground(new java.awt.Color(246, 247, 245));
        jPanel10.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 16, 8, 16));
        jPanel10.setLayout(new java.awt.BorderLayout());

        jLabel12.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(102, 112, 107));
        jLabel12.setText("Terakhir Masuk");
        jPanel10.add(jLabel12, java.awt.BorderLayout.LINE_START);

        jLabel13.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 1, 14)); // NOI18N
        jLabel13.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel13.setText("28 Sep, 06:45");
        jPanel10.add(jLabel13, java.awt.BorderLayout.CENTER);

        jPanel29.add(jPanel10);

        jPanel24.add(jPanel29, java.awt.BorderLayout.PAGE_END);

        jPanel1.add(jPanel24, java.awt.BorderLayout.CENTER);

        jPanel25.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 8, 0));
        jPanel25.setOpaque(false);
        jPanel25.setPreferredSize(new java.awt.Dimension(122, 216));
        jPanel25.setLayout(new java.awt.BorderLayout());

        jPanel26.setOpaque(false);
        jPanel26.setPreferredSize(new java.awt.Dimension(128, 111));

        jPanel6.setBackground(new java.awt.Color(27, 94, 61));
        jPanel6.setPreferredSize(new java.awt.Dimension(96, 96));
        jPanel6.setLayout(new java.awt.CardLayout());

        jLabel4.setFont(new java.awt.Font("Segoe UI", 0, 48)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel4.setText("FA");
        jLabel4.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jPanel6.add(jLabel4, "card2");

        jPanel26.add(jPanel6);

        jPanel25.add(jPanel26, java.awt.BorderLayout.PAGE_START);

        jPanel27.setOpaque(false);
        jPanel27.setLayout(new java.awt.BorderLayout());

        jLabel5.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 18)); // NOI18N
        jLabel5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel5.setText("Fajar Anhari");
        jLabel5.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM);
        jLabel5.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));
        jLabel5.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jLabel5.setPreferredSize(new java.awt.Dimension(103, 30));
        jPanel27.add(jLabel5, java.awt.BorderLayout.PAGE_START);

        jLabel6.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(102, 112, 107));
        jLabel6.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel6.setText("Admin / Operator");
        jPanel27.add(jLabel6, java.awt.BorderLayout.CENTER);

        jPanel7.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));
        jPanel7.setForeground(new java.awt.Color(27, 94, 61));
        jPanel7.setOpaque(false);
        jPanel7.setPreferredSize(new java.awt.Dimension(273, 40));
        jPanel7.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 0, 0));

        jPanel28.setBackground(new java.awt.Color(238, 247, 241));
        jPanel28.setPreferredSize(new java.awt.Dimension(80, 32));
        jPanel28.setLayout(new java.awt.CardLayout());

        jLabel7.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(27, 94, 61));
        jLabel7.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel7.setText("● Aktif");
        jPanel28.add(jLabel7, "card2");

        jPanel7.add(jPanel28);

        jPanel27.add(jPanel7, java.awt.BorderLayout.PAGE_END);

        jPanel25.add(jPanel27, java.awt.BorderLayout.CENTER);

        jPanel1.add(jPanel25, java.awt.BorderLayout.PAGE_START);

        jPanel4.add(jPanel1, java.awt.BorderLayout.CENTER);

        jPanel3.add(jPanel4, java.awt.BorderLayout.LINE_START);

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));
        jPanel5.setPreferredSize(new java.awt.Dimension(633, 512));
        jPanel5.setLayout(new java.awt.BorderLayout());

        jPanel12.setBackground(new java.awt.Color(255, 255, 255));
        jPanel12.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 0, 24));
        jPanel12.setOpaque(false);
        jPanel12.setPreferredSize(new java.awt.Dimension(630, 40));
        jPanel12.setLayout(new java.awt.CardLayout());

        jLabel15.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        jLabel15.setText("Informasi Akun");
        jPanel12.add(jLabel15, "card2");

        jPanel5.add(jPanel12, java.awt.BorderLayout.PAGE_START);

        jPanel13.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 24, 24));
        jPanel13.setOpaque(false);
        jPanel13.setLayout(new java.awt.BorderLayout());

        jPanel11.setOpaque(false);
        jPanel11.setPreferredSize(new java.awt.Dimension(925, 306));
        jPanel11.setLayout(new java.awt.BorderLayout());

        jPanel14.setOpaque(false);
        jPanel14.setPreferredSize(new java.awt.Dimension(578, 160));
        jPanel14.setLayout(new java.awt.GridLayout(2, 2, 16, 16));

        jPanel17.setOpaque(false);
        jPanel17.setLayout(new java.awt.BorderLayout());

        jLabel14.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(102, 112, 107));
        jLabel14.setText("Nama Lengkap");
        jLabel14.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 8, 0));
        jLabel14.setPreferredSize(new java.awt.Dimension(43, 32));
        jPanel17.add(jLabel14, java.awt.BorderLayout.PAGE_START);

        txtNamaLengkap.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        txtNamaLengkap.setText("Fajar Anhari");
        txtNamaLengkap.setMargin(new java.awt.Insets(0, 16, 0, 16));
        jPanel17.add(txtNamaLengkap, java.awt.BorderLayout.CENTER);

        jPanel14.add(jPanel17);

        jPanel21.setOpaque(false);
        jPanel21.setLayout(new java.awt.BorderLayout());

        jLabel16.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel16.setForeground(new java.awt.Color(102, 112, 107));
        jLabel16.setText("Username");
        jLabel16.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 8, 0));
        jLabel16.setPreferredSize(new java.awt.Dimension(43, 32));
        jPanel21.add(jLabel16, java.awt.BorderLayout.PAGE_START);

        txtUsername.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        txtUsername.setText("operator");
        txtUsername.setMargin(new java.awt.Insets(0, 16, 0, 16));
        jPanel21.add(txtUsername, java.awt.BorderLayout.CENTER);

        jPanel14.add(jPanel21);

        jPanel22.setOpaque(false);
        jPanel22.setLayout(new java.awt.BorderLayout());

        jLabel17.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel17.setForeground(new java.awt.Color(102, 112, 107));
        jLabel17.setText("Email");
        jLabel17.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 8, 0));
        jLabel17.setPreferredSize(new java.awt.Dimension(43, 32));
        jPanel22.add(jLabel17, java.awt.BorderLayout.PAGE_START);

        txtEmail.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        txtEmail.setText("operator@darululum.sch.id");
        txtEmail.setMargin(new java.awt.Insets(0, 16, 0, 16));
        jPanel22.add(txtEmail, java.awt.BorderLayout.CENTER);

        jPanel14.add(jPanel22);

        jPanel30.setOpaque(false);
        jPanel30.setLayout(new java.awt.BorderLayout());

        jLabel18.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel18.setForeground(new java.awt.Color(102, 112, 107));
        jLabel18.setText("No. Telepon");
        jLabel18.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 8, 0));
        jLabel18.setPreferredSize(new java.awt.Dimension(43, 32));
        jPanel30.add(jLabel18, java.awt.BorderLayout.PAGE_START);

        txtTelepon.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        txtTelepon.setText("0812-3456-9090");
        txtTelepon.setMargin(new java.awt.Insets(0, 16, 0, 16));
        jPanel30.add(txtTelepon, java.awt.BorderLayout.CENTER);

        jPanel14.add(jPanel30);

        jPanel11.add(jPanel14, java.awt.BorderLayout.PAGE_START);

        jPanel15.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 0, 0, 0));
        jPanel15.setOpaque(false);
        jPanel15.setLayout(new java.awt.BorderLayout());

        jPanel18.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(1, 0, 0, 0, new java.awt.Color(236, 237, 235)), javax.swing.BorderFactory.createEmptyBorder(16, 0, 0, 0)));
        jPanel18.setOpaque(false);
        jPanel18.setLayout(new java.awt.BorderLayout());

        jLabel19.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 0, 14)); // NOI18N
        jLabel19.setText("Ubah Kata Sandi");
        jLabel19.setPreferredSize(new java.awt.Dimension(43, 24));
        jPanel18.add(jLabel19, java.awt.BorderLayout.PAGE_START);

        jPanel19.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));
        jPanel19.setOpaque(false);
        jPanel19.setLayout(new java.awt.GridLayout(1, 3, 16, 16));

        jPanel20.setOpaque(false);
        jPanel20.setLayout(new java.awt.BorderLayout());

        jLabel20.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel20.setForeground(new java.awt.Color(102, 112, 107));
        jLabel20.setText("Sandi Lama");
        jLabel20.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 8, 0));
        jLabel20.setPreferredSize(new java.awt.Dimension(43, 32));
        jPanel20.add(jLabel20, java.awt.BorderLayout.PAGE_START);

        txtSandiLama.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        txtSandiLama.setText("jPasswordField1");
        txtSandiLama.setMargin(new java.awt.Insets(2, 16, 2, 16));
        jPanel20.add(txtSandiLama, java.awt.BorderLayout.CENTER);

        jPanel19.add(jPanel20);

        jPanel33.setOpaque(false);
        jPanel33.setLayout(new java.awt.BorderLayout());

        jLabel23.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel23.setForeground(new java.awt.Color(102, 112, 107));
        jLabel23.setText("Sandi Baru");
        jLabel23.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 8, 0));
        jLabel23.setPreferredSize(new java.awt.Dimension(43, 32));
        jPanel33.add(jLabel23, java.awt.BorderLayout.PAGE_START);

        txtSandiBaru.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        txtSandiBaru.setText("jPasswordField1");
        txtSandiBaru.setMargin(new java.awt.Insets(2, 16, 2, 16));
        jPanel33.add(txtSandiBaru, java.awt.BorderLayout.CENTER);

        jPanel19.add(jPanel33);

        jPanel34.setOpaque(false);
        jPanel34.setLayout(new java.awt.BorderLayout());

        jLabel24.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel24.setForeground(new java.awt.Color(102, 112, 107));
        jLabel24.setText("Konfirmasi");
        jLabel24.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 8, 0));
        jLabel24.setPreferredSize(new java.awt.Dimension(43, 32));
        jPanel34.add(jLabel24, java.awt.BorderLayout.PAGE_START);

        txtKonfirmasi.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        txtKonfirmasi.setText("jPasswordField1");
        txtKonfirmasi.setMargin(new java.awt.Insets(2, 16, 2, 16));
        jPanel34.add(txtKonfirmasi, java.awt.BorderLayout.CENTER);

        jPanel19.add(jPanel34);

        jPanel18.add(jPanel19, java.awt.BorderLayout.CENTER);

        jPanel15.add(jPanel18, java.awt.BorderLayout.CENTER);

        jPanel11.add(jPanel15, java.awt.BorderLayout.CENTER);

        jPanel13.add(jPanel11, java.awt.BorderLayout.PAGE_START);

        jPanel16.setOpaque(false);
        jPanel16.setLayout(new java.awt.BorderLayout());

        jPanel31.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 0, 0, 0));
        jPanel31.setOpaque(false);
        jPanel31.setPreferredSize(new java.awt.Dimension(578, 56));
        jPanel31.setLayout(new java.awt.BorderLayout());

        jPanel32.setOpaque(false);
        jPanel32.setPreferredSize(new java.awt.Dimension(238, 40));
        jPanel32.setLayout(new java.awt.BorderLayout(8, 8));

        btnBatal.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnBatal.setText("Batal");
        jPanel32.add(btnBatal, java.awt.BorderLayout.LINE_START);

        btnSimpanPerubahan.setBackground(new java.awt.Color(27, 94, 61));
        btnSimpanPerubahan.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnSimpanPerubahan.setForeground(new java.awt.Color(255, 255, 255));
        btnSimpanPerubahan.setText("Simpan Perubahan");
        jPanel32.add(btnSimpanPerubahan, java.awt.BorderLayout.CENTER);

        jPanel31.add(jPanel32, java.awt.BorderLayout.LINE_END);

        jPanel16.add(jPanel31, java.awt.BorderLayout.PAGE_END);

        jPanel13.add(jPanel16, java.awt.BorderLayout.CENTER);

        jPanel5.add(jPanel13, java.awt.BorderLayout.CENTER);

        jPanel3.add(jPanel5, java.awt.BorderLayout.CENTER);

        add(jPanel3, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBatal;
    private javax.swing.JButton btnSimpanPerubahan;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel13;
    private javax.swing.JPanel jPanel14;
    private javax.swing.JPanel jPanel15;
    private javax.swing.JPanel jPanel16;
    private javax.swing.JPanel jPanel17;
    private javax.swing.JPanel jPanel18;
    private javax.swing.JPanel jPanel19;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel20;
    private javax.swing.JPanel jPanel21;
    private javax.swing.JPanel jPanel22;
    private javax.swing.JPanel jPanel23;
    private javax.swing.JPanel jPanel24;
    private javax.swing.JPanel jPanel25;
    private javax.swing.JPanel jPanel26;
    private javax.swing.JPanel jPanel27;
    private javax.swing.JPanel jPanel28;
    private javax.swing.JPanel jPanel29;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel30;
    private javax.swing.JPanel jPanel31;
    private javax.swing.JPanel jPanel32;
    private javax.swing.JPanel jPanel33;
    private javax.swing.JPanel jPanel34;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JPasswordField txtKonfirmasi;
    private javax.swing.JTextField txtNamaLengkap;
    private javax.swing.JPasswordField txtSandiBaru;
    private javax.swing.JPasswordField txtSandiLama;
    private javax.swing.JTextField txtTelepon;
    private javax.swing.JTextField txtUsername;
    // End of variables declaration//GEN-END:variables
}
