package gui;

import exception.EventNotFoundException;
import model.Category;
import model.Event;
import service.EventManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Financial Overview view: 5 KPI summary cards and Expense Category Breakdown with animated progress bars.
 */
public class SummaryPanel extends GradientPanel {
    private final MainFrame frame;
    private final EventManager manager;

    private final JComboBox<ScopeChoice> scopeCombo = new JComboBox<>();
    private boolean updatingScope = false;

    private final FX.CountUpLabel allocatedVal = new FX.CountUpLabel(Theme.BIG, Theme.TEXT, Theme.TEXT);
    private final FX.CountUpLabel incomeVal = new FX.CountUpLabel(Theme.BIG, Theme.GREEN, Theme.GREEN);
    private final FX.CountUpLabel availableVal = new FX.CountUpLabel(Theme.BIG, Theme.PRIMARY, Theme.PRIMARY);
    private final FX.CountUpLabel expensesVal = new FX.CountUpLabel(Theme.BIG, Theme.RED, Theme.RED);
    private final FX.CountUpLabel remainingVal = new FX.CountUpLabel(Theme.BIG, Theme.TEXT, Theme.RED);

    private final JLabel breakdownSub = Theme.label("Distribution of RM 0.00 total spending", Theme.SMALL, Theme.MUTED);
    private final JLabel statusPillLabel = Theme.statusPill("OK");
    private final JPanel breakdownList = new JPanel();
    private final List<FX.AnimatedBar> animatedBars = new ArrayList<>();

    private static final Color[] BAR_COLORS = {
            Theme.PRIMARY, Theme.BLUE, Theme.PURPLE, Theme.AMBER, Theme.GREEN, Theme.RED, Theme.DARK
    };

    public SummaryPanel(MainFrame frame, EventManager manager) {
        this.frame = frame;
        this.manager = manager;

        setLayout(new BorderLayout(0, 18));
        setBorder(new EmptyBorder(22, 24, 22, 24));

        // ---- Top Header & Scope Selector ----
        JPanel topBar = new JPanel(new BorderLayout(12, 0));
        topBar.setOpaque(false);
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(Theme.label("Financial Overview", Theme.HERO, Theme.TEXT));
        titles.add(Box.createVerticalStrut(3));
        titles.add(Theme.label("Summary of allocated budgets, income inflows, and category expense distribution.",
                Theme.BODY, Theme.MUTED));
        topBar.add(titles, BorderLayout.CENTER);

        Theme.styleCombo(scopeCombo);
        scopeCombo.setPreferredSize(new Dimension(240, 38));
        scopeCombo.addActionListener(e -> {
            if (!updatingScope) updateView();
        });
        JPanel scopeWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        scopeWrap.setOpaque(false);
        scopeWrap.add(Theme.label("Scope:", Theme.SMALL_BOLD, Theme.MUTED));
        scopeWrap.add(scopeCombo);
        scopeWrap.add(statusPillLabel);
        topBar.add(scopeWrap, BorderLayout.EAST);

        // ---- 5 KPI Cards ----
        JPanel kpiGrid = new JPanel(new GridLayout(1, 5, 12, 0));
        kpiGrid.setOpaque(false);
        kpiGrid.add(kpiCard("Allocated Budget", allocatedVal, "Base committee grant"));
        kpiGrid.add(kpiCard("Total Income", incomeVal, "Tickets & sponsors"));
        kpiGrid.add(kpiCard("Total Available Funds", availableVal, "Allocated + Income"));
        kpiGrid.add(kpiCard("Total Expenses", expensesVal, "Recorded outflows"));
        kpiGrid.add(kpiCard("Remaining Balance", remainingVal, "Net unspent funds"));

        JPanel northWrap = new JPanel(new BorderLayout(0, 16));
        northWrap.setOpaque(false);
        northWrap.add(topBar, BorderLayout.NORTH);
        northWrap.add(kpiGrid, BorderLayout.CENTER);
        add(northWrap, BorderLayout.NORTH);

        // ---- Expense Category Breakdown Card ----
        JPanel breakdownCard = Theme.card();
        breakdownCard.setLayout(new BorderLayout(0, 16));

        JPanel bHeader = new JPanel();
        bHeader.setOpaque(false);
        bHeader.setLayout(new BoxLayout(bHeader, BoxLayout.Y_AXIS));
        bHeader.add(Theme.label("Expense Category Breakdown", Theme.HEADING, Theme.TEXT));
        bHeader.add(Box.createVerticalStrut(3));
        bHeader.add(breakdownSub);
        breakdownCard.add(bHeader, BorderLayout.NORTH);

        breakdownList.setOpaque(false);
        breakdownList.setLayout(new BoxLayout(breakdownList, BoxLayout.Y_AXIS));
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(breakdownList, BorderLayout.NORTH);
        breakdownCard.add(Theme.scrollPane(holder), BorderLayout.CENTER);

        add(breakdownCard, BorderLayout.CENTER);
    }

