/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package views.component;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 *
 * @author Al
 */
public class DateChooserCustom extends JPanel {

    private static final Color WARNA_HIJAU = Color.decode("#337253");
    private static final Color WARNA_TEKS = Color.decode("#16201B");
    private static final Color WARNA_SEKUNDER = Color.decode("#66706B");
    private static final Color WARNA_BORDER = Color.decode("#ECEDEB");
    private static final Color WARNA_HOVER = Color.decode("#EEF7F1");
    private static final Color WARNA_TERPILIH = Color.decode("#D5E9DD");
    private static final DateTimeFormatter FORMAT_BULAN =
            DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH);
    private static final String[] NAMA_HARI = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};

    private final JTextField dateEditor = new JTextField();
    private final JButton calendarButton = new JButton();
    private final JPopupMenu popup = new JPopupMenu();
    private final JLabel monthLabel = new JLabel("", SwingConstants.CENTER);
    private final JPanel daysPanel = new JPanel(new GridLayout(7, 7, 4, 4));
    private Date selectedDate;
    private Date minSelectableDate;
    private Date maxSelectableDate;
    private String dateFormatString = "dd MMM yyyy";
    private LocalDate displayedMonth = LocalDate.now().withDayOfMonth(1);

    public DateChooserCustom() {
        setLayout(new BorderLayout());
        setOpaque(false);
        setBackground(Color.WHITE);
        setFont(new Font("Plus Jakarta Sans", Font.PLAIN, 14));
        setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(160, 40));
        setMinimumSize(new Dimension(126, 40));
        setBorder(BorderFactory.createEmptyBorder(1, 1, 1, 1));

        dateEditor.setFont(getFont());
        dateEditor.setForeground(WARNA_TEKS);
        dateEditor.setCaretColor(WARNA_SEKUNDER);
        dateEditor.setBackground(Color.WHITE);
        dateEditor.setOpaque(false);
        dateEditor.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 4));
        dateEditor.setMargin(new Insets(0, 0, 0, 0));
        dateEditor.addActionListener(event -> {
            String teksTanggal = dateEditor.getText().trim();
            Date tanggalValid = parseEditor();
            boolean inputValid = teksTanggal.isEmpty();
            if (tanggalValid != null && isAllowed(toLocalDate(tanggalValid))) {
                inputValid = true;
            }
            commitEditor();
            javax.swing.JRootPane rootPane = javax.swing.SwingUtilities.getRootPane(this);
            if (inputValid && rootPane != null && rootPane.getDefaultButton() != null
                    && rootPane.getDefaultButton().isEnabled()) {
                rootPane.getDefaultButton().doClick();
            }
        });
        dateEditor.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent event) {
                repaint();
            }

            @Override
            public void focusLost(FocusEvent event) {
                if (!popup.isVisible()) {
                    commitEditor();
                }
                repaint();
            }
        });

        views.util.UiStyles.setSvgIcon(calendarButton, "Iconcalender.svg");
        calendarButton.setPreferredSize(new Dimension(40, 40));
        calendarButton.setMinimumSize(new Dimension(40, 40));
        calendarButton.setMaximumSize(new Dimension(40, 40));
        calendarButton.setFocusable(false);
        calendarButton.setFocusPainted(false);
        calendarButton.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        calendarButton.setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 8));
        calendarButton.setContentAreaFilled(false);
        calendarButton.setOpaque(false);
        calendarButton.addActionListener(event -> tampilkanKalender());

        add(dateEditor, BorderLayout.CENTER);
        add(calendarButton, BorderLayout.LINE_END);
        aturPopup();
    }

    public Date getDate() {
        return parseEditor();
    }

    public void setDate(Date date) {
        Date tanggalLama = salinTanggal(selectedDate);
        selectedDate = salinTanggal(date);
        if (selectedDate != null) {
            displayedMonth = toLocalDate(selectedDate).withDayOfMonth(1);
        }
        perbaruiEditor();
        if (popup.isVisible()) {
            bangunKalender();
        }
        firePropertyChange("date", tanggalLama, salinTanggal(selectedDate));
    }

    public String getDateFormatString() {
        return dateFormatString;
    }

    public void setDateFormatString(String format) {
        if (format == null || format.trim().isEmpty()) {
            throw new IllegalArgumentException("format tanggal wajib diisi");
        }
        String formatLama = dateFormatString;
        new SimpleDateFormat(format, Locale.ENGLISH);
        dateFormatString = format;
        perbaruiEditor();
        firePropertyChange("dateFormatString", formatLama, dateFormatString);
    }

    public Calendar getCalendar() {
        Calendar kalender = Calendar.getInstance();
        if (selectedDate != null) {
            kalender.setTime(selectedDate);
        }
        return kalender;
    }

    public void setCalendar(Calendar calendar) {
        if (calendar == null) {
            setDate(null);
        } else {
            setDate(calendar.getTime());
        }
    }

    public Date getMinSelectableDate() {
        return salinTanggal(minSelectableDate);
    }

    public void setMinSelectableDate(Date date) {
        minSelectableDate = salinTanggal(date);
        if (popup.isVisible()) {
            bangunKalender();
        }
    }

    public Date getMaxSelectableDate() {
        return salinTanggal(maxSelectableDate);
    }

    public void setMaxSelectableDate(Date date) {
        maxSelectableDate = salinTanggal(date);
        if (popup.isVisible()) {
            bangunKalender();
        }
    }

    public void setSelectableDateRange(Date min, Date max) {
        minSelectableDate = salinTanggal(min);
        maxSelectableDate = salinTanggal(max);
        if (popup.isVisible()) {
            bangunKalender();
        }
    }

    public JTextField getDateEditorComponent() {
        return dateEditor;
    }

    public JButton getCalendarButton() {
        return calendarButton;
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        if (dateEditor != null) {
            dateEditor.setEnabled(enabled);
        }
        if (calendarButton != null) {
            calendarButton.setEnabled(enabled);
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int width = getWidth() - 1;
        int height = getHeight() - 1;
        int arc = getHeight();
        g.setColor(isEnabled() ? Color.WHITE : Color.decode("#F6F7F5"));
        g.fillRoundRect(0, 0, width, height, arc, arc);
        boolean focus = dateEditor.hasFocus() || calendarButton.hasFocus();
        g.setColor(focus ? WARNA_HIJAU : WARNA_BORDER);
        if (focus) {
            g.setStroke(new BasicStroke(2f));
        } else {
            g.setStroke(new BasicStroke(1f));
        }
        g.drawRoundRect(1, 1, Math.max(0, width - 2), Math.max(0, height - 2), arc, arc);
        g.dispose();
    }

    private void aturPopup() {
        popup.setOpaque(false);
        popup.setBorder(BorderFactory.createEmptyBorder());

        JPanel surface = new JPanel(new BorderLayout(0, 10)) {
            @Override
            protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(Color.WHITE);
                g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                g.setColor(WARNA_BORDER);
                g.setStroke(new BasicStroke(1f));
                g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                g.dispose();
            }
        };
        surface.setOpaque(false);
        surface.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        surface.setPreferredSize(new Dimension(304, 304));

        JPanel header = new JPanel(new BorderLayout(8, 0));
        header.setOpaque(false);
        JButton previous = createNavigationButton("‹");
        JButton next = createNavigationButton("›");
        previous.addActionListener(event -> {
            displayedMonth = displayedMonth.minusMonths(1);
            bangunKalender();
        });
        next.addActionListener(event -> {
            displayedMonth = displayedMonth.plusMonths(1);
            bangunKalender();
        });
        monthLabel.setFont(getFont().deriveFont(Font.BOLD, 14f));
        monthLabel.setForeground(WARNA_TEKS);
        header.add(previous, BorderLayout.LINE_START);
        header.add(monthLabel, BorderLayout.CENTER);
        header.add(next, BorderLayout.LINE_END);

        daysPanel.setOpaque(false);
        surface.add(header, BorderLayout.PAGE_START);
        surface.add(daysPanel, BorderLayout.CENTER);
        popup.add(surface);
        bangunKalender();
    }

    private JButton createNavigationButton(String text) {
        JButton button = new JButton(text);
        button.setFont(getFont().deriveFont(Font.PLAIN, 25f));
        button.setForeground(WARNA_HIJAU);
        button.setPreferredSize(new Dimension(34, 32));
        button.setBorder(BorderFactory.createEmptyBorder());
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setFocusable(false);
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        return button;
    }

    private void bangunKalender() {
        if (daysPanel == null || monthLabel == null) {
            return;
        }
        daysPanel.removeAll();
        monthLabel.setText(displayedMonth.format(FORMAT_BULAN));

        for (String weekday : NAMA_HARI) {
            JLabel label = new JLabel(weekday, SwingConstants.CENTER);
            label.setFont(getFont().deriveFont(Font.PLAIN, 11f));
            label.setForeground(WARNA_SEKUNDER);
            daysPanel.add(label);
        }

        LocalDate firstDay = displayedMonth.withDayOfMonth(1);
        int offset = firstDay.getDayOfWeek().getValue() % 7;
        int daysInMonth = displayedMonth.lengthOfMonth();
        for (int cell = 0; cell < 42; cell++) {
            int dayNumber = cell - offset + 1;
            if (dayNumber < 1 || dayNumber > daysInMonth) {
                daysPanel.add(new JLabel(""));
            } else {
                LocalDate date = displayedMonth.withDayOfMonth(dayNumber);
                JButton button = new JButton(String.valueOf(dayNumber));
                button.setFont(getFont().deriveFont(Font.PLAIN, 12f));
                button.setForeground(WARNA_TEKS);
                button.setPreferredSize(new Dimension(34, 30));
                button.setMargin(new Insets(0, 0, 0, 0));
                button.setBorder(BorderFactory.createEmptyBorder());
                button.setContentAreaFilled(true);
                button.setFocusPainted(false);
                button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
                button.putClientProperty("JButton.buttonType", "roundRect");
                boolean selected = selectedDate != null && toLocalDate(selectedDate).equals(date);
                boolean today = LocalDate.now().equals(date);
                if (selected) {
                    button.setBackground(WARNA_HIJAU);
                    button.setForeground(Color.WHITE);
                } else if (today) {
                    button.setBackground(WARNA_TERPILIH);
                    button.setForeground(WARNA_HIJAU);
                } else {
                    button.setBackground(Color.WHITE);
                }
                boolean enabled = isAllowed(date);
                button.setEnabled(enabled);
                if (!enabled) {
                    button.setForeground(Color.decode("#B9C0BC"));
                }
                button.addActionListener(event -> pilihTanggal(date));
                button.addMouseListener(new java.awt.event.MouseAdapter() {
                    @Override
                    public void mouseEntered(java.awt.event.MouseEvent event) {
                        if (button.isEnabled() && !Boolean.TRUE.equals(button.getClientProperty("siap.dateSelected"))) {
                            button.setBackground(WARNA_HOVER);
                        }
                    }

                    @Override
                    public void mouseExited(java.awt.event.MouseEvent event) {
                        if (Boolean.TRUE.equals(button.getClientProperty("siap.dateSelected"))) {
                            button.setBackground(WARNA_HIJAU);
                            button.setForeground(Color.WHITE);
                        } else if (LocalDate.now().equals(date)) {
                            button.setBackground(WARNA_TERPILIH);
                            button.setForeground(WARNA_HIJAU);
                        } else {
                            button.setBackground(Color.WHITE);
                            button.setForeground(WARNA_TEKS);
                        }
                    }
                });
                button.putClientProperty("siap.dateSelected", selected);
                daysPanel.add(button);
            }
        }
        daysPanel.revalidate();
        daysPanel.repaint();
    }

    private void tampilkanKalender() {
        if (!isEnabled()) {
            return;
        }
        if (selectedDate != null) {
            displayedMonth = toLocalDate(selectedDate).withDayOfMonth(1);
        } else {
            displayedMonth = LocalDate.now().withDayOfMonth(1);
        }
        bangunKalender();
        popup.show(this, 0, getHeight() + 4);
    }

    private void pilihTanggal(LocalDate date) {
        if (!isAllowed(date)) {
            return;
        }
        setDate(toDate(date));
        popup.setVisible(false);
        dateEditor.requestFocusInWindow();
    }

    private void commitEditor() {
        String text = dateEditor.getText().trim();
        if (text.isEmpty()) {
            setDate(null);
            return;
        }
        Date parsed = parseEditor();
        if (parsed != null && isAllowed(toLocalDate(parsed))) {
            setDate(parsed);
        } else {
            perbaruiEditor();
        }
    }

    private Date parseEditor() {
        String text = dateEditor.getText().trim();
        if (text.isEmpty()) {
            return null;
        }
        SimpleDateFormat format = new SimpleDateFormat(dateFormatString, Locale.ENGLISH);
        format.setLenient(false);
        ParsePosition position = new ParsePosition(0);
        Date parsed = format.parse(text, position);
        if (parsed == null || position.getIndex() != text.length()) {
            return null;
        }
        return parsed;
    }

    private void perbaruiEditor() {
        if (selectedDate == null) {
            dateEditor.setText("");
        } else {
            SimpleDateFormat format = new SimpleDateFormat(dateFormatString, Locale.ENGLISH);
            dateEditor.setText(format.format(selectedDate));
        }
        repaint();
    }

    private boolean isAllowed(LocalDate date) {
        if (minSelectableDate != null && date.isBefore(toLocalDate(minSelectableDate))) {
            return false;
        }
        if (maxSelectableDate != null && date.isAfter(toLocalDate(maxSelectableDate))) {
            return false;
        }
        return true;
    }

    private LocalDate toLocalDate(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        return LocalDate.of(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH) + 1,
                calendar.get(Calendar.DAY_OF_MONTH));
    }

    private Date toDate(LocalDate date) {
        Calendar calendar = Calendar.getInstance();
        calendar.clear();
        calendar.set(date.getYear(), date.getMonthValue() - 1, date.getDayOfMonth());
        return calendar.getTime();
    }

    private Date salinTanggal(Date date) {
        if (date == null) {
            return null;
        }
        return new Date(date.getTime());
    }

}
