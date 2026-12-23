package views.util;

import java.awt.*;
import java.awt.geom.Area;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;

public class StyleTabel extends JPanel {
    private static final int RADIUS = 16;

    public static void pasang(JPanel container, JTable table, int... lebar) {
        if (container.getComponentCount() == 1 && container.getComponent(0) instanceof StyleTabel) {
            aturLebarMinimum(table, lebar);
            return;
        }
        container.removeAll();
        container.setLayout(new BorderLayout());
        container.setOpaque(false);
        container.add(new StyleTabel(table, lebar), BorderLayout.CENTER);
        container.revalidate();
        container.repaint();
    }

    public StyleTabel(JTable table) {
        this(table, new int[0]);
    }

    private StyleTabel(JTable table, int... lebarMinimum) {
        super(new BorderLayout());
        setOpaque(false);

        table.setFillsViewportHeight(true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setVisible(false);
        table.setBorder(null);
        nonaktifkanEditorSel(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionForeground(Color.decode("#16201B"));
        table.setRowSelectionAllowed(true);
        table.setColumnSelectionAllowed(false);
        for (int i = 0; i < table.getColumnCount() && i < lebarMinimum.length; i++) {
            javax.swing.table.TableColumn kolom = table.getColumnModel().getColumn(i);
            kolom.setPreferredWidth(lebarMinimum[i]);
            kolom.setWidth(lebarMinimum[i]);
        }

        DefaultTableCellRenderer left = new DefaultTableCellRenderer();
        left.setHorizontalAlignment(SwingConstants.LEFT);
        table.setDefaultRenderer(Object.class, left);
        table.setDefaultRenderer(Number.class, left);

        JTableHeader header = table.getTableHeader();
        header.setVisible(false);
        header.setReorderingAllowed(false);
        header.setResizingAllowed(true);

        var baseRenderer = header.getDefaultRenderer();
        header.setDefaultRenderer((t, value, selected, focused, row, column) -> {
            Component component = baseRenderer.getTableCellRendererComponent(
                    t, value, false, false, row, column);
            if (component instanceof JLabel label) {
                label.setHorizontalAlignment(SwingConstants.LEFT);
            }
            return component;
        });

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setViewportBorder(null);
        sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        sp.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
        sp.setColumnHeaderView(header);
        pasangLebarOtomatis(table, sp, lebarMinimum);

        JPanel corner = new JPanel();
        corner.setBackground(UIManager.getColor("TableHeader.background"));
        sp.setCorner(JScrollPane.UPPER_RIGHT_CORNER, corner);
        add(sp, BorderLayout.CENTER);
    }

    private Color latarInduk() {
        Container p = getParent();
        while (p != null && !p.isOpaque()) {
            p = p.getParent();
        }
        return p == null ? Color.WHITE : p.getBackground();
    }

    @Override
    protected boolean isPaintingOrigin() {
        return true;
    }

    @Override
    protected void paintChildren(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        float d = RADIUS * 2f;

        super.paintChildren(g2);

        Area sudut = new Area(new Rectangle2D.Float(0, 0, w, h));
        sudut.subtract(new Area(new RoundRectangle2D.Float(0, 0, w, h, d, d)));
        g2.setColor(latarInduk());
        g2.fill(sudut);

        g2.setColor(Color.decode("#ECEDEB"));
        g2.setStroke(new BasicStroke(1f));
        g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1, h - 1, d, d));
        g2.dispose();
    }

    private static void pasangLebarOtomatis(JTable table, JScrollPane scroll, int... lebarMinimum) {
        Object controllerLama = table.getClientProperty("siap.tableWidthController");
        if (controllerLama instanceof PengaturLebarTabel
                && ((PengaturLebarTabel) controllerLama).scroll == scroll) {
            ((PengaturLebarTabel) controllerLama).aturLebarMinimum(lebarMinimum);
            return;
        }
        PengaturLebarTabel controllerBaru = new PengaturLebarTabel(table, scroll, lebarMinimum);
        table.putClientProperty("siap.tableWidthController", controllerBaru);
        controllerBaru.pasang();
    }

    private static class PengaturLebarTabel {

        private final JTable table;
        private final JScrollPane scroll;
        private final javax.swing.event.TableModelListener perubahanModel;
        private int[] lebarMinimum;
        private int[] lebarIsi = new int[0];
        private boolean perluUkurIsi = true;
        private boolean perbaruiTerjadwal;

        PengaturLebarTabel(JTable table, JScrollPane scroll, int... lebarMinimum) {
            this.table = table;
            this.scroll = scroll;
            this.lebarMinimum = lebarMinimum.clone();
            perubahanModel = event -> jadwalkan(true);
        }

        void aturLebarMinimum(int... lebarMinimum) {
            if (lebarMinimum != null && lebarMinimum.length > 0) {
                this.lebarMinimum = lebarMinimum.clone();
                perluUkurIsi = true;
                jadwalkan(true);
            }
        }

        void pasang() {
            table.getModel().addTableModelListener(perubahanModel);
            table.addPropertyChangeListener("model", event -> {
                nonaktifkanEditorSel(table);
                if (event.getOldValue() instanceof javax.swing.table.TableModel) {
                    ((javax.swing.table.TableModel) event.getOldValue())
                            .removeTableModelListener(perubahanModel);
                }
                if (event.getNewValue() instanceof javax.swing.table.TableModel) {
                    ((javax.swing.table.TableModel) event.getNewValue())
                            .addTableModelListener(perubahanModel);
                }
                pulihkanLebarKolom();
                jadwalkan(true);
            });
            scroll.getViewport().addComponentListener(new java.awt.event.ComponentAdapter() {
                @Override
                public void componentResized(java.awt.event.ComponentEvent event) {
                    int lebarViewport = scroll.getViewport().getExtentSize().width;
                    if (lebarViewport > 0 && lebarViewport != lebarViewportTerakhir) {
                        terapkanLebar();
                    }
                }
            });
            int lebarViewport = scroll.getViewport().getExtentSize().width;
            if (lebarViewport > 0) {
                terapkanLebar();
            }
        }

