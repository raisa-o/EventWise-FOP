package gui;

import exception.EventNotFoundException;
import model.BudgetEntry;
import model.Category;
import model.Event;
import service.AdvisorReport;
import service.BudgetAdvisor;
import service.EventManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * AI Budget Advisor view: combines BudgetAdvisor rules and EventManager metrics into
 * a rich executive diagnostic screen.
 */
public class AdvisorPanel extends JPanel {
    private final MainFrame frame;
    private final EventManager manager;
    private final BudgetAdvisor advisor;

    private final JComboBox<EventChoice> eventCombo = new JComboBox<>();
    private boolean updatingCombo = false;

    private final JPanel contentStack = new JPanel();
    private final JScrollPane scrollPane;
    private String latestReportText = "";

    public AdvisorPanel(MainFrame frame, EventManager manager, BudgetAdvisor advisor) {
        this.frame = frame;
        this.manager = manager;
        this.advisor = advisor;

        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        // ---- Top Header + Select Event to Analyze ----
        JPanel topBar = new JPanel(new BorderLayout(16, 0));
        topBar.setOpaque(false);

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(Theme.label("AI Budget Advisor", Theme.HERO, Theme.TEXT));
        titles.add(Box.createVerticalStrut(3));
        titles.add(Theme.label("Smart insights to help you manage your event spending.",
                Theme.BODY, Theme.MUTED));
        topBar.add(titles, BorderLayout.CENTER);

        Theme.styleCombo(eventCombo);
        eventCombo.setPreferredSize(new Dimension(250, 38));
        eventCombo.addActionListener(e -> {
            if (!updatingCombo) {
                EventChoice ec = (EventChoice) eventCombo.getSelectedItem();
                if (ec != null && ec.eventId >= 0) frame.selectEvent(ec.eventId);
            }
        });
        JPanel pickerWrap = Theme.labeled("Select Event to Analyze", eventCombo);
        topBar.add(pickerWrap, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // ---- Scrollable Body ----
        contentStack.setOpaque(false);
        contentStack.setLayout(new BoxLayout(contentStack, BoxLayout.Y_AXIS));

        scrollPane = Theme.verticalScrollPane(contentStack);
        add(scrollPane, BorderLayout.CENTER);
    }

    public void refresh() {
        updatingCombo = true;
        int activeId = frame.getSelectedEventId();
        eventCombo.removeAllItems();
        for (Event ev : manager.getEvents()) {
            EventChoice ec = new EventChoice(ev.getEventId(), Theme.eventCode(ev.getEventId()) + " · " + ev.getName());
            eventCombo.addItem(ec);
            if (ev.getEventId() == activeId) eventCombo.setSelectedItem(ec);
        }
        updatingCombo = false;

        contentStack.removeAll();
        if (activeId < 0) {
            JPanel empty = Theme.card();
            empty.setLayout(new BoxLayout(empty, BoxLayout.Y_AXIS));
            empty.add(Theme.label("No Event Selected", Theme.HEADING, Theme.TEXT));
            empty.add(Box.createVerticalStrut(6));
            empty.add(Theme.label("Create or select an event in My Events to run AI Budget Advisor diagnostics.",
                    Theme.BODY, Theme.MUTED));
            contentStack.add(empty);
            contentStack.revalidate();
            contentStack.repaint();
            return;
        }

        try {
            Event ev = manager.findEvent(activeId);
            AdvisorReport report = advisor.analyze(activeId);

            double allocated = ev.getAllocatedBudget();
            double income = manager.getTotalIncome(activeId);
            double available = manager.getAvailableFunds(activeId);
            double expenses = manager.getTotalExpenses(activeId);
            double remaining = manager.getRemainingFunds(activeId);
            double ratio = manager.getBudgetUsedRatio(activeId);
            String status = manager.getBudgetStatus(activeId);
            int utilPct = (int) Math.round(ratio * 100);

            // 1. 5 KPI Cards
            JPanel kpiRow = new JPanel(new GridLayout(1, 5, 12, 0));
            kpiRow.setOpaque(false);
            kpiRow.setPreferredSize(new Dimension(100, 86));
            kpiRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
            kpiRow.setAlignmentX(Component.LEFT_ALIGNMENT);
            kpiRow.add(miniKpi("Allocated Budget", Theme.money(allocated), Theme.TEXT));
            kpiRow.add(miniKpi("Total Income", Theme.money(income), Theme.GREEN));
            kpiRow.add(miniKpi("Available Funds", Theme.money(available), Theme.TEXT));
            kpiRow.add(miniKpi("Total Expenses", Theme.money(expenses), Theme.RED));
            kpiRow.add(miniKpi("Remaining Balance", Theme.money(remaining), remaining < 0 ? Theme.RED : Theme.TEXT));
            contentStack.add(kpiRow);
            contentStack.add(Box.createVerticalStrut(14));

            // 2. Budget Health Status Banner
            contentStack.add(buildHealthBanner(ev, status, utilPct, remaining, available, expenses, report));
            contentStack.add(Box.createVerticalStrut(14));

            // 3. 2-Column: Income/Expense Alert + Top Expense Transaction
            JPanel row3 = new JPanel(new GridLayout(1, 2, 14, 0));
            row3.setOpaque(false);
            row3.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
            row3.setAlignmentX(Component.LEFT_ALIGNMENT);
            row3.add(buildSpendingAlertCard(expenses, income));
            row3.add(buildTopExpenseCard(activeId));
            contentStack.add(row3);
            contentStack.add(Box.createVerticalStrut(14));

            // 4. 2-Column: Spending Analysis + Cost Reduction Recommendations
            JPanel row4 = new JPanel(new GridLayout(1, 2, 14, 0));
            row4.setOpaque(false);
            row4.setAlignmentX(Component.LEFT_ALIGNMENT);

            List<CatShare> shares = computeCategoryShares(activeId, expenses);
            row4.add(buildSpendingAnalysisCard(activeId, shares));
            row4.add(buildCostReductionCard(shares, report));
            contentStack.add(row4);
            contentStack.add(Box.createVerticalStrut(14));

            // 5. Full Advisor Report Summary
            latestReportText = buildFormattedReportText(ev, allocated, income, available, expenses, remaining, report);
            contentStack.add(buildFullReportCard(latestReportText));
        } catch (EventNotFoundException ex) {
            Theme.showError(this, ex);
        }

        contentStack.revalidate();
        contentStack.repaint();
        SwingUtilities.invokeLater(() -> scrollPane.getVerticalScrollBar().setValue(0));
    }

    private JPanel miniKpi(String caption, String value, Color valColor) {
        JPanel c = Theme.card(Color.WHITE, Theme.BORDER, 12, new Insets(12, 14, 12, 14));
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        c.add(Theme.label(caption, Theme.CAPTION, Theme.MUTED));
        c.add(Box.createVerticalStrut(6));
        c.add(Theme.label(value, new Font("SansSerif", Font.BOLD, 17), valColor));
        FX.hoverGlow(c);
        return c;
    }

    private JPanel buildHealthBanner(Event ev, String status, int utilPct, double remaining,
                                     double available, double expenses, AdvisorReport report) {
        boolean bad = status.equals("OVER") || status.equals("CRITICAL");
        boolean warn = status.equals("WARNING");
        Color bg = bad ? new Color(0xFEF2F2) : (warn ? new Color(0xFFFBEB) : new Color(0xF0FDF4));
        Color border = bad ? Theme.RED_BORDER : (warn ? Theme.AMBER_BORDER : Theme.GREEN_BORDER);
        Color accent = bad ? Theme.RED : (warn ? Theme.AMBER : Theme.GREEN);

        String headline = status.equals("OVER") ? "Over Budget"
                : (status.equals("CRITICAL") ? "Budget Almost Exhausted"
                : (status.equals("WARNING") ? "Budget Approaching Limit" : "Budget is Healthy"));

        JPanel card = Theme.card(bg, border, Theme.CORNER, new Insets(16, 18, 16, 18));
        card.setLayout(new BorderLayout(0, 12));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.setOpaque(false);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.setOpaque(false);
        left.add(Icons.badge(bad || warn ? Icons.Kind.ALERT : Icons.Kind.CHECK, 38, 18, accent, Color.WHITE, 10));
        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.add(Theme.label("Budget Health Status", Theme.CAPTION, accent));
        titleBox.add(Box.createVerticalStrut(2));
        titleBox.add(Theme.label(headline, Theme.TITLE, Theme.TEXT));
        left.add(titleBox);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 24, 0));
        right.setOpaque(false);
        right.add(metricRight("Budget Utilization", utilPct + "%", Theme.TEXT));
        right.add(metricRight("Remaining Balance", Theme.money(remaining), remaining < 0 ? Theme.RED : Theme.TEXT));

