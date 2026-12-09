package gui;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.text.DecimalFormat;

/** Shared colours, fonts and small UI helpers (GUI only, no business logic).
 *  (Preview2: pastel palette, rounded shapes throughout.) */
public class Theme {
    // ---- pastel palette ----
    public static final Color PRIMARY = new Color(0x7C6FF0);   // soft violet
    public static final Color DARK = new Color(0x5B5A96);      // muted indigo (header / table header)
    public static final Color BG = new Color(0xFDF6F0);        // warm cream
    public static final Color BORDER = new Color(0xE8E0F5);    // pale lilac
    public static final Color GREEN = new Color(0x58BE89);     // mint green
    public static final Color RED = new Color(0xE98A8A);       // pastel coral
    public static final Color AMBER = new Color(0xF0B95E);     // pastel honey
    public static final Color TEXT = new Color(0x4A4560);      // soft plum-grey
    public static final Color MUTED = new Color(0x9A94B8);     // dusty lavender

    public static final Font TITLE = new Font("SansSerif", Font.BOLD, 24);
    public static final Font HEADING = new Font("SansSerif", Font.BOLD, 15);
    public static final Font BODY = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font BOLD = new Font("SansSerif", Font.BOLD, 13);
    public static final Font BIG = new Font("SansSerif", Font.BOLD, 26);

    public static final int CORNER = 18;   // standard corner radius for cards

    private static final DecimalFormat MONEY = new DecimalFormat("#,##0.00");

    public static String money(double v) {
        return (v < 0 ? "-RM " : "RM ") + MONEY.format(Math.abs(v));
    }

    public static JLabel label(String text, Font f, Color c) {
        JLabel l = new JLabel(text);
        l.setFont(f);
        l.setForeground(c);
        return l;
    }

    /** A soft pastel rounded card with padding and a curvy border. */
    public static JPanel card() {
        return card(Color.WHITE);
    }

    public static JPanel card(Color fill) {
        JPanel p = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Object gObj = getClientProperty("pastel.glow");
                float glow = gObj instanceof Float ? (Float) gObj : 0f;
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0x9A, 0x94, 0xB8, Math.round(60 + 40 * glow)));
                g2.fillRoundRect(3, 5, getWidth() - 6, getHeight() - 6, CORNER, CORNER);
                g2.setColor(fill);
                g2.fillRoundRect(0, 0, getWidth() - 4, getHeight() - 6, CORNER, CORNER);
                g2.setColor(glow > 0.01f ? lerp(BORDER, PRIMARY, glow) : BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 4, getHeight() - 6, CORNER, CORNER);
                g2.dispose();
            }
        };
        p.setBackground(fill);
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(14, 16, 10, 12));
        return p;
    }

    /** Static colour blend helper (for card borders and glows). */
    public static Color lerp(Color a, Color b, float t) {
        return new Color(
                Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
                Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    /** Rounded scroll container that a table is packed into. Children are clipped to the rounded shape. */
    public static JScrollPane roundTable(JTable t) {
        t.setOpaque(false);
        JScrollPane sp = new JScrollPane(t) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), CORNER, CORNER);
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, CORNER, CORNER);
                g2.dispose();
            }

            @Override
            protected void paintChildren(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setClip(new RoundRectangle2D.Float(1, 1, getWidth() - 2, getHeight() - 2,
                        CORNER, CORNER));
                super.paintChildren(g2);
                g2.dispose();
            }
        };
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.setBorder(null);
        sp.getVerticalScrollBar().setUI(new PastelScrollBarUI());
        return sp;
    }

    /** A caption above a component, stacked vertically. */
    public static JPanel labeled(String caption, JComponent c) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel l = label(caption, new Font("SansSerif", Font.PLAIN, 12), MUTED);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.setFont(BODY);
        p.add(l);
        p.add(Box.createVerticalStrut(4));
        p.add(c);
        return p;
    }

    public static void styleTable(JTable t) {
        t.setRowHeight(32);
        t.setFont(BODY);
        t.setForeground(TEXT);
        t.setGridColor(new Color(0xF0EAF8));
        t.setShowVerticalLines(false);
        t.setShowHorizontalLines(false);
        t.setFillsViewportHeight(true);
        t.setSelectionBackground(new Color(0xEDE9FB));
        t.setSelectionForeground(TEXT);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setOpaque(false);
        // rounded, zebra-striped rows with a rounded selection pill
        for (int i = 0; i < t.getColumnCount(); i++) {
            t.getColumnModel().getColumn(i).setCellRenderer(new RoundedCellRenderer());
        }
        RoundedHeaderRenderer def = new RoundedHeaderRenderer();
        def.setHorizontalAlignment(SwingConstants.CENTER);
        t.getTableHeader().setDefaultRenderer(def);
        t.getTableHeader().setPreferredSize(new Dimension(100, 40));
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setOpaque(false);
    }

    /** Dark header renderer used for both the default and aligned column headers. */
    public static DefaultTableCellRenderer headerRenderer(int alignment) {
        DefaultTableCellRenderer h = new RoundedHeaderRenderer();
        h.setHorizontalAlignment(alignment);
        return h;
    }

    /** Aligns a column's cells AND its header (LEFT / CENTER / RIGHT) with the shared table style. */
    public static void align(JTable t, int col, int alignment) {
        RoundedCellRenderer r = new RoundedCellRenderer();
        r.setHorizontalAlignment(alignment);
        t.getColumnModel().getColumn(col).setCellRenderer(r);
        t.getColumnModel().getColumn(col).setHeaderRenderer(headerRenderer(alignment));
    }

    /** Money columns read best right-aligned. */
    public static void rightAlign(JTable t, int col) {
        align(t, col, SwingConstants.RIGHT);
    }

    /** Shows a custom exception: dialog title is the exception class name (handy for the video). */
    public static void showError(Component parent, Exception ex) {
        JOptionPane.showMessageDialog(parent, ex.getMessage(),
                ex.getClass().getSimpleName(), JOptionPane.ERROR_MESSAGE);
    }
}

