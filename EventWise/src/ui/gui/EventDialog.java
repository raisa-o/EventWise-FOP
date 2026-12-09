package ui.gui;

import ui.exception.DataFileException;
import ui.exception.DuplicateEventException;
import ui.exception.EventNotFoundException;
import ui.exception.InvalidBudgetException;
import ui.exception.InvalidDateException;
import ui.model.Event;
import ui.service.EventManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Modal dialog for creating or editing a student event, matching the clean modal design in the video.
 */
public class EventDialog extends JDialog {
    private final MainFrame frame;
    private final EventManager manager;
    private final Event editing;

    private final JTextField nameField = Theme.textField("e.g. Spring Robotics Expo");
    private final JTextField budgetField = new JTextField();
    private final JTextField dateField = Theme.textField("15/12/2026");

    private EventDialog(MainFrame frame, EventManager manager, Event editing) {
        super(frame, editing == null ? "Create New Event" : "Edit Event", true);
        this.frame = frame;
        this.manager = manager;
        this.editing = editing;

        setUndecorated(false);
        setResizable(false);
        getContentPane().setBackground(Color.WHITE);

        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setBackground(Color.WHITE);
        root.setBorder(new EmptyBorder(22, 24, 22, 24));

        // Header
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.add(Theme.label(editing == null ? "Create New Event" : "Edit Event (" + Theme.eventCode(editing.getEventId()) + ")",
                Theme.TITLE, Theme.TEXT));
        titleBox.add(Box.createVerticalStrut(3));
        titleBox.add(Theme.label(editing == null
                        ? "Event ID is assigned automatically upon saving."
                        : "Update the event name, allocated budget, or date.",
                Theme.SMALL, Theme.MUTED));
        header.add(titleBox, BorderLayout.CENTER);
        root.add(header, BorderLayout.NORTH);

        // Form Body
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        nameField.setPreferredSize(new Dimension(380, 40));
        nameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        budgetField.setFont(Theme.BODY);
        budgetField.setForeground(Theme.TEXT);
        JPanel budgetWrap = Theme.prefixedField(budgetField, "RM", null);
        budgetWrap.setPreferredSize(new Dimension(380, 40));
        budgetWrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        dateField.setPreferredSize(new Dimension(380, 40));
        dateField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        if (editing != null) {
            nameField.setText(editing.getName());
            budgetField.setText(String.format("%.2f", editing.getAllocatedBudget()));
            dateField.setText(editing.getEventDate());
        } else {
            budgetField.setText("3500.00");
        }

        form.add(Theme.labeled("Event Name", nameField));
        form.add(Box.createVerticalStrut(14));
        form.add(Theme.labeled("Allocated Budget (RM)", budgetWrap));
        form.add(Box.createVerticalStrut(14));
        form.add(Theme.labeled("Event Date (DD/MM/YYYY)", dateField));
        root.add(form, BorderLayout.CENTER);

        // Footer
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);
        FlatButton cancelBtn = FlatButton.outline("Cancel");
        cancelBtn.addActionListener(e -> dispose());

        FlatButton saveBtn = FlatButton.primary(editing == null ? "Create Event" : "Save Changes");
        if (editing == null) saveBtn.setIcon(Icons.of(Icons.Kind.PLUS, 14, Color.WHITE));
        saveBtn.addActionListener(e -> save());

        footer.add(cancelBtn);
        footer.add(saveBtn);
        root.add(footer, BorderLayout.SOUTH);

        nameField.addActionListener(e -> budgetField.requestFocus());
        budgetField.addActionListener(e -> dateField.requestFocus());
        dateField.addActionListener(e -> save());

        setContentPane(root);
        pack();
        setMinimumSize(new Dimension(440, getHeight()));
        setLocationRelativeTo(frame);
    }

    public static void showCreate(MainFrame frame, EventManager manager) {
        new EventDialog(frame, manager, null).setVisible(true);
    }

    public static void showEdit(MainFrame frame, EventManager manager, Event ev) {
        new EventDialog(frame, manager, ev).setVisible(true);
    }

    private void save() {
        try {
            Event saved;
            if (editing == null) {
                saved = manager.addEvent(nameField.getText(), dateField.getText(), budgetField.getText());
            } else {
                saved = manager.updateEvent(editing.getEventId(), nameField.getText(), dateField.getText(), budgetField.getText());
            }
            frame.refreshAll(saved.getEventId());
            dispose();
        } catch (InvalidBudgetException | InvalidDateException | DuplicateEventException
                 | EventNotFoundException | DataFileException ex) {
            Theme.showError(this, ex);
        }
    }
}
