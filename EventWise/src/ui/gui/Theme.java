package ui.gui;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.ComboPopup;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;
import java.text.DecimalFormat;

/**
 * Shared colours, fonts, and crisp SaaS UI helpers (GUI only, no business logic).
 */
public class Theme {
    // ---- purple & warm beige palette ----
    public static final Color PRIMARY = new Color(0x8B5CF6);       // violet 500
    public static final Color PRIMARY_DARK = new Color(0x7C3AED);  // violet 600
    public static final Color PRIMARY_SOFT = new Color(0xF3E8FF);  // violet 100
    public static final Color HEADER_BG = new Color(0xDDA9F5);     // saturated lavender (top bar)
    public static final Color DARK = new Color(0x0F172A);          // slate 900
    public static final Color DARK_HOVER = new Color(0x1E293B);    // slate 800
    public static final Color BG = new Color(0xF6F1E7);            // warm beige canvas
    public static final Color SURFACE = new Color(0xEFE9DD);       // warm inset
    public static final Color CARD = Color.WHITE;
    public static final Color BORDER = new Color(0xE5DFD2);        // warm border
    public static final Color BORDER_STRONG = new Color(0xD3CBBA); // warm strong border

    public static final Color PINK = new Color(0xDB2777);          // pink 600 (delete)
    public static final Color PINK_SOFT = new Color(0xFCE7F3);     // pink 100

    public static final Color GREEN = new Color(0x15803D);         // green 700
    public static final Color GREEN_SOFT = new Color(0xDCFCE7);    // green 100
    public static final Color GREEN_BORDER = new Color(0xBBF7D0);  // green 200
    public static final Color RED = new Color(0xDC2626);           // red 600
    public static final Color RED_SOFT = new Color(0xFEE2E2);      // red 100
    public static final Color RED_BORDER = new Color(0xFECACA);    // red 200
    public static final Color AMBER = new Color(0xB45309);         // amber 700
    public static final Color AMBER_SOFT = new Color(0xFEF3C7);    // amber 100
    public static final Color AMBER_BORDER = new Color(0xFDE68A);  // amber 200
    public static final Color BLUE = new Color(0x2563EB);          // blue 600
    public static final Color BLUE_SOFT = new Color(0xEFF6FF);     // blue 50
    public static final Color PURPLE = new Color(0x7C3AED);        // violet 600
    public static final Color PURPLE_SOFT = new Color(0xF3E8FF);   // violet 100

    public static final Color TEXT = new Color(0x0F172A);          // slate 900
    public static final Color TEXT_SECONDARY = new Color(0x475569);// slate 600
    public static final Color MUTED = new Color(0x64748B);         // slate 500
    public static final Color SUBTLE = new Color(0x94A3B8);        // slate 400

    public static final Font HERO = new Font("SansSerif", Font.BOLD, 22);
    public static final Font TITLE = new Font("SansSerif", Font.BOLD, 18);
    public static final Font HEADING = new Font("SansSerif", Font.BOLD, 15);
    public static final Font SUBHEADING = new Font("SansSerif", Font.BOLD, 13);
    public static final Font BODY = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font BOLD = new Font("SansSerif", Font.BOLD, 13);
    public static final Font SMALL = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font SMALL_BOLD = new Font("SansSerif", Font.BOLD, 12);
    public static final Font CAPTION = new Font("SansSerif", Font.PLAIN, 11);
    public static final Font BIG = new Font("SansSerif", Font.BOLD, 22);
    public static final Font MONO = new Font("Monospaced", Font.PLAIN, 12);

    public static final int CORNER = 14;

    private static final DecimalFormat MONEY = new DecimalFormat("#,##0.00");

    public static String money(double v) {
        return (v < 0 ? "-RM " : "RM ") + MONEY.format(Math.abs(v));
    }

