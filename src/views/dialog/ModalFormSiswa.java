/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/OkCancelDialog.java to edit this template
 */
package views.dialog;

import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import javax.swing.SwingWorker;
import views.util.UiStyles;
import java.util.ArrayList;
import java.util.List;
import models.modelKelas;

/**
 *
 * @author Al
 */
public class ModalFormSiswa extends javax.swing.JDialog {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(ModalFormSiswa.class.getName());
    private final List<modelKelas> daftarKelas = new ArrayList<>();
    private String idKelasTertunda;

    /**
     * A return status code - returned if Cancel button has been pressed
     */
    public static final int RET_CANCEL = 0;
    /**
     * A return status code - returned if OK button has been pressed
     */
    public static final int RET_OK = 1;

    /**
     * Creates new form ModalKonfirmasii
     */
    public ModalFormSiswa(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        views.util.AppFonts.install();
        initComponents();
        views.util.AppFonts.apply(this);
        loadDaftarKelas();

        UiStyles.setComboBoxStyle(cJenisKelamin);
        UiStyles.setComboBoxStyle(cKelas);

        UiStyles.setSecondaryButton(btnBatal);
        UiStyles.setPrimaryButton(btnSimpan);
        UiStyles.aturEnterTombol(this, btnSimpan);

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

        this.setSize(512, 565);

        this.setResizable(false);

        resetForm();
        UiStyles.sesuaikanDialogInput(this);
    }

    private void resetForm() {

        tNis.setText("");
        tNamaLengkap.setText("");
        tNamaWali.setText("");
        tAlamat.setText("");

        cJenisKelamin.setSelectedIndex(0);
        cKelas.setSelectedIndex(0);

    }

    private void loadDaftarKelas() {
        cKelas.setEnabled(false);
        btnSimpan.setEnabled(false);
        new SwingWorker<List<modelKelas>, Void>() {
            @Override
            protected List<modelKelas> doInBackground() {
                return new modelKelas().tampilSemua();
            }

            @Override
            protected void done() {
                try {
                    daftarKelas.clear();
                    daftarKelas.addAll(get());
                    cKelas.removeAllItems();
                    cKelas.addItem("-");
                    for (modelKelas kelas : daftarKelas) {
                        cKelas.addItem(kelas.getNamaKelas());
                    }
                    cKelas.setEnabled(true);
                    btnSimpan.setEnabled(true);
                    if (idKelasTertunda != null) {
                        setIdKelas(idKelasTertunda);
                    }
                } catch (Exception ex) {
                    views.dialog.info.ModalGagal.showGagal(ModalFormSiswa.this,
                            "Gagal", "Daftar kelas gagal dimuat.");
                }
            }
        }.execute();
    }

    public String getNis() {
        return tNis.getText().trim();
    }

    public void setNis(String value) {
        if (value == null) {
            tNis.setText("");
        } else {
            tNis.setText(value);
        }
    }

    public String getNamaLengkap() {
        return tNamaLengkap.getText().trim();
    }

    public void setNamaLengkap(String value) {
        if (value == null) {
            tNamaLengkap.setText("");
        } else {
            tNamaLengkap.setText(value);
        }
    }

    public String getJenisKelamin() {
        Object jenisKelamin = cJenisKelamin.getSelectedItem();
        if (jenisKelamin == null) {
            return null;
        }
        if ("Laki-laki".equals(jenisKelamin.toString())) {
            return "L";
        } else if ("Perempuan".equals(jenisKelamin.toString())) {
            return "P";
        }
        return null;
    }

    public void setJenisKelamin(String value) {
        if ("L".equalsIgnoreCase(value) || "Laki-laki".equalsIgnoreCase(value)) {
            cJenisKelamin.setSelectedItem("Laki-laki");
        } else if ("P".equalsIgnoreCase(value) || "Perempuan".equalsIgnoreCase(value)) {
            cJenisKelamin.setSelectedItem("Perempuan");
        }
    }

    public String getNamaWali() {
        return tNamaWali.getText().trim();
    }

    public void setNamaWali(String value) {
        if (value == null) {
            tNamaWali.setText("");
        } else {
            tNamaWali.setText(value);
        }
    }

    public String getAlamat() {
        return tAlamat.getText().trim();
    }

    public void setAlamat(String value) {
        if (value == null) {
            tAlamat.setText("");
        } else {
            tAlamat.setText(value);
        }
    }

    public void setJudul(String judul) {
        jLabel1.setText(judul);
    }

    public String getIdKelas() {
        int indexKelas = cKelas.getSelectedIndex();
        if (indexKelas <= 0) {
            return null;
        }
        return daftarKelas.get(indexKelas - 1).getIdKelas();
    }

