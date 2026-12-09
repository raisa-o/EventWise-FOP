package ui.service;

import ui.exception.*;
import ui.model.*;
import ui.storage.FileHandler;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;

/**
 * Backend brain of EventWise. Holds the data in PLAIN ARRAYS with counters and
 * enforces every business rule. The GUI only calls these methods.
 */
public class EventManager {
    // accepts 5/1/2026 and 05/01/2026; always stored as DD/MM/YYYY
    private static final DateTimeFormatter PARSE =
            DateTimeFormatter.ofPattern("d/M/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    public static final double MAX_AMOUNT = 10000000;      // sanity limit against typos
    public static final double WARN_RATIO = 0.80;          // budget "warning" at 80% used
    public static final double CRITICAL_RATIO = 0.90;      // budget "critical" at 90% used
    public static final double NEAR_LIMIT_RATIO = 0.90;    // category "near limit" at 90% of its limit

    private final FileHandler fileHandler;

    private Category[] categories = new Category[0];
    private int categoryCount = 0;

    private Event[] events = new Event[10];
    private int eventCount = 0;

    private BudgetEntry[] entries = new BudgetEntry[50];
    private int entryCount = 0;

    /** Loads categories, then events, then entries (so orphan entries can be detected). */
    public EventManager(FileHandler fileHandler) throws DataFileException {
        this.fileHandler = fileHandler;
        fileHandler.ensureFiles();

        categories = fileHandler.loadCategories();
        categoryCount = categories.length;

        Event[] loadedEvents = fileHandler.loadEvents();
        events = new Event[Math.max(10, loadedEvents.length * 2)];
        for (int i = 0; i < loadedEvents.length; i++) events[eventCount++] = loadedEvents[i];

        BudgetEntry[] loadedEntries = fileHandler.loadEntries();
        entries = new BudgetEntry[Math.max(50, loadedEntries.length * 2)];
        for (int i = 0; i < loadedEntries.length; i++) {
            BudgetEntry e = loadedEntries[i];
            if (findEventIndex(e.getEventId()) < 0)
                throw new DataFileException("entries.txt line " + (i + 1)
                        + ": refers to missing event " + e.getEventId());
            if (e.getAmount() <= 0)
                throw new DataFileException("entries.txt line " + (i + 1) + ": amount must be positive");
            entries[entryCount++] = e;
        }
    }

    // ================= validation helpers =================
    public static LocalDate parseDate(String text) throws InvalidDateException {
        try {
            return LocalDate.parse(text.trim(), PARSE);
        } catch (DateTimeParseException e) {
            throw new InvalidDateException("'" + text + "' is not a valid date. Use DD/MM/YYYY (e.g. 15/12/2026).");
        }
    }

    /** Days from today until the given DD/MM/YYYY date (negative if in the past). */
    public static long daysUntil(String dateText) throws InvalidDateException {
        return ChronoUnit.DAYS.between(LocalDate.now(), parseDate(dateText));
    }

    private static double round2(double v) { return Math.round(v * 100.0) / 100.0; }

    /** Pipes would break the file format, so replace them. Also strips line breaks. */
    private static String clean(String s) {
        if (s == null) return "";
        return s.replace('|', '/').replace('\n', ' ').replace('\r', ' ').trim();
    }

    /** Accepts "1500", "1,500", "RM 1500.50". Rejects anything else with NumberFormatException. */
    private static double parseMoney(String text) {
        if (text == null) throw new NumberFormatException();
        String t = text.trim().toLowerCase().replace("rm", "").replace(",", "").replace(" ", "");
        if (t.length() == 0) throw new NumberFormatException();
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            boolean ok = (c >= '0' && c <= '9') || c == '.' || (c == '-' && i == 0);
            if (!ok) throw new NumberFormatException();
        }
        return Double.parseDouble(t);
    }

    private static double parseBudget(String text) throws InvalidBudgetException {
        double v;
        try {
            v = parseMoney(text);
        } catch (NumberFormatException e) {
            throw new InvalidBudgetException("Budget must be a number (e.g. 5000).");
        }
        if (v <= 0) throw new InvalidBudgetException("Allocated budget must be greater than 0.");
        if (v > MAX_AMOUNT) throw new InvalidBudgetException("Allocated budget is too large (max RM10,000,000).");
        return v;
    }

