/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package views;

import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.extras.FlatSVGIcon; // ikon svg logo login
import java.awt.Color;
import javax.swing.SwingWorker;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import models.SessionManager;
import views.util.UiStyles;
import views.component.PanelGradient;
import models.modelPengguna;
import views.dialog.info.ModalWarning;
import views.dialog.info.ModalGagal;

/**
 *
 * @author Al
 */
public class LoginFrame extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(LoginFrame.class.getName());
    private SwingWorker<Boolean, Void> pemuatLogin;

    /**
     * Creates new form FrameLogin
     */
    public LoginFrame() {
        views.util.AppFonts.install();
        // siapin tampilan login dan atur style komponennya
        setDefaultInputStyle();
        initComponents();
        views.util.AppFonts.apply(this);
        UiStyles.setSvgIcon(headerLeftLogin, "siapV1Login.svg");
        UiStyles.aturMarginInput(getContentPane());
        UiStyles.aturTinggiInputForm(getContentPane());
        headerLeftLogin.setIcon(new FlatSVGIcon("iconsvg/siapV1Login.svg"));
        UiStyles.setRoundedPanel(PanelKiri, 40, 40, 40, 40, 48, "#ECEDEB", 0f);
        PanelGradient.terapkan(PanelKiri);
        pasangDekorasiPanelKiri();
        UiStyles.setRoundedPanel(containerTglRole, 4, 4, 4, 4, 100, "#ECEDEB", 0f);
        UiStyles.setRoundedPanel(PanelKanan, 0, 0, 0, 0, 48, "#ECEDEB", 0f);

        tglOp.setSelected(true);
        UiStyles.setChoiceToggle(tglOp);
        UiStyles.setChoiceToggle(tglKeps);
        
        styleLoginField(txtUsername);
        styleLoginField(txtPassword);
        
        UiStyles.setPrimaryButton(btnLogin);
        //NEW
        // ENTER pada username -> pindah ke password
        txtUsername.addActionListener(e -> {
            txtPassword.requestFocusInWindow();
        });

        // ENTER pada password -> proses login
        txtPassword.addActionListener(e -> {
            prosesLogin();
        });
    }

    public void pulihkanTombolLogin() {
        btnLogin.setEnabled(true);
    }

    private void setDefaultInputStyle() {
        UiStyles.pasangDefaultInputStyle();
    }

    private void styleLoginField(javax.swing.JTextField field) {
        field.putClientProperty("FlatLaf.style", "arc:999; background:#FFFFFF;"
                + " foreground:#16201B; caretColor:#66706B; borderWidth:1;"
                + " borderColor:#ECEDEB; focusedBorderColor:#337253;"
                + " focusWidth:0; innerFocusWidth:1;");
    }

    // gambar elemen lingkaran khusus pada panel login
    private void pasangDekorasiPanelKiri() {
        javax.swing.border.Border border = PanelKiri.getBorder();
        if (!(border instanceof DekorasiLoginBorder)) {
            PanelKiri.setBorder(new DekorasiLoginBorder(border));
        }
    }

    private static class DekorasiLoginBorder extends javax.swing.border.AbstractBorder {

        private final javax.swing.border.Border borderDasar;

        DekorasiLoginBorder(javax.swing.border.Border borderDasar) {
            this.borderDasar = borderDasar;
        }

        @Override
        public java.awt.Insets getBorderInsets(java.awt.Component komponen) {
            if (borderDasar != null) {
                return borderDasar.getBorderInsets(komponen);
            }
            return new java.awt.Insets(0, 0, 0, 0);
        }

        @Override
        public java.awt.Insets getBorderInsets(java.awt.Component komponen, java.awt.Insets insets) {
            java.awt.Insets ukuran = getBorderInsets(komponen);
            insets.top = ukuran.top;
            insets.left = ukuran.left;
            insets.bottom = ukuran.bottom;
            insets.right = ukuran.right;
            return insets;
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }

        @Override
        public void paintBorder(java.awt.Component komponen, java.awt.Graphics grafik,
                int x, int y, int lebar, int tinggi) {
            if (borderDasar != null) {
                borderDasar.paintBorder(komponen, grafik, x, y, lebar, tinggi);
            }
            if (lebar <= 0 || tinggi <= 0) {
                return;
            }

            java.awt.Graphics2D g = (java.awt.Graphics2D) grafik.create();
            g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                    java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g.clip(new java.awt.geom.RoundRectangle2D.Double(
                    x, y, lebar, tinggi, 96, 96));
            g.setColor(new java.awt.Color(255, 255, 255, 13));

            double diameterLuar = lebar * 0.6993;
            double pusatLuarX = x + lebar * 0.8255;
            double pusatLuarY = y + tinggi * 0.8604;
            float garisLuar = (float) Math.max(1, lebar * 0.07196);
            g.setStroke(new java.awt.BasicStroke(garisLuar));
            g.draw(new java.awt.geom.Ellipse2D.Double(
                    pusatLuarX - diameterLuar / 2, pusatLuarY - diameterLuar / 2,
                    diameterLuar, diameterLuar));

            double diameterDalam = lebar * 0.4079;
            double pusatDalamX = x + lebar * 0.8687;
            double pusatDalamY = y + tinggi * 0.8954;
            float garisDalam = (float) Math.max(1, lebar * 0.0580);
            g.setStroke(new java.awt.BasicStroke(garisDalam));
            g.draw(new java.awt.geom.Ellipse2D.Double(
                    pusatDalamX - diameterDalam / 2, pusatDalamY - diameterDalam / 2,
                    diameterDalam, diameterDalam));
            g.dispose();
        }
    }
    
    private boolean validasiLogin() {

        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if (username.isEmpty()) {
            ModalWarning.showWarning(this, "Peringatan", "Username harus diisi!");
            txtUsername.requestFocus();
            return false;
        }

        if (password.isEmpty()) {
            ModalWarning.showWarning(this, "Peringatan", "Password harus diisi!");
            txtPassword.requestFocus();
            return false;
        }

        if (!tglOp.isSelected() && !tglKeps.isSelected()) {
            ModalWarning.showWarning(this, "Peringatan", "Silakan pilih peran terlebih dahulu!");
            return false;
        }

        return true;
    }

    private void prosesLogin() {

        if (!validasiLogin()) {
            return;
        }
        if (pemuatLogin != null && !pemuatLogin.isDone()) {
            return;
        }
        modelPengguna pengguna = new modelPengguna();
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        pengguna.setUsername(username);
        pengguna.setPassword(password);
        String role;
        if (tglOp.isSelected()){
            role = "Operator";
        } else {
            role = "Kepala Madrasah";
        }
        pengguna.setRole(role);
        
        // cek apakah remember me dicentang
        // karena checkbox belum ada di form, kita buat default true untuk sementara
        // nanti user bisa uncheck di profil atau tambah checkbox manual
        boolean rememberMe = true; // todo: ganti dengan checkbox value
        btnLogin.setEnabled(false);
        SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                return pengguna.login(rememberMe);
            }

            @Override
            protected void done() {
                if (this != pemuatLogin) {
                    return;
                }
                btnLogin.setEnabled(true);
                try {
                    if (get()) {
                        btnLogin.setEnabled(false);
                        views.util.StartupPemuatan.buka(LoginFrame.this, mainFrame -> {
                            int state = getExtendedState();
                            if ((state & java.awt.Frame.MAXIMIZED_BOTH)
                                    == java.awt.Frame.MAXIMIZED_BOTH) {
                                mainFrame.setExtendedState(java.awt.Frame.MAXIMIZED_BOTH);
                            } else {
                                mainFrame.setExtendedState(java.awt.Frame.NORMAL);
                                mainFrame.setBounds(getBounds());
                            }
                            mainFrame.setVisible(true);
                            dispose();
                        });
                    } else {
                        ModalGagal.showGagal(LoginFrame.this, "Login Gagal",
                                "Username atau password salah. Periksa kembali data Anda, lalu coba lagi.");
                        txtPassword.setText("");
                        txtUsername.requestFocus();
                    }
                } catch (Exception ex) {
                    ModalGagal.showGagal(LoginFrame.this, "Login Gagal",
                            "Login gagal diproses. Periksa koneksi database lalu coba lagi.");
                }
            }
        };
        pemuatLogin = worker;
        worker.execute();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        btnGrupRole = new javax.swing.ButtonGroup();
        Container1 = new javax.swing.JPanel();
        PanelKiri = new javax.swing.JPanel();
        ContainerKiri = new javax.swing.JPanel();
        headerLeftLogin = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        PanelKanan = new javax.swing.JPanel();
        ContainerKanan = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        containerTglRole = new javax.swing.JPanel();
        tglOp = new javax.swing.JToggleButton();
        tglKeps = new javax.swing.JToggleButton();
        jPanel6 = new javax.swing.JPanel();
        jPanel7 = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();
        txtUsername = new javax.swing.JTextField();
        jPanel8 = new javax.swing.JPanel();
        jLabel11 = new javax.swing.JLabel();
        txtPassword = new javax.swing.JPasswordField();
        btnLogin = new javax.swing.JButton();
        jLabel9 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setMaximumSize(new java.awt.Dimension(1068, 655));
        setMinimumSize(new java.awt.Dimension(1068, 655));
        setPreferredSize(new java.awt.Dimension(1068, 655));
        getContentPane().setLayout(new java.awt.CardLayout());

        Container1.setBackground(new java.awt.Color(231, 233, 230));
        Container1.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        Container1.setPreferredSize(new java.awt.Dimension(1280, 720));

        PanelKiri.setBackground(new java.awt.Color(20, 77, 50));
        PanelKiri.setBorder(javax.swing.BorderFactory.createEmptyBorder(40, 40, 40, 40));
        PanelKiri.setPreferredSize(new java.awt.Dimension(550, 688));
        PanelKiri.setLayout(new java.awt.CardLayout());

        ContainerKiri.setBackground(new java.awt.Color(34, 118, 75));
        ContainerKiri.setOpaque(false);

        headerLeftLogin.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 18)); // NOI18N
        headerLeftLogin.setForeground(new java.awt.Color(255, 255, 255));
        headerLeftLogin.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/siapV1Login.png"))); // NOI18N
        headerLeftLogin.setText("MTs Darul Ulum Kepel");
        headerLeftLogin.setIconTextGap(16);

        jLabel2.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(217, 238, 225));
        jLabel2.setText("© 2026 MTs Darul Ulum Kepel · v1.0");
        jLabel2.setPreferredSize(new java.awt.Dimension(224, 24));

        jPanel1.setOpaque(false);
        jPanel1.setPreferredSize(new java.awt.Dimension(160, 160));

        jPanel2.setOpaque(false);
        jPanel2.setPreferredSize(new java.awt.Dimension(37, 96));
        jPanel2.setLayout(new java.awt.GridLayout(2, 0));

        jLabel3.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 40)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("Sistem Informasi");
        jPanel2.add(jLabel3);

        jLabel4.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 40)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("Absensi & PPDB");
        jPanel2.add(jLabel4);

        jPanel3.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 0, 0, 0));
        jPanel3.setOpaque(false);
        jPanel3.setPreferredSize(new java.awt.Dimension(0, 64));
        jPanel3.setLayout(new java.awt.GridLayout(2, 0));

        jLabel5.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(217, 238, 225));
        jLabel5.setText("Absensi berbasis QR Code dan pengelolaan Penerimaan");
        jPanel3.add(jLabel5);

        jLabel6.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(217, 238, 225));
        jLabel6.setText("Peserta Didik Baru MTs Darul Ulum Kepel.");
        jPanel3.add(jLabel6);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(jPanel3, 66, 66, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        javax.swing.GroupLayout ContainerKiriLayout = new javax.swing.GroupLayout(ContainerKiri);
        ContainerKiri.setLayout(ContainerKiriLayout);
        ContainerKiriLayout.setHorizontalGroup(
            ContainerKiriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(headerLeftLogin, javax.swing.GroupLayout.DEFAULT_SIZE, 368, Short.MAX_VALUE)
            .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 368, Short.MAX_VALUE)
        );
        ContainerKiriLayout.setVerticalGroup(
            ContainerKiriLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(ContainerKiriLayout.createSequentialGroup()
                .addComponent(headerLeftLogin)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 162, Short.MAX_VALUE)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 163, Short.MAX_VALUE)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        PanelKiri.add(ContainerKiri, "card2");

        PanelKanan.setBackground(new java.awt.Color(255, 255, 255));
        PanelKanan.setPreferredSize(new java.awt.Dimension(682, 688));

        ContainerKanan.setOpaque(false);
        ContainerKanan.setPreferredSize(new java.awt.Dimension(394, 435));

        jLabel7.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 32)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(22, 32, 27));
        jLabel7.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel7.setText("Masuk Aplikasi");
        jLabel7.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        jLabel7.setPreferredSize(new java.awt.Dimension(37, 40));

        jLabel8.setBackground(new java.awt.Color(102, 112, 107));
        jLabel8.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(102, 112, 107));
        jLabel8.setText("Pilih peran dan masuk dengan akun Anda.");

        jPanel4.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 0, 0, 0));
        jPanel4.setOpaque(false);
        jPanel4.setPreferredSize(new java.awt.Dimension(0, 71));
        jPanel4.setLayout(new java.awt.CardLayout());

        containerTglRole.setBackground(new java.awt.Color(246, 247, 245));
        containerTglRole.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 4, 4, 4));
        containerTglRole.setPreferredSize(new java.awt.Dimension(394, 71));
        containerTglRole.setLayout(new java.awt.GridLayout(1, 2, 4, 4));

        btnGrupRole.add(tglOp);
        tglOp.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tglOp.setText("Operator");
        tglOp.setFocusPainted(false);
        containerTglRole.add(tglOp);

        btnGrupRole.add(tglKeps);
        tglKeps.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tglKeps.setText("Kepala Madrasah");
        tglKeps.setFocusPainted(false);
        containerTglRole.add(tglKeps);

        jPanel4.add(containerTglRole, "card2");

        jPanel6.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 0, 0, 0));
        jPanel6.setOpaque(false);
        jPanel6.setPreferredSize(new java.awt.Dimension(0, 263));

        jPanel7.setOpaque(false);
        jPanel7.setPreferredSize(new java.awt.Dimension(71, 80));

        jLabel10.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(102, 112, 107));
        jLabel10.setText("Username");
        jLabel10.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 8, 0));

        txtUsername.setBackground(new java.awt.Color(246, 247, 245));
        txtUsername.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        txtUsername.setMargin(new java.awt.Insets(2, 16, 2, 16));
        txtUsername.setPreferredSize(new java.awt.Dimension(90, 40));
        txtUsername.setSelectionColor(new java.awt.Color(51, 114, 83));

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(txtUsername, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(txtUsername, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        jPanel8.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 0, 16, 0));
        jPanel8.setOpaque(false);
        jPanel8.setPreferredSize(new java.awt.Dimension(0, 112));

        jLabel11.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(102, 112, 107));
        jLabel11.setText("Password");
        jLabel11.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 8, 0));

        txtPassword.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        txtPassword.setMargin(new java.awt.Insets(2, 16, 2, 16));
        txtPassword.setPreferredSize(new java.awt.Dimension(90, 40));
        txtPassword.setSelectionColor(new java.awt.Color(51, 114, 83));

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel11, javax.swing.GroupLayout.DEFAULT_SIZE, 394, Short.MAX_VALUE)
            .addComponent(txtPassword, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(txtPassword, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(3, 3, 3))
        );

        btnLogin.setBackground(new java.awt.Color(20, 77, 50));
        btnLogin.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnLogin.setForeground(new java.awt.Color(255, 255, 255));
        btnLogin.setText("Masuk");
        btnLogin.addActionListener(this::btnLoginActionPerformed);

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, 394, Short.MAX_VALUE)
            .addComponent(jPanel8, javax.swing.GroupLayout.DEFAULT_SIZE, 394, Short.MAX_VALUE)
            .addComponent(btnLogin, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(btnLogin, javax.swing.GroupLayout.DEFAULT_SIZE, 47, Short.MAX_VALUE)
                .addGap(0, 0, 0))
        );

        jLabel9.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(102, 112, 107));
        jLabel9.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel9.setText("Lupa kata sandi? Hubungi operator madrasah.");
        jLabel9.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 0, 0, 0));

        javax.swing.GroupLayout ContainerKananLayout = new javax.swing.GroupLayout(ContainerKanan);
        ContainerKanan.setLayout(ContainerKananLayout);
        ContainerKananLayout.setHorizontalGroup(
            ContainerKananLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jLabel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(ContainerKananLayout.createSequentialGroup()
                .addGroup(ContainerKananLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, 394, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 394, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 0, Short.MAX_VALUE))
        );
        ContainerKananLayout.setVerticalGroup(
            ContainerKananLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(ContainerKananLayout.createSequentialGroup()
                .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(jLabel8)
                .addGap(0, 0, 0)
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(jLabel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout PanelKananLayout = new javax.swing.GroupLayout(PanelKanan);
        PanelKanan.setLayout(PanelKananLayout);
        PanelKananLayout.setHorizontalGroup(
            PanelKananLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, PanelKananLayout.createSequentialGroup()
                .addContainerGap(89, Short.MAX_VALUE)
                .addComponent(ContainerKanan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(89, Short.MAX_VALUE))
        );
        PanelKananLayout.setVerticalGroup(
            PanelKananLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, PanelKananLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(ContainerKanan, javax.swing.GroupLayout.PREFERRED_SIZE, 436, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout Container1Layout = new javax.swing.GroupLayout(Container1);
        Container1.setLayout(Container1Layout);
        Container1Layout.setHorizontalGroup(
            Container1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(Container1Layout.createSequentialGroup()
                .addComponent(PanelKiri, javax.swing.GroupLayout.DEFAULT_SIZE, 448, Short.MAX_VALUE)
                .addGap(16, 16, 16)
                .addComponent(PanelKanan, javax.swing.GroupLayout.DEFAULT_SIZE, 572, Short.MAX_VALUE))
        );
        Container1Layout.setVerticalGroup(
            Container1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(PanelKiri, javax.swing.GroupLayout.DEFAULT_SIZE, 623, Short.MAX_VALUE)
            .addComponent(PanelKanan, javax.swing.GroupLayout.DEFAULT_SIZE, 623, Short.MAX_VALUE)
        );

        getContentPane().add(Container1, "card2");

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnLoginActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLoginActionPerformed



      
        prosesLogin();
    }//GEN-LAST:event_btnLoginActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        // atur warna aplikasi lalu tampilkan halaman login
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        System.setProperty("sun.java2d.uiScale", "1.25");

        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
            UiStyles.pasangDefaultInputStyle();
            UIManager.put("Component.focusColor", Color.decode("#337253"));
            UIManager.put("Component.accentColor", Color.decode("#337253"));
            UIManager.put("ComboBox.selectionBackground", Color.decode("#D9EEE1"));
            UIManager.put("ComboBox.selectionForeground", Color.decode("#16201B"));

            // Default style tabel dipakai bersama oleh seluruh frame.
            UIManager.put("Table.intercellSpacing", new java.awt.Dimension(1, 1));
            UIManager.put("Table.cellMargins", new java.awt.Insets(0, 16, 0, 16));
            UIManager.put("Table.showCellFocusIndicator", false);
            UIManager.put("Table.selectionBackground", Color.decode("#D9EEE1"));
            UIManager.put("Table.selectionInactiveBackground", Color.decode("#D9EEE1"));
            UIManager.put("Table.selectionForeground", Color.decode("#66706B"));
            UIManager.put("Table.selectionInactiveForeground", Color.decode("#66706B"));
            UIManager.put("Table.rowHeight", 41);
            UIManager.put("Table.background", Color.WHITE);
            UIManager.put("Table.foreground", Color.decode("#66706B"));
            UIManager.put("Table.scrollPaneBorder",
                    javax.swing.BorderFactory.createEmptyBorder());

            UIManager.put("TableHeader.height", 32);
            UIManager.put("TableHeader.background", Color.decode("#F6F7F5"));
            UIManager.put("TableHeader.foreground", Color.decode("#66706B"));
            UIManager.put("TableHeader.hoverBackground", Color.decode("#F6F7F5"));
            UIManager.put("TableHeader.hoverForeground", Color.decode("#66706B"));
            UIManager.put("TableHeader.pressedBackground", Color.decode("#F6F7F5"));
            UIManager.put("TableHeader.pressedForeground", Color.decode("#66706B"));
            UIManager.put("TableHeader.separatorColor", Color.decode("#F6F7F5"));
            UIManager.put("TableHeader.bottomSeparatorColor", Color.decode("#ECEDEB"));
            UIManager.put("TableHeader.cellMargins", new java.awt.Insets(0, 16, 0, 16));
            String[] fonts = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment()
                    .getAvailableFontFamilyNames();
            boolean hasHeaderFont = java.util.Arrays.asList(fonts)
                    .contains("Plus Jakarta Sans SemiBold");
            UIManager.put("TableHeader.font", hasHeaderFont
                    ? new java.awt.Font("Plus Jakarta Sans SemiBold", java.awt.Font.PLAIN, 12)
                    : UIManager.getFont("TableHeader.font").deriveFont(java.awt.Font.BOLD, 12f));
        } catch (UnsupportedLookAndFeelException e) {
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> {
            // cek session terlebih dahulu
            if (SessionManager.loadSession()) {
                views.util.StartupPemuatan.buka(null, mainFrame -> mainFrame.setVisible(true));
            } else {
                // tidak ada session atau session invalid, tampilkan login
                new LoginFrame().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel Container1;
    private javax.swing.JPanel ContainerKanan;
    private javax.swing.JPanel ContainerKiri;
    private javax.swing.JPanel PanelKanan;
    private javax.swing.JPanel PanelKiri;
    private javax.swing.ButtonGroup btnGrupRole;
    private javax.swing.JButton btnLogin;
    private javax.swing.JPanel containerTglRole;
    private javax.swing.JLabel headerLeftLogin;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JToggleButton tglKeps;
    private javax.swing.JToggleButton tglOp;
    private javax.swing.JPasswordField txtPassword;
    private javax.swing.JTextField txtUsername;
    // End of variables declaration//GEN-END:variables
}
