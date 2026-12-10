package gui;

import advisor.BudgetAdvisor;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import model.Event;
import model.Transaction;

/** Dashboard for the active event: summary cards, chart, advisor alerts and recent transactions. */
public class DashboardPanel extends JPanel {

    private final MainFrame frame;
    private final BudgetAdvisor advisor = new BudgetAdvisor();

    private final JLabel budgetValue = Theme.label("-", Theme.VALUE, Theme.TEXT);
    private final JLabel incomeValue = Theme.label("-", Theme.VALUE, Theme.GREEN);
    private final JLabel expensesValue = Theme.label("-", Theme.VALUE, Theme.RED);
    private final JLabel balanceValue = Theme.label("-", Theme.VALUE, Theme.TEXT);

    private final OverviewChart chart = new OverviewChart();
    private final Theme.ScrollList alertList = new Theme.ScrollList();
    private final JLabel chartCaption = Theme.label(" ", Theme.LABEL, Theme.TEXT_MUTED);
    private final JLabel chartSubtitle = Theme.labelLeft(" ", Theme.LABEL, Theme.TEXT_MUTED);
    private final JLabel recentSubtitle = Theme.labelLeft(" ", Theme.LABEL, Theme.TEXT_MUTED);

    private final DefaultTableModel recentModel = new DefaultTableModel(
            new Object[][] {}, new Object[] {"Date", "Event", "Category", "Description", "Type", "Amount"}) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable recentTable = new JTable(recentModel);

