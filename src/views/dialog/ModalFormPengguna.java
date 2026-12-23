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

/**
 *
 * @author Al
 */
public class ModalFormPengguna extends javax.swing.JDialog {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(ModalFormPengguna.class.getName());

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
    public ModalFormPengguna(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        views.util.AppFonts.install();
        initComponents();
        views.util.AppFonts.apply(this);
        
        UiStyles.setSvgIcon(tglStatus, "checkBoxNonaktif.svg", "checkBoxAktif.svg");
        
        
        
        UiStyles.setComboBoxStyle(cRole);
        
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
        
        // Set default values
        resetForm();
        UiStyles.sesuaikanDialogInput(this);
    }
    
    private void resetForm() {
        tNamaPengguna.setText("");
        tUsername.setText("");
        tKataSandi.setText("");
        cRole.setSelectedIndex(0);
        tglStatus.setSelected(true);
    }
    


    /**
     * @return the return status of this dialog - one of RET_OK or RET_CANCEL
     */
    public int getReturnStatus() {
        return returnStatus;
    }

    public String getNamaLengkap() {
        return tNamaPengguna.getText().trim();
    }

    public void setNamaLengkap(String value) {
        if (value == null) {
            tNamaPengguna.setText("");
        } else {
            tNamaPengguna.setText(value);
        }
    }

    public String getUsername() {
        return tUsername.getText().trim();
    }

    public void setUsername(String value) {
        if (value == null) {
            tUsername.setText("");
        } else {
            tUsername.setText(value);
        }
    }

    public String getPassword() {
        return new String(tKataSandi.getPassword()).trim();
    }

    public String getRole() {
        Object roleTerpilih = cRole.getSelectedItem();
        if (roleTerpilih == null) {
            return "Operator";
        } else if ("Kepala Madrasah".equalsIgnoreCase(roleTerpilih.toString())) {
            return "Kepala Madrasah";
        } else {
            return "Operator";
        }
    }

    public String getStatus() {
        if (tglStatus.isSelected()) {
            return "Aktif";
        } else {
            return "Tidak Aktif";
        }
    }

    public void setStatus(String value) {
        if ("Aktif".equalsIgnoreCase(value) || "active".equalsIgnoreCase(value) || "1".equals(value)) {
            tglStatus.setSelected(true);
        } else {
            tglStatus.setSelected(false);
        }
    }

    public void setRole(String value) {
        if ("Kepala Madrasah".equalsIgnoreCase(value)) {
            cRole.setSelectedItem("Kepala Madrasah");
        } else {
            cRole.setSelectedItem("Operator");
        }
    }