    public static String signedMoney(double v) {
        if (v > 0) return "+RM " + MONEY.format(v);
        if (v < 0) return "-RM " + MONEY.format(Math.abs(v));
        return "RM 0.00";
    }

    public static String eventCode(int id) {
        return String.format("E%03d", id);
    }

    public static JLabel label(String text, Font f, Color c) {
        JLabel l = new JLabel(text);
        l.setFont(f);
        l.setForeground(c);
        return l;
    }

    /** Crisp white rounded card with subtle shadow and 1px border. */
    public static JPanel card() {
        return card(CARD, BORDER, CORNER, new Insets(16, 18, 16, 18));
    }

    public static JPanel card(Color fill) {
        return card(fill, BORDER, CORNER, new Insets(16, 18, 16, 18));
    }

    public static JPanel card(Color fill, Color border, int radius, Insets padding) {
        JPanel p = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Object gObj = getClientProperty("pastel.glow");
                float glow = gObj instanceof Float ? (Float) gObj : 0f;
                Object selObj = getClientProperty("card.selected");
                boolean selected = Boolean.TRUE.equals(selObj);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                // subtle drop shadow
                g2.setColor(new Color(15, 23, 42, Math.round(10 + 14 * glow)));
                g2.fillRoundRect(1, 3, w - 3, h - 4, radius, radius);
                // fill
                g2.setColor(fill);
                g2.fillRoundRect(0, 0, w - 2, h - 3, radius, radius);
                // border
                Color bCol = selected ? PRIMARY : (glow > 0.01f ? lerp(border, PRIMARY, glow) : border);
                g2.setStroke(new BasicStroke(selected ? 1.8f : 1.0f));
                g2.setColor(bCol);
                g2.drawRoundRect(0, 0, w - 2, h - 3, radius, radius);
                g2.dispose();
            }
        };
        p.setBackground(fill);
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(padding.top, padding.left, padding.bottom + 2, padding.right + 1));
        return p;
    }

    /** Rounded status/type pill badge. */
    public static JLabel pill(String text, Color fg, Color bg) {
        return pill(text, fg, bg, null);
    }

    public static JLabel pill(String text, Color fg, Color bg, Color border) {
        JLabel l = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                if (border != null) {
                    g2.setColor(border);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        l.setOpaque(false);
        l.setBackground(bg);
        l.setForeground(fg);
        l.setFont(new Font("SansSerif", Font.BOLD, 11));
        l.setHorizontalAlignment(SwingConstants.CENTER);
        l.setBorder(new EmptyBorder(4, 10, 4, 10));
        return l;
    }

    /** Pill for a backend budget status ("OK", "WARNING", "CRITICAL", "OVER") or category status ("OK", "NEAR", "OVER"). */
    public static JLabel statusPill(String status) {
        switch (status) {
            case "OVER":     return pill("OVER", RED, RED_SOFT);
            case "CRITICAL": return pill("CRITICAL", RED, RED_SOFT);
            case "WARNING":  return pill("WARNING", AMBER, AMBER_SOFT);
            case "NEAR":     return pill("NEAR", AMBER, AMBER_SOFT);
            default:         return pill("OK", GREEN, GREEN_SOFT);
        }
    }

    /** Pill with a small colored status dot on the left. */
    public static JPanel dotPill(String text, Color dotColor, Color fg, Color bg, Color border) {        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.setColor(border);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(5, 11, 5, 11));
        JComponent dot = new JComponent() {
            @Override public Dimension getPreferredSize() { return new Dimension(8, 8); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(dotColor);
                g2.fillOval(0, 0, 8, 8);
                g2.dispose();
            }
        };
        JLabel l = label(text, SMALL_BOLD, fg);
        p.add(dot);
        p.add(l);
        return p;
    }

    /** Creates a styled rounded text field with placeholder support. */
    public static JTextField textField(String placeholder) {
        JTextField f = new JTextField() {
            private boolean focused = false;
            {
                addFocusListener(new FocusAdapter() {
                    @Override public void focusGained(FocusEvent e) { focused = true; repaint(); }
                    @Override public void focusLost(FocusEvent e) { focused = false; repaint(); }
                });
            }
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isEnabled() ? Color.WHITE : SURFACE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
                if (getText().isEmpty() && placeholder != null && !placeholder.isEmpty()) {
                    Graphics2D gp = (Graphics2D) g.create();
                    gp.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    gp.setColor(SUBTLE);
                    gp.setFont(getFont());
                    Insets ins = getInsets();
                    FontMetrics fm = gp.getFontMetrics();
                    int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                    gp.drawString(placeholder, ins.left, y);
                    gp.dispose();
                }
            }
            @Override
            protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(focused ? PRIMARY : BORDER_STRONG);
                g2.setStroke(new BasicStroke(focused ? 1.5f : 1.0f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
            }
        };
        f.setOpaque(false);
        f.setFont(BODY);
        f.setForeground(TEXT);
        f.setCaretColor(PRIMARY);
        f.setBorder(new EmptyBorder(8, 12, 8, 12));
        f.setPreferredSize(new Dimension(180, 38));
        return f;
    }

    /** Creates a text field with a subtle left prefix/icon inside the rounded input box (e.g. "RM" or search icon). */
    public static JPanel prefixedField(JTextField field, String prefixText, Icon leftIcon) {
        JPanel wrap = new JPanel(new BorderLayout(8, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.setColor(field.hasFocus() ? PRIMARY : BORDER_STRONG);
                g2.setStroke(new BasicStroke(field.hasFocus() ? 1.5f : 1.0f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
            }
        };
        wrap.setOpaque(false);
        wrap.setBorder(new EmptyBorder(0, 12, 0, 10));
        wrap.setPreferredSize(new Dimension(200, 38));
        if (leftIcon != null) {
            JLabel il = new JLabel(leftIcon);
            wrap.add(il, BorderLayout.WEST);
        } else if (prefixText != null) {
            JLabel pl = label(prefixText, SMALL_BOLD, MUTED);
            wrap.add(pl, BorderLayout.WEST);
        }
        field.setBorder(new EmptyBorder(7, 2, 7, 2));
        field.setOpaque(false);
        // replace paintComponent/paintBorder via wrapper by using plain JTextField or custom placeholder
        field.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { wrap.repaint(); }
            @Override public void focusLost(FocusEvent e) { wrap.repaint(); }
        });
        wrap.add(field, BorderLayout.CENTER);
        return wrap;
    }

    /** Styles a JComboBox cleanly without Metal L&F clutter. */
    @SuppressWarnings("unchecked")
    public static <T> void styleCombo(JComboBox<T> cb) {
        cb.setFont(BODY);
        cb.setForeground(TEXT);
        cb.setBackground(Color.WHITE);
        cb.setOpaque(false);
        cb.setPreferredSize(new Dimension(180, 38));
        cb.setUI(new ModernComboBoxUI());
        cb.setBorder(new EmptyBorder(2, 8, 2, 6));
        cb.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                l.setFont(BODY);
                l.setBorder(new EmptyBorder(6, 10, 6, 10));
                if (index >= 0) {
                    l.setBackground(isSelected ? PRIMARY_SOFT : Color.WHITE);
                    l.setForeground(isSelected ? PRIMARY_DARK : TEXT);
                } else {
                    l.setOpaque(false);
                    l.setForeground(TEXT);
                }
                return l;
            }
        });
    }

    /** A caption above a component, stacked vertically. */
    public static JPanel labeled(String caption, JComponent c) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel l = label(caption, SMALL_BOLD, TEXT_SECONDARY);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(l);
        p.add(Box.createVerticalStrut(6));
        p.add(c);
        return p;
    }

    public static Color lerp(Color a, Color b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        return new Color(
                Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
                Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    /** Modern clean SaaS table style matching the video. */
    public static void styleTable(JTable t) {
        t.setRowHeight(42);
        t.setFont(BODY);
        t.setForeground(TEXT);
        t.setGridColor(Theme.SURFACE);
        t.setShowVerticalLines(false);
        t.setShowHorizontalLines(true);
        t.setFillsViewportHeight(true);
        t.setSelectionBackground(PRIMARY_SOFT);
        t.setSelectionForeground(TEXT);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setOpaque(false);
        for (int i = 0; i < t.getColumnCount(); i++) {
            t.getColumnModel().getColumn(i).setCellRenderer(new ModernCellRenderer(SwingConstants.LEFT));
        }
        ModernHeaderRenderer def = new ModernHeaderRenderer(SwingConstants.LEFT);
        t.getTableHeader().setDefaultRenderer(def);
        t.getTableHeader().setPreferredSize(new Dimension(100, 38));
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setOpaque(false);
        t.getTableHeader().setBackground(BG);
    }

    public static DefaultTableCellRenderer headerRenderer(int alignment) {
        return new ModernHeaderRenderer(alignment);
    }

    public static void align(JTable t, int col, int alignment) {
        t.getColumnModel().getColumn(col).setCellRenderer(new ModernCellRenderer(alignment));
        t.getColumnModel().getColumn(col).setHeaderRenderer(headerRenderer(alignment));
    }

    public static void rightAlign(JTable t, int col) {
        align(t, col, SwingConstants.RIGHT);
    }

    public static JScrollPane scrollPane(Component view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        sp.getVerticalScrollBar().setUnitIncrement(16);
        sp.getHorizontalScrollBar().setUI(new ModernScrollBarUI());
        return sp;
    }

    /** Vertical-only scroll pane whose child stretches to match the viewport width (no horizontal overflow). */
    public static JScrollPane verticalScrollPane(JComponent content) {
        ScrollablePanel wrap = new ScrollablePanel(content);
        JScrollPane sp = scrollPane(wrap);
        sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        return sp;
    }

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
                g2.setClip(new RoundRectangle2D.Float(1, 1, getWidth() - 2, getHeight() - 2, CORNER, CORNER));
                super.paintChildren(g2);
                g2.dispose();
            }
        };
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.setBorder(null);
        sp.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    /** Shows a custom exception dialog in the app's style. */
    public static void showError(Component parent, Exception ex) {
        showError(parent, ex.getMessage());
    }

    /** Shows a styled error dialog with the standard app aesthetic. */
    public static void showError(Component parent, String message) {
        showDialog(parent, Icons.Kind.ERROR, Theme.RED, Theme.RED_SOFT, "Something went wrong", message,
                new String[]{"OK"});
    }

    /** Shows a styled info dialog: returns the index of the clicked button. */
    public static int showInfo(Component parent, String title, String message, String... buttons) {
        return showDialog(parent, Icons.Kind.CHECK, Theme.GREEN, Theme.GREEN_SOFT, title, message, buttons);
    }

    /** Shows a styled warning dialog: returns the index of the clicked button. */
    public static int showWarning(Component parent, String title, String message, String... buttons) {
        return showDialog(parent, Icons.Kind.ALERT, Theme.AMBER, Theme.AMBER_SOFT, title, message, buttons);
    }

    /** Shows a styled confirm (danger) dialog: returns the index of the clicked button. */
    public static int showDanger(Component parent, String title, String message, String... buttons) {
        return showDialog(parent, Icons.Kind.ALERT, Theme.RED, Theme.RED_SOFT, title, message, buttons);
    }

    /**
     * Builds the app-styled modal dialog: rounded white card, colored icon badge,
     * title + message, and FlatButton actions (primary = first button).
     * Returns the index of the clicked button (0 = first/primary).
     */
    private static int showDialog(Component parent, Icons.Kind iconKind, Color accent, Color accentSoft,
                                  String title, String message, String... buttons) {
        String[] labels = buttons.length > 0 ? buttons : new String[]{"OK"};
        final int[] answer = {-1};

        JDialog dialog = new JDialog((Frame) null, true);
        dialog.setUndecorated(true);
        dialog.setBackground(new Color(0, 0, 0, 0));
        dialog.setModal(true);
        if (parent != null) {
            Window owner = SwingUtilities.getWindowAncestor(parent);
            dialog.setLocationRelativeTo(owner);
        } else {
            dialog.setLocationRelativeTo(null);
        }

        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(15, 23, 42, 28));
                g2.fillRoundRect(2, 4, getWidth() - 4, getHeight() - 4, CORNER, CORNER);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 3, getHeight() - 5, CORNER, CORNER);
                g2.setColor(BORDER_STRONG);
                g2.drawRoundRect(0, 0, getWidth() - 3, getHeight() - 5, CORNER, CORNER);
                g2.dispose();
            }
        };
        card.setBackground(Color.WHITE);
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(20, 22, 18, 22));
        card.setLayout(new BorderLayout(0, 14));

        // header row: icon badge + title + close
        JPanel header = new JPanel(new BorderLayout(14, 0));
        header.setOpaque(false);
        header.add(Icons.badge(iconKind, 40, 18, accent, accentSoft, 12), BorderLayout.WEST);
        header.add(label(title, HEADING, TEXT), BorderLayout.CENTER);

        JPanel closeWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        closeWrap.setOpaque(false);
        JLabel closeBtn = new JLabel(Icons.of(Icons.Kind.CLOSE, 14, MUTED)) {
            @Override public Dimension getPreferredSize() { return new Dimension(26, 26); }
        };
        closeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        closeBtn.setHorizontalAlignment(SwingConstants.CENTER);
        closeBtn.setToolTipText("Close");
        closeBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) { answer[0] = -1; dialog.dispose(); }
            @Override public void mouseEntered(java.awt.event.MouseEvent e) { closeBtn.setForeground(PRIMARY); }
            @Override public void mouseExited(java.awt.event.MouseEvent e) { closeBtn.setForeground(MUTED); }
        });
        closeWrap.add(closeBtn);
        header.add(closeWrap, BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);

        // message
        JTextArea msg = new JTextArea(message) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(SURFACE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        msg.setEditable(false);
        msg.setLineWrap(true);
        msg.setWrapStyleWord(true);
        msg.setFont(BODY);
        msg.setForeground(TEXT_SECONDARY);
        msg.setBackground(SURFACE);
        msg.setBorder(new EmptyBorder(10, 12, 10, 12));
        msg.setOpaque(false);
        card.add(msg, BorderLayout.CENTER);

        // buttons: first = primary fill, others = outline
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            FlatButton btn = i == 0
                    ? FlatButton.primary(labels[i])
                    : FlatButton.outline(labels[i]);
            if (accent != Theme.RED) { /* primary purple fits non-danger dialogs */ }
            btn.addActionListener(e -> { answer[0] = idx; dialog.dispose(); });
            actions.add(btn);
        }
        card.add(actions, BorderLayout.SOUTH);

        dialog.setContentPane(card);
        dialog.pack();
        int msgWidth = Math.max(360, dialog.getPreferredSize().width);
        dialog.setSize(Math.min(msgWidth, 560), dialog.getPreferredSize().height);
        dialog.setLocationRelativeTo(parent != null ? SwingUtilities.getWindowAncestor(parent) : null);
        dialog.setVisible(true);
        return answer[0];
    }
}

