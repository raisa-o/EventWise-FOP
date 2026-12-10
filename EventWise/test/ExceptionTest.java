import advisor.BudgetAdvisor;
import arrays.DuplicateEventException;
import arrays.EventManager;
import arrays.EventNotFoundException;
import arrays.InvalidAmountException;
import arrays.InvalidInputException;
import java.io.File;
import model.Event;
import model.Expense;
import model.Income;
import model.Transaction;
import storage.FileHandler;

/**
 * Console test for the backend (no GUI). Run this file on its own
 * (NetBeans: right-click > Run File). Each test prints PASS or FAIL.
 * It never touches data/events.txt; the reload test uses a temp file.
 */
public class ExceptionTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("=== EventWise backend tests ===\n");

        EventManager manager = new EventManager();

        // ---- 1. InvalidInputException ----
        try {
            manager.addEvent("   ", 1000, "20/12/2026");
            fail("Empty event name", "InvalidInputException", "no exception");
        } catch (InvalidInputException e) {
            pass("Empty event name", "InvalidInputException", e.getMessage());
        } catch (Exception e) {
            fail("Empty event name", "InvalidInputException", e.getClass().getSimpleName());
        }

        try {
            manager.addEvent("Annual Dinner", 1000, "2026-12-20");
            fail("Wrong date format", "InvalidInputException", "no exception");
        } catch (InvalidInputException e) {
            pass("Wrong date format", "InvalidInputException", e.getMessage());
        } catch (Exception e) {
            fail("Wrong date format", "InvalidInputException", e.getClass().getSimpleName());
        }

        // ---- 2. InvalidAmountException ----
        try {
            manager.addEvent("Annual Dinner", -50, "20/12/2026");
            fail("Negative budget", "InvalidAmountException", "no exception");
        } catch (InvalidAmountException e) {
            pass("Negative budget", "InvalidAmountException", e.getMessage());
        } catch (Exception e) {
            fail("Negative budget", "InvalidAmountException", e.getClass().getSimpleName());
        }

        // A valid event, used by the next tests
        Event camp = null;
        try {
            manager.addEvent("Leadership Camp", 2000, "20/12/2026");
            camp = manager.findEvent("E001");
            pass("Valid event created", "event E001", camp.getEventName());
        } catch (Exception e) {
            fail("Valid event created", "event E001", e.getClass().getSimpleName());
            return;
        }

        try {
            camp.addExpense("Food", 0, "Lunch", "05/12/2026");
            fail("Zero expense amount", "InvalidAmountException", "no exception");
        } catch (InvalidAmountException e) {
            pass("Zero expense amount", "InvalidAmountException", e.getMessage());
        } catch (Exception e) {
            fail("Zero expense amount", "InvalidAmountException", e.getClass().getSimpleName());
        }

        try {
            camp.addIncome("", 100, "Donation", "05/12/2026");
            fail("Empty income category", "InvalidInputException", "no exception");
        } catch (InvalidInputException e) {
            pass("Empty income category", "InvalidInputException", e.getMessage());
        } catch (Exception e) {
            fail("Empty income category", "InvalidInputException", e.getClass().getSimpleName());
        }

        // ---- 3. DuplicateEventException ----
        try {
            manager.addEvent("Leadership Camp", 500, "20/12/2026");
            fail("Duplicate event", "DuplicateEventException", "no exception");
        } catch (DuplicateEventException e) {
            pass("Duplicate event", "DuplicateEventException", e.getMessage());
        } catch (Exception e) {
            fail("Duplicate event", "DuplicateEventException", e.getClass().getSimpleName());
        }

        // ---- 4. EventNotFoundException ----
        try {
            manager.findEvent("E999");
            fail("Find unknown event", "EventNotFoundException", "no exception");
        } catch (EventNotFoundException e) {
            pass("Find unknown event", "EventNotFoundException", e.getMessage());
        }

        try {
            manager.deleteEvent("E999");
            fail("Delete unknown event", "EventNotFoundException", "no exception");
        } catch (EventNotFoundException e) {
            pass("Delete unknown event", "EventNotFoundException", e.getMessage());
        }

        // ---- 5. Budget calculations (Leadership Camp example) ----
        try {
            camp.addIncome("Sponsorship", 800, "Company A", "05/12/2026");
            camp.addExpense("Food", 500, "Catering", "06/12/2026");
            camp.addExpense("Venue Rental", 300, "Hall", "06/12/2026");
        } catch (Exception e) {
            fail("Add transactions", "no exception", e.getMessage());
        }
        check("Available funds", 2800, camp.getTotalAvailableFunds());
        check("Total expenses", 800, camp.getTotalExpenses());
        check("Remaining balance", 2000, camp.getRemainingBalance());

        // ---- 6. Polymorphism ----
        Transaction in = new Income("E001", "Sponsorship", 100, "x", "01/12/2026");
        Transaction out = new Expense("E001", "Food", 100, "x", "01/12/2026");
        if (in.getSignedAmount() == 100 && out.getSignedAmount() == -100
                && in.getType().equals("INCOME") && out.getType().equals("EXPENSE")) {
            pass("Polymorphism", "+100 INCOME / -100 EXPENSE",
                    in.getSignedAmount() + " " + in.getType() + " / "
                    + out.getSignedAmount() + " " + out.getType());
        } else {
            fail("Polymorphism", "+100 INCOME / -100 EXPENSE", "different values");
        }

        // ---- 7. Save and reload ----
        try {
            File temp = File.createTempFile("eventwise-test", ".txt");
            temp.deleteOnExit();
            FileHandler handler = new FileHandler(temp.getPath());
            Event[] all = manager.getAllEvents();
            handler.saveEvents(all, all.length);

            Event[] loaded = new Event[10];
            int count = handler.loadEvents(loaded, 0);
            Event back = loaded[0];
            if (count == 1 && back.getTransactionCount() == 3
                    && back.getRemainingBalance() == camp.getRemainingBalance()) {
                pass("Save and reload", "1 event, 3 transactions, RM2000.00",
                        count + " event, " + back.getTransactionCount() + " transactions, RM"
                        + String.format("%.2f", back.getRemainingBalance()));
            } else {
                fail("Save and reload", "1 event, 3 transactions", "data changed after reload");
            }
        } catch (Exception e) {
            fail("Save and reload", "no exception", e.getMessage());
        }

        // ---- 8. Budget Advisor in three situations ----
        BudgetAdvisor advisor = new BudgetAdvisor();
        advisorCase(advisor, "Healthy", 2000, 0, 500, "Healthy balance");
        advisorCase(advisor, "Almost exhausted", 1000, 0, 900, "almost exhausted");
        advisorCase(advisor, "Overspent", 1000, 0, 1500, "Budget exceeded");

        System.out.println("\n=== " + passed + " passed, " + failed + " failed ===");
    }

    private static void advisorCase(BudgetAdvisor advisor, String name, double budget,
            double income, double expense, String expected) {
        Event e = new Event("T01", name, budget, "01/01/2027");
        try {
            if (income > 0) {
                e.addIncome("Sponsorship", income, "test", "01/12/2026");
            }
            e.addExpense("Food", expense, "test", "01/12/2026");
        } catch (Exception ex) {
            fail("Advisor: " + name, expected, ex.getMessage());
            return;
        }
        String advice = advisor.buildAdvice(e);
        if (advice.contains(expected)) {
            pass("Advisor: " + name, "\"" + expected + "\"", "found in advice");
        } else {
            fail("Advisor: " + name, "\"" + expected + "\"", "not found");
        }
    }

    private static void check(String test, double expected, double actual) {
        String exp = "RM" + String.format("%.2f", expected);
        String act = "RM" + String.format("%.2f", actual);
        if (Math.abs(expected - actual) < 0.001) {
            pass(test, exp, act);
        } else {
            fail(test, exp, act);
        }
    }

    private static void pass(String test, String expected, String actual) {
        passed++;
        System.out.println("PASS | " + test + " | expected: " + expected + " | actual: " + actual);
    }

    private static void fail(String test, String expected, String actual) {
        failed++;
        System.out.println("FAIL | " + test + " | expected: " + expected + " | actual: " + actual);
    }
}