    private static double parseAmount(String text) throws InvalidAmountException {
        double v;
        try {
            v = parseMoney(text);
        } catch (NumberFormatException e) {
            throw new InvalidAmountException("Amount must be a number (e.g. 500).");
        }
        if (v <= 0) throw new InvalidAmountException("Amount must be greater than 0.");
        if (v > MAX_AMOUNT) throw new InvalidAmountException("Amount is too large (max RM10,000,000).");
        return v;
    }

    private String validName(String name, int ignoreEventId)
            throws InvalidBudgetException, DuplicateEventException {
        name = clean(name);
        if (name.length() == 0) throw new InvalidBudgetException("Event name cannot be empty.");
        if (name.length() > 60) throw new InvalidBudgetException("Event name is too long (max 60 characters).");
        for (int i = 0; i < eventCount; i++)
            if (events[i].getEventId() != ignoreEventId && events[i].getName().equalsIgnoreCase(name))
                throw new DuplicateEventException("An event named '" + name + "' already exists.");
        return name;
    }

    // ================= event management =================
    public Event addEvent(String name, String dateText, String budgetText)
            throws InvalidBudgetException, InvalidDateException, DuplicateEventException, DataFileException {
        String cleanName = validName(name, -1);
        double budget = parseBudget(budgetText);
        String date = parseDate(dateText).format(FMT);

        if (eventCount == events.length) growEvents();
        Event ev = new Event(nextEventId(), cleanName, date, round2(budget));
        events[eventCount++] = ev;
        fileHandler.saveEvents(events, eventCount);
        return ev;
    }

    public Event updateEvent(int eventId, String name, String dateText, String budgetText)
            throws EventNotFoundException, InvalidBudgetException, InvalidDateException,
                   DuplicateEventException, DataFileException {
        int idx = findEventIndex(eventId);
        if (idx < 0) throw new EventNotFoundException("Event " + eventId + " does not exist.");
        String cleanName = validName(name, eventId);
        double budget = parseBudget(budgetText);
        String date = parseDate(dateText).format(FMT);

        events[idx] = new Event(eventId, cleanName, date, round2(budget));
        fileHandler.saveEvents(events, eventCount);
        return events[idx];
    }

    /** Deletes an event and all its entries (cascade). */
    public void deleteEvent(int eventId) throws EventNotFoundException, DataFileException {
        int idx = findEventIndex(eventId);
        if (idx < 0) throw new EventNotFoundException("Event " + eventId + " does not exist.");

        for (int i = idx; i < eventCount - 1; i++) events[i] = events[i + 1];
        events[--eventCount] = null;

        int w = 0;
        for (int r = 0; r < entryCount; r++)
            if (entries[r].getEventId() != eventId) entries[w++] = entries[r];
        for (int i = w; i < entryCount; i++) entries[i] = null;
        entryCount = w;

        fileHandler.saveEvents(events, eventCount);
        fileHandler.saveEntries(entries, entryCount);
    }

    // ================= income / expense management =================
    public Income addIncome(int eventId, String category, String description, String amountText)
            throws EventNotFoundException, InvalidCategoryException, InvalidAmountException, DataFileException {
        return (Income) addEntry(true, eventId, category, description, amountText);
    }

    public Expense addExpense(int eventId, String category, String description, String amountText)
            throws EventNotFoundException, InvalidCategoryException, InvalidAmountException, DataFileException {
        return (Expense) addEntry(false, eventId, category, description, amountText);
    }

    private String validCategory(String type, String category) throws InvalidCategoryException {
        category = clean(category);
        if (findCategory(type, category) == null)
            throw new InvalidCategoryException("'" + category + "' is not a valid " + type.toLowerCase() + " category.");
        return category;
    }

    private static String validDescription(String description) throws InvalidAmountException {
        description = clean(description);
        if (description.length() > 100)
            throw new InvalidAmountException("Description is too long (max 100 characters).");
        return description;
    }

    private BudgetEntry addEntry(boolean isIncome, int eventId, String category,
                                 String description, String amountText)
            throws EventNotFoundException, InvalidCategoryException, InvalidAmountException, DataFileException {
        if (findEventIndex(eventId) < 0)
            throw new EventNotFoundException("Please select an existing event first.");

        String type = isIncome ? "INCOME" : "EXPENSE";
        String cat = validCategory(type, category);
        double amount = parseAmount(amountText);
        String desc = validDescription(description);

        if (entryCount == entries.length) growEntries();
        String today = LocalDate.now().format(FMT);
        BudgetEntry e = isIncome
                ? new Income(nextEntryId(), eventId, cat, desc, round2(amount), today)
                : new Expense(nextEntryId(), eventId, cat, desc, round2(amount), today);
        entries[entryCount++] = e;
        fileHandler.saveEntries(entries, entryCount);
        return e;
    }