    private JPanel kpiCard(String title, JLabel value, String sub) {
        JPanel c = Theme.card();
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        c.add(Theme.label(title, Theme.SMALL, Theme.MUTED));
        c.add(Box.createVerticalStrut(8));
        c.add(value);
        c.add(Box.createVerticalStrut(6));
        c.add(Theme.label(sub, Theme.CAPTION, Theme.SUBTLE));
        FX.hoverGlow(c);
        return c;
    }

    public void refresh() {
        updatingScope = true;
        ScopeChoice prev = (ScopeChoice) scopeCombo.getSelectedItem();
        int prevId = prev != null ? prev.eventId : -1;

        scopeCombo.removeAllItems();
        ScopeChoice all = new ScopeChoice(-1, "All Events (Combined)");
        scopeCombo.addItem(all);
        scopeCombo.setSelectedItem(all);
        for (Event ev : manager.getEvents()) {
            ScopeChoice sc = new ScopeChoice(ev.getEventId(), Theme.eventCode(ev.getEventId()) + " · " + ev.getName());
            scopeCombo.addItem(sc);
            if (ev.getEventId() == prevId) scopeCombo.setSelectedItem(sc);
        }
        updatingScope = false;
        updateView();
    }

    private void updateView() {
        ScopeChoice sc = (ScopeChoice) scopeCombo.getSelectedItem();
        int targetId = sc != null ? sc.eventId : -1;

        Event[] events = manager.getEvents();
        double allocated = 0, income = 0, available = 0, expenses = 0, remaining = 0;

        Category[] cats = manager.getCategories("EXPENSE");
        double[] catSpent = new double[cats.length];

        for (Event ev : events) {
            int eid = ev.getEventId();
            if (targetId >= 0 && eid != targetId) continue;
            allocated += ev.getAllocatedBudget();
            income += manager.getTotalIncome(eid);
            expenses += manager.getTotalExpenses(eid);
            try {
                available += manager.getAvailableFunds(eid);
                remaining += manager.getRemainingFunds(eid);
            } catch (EventNotFoundException ignored) {}
            for (int i = 0; i < cats.length; i++) {
                catSpent[i] += manager.getSpentInCategory(eid, cats[i].getName());
            }
        }

        allocatedVal.setTarget(allocated);
        incomeVal.setTarget(income);
        availableVal.setTarget(available);
        expensesVal.setTarget(expenses);
        remainingVal.setTarget(remaining);

        String overall = "OK";
        if (targetId >= 0) {
            try {
                overall = manager.getBudgetStatus(targetId);
            } catch (EventNotFoundException ignored) {}
        } else {
            // Combined scope: worst status across all events
            for (Event ev : events) {
                try {
                    String s = manager.getBudgetStatus(ev.getEventId());
                    if (EventManager.statusSeverity(s) > EventManager.statusSeverity(overall)) overall = s;
                } catch (EventNotFoundException ignored) {}
            }
        }
        replaceStatusPill(overall);

        breakdownSub.setText("Distribution of " + Theme.money(expenses) + " total spending"
                + (targetId >= 0 ? " (with category benchmark limits)" : ""));

        List<CatRow> rows = new ArrayList<>();
        for (int i = 0; i < cats.length; i++) {
            rows.add(new CatRow(cats[i].getName(), catSpent[i], cats[i].getBenchmarkPercent()));
        }
        rows.sort(Comparator.comparingDouble((CatRow r) -> r.spent).reversed());

        breakdownList.removeAll();
        animatedBars.clear();

        if (expenses <= 0 && rows.isEmpty()) {
            breakdownList.add(Theme.label("No expense categories configured.", Theme.BODY, Theme.MUTED));
        } else {
            int colorIdx = 0;
            for (CatRow r : rows) {
                double sharePct = expenses > 0 ? (r.spent / expenses) * 100.0 : 0.0;
                Color barColor = BAR_COLORS[colorIdx % BAR_COLORS.length];
                colorIdx++;

                String extraStatus = null;
                Color extraColor = Theme.GREEN;
                if (targetId >= 0) {
                    try {
                        double limit = manager.getCategoryLimit(targetId, r.name);
                        String cs = manager.getCategoryStatus(targetId, r.name);
                        extraStatus = String.format("Limit: %s · %s", Theme.money(limit), cs);
                        extraColor = cs.equals("OVER") ? Theme.RED : (cs.equals("NEAR") ? Theme.AMBER : Theme.GREEN);
                    } catch (EventNotFoundException ignored) {}
                }

                breakdownList.add(categoryBarRow(r.name, r.spent, sharePct, barColor, extraStatus, extraColor));
                breakdownList.add(Box.createVerticalStrut(14));
            }
        }
        breakdownList.revalidate();
        breakdownList.repaint();
    }

