package gui;

import exception.*;
import model.Event;
import service.EventManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/** Feature 1: Event Management (create, edit, delete, choose the active event). */
public class EventsPanel extends JPanel {
    private final MainFrame frame;
    private final EventManager manager;
    private final JTextField nameField = new JTextField(18);
    private final JTextField dateField = new JTextField(10);
    private final JTextField budgetField = new JTextField(10);
    private final FlatButton saveBtn = new FlatButton("Create Event", Theme.PRIMARY);
    private final FlatButton cancelBtn = new FlatButton("Cancel", Theme.MUTED);
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Event Name", "Event Date", "Allocated Budget", "Days Left"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private int editingId = -1;
    private boolean refreshing = false;

    public EventsPanel(MainFrame frame, EventManager manager) {
        this.frame = frame;
        this.manager = manager;
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel form = Theme.card();
        form.setLayout(new FlowLayout(FlowLayout.LEFT, 14, 0));
        form.add(Theme.labeled("Event name", nameField));
        form.add(Theme.labeled("Event date (DD/MM/YYYY)", dateField));
        form.add(Theme.labeled("Allocated budget (RM)", budgetField));
        saveBtn.addActionListener(e -> save());
        form.add(Theme.labeled(" ", saveBtn));
        cancelBtn.addActionListener(e -> cancelEdit());
        cancelBtn.setVisible(false);
        form.add(Theme.labeled(" ", cancelBtn));
        nameField.addActionListener(e -> dateField.requestFocus());
        dateField.addActionListener(e -> budgetField.requestFocus());
        budgetField.addActionListener(e -> save());
        add(form, BorderLayout.NORTH);

        Theme.styleTable(table);
        Theme.align(table, 0, SwingConstants.CENTER);
        Theme.align(table, 1, SwingConstants.LEFT);
        Theme.align(table, 2, SwingConstants.CENTER);
        Theme.rightAlign(table, 3);
        Theme.align(table, 4, SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        // clicking a row makes it the active event for every tab
        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting() || refreshing) return;
            int row = table.getSelectedRow();
            if (row >= 0) {
                cancelEdit();
                frame.selectEvent((Integer) model.getValueAt(row, 0));
            }
        });
        add(Theme.roundTable(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(Theme.label("Tip: click an event to make it the active event in every tab.",
                new Font("SansSerif", Font.PLAIN, 12), Theme.MUTED), BorderLayout.WEST);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        FlatButton edit = new FlatButton("Edit Selected", Theme.DARK);
        edit.addActionListener(e -> startEdit());
        FlatButton del = new FlatButton("Delete Selected", Theme.RED);
        del.addActionListener(e -> deleteSelected());
        buttons.add(edit);
        buttons.add(del);
        bottom.add(buttons, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);
    }

    private void save() {
        try {
            Event ev;
            if (editingId < 0)
                ev = manager.addEvent(nameField.getText(), dateField.getText(), budgetField.getText());
            else
                ev = manager.updateEvent(editingId, nameField.getText(), dateField.getText(), budgetField.getText());
            clearForm();
            frame.refreshAll(ev.getEventId());
            frame.selectEvent(ev.getEventId());
        } catch (InvalidBudgetException | InvalidDateException | DuplicateEventException
                 | EventNotFoundException | DataFileException ex) {
            Theme.showError(this, ex);
        }
    }

    private void startEdit() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an event in the table first.");
            return;
        }
        try {
            Event ev = manager.findEvent((Integer) model.getValueAt(row, 0));
            editingId = ev.getEventId();
            nameField.setText(ev.getName());
            dateField.setText(ev.getEventDate());
            budgetField.setText(String.valueOf(ev.getAllocatedBudget()));
            saveBtn.setText("Save Changes");
            cancelBtn.setVisible(true);
            nameField.requestFocus();
        } catch (EventNotFoundException ex) {
            Theme.showError(this, ex);
        }
    }

    private void cancelEdit() {
        if (editingId >= 0) clearForm();
    }

    private void clearForm() {
        editingId = -1;
        nameField.setText("");
        dateField.setText("");
        budgetField.setText("");
        saveBtn.setText("Create Event");
        cancelBtn.setVisible(false);
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an event in the table first.");
            return;
        }
        int id = (Integer) model.getValueAt(row, 0);
        String name = (String) model.getValueAt(row, 1);
        int ok = JOptionPane.showConfirmDialog(this,
                "Delete \"" + name + "\" and ALL its income and expenses?\nThis cannot be undone.",
                "Confirm delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok != JOptionPane.YES_OPTION) return;
        try {
            manager.deleteEvent(id);
            clearForm();
            frame.refreshAll(-1);
        } catch (EventNotFoundException | DataFileException ex) {
            Theme.showError(this, ex);
        }
    }

    public void refresh() {
        refreshing = true;
        model.setRowCount(0);
        Event[] events = manager.getEvents();
        int active = frame.getSelectedEventId();
        for (int i = 0; i < events.length; i++) {
            String days;
            try {
                long d = EventManager.daysUntil(events[i].getEventDate());
                days = d < 0 ? "Past" : (d == 0 ? "Today" : d + " days");
            } catch (InvalidDateException ex) {
                days = "?";
            }
            model.addRow(new Object[]{events[i].getEventId(), events[i].getName(),
                    events[i].getEventDate(), Theme.money(events[i].getAllocatedBudget()), days});
            if (events[i].getEventId() == active) table.setRowSelectionInterval(i, i);
        }
        refreshing = false;
    }
}
