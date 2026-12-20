/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package views.absensi;

import views.util.UiStyles;
import views.util.StyleTabel;
import models.modelLaporanAbsensi;
import models.modelKelas;
import models.modelSiswa;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Al
 */
public class LaporanAbsensiPanel extends javax.swing.JPanel {

    private List<modelKelas> daftarKelas = new ArrayList<>();
    private List<modelSiswa> daftarSiswa = new ArrayList<>();
    private List<modelLaporanAbsensi> daftarLaporan = new ArrayList<>();
    private boolean memuatFilter;
    private String namaTahunAktif;

    /**
     * Creates new form LaporanAbsensi
     */
    public LaporanAbsensiPanel() {
        // siapin tampilan panel laporan absensi

        initComponents();
        UiStyles.setSvgIcon(btnCetakPDF, "IconPrint.svg");

        StyleTabel.lebar(
                tblLaporanAbsensi,
                100, 220, 150, 160
        );

        UiStyles.setRoundedPanel(
                jPanel2, 0, 0, 0, 0, 32, "#ECEDEB", 1f
        );

        UiStyles.setRoundedPanel(
                jPanel3, 0, 0, 0, 0, 32, "#ECEDEB", 1f
        );

        UiStyles.setComboBoxStyle(cSiswaKelasBulanSemester);
        UiStyles.setComboBoxStyle(cSesiAbsensi);

        UiStyles.setPrimaryButton(btnTampilPritinjau);
        UiStyles.setSecondaryButton(btnCetakPDF);

        btnCetakPDF.setEnabled(false);

        // hapus item kosong dari cSesiAbsensi
        cSesiAbsensi.removeAllItems();
        cSesiAbsensi.addItem("Berangkat & Pulang");
        cSesiAbsensi.addItem("Berangkat Saja");
        cSesiAbsensi.addItem("Pulang Saja");

        // ambil tahun aktif
        namaTahunAktif = new modelLaporanAbsensi().ambilNamaTahunAktif();
        if (namaTahunAktif == null) {
            namaTahunAktif = "2025/2026";
        }

        // set tanggal default hari ini
        tgglDariTanggal.setDate(new Date());
        tgglSampai.setDate(new Date());
        tgglDariTanggal.addPropertyChangeListener("date", e -> btnCetakPDF.setEnabled(false));
        tgglSampai.addPropertyChangeListener("date", e -> btnCetakPDF.setEnabled(false));

        // load combo
        muatDaftarKelas();
        muatDaftarSiswa();
        muatDaftarBulan();

        // set default jenis laporan
        cJenisLaporan1.setSelectedIndex(0);
        aturKomponen();
    }

    private void muatDaftarKelas() {
        memuatFilter = true;
        try {
            daftarKelas = new modelKelas().tampilSemua();
        } finally {
            memuatFilter = false;
        }
    }

    private void muatDaftarSiswa() {
        memuatFilter = true;
        try {
            daftarSiswa = new modelSiswa().tampilsemua();
        } finally {
            memuatFilter = false;
        }
    }

    private void muatDaftarBulan() {
        memuatFilter = true;
        try {
            cSiswaKelasBulanSemester.removeAllItems();
            String[] bulan = {"Januari", "Februari", "Maret", "April", "Mei", "Juni",
                "Juli", "Agustus", "September", "Oktober", "November", "Desember"};
            for (String b : bulan) {
                cSiswaKelasBulanSemester.addItem(b);
            }
            // set bulan saat ini
            cSiswaKelasBulanSemester.setSelectedIndex(Calendar.getInstance().get(Calendar.MONTH));
        } finally {
            memuatFilter = false;
        }
    }