class ScrollablePanel extends JPanel implements Scrollable {
    ScrollablePanel(JComponent content) {
        super(new BorderLayout());
        setOpaque(false);
        add(content, BorderLayout.NORTH);
    }

    @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
    @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 16; }
    @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return 64; }
    @Override public boolean getScrollableTracksViewportWidth() { return true; }
    @Override public boolean getScrollableTracksViewportHeight() { return false; }
}

class ModernHeaderRenderer extends DefaultTableCellRenderer {
    ModernHeaderRenderer(int alignment) {
        setHorizontalAlignment(alignment);
        setForeground(Theme.MUTED);
        setFont(Theme.SMALL_BOLD);
        setBorder(new EmptyBorder(0, 12, 0, 12));
        setOpaque(false);
    }

    @Override
    public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                   boolean focus, int r, int c) {
        super.getTableCellRendererComponent(t, v, sel, focus, r, c);
        setForeground(Theme.MUTED);
        setFont(Theme.SMALL_BOLD);
        setBackground(Theme.BG);
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        g.setColor(Theme.BG);
        g.fillRect(0, 0, getWidth(), getHeight());
        g.setColor(Theme.BORDER);
        g.fillRect(0, getHeight() - 1, getWidth(), 1);
        super.paintComponent(g);
    }
}

