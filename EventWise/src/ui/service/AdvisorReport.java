package ui.service;

/**
 * Result of the AI Budget Advisor: an overall risk level plus messages (plain arrays).
 * Each message has its own level: HIGH, MEDIUM, INFO or OK.
 */
public class AdvisorReport {
    private String riskLevel = "LOW";
    private String[] messages = new String[10];
    private String[] levels = new String[10];
    private int messageCount = 0;

    private void ensureRoom() {
        if (messageCount < messages.length) return;
        String[] m = new String[messages.length * 2];
        String[] l = new String[levels.length * 2];
        for (int i = 0; i < messageCount; i++) { m[i] = messages[i]; l[i] = levels[i]; }
        messages = m;
        levels = l;
    }

    /** Adds a message; HIGH and MEDIUM messages also raise the overall risk level. */
    public void add(String level, String message) {
        ensureRoom();
        messages[messageCount] = message;
        levels[messageCount] = level;
        messageCount++;
        if (level.equals("HIGH")) riskLevel = "HIGH";
        else if (level.equals("MEDIUM") && !riskLevel.equals("HIGH")) riskLevel = "MEDIUM";
    }

    /** Puts a message at the very top (used for the "budget is healthy" line). */
    public void addFirst(String level, String message) {
        ensureRoom();
        for (int i = messageCount; i > 0; i--) { messages[i] = messages[i - 1]; levels[i] = levels[i - 1]; }
        messages[0] = message;
        levels[0] = level;
        messageCount++;
    }

    public String getRiskLevel() { return riskLevel; }
    public int getMessageCount() { return messageCount; }
    public String getMessage(int i) { return messages[i]; }
    public String getMessageLevel(int i) { return levels[i]; }
}
