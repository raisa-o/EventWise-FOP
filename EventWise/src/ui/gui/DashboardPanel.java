package ui.gui;

import ui.exception.EventNotFoundException;
import ui.model.BudgetEntry;
import ui.model.Event;
import ui.service.EventManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Dashboard view ("Student Event Budget Pulse"): 4 KPI cards, Budget Advisor Alerts, and Recent Transactions.
 */
public class DashboardPanel extends GradientPanel {
    private final MainFrame frame;
    private final EventManager manager;

    private final FX.CountUpLabel allocatedVal = new FX.CountUpLabel(Theme.BIG, Theme.TEXT, Theme.TEXT);
    private final FX.CountUpLabel incomeVal = new FX.CountUpLabel(Theme.BIG, Theme.TEXT, Theme.TEXT);
    private final FX.CountUpLabel expensesVal = new FX.CountUpLabel(Theme.BIG, Theme.RED, Theme.RED);
    private final FX.CountUpLabel remainingVal = new FX.CountUpLabel(Theme.BIG, Theme.TEXT, Theme.RED);

    private final JLabel allocatedSub = Theme.label("Approved across 0 student events", Theme.CAPTION, Theme.MUTED);
    private final JLabel incomeSub = Theme.label("Tickets, merch & club sponsors", Theme.CAPTION, Theme.MUTED);
    private final JLabel expensesSub = Theme.label("0.0% of total available funds", Theme.CAPTION, Theme.MUTED);
    private final JLabel remainingSub = Theme.label("Available for upcoming outlays", Theme.CAPTION, Theme.MUTED);

