/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package views.util;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.formdev.flatlaf.ui.FlatLineBorder; // border panel dengan sudut membulat
import java.awt.Color; // warna komponen
import java.awt.Insets; // jarak dalam komponen
import java.awt.event.FocusEvent;
import javax.swing.JButton; // tombol aksi
import javax.swing.AbstractButton;
import javax.swing.JComboBox; // daftar pilihan
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel; // panel tampilan
import javax.swing.JTextField; // kolom teks
import javax.swing.JToggleButton; // tombol pilihan aktif atau nonaktif
import javax.swing.UIManager;


/**
 *
 * @author Al
 */
public final class UiStyles {

    public static void pasangDefaultInputStyle() {
        Color warnaTeks = Color.decode("#16201B");
        Color warnaCaret = Color.decode("#66706B");
        String[] tipeInput = {"TextField", "FormattedTextField", "PasswordField",
            "TextArea", "TextPane", "EditorPane"};

        UIManager.put("TextComponent.arc", 999);
        for (String tipe : tipeInput) {
            UIManager.put(tipe + ".background", Color.WHITE);
            UIManager.put(tipe + ".foreground", warnaTeks);
            UIManager.put(tipe + ".caretForeground", warnaCaret);
        }
        UIManager.put("Component.borderColor", Color.decode("#ECEDEB"));
        UIManager.put("Component.focusedBorderColor", Color.decode("#337253"));
        UIManager.put("Component.focusWidth", 0);
        UIManager.put("Component.innerFocusWidth", 1);
    }

    public static void aturUkuranPesan(javax.swing.JDialog dialog, JPanel panel, javax.swing.JTextArea teks) {
        teks.setRows(0);
        teks.setColumns(0);
        teks.setLineWrap(true);
        teks.setWrapStyleWord(true);
        teks.setEnabled(true);
        teks.setEditable(false);
        teks.setFocusable(true);
        teks.setSize(310, 10000);
        int tinggiTeks = teks.getPreferredSize().height;
        java.awt.Rectangle layar = dialog.getGraphicsConfiguration().getBounds();
        int tinggiMaks = (int) (layar.height * 0.8);
        int tinggi = Math.min(tinggiMaks, 259 + Math.max(0, tinggiTeks - 100));
        javax.swing.JScrollPane gulir = new javax.swing.JScrollPane(teks);
        gulir.setBorder(javax.swing.BorderFactory.createEmptyBorder());
        gulir.setViewportBorder(null);
        gulir.setOpaque(false);
        gulir.getViewport().setOpaque(false);
        gulir.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        gulir.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        panel.remove(teks);
        panel.add(gulir, java.awt.BorderLayout.CENTER);
        dialog.setSize(Math.min(448, layar.width), tinggi);
        teks.setCaretPosition(0);
        panel.revalidate();
    }

    public static void aturMarginInput(java.awt.Container container) {
        for (java.awt.Component komponen : container.getComponents()) {
            if (komponen instanceof com.toedter.calendar.JDateChooser) {
                aturDateChooser((com.toedter.calendar.JDateChooser) komponen);
            } else if (komponen instanceof JComboBox<?>) {
                setComboBoxStyle((JComboBox<?>) komponen);
            } else if (komponen instanceof javax.swing.JTextField && komponen.isFocusable()) {
                javax.swing.JTextField input = (javax.swing.JTextField) komponen;
                java.awt.Insets margin = input.getMargin();
                if (margin == null) {
                    margin = new java.awt.Insets(0, 0, 0, 0);
                }
                input.setMargin(new java.awt.Insets(margin.top, 16, margin.bottom, 16));
            } else if (komponen instanceof javax.swing.JTextArea) {
                javax.swing.JTextArea input = (javax.swing.JTextArea) komponen;
                if (input.isEditable()) {
                    java.awt.Insets margin = input.getMargin();
                    if (margin == null) {
                        margin = new java.awt.Insets(0, 0, 0, 0);
                    }
                    input.setMargin(new java.awt.Insets(margin.top, 16, margin.bottom, 16));
                }
            } else if (komponen instanceof java.awt.Container) {
                aturMarginInput((java.awt.Container) komponen);
            }
        }
    }

