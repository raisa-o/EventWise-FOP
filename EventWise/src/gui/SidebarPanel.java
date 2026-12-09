package gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Collapsible left navigation sidebar matching the modern EventWise layout.
 */
public class SidebarPanel extends JPanel {
    private static final int EXPANDED_WIDTH = 240;
    private static final int COLLAPSED_WIDTH = 72;

    private final Consumer<String> onNavigate;
    private final List<NavItem> items = new ArrayList<>();
    private final JPanel brandTextPanel = new JPanel();
    private final JLabel brandIcon = Icons.brandBadge(34);
    private final JButton collapseBtn = new JButton();
    private final JPanel headerRow = new JPanel(new BorderLayout(10, 0));
    private final JPanel navList = new JPanel();

    private String activeKey = "dashboard";
    private boolean collapsed = false;
    private int currentWidth = EXPANDED_WIDTH;
    private Timer animTimer;
    private int advisorBadgeCount = 0;

    public SidebarPanel(Consumer<String> onNavigate) {
        this.onNavigate = onNavigate;
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(EXPANDED_WIDTH, 100));
        setMinimumSize(new Dimension(COLLAPSED_WIDTH, 100));
        setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.BORDER));

        // ---- Top Brand + Collapse Toggle (height matches the main header bar) ----
        headerRow.setOpaque(false);
        headerRow.setPreferredSize(new Dimension(0, 72));
        headerRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));
        headerRow.setBorder(new EmptyBorder(0, 14, 0, 12));

        brandTextPanel.setOpaque(false);
        brandTextPanel.setLayout(new BoxLayout(brandTextPanel, BoxLayout.Y_AXIS));
        JLabel title = Theme.label("EventWise", new Font("SansSerif", Font.BOLD, 15), Theme.TEXT);
        JLabel sub = Theme.label("Smart Event Budget", Theme.CAPTION, Theme.MUTED);
        brandTextPanel.add(title);
        brandTextPanel.add(Box.createVerticalStrut(1));
        brandTextPanel.add(sub);

        JPanel brandLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0)) {
            @Override public Dimension getMaximumSize() { return new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE); }
        };
        brandLeft.setOpaque(false);
        brandLeft.add(brandIcon);
        brandLeft.add(brandTextPanel);

        styleToggleBtn(collapseBtn);
        collapseBtn.addActionListener(e -> toggleCollapsed());

        // Center the brand block vertically within the 72px row
        headerRow.add(Box.createGlue(), BorderLayout.NORTH);
        headerRow.add(brandLeft, BorderLayout.CENTER);
        headerRow.add(Box.createGlue(), BorderLayout.SOUTH);
        headerRow.add(collapseBtn, BorderLayout.EAST);

        JPanel topWrap = new JPanel(new BorderLayout());
        topWrap.setOpaque(false);
        topWrap.add(headerRow, BorderLayout.CENTER);
        topWrap.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER));
        add(topWrap, BorderLayout.NORTH);

        // ---- Nav Items ----
        navList.setOpaque(false);
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));
        navList.setBorder(new EmptyBorder(14, 10, 14, 10));

        addNav("dashboard", "Dashboard", Icons.Kind.DASHBOARD, false);
        addNav("events", "My Events", Icons.Kind.EVENTS, false);
        addNav("transactions", "Transactions", Icons.Kind.TRANSACTIONS, false);
        addNav("overview", "Financial Overview", Icons.Kind.OVERVIEW, false);
        addNav("advisor", "AI Budget Advisor", Icons.Kind.ADVISOR, true);
        addNav("data", "Data Management", Icons.Kind.DATA, false);

        JPanel navHolder = new JPanel(new BorderLayout());
        navHolder.setOpaque(false);
        navHolder.add(navList, BorderLayout.NORTH);
        add(navHolder, BorderLayout.CENTER);

        updateCollapsedVisuals();
    }

    private void styleToggleBtn(JButton btn) {
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(30, 30));
        btn.setIcon(Icons.of(Icons.Kind.SIDEBAR_COLLAPSE, 16, Theme.MUTED));
        btn.setToolTipText("Collapse sidebar");
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                btn.setIcon(Icons.of(collapsed ? Icons.Kind.SIDEBAR_EXPAND : Icons.Kind.SIDEBAR_COLLAPSE, 16, Theme.TEXT));
            }
            @Override public void mouseExited(MouseEvent e) {
                btn.setIcon(Icons.of(collapsed ? Icons.Kind.SIDEBAR_EXPAND : Icons.Kind.SIDEBAR_COLLAPSE, 16, Theme.MUTED));
            }
        });
    }

    private void addNav(String key, String label, Icons.Kind iconKind, boolean hasBadge) {
        NavItem item = new NavItem(key, label, iconKind, hasBadge);
        items.add(item);
        navList.add(item);
        navList.add(Box.createVerticalStrut(4));
    }

    public void setActiveKey(String key) {
        this.activeKey = key;
        for (NavItem item : items) {
            item.repaint();
        }
    }

    public void setAdvisorBadgeCount(int count) {
        this.advisorBadgeCount = Math.max(0, count);
        for (NavItem item : items) {
            if (item.hasBadge) item.repaint();
        }
    }

    public boolean isCollapsed() {
        return collapsed;
    }

    public void toggleCollapsed() {
        setCollapsed(!collapsed);
    }

    public void setCollapsed(boolean collapse) {
        if (this.collapsed == collapse) return;
        this.collapsed = collapse;
        updateCollapsedVisuals();

        final int target = collapsed ? COLLAPSED_WIDTH : EXPANDED_WIDTH;
        if (animTimer != null) animTimer.stop();
        animTimer = new Timer(12, e -> {
            int diff = target - currentWidth;
            if (Math.abs(diff) <= 4) {
                currentWidth = target;
                setPreferredSize(new Dimension(currentWidth, 100));
                revalidate();
                if (getParent() != null) getParent().revalidate();
                ((Timer) e.getSource()).stop();
            } else {
                currentWidth += (int) Math.signum(diff) * Math.max(4, Math.abs(diff) / 3);
                setPreferredSize(new Dimension(currentWidth, 100));
                revalidate();
                if (getParent() != null) getParent().revalidate();
            }
        });
        animTimer.start();
    }

    private void updateCollapsedVisuals() {
        brandTextPanel.setVisible(!collapsed);
        brandIcon.setVisible(!collapsed);
        if (collapsed) {
            headerRow.setBorder(new EmptyBorder(16, 12, 14, 12));
            headerRow.removeAll();
            headerRow.add(collapseBtn, BorderLayout.CENTER);
            collapseBtn.setIcon(Icons.of(Icons.Kind.SIDEBAR_EXPAND, 18, Theme.PRIMARY));
            collapseBtn.setToolTipText("Expand sidebar");
        } else {
            headerRow.setBorder(new EmptyBorder(16, 14, 14, 10));
            headerRow.removeAll();
            JPanel brandLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
            brandLeft.setOpaque(false);
            brandLeft.add(brandIcon);
            brandLeft.add(brandTextPanel);
            headerRow.add(brandLeft, BorderLayout.CENTER);
            headerRow.add(collapseBtn, BorderLayout.EAST);
            collapseBtn.setIcon(Icons.of(Icons.Kind.SIDEBAR_COLLAPSE, 16, Theme.MUTED));
            collapseBtn.setToolTipText("Collapse sidebar");
        }
        for (NavItem item : items) {
            item.setToolTipText(collapsed ? item.labelText : null);
            item.repaint();
        }
        headerRow.revalidate();
        headerRow.repaint();
    }

    private final class NavItem extends JPanel {
        final String key;
        final String labelText;
        final Icons.Kind iconKind;
        final boolean hasBadge;
        private boolean hovered = false;

        NavItem(String key, String labelText, Icons.Kind iconKind, boolean hasBadge) {
            this.key = key;
            this.labelText = labelText;
            this.iconKind = iconKind;
            this.hasBadge = hasBadge;
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            setPreferredSize(new Dimension(210, 42));
            setMinimumSize(new Dimension(44, 42));

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
                @Override public void mousePressed(MouseEvent e) {
                    setActiveKey(key);
                    onNavigate.accept(key);
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            boolean active = key.equals(activeKey);

            if (active) {
                g2.setColor(Theme.PRIMARY_SOFT);
                g2.fillRoundRect(0, 1, w, h - 2, 10, 10);
            } else if (hovered) {
                g2.setColor(Theme.SURFACE);
                g2.fillRoundRect(0, 1, w, h - 2, 10, 10);
            }

            Color fg = active ? Theme.PRIMARY : Theme.TEXT_SECONDARY;
            Icon icon = Icons.of(iconKind, 18, active ? Theme.PRIMARY : Theme.MUTED);

            if (collapsed) {
                int ix = (w - icon.getIconWidth()) / 2;
                int iy = (h - icon.getIconHeight()) / 2;
                icon.paintIcon(this, g2, ix, iy);
                if (hasBadge && advisorBadgeCount > 0) {
                    g2.setColor(Theme.DARK);
                    g2.fillOval(ix + 12, iy - 2, 8, 8);
                }
            } else {
                int ix = 14;
                int iy = (h - icon.getIconHeight()) / 2;
                icon.paintIcon(this, g2, ix, iy);

                g2.setColor(fg);
                g2.setFont(active ? Theme.SMALL_BOLD : new Font("SansSerif", Font.PLAIN, 13));
                FontMetrics fm = g2.getFontMetrics();
                int ty = (h + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(labelText, ix + 28, ty);

                if (hasBadge && advisorBadgeCount > 0) {
                    String bText = String.valueOf(advisorBadgeCount);
                    g2.setFont(new Font("SansSerif", Font.BOLD, 11));
                    FontMetrics bfm = g2.getFontMetrics();
                    int bw = Math.max(20, bfm.stringWidth(bText) + 12);
                    int bh = 20;
                    int bx = w - bw - 10;
                    int by = (h - bh) / 2;
                    g2.setColor(Theme.DARK);
                    g2.fillRoundRect(bx, by, bw, bh, bh, bh);
                    g2.setColor(Color.WHITE);
                    g2.drawString(bText, bx + (bw - bfm.stringWidth(bText)) / 2,
                            by + (bh + bfm.getAscent() - bfm.getDescent()) / 2);
                }
            }
            g2.dispose();
        }
    }
}
