import exception.*;
import model.*;
import service.*;
import storage.FileHandler;

/** Console test of the backend (the Swing GUI will replace this as the entry point). */
public class BackendDemo {
    public static void main(String[] args) {
        try {
            EventManager m = new EventManager(new FileHandler("data"));
            System.out.println("Loaded " + m.getEventCount() + " events, " + m.getEntryCount() + " entries.");

            if (m.getEventCount() == 0) {
                Event e = m.addEvent("Orientation Programme 2026", "15/12/2026", "5000");
                m.addIncome(e.getEventId(), "Sponsorship", "Sponsor from ABC Bank", "3000");
                m.addIncome(e.getEventId(), "Ticket Sales", "Early bird tickets", "800");
                m.addExpense(e.getEventId(), "Food", "Catering for 200 pax", "500");
                m.addExpense(e.getEventId(), "Venue", "Hall booking", "300");
                m.addExpense(e.getEventId(), "Decorations", "Banners and balloons", "150");
                Event e2 = m.addEvent("Charity Run", "20/01/2027", "1000");
                m.addExpense(e2.getEventId(), "Food", "Refreshments", "900");
                m.addExpense(e2.getEventId(), "Equipment", "Sound system", "400");
                System.out.println("Sample data created.");
            }

            BudgetAdvisor advisor = new BudgetAdvisor(m);
            Event[] evs = m.getEvents();
            for (int i = 0; i < evs.length; i++) {
                int id = evs[i].getEventId();
                System.out.println("\n=== " + evs[i].getName() + " (" + evs[i].getEventDate() + ") ===");
                System.out.println("Allocated: RM" + evs[i].getAllocatedBudget());
                System.out.println("Income:    RM" + m.getTotalIncome(id));
                System.out.println("Expenses:  RM" + m.getTotalExpenses(id));
                System.out.println("Remaining: RM" + m.getRemainingFunds(id));
                AdvisorReport r = advisor.analyze(id);
                System.out.println("Risk: " + r.getRiskLevel());
                for (int k = 0; k < r.getMessageCount(); k++) System.out.println(" - " + r.getMessage(k));
            }

            System.out.println("\n--- Exception tests ---");
            int id1 = evs[0].getEventId();
            try { m.addEvent("", "15/12/2026", "100"); } catch (InvalidBudgetException e) { System.out.println("Caught InvalidBudgetException: " + e.getMessage()); }
            try { m.addEvent("X", "15/12/2026", "-5"); } catch (InvalidBudgetException e) { System.out.println("Caught InvalidBudgetException: " + e.getMessage()); }
            try { m.addEvent("X", "31/02/2026", "100"); } catch (InvalidDateException e) { System.out.println("Caught InvalidDateException: " + e.getMessage()); }
            try { m.addExpense(id1, "Food", "x", "abc"); } catch (InvalidAmountException e) { System.out.println("Caught InvalidAmountException: " + e.getMessage()); }
            try { m.addExpense(id1, "Food", "x", "0"); } catch (InvalidAmountException e) { System.out.println("Caught InvalidAmountException: " + e.getMessage()); }
            try { m.addExpense(999, "Food", "x", "10"); } catch (EventNotFoundException e) { System.out.println("Caught EventNotFoundException: " + e.getMessage()); }
            try { m.addExpense(id1, "Sponsorship", "x", "10"); } catch (InvalidCategoryException e) { System.out.println("Caught InvalidCategoryException: " + e.getMessage()); }
        } catch (DataFileException e) {
            System.out.println("Caught DataFileException: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Unexpected: " + e);
        }
    }
}
