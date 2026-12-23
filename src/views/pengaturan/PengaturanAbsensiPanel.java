/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package views.pengaturan;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.SwingWorker;
import models.modelAturanAbsensi;
import models.modelSemester;
import views.util.PanelRefreshable;
import views.util.UiStyles;

/**
 *
 * @author Al
 */
public class PengaturanAbsensiPanel extends javax.swing.JPanel implements PanelRefreshable {
    private List<modelAturanAbsensi> daftarAturanAbsensi = new ArrayList<>();
    private SwingWorker<modelAturanAbsensi, Void> pemuatAturan;
    private boolean pemuatanTertunda;
    private SwingWorker<HasilSimpanAbsensi, Void> penyimpanAturan;

    private static class HasilSimpanAbsensi {
        private String status;
        private boolean aturanBaru;

        private HasilSimpanAbsensi(String status, boolean aturanBaru) {
            this.status = status;
            this.aturanBaru = aturanBaru;
        }
    }

    /**
     * Creates new form PengaturanAbsensiPanel
     */
    public PengaturanAbsensiPanel() {
        // siapin tampilan panel pengaturan absensi
        initComponents();
        UiStyles.setSvgIconPutih(btnSimpan, "IconCheck.svg");

        UiStyles.setPrimaryButton(btnSimpan);
        UiStyles.setSvgIcon(jLabel11, "iconAbsenBerangkat.svg");
        UiStyles.setSvgIcon(jLabel28, "iconTerlambatSetelah.svg");
        UiStyles.setSvgIcon(jLabel30, "iconAbsenPulang.svg");

        UiStyles.setRoundedPanel(jPanel1, 0, 0, 0, 0, 32, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel3, 0, 0, 0, 0, 32, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel32, 0, 0, 0, 0, 32, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel20, 0, 16, 0, 16, 32, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel24, 0, 16, 0, 16, 32, "#ECEDEB", 1f);
        UiStyles.setRoundedPanel(jPanel25, 0, 16, 0, 16, 32, "#ECEDEB", 1f);
        styleButtonhari();
        for (javax.swing.JToggleButton tombol : tombolHari()) {
            tombol.addActionListener(evt -> perbaruiRingkasan());
        }
        refreshData();
    }

    private javax.swing.JToggleButton[] tombolHari() {
        return new javax.swing.JToggleButton[]{
            btnSenin, btnSelasa, btnRabu, btnKamis, btnJumat, btnSabtu, btnMinggu
        };
    }

    void styleButtonhari() {
        for (javax.swing.JToggleButton btn : tombolHari()) {
            btn.setFocusPainted(false);
            btn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
            btn.putClientProperty("FlatLaf.style",
                    "arc: 99;"
                    + "borderWidth: 0;"
                    + "background: #FFFFFF;"
                    + "foreground: #374151;"
                    + "selectedBackground: #144D32;"
                    + "selectedForeground: #FFFFFF;"
                    + "hoverBackground: #F3F4F6;"
                    + "pressedBackground: #E5E7EB;"
                    + "disabledBackground: #FFFFFF;"
                    + "disabledText: #66706B;"
                    + "disabledSelectedBackground: #FFFFFF;");
        }
    }

    @Override
    public void refreshData() {
        loadPengaturanAbsensi();
    }

    void loadPengaturanAbsensi() {
        if (pemuatAturan != null && !pemuatAturan.isDone()) {
            pemuatanTertunda = true;
            return;
        }
        pemuatanTertunda = false;
        SwingWorker<modelAturanAbsensi, Void> worker = new SwingWorker<modelAturanAbsensi, Void>() {
            @Override
            protected modelAturanAbsensi doInBackground() {
                return new modelAturanAbsensi().ambilAturanSemesterAktif();
            }

            @Override
            protected void done() {
                if (this != pemuatAturan) {
                    return;
                }
                try {
                    tampilkanPengaturan(get());
                } catch (Exception ex) {
                    views.dialog.info.ModalGagal.showGagal(PengaturanAbsensiPanel.this,
                            "Gagal", "Pengaturan absensi gagal dimuat.");
                }
                if (pemuatanTertunda) {
                    loadPengaturanAbsensi();
                }
            }
        };
        pemuatAturan = worker;
        views.util.PanelStartupTracker.lacak(worker);
        worker.execute();
    }

