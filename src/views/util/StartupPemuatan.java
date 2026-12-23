/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package views.util;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Window;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingUtilities;
import views.MainFrame;

/**
 *
 * @author Al
 */
public class StartupPemuatan {

    public static void buka(Window pemilik, Consumer<MainFrame> selesai) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> buka(pemilik, selesai));
            return;
        }

        AppFonts.install();
        JDialog dialog = new JDialog(pemilik);
        dialog.setUndecorated(true);
        dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        JPanel isi = new JPanel(new BorderLayout(0, 14));
        isi.setBackground(Color.WHITE);
        isi.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.decode("#ECEDEB")),
                BorderFactory.createEmptyBorder(24, 28, 24, 28)));

        JLabel judul = new JLabel("Membuka aplikasi");
        judul.setForeground(Color.decode("#16201B"));
        judul.setFont(new Font("Plus Jakarta Sans SemiBold", Font.PLAIN, 15));
        JLabel keterangan = new JLabel("Mohon tunggu sebentar");
        keterangan.setForeground(Color.decode("#66706B"));
        keterangan.setFont(new Font("Plus Jakarta Sans", Font.PLAIN, 12));
        JPanel teks = new JPanel(new BorderLayout(0, 6));
        teks.setOpaque(false);
        teks.add(judul, BorderLayout.NORTH);
        teks.add(keterangan, BorderLayout.CENTER);

        JProgressBar progres = new JProgressBar();
        progres.setIndeterminate(true);
        progres.setBorderPainted(false);
        progres.setBackground(Color.decode("#E8F1EB"));
        progres.setForeground(Color.decode("#17603B"));
        progres.setPreferredSize(new Dimension(300, 6));

        isi.add(teks, BorderLayout.CENTER);
        isi.add(progres, BorderLayout.SOUTH);
        dialog.setContentPane(isi);
        dialog.pack();
        dialog.setLocationRelativeTo(pemilik);
        dialog.setVisible(true);

        javax.swing.Timer starter = new javax.swing.Timer(120, null);
        starter.addActionListener(event -> {
            try {
                MainFrame mainFrame = new MainFrame();
                mainFrame.siapkanSemuaPanel(() -> {
                    dialog.dispose();
                    if (selesai != null) {
                        selesai.accept(mainFrame);
                    }
                });
            } catch (RuntimeException error) {
                error.printStackTrace();
                dialog.dispose();
                if (pemilik != null) {
                    pemilik.setVisible(true);
                    if (pemilik instanceof views.LoginFrame) {
                        ((views.LoginFrame) pemilik).pulihkanTombolLogin();
                    }
                    views.dialog.info.ModalGagal.showGagal(pemilik, "Gagal",
                            "Aplikasi tidak dapat dibuka. Silakan coba lagi.");
                }
            }
        });
        starter.setRepeats(false);
        starter.start();
    }
}
