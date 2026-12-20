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
        lebar(table, lebar);
        if (container.getComponentCount() == 1 && container.getComponent(0) instanceof StyleTabel) {
            return;
        }
        container.removeAll();
        container.setLayout(new BorderLayout());
        container.setOpaque(false);
        container.add(new StyleTabel(table), BorderLayout.CENTER);
        container.revalidate();
        container.repaint();
    }

    public StyleTabel(JTable table) {
        super(new BorderLayout());
        setOpaque(false);

        table.setFillsViewportHeight(true);
        table.setBorder(null);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionForeground(Color.decode("#16201B"));
        table.setRowSelectionAllowed(true);
        table.setColumnSelectionAllowed(false);

        DefaultTableCellRenderer left = new DefaultTableCellRenderer();
        left.setHorizontalAlignment(SwingConstants.LEFT);
        table.setDefaultRenderer(Object.class, left);
        table.setDefaultRenderer(Number.class, left);

        JTableHeader header = table.getTableHeader();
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
        pasangLebarOtomatis(table, sp);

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

    private static void pasangLebarOtomatis(JTable table, JScrollPane scroll) {
        if (table.getClientProperty("siap.scrollTabel") == scroll) {
            return;
        }
        table.putClientProperty("siap.scrollTabel", scroll);
        Runnable sesuaikan = () -> sesuaikanLebar(table, scroll.getViewport().getExtentSize().width);
        javax.swing.event.TableModelListener perubahan = e -> SwingUtilities.invokeLater(sesuaikan);
        table.getModel().addTableModelListener(perubahan);
        table.addPropertyChangeListener("model", e -> {
            if (e.getOldValue() instanceof javax.swing.table.TableModel) {
                ((javax.swing.table.TableModel) e.getOldValue()).removeTableModelListener(perubahan);
            }
            if (e.getNewValue() instanceof javax.swing.table.TableModel) {
                ((javax.swing.table.TableModel) e.getNewValue()).addTableModelListener(perubahan);
            }
            SwingUtilities.invokeLater(sesuaikan);
        });
        scroll.getViewport().addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                SwingUtilities.invokeLater(sesuaikan);
            }
        });
        SwingUtilities.invokeLater(sesuaikan);
    }

    private static void sesuaikanLebar(JTable table, int lebarViewport) {
        if (lebarViewport <= 0 || table.getColumnCount() == 0) {
            return;
        }
        TableColumnModel kolom = table.getColumnModel();
        int[] ukuran = new int[kolom.getColumnCount()];
        int total = 0;
        for (int i = 0; i < ukuran.length; i++) {
            javax.swing.table.TableColumn kol = kolom.getColumn(i);
            TableCellRenderer header = kol.getHeaderRenderer();
            if (header == null) {
                header = table.getTableHeader().getDefaultRenderer();
            }
            int lebar = header.getTableCellRendererComponent(table, kol.getHeaderValue(),
                    false, false, -1, i).getPreferredSize().width;
            for (int baris = 0; baris < table.getRowCount(); baris++) {
                TableCellRenderer renderer = table.getCellRenderer(baris, i);
                Component isi = table.prepareRenderer(renderer, baris, i);
                lebar = Math.max(lebar, isi.getPreferredSize().width);
            }
            ukuran[i] = Math.max(40, lebar + 20);
            total += ukuran[i];
        }
        int sisa = Math.max(0, lebarViewport - total);
        int terbagi = 0;
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        for (int i = 0; i < ukuran.length; i++) {
            int tambahan;
            if (i == ukuran.length - 1) {
                tambahan = sisa - terbagi;
            } else {
                tambahan = (int) ((long) sisa * ukuran[i] / total);
            }
            terbagi += tambahan;
            int lebar = ukuran[i] + tambahan;
            javax.swing.table.TableColumn kol = kolom.getColumn(i);
            kol.setPreferredWidth(lebar);
            kol.setWidth(lebar);
        }
        if (total <= lebarViewport) {
            table.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);
        }
        table.revalidate();
        table.repaint();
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
                pasangLebarOtomatis(table, scroll);
                sesuaikanLebar(table, scroll.getViewport().getExtentSize().width);
            }
        });
    }
}
