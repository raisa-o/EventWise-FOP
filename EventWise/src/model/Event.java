package model;

import arrays.InvalidAmountException;
import arrays.InvalidInputException;

public class Event {

    private String eventId;
    private String eventName;
    private double allocatedBudget;
    private String eventDate;

    private Transaction[] transactions;
    private int transactionCount;

    public Event(String eventId, String eventName,
            double allocatedBudget, String eventDate) {
        this.eventId = eventId;
        this.eventName = eventName;
        this.allocatedBudget = allocatedBudget;
        this.eventDate = eventDate;
        this.transactions = new Transaction[10];
        this.transactionCount = 0;
    }

    // Getters
    public String getEventId() { return eventId; }
    public String getEventName() { return eventName; }
    public double getAllocatedBudget() { return allocatedBudget; }
    public String getEventDate() { return eventDate; }
    public int getTransactionCount() { return transactionCount; }

    // Checks if index is valid
    public Transaction getTransaction(int index) {
        if (index < 0 || index >= transactionCount) {
            return null;
        }
        return transactions[index];
    }

    // Adds new transaction into array (with manual resize)
    public void addTransaction(Transaction t) {
        if (transactionCount == transactions.length) {
            resize();
        }
        transactions[transactionCount] = t;
        transactionCount++;
    }

    private void resize() {
        Transaction[] bigger = new Transaction[transactions.length * 2];
        for (int i = 0; i < transactionCount; i++) {
            bigger[i] = transactions[i];
        }
        transactions = bigger;
    }

    // Records an income (sponsorship / ticket sales / other)
    public void addIncome(String category, double amount, String description, String date)
            throws InvalidInputException, InvalidAmountException {
        validateTransaction(category, amount, description);
        addTransaction(new Income(eventId, category, amount, description, date));
    }

    // Records an expense (overspending is allowed; the advisor warns about it)
    public void addExpense(String category, double amount, String description, String date)
            throws InvalidInputException, InvalidAmountException {
        validateTransaction(category, amount, description);
        addTransaction(new Expense(eventId, category, amount, description, date));
    }

    // Shared validation (commas are rejected because they break the CSV file)
    private void validateTransaction(String category, double amount, String description)
            throws InvalidInputException, InvalidAmountException {
        if (category == null || category.trim().isEmpty()) {
            throw new InvalidInputException("Category cannot be empty.");
        }
        if (category.contains(",")) {
            throw new InvalidInputException("Category cannot contain commas.");
        }
        if (description != null && description.contains(",")) {
            throw new InvalidInputException("Description cannot contain commas (it breaks the data file).");
        }
        if (amount <= 0 || Double.isNaN(amount) || Double.isInfinite(amount)) {
            throw new InvalidAmountException("Amount must be greater than zero.");
        }
    }

    // Budget calculations (polymorphism: getType() decides which total it counts towards)
    public double getTotalIncome() {
        double total = 0;
        for (int i = 0; i < transactionCount; i++) {
            if (transactions[i].getType().equals("INCOME")) {
                total += transactions[i].getAmount();
            }
        }
        return total;
    }

    public double getTotalExpenses() {
        double total = 0;
        for (int i = 0; i < transactionCount; i++) {
            if (transactions[i].getType().equals("EXPENSE")) {
                total += transactions[i].getAmount();
            }
        }
        return total;
    }

    public double getTotalAvailableFunds() {
        return allocatedBudget + getTotalIncome();
    }

    public double getRemainingBalance() {
        return getTotalAvailableFunds() - getTotalExpenses();
    }

    public String getTransactionList() {
        String list = "";
        for (int i = 0; i < transactionCount; i++) {
            list = list + transactions[i] + "\n";   // calls overridden toString()
        }
        return list;
    }

    public String toFileString() {
        return "EVENT," + eventId + "," + eventName + ","
                + allocatedBudget + "," + eventDate;
    }
}