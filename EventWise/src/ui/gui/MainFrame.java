package ui.gui;

import ui.exception.EventNotFoundException;
import ui.model.Event;
import ui.service.BudgetAdvisor;
import ui.service.EventManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Main window with collapsible sidebar navigation, top header bar, and 6 clean views.
 * Every calculation and business rule remains inside EventManager and BudgetAdvisor.
 */
public class MainFrame extends JFrame {
    private final EventManager manager;
    private final BudgetAdvisor advisor;
    private int selectedEventId = -1;

    private final SidebarPanel sidebar;
    private final JLabel pageTitleLabel = Theme.label("Dashboard", Theme.HERO, Color.WHITE);
    private final JLabel activeEventsCountLabel = Theme.label("0 Active Events", Theme.SMALL_BOLD, Theme.GREEN);
    private final JLabel activeEventPillLabel = Theme.label("Active: none", Theme.SMALL_BOLD, Theme.PRIMARY_DARK);

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentCards = new JPanel(cardLayout);

    private final DashboardPanel dashboardPanel;
    private final EventsPanel eventsPanel;
    private final TransactionsPanel transactionsPanel;
    private final SummaryPanel summaryPanel;
    private final AdvisorPanel advisorPanel;

    private final Map<String, String> pageTitles = new LinkedHashMap<>();