    private final JPanel alertsList = new JPanel();
    private final DefaultTableModel txModel = new DefaultTableModel(
            new String[]{"Date", "Event", "Type", "Category", "Amount (RM)"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable txTable = new JTable(txModel);

    public DashboardPanel(MainFrame frame, EventManager manager) {
        this.frame = frame;
        this.manager = manager;

        setLayout(new BorderLayout(0, 18));
        setBorder(new EmptyBorder(22, 24, 22, 24));

        // ---- Top Greeting (sparkles pinned to both sides) + CTA Buttons ----
        JPanel hero = new JPanel(new BorderLayout(16, 0));
        hero.setOpaque(false);

        JPanel heroText = new JPanel();
        heroText.setOpaque(false);
        heroText.setLayout(new BoxLayout(heroText, BoxLayout.Y_AXIS));

        // greeting: ONE left-to-right flow row — [✦✧] title [✧✦] — so sparkles always
        // hug the text. When width is tight the title shortens first; sparkle pairs
        // only drop as a last resort. It always restores the fullest form when
        // space allows (window resized / sidebar toggled).
        final String fullTitle = "Hi, event planner! Let's make every ringgit count.";
        final String shortTitle = "Hi, event planner!";
        final JLabel titleLabel = Theme.label(fullTitle, Theme.HERO, Theme.PRIMARY_DARK);

        final JPanel leftPair = sparklePair(22, 14, 0, 3);
        final JPanel rightPair = sparklePair(14, 22, 1, 2);

        final JPanel greeting = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        greeting.setOpaque(false);
        greeting.setAlignmentX(Component.LEFT_ALIGNMENT);
        greeting.add(leftPair);
        greeting.add(titleLabel);
        greeting.add(rightPair);
        heroText.add(greeting);

        // adaptive: keep the row on one line within the parent width.
        Runnable fit = () -> {
            Container p = greeting.getParent();
            if (p == null) return;
            int avail = p.getWidth();
            if (avail <= 0) return;

            // start from the fullest state, then degrade only while overflowing:
            // shorten title first, keep both sparkle pairs as long as possible
            titleLabel.setText(fullTitle);
            leftPair.setVisible(true);
            rightPair.setVisible(true);
            FlowLayout lm = (FlowLayout) greeting.getLayout();
            int h = lm.preferredLayoutSize(greeting).height;
            int w = lm.preferredLayoutSize(greeting).width;

            if (w > avail) {
                titleLabel.setText(shortTitle);
                w = lm.preferredLayoutSize(greeting).width;
            }
            if (w > avail) {
                rightPair.setVisible(false);
                w = lm.preferredLayoutSize(greeting).width;
            }
            if (w > avail) {
                leftPair.setVisible(false);
                w = lm.preferredLayoutSize(greeting).width;
            }
            greeting.setPreferredSize(new Dimension(Math.min(w, avail), h));
            greeting.revalidate();
            greeting.repaint();
        };
        heroText.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override public void componentResized(java.awt.event.ComponentEvent e) {
                greeting.setPreferredSize(null);
                fit.run();
            }
        });
        // run once shown, when widths are real
        javax.swing.SwingUtilities.invokeLater(() -> { greeting.setPreferredSize(null); fit.run(); });

        heroText.add(Box.createVerticalStrut(6));
        JLabel quote = Theme.label(
                "“Budgeting isn't a limit — it's the freedom to celebrate more.”  (◕‿◕)♡",
                Theme.BODY, Theme.MUTED);
        quote.setAlignmentX(Component.LEFT_ALIGNMENT);
        heroText.add(quote);
        heroText.add(Box.createVerticalStrut(2));
        JLabel deco = Theme.label("💜  ·  (ˆ▽ˆ)  ·  ·  (✿◠‿◠)  ·  ·  ♪(´▽｀)  ·  💜",
                Theme.SMALL, Theme.PRIMARY);
        deco.setAlignmentX(Component.LEFT_ALIGNMENT);
        heroText.add(deco);

        // ---- CTA row: action buttons ----
        JPanel ctaRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        ctaRow.setOpaque(false);

        FlatButton createEventBtn = FlatButton.soft("Create Event", Theme.PRIMARY_DARK, Theme.PRIMARY_SOFT);
        createEventBtn.setIcon(Icons.of(Icons.Kind.PLUS, 14, Theme.PRIMARY_DARK));
        createEventBtn.addActionListener(e -> EventDialog.showCreate(frame, manager));

        FlatButton recordTxBtn = FlatButton.primary("Record Transaction");
        recordTxBtn.setIcon(Icons.of(Icons.Kind.WALLET, 14, Color.WHITE));
        recordTxBtn.addActionListener(e -> frame.navigateTo("transactions"));

        ctaRow.add(createEventBtn);
        ctaRow.add(recordTxBtn);

        hero.add(heroText, BorderLayout.CENTER);
        hero.add(ctaRow, BorderLayout.EAST);

        // ---- 4 KPI Cards ----
        JPanel kpiRow = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiRow.setOpaque(false);
        kpiRow.add(kpiCard("Total Allocated Budget", allocatedVal, allocatedSub,
                Icons.badge(Icons.Kind.WALLET, 34, 17, Theme.BLUE, Theme.BLUE_SOFT, 10)));
        kpiRow.add(kpiCard("Total Income", incomeVal, incomeSub,
                Icons.badge(Icons.Kind.TREND_UP, 34, 17, Theme.GREEN, Theme.GREEN_SOFT, 10)));
        kpiRow.add(kpiCard("Total Expenses", expensesVal, expensesSub,
                Icons.badge(Icons.Kind.TREND_DOWN, 34, 17, Theme.RED, Theme.RED_SOFT, 10)));
        kpiRow.add(kpiCard("Remaining Balance", remainingVal, remainingSub,
                Icons.badge(Icons.Kind.BALANCE, 34, 17, Theme.PURPLE, Theme.PURPLE_SOFT, 10)));

        JPanel northWrap = new JPanel(new BorderLayout(0, 18));
        northWrap.setOpaque(false);
        northWrap.add(hero, BorderLayout.NORTH);
        northWrap.add(kpiRow, BorderLayout.CENTER);
        add(northWrap, BorderLayout.NORTH);

        // ---- Bottom 2-Column Split: Alerts (42%) + Recent Transactions (58%) ----
        JPanel split = new JPanel(new GridBagLayout());
        split.setOpaque(false);

        JPanel alertsCard = buildAlertsCard();
        JPanel txCard = buildRecentTxCard();

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridy = 0;
        gc.fill = GridBagConstraints.BOTH;
        gc.weighty = 1.0;

        gc.gridx = 0;
        gc.weightx = 0.36;
        gc.insets = new Insets(0, 0, 0, 8);
        split.add(alertsCard, gc);

        gc.gridx = 1;
        gc.weightx = 0.64;
        gc.insets = new Insets(0, 8, 0, 0);
        split.add(txCard, gc);

        add(split, BorderLayout.CENTER);
    }

