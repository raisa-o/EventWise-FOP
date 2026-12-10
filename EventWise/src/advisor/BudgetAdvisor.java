package advisor;

import model.Event;
import model.Transaction;

public class BudgetAdvisor {

    public void printAdvice(Event event) {
        System.out.println(buildAdvice(event));
    }

    public String buildAdvice(Event event) {
        if (event == null) {
            return "No event selected for budget analysis.";
        }
        double budget = event.getAllocatedBudget();
        double income = event.getTotalIncome();
        double expenses = event.getTotalExpenses();
        double availableFunds = event.getTotalAvailableFunds();
        double remainingBalance = event.getRemainingBalance();

        String report = "";
        report = report + "=== Budget Advisor: " + event.getEventName() + " (" + event.getEventId() + ") ===\n";
        report = report + "Allocated Budget : " + String.format("%.2f", budget) + "\n";
        report = report + "Total Income     : " + String.format("%.2f", income) + "\n";
        report = report + "Available Funds  : " + String.format("%.2f", availableFunds) + "\n";
        report = report + "Total Expenses   : " + String.format("%.2f", expenses) + "\n";
        report = report + "Remaining Balance: " + String.format("%.2f", remainingBalance) + "\n";

        if (availableFunds > 0.0) {
            double ratio = expenses / availableFunds;
            int percent = (int) Math.round(ratio * 100.0);

            if (expenses > availableFunds) {
                report = report + "Budget exceeded: total expenses (RM "
                        + String.format("%.2f", expenses) + ") are " + percent
                        + "% of available funds (RM " + String.format("%.2f", availableFunds)
                        + "), leaving a deficit of RM "
                        + String.format("%.2f", Math.abs(remainingBalance)) + ".\n";

            } else if (ratio > 0.80) {
                report = report + "Budget almost exhausted: total expenses (RM "
                        + String.format("%.2f", expenses) + ") have used " + percent
                        + "% of available funds (RM " + String.format("%.2f", availableFunds)
                        + "), with only RM " + String.format("%.2f", remainingBalance)
                        + " remaining.\n";
            } else {
                report = report + "Healthy balance: total expenses (RM "
                        + String.format("%.2f", expenses) + ") are only " + percent
                        + "% of available funds (RM " + String.format("%.2f", availableFunds)
                        + "), leaving RM " + String.format("%.2f", remainingBalance)
                        + " available.\n";
            }

        } else if (expenses > 0.0) {
            report = report + "Budget exceeded: total expenses are RM "
                    + String.format("%.2f", expenses)
                    + " while available funds are RM 0.00.\n";
        } else {
            report = report + "Healthy balance: no expenses have been incurred and no deficit exists.\n";
        }

        if (expenses > 0.0 && expenses > income) {
            report = report + "High spending with low income: total expenses (RM "
                    + String.format("%.2f", expenses) + ") exceed total income (RM "
                    + String.format("%.2f", income)
                    + "). Consider finding more sponsors or additional funding sources.\n";
        }
        int txCount = event.getTransactionCount();
        if (expenses > 0.0 && txCount > 0) {
            String[] categories = new String[txCount];
            double[] categoryTotals = new double[txCount];
            int uniqueCategoryCount = 0;

            for (int i = 0; i < txCount; i++) {
                Transaction t = event.getTransaction(i);
                if (t != null && t.getSignedAmount() < 0) {
                    String category = (t.getCategory() != null && !t.getCategory().trim().isEmpty())
                            ? t.getCategory().trim()
                            : "Uncategorised";

                    int idx = findCategoryIndex(categories, uniqueCategoryCount, category);
                    double expenseAmt = Math.abs(t.getAmount());
                    if (idx == -1) {
                        categories[uniqueCategoryCount] = category;
                        categoryTotals[uniqueCategoryCount] = expenseAmt;
                        uniqueCategoryCount++;
                    } else {
                        categoryTotals[idx] += expenseAmt;
                    }
                }
            }

            for (int i = 0; i < uniqueCategoryCount; i++) {
                double share = categoryTotals[i] / expenses;
                if (share > 0.40) {
                    int categoryPercent = (int) Math.round(share * 100.0);
                    double savingsAmount = categoryTotals[i] * 0.10;
                    report = report + categories[i] + " is " + categoryPercent
                            + "% of your total expenses, which is unusually high. Consider cutting "
                            + categories[i] + " spending by 10% to save RM "
                            + String.format("%.2f", savingsAmount) + ".\n";
                }
            }
        }

        // Find the largest expense (polymorphism: getSignedAmount() is negative for expenses)
        Transaction largestExpense = null;
        for (int i = 0; i < event.getTransactionCount(); i++) {
            Transaction t = event.getTransaction(i);
            if (t != null && t.getSignedAmount() < 0) {   // negative -> it is an Expense
                if (largestExpense == null
                        || t.getSignedAmount() < largestExpense.getSignedAmount()) {
                    largestExpense = t;    // more negative = bigger expense
                }
            }
        }

        if (largestExpense != null) {
            report = report + "Largest Expense  : " + largestExpense.getDescription()
                    + " (RM" + String.format("%.2f", -largestExpense.getSignedAmount()) + ")\n";
        }

        return report;

    }

    private int findCategoryIndex(String[] categories, int count, String target) {
        for (int i = 0; i < count; i++) {
            if (target.equalsIgnoreCase(categories[i])) {
                return i;
            }
        }
        return -1;
    }
}
