package ui.model;

/** Money coming in (sponsorship, ticket sales, other). */
public class Income extends BudgetEntry {
    public Income(int entryId, int eventId, String category,
                  String description, double amount, String dateRecorded) {
        super(entryId, eventId, category, description, amount, dateRecorded);
    }

    @Override
    public String getEntryType() { return "INCOME"; }

    @Override
    public double getBudgetImpact() { return amount; }
}
