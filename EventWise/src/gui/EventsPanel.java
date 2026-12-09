package gui;

import exception.DataFileException;
import exception.EventNotFoundException;
import model.BudgetEntry;
import model.Event;
import service.EventManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * My Events view: searchable & filterable 2-column grid of Event Cards on the left,
 * and live Event Financial Summary inspector on the right.
 */
public class EventsPanel extends JPanel {
    private final MainFrame frame;
    private final EventManager manager;

    private final JTextField searchField = new JTextField() {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(Theme.SUBTLE);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString("Search by Event ID (e.g. E001) or Event Name...",
                        getInsets().left, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        }
    };
    private final JComboBox<String> statusFilter = new JComboBox<>(
            new String[]{"All Statuses", "Healthy", "Near Limit", "Over Allocated"});

    private final JPanel cardsGrid = new JPanel(new GridLayout(0, 2, 14, 14));
    private final JPanel cardsContainer = new JPanel(new BorderLayout());

    // Right inspector fields
    private final JLabel inspName = Theme.label("Select an event", Theme.HEADING, Theme.TEXT);
    private final JLabel inspDate = Theme.label("Event Date: -", Theme.SMALL, Theme.MUTED);
    private final JLabel inspAllocated = Theme.label("RM 0.00", Theme.SMALL_BOLD, Theme.TEXT);
    private final JLabel inspIncome = Theme.label("RM 0.00", Theme.SMALL_BOLD, Theme.GREEN);
    private final JLabel inspExpenses = Theme.label("RM 0.00", Theme.SMALL_BOLD, Theme.RED);
    private final JLabel inspAvailable = Theme.label("RM 0.00", Theme.SMALL_BOLD, Theme.TEXT);
    private final JLabel inspRemaining = Theme.label("RM 0.00", Theme.HEADING, Theme.TEXT);
    private final JLabel inspTxCount = Theme.label("0", Theme.SMALL_BOLD, Theme.TEXT);
    private final JPanel inspTxList = new JPanel();
    private final FlatButton inspRecordBtn = FlatButton.primary("Record Event Transaction");

    public EventsPanel(MainFrame frame, EventManager manager) {
        this.frame = frame;
        this.manager = manager;

        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        // ---- Top Search + Status Filter + Create Button ----
        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);

