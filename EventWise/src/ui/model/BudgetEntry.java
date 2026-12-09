package ui.model;

/** Abstract parent of Income and Expense (inheritance hierarchy). */
public abstract class BudgetEntry {
    protected int entryId;
    protected int eventId;
    protected String category;
    protected String description;
    protected double amount;
    protected String dateRecorded;

    public BudgetEntry(int entryId, int eventId, String category,
                       String description, double amount, String dateRecorded) {
        this.entryId = entryId;
        this.eventId = eventId;
        this.category = category;
        this.description = description;
        this.amount = amount;
        this.dateRecorded = dateRecorded;
    }

    /** Overridden: "INCOME" or "EXPENSE". */
    public abstract String getEntryType();

    /** Overridden (polymorphism): +amount for income, -amount for expense. */
    public abstract double getBudgetImpact();

    public int getEntryId() { return entryId; }
    public int getEventId() { return eventId; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public double getAmount() { return amount; }
    public String getDateRecorded() { return dateRecorded; }

    /** One line for entries.txt: type|entryId|eventId|category|description|amount|dateRecorded */
    public String toFileLine() {
        return getEntryType() + "|" + entryId + "|" + eventId + "|" + category + "|"
                + description + "|" + amount + "|" + dateRecorded;
    }
}
