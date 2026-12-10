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
import views.util.UiStyles;
import java.util.ArrayList;
import java.util.List;
import models.modelKelas;
/**
 *
 * @author Al
 */
public class ModalEditSiswa extends javax.swing.JDialog {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(ModalEditSiswa.class.getName());

    private final List<modelKelas> daftarKelas = new ArrayList<>();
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
    public ModalEditSiswa(java.awt.Frame parent, boolean modal) {
    super(parent, modal);
    initComponents();
        loadDaftarKelas();
        UiStyles.setComboBoxStyle(cJenisKelamin);
        UiStyles.setComboBoxStyle(cNamaWali);
        UiStyles.setComboBoxStyle(cKelas);
        cNamaWali.setEditable(true);
        UiStyles.setPrimaryButton(btnSimpan);
        UiStyles.setSecondaryButton(btnBatal);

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

        this.setSize(512, 500);

        this.setResizable(false);
    }

    private void loadDaftarKelas() {
        cKelas.removeAllItems();
        cKelas.addItem("-");
        daftarKelas.clear();

        List<modelKelas> dataKelas = new modelKelas().tampilSemua();
        for (modelKelas kelas : dataKelas) {
            daftarKelas.add(kelas);
            cKelas.addItem(kelas.getNamaKelas());
        }
    }

    public void setNis(String value) {
        if (value == null) {
            tNIS.setText("");
        } else {
            tNIS.setText(value);
        }
    }

    public String getNis() {
        return tNIS.getText().trim();
    }

    public void setNamaLengkap(String value) {
        if (value == null) {
            tNamaLengkap.setText("");
        } else {
            tNamaLengkap.setText(value);
        }
    }

    public String getNamaLengkap() {
        return tNamaLengkap.getText().trim();
    }

    public void setJenisKelamin(String value) {
        if ("L".equalsIgnoreCase(value)) {
            cJenisKelamin.setSelectedItem("Laki-laki");
        } else if ("P".equalsIgnoreCase(value)) {
            cJenisKelamin.setSelectedItem("Perempuan");
        }
    }

    public String getJenisKelamin() {
        Object item = cJenisKelamin.getSelectedItem();
        if (item == null) {
            return null;
        }
        if ("Laki-laki".equals(item.toString())) {
            return "L";
        } else if ("Perempuan".equals(item.toString())) {
            return "P";
        }
        return null;
    }