        searchField.setFont(Theme.BODY);
        searchField.setForeground(Theme.TEXT);
        JPanel searchWrap = Theme.prefixedField(searchField, null, Icons.of(Icons.Kind.SEARCH, 15, Theme.SUBTLE));
        searchWrap.setPreferredSize(new Dimension(360, 40));
        searchField.setToolTipText("Search by Event ID (e.g. E001) or Event Name");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refresh(); }
            @Override public void removeUpdate(DocumentEvent e) { refresh(); }
            @Override public void changedUpdate(DocumentEvent e) { refresh(); }
        });

        JPanel rightControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightControls.setOpaque(false);
        Theme.styleCombo(statusFilter);
        statusFilter.setPreferredSize(new Dimension(160, 40));
        statusFilter.addActionListener(e -> refresh());

        FlatButton createBtn = FlatButton.primary("Create New Event");
        createBtn.setIcon(Icons.of(Icons.Kind.PLUS, 14, Color.WHITE));
        createBtn.addActionListener(e -> EventDialog.showCreate(frame, manager));

        rightControls.add(statusFilter);
        rightControls.add(createBtn);

        toolbar.add(searchWrap, BorderLayout.CENTER);
        toolbar.add(rightControls, BorderLayout.EAST);
        add(toolbar, BorderLayout.NORTH);

        // ---- Main Split: Cards Grid (65%) + Inspector (35%) ----
        JPanel split = new JPanel(new GridBagLayout());
        split.setOpaque(false);

        cardsGrid.setOpaque(false);
        JScrollPane gridScroll = Theme.verticalScrollPane(cardsGrid);
        gridScroll.setBorder(new EmptyBorder(0, 0, 0, 4));

        JPanel inspector = buildInspectorPanel();

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridy = 0;
        gc.fill = GridBagConstraints.BOTH;
        gc.weighty = 1.0;

        gc.gridx = 0;
        gc.weightx = 0.65;
        gc.insets = new Insets(0, 0, 0, 10);
        split.add(gridScroll, gc);

        gc.gridx = 1;
        gc.weightx = 0.35;
        gc.insets = new Insets(0, 8, 0, 0);
        split.add(inspector, gc);

        add(split, BorderLayout.CENTER);
    }

    private JPanel buildInspectorPanel() {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 14));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        JLabel title = Theme.label("Event Financial Summary", Theme.HEADING, Theme.TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(title);
        top.add(Box.createVerticalStrut(12));
        top.add(divider());
        top.add(Box.createVerticalStrut(12));

        inspName.setAlignmentX(Component.LEFT_ALIGNMENT);
        inspDate.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(inspName);
        top.add(Box.createVerticalStrut(3));
        top.add(inspDate);
        top.add(Box.createVerticalStrut(14));

        top.add(kvRow("Allocated Budget", inspAllocated));
        top.add(Box.createVerticalStrut(8));
        top.add(kvRow("Total Income", inspIncome));
        top.add(Box.createVerticalStrut(8));
        top.add(kvRow("Total Expenses", inspExpenses));
        top.add(Box.createVerticalStrut(8));
        top.add(kvRow("Available Funds", inspAvailable));
        top.add(Box.createVerticalStrut(10));
        top.add(divider());
        top.add(Box.createVerticalStrut(10));
        top.add(kvRow("Remaining Balance", inspRemaining));
        top.add(Box.createVerticalStrut(8));
        top.add(kvRow("Number of Transactions", inspTxCount));
        top.add(Box.createVerticalStrut(12));
        top.add(divider());
        top.add(Box.createVerticalStrut(10));
        JLabel histHeader = Theme.label("Transaction History", Theme.SMALL_BOLD, Theme.TEXT);
        histHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(histHeader);

        card.add(top, BorderLayout.NORTH);

        inspTxList.setOpaque(false);
        inspTxList.setLayout(new BoxLayout(inspTxList, BoxLayout.Y_AXIS));
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(inspTxList, BorderLayout.NORTH);
        card.add(Theme.scrollPane(holder), BorderLayout.CENTER);

        inspRecordBtn.setIcon(Icons.of(Icons.Kind.PLUS, 14, Color.WHITE));
        inspRecordBtn.addActionListener(e -> frame.navigateTo("transactions"));
        card.add(inspRecordBtn, BorderLayout.SOUTH);

        return card;
    }

    private JPanel kvRow(String key, JLabel val) {
        JPanel r = new JPanel(new BorderLayout());
        r.setOpaque(false);
        r.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        r.setAlignmentX(Component.LEFT_ALIGNMENT);
        r.add(Theme.label(key, Theme.SMALL, Theme.MUTED), BorderLayout.WEST);
        r.add(val, BorderLayout.EAST);
        return r;
    }

    private JSeparator divider() {
        JSeparator s = new JSeparator();
        s.setForeground(Theme.BORDER);
        s.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return s;
    }

    public void refresh() {
        String query = searchField.getText().trim().toLowerCase();
        String filter = (String) statusFilter.getSelectedItem();

        Event[] events = manager.getEvents();
        List<Event> matching = new ArrayList<>();
        for (Event ev : events) {
            String code = Theme.eventCode(ev.getEventId()).toLowerCase();
            boolean matchesQuery = query.isEmpty()
                    || ev.getName().toLowerCase().contains(query)
                    || code.contains(query)
                    || String.valueOf(ev.getEventId()).equals(query);
            if (!matchesQuery) continue;

            String badgeLabel = badgeLabelFor(ev.getEventId());
            if (filter != null && !filter.equals("All Statuses") && !filter.equals(badgeLabel)) continue;
            matching.add(ev);
        }

        cardsGrid.removeAll();
        int activeId = frame.getSelectedEventId();
        if (matching.isEmpty()) {
            cardsGrid.setLayout(new BorderLayout());
            JPanel empty = Theme.card();
            empty.setLayout(new BoxLayout(empty, BoxLayout.Y_AXIS));
            empty.add(Theme.label("No matching events found", Theme.HEADING, Theme.TEXT));
            empty.add(Box.createVerticalStrut(4));
            empty.add(Theme.label("Try clearing your search filter or create a new event.", Theme.SMALL, Theme.MUTED));
            cardsGrid.add(empty, BorderLayout.NORTH);
        } else {
            cardsGrid.setLayout(new GridLayout(0, 2, 14, 14));
            for (Event ev : matching) {
                cardsGrid.add(buildEventCard(ev, ev.getEventId() == activeId));
            }
        }
        cardsGrid.revalidate();
        cardsGrid.repaint();

        refreshInspector(activeId);
    }

    private JPanel buildEventCard(Event ev, boolean selected) {
        int id = ev.getEventId();
        JPanel card = Theme.card();
        if (selected) card.putClientProperty("card.selected", Boolean.TRUE);
        card.setLayout(new BorderLayout(0, 12));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        FX.hoverGlow(card);

        // Top row: ID + status pill
        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        topRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        topRow.add(Theme.label(Theme.eventCode(id), Theme.CAPTION, Theme.MUTED), BorderLayout.WEST);
        topRow.add(statusPillFor(id), BorderLayout.EAST);

        // Title + Date
        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.add(topRow);
        titleBox.add(Box.createVerticalStrut(4));
        JLabel nameLbl = Theme.label(ev.getName(), Theme.HEADING, Theme.TEXT);
        nameLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleBox.add(nameLbl);
        titleBox.add(Box.createVerticalStrut(2));
        JLabel dateLbl = Theme.label(ev.getEventDate(), Theme.SMALL, Theme.MUTED);
        dateLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleBox.add(dateLbl);

        // Financial 2x2 grid + remaining row
        double allocated = ev.getAllocatedBudget();
        double income = manager.getTotalIncome(id);
        double expenses = manager.getTotalExpenses(id);
        double available = allocated + income;
        double remaining = available - expenses;
        try {
            available = manager.getAvailableFunds(id);
            remaining = manager.getRemainingFunds(id);
        } catch (EventNotFoundException ignored) {}

        JPanel metrics = new JPanel(new GridLayout(2, 2, 12, 8));
        metrics.setOpaque(false);
        metrics.add(miniMetric("Allocated Budget", Theme.money(allocated), Theme.TEXT));
        metrics.add(miniMetric("Available Funds", Theme.money(available), Theme.TEXT));
        metrics.add(miniMetric("Total Income", Theme.signedMoney(income), Theme.GREEN));
        metrics.add(miniMetric("Total Expenses", Theme.signedMoney(-expenses), Theme.RED));

        JPanel remRow = new JPanel(new BorderLayout());
        remRow.setOpaque(false);
        remRow.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER),
                new EmptyBorder(10, 0, 2, 0)));
        remRow.add(Theme.label("Remaining Balance", Theme.SMALL, Theme.MUTED), BorderLayout.WEST);
        remRow.add(Theme.label(Theme.money(remaining), Theme.HEADING,
                remaining < 0 ? Theme.RED : Theme.TEXT), BorderLayout.EAST);

        JPanel centerBox = new JPanel(new BorderLayout(0, 10));
        centerBox.setOpaque(false);
        centerBox.add(metrics, BorderLayout.CENTER);
        centerBox.add(remRow, BorderLayout.SOUTH);

        // Action Buttons
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        actions.setOpaque(false);

        FlatButton viewBtn = FlatButton.soft("View Details", Theme.PRIMARY_DARK, Theme.PRIMARY_SOFT);
        viewBtn.setBorder(new EmptyBorder(6, 10, 6, 10));
        viewBtn.addActionListener(e -> frame.selectEvent(id));

        FlatButton editBtn = FlatButton.outline("Edit");
        editBtn.setBorder(new EmptyBorder(6, 10, 6, 10));
        editBtn.addActionListener(e -> EventDialog.showEdit(frame, manager, ev));

        FlatButton delBtn = FlatButton.soft("Delete", Theme.PINK, Theme.PINK_SOFT);
        delBtn.setBorder(new EmptyBorder(6, 10, 6, 10));
        delBtn.addActionListener(e -> deleteEvent(ev));

        actions.add(viewBtn);
        actions.add(editBtn);
        actions.add(delBtn);

        card.add(titleBox, BorderLayout.NORTH);
        card.add(centerBox, BorderLayout.CENTER);
        card.add(actions, BorderLayout.SOUTH);

        card.addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                frame.selectEvent(id);
            }
        });
        return card;
    }

    private JPanel miniMetric(String label, String value, Color valColor) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(Theme.label(label, Theme.CAPTION, Theme.MUTED));
        p.add(Box.createVerticalStrut(2));
        p.add(Theme.label(value, Theme.SMALL_BOLD, valColor));
        return p;
    }

    private String badgeLabelFor(int eventId) {
        try {
            String s = manager.getBudgetStatus(eventId);
            if (s.equals("OVER")) return "Over Allocated";
            if (s.equals("CRITICAL") || s.equals("WARNING")) return "Near Limit";
            return "Healthy";
        } catch (EventNotFoundException ex) {
            return "Healthy";
        }
    }

    private JLabel statusPillFor(int eventId) {
        String label = badgeLabelFor(eventId);
        if (label.equals("Over Allocated")) return Theme.pill(label, Theme.RED, Theme.RED_SOFT);
        if (label.equals("Near Limit")) return Theme.pill(label, Theme.AMBER, Theme.AMBER_SOFT);
        return Theme.pill(label, Theme.GREEN, Theme.GREEN_SOFT);
    }

    private void deleteEvent(Event ev) {
        int ok = JOptionPane.showConfirmDialog(this,
                "Delete \"" + ev.getName() + "\" and ALL its income and expenses?\nThis cannot be undone.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok != JOptionPane.YES_OPTION) return;
        try {
            manager.deleteEvent(ev.getEventId());
            frame.refreshAll(-1);
        } catch (EventNotFoundException | DataFileException ex) {
            Theme.showError(this, ex);
        }
    }

    private void refreshInspector(int eventId) {
        inspTxList.removeAll();
        if (eventId < 0) {
            inspName.setText("No Event Selected");
            inspDate.setText("Select or create an event to inspect details.");
            inspAllocated.setText("RM 0.00");
            inspIncome.setText("RM 0.00");
            inspExpenses.setText("RM 0.00");
            inspAvailable.setText("RM 0.00");
            inspRemaining.setText("RM 0.00");
            inspTxCount.setText("0");
            inspRecordBtn.setEnabled(false);
            inspTxList.revalidate();
            inspTxList.repaint();
            return;
        }
        try {
            Event ev = manager.findEvent(eventId);
            double allocated = ev.getAllocatedBudget();
            double income = manager.getTotalIncome(eventId);
            double expenses = manager.getTotalExpenses(eventId);
            double available = manager.getAvailableFunds(eventId);
            double remaining = manager.getRemainingFunds(eventId);
            BudgetEntry[] entries = manager.getEntries(eventId, null);

            inspName.setText(ev.getName());
            inspDate.setText("Event Date: " + ev.getEventDate());
            inspAllocated.setText(Theme.money(allocated));
            inspIncome.setText(Theme.money(income));
            inspExpenses.setText(Theme.money(expenses));
            inspAvailable.setText(Theme.money(available));
            inspRemaining.setText(Theme.money(remaining));
            inspRemaining.setForeground(remaining < 0 ? Theme.RED : Theme.TEXT);
            inspTxCount.setText(String.valueOf(entries.length));
            inspRecordBtn.setEnabled(true);

            if (entries.length == 0) {
                inspTxList.add(Theme.label("No transactions recorded yet.", Theme.SMALL, Theme.MUTED));
            } else {
                for (int i = entries.length - 1; i >= 0; i--) {
                    BudgetEntry be = entries[i];
                    boolean inc = be.getEntryType().equals("INCOME");
                    JPanel row = new JPanel(new BorderLayout(8, 0));
                    row.setOpaque(false);
                    row.setBorder(new EmptyBorder(6, 0, 6, 0));
                    row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

                    JPanel left = new JPanel();
                    left.setOpaque(false);
                    left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
                    left.add(Theme.label(be.getCategory(), Theme.SMALL_BOLD, Theme.TEXT));
                    left.add(Theme.label(be.getDateRecorded(), Theme.CAPTION, Theme.MUTED));

                    JLabel amt = Theme.label(
                            Theme.signedMoney(inc ? be.getAmount() : -be.getAmount()),
                            Theme.SMALL_BOLD, inc ? Theme.GREEN : Theme.RED);

                    row.add(left, BorderLayout.CENTER);
                    row.add(amt, BorderLayout.EAST);
                    inspTxList.add(row);
                }
            }
        } catch (EventNotFoundException ex) {
            Theme.showError(this, ex);
        }
        inspTxList.revalidate();
        inspTxList.repaint();
    }
}