    /** Edits category / description / amount of an existing record (type and event stay the same). */
    public BudgetEntry updateEntry(int entryId, String category, String description, String amountText)
            throws EntryNotFoundException, InvalidCategoryException, InvalidAmountException, DataFileException {
        int idx = findEntryIndex(entryId);
        if (idx < 0) throw new EntryNotFoundException("Record " + entryId + " does not exist.");
        BudgetEntry old = entries[idx];

        String cat = validCategory(old.getEntryType(), category);
        double amount = parseAmount(amountText);
        String desc = validDescription(description);

        BudgetEntry fresh = old.getEntryType().equals("INCOME")
                ? new Income(entryId, old.getEventId(), cat, desc, round2(amount), old.getDateRecorded())
                : new Expense(entryId, old.getEventId(), cat, desc, round2(amount), old.getDateRecorded());
        entries[idx] = fresh;
        fileHandler.saveEntries(entries, entryCount);
        return fresh;
    }

    public void deleteEntry(int entryId) throws EntryNotFoundException, DataFileException {
        int idx = findEntryIndex(entryId);
        if (idx < 0) throw new EntryNotFoundException("Record " + entryId + " does not exist.");
        for (int i = idx; i < entryCount - 1; i++) entries[i] = entries[i + 1];
        entries[--entryCount] = null;
        fileHandler.saveEntries(entries, entryCount);
    }

    // ================= budget summary =================
    public double getTotalIncome(int eventId) {
        double sum = 0;
        for (int i = 0; i < entryCount; i++)
            if (entries[i].getEventId() == eventId && entries[i].getEntryType().equals("INCOME"))
                sum += entries[i].getAmount();
        return round2(sum);
    }

    public double getTotalExpenses(int eventId) {
        double sum = 0;
        for (int i = 0; i < entryCount; i++)
            if (entries[i].getEventId() == eventId && entries[i].getEntryType().equals("EXPENSE"))
                sum += entries[i].getAmount();
        return round2(sum);
    }

    /** Available funds = allocated budget + total income. */
    public double getAvailableFunds(int eventId) throws EventNotFoundException {
        return round2(findEvent(eventId).getAllocatedBudget() + getTotalIncome(eventId));
    }

    /** Remaining = allocated budget + income - expenses, using the polymorphic getBudgetImpact(). */
    public double getRemainingFunds(int eventId) throws EventNotFoundException {
        Event ev = findEvent(eventId);
        double net = 0;
        for (int i = 0; i < entryCount; i++)
            if (entries[i].getEventId() == eventId)
                net += entries[i].getBudgetImpact();   // polymorphic call
        return round2(ev.getAllocatedBudget() + net);
    }

    /** Expenses divided by available funds (0 to 1+). */
    public double getBudgetUsedRatio(int eventId) throws EventNotFoundException {
        double available = getAvailableFunds(eventId);
        double expenses = getTotalExpenses(eventId);
        if (expenses == 0) return 0;
        return available > 0 ? expenses / available : 1.0;
    }

    /** "OK", "WARNING" (>= 80%), "CRITICAL" (>= 90%) or "OVER" (remaining below zero). */
    public String getBudgetStatus(int eventId) throws EventNotFoundException {
        if (getRemainingFunds(eventId) < 0) return "OVER";
        double ratio = getBudgetUsedRatio(eventId);
        if (ratio >= CRITICAL_RATIO) return "CRITICAL";
        if (ratio >= WARN_RATIO) return "WARNING";
        return "OK";
    }

    /** Higher number = worse. Lets the GUI detect when a new expense makes things worse. */
    public static int statusSeverity(String status) {
        if (status.equals("OVER")) return 3;
        if (status.equals("CRITICAL")) return 2;
        if (status.equals("WARNING")) return 1;
        return 0;
    }

    public double getSpentInCategory(int eventId, String categoryName) {
        double sum = 0;
        for (int i = 0; i < entryCount; i++)
            if (entries[i].getEventId() == eventId && entries[i].getEntryType().equals("EXPENSE")
                    && entries[i].getCategory().equals(categoryName))
                sum += entries[i].getAmount();
        return round2(sum);
    }

