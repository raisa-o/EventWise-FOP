package gui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;

/** Colours, fonts and reusable components for the purple design. */
public final class Theme {

    // ----- colours -----
    public static final Color BG           = new Color(0xF7F7FA);
    public static final Color CARD         = Color.WHITE;
    public static final Color PRIMARY      = new Color(0x7047EB);
    public static final Color PRIMARY_DARK = new Color(0x5B34D6);
    public static final Color SIDEBAR_BG   = new Color(0x241B3B);
    public static final Color PRIMARY_SOFT = new Color(0xEEE8FF);
    public static final Color PALE         = new Color(0xF5F0FF);
    public static final Color TEXT         = new Color(0x25232B);
    public static final Color TEXT_MUTED   = new Color(0x777384);
    public static final Color BORDER       = new Color(0xE6E4EC);
    public static final Color GREEN        = new Color(0x269B62);
    public static final Color GREEN_SOFT   = new Color(0xE6F5EE);
    public static final Color RED          = new Color(0xD94B58);
    public static final Color RED_SOFT     = new Color(0xFCECEE);
    public static final Color AMBER        = new Color(0xC27A12);
    public static final Color AMBER_SOFT   = new Color(0xFFF3DF);

    // ----- fonts: Inter, else Segoe UI, else Arial -----
    private static final String FAMILY = pickFamily();

    public static final Font H1    = new Font(FAMILY, Font.BOLD, 26);
    public static final Font H2    = new Font(FAMILY, Font.BOLD, 20);
    public static final Font H3    = new Font(FAMILY, Font.BOLD, 16);
    public static final Font VALUE = new Font(FAMILY, Font.BOLD, 24);
    public static final Font BODY  = new Font(FAMILY, Font.PLAIN, 14);
    public static final Font BOLD  = new Font(FAMILY, Font.BOLD, 14);
    public static final Font LABEL = new Font(FAMILY, Font.PLAIN, 13);
    public static final Font TABLE_HEAD = new Font(FAMILY, Font.BOLD, 13);

    private Theme() {
    }

    private static String pickFamily() {
        String[] wanted = {"Inter", "Segoe UI", "Arial"};
        String[] installed = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (int w = 0; w < wanted.length; w++) {
            for (int i = 0; i < installed.length; i++) {
                if (installed[i].equalsIgnoreCase(wanted[w])) {
                    return wanted[w];
                }
            }
        }
        return Font.SANS_SERIF;
    }

    public static void applyRendering(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    // ----- money -----
    // Largest budget or amount the forms accept
    public static final double MAX_AMOUNT = 10_000_000;

    public static String money(double amount) {
        return (amount < 0 ? "-RM " : "RM ") + String.format("%,.0f", Math.abs(amount));
    }

    public static String money2(double amount) {
        return (amount < 0 ? "-RM " : "RM ") + String.format("%,.2f", Math.abs(amount));
    }

    // ----- labels -----
    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    public static JLabel labelLeft(String text, Font font, Color color) {
        JLabel l = label(text, font, color);
        l.setAlignmentX(0.0f);
        l.setHorizontalAlignment(SwingConstants.LEFT);
        return l;
    }

    /** Page heading text used at the top of a screen. */
    public static JLabel hero(String text) {
        return label(text, H1, TEXT);
    }

    /** Title with a muted line underneath, for the top of a card. */
    public static JPanel heading(String title, String subtitle) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(labelLeft(title, H3, TEXT));
        if (subtitle != null && subtitle.length() > 0) {
            p.add(Box.createVerticalStrut(2));
            p.add(labelLeft(subtitle, LABEL, TEXT_MUTED));
        }
        return p;
    }