    public void setModeEdit(boolean modeEdit) {
        if (modeEdit) {
            jLabel1.setText("Edit Pengguna");
            jLabel6.setText("Kata sandi baru (opsional)");
            jLabel7.setText("Kosongkan kata sandi jika tidak ingin mengubahnya");
            jLabel7.setVisible(false);
            jPanel1.setPreferredSize(new java.awt.Dimension(100, 24));
            if (jPanel9.getParent() == jPanel5) {
                jPanel5.remove(jPanel9);
            }
            jPanel5.setLayout(new java.awt.GridLayout(2, 1, 4, 4));
            jPanel5.setMinimumSize(new java.awt.Dimension(310, 164));
            jPanel5.setPreferredSize(new java.awt.Dimension(310, 164));
            jPanel3.setMinimumSize(new java.awt.Dimension(448, 228));
            jPanel3.setPreferredSize(new java.awt.Dimension(448, 228));
            setSize(getWidth(), 370);
            setLocationRelativeTo(getOwner());
        } else {
            jLabel1.setText("Tambah Pengguna");
            jLabel6.setText("Kata sandi awal");
            jLabel7.setText("Nama, username, dan kata sandi wajib diisi");
            jLabel7.setVisible(true);
            jPanel1.setPreferredSize(new java.awt.Dimension(100, 55));
            if (jPanel9.getParent() != jPanel5) {
                jPanel5.add(jPanel9);
            }
            jPanel5.setLayout(new java.awt.GridLayout(3, 2, 4, 4));
            jPanel5.setMinimumSize(new java.awt.Dimension(310, 248));
            jPanel5.setPreferredSize(new java.awt.Dimension(310, 248));
            jPanel3.setMinimumSize(new java.awt.Dimension(448, 360));
            jPanel3.setPreferredSize(new java.awt.Dimension(448, 360));
            setSize(getWidth(), 502);
            setLocationRelativeTo(getOwner());
        }
        jPanel1.revalidate();
        jPanel5.revalidate();
        jPanel3.revalidate();
        revalidate();
        repaint();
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
        jPanel1 = new javax.swing.JPanel();
        jPanel12 = new javax.swing.JPanel();
        tglStatus = new javax.swing.JToggleButton();
        jLabel2 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        jPanel7 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        tNamaPengguna = new javax.swing.JTextField();
        jPanel8 = new javax.swing.JPanel();
        jPanel10 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        tUsername = new javax.swing.JTextField();
        jPanel11 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        cRole = new javax.swing.JComboBox<>();
        jPanel9 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        tKataSandi = new javax.swing.JPasswordField();
        jPanel6 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();

        setBackground(new java.awt.Color(255, 255, 255));
        setMinimumSize(new java.awt.Dimension(512, 492));
        setPreferredSize(new java.awt.Dimension(512, 492));
        setResizable(false);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent evt) {
                closeDialog(evt);
            }
        });

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 24, 24, 24));
        jPanel4.setMinimumSize(new java.awt.Dimension(448, 71));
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
        jPanel3.setMinimumSize(new java.awt.Dimension(448, 360));
        jPanel3.setPreferredSize(new java.awt.Dimension(448, 360));
        jPanel3.setLayout(new java.awt.BorderLayout(8, 8));

        jPanel1.setOpaque(false);
        jPanel1.setPreferredSize(new java.awt.Dimension(100, 55));
        jPanel1.setLayout(new java.awt.BorderLayout());

        jPanel12.setOpaque(false);
        jPanel12.setPreferredSize(new java.awt.Dimension(88, 24));
        jPanel12.setLayout(new java.awt.BorderLayout(8, 8));

        tglStatus.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/Checkbox.png"))); // NOI18N
        tglStatus.setBorder(null);
        tglStatus.setContentAreaFilled(false);
        tglStatus.setFocusPainted(false);
        tglStatus.setRequestFocusEnabled(false);
        tglStatus.setRolloverEnabled(false);
        tglStatus.addActionListener(this::tglStatusActionPerformed);
        jPanel12.add(tglStatus, java.awt.BorderLayout.LINE_START);

        jLabel2.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        jLabel2.setText("Akun aktif");
        jPanel12.add(jLabel2, java.awt.BorderLayout.CENTER);

        jPanel1.add(jPanel12, java.awt.BorderLayout.PAGE_START);

        jLabel7.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(255, 153, 0));
        jLabel7.setText("*Nama dan username wajib diisi");
        jLabel7.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM);
        jPanel1.add(jLabel7, java.awt.BorderLayout.CENTER);

        jPanel3.add(jPanel1, java.awt.BorderLayout.PAGE_END);

        jPanel5.setMinimumSize(new java.awt.Dimension(310, 248));
        jPanel5.setOpaque(false);
        jPanel5.setPreferredSize(new java.awt.Dimension(310, 248));
        jPanel5.setLayout(new java.awt.GridLayout(3, 2, 4, 4));

        jPanel7.setOpaque(false);
        jPanel7.setLayout(new java.awt.BorderLayout());

        jLabel3.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(102, 112, 107));
        jLabel3.setText("Nama lengkap");
        jLabel3.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 8, 0));
        jLabel3.setPreferredSize(new java.awt.Dimension(43, 32));
        jPanel7.add(jLabel3, java.awt.BorderLayout.PAGE_START);

        tNamaPengguna.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tNamaPengguna.setText("jTextField1");
        tNamaPengguna.setMargin(new java.awt.Insets(2, 16, 2, 16));
        jPanel7.add(tNamaPengguna, java.awt.BorderLayout.CENTER);

        jPanel5.add(jPanel7);

        jPanel8.setOpaque(false);
        jPanel8.setLayout(new java.awt.GridLayout(1, 2, 16, 16));

        jPanel10.setOpaque(false);
        jPanel10.setLayout(new java.awt.BorderLayout());

        jLabel4.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(102, 112, 107));
        jLabel4.setText("Username");
        jLabel4.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 8, 0));
        jLabel4.setPreferredSize(new java.awt.Dimension(43, 32));
        jPanel10.add(jLabel4, java.awt.BorderLayout.PAGE_START);

        tUsername.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tUsername.setText("jTextField1");
        tUsername.setMargin(new java.awt.Insets(2, 16, 2, 16));
        jPanel10.add(tUsername, java.awt.BorderLayout.CENTER);

        jPanel8.add(jPanel10);

        jPanel11.setOpaque(false);
        jPanel11.setLayout(new java.awt.BorderLayout());

        jLabel5.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(102, 112, 107));
        jLabel5.setText("Role");
        jLabel5.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 8, 0));
        jLabel5.setPreferredSize(new java.awt.Dimension(43, 32));
        jPanel11.add(jLabel5, java.awt.BorderLayout.PAGE_START);

        cRole.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        cRole.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Operator", "Kepala Madrasah" }));
        jPanel11.add(cRole, java.awt.BorderLayout.CENTER);

        jPanel8.add(jPanel11);

        jPanel5.add(jPanel8);

        jPanel9.setOpaque(false);
        jPanel9.setLayout(new java.awt.BorderLayout());

        jLabel6.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(102, 112, 107));
        jLabel6.setText("Kata sandi awal");
        jLabel6.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 8, 0));
        jLabel6.setPreferredSize(new java.awt.Dimension(43, 32));
        jPanel9.add(jLabel6, java.awt.BorderLayout.PAGE_START);

        tKataSandi.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tKataSandi.setText("jPasswordField1");
        tKataSandi.setMargin(new java.awt.Insets(2, 16, 2, 16));
        jPanel9.add(tKataSandi, java.awt.BorderLayout.CENTER);

        jPanel5.add(jPanel9);

        jPanel3.add(jPanel5, java.awt.BorderLayout.CENTER);

        getContentPane().add(jPanel3, java.awt.BorderLayout.CENTER);

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));
        jPanel6.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 4, 24));
        jPanel6.setMinimumSize(new java.awt.Dimension(448, 60));
        jPanel6.setPreferredSize(new java.awt.Dimension(448, 60));
        jPanel6.setLayout(new java.awt.BorderLayout());

        jLabel1.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 20)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(13, 59, 38));
        jLabel1.setText("Tambah Pengguna");
        jPanel6.add(jLabel1, java.awt.BorderLayout.LINE_START);

        getContentPane().add(jPanel6, java.awt.BorderLayout.PAGE_START);

        setSize(new java.awt.Dimension(530, 502));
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

    private void tglStatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tglStatusActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_tglStatusActionPerformed
    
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
                ModalFormPengguna dialog = new ModalFormPengguna(new javax.swing.JFrame(), true);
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
    private javax.swing.JComboBox<String> cRole;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JPasswordField tKataSandi;
    private javax.swing.JTextField tNamaPengguna;
    private javax.swing.JTextField tUsername;
    private javax.swing.JToggleButton tglStatus;
    // End of variables declaration//GEN-END:variables

    private int returnStatus = RET_CANCEL;
}
