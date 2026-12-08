package views.util;

import java.awt.*;
import java.awt.geom.Area;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;

public class StyleTabel extends JPanel {
    private static final int RADIUS = 16;

    public static void pasang(JPanel container, JTable table, int... lebar) {
        lebar(table, lebar);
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
        header.setResizingAllowed(false);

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
        sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sp.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
        sp.setColumnHeaderView(header);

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

    public static void lebar(JTable table, int... lebar) {
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        TableColumnModel columns = table.getColumnModel();
        int count = Math.min(lebar.length, columns.getColumnCount());
        for (int i = 0; i < columns.getColumnCount(); i++) {
            columns.getColumn(i).setResizable(false);
        }
        for (int i = 0; i < count; i++) {
            columns.getColumn(i).setPreferredWidth(lebar[i]);
        }
    }
}
