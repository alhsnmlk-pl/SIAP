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
import java.util.ArrayList;
import java.util.List;
import models.modelGuru;
import views.util.UiStyles;

/**
 *
 * @author Al
 */
public class ModalFormKelas extends javax.swing.JDialog {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(ModalFormKelas.class.getName());
    private final List<modelGuru> daftarWaliKelas = new ArrayList<>();
    private String idWaliTertunda;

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
    public ModalFormKelas(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        views.util.AppFonts.install();
        initComponents();
        views.util.AppFonts.apply(this);
        loadWaliKelas();
        
        UiStyles.setComboBoxStyle(cTingkatan);
        UiStyles.setComboBoxStyle(cNamaWaliKelas);
        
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

        this.setSize(512, 334);

        this.setResizable(false);
        resetForm();
        UiStyles.sesuaikanDialogInput(this);
    }
    
    private void resetForm() {
        tcNamaKelas.setText("");
        tRuang.setText("");
        cTingkatan.setSelectedIndex(0);
        cNamaWaliKelas.setSelectedIndex(0);
    }

    private void loadWaliKelas() {
        cNamaWaliKelas.setEnabled(false);
        btnSimpan.setEnabled(false);
        new SwingWorker<List<modelGuru>, Void>() {
            @Override
            protected List<modelGuru> doInBackground() {
                return new modelGuru().tampilSemua();
            }

            @Override
            protected void done() {
                try {
                    daftarWaliKelas.clear();
                    daftarWaliKelas.addAll(get());
                    cNamaWaliKelas.removeAllItems();
                    cNamaWaliKelas.addItem("-");
                    for (modelGuru guru : daftarWaliKelas) {
                        cNamaWaliKelas.addItem(guru.getNamaGuru());
                    }
                    cNamaWaliKelas.setEnabled(true);
                    btnSimpan.setEnabled(true);
                    if (idWaliTertunda != null) {
                        setIdWaliGuru(idWaliTertunda);
                    }
                } catch (Exception ex) {
                    views.dialog.info.ModalGagal.showGagal(ModalFormKelas.this,
                            "Gagal", "Daftar guru gagal dimuat.");
                }
            }
        }.execute();
    }

    public String getNamaKelas() {
        return tcNamaKelas.getText().trim();
    }

    public void setNamaKelas(String value) {
        if (value == null) {
            tcNamaKelas.setText("");
        } else {
            tcNamaKelas.setText(value);
        }
    }

    public void setJudul(String judul) {
        jLabel1.setText(judul);
    }

    public String getTingkat() {
        return cTingkatan.getSelectedItem().toString();
    }

    public void setTingkat(String value) {
        cTingkatan.setSelectedItem(value);
    }

    public String getRuang() {
        return tRuang.getText().trim();
    }

    public void setRuang(String value) {
        if (value == null) {
            tRuang.setText("");
        } else {
            tRuang.setText(value);
        }
    }

    public void setIdWaliGuru(String value) {
        idWaliTertunda = value;
        cNamaWaliKelas.setSelectedIndex(0);
        if (value == null) {
            return;
        }
        for (int i = 0; i < daftarWaliKelas.size(); i++) {
            if (value.equals(daftarWaliKelas.get(i).getIdGuru())) {
                cNamaWaliKelas.setSelectedIndex(i + 1);
                return;
            }
        }
    }

