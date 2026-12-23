/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package views.component;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JPasswordField;

/**
 *
 * @author Al
 */
public class PasswordFieldCustom extends JPasswordField {

    private static final int JARAK_KANAN_TOMBOL_MATA = 12;
    private static final int LEBAR_AREA_MATA = 48;
    private static final int JARAK_TEKS_KE_AREA_MATA = 8;
    private final FlatSVGIcon iconMataTertutup = new FlatSVGIcon("iconsvg/EyeTutup.svg");
    private final FlatSVGIcon iconMataTerbuka = new FlatSVGIcon("iconsvg/EyeBuka.svg");
    private char karakterTersembunyi;
    private boolean passwordTerlihat;
    private boolean klikAreaMataDimulai;

    public PasswordFieldCustom() {
        setFont(new Font("Plus Jakarta Sans", Font.PLAIN, 14));
        setMargin(new Insets(0, 16, 0, LEBAR_AREA_MATA + JARAK_TEKS_KE_AREA_MATA));
        setPreferredSize(new Dimension(220, 40));
        setMinimumSize(new Dimension(160, 40));
        putClientProperty("JComponent.minimumHeight", 40);
        putClientProperty("FlatLaf.style",
                "arc:999; background:#FFFFFF; foreground:#16201B; caretColor:#66706B;"
                + " borderWidth:1; borderColor:#ECEDEB; focusedBorderColor:#337253;"
                + " focusWidth:0; innerFocusWidth:1;");
        karakterTersembunyi = getEchoChar();
        if (karakterTersembunyi == 0) {
            karakterTersembunyi = '\u2022';
        }
        setEchoChar(karakterTersembunyi);
        setCursor(Cursor.getPredefinedCursor(Cursor.TEXT_CURSOR));

        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent event) {
                aturCursor(event.getX());
            }

            @Override
            public void mouseDragged(MouseEvent event) {
                aturCursor(event.getX());
            }
        });
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent event) {
                setCursor(Cursor.getPredefinedCursor(Cursor.TEXT_CURSOR));
            }
        });
    }

    private boolean isAreaIkonMata(int posisiX) {
        return posisiX >= getWidth() - LEBAR_AREA_MATA;
    }

    private void aturCursor(int posisiX) {
        if (!isEnabled()) {
            setCursor(Cursor.getDefaultCursor());
        } else if (isAreaIkonMata(posisiX)) {
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        } else {
            setCursor(Cursor.getPredefinedCursor(Cursor.TEXT_CURSOR));
        }
    }

    @Override
    protected void processMouseEvent(MouseEvent event) {
        if (event.getID() == MouseEvent.MOUSE_PRESSED
                && event.getButton() == MouseEvent.BUTTON1
                && isAreaIkonMata(event.getX())) {
            klikAreaMataDimulai = true;
            requestFocusInWindow();
            setPasswordVisible(!passwordTerlihat);
            event.consume();
            return;
        }

        if (klikAreaMataDimulai && event.getID() == MouseEvent.MOUSE_RELEASED) {
            klikAreaMataDimulai = false;
            event.consume();
            return;
        }

        if (event.getID() == MouseEvent.MOUSE_CLICKED && isAreaIkonMata(event.getX())) {
            event.consume();
            return;
        }

        super.processMouseEvent(event);
    }

    @Override
    protected void processMouseMotionEvent(MouseEvent event) {
        if (klikAreaMataDimulai && event.getID() == MouseEvent.MOUSE_DRAGGED) {
            event.consume();
            return;
        }
        super.processMouseMotionEvent(event);
    }

    public boolean isPasswordVisible() {
        return passwordTerlihat;
    }

    public void setPasswordVisible(boolean terlihat) {
        passwordTerlihat = terlihat;
        if (passwordTerlihat) {
            setEchoChar((char) 0);
        } else {
            setEchoChar(karakterTersembunyi);
        }
        repaint();
    }

    public void setPlaceholderText(String text) {
        putClientProperty("JTextField.placeholderText", text);
    }

    public String getPlaceholderText() {
        Object text = getClientProperty("JTextField.placeholderText");
        if (text == null) {
            return "";
        }
        return text.toString();
    }

    @Override
    public void setMargin(Insets margin) {
        if (margin == null) {
            super.setMargin(new Insets(0, 16, 0, LEBAR_AREA_MATA + JARAK_TEKS_KE_AREA_MATA));
        } else {
            super.setMargin(new Insets(
                    margin.top,
                    Math.max(16, margin.left),
                    margin.bottom,
                    Math.max(LEBAR_AREA_MATA + JARAK_TEKS_KE_AREA_MATA, margin.right)));
        }
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        FlatSVGIcon icon = iconMataTertutup;
        if (passwordTerlihat) {
            icon = iconMataTerbuka;
        }
        int posisiX = getWidth() - JARAK_KANAN_TOMBOL_MATA - icon.getIconWidth();
        int posisiY = (getHeight() - icon.getIconHeight()) / 2;
        icon.paintIcon(this, g, posisiX, posisiY);
        g.dispose();
    }
}