    public void setIdKelas(String idKelas) {
        idKelasTertunda = idKelas;
        cKelas.setSelectedIndex(0);
        if (idKelas == null) {
            return;
        }
        for (int i = 0; i < daftarKelas.size(); i++) {
            if (idKelas.equals(daftarKelas.get(i).getIdKelas())) {
                cKelas.setSelectedIndex(i + 1);
                return;
            }
        }
    }

    /**
     * @return the return status of this dialog - one of RET_OK or RET_CANCEL
     */
    public int getReturnStatus() {
        return returnStatus;
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel4 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        btnBatal = new javax.swing.JButton();
        btnSimpan = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jPanel7 = new javax.swing.JPanel();
        jPanel11 = new javax.swing.JPanel();
        tNis = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        jPanel12 = new javax.swing.JPanel();
        cJenisKelamin = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        jPanel8 = new javax.swing.JPanel();
        tNamaLengkap = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        jPanel9 = new javax.swing.JPanel();
        jPanel15 = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();
        cKelas = new javax.swing.JComboBox<>();
        jPanel16 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        tNamaWali = new javax.swing.JTextField();
        jPanel10 = new javax.swing.JPanel();
        tAlamat = new javax.swing.JTextField();
        jLabel12 = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();

        setMinimumSize(new java.awt.Dimension(512, 540));
        setPreferredSize(new java.awt.Dimension(512, 540));
        setResizable(false);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent evt) {
                closeDialog(evt);
            }
        });

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 24, 24, 24));
        jPanel4.setPreferredSize(new java.awt.Dimension(448, 71));
        jPanel4.setLayout(new java.awt.BorderLayout());

        jPanel2.setOpaque(false);
        jPanel2.setLayout(new java.awt.GridLayout(1, 0, 8, 8));

        btnBatal.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 12)); // NOI18N
        btnBatal.setForeground(new java.awt.Color(15, 61, 46));
        btnBatal.setText("Batal");
        btnBatal.setPreferredSize(new java.awt.Dimension(70, 39));
        btnBatal.addActionListener(this::btnBatalActionPerformed);
        jPanel2.add(btnBatal);

        btnSimpan.setBackground(new java.awt.Color(20, 77, 50));
        btnSimpan.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 12)); // NOI18N
        btnSimpan.setForeground(new java.awt.Color(255, 255, 255));
        btnSimpan.setText("Simpan");
        btnSimpan.setPreferredSize(new java.awt.Dimension(85, 39));
        btnSimpan.addActionListener(this::btnSimpanActionPerformed);
        jPanel2.add(btnSimpan);

        jPanel4.add(jPanel2, java.awt.BorderLayout.LINE_END);

        getContentPane().add(jPanel4, java.awt.BorderLayout.PAGE_END);

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 16, 24));
        jPanel3.setFocusable(false);
        jPanel3.setPreferredSize(new java.awt.Dimension(448, 113));
        jPanel3.setLayout(new java.awt.BorderLayout());

        jLabel2.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(225, 113, 0));
        jLabel2.setText("* NIP dan Nama wajib diisi.");
        jLabel2.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 0, 0, 0));
        jLabel2.setPreferredSize(new java.awt.Dimension(37, 40));
        jPanel3.add(jLabel2, java.awt.BorderLayout.PAGE_END);

        jPanel1.setOpaque(false);
        jPanel1.setLayout(new java.awt.GridLayout(4, 0, 16, 16));

        jPanel7.setOpaque(false);
        jPanel7.setLayout(new java.awt.GridLayout(1, 2, 16, 16));

        jPanel11.setOpaque(false);
        jPanel11.setLayout(new java.awt.BorderLayout());

        tNis.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tNis.setText("cth. 202557201044");
        tNis.setMargin(new java.awt.Insets(2, 16, 2, 16));
        tNis.addActionListener(this::tNisActionPerformed);
        jPanel11.add(tNis, java.awt.BorderLayout.CENTER);

        jLabel5.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(102, 112, 107));
        jLabel5.setText("NIS*");
        jLabel5.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 8, 0));
        jLabel5.setPreferredSize(new java.awt.Dimension(39, 32));
        jPanel11.add(jLabel5, java.awt.BorderLayout.PAGE_START);

        jPanel7.add(jPanel11);

        jPanel12.setOpaque(false);
        jPanel12.setLayout(new java.awt.BorderLayout());

        cJenisKelamin.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        cJenisKelamin.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Laki-laki", "Perempuan", " " }));
        jPanel12.add(cJenisKelamin, java.awt.BorderLayout.CENTER);

        jLabel3.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(102, 112, 107));
        jLabel3.setText("Jenis Kelamin");
        jLabel3.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 8, 0));
        jLabel3.setPreferredSize(new java.awt.Dimension(64, 32));
        jPanel12.add(jLabel3, java.awt.BorderLayout.PAGE_START);

        jPanel7.add(jPanel12);

        jPanel1.add(jPanel7);

        jPanel8.setOpaque(false);
        jPanel8.setLayout(new java.awt.BorderLayout());

        tNamaLengkap.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tNamaLengkap.setText("Nama siswa");
        tNamaLengkap.setMargin(new java.awt.Insets(2, 16, 2, 16));
        jPanel8.add(tNamaLengkap, java.awt.BorderLayout.CENTER);

        jLabel6.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(102, 112, 107));
        jLabel6.setText("Nama Lengkap*");
        jLabel6.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 8, 0));
        jLabel6.setPreferredSize(new java.awt.Dimension(39, 32));
        jPanel8.add(jLabel6, java.awt.BorderLayout.PAGE_START);

        jPanel1.add(jPanel8);

        jPanel9.setOpaque(false);
        jPanel9.setLayout(new java.awt.GridLayout(1, 2, 16, 16));

        jPanel15.setOpaque(false);
        jPanel15.setLayout(new java.awt.BorderLayout());

        jLabel10.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(102, 112, 107));
        jLabel10.setText("Kelas");
        jLabel10.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 8, 0));
        jLabel10.setPreferredSize(new java.awt.Dimension(39, 32));
        jPanel15.add(jLabel10, java.awt.BorderLayout.PAGE_START);

        cKelas.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "7A" }));
        jPanel15.add(cKelas, java.awt.BorderLayout.CENTER);

        jPanel9.add(jPanel15);

        jPanel16.setOpaque(false);
        jPanel16.setLayout(new java.awt.BorderLayout());

        jLabel4.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(102, 112, 107));
        jLabel4.setText("Nama Wali ");
        jLabel4.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 8, 0));
        jLabel4.setPreferredSize(new java.awt.Dimension(64, 32));
        jPanel16.add(jLabel4, java.awt.BorderLayout.PAGE_START);

        tNamaWali.setText("jTextField1");
        tNamaWali.setMargin(new java.awt.Insets(2, 16, 2, 16));
        jPanel16.add(tNamaWali, java.awt.BorderLayout.CENTER);

        jPanel9.add(jPanel16);

        jPanel1.add(jPanel9);

        jPanel10.setOpaque(false);
        jPanel10.setLayout(new java.awt.BorderLayout());

        tAlamat.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tAlamat.setText("Alamat Siswa");
        tAlamat.setMargin(new java.awt.Insets(2, 16, 2, 16));
        jPanel10.add(tAlamat, java.awt.BorderLayout.CENTER);

        jLabel12.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(102, 112, 107));
        jLabel12.setText("Alamat");
        jLabel12.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 8, 0));
        jLabel12.setPreferredSize(new java.awt.Dimension(39, 32));
        jPanel10.add(jLabel12, java.awt.BorderLayout.PAGE_START);

        jPanel1.add(jPanel10);

        jPanel3.add(jPanel1, java.awt.BorderLayout.CENTER);

        getContentPane().add(jPanel3, java.awt.BorderLayout.CENTER);

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));
        jPanel6.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 4, 24));
        jPanel6.setPreferredSize(new java.awt.Dimension(448, 60));
        jPanel6.setLayout(new java.awt.BorderLayout());

        jLabel1.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 20)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(13, 59, 38));
        jLabel1.setText("Tambah Data siswa");
        jPanel6.add(jLabel1, java.awt.BorderLayout.LINE_START);

        getContentPane().add(jPanel6, java.awt.BorderLayout.PAGE_START);

        pack();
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
        doClose(RET_OK);
    }//GEN-LAST:event_btnSimpanActionPerformed

    private void tNisActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tNisActionPerformed
        // TODO add your handling code here:
        btnSimpan.doClick();
    }//GEN-LAST:event_tNisActionPerformed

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
                ModalFormSiswa dialog = new ModalFormSiswa(new javax.swing.JFrame(), true);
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
    private javax.swing.JComboBox<String> cJenisKelamin;
    private javax.swing.JComboBox<String> cKelas;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel15;
    private javax.swing.JPanel jPanel16;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JTextField tAlamat;
    private javax.swing.JTextField tNamaLengkap;
    private javax.swing.JTextField tNamaWali;
    private javax.swing.JTextField tNis;
    // End of variables declaration//GEN-END:variables

    private int returnStatus = RET_CANCEL;
}
