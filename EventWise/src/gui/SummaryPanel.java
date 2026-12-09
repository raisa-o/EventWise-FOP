package gui;

import exception.EventNotFoundException;
import model.Category;
import model.Event;
import service.EventManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/** Feature 4: Budget Summary dashboard. Every number and status comes from the backend.
 *  (Preview version: money values count up, the bar eases to its value, cards glow on hover.) */
public class SummaryPanel extends JPanel {
    private final MainFrame frame;
    private final EventManager manager;
    private final JLabel titleLabel = Theme.label(" ", Theme.HEADING, Theme.TEXT);
    private final FX.CountUpLabel allocated = new FX.CountUpLabel(Theme.BIG, Theme.TEXT, Theme.TEXT);
    private final FX.CountUpLabel income = new FX.CountUpLabel(Theme.BIG, Theme.GREEN, Theme.GREEN);
    private final FX.CountUpLabel expenses = new FX.CountUpLabel(Theme.BIG, Theme.RED, Theme.RED);
    private final FX.CountUpLabel remaining = new FX.CountUpLabel(Theme.BIG, Theme.GREEN, Theme.RED);
    private final FX.AnimatedBar bar = new FX.AnimatedBar();
    private final FX.StatusChip statusChip = new FX.StatusChip();
    private final JPanel cards = new JPanel(new GridLayout(1, 4, 12, 0));
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Expense Category", "Spent", "Suggested Limit", "Limit Used", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    public SummaryPanel(MainFrame frame, EventManager manager) {
        this.frame = frame;
        this.manager = manager;
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        titleRow.add(titleLabel, BorderLayout.WEST);
        titleRow.add(statusChip, BorderLayout.EAST);
        top.add(titleRow, BorderLayout.NORTH);

        cards.setOpaque(false);
        cards.add(statCard("Allocated Budget", allocated));
        cards.add(statCard("Total Income", income));
        cards.add(statCard("Total Expenses", expenses));
        cards.add(statCard("Remaining Funds", remaining));
        top.add(cards, BorderLayout.CENTER);

        top.add(bar, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        Theme.styleTable(table);
        Theme.align(table, 0, SwingConstants.LEFT);
        Theme.rightAlign(table, 1);
        Theme.rightAlign(table, 2);
        Theme.rightAlign(table, 3);
        table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                           boolean focus, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, focus, r, c);
                String s = String.valueOf(v);
                setFont(Theme.BOLD);
                setHorizontalAlignment(SwingConstants.CENTER);
                setBorder(new EmptyBorder(0, 8, 0, 8));
                setForeground(s.equals("Over limit") ? Theme.RED : (s.equals("Near limit") ? Theme.AMBER : Theme.GREEN));
                return this;
            }
        });
        table.getColumnModel().getColumn(4).setHeaderRenderer(Theme.headerRenderer(SwingConstants.CENTER));
        add(Theme.roundTable(table), BorderLayout.CENTER);
        add(Theme.label("Suggested limit = category benchmark % x (allocated budget + income).",
                new Font("SansSerif", Font.PLAIN, 12), Theme.MUTED), BorderLayout.SOUTH);
    }

    private JPanel statCard(String caption, JComponent value) {
        JPanel c = Theme.card();
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        c.add(Theme.label(caption, Theme.BODY, Theme.MUTED));
        c.add(Box.createVerticalStrut(6));
        c.add(value);
        FX.hoverGlow(c);
        return c;
    }

    public void refresh() {
        model.setRowCount(0);
        int id = frame.getSelectedEventId();
        if (id < 0) {
            titleLabel.setText("No event selected. Create one in the Events tab.");
            statusChip.setStatus(" ", Theme.BG);
            allocated.setTarget(0); income.setTarget(0); expenses.setTarget(0); remaining.setTarget(0);
            bar.setTarget(0, Theme.GREEN);
            return;
        }
        try {
            Event ev = manager.findEvent(id);
            double rem = manager.getRemainingFunds(id);
            double ratio = manager.getBudgetUsedRatio(id);
            String status = manager.getBudgetStatus(id);

            titleLabel.setText(ev.getName() + "  |  " + ev.getEventDate());
            allocated.setTarget(ev.getAllocatedBudget());
            income.setTarget(manager.getTotalIncome(id));
            expenses.setTarget(manager.getTotalExpenses(id));
            remaining.setTarget(rem);

            Color c = status.equals("OK") ? Theme.GREEN
                    : (status.equals("WARNING") ? Theme.AMBER : Theme.RED);
            statusChip.setStatus(status.equals("OK") ? "ON TRACK"
                    : (status.equals("WARNING") ? "WARNING" : (status.equals("CRITICAL") ? "CRITICAL" : "OVER BUDGET")), c);

            bar.setTarget((int) Math.min(100, Math.round(ratio * 100)), c);

            Category[] cats = manager.getCategories("EXPENSE");
            for (int i = 0; i < cats.length; i++) {
                String name = cats[i].getName();
                String cs = manager.getCategoryStatus(id, name);
                model.addRow(new Object[]{name,
                        Theme.money(manager.getSpentInCategory(id, name)),
                        Theme.money(manager.getCategoryLimit(id, name)),
                        Math.round(manager.getCategoryUsedPercent(id, name)) + "%",
                        cs.equals("OVER") ? "Over limit" : (cs.equals("NEAR") ? "Near limit" : "OK")});
            }
        } catch (EventNotFoundException ex) {
            Theme.showError(this, ex);
        }
    }

    /** Replays the count-up numbers, the progress bar and the card entrance (on tab switch). */
    public void replay() {
        allocated.replay();
        income.replay();
        expenses.replay();
        remaining.replay();
        bar.replay();
        for (int i = 0; i < cards.getComponentCount(); i++) {
            Component c = cards.getComponent(i);
            int delay = i * 70;   // staggered entrance, left to right
            Timer t = new Timer(delay, e -> FX.slideUpIn((JComponent) c));
            t.setRepeats(false);
            t.start();
        }
    }
}
