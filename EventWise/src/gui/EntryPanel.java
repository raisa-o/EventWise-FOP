package gui;

import exception.*;
import model.BudgetEntry;
import model.Category;
import service.EventManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/** Features 2 and 3: one panel class reused for Expense Management and Income Management. */
public class EntryPanel extends JPanel {
    private final MainFrame frame;
    private final EventManager manager;
    private final boolean income;
    private final String type;
    private final JComboBox<Category> categoryBox;
    private final JTextField descField = new JTextField(20);
    private final JTextField amountField = new JTextField(10);
    private final FlatButton saveBtn;
    private final FlatButton cancelBtn = new FlatButton("Cancel", Theme.MUTED);
    private final JLabel totalLabel = Theme.label(" ", Theme.HEADING, Theme.TEXT);
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Category", "Description", "Amount", "Date"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private int editingId = -1;
    private int lastEventId = -2;

    public EntryPanel(MainFrame frame, EventManager manager, boolean income) {
        this.frame = frame;
        this.manager = manager;
        this.income = income;
        this.type = income ? "INCOME" : "EXPENSE";
        this.categoryBox = new JComboBox<>(manager.getCategories(type));
        this.saveBtn = new FlatButton(addText(), income ? Theme.GREEN : Theme.PRIMARY);

        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel form = Theme.card();
        form.setLayout(new FlowLayout(FlowLayout.LEFT, 14, 0));
        form.add(Theme.labeled(income ? "Income type" : "Expense category", categoryBox));
        form.add(Theme.labeled("Description", descField));
        form.add(Theme.labeled("Amount (RM)", amountField));
        saveBtn.addActionListener(e -> save());
        form.add(Theme.labeled(" ", saveBtn));
        cancelBtn.addActionListener(e -> cancelEdit());
        cancelBtn.setVisible(false);
        form.add(Theme.labeled(" ", cancelBtn));
        descField.addActionListener(e -> amountField.requestFocus());
        amountField.addActionListener(e -> save());
        add(form, BorderLayout.NORTH);

        Theme.styleTable(table);
        Theme.align(table, 0, SwingConstants.CENTER);
        Theme.align(table, 1, SwingConstants.LEFT);
        Theme.align(table, 2, SwingConstants.LEFT);
        Theme.rightAlign(table, 3);
        Theme.align(table, 4, SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(Theme.roundTable(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(totalLabel, BorderLayout.WEST);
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

    private String addText() { return income ? "Record Income" : "Record Expense"; }

    private void save() {
        Category c = (Category) categoryBox.getSelectedItem();
        String cat = c == null ? "" : c.getName();
        int eventId = frame.getSelectedEventId();   // -1 when no event: backend throws EventNotFoundException
        try {
            if (editingId >= 0) {
                manager.updateEntry(editingId, cat, descField.getText(), amountField.getText());
                clearForm();
                frame.refreshAll();
                return;
            }
            String before = eventId < 0 ? "OK" : manager.getBudgetStatus(eventId);
            if (income) manager.addIncome(eventId, cat, descField.getText(), amountField.getText());
            else manager.addExpense(eventId, cat, descField.getText(), amountField.getText());
            descField.setText("");
            amountField.setText("");
            frame.refreshAll();
            if (!income) warnIfWorse(eventId, before);
            descField.requestFocus();
        } catch (EventNotFoundException | EntryNotFoundException | InvalidCategoryException
                 | InvalidAmountException | DataFileException ex) {
            Theme.showError(this, ex);
        }
    }

    /** Pop-up when a new expense pushes the budget into a worse status. */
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

    private void startEdit() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a row in the table first.");
            return;
        }
        try {
            BudgetEntry e = manager.findEntry((Integer) model.getValueAt(row, 0));
            editingId = e.getEntryId();
            for (int i = 0; i < categoryBox.getItemCount(); i++)
                if (categoryBox.getItemAt(i).getName().equals(e.getCategory())) categoryBox.setSelectedIndex(i);
            descField.setText(e.getDescription());
            amountField.setText(String.valueOf(e.getAmount()));
            saveBtn.setText("Save Changes");
            cancelBtn.setVisible(true);
            descField.requestFocus();
        } catch (EntryNotFoundException ex) {
            Theme.showError(this, ex);
        }
    }

    private void cancelEdit() {
        if (editingId >= 0) clearForm();
    }

    private void clearForm() {
        editingId = -1;
        descField.setText("");
        amountField.setText("");
        saveBtn.setText(addText());
        cancelBtn.setVisible(false);
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a row in the table first.");
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this, "Delete this record?", "Confirm delete",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok != JOptionPane.YES_OPTION) return;
        try {
            manager.deleteEntry((Integer) model.getValueAt(row, 0));
            cancelEdit();
            frame.refreshAll();
        } catch (EntryNotFoundException | DataFileException ex) {
            Theme.showError(this, ex);
        }
    }

    public void refresh() {
        int id = frame.getSelectedEventId();
        if (id != lastEventId) {      // switched event: drop any half-finished edit
            cancelEdit();
            lastEventId = id;
        }
        model.setRowCount(0);
        if (id < 0) {
            totalLabel.setText("No event selected. Create one in the Events tab.");
            return;
        }
        BudgetEntry[] list = manager.getEntries(id, type);
        for (int i = 0; i < list.length; i++)
            model.addRow(new Object[]{list[i].getEntryId(), list[i].getCategory(),
                    list[i].getDescription(), Theme.money(list[i].getAmount()), list[i].getDateRecorded()});
        double total = income ? manager.getTotalIncome(id) : manager.getTotalExpenses(id);
        totalLabel.setText("Total " + (income ? "income" : "expenses") + ": " + Theme.money(total)
                + "   (" + list.length + " record" + (list.length == 1 ? "" : "s") + ")");
    }
}