        top.add(left, BorderLayout.WEST);
        top.add(right, BorderLayout.EAST);

        String summaryMsg = report.getMessageCount() > 0
                ? report.getMessage(0)
                : String.format("Total expenses (%s) have used %d%% of available funds (%s).",
                        Theme.money(expenses), utilPct, Theme.money(available));

        JTextArea msgLbl = wrappedText(summaryMsg, Theme.BODY, Theme.TEXT_SECONDARY);
        msgLbl.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, border),
                new EmptyBorder(10, 0, 0, 0)));

        card.add(top, BorderLayout.NORTH);
        card.add(msgLbl, BorderLayout.CENTER);
        return card;
    }

    private JPanel metricRight(String cap, String val, Color c) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel l1 = Theme.label(cap, Theme.CAPTION, Theme.MUTED);
        l1.setAlignmentX(Component.RIGHT_ALIGNMENT);
        JLabel l2 = Theme.label(val, Theme.TITLE, c);
        l2.setAlignmentX(Component.RIGHT_ALIGNMENT);
        p.add(l1);
        p.add(Box.createVerticalStrut(2));
        p.add(l2);
        return p;
    }

    private JPanel buildSpendingAlertCard(double expenses, double income) {
        boolean highSpendLowInc = expenses > income;
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 12));

        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        left.add(Icons.badge(highSpendLowInc ? Icons.Kind.ALERT : Icons.Kind.CHECK, 30, 15,
                highSpendLowInc ? Theme.RED : Theme.GREEN,
                highSpendLowInc ? Theme.RED_SOFT : Theme.GREEN_SOFT, 8));
        left.add(Theme.label(highSpendLowInc ? "High Spending vs Income" : "Income Covers Spending",
                Theme.SUBHEADING, Theme.TEXT));
        top.add(left, BorderLayout.WEST);
        top.add(Theme.pill(highSpendLowInc ? "Action Needed" : "Healthy",
                highSpendLowInc ? Theme.RED : Theme.GREEN,
                highSpendLowInc ? Theme.RED_SOFT : Theme.GREEN_SOFT), BorderLayout.EAST);

        JPanel boxes = new JPanel(new GridLayout(1, 2, 10, 0));
        boxes.setOpaque(false);
        boxes.add(insetBox("Total Expenses", Theme.money(expenses), Theme.RED));
        boxes.add(insetBox("Total Income", Theme.money(income), Theme.GREEN));

        String note = highSpendLowInc
                ? "Total expenses (" + Theme.money(expenses) + ") exceed recorded income (" + Theme.money(income)
                        + "). Consider securing additional sponsors or ticket sales."
                : "Recorded income (" + Theme.money(income) + ") currently meets or exceeds expenses.";
        JTextArea noteLbl = wrappedText(note, Theme.CAPTION, Theme.MUTED);

        card.add(top, BorderLayout.NORTH);
        card.add(boxes, BorderLayout.CENTER);
        card.add(noteLbl, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildTopExpenseCard(int eventId) {
        BudgetEntry[] expenses = manager.getEntries(eventId, "EXPENSE");
        BudgetEntry topEntry = null;
        for (BudgetEntry be : expenses) {
            if (topEntry == null || be.getAmount() > topEntry.getAmount()) topEntry = be;
        }

        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 10));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(Theme.label("Largest Single Expense", Theme.CAPTION, Theme.MUTED));
        header.add(Box.createVerticalStrut(2));
        header.add(Theme.label("Top Expense Transaction", Theme.SUBHEADING, Theme.TEXT));
        card.add(header, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        if (topEntry == null) {
            body.add(Theme.label("No expenses recorded yet", Theme.BODY, Theme.MUTED));
            body.add(Box.createVerticalStrut(4));
            body.add(Theme.label("RM 0.00", Theme.BIG, Theme.SUBTLE));
        } else {
            String desc = topEntry.getDescription().isEmpty() ? topEntry.getCategory() : topEntry.getDescription();
            body.add(Theme.label(desc, Theme.BODY, Theme.TEXT));
            body.add(Box.createVerticalStrut(6));
            body.add(Theme.label(Theme.money(topEntry.getAmount()), Theme.BIG, Theme.TEXT));
            body.add(Box.createVerticalStrut(4));
            body.add(Theme.label("Category: " + topEntry.getCategory() + " · " + topEntry.getDateRecorded(),
                    Theme.CAPTION, Theme.MUTED));
        }
        card.add(body, BorderLayout.CENTER);

        JTextArea foot = wrappedText("Identified as the largest single expense across all recorded event transactions.",
                Theme.CAPTION, Theme.MUTED);
        card.add(foot, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildSpendingAnalysisCard(int eventId, List<CatShare> shares) {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 12));

        JPanel header = new JPanel(new BorderLayout(8, 0));
        header.setOpaque(false);
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(Theme.label("Spending Analysis", Theme.SUBHEADING, Theme.TEXT));
        titles.add(Box.createVerticalStrut(2));
        titles.add(Theme.label("Categories exceeding 40% of total expenses are highlighted.", Theme.CAPTION, Theme.MUTED));
        header.add(titles, BorderLayout.CENTER);
        JPanel pillWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        pillWrap.setOpaque(false);
        pillWrap.add(Theme.pill("Threshold: > 40%", Theme.AMBER, Theme.AMBER_SOFT));
        header.add(pillWrap, BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);

        JPanel list = new JPanel();
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));

        boolean any = false;
        for (CatShare cs : shares) {
            if (cs.spent <= 0) continue;
            any = true;
            boolean high = cs.sharePct > 40.0;
            Color bg = high ? new Color(0xFFF1F2) : Theme.SURFACE;
            Color border = high ? Theme.RED_BORDER : Theme.BORDER;
            JPanel row = Theme.card(bg, border, 10, new Insets(10, 12, 10, 12));
            row.setLayout(new BorderLayout(8, 0));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

            JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            left.setOpaque(false);
            left.add(Theme.label(cs.name, Theme.SMALL_BOLD, Theme.TEXT));
            if (high) {
                left.add(Theme.pill("High Category (> 40%)", Theme.RED, Theme.RED_SOFT));
            }
            JLabel right = Theme.label(String.format("%s (%d%%)", Theme.money(cs.spent), Math.round(cs.sharePct)),
                    Theme.SMALL_BOLD, Theme.TEXT);
            row.add(left, BorderLayout.WEST);
            row.add(right, BorderLayout.EAST);
            list.add(row);
            list.add(Box.createVerticalStrut(8));
        }

        if (!any) {
            list.add(Theme.label("No expense entries recorded for this event yet.", Theme.SMALL, Theme.MUTED));
        }
        card.add(list, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildCostReductionCard(List<CatShare> shares, AdvisorReport report) {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 12));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(Theme.label("Cost Reduction Recommendations", Theme.SUBHEADING, Theme.TEXT));
        header.add(Box.createVerticalStrut(2));
        header.add(Theme.label("10% reduction target for highest-spending categories.", Theme.CAPTION, Theme.MUTED));
        card.add(header, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        CatShare top = shares.isEmpty() || shares.get(0).spent <= 0 ? null : shares.get(0);
        if (top != null) {
            double savings = top.spent * 0.10;
            JPanel box = Theme.card(Theme.PRIMARY_SOFT, new Color(0xC7D2FE), 12, new Insets(12, 14, 12, 14));
            box.setLayout(new BorderLayout(0, 10));
            box.setMaximumSize(new Dimension(Integer.MAX_VALUE, 108));

            JPanel bTop = new JPanel(new BorderLayout());
            bTop.setOpaque(false);
            bTop.add(Theme.label(top.name, Theme.SUBHEADING, Theme.TEXT), BorderLayout.WEST);
            bTop.add(Theme.pill("Cut 10% (" + Math.round(top.sharePct) + "% share)", Theme.PRIMARY_DARK, Color.WHITE),
                    BorderLayout.EAST);

            JPanel bGrid = new JPanel(new GridLayout(1, 2, 12, 0));
            bGrid.setOpaque(false);
            bGrid.add(miniStat("Current Spending", Theme.money(top.spent), Theme.TEXT));
            bGrid.add(miniStat("Potential Savings", Theme.money(savings), Theme.GREEN));

            box.add(bTop, BorderLayout.NORTH);
            box.add(bGrid, BorderLayout.CENTER);
            body.add(box);
        } else {
            body.add(Theme.label("Add expenses to receive targeted cost-reduction estimates.", Theme.SMALL, Theme.MUTED));
        }

        body.add(Box.createVerticalStrut(10));
        // Show concise rule bullets from AdvisorReport
        for (int i = 0; i < Math.min(3, report.getMessageCount()); i++) {
            JTextArea bullet = wrappedText("• " + report.getMessage(i), Theme.CAPTION, Theme.TEXT_SECONDARY);
            bullet.setAlignmentX(Component.LEFT_ALIGNMENT);
            body.add(bullet);
            body.add(Box.createVerticalStrut(4));
        }
        card.add(body, BorderLayout.CENTER);

        FlatButton rerunBtn = FlatButton.accent("Re-run AI Analysis");
        rerunBtn.setIcon(Icons.of(Icons.Kind.ADVISOR, 15, Color.WHITE));
        rerunBtn.addActionListener(e -> refresh());
        card.add(rerunBtn, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildFullReportCard(String reportText) {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 12));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(Theme.label("Full Advisor Report Summary", Theme.SUBHEADING, Theme.TEXT));
        titles.add(Box.createVerticalStrut(2));
        titles.add(Theme.label("Formatted diagnostic report generated from BudgetAdvisor rules.",
                Theme.CAPTION, Theme.MUTED));
        header.add(titles, BorderLayout.CENTER);

        FlatButton copyBtn = FlatButton.outline("Copy Report");
        copyBtn.setIcon(Icons.of(Icons.Kind.COPY, 14, Theme.TEXT));
        copyBtn.addActionListener(e -> {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(reportText), null);
            copyBtn.setText("Copied!");
            Timer t = new Timer(1600, ev -> copyBtn.setText("Copy Report"));
            t.setRepeats(false);
            t.start();
        });
        header.add(copyBtn, BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);

        JTextArea area = new JTextArea(reportText);
        area.setEditable(false);
        area.setFocusable(false);
        area.setFont(Theme.MONO);
        area.setForeground(Theme.TEXT);
        area.setBackground(Theme.BG);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(new EmptyBorder(12, 14, 12, 14));

        JPanel box = new JPanel(new BorderLayout());
        box.setBackground(Theme.BG);
        box.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1, true));
        box.add(area, BorderLayout.CENTER);
        card.add(box, BorderLayout.CENTER);
        return card;
    }

    private JTextArea wrappedText(String text, Font f, Color fg) {
        JTextArea ta = new JTextArea(text);
        ta.setEditable(false);
        ta.setFocusable(false);
        ta.setOpaque(false);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setFont(f);
        ta.setForeground(fg);
        ta.setBorder(BorderFactory.createEmptyBorder());
        return ta;
    }

    private JPanel insetBox(String label, String val, Color valColor) {
        JPanel p = Theme.card(Theme.BG, Theme.BORDER, 10, new Insets(10, 12, 10, 12));
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(Theme.label(label, Theme.CAPTION, Theme.MUTED));
        p.add(Box.createVerticalStrut(4));
        p.add(Theme.label(val, Theme.HEADING, valColor));
        return p;
    }

    private JPanel miniStat(String label, String val, Color valColor) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(Theme.label(label, Theme.CAPTION, Theme.MUTED));
        p.add(Box.createVerticalStrut(2));
        p.add(Theme.label(val, Theme.HEADING, valColor));
        return p;
    }

    private List<CatShare> computeCategoryShares(int eventId, double totalExpenses) {
        Category[] cats = manager.getCategories("EXPENSE");
        List<CatShare> list = new ArrayList<>();
        for (Category c : cats) {
            double spent = manager.getSpentInCategory(eventId, c.getName());
            double pct = totalExpenses > 0 ? (spent / totalExpenses) * 100.0 : 0.0;
            list.add(new CatShare(c.getName(), spent, pct));
        }
        list.sort(Comparator.comparingDouble((CatShare s) -> s.spent).reversed());
        return list;
    }

    private String buildFormattedReportText(Event ev, double allocated, double income, double available,
                                            double expenses, double remaining, AdvisorReport report) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Budget Advisor: ").append(ev.getName())
                .append(" (").append(Theme.eventCode(ev.getEventId())).append(") ===\n");
        sb.append("Risk Level        : ").append(report.getRiskLevel()).append("\n");
        sb.append("Allocated Budget  : ").append(Theme.money(allocated)).append("\n");
        sb.append("Total Income      : ").append(Theme.money(income)).append("\n");
        sb.append("Available Funds   : ").append(Theme.money(available)).append("\n");
        sb.append("Total Expenses    : ").append(Theme.money(expenses)).append("\n");
        sb.append("Remaining Balance : ").append(Theme.money(remaining)).append("\n\n");
        sb.append("Diagnostic Findings:\n");
        for (int i = 0; i < report.getMessageCount(); i++) {
            sb.append("[").append(report.getMessageLevel(i)).append("] ")
                    .append(report.getMessage(i)).append("\n");
        }
        return sb.toString().trim();
    }

    private static final class EventChoice {
        final int eventId;
        final String label;
        EventChoice(int eventId, String label) {
            this.eventId = eventId;
            this.label = label;
        }
        @Override public String toString() { return label; }
    }

    private static final class CatShare {
        final String name;
        final double spent;
        final double sharePct;
        CatShare(String name, double spent, double sharePct) {
            this.name = name;
            this.spent = spent;
            this.sharePct = sharePct;
        }
    }
}
