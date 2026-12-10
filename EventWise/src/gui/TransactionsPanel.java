package gui;

import arrays.InvalidAmountException;
import arrays.InvalidInputException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import model.Event;
import model.Transaction;

/** Transactions screen: record income/expenses and view the history. */
public class TransactionsPanel extends JPanel {

    private static final String[] INCOME_CATEGORIES = {"Sponsorship", "Ticket Sales", "Other"};
    private static final String[] EXPENSE_CATEGORIES = {"Food", "Decoration", "Transportation", "Venue Rental", "Other"};

    private final MainFrame frame;

    private final Segmented typeSwitch = new Segmented();
    private final JComboBox<String> categoryCombo = new JComboBox<>();
    private final JTextField amountField = Theme.textField("e.g. 500");
    private final JTextField descriptionField = Theme.textField("e.g. Company A sponsorship");
    private final JTextField dateField = Theme.textField("dd/mm/yyyy");
    private final JLabel errorLabel = Theme.label(" ", Theme.LABEL, Theme.RED);
    private final JLabel recordingFor = Theme.label("No event selected", Theme.LABEL, Theme.TEXT_MUTED);
    private final JButton saveButton = Theme.primaryButton("Add Income");

    private final JLabel incomeTotal = Theme.label("", Theme.BOLD, Theme.GREEN);
    private final JLabel expenseTotal = Theme.label("", Theme.BOLD, Theme.RED);
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[][] {},
            new Object[] {"Date", "Category", "Description", "Type", "Amount"}) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private boolean recordingExpense = false;

    public TransactionsPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout(18, 0));
        setOpaque(false);
        setBorder(new EmptyBorder(6, 32, 28, 32));

        Theme.styleCombo(categoryCombo, 340);
        dateField.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        setType(false);

        JPanel left = buildForm();
        left.setPreferredSize(new Dimension(360, 0));
        add(left, BorderLayout.WEST);
        add(buildHistory(), BorderLayout.CENTER);
    }

    private JPanel buildForm() {
        JPanel card = Theme.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        card.add(Theme.labelLeft("Record a transaction", Theme.H3, Theme.TEXT));
        card.add(Box.createVerticalStrut(2));
        recordingFor.setAlignmentX(0.0f);
        card.add(recordingFor);
        card.add(Box.createVerticalStrut(16));

        typeSwitch.setAlignmentX(0.0f);
        typeSwitch.addChangeListener(() -> setType(typeSwitch.isSecondSelected()));
        card.add(typeSwitch);
        card.add(Box.createVerticalStrut(16));

        card.add(field("Category", categoryCombo));
        card.add(Box.createVerticalStrut(12));
        card.add(field("Amount (RM)", amountField));
        card.add(Box.createVerticalStrut(12));
        card.add(field("Description", descriptionField));
        card.add(Box.createVerticalStrut(12));
        card.add(field("Date (dd/mm/yyyy)", dateField));
        card.add(Box.createVerticalStrut(10));

        errorLabel.setAlignmentX(0.0f);
        card.add(errorLabel);
        card.add(Box.createVerticalStrut(10));

        saveButton.setAlignmentX(0.0f);
        saveButton.addActionListener(e -> saveTransaction());
        card.add(saveButton);
        card.add(Box.createVerticalGlue());
        return card;
    }

    private JPanel field(String caption, JComponent input) {
        input.setPreferredSize(new Dimension(300, 40));
        input.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        JPanel p = Theme.labeled(caption, input);
        p.setAlignmentX(0.0f);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        return p;
    }

    private JPanel buildHistory() {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 12));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(Theme.heading("Transaction history", "Newest first"), BorderLayout.WEST);
        JPanel totals = new JPanel(new GridLayout(1, 2, 18, 0));
        totals.setOpaque(false);
        totals.add(incomeTotal);
        totals.add(expenseTotal);
        head.add(totals, BorderLayout.EAST);
        card.add(head, BorderLayout.NORTH);

        Theme.styleTable(table);
        Theme.pillColumn(table, 3);
        Theme.align(table, 4, SwingConstants.RIGHT);
        Theme.widths(table, new int[] {104, 112, 108, 88, 136});
        card.add(Theme.scroll(table), BorderLayout.CENTER);
        return card;
    }

    private void setType(boolean expense) {
        recordingExpense = expense;
        categoryCombo.removeAllItems();
        String[] list = expense ? EXPENSE_CATEGORIES : INCOME_CATEGORIES;
        for (int i = 0; i < list.length; i++) {
            categoryCombo.addItem(list[i]);
        }
        saveButton.setText(expense ? "Add Expense" : "Add Income");
        errorLabel.setText(" ");
    }

    public void refresh() {
        Event event = frame.getSelectedEvent();
        tableModel.setRowCount(0);
        if (event == null) {
            recordingFor.setText("No event selected - create one in My Events");
            incomeTotal.setText("");
            expenseTotal.setText("");
            return;
        }
        recordingFor.setText("Recording for " + event.getEventId() + " - " + event.getEventName());

        for (int i = event.getTransactionCount() - 1; i >= 0; i--) {
            Transaction tx = event.getTransaction(i);
            if (tx == null) {
                continue;
            }
            boolean income = tx.getSignedAmount() > 0;
            tableModel.addRow(new Object[] {
                tx.getDate(),
                tx.getCategory(),
                tx.getDescription() == null || tx.getDescription().isEmpty() ? "-" : tx.getDescription(),
                income ? "Income" : "Expense",
                (income ? "+" : "-") + Theme.money2(tx.getAmount())
            });
        }
        incomeTotal.setText("Income " + Theme.money2(event.getTotalIncome()));
        expenseTotal.setText("Expenses " + Theme.money2(event.getTotalExpenses()));
    }

    private void saveTransaction() {
        errorLabel.setText(" ");
        Event event = frame.getSelectedEvent();
        if (event == null) {
            errorLabel.setText("Create an event first, then record transactions against it.");
            return;
        }

        String category = (String) categoryCombo.getSelectedItem();
        String description = descriptionField.getText().trim();
        String date = dateField.getText().trim();

        double amount;
        try {
            amount = Double.parseDouble(amountField.getText().trim());
        } catch (NumberFormatException e) {
            errorLabel.setText("Amount must be a number, for example 500.");
            return;
        }
        if (amount > 0 && amount < 0.01) {
            errorLabel.setText("Amount must be at least RM 0.01.");
            return;
        }
        if (amount > Theme.MAX_AMOUNT) {
            errorLabel.setText("Amount cannot be more than " + Theme.money2(Theme.MAX_AMOUNT) + ".");
            return;
        }

        // check the date is real
        if (!isValidDate(date)) {
            errorLabel.setText("Date must be a real date in dd/mm/yyyy, for example 10/12/2026.");
            return;
        }

        try {
            if (recordingExpense) {
                event.addExpense(category, amount, description, date);
            } else {
                event.addIncome(category, amount, description, date);
            }
            frame.saveData();
            amountField.setText("");
            descriptionField.setText("");
            frame.refreshAll();
        } catch (InvalidInputException ex) {
            errorLabel.setText(ex.getMessage());
        } catch (InvalidAmountException ex) {
            errorLabel.setText(ex.getMessage());
        }
    }

    // True only for a real date in dd/MM/yyyy
    private boolean isValidDate(String date) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/uuuu")
                    .withResolverStyle(ResolverStyle.STRICT);
            LocalDate.parse(date, formatter);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    /** Two-option switch ("Income" / "Expense") with a rounded highlight. */
    private static class Segmented extends JComponent {
        private boolean secondSelected = false;
        private Runnable listener;

        Segmented() {
            setPreferredSize(new Dimension(340, 42));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    boolean second = e.getX() > getWidth() / 2;
                    if (second != secondSelected) {
                        secondSelected = second;
                        repaint();
                        if (listener != null) {
                            listener.run();
                        }
                    }
                }
            });
        }

        boolean isSecondSelected() {
            return secondSelected;
        }

        void addChangeListener(Runnable listener) {
            this.listener = listener;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.applyRendering(g2);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(Theme.PALE);
            g2.fillRoundRect(0, 0, w - 1, h - 1, 12, 12);

            int half = (w - 8) / 2;
            int x = secondSelected ? 4 + half : 4;
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(x, 4, half, h - 9, 10, 10);
            g2.setColor(Theme.BORDER);
            g2.drawRoundRect(x, 4, half, h - 9, 10, 10);

            String[] names = {"Income", "Expense"};
            g2.setFont(Theme.BOLD);
            FontMetrics fm = g2.getFontMetrics();
            for (int i = 0; i < 2; i++) {
                boolean active = (i == 1) == secondSelected;
                g2.setColor(active ? Theme.PRIMARY : Theme.TEXT_MUTED);
                int cx = 4 + half / 2 + i * half;
                g2.drawString(names[i], cx - fm.stringWidth(names[i]) / 2,
                        (h + fm.getAscent() - fm.getDescent()) / 2);
            }
            g2.dispose();
        }
    }
}