class ModernCellRenderer extends DefaultTableCellRenderer {
    private boolean selected;

    ModernCellRenderer(int alignment) {
        setHorizontalAlignment(alignment);
    }

    @Override
    public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                   boolean focus, int r, int c) {
        super.getTableCellRendererComponent(t, v, sel, focus, r, c);
        selected = sel;
        setOpaque(false);
        setFont(Theme.BODY);
        setForeground(Theme.TEXT);
        setBorder(new EmptyBorder(0, 12, 0, 12));
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (selected) {
            g.setColor(Theme.PRIMARY_SOFT);
            g.fillRect(0, 0, getWidth(), getHeight());
        } else {
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, getWidth(), getHeight());
        }
        g.setColor(Theme.SURFACE);
        g.fillRect(0, getHeight() - 1, getWidth(), 1);
        super.paintComponent(g);
    }
}

class ModernComboBoxUI extends BasicComboBoxUI {
    @Override
    protected JButton createArrowButton() {
        JButton b = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.MUTED);
                g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int cx = getWidth() / 2;
                int cy = getHeight() / 2;
                g2.drawPolyline(new int[]{cx - 4, cx, cx + 4}, new int[]{cy - 2, cy + 2, cy - 2}, 3);
                g2.dispose();
            }
        };
        b.setBorder(BorderFactory.createEmptyBorder());
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        return b;
    }

    @Override
    public void paint(Graphics g, JComponent c) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(c.isEnabled() ? Color.WHITE : Theme.SURFACE);
        g2.fillRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 10, 10);
        g2.setColor(c.hasFocus() ? Theme.PRIMARY : Theme.BORDER_STRONG);
        g2.drawRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 10, 10);
        g2.dispose();
        super.paint(g, c);
    }

    @Override
    public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
        // do not paint default Metal selection box
    }

    @Override
    protected ComboPopup createPopup() {
        BasicComboPopup popup = new BasicComboPopup(comboBox) {
            @Override
            protected JScrollPane createScroller() {
                JScrollPane sp = super.createScroller();
                sp.getVerticalScrollBar().setUI(new ModernScrollBarUI());
                return sp;
            }
        };
        popup.setBorder(new LineBorder(Theme.BORDER_STRONG, 1, true));
        return popup;
    }
}

class ModernScrollBarUI extends BasicScrollBarUI {
    @Override protected JButton createDecreaseButton(int o) { return zero(); }
    @Override protected JButton createIncreaseButton(int o) { return zero(); }

    @Override
    protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
        if (r.isEmpty() || !scrollbar.isEnabled()) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(0xD6CFC2));
        g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 6, 6);
        g2.dispose();
    }

    @Override
    protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
        // transparent track
    }

    private JButton zero() {
        JButton b = new JButton();
        b.setPreferredSize(new Dimension(0, 0));
        b.setMinimumSize(new Dimension(0, 0));
        b.setMaximumSize(new Dimension(0, 0));
        return b;
    }
}
