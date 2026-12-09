package gui;

import exception.EventNotFoundException;
import service.AdvisorReport;
import service.BudgetAdvisor;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;

/** Feature 5: AI Budget Advisor. Displays the backend's AdvisorReport. */
public class AdvisorPanel extends JPanel {
    private final MainFrame frame;
    private final BudgetAdvisor advisor;
    private final JLabel riskBadge = new JLabel("  -  ", SwingConstants.CENTER);
    private final JPanel messages = new JPanel();

    public AdvisorPanel(MainFrame frame, BudgetAdvisor advisor) {
        this.frame = frame;
        this.advisor = advisor;
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel top = Theme.card();
        top.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 0));
        top.add(Theme.label("Budget risk level:", Theme.HEADING, Theme.TEXT));
        riskBadge.setOpaque(true);
        riskBadge.setForeground(Color.WHITE);
        riskBadge.setFont(Theme.HEADING);
        riskBadge.setBorder(new EmptyBorder(4, 16, 4, 16));
        top.add(riskBadge);
        FlatButton rerun = new FlatButton("Re-run Analysis", Theme.PRIMARY);
        rerun.addActionListener(e -> refresh());
        top.add(rerun);
        add(top, BorderLayout.NORTH);

        messages.setLayout(new BoxLayout(messages, BoxLayout.Y_AXIS));
        messages.setOpaque(false);
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(messages, BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(holder);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Theme.BG);
        add(sp, BorderLayout.CENTER);
    }

    private void addMessage(String text, Color accent) {
        JPanel row = Theme.card();
        row.setLayout(new BorderLayout());
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 0, 10, 0),
                BorderFactory.createCompoundBorder(
                        new MatteBorder(0, 5, 0, 0, accent), new EmptyBorder(12, 14, 12, 14))));
        row.setBackground(Color.WHITE);
        JLabel l = new JLabel("<html><body style='width:600px'>" + text + "</body></html>");
        l.setFont(Theme.BODY);
        l.setForeground(Theme.TEXT);
        row.add(l, BorderLayout.CENTER);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        messages.add(row);
    }

    public void refresh() {
        messages.removeAll();
        int id = frame.getSelectedEventId();
        if (id < 0) {
            riskBadge.setText("  -  ");
            riskBadge.setBackground(Theme.MUTED);
            addMessage("No event selected. Create or select an event to get advice.", Theme.MUTED);
        } else {
            try {
                AdvisorReport r = advisor.analyze(id);
                String level = r.getRiskLevel();
                Color c = level.equals("HIGH") ? Theme.RED : (level.equals("MEDIUM") ? Theme.AMBER : Theme.GREEN);
                riskBadge.setText(level);
                riskBadge.setBackground(c);
                for (int i = 0; i < r.getMessageCount(); i++) {
                    String lv = r.getMessageLevel(i);
                    Color mc = lv.equals("HIGH") ? Theme.RED : (lv.equals("MEDIUM") ? Theme.AMBER
                            : (lv.equals("OK") ? Theme.GREEN : Theme.PRIMARY));
                    addMessage(r.getMessage(i), mc);
                }
            } catch (EventNotFoundException ex) {
                Theme.showError(this, ex);
            }
        }
        messages.revalidate();
        messages.repaint();
    }
}
