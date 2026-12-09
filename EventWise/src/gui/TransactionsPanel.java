package gui;

import exception.DataFileException;
import exception.EntryNotFoundException;
import exception.EventNotFoundException;
import exception.InvalidAmountException;
import exception.InvalidCategoryException;
import model.BudgetEntry;
import model.Category;
import model.Event;
import service.EventManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Unified Transactions view: Income/Expenses indicator cards, Record New Transaction form,
 * and searchable/filterable Transaction History table with Edit & Delete support.
 */
public class TransactionsPanel extends JPanel {
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final MainFrame frame;
    private final EventManager manager;

    // Top indicator labels
    private final JLabel incomeIndicatorVal = Theme.label("+RM 0.00", Theme.BIG, Theme.GREEN);
    private final JLabel expenseIndicatorVal = Theme.label("-RM 0.00", Theme.BIG, Theme.RED);

    // Form controls
    private final JComboBox<EventChoice> eventCombo = new JComboBox<>();
    private final JComboBox<String> typeCombo = new JComboBox<>(new String[]{"Expense", "Income"});
    private final JComboBox<Category> categoryCombo = new JComboBox<>();
    private final JTextField amountField = Theme.textField("250.00");
    private final JTextField descField = Theme.textField("e.g. Sound system deposit");
    private final JTextField dateField = Theme.textField("DD/MM/YYYY");
    private final JLabel formModePill = Theme.pill("Expense (Outflow: -RM)", Theme.RED, Theme.RED_SOFT, Theme.RED_BORDER);
    private final FlatButton submitBtn = FlatButton.primary("Record Transaction");
    private final FlatButton cancelEditBtn = FlatButton.outline("Cancel");

    // History filter controls
    private final JComboBox<EventChoice> filterEventCombo = new JComboBox<>();
    private final JComboBox<String> filterCategoryCombo = new JComboBox<>();
    private final SegmentedButton segAll = new SegmentedButton("All", true);
    private final SegmentedButton segIncome = new SegmentedButton("Income", false);
    private final SegmentedButton segExpense = new SegmentedButton("Expense", false);
    private String typeFilter = "ALL";

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Date", "Event", "Type", "Category", "Description", "Amount (RM)"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final List<BudgetEntry> displayedEntries = new ArrayList<>();

    private int editingEntryId = -1;
    private boolean updatingCombos = false;

    public TransactionsPanel(MainFrame frame, EventManager manager) {
        this.frame = frame;
        this.manager = manager;

        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        // ---- Top 2 Indicator Cards ----
        JPanel indicators = new JPanel(new GridLayout(1, 2, 14, 0));
        indicators.setOpaque(false);
        indicators.add(indicatorCard("Income Indicator", incomeIndicatorVal,
                "Total recorded inflows from tickets & sponsors",
                new Color(0xF0FDF4), Theme.GREEN_BORDER,
                Icons.badge(Icons.Kind.TREND_UP, 38, 18, Theme.GREEN, Theme.GREEN_SOFT, 10)));
        indicators.add(indicatorCard("Expenses Indicator", expenseIndicatorVal,
                "Total recorded outflows across all categories",
                new Color(0xFFF1F2), Theme.RED_BORDER,
                Icons.badge(Icons.Kind.TREND_DOWN, 38, 18, Theme.RED, Theme.RED_SOFT, 10)));

        // ---- Record New Transaction Form Card ----
        JPanel formCard = buildFormCard();

        JPanel northWrap = new JPanel(new BorderLayout(0, 16));
        northWrap.setOpaque(false);
        northWrap.add(indicators, BorderLayout.NORTH);
        northWrap.add(formCard, BorderLayout.CENTER);
        add(northWrap, BorderLayout.NORTH);

        // ---- Transaction History Card ----
        add(buildHistoryCard(), BorderLayout.CENTER);
    }

    private JPanel indicatorCard(String caption, JLabel value, String sub, Color bg, Color border, JComponent iconBadge) {
        JPanel c = Theme.card(bg, border, Theme.CORNER, new Insets(16, 18, 16, 18));
        c.setLayout(new BorderLayout(12, 0));
        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(Theme.label(caption, Theme.SMALL_BOLD, Theme.TEXT_SECONDARY));
        left.add(Box.createVerticalStrut(4));
        left.add(value);
        left.add(Box.createVerticalStrut(4));
        left.add(Theme.label(sub, Theme.CAPTION, Theme.MUTED));
        c.add(left, BorderLayout.CENTER);
        JPanel right = new JPanel(new GridBagLayout());
        right.setOpaque(false);
        right.add(iconBadge);
        c.add(right, BorderLayout.EAST);
        return c;
    }