    private void tampilkanPengaturan(modelAturanAbsensi aturanAktif) {
        daftarAturanAbsensi = new ArrayList<>();
        if (aturanAktif != null) {
            daftarAturanAbsensi.add(aturanAktif);
        }
        if (daftarAturanAbsensi.isEmpty()) {
            tMulaiScan.setText("");
            tBatasMasuk.setText("");
            tTutupScan.setText("");
            tJamPulang.setText("");
            tTutupScanPulang.setText("");
            for (javax.swing.JToggleButton tombol : tombolHari()) {
                tombol.setSelected(false);
            }
            perbaruiRingkasan();
            return;
        }

        modelAturanAbsensi aturanAbsensi = daftarAturanAbsensi.get(0);
        tMulaiScan.setText(tampilkanWaktu(aturanAbsensi.getMulaiBerangkat()));
        tBatasMasuk.setText(tampilkanWaktu(aturanAbsensi.getBatasMasuk()));
        tTutupScan.setText(tampilkanWaktu(aturanAbsensi.getTutupBerangkat()));
        tJamPulang.setText(tampilkanWaktu(aturanAbsensi.getJamPulang()));
        tTutupScanPulang.setText(tampilkanWaktu(aturanAbsensi.getTutupPulang()));

        String[] hariAktif;
        if (aturanAbsensi.getHariAktif() == null) {
            hariAktif = new String[0];
        } else {
            hariAktif = aturanAbsensi.getHariAktif().split(",");
        }
        List<String> daftarHariAktif = new ArrayList<>();
        for (String hari : hariAktif) {
            daftarHariAktif.add(hari.trim());
        }
        javax.swing.JToggleButton[] tombolHari = tombolHari();
        for (int i = 0; i < tombolHari.length; i++) {
            tombolHari[i].setSelected(daftarHariAktif.contains(String.valueOf(i + 1)));
        }
        perbaruiRingkasan();
    }



    private String tampilkanWaktu(String waktu) {
        if (waktu == null || waktu.trim().isEmpty()) {
            return "";
        }
        if (waktu.length() > 5) {
            return waktu.substring(0, 5);
        } else {
            return waktu;
        }
    }

    private String formatWaktu(String waktu) {
        LocalTime jam;
        try {
            if (waktu.length() == 8) {
                jam = LocalTime.parse(waktu, DateTimeFormatter.ofPattern("H:mm:ss"));
            } else {
                jam = LocalTime.parse(waktu, DateTimeFormatter.ofPattern("H:mm"));
            }
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Format waktu harus HH:mm.");
        }
        return jam.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }

    private List<String> ambilHariAktif() {
        List<String> daftarHari = new ArrayList<>();
        javax.swing.JToggleButton[] tombolHari = tombolHari();
        for (int i = 0; i < tombolHari.length; i++) {
            if (tombolHari[i].isSelected()) {
                daftarHari.add(String.valueOf(i + 1));
            }
        }
        // Sudah otomatis terurut karena iterasi dari i=0 hingga i=6
        return daftarHari;
    }