/** Header cell drawn as part of one flowing rounded indigo bar (gradient + pill ends). */
class RoundedHeaderRenderer extends DefaultTableCellRenderer {
    RoundedHeaderRenderer() {
        setForeground(Color.WHITE);
        setFont(Theme.BOLD);
        setBorder(new EmptyBorder(0, 10, 0, 10));
        setOpaque(false);
    }

    @Override
    public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                   boolean focus, int r, int c) {
        super.getTableCellRendererComponent(t, v, sel, focus, r, c);
        setForeground(Color.WHITE);
        setFont(Theme.BOLD);
        setBackground(new Color(0x6C68B7));   // keeps UI from painting a default square bg
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        // deep indigo gradient bar: cells stretch into each other to form one continuous rounded header
        GradientPaint gp = new GradientPaint(0, 0, new Color(0x6C68B7), 0, h, new Color(0x5B5A96));
        g2.setPaint(gp);
        g2.fillRect(-1, 1, w + 2, h - 2);
        g2.dispose();
        super.paintComponent(g);
    }
}

/** Table cell with pastel zebra striping and a rounded selection highlight. */
class RoundedCellRenderer extends DefaultTableCellRenderer {
    private boolean selected;

    @Override
    public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                   boolean focus, int r, int c) {
        super.getTableCellRendererComponent(t, v, sel, focus, r, c);
        selected = sel;
        setOpaque(false);
        if (sel) {
            setBorder(new EmptyBorder(1, 9, 1, 9));
        } else {
            setBorder(new EmptyBorder(1, 8, 1, 8));
        }
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (selected) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(0xEDE9FB));
            g2.fillRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 10, 10);
            g2.dispose();
        }
        super.paintComponent(g);
    }
}

/** Thin pastel rounded scrollbar. */
class PastelScrollBarUI extends BasicScrollBarUI {
    @Override
    protected JButton createDecreaseButton(int orientation) {
        return zeroButton();
    }

    @Override
    protected JButton createIncreaseButton(int orientation) {
        return zeroButton();
    }

    @Override
    protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(0xC9C3E8));
        g2.fillRoundRect(thumbBounds.x + 1, thumbBounds.y + 2, thumbBounds.width - 2, thumbBounds.height - 4, 8, 8);
        g2.dispose();
    }

    @Override
    protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(0xF4F0FA));
        g2.fillRoundRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height, 8, 8);
        g2.dispose();
    }

    private JButton zeroButton() {
        JButton b = new JButton();
        b.setPreferredSize(new Dimension(0, 0));
        b.setMinimumSize(new Dimension(0, 0));
        b.setMaximumSize(new Dimension(0, 0));
        return b;
    }
}