    private void aturKomponen() {
        String jenis = cJenisLaporan1.getSelectedItem().toString();

        if ("Rekap Bulanan".equals(jenis)) {
            lblSiswaKelasBulan.setText("Bulan");
            muatDaftarBulan();
            cSiswaKelasBulanSemester.setEnabled(true);
            tgglDariTanggal.setEnabled(false);
            tgglSampai.setEnabled(false);

        } else if ("Rekap Harian".equals(jenis)) {
            cSiswaKelasBulanSemester.setEnabled(false);
            tgglDariTanggal.setEnabled(true);
            tgglSampai.setEnabled(false);

        } else if ("Per Kelas".equals(jenis)) {
            lblSiswaKelasBulan.setText("Kelas");
            memuatFilter = true;
            try {
                cSiswaKelasBulanSemester.removeAllItems();
                for (modelKelas k : daftarKelas) {
                    cSiswaKelasBulanSemester.addItem(k.getNamaKelas());
                }
            } finally {
                memuatFilter = false;
            }
            cSiswaKelasBulanSemester.setEnabled(true);
            tgglDariTanggal.setEnabled(true);
            tgglSampai.setEnabled(true);

        } else if ("Per Siswa".equals(jenis)) {
            lblSiswaKelasBulan.setText("Nama Siswa");
            memuatFilter = true;
            try {
                cSiswaKelasBulanSemester.removeAllItems();
                for (modelSiswa s : daftarSiswa) {
                    cSiswaKelasBulanSemester.addItem(s.getNamaLengkap());
                }
            } finally {
                memuatFilter = false;
            }
            cSiswaKelasBulanSemester.setEnabled(true);
            tgglDariTanggal.setEnabled(true);
            tgglSampai.setEnabled(true);
            
        } else if ("Per Semester".equals(jenis)) {
            lblSiswaKelasBulan.setText("Semester");
            memuatFilter = true;
            try {
                cSiswaKelasBulanSemester.removeAllItems();
                List<Object[]> daftarSemester = 
                    new modelLaporanAbsensi().getDaftarSemester();
                for (Object[] s : daftarSemester) {
                    String display = s[3] + " - " + s[2] + " (" + s[4] + " s/d " + s[5] + ")";
                    cSiswaKelasBulanSemester.addItem(display);
                }
            } finally {
                memuatFilter = false;
            }
            cSiswaKelasBulanSemester.setEnabled(true);
            tgglDariTanggal.setEnabled(false);
            tgglSampai.setEnabled(false);
        }

        btnCetakPDF.setEnabled(false);
    }

    private String formatPersentase(Object nilai) {
        if (nilai == null) {
            return "-";
        }
        return String.format("%.2f%%", ((Number) nilai).doubleValue());
    }

