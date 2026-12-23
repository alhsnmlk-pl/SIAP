/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/OkCancelDialog.java to edit this template
 */
package views.dialog;

import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import views.util.UiStyles;
/**
 *
 * @author Al
 */
public class ModalFormTahunPelajaran extends javax.swing.JDialog {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(ModalFormTahunPelajaran.class.getName());
    private LocalDate[] saranTanggalTerakhir;

    /**
     * A return status code - returned if Cancel button has been pressed
     */
    public static final int RET_CANCEL = 0;
    /**
     * A return status code - returned if OK button has been
     */
    public static final int RET_OK = 1;

    /**
     * Creates new form ModalKonfirmasii
     */
    public ModalFormTahunPelajaran(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        views.util.AppFonts.install();
        initComponents();
        views.util.AppFonts.apply(this);
        UiStyles.setSvgIconPutih(btnSimpan, "IconCheck.svg");
        
        UiStyles.setPrimaryButton(btnSimpan);
        UiStyles.setSecondaryButton(btnBatal);
        getRootPane().setDefaultButton(btnSimpan);
        aturInputTanggal();

        // Close the dialog when Esc is pressed
        String cancelName = "cancel";
        InputMap inputMap = getRootPane().getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), cancelName);
        ActionMap actionMap = getRootPane().getActionMap();
        actionMap.put(cancelName, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                doClose(RET_CANCEL);
            }
        });


        this.setResizable(false);
        UiStyles.sesuaikanDialogInput(this);
    }

    /**
     * @return the return status of this dialog - one of RET_OK or RET_CANCEL
     */
    public int getReturnStatus() {
        return returnStatus;
    }

    public void setNamaTahunPelajaran(String namaTahun) {
        String nilaiTahun = namaTahun;
        if (namaTahun != null && namaTahun.matches("[0-9]{4}")) {
            int awal = Integer.parseInt(namaTahun);
            if (awal < 9999) {
                nilaiTahun = namaTahun + "/" + (awal + 1);
            }
        }
        tNamaTahunPelajaran.setText(nilaiTahun);
        perbaruiSaranTanggal(true);
    }

    public String getNamaTahunPelajaran() {
        return tNamaTahunPelajaran.getText().trim();
    }

    public void setStatusTahunPelajaran(String status) {
        String nilaiStatus = status;
        if (nilaiStatus == null || nilaiStatus.trim().isEmpty()) {
            nilaiStatus = "Draft";
        }
        lblStatus.setText(nilaiStatus);
        boolean arsip = "Arsip".equals(nilaiStatus);
        boolean aktif = "Aktif".equals(nilaiStatus);
        tNamaTahunPelajaran.setEnabled(!aktif && !arsip);
        setTanggalEnabled(!arsip);
        btnSimpan.setVisible(!arsip);
        if (arsip) {
            btnBatal.setText("Tutup");
            jPanel2.removeAll();
            jPanel2.setLayout(new java.awt.BorderLayout());
            jPanel2.add(btnBatal, java.awt.BorderLayout.EAST);
            jPanel2.revalidate();
            jPanel2.repaint();
        }
        if (status == null || status.trim().isEmpty()) {
            lblStatus.setText("Draft");
        } else {
            lblStatus.setText(status);
        }
    }

    public void setJudul(String judul) {
        jLabel1.setText(judul);
    }

    public void setJadwal(String mulaiGanjil, String selesaiGanjil,
            String mulaiGenap, String selesaiGenap) {
        LocalDate[] saran = tanggalSaran(tNamaTahunPelajaran.getText());
        java.util.Date[] nilai = {
            parseTanggal(mulaiGanjil), parseTanggal(selesaiGanjil),
            parseTanggal(mulaiGenap), parseTanggal(selesaiGenap)
        };
        views.component.DateChooserCustom[] input = {
            tanggalMulaiGanjil, tanggalSelesaiGanjil,
            tanggalMulaiGenap, tanggalSelesaiGenap
        };
        for (int i = 0; i < input.length; i++) {
            if (nilai[i] == null && saran != null && "Draft".equals(lblStatus.getText())) {
                nilai[i] = java.util.Date.from(saran[i]
                        .atStartOfDay(ZoneId.systemDefault()).toInstant());
            }
            input[i].setDate(nilai[i]);
        }
        saranTanggalTerakhir = saran;
    }

    public String getTanggalMulaiGanjil() {
        return formatTanggal(tanggalMulaiGanjil.getDate());
    }

    public String getTanggalSelesaiGanjil() {
        return formatTanggal(tanggalSelesaiGanjil.getDate());
    }

    public String getTanggalMulaiGenap() {
        return formatTanggal(tanggalMulaiGenap.getDate());
    }

    public String getTanggalSelesaiGenap() {
        return formatTanggal(tanggalSelesaiGenap.getDate());
    }

    private void aturInputTanggal() {
        lblStatus.setText("Draft");
        lblStatus.setOpaque(true);
        lblStatus.setBackground(java.awt.Color.WHITE);
        lblStatus.setForeground(java.awt.Color.decode("#66706B"));
        lblStatus.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                new com.formdev.flatlaf.ui.FlatLineBorder(
                        new java.awt.Insets(0, 0, 0, 0),
                        java.awt.Color.decode("#ECEDEB"), 1f, 100),
                javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 16)));
        tNamaTahunPelajaran.putClientProperty("JTextField.placeholderText", "contoh 2027/2028");
        tanggalMulaiGanjil.setDateFormatString("dd MMM yyyy");
        tanggalSelesaiGanjil.setDateFormatString("dd MMM yyyy");
        tanggalMulaiGenap.setDateFormatString("dd MMM yyyy");
        tanggalSelesaiGenap.setDateFormatString("dd MMM yyyy");
        tNamaTahunPelajaran.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                perbaruiSaranTanggal(false);
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                perbaruiSaranTanggal(false);
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                perbaruiSaranTanggal(false);
            }
        });
        saranTanggalTerakhir = tanggalSaran("");
    }

    private void setTanggalEnabled(boolean enabled) {
        setComponentEnabled(tanggalMulaiGanjil, enabled);
        setComponentEnabled(tanggalSelesaiGanjil, enabled);
        setComponentEnabled(tanggalMulaiGenap, enabled);
        setComponentEnabled(tanggalSelesaiGenap, enabled);
    }

    private void setComponentEnabled(java.awt.Component component, boolean enabled) {
        component.setEnabled(enabled);
        if (component instanceof java.awt.Container) {
            java.awt.Component[] children = ((java.awt.Container) component).getComponents();
            for (int i = 0; i < children.length; i++) {
                setComponentEnabled(children[i], enabled);
            }
        }
    }

    private void perbaruiSaranTanggal(boolean paksa) {
        LocalDate[] saranBaru = tanggalSaran(tNamaTahunPelajaran.getText());
        if (saranBaru == null) {
            return;
        }
        views.component.DateChooserCustom[] input = {
            tanggalMulaiGanjil, tanggalSelesaiGanjil,
            tanggalMulaiGenap, tanggalSelesaiGenap
        };
        for (int i = 0; i < input.length; i++) {
            LocalDate tanggalSaatIni = localDate(input[i].getDate());
            if (paksa || tanggalSaatIni == null
                    || (saranTanggalTerakhir != null && tanggalSaatIni.equals(saranTanggalTerakhir[i]))) {
                input[i].setDate(java.util.Date.from(saranBaru[i]
                        .atStartOfDay(ZoneId.systemDefault()).toInstant()));
            }
        }
        saranTanggalTerakhir = saranBaru;
    }

    private LocalDate[] tanggalSaran(String namaTahun) {
        if (namaTahun == null) {
            return null;
        }
        String tahunMulai = namaTahun.trim();
        if (tahunMulai.matches("[0-9]{4}/[0-9]{4}")) {
            int awal = Integer.parseInt(tahunMulai.substring(0, 4));
            int akhir = Integer.parseInt(tahunMulai.substring(5));
            if (awal >= 9999 || akhir != awal + 1) {
                return null;
            }
            tahunMulai = tahunMulai.substring(0, 4);
        }
        if (!tahunMulai.matches("[0-9]{4}")) {
            return null;
        }
        int awal = Integer.parseInt(tahunMulai);
        if (awal >= 9999) {
            return null;
        }
        int akhir = awal + 1;
        return new LocalDate[] {
            LocalDate.of(awal, 7, 1), LocalDate.of(awal, 12, 31),
            LocalDate.of(akhir, 1, 1), LocalDate.of(akhir, 6, 30)
        };
    }

    private LocalDate localDate(java.util.Date tanggal) {
        if (tanggal == null) {
            return null;
        }
        return tanggal.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private java.util.Date parseTanggal(String tanggal) {
        if (tanggal == null || tanggal.trim().isEmpty()) {
            return null;
        }
        try {
            return java.util.Date.from(LocalDate.parse(tanggal)
                    .atStartOfDay(ZoneId.systemDefault()).toInstant());
        } catch (java.time.format.DateTimeParseException e) {
            return null;
        }
    }

    private String formatTanggal(java.util.Date tanggal) {
        if (tanggal == null) {
            return "";
        }
        return localDate(tanggal).format(DateTimeFormatter.ISO_LOCAL_DATE);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel3 = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        jPanel7 = new javax.swing.JPanel();
        tNamaTahunPelajaran = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        jPanel16 = new javax.swing.JPanel();
        lblStatus = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jPanel8 = new javax.swing.JPanel();
        jPanel9 = new javax.swing.JPanel();
        jPanel10 = new javax.swing.JPanel();
        tanggalMulaiGanjil = new views.component.DateChooserCustom();
        jLabel2 = new javax.swing.JLabel();
        jPanel11 = new javax.swing.JPanel();
        tanggalSelesaiGanjil = new views.component.DateChooserCustom();
        jLabel4 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jPanel12 = new javax.swing.JPanel();
        jPanel13 = new javax.swing.JPanel();
        jPanel14 = new javax.swing.JPanel();
        tanggalMulaiGenap = new views.component.DateChooserCustom();
        jLabel7 = new javax.swing.JLabel();
        jPanel15 = new javax.swing.JPanel();
        tanggalSelesaiGenap = new views.component.DateChooserCustom();
        jLabel8 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        btnBatal = new javax.swing.JButton();
        btnSimpan = new javax.swing.JButton();
        jPanel6 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();

        setMinimumSize(new java.awt.Dimension(856, 520));
        setPreferredSize(new java.awt.Dimension(856, 520));
        setResizable(false);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent evt) {
                closeDialog(evt);
            }
        });

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 16, 24));
        jPanel3.setFocusable(false);
        jPanel3.setLayout(new java.awt.BorderLayout(8, 16));

        jPanel5.setOpaque(false);
        jPanel5.setPreferredSize(new java.awt.Dimension(336, 70));
        jPanel5.setLayout(new java.awt.GridLayout(1, 2, 16, 0));

        jPanel7.setOpaque(false);
        jPanel7.setLayout(new java.awt.BorderLayout(0, 8));

        tNamaTahunPelajaran.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tNamaTahunPelajaran.setMargin(new java.awt.Insets(2, 16, 2, 16));
        tNamaTahunPelajaran.setPreferredSize(new java.awt.Dimension(160, 40));
        tNamaTahunPelajaran.addActionListener(this::tNamaTahunPelajaranActionPerformed);
        jPanel7.add(tNamaTahunPelajaran, java.awt.BorderLayout.CENTER);

        jLabel5.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(102, 112, 107));
        jLabel5.setText("Tahun Pelajaran");
        jPanel7.add(jLabel5, java.awt.BorderLayout.PAGE_START);

        jPanel5.add(jPanel7);

        jPanel16.setOpaque(false);
        jPanel16.setLayout(new java.awt.BorderLayout(0, 8));

        lblStatus.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        lblStatus.setText("Draft");
        lblStatus.setPreferredSize(new java.awt.Dimension(160, 40));
        jPanel16.add(lblStatus, java.awt.BorderLayout.CENTER);

        jLabel9.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(102, 112, 107));
        jLabel9.setText("Status");
        jPanel16.add(jLabel9, java.awt.BorderLayout.PAGE_START);

        jPanel5.add(jPanel16);

        jPanel3.add(jPanel5, java.awt.BorderLayout.PAGE_START);

        jPanel1.setOpaque(false);
        jPanel1.setLayout(new java.awt.GridLayout(2, 0, 0, 16));

        jPanel8.setBackground(new java.awt.Color(246, 247, 245));
        jPanel8.setOpaque(false);
        jPanel8.setLayout(new java.awt.BorderLayout(0, 8));

        jPanel9.setOpaque(false);
        jPanel9.setLayout(new java.awt.GridLayout(1, 2, 16, 0));

        jPanel10.setOpaque(false);
        jPanel10.setLayout(new java.awt.BorderLayout(0, 8));
        jPanel10.add(tanggalMulaiGanjil, java.awt.BorderLayout.CENTER);

        jLabel2.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 12)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(102, 112, 107));
        jLabel2.setText("Tanggal Mulai");
        jPanel10.add(jLabel2, java.awt.BorderLayout.PAGE_START);

        jPanel9.add(jPanel10);

        jPanel11.setOpaque(false);
        jPanel11.setLayout(new java.awt.BorderLayout(0, 8));
        jPanel11.add(tanggalSelesaiGanjil, java.awt.BorderLayout.CENTER);

        jLabel4.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 12)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(102, 112, 107));
        jLabel4.setText("Tanggal Selesai");
        jPanel11.add(jLabel4, java.awt.BorderLayout.PAGE_START);

        jPanel9.add(jPanel11);

        jPanel8.add(jPanel9, java.awt.BorderLayout.CENTER);

        jLabel3.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(13, 59, 38));
        jLabel3.setText("Semester Ganjil");
        jPanel8.add(jLabel3, java.awt.BorderLayout.PAGE_START);

        jPanel1.add(jPanel8);

        jPanel12.setBackground(new java.awt.Color(246, 247, 245));
        jPanel12.setOpaque(false);
        jPanel12.setLayout(new java.awt.BorderLayout(0, 8));

        jPanel13.setOpaque(false);
        jPanel13.setLayout(new java.awt.GridLayout(1, 2, 16, 0));

        jPanel14.setOpaque(false);
        jPanel14.setLayout(new java.awt.BorderLayout(0, 8));
        jPanel14.add(tanggalMulaiGenap, java.awt.BorderLayout.CENTER);

        jLabel7.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 12)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(102, 112, 107));
        jLabel7.setText("Tanggal Mulai");
        jPanel14.add(jLabel7, java.awt.BorderLayout.PAGE_START);

        jPanel13.add(jPanel14);

        jPanel15.setOpaque(false);
        jPanel15.setLayout(new java.awt.BorderLayout(0, 8));
        jPanel15.add(tanggalSelesaiGenap, java.awt.BorderLayout.CENTER);

        jLabel8.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 12)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(102, 112, 107));
        jLabel8.setText("Tanggal Selesai");
        jPanel15.add(jLabel8, java.awt.BorderLayout.PAGE_START);

        jPanel13.add(jPanel15);

        jPanel12.add(jPanel13, java.awt.BorderLayout.CENTER);

        jLabel6.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(13, 59, 38));
        jLabel6.setText("Semester Genap");
        jPanel12.add(jLabel6, java.awt.BorderLayout.PAGE_START);

        jPanel1.add(jPanel12);

        jPanel3.add(jPanel1, java.awt.BorderLayout.CENTER);

        getContentPane().add(jPanel3, java.awt.BorderLayout.CENTER);

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 24, 24, 24));
        jPanel4.setPreferredSize(new java.awt.Dimension(856, 72));
        jPanel4.setLayout(new java.awt.BorderLayout());

        jPanel2.setOpaque(false);
        jPanel2.setPreferredSize(new java.awt.Dimension(208, 40));
        jPanel2.setLayout(new java.awt.GridLayout(1, 0, 8, 8));

        btnBatal.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 12)); // NOI18N
        btnBatal.setForeground(new java.awt.Color(15, 61, 46));
        btnBatal.setText("Batal");
        btnBatal.setPreferredSize(new java.awt.Dimension(80, 40));
        btnBatal.addActionListener(this::btnBatalActionPerformed);
        jPanel2.add(btnBatal);

        btnSimpan.setBackground(new java.awt.Color(20, 77, 50));
        btnSimpan.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 12)); // NOI18N
        btnSimpan.setForeground(new java.awt.Color(255, 255, 255));
        btnSimpan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/IconCheckPutih.png"))); // NOI18N
        btnSimpan.setText("Simpan");
        btnSimpan.setPreferredSize(new java.awt.Dimension(104, 40));
        btnSimpan.addActionListener(this::btnSimpanActionPerformed);
        jPanel2.add(btnSimpan);

        jPanel4.add(jPanel2, java.awt.BorderLayout.LINE_END);

        getContentPane().add(jPanel4, java.awt.BorderLayout.PAGE_END);

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));
        jPanel6.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 8, 24));
        jPanel6.setPreferredSize(new java.awt.Dimension(856, 64));
        jPanel6.setLayout(new java.awt.BorderLayout());

        jLabel1.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 20)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(13, 59, 38));
        jLabel1.setText("Edit Tahun Pelajaran  ");
        jPanel6.add(jLabel1, java.awt.BorderLayout.LINE_START);

        getContentPane().add(jPanel6, java.awt.BorderLayout.PAGE_START);

        setSize(new java.awt.Dimension(627, 489));
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    /**
     * Closes the dialog
     */
    private void closeDialog(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_closeDialog
        doClose(RET_CANCEL);
    }//GEN-LAST:event_closeDialog

    private void btnBatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBatalActionPerformed
        // TODO add your handling code here:
         doClose(RET_CANCEL);
    }//GEN-LAST:event_btnBatalActionPerformed

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanActionPerformed
        // TODO add your handling code here:
        doClose(RET_OK);
    }//GEN-LAST:event_btnSimpanActionPerformed

    private void tNamaTahunPelajaranActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tNamaTahunPelajaranActionPerformed
        // TODO add your handling code here:
        btnSimpan.doClick();
    }//GEN-LAST:event_tNamaTahunPelajaranActionPerformed
    
    private void doClose(int retStatus) {
        returnStatus = retStatus;
        setVisible(false);
        dispose();
    }

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                ModalFormTahunPelajaran dialog = new ModalFormTahunPelajaran(new javax.swing.JFrame(), true);
                dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosing(java.awt.event.WindowEvent e) {
                        System.exit(0);
                    }
                });
                dialog.setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBatal;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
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
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JTextField tNamaTahunPelajaran;
    private views.component.DateChooserCustom tanggalMulaiGanjil;
    private views.component.DateChooserCustom tanggalMulaiGenap;
    private views.component.DateChooserCustom tanggalSelesaiGanjil;
    private views.component.DateChooserCustom tanggalSelesaiGenap;
    // End of variables declaration//GEN-END:variables

    private int returnStatus = RET_CANCEL;
}