    public MainFrame(EventManager manager, BudgetAdvisor advisor) {
        super("EventWise - Smart Student Event Budget Management");
        this.manager = manager;
        this.advisor = advisor;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 800);
        setMinimumSize(new Dimension(1020, 680));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.BG);

        pageTitles.put("dashboard", "Dashboard");
        pageTitles.put("events", "My Events");
        pageTitles.put("transactions", "Transactions");
        pageTitles.put("overview", "Financial Overview");
        pageTitles.put("advisor", "AI Budget Advisor");

        dashboardPanel = new DashboardPanel(this, manager);
        eventsPanel = new EventsPanel(this, manager);
        transactionsPanel = new TransactionsPanel(this, manager);
        summaryPanel = new SummaryPanel(this, manager);
        advisorPanel = new AdvisorPanel(this, manager, advisor);

        contentCards.setOpaque(false);
        contentCards.add(dashboardPanel, "dashboard");
        contentCards.add(eventsPanel, "events");
        contentCards.add(transactionsPanel, "transactions");
        contentCards.add(summaryPanel, "overview");
        contentCards.add(advisorPanel, "advisor");

        sidebar = new SidebarPanel(this::navigateTo);
        add(sidebar, BorderLayout.WEST);

        // ---- Right Workspace: Top Header + Card Content ----
        GradientPanel rightWorkspace = new GradientPanel(new BorderLayout());
        rightWorkspace.add(buildTopHeader(), BorderLayout.NORTH);
        rightWorkspace.add(contentCards, BorderLayout.CENTER);
        add(rightWorkspace, BorderLayout.CENTER);

        refreshAll();
        navigateTo("dashboard");
    }

    private JPanel buildTopHeader() {
        // DreamyHeaderBar drifts soft hearts/flowers/clouds behind the header content
        JPanel bar = new DreamyHeaderBar(new BorderLayout(24, 0));
        bar.setPreferredSize(new Dimension(100, 72));
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                new EmptyBorder(0, 28, 0, 28)));

        // Left: page title, vertically centered on the header midline
        JPanel left = new JPanel(new GridBagLayout());
        left.setOpaque(false);
        left.add(pageTitleLabel, new GridBagConstraints());
        bar.add(left, BorderLayout.WEST);

        // Right: pills on one shared centerline
        JPanel right = new JPanel(new GridBagLayout());
        right.setOpaque(false);
        GridBagConstraints pillGbc = new GridBagConstraints();
        pillGbc.anchor = GridBagConstraints.CENTER;
        pillGbc.insets = new Insets(0, 0, 0, 10);

        // Active event pill
        JPanel activePill = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.setColor(Theme.BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
                g2.dispose();
            }
            @Override public Dimension getPreferredSize() {
                Dimension d = super.getPreferredSize();
                d.height = 36;
                return d;
            }
        };
        activePill.setOpaque(false);
        activePill.setBorder(new EmptyBorder(8, 14, 8, 14));
        activePill.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        activePill.add(activeEventPillLabel);
        activePill.addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { navigateTo("events"); }
        });

        // Green dot "N Active Events" pill
        JPanel eventsPill = new JPanel(new FlowLayout(FlowLayout.CENTER, 7, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.setColor(Theme.BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
                g2.dispose();
            }
            @Override public Dimension getPreferredSize() {
                Dimension d = super.getPreferredSize();
                d.height = 36;
                return d;
            }
        };
        eventsPill.setOpaque(false);
        eventsPill.setBorder(new EmptyBorder(8, 14, 8, 14));
        eventsPill.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        JComponent greenDot = new JComponent() {
            @Override public Dimension getPreferredSize() { return new Dimension(8, 8); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.GREEN);
                g2.fillOval(0, 0, 8, 8);
                g2.dispose();
            }
        };
        eventsPill.add(greenDot);
        eventsPill.add(activeEventsCountLabel);
        eventsPill.addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { navigateTo("events"); }
        });

        right.add(activePill, pillGbc);
        pillGbc.insets = new Insets(0, 0, 0, 0);
        right.add(eventsPill, pillGbc);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    public void navigateTo(String key) {
        if (!pageTitles.containsKey(key)) return;
        sidebar.setActiveKey(key);
        pageTitleLabel.setText(pageTitles.get(key));
        cardLayout.show(contentCards, key);
        if ("overview".equals(key)) summaryPanel.replay();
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
            manager.findEvent(eventId);
            selectedEventId = eventId;
            updateHeaderIndicators();
            refreshPanels();
        } catch (EventNotFoundException ex) {
            // stale id: ignore
        }
    }

    /** Reloads the active event from the backend and selects preferredId if it exists. */
    public void refreshAll(int preferredId) {
        selectedEventId = -1;
        Event[] events = manager.getEvents();
        if (preferredId >= 0) {
            for (Event ev : events) {
                if (ev.getEventId() == preferredId) selectedEventId = preferredId;
            }
        }
        if (selectedEventId < 0 && events.length > 0) {
            selectedEventId = events[0].getEventId();
        }
        updateHeaderIndicators();
        refreshPanels();
    }

    private void updateHeaderIndicators() {
        Event[] events = manager.getEvents();
        int count = events.length;
        activeEventsCountLabel.setText(count + " Active Event" + (count == 1 ? "" : "s"));
        activeEventsCountLabel.setForeground(Theme.TEXT_SECONDARY);

        String name = "none";
        if (selectedEventId >= 0) {
            try {
                Event ev = manager.findEvent(selectedEventId);
                name = Theme.eventCode(ev.getEventId()) + " · " + ev.getName();
            } catch (EventNotFoundException ex) {
                name = "none";
            }
        }
        activeEventPillLabel.setText("Active: " + name);

        // Count events needing attention for the AI Budget Advisor sidebar badge,
        // using advisor.BudgetAdvisor's terms (exceeded or almost exhausted)
        int riskCount = 0;
        for (Event ev : events) {
            try {
                int eid = ev.getEventId();
                double available = manager.getAvailableFunds(eid);
                double expenses = manager.getTotalExpenses(eid);
                if (expenses > available || (available > 0 && expenses / available > 0.80)) riskCount++;
            } catch (EventNotFoundException ignored) {}
        }
        sidebar.setAdvisorBadgeCount(riskCount);
    }

    private void refreshPanels() {
        dashboardPanel.refresh();
        eventsPanel.refresh();
        transactionsPanel.refresh();
        summaryPanel.refresh();
        advisorPanel.refresh();
    }
}