    private static void aturDateChooser(com.toedter.calendar.JDateChooser dateChooser) {
        Color warnaTeks = Color.decode("#16201B");
        Color warnaHijau = Color.decode("#337253");
        Color warnaBorder = Color.decode("#ECEDEB");
        Color warnaHover = Color.decode("#EEF7F1");
        java.awt.Font fontBawaan = dateChooser.getFont();
        if (fontBawaan == null) {
            fontBawaan = UIManager.getFont("Label.font");
        }
        final java.awt.Font font = fontBawaan;
        dateChooser.setBackground(Color.WHITE);
        dateChooser.setOpaque(false);
        pasangBorderDateChooser(dateChooser, false);

        if (dateChooser.getDateEditor().getUiComponent() instanceof javax.swing.JTextField) {
            javax.swing.JTextField editor = (javax.swing.JTextField) dateChooser.getDateEditor().getUiComponent();
            aturEditorTanggal(editor, font, warnaTeks, warnaHijau);
            if (!Boolean.TRUE.equals(dateChooser.getClientProperty("siap.dateChooserBorderListener"))) {
                dateChooser.putClientProperty("siap.dateChooserBorderListener", Boolean.TRUE);
                editor.addFocusListener(new java.awt.event.FocusAdapter() {
                    @Override
                    public void focusGained(java.awt.event.FocusEvent event) {
                        pasangBorderDateChooser(dateChooser, true);
                        aturEditorTanggal(editor, font, warnaTeks, warnaHijau);
                    }

                    @Override
                    public void focusLost(java.awt.event.FocusEvent event) {
                        pasangBorderDateChooser(dateChooser, false);
                        javax.swing.SwingUtilities.invokeLater(() ->
                                aturEditorTanggal(editor, font, warnaTeks, warnaHijau));
                    }
                });
                dateChooser.addPropertyChangeListener("date", event ->
                        aturEditorTanggal(editor, font, warnaTeks, warnaHijau));
                editor.addCaretListener(event -> javax.swing.SwingUtilities.invokeLater(() ->
                        editor.setForeground(warnaTeks)));
            }
        }

        javax.swing.JButton tombolKalender = dateChooser.getCalendarButton();
        tombolKalender.setText("");
        tombolKalender.setIcon(new IkonKalender(warnaHijau));
        tombolKalender.setFont(font);
        tombolKalender.setForeground(warnaHijau);
        tombolKalender.setBackground(Color.WHITE);
        tombolKalender.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 2, 0, 4));
        tombolKalender.setMargin(new Insets(0, 0, 0, 0));
        tombolKalender.setPreferredSize(new java.awt.Dimension(22, 32));
        tombolKalender.setMinimumSize(new java.awt.Dimension(22, 32));
        tombolKalender.setMaximumSize(new java.awt.Dimension(22, 32));
        tombolKalender.setFocusPainted(false);
        tombolKalender.setFocusable(false);
        tombolKalender.setContentAreaFilled(false);
        tombolKalender.setOpaque(false);
        tombolKalender.setRolloverEnabled(true);
        tombolKalender.putClientProperty("JButton.buttonType", "roundRect");

        aturKalenderPopup(dateChooser, warnaTeks, warnaHijau, warnaBorder, warnaHover, font);
    }

    private static void aturEditorTanggal(javax.swing.JTextField editor, java.awt.Font font,
            Color warnaTeks, Color warnaCaret) {
        editor.setFont(font);
        editor.setForeground(warnaTeks);
        editor.setCaretColor(warnaCaret);
        editor.setBackground(Color.WHITE);
        editor.setOpaque(false);
        editor.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 0));
        editor.setMargin(new Insets(0, 0, 0, 0));
        editor.setToolTipText(null);
    }

    private static void pasangBorderDateChooser(com.toedter.calendar.JDateChooser dateChooser, boolean fokus) {
        Color warna = Color.decode("#ECEDEB");
        float ketebalan = 1f;
        if (fokus) {
            warna = Color.decode("#337253");
            ketebalan = 2f;
        }
        javax.swing.border.Border garis = new FlatLineBorder(
                new Insets(0, 0, 0, 0), warna, ketebalan, 999);
        javax.swing.border.Border jarak = javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 8);
        dateChooser.setBorder(javax.swing.BorderFactory.createCompoundBorder(garis, jarak));
        dateChooser.repaint();
    }

    private static void aturKalenderPopup(com.toedter.calendar.JDateChooser dateChooser,
            Color warnaTeks, Color warnaHijau, Color warnaBorder, Color warnaHover, java.awt.Font font) {
        com.toedter.calendar.JCalendar kalender = dateChooser.getJCalendar();
        kalender.setBackground(Color.WHITE);
        kalender.setForeground(warnaTeks);
        kalender.setFont(font);
        kalender.setWeekOfYearVisible(false);
        kalender.setDecorationBackgroundVisible(false);
        kalender.setDecorationBordersVisible(false);
        kalender.setWeekdayForeground(warnaTeks);
        kalender.setSundayForeground(Color.decode("#66706B"));
        kalender.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
        kalender.setPreferredSize(new java.awt.Dimension(348, 262));
        kalender.setOpaque(true);
        if (kalender.getParent() instanceof javax.swing.JPopupMenu) {
            javax.swing.JPopupMenu popup = (javax.swing.JPopupMenu) kalender.getParent();
            popup.setBackground(Color.WHITE);
            popup.setBorder(new FlatLineBorder(new Insets(0, 0, 0, 0), warnaBorder, 1f, 16));
            popup.setOpaque(false);
        }

        com.toedter.calendar.JDayChooser pemilihHari = kalender.getDayChooser();
        pemilihHari.setBackground(Color.WHITE);
        pemilihHari.setDayBordersVisible(false);
        pemilihHari.setDecorationBackgroundVisible(false);
        pemilihHari.setDecorationBordersVisible(false);
        pemilihHari.setWeekOfYearVisible(false);
        aturTombolHari(pemilihHari, warnaTeks, warnaHijau, warnaHover, font);

        java.awt.Component komponenBulan = kalender.getMonthChooser().getComboBox();
        if (komponenBulan instanceof JComboBox<?>) {
            JComboBox<?> comboBulan = (JComboBox<?>) komponenBulan;
            comboBulan.putClientProperty("ComboBox.borderCornerRadius", 18);
            comboBulan.putClientProperty("ComboBox.roundedBorderWidth", 1f);
            comboBulan.putClientProperty("JComponent.minimumHeight", 36);
            comboBulan.setBackground(Color.WHITE);
            comboBulan.setForeground(warnaTeks);
            comboBulan.setBorder(javax.swing.BorderFactory.createEmptyBorder());
            comboBulan.setFocusable(true);
            comboBulan.setFont(font);
            comboBulan.setPreferredSize(new java.awt.Dimension(110, 36));
        }

        kalender.getMonthChooser().setFont(font);
        java.awt.Container panelBulanTahun = kalender.getMonthChooser().getParent();
        if (panelBulanTahun instanceof JPanel) {
            JPanel panelHeaderKalender = (JPanel) panelBulanTahun;
            panelHeaderKalender.setLayout(new java.awt.GridLayout(1, 2, 8, 0));
            panelHeaderKalender.setBackground(Color.WHITE);
            panelHeaderKalender.setOpaque(true);
        }
        com.toedter.calendar.JYearChooser pemilihTahun = kalender.getYearChooser();
        pemilihTahun.setFont(font);
        pemilihTahun.setPreferredSize(new java.awt.Dimension(90, 36));
        java.awt.Component spinnerTahun = pemilihTahun.getSpinner();
        spinnerTahun.setPreferredSize(new java.awt.Dimension(90, 36));
        aturKomponenKalender(kalender, font, warnaTeks);
        aturTombolHari(pemilihHari, warnaTeks, warnaHijau, warnaHover, font);

        if (!Boolean.TRUE.equals(kalender.getClientProperty("siap.calendarStyleListener"))) {
            kalender.putClientProperty("siap.calendarStyleListener", Boolean.TRUE);
            java.beans.PropertyChangeListener pendengar = event -> {
                String namaProperti = event.getPropertyName();
                if ("calendar".equals(namaProperti) || "day".equals(namaProperti)
                        || "month".equals(namaProperti) || "year".equals(namaProperti)) {
                    javax.swing.SwingUtilities.invokeLater(() -> {
                        aturKomponenKalender(kalender, font, warnaTeks);
                        aturTombolHari(pemilihHari, warnaTeks, warnaHijau, warnaHover, font);
                        if (panelBulanTahun instanceof JPanel) {
                            panelBulanTahun.revalidate();
                            panelBulanTahun.repaint();
                        }
                        kalender.revalidate();
                        kalender.repaint();
                    });
                }
            };
            kalender.addPropertyChangeListener(pendengar);
            pemilihHari.addPropertyChangeListener(pendengar);
        }
    }

    private static void aturTombolHari(com.toedter.calendar.JDayChooser pemilihHari,
            Color warnaTeks, Color warnaHijau, Color warnaHover, java.awt.Font font) {
        int hariTerpilih = pemilihHari.getDay();
        for (java.awt.Component komponen : pemilihHari.getDayPanel().getComponents()) {
            if (komponen instanceof JButton) {
                JButton tombol = (JButton) komponen;
                boolean terpilih = Integer.toString(hariTerpilih).equals(tombol.getText());
                tombol.setFont(font.deriveFont(java.awt.Font.PLAIN, 12f));
                tombol.setFocusPainted(false);
                tombol.setBorder(javax.swing.BorderFactory.createEmptyBorder());
                tombol.setMargin(new Insets(0, 0, 0, 0));
                tombol.setPreferredSize(new java.awt.Dimension(36, 30));
                tombol.setOpaque(true);
                tombol.setRolloverEnabled(true);
                tombol.putClientProperty("JButton.buttonType", "roundRect");
                tombol.putClientProperty("siap.calendarSelected", terpilih);
                tombol.putClientProperty("siap.calendarDefaultForeground", tombol.getForeground());
                tombol.setContentAreaFilled(true);
                aturHoverHari(tombol, warnaHover, warnaTeks, warnaHijau);
                if (terpilih) {
                    tombol.setBackground(warnaHijau);
                    tombol.setForeground(Color.WHITE);
                } else {
                    tombol.setBackground(Color.WHITE);
                }
            }
        }
    }

    private static void aturHoverHari(JButton tombol, Color warnaHover, Color warnaTeks, Color warnaHijau) {
        if (Boolean.TRUE.equals(tombol.getClientProperty("siap.calendarHoverListener"))) {
            return;
        }
        tombol.putClientProperty("siap.calendarHoverListener", Boolean.TRUE);
        tombol.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent event) {
                if (!Boolean.TRUE.equals(tombol.getClientProperty("siap.calendarSelected"))) {
                    tombol.setBackground(warnaHover);
                }
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent event) {
                if (Boolean.TRUE.equals(tombol.getClientProperty("siap.calendarSelected"))) {
                    tombol.setBackground(warnaHijau);
                    tombol.setForeground(Color.WHITE);
                } else {
                    tombol.setBackground(Color.WHITE);
                    Object warnaAsli = tombol.getClientProperty("siap.calendarDefaultForeground");
                    if (warnaAsli instanceof Color) {
                        tombol.setForeground((Color) warnaAsli);
                    } else {
                        tombol.setForeground(warnaTeks);
                    }
                }
            }
        });
    }

    private static void aturKomponenKalender(java.awt.Container container,
            java.awt.Font font, Color warnaTeks) {
        for (java.awt.Component komponen : container.getComponents()) {
            komponen.setFont(font);
            if (komponen instanceof JPanel) {
                JPanel panel = (JPanel) komponen;
                panel.setBackground(Color.WHITE);
                panel.setOpaque(true);
            } else if (komponen instanceof JButton) {
                JButton tombol = (JButton) komponen;
                tombol.setBackground(Color.WHITE);
                tombol.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 2, 0, 2));
                tombol.setMargin(new Insets(0, 0, 0, 0));
                tombol.setFocusPainted(false);
                tombol.setContentAreaFilled(true);
                tombol.setOpaque(true);
                tombol.putClientProperty("JButton.buttonType", "roundRect");
            } else if (komponen instanceof JLabel) {
                komponen.setForeground(Color.decode("#66706B"));
            } else if (komponen instanceof javax.swing.JSpinner) {
                javax.swing.JSpinner spinner = (javax.swing.JSpinner) komponen;
                spinner.setBackground(Color.WHITE);
                spinner.setOpaque(false);
                spinner.setBorder(javax.swing.BorderFactory.createEmptyBorder());
            } else if (komponen instanceof javax.swing.JTextField) {
                javax.swing.JTextField input = (javax.swing.JTextField) komponen;
                input.setForeground(warnaTeks);
                input.setCaretColor(Color.decode("#337253"));
                input.setBackground(Color.WHITE);
                input.setBorder(javax.swing.BorderFactory.createEmptyBorder(2, 6, 2, 6));
            }
            if (komponen instanceof java.awt.Container) {
                aturKomponenKalender((java.awt.Container) komponen, font, warnaTeks);
            }
        }
    }

    private static class IkonKalender implements javax.swing.Icon {
        private final Color warna;

        IkonKalender(Color warna) {
            this.warna = warna;
        }

        @Override
        public int getIconWidth() {
            return 16;
        }

        @Override
        public int getIconHeight() {
            return 16;
        }

        @Override
        public void paintIcon(java.awt.Component komponen, java.awt.Graphics grafik, int x, int y) {
            java.awt.Graphics2D g = (java.awt.Graphics2D) grafik.create();
            g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                    java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(warna);
            g.setStroke(new java.awt.BasicStroke(1.5f, java.awt.BasicStroke.CAP_ROUND,
                    java.awt.BasicStroke.JOIN_ROUND));
            g.drawRoundRect(x + 2, y + 3, 12, 11, 3, 3);
            g.drawLine(x + 2, y + 7, x + 14, y + 7);
            g.drawLine(x + 5, y + 1, x + 5, y + 5);
            g.drawLine(x + 11, y + 1, x + 11, y + 5);
            g.fillRoundRect(x + 4, y + 9, 2, 2, 1, 1);
            g.fillRoundRect(x + 8, y + 9, 2, 2, 1, 1);
            g.fillRoundRect(x + 4, y + 11, 2, 2, 1, 1);
            g.fillRoundRect(x + 8, y + 11, 2, 2, 1, 1);
            g.dispose();
        }
    }

    public static void sesuaikanDialogInput(javax.swing.JDialog dialog) {
        aturMarginInput(dialog.getContentPane());
        bersihkanUkuranPanel(dialog.getContentPane());
        dialog.setMinimumSize(null);
        dialog.setPreferredSize(null);
        dialog.pack();
        java.awt.Rectangle layar = dialog.getGraphicsConfiguration().getBounds();
        int lebar = Math.min(512, layar.width);
        dialog.setSize(lebar, dialog.getHeight() + 28);
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(dialog.getOwner());
    }

    private static void bersihkanUkuranPanel(java.awt.Container container) {
        for (java.awt.Component komponen : container.getComponents()) {
            if (komponen instanceof JPanel) {
                JPanel panel = (JPanel) komponen;
                panel.setPreferredSize(null);
                panel.setMinimumSize(null);
                bersihkanUkuranPanel(panel);
            }
        }
    }

    private UiStyles() {
    }

    // sesuaikan warna svg untuk latar komponen
    public static void setSvgIconBerwarna(JComponent komponen, String iconPath, Color warna) {
        setSvgIcon(komponen, iconPath);
        javax.swing.Icon icon = null;
        if (komponen instanceof JLabel) {
            icon = ((JLabel) komponen).getIcon();
        } else if (komponen instanceof AbstractButton) {
            icon = ((AbstractButton) komponen).getIcon();
        }
        if (icon instanceof FlatSVGIcon) {
            ((FlatSVGIcon) icon).setColorFilter(new FlatSVGIcon.ColorFilter(asli -> warna));
        }
    }

    // gunakan warna putih untuk ikon pada tombol utama
    public static void setSvgIconPutih(AbstractButton tombol, String iconPath) {
        FlatSVGIcon icon = new FlatSVGIcon("iconsvg/" + iconPath);
        icon.setColorFilter(new FlatSVGIcon.ColorFilter(warna -> Color.WHITE));
        tombol.setIcon(icon);
        tombol.setDisabledIcon(new FlatSVGIcon("iconsvg/" + iconPath));
    }

    public static void setSvgIcon(JComponent component, String iconPath) {
        setSvgIcon(component, iconPath, null);
    }
    
        // Pasang ikon SVG pada label/tombol, dengan ikon alternatif untuk status terpilih.
    public static void setSvgIcon(JComponent component, String iconPath, String selectedIconPath) {
        
        FlatSVGIcon icon = new FlatSVGIcon("iconsvg/" + iconPath);
        
        if (component instanceof JLabel label) {
            label.setIcon(icon);
        } else if (component instanceof AbstractButton button) {
            button.setIcon(icon);
            button.setDisabledIcon(icon);
            button.setDisabledSelectedIcon(icon);
            if (selectedIconPath != null) {
                FlatSVGIcon selectedIcon = new FlatSVGIcon("iconsvg/" + selectedIconPath);
                if (!(button instanceof javax.swing.JToggleButton)) {
                    button.setIcon(selectedIcon);
                    button.setDisabledIcon(icon);
                }
                button.setSelectedIcon(selectedIcon);
                button.setRolloverIcon(selectedIcon);
                button.setRolloverSelectedIcon(selectedIcon);
                button.setPressedIcon(selectedIcon);
                button.setDisabledSelectedIcon(icon);
                button.setRolloverEnabled(true);
            }
        }
    }

    // atur border panel dengan warna ketebalan dan radius yang dipilih
    public static void setRoundedPanel(JPanel panel, 
                                    int top, int left, int bottom, int right,
                                    int radius, 
                                    String borderColor, 
                                    float borderWidth) {
        panel.setBorder(new FlatLineBorder(
                        new Insets(top, left, bottom, right), 
                        Color.decode(borderColor), 
                        borderWidth, 
                        radius));
    }
    
    // gaya kolom pencarian di dalam panel
    // samakan warna dan jarak area teks dengan kolom input
    public static void setTextAreaStyle(javax.swing.JTextArea teks, javax.swing.JScrollPane gulir) {
        teks.setLineWrap(true);
        teks.setWrapStyleWord(true);
        teks.setBackground(Color.WHITE);
        teks.setForeground(Color.decode("#16201B"));
        teks.setCaretColor(Color.decode("#66706B"));
        teks.setOpaque(false);
        teks.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 16, 12, 16));
        gulir.setOpaque(false);
        gulir.getViewport().setOpaque(false);
        gulir.setViewportBorder(null);
        pasangBorderAreaTeks(gulir, false);
        teks.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                pasangBorderAreaTeks(gulir, true);
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                pasangBorderAreaTeks(gulir, false);
            }
        });
    }

    private static void pasangBorderAreaTeks(javax.swing.JScrollPane gulir, boolean fokus) {
        Color warna = Color.decode("#ECEDEB");
        if (fokus) {
            warna = Color.decode("#337253");
        }
        gulir.setBorder(new com.formdev.flatlaf.ui.FlatLineBorder(
                new java.awt.Insets(1, 1, 1, 1), warna, 2f, 24));
        gulir.repaint();
    }

    public static void setSearchField(JTextField kolomPencarian, String teksPetunjuk) {
        kolomPencarian.putClientProperty("JTextField.placeholderText", teksPetunjuk);
        kolomPencarian.putClientProperty("FlatLaf.style", "background:#FFFFFF00;"
                + " foreground:#66706B; placeholderForeground:#66706B;"
                + " caretColor:#66706B;");
        kolomPencarian.setBorder(javax.swing.BorderFactory.createEmptyBorder());

        // mengambil panel yang membungkus kolom pencarian
        if (kolomPencarian.getParent() instanceof JPanel) {
            final JPanel panelPencarian = (JPanel) kolomPencarian.getParent();
            // menyimpan jarak dalam panel sebelum border diubah
            final Insets jarakDalamPanel = panelPencarian.getInsets();

            // menjalankan perubahan border saat fokus berpindah
            kolomPencarian.addFocusListener(new java.awt.event.FocusListener() {
                @Override
                public void focusGained(java.awt.event.FocusEvent evt) {
                    ubahWarnaBorderPanelPencarian(
                            panelPencarian, jarakDalamPanel, true);
                }

                @Override
                public void focusLost(java.awt.event.FocusEvent evt) {
                    ubahWarnaBorderPanelPencarian(
                            panelPencarian, jarakDalamPanel, false);
                }
            });

            // mengatur warna border sesuai keadaan fokus saat ini
            ubahWarnaBorderPanelPencarian(
                    panelPencarian, jarakDalamPanel, kolomPencarian.hasFocus());
        }
    }

    // mengubah border panel pencarian saat kolom teks fokus atau tidak fokus
    private static void ubahWarnaBorderPanelPencarian(
            JPanel panelPencarian, Insets jarakDalamPanel, boolean kolomSedangFokus) {
        // menyiapkan warna border panel
        Color warnaBorder;

        // memilih warna hijau jika kolom pencarian sedang fokus
        if (kolomSedangFokus) {
            warnaBorder = Color.decode("#337253");
        } else {
            // membuat border transparan jika kolom pencarian tidak fokus
            warnaBorder = new Color(51, 114, 83, 0);
        }

        // memasang border dengan jarak, ketebalan, dan sudut membulat
        panelPencarian.setBorder(new FlatLineBorder(
                jarakDalamPanel,
                warnaBorder,
                1.5f,
                999));
    }

    
     // atur warna border hover dan pressed pada tombol biasa
    public static void setButton(JButton button,
            String background,
            String foreground,
            String hoverBackground,
            String pressedBackground,
            String borderColor,
            int borderWidth) {
        String borderStyle = borderWidth == 0
                ? "borderWidth:0;" : "borderWidth:" + borderWidth
                + "; borderColor:" + borderColor
                + "; hoverBorderColor:" + borderColor
                + "; pressedBorderColor:" + borderColor + ";";

        button.putClientProperty("FlatLaf.style", "arc:100;" + borderStyle 
                + "focusWidth:0; innerFocusWidth:0;"
                + "background:" + background 
                + "; foreground:" + foreground
                + "; hoverBackground:" + hoverBackground 
                + "; pressedBackground:" + pressedBackground + ";");
        button.setFocusPainted(false);
    }
    
    

    // gaya tombol utama untuk aksi simpan atau tambah dengan backround hijau
    public static void setPrimaryButton(JButton button) {
        setButton(button, "#144D32", "#FFFFFF", "#0D3C26", "#0A2F1D", null, 0);
    }


    // gaya tombol untuk aksi sekunder dengan backround putih dan outlibe hijau
    public static void setSecondaryButton(JButton button) {
        setButton(button, "#FFFFFF", "#0D3B26", "#EEEEEE",
                "#E6E6E6", "#144D32", 1);
    }
    
    // gaya tombol untuk aksi sekunder dengan backround putih dan outlibe hijau
    public static void setSecondaryButton3(JButton button) {
        setButton(button, "#FFFFFF", "#0D3B26", "#EEEEEE",
                "#E6E6E6", "#ECEDEB", 1);
    }

    // gaya tombol untuk aksi hapus, backround putih dengan outline merah
    public static void setDangerButton(JButton button) {
        setButton(button, "#FFFFFF", "#E7000B", "#EEEEEE",
                "#E6E6E6", "#E7000B", 1);
    }
    
    // atur warna tombol toggle saat normal hover ditekan dan dipilih
    public static void setToggleButton(JToggleButton button, 
            String background,
            String foreground,
            String hoverBackground, 
            String pressedBackground,
            String pressedForeground,
            String selectedBackground, 
            String selectedForeground) {
        button.putClientProperty("FlatLaf.style", "arc:100; borderWidth:0; focusWidth:0; innerFocusWidth:0;"
                + "background:" + background 
                + "; foreground:" + foreground
                + "; hoverBackground:" + hoverBackground 
                + "; pressedBackground:" + pressedBackground
                + "; pressedForeground:" + pressedForeground
                + "; selectedBackground:" + selectedBackground 
                + "; selectedForeground:" + selectedForeground);
        button.setFocusPainted(false);
    }

    // gaya toggle utton bg berwarna hijau
    public static void setChoiceToggle(JToggleButton button) {
        setToggleButton(button, "#F6F7F5", "#66706B", "#F6F7F5",
                "#144D32", "#FFFFFF", "#144D32", "#FFFFFF");
    }

    // gaya tombol dengan backround putih
    public static void setGreenTextToggle(JToggleButton button) {
        setToggleButton(button, "#F6F7F5", "#66706B", "#F6F7F5",
                "#FFFFFF", "#144D32", "#FFFFFF", "#144D32");
    }

   
    
    // Gaya combo box, dengan border berubah warna saat fokus.
    private static class ComboBoxUi extends com.formdev.flatlaf.ui.FlatComboBoxUI {

        @Override
        public void update(java.awt.Graphics grafik, JComponent komponen) {
            java.awt.Graphics2D g = (java.awt.Graphics2D) grafik.create();
            g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                    java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            java.awt.geom.RoundRectangle2D bentuk = new java.awt.geom.RoundRectangle2D.Float(
                    0.5f, 0.5f, Math.max(0, komponen.getWidth() - 1),
                    Math.max(0, komponen.getHeight() - 1),
                    komponen.getHeight(), komponen.getHeight());
            g.setColor(komponen.getBackground());
            g.fill(bentuk);
            g.clip(bentuk);
            super.paint(g, komponen);
            g.dispose();
        }

        @Override
        protected javax.swing.plaf.basic.ComboPopup createPopup() {
            return new FlatComboPopup(comboBox) {
                @Override
                protected void configurePopup() {
                    super.configurePopup();
                    setOpaque(false);
                    putClientProperty("ComboBox.borderCornerRadius", 18);
                    putClientProperty("ComboBox.roundedBorderWidth", 1f);
                    setBorder(new com.formdev.flatlaf.ui.FlatLineBorder(
                            new java.awt.Insets(1, 1, 1, 1), Color.decode("#337253"), 1f, 18));
                    list.setFixedCellHeight(com.formdev.flatlaf.util.UIScale.scale(36));
                    scroller.setBorder(null);
                    scroller.setOpaque(false);
                    scroller.getViewport().setOpaque(false);
                    list.setOpaque(false);
                }

                @Override
                protected void paintComponent(java.awt.Graphics grafik) {
                    java.awt.Graphics2D g = (java.awt.Graphics2D) grafik.create();
                    g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                            java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                    g.setColor(Color.decode("#FFFFFF"));
                    g.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                    g.dispose();
                }

                @Override
                protected void paintBorder(java.awt.Graphics grafik) {
                    java.awt.Graphics2D g = (java.awt.Graphics2D) grafik.create();
                    g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                            java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                    g.setColor(Color.decode("#337253"));
                    g.setStroke(new java.awt.BasicStroke(1f));
                    g.draw(new java.awt.geom.RoundRectangle2D.Double(
                            0.5, 0.5, Math.max(0, getWidth() - 1),
                            Math.max(0, getHeight() - 1), 18, 18));
                    g.dispose();
                }

                @Override
                protected void paintChildren(java.awt.Graphics grafik) {
                    java.awt.Graphics2D g = (java.awt.Graphics2D) grafik.create();
                    g.clip(new java.awt.geom.RoundRectangle2D.Double(
                            1, 1, Math.max(0, getWidth() - 2),
                            Math.max(0, getHeight() - 2), 18, 18));
                    super.paintChildren(g);
                    g.dispose();
                }
            };
        }


        @Override
        protected java.awt.LayoutManager createLayoutManager() {
            java.awt.LayoutManager dasar = super.createLayoutManager();
            return new java.awt.LayoutManager() {
                @Override
                public void addLayoutComponent(String nama, java.awt.Component komponen) {
                    dasar.addLayoutComponent(nama, komponen);
                }

                @Override
                public void removeLayoutComponent(java.awt.Component komponen) {
                    dasar.removeLayoutComponent(komponen);
                }

                @Override
                public java.awt.Dimension preferredLayoutSize(java.awt.Container induk) {
                    return dasar.preferredLayoutSize(induk);
                }

                @Override
                public java.awt.Dimension minimumLayoutSize(java.awt.Container induk) {
                    return dasar.minimumLayoutSize(induk);
                }

                @Override
                public void layoutContainer(java.awt.Container induk) {
                    dasar.layoutContainer(induk);
                    if (arrowButton instanceof com.formdev.flatlaf.ui.FlatArrowButton) {
                        com.formdev.flatlaf.ui.FlatArrowButton tombol =
                                (com.formdev.flatlaf.ui.FlatArrowButton) arrowButton;
                        int jarak = com.formdev.flatlaf.util.UIScale.scale(16);
                        int inset;
                        if (comboBox.getComponentOrientation().isLeftToRight()) {
                            inset = comboBox.getInsets().right;
                        } else {
                            inset = comboBox.getInsets().left;
                        }
                        int lebar = Math.max(tombol.getWidth(),
                                2 * (jarak + (tombol.getArrowWidth() + 1) / 2 - inset - 1));
                        java.awt.Rectangle batas = tombol.getBounds();
                        if (comboBox.getComponentOrientation().isLeftToRight()) {
                            batas.x -= lebar - batas.width;
                        }
                        batas.width = lebar;
                        tombol.setBounds(batas);
                        if (editor != null) {
                            editor.setBounds(rectangleForCurrentValue());
                        }
                    }
                }
            };
        }
    }

    private static class PilihanCombo<E> extends JPanel
            implements javax.swing.ListCellRenderer<E> {

        private final JComboBox<E> combo;
        private final javax.swing.ListCellRenderer<? super E> bawaan;
        private final JLabel nama = new JLabel();
        private final JLabel centang = new JLabel();
        private boolean aktif;
        private boolean sorot;
        private boolean garis;

        PilihanCombo(JComboBox<E> combo) {
            this.combo = combo;
            this.bawaan = combo.getRenderer();
            setOpaque(false);
            setLayout(new java.awt.BorderLayout(8, 0));
            setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 16));
            setPreferredSize(new java.awt.Dimension(1, 36));
            setMinimumSize(new java.awt.Dimension(0, 36));
            nama.setForeground(Color.decode("#16201B"));
            setSvgIcon(centang, "IconCheck.svg");
            add(nama, java.awt.BorderLayout.CENTER);
            add(centang, java.awt.BorderLayout.LINE_END);
        }

        @Override
        public java.awt.Component getListCellRendererComponent(javax.swing.JList<? extends E> list,
                E nilai, int indeks, boolean dipilih, boolean fokus) {
            if (indeks < 0 && bawaan != null) {
                return bawaan.getListCellRendererComponent(list, nilai, indeks, dipilih, fokus);
            }
            if (nilai == null) {
                nama.setText("");
            } else {
                nama.setText(nilai.toString());
            }
            nama.setFont(list.getFont());
            aktif = java.util.Objects.equals(nilai, combo.getSelectedItem());
            sorot = dipilih;
            garis = indeks < list.getModel().getSize() - 1;
            centang.setVisible(aktif);
            return this;
        }

        @Override
        protected void paintComponent(java.awt.Graphics grafik) {
            java.awt.Graphics2D g = (java.awt.Graphics2D) grafik.create();
            if (aktif) {
                g.setColor(Color.decode("#D5E9DD"));
            } else if (sorot) {
                g.setColor(Color.decode("#EEF7F1"));
            } else {
                g.setColor(Color.WHITE);
            }
            g.fillRect(0, 0, getWidth(), getHeight());
            if (garis && !aktif && !sorot) {
                g.setColor(Color.decode("#ECEDEB"));
                g.drawLine(16, getHeight() - 1, getWidth() - 16, getHeight() - 1);
            }
            g.dispose();
        }
    }

    private static <E> void aturPilihanCombo(JComboBox<E> combo) {
        if (!(combo.getRenderer() instanceof PilihanCombo<?>)) {
            combo.setRenderer(new PilihanCombo<>(combo));
        }
    }

    public static void setComboBoxStyle(JComboBox<?> cbox) {
        aturPilihanCombo(cbox);
        if (!(cbox.getUI() instanceof ComboBoxUi)) {
            cbox.setUI(new ComboBoxUi());
        }
        cbox.putClientProperty("ComboBox.borderCornerRadius", 100);
        cbox.putClientProperty("ComboBox.roundedBorderWidth", 1f);
        cbox.putClientProperty("JComponent.minimumHeight", 40);
        cbox.setFocusable(true);
        cbox.setOpaque(false);
        cbox.setBackground(Color.WHITE);
        cbox.setForeground(Color.decode("#16201B"));
        cbox.putClientProperty("FlatLaf.style",
                "buttonStyle:none; arrowType:chevron;"
                + "buttonArrowColor:#16201B; popupBackground:#FFFFFF;");
        pasangBorderComboBox(cbox, cbox.hasFocus());
        if (!Boolean.TRUE.equals(cbox.getClientProperty("siap.comboBorderListener"))) {
            cbox.putClientProperty("siap.comboBorderListener", Boolean.TRUE);
            cbox.addFocusListener(new java.awt.event.FocusAdapter() {
                @Override
                public void focusGained(java.awt.event.FocusEvent event) {
                    pasangBorderComboBox(cbox, true);
                }

                @Override
                public void focusLost(java.awt.event.FocusEvent event) {
                    pasangBorderComboBox(cbox, false);
                }
            });
        }
    }

    private static void pasangBorderComboBox(JComboBox<?> cbox, boolean fokus) {
        Color warna = Color.decode("#ECEDEB");
        float ketebalan = 1f;
        if (fokus) {
            warna = Color.decode("#337253");
            ketebalan = 1.5f;
        }
        javax.swing.border.Border garis = new FlatLineBorder(
                new Insets(0, 0, 0, 0), warna, ketebalan, 100);
        javax.swing.border.Border jarak = javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 16);
        cbox.setBorder(javax.swing.BorderFactory.createCompoundBorder(garis, jarak));
        cbox.repaint();
    }
}
