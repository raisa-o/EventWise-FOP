package ui.model;

/** Money going out (food, venue, decorations, ...). */
public class Expense extends BudgetEntry {
    public Expense(int entryId, int eventId, String category,
                   String description, double amount, String dateRecorded) {
        super(entryId, eventId, category, description, amount, dateRecorded);
    }

    @Override
    public String getEntryType() { return "EXPENSE"; }

    @Override
    public double getBudgetImpact() { return -amount; }
}