    private JPanel buildFormCard() {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 14));

        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.add(Theme.label("Record New Transaction", Theme.HEADING, Theme.TEXT));
        titleBox.add(Box.createVerticalStrut(2));
        titleBox.add(Theme.label(
                "Log Income or Expense entry. Expenses exceeding available funds are still saved and flagged by Budget Advisor.",
                Theme.CAPTION, Theme.MUTED));
        header.add(titleBox, BorderLayout.CENTER);
        JPanel pillWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 2));
        pillWrap.setOpaque(false);
        pillWrap.add(formModePill);
        header.add(pillWrap, BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);

        Theme.styleCombo(eventCombo);
        Theme.styleCombo(typeCombo);
        Theme.styleCombo(categoryCombo);
        dateField.setText(LocalDate.now().format(DATE_FMT));
        dateField.setEditable(false);
        dateField.setToolTipText("Transaction date is stamped automatically by the backend when saved.");

        typeCombo.addActionListener(e -> {
            if (!updatingCombos) updateCategoryOptions();
        });
        eventCombo.addActionListener(e -> {
            if (!updatingCombos) {
                EventChoice ec = (EventChoice) eventCombo.getSelectedItem();
                if (ec != null && ec.eventId >= 0) frame.selectEvent(ec.eventId);
            }
        });

        JPanel row1 = new JPanel(new GridLayout(1, 4, 12, 0));
        row1.setOpaque(false);
        row1.add(Theme.labeled("Select Event", eventCombo));
        row1.add(Theme.labeled("Transaction Type", typeCombo));
        row1.add(Theme.labeled("Category", categoryCombo));
        row1.add(Theme.labeled("Amount (RM)", amountField));

        JPanel row2 = new JPanel(new GridBagLayout());
        row2.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridy = 0;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.SOUTH;

        gc.gridx = 0;
        gc.weightx = 0.52;
        gc.insets = new Insets(0, 0, 0, 12);
        row2.add(Theme.labeled("Description (Optional, no commas)", descField), gc);

        gc.gridx = 1;
        gc.weightx = 0.24;
        gc.insets = new Insets(0, 0, 0, 12);
        row2.add(Theme.labeled("Transaction Date (DD/MM/YYYY)", dateField), gc);

        JPanel btnGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnGroup.setOpaque(false);
        submitBtn.setIcon(Icons.of(Icons.Kind.PLUS, 14, Color.WHITE));
        submitBtn.addActionListener(e -> saveTransaction());
        cancelEditBtn.setVisible(false);
        cancelEditBtn.addActionListener(e -> cancelEdit());
        btnGroup.add(cancelEditBtn);
        btnGroup.add(submitBtn);

        gc.gridx = 2;
        gc.weightx = 0.24;
        gc.insets = new Insets(0, 0, 0, 0);
        row2.add(btnGroup, gc);

        JPanel rows = new JPanel(new GridLayout(2, 1, 0, 12));
        rows.setOpaque(false);
        rows.add(row1);
        rows.add(row2);
        card.add(rows, BorderLayout.CENTER);

        descField.addActionListener(e -> amountField.requestFocus());
        amountField.addActionListener(e -> saveTransaction());
        updateCategoryOptions();
        return card;
    }

    private JPanel buildHistoryCard() {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 12));

        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        header.add(Theme.label("Transaction History", Theme.HEADING, Theme.TEXT), BorderLayout.WEST);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filters.setOpaque(false);

        Theme.styleCombo(filterEventCombo);
        filterEventCombo.setPreferredSize(new Dimension(170, 34));
        filterEventCombo.addActionListener(e -> {
            if (!updatingCombos) refreshTable();
        });

        Theme.styleCombo(filterCategoryCombo);
        filterCategoryCombo.setPreferredSize(new Dimension(165, 34));
        filterCategoryCombo.addActionListener(e -> {
            if (!updatingCombos) refreshTable();
        });

        JPanel segWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 2)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.SURFACE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
            }
        };
        segWrap.setOpaque(false);
        segAll.addActionListener(e -> setTypeFilter("ALL"));
        segIncome.addActionListener(e -> setTypeFilter("INCOME"));
        segExpense.addActionListener(e -> setTypeFilter("EXPENSE"));
        segWrap.add(segAll);
        segWrap.add(segIncome);
        segWrap.add(segExpense);

        FlatButton editBtn = FlatButton.outline("Edit Selected");
        editBtn.setBorder(new EmptyBorder(7, 12, 7, 12));
        editBtn.addActionListener(e -> startEditSelected());

        FlatButton delBtn = FlatButton.soft("Delete", Theme.PINK, Theme.PINK_SOFT);
        delBtn.setBorder(new EmptyBorder(7, 12, 7, 12));
        delBtn.addActionListener(e -> deleteSelected());

        filters.add(filterEventCombo);
        filters.add(filterCategoryCombo);
        filters.add(segWrap);
        filters.add(editBtn);
        filters.add(delBtn);

        header.add(filters, BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);

        Theme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Theme.align(table, 0, SwingConstants.LEFT);
        Theme.align(table, 1, SwingConstants.LEFT);
        Theme.align(table, 2, SwingConstants.CENTER);
        Theme.align(table, 3, SwingConstants.LEFT);
        Theme.align(table, 4, SwingConstants.LEFT);
        Theme.rightAlign(table, 5);

        table.getColumnModel().getColumn(0).setPreferredWidth(90);
        table.getColumnModel().getColumn(1).setPreferredWidth(180);
        table.getColumnModel().getColumn(2).setPreferredWidth(85);
        table.getColumnModel().getColumn(3).setPreferredWidth(115);
        table.getColumnModel().getColumn(4).setPreferredWidth(220);
        table.getColumnModel().getColumn(5).setPreferredWidth(120);

        table.getColumnModel().getColumn(2).setCellRenderer(new DashboardPanel.PillTypeRenderer());
        table.getColumnModel().getColumn(5).setCellRenderer(new DashboardPanel.SignedAmountRenderer());

        card.add(Theme.scrollPane(table), BorderLayout.CENTER);
        return card;
    }

    private void setTypeFilter(String filter) {
        this.typeFilter = filter;
        segAll.setSelected("ALL".equals(filter));
        segIncome.setSelected("INCOME".equals(filter));
        segExpense.setSelected("EXPENSE".equals(filter));
        refreshTable();
    }

    private void updateCategoryOptions() {
        boolean isIncome = "Income".equals(typeCombo.getSelectedItem());
        String type = isIncome ? "INCOME" : "EXPENSE";
        categoryCombo.removeAllItems();
        for (Category c : manager.getCategories(type)) {
            categoryCombo.addItem(c);
        }
        if (isIncome) {
            formModePill.setText("Income (Inflow: +RM)");
            formModePill.setForeground(Theme.GREEN);
            formModePill.setBackground(Theme.GREEN_SOFT);
        } else {
            formModePill.setText("Expense (Outflow: -RM)");
            formModePill.setForeground(Theme.RED);
            formModePill.setBackground(Theme.RED_SOFT);
        }
        formModePill.repaint();
    }

    private void saveTransaction() {
        EventChoice ec = (EventChoice) eventCombo.getSelectedItem();
        int eventId = ec != null ? ec.eventId : -1;
        Category catObj = (Category) categoryCombo.getSelectedItem();
        String cat = catObj == null ? "" : catObj.getName();
        boolean isIncome = "Income".equals(typeCombo.getSelectedItem());

        try {
            if (editingEntryId >= 0) {
                manager.updateEntry(editingEntryId, cat, descField.getText(), amountField.getText());
                cancelEdit();
                frame.refreshAll(eventId);
                return;
            }
            String beforeStatus = eventId < 0 ? "OK" : manager.getBudgetStatus(eventId);
            if (isIncome) {
                manager.addIncome(eventId, cat, descField.getText(), amountField.getText());
            } else {
                manager.addExpense(eventId, cat, descField.getText(), amountField.getText());
            }
            descField.setText("");
            amountField.setText("");
            frame.refreshAll(eventId);
            if (!isIncome && eventId >= 0) warnIfWorse(eventId, beforeStatus);
            descField.requestFocus();
        } catch (EventNotFoundException | EntryNotFoundException | InvalidCategoryException
                 | InvalidAmountException | DataFileException ex) {
            Theme.showError(this, ex);
        }
    }

    private void warnIfWorse(int eventId, String before) throws EventNotFoundException {
        String after = manager.getBudgetStatus(eventId);
        if (EventManager.statusSeverity(after) <= EventManager.statusSeverity(before)) return;
        double remaining = manager.getRemainingFunds(eventId);
        String msg;
        if (after.equals("OVER"))
            msg = "This expense puts the event OVER budget.\nRemaining funds: " + Theme.money(remaining);
        else if (after.equals("CRITICAL"))
            msg = "Budget almost exhausted.\nRemaining funds: " + Theme.money(remaining);
        else
            msg = "Warning: over 80% of the available funds are now used.\nRemaining funds: " + Theme.money(remaining);
        JOptionPane.showMessageDialog(this, msg, "Budget Alert", JOptionPane.WARNING_MESSAGE);
    }

    private void startEditSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= displayedEntries.size()) {
            JOptionPane.showMessageDialog(this, "Select a transaction row in the table first.");
            return;
        }
        BudgetEntry entry = displayedEntries.get(row);
        editingEntryId = entry.getEntryId();

        updatingCombos = true;
        for (int i = 0; i < eventCombo.getItemCount(); i++) {
            if (eventCombo.getItemAt(i).eventId == entry.getEventId()) {
                eventCombo.setSelectedIndex(i);
                break;
            }
        }
        eventCombo.setEnabled(false);
        typeCombo.setSelectedItem(entry.getEntryType().equals("INCOME") ? "Income" : "Expense");
        typeCombo.setEnabled(false);
        updateCategoryOptions();
        for (int i = 0; i < categoryCombo.getItemCount(); i++) {
            if (categoryCombo.getItemAt(i).getName().equals(entry.getCategory())) {
                categoryCombo.setSelectedIndex(i);
                break;
            }
        }
        updatingCombos = false;

        descField.setText(entry.getDescription());
        amountField.setText(String.format("%.2f", entry.getAmount()));
        dateField.setText(entry.getDateRecorded());
        submitBtn.setText("Save Changes");
        submitBtn.setIcon(null);
        cancelEditBtn.setVisible(true);
        descField.requestFocus();
    }

    private void cancelEdit() {
        editingEntryId = -1;
        eventCombo.setEnabled(true);
        typeCombo.setEnabled(true);
        descField.setText("");
        amountField.setText("");
        dateField.setText(LocalDate.now().format(DATE_FMT));
        submitBtn.setText("Record Transaction");
        submitBtn.setIcon(Icons.of(Icons.Kind.PLUS, 14, Color.WHITE));
        cancelEditBtn.setVisible(false);
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= displayedEntries.size()) {
            JOptionPane.showMessageDialog(this, "Select a transaction row in the table first.");
            return;
        }
        BudgetEntry entry = displayedEntries.get(row);
        int ok = JOptionPane.showConfirmDialog(this,
                "Delete this " + entry.getEntryType().toLowerCase() + " record (" + entry.getCategory() + " - "
                        + Theme.money(entry.getAmount()) + ")?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok != JOptionPane.YES_OPTION) return;
        try {
            manager.deleteEntry(entry.getEntryId());
            if (editingEntryId == entry.getEntryId()) cancelEdit();
            frame.refreshAll();
        } catch (EntryNotFoundException | DataFileException ex) {
            Theme.showError(this, ex);
        }
    }

    public void refresh() {
        updatingCombos = true;
        int activeId = frame.getSelectedEventId();

        Event[] events = manager.getEvents();
        eventCombo.removeAllItems();
        for (Event ev : events) {
            EventChoice ec = new EventChoice(ev.getEventId(), Theme.eventCode(ev.getEventId()) + " · " + ev.getName());
            eventCombo.addItem(ec);
            if (ev.getEventId() == activeId) eventCombo.setSelectedItem(ec);
        }

        EventChoice prevFilterEv = (EventChoice) filterEventCombo.getSelectedItem();
        int prevFilterEvId = prevFilterEv != null ? prevFilterEv.eventId : -1;
        filterEventCombo.removeAllItems();
        EventChoice allEv = new EventChoice(-1, "All Events");
        filterEventCombo.addItem(allEv);
        filterEventCombo.setSelectedItem(allEv);
        for (Event ev : events) {
            EventChoice ec = new EventChoice(ev.getEventId(), Theme.eventCode(ev.getEventId()) + " · " + ev.getName());
            filterEventCombo.addItem(ec);
            if (ev.getEventId() == prevFilterEvId) filterEventCombo.setSelectedItem(ec);
        }

        Object prevCat = filterCategoryCombo.getSelectedItem();
        filterCategoryCombo.removeAllItems();
        filterCategoryCombo.addItem("All Categories");
        for (Category c : manager.getCategories("EXPENSE")) filterCategoryCombo.addItem(c.getName());
        for (Category c : manager.getCategories("INCOME")) filterCategoryCombo.addItem(c.getName());
        if (prevCat != null) filterCategoryCombo.setSelectedItem(prevCat);
        updatingCombos = false;

        refreshTable();
    }

    private void refreshTable() {
        Event[] events = manager.getEvents();
        double sumIncome = 0;
        double sumExpense = 0;

        EventChoice filterEv = (EventChoice) filterEventCombo.getSelectedItem();
        int filterEventId = filterEv != null ? filterEv.eventId : -1;
        String filterCat = (String) filterCategoryCombo.getSelectedItem();

        List<RowData> rows = new ArrayList<>();
        for (Event ev : events) {
            int eid = ev.getEventId();
            sumIncome += manager.getTotalIncome(eid);
            sumExpense += manager.getTotalExpenses(eid);

            if (filterEventId >= 0 && eid != filterEventId) continue;
            for (BudgetEntry be : manager.getEntries(eid, null)) {
                if (!"ALL".equals(typeFilter) && !be.getEntryType().equals(typeFilter)) continue;
                if (filterCat != null && !"All Categories".equals(filterCat) && !be.getCategory().equals(filterCat)) continue;
                rows.add(new RowData(ev, be));
            }
        }

        incomeIndicatorVal.setText(Theme.signedMoney(sumIncome));
        expenseIndicatorVal.setText(Theme.signedMoney(-sumExpense));

        rows.sort(Comparator.comparing((RowData r) -> parseDateSafe(r.entry.getDateRecorded()))
                .thenComparingInt(r -> r.entry.getEntryId()).reversed());

        displayedEntries.clear();
        model.setRowCount(0);
        for (RowData r : rows) {
            displayedEntries.add(r.entry);
            boolean inc = r.entry.getEntryType().equals("INCOME");
            model.addRow(new Object[]{
                    r.entry.getDateRecorded(),
                    Theme.eventCode(r.event.getEventId()) + " " + r.event.getName(),
                    inc ? "Income" : "Expense",
                    r.entry.getCategory(),
                    r.entry.getDescription().isEmpty() ? "-" : r.entry.getDescription(),
                    Theme.signedMoney(inc ? r.entry.getAmount() : -r.entry.getAmount())
            });
        }
    }

    private static LocalDate parseDateSafe(String d) {
        try {
            return EventManager.parseDate(d);
        } catch (Exception ex) {
            return LocalDate.MIN;
        }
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

    private static final class RowData {
        final Event event;
        final BudgetEntry entry;
        RowData(Event event, BudgetEntry entry) {
            this.event = event;
            this.entry = entry;
        }
    }

    private static final class SegmentedButton extends JButton {
        private boolean selected;

        SegmentedButton(String text, boolean selected) {
            super(text);
            this.selected = selected;
            setFont(Theme.SMALL_BOLD);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(6, 12, 6, 12));
            updateColor();
        }

        @Override
        public void setSelected(boolean selected) {
            this.selected = selected;
            updateColor();
            repaint();
        }

        private void updateColor() {
            if ("Income".equals(getText())) {
                setForeground(selected ? Theme.GREEN : Theme.MUTED);
            } else if ("Expense".equals(getText())) {
                setForeground(selected ? Theme.RED : Theme.MUTED);
            } else {
                setForeground(selected ? Theme.TEXT : Theme.MUTED);
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (selected) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }
}
