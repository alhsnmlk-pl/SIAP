/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package views.util;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.formdev.flatlaf.ui.FlatLineBorder; // border panel dengan sudut membulat
import java.awt.Color; // warna komponen
import java.awt.Insets; // jarak dalam komponen
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.JButton; // tombol aksi
import javax.swing.AbstractButton;
import javax.swing.JComboBox; // daftar pilihan
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel; // panel tampilan
import javax.swing.JTextField; // kolom teks
import javax.swing.JToggleButton; // tombol pilihan aktif atau nonaktif


/**
 *
 * @author Al
 */
public final class UiStyles {

    // cegah pembuatan objek karena semua helper dipakai langsung dari class
    private UiStyles() {
    }

    // Pasang ikon SVG pada label/tombol, dengan ikon alternatif untuk status terpilih.
    public static void setSvgIcon(JComponent component, String iconPath) {
        setSvgIcon(component, iconPath, null);
    }

    public static void setSvgIcon(JComponent component, String iconPath, String selectedIconPath) {
        
        FlatSVGIcon icon = new FlatSVGIcon("iconsvg/" + iconPath);
        
        if (component instanceof JLabel label) {
            label.setIcon(icon);
        } else if (component instanceof AbstractButton button) {
            button.setIcon(icon);
            button.setDisabledIcon(icon);
            if (selectedIconPath != null) {
                FlatSVGIcon selectedIcon = new FlatSVGIcon("iconsvg/" + selectedIconPath);
                button.setSelectedIcon(selectedIcon);
                button.setDisabledSelectedIcon(selectedIcon);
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
    public static void setSearchField(JTextField kolomPencarian, String teksPetunjuk) {
        kolomPencarian.putClientProperty("JTextField.placeholderText", teksPetunjuk);
        kolomPencarian.putClientProperty("FlatLaf.style", "background:#FFFFFF00;"
                + " foreground:#66706B; placeholderForeground:#66706B;"
                + " caretColor:#66706B;");
        kolomPencarian.setBorder(javax.swing.BorderFactory.createEmptyBorder());

        // mengambil panel yang membungkus kolom pencarian
        if (kolomPencarian.getParent() instanceof JPanel panelPencarian) {
            // menyimpan jarak dalam panel sebelum border diubah
            Insets jarakDalamPanel = panelPencarian.getInsets();

            // menjalankan perubahan border saat fokus berpindah
            kolomPencarian.addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent peristiwaFokus) {
                    // memberi border hijau saat kolom pencarian dipilih
                    ubahWarnaBorderPanelPencarian(
                            panelPencarian, jarakDalamPanel, true);
                }

                @Override
                public void focusLost(FocusEvent peristiwaFokus) {
                    // menghilangkan border hijau saat kolom pencarian tidak dipilih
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
    public static void setComboBoxStyle(JComboBox<?> cbox) {
        cbox.putClientProperty("JComponent.minimumHeight", 40);
        cbox.setFocusable(true);
        cbox.putClientProperty("FlatLaf.style",
                "arc:999; padding:0,16,0,0; borderWidth:1;"
                + "background:#FFFFFF; foreground:#16201B;"
                + "borderColor:#ECEDEB; focusedBorderColor:#337253;"
                + "focusWidth:0; innerFocusWidth:1;"
                + "buttonStyle:none; arrowType:chevron;"
                + "buttonArrowColor:#16201B; popupBackground:#FFFFFF;");
    }
}