        void jadwalkan(boolean ukurIsi) {
            if (ukurIsi) {
                perluUkurIsi = true;
            }
            if (perbaruiTerjadwal) {
                return;
            }
            perbaruiTerjadwal = true;
            SwingUtilities.invokeLater(() -> {
                perbaruiTerjadwal = false;
                terapkanLebar();
            });
        }

        private int lebarViewportTerakhir = -1;
        private final java.util.Map<String, Integer> lebarKolomTerakhir = new java.util.HashMap<>();

        private void pulihkanLebarKolom() {
            if (lebarKolomTerakhir.isEmpty()) {
                return;
            }
            TableColumnModel kolom = table.getColumnModel();
            table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
            for (int i = 0; i < kolom.getColumnCount(); i++) {
                javax.swing.table.TableColumn column = kolom.getColumn(i);
                Integer lebar = lebarKolomTerakhir.get(String.valueOf(column.getHeaderValue()));
                if (lebar != null) {
                    column.setPreferredWidth(lebar);
                    column.setWidth(lebar);
                }
            }
        }

        private void terapkanLebar() {
            int lebarViewport = scroll.getViewport().getExtentSize().width;
            if (lebarViewport <= 0 || table.getColumnCount() == 0) {
                return;
            }
            if (perluUkurIsi || lebarIsi.length != table.getColumnCount()) {
                ukurLebarIsi();
            }
            int total = 0;
            for (int lebar : lebarIsi) {
                total += lebar;
            }
            int sisa = Math.max(0, lebarViewport - total);
            int terbagi = 0;
            TableColumnModel kolom = table.getColumnModel();
            table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
            boolean berubah = false;
            for (int i = 0; i < lebarIsi.length; i++) {
                int tambahan;
                if (i == lebarIsi.length - 1) {
                    tambahan = sisa - terbagi;
                } else {
                    tambahan = (int) ((long) sisa * lebarIsi[i] / total);
                }
                terbagi += tambahan;
                int lebar = lebarIsi[i] + tambahan;
                javax.swing.table.TableColumn kol = kolom.getColumn(i);
                if (kol.getPreferredWidth() != lebar || kol.getWidth() != lebar) {
                    kol.setPreferredWidth(lebar);
                    kol.setWidth(lebar);
                    berubah = true;
                }
                lebarKolomTerakhir.put(String.valueOf(kol.getHeaderValue()), lebar);
            }
            lebarViewportTerakhir = lebarViewport;
            if (berubah) {
                table.revalidate();
                table.repaint();
            }
            if (!table.isVisible()) {
                table.getTableHeader().setVisible(true);
                table.setVisible(true);
                scroll.revalidate();
                scroll.repaint();
            }
        }

        private void ukurLebarIsi() {
            TableColumnModel kolom = table.getColumnModel();
            lebarIsi = new int[kolom.getColumnCount()];
            java.awt.FontMetrics metrikIsi = table.getFontMetrics(table.getFont());
            for (int i = 0; i < lebarIsi.length; i++) {
                javax.swing.table.TableColumn kol = kolom.getColumn(i);
                TableCellRenderer header = kol.getHeaderRenderer();
                if (header == null) {
                    header = table.getTableHeader().getDefaultRenderer();
                }
                int lebar = header.getTableCellRendererComponent(table, kol.getHeaderValue(),
                        false, false, -1, i).getPreferredSize().width;
                for (int baris = 0; baris < table.getRowCount(); baris++) {
                    int kolomModel = table.convertColumnIndexToModel(i);
                    Object nilai = table.getModel().getValueAt(baris, kolomModel);
                    if (nilai != null) {
                        lebar = Math.max(lebar, metrikIsi.stringWidth(nilai.toString()));
                    }
                }
                if (i < lebarMinimum.length) {
                    lebar = Math.max(lebar, lebarMinimum[i]);
                }
                lebarIsi[i] = Math.max(40, lebar + 20);
            }
            perluUkurIsi = false;
        }
    }

    public static void lebar(JTable table, int... lebar) {
        TableColumnModel columns = table.getColumnModel();
        for (int i = 0; i < columns.getColumnCount(); i++) {
            columns.getColumn(i).setResizable(true);
        }
        SwingUtilities.invokeLater(() -> {
            java.awt.Container ancestor = SwingUtilities.getAncestorOfClass(JScrollPane.class, table);
            if (ancestor instanceof JScrollPane) {
                JScrollPane scroll = (JScrollPane) ancestor;
                pasangLebarOtomatis(table, scroll, lebar);
            }
        });
    }

    private static void aturLebarMinimum(JTable table, int... lebarMinimum) {
        if (lebarMinimum == null || lebarMinimum.length == 0) {
            return;
        }
        Object controller = table.getClientProperty("siap.tableWidthController");
        if (controller instanceof PengaturLebarTabel) {
            ((PengaturLebarTabel) controller).aturLebarMinimum(lebarMinimum);
        }
    }

    private static void nonaktifkanEditorSel(JTable table) {
        TableColumnModel kolom = table.getColumnModel();
        for (int i = 0; i < kolom.getColumnCount(); i++) {
            Class<?> jenisKolom = table.getColumnClass(i);
            table.setDefaultEditor(jenisKolom, null);
            kolom.getColumn(i).setCellEditor(null);
        }
    }
}