    private void perbaruiRingkasan() {
        tJamAbsensiBerangkat.setText(
                tampilkanWaktu(tMulaiScan.getText()) + " - " + tampilkanWaktu(tTutupScan.getText()));
        tJamAbsensiTelat.setText(tampilkanWaktu(tBatasMasuk.getText()));
        tJamAbsensiPulang.setText(
                tampilkanWaktu(tJamPulang.getText()) + " - " + tampilkanWaktu(tTutupScanPulang.getText()));
        jLabel9.setText("Hari aktif (" + ambilHariAktif().size() + ")");
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        lblHeader = new javax.swing.JLabel();
        lblHeader1 = new javax.swing.JLabel();
        btnSimpan = new javax.swing.JButton();
        jPanel23 = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        jLabel21 = new javax.swing.JLabel();
        jLabel22 = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        jPanel7 = new javax.swing.JPanel();
        jPanel20 = new javax.swing.JPanel();
        jLabel11 = new javax.swing.JLabel();
        tJamAbsensiBerangkat = new javax.swing.JLabel();
        jPanel24 = new javax.swing.JPanel();
        jLabel28 = new javax.swing.JLabel();
        tJamAbsensiTelat = new javax.swing.JLabel();
        jPanel25 = new javax.swing.JPanel();
        jLabel30 = new javax.swing.JLabel();
        tJamAbsensiPulang = new javax.swing.JLabel();
        jPanel8 = new javax.swing.JPanel();
        jPanel9 = new javax.swing.JPanel();
        jLabel9 = new javax.swing.JLabel();
        jPanel10 = new javax.swing.JPanel();
        jPanel11 = new javax.swing.JPanel();
        btnSenin = new javax.swing.JToggleButton();
        btnSelasa = new javax.swing.JToggleButton();
        btnRabu = new javax.swing.JToggleButton();
        btnKamis = new javax.swing.JToggleButton();
        btnJumat = new javax.swing.JToggleButton();
        btnSabtu = new javax.swing.JToggleButton();
        btnMinggu = new javax.swing.JToggleButton();
        jPanel12 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();
        jPanel28 = new javax.swing.JPanel();
        jLabel17 = new javax.swing.JLabel();
        jPanel27 = new javax.swing.JPanel();
        jPanel29 = new javax.swing.JPanel();
        jPanel26 = new javax.swing.JPanel();
        tMulaiScan = new javax.swing.JTextField();
        jLabel20 = new javax.swing.JLabel();
        jPanel30 = new javax.swing.JPanel();
        tBatasMasuk = new javax.swing.JTextField();
        jLabel32 = new javax.swing.JLabel();
        jPanel31 = new javax.swing.JPanel();
        tTutupScan = new javax.swing.JTextField();
        jLabel33 = new javax.swing.JLabel();
        jPanel32 = new javax.swing.JPanel();
        jLabel12 = new javax.swing.JLabel();
        jPanel33 = new javax.swing.JPanel();
        jLabel34 = new javax.swing.JLabel();
        jPanel34 = new javax.swing.JPanel();
        jPanel35 = new javax.swing.JPanel();
        jPanel36 = new javax.swing.JPanel();
        tJamPulang = new javax.swing.JTextField();
        jLabel35 = new javax.swing.JLabel();
        jPanel37 = new javax.swing.JPanel();
        tTutupScanPulang = new javax.swing.JTextField();
        jLabel36 = new javax.swing.JLabel();
        jPanel38 = new javax.swing.JPanel();

        setLayout(new java.awt.BorderLayout());

        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 16, 0));
        pnlHeader.setMinimumSize(new java.awt.Dimension(958, 69));
        pnlHeader.setOpaque(false);

        lblHeader.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 20)); // NOI18N
        lblHeader.setForeground(new java.awt.Color(22, 32, 27));
        lblHeader.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHeader.setText("Pengaturan Absensi");
        lblHeader.setMaximumSize(new java.awt.Dimension(627, 25));
        lblHeader.setMinimumSize(new java.awt.Dimension(627, 25));
        lblHeader.setPreferredSize(new java.awt.Dimension(627, 25));

        lblHeader1.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        lblHeader1.setForeground(new java.awt.Color(102, 112, 107));
        lblHeader1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHeader1.setText("Atur rentang waktu absen berangkat dan absen pulang");
        lblHeader1.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 0, 0));
        lblHeader1.setMaximumSize(new java.awt.Dimension(627, 28));
        lblHeader1.setMinimumSize(new java.awt.Dimension(627, 28));
        lblHeader1.setPreferredSize(new java.awt.Dimension(627, 28));

        btnSimpan.setBackground(new java.awt.Color(20, 77, 50));
        btnSimpan.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnSimpan.setForeground(new java.awt.Color(255, 255, 255));
        btnSimpan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/imgNajwa_IconCheck.png"))); // NOI18N
        btnSimpan.setText("Simpan Pengaturan");
        btnSimpan.setIconTextGap(8);
        btnSimpan.setMargin(new java.awt.Insets(0, 16, 0, 16));
        btnSimpan.setMaximumSize(new java.awt.Dimension(130, 40));
        btnSimpan.setMinimumSize(new java.awt.Dimension(130, 40));
        btnSimpan.setPreferredSize(new java.awt.Dimension(130, 40));
        btnSimpan.addActionListener(this::btnSimpanActionPerformed);

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblHeader1, javax.swing.GroupLayout.DEFAULT_SIZE, 984, Short.MAX_VALUE)
                    .addComponent(lblHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 206, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlHeaderLayout.createSequentialGroup()
                        .addComponent(lblHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, 0)
                        .addComponent(lblHeader1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(0, 0, Short.MAX_VALUE))
        );

        add(pnlHeader, java.awt.BorderLayout.PAGE_START);

        jPanel23.setLayout(new java.awt.BorderLayout(16, 16));

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setPreferredSize(new java.awt.Dimension(373, 512));
        jPanel1.setLayout(new java.awt.BorderLayout());

        jPanel5.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 0, 24));
        jPanel5.setOpaque(false);
        jPanel5.setPreferredSize(new java.awt.Dimension(370, 40));
        jPanel5.setLayout(new java.awt.CardLayout());
        jPanel5.add(jLabel21, "card2");

        jLabel22.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        jLabel22.setText("Ringkasan & Hari Aktif");
        jPanel5.add(jLabel22, "card3");

        jPanel1.add(jPanel5, java.awt.BorderLayout.PAGE_START);

        jPanel6.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 24, 24));
        jPanel6.setOpaque(false);
        jPanel6.setLayout(new java.awt.BorderLayout());

        jPanel7.setOpaque(false);
        jPanel7.setPreferredSize(new java.awt.Dimension(322, 160));
        jPanel7.setLayout(new java.awt.GridLayout(3, 1, 8, 8));

        jPanel20.setBackground(new java.awt.Color(246, 247, 245));
        jPanel20.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 16));
        jPanel20.setLayout(new java.awt.BorderLayout());

        jLabel11.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(102, 112, 107));
        jLabel11.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/imgNajwa_Text.png"))); // NOI18N
        jLabel11.setText("Absen Berangkat");
        jLabel11.setIconTextGap(8);
        jPanel20.add(jLabel11, java.awt.BorderLayout.LINE_START);

        tJamAbsensiBerangkat.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        tJamAbsensiBerangkat.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        tJamAbsensiBerangkat.setText("06 : 00 - 08.00");
        jPanel20.add(tJamAbsensiBerangkat, java.awt.BorderLayout.CENTER);

        jPanel7.add(jPanel20);

        jPanel24.setBackground(new java.awt.Color(246, 247, 245));
        jPanel24.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 16));
        jPanel24.setLayout(new java.awt.BorderLayout());

        jLabel28.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        jLabel28.setForeground(new java.awt.Color(102, 112, 107));
        jLabel28.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/imgNajwa_Text2.png"))); // NOI18N
        jLabel28.setText("Terlambat Setelah");
        jLabel28.setIconTextGap(8);
        jPanel24.add(jLabel28, java.awt.BorderLayout.LINE_START);

        tJamAbsensiTelat.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        tJamAbsensiTelat.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        tJamAbsensiTelat.setText("06 : 00 - 08.00");
        jPanel24.add(tJamAbsensiTelat, java.awt.BorderLayout.CENTER);

        jPanel7.add(jPanel24);

        jPanel25.setBackground(new java.awt.Color(246, 247, 245));
        jPanel25.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 16));
        jPanel25.setLayout(new java.awt.BorderLayout());

        jLabel30.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        jLabel30.setForeground(new java.awt.Color(102, 112, 107));
        jLabel30.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/imgNajwa_Text3.png"))); // NOI18N
        jLabel30.setText("Absen Pulang");
        jLabel30.setIconTextGap(8);
        jPanel25.add(jLabel30, java.awt.BorderLayout.LINE_START);

        tJamAbsensiPulang.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        tJamAbsensiPulang.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        tJamAbsensiPulang.setText("06 : 00 - 08.00");
        jPanel25.add(tJamAbsensiPulang, java.awt.BorderLayout.CENTER);

        jPanel7.add(jPanel25);

        jPanel6.add(jPanel7, java.awt.BorderLayout.PAGE_START);

        jPanel8.setOpaque(false);
        jPanel8.setLayout(new java.awt.BorderLayout());

        jPanel9.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 0, 0, 0));
        jPanel9.setOpaque(false);
        jPanel9.setPreferredSize(new java.awt.Dimension(322, 40));
        jPanel9.setLayout(new java.awt.CardLayout());

        jLabel9.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel9.setText("Hari aktif (6)");
        jPanel9.add(jLabel9, "card2");

        jPanel8.add(jPanel9, java.awt.BorderLayout.PAGE_START);

        jPanel10.setOpaque(false);
        jPanel10.setLayout(new java.awt.BorderLayout());

        jPanel11.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 0, 0, 0));
        jPanel11.setOpaque(false);
        jPanel11.setPreferredSize(new java.awt.Dimension(322, 80));
        jPanel11.setLayout(new java.awt.GridLayout(2, 4, 8, 8));

        btnSenin.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        btnSenin.setSelected(true);
        btnSenin.setText("Senin");
        jPanel11.add(btnSenin);

        btnSelasa.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        btnSelasa.setText("Selasa");
        jPanel11.add(btnSelasa);

        btnRabu.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        btnRabu.setText("Rabu");
        jPanel11.add(btnRabu);

        btnKamis.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        btnKamis.setText("Kamis");
        jPanel11.add(btnKamis);

        btnJumat.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        btnJumat.setText("Jumat");
        jPanel11.add(btnJumat);

        btnSabtu.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        btnSabtu.setText("Sabtu");
        jPanel11.add(btnSabtu);

        btnMinggu.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        btnMinggu.setText("Minggu");
        jPanel11.add(btnMinggu);

        jPanel10.add(jPanel11, java.awt.BorderLayout.PAGE_START);

        jPanel12.setOpaque(false);
        jPanel12.setPreferredSize(new java.awt.Dimension(322, 150));
        jPanel12.setLayout(new java.awt.CardLayout());

        jLabel1.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(102, 112, 107));
        jLabel1.setText("Perububahan berlaku untuk sesi Scan QR Selanjutnya.");
        jLabel1.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM);
        jPanel12.add(jLabel1, "card2");

        jPanel10.add(jPanel12, java.awt.BorderLayout.PAGE_END);

        jPanel8.add(jPanel10, java.awt.BorderLayout.CENTER);

        jPanel6.add(jPanel8, java.awt.BorderLayout.CENTER);

        jPanel1.add(jPanel6, java.awt.BorderLayout.CENTER);

        jPanel23.add(jPanel1, java.awt.BorderLayout.LINE_END);

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setOpaque(false);
        jPanel2.setLayout(new java.awt.GridLayout(2, 1, 16, 16));

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setPreferredSize(new java.awt.Dimension(568, 248));
        jPanel3.setLayout(new java.awt.BorderLayout());

        jLabel10.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        jLabel10.setText("Sesi Berangkat");
        jLabel10.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 26, 0, 26));
        jLabel10.setPreferredSize(new java.awt.Dimension(83, 40));
        jPanel3.add(jLabel10, java.awt.BorderLayout.PAGE_START);

        jPanel28.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 24, 24));
        jPanel28.setOpaque(false);
        jPanel28.setLayout(new java.awt.BorderLayout());

        jLabel17.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        jLabel17.setForeground(new java.awt.Color(102, 112, 107));
        jLabel17.setText("Scan setelah batas masuk otomatis ditandai Terlambat. Scan di tutup setelah jam tutup. ");
        jPanel28.add(jLabel17, java.awt.BorderLayout.PAGE_START);

        jPanel27.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 0, 0, 0));
        jPanel27.setOpaque(false);
        jPanel27.setLayout(new java.awt.BorderLayout());

        jPanel29.setOpaque(false);
        jPanel29.setPreferredSize(new java.awt.Dimension(534, 75));
        jPanel29.setLayout(new java.awt.GridLayout(1, 3, 16, 16));

        jPanel26.setOpaque(false);
        jPanel26.setLayout(new java.awt.BorderLayout());

        tMulaiScan.addActionListener(this::tMulaiScanActionPerformed);
        jPanel26.add(tMulaiScan, java.awt.BorderLayout.CENTER);

        jLabel20.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        jLabel20.setText("Mulai Scan");
        jLabel20.setToolTipText("");
        jLabel20.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 16, 0));
        jLabel20.setPreferredSize(new java.awt.Dimension(60, 32));
        jLabel20.setVerticalTextPosition(javax.swing.SwingConstants.TOP);
        jPanel26.add(jLabel20, java.awt.BorderLayout.PAGE_START);

        jPanel29.add(jPanel26);

        jPanel30.setOpaque(false);
        jPanel30.setLayout(new java.awt.BorderLayout());

        tBatasMasuk.addActionListener(this::tBatasMasukActionPerformed);
        jPanel30.add(tBatasMasuk, java.awt.BorderLayout.CENTER);

        jLabel32.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        jLabel32.setText("Batas Masuk");
        jLabel32.setToolTipText("");
        jLabel32.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 16, 0));
        jLabel32.setVerticalTextPosition(javax.swing.SwingConstants.TOP);
        jPanel30.add(jLabel32, java.awt.BorderLayout.PAGE_START);

        jPanel29.add(jPanel30);

        jPanel31.setOpaque(false);
        jPanel31.setLayout(new java.awt.BorderLayout());

        tTutupScan.addActionListener(this::tTutupScanActionPerformed);
        jPanel31.add(tTutupScan, java.awt.BorderLayout.CENTER);

        jLabel33.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        jLabel33.setText("Tutup Scan");
        jLabel33.setToolTipText("");
        jLabel33.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 16, 0));
        jLabel33.setVerticalTextPosition(javax.swing.SwingConstants.TOP);
        jPanel31.add(jLabel33, java.awt.BorderLayout.PAGE_START);

        jPanel29.add(jPanel31);

        jPanel27.add(jPanel29, java.awt.BorderLayout.PAGE_START);

        jPanel28.add(jPanel27, java.awt.BorderLayout.CENTER);

        jPanel3.add(jPanel28, java.awt.BorderLayout.CENTER);

        jPanel2.add(jPanel3);

        jPanel32.setBackground(new java.awt.Color(255, 255, 255));
        jPanel32.setPreferredSize(new java.awt.Dimension(568, 248));
        jPanel32.setLayout(new java.awt.BorderLayout());

        jLabel12.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        jLabel12.setText("Sesi Pulang");
        jLabel12.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 26, 0, 26));
        jLabel12.setPreferredSize(new java.awt.Dimension(83, 40));
        jPanel32.add(jLabel12, java.awt.BorderLayout.PAGE_START);

        jPanel33.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 24, 24));
        jPanel33.setOpaque(false);
        jPanel33.setLayout(new java.awt.BorderLayout());

        jLabel34.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        jLabel34.setForeground(new java.awt.Color(102, 112, 107));
        jLabel34.setText("Scan sebelum jam pulang ditandai Pulang awal. Siswa tanpa scan pulang ditandai Tanpa Pulang.");
        jPanel33.add(jLabel34, java.awt.BorderLayout.PAGE_START);

        jPanel34.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 0, 0, 0));
        jPanel34.setOpaque(false);
        jPanel34.setLayout(new java.awt.BorderLayout());

        jPanel35.setOpaque(false);
        jPanel35.setPreferredSize(new java.awt.Dimension(534, 75));
        jPanel35.setLayout(new java.awt.GridLayout(1, 3, 16, 16));

        jPanel36.setOpaque(false);
        jPanel36.setLayout(new java.awt.BorderLayout());

        tJamPulang.addActionListener(this::tJamPulangActionPerformed);
        jPanel36.add(tJamPulang, java.awt.BorderLayout.CENTER);

        jLabel35.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        jLabel35.setText("Jam Pulang");
        jLabel35.setToolTipText("");
        jLabel35.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 16, 0));
        jLabel35.setVerticalTextPosition(javax.swing.SwingConstants.TOP);
        jPanel36.add(jLabel35, java.awt.BorderLayout.PAGE_START);

        jPanel35.add(jPanel36);

        jPanel37.setOpaque(false);
        jPanel37.setLayout(new java.awt.BorderLayout());

        tTutupScanPulang.addActionListener(this::tTutupScanPulangActionPerformed);
        jPanel37.add(tTutupScanPulang, java.awt.BorderLayout.CENTER);

        jLabel36.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        jLabel36.setText("Tutup Scan");
        jLabel36.setToolTipText("");
        jLabel36.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 16, 0));
        jLabel36.setVerticalTextPosition(javax.swing.SwingConstants.TOP);
        jPanel37.add(jLabel36, java.awt.BorderLayout.PAGE_START);

        jPanel35.add(jPanel37);

        jPanel38.setOpaque(false);
        jPanel38.setLayout(new java.awt.BorderLayout());
        jPanel35.add(jPanel38);

        jPanel34.add(jPanel35, java.awt.BorderLayout.PAGE_START);

        jPanel33.add(jPanel34, java.awt.BorderLayout.CENTER);

        jPanel32.add(jPanel33, java.awt.BorderLayout.CENTER);

        jPanel2.add(jPanel32);

        jPanel23.add(jPanel2, java.awt.BorderLayout.CENTER);

        add(jPanel23, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanActionPerformed
        // Validasi hari aktif
        List<String> hariAktif = ambilHariAktif();
        if (hariAktif.isEmpty()) {
            views.dialog.info.ModalWarning.showWarning(this, "Peringatan",
                    "Pilih minimal satu hari aktif.");
            return;
        }

        // Validasi dan format waktu
        String mulaiBerangkat;
        String batasMasuk;
        String tutupBerangkat;
        String jamPulang;
        String tutupPulang;
        try {
            mulaiBerangkat = formatWaktu(tMulaiScan.getText().trim());
            batasMasuk = formatWaktu(tBatasMasuk.getText().trim());
            tutupBerangkat = formatWaktu(tTutupScan.getText().trim());
            jamPulang = formatWaktu(tJamPulang.getText().trim());
            tutupPulang = formatWaktu(tTutupScanPulang.getText().trim());
        } catch (IllegalArgumentException e) {
            views.dialog.info.ModalWarning.showWarning(this, "Peringatan", e.getMessage());
            return;
        }

        LocalTime mulai = LocalTime.parse(mulaiBerangkat);
        LocalTime batas = LocalTime.parse(batasMasuk);
        LocalTime tutup = LocalTime.parse(tutupBerangkat);
        LocalTime pulang = LocalTime.parse(jamPulang);
        LocalTime tutupPulangWaktu = LocalTime.parse(tutupPulang);
        
        // Validasi urutan waktu berangkat: Mulai < Batas < Tutup
        if (batas.isBefore(mulai) || batas.equals(mulai)) {
            views.dialog.info.ModalWarning.showWarning(this, "Peringatan",
                    "Batas Masuk harus setelah Mulai Scan.");
            return;
        }
        if (tutup.isBefore(batas) || tutup.equals(batas)) {
            views.dialog.info.ModalWarning.showWarning(this, "Peringatan",
                    "Tutup Scan (berangkat) harus setelah Batas Masuk.");
            return;
        }
        
        // Validasi urutan waktu pulang: Jam Pulang < Tutup Pulang
        if (tutupPulangWaktu.isBefore(pulang) || tutupPulangWaktu.equals(pulang)) {
            views.dialog.info.ModalWarning.showWarning(this, "Peringatan",
                    "Tutup Scan Pulang harus setelah Jam Pulang.");
            return;
        }
        
        // Validasi jam pulang setelah sesi berangkat
        if (pulang.isBefore(tutup) || pulang.equals(tutup)) {
            views.dialog.info.ModalWarning.showWarning(this, "Peringatan",
                    "Jam Pulang harus setelah Tutup Scan berangkat.");
            return;
        }

        if (penyimpanAturan != null && !penyimpanAturan.isDone()) {
            return;
        }
        String hariAktifDisimpan = String.join(",", hariAktif);
        String idSemesterTampilan = null;
        if (!daftarAturanAbsensi.isEmpty()) {
            idSemesterTampilan = daftarAturanAbsensi.get(0).getIdSemester();
        }
        String idSemesterTerlihat = idSemesterTampilan;
        btnSimpan.setEnabled(false);
        SwingWorker<HasilSimpanAbsensi, Void> worker = new SwingWorker<HasilSimpanAbsensi, Void>() {
            @Override
            protected HasilSimpanAbsensi doInBackground() {
                modelSemester semesterAktif = new modelSemester().ambilSemesterAktif();
                if (semesterAktif == null) {
                    return new HasilSimpanAbsensi("tanpa_semester", false);
                }
                modelAturanAbsensi aturanAktif = new modelAturanAbsensi().ambilAturanSemesterAktif();
                if ((idSemesterTerlihat == null && aturanAktif != null)
                        || (idSemesterTerlihat != null
                        && (aturanAktif == null
                        || !idSemesterTerlihat.equals(semesterAktif.getIdSemester())))) {
                    return new HasilSimpanAbsensi("semester_berubah", false);
                }
                modelAturanAbsensi aturanSimpan;
                boolean aturanBaru = false;
                if (idSemesterTerlihat == null) {
                    aturanSimpan = new modelAturanAbsensi();
                    aturanSimpan.setIdAturan();
                    aturanSimpan.setIdSemester(semesterAktif.getIdSemester());
                    aturanBaru = true;
                } else {
                    aturanSimpan = aturanAktif;
                }
                aturanSimpan.setHariAktif(hariAktifDisimpan);
                aturanSimpan.setMulaiBerangkat(mulaiBerangkat);
                aturanSimpan.setBatasMasuk(batasMasuk);
                aturanSimpan.setTutupBerangkat(tutupBerangkat);
                aturanSimpan.setJamPulang(jamPulang);
                aturanSimpan.setTutupPulang(tutupPulang);
                boolean berhasil;
                if (aturanBaru) {
                    berhasil = aturanSimpan.tambah();
                } else {
                    berhasil = aturanSimpan.ubah();
                }
                if (berhasil) {
                    return new HasilSimpanAbsensi("berhasil", aturanBaru);
                }
                return new HasilSimpanAbsensi("gagal", false);
            }

            @Override
            protected void done() {
                if (this != penyimpanAturan) {
                    return;
                }
                btnSimpan.setEnabled(true);
                try {
                    HasilSimpanAbsensi hasil = get();
                    if ("tanpa_semester".equals(hasil.status)) {
                        views.dialog.info.ModalWarning.showWarning(PengaturanAbsensiPanel.this,
                                "Validasi", "Tidak ada semester aktif");
                    } else if ("semester_berubah".equals(hasil.status)) {
                        loadPengaturanAbsensi();
                        views.dialog.info.ModalWarning.showWarning(PengaturanAbsensiPanel.this,
                                "Validasi", "Semester berubah. Periksa pengaturan kembali");
                    } else if ("berhasil".equals(hasil.status)) {
                        loadPengaturanAbsensi();
                        String pesan = "Pengaturan absensi berhasil disimpan.";
                        if (hasil.aturanBaru) {
                            pesan = "Pengaturan absensi berhasil ditambahkan.";
                        }
                        views.dialog.info.ModalInformasi.showMessage(PengaturanAbsensiPanel.this,
                                "Sukses", pesan);
                    } else {
                        views.dialog.info.ModalGagal.showGagal(PengaturanAbsensiPanel.this,
                                "Gagal", "Pengaturan absensi gagal disimpan.");
                    }
                } catch (Exception ex) {
                    views.dialog.info.ModalGagal.showGagal(PengaturanAbsensiPanel.this,
                            "Gagal", "Pengaturan absensi gagal disimpan.");
                }
            }
        };
        penyimpanAturan = worker;
        worker.execute();
    }//GEN-LAST:event_btnSimpanActionPerformed

    private void tMulaiScanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tMulaiScanActionPerformed
        perbaruiRingkasan();
    }//GEN-LAST:event_tMulaiScanActionPerformed

    private void tBatasMasukActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tBatasMasukActionPerformed
        perbaruiRingkasan();
    }//GEN-LAST:event_tBatasMasukActionPerformed

    private void tTutupScanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tTutupScanActionPerformed
        perbaruiRingkasan();
    }//GEN-LAST:event_tTutupScanActionPerformed

    private void tJamPulangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tJamPulangActionPerformed
        perbaruiRingkasan();
    }//GEN-LAST:event_tJamPulangActionPerformed

    private void tTutupScanPulangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tTutupScanPulangActionPerformed
        perbaruiRingkasan();
    }//GEN-LAST:event_tTutupScanPulangActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JToggleButton btnJumat;
    private javax.swing.JToggleButton btnKamis;
    private javax.swing.JToggleButton btnMinggu;
    private javax.swing.JToggleButton btnRabu;
    private javax.swing.JToggleButton btnSabtu;
    private javax.swing.JToggleButton btnSelasa;
    private javax.swing.JToggleButton btnSenin;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel32;
    private javax.swing.JLabel jLabel33;
    private javax.swing.JLabel jLabel34;
    private javax.swing.JLabel jLabel35;
    private javax.swing.JLabel jLabel36;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel20;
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
    private javax.swing.JPanel jPanel35;
    private javax.swing.JPanel jPanel36;
    private javax.swing.JPanel jPanel37;
    private javax.swing.JPanel jPanel38;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JLabel lblHeader;
    private javax.swing.JLabel lblHeader1;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JTextField tBatasMasuk;
    private javax.swing.JLabel tJamAbsensiBerangkat;
    private javax.swing.JLabel tJamAbsensiPulang;
    private javax.swing.JLabel tJamAbsensiTelat;
    private javax.swing.JTextField tJamPulang;
    private javax.swing.JTextField tMulaiScan;
    private javax.swing.JTextField tTutupScan;
    private javax.swing.JTextField tTutupScanPulang;
    // End of variables declaration//GEN-END:variables
}
