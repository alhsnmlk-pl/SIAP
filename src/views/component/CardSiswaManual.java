/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package views.component;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import views.util.UiStyles;

/**
 *
 * @author Al
 */
public class CardSiswaManual extends javax.swing.JPanel {

    // variable untuk status card dipilih atau tidak
    private boolean terpilih = false;
    
    // warna untuk background card
    private Color warnaNormal = Color.WHITE;
    private Color warnaTerpilih = Color.decode("#EEF7F1");
    private Color warnaHover = Color.decode("#F6F7F5");
    
    // data siswa
    private String idSiswa = "";
    private String nis = "";
    private String namaSiswa = "";
    private String kelas = "";
    private String jenisKelamin = "";
    private String alamat = "";
    private String namaWali = "";

    public CardSiswaManual() {
        initComponents();
        UiStyles.setSvgIcon(lblCeklis, "IconCheck.svg");
        aturInteraksiCard();
        aturStyle();
        UiStyles.aturCursorInteraktif(this);
    }
    
    // atur agar card bisa diklik dan hover
    private void aturInteraksiCard() {
        // ubah cursor jadi tangan
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // tambah listener untuk mouse
        addMouseListener(new MouseAdapter() {
            
            @Override
            public void mouseEntered(MouseEvent e) {
                // kalau mouse masuk ke card
                if (terpilih == false) {
                    setBackground(warnaHover);
                }
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                // kalau mouse keluar dari card
                if (terpilih == false) {
                    setBackground(warnaNormal);
                }
            }
        });
        teruskanKlik(this);
    }

    // teruskan klik dari isi kartu ke kartu siswa
    private void teruskanKlik(java.awt.Container wadah) {
        for (java.awt.Component anak : wadah.getComponents()) {
            anak.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    CardSiswaManual.this.dispatchEvent(javax.swing.SwingUtilities.convertMouseEvent(
                            anak, e, CardSiswaManual.this));
                }
            });
            if (anak instanceof java.awt.Container) {
                teruskanKlik((java.awt.Container) anak);
            }
        }
    }

    // atur style awal card
    private void aturStyle() {
        // bikin avatar jadi bulat
        UiStyles.setRoundedPanel(jPanel2, 0, 0, 0, 0, 999, "#1B5E3D", 1f);
        // sembunyiin icon ceklis dulu
        lblCeklis.setIcon(null);
    }
    
    // set card jadi terpilih atau tidak
    public void setTerpilih(boolean terpilih) {
        this.terpilih = terpilih;
        if (terpilih) {
            setBackground(warnaTerpilih);
            UiStyles.setSvgIcon(lblCeklis, "IconCheck.svg");
        } else {
            setBackground(warnaNormal);
            lblCeklis.setIcon(null);
        }
        repaint();
    }

    // cek apakah card sedang terpilih
    public boolean isTerpilih() {
        return terpilih;
    }
    
    // isi data siswa ke card
    public void isiDataSiswa(String idSiswa, String nis, String namaSiswa, String kelas, String jenisKelamin, String alamat, String namaWali) {
        this.idSiswa = idSiswa;
        this.nis = nis;
        this.namaSiswa = namaSiswa;
        this.kelas = kelas;
        this.jenisKelamin = jenisKelamin;
        this.alamat = alamat;
        this.namaWali = namaWali;
        
        // update tampilan card
        perbaruiTampilan();
    }
    
    // update tampilan label dengan data siswa
    private void perbaruiTampilan() {
        // set nama siswa
        lblNama.setText(namaSiswa);
        // set nis dan kelas
        lblNis.setText("NIS " + nis + " · Kelas " + kelas);
        
        // bikin inisial dari nama
        String inisial = buatInisial(namaSiswa);
        lblHurufdepan.setText(inisial);
    }
    
    // bikin inisial dari nama siswa
    private String buatInisial(String nama) {
        // kalau nama kosong
        if (nama == null || nama.trim().isEmpty()) {
            return "?";
        }
        
        // ambil huruf pertama aja
        return nama.trim().substring(0, 1).toUpperCase();
    }
    
    // ambil id siswa
    public String getIdSiswa() {
        return idSiswa;
    }
    
    // ambil nis
    public String getNis() {
        return nis;
    }
    
    // ambil nama siswa
    public String getNamaSiswa() {
        return namaSiswa;
    }
    
    // ambil kelas
    public String getKelas() {
        return kelas;
    }
    
    // ambil jenis kelamin
    public String getJenisKelamin() {
        return jenisKelamin;
    }
    
    // ambil alamat
    public String getAlamat() {
        return alamat;
    }
    
    // ambil nama wali
    public String getNamaWali() {
        return namaWali;
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        lblHurufdepan = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        lblNama = new javax.swing.JLabel();
        lblNis = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        lblCeklis = new javax.swing.JLabel();

        setBackground(new java.awt.Color(255, 255, 255));
        setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 2, 0, new java.awt.Color(236, 237, 235)), javax.swing.BorderFactory.createEmptyBorder(8, 16, 8, 16)));
        setMaximumSize(new java.awt.Dimension(32767, 58));
        setMinimumSize(new java.awt.Dimension(0, 0));
        setPreferredSize(new java.awt.Dimension(417, 57));
        setLayout(new java.awt.BorderLayout(16, 16));

        jPanel1.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 4, 0));
        jPanel1.setOpaque(false);
        jPanel1.setPreferredSize(new java.awt.Dimension(32, 42));
        jPanel1.setLayout(new java.awt.CardLayout());

        jPanel2.setBackground(new java.awt.Color(27, 94, 61));
        jPanel2.setLayout(new java.awt.CardLayout());

        lblHurufdepan.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 12)); // NOI18N
        lblHurufdepan.setForeground(new java.awt.Color(255, 255, 255));
        lblHurufdepan.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblHurufdepan.setText("A");
        jPanel2.add(lblHurufdepan, "card2");

        jPanel1.add(jPanel2, "card2");

        add(jPanel1, java.awt.BorderLayout.LINE_START);

        jPanel3.setOpaque(false);
        jPanel3.setLayout(new java.awt.BorderLayout());

        lblNama.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        lblNama.setText("Achmad Risyad");
        lblNama.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        lblNama.setPreferredSize(new java.awt.Dimension(37, 24));
        jPanel3.add(lblNama, java.awt.BorderLayout.PAGE_START);

        lblNis.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 12)); // NOI18N
        lblNis.setForeground(new java.awt.Color(102, 112, 107));
        lblNis.setText("NIS 202557201002 · Kelas 7A");
        lblNis.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM);
        jPanel3.add(lblNis, java.awt.BorderLayout.PAGE_END);

        add(jPanel3, java.awt.BorderLayout.CENTER);

        jPanel4.setOpaque(false);
        jPanel4.setPreferredSize(new java.awt.Dimension(16, 42));
        jPanel4.setLayout(new java.awt.CardLayout());

        lblCeklis.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/IconCheck.png"))); // NOI18N
        jPanel4.add(lblCeklis, "card2");

        add(jPanel4, java.awt.BorderLayout.LINE_END);
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JLabel lblCeklis;
    private javax.swing.JLabel lblHurufdepan;
    private javax.swing.JLabel lblNama;
    private javax.swing.JLabel lblNis;
    // End of variables declaration//GEN-END:variables
}
