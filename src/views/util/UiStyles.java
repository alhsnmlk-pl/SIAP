/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package views.util;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.formdev.flatlaf.ui.FlatComboBoxUI; // ui combobox flatlaf yang bisa disesuaikan
import com.formdev.flatlaf.ui.FlatLineBorder; // border panel dengan sudut membulat
import com.formdev.flatlaf.util.UIScale; // ukuran yang menyesuaikan skala tampilan
import java.awt.Component; // komponen yang diatur oleh layout
import java.awt.Color; // warna komponen
import java.awt.Container; // wadah komponen
import java.awt.Dimension; // ukuran komponen
import java.awt.Insets; // jarak dalam komponen
import java.awt.LayoutManager; // pengelola posisi komponen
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

    // atur warna placeholder background teks caret dan border kolom teks
    public static void setTextField(JTextField field, 
                                    String placeholder, 
                                    String background, 
                                    String foreground,
                                    String caretColor, 
                                    String borderColor, 
                                    String focusedBorderColor, 
                                    float borderWidth,
                                    float innerFocuswidth) {
        field.putClientProperty("JTextField.placeholderText", placeholder);
        if (borderWidth == 0f && innerFocuswidth == 0f) {
            field.putClientProperty("FlatLaf.style",
                    "background:" + background + "; foreground:" + foreground
                    + "; placeholderForeground:" + foreground + "; caretColor:" + caretColor);
            field.setBorder(javax.swing.BorderFactory.createEmptyBorder());
            field.addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent event) {
                    updateSearchBorder(field);
                }

                @Override
                public void focusLost(FocusEvent event) {
                    updateSearchBorder(field);
                }
            });
            updateSearchBorder(field);
            return;
        }
        field.putClientProperty("FlatLaf.style", "arc:999; "
                + "background:" + background 
                + "; foreground:" + foreground
                + "; caretColor:" + caretColor 
                + "; borderWidth:" + borderWidth 
                + "; borderColor:" + borderColor
                + "; focusedBorderColor:" + focusedBorderColor 
                + "; focusWidth:0; "
                + "innerFocusWidth:" + innerFocuswidth +";");
    }

    // Gunakan style pencarian bersama pada header dan halaman Data Master
    public static void setSearchField(JTextField field, String placeholder) {
        setTextField(field, placeholder, "#FFFFFF00", "#66706B", "#66706B",
                "#FFFFFF00", "#337253", 0f, 0f);
    }

    // Tampilkan border hijau saat pencarian aktif tanpa mengubah background panel
    public static void updateSearchBorder(JTextField field) {
        if (field.getParent() instanceof JPanel panel) {
            Color color = field.hasFocus()
                    ? Color.decode("#337253") : new Color(51, 114, 83, 0);
            panel.setBorder(new FlatLineBorder(
                    new Insets(0, 12, 0, 12), color, 1.5f, 999));
        }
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
    
    

    // gaya tombol utama untuk aksi simpan atau tambah
    public static void setPrimaryButton(JButton button) {
        setButton(button, "#144D32", "#FFFFFF", "#0D3C26", "#0A2F1D", null, 0);
    }

    // atur warna tombol utama dengan warna pressed yang bisa dipilih
    public static void setPrimaryButton(JButton button, String pressedBackground) {
        setButton(button, "#144D32", "#FFFFFF", "#0D3C26",
                pressedBackground, null, 0);
    }

    // gaya tombol untuk aksi sekunder
    public static void setSecondaryButton(JButton button) {
        setButton(button, "#FFFFFF", "#0D3B26", "#EEEEEE",
                "#E6E6E6", "#144D32", 1);
    }

    // gaya tombol untuk aksi hapus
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

    // gaya tombol untuk pilihan peran atau mode
    public static void setChoiceToggle(JToggleButton button) {
        setToggleButton(button, "#F6F7F5", "#66706B", "#F6F7F5",
                "#144D32", "#FFFFFF", "#144D32", "#FFFFFF");
    }

    // gaya tombol dengan teks aktif berwarna hijau
    public static void setGreenTextToggle(JToggleButton button) {
        setToggleButton(button, "#F6F7F5", "#66706B", "#F6F7F5",
                "#FFFFFF", "#144D32", "#FFFFFF", "#144D32");
    }

   
    
    // atur tinggi warna border dan posisi panah pada combobox
    public static void setComboBoxStyle(JComboBox<?> cbox) {

        cbox.putClientProperty("JComponent.minimumHeight", 40);

        cbox.putClientProperty("FlatLaf.style",
                "arc:999;"
                + "focusWidth:0; innerFocusWidth:0;"
                + "padding:0,16,0,0;"
                + "background:#FFFFFF;"
                + "foreground:#16201B;"
                + "borderColor:#337253;"
                + "focusedBorderColor:#337253;"
                + "buttonStyle:none;"
                + "arrowType:chevron;"
                + "buttonArrowColor:#16201B;"
                + "popupBackground:#FFFFFF;");

        cbox.setUI(new FlatComboBoxUI() {
            @Override
            // gunakan layout flatlaf lalu atur lebar area panah
            protected LayoutManager createLayoutManager() {
                LayoutManager flatLayout = super.createLayoutManager();
                return new LayoutManager() {
                    @Override
                    // teruskan pendaftaran komponen ke layout flatlaf
                    public void addLayoutComponent(String name, Component component) {
                        flatLayout.addLayoutComponent(name, component);
                    }

                    @Override
                    // teruskan penghapusan komponen ke layout flatlaf
                    public void removeLayoutComponent(Component component) {
                        flatLayout.removeLayoutComponent(component);
                    }

                    @Override
                    // gunakan ukuran pilihan dari layout flatlaf
                    public Dimension preferredLayoutSize(Container parent) {
                        return flatLayout.preferredLayoutSize(parent);
                    }

                    @Override
                    // gunakan ukuran minimum dari layout flatlaf
                    public Dimension minimumLayoutSize(Container parent) {
                        return flatLayout.minimumLayoutSize(parent);
                    }

                    @Override
                    // sisakan ruang agar ikon panah tidak menutupi teks pilihan
                    public void layoutContainer(Container parent) {
                        flatLayout.layoutContainer(parent);
                        if (arrowButton == null) {
                            return;
                        }

                        Insets insets = comboBox.getInsets();
                        int width = UIScale.scale(42); // 16px + 10px chevron + 16px
                        int x = comboBox.getComponentOrientation().isLeftToRight()
                                ? comboBox.getWidth() - insets.right - width
                                : insets.left;
                        arrowButton.setBounds(x, arrowButton.getY(), width, arrowButton.getHeight());
                    }
                };
            }
        });
    }
}
