package gui;

import arrays.EventManager;
import arrays.EventNotFoundException;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import model.Event;
import storage.FileHandler;

/** Main window: sidebar, active event picker and the five screens. */
public class MainFrame extends JFrame {

    public static final String DASHBOARD = "dashboard";
    public static final String EVENTS = "events";
    public static final String TRANSACTIONS = "transactions";
    public static final String SUMMARY = "summary";
    public static final String ADVISOR = "advisor";

    private final EventManager manager;
    private final FileHandler fileHandler;

    private String selectedEventId;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentCards = new JPanel(cardLayout);

    private final NavButton[] navButtons;
    private final DashboardPanel dashboardPanel;
    private final EventsPanel eventsPanel;
    private final TransactionsPanel transactionsPanel;
    private final SummaryPanel summaryPanel;
    private final AdvisorPanel advisorPanel;

    private final JLabel titleLabel = Theme.label("Dashboard", Theme.H1, Theme.TEXT);
    private final JLabel subtitleLabel = Theme.label(" ", Theme.BODY, Theme.TEXT_MUTED);
    private final JComboBox<String> activeCombo = new JComboBox<>();
    private String[] comboIds = new String[0];
    private boolean updatingCombo = false;

    public MainFrame(EventManager manager, FileHandler fileHandler) {
        this.manager = manager;
        this.fileHandler = fileHandler;

        Event[] events = manager.getAllEvents();
        if (events.length > 0) {
            selectedEventId = events[0].getEventId();
        }

        dashboardPanel = new DashboardPanel(this);
        eventsPanel = new EventsPanel(this);
        transactionsPanel = new TransactionsPanel(this);
        summaryPanel = new SummaryPanel(this);
        advisorPanel = new AdvisorPanel(this);

        contentCards.setOpaque(false);
        contentCards.add(dashboardPanel, DASHBOARD);
        contentCards.add(eventsPanel, EVENTS);
        contentCards.add(transactionsPanel, TRANSACTIONS);
        contentCards.add(summaryPanel, SUMMARY);
        contentCards.add(advisorPanel, ADVISOR);

        navButtons = new NavButton[] {
            new NavButton("Dashboard", Icons.HOME, DASHBOARD),
            new NavButton("My Events", Icons.CALENDAR, EVENTS),
            new NavButton("Transactions", Icons.RECEIPT, TRANSACTIONS),
            new NavButton("Summary", Icons.CHART, SUMMARY),
            new NavButton("Budget Advisor", Icons.BULB, ADVISOR)
        };

        setTitle("EventWise - Smart Student Event Budget Management");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setSize(1280, 800);
        setMinimumSize(new Dimension(1100, 700));
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                // if saving fails, ask whether to close without saving
                if (saveData() || Theme.showConfirm(MainFrame.this, "Close without saving?",
                        "Your latest changes could not be saved. Close EventWise anyway?")) {
                    dispose();
                    System.exit(0);
                }
            }
        });

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);
        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(buildContent(), BorderLayout.CENTER);
        setContentPane(root);

        navigateTo(DASHBOARD);
    }

    // ----- layout -----

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(Theme.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(28, 16, 24, 16));

        JLabel brand = new JLabel("EventWise", Icons.badge(Icons.CALENDAR, 36, 20, Color.WHITE, Theme.PRIMARY), JLabel.LEFT);
        brand.setIconTextGap(12);
        brand.setFont(Theme.H3);
        brand.setForeground(Color.WHITE);
        brand.setAlignmentX(0.0f);
        brand.setBorder(new EmptyBorder(0, 6, 0, 0));
        sidebar.add(brand);
        sidebar.add(Box.createVerticalStrut(34));

        for (int i = 0; i < navButtons.length; i++) {
            navButtons[i].setAlignmentX(0.0f);
            sidebar.add(navButtons[i]);
            sidebar.add(Box.createVerticalStrut(6));
        }
        sidebar.add(Box.createVerticalGlue());

        JLabel foot = Theme.labelLeft("Rule-based budget advisor", Theme.LABEL, new Color(0xA79CC4));
        foot.setBorder(new EmptyBorder(0, 6, 0, 0));
        sidebar.add(foot);
        return sidebar;
    }

    private JPanel buildContent() {
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(Theme.BG);

        JPanel header = new JPanel(new BorderLayout(20, 0));
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(28, 32, 20, 32));

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titleLabel.setAlignmentX(0.0f);
        subtitleLabel.setAlignmentX(0.0f);
        titles.add(titleLabel);
        titles.add(Box.createVerticalStrut(4));
        titles.add(subtitleLabel);
        header.add(titles, BorderLayout.CENTER);

        JPanel picker = new JPanel(new BorderLayout(0, 5));
        picker.setOpaque(false);
        picker.add(Theme.label("Active event", Theme.LABEL, Theme.TEXT_MUTED), BorderLayout.NORTH);
        Theme.styleCombo(activeCombo, 280);
        activeCombo.addActionListener(e -> {
            if (updatingCombo) {
                return;
            }
            int i = activeCombo.getSelectedIndex();
            if (i >= 0 && i < comboIds.length && !comboIds[i].equals(selectedEventId)) {
                selectEvent(comboIds[i]);
            }
        });
        picker.add(activeCombo, BorderLayout.CENTER);
        header.add(picker, BorderLayout.EAST);

        content.add(header, BorderLayout.NORTH);
        content.add(contentCards, BorderLayout.CENTER);
        return content;
    }

    // ----- navigation and refresh -----

    public void navigateTo(String page) {
        cardLayout.show(contentCards, page);
        for (int i = 0; i < navButtons.length; i++) {
            navButtons[i].setSelected(page.equals(navButtons[i].page));
        }
        if (EVENTS.equals(page)) {
            titleLabel.setText("My Events");
            subtitleLabel.setText("Create events and see how each budget is doing.");
        } else if (TRANSACTIONS.equals(page)) {
            titleLabel.setText("Transactions");
            subtitleLabel.setText("Record income and expenses for the active event.");
        } else if (SUMMARY.equals(page)) {
            titleLabel.setText("Budget Summary");
            subtitleLabel.setText("Allocated budget, income, expenses and what is left.");
        } else if (ADVISOR.equals(page)) {
            titleLabel.setText("Budget Advisor");
            subtitleLabel.setText("Rule-based advice generated from the event's income and expenses.");
        } else {
            titleLabel.setText(greeting());
            subtitleLabel.setText("Here's your event financial overview.");
        }
        refreshAll();
    }

    private static String greeting() {
        int hour = java.time.LocalTime.now().getHour();
        if (hour < 12) {
            return "Good morning!";
        }
        return hour < 18 ? "Good afternoon!" : "Good evening!";
    }

    public void refreshAll() {
        updateEventPicker();
        dashboardPanel.refresh();
        eventsPanel.refresh();
        transactionsPanel.refresh();
        summaryPanel.refresh();
        advisorPanel.refresh();
    }

    private void updateEventPicker() {
        Event[] events = manager.getAllEvents();
        updatingCombo = true;
        activeCombo.removeAllItems();
        comboIds = new String[events.length];
        int selectedIndex = -1;
        for (int i = 0; i < events.length; i++) {
            comboIds[i] = events[i].getEventId();
            activeCombo.addItem(events[i].getEventName() + "  (" + events[i].getEventId() + ")");
            if (events[i].getEventId().equals(selectedEventId)) {
                selectedIndex = i;
            }
        }
        if (events.length == 0) {
            activeCombo.addItem("No events yet");
        } else if (selectedIndex >= 0) {
            activeCombo.setSelectedIndex(selectedIndex);
        }
        activeCombo.setEnabled(events.length > 0);
        updatingCombo = false;
    }

    // ----- backend access -----

    public EventManager getManager() {
        return manager;
    }

    public Event getSelectedEvent() {
        if (selectedEventId == null) {
            return null;
        }
        try {
            return manager.findEvent(selectedEventId);
        } catch (EventNotFoundException e) {
            return null;
        }
    }

    public String getSelectedEventId() {
        return selectedEventId;
    }

    public void selectEvent(String eventId) {
        this.selectedEventId = eventId;
        refreshAll();
    }

    // Saves all events; returns false if saving failed
    public boolean saveData() {
        try {
            Event[] events = manager.getAllEvents();
            fileHandler.saveEvents(events, events.length);
            return true;
        } catch (IOException e) {
            Theme.showError(this, "Could not save data", e.getMessage());
            return false;
        }
    }

    // ----- sidebar button -----

    private class NavButton extends JComponent {
        private final String text;
        private final int iconKind;
        final String page;
        private boolean selected;
        private boolean hovered;

        NavButton(String text, int iconKind, String page) {
            this.text = text;
            this.iconKind = iconKind;
            this.page = page;
            setPreferredSize(new Dimension(208, 46));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    navigateTo(NavButton.this.page);
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        void setSelected(boolean selected) {
            this.selected = selected;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.applyRendering(g2);
            if (selected) {
                g2.setColor(Theme.PRIMARY);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            } else if (hovered) {
                g2.setColor(new Color(0x3A2E55));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            }
            Color fg = selected ? Color.WHITE : new Color(0xD9D2EE);
            Icon icon = Icons.of(iconKind, 20, fg);
            icon.paintIcon(this, g2, 14, (getHeight() - 20) / 2);
            g2.setColor(fg);
            g2.setFont(Theme.BOLD);
            int baseline = (getHeight() + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2;
            g2.drawString(text, 48, baseline);
            g2.dispose();
        }
    }
}
