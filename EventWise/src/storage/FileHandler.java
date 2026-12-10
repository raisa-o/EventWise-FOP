package storage;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import model.Event;
import model.Expense;
import model.Income;
import model.Transaction;

public class FileHandler {

    private final String filePath;

    public FileHandler(String filePath) {
        this.filePath = filePath;
    }

    public void saveEvents(Event[] events, int eventCount) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            for (int e = 0; e < eventCount; e++) {
                Event event = events[e];
                if (event == null) {
                    continue;
                }
                writer.println(event.toFileString());
                for (int i = 0; i < event.getTransactionCount(); i++) {
                    Transaction t = event.getTransaction(i);
                    if (t != null) {
                        writer.println(t.toFileString());
                    }
                }
            }
        }
    }

    // Loads events and their transactions into the given array; returns the new count
    public int loadEvents(Event[] events, int currentCount) throws IOException {
        File file = new File(filePath);
        if (!file.exists()) {
            return currentCount;
        }

        int count = currentCount;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] parts = line.split(",");
                String recordType = parts[0].trim();

                if ("EVENT".equals(recordType) && parts.length >= 5) {
                    if (count >= events.length) {
                        throw new IOException("Event array is full (capacity "
                                + events.length + "). Cannot load more events.");
                    }
                    String eventId = parts[1].trim();
                    String eventName = parts[2].trim();
                    double allocatedBudget = Double.parseDouble(parts[3].trim());
                    String eventDate = parts[4].trim();

                    events[count] = new Event(eventId, eventName, allocatedBudget, eventDate);
                    count++;

                } else if (("INCOME".equals(recordType) || "EXPENSE".equals(recordType))
                        && parts.length >= 6) {
                    String eventId = parts[1].trim();
                    String category = parts[2].trim();
                    double amount = Double.parseDouble(parts[3].trim());
                    String description = parts[4].trim();
                    String date = parts[5].trim();

                    Transaction t = "INCOME".equals(recordType)
                            ? new Income(eventId, category, amount, description, date)
                            : new Expense(eventId, category, amount, description, date);

                    Event targetEvent = findEventById(events, count, eventId);
                    if (targetEvent != null) {
                        targetEvent.addTransaction(t);
                    }
                }
            }
        }

        return count;
    }

    private Event findEventById(Event[] events, int count, String eventId) {
        for (int i = 0; i < count; i++) {
            if (events[i] != null && events[i].getEventId().equals(eventId)) {
                return events[i];
            }
        }
        return null;
    }
}