    private void loadTable() {
        String jenis = cJenisLaporan1.getSelectedItem().toString();
        String sesi = cSesiAbsensi.getSelectedItem().toString();
        modelLaporanAbsensi model = new modelLaporanAbsensi();

        if ("Rekap Harian".equals(jenis)) {
            if (tgglDariTanggal.getDate() == null) {
                views.dialog.info.ModalGagal.showGagal(this, "Validasi",
                        "Pilih tanggal terlebih dahulu");
                return;
            }

            Date tanggal = tgglDariTanggal.getDate();
            daftarLaporan = model.laporanRekapHarian(
                    new java.sql.Date(tanggal.getTime()), sesi);

            DefaultTableModel tabel = new DefaultTableModel();
            tabel.addColumn("NIS");
            tabel.addColumn("Nama");
            tabel.addColumn("Kelas");
            tabel.addColumn("Status");
            if (sesi.equals("Berangkat & Pulang") || sesi.equals("Berangkat Saja")) {
                tabel.addColumn("Berangkat");
            }
            if (sesi.equals("Berangkat & Pulang") || sesi.equals("Pulang Saja")) {
                tabel.addColumn("Pulang");
            }
            for (modelLaporanAbsensi lap : daftarLaporan) {
                List<Object> baris = new ArrayList<>();
                baris.add(lap.getNis());
                baris.add(lap.getNamaLengkap());
                baris.add(lap.getNamaKelas());
                baris.add(lap.getKeterangan());
                if (sesi.equals("Berangkat & Pulang") || sesi.equals("Berangkat Saja")) {
                    if (lap.getBerangkat() == null) {
                        baris.add("-");
                    } else {
                        baris.add(lap.getBerangkat().toString());
                    }
                }
                if (sesi.equals("Berangkat & Pulang") || sesi.equals("Pulang Saja")) {
                    if (lap.getPulang() == null) {
                        baris.add("-");
                    } else {
                        baris.add(lap.getPulang().toString());
                    }
                }
                tabel.addRow(baris.toArray());
            }

            tblLaporanAbsensi.setModel(tabel);
            StyleTabel.pasang(jPanel10, tblLaporanAbsensi, 100, 220, 150, 160);

            String tglStr = new SimpleDateFormat("dd MMMM yyyy").format(tanggal);
            jLabel7.setText("Laporan Kehadiran Siswa (" + sesi + ") · " + tglStr);

        } else if ("Rekap Bulanan".equals(jenis)) {
            int bulan = cSiswaKelasBulanSemester.getSelectedIndex() + 1;
            Integer tahun = model.ambilTahunBulanAktif(bulan);
            if (tahun == null) {
                btnCetakPDF.setEnabled(false);
                views.dialog.info.ModalWarning.showWarning(this, "Validasi",
                        "Bulan tidak dapat ditentukan dari tanggal semester tahun aktif");
                return;
            }

            daftarLaporan = model.laporanRekapBulanan(bulan, tahun, sesi);

            DefaultTableModel tabel = new DefaultTableModel();
            tabel.addColumn("NIS");
            tabel.addColumn("Nama");
            tabel.addColumn("Kelas");
            tabel.addColumn("Hadir");
            tabel.addColumn("Terlambat");
            tabel.addColumn("Sakit");
            tabel.addColumn("Izin");
            tabel.addColumn("Alpa");

            for (modelLaporanAbsensi lap : daftarLaporan) {
                Object[] baris = {lap.getNis(), lap.getNamaLengkap(), lap.getNamaKelas(),
                    lap.getHadir(), lap.getTerlambat(), lap.getSakit(),
                    lap.getIzin(), lap.getAlpa()};
                tabel.addRow(baris);
            }

            tblLaporanAbsensi.setModel(tabel);
            StyleTabel.pasang(jPanel10, tblLaporanAbsensi, 100, 220, 100, 80, 80, 80, 80, 80);

            String[] namaBulan = {"Januari", "Februari", "Maret", "April", "Mei", "Juni",
                "Juli", "Agustus", "September", "Oktober", "November", "Desember"};
            jLabel7.setText("Laporan Rekap Bulanan (" + sesi + ") · "
                    + namaBulan[bulan - 1] + " " + tahun);

        } else if ("Per Kelas".equals(jenis)) {
            if (cSiswaKelasBulanSemester.getSelectedIndex() < 0
                    || tgglDariTanggal.getDate() == null || tgglSampai.getDate() == null) {
                views.dialog.info.ModalGagal.showGagal(this, "Validasi",
                        "Pilih kelas dan rentang tanggal terlebih dahulu");
                return;
            }

            String idKelas = daftarKelas.get(cSiswaKelasBulanSemester.getSelectedIndex()).getIdKelas();
            Date dari = tgglDariTanggal.getDate();
            Date sampai = tgglSampai.getDate();

            daftarLaporan = model.laporanPerKelas(idKelas,
                    new java.sql.Date(dari.getTime()),
                    new java.sql.Date(sampai.getTime()), sesi);

            DefaultTableModel tabel = new DefaultTableModel();
            tabel.addColumn("NIS");
            tabel.addColumn("Nama");
            tabel.addColumn("Kelas");
            tabel.addColumn("Hadir");
            tabel.addColumn("Terlambat");
            tabel.addColumn("Sakit");
            tabel.addColumn("Izin");
            tabel.addColumn("Alpa");

            for (modelLaporanAbsensi lap : daftarLaporan) {
                Object[] baris = {lap.getNis(), lap.getNamaLengkap(), lap.getNamaKelas(),
                    lap.getHadir(), lap.getTerlambat(), lap.getSakit(),
                    lap.getIzin(), lap.getAlpa()};
                tabel.addRow(baris);
            }

            tblLaporanAbsensi.setModel(tabel);
            StyleTabel.pasang(jPanel10, tblLaporanAbsensi, 100, 220, 100, 80, 80, 80, 80, 80);

            String dariStr = new SimpleDateFormat("dd/MM/yyyy").format(dari);
            String sampaiStr = new SimpleDateFormat("dd/MM/yyyy").format(sampai);
            jLabel7.setText("Laporan Per Kelas (" + sesi + ") · "
                    + cSiswaKelasBulanSemester.getSelectedItem() + " · " + dariStr + " - " + sampaiStr);

        } else if ("Per Siswa".equals(jenis)) {
            if (cSiswaKelasBulanSemester.getSelectedIndex() < 0
                    || tgglDariTanggal.getDate() == null || tgglSampai.getDate() == null) {
                views.dialog.info.ModalGagal.showGagal(this, "Validasi",
                        "Pilih siswa dan rentang tanggal terlebih dahulu");
                return;
            }

            String idSiswa = daftarSiswa.get(cSiswaKelasBulanSemester.getSelectedIndex()).getIdSiswa();
            Date dari = tgglDariTanggal.getDate();
            Date sampai = tgglSampai.getDate();

            daftarLaporan = model.laporanPerSiswa(idSiswa,
                    new java.sql.Date(dari.getTime()),
                    new java.sql.Date(sampai.getTime()), sesi);

            DefaultTableModel tabel = new DefaultTableModel();
            tabel.addColumn("Tanggal");

            if (sesi.equals("Berangkat & Pulang")) {
                tabel.addColumn("Berangkat");
                tabel.addColumn("Pulang");
            } else if (sesi.equals("Berangkat Saja")) {
                tabel.addColumn("Berangkat");
            } else {
                tabel.addColumn("Pulang");
            }
            tabel.addColumn("Keterangan");

            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            for (modelLaporanAbsensi lap : daftarLaporan) {
                Object[] baris;
                if (sesi.equals("Berangkat & Pulang")) {
                    baris = new Object[]{sdf.format(lap.getTanggal()),
                        lap.getBerangkat() != null ? lap.getBerangkat().toString() : "-",
                        lap.getPulang() != null ? lap.getPulang().toString() : "-",
                        lap.getKeterangan()};
                } else if (sesi.equals("Berangkat Saja")) {
                    baris = new Object[]{sdf.format(lap.getTanggal()),
                        lap.getBerangkat() != null ? lap.getBerangkat().toString() : "-",
                        lap.getKeterangan()};
                } else {
                    baris = new Object[]{sdf.format(lap.getTanggal()),
                        lap.getPulang() != null ? lap.getPulang().toString() : "-",
                        lap.getKeterangan()};
                }
                tabel.addRow(baris);
            }

            tblLaporanAbsensi.setModel(tabel);
            StyleTabel.pasang(jPanel10, tblLaporanAbsensi, 120, 120, 120, 150);

            String dariStr = new SimpleDateFormat("dd/MM/yyyy").format(dari);
            String sampaiStr = new SimpleDateFormat("dd/MM/yyyy").format(sampai);
            jLabel7.setText("Laporan Per Siswa (" + sesi + ") · "
                    + cSiswaKelasBulanSemester.getSelectedItem() + " · " + dariStr + " - " + sampaiStr);
                    
        } else if ("Per Semester".equals(jenis)) {
            if (cSiswaKelasBulanSemester.getSelectedIndex() < 0) {
                views.dialog.info.ModalGagal.showGagal(this, "Validasi",
                        "Pilih semester terlebih dahulu");
                return;
            }

            List<Object[]> daftarSemester = model.getDaftarSemester();
            Object[] semesterTerpilih = 
                daftarSemester.get(cSiswaKelasBulanSemester.getSelectedIndex());
            
            String idSemester = (String) semesterTerpilih[0];
            String namaTahun = (String) semesterTerpilih[3];
            String namaSemester = (String) semesterTerpilih[2];
            
            List<Object[]> daftarAbsensiSemester = model.laporanPerSemester(idSemester);

            DefaultTableModel tabel = new DefaultTableModel();
            tabel.addColumn("NIS");
            tabel.addColumn("Nama");
            tabel.addColumn("Kelas");
            tabel.addColumn("Total Hari");
            tabel.addColumn("Hadir");
            tabel.addColumn("Terlambat");
            tabel.addColumn("Sakit");
            tabel.addColumn("Izin");
            tabel.addColumn("Alpa");
            tabel.addColumn("% Hadir");

            for (Object[] abs : daftarAbsensiSemester) {
                Object[] baris = {
                    abs[0],
                    abs[1],
                    abs[3],
                    abs[6],
                    abs[7],
                    abs[8],
                    abs[9],
                    abs[10],
                    abs[11],
                    formatPersentase(abs[12])
                };
                tabel.addRow(baris);
            }

            tblLaporanAbsensi.setModel(tabel);
            StyleTabel.pasang(jPanel10, tblLaporanAbsensi, 100, 200, 80, 80, 70, 70, 70, 70, 70, 80);

            jLabel7.setText("Laporan Absensi Per Semester · " + namaTahun 
                + " - " + namaSemester);
        }

        btnCetakPDF.setEnabled(daftarLaporan.size() > 0 || "Per Semester".equals(jenis));
        tblLaporanAbsensi.clearSelection();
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
        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        jPanel13 = new javax.swing.JPanel();
        jPanel18 = new javax.swing.JPanel();
        jPanel22 = new javax.swing.JPanel();
        cJenisLaporan1 = new javax.swing.JComboBox<>();
        jLabel9 = new javax.swing.JLabel();
        jPanel14 = new javax.swing.JPanel();
        cSiswaKelasBulanSemester = new javax.swing.JComboBox<>();
        lblSiswaKelasBulan = new javax.swing.JLabel();
        jPanel15 = new javax.swing.JPanel();
        cSesiAbsensi = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        jPanel16 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        tgglDariTanggal = new com.toedter.calendar.JDateChooser();
        jPanel21 = new javax.swing.JPanel();
        jLabel12 = new javax.swing.JLabel();
        tgglSampai = new com.toedter.calendar.JDateChooser();
        jPanel17 = new javax.swing.JPanel();
        btnTampilPritinjau = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        btnCetakPDF = new javax.swing.JButton();
        jPanel8 = new javax.swing.JPanel();
        jPanel9 = new javax.swing.JPanel();
        jPanel19 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jPanel10 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblLaporanAbsensi = new javax.swing.JTable();
        jPanel11 = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        lblKepalaSekolah = new javax.swing.JLabel();

        setLayout(new java.awt.BorderLayout());

        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 16, 0));
        pnlHeader.setMinimumSize(new java.awt.Dimension(958, 69));
        pnlHeader.setOpaque(false);
        pnlHeader.setPreferredSize(new java.awt.Dimension(1124, 69));

        lblHeader.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 20)); // NOI18N
        lblHeader.setForeground(new java.awt.Color(22, 32, 27));
        lblHeader.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHeader.setText("Laporan Absensi");
        lblHeader.setMaximumSize(new java.awt.Dimension(627, 25));
        lblHeader.setMinimumSize(new java.awt.Dimension(627, 25));
        lblHeader.setPreferredSize(new java.awt.Dimension(627, 25));

        lblHeader1.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        lblHeader1.setForeground(new java.awt.Color(102, 112, 107));
        lblHeader1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHeader1.setText("Susun dan cetak laporan kehadiran berangkat & pulang");
        lblHeader1.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 0, 0));
        lblHeader1.setMaximumSize(new java.awt.Dimension(627, 28));
        lblHeader1.setMinimumSize(new java.awt.Dimension(627, 28));
        lblHeader1.setPreferredSize(new java.awt.Dimension(627, 28));

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lblHeader1, javax.swing.GroupLayout.PREFERRED_SIZE, 378, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblHeader, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addContainerGap(580, Short.MAX_VALUE))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addComponent(lblHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(lblHeader1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        add(pnlHeader, java.awt.BorderLayout.PAGE_START);

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setOpaque(false);
        jPanel1.setLayout(new java.awt.BorderLayout(16, 16));

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setPreferredSize(new java.awt.Dimension(308, 512));
        jPanel2.setLayout(new java.awt.BorderLayout());

        jPanel4.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 0, 24));
        jPanel4.setOpaque(false);
        jPanel4.setPreferredSize(new java.awt.Dimension(305, 40));
        jPanel4.setLayout(new java.awt.CardLayout());

        jLabel1.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        jLabel1.setText("Parameter Laporan");
        jPanel4.add(jLabel1, "card2");

        jPanel2.add(jPanel4, java.awt.BorderLayout.PAGE_START);

        jPanel6.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 24, 24));
        jPanel6.setOpaque(false);
        jPanel6.setLayout(new java.awt.CardLayout());

        jPanel13.setOpaque(false);
        jPanel13.setLayout(new java.awt.BorderLayout());

        jPanel18.setOpaque(false);
        jPanel18.setPreferredSize(new java.awt.Dimension(160, 350));
        jPanel18.setLayout(new java.awt.GridLayout(4, 0, 16, 16));

        jPanel22.setOpaque(false);
        jPanel22.setLayout(new java.awt.BorderLayout(8, 8));

        cJenisLaporan1.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        cJenisLaporan1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Rekap Bulanan", "Rekap Harian", "Per Semester", "Per Kelas", "Per Siswa" }));
        cJenisLaporan1.addActionListener(this::cJenisLaporan1ActionPerformed);
        jPanel22.add(cJenisLaporan1, java.awt.BorderLayout.CENTER);

        jLabel9.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(102, 112, 107));
        jLabel9.setText("Jenis Laporan");
        jLabel9.setPreferredSize(new java.awt.Dimension(71, 24));
        jPanel22.add(jLabel9, java.awt.BorderLayout.PAGE_START);

        jPanel18.add(jPanel22);

        jPanel14.setOpaque(false);
        jPanel14.setLayout(new java.awt.BorderLayout(8, 8));

        cSiswaKelasBulanSemester.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        cSiswaKelasBulanSemester.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Pilih" }));
        cSiswaKelasBulanSemester.addActionListener(this::cSiswaKelasBulanSemesterActionPerformed);
        jPanel14.add(cSiswaKelasBulanSemester, java.awt.BorderLayout.CENTER);

        lblSiswaKelasBulan.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        lblSiswaKelasBulan.setForeground(new java.awt.Color(102, 112, 107));
        lblSiswaKelasBulan.setText("Nama Siswa");
        lblSiswaKelasBulan.setPreferredSize(new java.awt.Dimension(71, 24));
        jPanel14.add(lblSiswaKelasBulan, java.awt.BorderLayout.PAGE_START);

        jPanel18.add(jPanel14);

        jPanel15.setOpaque(false);
        jPanel15.setLayout(new java.awt.BorderLayout(8, 8));

        cSesiAbsensi.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        cSesiAbsensi.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Berangkat & Pulang", "Berangkat Saja", "pulang Saja", " " }));
        cSesiAbsensi.addActionListener(this::cSesiAbsensiActionPerformed);
        jPanel15.add(cSesiAbsensi, java.awt.BorderLayout.CENTER);

        jLabel3.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(102, 112, 107));
        jLabel3.setText("Sesi Absensi");
        jLabel3.setPreferredSize(new java.awt.Dimension(32, 24));
        jPanel15.add(jLabel3, java.awt.BorderLayout.PAGE_START);

        jPanel18.add(jPanel15);

        jPanel7.setOpaque(false);
        jPanel7.setLayout(new java.awt.GridLayout(1, 2, 16, 16));

        jPanel16.setOpaque(false);
        jPanel16.setLayout(new java.awt.BorderLayout(8, 8));

        jLabel4.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(102, 112, 107));
        jLabel4.setText("Dari Tanggal");
        jLabel4.setPreferredSize(new java.awt.Dimension(85, 24));
        jPanel16.add(jLabel4, java.awt.BorderLayout.PAGE_START);
        jPanel16.add(tgglDariTanggal, java.awt.BorderLayout.CENTER);

        jPanel7.add(jPanel16);

        jPanel21.setOpaque(false);
        jPanel21.setLayout(new java.awt.BorderLayout(8, 8));

        jLabel12.setFont(new java.awt.Font("Plus Jakarta Sans Medium", 0, 14)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(102, 112, 107));
        jLabel12.setText("Sampai");
        jLabel12.setPreferredSize(new java.awt.Dimension(85, 24));
        jPanel21.add(jLabel12, java.awt.BorderLayout.PAGE_START);
        jPanel21.add(tgglSampai, java.awt.BorderLayout.CENTER);

        jPanel7.add(jPanel21);

        jPanel18.add(jPanel7);

        jPanel13.add(jPanel18, java.awt.BorderLayout.PAGE_START);

        jPanel17.setOpaque(false);
        jPanel17.setLayout(new java.awt.BorderLayout());

        btnTampilPritinjau.setBackground(new java.awt.Color(20, 77, 50));
        btnTampilPritinjau.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        btnTampilPritinjau.setForeground(new java.awt.Color(255, 255, 255));
        btnTampilPritinjau.setText("Tampilkan Pritinjau");
        btnTampilPritinjau.setPreferredSize(new java.awt.Dimension(133, 40));
        btnTampilPritinjau.addActionListener(this::btnTampilPritinjauActionPerformed);
        jPanel17.add(btnTampilPritinjau, java.awt.BorderLayout.PAGE_END);

        jPanel13.add(jPanel17, java.awt.BorderLayout.CENTER);

        jPanel6.add(jPanel13, "card2");

        jPanel2.add(jPanel6, java.awt.BorderLayout.CENTER);

        jPanel1.add(jPanel2, java.awt.BorderLayout.LINE_START);

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setLayout(new java.awt.BorderLayout());

        jPanel5.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 24, 0, 24));
        jPanel5.setOpaque(false);
        jPanel5.setPreferredSize(new java.awt.Dimension(630, 55));
        jPanel5.setLayout(new java.awt.BorderLayout());

        jLabel5.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        jLabel5.setText("Pratinjau Laporan ");
        jPanel5.add(jLabel5, java.awt.BorderLayout.LINE_START);

        btnCetakPDF.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/IconPrint.png"))); // NOI18N
        btnCetakPDF.setText("Cetak PDF");
        btnCetakPDF.setPreferredSize(new java.awt.Dimension(130, 23));
        btnCetakPDF.addActionListener(this::btnCetakPDFActionPerformed);
        jPanel5.add(btnCetakPDF, java.awt.BorderLayout.LINE_END);

        jPanel3.add(jPanel5, java.awt.BorderLayout.PAGE_START);

        jPanel8.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24));
        jPanel8.setOpaque(false);
        jPanel8.setLayout(new java.awt.BorderLayout(16, 16));

        jPanel9.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0, 0, 0)), javax.swing.BorderFactory.createEmptyBorder(0, 0, 16, 0)));
        jPanel9.setOpaque(false);
        jPanel9.setPreferredSize(new java.awt.Dimension(607, 65));
        jPanel9.setLayout(new java.awt.CardLayout());

        jPanel19.setOpaque(false);
        jPanel19.setLayout(new java.awt.GridLayout(2, 0));

        jLabel6.setFont(new java.awt.Font("Plus Jakarta Sans", 1, 14)); // NOI18N
        jLabel6.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel6.setText("MTs DARUL ULUM KEPEL");
        jPanel19.add(jLabel6);

        jLabel7.setFont(new java.awt.Font("Plus Jakarta Sans", 0, 14)); // NOI18N
        jLabel7.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel7.setText("Laporan Kehadiran Siswa (Berangkat & Pulang) · September 2026");
        jPanel19.add(jLabel7);

        jPanel9.add(jPanel19, "card2");

        jPanel8.add(jPanel9, java.awt.BorderLayout.PAGE_START);

        jPanel10.setOpaque(false);
        jPanel10.setLayout(new java.awt.CardLayout());

        tblLaporanAbsensi.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(tblLaporanAbsensi);

        jPanel10.add(jScrollPane1, "card2");

        jPanel8.add(jPanel10, java.awt.BorderLayout.CENTER);

        jPanel11.setOpaque(false);
        jPanel11.setPreferredSize(new java.awt.Dimension(586, 88));

        jLabel8.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(102, 112, 107));
        jLabel8.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel8.setText("Kepala Madrasah");

        lblKepalaSekolah.setFont(new java.awt.Font("Plus Jakarta Sans SemiBold", 1, 14)); // NOI18N
        lblKepalaSekolah.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblKepalaSekolah.setText("Bu Zumar");

        javax.swing.GroupLayout jPanel11Layout = new javax.swing.GroupLayout(jPanel11);
        jPanel11.setLayout(jPanel11Layout);
        jPanel11Layout.setHorizontalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel11Layout.createSequentialGroup()
                .addContainerGap(433, Short.MAX_VALUE)
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblKepalaSekolah, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(48, 48, 48))
        );
        jPanel11Layout.setVerticalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel11Layout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(jLabel8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 41, Short.MAX_VALUE)
                .addComponent(lblKepalaSekolah))
        );

        jPanel8.add(jPanel11, java.awt.BorderLayout.PAGE_END);

        jPanel3.add(jPanel8, java.awt.BorderLayout.CENTER);

        jPanel1.add(jPanel3, java.awt.BorderLayout.CENTER);

        add(jPanel1, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void cSiswaKelasBulanSemesterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cSiswaKelasBulanSemesterActionPerformed
        if (!memuatFilter) {
            btnCetakPDF.setEnabled(false);
        }
    }//GEN-LAST:event_cSiswaKelasBulanSemesterActionPerformed

    private void cSesiAbsensiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cSesiAbsensiActionPerformed
        if (!memuatFilter) {
            btnCetakPDF.setEnabled(false);
        }
    }//GEN-LAST:event_cSesiAbsensiActionPerformed

    private void btnTampilPritinjauActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTampilPritinjauActionPerformed
        loadTable();
    }//GEN-LAST:event_btnTampilPritinjauActionPerformed

    private void btnCetakPDFActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCetakPDFActionPerformed
        String jenis = cJenisLaporan1.getSelectedItem().toString();
        String sesi = cSesiAbsensi.getSelectedItem().toString();

        // info header
        java.util.Map<String, String> infoLaporan = new java.util.LinkedHashMap<>();
        if ("Per Semester".equals(jenis)) {
            List<Object[]> semester = new modelLaporanAbsensi().getDaftarSemester();
            int index = cSiswaKelasBulanSemester.getSelectedIndex();
            if (index >= 0 && index < semester.size()) {
                infoLaporan.put("Tahun Pelajaran", String.valueOf(semester.get(index)[3]));
            }
        } else if ("Rekap Bulanan".equals(jenis)) {
            Integer tahun = new modelLaporanAbsensi().ambilTahunBulanAktif(
                    cSiswaKelasBulanSemester.getSelectedIndex() + 1);
            if (tahun != null) {
                infoLaporan.put("Tahun Kalender", tahun.toString());
            }
        }
        infoLaporan.put("Jenis Laporan", jenis);
        infoLaporan.put("Sesi Absensi", sesi);

        SimpleDateFormat formatPeriode = new SimpleDateFormat("dd/MM/yyyy");
        SimpleDateFormat formatFile = new SimpleDateFormat("yyyy-MM-dd");
        String detailFile = "";

        // info tambahan dan detail nama file sesuai jenis laporan
        if ("Rekap Bulanan".equals(jenis)) {
            String bulan = cSiswaKelasBulanSemester.getSelectedItem().toString();
            infoLaporan.put("Bulan", bulan);
            detailFile = bulan;

        } else if ("Rekap Harian".equals(jenis)) {
            Date tanggal = tgglDariTanggal.getDate();
            infoLaporan.put("Tanggal", new SimpleDateFormat("dd MMMM yyyy",
                    new java.util.Locale("id", "ID")).format(tanggal));
            detailFile = formatFile.format(tanggal);

        } else if ("Per Kelas".equals(jenis) || "Per Siswa".equals(jenis)) {
            String pilihan = cSiswaKelasBulanSemester.getSelectedItem().toString();
            Date dari = tgglDariTanggal.getDate();
            Date sampai = tgglSampai.getDate();

            if ("Per Kelas".equals(jenis)) {
                infoLaporan.put("Kelas", pilihan);
            } else {
                infoLaporan.put("Nama Siswa", pilihan);
            }
            infoLaporan.put("Periode", formatPeriode.format(dari)
                    + " - " + formatPeriode.format(sampai));
            detailFile = pilihan + "_" + formatFile.format(dari)
                    + "_sd_" + formatFile.format(sampai);
                    
        } else if ("Per Semester".equals(jenis)) {
            String semesterStr = cSiswaKelasBulanSemester.getSelectedItem().toString();
            infoLaporan.put("Semester", semesterStr);
            detailFile = semesterStr.replace("/", "-").replace(" ", "_");
        }

        // susun nama file, buang karakter yang tidak boleh dipakai
        String namaFile = "Laporan_Absensi_" + jenis + "_" + detailFile + "_" + sesi;
        namaFile = namaFile.replaceAll("[\\\\/:*?\"<>|]", "-").replace(" ", "_") + ".pdf";

        javax.swing.JFileChooser fileChooser = new javax.swing.JFileChooser();
        fileChooser.setDialogTitle("Simpan Laporan PDF");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PDF Files", "pdf"));
        fileChooser.setSelectedFile(new java.io.File(namaFile));

        if (fileChooser.showSaveDialog(this) == javax.swing.JFileChooser.APPROVE_OPTION) {
            String filePath = fileChooser.getSelectedFile().getAbsolutePath();
            if (!filePath.toLowerCase().endsWith(".pdf")) {
                filePath += ".pdf";
            }

            java.util.Map<String, String> footerInfo = new java.util.LinkedHashMap<>();
            footerInfo.put("Total Data", tblLaporanAbsensi.getRowCount() + " baris");

            boolean sukses = views.util.CetakPDF.exportToPDF(
                    tblLaporanAbsensi, filePath, "Laporan Absensi Siswa",
                    infoLaporan, footerInfo);

            if (sukses) {
                views.dialog.info.ModalInformasi.showMessage(this, "Berhasil",
                        "Laporan PDF berhasil disimpan ke:\n" + filePath);
            }
        }
    }//GEN-LAST:event_btnCetakPDFActionPerformed

    private void cJenisLaporan1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cJenisLaporan1ActionPerformed
        if (!memuatFilter) {
            aturKomponen();
        }
    }//GEN-LAST:event_cJenisLaporan1ActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCetakPDF;
    private javax.swing.JButton btnTampilPritinjau;
    private javax.swing.JComboBox<String> cJenisLaporan1;
    private javax.swing.JComboBox<String> cSesiAbsensi;
    private javax.swing.JComboBox<String> cSiswaKelasBulanSemester;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel12;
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
    private javax.swing.JPanel jPanel13;
    private javax.swing.JPanel jPanel14;
    private javax.swing.JPanel jPanel15;
    private javax.swing.JPanel jPanel16;
    private javax.swing.JPanel jPanel17;
    private javax.swing.JPanel jPanel18;
    private javax.swing.JPanel jPanel19;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel21;
    private javax.swing.JPanel jPanel22;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblHeader;
    private javax.swing.JLabel lblHeader1;
    private javax.swing.JLabel lblKepalaSekolah;
    private javax.swing.JLabel lblSiswaKelasBulan;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JTable tblLaporanAbsensi;
    private com.toedter.calendar.JDateChooser tgglDariTanggal;
    private com.toedter.calendar.JDateChooser tgglSampai;
    // End of variables declaration//GEN-END:variables
}