    public String getIdWaliGuru() {
        if (cNamaWaliKelas.getSelectedIndex() <= 0) {
            return null;
        }
        int indexWali = cNamaWaliKelas.getSelectedIndex() - 1;
        return daftarWaliKelas.get(indexWali).getIdGuru();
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

        jPanel3 = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        jPanel7 = new javax.swing.JPanel();
        tcNamaKelas = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        jPanel8 = new javax.swing.JPanel();
        cTingkatan = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        jPanel9 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        tRuang = new javax.swing.JTextField();
        jPanel10 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        cNamaWaliKelas = new javax.swing.JComboBox<>();
        jPanel4 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        btnBatal = new javax.swing.JButton();
        btnSimpan = new javax.swing.JButton();
        jPanel6 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();

        setMinimumSize(new java.awt.Dimension(512, 324));
        setPreferredSize(new java.awt.Dimension(512, 324));
        setResizable(false);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent evt) {
                closeDialog(evt);
            }
        });

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 16, 24));
        jPanel3.setFocusable(false);
        jPanel3.setPreferredSize(new java.awt.Dimension(448, 113));
        jPanel3.setLayout(new java.awt.CardLayout());

        jPanel5.setOpaque(false);
        jPanel5.setLayout(new java.awt.GridLayout(2, 2, 16, 16));

        jPanel7.setOpaque(false);
        jPanel7.setLayout(new java.awt.BorderLayout());

        tcNamaKelas.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tcNamaKelas.setText("cth. Kelas 7C");
        jPanel7.add(tcNamaKelas, java.awt.BorderLayout.CENTER);

        jLabel5.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(102, 112, 107));
        jLabel5.setText("Nama Kelas");
        jLabel5.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 8, 0));
        jLabel5.setPreferredSize(new java.awt.Dimension(39, 32));
        jPanel7.add(jLabel5, java.awt.BorderLayout.PAGE_START);

        jPanel5.add(jPanel7);

        jPanel8.setOpaque(false);
        jPanel8.setLayout(new java.awt.BorderLayout());

        cTingkatan.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        cTingkatan.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "VII", "VIII", "IX" }));
        jPanel8.add(cTingkatan, java.awt.BorderLayout.CENTER);

        jLabel3.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(102, 112, 107));
        jLabel3.setText("Tingkatan ");
        jLabel3.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 8, 0));
        jLabel3.setPreferredSize(new java.awt.Dimension(64, 32));
        jPanel8.add(jLabel3, java.awt.BorderLayout.PAGE_START);

        jPanel5.add(jPanel8);

        jPanel9.setOpaque(false);
        jPanel9.setLayout(new java.awt.BorderLayout());

        jLabel2.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(102, 112, 107));
        jLabel2.setText("Ruang");
        jLabel2.setToolTipText("");
        jLabel2.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 8, 0));
        jLabel2.setPreferredSize(new java.awt.Dimension(65, 32));
        jPanel9.add(jLabel2, java.awt.BorderLayout.PAGE_START);

        tRuang.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        tRuang.setText("cth. Kelas 7C");
        jPanel9.add(tRuang, java.awt.BorderLayout.CENTER);

        jPanel5.add(jPanel9);

        jPanel10.setOpaque(false);
        jPanel10.setLayout(new java.awt.BorderLayout());

        jLabel4.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(102, 112, 107));
        jLabel4.setText("Wali Kelas");
        jLabel4.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 8, 0));
        jLabel4.setPreferredSize(new java.awt.Dimension(75, 32));
        jPanel10.add(jLabel4, java.awt.BorderLayout.PAGE_START);

        cNamaWaliKelas.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        cNamaWaliKelas.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "NAma guru" }));
        jPanel10.add(cNamaWaliKelas, java.awt.BorderLayout.CENTER);

        jPanel5.add(jPanel10);

        jPanel3.add(jPanel5, "card2");

        getContentPane().add(jPanel3, java.awt.BorderLayout.CENTER);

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

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));
        jPanel6.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 4, 24));
        jPanel6.setPreferredSize(new java.awt.Dimension(448, 60));
        jPanel6.setLayout(new java.awt.BorderLayout());

        jLabel1.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 20)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(13, 59, 38));
        jLabel1.setText("Tambah Data Kelas");
        jPanel6.add(jLabel1, java.awt.BorderLayout.LINE_START);

        getContentPane().add(jPanel6, java.awt.BorderLayout.PAGE_START);

        setSize(new java.awt.Dimension(530, 334));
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
                ModalFormKelas dialog = new ModalFormKelas(new javax.swing.JFrame(), true);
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
    private javax.swing.JComboBox<String> cNamaWaliKelas;
    private javax.swing.JComboBox<String> cTingkatan;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JTextField tRuang;
    private javax.swing.JTextField tcNamaKelas;
    // End of variables declaration//GEN-END:variables

    private int returnStatus = RET_CANCEL;
}