    private JPanel categoryBarRow(String name, double spent, double sharePct, Color barColor,
                                  String extraStatus, Color extraColor) {
        JPanel row = new JPanel(new BorderLayout(0, 6));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));

        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        left.add(Theme.label(name, Theme.SMALL_BOLD, Theme.TEXT));
        if (extraStatus != null) {
            left.add(Theme.label(extraStatus, Theme.CAPTION, extraColor));
        }

        JLabel right = Theme.label(String.format("%s (%.1f%%)", Theme.money(spent), sharePct),
                Theme.SMALL_BOLD, Theme.TEXT);
        top.add(left, BorderLayout.WEST);
        top.add(right, BorderLayout.EAST);

        FX.AnimatedBar bar = new FX.AnimatedBar();
        bar.setPreferredSize(new Dimension(100, 10));
        bar.setTarget(sharePct, barColor);
        animatedBars.add(bar);

        row.add(top, BorderLayout.NORTH);
        row.add(bar, BorderLayout.CENTER);
        return row;
    }

    private void replaceStatusPill(String status) {
        statusPillLabel.setText(status);
        Color fg, bg;
        switch (status) {
            case "OVER": case "CRITICAL": fg = Theme.RED;  bg = Theme.RED_SOFT;  break;
            case "WARNING": case "NEAR":  fg = Theme.AMBER; bg = Theme.AMBER_SOFT; break;
            default:                       fg = Theme.GREEN; bg = Theme.GREEN_SOFT;
        }
        statusPillLabel.setForeground(fg);
        statusPillLabel.setBackground(bg);
    }

    public void replay() {        allocatedVal.replay();
        incomeVal.replay();
        availableVal.replay();
        expensesVal.replay();
        remainingVal.replay();
        for (FX.AnimatedBar bar : animatedBars) {
            bar.replay();
        }
    }

    private static final class ScopeChoice {
        final int eventId;
        final String label;
        ScopeChoice(int eventId, String label) {
            this.eventId = eventId;
            this.label = label;
        }
        @Override public String toString() { return label; }
    }

    private static final class CatRow {
        final String name;
        final double spent;
        final double benchmark;
        CatRow(String name, double spent, double benchmark) {
            this.name = name;
            this.spent = spent;
            this.benchmark = benchmark;
        }
    }
}
