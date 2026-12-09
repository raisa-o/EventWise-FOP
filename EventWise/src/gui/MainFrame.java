package gui;

import exception.EventNotFoundException;
import model.Event;
import service.BudgetAdvisor;
import service.EventManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Main window. It only collects input and shows results: every calculation and
 * rule lives in the Java backend (EventManager / BudgetAdvisor).
 */
public class MainFrame extends JFrame {
    private final EventManager manager;
    private final BudgetAdvisor advisor;
    private final JLabel activeEventLabel = Theme.label("none", Theme.HEADING, Color.WHITE);
    private int selectedEventId = -1;

    private final EventsPanel eventsPanel;
    private final EntryPanel expensePanel;
    private final EntryPanel incomePanel;
    private final SummaryPanel summaryPanel;
    private final AdvisorPanel advisorPanel;

    public MainFrame(EventManager manager, BudgetAdvisor advisor, String dataPath) {
        super("EventWise - Smart Student Event Budget Management");
        this.manager = manager;
        this.advisor = advisor;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(960, 640);
        setMinimumSize(new Dimension(820, 560));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        eventsPanel = new EventsPanel(this, manager);
        expensePanel = new EntryPanel(this, manager, false);
        incomePanel = new EntryPanel(this, manager, true);
        summaryPanel = new SummaryPanel(this, manager);
        advisorPanel = new AdvisorPanel(this, advisor);

        // ----- header: drifting pastel gradient -----
        FX.GradientHeader header = new FX.GradientHeader();
        header.setLayout(new BorderLayout());
        header.setBorder(new EmptyBorder(14, 20, 14, 20));
        header.animate();
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(Theme.label("EventWise", Theme.TITLE, Color.WHITE));
        titles.add(Theme.label("Smart student event budget management", Theme.BODY, new Color(0xF4F0FF)));
        header.add(titles, BorderLayout.WEST);

        JPanel picker = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        picker.setOpaque(false);
        picker.add(Theme.label("Active event:", Theme.BOLD, new Color(0xF4F0FF)));
        picker.add(activeEventLabel);
        header.add(picker, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // ----- tabs -----
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(Theme.BG);
        tabs.setFont(Theme.BOLD);
        final FX.FadeWrapper eventsWrap = new FX.FadeWrapper(eventsPanel);
        final FX.FadeWrapper expensesWrap = new FX.FadeWrapper(expensePanel);
        final FX.FadeWrapper incomeWrap = new FX.FadeWrapper(incomePanel);
        final FX.FadeWrapper summaryWrap = new FX.FadeWrapper(summaryPanel);
        final FX.FadeWrapper advisorWrap = new FX.FadeWrapper(advisorPanel);
        tabs.addTab("Events", eventsWrap);
        tabs.addTab("Expenses", expensesWrap);
        tabs.addTab("Income", incomeWrap);
        tabs.addTab("Budget Summary", summaryWrap);
        tabs.addTab("AI Advisor", advisorWrap);
        tabs.addChangeListener(e -> {
            ((FX.FadeWrapper) tabs.getSelectedComponent()).fadeIn();
            if (tabs.getSelectedComponent() == summaryWrap) summaryPanel.replay();
        });
        add(tabs, BorderLayout.CENTER);
        eventsWrap.fadeIn();   // opening fade on the first tab

        // ----- status bar -----
        JLabel status = Theme.label("  Data folder: " + dataPath, new Font("SansSerif", Font.PLAIN, 11), Theme.MUTED);
        status.setBorder(new EmptyBorder(4, 8, 4, 8));
        add(status, BorderLayout.SOUTH);

        refreshAll();
    }

    /** @return the selected event's id, or -1 if there is none */
    public int getSelectedEventId() {
        return selectedEventId;
    }

    public void refreshAll() {
        refreshAll(selectedEventId);
    }

    /** Makes the given event the active one (does nothing if it already is). */
    public void selectEvent(int eventId) {
        if (eventId == selectedEventId || eventId < 0) return;
        try {
            manager.findEvent(eventId);   // only allow ids that still exist
            selectedEventId = eventId;
            updateActiveEventLabel();
            refreshPanels();
        } catch (EventNotFoundException ex) {
            // stale id: leave the current selection as it is
        }
    }

    /** Reloads the active event from the backend and selects preferredId if it exists. */
    public void refreshAll(int preferredId) {
        selectedEventId = -1;
        Event[] events = manager.getEvents();
        if (preferredId >= 0)
            for (int i = 0; i < events.length; i++)
                if (events[i].getEventId() == preferredId) selectedEventId = preferredId;
        if (selectedEventId < 0 && events.length > 0)
            selectedEventId = events[0].getEventId();
        updateActiveEventLabel();
        refreshPanels();
    }

    private void updateActiveEventLabel() {
        String name = "none";
        if (selectedEventId >= 0)
            try {
                name = manager.findEvent(selectedEventId).getName();
            } catch (EventNotFoundException ex) {
                name = "none";
            }
        activeEventLabel.setText(name);
    }

    private void refreshPanels() {
        eventsPanel.refresh();
        expensePanel.refresh();
        incomePanel.refresh();
        summaryPanel.refresh();
        advisorPanel.refresh();
    }
}
