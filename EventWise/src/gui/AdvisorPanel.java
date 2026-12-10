package gui;

import advisor.BudgetAdvisor;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;
import model.Event;
import model.Transaction;

/** Budget Advisor screen: shows each line of BudgetAdvisor's advice as a card. */
public class AdvisorPanel extends JPanel {

    static final int WARNING = 0;
    static final int CAUTION = 1;
    static final int HEALTHY = 2;
    static final int SUGGESTION = 3;
    static final int INFO = 4;

    private final MainFrame frame;
    private final BudgetAdvisor advisor = new BudgetAdvisor();

    private final JLabel usedValue = Theme.label("-", Theme.VALUE, Theme.TEXT);
    private final JLabel largestValue = Theme.label("-", Theme.VALUE, Theme.TEXT);
    private final JLabel statusValue = Theme.label("-", Theme.VALUE, Theme.TEXT);
    private final Theme.ScrollList adviceList = new Theme.ScrollList();
    private final JLabel adviceTitle = Theme.label("Recommendations", Theme.H3, Theme.TEXT);

    public AdvisorPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout(0, 18));
        setOpaque(false);
        setBorder(new EmptyBorder(6, 32, 28, 32));

        JPanel kpis = new JPanel(new GridLayout(1, 3, 16, 0));
        kpis.setOpaque(false);
        kpis.add(Theme.kpiCard(Icons.CHART, "Budget used", usedValue));
        kpis.add(Theme.kpiCard(Icons.ARROW_DOWN, "Largest expense", largestValue));
        kpis.add(Theme.kpiCard(Icons.BULB, "Status", statusValue));
        add(kpis, BorderLayout.NORTH);

        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 14));
        card.add(adviceTitle, BorderLayout.NORTH);
        JScrollPane scroll = Theme.scroll(adviceList);
        scroll.setBorder(null);
        scroll.getViewport().setOpaque(false);
        scroll.setOpaque(false);
        card.add(scroll, BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        // re-wrap the advice text when the window is resized
        scroll.getViewport().addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                refresh();
            }
        });
    }

    public void refresh() {
        Event event = frame.getSelectedEvent();
        adviceList.removeAll();

        if (event == null) {
            usedValue.setText("-");
            largestValue.setText("-");
            statusValue.setText("-");
            statusValue.setForeground(Theme.TEXT_MUTED);
            adviceTitle.setText("Recommendations");
            adviceList.add(Theme.label("No event selected. Create an event in My Events first.",
                    Theme.BODY, Theme.TEXT_MUTED));
            adviceList.revalidate();
            adviceList.repaint();
            return;
        }

        double available = event.getTotalAvailableFunds();
        double expenses = event.getTotalExpenses();
        if (available > 0) {
            usedValue.setText((int) Math.round(expenses / available * 100) + "%");
            setStatus(expenses > available ? "Overspent" : (expenses / available > 0.80 ? "Near limit" : "Healthy"),
                    expenses > available ? Theme.RED : (expenses / available > 0.80 ? Theme.AMBER : Theme.GREEN));
        } else {
            usedValue.setText("-");
            setStatus(expenses > 0 ? "Overspent" : "Healthy", expenses > 0 ? Theme.RED : Theme.GREEN);
        }

        double largest = 0;
        Transaction largestTx = null;
        for (int i = 0; i < event.getTransactionCount(); i++) {
            Transaction tx = event.getTransaction(i);
            if (tx != null && tx.getSignedAmount() < 0 && -tx.getSignedAmount() > largest) {
                largest = -tx.getSignedAmount();
                largestTx = tx;
            }
        }
        largestValue.setText(largest > 0 ? Theme.money2(largest) : "-");

        adviceTitle.setText("Recommendations for " + event.getEventName());
        String[] lines = adviceLines(advisor.buildAdvice(event));
        int textWidth = textWidthFor(adviceList, 580);
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            // show the category when the largest expense has no description
            if (line.startsWith("Largest Expense") && largestTx != null
                    && (largestTx.getDescription() == null || largestTx.getDescription().trim().isEmpty())) {
                line = "Largest Expense: " + largestTx.getCategory()
                        + " (RM" + String.format("%.2f", largest) + ")";
            }
            adviceList.add(adviceRow(line, classify(line), textWidth));
            adviceList.add(Box.createVerticalStrut(10));
        }
        adviceList.revalidate();
        adviceList.repaint();
    }

    private void setStatus(String text, Color color) {
        statusValue.setText(text);
        statusValue.setForeground(color);
    }

    // ----- helpers shared with the dashboard -----

    // Keeps only the advice lines (drops the title and figure lines)
    static String[] adviceLines(String report) {
        String[] raw = report.split("\n");
        String[] kept = new String[raw.length];
        int n = 0;
        for (int i = 0; i < raw.length; i++) {
            String line = raw[i].trim();
            if (line.length() == 0 || line.startsWith("===")
                    || line.startsWith("Allocated Budget") || line.startsWith("Total Income")
                    || line.startsWith("Available Funds") || line.startsWith("Total Expenses")
                    || line.startsWith("Remaining Balance")) {
                continue;
            }
            kept[n++] = line;
        }
        String[] result = new String[n];
        for (int i = 0; i < n; i++) {
            result[i] = kept[i];
        }
        return result;
    }

    static int classify(String line) {
        if (line.startsWith("Budget exceeded")) {
            return WARNING;
        }
        if (line.startsWith("Budget almost exhausted")) {
            return CAUTION;
        }
        if (line.startsWith("Healthy balance")) {
            return HEALTHY;
        }
        if (line.startsWith("High spending") || line.indexOf("unusually high") >= 0) {
            return SUGGESTION;
        }
        return INFO;
    }

    // Width the advice text can wrap to so it fits inside the card
    static int textWidthFor(JComponent list, int fallback) {
        java.awt.Container viewport = list.getParent();
        int available = viewport == null ? 0 : viewport.getWidth();
        if (available <= 0) {
            return fallback;
        }
        // minus the tag column; scaled down because Swing's HTML draws widths wider
        return Math.max(100, (int) ((available - 200) * 0.75));
    }

    // One advice card: coloured tag on the left, sentence on the right
    static JPanel adviceRow(String text, int kind) {
        return adviceRow(text, kind, 580);
    }

    static JPanel adviceRow(String text, int kind, int textWidth) {
        String tag = "INFO";
        Color fg = Theme.PRIMARY;
        Color bg = Theme.PALE;
        if (kind == WARNING) {
            tag = "WARNING";
            fg = Theme.RED;
            bg = Theme.RED_SOFT;
        } else if (kind == CAUTION) {
            tag = "CAUTION";
            fg = Theme.AMBER;
            bg = Theme.AMBER_SOFT;
        } else if (kind == HEALTHY) {
            tag = "HEALTHY";
            fg = Theme.GREEN;
            bg = Theme.GREEN_SOFT;
        } else if (kind == SUGGESTION) {
            tag = "SUGGESTION";
        }

        Theme.RoundedPanel row = new Theme.RoundedPanel(14, bg, Theme.BORDER);
        row.setLayout(new BorderLayout(16, 0));
        row.setBorder(new EmptyBorder(14, 16, 14, 16));
        row.setAlignmentX(0.0f);

        JLabel pill = Theme.pill(tag, fg, Color.WHITE);
        JPanel pillHolder = new JPanel(new BorderLayout());
        pillHolder.setOpaque(false);
        pillHolder.setPreferredSize(new Dimension(116, 26));
        pillHolder.add(pill, BorderLayout.NORTH);
        row.add(pillHolder, BorderLayout.WEST);

        JLabel body = Theme.wrapped(text, Theme.BODY, Theme.TEXT, textWidth);
        body.setVerticalAlignment(JLabel.TOP);
        row.add(body, BorderLayout.CENTER);

        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        return row;
    }
}
