package arrays;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import model.Event;

public class EventManager {

    private Event[] events;
    private int eventCount;
    private int nextEventNumber;

    public EventManager() {
        events = new Event[5];
        eventCount = 0;
        nextEventNumber = 1;
    }

    // Generate event ID
    public String generateEventId() {
        return String.format("E%03d", nextEventNumber++);
    }

    // Add event
    public void addEvent(String name, double budget, String eventDate)
            throws InvalidInputException, InvalidAmountException,
                   DuplicateEventException {

        // Check event name
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidInputException("Event name cannot be empty.");
        }

        // Commas would corrupt the save file (CSV format)
        if (name.contains(",")) {
            throw new InvalidInputException("Event name cannot contain commas.");
        }

        // Check budget
        if (budget <= 0 || Double.isNaN(budget) || Double.isInfinite(budget)) {
            throw new InvalidAmountException("Budget must be greater than zero.");
        }

        // Check event date
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/uuuu");
            LocalDate.parse(eventDate, formatter);
        } catch (DateTimeParseException | NullPointerException e) {
            throw new InvalidInputException("Invalid date. Use dd/MM/yyyy.");
        }

        // Check for duplicate events
        for (int i = 0; i < eventCount; i++) {
            if (events[i].getEventName().equalsIgnoreCase(name.trim())
                    && events[i].getEventDate().equals(eventDate)) {
                throw new DuplicateEventException("This event already exists.");
            }
        }

        // Check whether the array is full
        if (eventCount == events.length) {
            resizeEvents();
        }

        // Generate an event ID
        String eventId = generateEventId();

        // Create a new event
        Event newEvent = new Event(eventId, name.trim(), budget, eventDate);

        // Store the event
        events[eventCount] = newEvent;
        eventCount++;
    }

    // Adds an event loaded from the file (no duplicate check) and keeps the next ID ahead
    public void addExistingEvent(Event existing) throws InvalidInputException {
        if (existing == null) {
            throw new InvalidInputException("Event cannot be null.");
        }

        if (eventCount == events.length) {
            resizeEvents();
        }
        events[eventCount] = existing;
        eventCount++;

        // If we loaded E003, the next new event must be E004, not E001
        String id = existing.getEventId();
        if (id != null && id.length() > 1) {
            try {
                int number = Integer.parseInt(id.substring(1));
                if (number >= nextEventNumber) {
                    nextEventNumber = number + 1;
                }
            } catch (NumberFormatException e) {
                // ID not in E-number format; ignore
            }
        }
    }

    // Resize event array
    private void resizeEvents() {
        Event[] bigger = new Event[events.length * 2];
        for (int i = 0; i < eventCount; i++) {
            bigger[i] = events[i];
        }
        events = bigger;
    }

    // Delete event
    public void deleteEvent(String eventId) throws EventNotFoundException {

        int index = -1;

        for (int i = 0; i < eventCount; i++) {
            if (events[i].getEventId().equals(eventId)) {
                index = i;
                break;
            }
        }

        if (index == -1) {
            throw new EventNotFoundException("Event ID does not exist.");
        }

        // Shift remaining events
        for (int i = index; i < eventCount - 1; i++) {
            events[i] = events[i + 1];
        }

        eventCount--;
        events[eventCount] = null;
    }

    // Find event
    public Event findEvent(String eventId) throws EventNotFoundException {

        for (int i = 0; i < eventCount; i++) {
            if (events[i].getEventId().equals(eventId)) {
                return events[i];
            }
        }
        throw new EventNotFoundException("Event ID does not exist.");
    }

    // Get all events
    public Event[] getAllEvents() {
        Event[] result = new Event[eventCount];
        for (int i = 0; i < eventCount; i++) {
            result[i] = events[i];
        }
        return result;
    }
}