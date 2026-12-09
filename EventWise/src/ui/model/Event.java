package ui.model;

/** A student event with an allocated budget. */
public class Event {
    private int eventId;
    private String name;
    private String eventDate;      // DD/MM/YYYY
    private double allocatedBudget;

    public Event(int eventId, String name, String eventDate, double allocatedBudget) {
        this.eventId = eventId;
        this.name = name;
        this.eventDate = eventDate;
        this.allocatedBudget = allocatedBudget;
    }

    public int getEventId() { return eventId; }
    public String getName() { return name; }
    public String getEventDate() { return eventDate; }
    public double getAllocatedBudget() { return allocatedBudget; }

    /** One line for events.txt: eventId|name|eventDate|allocatedBudget */
    public String toFileLine() {
        return eventId + "|" + name + "|" + eventDate + "|" + allocatedBudget;
    }

    @Override
    public String toString() { return name; }   // used by the GUI drop-down
}
