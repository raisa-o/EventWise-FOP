package gui;

import arrays.DuplicateEventException;
import arrays.InvalidAmountException;
import arrays.InvalidInputException;
import java.awt.BorderLayout;
import java.awt.Dimension;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import model.Event;

/** Create Event form: calls EventManager.addEvent and shows errors in red. */
public class CreateEventDialog extends JDialog {

    private final MainFrame frame;
    private final JTextField nameField = Theme.textField("e.g. Leadership Camp");
    private final JTextField budgetField = Theme.textField("e.g. 2000");
    private final JTextField dateField = Theme.textField("dd/mm/yyyy");
    private final JLabel errorLabel = Theme.label(" ", Theme.LABEL, Theme.RED);

    public CreateEventDialog(MainFrame frame) {
        super(frame, "Create Event", true);
        this.frame = frame;

        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(Theme.BG);
        outer.setBorder(new EmptyBorder(18, 18, 18, 18));

        JPanel card = Theme.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(24, 26, 22, 26));

        card.add(Theme.labelLeft("Create event", Theme.H2, Theme.TEXT));
        card.add(Box.createVerticalStrut(4));
        card.add(Theme.labelLeft("Every event has its own budget, income and expenses.", Theme.LABEL, Theme.TEXT_MUTED));
        card.add(Box.createVerticalStrut(18));

        card.add(field("Event name", nameField));
        card.add(Box.createVerticalStrut(14));
        card.add(field("Allocated budget (RM)", budgetField));
        card.add(Box.createVerticalStrut(14));
        card.add(field("Event date (dd/mm/yyyy)", dateField));
        card.add(Box.createVerticalStrut(12));

        errorLabel.setAlignmentX(0.0f);
        card.add(errorLabel);
        card.add(Box.createVerticalStrut(14));

        JPanel buttons = new JPanel();
        buttons.setOpaque(false);
        buttons.setLayout(new BoxLayout(buttons, BoxLayout.X_AXIS));
        buttons.setAlignmentX(0.0f);
        buttons.add(Box.createHorizontalGlue());
        JButton cancel = Theme.softButton("Cancel");
        cancel.addActionListener(e -> dispose());
        buttons.add(cancel);
        buttons.add(Box.createHorizontalStrut(10));
        JButton create = Theme.primaryButton("Save Event");
        create.addActionListener(e -> save());
        buttons.add(create);
        card.add(buttons);

        outer.add(card, BorderLayout.CENTER);
        setContentPane(outer);
        pack();
        setSize(new Dimension(470, getHeight()));
        setResizable(false);
        setLocationRelativeTo(frame);
        getRootPane().setDefaultButton(create);
    }

    private JPanel field(String caption, JTextField input) {
        input.setPreferredSize(new Dimension(380, 42));
        input.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        JPanel p = Theme.labeled(caption, input);
        p.setAlignmentX(0.0f);
        return p;
    }

    private void save() {
        errorLabel.setText(" ");

        // check the budget is a number within range
        double budget;
        try {
            budget = Double.parseDouble(budgetField.getText().trim());
        } catch (NumberFormatException e) {
            errorLabel.setText("Budget must be a number, for example 2000.");
            return;
        }
        if (budget > 0 && budget < 0.01) {
            errorLabel.setText("Budget must be at least RM 0.01.");
            return;
        }
        if (budget > Theme.MAX_AMOUNT) {
            errorLabel.setText("Budget cannot be more than " + Theme.money2(Theme.MAX_AMOUNT) + ".");
            return;
        }

        // reject impossible dates like 31/02/2027
        String date = dateField.getText().trim();
        if (!isRealDate(date)) {
            errorLabel.setText("Date must be a real date in dd/mm/yyyy, for example 20/12/2026.");
            return;
        }

        try {
            frame.getManager().addEvent(nameField.getText(), budget, date);
            Event[] all = frame.getManager().getAllEvents();
            frame.saveData();
            if (all.length > 0) {
                frame.selectEvent(all[all.length - 1].getEventId());
            } else {
                frame.refreshAll();
            }
            dispose();
        } catch (InvalidInputException ex) {
            errorLabel.setText(ex.getMessage());
        } catch (InvalidAmountException ex) {
            errorLabel.setText(ex.getMessage());
        } catch (DuplicateEventException ex) {
            errorLabel.setText(ex.getMessage());
        }
    }

    // True only for a real date in dd/MM/yyyy
    private static boolean isRealDate(String date) {
        try {
            LocalDate.parse(date, DateTimeFormatter.ofPattern("dd/MM/uuuu")
                    .withResolverStyle(ResolverStyle.STRICT));
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }
}
