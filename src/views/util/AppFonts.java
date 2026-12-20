/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package views.util;

import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import javax.swing.LookAndFeel;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;

/**
 *
 * @author Al
 */
public class AppFonts {

    private static final String KELUARGA = "Plus Jakarta Sans";
    private static boolean terdaftar;
    private static LookAndFeel tampilan;

    // daftarkan font bawaan sebelum komponen dibuat
    public static synchronized void install() {
        if (!terdaftar) {
            String[] varian = {"Regular", "Medium", "SemiBold", "Bold", "ExtraBold"};
            for (String nama : varian) {
                String lokasi = "/fonts/plusjakartasans/PlusJakartaSans-" + nama + ".ttf";
                try (InputStream sumber = AppFonts.class.getResourceAsStream(lokasi)) {
                    if (sumber == null) {
                        throw new IllegalStateException("Font tidak ditemukan: " + lokasi);
                    }
                    Font font = Font.createFont(Font.TRUETYPE_FONT, sumber);
                    GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(font);
                } catch (IOException | java.awt.FontFormatException error) {
                    throw new IllegalStateException("Font tidak dapat dimuat: " + lokasi, error);
                }
            }
            terdaftar = true;
        }

        if (tampilan != UIManager.getLookAndFeel()) {
            tampilan = UIManager.getLookAndFeel();
            for (Object kunci : new ArrayList<>(UIManager.getDefaults().keySet())) {
                if (kunci instanceof String) {
                    String nama = (String) kunci;
                    if (nama.endsWith(".font") || "defaultFont".equals(nama)) {
                        Font lama = UIManager.getFont(kunci);
                        if (lama != null) {
                            UIManager.put(kunci, fontJakarta(lama));
                        }
                    }
                }
            }
        }
    }

    private static FontUIResource fontJakarta(Font lama) {
        Font font = new Font(KELUARGA, lama.getStyle(), 1).deriveFont(lama.getSize2D());
        return new FontUIResource(font);
    }

    // samakan font komponen sambil mempertahankan ukuran dan ketebalan
    public static void apply(Component komponen) {
        Font font = komponen.getFont();
        if (font != null && !font.getName().startsWith(KELUARGA)) {
            komponen.setFont(fontJakarta(font));
        }
        if (komponen instanceof Container) {
            for (Component anak : ((Container) komponen).getComponents()) {
                apply(anak);
            }
        }
    }
}