    /** Horizontal pair of twinkling sparkles (big outer, small inner). */
    private JPanel sparklePair(int big, int small, int phaseBig, int phaseSmall) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        p.setOpaque(false);
        p.add(new FX.Sparkle(big, Theme.PRIMARY, phaseBig));
        p.add(new FX.Sparkle(small, Theme.PINK, phaseSmall));
        return p;
    }

    private JPanel kpiCard(String caption, JLabel valueLabel, JLabel subLabel, JComponent iconBadge) {        JPanel c = Theme.card();
        c.setLayout(new BorderLayout(10, 10));

        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);
        JLabel cap = Theme.label(caption, Theme.SMALL_BOLD, Theme.MUTED);
        top.add(cap, BorderLayout.CENTER);
        top.add(iconBadge, BorderLayout.EAST);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        subLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(valueLabel);
        body.add(Box.createVerticalStrut(4));
        body.add(subLabel);

        c.add(top, BorderLayout.NORTH);
        c.add(body, BorderLayout.CENTER);
        FX.hoverGlow(c);
        return c;
    }

    private JPanel buildAlertsCard() {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 12));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        left.add(new JLabel(Icons.of(Icons.Kind.ALERT, 16, Theme.AMBER)));
        left.add(Theme.label("Budget Advisor Alerts", Theme.HEADING, Theme.TEXT));

        JLabel viewAll = linkLabel("View All Risks", () -> frame.navigateTo("advisor"));
        header.add(left, BorderLayout.WEST);
        header.add(viewAll, BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);

        alertsList.setOpaque(false);
        alertsList.setLayout(new BoxLayout(alertsList, BoxLayout.Y_AXIS));
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(alertsList, BorderLayout.NORTH);

        card.add(Theme.scrollPane(holder), BorderLayout.CENTER);
        return card;
    }

    private JPanel buildRecentTxCard() {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 12));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(Theme.label("Recent Transactions", Theme.HEADING, Theme.TEXT), BorderLayout.WEST);
        header.add(linkLabel("View All", () -> frame.navigateTo("transactions")), BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);

        Theme.styleTable(txTable);
        Theme.align(txTable, 0, SwingConstants.LEFT);
        Theme.align(txTable, 1, SwingConstants.LEFT);
        Theme.align(txTable, 2, SwingConstants.CENTER);
        Theme.align(txTable, 3, SwingConstants.LEFT);
        Theme.rightAlign(txTable, 4);

        txTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        txTable.getColumnModel().getColumn(0).setMinWidth(98);
        txTable.getColumnModel().getColumn(0).setPreferredWidth(102);
        txTable.getColumnModel().getColumn(1).setMinWidth(100);
        txTable.getColumnModel().getColumn(1).setPreferredWidth(145);
        txTable.getColumnModel().getColumn(2).setMinWidth(74);
        txTable.getColumnModel().getColumn(2).setMaxWidth(84);
        txTable.getColumnModel().getColumn(2).setPreferredWidth(78);
        txTable.getColumnModel().getColumn(3).setMinWidth(85);
        txTable.getColumnModel().getColumn(3).setPreferredWidth(105);
        txTable.getColumnModel().getColumn(4).setMinWidth(116);
        txTable.getColumnModel().getColumn(4).setPreferredWidth(124);

        txTable.getColumnModel().getColumn(2).setCellRenderer(new PillTypeRenderer());
        txTable.getColumnModel().getColumn(4).setCellRenderer(new SignedAmountRenderer());

        JScrollPane sp = Theme.scrollPane(txTable);
        card.add(sp, BorderLayout.CENTER);
        return card;
    }

    private JLabel linkLabel(String text, Runnable onClick) {
        JLabel l = Theme.label(text, Theme.SMALL_BOLD, Theme.PRIMARY);
        l.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        l.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { l.setForeground(Theme.PRIMARY_DARK); }
            @Override public void mouseExited(MouseEvent e) { l.setForeground(Theme.PRIMARY); }
            @Override public void mousePressed(MouseEvent e) { onClick.run(); }
        });
        return l;
    }

    public void refresh() {
        Event[] events = manager.getEvents();
        double totalAllocated = 0;
        double totalIncome = 0;
        double totalExpenses = 0;
        double totalRemaining = 0;

        alertsList.removeAll();
        int alertCount = 0;
        List<TxRow> allTx = new ArrayList<>();

        for (Event ev : events) {
            int id = ev.getEventId();
            totalAllocated += ev.getAllocatedBudget();
            totalIncome += manager.getTotalIncome(id);
            totalExpenses += manager.getTotalExpenses(id);
            try {
                double rem = manager.getRemainingFunds(id);
                totalRemaining += rem;
                double availableFunds = manager.getAvailableFunds(id);
                double ratio = availableFunds > 0 ? manager.getTotalExpenses(id) / availableFunds : 1.0;

                // advisor.BudgetAdvisor terms: exceeded / almost exhausted (>80%) / healthy
                boolean exceeded = manager.getTotalExpenses(id) > availableFunds;
                boolean exhausted = !exceeded && ratio > 0.80;
                if (exceeded || exhausted) {
                    alertCount++;
                    String title = ev.getName() + " - "
                            + (exceeded ? "Budget exceeded" : "Budget almost exhausted");
                    String sub = exceeded
                            ? String.format("Overspent by %s (%.1f%% of available funds)",
                                    Theme.money(-rem), ratio * 100.0)
                            : String.format("%s remaining (%.1f%% of available funds spent)",
                                    Theme.money(rem), ratio * 100.0);
                    alertsList.add(alertRow(id, title, sub, exceeded));
                    alertsList.add(Box.createVerticalStrut(10));
                }
            } catch (EventNotFoundException ignored) {}

            BudgetEntry[] entries = manager.getEntries(id, null);
            for (BudgetEntry be : entries) {
                allTx.add(new TxRow(ev.getName(), be));
            }
        }

        if (events.length == 0) {
            alertsList.add(emptyAlertRow("No Events Yet", "Create your first student event to see live advisor alerts."));
        } else if (alertCount == 0) {
            alertsList.add(healthyAlertRow("All Events Healthy",
                    "All " + events.length + " event budgets are currently below the 80% warning threshold."));
        }

        double available = totalAllocated + totalIncome;
        double pct = available > 0 ? (totalExpenses / available) * 100.0 : 0.0;

        allocatedVal.setTarget(totalAllocated);
        incomeVal.setTarget(totalIncome);
        expensesVal.setTarget(totalExpenses);
        remainingVal.setTarget(totalRemaining);

        allocatedSub.setText("Approved across " + events.length + " student event" + (events.length == 1 ? "" : "s"));
        incomeSub.setText("Tickets, merch & club sponsors");
        expensesSub.setText(String.format("%.1f%% of total available funds", pct));
        remainingSub.setText(totalRemaining < 0 ? "Net deficit across events" : "Available for upcoming outlays");

        allTx.sort(Comparator.comparing((TxRow r) -> parseDateSafe(r.entry.getDateRecorded()))
                .thenComparingInt(r -> r.entry.getEntryId()).reversed());

        txModel.setRowCount(0);
        int limit = Math.min(8, allTx.size());
        for (int i = 0; i < limit; i++) {
            TxRow row = allTx.get(i);
            BudgetEntry e = row.entry;
            boolean inc = e.getEntryType().equals("INCOME");
            txModel.addRow(new Object[]{
                    e.getDateRecorded(),
                    row.eventName,
                    inc ? "Income" : "Expense",
                    e.getCategory(),
                    Theme.signedMoney(inc ? e.getAmount() : -e.getAmount())
            });
        }

        alertsList.revalidate();
        alertsList.repaint();
    }

    private JPanel alertRow(int eventId, String title, String sub, boolean critical) {
        Color bg = critical ? new Color(0xFEF2F2) : new Color(0xFFFBEB);
        Color border = critical ? Theme.RED_BORDER : Theme.AMBER_BORDER;
        Color fg = critical ? Theme.RED : Theme.AMBER;

        JPanel p = Theme.card(bg, border, 12, new Insets(12, 14, 12, 14));
        p.setLayout(new BorderLayout(10, 0));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
        p.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel icon = new JLabel(Icons.of(Icons.Kind.ALERT, 16, fg));
        icon.setVerticalAlignment(SwingConstants.TOP);
        icon.setBorder(new EmptyBorder(2, 0, 0, 0));

        JPanel txt = new JPanel();
        txt.setOpaque(false);
        txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS));
        txt.add(Theme.label(title, Theme.SMALL_BOLD, Theme.TEXT));
        txt.add(Box.createVerticalStrut(3));
        txt.add(Theme.label(sub, Theme.CAPTION, Theme.TEXT_SECONDARY));

        p.add(icon, BorderLayout.WEST);
        p.add(txt, BorderLayout.CENTER);

        p.addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                frame.selectEvent(eventId);
                frame.navigateTo("advisor");
            }
        });
        return p;
    }

    private JPanel healthyAlertRow(String title, String sub) {
        JPanel p = Theme.card(new Color(0xF0FDF4), Theme.GREEN_BORDER, 12, new Insets(12, 14, 12, 14));
        p.setLayout(new BorderLayout(10, 0));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
        p.add(new JLabel(Icons.of(Icons.Kind.CHECK, 16, Theme.GREEN)), BorderLayout.WEST);
        JPanel txt = new JPanel();
        txt.setOpaque(false);
        txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS));
        txt.add(Theme.label(title, Theme.SMALL_BOLD, Theme.GREEN));
        txt.add(Box.createVerticalStrut(3));
        txt.add(Theme.label(sub, Theme.CAPTION, Theme.TEXT_SECONDARY));
        p.add(txt, BorderLayout.CENTER);
        return p;
    }

    private JPanel emptyAlertRow(String title, String sub) {
        JPanel p = Theme.card(Theme.SURFACE, Theme.BORDER, 12, new Insets(12, 14, 12, 14));
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
        p.add(Theme.label(title, Theme.SMALL_BOLD, Theme.TEXT));
        p.add(Box.createVerticalStrut(3));
        p.add(Theme.label(sub, Theme.CAPTION, Theme.MUTED));
        return p;
    }

    private static LocalDate parseDateSafe(String d) {
        try {
            return EventManager.parseDate(d);
        } catch (Exception ex) {
            return LocalDate.MIN;
        }
    }

    private static final class TxRow {
        final String eventName;
        final BudgetEntry entry;
        TxRow(String eventName, BudgetEntry entry) {
            this.eventName = eventName;
            this.entry = entry;
        }
    }

    static final class PillTypeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                       boolean focus, int r, int c) {
            String s = String.valueOf(v);
            boolean income = "Income".equalsIgnoreCase(s);
            JPanel wrap = new JPanel(new GridBagLayout());
            wrap.setBackground(sel ? Theme.PRIMARY_SOFT : Color.WHITE);
            wrap.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xF1F5F9)));
            JLabel pill = Theme.pill(s, income ? Theme.GREEN : Theme.RED,
                    income ? Theme.GREEN_SOFT : Theme.RED_SOFT);
            pill.setBorder(new EmptyBorder(3, 9, 3, 9));
            wrap.add(pill);
            return wrap;
        }
    }

    static final class SignedAmountRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                       boolean focus, int r, int c) {
            super.getTableCellRendererComponent(t, v, sel, focus, r, c);
            String s = String.valueOf(v);
            setHorizontalAlignment(SwingConstants.RIGHT);
            setFont(Theme.SMALL_BOLD);
            setForeground(s.startsWith("+") ? Theme.GREEN : Theme.TEXT);
            setBackground(sel ? Theme.PRIMARY_SOFT : Color.WHITE);
            setOpaque(true);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xF1F5F9)),
                    new EmptyBorder(0, 8, 0, 8)));
            return this;
        }
    }
}
