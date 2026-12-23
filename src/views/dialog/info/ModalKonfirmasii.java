/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/OkCancelDialog.java to edit this template
 */
package views.dialog.info;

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
public class ModalKonfirmasii extends javax.swing.JDialog {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(ModalKonfirmasii.class.getName());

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
    public ModalKonfirmasii(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        views.util.AppFonts.install();
        initComponents();
        views.util.AppFonts.apply(this);
        
        UiStyles.setSvgIcon(iconKonfirmasi, "iconCentang.svg");
        
        UiStyles.setSecondaryButton(btnBatal);
        UiStyles.setPrimaryButton(btnSimpan);
        getRootPane().setDefaultButton(btnSimpan);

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

        this.setSize(448, 259);

        this.setResizable(false);
    }
    
    public void setMessage(String title, String message, String optional) {
        lblKonfirmasi.setText(title);
        pesanKonfirmasi.setText(message);
        lblOptionalKonfirmasi.setText(optional);
        
        if (optional == null || optional.isEmpty()) {
            lblOptionalKonfirmasi.setVisible(false);
        } else {
            lblOptionalKonfirmasi.setVisible(true);
        }
    }

    public static boolean showConfirmation(
            java.awt.Component owner, String title, String message, String optional) {
        java.awt.Frame parent = getParentFrame(owner);
        ModalKonfirmasii dialog = new ModalKonfirmasii(parent, true);
        dialog.setMessage(title, message, optional);
        UiStyles.aturUkuranPesan(dialog, dialog.jPanel1, dialog.pesanKonfirmasi);
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
        return dialog.getReturnStatus() == RET_OK;
    }

    public static int showSelection(
            java.awt.Component owner, String title, String message, String[] choices) {
        if (choices == null || choices.length == 0) {
            return -1;
        }
        java.awt.Frame parent = getParentFrame(owner);
        ModalKonfirmasii dialog = new ModalKonfirmasii(parent, true);
        dialog.setMessage(title, message, "");
        UiStyles.aturUkuranPesan(dialog, dialog.jPanel1, dialog.pesanKonfirmasi);
        javax.swing.JComboBox<String> combo = new javax.swing.JComboBox<>(choices);
        UiStyles.setComboBoxStyle(combo);
        UiStyles.aturTinggiInputForm(combo);
        java.awt.Container viewport = dialog.pesanKonfirmasi.getParent();
        java.awt.Component gulir = viewport.getParent();
        dialog.jPanel1.remove(gulir);
        javax.swing.JPanel content = new javax.swing.JPanel(new java.awt.BorderLayout(0, 12));
        content.setOpaque(false);
        content.add(gulir, java.awt.BorderLayout.CENTER);
        content.add(combo, java.awt.BorderLayout.SOUTH);
        dialog.jPanel1.add(content, java.awt.BorderLayout.CENTER);
        dialog.btnSimpan.setText("Pilih");
        dialog.setSize(dialog.getWidth(), Math.min(dialog.getHeight() + 52,
                (int) (dialog.getGraphicsConfiguration().getBounds().height * 0.8)));
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
        if (dialog.getReturnStatus() == RET_OK) {
            return combo.getSelectedIndex();
        } else {
            return -1;
        }
    }

    private static java.awt.Frame getParentFrame(java.awt.Component owner) {
        java.awt.Window window = owner instanceof java.awt.Window
                ? (java.awt.Window) owner : javax.swing.SwingUtilities.getWindowAncestor(owner);
        while (window != null && !(window instanceof java.awt.Frame)) {
            window = window.getOwner();
        }
        return window instanceof java.awt.Frame ? (java.awt.Frame) window : null;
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
        iconKonfirmasi = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        lblOptionalKonfirmasi = new javax.swing.JLabel();
        pesanKonfirmasi = new javax.swing.JTextArea();
        jPanel4 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        btnBatal = new javax.swing.JButton();
        btnSimpan = new javax.swing.JButton();
        jPanel6 = new javax.swing.JPanel();
        lblKonfirmasi = new javax.swing.JLabel();

        setMinimumSize(new java.awt.Dimension(448, 259));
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
        jPanel5.setLayout(new java.awt.BorderLayout(16, 16));

        iconKonfirmasi.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/Container.png"))); // NOI18N
        iconKonfirmasi.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        jPanel5.add(iconKonfirmasi, java.awt.BorderLayout.LINE_START);

        jPanel1.setOpaque(false);
        jPanel1.setLayout(new java.awt.BorderLayout());

        lblOptionalKonfirmasi.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        lblOptionalKonfirmasi.setText("NIS:202557201002 • Kelas: 7A • Status: Hadir");
        jPanel1.add(lblOptionalKonfirmasi, java.awt.BorderLayout.PAGE_END);

        pesanKonfirmasi.setColumns(20);
        pesanKonfirmasi.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        pesanKonfirmasi.setLineWrap(true);
        pesanKonfirmasi.setRows(16);
        pesanKonfirmasi.setText("Yakin simpan absensi pulang untuk AHMAD RISYAD KHADAPI?");
        pesanKonfirmasi.setBorder(null);
        pesanKonfirmasi.setCaretColor(new java.awt.Color(255, 255, 255));
        pesanKonfirmasi.setCursor(new java.awt.Cursor(java.awt.Cursor.TEXT_CURSOR));
        pesanKonfirmasi.setDisabledTextColor(new java.awt.Color(0, 0, 0));
        pesanKonfirmasi.setEnabled(false);
        pesanKonfirmasi.setFocusable(false);
        pesanKonfirmasi.setOpaque(false);
        jPanel1.add(pesanKonfirmasi, java.awt.BorderLayout.CENTER);

        jPanel5.add(jPanel1, java.awt.BorderLayout.CENTER);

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
        jPanel6.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 0, 24));
        jPanel6.setPreferredSize(new java.awt.Dimension(448, 60));
        jPanel6.setLayout(new java.awt.BorderLayout());

        lblKonfirmasi.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 20)); // NOI18N
        lblKonfirmasi.setForeground(new java.awt.Color(13, 59, 38));
        lblKonfirmasi.setText("Konfimasi Absensi");
        jPanel6.add(lblKonfirmasi, java.awt.BorderLayout.LINE_START);

        getContentPane().add(jPanel6, java.awt.BorderLayout.PAGE_START);

        setSize(new java.awt.Dimension(430, 249));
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
                ModalKonfirmasii dialog = new ModalKonfirmasii(new javax.swing.JFrame(), true);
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
    private javax.swing.JLabel iconKonfirmasi;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JLabel lblKonfirmasi;
    private javax.swing.JLabel lblOptionalKonfirmasi;
    private javax.swing.JTextArea pesanKonfirmasi;
    // End of variables declaration//GEN-END:variables

    private int returnStatus = RET_CANCEL;
}
