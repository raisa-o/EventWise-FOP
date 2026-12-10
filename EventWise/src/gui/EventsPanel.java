package gui;

import arrays.EventNotFoundException;
import java.awt.BorderLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import model.Event;

/** My Events screen: table of all events; clicking a row makes it the active event. */
public class EventsPanel extends JPanel {

    private final MainFrame frame;

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[][] {},
            new Object[] {"ID", "Event", "Date", "Budget", "Income", "Expenses", "Remaining", "Status"}) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private boolean refreshing = false;

    public EventsPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout(0, 16));
        setOpaque(false);
        setBorder(new EmptyBorder(6, 32, 28, 32));

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        toolbar.add(Theme.label("Click a row to make that event the active one.", Theme.LABEL, Theme.TEXT_MUTED),
                BorderLayout.WEST);
        JButton createButton = Theme.primaryButton("+ Create Event");
        createButton.addActionListener(e -> new CreateEventDialog(frame).setVisible(true));
        toolbar.add(createButton, BorderLayout.EAST);
        add(toolbar, BorderLayout.NORTH);

        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 14));
        card.add(Theme.heading("All events", "Figures come straight from each event's income and expenses."),
                BorderLayout.NORTH);

        Theme.styleTable(table);
        Theme.align(table, 3, SwingConstants.RIGHT);
        Theme.align(table, 4, SwingConstants.RIGHT);
        Theme.align(table, 5, SwingConstants.RIGHT);
        Theme.align(table, 6, SwingConstants.RIGHT);
        Theme.pillColumn(table, 7);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Theme.widths(table, new int[] {60, 160, 100, 120, 120, 120, 120, 120});
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!refreshing && !e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                String id = (String) tableModel.getValueAt(table.getSelectedRow(), 0);
                if (!id.equals(frame.getSelectedEventId())) {
                    frame.selectEvent(id);
                }
            }
        });
        card.add(Theme.scroll(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new BorderLayout());
        actions.setOpaque(false);
        JButton deleteButton = Theme.dangerButton("Delete selected event");
        deleteButton.addActionListener(e -> deleteSelected());
        actions.add(deleteButton, BorderLayout.EAST);
        card.add(actions, BorderLayout.SOUTH);

        add(card, BorderLayout.CENTER);
    }

    private void deleteSelected() {
        Event event = frame.getSelectedEvent();
        if (event == null) {
            Theme.showError(this, "No event selected", "Select an event in the table first.");
            return;
        }
        boolean confirmed = Theme.showConfirm(this, "Delete event",
                "Delete \"" + event.getEventName() + "\" (" + event.getEventId()
                + ") and all its transactions? This cannot be undone.");
        if (!confirmed) {
            return;
        }
        try {
            frame.getManager().deleteEvent(event.getEventId());
            Event[] remaining = frame.getManager().getAllEvents();
            frame.selectEvent(remaining.length > 0 ? remaining[0].getEventId() : null);
            frame.saveData();
        } catch (EventNotFoundException ex) {
            Theme.showError(this, "Event not found", ex.getMessage());
        }
    }

    // Status label: over 100% = overspent, over 80% = near limit
    private static String statusOf(Event event) {
        double available = event.getTotalAvailableFunds();
        double expenses = event.getTotalExpenses();
        if (available > 0 && expenses > available || available <= 0 && expenses > 0) {
            return "OVERSPENT";
        }
        if (available > 0 && expenses / available > 0.80) {
            return "NEAR LIMIT";
        }
        return "ON TRACK";
    }

    public void refresh() {
        refreshing = true;
        tableModel.setRowCount(0);
        Event[] events = frame.getManager().getAllEvents();
        for (int i = 0; i < events.length; i++) {
            Event e = events[i];
            tableModel.addRow(new Object[] {
                e.getEventId(),
                e.getEventName(),
                e.getEventDate(),
                Theme.money2(e.getAllocatedBudget()),
                "+" + Theme.money2(e.getTotalIncome()),
                "-" + Theme.money2(e.getTotalExpenses()),
                Theme.money2(e.getRemainingBalance()),
                statusOf(e)
            });
            if (e.getEventId().equals(frame.getSelectedEventId())) {
                table.setRowSelectionInterval(i, i);
            }
        }
        refreshing = false;
    }
}
