package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;
import model.Event;
import model.Transaction;

/** Summary screen: budget figures and expense breakdown by category. */
public class SummaryPanel extends JPanel {

    private static final Color[] BAR_COLORS = {
        new Color(0x7047EB), new Color(0x9A7CF2), new Color(0x4F2FC2),
        new Color(0xB9A4F7), new Color(0x3F2A94), new Color(0xD3C6FB)
    };

    private final MainFrame frame;

    private final JLabel budgetValue = Theme.label("-", Theme.VALUE, Theme.TEXT);
    private final JLabel incomeValue = Theme.label("-", Theme.VALUE, Theme.GREEN);
    private final JLabel expensesValue = Theme.label("-", Theme.VALUE, Theme.RED);
    private final JLabel availableValue = Theme.label("-", Theme.VALUE, Theme.TEXT);
    private final JLabel balanceValue = Theme.label("-", Theme.VALUE, Theme.TEXT);
    private final Theme.ScrollList breakdownList = new Theme.ScrollList();

    public SummaryPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout(0, 18));
        setOpaque(false);
        setBorder(new EmptyBorder(6, 32, 28, 32));

        JPanel kpis = new JPanel(new GridLayout(1, 5, 14, 0));
        kpis.setOpaque(false);
        kpis.add(smallCard(Icons.WALLET, "Allocated Budget", budgetValue));
        kpis.add(smallCard(Icons.ARROW_UP, "Total Income", incomeValue));
        kpis.add(smallCard(Icons.ARROW_DOWN, "Total Expenses", expensesValue));
        kpis.add(smallCard(Icons.CHART, "Available Funds", availableValue));
        kpis.add(smallCard(Icons.BALANCE, "Remaining Balance", balanceValue));
        add(kpis, BorderLayout.NORTH);

        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 14));
        card.add(Theme.heading("Expense breakdown by category",
                "How much of the total expenses each category takes"), BorderLayout.NORTH);
        JScrollPane scroll = Theme.scroll(breakdownList);
        scroll.setBorder(null);
        scroll.getViewport().setOpaque(false);
        scroll.setOpaque(false);
        card.add(scroll, BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);
    }

    // Smaller summary card (five share the row)
    private JPanel smallCard(int icon, String caption, JLabel value) {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(16, 16, 16, 16));
        JLabel badge = new JLabel(Icons.badge(icon, 36, 18, Theme.PRIMARY, Theme.PRIMARY_SOFT));
        badge.setHorizontalAlignment(JLabel.LEFT);
        card.add(badge, BorderLayout.NORTH);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new javax.swing.BoxLayout(text, javax.swing.BoxLayout.Y_AXIS));
        text.add(Theme.labelLeft(caption, Theme.LABEL, Theme.TEXT_MUTED));
        text.add(Box.createVerticalStrut(4));
        value.setFont(Theme.H3);
        value.setAlignmentX(0.0f);
        text.add(value);
        card.add(text, BorderLayout.CENTER);
        Theme.shrinkToFit(value, Theme.H3);
        return card;
    }

    public void refresh() {
        Event event = frame.getSelectedEvent();
        breakdownList.removeAll();

        if (event == null) {
            budgetValue.setText("-");
            incomeValue.setText("-");
            expensesValue.setText("-");
            availableValue.setText("-");
            balanceValue.setText("-");
            breakdownList.add(Theme.label("No event selected.", Theme.BODY, Theme.TEXT_MUTED));
            breakdownList.revalidate();
            breakdownList.repaint();
            return;
        }

        budgetValue.setText(Theme.money2(event.getAllocatedBudget()));
        incomeValue.setText(Theme.money2(event.getTotalIncome()));
        expensesValue.setText(Theme.money2(event.getTotalExpenses()));
        availableValue.setText(Theme.money2(event.getTotalAvailableFunds()));
        double balance = event.getRemainingBalance();
        balanceValue.setText(Theme.money2(balance));
        balanceValue.setForeground(balance < 0 ? Theme.RED : Theme.TEXT);

        rebuildBreakdown(event);
        breakdownList.revalidate();
        breakdownList.repaint();
    }

    private void rebuildBreakdown(Event event) {
        double totalExpenses = event.getTotalExpenses();
        if (totalExpenses <= 0) {
            breakdownList.add(Theme.label("No expenses recorded yet.", Theme.BODY, Theme.TEXT_MUTED));
            return;
        }

        // total each expense category using two parallel arrays
        int txCount = event.getTransactionCount();
        String[] categories = new String[txCount];
        double[] totals = new double[txCount];
        int unique = 0;
        for (int i = 0; i < txCount; i++) {
            Transaction tx = event.getTransaction(i);
            if (tx == null || tx.getSignedAmount() >= 0) {
                continue;
            }
            String category = tx.getCategory() == null ? "Uncategorised" : tx.getCategory();
            int found = -1;
            for (int c = 0; c < unique; c++) {
                if (categories[c].equalsIgnoreCase(category)) {
                    found = c;
                    break;
                }
            }
            if (found == -1) {
                categories[unique] = category;
                totals[unique] = tx.getAmount();
                unique++;
            } else {
                totals[found] += tx.getAmount();
            }
        }

        for (int i = 0; i < unique; i++) {
            int percent = (int) Math.round(totals[i] / totalExpenses * 100);
            breakdownList.add(new BarRow(categories[i], totals[i], percent, BAR_COLORS[i % BAR_COLORS.length]));
            breakdownList.add(Box.createVerticalStrut(6));
        }
    }

    // One category row: name and amount, bar underneath
    private static class BarRow extends JPanel {
        BarRow(String category, double amount, int percent, Color color) {
            setOpaque(false);
            setLayout(new BorderLayout(0, 7));
            setBorder(new EmptyBorder(6, 0, 6, 0));
            setAlignmentX(0.0f);

            JPanel head = new JPanel(new BorderLayout());
            head.setOpaque(false);
            head.add(Theme.label(category, Theme.BOLD, Theme.TEXT), BorderLayout.WEST);
            head.add(Theme.label(Theme.money2(amount) + "  -  " + percent + "%", Theme.LABEL, Theme.TEXT_MUTED),
                    BorderLayout.EAST);
            add(head, BorderLayout.NORTH);
            add(new Bar(percent, color), BorderLayout.CENTER);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        }
    }

    private static class Bar extends JComponent {
        private final int percent;
        private final Color color;

        Bar(int percent, Color color) {
            this.percent = percent;
            this.color = color;
            setPreferredSize(new Dimension(100, 10));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.applyRendering(g2);
            int h = getHeight();
            g2.setColor(Theme.PRIMARY_SOFT);
            g2.fillRoundRect(0, 0, getWidth(), h, h, h);
            int fill = Math.max(0, Math.min(100, percent)) * getWidth() / 100;
            if (fill > 0) {
                g2.setColor(color);
                g2.fillRoundRect(0, 0, Math.max(h, fill), h, h, h);
            }
            g2.dispose();
        }
    }
}