    /** Suggested spending limit = category benchmark % x available funds. */
    public double getCategoryLimit(int eventId, String categoryName) throws EventNotFoundException {
        Category c = findCategory("EXPENSE", categoryName);
        if (c == null) return 0;
        return round2(c.getBenchmarkPercent() / 100.0 * getAvailableFunds(eventId));
    }

    public double getCategoryUsedPercent(int eventId, String categoryName) throws EventNotFoundException {
        double limit = getCategoryLimit(eventId, categoryName);
        if (limit <= 0) return 0;
        return getSpentInCategory(eventId, categoryName) / limit * 100.0;
    }

    /** "OK", "NEAR" (>= 90% of limit) or "OVER". */
    public String getCategoryStatus(int eventId, String categoryName) throws EventNotFoundException {
        double limit = getCategoryLimit(eventId, categoryName);
        double spent = getSpentInCategory(eventId, categoryName);
        if (limit <= 0 || spent <= 0) return "OK";
        if (spent > limit + 0.005) return "OVER";
        if (spent >= limit * NEAR_LIMIT_RATIO) return "NEAR";
        return "OK";
    }

    // ================= lookups (return exact-size arrays for the GUI) =================
    public Event findEvent(int eventId) throws EventNotFoundException {
        int idx = findEventIndex(eventId);
        if (idx < 0) throw new EventNotFoundException("Event " + eventId + " does not exist.");
        return events[idx];
    }

    private int findEventIndex(int eventId) {
        for (int i = 0; i < eventCount; i++)
            if (events[i].getEventId() == eventId) return i;
        return -1;
    }

    private int findEntryIndex(int entryId) {
        for (int i = 0; i < entryCount; i++)
            if (entries[i].getEntryId() == entryId) return i;
        return -1;
    }

    public BudgetEntry findEntry(int entryId) throws EntryNotFoundException {
        int idx = findEntryIndex(entryId);
        if (idx < 0) throw new EntryNotFoundException("Record " + entryId + " does not exist.");
        return entries[idx];
    }

    public Category findCategory(String type, String name) {
        for (int i = 0; i < categoryCount; i++)
            if (categories[i].getType().equals(type) && categories[i].getName().equals(name))
                return categories[i];
        return null;
    }

    public Event[] getEvents() {
        Event[] copy = new Event[eventCount];
        for (int i = 0; i < eventCount; i++) copy[i] = events[i];
        return copy;
    }

    /** @param type "INCOME", "EXPENSE", or null for both */
    public BudgetEntry[] getEntries(int eventId, String type) {
        int n = 0;
        for (int i = 0; i < entryCount; i++)
            if (entries[i].getEventId() == eventId && (type == null || entries[i].getEntryType().equals(type))) n++;
        BudgetEntry[] result = new BudgetEntry[n];
        int k = 0;
        for (int i = 0; i < entryCount; i++)
            if (entries[i].getEventId() == eventId && (type == null || entries[i].getEntryType().equals(type)))
                result[k++] = entries[i];
        return result;
    }

    public Category[] getCategories(String type) {
        int n = 0;
        for (int i = 0; i < categoryCount; i++) if (categories[i].getType().equals(type)) n++;
        Category[] result = new Category[n];
        int k = 0;
        for (int i = 0; i < categoryCount; i++)
            if (categories[i].getType().equals(type)) result[k++] = categories[i];
        return result;
    }

    public int getEventCount() { return eventCount; }
    public int getEntryCount() { return entryCount; }

    // ================= internals =================
    private int nextEventId() {
        int max = 0;
        for (int i = 0; i < eventCount; i++) if (events[i].getEventId() > max) max = events[i].getEventId();
        return max + 1;
    }

    private int nextEntryId() {
        int max = 0;
        for (int i = 0; i < entryCount; i++) if (entries[i].getEntryId() > max) max = entries[i].getEntryId();
        return max + 1;
    }

    private void growEvents() {
        Event[] bigger = new Event[events.length * 2];
        for (int i = 0; i < eventCount; i++) bigger[i] = events[i];
        events = bigger;
    }

    private void growEntries() {
        BudgetEntry[] bigger = new BudgetEntry[entries.length * 2];
        for (int i = 0; i < entryCount; i++) bigger[i] = entries[i];
        entries = bigger;
    }
}