    /** Caption above an input field. */
    public static JPanel labeled(String caption, JComponent input) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);
        p.add(label(caption, LABEL, TEXT_MUTED), BorderLayout.NORTH);
        p.add(input, BorderLayout.CENTER);
        return p;
    }

    /** Wraps plain text in an HTML label so long messages wrap to a width. */
    public static JLabel wrapped(String text, Font font, Color color, int width) {
        String safe = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        JLabel l = new JLabel("<html><div style='width:" + width + "px'>" + safe + "</div></html>");
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    // ----- cards -----
    /** White rounded card with a thin border and 22px padding. */
    public static JPanel card() {
        RoundedPanel p = new RoundedPanel(16, CARD, BORDER);
        p.setBorder(new EmptyBorder(22, 22, 22, 22));
        return p;
    }

    /** Summary card: purple icon badge, small caption and a big value label. */
    public static JPanel kpiCard(int iconKind, String caption, JLabel value) {
        JPanel card = card();
        card.setLayout(new BorderLayout(14, 0));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel badge = new JLabel(Icons.badge(iconKind, 44, 22, PRIMARY, PRIMARY_SOFT));
        badge.setVerticalAlignment(SwingConstants.TOP);
        card.add(badge, BorderLayout.WEST);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(labelLeft(caption, LABEL, TEXT_MUTED));
        text.add(Box.createVerticalStrut(4));
        value.setFont(VALUE);
        value.setAlignmentX(0.0f);
        text.add(value);
        card.add(text, BorderLayout.CENTER);
        shrinkToFit(value, VALUE);
        return card;
    }

    // Shrinks a label's font when its text doesn't fit
    public static void shrinkToFit(JLabel label, Font base) {
        Runnable fit = () -> {
            int width = label.getParent() == null ? 0 : label.getParent().getWidth();
            if (width <= 0 || label.getText() == null) {
                return;
            }
            Font f = base;
            while (f.getSize() > 12 && label.getFontMetrics(f).stringWidth(label.getText()) > width) {
                f = f.deriveFont((float) (f.getSize() - 1));
            }
            if (!f.equals(label.getFont())) {
                label.setFont(f);
            }
        };
        label.addPropertyChangeListener("text", e -> fit.run());
        label.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                fit.run();
            }
        });
        label.addHierarchyBoundsListener(new java.awt.event.HierarchyBoundsAdapter() {
            @Override
            public void ancestorResized(java.awt.event.HierarchyEvent e) {
                fit.run();
            }
        });
    }

    /** Small rounded label such as "ON TRACK". */
    public static JLabel pill(String text, Color fg, Color bg) {
        JLabel l = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                applyRendering(g2);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        l.setOpaque(false);
        l.setBackground(bg);
        l.setForeground(fg);
        l.setFont(new Font(FAMILY, Font.BOLD, 12));
        l.setHorizontalAlignment(SwingConstants.CENTER);
        l.setBorder(new EmptyBorder(4, 12, 4, 12));
        return l;
    }

    // ----- buttons -----
    public static JButton primaryButton(String text) {
        return new FlatButton(text, PRIMARY, PRIMARY_DARK, Color.WHITE, PRIMARY);
    }

    public static JButton softButton(String text) {
        return new FlatButton(text, Color.WHITE, PALE, PRIMARY, BORDER);
    }

    public static JButton dangerButton(String text) {
        return new FlatButton(text, Color.WHITE, RED_SOFT, RED, BORDER);
    }

    // ----- inputs -----
    public static JTextField textField(String hint) {
        final String placeholder = hint;
        JTextField f = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                applyRendering(g2);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
                super.paintComponent(g);
                if (getText().length() == 0 && !isFocusOwner() && placeholder != null) {
                    Graphics2D g3 = (Graphics2D) g.create();
                    applyRendering(g3);
                    g3.setColor(new Color(0xA9A5B5));
                    g3.setFont(getFont());
                    Insets in = getInsets();
                    g3.drawString(placeholder, in.left, (getHeight() + g3.getFontMetrics().getAscent()
                            - g3.getFontMetrics().getDescent()) / 2);
                    g3.dispose();
                }
            }

            @Override
            protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                applyRendering(g2);
                g2.setColor(isFocusOwner() ? PRIMARY : BORDER);
                g2.setStroke(new BasicStroke(isFocusOwner() ? 1.8f : 1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
            }
        };
        f.setOpaque(false);
        f.setFont(BODY);
        f.setForeground(TEXT);
        f.setCaretColor(PRIMARY);
        f.setBorder(new EmptyBorder(8, 12, 8, 12));
        f.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                e.getComponent().repaint();
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                e.getComponent().repaint();
            }
        });
        f.setPreferredSize(new Dimension(220, 40));
        return f;
    }

    public static void styleCombo(JComboBox<?> combo, int width) {
        combo.setFont(BODY);
        combo.setBackground(Color.WHITE);
        combo.setForeground(TEXT);
        combo.setBorder(new LineBorder(BORDER, 1, true));
        combo.setPreferredSize(new Dimension(width, 40));
        combo.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton b = new JButton() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        applyRendering(g2);
                        g2.setColor(PRIMARY);
                        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        int cx = getWidth() / 2;
                        int cy = getHeight() / 2;
                        g2.drawLine(cx - 5, cy - 2, cx, cy + 3);
                        g2.drawLine(cx, cy + 3, cx + 5, cy - 2);
                        g2.dispose();
                    }
                };
                b.setPreferredSize(new Dimension(34, 30));
                b.setBorder(new EmptyBorder(0, 0, 0, 0));
                b.setFocusPainted(false);
                b.setContentAreaFilled(false);
                return b;
            }

            // white background for the selected value
            @Override
            public void paintCurrentValueBackground(Graphics g, java.awt.Rectangle bounds, boolean hasFocus) {
                g.setColor(Color.WHITE);
                g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }

            @Override
            public void paintCurrentValue(Graphics g, java.awt.Rectangle bounds, boolean hasFocus) {
                java.awt.Rectangle padded = new java.awt.Rectangle(bounds.x + 10, bounds.y, bounds.width - 10, bounds.height);
                super.paintCurrentValue(g, padded, false);
            }
        });
        combo.setBorder(new LineBorder(BORDER, 1, true));
    }

    // ----- tables -----
    public static void styleTable(final JTable table) {
        table.setFont(LABEL);
        table.setForeground(TEXT);
        table.setBackground(Color.WHITE);
        table.setRowHeight(42);
        table.setShowGrid(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(0xF0EEF4));
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(PRIMARY_SOFT);
        table.setSelectionForeground(TEXT);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFocusable(false);

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 40));
        header.setDefaultRenderer(new TableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean sel,
                    boolean focus, int row, int col) {
                JLabel l = new JLabel(String.valueOf(value));
                l.setOpaque(true);
                l.setBackground(PALE);
                l.setForeground(TEXT_MUTED);
                l.setFont(TABLE_HEAD);
                l.setBorder(new EmptyBorder(0, 12, 0, 12));
                l.setHorizontalAlignment(isRight(t, col) ? SwingConstants.RIGHT : SwingConstants.LEFT);
                return l;
            }
        });

        DefaultTableCellRenderer plain = new DefaultTableCellRenderer();
        plain.setBorder(new EmptyBorder(0, 12, 0, 12));
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                    boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, false, row, col);
                setBorder(new EmptyBorder(0, 12, 0, 12));
                setForeground(TEXT);
                return c;
            }
        });
    }

    private static boolean isRight(JTable t, int col) {
        Object o = t.getClientProperty("right" + col);
        return o != null;
    }

    /** Right-aligns a column (for money). Income "+" green, expense "-" red. */
    public static void align(final JTable table, int col, final int alignment) {
        if (alignment == SwingConstants.RIGHT) {
            table.putClientProperty("right" + col, Boolean.TRUE);
        }
        table.getColumnModel().getColumn(col).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                    boolean focus, int row, int c) {
                super.getTableCellRendererComponent(t, v, sel, false, row, c);
                setHorizontalAlignment(alignment);
                setBorder(new EmptyBorder(0, 12, 0, 12));
                String s = String.valueOf(v);
                if (s.startsWith("+")) {
                    setForeground(GREEN);
                    setFont(BOLD);
                } else if (s.startsWith("-") && s.indexOf("RM") > 0) {
                    setForeground(RED);
                    setFont(BOLD);
                } else {
                    setForeground(TEXT);
                    setFont(LABEL);
                }
                return this;
            }
        });
    }

    /** Draws the column's text as a coloured pill (Income / ON TRACK green, Expense / OVERSPENT red). */
    public static void pillColumn(JTable table, int col) {
        table.getColumnModel().getColumn(col).setCellRenderer(new TableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                    boolean focus, int row, int c) {
                String s = String.valueOf(v);
                Color fg = AMBER;
                Color bg = AMBER_SOFT;
                if (s.equalsIgnoreCase("Income") || s.equalsIgnoreCase("ON TRACK")) {
                    fg = GREEN;
                    bg = GREEN_SOFT;
                } else if (s.equalsIgnoreCase("Expense") || s.equalsIgnoreCase("OVERSPENT")) {
                    fg = RED;
                    bg = RED_SOFT;
                }
                JPanel holder = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 12, 0));
                holder.setOpaque(true);
                holder.setBackground(sel ? PRIMARY_SOFT : Color.WHITE);
                JLabel pill = pill(s, fg, bg);
                JPanel inner = new JPanel(new java.awt.GridBagLayout());
                inner.setOpaque(false);
                inner.add(pill);
                holder.setLayout(new java.awt.GridBagLayout());
                java.awt.GridBagConstraints gc = new java.awt.GridBagConstraints();
                gc.insets = new Insets(0, 12, 0, 0);
                holder.add(pill, gc);
                java.awt.GridBagConstraints fill = new java.awt.GridBagConstraints();
                fill.gridx = 1;
                fill.weightx = 1;
                holder.add(Box.createHorizontalGlue(), fill);
                return holder;
            }
        });
    }

    /** Sets the width of each column, left to right. */
    public static void widths(JTable table, int[] widths) {
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
            table.getColumnModel().getColumn(i).setMinWidth(Math.min(widths[i], 60));
        }
    }

    public static JScrollPane scroll(Component view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBorder(new LineBorder(BORDER, 1, true));
        sp.getViewport().setBackground(Color.WHITE);
        sp.getVerticalScrollBar().setUI(new SlimScrollBarUI());
        sp.getHorizontalScrollBar().setUI(new SlimScrollBarUI());
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    // ----- dialogs -----
    public static void showError(Component parent, String title, String message) {
        showDialog(parent, title, message, RED, false);
    }

    public static void showInfo(Component parent, String title, String message) {
        showDialog(parent, title, message, PRIMARY, false);
    }

    public static boolean showConfirm(Component parent, String title, String message) {
        return showDialog(parent, title, message, PRIMARY, true);
    }

    private static boolean showDialog(Component parent, String title, String message,
            Color accent, boolean confirm) {
        Window owner = parent == null ? null : javax.swing.SwingUtilities.getWindowAncestor(parent);
        if (owner == null && parent instanceof Window) {
            owner = (Window) parent;
        }
        final JDialog dialog = new JDialog(owner, title, JDialog.DEFAULT_MODALITY_TYPE);
        final boolean[] result = {false};

        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(BG);
        outer.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel card = card();
        card.setLayout(new BorderLayout(0, 14));
        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(labelLeft(title, H3, accent));
        top.add(Box.createVerticalStrut(8));
        top.add(wrapped(message, BODY, TEXT, 340));
        card.add(top, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        if (confirm) {
            JButton no = softButton("Cancel");
            no.addActionListener(e -> dialog.dispose());
            buttons.add(no);
        }
        JButton ok = confirm ? dangerButton("Confirm") : primaryButton("OK");
        ok.addActionListener(e -> {
            result[0] = true;
            dialog.dispose();
        });
        buttons.add(ok);
        card.add(buttons, BorderLayout.SOUTH);

        outer.add(card, BorderLayout.CENTER);
        dialog.setContentPane(outer);
        dialog.getRootPane().setDefaultButton(ok);
        dialog.pack();
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
        return result[0];
    }

    // ----- reusable components -----

    /** Rounded panel with fill and thin border. */
    public static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color fill;
        private final Color border;

        public RoundedPanel(int radius, Color fill, Color border) {
            this.radius = radius;
            this.fill = fill;
            this.border = border;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            applyRendering(g2);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.setColor(border);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Flat rounded button with hover colour. */
    public static class FlatButton extends JButton {
        private final Color normal;
        private final Color hover;
        private final Color border;
        private boolean over;

        FlatButton(String text, Color normal, Color hover, Color fg, Color border) {
            super(text);
            this.normal = normal;
            this.hover = hover;
            this.border = border;
            setForeground(fg);
            setFont(BOLD);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setBorder(new EmptyBorder(10, 20, 10, 20));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    over = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    over = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            applyRendering(g2);
            g2.setColor(over ? hover : normal);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            g2.setColor(border);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Thin rounded progress bar: ratio 0..1 filled in purple, red when over 100%. */
    public static class UsageBar extends JComponent {
        private double ratio;

        public UsageBar() {
            setPreferredSize(new Dimension(100, 10));
            setMinimumSize(new Dimension(20, 10));
        }

        public void setRatio(double ratio) {
            this.ratio = ratio;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            applyRendering(g2);
            int h = getHeight();
            g2.setColor(PRIMARY_SOFT);
            g2.fillRoundRect(0, 0, getWidth(), h, h, h);
            double r = Math.max(0, Math.min(1, ratio));
            int fill = (int) Math.round(r * getWidth());
            if (fill > 0) {
                g2.setColor(ratio > 1.0 ? RED : (ratio > 0.8 ? AMBER : PRIMARY));
                g2.fillRoundRect(0, 0, Math.max(h, fill), h, h, h);
            }
            g2.dispose();
        }
    }

    /** Vertical box that keeps the width of its scroll pane (for lists of rows). */
    public static class ScrollList extends JPanel implements Scrollable {
        public ScrollList() {
            setOpaque(false);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(java.awt.Rectangle r, int o, int d) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(java.awt.Rectangle r, int o, int d) {
            return 64;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    private static class SlimScrollBarUI extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            thumbColor = new Color(0xD3C9F5);
            trackColor = Color.WHITE;
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return zero();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return zero();
        }

        private JButton zero() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            return b;
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, java.awt.Rectangle r) {
            Graphics2D g2 = (Graphics2D) g.create();
            applyRendering(g2);
            g2.setColor(thumbColor);
            g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8);
            g2.dispose();
        }
    }
}