    public void setIdKelas(String idKelas) {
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

    public String getIdKelas() {
        int indexKelas = cKelas.getSelectedIndex();
        if (indexKelas <= 0) {
            return null;
        }
        return daftarKelas.get(indexKelas - 1).getIdKelas();
    }

    public void setNamaWali(String value) {
        cNamaWali.setSelectedItem(value == null ? "" : value);
    }

    public String getNamaWali() {
        Object item = cNamaWali.getSelectedItem();
        if (item == null) {
            return "";
        }
        return item.toString().trim();
    }

    public void setAlamat(String value) {
        if (value == null) {
            tAlamat.setText("");
        } else {
            tAlamat.setText(value);
        }
    }

    public String getAlamat() {
        return tAlamat.getText().trim();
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
        jPanel5 = new javax.swing.JPanel();
        jPanel7 = new javax.swing.JPanel();
        jPanel11 = new javax.swing.JPanel();
        tNIS = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        jPanel12 = new javax.swing.JPanel();
        cJenisKelamin = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        jPanel8 = new javax.swing.JPanel();
        tNamaLengkap = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        jPanel9 = new javax.swing.JPanel();
        jPanel15 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        cKelas = new javax.swing.JComboBox<>();
        jPanel16 = new javax.swing.JPanel();
        cNamaWali = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();
        jPanel10 = new javax.swing.JPanel();
        tAlamat = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        btnClose = new javax.swing.JLabel();

        setMinimumSize(new java.awt.Dimension(512, 500));
        setPreferredSize(new java.awt.Dimension(512, 500));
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

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));
        jPanel5.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 16, 24));
        jPanel5.setPreferredSize(new java.awt.Dimension(512, 367));
        jPanel5.setLayout(new java.awt.GridLayout(4, 0, 16, 16));

        jPanel7.setOpaque(false);
        jPanel7.setLayout(new java.awt.GridLayout(1, 2, 16, 16));

        jPanel11.setOpaque(false);
        jPanel11.setLayout(new java.awt.BorderLayout());

        tNIS.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tNIS.setText("202557201002");
        tNIS.addActionListener(this::tNISActionPerformed);
        jPanel11.add(tNIS, java.awt.BorderLayout.CENTER);

        jLabel5.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(102, 112, 107));
        jLabel5.setText("NIS *");
        jLabel5.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 8, 0));
        jLabel5.setPreferredSize(new java.awt.Dimension(39, 32));
        jPanel11.add(jLabel5, java.awt.BorderLayout.PAGE_START);

        jPanel7.add(jPanel11);

        jPanel12.setOpaque(false);
        jPanel12.setLayout(new java.awt.BorderLayout());

        cJenisKelamin.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        cJenisKelamin.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Laki-laki", "Perempuan", " ", " " }));
        jPanel12.add(cJenisKelamin, java.awt.BorderLayout.CENTER);

        jLabel3.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(102, 112, 107));
        jLabel3.setText("Jenis Kelamin");
        jLabel3.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 8, 0));
        jLabel3.setPreferredSize(new java.awt.Dimension(64, 32));
        jPanel12.add(jLabel3, java.awt.BorderLayout.PAGE_START);

        jPanel7.add(jPanel12);

        jPanel5.add(jPanel7);

        jPanel8.setOpaque(false);
        jPanel8.setLayout(new java.awt.BorderLayout());

        tNamaLengkap.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tNamaLengkap.setText("Acmad Risyad");
        tNamaLengkap.addActionListener(this::tNamaLengkapActionPerformed);
        jPanel8.add(tNamaLengkap, java.awt.BorderLayout.CENTER);

        jLabel6.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(102, 112, 107));
        jLabel6.setText("Nama Lengkap *");
        jLabel6.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 8, 0));
        jLabel6.setPreferredSize(new java.awt.Dimension(39, 32));
        jPanel8.add(jLabel6, java.awt.BorderLayout.PAGE_START);

        jPanel5.add(jPanel8);

        jPanel9.setOpaque(false);
        jPanel9.setLayout(new java.awt.GridLayout(1, 2, 16, 16));

        jPanel15.setOpaque(false);
        jPanel15.setLayout(new java.awt.BorderLayout());

        jLabel7.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(102, 112, 107));
        jLabel7.setText("Kelas");
        jLabel7.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 8, 0));
        jLabel7.setPreferredSize(new java.awt.Dimension(39, 32));
        jPanel15.add(jLabel7, java.awt.BorderLayout.PAGE_START);

        cKelas.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        cKelas.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Laki-laki", "Perempuan", " ", " " }));
        jPanel15.add(cKelas, java.awt.BorderLayout.CENTER);

        jPanel9.add(jPanel15);

        jPanel16.setOpaque(false);
        jPanel16.setLayout(new java.awt.BorderLayout());

        cNamaWali.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        cNamaWali.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Bpk-", " " }));
        cNamaWali.addActionListener(this::cNamaWaliActionPerformed);
        jPanel16.add(cNamaWali, java.awt.BorderLayout.CENTER);

        jLabel4.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(102, 112, 107));
        jLabel4.setText("Nama Wali");
        jLabel4.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 8, 0));
        jLabel4.setPreferredSize(new java.awt.Dimension(64, 32));
        jPanel16.add(jLabel4, java.awt.BorderLayout.PAGE_START);

        jPanel9.add(jPanel16);

        jPanel5.add(jPanel9);

        jPanel10.setOpaque(false);
        jPanel10.setLayout(new java.awt.BorderLayout());

        tAlamat.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tAlamat.setText("Nganjuk");
        jPanel10.add(tAlamat, java.awt.BorderLayout.CENTER);

        jLabel8.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(102, 112, 107));
        jLabel8.setText("Alamat");
        jLabel8.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 8, 0));
        jLabel8.setPreferredSize(new java.awt.Dimension(39, 32));
        jPanel10.add(jLabel8, java.awt.BorderLayout.PAGE_START);

        jPanel5.add(jPanel10);

        getContentPane().add(jPanel5, java.awt.BorderLayout.CENTER);

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));
        jPanel6.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 4, 24));
        jPanel6.setPreferredSize(new java.awt.Dimension(448, 60));
        jPanel6.setLayout(new java.awt.BorderLayout());

        jLabel1.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 20)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(13, 59, 38));
        jLabel1.setText("Edit Data Siswa");
        jPanel6.add(jLabel1, java.awt.BorderLayout.LINE_START);

        btnClose.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/Button - Tutup.png"))); // NOI18N
        btnClose.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnCloseMouseClicked(evt);
            }
        });
        jPanel6.add(btnClose, java.awt.BorderLayout.LINE_END);

        getContentPane().add(jPanel6, java.awt.BorderLayout.PAGE_START);

        setSize(new java.awt.Dimension(511, 499));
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

    private void btnCloseMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnCloseMouseClicked
        // TODO add your handling code here:
         doClose(RET_CANCEL);
    }//GEN-LAST:event_btnCloseMouseClicked

    private void cNamaWaliActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cNamaWaliActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cNamaWaliActionPerformed

    private void tNISActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tNISActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_tNISActionPerformed

    private void tNamaLengkapActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tNamaLengkapActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_tNamaLengkapActionPerformed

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
                ModalEditSiswa dialog = new ModalEditSiswa(
                        new javax.swing.JFrame(),
                        true);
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
    private javax.swing.JLabel btnClose;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JComboBox<String> cJenisKelamin;
    private javax.swing.JComboBox<String> cKelas;
    private javax.swing.JComboBox<String> cNamaWali;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel15;
    private javax.swing.JPanel jPanel16;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JTextField tAlamat;
    private javax.swing.JTextField tNIS;
    private javax.swing.JTextField tNamaLengkap;
    // End of variables declaration//GEN-END:variables

    private int returnStatus = RET_CANCEL;
}