    public DashboardPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout(0, 18));
        setOpaque(false);
        setBorder(new EmptyBorder(6, 32, 28, 32));

        // ----- summary cards -----
        JPanel kpis = new JPanel(new GridLayout(1, 4, 16, 0));
        kpis.setOpaque(false);
        kpis.add(Theme.kpiCard(Icons.WALLET, "Allocated Budget", budgetValue));
        kpis.add(Theme.kpiCard(Icons.ARROW_UP, "Total Income", incomeValue));
        kpis.add(Theme.kpiCard(Icons.ARROW_DOWN, "Total Expenses", expensesValue));
        kpis.add(Theme.kpiCard(Icons.BALANCE, "Remaining Balance", balanceValue));
        add(kpis, BorderLayout.NORTH);

        JPanel lower = new JPanel(new GridLayout(2, 1, 0, 18));
        lower.setOpaque(false);

        // ----- chart + advisor -----
        JPanel row1 = new JPanel(new GridLayout(1, 2, 16, 0));
        row1.setOpaque(false);

        JPanel chartCard = Theme.card();
        chartCard.setLayout(new BorderLayout(0, 10));
        JPanel chartHead = new JPanel(new BorderLayout());
        chartHead.setOpaque(false);
        chartHead.add(dynamicHeading("Budget overview", chartSubtitle), BorderLayout.WEST);
        chartCard.add(chartHead, BorderLayout.NORTH);
        chartCard.add(chart, BorderLayout.CENTER);
        chartCard.add(chartCaption, BorderLayout.SOUTH);
        row1.add(chartCard);

        JPanel alertCard = Theme.card();
        alertCard.setLayout(new BorderLayout(0, 12));
        alertCard.add(Theme.heading("Budget Advisor", "Warnings from the rule-based advisor"), BorderLayout.NORTH);
        JScrollPane alertScroll = Theme.scroll(alertList);
        alertScroll.setBorder(null);
        alertScroll.getViewport().setOpaque(false);
        alertScroll.setOpaque(false);
        alertCard.add(alertScroll, BorderLayout.CENTER);
        // re-wrap the alerts when the window is resized
        alertScroll.getViewport().addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                refreshAlerts(frame.getSelectedEvent());
            }
        });
        row1.add(alertCard);
        lower.add(row1);

        // ----- recent transactions -----
        JPanel recentCard = Theme.card();
        recentCard.setLayout(new BorderLayout(0, 12));
        JPanel recentHead = new JPanel(new BorderLayout());
        recentHead.setOpaque(false);
        recentHead.add(dynamicHeading("Recent transactions", recentSubtitle), BorderLayout.WEST);
        javax.swing.JButton all = Theme.softButton("View all");
        all.addActionListener(e -> frame.navigateTo(MainFrame.TRANSACTIONS));
        recentHead.add(all, BorderLayout.EAST);
        recentCard.add(recentHead, BorderLayout.NORTH);

        Theme.styleTable(recentTable);
        recentTable.setRowHeight(34);
        Theme.pillColumn(recentTable, 4);
        Theme.align(recentTable, 5, SwingConstants.RIGHT);
        Theme.widths(recentTable, new int[] {100, 150, 130, 220, 90, 130});
        recentCard.add(Theme.scroll(recentTable), BorderLayout.CENTER);
        lower.add(recentCard);

        add(lower, BorderLayout.CENTER);
    }

    // Card heading whose subtitle changes with the active event
    private static JPanel dynamicHeading(String title, JLabel subtitle) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new javax.swing.BoxLayout(p, javax.swing.BoxLayout.Y_AXIS));
        p.add(Theme.labelLeft(title, Theme.H3, Theme.TEXT));
        p.add(Box.createVerticalStrut(2));
        p.add(subtitle);
        return p;
    }

    public void refresh() {
        Event event = frame.getSelectedEvent();

        if (event == null) {
            budgetValue.setText("-");
            incomeValue.setText("-");
            expensesValue.setText("-");
            balanceValue.setText("-");
            balanceValue.setForeground(Theme.TEXT);
            chart.setValues(0, 0, 0);
            chartSubtitle.setText("No active event");
            recentSubtitle.setText("No active event");
            chartCaption.setText(frame.getManager().getAllEvents().length == 0
                    ? "No events yet. Create one in My Events."
                    : "Pick an event in the Active event list.");
        } else {
            double budget = event.getAllocatedBudget();
            double income = event.getTotalIncome();
            double expenses = event.getTotalExpenses();
            double balance = event.getRemainingBalance();

            budgetValue.setText(Theme.money(budget));
            incomeValue.setText(Theme.money(income));
            expensesValue.setText(Theme.money(expenses));
            balanceValue.setText(Theme.money(balance));
            balanceValue.setForeground(balance < 0 ? Theme.RED : Theme.TEXT);

            chart.setValues(budget, income, expenses);
            chartSubtitle.setText(event.getEventName() + " (" + event.getEventId() + ")");
            recentSubtitle.setText("The latest records for " + event.getEventName());
            int count = event.getTransactionCount();
            chartCaption.setText("Event date " + event.getEventDate() + "  -  "
                    + count + (count == 1 ? " transaction" : " transactions"));
        }

        refreshAlerts(event);
        refreshRecent(event);
    }

    private void refreshAlerts(Event event) {
        alertList.removeAll();
        if (event == null) {
            alertList.add(Theme.label("Create or pick an event to get advice.", Theme.BODY, Theme.TEXT_MUTED));
        } else {
            int shown = 0;
            int textWidth = AdvisorPanel.textWidthFor(alertList, 250);
            String[] lines = AdvisorPanel.adviceLines(advisor.buildAdvice(event));
            for (int j = 0; j < lines.length; j++) {
                int kind = AdvisorPanel.classify(lines[j]);
                if (kind == AdvisorPanel.WARNING || kind == AdvisorPanel.CAUTION) {
                    // show only the headline before the colon
                    int colon = lines[j].indexOf(':');
                    String headline = colon > 0 ? lines[j].substring(0, colon) : lines[j];
                    alertList.add(AdvisorPanel.adviceRow(headline, kind, textWidth));
                    alertList.add(Box.createVerticalStrut(8));
                    shown++;
                }
            }
            if (shown == 0) {
                alertList.add(AdvisorPanel.adviceRow(event.getEventName() + " is within its budget.",
                        AdvisorPanel.HEALTHY, textWidth));
            }
        }
        alertList.revalidate();
        alertList.repaint();
    }

    private void refreshRecent(Event event) {
        recentModel.setRowCount(0);
        if (event == null) {
            return;
        }
        int shown = 0;
        for (int t = event.getTransactionCount() - 1; t >= 0 && shown < 6; t--) {
            Transaction tx = event.getTransaction(t);
            if (tx == null) {
                continue;
            }
            boolean income = tx.getSignedAmount() > 0;
            recentModel.addRow(new Object[] {
                tx.getDate(),
                event.getEventName(),
                tx.getCategory(),
                tx.getDescription() == null || tx.getDescription().isEmpty() ? "-" : tx.getDescription(),
                income ? "Income" : "Expense",
                (income ? "+" : "-") + Theme.money2(tx.getAmount())
            });
            shown++;
        }
    }

    // Bar chart of budget, income and expenses
    private static class OverviewChart extends JComponent {
        private double budget;
        private double income;
        private double expenses;

        private static final Color[] SHADES = {new Color(0xB9A4F7), new Color(0x7047EB), new Color(0x3F2A94)};
        private static final String[] NAMES = {"Allocated", "Income", "Expenses"};

        void setValues(double budget, double income, double expenses) {
            this.budget = budget;
            this.income = income;
            this.expenses = expenses;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.applyRendering(g2);
            double[] values = {budget, income, expenses};
            double max = 0;
            for (int i = 0; i < values.length; i++) {
                max = Math.max(max, values[i]);
            }
            int w = getWidth();
            int h = getHeight();
            int labelH = 22;
            int valueH = 20;
            int chartTop = valueH + 4;
            int chartBottom = h - labelH - 4;
            int chartH = Math.max(10, chartBottom - chartTop);

            // baseline
            g2.setColor(Theme.BORDER);
            g2.drawLine(0, chartBottom, w, chartBottom);

            int slot = w / 3;
            int barW = Math.min(64, slot - 40);
            g2.setFont(Theme.LABEL);
            FontMetrics fm = g2.getFontMetrics();
            for (int i = 0; i < 3; i++) {
                int cx = slot * i + slot / 2;
                int bh = max <= 0 ? 0 : (int) Math.round(values[i] / max * chartH);
                bh = Math.max(values[i] > 0 ? 4 : 0, bh);
                int x = cx - barW / 2;
                int y = chartBottom - bh;
                g2.setColor(SHADES[i]);
                g2.fillRoundRect(x, y, barW, Math.max(bh, 0), 10, 10);
                if (bh > 10) {
                    g2.fillRect(x, chartBottom - Math.min(bh, 10), barW, Math.min(bh, 10));
                }
                g2.setColor(Theme.TEXT);
                g2.setFont(Theme.BOLD);
                String v = Theme.money(values[i]);
                g2.drawString(v, cx - g2.getFontMetrics().stringWidth(v) / 2, Math.max(valueH - 4, y - 6));
                g2.setFont(Theme.LABEL);
                g2.setColor(Theme.TEXT_MUTED);
                g2.drawString(NAMES[i], cx - fm.stringWidth(NAMES[i]) / 2, h - 6);
            }
            g2.dispose();
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(300, 160);
        }
    }
}
